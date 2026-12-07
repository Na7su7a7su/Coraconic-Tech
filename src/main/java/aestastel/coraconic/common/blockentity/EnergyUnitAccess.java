/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.blockentity;

import aestastel.coraconic.common.energy.EnergyFaceConfigurable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.Container;

/**
 * 能量存储单元方块实体的公共访问接口，供 {@link aestastel.coraconic.common.menu.EnergyStorageUnitMenu}
 * 复用在常规能量存储单元与创造能量单元之间。
 *
 * <p>Shared interface for energy storage unit block entities so the regular and
 * creative energy unit menus reuse one menu and screen.
 */
public interface EnergyUnitAccess extends Container, EnergyFaceConfigurable {

  /** {@return 当前储存的能量（FE）} */
  long getEnergyStoredLong();

  /** {@return 最大容量（FE）} */
  long getCapacityLong();

  /** 客户端数据槽同步写入能量值。 */
  void setEnergyStored(long value);

  /** {@return 方块实体所在世界坐标} */
  BlockPos getUnitPos();
}
