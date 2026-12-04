/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.worldgen;

import aestastel.coraconic.CoraconicTech;
import java.util.List;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.HeightRangePlacement;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.placement.RarityFilter;

/**
 * 世界生成放置特征定义：控制矿石特征在区块内的生成次数、水平散布与垂直高度范围。
 *
 * <p>Worldgen placed feature definitions: controls chunk placement count,
 * horizontal spread, and vertical height range for mod ore features.
 */
public class ModPlacementFeature {

  /** 锡矿石放置特征键。 / Placed feature key for tin ore generation. */
  public static final ResourceKey<PlacedFeature> TIN_ORE_PLACED_KEY = createKey(
    "tin_ore_placed_key"
  );

  /** 铅矿石放置特征键。 / Placed feature key for lead ore generation. */
  public static final ResourceKey<PlacedFeature> LEAD_ORE_PLACED_KEY =
    createKey("lead_ore_placed_key");

  /** 银矿石放置特征键。 / Placed feature key for silver ore generation. */
  public static final ResourceKey<PlacedFeature> SILVER_ORE_PLACED_KEY =
    createKey("silver_ore_placed_key");

  /** 主世界黄昏矿石放置特征键。 / Placed feature key for overworld dusk ore. */
  public static final ResourceKey<PlacedFeature> DUSK_ORE_PLACED_KEY = createKey(
    "dusk_ore_placed_key"
  );

  /**
   * 主世界黄昏矿石稀有放置特征键。
   *
   * <p>Placed feature key for the rare overworld dusk ore pass.
   */
  public static final ResourceKey<PlacedFeature> DUSK_ORE_RARE_PLACED_KEY =
    createKey("dusk_ore_rare_placed_key");

  /** 下界黄昏矿石放置特征键。 / Placed feature key for nether dusk ore. */
  public static final ResourceKey<PlacedFeature> NETHER_DUSK_ORE_PLACED_KEY =
    createKey("nether_dusk_ore_placed_key");

  /** 末地黄昏矿石放置特征键。 / Placed feature key for end dusk ore. */
  public static final ResourceKey<PlacedFeature> END_DUSK_ORE_PLACED_KEY =
    createKey("end_dusk_ore_placed_key");

  /** 黄昏花放置特征键。 / Placed feature key for rare dusk flower patches. */
  public static final ResourceKey<PlacedFeature> DUSK_FLOWER_PLACED_KEY =
    createKey("dusk_flower_placed_key");

  /**
   * 引导注册所有放置特征。
   *
   * <p>Bootstraps all mod placed features into the datapack registry.
   */
  public static void bootstrap(BootstrapContext<PlacedFeature> context) {
    HolderGetter<ConfiguredFeature<?, ?>> holderGetter = context.lookup(
      Registries.CONFIGURED_FEATURE
    );

    // 主世界锡矿：每区块 12 次生成尝试，在 Y = -64 至 128 区间内均匀分布。
    // Overworld tin ore: 12 attempts per chunk, uniformly distributed from Y = -64 to 128.
    PlacementUtils.register(
      context,
      TIN_ORE_PLACED_KEY,
      holderGetter.getOrThrow(ModConfiguredFeatures.TIN_ORE_FEATURE),
      commonOrePlacement(
        8,
        HeightRangePlacement.uniform(
          VerticalAnchor.absolute(-64),
          VerticalAnchor.absolute(128)
        )
      )
    );
    // 主世界铅矿：每区块 8 次生成尝试，在 Y = -64 至 64 区间内均匀分布。
    // Overworld lead ore: 8 attempts per chunk, uniformly distributed from Y = -64 to 64.
    PlacementUtils.register(
      context,
      LEAD_ORE_PLACED_KEY,
      holderGetter.getOrThrow(ModConfiguredFeatures.LEAD_ORE_FEATURE),
      commonOrePlacement(
        8,
        HeightRangePlacement.uniform(
          VerticalAnchor.absolute(-64),
          VerticalAnchor.absolute(64)
        )
      )
    );
    // 主世界银矿：每区块 4 次生成尝试，在 Y = -64 至 32 区间内均匀分布。
    // Overworld silver ore: 4 attempts per chunk, uniformly distributed from Y = -64 to 32.
    PlacementUtils.register(
      context,
      SILVER_ORE_PLACED_KEY,
      holderGetter.getOrThrow(ModConfiguredFeatures.SILVER_ORE_FEATURE),
      commonOrePlacement(
        4,
        HeightRangePlacement.uniform(
          VerticalAnchor.absolute(-64),
          VerticalAnchor.absolute(32)
        )
      )
    );
    // 主世界黄昏矿：每区块 2 次尝试，在 Y = -64 至 20 区间内呈三角形分布。
    // Overworld dusk ore: 2 attempts per chunk, triangle distribution from Y = -64 to 20.
    PlacementUtils.register(
      context,
      DUSK_ORE_PLACED_KEY,
      holderGetter.getOrThrow(ModConfiguredFeatures.DUSK_ORE_FEATURE),
      commonOrePlacement(
        2,
        HeightRangePlacement.triangle(
          VerticalAnchor.absolute(-64),
          VerticalAnchor.absolute(20)
        )
      )
    );
    // 主世界黄昏矿稀有补充：在相同高度区间内再执行一次低概率尝试。
    // Rare overworld dusk ore pass: one additional low-chance attempt in the same height range.
    PlacementUtils.register(
      context,
      DUSK_ORE_RARE_PLACED_KEY,
      holderGetter.getOrThrow(ModConfiguredFeatures.DUSK_ORE_FEATURE),
      rareOrePlacement(
        1,
        HeightRangePlacement.uniform(
          VerticalAnchor.absolute(-64),
          VerticalAnchor.absolute(20)
        )
      )
    );
    // 下界黄昏矿：每区块 2 次尝试，覆盖下界可建造高度。
    // Nether dusk ore: 2 attempts per chunk across the nether build height.
    PlacementUtils.register(
      context,
      NETHER_DUSK_ORE_PLACED_KEY,
      holderGetter.getOrThrow(ModConfiguredFeatures.NETHER_DUSK_ORE_FEATURE),
      commonOrePlacement(
        2,
        HeightRangePlacement.uniform(
          VerticalAnchor.absolute(0),
          VerticalAnchor.absolute(128)
        )
      )
    );
    // 末地黄昏矿：每区块 12 次尝试，在 Y = 20 至 72 区间内均匀分布。
    // End dusk ore: 12 attempts per chunk, uniformly distributed from Y = 20 to 72.
    PlacementUtils.register(
      context,
      END_DUSK_ORE_PLACED_KEY,
      holderGetter.getOrThrow(ModConfiguredFeatures.END_DUSK_ORE_FEATURE),
      commonOrePlacement(
        12,
        HeightRangePlacement.uniform(
          VerticalAnchor.absolute(20),
          VerticalAnchor.absolute(72)
        )
      )
    );
    // 黄昏花：平均每 48 个有效区块在地表尝试生成 1 簇稀疏花丛。
    // Dusk flower: spawns a sparse surface flower patch on average once every 48 valid chunks.
    PlacementUtils.register(
      context,
      DUSK_FLOWER_PLACED_KEY,
      holderGetter.getOrThrow(ModConfiguredFeatures.DUSK_FLOWER_FEATURE),
      RarityFilter.onAverageOnceEvery(48),
      InSquarePlacement.spread(),
      PlacementUtils.HEIGHTMAP,
      BiomeFilter.biome()
    );
  }

  /**
   * 创建属于本模组命名空间的放置特征资源键。
   *
   * <p>Creates a {@link PlacedFeature} resource key under the mod namespace.
   */
  public static ResourceKey<PlacedFeature> createKey(String name) {
    return ResourceKey.create(
      Registries.PLACED_FEATURE,
      ResourceLocation.fromNamespaceAndPath(CoraconicTech.MODID, name)
    );
  }

  /**
   * 构建标准矿石放置修饰器列表：数量/稀有度 → 区块内随机水平散布 → 高度范围 → 群系过滤。
   *
   * <p>Builds the standard ore placement modifier pipeline: count/rarity,
   * in-square horizontal spread, height range, and biome filter.
   */
  private static List<PlacementModifier> orePlacement(
    PlacementModifier countPlacement,
    PlacementModifier heightRange
  ) {
    return List.of(
      countPlacement,
      InSquarePlacement.spread(),
      heightRange,
      BiomeFilter.biome()
    );
  }

  /**
   * 构建固定每区块尝试次数的常见矿石放置修饰器列表。
   *
   * <p>Builds a common ore placement modifier list with a fixed attempts count per chunk.
   */
  private static List<PlacementModifier> commonOrePlacement(
    int count,
    PlacementModifier heightRange
  ) {
    return orePlacement(CountPlacement.of(count), heightRange);
  }

  /**
   * 构建按平均区块间隔触发的稀有矿石放置修饰器列表。
   *
   * <p>Builds a rare ore placement modifier list triggered once every
   * {@code chance} chunks on average.
   */
  private static List<PlacementModifier> rareOrePlacement(
    int chance,
    PlacementModifier heightRange
  ) {
    return orePlacement(RarityFilter.onAverageOnceEvery(chance), heightRange);
  }
}
