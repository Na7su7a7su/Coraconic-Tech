/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.block.mining;

import aestastel.coraconic.common.blockentity.ModBlockEntityType;
import aestastel.coraconic.common.blockentity.mining.VoidExtractorCoreBlockEntity;
import aestastel.coraconic.common.blockentity.mining.VoidExtractorPortBlockEntity;
import aestastel.coraconic.common.mining.voidextractor.VoidExtractorModuleType;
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
 * 虚空提矿机通用 I/O 端口方块（能量输入仓 / 物品输出仓，不分级）。
 */
public class VoidExtractorPortBlock extends Block implements EntityBlock {

  private final VoidExtractorModuleType portType;

  public VoidExtractorPortBlock(
    VoidExtractorModuleType portType,
    Properties properties
  ) {
    super(properties);
    this.portType = portType;
  }

  public VoidExtractorModuleType getPortType() {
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
        "tooltip.coraconic.void_extractor.module." + this.portType.id()
      ).withColor(0xFFFFFF)
    );
  }

  @Override
  public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
    return new VoidExtractorPortBlockEntity(
      ModBlockEntityType.VOID_EXTRACTOR_PORT_ENTITY.get(),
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
      VoidExtractorCoreBlockEntity.notifyNearbyCores(level, pos);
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
        level.getBlockEntity(pos) instanceof VoidExtractorPortBlockEntity port
      ) {
        BlockPos masterPos = port.getMasterPos();
        if (
          masterPos != null &&
          level.isLoaded(masterPos) &&
          level.getBlockEntity(masterPos)
            instanceof VoidExtractorCoreBlockEntity core
        ) {
          core.markStructureDirty();
        }
      }
      VoidExtractorCoreBlockEntity.notifyNearbyCores(level, pos);
    }
    super.onRemove(state, level, pos, newState, movedByPiston);
  }
}
