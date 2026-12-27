/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.block.reactor;

import aestastel.coraconic.common.blockentity.reactor.ResonanceReactorBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 反应堆强化辐射屏蔽玻璃：可替换非棱边墙面以观测反应堆内腔燃料棒与冷却介质。
 */
public class ResonanceReactorGlassBlock extends TransparentBlock {

  public ResonanceReactorGlassBlock(Properties properties) {
    super(properties);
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
      ResonanceReactorBlockEntity.notifyNearbyReactors(level, pos);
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
      ResonanceReactorBlockEntity.notifyNearbyReactors(level, pos);
    }
    super.onRemove(state, level, pos, newState, movedByPiston);
  }
}
