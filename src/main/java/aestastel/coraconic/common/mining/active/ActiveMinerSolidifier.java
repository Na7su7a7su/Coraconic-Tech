/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.mining.active;

import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;

/**
 * 主动采矿机「凝固升级」的纯水/熔岩判定与固化映射器。
 *
 * <p>仅作用于纯水/熔岩方块（{@link LiquidBlock} 且属于 {@link FluidTags#WATER}
 * 或 {@link FluidTags#LAVA}），忽略含水方块、水草与气泡柱：
 * <ul>
 *   <li>水源头 → {@link Blocks#PACKED_ICE}（浮冰）；</li>
 *   <li>熔岩源头 → {@link Blocks#OBSIDIAN}（黑曜石）；</li>
 *   <li>流动水 / 流动熔岩 → {@link Blocks#AIR}（直接清除）。</li>
 * </ul>
 */
public final class ActiveMinerSolidifier {

  private ActiveMinerSolidifier() {}

  public static boolean isSolidifiableFluid(BlockState state) {
    if (!(state.getBlock() instanceof LiquidBlock)) {
      return false;
    }
    FluidState fluidState = state.getFluidState();
    return fluidState.is(FluidTags.WATER) || fluidState.is(FluidTags.LAVA);
  }

  public static BlockState resolveResult(BlockState state) {
    FluidState fluidState = state.getFluidState();
    if (!fluidState.isSource()) {
      return Blocks.AIR.defaultBlockState();
    }
    if (fluidState.is(FluidTags.LAVA)) {
      return Blocks.OBSIDIAN.defaultBlockState();
    }
    if (fluidState.is(FluidTags.WATER)) {
      return Blocks.PACKED_ICE.defaultBlockState();
    }
    return Blocks.AIR.defaultBlockState();
  }
}
