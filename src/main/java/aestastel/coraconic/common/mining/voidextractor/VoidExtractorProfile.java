/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.mining.voidextractor;

import aestastel.coraconic.common.machine.MachineTier;

/**
 * 虚空提矿机四阶主核的静态规格与数值配置表。
 */
public enum VoidExtractorProfile {
  PRIMITIVE(
    MachineTier.PRIMITIVE,
    "primitive",
    1,
    1,
    4,
    2,
    1_600_000L,
    32_000L,
    4_000L,
    100,
    20,
    0,
    0xFFFFFFFF
  ),
  ENHANCED(
    MachineTier.ENHANCED,
    "enhanced",
    2,
    2,
    8,
    4,
    8_000_000L,
    128_000L,
    20_000L,
    60,
    10,
    1,
    0xFFECAA4D
  ),
  ASCENDANT(
    MachineTier.ASCENDANT,
    "ascendant",
    3,
    3,
    16,
    6,
    64_000_000L,
    1_024_000L,
    120_000L,
    30,
    5,
    2,
    0xFF54D2CA
  ),
  SUPERIOR(
    MachineTier.SUPERIOR,
    "superior",
    4,
    4,
    24,
    8,
    512_000_000L,
    8_192_000L,
    640_000L,
    15,
    2,
    3,
    0xFFE05C4F
  );

  private final MachineTier tier;
  private final String id;
  private final int halfRadius;
  private final int topYOffset;
  private final int moduleSlots;
  private final int portSlots;
  private final long baseEnergyCapacity;
  private final long baseMaxEnergyInput;
  private final long baseEnergyPerTick;
  private final int basePeriodTicks;
  private final int minPeriodTicks;
  private final int tierLevel;
  private final int beamColorArgb;

  VoidExtractorProfile(
    MachineTier tier,
    String id,
    int halfRadius,
    int topYOffset,
    int moduleSlots,
    int portSlots,
    long baseEnergyCapacity,
    long baseMaxEnergyInput,
    long baseEnergyPerTick,
    int basePeriodTicks,
    int minPeriodTicks,
    int tierLevel,
    int beamColorArgb
  ) {
    this.tier = tier;
    this.id = id;
    this.halfRadius = halfRadius;
    this.topYOffset = topYOffset;
    this.moduleSlots = moduleSlots;
    this.portSlots = portSlots;
    this.baseEnergyCapacity = baseEnergyCapacity;
    this.baseMaxEnergyInput = baseMaxEnergyInput;
    this.baseEnergyPerTick = baseEnergyPerTick;
    this.basePeriodTicks = basePeriodTicks;
    this.minPeriodTicks = minPeriodTicks;
    this.tierLevel = tierLevel;
    this.beamColorArgb = beamColorArgb;
  }

  public MachineTier tier() {
    return this.tier;
  }

  public String id() {
    return this.id;
  }

  /** 水平半径 R（总宽高深 = (2R+1) × (topYOffset+2) × (2R+1)）。 */
  public int halfRadius() {
    return this.halfRadius;
  }

  /** 顶层相对主核 (y=0) 的偏移，底层固定在 y=-1。 */
  public int topYOffset() {
    return this.topYOffset;
  }

  public int width() {
    return this.halfRadius * 2 + 1;
  }

  public int height() {
    return this.topYOffset + 2;
  }

  public int moduleSlots() {
    return this.moduleSlots;
  }

  public int portSlots() {
    return this.portSlots;
  }

  public long baseEnergyCapacity() {
    return this.baseEnergyCapacity;
  }

  public long baseMaxEnergyInput() {
    return this.baseMaxEnergyInput;
  }

  public long baseEnergyPerTick() {
    return this.baseEnergyPerTick;
  }

  public int basePeriodTicks() {
    return this.basePeriodTicks;
  }

  public int minPeriodTicks() {
    return this.minPeriodTicks;
  }

  public int tierLevel() {
    return this.tierLevel;
  }

  public int beamColorArgb() {
    return this.beamColorArgb;
  }

  public static VoidExtractorProfile of(MachineTier tier) {
    return switch (tier) {
      case PRIMITIVE -> PRIMITIVE;
      case ENHANCED -> ENHANCED;
      case ASCENDANT -> ASCENDANT;
      case SUPERIOR -> SUPERIOR;
    };
  }

  public static VoidExtractorProfile byId(String id) {
    if (id != null) {
      for (VoidExtractorProfile profile : values()) {
        if (profile.id.equalsIgnoreCase(id)) {
          return profile;
        }
      }
    }
    return PRIMITIVE;
  }
}
