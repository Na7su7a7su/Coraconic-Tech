/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.reactor;

/**
 * 共振热核反应堆等级规格：
 * <ul>
 *   <li>{@link #STANDARD}：基础 5×5×5 外框（固定 3×3×3 内腔）</li>
 *   <li>{@link #ADVANCED}：高级动态反应堆，允许 5~13 × 5~13 × 5~13 内腔（外框 7~15 × 7~15 × 7~15）自由组合，
 *       按燃料棒柱高度与内腔体积缩放发电与热容</li>
 * </ul>
 */
public enum ResonanceReactorTier {
  STANDARD(
    "standard",
    3,
    3,
    64_000_000L,
    10_000_000L,
    64_000
  ),
  ADVANCED(
    "advanced",
    5,
    13,
    2_000_000_000L,
    2_000_000_000L,
    512_000
  );

  public static final int MAX_ADVANCED_INTERIOR_SIDE = 13;
  public static final int MAX_ADVANCED_FUEL_COLUMNS =
    MAX_ADVANCED_INTERIOR_SIDE * MAX_ADVANCED_INTERIOR_SIDE;

  private final String id;
  private final int minInnerSize;
  private final int maxInnerSize;
  private final long energyCapacity;
  private final long maxEnergyOutput;
  private final int coolantCapacity;

  ResonanceReactorTier(
    String id,
    int minInnerSize,
    int maxInnerSize,
    long energyCapacity,
    long maxEnergyOutput,
    int coolantCapacity
  ) {
    this.id = id;
    this.minInnerSize = minInnerSize;
    this.maxInnerSize = maxInnerSize;
    this.energyCapacity = energyCapacity;
    this.maxEnergyOutput = maxEnergyOutput;
    this.coolantCapacity = coolantCapacity;
  }

  public String id() {
    return this.id;
  }

  public int minInnerSize() {
    return this.minInnerSize;
  }

  public int maxInnerSize() {
    return this.maxInnerSize;
  }

  public long energyCapacity() {
    return this.energyCapacity;
  }

  public long maxEnergyOutput() {
    return this.maxEnergyOutput;
  }

  public int coolantCapacity() {
    return this.coolantCapacity;
  }

  public boolean isAdvanced() {
    return this == ADVANCED;
  }

  /**
   * 单燃料柱按内腔高度缩放发电倍率（以基础 3 格高度为 1.0×，13 格高度为 4.33×）。
   */
  public double heightPowerScale(int innerH) {
    if (this == STANDARD || innerH <= 3) {
      return 1.0D;
    }
    return innerH / 3.0D;
  }

  /**
   * 单燃料柱按内腔高度缩放产热倍率（次线性增长，鼓励构建高塔提升热效率）。
   */
  public double heightHeatScale(int innerH) {
    if (this == STANDARD || innerH <= 3) {
      return 1.0D;
    }
    return Math.pow(innerH / 3.0D, 0.85D);
  }

  /**
   * 高级内腔容积共振倍率（5×5×5 内腔 125 格为 1.00×，13×13×13 内腔 2,197 格最高 1.50×）。
   */
  public double volumePowerMultiplier(int interiorVolume) {
    if (this == STANDARD) {
      return 1.0D;
    }
    double minVol = 5.0D * 5.0D * 5.0D;
    double maxVol = 13.0D * 13.0D * 13.0D;
    double t = Math.max(0.0D, Math.min(1.0D, (interiorVolume - minVol) / (maxVol - minVol)));
    return 1.0D + 0.50D * t;
  }

  /**
   * 高级反应堆随高度略微延长单枚燃料棒持久效率（每超过基础高度 1 格延长 5% 燃烧刻数）。
   */
  public double burnDurationMultiplier(int innerH) {
    if (this == STANDARD || innerH <= 3) {
      return 1.0D;
    }
    return 1.0D + (innerH - 3) * 0.05D;
  }
}
