/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.energy;

import aestastel.coraconic.common.blockentity.EnergyStorageUnitBlockEntity;
import aestastel.coraconic.common.blockentity.HeatGeneratorBlockEntity;
import aestastel.coraconic.common.blockentity.SolarGeneratorBlockEntity;
import java.util.function.Function;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import org.jetbrains.annotations.Nullable;

/**
 * 相邻可配置能量方块之间的主动传输仲裁与公共推拉逻辑。
 *
 * <p>如果两个相邻方块都支持逐面配置，只让位置较小的一方处理这一对面，
 * 避免双方在同一 tick 互相抽取/发送。相邻方块不是本模组可配置能量方块时
 * 不做限制。双向（输入/输出）模式不再在相邻方块间做半数均分：常规存储单元
 * 间按直接相邻等级从低向高优先填满，同级停传；创造单元在双向互通下不参与
 * 等级排序。
 *
 * <p>Arbitrates active transfer between two adjacent configurable energy
 * blocks and provides shared per-face push, pull, and tier-prioritized helpers.
 */
public final class EnergyFaceTransfer {

  /** 双向面在当前 tick 对邻接方块的传输方向决策。 */
  public enum BidirectionalAction {
    NONE,
    PUSH,
    PULL
  }

  private EnergyFaceTransfer() {}

  /** {@return 当前方块是否应处理该方向的主动传输} */
  public static boolean ownsTransfer(
    Level level,
    BlockPos pos,
    Direction side
  ) {
    BlockPos neighbourPos = pos.relative(side);
    if (
      !(level.getBlockEntity(neighbourPos) instanceof
        EnergyFaceConfigurable configurable) ||
      !configurable.performsActiveEnergyTransfer()
    ) {
      return true;
    }
    return pos.asLong() < neighbourPos.asLong();
  }

  /**
   * 执行单 int 缓存方块实体的六面主动能量传输（太阳能、地磁、热力发电机共用）。
   *
   * <p>Runs active six-face energy transfer for int-buffered generators.
   */
  public static void transferFaces(
    @Nullable Level level,
    BlockPos pos,
    EnergyFaceConfigurable config,
    int maxTransfer,
    Function<Direction, IEnergyStorage> selfStorageForSide,
    IntSupplier ownEnergySupplier,
    IntConsumer refundCallback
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
        pullFrom(level, pos, side, maxTransfer, selfStorageForSide);
        continue;
      }
      if (mode == EnergyFaceMode.OUTPUT) {
        pushTo(level, pos, side, maxTransfer, selfStorageForSide, refundCallback);
        continue;
      }

      IEnergyStorage neighbour = getNeighbourStorage(level, pos, side);
      switch (resolveBidirectionalAction(level, pos, side, neighbour)) {
        case PUSH -> pushTo(
          level,
          pos,
          side,
          maxTransfer,
          selfStorageForSide,
          refundCallback
        );
        case PULL -> pullFrom(level, pos, side, maxTransfer, selfStorageForSide);
        case NONE -> {}
      }
    }
  }

  /**
   * 计算双向（{@link EnergyFaceMode#INPUT_OUTPUT}）面在本 tick 的传输方向。
   *
   * <p>彻底移除半数均分逻辑：
   * <ul>
   *   <li>若邻接方显式设为 {@code OUTPUT}/{@code INPUT}，全速匹配拉取/推送；</li>
   *   <li>若双方均为常规 {@link EnergyStorageUnitBlockEntity} 且互为双向面，
   *       仅允许由低等级直接传向其所有双向邻居中最高可用等级且未满的单元，
   *       同等级互不传输；</li>
   *   <li>创造存储单元在互为双向面时不参与等级传输；</li>
   *   <li>发电机与常规存储单元互为双向面时，只由发电机单向供能；</li>
   *   <li>非主动传输方块（耗能机器或第三方方块）按其单向充/放能力匹配。</li>
   * </ul>
   */
  public static BidirectionalAction resolveBidirectionalAction(
    Level level,
    BlockPos pos,
    Direction side,
    @Nullable IEnergyStorage neighbourCap
  ) {
    BlockEntity selfEntity = level.getBlockEntity(pos);
    BlockEntity neighbourEntity = level.getBlockEntity(pos.relative(side));

    if (
      neighbourEntity instanceof EnergyFaceConfigurable neighbourConfig &&
      neighbourConfig.performsActiveEnergyTransfer()
    ) {
      EnergyFaceMode neighbourMode = neighbourConfig.getFaceMode(
        side.getOpposite()
      );
      if (neighbourMode == EnergyFaceMode.BLOCKED) {
        return BidirectionalAction.NONE;
      }
      if (neighbourMode == EnergyFaceMode.OUTPUT) {
        return BidirectionalAction.PULL;
      }
      if (neighbourMode == EnergyFaceMode.INPUT) {
        return BidirectionalAction.PUSH;
      }

      if (
        selfEntity instanceof EnergyStorageUnitBlockEntity selfUnit &&
        neighbourEntity instanceof EnergyStorageUnitBlockEntity neighbourUnit
      ) {
        int selfTier = selfUnit.getProfile().tier().index();
        int neighbourTier = neighbourUnit.getProfile().tier().index();
        if (
          selfTier < neighbourTier &&
          isHighestAvailableUnitTarget(level, selfUnit, neighbourUnit)
        ) {
          return BidirectionalAction.PUSH;
        }
        if (
          selfTier > neighbourTier &&
          isHighestAvailableUnitTarget(level, neighbourUnit, selfUnit)
        ) {
          return BidirectionalAction.PULL;
        }
        return BidirectionalAction.NONE;
      }

      if (
        isGenerator(selfEntity) &&
        neighbourEntity instanceof EnergyStorageUnitBlockEntity
      ) {
        return BidirectionalAction.PUSH;
      }
      if (
        selfEntity instanceof EnergyStorageUnitBlockEntity &&
        isGenerator(neighbourEntity)
      ) {
        return BidirectionalAction.PULL;
      }
      return BidirectionalAction.NONE;
    }

    if (neighbourCap == null) {
      return BidirectionalAction.NONE;
    }
    if (neighbourCap.canExtract() && !neighbourCap.canReceive()) {
      return BidirectionalAction.PULL;
    }
    if (neighbourCap.canReceive() && !neighbourCap.canExtract()) {
      return BidirectionalAction.PUSH;
    }
    return BidirectionalAction.NONE;
  }

  private static boolean isGenerator(@Nullable BlockEntity entity) {
    return (
      entity instanceof SolarGeneratorBlockEntity ||
      entity instanceof HeatGeneratorBlockEntity
    );
  }

  private static boolean isHighestAvailableUnitTarget(
    Level level,
    EnergyStorageUnitBlockEntity lowerUnit,
    EnergyStorageUnitBlockEntity candidateTarget
  ) {
    int lowerTier = lowerUnit.getProfile().tier().index();
    int maxTargetTier = -1;
    BlockPos lowerPos = lowerUnit.getBlockPos();
    for (Direction checkSide : Direction.values()) {
      if (lowerUnit.getFaceMode(checkSide) != EnergyFaceMode.INPUT_OUTPUT) {
        continue;
      }
      if (
        !(level.getBlockEntity(lowerPos.relative(checkSide)) instanceof
          EnergyStorageUnitBlockEntity target)
      ) {
        continue;
      }
      if (
        target.getFaceMode(checkSide.getOpposite()) != EnergyFaceMode.INPUT_OUTPUT
      ) {
        continue;
      }
      int targetTier = target.getProfile().tier().index();
      if (targetTier <= lowerTier) {
        continue;
      }
      if (target.getEnergyStoredLong() >= target.getCapacityLong()) {
        continue;
      }
      maxTargetTier = Math.max(maxTargetTier, targetTier);
    }
    return candidateTarget.getProfile().tier().index() >= maxTargetTier;
  }

  private static int pushTo(
    Level level,
    BlockPos pos,
    Direction side,
    int limit,
    Function<Direction, IEnergyStorage> selfStorageForSide,
    IntConsumer refundCallback
  ) {
    IEnergyStorage self = selfStorageForSide.apply(side);
    if (!self.canExtract()) {
      return 0;
    }
    IEnergyStorage neighbour = getNeighbourStorage(level, pos, side);
    if (neighbour == null || !neighbour.canReceive()) {
      return 0;
    }

    int available = self.extractEnergy(limit, true);
    if (available <= 0) {
      return 0;
    }
    int accepted = neighbour.receiveEnergy(available, true);
    if (accepted <= 0) {
      return 0;
    }

    int extracted = self.extractEnergy(accepted, false);
    if (extracted <= 0) {
      return 0;
    }
    int inserted = neighbour.receiveEnergy(extracted, false);
    if (inserted < extracted) {
      refundCallback.accept(extracted - inserted);
    }
    return inserted;
  }

  private static int pullFrom(
    Level level,
    BlockPos pos,
    Direction side,
    int limit,
    Function<Direction, IEnergyStorage> selfStorageForSide
  ) {
    IEnergyStorage self = selfStorageForSide.apply(side);
    if (!self.canReceive()) {
      return 0;
    }
    IEnergyStorage neighbour = getNeighbourStorage(level, pos, side);
    if (neighbour == null || !neighbour.canExtract()) {
      return 0;
    }

    int offered = neighbour.extractEnergy(limit, true);
    if (offered <= 0) {
      return 0;
    }
    int accepted = self.receiveEnergy(offered, true);
    if (accepted <= 0) {
      return 0;
    }

    int extracted = neighbour.extractEnergy(accepted, false);
    if (extracted <= 0) {
      return 0;
    }
    int inserted = self.receiveEnergy(extracted, false);
    if (inserted < extracted) {
      neighbour.receiveEnergy(extracted - inserted, false);
    }
    return inserted;
  }

  @Nullable
  private static IEnergyStorage getNeighbourStorage(
    Level level,
    BlockPos pos,
    Direction side
  ) {
    return level.getCapability(
      Capabilities.EnergyStorage.BLOCK,
      pos.relative(side),
      side.getOpposite()
    );
  }
}
