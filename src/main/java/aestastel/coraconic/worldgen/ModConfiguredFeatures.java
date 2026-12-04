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
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.RandomPatchConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.SimpleBlockConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockMatchTest;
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

  /** 铅矿石配置特征键。 / Configured feature key for lead ore veins. */
  public static final ResourceKey<ConfiguredFeature<?, ?>> LEAD_ORE_FEATURE =
    createKey("lead_ore_feature");

  /** 银矿石配置特征键。 / Configured feature key for silver ore veins. */
  public static final ResourceKey<ConfiguredFeature<?, ?>> SILVER_ORE_FEATURE =
    createKey("silver_ore_feature");

  public static final ResourceKey<ConfiguredFeature<?, ?>> DUSK_ORE_FEATURE =
    createKey("dusk_ore_feature");
  public static final ResourceKey<
    ConfiguredFeature<?, ?>
  > NETHER_DUSK_ORE_FEATURE = createKey("nether_dusk_ore_feature");
  public static final ResourceKey<
    ConfiguredFeature<?, ?>
  > END_DUSK_ORE_FEATURE = createKey("end_dusk_ore_feature");

  /** 黄昏花簇配置特征键。 / Configured feature key for dusk flower patches. */
  public static final ResourceKey<
    ConfiguredFeature<?, ?>
  > DUSK_FLOWER_FEATURE = createKey("dusk_flower_feature");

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
    RuleTest netherReplace = new TagMatchTest(BlockTags.BASE_STONE_NETHER);
    RuleTest endReplace = new BlockMatchTest(Blocks.END_STONE);

    List<OreConfiguration.TargetBlockState> overworldTargetsTin = List.of(
      OreConfiguration.target(
        stoneReplace,
        ModBlocks.TIN_ORE.get().defaultBlockState()
      ),
      OreConfiguration.target(
        deepslateReplace,
        ModBlocks.DEEPSLAT_TIN_ORE.get().defaultBlockState()
      )
    );
    List<OreConfiguration.TargetBlockState> overworldTargetsLead = List.of(
      OreConfiguration.target(
        stoneReplace,
        ModBlocks.LEAD_ORE.get().defaultBlockState()
      ),
      OreConfiguration.target(
        deepslateReplace,
        ModBlocks.DEEPSLAT_LEAD_ORE.get().defaultBlockState()
      )
    );
    List<OreConfiguration.TargetBlockState> overworldTargetsSilver = List.of(
      OreConfiguration.target(
        stoneReplace,
        ModBlocks.SILVER_ORE.get().defaultBlockState()
      ),
      OreConfiguration.target(
        deepslateReplace,
        ModBlocks.DEEPSLATE_SILVER_ORE.get().defaultBlockState()
      )
    );
    List<OreConfiguration.TargetBlockState> overworldTargetsDusk = List.of(
      OreConfiguration.target(
        stoneReplace,
        ModBlocks.DUSK_ORE.get().defaultBlockState()
      ),
      OreConfiguration.target(
        deepslateReplace,
        ModBlocks.DEEPSLATE_DUSK_ORE.get().defaultBlockState()
      )
    );
    List<OreConfiguration.TargetBlockState> netherTargetsDusk = List.of(
      OreConfiguration.target(
        netherReplace,
        ModBlocks.NETHER_DUSK_ORE.get().defaultBlockState()
      )
    );
    List<OreConfiguration.TargetBlockState> endTargetsDusk = List.of(
      OreConfiguration.target(
        endReplace,
        ModBlocks.END_DUSK_ORE.get().defaultBlockState()
      )
    );

    // 注册主世界锡矿脉配置：单个矿脉最大包含 12 个方块。
    // Register overworld tin ore vein configuration with vein size 12.
    FeatureUtils.register(
      context,
      TIN_ORE_FEATURE,
      Feature.ORE,
      new OreConfiguration(overworldTargetsTin, 12)
    );
    // 注册主世界铅矿脉配置：单个矿脉最多 10 个方块，同时覆盖石头与深板岩。
    // Register overworld lead ore veins with vein size 10 across stone and deepslate.
    FeatureUtils.register(
      context,
      LEAD_ORE_FEATURE,
      Feature.ORE,
      new OreConfiguration(overworldTargetsLead, 10)
    );
    // 注册主世界银矿脉配置：单个矿脉最多 8 个方块，空气暴露丢弃率为 0.1F。
    // Register overworld silver ore veins with vein size 8 and 0.1F air-exposure discard chance.
    FeatureUtils.register(
      context,
      SILVER_ORE_FEATURE,
      Feature.ORE,
      new OreConfiguration(overworldTargetsSilver, 8, 0.1F)
    );
    // 注册主世界黄昏矿脉配置：单个矿脉最多 3 个方块，空气暴露丢弃率为 0.2F，同时覆盖石头与深板岩。
    // Register overworld dusk ore veins with vein size 3 and 0.2F air-exposure discard chance across stone and deepslate.
    FeatureUtils.register(
      context,
      DUSK_ORE_FEATURE,
      Feature.ORE,
      new OreConfiguration(overworldTargetsDusk, 3, 0.2F)
    );
    // 注册下界黄昏矿脉配置：单个矿脉最多 3 个方块。
    // Register nether dusk ore veins with vein size 3.
    FeatureUtils.register(
      context,
      NETHER_DUSK_ORE_FEATURE,
      Feature.ORE,
      new OreConfiguration(netherTargetsDusk, 3)
    );
    // 注册末地黄昏矿脉配置：单个矿脉最多 3 个方块。
    // Register end dusk ore veins with vein size 3.
    FeatureUtils.register(
      context,
      END_DUSK_ORE_FEATURE,
      Feature.ORE,
      new OreConfiguration(endTargetsDusk, 3)
    );
    // 注册黄昏花簇配置：小规模花簇（12 次尝试，水平半径 4、垂直半径 2），仅替换空气方块。
    // Register dusk flower patch configuration: small sparse patches (12 tries, spread 4x2) into empty blocks.
    FeatureUtils.register(
      context,
      DUSK_FLOWER_FEATURE,
      Feature.FLOWER,
      new RandomPatchConfiguration(
        12,
        4,
        2,
        PlacementUtils.onlyWhenEmpty(
          Feature.SIMPLE_BLOCK,
          new SimpleBlockConfiguration(
            BlockStateProvider.simple(ModBlocks.DUSK_FLOWER.get())
          )
        )
      )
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
