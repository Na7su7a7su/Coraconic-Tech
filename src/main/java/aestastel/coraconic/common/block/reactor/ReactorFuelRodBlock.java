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
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 共振热核反应堆内部燃料棒柱组件（每根燃料柱需在 3×3×3 内腔内竖直堆叠 3 格，顶部配控制棒）。
 */
public class ReactorFuelRodBlock extends Block {

  public static final BooleanProperty LIT = BooleanProperty.create("lit");
  private static final VoxelShape SHAPE = Block.box(
    3.0D,
    0.0D,
    3.0D,
    13.0D,
    16.0D,
    13.0D
  );

  public ReactorFuelRodBlock(Properties properties) {
    super(properties);
    registerDefaultState(this.stateDefinition.any().setValue(LIT, false));
  }

  @Override
  protected void createBlockStateDefinition(
    StateDefinition.Builder<Block, BlockState> builder
  ) {
    builder.add(LIT);
  }

  @Override
  protected VoxelShape getShape(
    BlockState state,
    BlockGetter level,
    BlockPos pos,
    CollisionContext context
  ) {
    return SHAPE;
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
