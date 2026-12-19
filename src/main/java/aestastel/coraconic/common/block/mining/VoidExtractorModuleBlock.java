/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.block.mining;

import aestastel.coraconic.common.blockentity.mining.VoidExtractorCoreBlockEntity;
import aestastel.coraconic.common.mining.voidextractor.VoidExtractorModuleType;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 虚空提矿机通用功能模块方块（不分级、零 BlockEntity）。
 */
public class VoidExtractorModuleBlock extends Block {

  private final VoidExtractorModuleType moduleType;

  public VoidExtractorModuleBlock(
    VoidExtractorModuleType moduleType,
    Properties properties
  ) {
    super(properties);
    this.moduleType = moduleType;
  }

  public VoidExtractorModuleType getModuleType() {
    return this.moduleType;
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
        "tooltip.coraconic.void_extractor.module." + this.moduleType.id()
      ).withColor(0xFFFFFF)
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
    super.onRemove(state, level, pos, newState, movedByPiston);
    if (!level.isClientSide && !state.is(newState.getBlock())) {
      VoidExtractorCoreBlockEntity.notifyNearbyCores(level, pos);
    }
  }
}
