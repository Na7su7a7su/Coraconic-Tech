/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.block.fusion;

import aestastel.coraconic.common.blockentity.fusion.SingularityReactorBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 高能中微子奇点聚变堆结构方块基类（磁约束环体、超导聚变线圈、相位注入炮、奇点聚焦底座）。
 *
 * <p>放置或破坏时自动通知 11 格范围内的聚变主控台重新校验结构成型状态。
 */
public class SingularityReactorPartBlock extends Block {

  public SingularityReactorPartBlock(Properties properties) {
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
      SingularityReactorBlockEntity.notifyNearbyReactors(level, pos);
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
      SingularityReactorBlockEntity.notifyNearbyReactors(level, pos);
    }
    super.onRemove(state, level, pos, newState, movedByPiston);
  }
}
