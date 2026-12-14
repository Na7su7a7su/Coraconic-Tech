/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.fluid;

import aestastel.coraconic.common.blockentity.FluidStorageUnitBlockEntity;
import aestastel.coraconic.common.energy.EnergyFaceConfigurable;
import aestastel.coraconic.common.energy.EnergyFaceMode;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import org.jetbrains.annotations.Nullable;

/**
 * 相邻可配置流体方块之间的主动传输仲裁与公共推拉逻辑。
 *
 * <p>两个流体单元相邻时只有坐标较小的一方处理该面，避免双方同 tick 重复推拉；
 * 与其他模组流体方块相邻时不做限制。双方均为双向（输入/输出）时不再做半数均分：
 * 同等级常规单元停止互传，低等级常规单元优先填满直接相邻的高等级单元；
 * 创造单元在双向互通下不参与等级抢夺。
 *
 * <p>Arbitrates active transfer between adjacent {@link FluidFaceConfigurable}
 * blocks and provides per-face push, pull, and tier-prioritized transfer helpers.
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
    if (!isFluidFaceConfigurable(level.getBlockEntity(neighbourPos))) {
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
    transferFaces(level, pos, config::getFaceMode, maxTransfer, selfHandlerForSide);
  }

  /**
   * 执行实现 {@link FluidIOConfigurable} 的六面主动流体传输。
   *
   * <p>Runs active six-face fluid transfer for a {@link FluidIOConfigurable}
   * block entity (e.g., generators with separate energy/item/fluid tabs).
   */
  public static void transferFluidFaces(
    @Nullable Level level,
    BlockPos pos,
    FluidIOConfigurable config,
    int maxTransfer,
    Function<Direction, IFluidHandler> selfHandlerForSide
  ) {
    transferFaces(
      level,
      pos,
      config::getFluidFaceMode,
      maxTransfer,
      selfHandlerForSide
    );
  }

  private static void transferFaces(
    @Nullable Level level,
    BlockPos pos,
    Function<Direction, EnergyFaceMode> modeForSide,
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

      EnergyFaceMode mode = modeForSide.apply(side);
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

      transferBidirectional(level, pos, side, maxTransfer, selfHandlerForSide);
    }
  }

  private static boolean isFluidFaceConfigurable(@Nullable BlockEntity entity) {
    return (
      entity instanceof FluidFaceConfigurable ||
      entity instanceof FluidIOConfigurable
    );
  }

  @Nullable
  private static EnergyFaceMode getNeighbourFluidFaceMode(
    @Nullable BlockEntity entity,
    Direction side
  ) {
    if (entity instanceof FluidFaceConfigurable fluidConfig) {
      return fluidConfig.getFaceMode(side);
    }
    if (entity instanceof FluidIOConfigurable fluidIoConfig) {
      return fluidIoConfig.getFluidFaceMode(side);
    }
    return null;
  }

  private static void transferBidirectional(
    Level level,
    BlockPos pos,
    Direction side,
    int maxTransfer,
    Function<Direction, IFluidHandler> selfHandlerForSide
  ) {
    BlockEntity selfEntity = level.getBlockEntity(pos);
    BlockEntity neighbourEntity = level.getBlockEntity(pos.relative(side));

    EnergyFaceMode neighbourMode = getNeighbourFluidFaceMode(
      neighbourEntity,
      side.getOpposite()
    );
    if (neighbourMode != null) {
      if (neighbourMode == EnergyFaceMode.BLOCKED) {
        return;
      }
      if (neighbourMode == EnergyFaceMode.OUTPUT) {
        pullFrom(level, pos, side, maxTransfer, selfHandlerForSide);
        return;
      }
      if (neighbourMode == EnergyFaceMode.INPUT) {
        pushTo(level, pos, side, maxTransfer, selfHandlerForSide);
        return;
      }

      if (
        selfEntity instanceof FluidStorageUnitBlockEntity selfUnit &&
        neighbourEntity instanceof FluidStorageUnitBlockEntity neighbourUnit
      ) {
        int selfTier = selfUnit.getProfile().tier().index();
        int neighbourTier = neighbourUnit.getProfile().tier().index();
        int pairLimit = Math.min(maxTransfer, neighbourUnit.getTransfer());
        if (
          selfTier < neighbourTier &&
          isHighestAvailableTarget(level, selfUnit, neighbourUnit)
        ) {
          pushTo(level, pos, side, pairLimit, selfHandlerForSide);
        } else if (
          selfTier > neighbourTier &&
          isHighestAvailableTarget(level, neighbourUnit, selfUnit)
        ) {
          pullFrom(level, pos, side, pairLimit, selfHandlerForSide);
        }
      }
      return;
    }

    IFluidHandler neighbour = getNeighbourHandler(level, pos, side);
    if (neighbour == null || neighbour.getTanks() <= 0) {
      return;
    }
    IFluidHandler self = selfHandlerForSide.apply(side);
    FluidStack ownFluid = self.getFluidInTank(0);
    FluidStack neighbourFluid = neighbour.getFluidInTank(0);

    if (neighbourFluid.isEmpty()) {
      if (
        !ownFluid.isEmpty() &&
        neighbour.fill(
          ownFluid.copyWithAmount(1),
          IFluidHandler.FluidAction.SIMULATE
        ) >
        0
      ) {
        pushTo(level, pos, side, maxTransfer, selfHandlerForSide);
      }
      return;
    }

    boolean canDrain = !neighbour
      .drain(neighbourFluid.copyWithAmount(1), IFluidHandler.FluidAction.SIMULATE)
      .isEmpty();
    boolean hasRoomAndAcceptsFill =
      neighbourFluid.getAmount() < neighbour.getTankCapacity(0) &&
      neighbour.fill(
        neighbourFluid.copyWithAmount(1),
        IFluidHandler.FluidAction.SIMULATE
      ) >
      0;

    if (canDrain && !hasRoomAndAcceptsFill && neighbourFluid.getAmount() < neighbour.getTankCapacity(0)) {
      pullFrom(level, pos, side, maxTransfer, selfHandlerForSide);
    } else if (!canDrain && !ownFluid.isEmpty()) {
      pushTo(level, pos, side, maxTransfer, selfHandlerForSide);
    }
  }

  private static boolean isHighestAvailableTarget(
    Level level,
    FluidStorageUnitBlockEntity lowerUnit,
    FluidStorageUnitBlockEntity candidateTarget
  ) {
    int lowerTier = lowerUnit.getProfile().tier().index();
    FluidStack lowerFluid = lowerUnit.getFluid();
    int maxTargetTier = -1;
    BlockPos lowerPos = lowerUnit.getBlockPos();
    for (Direction checkSide : Direction.values()) {
      if (lowerUnit.getFaceMode(checkSide) != EnergyFaceMode.INPUT_OUTPUT) {
        continue;
      }
      if (
        !(level.getBlockEntity(lowerPos.relative(checkSide)) instanceof
          FluidStorageUnitBlockEntity target)
      ) {
        continue;
      }
      if (
        target.getFaceMode(checkSide.getOpposite()) != EnergyFaceMode.INPUT_OUTPUT
      ) {
        continue;
      }
      int targetTier = target.getProfile().tier().index();
      if (targetTier <= lowerTier || !canAcceptFluidFrom(target, lowerFluid)) {
        continue;
      }
      maxTargetTier = Math.max(maxTargetTier, targetTier);
    }
    return candidateTarget.getProfile().tier().index() >= maxTargetTier;
  }

  private static boolean canAcceptFluidFrom(
    FluidStorageUnitBlockEntity target,
    FluidStack sourceFluid
  ) {
    if (target.getFluidAmount() >= target.getCapacity()) {
      return false;
    }
    if (sourceFluid.isEmpty()) {
      return true;
    }
    FluidStack targetFluid = target.getFluid();
    return (
      targetFluid.isEmpty() ||
      FluidStack.isSameFluidSameComponents(targetFluid, sourceFluid)
    );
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
