/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.reactor;

import aestastel.coraconic.common.block.multiblock.MultiblockBlankPortBlock;
import aestastel.coraconic.common.block.multiblock.MultiblockPortBlock;
import aestastel.coraconic.common.block.reactor.ReactorControlRodBlock;
import aestastel.coraconic.common.block.reactor.ResonanceReactorCasingBlock;
import aestastel.coraconic.common.block.reactor.ResonanceReactorControllerBlock;
import aestastel.coraconic.common.block.reactor.ResonanceReactorGlassBlock;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * 共振热核反应堆拓扑定义：
 *
 * <ul>
 *   <li>标准阶：固定 5×5×5 外框（3×3×3 内腔，{@link #STANDARD_BOUNDS}）；</li>
 *   <li>高级阶：支持任意 {@code 5~13 × 5~13 × 5~13} 内腔组合（外框 {@code 7~15 × 7~15 × 7~15}），
 *       主核可置于前墙任意非棱边位置，自动向内探测封闭外壳边界。</li>
 * </ul>
 */
public final class ResonanceReactorStructure {

  public static final int SIZE = 5;
  public static final int MAX_FUEL_COLUMNS = 9;
  public static final int FUEL_COLUMN_HEIGHT = 3;

  public static final ReactorBounds STANDARD_BOUNDS = new ReactorBounds(
    -2,
    2,
    -2,
    2,
    0,
    4
  );
  public static final ReactorBounds DEFAULT_ADVANCED_BOUNDS = new ReactorBounds(
    -3,
    3,
    -3,
    3,
    0,
    6
  );

  public enum SlotKind {
    CONTROLLER,
    EDGE_CASING,
    WALL_INTERIOR,
    TOP_CAP,
    CORE_INTERIOR
  }

  public record ReactorBounds(
    int minDx,
    int maxDx,
    int minDy,
    int maxDy,
    int minDz,
    int maxDz
  ) {
    public int innerW() {
      return this.maxDx - this.minDx - 1;
    }

    public int innerH() {
      return this.maxDy - this.minDy - 1;
    }

    public int innerD() {
      return this.maxDz - this.minDz - 1;
    }

    public int interiorVolume() {
      return innerW() * innerH() * innerD();
    }

    public int maxFuelColumns() {
      return innerW() * innerD();
    }
  }

  public record BoundsDiscovery(
    boolean valid,
    @Nullable ReactorBounds bounds,
    @Nullable BlockPos failPos,
    String failureKey
  ) {}

  public record StructureSlot(
    int dx,
    int dy,
    int dz,
    SlotKind kind,
    BlockPos offset
  ) {}

  private ResonanceReactorStructure() {}

  /**
   * 判断方块是否属于反应堆外包络边界（屏蔽壳、屏蔽玻璃、端口或主核/控制棒顶盖）。
   */
  public static boolean isShellWallBlock(BlockState state) {
    Block block = state.getBlock();
    return (
      block instanceof ResonanceReactorCasingBlock ||
      block instanceof ResonanceReactorGlassBlock ||
      block instanceof MultiblockBlankPortBlock ||
      block instanceof MultiblockPortBlock ||
      block instanceof ResonanceReactorControllerBlock ||
      block instanceof ReactorControlRodBlock
    );
  }

  /**
   * 根据反应堆等级探测外框相对坐标范围；标准阶直接返回固定 5×5×5 包络。
   */
  public static BoundsDiscovery discoverBounds(
    Level level,
    BlockPos controllerPos,
    Direction controllerFacing,
    ResonanceReactorTier tier
  ) {
    if (tier == ResonanceReactorTier.STANDARD) {
      return new BoundsDiscovery(true, STANDARD_BOUNDS, null, "");
    }

    Direction horizontal = controllerFacing.getAxis().isHorizontal()
      ? controllerFacing
      : Direction.NORTH;
    Direction inward = horizontal.getOpposite();
    Direction right = horizontal.getClockWise();
    Direction left = horizontal.getCounterClockWise();

    BlockPos firstInterior = controllerPos.relative(inward);
    if (!level.isLoaded(firstInterior)) {
      return new BoundsDiscovery(
        false,
        null,
        firstInterior,
        "gui.coraconic.resonance_reactor.error.unloaded"
      );
    }
    if (isShellWallBlock(level.getBlockState(firstInterior))) {
      return new BoundsDiscovery(
        false,
        null,
        firstInterior,
        "gui.coraconic.resonance_reactor.error.invalid_advanced_bounds"
      );
    }

    int maxRay = tier.maxInnerSize() + 1;
    RayResult leftHit = castRayToShell(level, firstInterior, left, maxRay);
    if (leftHit.unloaded) {
      return new BoundsDiscovery(
        false,
        null,
        leftHit.pos,
        "gui.coraconic.resonance_reactor.error.unloaded"
      );
    }
    RayResult rightHit = castRayToShell(level, firstInterior, right, maxRay);
    if (rightHit.unloaded) {
      return new BoundsDiscovery(
        false,
        null,
        rightHit.pos,
        "gui.coraconic.resonance_reactor.error.unloaded"
      );
    }
    RayResult downHit = castRayToShell(
      level,
      firstInterior,
      Direction.DOWN,
      maxRay
    );
    if (downHit.unloaded) {
      return new BoundsDiscovery(
        false,
        null,
        downHit.pos,
        "gui.coraconic.resonance_reactor.error.unloaded"
      );
    }
    RayResult upHit = castRayToShell(
      level,
      firstInterior,
      Direction.UP,
      maxRay
    );
    if (upHit.unloaded) {
      return new BoundsDiscovery(
        false,
        null,
        upHit.pos,
        "gui.coraconic.resonance_reactor.error.unloaded"
      );
    }
    RayResult inwardHit = castRayToShell(level, firstInterior, inward, maxRay);
    if (inwardHit.unloaded) {
      return new BoundsDiscovery(
        false,
        null,
        inwardHit.pos,
        "gui.coraconic.resonance_reactor.error.unloaded"
      );
    }

    if (
      leftHit.interiorSteps < 0 ||
      rightHit.interiorSteps < 0 ||
      downHit.interiorSteps < 0 ||
      upHit.interiorSteps < 0 ||
      inwardHit.interiorSteps < 0
    ) {
      return new BoundsDiscovery(
        false,
        null,
        controllerPos,
        "gui.coraconic.resonance_reactor.error.invalid_advanced_bounds"
      );
    }

    int minDx = -(leftHit.interiorSteps + 1);
    int maxDx = rightHit.interiorSteps + 1;
    int minDy = -(downHit.interiorSteps + 1);
    int maxDy = upHit.interiorSteps + 1;
    int minDz = 0;
    int maxDz = inwardHit.interiorSteps + 2;

    ReactorBounds bounds = new ReactorBounds(
      minDx,
      maxDx,
      minDy,
      maxDy,
      minDz,
      maxDz
    );
    if (
      bounds.innerW() < tier.minInnerSize() ||
      bounds.innerW() > tier.maxInnerSize() ||
      bounds.innerH() < tier.minInnerSize() ||
      bounds.innerH() > tier.maxInnerSize() ||
      bounds.innerD() < tier.minInnerSize() ||
      bounds.innerD() > tier.maxInnerSize()
    ) {
      return new BoundsDiscovery(
        false,
        null,
        controllerPos,
        "gui.coraconic.resonance_reactor.error.invalid_advanced_bounds"
      );
    }

    return new BoundsDiscovery(true, bounds, null, "");
  }

  private record RayResult(
    int interiorSteps,
    boolean unloaded,
    @Nullable BlockPos pos
  ) {}

  private static RayResult castRayToShell(
    Level level,
    BlockPos start,
    Direction dir,
    int maxSteps
  ) {
    for (int dist = 1; dist <= maxSteps; dist++) {
      BlockPos p = start.relative(dir, dist);
      if (!level.isLoaded(p)) {
        return new RayResult(-1, true, p);
      }
      if (isShellWallBlock(level.getBlockState(p))) {
        return new RayResult(dist - 1, false, p);
      }
    }
    return new RayResult(-1, false, null);
  }

  /**
   * 计算给定主核朝向（正面面向玩家的方向）下的全部 125 个 5×5×5 标准结构槽位。
   */
  public static List<StructureSlot> slotsFor(Direction controllerFacing) {
    return slotsFor(controllerFacing, STANDARD_BOUNDS);
  }

  /**
   * 计算给定主核朝向与外框局部包络范围下的全部结构槽位。
   */
  public static List<StructureSlot> slotsFor(
    Direction controllerFacing,
    ReactorBounds bounds
  ) {
    Direction horizontal = controllerFacing.getAxis().isHorizontal()
      ? controllerFacing
      : Direction.NORTH;
    Direction inward = horizontal.getOpposite();
    Direction right = horizontal.getClockWise();

    int cap =
      (bounds.maxDx() - bounds.minDx() + 1) *
      (bounds.maxDy() - bounds.minDy() + 1) *
      (bounds.maxDz() - bounds.minDz() + 1);
    List<StructureSlot> list = new ArrayList<>(cap);
    for (int dy = bounds.minDy(); dy <= bounds.maxDy(); dy++) {
      for (int dz = bounds.minDz(); dz <= bounds.maxDz(); dz++) {
        for (int dx = bounds.minDx(); dx <= bounds.maxDx(); dx++) {
          BlockPos offset = BlockPos.ZERO
            .relative(right, dx)
            .relative(inward, dz)
            .above(dy);
          SlotKind kind = classify(dx, dy, dz, bounds);
          list.add(new StructureSlot(dx, dy, dz, kind, offset.immutable()));
        }
      }
    }
    return Collections.unmodifiableList(list);
  }

  public static SlotKind classify(int dx, int dy, int dz) {
    return classify(dx, dy, dz, STANDARD_BOUNDS);
  }

  public static SlotKind classify(
    int dx,
    int dy,
    int dz,
    ReactorBounds bounds
  ) {
    if (dx == 0 && dy == 0 && dz == 0) {
      return SlotKind.CONTROLLER;
    }
    int boundaryCount =
      (dx == bounds.minDx() || dx == bounds.maxDx() ? 1 : 0) +
      (dy == bounds.minDy() || dy == bounds.maxDy() ? 1 : 0) +
      (dz == bounds.minDz() || dz == bounds.maxDz() ? 1 : 0);
    if (boundaryCount >= 2) {
      return SlotKind.EDGE_CASING;
    }
    if (boundaryCount == 1) {
      if (dy == bounds.maxDy()) {
        return SlotKind.TOP_CAP;
      }
      return SlotKind.WALL_INTERIOR;
    }
    return SlotKind.CORE_INTERIOR;
  }

  /**
   * 将相对主核的局部坐标 {@code (dx, dy, dz)} 转换为世界坐标。
   */
  public static BlockPos worldPos(
    BlockPos controllerPos,
    Direction controllerFacing,
    int dx,
    int dy,
    int dz
  ) {
    Direction horizontal = controllerFacing.getAxis().isHorizontal()
      ? controllerFacing
      : Direction.NORTH;
    Direction inward = horizontal.getOpposite();
    Direction right = horizontal.getClockWise();
    return controllerPos
      .relative(right, dx)
      .relative(inward, dz)
      .above(dy);
  }

  /**
   * 将局部内腔坐标（{@code ix, iz ∈ [-1..1]}）与主核朝向转换为对应的世界坐标（用于 5×5×5 标准结构）。
   */
  public static BlockPos interiorPos(
    BlockPos controllerPos,
    Direction controllerFacing,
    int ix,
    int dy,
    int iz
  ) {
    return worldPos(controllerPos, controllerFacing, ix, dy, iz + 2);
  }
}
