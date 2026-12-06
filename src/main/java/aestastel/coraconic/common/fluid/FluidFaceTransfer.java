/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.fluid;

import aestastel.coraconic.common.energy.EnergyFaceConfigurable;
import aestastel.coraconic.common.energy.EnergyFaceMode;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import org.jetbrains.annotations.Nullable;

/**
 * 相邻可配置流体方块之间的主动传输仲裁与公共推拉逻辑。
 *
 * <p>两个流体单元相邻时只有坐标较小的一方处理该面，避免双方同 tick 重复推拉；
 * 与其他模组流体方块相邻时不做限制。
 *
 * <p>Arbitrates active transfer between adjacent {@link FluidFaceConfigurable}
 * blocks and provides per-face push, pull, and balance transfer helpers.
 */
public final class FluidFaceTransfer {

  private FluidFaceTransfer() {}

  /** {@return 当前方块是否应处理该方向的主动流体传输} */
  public static boolean ownsTransfer(
    Level level,
    BlockPos pos,
    Direction side
  ) {
    BlockPos neighbourPos = pos.relative(side);
    if (!(level.getBlockEntity(neighbourPos) instanceof FluidFaceConfigurable)) {
      return true;
    }
    return pos.asLong() < neighbourPos.asLong();
  }

  /**
   * 执行单储罐方块实体的六面主动流体传输。
   *
   * <p>Runs active six-face fluid transfer for a single-tank block entity.
   */
  public static void transferFaces(
    @Nullable Level level,
    BlockPos pos,
    EnergyFaceConfigurable config,
    int maxTransfer,
    Function<Direction, IFluidHandler> selfHandlerForSide
  ) {
    if (level == null || maxTransfer <= 0) {
      return;
    }

    for (Direction side : Direction.values()) {
      if (!ownsTransfer(level, pos, side)) {
        continue;
      }

      EnergyFaceMode mode = config.getFaceMode(side);
      if (mode == EnergyFaceMode.BLOCKED) {
        continue;
      }

      if (mode == EnergyFaceMode.INPUT) {
        pullFrom(level, pos, side, maxTransfer, selfHandlerForSide);
        continue;
      }
      if (mode == EnergyFaceMode.OUTPUT) {
        pushTo(level, pos, side, maxTransfer, selfHandlerForSide);
        continue;
      }

      IFluidHandler neighbour = getNeighbourHandler(level, pos, side);
      if (neighbour == null || neighbour.getTanks() <= 0) {
        continue;
      }
      IFluidHandler self = selfHandlerForSide.apply(side);
      FluidStack ownFluid = self.getFluidInTank(0);
      FluidStack neighbourFluid = neighbour.getFluidInTank(0);

      if (ownFluid.isEmpty() && !neighbourFluid.isEmpty()) {
        int limit = Math.min(maxTransfer, neighbourFluid.getAmount() / 2);
        if (limit > 0) {
          pullFrom(level, pos, side, limit, selfHandlerForSide);
        }
        continue;
      }
      if (!ownFluid.isEmpty() && neighbourFluid.isEmpty()) {
        int limit = Math.min(maxTransfer, ownFluid.getAmount() / 2);
        if (limit > 0) {
          pushTo(level, pos, side, limit, selfHandlerForSide);
        }
        continue;
      }
      if (
        !ownFluid.isEmpty() &&
        FluidStack.isSameFluidSameComponents(ownFluid, neighbourFluid)
      ) {
        int ownAmount = ownFluid.getAmount();
        int neighbourAmount = neighbourFluid.getAmount();
        if (ownAmount < neighbourAmount) {
          int limit = Math.min(maxTransfer, (neighbourAmount - ownAmount) / 2);
          if (limit > 0) {
            pullFrom(level, pos, side, limit, selfHandlerForSide);
          }
        } else if (ownAmount > neighbourAmount) {
          int limit = Math.min(maxTransfer, (ownAmount - neighbourAmount) / 2);
          if (limit > 0) {
            pushTo(level, pos, side, limit, selfHandlerForSide);
          }
        }
      }
    }
  }

  private static void pushTo(
    Level level,
    BlockPos pos,
    Direction side,
    int limit,
    Function<Direction, IFluidHandler> selfHandlerForSide
  ) {
    IFluidHandler self = selfHandlerForSide.apply(side);
    IFluidHandler neighbour = getNeighbourHandler(level, pos, side);
    if (neighbour == null) {
      return;
    }
    transferBetween(self, neighbour, limit);
  }

  private static void pullFrom(
    Level level,
    BlockPos pos,
    Direction side,
    int limit,
    Function<Direction, IFluidHandler> selfHandlerForSide
  ) {
    IFluidHandler self = selfHandlerForSide.apply(side);
    IFluidHandler neighbour = getNeighbourHandler(level, pos, side);
    if (neighbour == null) {
      return;
    }
    transferBetween(neighbour, self, limit);
  }

  private static void transferBetween(
    IFluidHandler source,
    IFluidHandler target,
    int limit
  ) {
    FluidStack simulatedDrain = source.drain(limit, IFluidHandler.FluidAction.SIMULATE);
    if (simulatedDrain.isEmpty()) {
      return;
    }
    int accepted = target.fill(simulatedDrain, IFluidHandler.FluidAction.SIMULATE);
    if (accepted <= 0) {
      return;
    }
    FluidStack toDrain = simulatedDrain.copyWithAmount(accepted);
    FluidStack drained = source.drain(toDrain, IFluidHandler.FluidAction.EXECUTE);
    if (!drained.isEmpty()) {
      target.fill(drained, IFluidHandler.FluidAction.EXECUTE);
    }
  }

  @Nullable
  private static IFluidHandler getNeighbourHandler(
    Level level,
    BlockPos pos,
    Direction side
  ) {
    return level.getCapability(
      Capabilities.FluidHandler.BLOCK,
      pos.relative(side),
      side.getOpposite()
    );
  }
}
