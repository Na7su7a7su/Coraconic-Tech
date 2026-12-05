/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.energy;

import java.util.function.Function;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import org.jetbrains.annotations.Nullable;

/**
 * 相邻可配置能量方块之间的主动传输仲裁与公共推拉逻辑。
 *
 * <p>如果两个相邻方块都支持逐面配置，只让位置较小的一方处理这一对面，
 * 避免双方在同一 tick 互相抽取/发送。相邻方块不是本模组可配置能量方块时
 * 不做限制。
 *
 * <p>Arbitrates active transfer between two adjacent configurable energy
 * blocks and provides shared per-face push/pull/balance helpers.
 */
public final class EnergyFaceTransfer {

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
      if (neighbour == null) {
        continue;
      }
      int ownEnergy = ownEnergySupplier.getAsInt();
      int neighbourEnergy = neighbour.getEnergyStored();
      if (ownEnergy < neighbourEnergy) {
        int limit = Math.min(maxTransfer, (neighbourEnergy - ownEnergy) / 2);
        if (limit > 0) {
          pullFrom(level, pos, side, limit, selfStorageForSide);
        }
      } else if (ownEnergy > neighbourEnergy) {
        int limit = Math.min(maxTransfer, (ownEnergy - neighbourEnergy) / 2);
        if (limit > 0) {
          pushTo(level, pos, side, limit, selfStorageForSide, refundCallback);
        }
      }
    }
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
