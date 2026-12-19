/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.item;

import aestastel.coraconic.common.block.ModBlocks;
import aestastel.coraconic.common.block.mining.VoidExtractorCoreBlock;
import aestastel.coraconic.common.block.mining.VoidExtractorFrameBlock;
import aestastel.coraconic.common.blockentity.mining.VoidExtractorCoreBlockEntity;
import aestastel.coraconic.common.mining.voidextractor.VoidExtractorProfile;
import aestastel.coraconic.common.mining.voidextractor.VoidExtractorStructurePattern;
import aestastel.coraconic.common.mining.voidextractor.VoidExtractorStructurePattern.PatternSlot;
import aestastel.coraconic.common.mining.voidextractor.VoidExtractorStructurePattern.SlotKind;
import aestastel.coraconic.common.mining.voidextractor.VoidExtractorValidator;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 安装杆：右键多方块结构主核时自动消耗背包中的结构框架（创造模式直接安装）补齐固定结构，
 * 端口位与功能模块位等可替换部件保持留空，方便玩家自由装配。
 */
public class InstallationRodItem extends Item {

  public InstallationRodItem(Properties properties) {
    super(properties);
  }

  @Override
  public InteractionResult onItemUseFirst(
    ItemStack stack,
    UseOnContext context
  ) {
    Player player = context.getPlayer();
    if (player == null) {
      return InteractionResult.PASS;
    }
    Level level = context.getLevel();
    BlockPos pos = context.getClickedPos();
    BlockState clickedState = level.getBlockState(pos);
    if (!(clickedState.getBlock() instanceof VoidExtractorCoreBlock coreBlock)) {
      return InteractionResult.PASS;
    }
    if (!level.mayInteract(player, pos)) {
      return InteractionResult.PASS;
    }
    if (level.isClientSide) {
      return InteractionResult.SUCCESS;
    }

    InstallResult result = installVoidExtractorFrames(
      level,
      pos,
      coreBlock.getProfile(),
      player
    );
    if (
      level.getBlockEntity(pos) instanceof VoidExtractorCoreBlockEntity core
    ) {
      core.revalidateStructure();
      if (!core.isStructureFormed()) {
        core.setHologramEnabled(true);
      }
    }

    if (result.placed() > 0) {
      level.playSound(
        null,
        pos,
        SoundEvents.METAL_PLACE,
        SoundSource.BLOCKS,
        0.9F,
        1.15F
      );
    }

    if (result.missing() > 0) {
      player.displayClientMessage(
        Component.translatable(
          "message.coraconic.installation_rod.partial",
          result.placed(),
          result.missing()
        ).withStyle(ChatFormatting.YELLOW),
        true
      );
    } else if (result.blocked() > 0) {
      player.displayClientMessage(
        Component.translatable(
          "message.coraconic.installation_rod.blocked",
          result.placed(),
          result.blocked()
        ).withStyle(ChatFormatting.GOLD),
        true
      );
    } else if (result.placed() > 0) {
      player.displayClientMessage(
        Component.translatable(
          "message.coraconic.installation_rod.complete",
          result.placed()
        ).withStyle(ChatFormatting.GREEN),
        true
      );
    } else {
      player.displayClientMessage(
        Component.translatable(
          "message.coraconic.installation_rod.already_done"
        ).withStyle(ChatFormatting.AQUA),
        true
      );
    }
    return InteractionResult.CONSUME;
  }

  public record InstallResult(int placed, int missing, int blocked) {}

  public static InstallResult installVoidExtractorFrames(
    Level level,
    BlockPos corePos,
    VoidExtractorProfile profile,
    Player player
  ) {
    boolean creative = player.isCreative() || player.hasInfiniteMaterials();
    Block defaultFrame = matchingFrameBlock(profile);
    int placed = 0;
    int missing = 0;
    int blocked = 0;

    for (PatternSlot slot : VoidExtractorStructurePattern.slotsFor(profile)) {
      // 可替换部件（模块位、端口位）以及主核/聚焦通道均留空不填充
      if (slot.kind() != SlotKind.FRAME) {
        continue;
      }
      BlockPos targetPos = corePos.offset(slot.offset());
      if (!level.isLoaded(targetPos) || !level.mayInteract(player, targetPos)) {
        blocked++;
        continue;
      }
      BlockState current = level.getBlockState(targetPos);
      if (VoidExtractorValidator.isCompatibleFrame(current, profile)) {
        continue;
      }
      if (!current.canBeReplaced()) {
        blocked++;
        continue;
      }

      Block frameToPlace;
      if (creative) {
        frameToPlace = defaultFrame;
      } else {
        frameToPlace = consumeLowestCompatibleFrame(
          player.getInventory(),
          profile
        );
        if (frameToPlace == null) {
          missing++;
          continue;
        }
      }

      level.setBlock(targetPos, frameToPlace.defaultBlockState(), Block.UPDATE_ALL);
      placed++;
    }

    return new InstallResult(placed, missing, blocked);
  }

  /**
   * 从玩家背包中优先消耗“最低兼容等级”的虚空提矿框架（避免浪费高阶框架），返回对应方块。
   */
  private static Block consumeLowestCompatibleFrame(
    Inventory inv,
    VoidExtractorProfile coreProfile
  ) {
    int bestSlot = -1;
    int bestTierLevel = Integer.MAX_VALUE;
    Block bestBlock = null;

    for (int i = 0; i < inv.getContainerSize(); i++) {
      ItemStack stack = inv.getItem(i);
      if (
        stack.isEmpty() ||
        !(stack.getItem() instanceof BlockItem blockItem) ||
        !(blockItem.getBlock() instanceof VoidExtractorFrameBlock frameBlock)
      ) {
        continue;
      }
      int level = frameBlock.getProfile().tierLevel();
      if (level >= coreProfile.tierLevel() && level < bestTierLevel) {
        bestTierLevel = level;
        bestSlot = i;
        bestBlock = frameBlock;
        if (level == coreProfile.tierLevel()) {
          break;
        }
      }
    }

    if (bestSlot < 0 || bestBlock == null) {
      return null;
    }
    inv.getItem(bestSlot).shrink(1);
    inv.setChanged();
    return bestBlock;
  }

  private static Block matchingFrameBlock(VoidExtractorProfile profile) {
    return switch (profile) {
      case PRIMITIVE -> ModBlocks.VOID_EXTRACTOR_FRAME_PRIMITIVE.get();
      case ENHANCED -> ModBlocks.VOID_EXTRACTOR_FRAME_ENHANCED.get();
      case ASCENDANT -> ModBlocks.VOID_EXTRACTOR_FRAME_ASCENDANT.get();
      case SUPERIOR -> ModBlocks.VOID_EXTRACTOR_FRAME_SUPERIOR.get();
    };
  }

  @Override
  public void appendHoverText(
    ItemStack stack,
    TooltipContext context,
    List<Component> tooltipComponents,
    TooltipFlag tooltipFlag
  ) {
    tooltipComponents.add(
      Component.translatable("tooltip.coraconic.installation_rod.desc")
        .withColor(0xFFFFFF)
    );
  }
}
