/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.multiblock;

import aestastel.coraconic.common.energy.ILongEnergyStorage;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.Nullable;

/**
 * 通用多方块端口宿主接口：由任意多方块主控方块实体实现。
 *
 * <p>通用端口仅记录绑定主核坐标并在结构成型后转发对应的定向能力，
 * 不在端口内维护重复缓存，实现零 tick 开销的跨机器复用。
 */
public interface MultiblockPortHost {

  boolean isStructureFormed();

  void markStructureDirty();

  default @Nullable IEnergyStorage getPortEnergyInput() {
    return null;
  }

  default @Nullable IEnergyStorage getPortEnergyOutput() {
    return null;
  }

  default @Nullable IEnergyStorage getPortHighFluxEnergy() {
    return getPortEnergyOutput();
  }

  default @Nullable ILongEnergyStorage getPortLongEnergy() {
    return null;
  }

  default @Nullable IItemHandler getPortItemInput() {
    return null;
  }

  default @Nullable IItemHandler getPortItemOutput() {
    return null;
  }

  default @Nullable IFluidHandler getPortFluidInput() {
    return null;
  }

  default @Nullable IFluidHandler getPortFluidOutput() {
    return null;
  }
}
