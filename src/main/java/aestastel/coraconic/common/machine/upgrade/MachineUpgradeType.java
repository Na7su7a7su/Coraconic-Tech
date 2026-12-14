/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.machine.upgrade;

import aestastel.coraconic.common.item.ModItems;
import net.minecraft.world.item.Item;

/**
 * 机器插件升级项目枚举。
 *
 * <p>定义所有可加装到工作机器的升级属性类别与默认最大堆叠数量。具体加成曲线由
 * {@link MachineUpgradeTable} 按升级类型与已安装数量查表决定。
 *
 * <p>Enumeration of machine upgrade plugin types. Multipliers by installed
 * count are looked up in {@link MachineUpgradeTable}.
 */
public enum MachineUpgradeType {
  /** 运行速度：缩短配方加工耗时。 */
  SPEED("speed", 8),
  /** 能量存储：提升机器内部能量缓存上限。 */
  ENERGY_STORAGE("energy_storage", 8),
  /** 能量消耗：降低配方加工的能量消耗。 */
  ENERGY_CONSUMPTION("energy_consumption", 8),
  /** 批处理：允许单个线程单次同时处理多个物品。 */
  BATCH("batch", 8);

  public static final int COUNT = values().length;

  private final String id;
  private final int defaultMaxCount;

  MachineUpgradeType(String id, int defaultMaxCount) {
    this.id = id;
    this.defaultMaxCount = defaultMaxCount;
  }

  /** {@return 稳定的升级项标识} */
  public String id() {
    return this.id;
  }

  /** {@return 该升级项默认最大可加装数量} */
  public int defaultMaxCount() {
    return this.defaultMaxCount;
  }

  /** {@return 升级项显示名翻译键} */
  public String translationKey() {
    return "gui.coraconic.upgrade." + this.id;
  }

  /** {@return 对应的插件物品} */
  public Item pluginItem() {
    return switch (this) {
      case SPEED -> ModItems.SPEED_UPGRADE_PLUGIN.get();
      case ENERGY_STORAGE -> ModItems.ENERGY_STORAGE_UPGRADE_PLUGIN.get();
      case ENERGY_CONSUMPTION -> ModItems.ENERGY_CONSUMPTION_UPGRADE_PLUGIN.get();
      case BATCH -> ModItems.BATCH_UPGRADE_PLUGIN.get();
    };
  }

  public static MachineUpgradeType byOrdinal(int ordinal) {
    MachineUpgradeType[] values = values();
    if (ordinal < 0 || ordinal >= values.length) {
      return SPEED;
    }
    return values[ordinal];
  }
}
