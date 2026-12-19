/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.mining.active;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

/**
 * 主动采矿机 {@code 3×2×3} 单实体多方块几何映射表。
 *
 * <p>主核位于局部坐标 {@code (0, 0, 0)}（底层前中），局部 {@code x ∈ [-1, 1]}，
 * {@code y ∈ [0, 1]}，{@code z ∈ [0, 2]}（{@code z=0} 为正面 {@code facing}，
 * {@code z=2} 为背面）。其余 17 格由固定索引 {@code 0..16} 静态映射至角色与偏移。
 */
public final class ActiveMinerStructure {

  public static final int PART_COUNT = 17;
  private static final double MULTIBLOCK_REACH_SQR = 64.0D;

  public record PartDefinition(
    int index,
    int localX,
    int localY,
    int localZ,
    ActiveMinerPartRole role
  ) {}

  private static final List<PartDefinition> PARTS;

  static {
    List<PartDefinition> list = new ArrayList<>(PART_COUNT);
    int idx = 0;
    for (int ly = 0; ly <= 1; ly++) {
      for (int lz = 0; lz <= 2; lz++) {
        for (int lx = -1; lx <= 1; lx++) {
          if (lx == 0 && ly == 0 && lz == 0) {
            continue;
          }
          ActiveMinerPartRole role = resolveRole(lx, ly, lz);
          list.add(new PartDefinition(idx++, lx, ly, lz, role));
        }
      }
    }
    PARTS = Collections.unmodifiableList(list);
  }

  private ActiveMinerStructure() {}

  private static ActiveMinerPartRole resolveRole(int lx, int ly, int lz) {
    if (ly == 0 && lz == 1 && (lx == -1 || lx == 1)) {
      return ActiveMinerPartRole.ENERGY_PORT;
    }
    if ((lx == 0 && ly == 0 && lz == 2) || (lx == 0 && ly == 1 && lz == 1)) {
      return ActiveMinerPartRole.ITEM_PORT;
    }
    return ActiveMinerPartRole.GENERIC;
  }

  public static List<PartDefinition> parts() {
    return PARTS;
  }

  public static PartDefinition part(int index) {
    if (index < 0 || index >= PART_COUNT) {
      throw new IndexOutOfBoundsException("Invalid ActiveMiner part index: " + index);
    }
    return PARTS.get(index);
  }

  public static BlockPos toWorldPos(
    BlockPos masterPos,
    Direction facing,
    int lx,
    int ly,
    int lz
  ) {
    return masterPos
      .relative(facing.getClockWise(), lx)
      .above(ly)
      .relative(facing.getOpposite(), lz);
  }

  public static BlockPos partWorldPos(
    BlockPos masterPos,
    Direction facing,
    int partIndex
  ) {
    PartDefinition def = part(partIndex);
    return toWorldPos(masterPos, facing, def.localX(), def.localY(), def.localZ());
  }

  public static BlockPos masterPosFromPart(
    BlockPos partPos,
    Direction facing,
    int partIndex
  ) {
    PartDefinition def = part(partIndex);
    return partPos
      .relative(facing.getClockWise(), -def.localX())
      .below(def.localY())
      .relative(facing.getOpposite(), -def.localZ());
  }

  public static BlockPos structureCenter(BlockPos masterPos, Direction facing) {
    return toWorldPos(masterPos, facing, 0, 0, 1);
  }

  /**
   * 判断指定占位格的某世界方向是否属于 {@code 3×2×3} 多方块的外露面（而非内部邻接面）。
   */
  public static boolean isExposedFace(
    Direction facing,
    int partIndex,
    @Nullable Direction worldSide
  ) {
    if (worldSide == null) {
      return false;
    }
    PartDefinition def = part(partIndex);
    int nx = def.localX();
    int ny = def.localY();
    int nz = def.localZ();
    if (worldSide == Direction.UP) {
      ny += 1;
    } else if (worldSide == Direction.DOWN) {
      ny -= 1;
    } else if (worldSide == facing) {
      nz -= 1;
    } else if (worldSide == facing.getOpposite()) {
      nz += 1;
    } else if (worldSide == facing.getClockWise()) {
      nx += 1;
    } else if (worldSide == facing.getCounterClockWise()) {
      nx -= 1;
    }
    return nx < -1 || nx > 1 || ny < 0 || ny > 1 || nz < 0 || nz > 2;
  }

  public static List<BlockPos> allPositions(BlockPos masterPos, Direction facing) {
    List<BlockPos> positions = new ArrayList<>(PART_COUNT + 1);
    positions.add(masterPos);
    for (PartDefinition def : PARTS) {
      positions.add(toWorldPos(masterPos, facing, def.localX(), def.localY(), def.localZ()));
    }
    return positions;
  }

  public static List<BlockPos> itemPortPositions(BlockPos masterPos, Direction facing) {
    List<BlockPos> ports = new ArrayList<>(2);
    for (PartDefinition def : PARTS) {
      if (def.role() == ActiveMinerPartRole.ITEM_PORT) {
        ports.add(toWorldPos(masterPos, facing, def.localX(), def.localY(), def.localZ()));
      }
    }
    return ports;
  }

  public static boolean canPlace(
    Level level,
    BlockPos masterPos,
    Direction facing,
    @Nullable BlockPlaceContext context,
    Set<BlockPos> ignoredPositions
  ) {
    for (BlockPos target : allPositions(masterPos, facing)) {
      if (
        level.isOutsideBuildHeight(target) ||
        !level.getWorldBorder().isWithinBounds(target)
      ) {
        return false;
      }
      if (ignoredPositions.contains(target)) {
        continue;
      }
      BlockState existing = level.getBlockState(target);
      boolean replaceable = context != null
        ? existing.canBeReplaced(context)
        : existing.canBeReplaced();
      if (!replaceable) {
        return false;
      }
    }
    return true;
  }

  public static AABB multiblockAABB(BlockPos masterPos, Direction facing) {
    int minX = masterPos.getX();
    int minY = masterPos.getY();
    int minZ = masterPos.getZ();
    int maxX = minX;
    int maxY = minY;
    int maxZ = minZ;
    for (PartDefinition def : PARTS) {
      BlockPos p = toWorldPos(masterPos, facing, def.localX(), def.localY(), def.localZ());
      minX = Math.min(minX, p.getX());
      minY = Math.min(minY, p.getY());
      minZ = Math.min(minZ, p.getZ());
      maxX = Math.max(maxX, p.getX());
      maxY = Math.max(maxY, p.getY());
      maxZ = Math.max(maxZ, p.getZ());
    }
    return new AABB(minX, minY, minZ, maxX + 1.0D, maxY + 1.0D, maxZ + 1.0D);
  }

  public static boolean isWithinReach(
    BlockPos masterPos,
    Direction facing,
    Player player
  ) {
    AABB box = multiblockAABB(masterPos, facing);
    return box.distanceToSqr(player.getEyePosition()) <= MULTIBLOCK_REACH_SQR;
  }
}
