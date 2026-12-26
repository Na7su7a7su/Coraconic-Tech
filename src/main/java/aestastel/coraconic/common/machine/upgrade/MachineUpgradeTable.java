/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.machine.upgrade;

import java.util.EnumMap;
import java.util.Map;

/**
 * 机器插件数值查表（按升级项枚举与已安装数量索引）。
 *
 * <p>各数组下标 {@code 0..N} 对应已加装 {@code 0..N} 个该类型插件时的倍率：
 * <ul>
 *   <li>{@link MachineUpgradeType#SPEED}：速度倍率（越大耗时越短，实际耗时 = 基础耗时 / 倍率）；</li>
 *   <li>{@link MachineUpgradeType#ENERGY_STORAGE}：容量倍率（实际容量 = 基础容量 × 倍率）；</li>
 *   <li>{@link MachineUpgradeType#ENERGY_CONSUMPTION}：能耗倍率（越小越省电，实际能耗 = 基础能耗 × 倍率）。</li>
 * </ul>
 *
 * <p>采用经典指数成长曲线（0..8 个插件）：
 * <ul>
 *   <li>{@link MachineUpgradeType#SPEED}：按 {@code 24^(n/8)} 成长，满级 8 个为 {@code 24.00x}；</li>
 *   <li>{@link MachineUpgradeType#ENERGY_STORAGE}：按 {@code 10^(n/8)} 成长，满级 8 个为 {@code 10.00x}；</li>
 *   <li>{@link MachineUpgradeType#ENERGY_CONSUMPTION}：按 {@code 10^(-n/8)} 递减，满级 8 个为 {@code 0.10x}（省电 90%）；</li>
 *   <li>{@link MachineUpgradeType#BATCH}：阶梯批处理数量 {@code 1, 2, 4, 8, 12, 16, 24, 32, 64}，满级单次最多同时处理 64 个。</li>
 * </ul>
 *
 * <p>Lookup table mapping {@link MachineUpgradeType} and installed counts (0..8)
 * to exponential runtime performance multipliers.
 */
public final class MachineUpgradeTable {

  private static final Map<MachineUpgradeType, double[]> MULTIPLIER_TABLES =
    new EnumMap<>(MachineUpgradeType.class);

  static {
    // 下标 0..8 对应安装 0..8 个插件时的倍率（方案 B 指数成长，速度 8 级上限 24.00x）
    MULTIPLIER_TABLES.put(
      MachineUpgradeType.SPEED,
      new double[] {
        1.00D,
        1.49D,
        2.21D,
        3.29D,
        4.90D,
        7.29D,
        10.84D,
        16.13D,
        24.00D
      }
    );
    MULTIPLIER_TABLES.put(
      MachineUpgradeType.ENERGY_STORAGE,
      new double[] {
        1.00D,
        1.33D,
        1.78D,
        2.37D,
        3.16D,
        4.22D,
        5.62D,
        7.50D,
        10.00D
      }
    );
    MULTIPLIER_TABLES.put(
      MachineUpgradeType.ENERGY_CONSUMPTION,
      new double[] {
        1.00D,
        0.75D,
        0.56D,
        0.42D,
        0.32D,
        0.24D,
        0.18D,
        0.13D,
        0.10D
      }
    );
    MULTIPLIER_TABLES.put(
      MachineUpgradeType.BATCH,
      new double[] {
        1.0D,
        2.0D,
        4.0D,
        8.0D,
        12.0D,
        16.0D,
        24.0D,
        32.0D,
        64.0D
      }
    );
    MULTIPLIER_TABLES.put(
      MachineUpgradeType.CAPACITY,
      new double[] {
        1.0D,
        2.0D,
        3.0D,
        4.0D,
        5.0D,
        8.0D,
        10.0D,
        12.0D,
        16.0D
      }
    );
  }

  private static final int[] BATCH_COUNTS = {
    1,
    2,
    4,
    8,
    12,
    16,
    24,
    32,
    64
  };

  private static final int[] CAPACITY_MULTIPLIERS = {
    1,
    2,
    3,
    4,
    5,
    8,
    10,
    12,
    16
  };

  private MachineUpgradeTable() {}

  /** {@return 指定升级项允许加装的最大数量} */
  public static int maxCount(MachineUpgradeType type) {
    double[] table = MULTIPLIER_TABLES.get(type);
    return table != null && table.length > 0
      ? table.length - 1
      : type.defaultMaxCount();
  }

  /** {@return 指定升级项在已加装 {@code count} 个时的查表倍率} */
  public static double multiplier(MachineUpgradeType type, int count) {
    double[] table = MULTIPLIER_TABLES.get(type);
    if (table == null || table.length == 0) {
      return 1.0D;
    }
    int clamped = Math.max(0, Math.min(count, table.length - 1));
    return table[clamped];
  }

  /** {@return 经运行速度插件调整后的实际加工耗时（tick，至少为 1）} */
  public static int effectiveProcessTime(int baseTime, int speedCount) {
    if (baseTime <= 0) {
      return 0;
    }
    double speedMult = Math.max(
      0.01D,
      multiplier(MachineUpgradeType.SPEED, speedCount)
    );
    return Math.max(1, (int) Math.round(baseTime / speedMult));
  }

  /** {@return 经能量存储插件调整后的实际能量容量（FE，至少为 1）} */
  public static long effectiveEnergyCapacity(
    long baseCapacity,
    int storageCount
  ) {
    if (baseCapacity <= 0L) {
      return 0L;
    }
    double storageMult = Math.max(
      0.01D,
      multiplier(MachineUpgradeType.ENERGY_STORAGE, storageCount)
    );
    return Math.max(1L, Math.round(baseCapacity * storageMult));
  }

  /** {@return 经能量消耗插件调整后的配方总耗能（FE，至少为 1）} */
  public static long effectiveEnergyCost(
    long baseEnergy,
    int consumptionCount
  ) {
    if (baseEnergy <= 0L) {
      return 0L;
    }
    double energyMult = Math.max(
      0.01D,
      multiplier(MachineUpgradeType.ENERGY_CONSUMPTION, consumptionCount)
    );
    return Math.max(1L, Math.round(baseEnergy * energyMult));
  }

  /** {@return 安装 {@code batchCount} 个批处理插件时单线程单次最多同时处理的物品数量} */
  public static int batchSize(int batchCount) {
    int clamped = Math.max(0, Math.min(batchCount, BATCH_COUNTS.length - 1));
    return BATCH_COUNTS[clamped];
  }

  /** {@return 安装 {@code capacityCount} 个扩容插件时物品箱柜式存储单元的容量倍率（1/2/3/4/5/8/10/12/16）} */
  public static int capacityMultiplier(int capacityCount) {
    int clamped = Math.max(
      0,
      Math.min(capacityCount, CAPACITY_MULTIPLIERS.length - 1)
    );
    return CAPACITY_MULTIPLIERS[clamped];
  }

  /** {@return 经能量消耗插件调整后的每 tick 耗能（FE/t，至少为 1）} */
  public static int effectiveEnergyPerTick(
    int baseEnergyPerTick,
    int consumptionCount
  ) {
    if (baseEnergyPerTick <= 0) {
      return 0;
    }
    double energyMult = Math.max(
      0.01D,
      multiplier(MachineUpgradeType.ENERGY_CONSUMPTION, consumptionCount)
    );
    return Math.max(1, (int) Math.round(baseEnergyPerTick * energyMult));
  }
}
