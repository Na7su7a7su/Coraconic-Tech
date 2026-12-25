/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.item;

import aestastel.coraconic.common.block.transfer.TransferTerminalBlock;
import aestastel.coraconic.common.blockentity.transfer.TransferTerminalBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.gameevent.GameEvent;

/**
 * 普通端子方块物品：当玩家右键邻接方块的某一面且目标格已存在 {@link TransferTerminalBlockEntity} 时，
 * 将本端子合并安装到该格对应空闲朝向，允许在同一方块空间内混放最多 6 个任意类型与等级的端子。
 */
public class TransferTerminalBlockItem extends BlockItem {

  private final TransferTerminalBlock terminalBlock;

  public TransferTerminalBlockItem(
    TransferTerminalBlock block,
    Properties properties
  ) {
    super(block, properties);
    this.terminalBlock = block;
  }

  @Override
  public InteractionResult useOn(UseOnContext context) {
    Level level = context.getLevel();
    BlockPos clickedPos = context.getClickedPos();
    Direction clickedFace = context.getClickedFace();
    BlockPos targetPos = clickedPos.relative(clickedFace);

    if (
      level.getBlockEntity(targetPos) instanceof
        TransferTerminalBlockEntity existing
    ) {
      if (existing.hasTerminal(clickedFace)) {
        return InteractionResult.FAIL;
      }
      if (!level.isClientSide) {
        ItemStack stack = context.getItemInHand();
        CustomData customData = stack.get(DataComponents.BLOCK_ENTITY_DATA);
        CompoundTag itemTag = customData != null ? customData.copyTag() : null;
        boolean added = existing.addTerminal(
          clickedFace,
          this.terminalBlock.transferProfile(),
          itemTag,
          level.registryAccess()
        );
        if (!added) {
          return InteractionResult.FAIL;
        }
        Player player = context.getPlayer();
        if (player == null || !player.getAbilities().instabuild) {
          stack.shrink(1);
        }
        SoundType sound = this.terminalBlock
          .defaultBlockState()
          .getSoundType(level, targetPos, player);
        level.playSound(
          null,
          targetPos,
          sound.getPlaceSound(),
          SoundSource.BLOCKS,
          (sound.getVolume() + 1.0F) / 2.0F,
          sound.getPitch() * 0.8F
        );
        level.gameEvent(
          GameEvent.BLOCK_PLACE,
          targetPos,
          GameEvent.Context.of(player, existing.getBlockState())
        );
      }
      return InteractionResult.sidedSuccess(level.isClientSide);
    }

    return super.useOn(context);
  }
}
