/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.fusion;

import aestastel.coraconic.common.block.ModBlocks;
import aestastel.coraconic.common.block.multiblock.MultiblockPortBlock;
import aestastel.coraconic.common.multiblock.MultiblockPortType;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 11×11×11 高能中微子奇点聚变堆三轴八边形悬浮磁约束结构定义与校验器。
 *
 * <p>以结构中心为 {@code (0, 0, 0)}（局部坐标 {@code dx, dy, dz ∈ [-5, +5]}）：
 * <ul>
 *   <li>聚变主控台位于前侧赤道中点 {@code (0, 0, -5)}；</li>
 *   <li>奇点聚焦底座位于底面正中 {@code (0, -5, 0)}；</li>
 *   <li>4 座相位注入炮对称位于赤道四角 {@code (±3, 0, ±3)}；</li>
 *   <li>3 条正交八边形磁约束环（赤道环 + 纵/横立环）构成 11×11×11 悬浮笼架，斜切边为超导聚变线圈，赤道平直边支持替换为多方块端口。</li>
 * </ul>
 */
public final class SingularityReactorStructure {

  public static final int RADIUS = 5;

  public enum SlotKind {
    CONTROLLER,
    FOCAL_PEDESTAL,
    PHASE_INJECTOR,
    FUSION_COIL,
    RING,
    RING_OR_PORT
  }

  public record StructureSlot(int dx, int dy, int dz, SlotKind kind) {
    public BlockPos toWorld(BlockPos controllerPos, Direction facing) {
      return SingularityReactorStructure.toWorld(
        controllerPos,
        facing,
        this.dx,
        this.dy,
        this.dz
      );
    }
  }

  public record ValidationResult(
    boolean valid,
    List<BlockPos> boundPorts,
    int highFluxPortCount,
    int fluidInputPortCount,
    int itemInputPortCount,
    String errorKey
  ) {
    public static ValidationResult invalid(String errorKey) {
      return new ValidationResult(false, List.of(), 0, 0, 0, errorKey);
    }
  }

  private static final List<StructureSlot> SLOTS;

  static {
    Map<BlockPos, SlotKind> map = new LinkedHashMap<>();

    // 1. 固定核心锚点
    map.put(new BlockPos(0, 0, -RADIUS), SlotKind.CONTROLLER);
    map.put(new BlockPos(0, -RADIUS, 0), SlotKind.FOCAL_PEDESTAL);

    // 2. 四角相位注入炮（赤道面内侧指向奇点球心）
    map.put(new BlockPos(3, 0, 3), SlotKind.PHASE_INJECTOR);
    map.put(new BlockPos(-3, 0, 3), SlotKind.PHASE_INJECTOR);
    map.put(new BlockPos(3, 0, -3), SlotKind.PHASE_INJECTOR);
    map.put(new BlockPos(-3, 0, -3), SlotKind.PHASE_INJECTOR);

    // 3. 水平赤道八边形磁约束环（dy = 0）：平直边支持端口，斜切边为超导聚变线圈
    for (int dx = -RADIUS; dx <= RADIUS; dx++) {
      for (int dz = -RADIUS; dz <= RADIUS; dz++) {
        BlockPos key = new BlockPos(dx, 0, dz);
        if (map.containsKey(key)) {
          continue;
        }
        if (isOctagonFlat(dx, dz)) {
          map.put(key, SlotKind.RING_OR_PORT);
        } else if (isOctagonChamfer(dx, dz)) {
          map.put(key, SlotKind.FUSION_COIL);
        }
      }
    }

    // 4. 纵向前-后八边形立环（dx = 0）：平直边同样支持端口，斜切边为超导聚变线圈
    for (int dy = -RADIUS; dy <= RADIUS; dy++) {
      for (int dz = -RADIUS; dz <= RADIUS; dz++) {
        BlockPos key = new BlockPos(0, dy, dz);
        if (map.containsKey(key)) {
          continue;
        }
        if (isOctagonFlat(dy, dz)) {
          map.put(key, SlotKind.RING_OR_PORT);
        } else if (isOctagonChamfer(dy, dz)) {
          map.put(key, SlotKind.FUSION_COIL);
        }
      }
    }

    // 5. 横向左-右八边形立环（dz = 0）：平直边同样支持端口，斜切边为超导聚变线圈
    for (int dx = -RADIUS; dx <= RADIUS; dx++) {
      for (int dy = -RADIUS; dy <= RADIUS; dy++) {
        BlockPos key = new BlockPos(dx, dy, 0);
        if (map.containsKey(key)) {
          continue;
        }
        if (isOctagonFlat(dx, dy)) {
          map.put(key, SlotKind.RING_OR_PORT);
        } else if (isOctagonChamfer(dx, dy)) {
          map.put(key, SlotKind.FUSION_COIL);
        }
      }
    }

    List<StructureSlot> list = new ArrayList<>(map.size());
    for (Map.Entry<BlockPos, SlotKind> entry : map.entrySet()) {
      BlockPos p = entry.getKey();
      list.add(new StructureSlot(p.getX(), p.getY(), p.getZ(), entry.getValue()));
    }
    SLOTS = Collections.unmodifiableList(list);
  }

  private SingularityReactorStructure() {}

  private static boolean isOctagonFlat(int a, int b) {
    int aa = Math.abs(a);
    int bb = Math.abs(b);
    return (aa == RADIUS && bb <= 2) || (bb == RADIUS && aa <= 2);
  }

  private static boolean isOctagonChamfer(int a, int b) {
    int aa = Math.abs(a);
    int bb = Math.abs(b);
    return (aa == 4 && bb == 3) || (aa == 3 && bb == 4);
  }

  public static List<StructureSlot> slots() {
    return SLOTS;
  }

  public static BlockPos toWorld(
    BlockPos controllerPos,
    Direction facing,
    int dx,
    int dy,
    int dz
  ) {
    Direction back = facing.getOpposite();
    Direction right = facing.getClockWise();
    int rz = dz + RADIUS;
    return controllerPos.relative(right, dx).above(dy).relative(back, rz);
  }

  public static BlockPos centerPos(BlockPos controllerPos, Direction facing) {
    return toWorld(controllerPos, facing, 0, 0, 0);
  }

  public static boolean isAcceptedPort(BlockState state) {
    if (!(state.getBlock() instanceof MultiblockPortBlock portBlock)) {
      return false;
    }
    MultiblockPortType type = portBlock.getPortType();
    return (
      type == MultiblockPortType.HIGH_FLUX_ENERGY ||
      type == MultiblockPortType.ENERGY_INPUT ||
      type == MultiblockPortType.ENERGY_OUTPUT ||
      type == MultiblockPortType.FLUID_INPUT ||
      type == MultiblockPortType.ITEM_INPUT
    );
  }

  public static boolean matchesSlot(SlotKind kind, BlockState state) {
    return switch (kind) {
      case CONTROLLER -> state.is(
        ModBlocks.SINGULARITY_REACTOR_CONTROLLER.get()
      );
      case FOCAL_PEDESTAL -> state.is(
        ModBlocks.SINGULARITY_FOCAL_PEDESTAL.get()
      );
      case PHASE_INJECTOR -> state.is(ModBlocks.FUSION_PHASE_INJECTOR.get());
      case FUSION_COIL -> state.is(ModBlocks.SUPERCONDUCTING_FUSION_COIL.get());
      case RING -> state.is(ModBlocks.MAGNETIC_CONTAINMENT_RING.get());
      case RING_OR_PORT -> state.is(
        ModBlocks.MAGNETIC_CONTAINMENT_RING.get()
      ) ||
      isAcceptedPort(state);
    };
  }

  public static Block defaultBlockFor(SlotKind kind) {
    return switch (kind) {
      case CONTROLLER -> ModBlocks.SINGULARITY_REACTOR_CONTROLLER.get();
      case FOCAL_PEDESTAL -> ModBlocks.SINGULARITY_FOCAL_PEDESTAL.get();
      case PHASE_INJECTOR -> ModBlocks.FUSION_PHASE_INJECTOR.get();
      case FUSION_COIL -> ModBlocks.SUPERCONDUCTING_FUSION_COIL.get();
      case RING, RING_OR_PORT -> ModBlocks.MAGNETIC_CONTAINMENT_RING.get();
    };
  }

  public static ValidationResult validate(
    Level level,
    BlockPos controllerPos,
    Direction facing
  ) {
    List<BlockPos> boundPorts = new ArrayList<>();
    int highFluxCount = 0;
    int energyPortCount = 0;
    int fluidInputCount = 0;
    int itemInputCount = 0;

    for (StructureSlot slot : SLOTS) {
      BlockPos worldPos = slot.toWorld(controllerPos, facing);
      if (!level.isLoaded(worldPos)) {
        return ValidationResult.invalid(
          "gui.coraconic.singularity_reactor.error.unloaded"
        );
      }
      BlockState state = level.getBlockState(worldPos);
      if (!matchesSlot(slot.kind(), state)) {
        return ValidationResult.invalid(
          switch (slot.kind()) {
            case FOCAL_PEDESTAL -> "gui.coraconic.singularity_reactor.error.missing_pedestal";
            case PHASE_INJECTOR -> "gui.coraconic.singularity_reactor.error.missing_injector";
            case FUSION_COIL -> "gui.coraconic.singularity_reactor.error.missing_coil";
            default -> "gui.coraconic.singularity_reactor.error.missing_ring";
          }
        );
      }
      if (state.getBlock() instanceof MultiblockPortBlock portBlock) {
        boundPorts.add(worldPos.immutable());
        MultiblockPortType pt = portBlock.getPortType();
        if (pt == MultiblockPortType.HIGH_FLUX_ENERGY) {
          highFluxCount++;
          energyPortCount++;
        } else if (pt.isEnergy()) {
          energyPortCount++;
        } else if (pt == MultiblockPortType.FLUID_INPUT) {
          fluidInputCount++;
        } else if (pt == MultiblockPortType.ITEM_INPUT) {
          itemInputCount++;
        }
      }
    }

    if (energyPortCount < 1) {
      return ValidationResult.invalid(
        "gui.coraconic.singularity_reactor.error.missing_energy_port"
      );
    }
    if (fluidInputCount < 1) {
      return ValidationResult.invalid(
        "gui.coraconic.singularity_reactor.error.missing_fluid_port"
      );
    }

    return new ValidationResult(
      true,
      Collections.unmodifiableList(boundPorts),
      highFluxCount,
      fluidInputCount,
      itemInputCount,
      ""
    );
  }
}
