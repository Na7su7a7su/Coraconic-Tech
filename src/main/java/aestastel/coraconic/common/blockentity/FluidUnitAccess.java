/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.blockentity;

import aestastel.coraconic.common.fluid.FluidFaceConfigurable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.Container;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * 流体存储单元方块实体的公共访问接口，供 {@link aestastel.coraconic.common.menu.FluidStorageUnitMenu}
 * 与 {@link aestastel.coraconic.client.renderer.FluidStorageUnitRenderer}
 * 在常规流体存储单元与流体存储单元 创造之间复用。
 *
 * <p>Shared interface for fluid storage unit block entities so menus, screens,
 * and renderers work identically for tiered and creative fluid units.
 */
public interface FluidUnitAccess extends Container, FluidFaceConfigurable {

  /** {@return 最大容量（mB）} */
  int getCapacity();

  /** {@return 当前储存液量（mB）} */
  int getFluidAmount();

  /** {@return 当前流体栈} */
  FluidStack getFluid();

  /** 客户端数据槽同步液量。 */
  void setFluidAmountClient(int amount);

  /** {@return 方块实体所在世界坐标} */
  BlockPos getUnitPos();
}
