/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.transfer;

import aestastel.coraconic.common.machine.MachineTier;
import java.util.EnumMap;
import java.util.Map;

/**
 * 转运传递系统 48 个节点规格（3 类型 × 4 角色 × 4 等级）的集中配置表。
 *
 * <p>Central specification table for all 48 transfer relay node profiles
 * (3 types × 4 roles × 4 tiers).
 */
public final class TransferProfiles {

  private static final int[] MAX_LINKS_BY_TIER = { 4, 8, 16, 32 };

  private static final long[] ENERGY_RATE_BY_TIER = {
    32_000L,
    128_000L,
    2_048_000L,
    16_384_000L,
  };
  private static final long[] ENERGY_CAPACITY_BY_TIER = {
    128_000L,
    720_000L,
    16_000_000L,
    96_000_000L,
  };

  private static final long[] FLUID_RATE_BY_TIER = {
    500L,
    4_000L,
    16_000L,
    80_000L,
  };
  private static final long[] FLUID_CAPACITY_BY_TIER = {
    4_000L,
    16_000L,
    64_000L,
    256_000L,
  };

  /** 物品泵速 16/64/144/512 个/s 折算为每 5 tick 搬运 4/16/36/128 个（运行时按每 tick 平滑令牌桶调度）。 */
  private static final int ITEM_TICK_INTERVAL = 5;
  private static final long[] ITEM_PER_CYCLE_BY_TIER = { 4L, 16L, 36L, 128L };
  private static final int[] ITEM_SLOTS_BY_TIER = { 8, 48, 96, 128 };

  private static final Map<
    TransferType,
    Map<TransferNodeRole, Map<MachineTier, TransferNodeProfile>>
  > PROFILES = new EnumMap<>(TransferType.class);

  static {
    for (TransferType type : TransferType.values()) {
      Map<TransferNodeRole, Map<MachineTier, TransferNodeProfile>> roleMap =
        new EnumMap<>(TransferNodeRole.class);
      for (TransferNodeRole role : TransferNodeRole.values()) {
        Map<MachineTier, TransferNodeProfile> tierMap = new EnumMap<>(
          MachineTier.class
        );
        for (MachineTier tier : MachineTier.values()) {
          tierMap.put(tier, buildProfile(type, role, tier));
        }
        roleMap.put(role, tierMap);
      }
      PROFILES.put(type, roleMap);
    }
  }

  private TransferProfiles() {}

  public static TransferNodeProfile get(
    TransferType type,
    TransferNodeRole role,
    MachineTier tier
  ) {
    return PROFILES.get(type).get(role).get(tier);
  }

  private static TransferNodeProfile buildProfile(
    TransferType type,
    TransferNodeRole role,
    MachineTier tier
  ) {
    int idx = tier.index();
    int maxLinks = MAX_LINKS_BY_TIER[idx];
    int maxTargetFaces = role == TransferNodeRole.EMITTER ? maxLinks : 0;

    return switch (type) {
      case ENERGY -> new TransferNodeProfile(
        type,
        role,
        tier,
        role.range(),
        ENERGY_RATE_BY_TIER[idx],
        role == TransferNodeRole.TERMINAL ? ENERGY_CAPACITY_BY_TIER[idx] : 0L,
        0,
        1,
        maxLinks,
        maxTargetFaces
      );
      case FLUID -> new TransferNodeProfile(
        type,
        role,
        tier,
        role.range(),
        FLUID_RATE_BY_TIER[idx],
        role == TransferNodeRole.TERMINAL ? FLUID_CAPACITY_BY_TIER[idx] : 0L,
        0,
        1,
        maxLinks,
        maxTargetFaces
      );
      case ITEM -> new TransferNodeProfile(
        type,
        role,
        tier,
        role.range(),
        ITEM_PER_CYCLE_BY_TIER[idx],
        0L,
        role == TransferNodeRole.TERMINAL ? ITEM_SLOTS_BY_TIER[idx] : 0,
        ITEM_TICK_INTERVAL,
        maxLinks,
        maxTargetFaces
      );
    };
  }
}
