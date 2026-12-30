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
import aestastel.coraconic.common.block.reactor.ResonanceReactorControllerBlock;
import aestastel.coraconic.common.blockentity.mining.VoidExtractorCoreBlockEntity;
import aestastel.coraconic.common.blockentity.reactor.ResonanceReactorBlockEntity;
import aestastel.coraconic.common.mining.voidextractor.VoidExtractorProfile;
import aestastel.coraconic.common.mining.voidextractor.VoidExtractorStructurePattern;
import aestastel.coraconic.common.mining.voidextractor.VoidExtractorStructurePattern.PatternSlot;
import aestastel.coraconic.common.mining.voidextractor.VoidExtractorStructurePattern.SlotKind;
import aestastel.coraconic.common.mining.voidextractor.VoidExtractorValidator;
import aestastel.coraconic.common.network.S2CResonanceReactorSyncPayload;
import aestastel.coraconic.common.reactor.ResonanceReactorStructure;
import aestastel.coraconic.common.reactor.ResonanceReactorStructure.BoundsDiscovery;
import aestastel.coraconic.common.reactor.ResonanceReactorStructure.ReactorBounds;
import aestastel.coraconic.common.reactor.ResonanceReactorTier;
import aestastel.coraconic.common.reactor.ResonanceReactorValidator;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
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
import net.neoforged.neoforge.network.PacketDistributor;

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
    boolean isVoidCore = clickedState.getBlock() instanceof VoidExtractorCoreBlock;
    boolean isReactorCore =
      clickedState.getBlock() instanceof ResonanceReactorControllerBlock;
    boolean isFusionCore =
      clickedState.getBlock()
        instanceof aestastel.coraconic.common.block.fusion.SingularityReactorControllerBlock;
    if (!isVoidCore && !isReactorCore && !isFusionCore) {
      return InteractionResult.PASS;
    }
    if (!level.mayInteract(player, pos)) {
      return InteractionResult.PASS;
    }
    if (level.isClientSide) {
      return InteractionResult.SUCCESS;
    }

    InstallResult result;
    if (isFusionCore) {
      Direction facing = clickedState.getValue(
        aestastel.coraconic.common.block.fusion.SingularityReactorControllerBlock.FACING
      );
      result = installSingularityReactorParts(level, pos, facing, player);
      if (
        level.getBlockEntity(pos)
          instanceof aestastel.coraconic.common.blockentity.fusion.SingularityReactorBlockEntity fusion
      ) {
        fusion.revalidateStructure();
        if (!fusion.isStructureFormed()) {
          fusion.setHologramEnabled(true);
        }
        if (player instanceof ServerPlayer serverPlayer) {
          PacketDistributor.sendToPlayer(
            serverPlayer,
            aestastel.coraconic.common.network.S2CSingularityReactorSyncPayload.fromServer(
              -1,
              fusion
            )
          );
        }
      }
    } else if (isReactorCore) {
      ResonanceReactorControllerBlock ctrlBlock =
        (ResonanceReactorControllerBlock) clickedState.getBlock();
      if (ctrlBlock.getTier().isAdvanced()) {
        if (
          level.getBlockEntity(pos) instanceof ResonanceReactorBlockEntity reactor
        ) {
          reactor.revalidateStructure();
          if (!reactor.isStructureFormed()) {
            reactor.setHologramEnabled(true);
          }
          if (player instanceof ServerPlayer serverPlayer) {
            PacketDistributor.sendToPlayer(
              serverPlayer,
              S2CResonanceReactorSyncPayload.fromServer(-1, reactor)
            );
          }
          displayAdvancedReactorRequirements(player, reactor);
        }
        return InteractionResult.CONSUME;
      }

      Direction facing = clickedState.getValue(
        ResonanceReactorControllerBlock.FACING
      );
      result = installReactorCasings(
        level,
        pos,
        facing,
        ctrlBlock.getTier(),
        player
      );
      if (
        level.getBlockEntity(pos) instanceof ResonanceReactorBlockEntity reactor
      ) {
        reactor.revalidateStructure();
        if (!reactor.isStructureFormed()) {
          reactor.setHologramEnabled(true);
        }
        if (player instanceof ServerPlayer serverPlayer) {
          PacketDistributor.sendToPlayer(
            serverPlayer,
            S2CResonanceReactorSyncPayload.fromServer(-1, reactor)
          );
        }
      }
    } else {
      VoidExtractorCoreBlock coreBlock =
        (VoidExtractorCoreBlock) clickedState.getBlock();
      result = installVoidExtractorFrames(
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

  /**
   * 高级反应堆支持自由尺寸（5~13³ 内腔），安装杆不强行铺设固定框架，而是展示基础接口与结构需求并重检当前结构。
   */
  public static void displayAdvancedReactorRequirements(
    Player player,
    ResonanceReactorBlockEntity reactor
  ) {
    player.displayClientMessage(
      Component.translatable(
        "message.coraconic.installation_rod.advanced_reactor.header"
      ).withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD),
      false
    );
    player.displayClientMessage(
      Component.translatable(
        "message.coraconic.installation_rod.advanced_reactor.bounds"
      ).withStyle(ChatFormatting.GRAY),
      false
    );
    player.displayClientMessage(
      Component.translatable(
        "message.coraconic.installation_rod.advanced_reactor.required"
      ).withStyle(ChatFormatting.GOLD),
      false
    );
    player.displayClientMessage(
      Component.translatable(
        "message.coraconic.installation_rod.advanced_reactor.optional"
      ).withStyle(ChatFormatting.GRAY),
      false
    );

    if (reactor.isStructureFormed()) {
      var s = reactor.getSummary();
      player.displayClientMessage(
        Component.translatable(
          "message.coraconic.installation_rod.advanced_reactor.status_formed",
          s.innerW(),
          s.innerH(),
          s.innerD(),
          s.fuelColumns(),
          s.energyOutputPorts()
        ).withStyle(ChatFormatting.GREEN),
        false
      );
    } else {
      Component reason = Component.translatable(reactor.getFailureReasonKey());
      BlockPos failPos = reactor.getFirstInvalidPos();
      if (failPos != null) {
        player.displayClientMessage(
          Component.translatable(
            "message.coraconic.installation_rod.advanced_reactor.status_unformed_pos",
            reason,
            failPos.getX(),
            failPos.getY(),
            failPos.getZ()
          ).withStyle(ChatFormatting.YELLOW),
          false
        );
      } else {
        player.displayClientMessage(
          Component.translatable(
            "message.coraconic.installation_rod.advanced_reactor.status_unformed",
            reason
          ).withStyle(ChatFormatting.YELLOW),
          false
        );
      }
    }
  }

  public record InstallResult(int placed, int missing, int blocked) {}

  /**
   * 为 5×5×5 共振热核反应堆补齐全部外框棱边与底面屏蔽壳体（侧面与顶面中心留空以便自由装配端口、玻璃与控制棒）。
   */
  public static InstallResult installSingularityReactorParts(
    Level level,
    BlockPos controllerPos,
    Direction facing,
    Player player
  ) {
    int placed = 0;
    int missing = 0;
    int blocked = 0;
    boolean creative = player.getAbilities().instabuild;

    for (aestastel.coraconic.common.fusion.SingularityReactorStructure.StructureSlot slot : aestastel.coraconic.common.fusion.SingularityReactorStructure.slots()) {
      if (
        slot.kind() ==
        aestastel.coraconic.common.fusion.SingularityReactorStructure.SlotKind.CONTROLLER
      ) {
        continue;
      }
      BlockPos targetPos = slot.toWorld(controllerPos, facing);
      BlockState current = level.getBlockState(targetPos);
      if (
        aestastel.coraconic.common.fusion.SingularityReactorStructure.matchesSlot(
          slot.kind(),
          current
        )
      ) {
        continue;
      }
      if (!current.canBeReplaced()) {
        blocked++;
        continue;
      }
      net.minecraft.world.level.block.Block neededBlock =
        aestastel.coraconic.common.fusion.SingularityReactorStructure.defaultBlockFor(
          slot.kind()
        );
      if (!creative && !consumeOneItem(player, neededBlock.asItem())) {
        missing++;
        continue;
      }
      level.setBlock(targetPos, neededBlock.defaultBlockState(), 3);
      placed++;
    }
    return new InstallResult(placed, missing, blocked);
  }

  private static boolean consumeOneItem(Player player, Item item) {
    Inventory inv = player.getInventory();
    for (int i = 0; i < inv.getContainerSize(); i++) {
      ItemStack stack = inv.getItem(i);
      if (!stack.isEmpty() && stack.is(item)) {
        stack.shrink(1);
        inv.setChanged();
        return true;
      }
    }
    return false;
  }

  public static InstallResult installReactorCasings(
    Level level,
    BlockPos controllerPos,
    Direction facing,
    Player player
  ) {
    return installReactorCasings(
      level,
      controllerPos,
      facing,
      ResonanceReactorTier.STANDARD,
      player
    );
  }

  /**
   * 为标准（5×5×5）反应堆补齐外框棱边与底面屏蔽壳体；高级反应堆不执行自动放置（返回零改动）。
   */
  public static InstallResult installReactorCasings(
    Level level,
    BlockPos controllerPos,
    Direction facing,
    ResonanceReactorTier tier,
    Player player
  ) {
    if (tier.isAdvanced()) {
      return new InstallResult(0, 0, 0);
    }
    ReactorBounds bounds = ResonanceReactorStructure.STANDARD_BOUNDS;

    boolean creative = player.isCreative() || player.hasInfiniteMaterials();
    Block casingBlock = ModBlocks.RESONANCE_REACTOR_CASING.get();
    int placed = 0;
    int missing = 0;
    int blocked = 0;

    for (ResonanceReactorStructure.StructureSlot slot : ResonanceReactorStructure.slotsFor(
      facing,
      bounds
    )) {
      boolean fillCasing =
        slot.kind() == ResonanceReactorStructure.SlotKind.EDGE_CASING ||
        (slot.kind() == ResonanceReactorStructure.SlotKind.WALL_INTERIOR &&
          slot.dy() == bounds.minDy());
      if (!fillCasing) {
        continue;
      }
      BlockPos targetPos = controllerPos.offset(slot.offset());
      if (!level.isLoaded(targetPos) || !level.mayInteract(player, targetPos)) {
        blocked++;
        continue;
      }
      BlockState current = level.getBlockState(targetPos);
      if (ResonanceReactorValidator.isCasing(current)) {
        continue;
      }
      if (!current.canBeReplaced()) {
        blocked++;
        continue;
      }
      if (!creative && !consumeItemBlock(player.getInventory(), casingBlock)) {
        missing++;
        continue;
      }
      level.setBlock(targetPos, casingBlock.defaultBlockState(), Block.UPDATE_ALL);
      placed++;
    }
    return new InstallResult(placed, missing, blocked);
  }

  private static boolean consumeItemBlock(Inventory inv, Block targetBlock) {
    for (int i = 0; i < inv.getContainerSize(); i++) {
      ItemStack stack = inv.getItem(i);
      if (
        !stack.isEmpty() &&
        stack.getItem() instanceof BlockItem blockItem &&
        blockItem.getBlock() == targetBlock
      ) {
        stack.shrink(1);
        inv.setChanged();
        return true;
      }
    }
    return false;
  }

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
