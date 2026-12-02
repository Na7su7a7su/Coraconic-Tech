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
import aestastel.coraconic.common.block.ModBlocks;
import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.features.FeatureUtils;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;
import net.minecraft.world.level.levelgen.structure.templatesystem.RuleTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.TagMatchTest;

/**
 * 世界生成配置特征定义：声明模组矿石等世界生成地物的配置特征与引导方法。
 *
 * <p>Worldgen configured feature definitions: declares configured feature keys
 * and bootstrap entries for mod ore veins.
 */
public class ModConfiguredFeatures {

  /** 锡矿石配置特征键。 / Configured feature key for tin ore veins. */
  public static final ResourceKey<ConfiguredFeature<?, ?>> TIN_ORE_FEATURE =
    createKey("tin_ore_feature");

  /**
   * 引导注册所有配置特征。
   *
   * <p>Bootstraps all mod configured features into the datapack registry.
   */
  public static void bootstrap(
    BootstrapContext<ConfiguredFeature<?, ?>> context
  ) {
    // 分别匹配主世界石头层与深板岩层可替换矿石的方块标签。
    // Match replaceable stone-layer and deepslate-layer ore host block tags.
    RuleTest stoneReplace = new TagMatchTest(BlockTags.STONE_ORE_REPLACEABLES);
    RuleTest deepslateReplace = new TagMatchTest(
      BlockTags.DEEPSLATE_ORE_REPLACEABLES
    );

    List<OreConfiguration.TargetBlockState> overworldTargets = List.of(
      OreConfiguration.target(
        stoneReplace,
        ModBlocks.TIN_ORE.get().defaultBlockState()
      ),
      OreConfiguration.target(
        deepslateReplace,
        ModBlocks.DEEPSLAT_TIN_ORE.get().defaultBlockState()
      )
    );

    // 注册主世界锡矿脉配置：单个矿脉最大包含 12 个方块。
    // Register overworld tin ore vein configuration with vein size 12.
    FeatureUtils.register(
      context,
      TIN_ORE_FEATURE,
      Feature.ORE,
      new OreConfiguration(overworldTargets, 12)
    );
  }

  /**
   * 创建属于本模组命名空间的配置特征资源键。
   *
   * <p>Creates a {@link ConfiguredFeature} resource key under the mod namespace.
   */
  public static ResourceKey<ConfiguredFeature<?, ?>> createKey(String name) {
    return ResourceKey.create(
      Registries.CONFIGURED_FEATURE,
      ResourceLocation.fromNamespaceAndPath(CoraconicTech.MODID, name)
    );
  }
}
