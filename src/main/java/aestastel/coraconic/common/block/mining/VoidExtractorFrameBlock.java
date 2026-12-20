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
import aestastel.coraconic.common.machine.MachineTier;
import aestastel.coraconic.common.mining.voidextractor.VoidExtractorProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 虚空提矿机四阶结构框架方块（零 BlockEntity）。
 *
 * <p>放置与破坏时向周围 9×7×9 范围内的虚空提矿机主核发送轻量化结构复检通知。
 */
public class VoidExtractorFrameBlock extends Block {

  private final VoidExtractorProfile profile;

  public VoidExtractorFrameBlock(
    VoidExtractorProfile profile,
    Properties properties
  ) {
    super(properties);
    this.profile = profile;
  }

  public VoidExtractorProfile getProfile() {
    return this.profile;
  }

  public MachineTier getTier() {
    return this.profile.tier();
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
