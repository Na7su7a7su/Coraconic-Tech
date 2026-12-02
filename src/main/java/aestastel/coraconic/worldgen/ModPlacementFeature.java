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
        12,
        HeightRangePlacement.uniform(
          VerticalAnchor.absolute(-64),
          VerticalAnchor.absolute(128)
        )
      )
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
}
