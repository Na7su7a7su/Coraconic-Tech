/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.mining.active;

import aestastel.coraconic.common.block.ModBlocks;
import aestastel.coraconic.common.block.mining.RangeBoundaryBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BucketPickup;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/**
 * 主动采矿机与区块破坏器「边界升级」公共封堵工具：
 * <ul>
 *   <li>检测到挖掘范围外 1 格为纯流体/可替换流体方块时，在该处生成不含水的 {@link RangeBoundaryBlock}（范围边界）；</li>
 *   <li>检测到范围外 1 格为可排液的含流体方块（如含水箱子、含水台阶、实现 {@link BucketPickup} 的模组方块）时，
 *       移除其中流体并完整保留原方块及其方块实体数据；</li>
 *   <li>检测到范围外 1 格为固有含流体且无法排干的非方块实体方块（如海带 {@code kelp}/{@code kelp_plant}、
 *       气泡柱、高海草或模组水下植物）时，替换为范围边界方块以彻底阻止流体涌入。</li>
 * </ul>
 */
public final class MiningBoundarySealer {

  private MiningBoundarySealer() {}

  /**
   * 判断方块是否为应直接替换为范围边界的纯流体/可替换流体方块。
   */
  public static boolean isSealableFluid(BlockState state) {
    if (state.getFluidState().isEmpty()) {
      return false;
    }
    return state.canBeReplaced() || state.getBlock() instanceof LiquidBlock;
  }

  /**
   * 若 {@code innerPos} 位于挖掘边界盒 {@code [minX..maxX]×[minY..maxY]×[minZ..maxZ]} 的外表面上，
   * 检查其朝向范围外 1 格的邻接位置；凡检测到流体则封堵或清除含流体方块中的流体。
   */
  public static void sealOutsideFluidsAdjacentTo(
    ServerLevel level,
    BlockPos innerPos,
    int minX,
    int maxX,
    int minY,
    int maxY,
    int minZ,
    int maxZ
  ) {
    int x = innerPos.getX();
    int y = innerPos.getY();
    int z = innerPos.getZ();

    if (x == minX) {
      trySeal(level, innerPos.west());
    }
    if (x == maxX) {
      trySeal(level, innerPos.east());
    }
    if (z == minZ) {
      trySeal(level, innerPos.north());
    }
    if (z == maxZ) {
      trySeal(level, innerPos.south());
    }
    if (y == minY) {
      trySeal(level, innerPos.below());
    }
    if (y == maxY) {
      trySeal(level, innerPos.above());
    }
  }

  private static void trySeal(ServerLevel level, BlockPos outsidePos) {
    if (level.isOutsideBuildHeight(outsidePos) || !level.isLoaded(outsidePos)) {
      return;
    }
    BlockState outsideState = level.getBlockState(outsidePos);
    if (outsideState.getFluidState().isEmpty()) {
      return;
    }

    // 1. 纯流体或可替换流体方块（水、熔岩、模组流体、海草等）→ 直接替换为范围边界
    if (isSealableFluid(outsideState)) {
      placeRangeBoundary(level, outsidePos);
      return;
    }

    // 2. 含水属性方块（箱子、楼梯、台阶、告示牌等）→ 清除 WATERLOGGED，完整保留方块与 BlockEntity 数据
    if (
      outsideState.hasProperty(BlockStateProperties.WATERLOGGED) &&
      outsideState.getValue(BlockStateProperties.WATERLOGGED)
    ) {
      level.setBlock(
        outsidePos,
        outsideState.setValue(BlockStateProperties.WATERLOGGED, false),
        Block.UPDATE_ALL
      );
      return;
    }

    // 3. 实现了 BucketPickup 的方块（如模组含流体方块或气泡柱）→ 尝试原生排液
    if (outsideState.getBlock() instanceof BucketPickup pickup) {
      pickup.pickupBlock(null, level, outsidePos, outsideState);
      BlockState afterPickup = level.getBlockState(outsidePos);
      if (afterPickup.isAir()) {
        placeRangeBoundary(level, outsidePos);
        return;
      }
      if (afterPickup.getFluidState().isEmpty()) {
        return;
      }
    }

    // 4. 固有含流体且无法脱离水体存在的非实体方块（如海带 kelp/kelp_plant、模组水下植物）：
    //    既无 WATERLOGGED 属性也未实现 BucketPickup，替换为范围边界方块（排除带方块实体的方块）
    BlockState current = level.getBlockState(outsidePos);
    if (
      !current.getFluidState().isEmpty() &&
      !current.hasBlockEntity() &&
      level.getBlockEntity(outsidePos) == null
    ) {
      placeRangeBoundary(level, outsidePos);
    }
  }

  private static void placeRangeBoundary(ServerLevel level, BlockPos pos) {
    RangeBoundaryBlock boundaryBlock =
      (RangeBoundaryBlock) ModBlocks.RANGE_BOUNDARY.get();
    BlockState placed = boundaryBlock.stateForWorld(level, pos);
    level.setBlock(pos, placed, Block.UPDATE_ALL);
  }
}
