/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.machine;

import java.util.Objects;

/**
 * 流体存储单元规格。
 *
 * <p>容量与单面传输速率单位均为毫桶（mB）。
 *
 * <p>Fluid storage unit profile. Both capacity and per-face transfer rate are
 * measured in millibuckets (mB).
 */
public record FluidStorageUnitProfile(
  MachineTier tier,
  int fluidCapacity,
  int transfer
) implements MachineProfile {

  public FluidStorageUnitProfile {
    Objects.requireNonNull(tier, "tier");
    if (fluidCapacity < 0) {
      throw new IllegalArgumentException(
        "fluidCapacity must not be negative"
      );
    }
    if (transfer < 0) {
      throw new IllegalArgumentException("transfer must not be negative");
    }
  }

  @Override
  public MachineType type() {
    return MachineType.FLUID_STORAGE;
  }

  @Override
  public long energyCapacity() {
    return 0L;
  }

  @Override
  public long maxEnergyInput() {
    return 0L;
  }

  @Override
  public long maxEnergyOutput() {
    return 0L;
  }

  @Override
  public double processingSpeed() {
    return 0.0D;
  }

  @Override
  public int processingCapacity() {
    return 0;
  }
}
