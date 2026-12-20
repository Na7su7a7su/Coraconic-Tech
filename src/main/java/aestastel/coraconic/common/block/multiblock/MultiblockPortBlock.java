/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.block.multiblock;

import aestastel.coraconic.common.blockentity.ModBlockEntityType;
import aestastel.coraconic.common.blockentity.multiblock.MultiblockPortBlockEntity;
import aestastel.coraconic.common.multiblock.MultiblockPortHost;
import aestastel.coraconic.common.multiblock.MultiblockPortType;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * 通用多方块结构 I/O 仓方块（能量输入/输出、物品输入/输出，可被所有实现
 * {@link MultiblockPortHost} 的多方块结构共用）。
 */
public class MultiblockPortBlock extends Block implements EntityBlock {

  private final MultiblockPortType portType;

  public MultiblockPortBlock(
    MultiblockPortType portType,
    Properties properties
  ) {
    super(properties);
    this.portType = portType;
  }

  public MultiblockPortType getPortType() {
    return this.portType;
  }

  @Override
  public void appendHoverText(
    ItemStack stack,
    Item.TooltipContext context,
    List<Component> tooltipComponents,
    TooltipFlag tooltipFlag
  ) {
    tooltipComponents.add(
      Component.translatable(
        "tooltip.coraconic.multiblock.port." + this.portType.id()
      ).withColor(0xFFFFFF)
    );
  }

  @Override
  public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
    return new MultiblockPortBlockEntity(
      ModBlockEntityType.MULTIBLOCK_PORT_ENTITY.get(),
      pos,
      state
    );
  }

  @Override
  protected void onPlace(
    BlockState state,
    Level level,
    BlockPos pos,
    BlockState oldState,
    boolean movedByPiston
  ) {
    super.onPlace(state, level, pos, oldState, movedByPiston);
    if (!level.isClientSide && !state.is(oldState.getBlock())) {
      MultiblockPortBlockEntity.notifyNearbyHosts(level, pos);
    }
  }

  @Override
  protected void onRemove(
    BlockState state,
    Level level,
    BlockPos pos,
    BlockState newState,
    boolean movedByPiston
  ) {
    if (!level.isClientSide && !state.is(newState.getBlock())) {
      if (
        level.getBlockEntity(pos) instanceof MultiblockPortBlockEntity port
      ) {
        BlockPos masterPos = port.getMasterPos();
        if (
          masterPos != null &&
          level.isLoaded(masterPos) &&
          level.getBlockEntity(masterPos) instanceof MultiblockPortHost host
        ) {
          host.markStructureDirty();
        }
      }
      MultiblockPortBlockEntity.notifyNearbyHosts(level, pos);
    }
    super.onRemove(state, level, pos, newState, movedByPiston);
  }
}
