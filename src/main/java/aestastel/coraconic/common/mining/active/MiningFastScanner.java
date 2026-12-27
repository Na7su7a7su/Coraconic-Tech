/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.mining.active;

import java.util.function.BiPredicate;
import java.util.function.LongConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;

/**
 * 主动采矿机与区块破坏器共用高速分帧扫描器：
 * <ul>
 *   <li>整段空子区块快跳：利用 {@link LevelChunkSection#hasOnlyAir()} 一次性跳过整层 16 格高全空子区块（天空/虚空/大型洞穴）；</li>
 *   <li>区块内按 16 格 X 线段直接读取 {@link LevelChunkSection#getBlockState(int, int, int)}，避免逐格哈希查表；</li>
 *   <li>空方块独立高速预算（{@link #MAX_AIR_SKIPS_PER_TICK}），使稀疏空气层不再挤占有效方块扫描配额；</li>
 *   <li>边界升级激活时自动校验外围 1 格所在子区块，确保跨区块海墙/流体绝不漏封。</li>
 * </ul>
 */
public final class MiningFastScanner {

  public static final int MAX_AIR_SKIPS_PER_TICK = 16_384;

  public static final class CursorState {

    public int x;
    public int y;
    public int z;
    public long scannedPositions;
    public boolean complete;

    public CursorState(
      int x,
      int y,
      int z,
      long scannedPositions,
      boolean complete
    ) {
      this.x = x;
      this.y = y;
      this.z = z;
      this.scannedPositions = scannedPositions;
      this.complete = complete;
    }
  }

  @FunctionalInterface
  public interface QueueBudget {
    boolean hasRoom();
  }

  private MiningFastScanner() {}

  public static void advance(
    ServerLevel level,
    CursorState cursorState,
    int minX,
    int maxX,
    int minY,
    int maxY,
    int minZ,
    int maxZ,
    int maxSolidChecks,
    boolean hasBoundary,
    QueueBudget queueBudget,
    BiPredicate<BlockPos, BlockState> targetMatcher,
    LongConsumer enqueueTarget
  ) {
    advance(
      level,
      cursorState,
      minX,
      maxX,
      minY,
      maxY,
      minZ,
      maxZ,
      maxSolidChecks,
      hasBoundary,
      Integer.MIN_VALUE,
      queueBudget,
      targetMatcher,
      enqueueTarget
    );
  }

  /**
   * 推进高速扫描游标；当 {@code y <= forceScanAirMaxY} 时不再跳过空气及全空子区块，而是逐格送入 {@code targetMatcher} 判定。
   */
  public static void advance(
    ServerLevel level,
    CursorState cursorState,
    int minX,
    int maxX,
    int minY,
    int maxY,
    int minZ,
    int maxZ,
    int maxSolidChecks,
    boolean hasBoundary,
    int forceScanAirMaxY,
    QueueBudget queueBudget,
    BiPredicate<BlockPos, BlockState> targetMatcher,
    LongConsumer enqueueTarget
  ) {
    int solidChecks = 0;
    int airSkips = 0;
    long sliceArea = (long) (maxX - minX + 1) * (long) (maxZ - minZ + 1);
    BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

    while (
      !cursorState.complete &&
      queueBudget.hasRoom() &&
      solidChecks < maxSolidChecks &&
      airSkips < MAX_AIR_SKIPS_PER_TICK
    ) {
      // 1. 整带空子区块快跳：位于某 Y 层起点时，若整个水平范围内对应 16 格高子区块全为空空气，
      //    直接一次性跳过至该子区块底部（若存在强扫空气上界，则最多跳至 forceScanAirMaxY + 1）。
      if (
        cursorState.x == minX &&
        cursorState.z == minZ &&
        cursorState.y > forceScanAirMaxY
      ) {
        int bandBottomY = Math.max(minY, cursorState.y & ~15);
        int skipBottomY = forceScanAirMaxY >= minY
          ? Math.max(bandBottomY, forceScanAirMaxY + 1)
          : bandBottomY;
        int sectionIdx = level.getSectionIndex(cursorState.y);
        if (
          canSkipWholeSectionBand(
            level,
            minX,
            maxX,
            minY,
            maxY,
            minZ,
            maxZ,
            cursorState.y,
            bandBottomY,
            sectionIdx,
            hasBoundary
          )
        ) {
          int skippedLayers = cursorState.y - skipBottomY + 1;
          cursorState.scannedPositions += sliceArea * skippedLayers;
          cursorState.y = skipBottomY - 1;
          airSkips++;
          if (cursorState.y < minY) {
            cursorState.complete = true;
          }
          continue;
        }
      }

      // 2. 按区块内 16 格 X 线段直接访问 LevelChunkSection（每个 16 格线段只查一次区块）
      int cx = cursorState.x >> 4;
      int cz = cursorState.z >> 4;
      int segEndX = Math.min(maxX, (cx << 4) + 15);
      int segLen = segEndX - cursorState.x + 1;

      LevelChunk chunk = level.getChunkSource().getChunkNow(cx, cz);
      if (chunk == null) {
        cursorState.scannedPositions += segLen;
        airSkips += segLen;
        advancePastSegment(cursorState, segEndX, minX, maxX, minY, minZ, maxZ);
        continue;
      }

      int sectionIdx = chunk.getSectionIndex(cursorState.y);
      LevelChunkSection section = chunk.getSection(sectionIdx);
      boolean sectionEmpty = section.hasOnlyAir();
      boolean inspectAir = cursorState.y <= forceScanAirMaxY;

      // 2a. 若该子区块全为空、无需强扫空气且当前线段无需检测范围外边界，整段 16 格 O(1) 跳过
      boolean segOnOuterY = cursorState.y == minY || cursorState.y == maxY;
      boolean segOnOuterZ = cursorState.z == minZ || cursorState.z == maxZ;
      boolean segTouchesBoundary =
        hasBoundary &&
        (segOnOuterY ||
          segOnOuterZ ||
          cursorState.x == minX ||
          segEndX == maxX);

      if (sectionEmpty && !inspectAir && !segTouchesBoundary) {
        cursorState.scannedPositions += segLen;
        airSkips++;
        advancePastSegment(cursorState, segEndX, minX, maxX, minY, minZ, maxZ);
        continue;
      }

      // 2b. 子区块全为空、无需强扫空气但贴近外边界：仅需对贴边坐标执行边界封堵，跳过普通方块判定
      if (sectionEmpty && !inspectAir) {
        int y = cursorState.y;
        int z = cursorState.z;
        if (segOnOuterY || segOnOuterZ) {
          for (int x = cursorState.x; x <= segEndX; x++) {
            pos.set(x, y, z);
            MiningBoundarySealer.sealOutsideFluidsAdjacentTo(
              level,
              pos,
              minX,
              maxX,
              minY,
              maxY,
              minZ,
              maxZ
            );
          }
        } else {
          if (cursorState.x == minX) {
            pos.set(minX, y, z);
            MiningBoundarySealer.sealOutsideFluidsAdjacentTo(
              level,
              pos,
              minX,
              maxX,
              minY,
              maxY,
              minZ,
              maxZ
            );
          }
          if (segEndX == maxX) {
            pos.set(maxX, y, z);
            MiningBoundarySealer.sealOutsideFluidsAdjacentTo(
              level,
              pos,
              minX,
              maxX,
              minY,
              maxY,
              minZ,
              maxZ
            );
          }
        }
        cursorState.scannedPositions += segLen;
        airSkips += segLen;
        advancePastSegment(cursorState, segEndX, minX, maxX, minY, minZ, maxZ);
        continue;
      }

      // 2c. 非空子区块：直接按本地坐标读 Section 调色板，空方块走高速空气预算
      int localY = cursorState.y & 15;
      int localZ = cursorState.z & 15;
      int y = cursorState.y;
      int z = cursorState.z;

      while (
        cursorState.x <= segEndX &&
        queueBudget.hasRoom() &&
        solidChecks < maxSolidChecks &&
        airSkips < MAX_AIR_SKIPS_PER_TICK
      ) {
        int x = cursorState.x;
        cursorState.scannedPositions++;

        BlockState blockState = section.getBlockState(x & 15, localY, localZ);
        if (hasBoundary) {
          if (
            x == minX ||
            x == maxX ||
            z == minZ ||
            z == maxZ ||
            y == minY ||
            y == maxY
          ) {
            pos.set(x, y, z);
            MiningBoundarySealer.sealOutsideFluidsAdjacentTo(
              level,
              pos,
              minX,
              maxX,
              minY,
              maxY,
              minZ,
              maxZ
            );
          }
        }

        if (blockState.isAir() && !inspectAir) {
          airSkips++;
        } else {
          solidChecks++;
          pos.set(x, y, z);
          if (targetMatcher.test(pos, blockState)) {
            enqueueTarget.accept(pos.asLong());
          }
        }

        cursorState.x++;
      }

      if (cursorState.x > maxX) {
        cursorState.x = minX;
        cursorState.z++;
        if (cursorState.z > maxZ) {
          cursorState.z = minZ;
          cursorState.y--;
          if (cursorState.y < minY) {
            cursorState.complete = true;
          }
        }
      }
    }
  }

  private static boolean canSkipWholeSectionBand(
    ServerLevel level,
    int minX,
    int maxX,
    int minY,
    int maxY,
    int minZ,
    int maxZ,
    int bandTopY,
    int bandBottomY,
    int sectionIdx,
    boolean hasBoundary
  ) {
    if (sectionIdx < 0 || sectionIdx >= level.getSectionsCount()) {
      return false;
    }

    int checkMinChunkX = (hasBoundary ? minX - 1 : minX) >> 4;
    int checkMaxChunkX = (hasBoundary ? maxX + 1 : maxX) >> 4;
    int checkMinChunkZ = (hasBoundary ? minZ - 1 : minZ) >> 4;
    int checkMaxChunkZ = (hasBoundary ? maxZ + 1 : maxZ) >> 4;

    if (
      !allChunkSectionsOnlyAir(
        level,
        checkMinChunkX,
        checkMaxChunkX,
        checkMinChunkZ,
        checkMaxChunkZ,
        sectionIdx
      )
    ) {
      return false;
    }

    // 开启边界升级且位于范围顶面或底面时，需同步确认上下相邻子区块同样为空，避免漏封顶/底流体
    if (hasBoundary) {
      if (bandTopY == maxY && maxY + 1 < level.getMaxBuildHeight()) {
        int aboveIdx = level.getSectionIndex(maxY + 1);
        if (
          !allChunkSectionsOnlyAir(
            level,
            minX >> 4,
            maxX >> 4,
            minZ >> 4,
            maxZ >> 4,
            aboveIdx
          )
        ) {
          return false;
        }
      }
      if (bandBottomY == minY && minY - 1 >= level.getMinBuildHeight()) {
        int belowIdx = level.getSectionIndex(minY - 1);
        if (
          !allChunkSectionsOnlyAir(
            level,
            minX >> 4,
            maxX >> 4,
            minZ >> 4,
            maxZ >> 4,
            belowIdx
          )
        ) {
          return false;
        }
      }
    }

    return true;
  }

  private static boolean allChunkSectionsOnlyAir(
    ServerLevel level,
    int minChunkX,
    int maxChunkX,
    int minChunkZ,
    int maxChunkZ,
    int sectionIdx
  ) {
    if (sectionIdx < 0 || sectionIdx >= level.getSectionsCount()) {
      return true;
    }
    for (int cx = minChunkX; cx <= maxChunkX; cx++) {
      for (int cz = minChunkZ; cz <= maxChunkZ; cz++) {
        LevelChunk chunk = level.getChunkSource().getChunkNow(cx, cz);
        if (chunk == null || !chunk.getSection(sectionIdx).hasOnlyAir()) {
          return false;
        }
      }
    }
    return true;
  }

  private static void advancePastSegment(
    CursorState cursorState,
    int segEndX,
    int minX,
    int maxX,
    int minY,
    int minZ,
    int maxZ
  ) {
    cursorState.x = segEndX + 1;
    if (cursorState.x > maxX) {
      cursorState.x = minX;
      cursorState.z++;
      if (cursorState.z > maxZ) {
        cursorState.z = minZ;
        cursorState.y--;
        if (cursorState.y < minY) {
          cursorState.complete = true;
        }
      }
    }
  }
}
