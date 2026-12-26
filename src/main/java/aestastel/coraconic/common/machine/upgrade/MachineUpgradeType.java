/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.machine.upgrade;

import aestastel.coraconic.common.compat.MekanismCompat;
import aestastel.coraconic.common.item.MachineUpgradeItem;
import aestastel.coraconic.common.item.ModItems;
import java.util.EnumSet;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * 机器插件升级项目枚举。
 *
 * <p>定义所有可加装到工作机器或专用设备的升级属性类别与默认最大堆叠数量。
 * 具体加成曲线由 {@link MachineUpgradeTable} 按升级类型与已安装数量查表决定。
 */
public enum MachineUpgradeType {
  /** 运行速度：缩短配方加工耗时。 */
  SPEED("speed", 8),
  /** 能量存储：提升机器内部能量缓存上限。 */
  ENERGY_STORAGE("energy_storage", 8),
  /** 能量消耗：降低配方加工的能量消耗。 */
  ENERGY_CONSUMPTION("energy_consumption", 8),
  /** 批处理：允许单个线程单次同时处理多个物品。 */
  BATCH("batch", 8),
  /** 回填升级（主动采矿机专用，上限 1 个）：按维度与矿石种类自动回填对应围岩。 */
  BACKFILL("backfill", 1),
  /** 凝固升级（主动采矿机/区块破坏器专用，上限 1 个）：将范围内的水源与熔岩源固化为浮冰与黑曜石，流动流体直接清除。 */
  SOLIDIFICATION("solidification", 1),
  /** 边界升级（主动采矿机/区块破坏器专用，上限 1 个）：在挖掘范围外 1 格的任意流体处生成范围边界方块。 */
  BOUNDARY("boundary", 1),
  /** 除水升级（主动采矿机/区块破坏器专用，上限 1 个）：清除范围内所有水体，含水方块仅排干保留数据，海带海草先采集后除水。 */
  DEWATERING("dewatering", 1),
  /** 过滤升级（通用机械联动，流体提取泵专用，上限 1 个）：使用 {@code mekanism:upgrade_filter}，抽水时输出重水 {@code mekanism:heavy_water}。 */
  FILTER("filter", 1),
  /** 扩容升级（物品箱柜式存储单元独占，上限 8 个）：按 ×2/×3/×4/×5/×8/×10/×12/×16 倍率提升抽屉容量。 */
  CAPACITY("capacity", 8);

  /** 普通加工机器默认支持的 4 类通用升级插件。 */
  public static final EnumSet<MachineUpgradeType> STANDARD_MACHINE_UPGRADES =
    EnumSet.of(SPEED, ENERGY_STORAGE, ENERGY_CONSUMPTION, BATCH);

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

  /** {@return 对应的插件物品；外部联动插件在对应模组未加载时可能返回 {@code null}} */
  public @Nullable Item pluginItem() {
    return switch (this) {
      case SPEED -> ModItems.SPEED_UPGRADE_PLUGIN.get();
      case ENERGY_STORAGE -> ModItems.ENERGY_STORAGE_UPGRADE_PLUGIN.get();
      case ENERGY_CONSUMPTION -> ModItems.ENERGY_CONSUMPTION_UPGRADE_PLUGIN.get();
      case BATCH -> ModItems.BATCH_UPGRADE_PLUGIN.get();
      case BACKFILL -> ModItems.BACKFILL_UPGRADE_PLUGIN.get();
      case SOLIDIFICATION -> ModItems.SOLIDIFICATION_UPGRADE_PLUGIN.get();
      case BOUNDARY -> ModItems.BOUNDARY_UPGRADE_PLUGIN.get();
      case DEWATERING -> ModItems.DEWATERING_UPGRADE_PLUGIN.get();
      case FILTER -> MekanismCompat.getFilterUpgradeItem();
      case CAPACITY -> ModItems.CAPACITY_UPGRADE_PLUGIN.get();
    };
  }

  /**
   * 从物品堆解析对应的机器升级类型（支持本模组插件与外部模组联动升级物品）。
   */
  public static @Nullable MachineUpgradeType fromStack(ItemStack stack) {
    if (stack.isEmpty()) {
      return null;
    }
    if (stack.getItem() instanceof MachineUpgradeItem upgradeItem) {
      return upgradeItem.getUpgradeType();
    }
    if (MekanismCompat.isFilterUpgradeItem(stack)) {
      return FILTER;
    }
    return null;
  }

  public static MachineUpgradeType byOrdinal(int ordinal) {
    MachineUpgradeType[] values = values();
    if (ordinal < 0 || ordinal >= values.length) {
      return SPEED;
    }
    return values[ordinal];
  }
}
