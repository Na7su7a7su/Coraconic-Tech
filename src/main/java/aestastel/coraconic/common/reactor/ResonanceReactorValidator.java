/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.reactor;

import aestastel.coraconic.common.block.ModBlocks;
import aestastel.coraconic.common.block.multiblock.MultiblockBlankPortBlock;
import aestastel.coraconic.common.block.multiblock.MultiblockPortBlock;
import aestastel.coraconic.common.block.reactor.ReactorControlRodBlock;
import aestastel.coraconic.common.block.reactor.ReactorFuelRodBlock;
import aestastel.coraconic.common.block.reactor.ResonanceReactorCasingBlock;
import aestastel.coraconic.common.block.reactor.ResonanceReactorControllerBlock;
import aestastel.coraconic.common.block.reactor.ResonanceReactorGlassBlock;
import aestastel.coraconic.common.compat.MekanismCompat;
import aestastel.coraconic.common.fluid.ModFluids;
import aestastel.coraconic.common.multiblock.MultiblockPortType;
import aestastel.coraconic.common.block.reactor.ResonanceReactorControllerBlock;
import aestastel.coraconic.common.reactor.ResonanceReactorStructure.BoundsDiscovery;
import aestastel.coraconic.common.reactor.ResonanceReactorStructure.ReactorBounds;
import aestastel.coraconic.common.reactor.ResonanceReactorStructure.SlotKind;
import aestastel.coraconic.common.reactor.ResonanceReactorStructure.StructureSlot;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import org.jetbrains.annotations.Nullable;

/**
 * 共振热核反应堆结构校验器（支持标准 5×5×5 外框与高级 5~13³ 动态内腔）：
 * 校验外壳框架、玻璃/端口墙面、1~W×D 根完整竖直燃料棒柱与顶面控制棒、
 * 至少 1 个能量输出仓，并缓存邻接增益与内腔慢化/冷却介质倍率。
 */
public final class ResonanceReactorValidator {

  public record ReactorSummary(
    int fuelColumns,
    double totalPowerAdjacency,
    double totalHeatAdjacency,
    double moderatorPowerMultiplier,
    double passiveCoolingPerTick,
    int energyOutputPorts,
    int itemInputPorts,
    int itemOutputPorts,
    int fluidInputPorts,
    int innerW,
    int innerH,
    int innerD
  ) {
    public ReactorSummary(
      int fuelColumns,
      double totalPowerAdjacency,
      double totalHeatAdjacency,
      double moderatorPowerMultiplier,
      double passiveCoolingPerTick,
      int energyOutputPorts,
      int itemInputPorts,
      int itemOutputPorts,
      int fluidInputPorts
    ) {
      this(
        fuelColumns,
        totalPowerAdjacency,
        totalHeatAdjacency,
        moderatorPowerMultiplier,
        passiveCoolingPerTick,
        energyOutputPorts,
        itemInputPorts,
        itemOutputPorts,
        fluidInputPorts,
        3,
        3,
        3
      );
    }

    public static final ReactorSummary EMPTY = new ReactorSummary(
      0,
      0.0D,
      0.0D,
      1.0D,
      0.0D,
      0,
      0,
      0,
      0,
      3,
      3,
      3
    );

    public int interiorVolume() {
      return Math.max(1, this.innerW * this.innerH * this.innerD);
    }
  }

  public record ValidationResult(
    boolean structureFormed,
    @Nullable BlockPos firstInvalidPos,
    String failureReasonKey,
    int invalidCount,
    ReactorSummary summary,
    List<BlockPos> energyOutputPorts,
    List<BlockPos> allPortPositions,
    ReactorBounds bounds
  ) {}

  private ResonanceReactorValidator() {}

  public static boolean isCasing(BlockState state) {
    return state.getBlock() instanceof ResonanceReactorCasingBlock;
  }

  public static boolean isWallDecorative(BlockState state) {
    return (
      state.getBlock() instanceof ResonanceReactorCasingBlock ||
      state.getBlock() instanceof ResonanceReactorGlassBlock ||
      state.getBlock() instanceof MultiblockBlankPortBlock
    );
  }

  public static boolean isSupportedPortType(MultiblockPortType portType) {
    return switch (portType) {
      case ENERGY_OUTPUT, ITEM_INPUT, ITEM_OUTPUT, FLUID_INPUT -> true;
      default -> false;
    };
  }

  public static ValidationResult validate(
    Level level,
    BlockPos controllerPos,
    Direction facing
  ) {
    return validate(level, controllerPos, facing, ResonanceReactorTier.STANDARD);
  }

  public static ValidationResult validate(
    Level level,
    BlockPos controllerPos,
    Direction facing,
    ResonanceReactorTier tier
  ) {
    BoundsDiscovery discovery = ResonanceReactorStructure.discoverBounds(
      level,
      controllerPos,
      facing,
      tier
    );
    if (!discovery.valid() || discovery.bounds() == null) {
      ReactorBounds fallback = tier == ResonanceReactorTier.ADVANCED
        ? ResonanceReactorStructure.DEFAULT_ADVANCED_BOUNDS
        : ResonanceReactorStructure.STANDARD_BOUNDS;
      return new ValidationResult(
        false,
        discovery.failPos(),
        discovery.failureKey(),
        1,
        ReactorSummary.EMPTY,
        Collections.emptyList(),
        Collections.emptyList(),
        fallback
      );
    }

    ReactorBounds bounds = discovery.bounds();
    List<BlockPos> energyPorts = new ArrayList<>();
    List<BlockPos> allPorts = new ArrayList<>();
    int itemIn = 0;
    int itemOut = 0;
    int fluidIn = 0;

    BlockPos firstInvalid = null;
    String failureKey = "";
    int invalidCount = 0;

    // 1. 校验外框棱边、墙面与唯一主核
    for (StructureSlot slot : ResonanceReactorStructure.slotsFor(
      facing,
      bounds
    )) {
      SlotKind kind = slot.kind();
      if (kind == SlotKind.CORE_INTERIOR || kind == SlotKind.TOP_CAP) {
        continue;
      }
      BlockPos worldPos = controllerPos.offset(slot.offset());
      if (!level.isLoaded(worldPos)) {
        invalidCount++;
        if (firstInvalid == null) {
          firstInvalid = worldPos;
          failureKey = "gui.coraconic.resonance_reactor.error.unloaded";
        }
        continue;
      }
      BlockState state = level.getBlockState(worldPos);
      switch (kind) {
        case CONTROLLER -> {
          if (
            !(state.getBlock() instanceof ResonanceReactorControllerBlock)
          ) {
            invalidCount++;
            if (firstInvalid == null) {
              firstInvalid = worldPos;
              failureKey =
                "gui.coraconic.resonance_reactor.error.missing_controller";
            }
          }
        }
        case EDGE_CASING -> {
          if (!isCasing(state)) {
            invalidCount++;
            if (firstInvalid == null) {
              firstInvalid = worldPos;
              failureKey =
                "gui.coraconic.resonance_reactor.error.missing_casing";
            }
          }
        }
        case WALL_INTERIOR -> {
          if (state.getBlock() instanceof MultiblockPortBlock portBlock) {
            MultiblockPortType type = portBlock.getPortType();
            if (!isSupportedPortType(type)) {
              invalidCount++;
              if (firstInvalid == null) {
                firstInvalid = worldPos;
                failureKey =
                  "gui.coraconic.resonance_reactor.error.unsupported_port";
              }
            } else {
              allPorts.add(worldPos.immutable());
              switch (type) {
                case ENERGY_OUTPUT -> energyPorts.add(worldPos.immutable());
                case ITEM_INPUT -> itemIn++;
                case ITEM_OUTPUT -> itemOut++;
                case FLUID_INPUT -> fluidIn++;
                default -> {}
              }
            }
          } else if (!isWallDecorative(state)) {
            invalidCount++;
            if (firstInvalid == null) {
              firstInvalid = worldPos;
              failureKey = "gui.coraconic.resonance_reactor.error.invalid_wall";
            }
          }
        }
        default -> {}
      }
    }

    // 2. 校验内腔 W×D 燃料棒柱（竖直填满 innerH 格）与顶面控制棒 / 慢化冷却介质
    int innerW = bounds.innerW();
    int innerH = bounds.innerH();
    int innerD = bounds.innerD();
    boolean[][] hasFuelCol = new boolean[innerW][innerD];
    int fuelColumns = 0;

    for (int colX = 0; colX < innerW; colX++) {
      int dx = bounds.minDx() + 1 + colX;
      for (int colZ = 0; colZ < innerD; colZ++) {
        int dz = bounds.minDz() + 1 + colZ;
        BlockPos topPos = ResonanceReactorStructure.worldPos(
          controllerPos,
          facing,
          dx,
          bounds.maxDy(),
          dz
        );
        if (!level.isLoaded(topPos)) {
          invalidCount++;
          if (firstInvalid == null) {
            firstInvalid = topPos;
            failureKey = "gui.coraconic.resonance_reactor.error.unloaded";
          }
          continue;
        }
        BlockState topState = level.getBlockState(topPos);
        boolean topIsControlRod =
          topState.getBlock() instanceof ReactorControlRodBlock;

        int rodCount = 0;
        BlockPos firstMissingRod = null;
        BlockPos firstBadShellInside = null;
        for (int dy = bounds.minDy() + 1; dy <= bounds.maxDy() - 1; dy++) {
          BlockPos cellPos = ResonanceReactorStructure.worldPos(
            controllerPos,
            facing,
            dx,
            dy,
            dz
          );
          if (!level.isLoaded(cellPos)) {
            invalidCount++;
            if (firstInvalid == null) {
              firstInvalid = cellPos;
              failureKey = "gui.coraconic.resonance_reactor.error.unloaded";
            }
            continue;
          }
          BlockState cellState = level.getBlockState(cellPos);
          if (cellState.getBlock() instanceof ReactorFuelRodBlock) {
            rodCount++;
          } else {
            if (firstMissingRod == null) {
              firstMissingRod = cellPos;
            }
            if (
              firstBadShellInside == null &&
              ResonanceReactorStructure.isShellWallBlock(cellState)
            ) {
              firstBadShellInside = cellPos;
            }
          }
        }

        if (rodCount == innerH) {
          if (!topIsControlRod) {
            invalidCount++;
            if (firstInvalid == null) {
              firstInvalid = topPos;
              failureKey =
                "gui.coraconic.resonance_reactor.error.missing_control_rod";
            }
          } else {
            hasFuelCol[colX][colZ] = true;
            fuelColumns++;
          }
        } else if (rodCount > 0 || topIsControlRod) {
          invalidCount++;
          if (firstInvalid == null) {
            firstInvalid = firstMissingRod != null ? firstMissingRod : topPos;
            failureKey =
              "gui.coraconic.resonance_reactor.error.incomplete_fuel_column";
          }
        } else if (firstBadShellInside != null) {
          invalidCount++;
          if (firstInvalid == null) {
            firstInvalid = firstBadShellInside;
            failureKey = "gui.coraconic.resonance_reactor.error.invalid_wall";
          }
        } else {
          // 非燃料柱顶面可放置外壳、屏蔽玻璃、虚位封板或支持的多方块端口
          if (topState.getBlock() instanceof MultiblockPortBlock portBlock) {
            MultiblockPortType type = portBlock.getPortType();
            if (!isSupportedPortType(type)) {
              invalidCount++;
              if (firstInvalid == null) {
                firstInvalid = topPos;
                failureKey =
                  "gui.coraconic.resonance_reactor.error.unsupported_port";
              }
            } else {
              allPorts.add(topPos.immutable());
              switch (type) {
                case ENERGY_OUTPUT -> energyPorts.add(topPos.immutable());
                case ITEM_INPUT -> itemIn++;
                case ITEM_OUTPUT -> itemOut++;
                case FLUID_INPUT -> fluidIn++;
                default -> {}
              }
            }
          } else if (!isWallDecorative(topState)) {
            invalidCount++;
            if (firstInvalid == null) {
              firstInvalid = topPos;
              failureKey = "gui.coraconic.resonance_reactor.error.invalid_wall";
            }
          }
        }
      }
    }

    if (invalidCount == 0 && fuelColumns == 0) {
      invalidCount = 1;
      firstInvalid = controllerPos;
      failureKey = "gui.coraconic.resonance_reactor.error.need_fuel_column";
    }
    if (invalidCount == 0 && energyPorts.isEmpty()) {
      invalidCount = 1;
      firstInvalid = controllerPos;
      failureKey = "gui.coraconic.resonance_reactor.error.need_energy_port";
    }

    if (invalidCount > 0) {
      return new ValidationResult(
        false,
        firstInvalid,
        failureKey,
        invalidCount,
        ReactorSummary.EMPTY,
        Collections.emptyList(),
        Collections.unmodifiableList(allPorts),
        bounds
      );
    }

    // 3. 统计燃料棒四向邻接增益与内腔慢化/冷却介质倍率
    double totalPowerAdj = 0.0D;
    double totalHeatAdj = 0.0D;
    double moderatorSum = 0.0D;
    double passiveCooling = 0.0D;
    int nonFuelCells = 0;

    for (int colX = 0; colX < innerW; colX++) {
      int dx = bounds.minDx() + 1 + colX;
      for (int colZ = 0; colZ < innerD; colZ++) {
        int dz = bounds.minDz() + 1 + colZ;
        if (hasFuelCol[colX][colZ]) {
          int neighbors = 0;
          if (colX > 0 && hasFuelCol[colX - 1][colZ]) neighbors++;
          if (colX < innerW - 1 && hasFuelCol[colX + 1][colZ]) neighbors++;
          if (colZ > 0 && hasFuelCol[colX][colZ - 1]) neighbors++;
          if (colZ < innerD - 1 && hasFuelCol[colX][colZ + 1]) neighbors++;
          totalPowerAdj += 1.0D + 0.25D * neighbors;
          totalHeatAdj += 1.0D + 0.35D * neighbors;
        } else {
          for (int dy = bounds.minDy() + 1; dy <= bounds.maxDy() - 1; dy++) {
            BlockPos cellPos = ResonanceReactorStructure.worldPos(
              controllerPos,
              facing,
              dx,
              dy,
              dz
            );
            BlockState cellState = level.getBlockState(cellPos);
            ModeratorProps props = inspectModerator(cellState);
            moderatorSum += props.powerMultiplier();
            passiveCooling += props.coolingPerTick();
            nonFuelCells++;
          }
        }
      }
    }

    double moderatorMultiplier = nonFuelCells > 0
      ? moderatorSum / nonFuelCells
      : 1.0D;

    ReactorSummary summary = new ReactorSummary(
      fuelColumns,
      totalPowerAdj,
      totalHeatAdj,
      moderatorMultiplier,
      passiveCooling,
      energyPorts.size(),
      itemIn,
      itemOut,
      fluidIn,
      innerW,
      innerH,
      innerD
    );

    return new ValidationResult(
      true,
      null,
      "",
      0,
      summary,
      Collections.unmodifiableList(energyPorts),
      Collections.unmodifiableList(allPorts),
      bounds
    );
  }

  private record ModeratorProps(double powerMultiplier, double coolingPerTick) {}

  private static ModeratorProps inspectModerator(BlockState state) {
    if (state.is(ModBlocks.EMBERACONIC_METAL_BLOCK.get())) {
      return new ModeratorProps(2.8D, 2.5D);
    }
    if (state.is(ModBlocks.AVIRACONIC_METAL_BLOCK.get())) {
      return new ModeratorProps(2.1D, 1.8D);
    }
    if (state.is(ModBlocks.CORACONIC_METAL_BLOCK.get())) {
      return new ModeratorProps(1.6D, 1.2D);
    }
    FluidState fluidState = state.getFluidState();
    if (!fluidState.isEmpty()) {
      if (
        fluidState.is(ModFluids.DRAGON_BREATH.get()) ||
        fluidState.is(ModFluids.FLOWING_DRAGON_BREATH.get())
      ) {
        return new ModeratorProps(1.35D, 1.0D);
      }
      if (
        MekanismCompat.isHeavyWaterId(
          BuiltInRegistries.FLUID.getKey(fluidState.getType())
        )
      ) {
        return new ModeratorProps(1.75D, 1.5D);
      }
      if (
        fluidState.is(Fluids.WATER) || fluidState.is(Fluids.FLOWING_WATER)
      ) {
        return new ModeratorProps(1.35D, 0.9D);
      }
    }
    return new ModeratorProps(1.0D, 0.15D);
  }
}
