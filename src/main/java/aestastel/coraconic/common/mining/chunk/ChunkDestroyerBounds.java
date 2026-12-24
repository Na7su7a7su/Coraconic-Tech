/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.mining.chunk;

import net.minecraft.core.BlockPos;

/**
 * 区块破坏器以机器所在区块为中心的 X/Z 正负区块范围（纵贯整个世界高度，不区分 Y 坐标）。
 */
public record ChunkDestroyerBounds(
  int minChunkX,
  int maxChunkX,
  int minChunkZ,
  int maxChunkZ,
  int minY,
  int maxY
) {
  public static final int MIN_EXTENT = 0;
  public static final int MAX_EXTENT = 8;

  public static int clampExtent(int value) {
    return Math.max(MIN_EXTENT, Math.min(MAX_EXTENT, value));
  }

  /**
   * 以机器主核所在区块为中心，分别向 {@code -X / +X / -Z / +Z} 扩展指定区块数，
   * 纵向固定覆盖整区块全高度 {@code [worldMinY, worldMaxY]}。
   */
  public static ChunkDestroyerBounds compute(
    BlockPos masterPos,
    int negX,
    int posX,
    int negZ,
    int posZ,
    int worldMinY,
    int worldMaxY
  ) {
    int centerChunkX = masterPos.getX() >> 4;
    int centerChunkZ = masterPos.getZ() >> 4;
    int nx = clampExtent(negX);
    int px = clampExtent(posX);
    int nz = clampExtent(negZ);
    int pz = clampExtent(posZ);
    int loY = Math.min(worldMinY, worldMaxY);
    int hiY = Math.max(worldMinY, worldMaxY);
    return new ChunkDestroyerBounds(
      centerChunkX - nx,
      centerChunkX + px,
      centerChunkZ - nz,
      centerChunkZ + pz,
      loY,
      hiY
    );
  }

  public int minBlockX() {
    return this.minChunkX << 4;
  }

  public int maxBlockX() {
    return (this.maxChunkX << 4) + 15;
  }

  public int minBlockZ() {
    return this.minChunkZ << 4;
  }

  public int maxBlockZ() {
    return (this.maxChunkZ << 4) + 15;
  }

  public int chunkCountX() {
    return this.maxChunkX - this.minChunkX + 1;
  }

  public int chunkCountZ() {
    return this.maxChunkZ - this.minChunkZ + 1;
  }

  public int totalChunks() {
    return chunkCountX() * chunkCountZ();
  }

  public long totalPositions() {
    long wx = (long) maxBlockX() - (long) minBlockX() + 1L;
    long wz = (long) maxBlockZ() - (long) minBlockZ() + 1L;
    long h = (long) this.maxY - (long) this.minY + 1L;
    return Math.max(1L, wx * wz * h);
  }
}
