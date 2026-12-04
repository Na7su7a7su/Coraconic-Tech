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
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.BiomeModifiers;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * 群系修饰器定义：将本模组的放置特征注入目标生物群系。
 *
 * <p>Biome modifier definitions: injects mod placed features into target biomes.
 */
public class ModBiomeModifiers {

  /** 向主世界群系添加锡矿石生成的修饰器键。 / Biome modifier key adding tin ore to overworld biomes. */
  public static final ResourceKey<BiomeModifier> ADD_TIN_ORE = registerKey(
    "add_tin_ore"
  );

  /** 向主世界群系添加铅矿石生成的修饰器键。 / Biome modifier key adding lead ore to overworld biomes. */
  public static final ResourceKey<BiomeModifier> ADD_LEAD_ORE = registerKey(
    "add_lead_ore"
  );

  /** 向主世界群系添加银矿石生成的修饰器键。 / Biome modifier key adding silver ore to overworld biomes. */
  public static final ResourceKey<BiomeModifier> ADD_SILVER_ORE = registerKey(
    "add_silver_ore"
  );

  /** 向主世界群系添加黄昏矿石生成的修饰器键。 / Biome modifier key adding dusk ore to overworld biomes. */
  public static final ResourceKey<BiomeModifier> ADD_DUSK_ORE = registerKey(
    "add_dusk_ore"
  );

  /** 向下界群系添加黄昏矿石生成的修饰器键。 / Biome modifier key adding dusk ore to nether biomes. */
  public static final ResourceKey<BiomeModifier> ADD_NETHER_DUSK_ORE =
    registerKey("add_nether_dusk_ore");

  /** 向末地群系添加黄昏矿石生成的修饰器键。 / Biome modifier key adding dusk ore to end biomes. */
  public static final ResourceKey<BiomeModifier> ADD_END_DUSK_ORE =
    registerKey("add_end_dusk_ore");

  /** 向指定主世界群系添加黄昏花生成的修饰器键。 / Biome modifier key adding dusk flowers to target biomes. */
  public static final ResourceKey<BiomeModifier> ADD_DUSK_FLOWER =
    registerKey("add_dusk_flower");

  /**
   * 引导注册所有群系修饰器。
   *
   * <p>Bootstraps all mod biome modifiers into the NeoForge datapack registry.
   */
  public static void bootstrap(BootstrapContext<BiomeModifier> context) {
    HolderGetter<PlacedFeature> placedFeatures = context.lookup(
      Registries.PLACED_FEATURE
    );
    HolderGetter<Biome> biomes = context.lookup(Registries.BIOME);

    // 在所有主世界群系的地下矿石生成阶段注入锡矿放置特征。
    // Inject tin ore placement into all overworld biomes during the UNDERGROUND_ORES step.
    context.register(
      ADD_TIN_ORE,
      new BiomeModifiers.AddFeaturesBiomeModifier(
        biomes.getOrThrow(BiomeTags.IS_OVERWORLD),
        HolderSet.direct(
          placedFeatures.getOrThrow(ModPlacementFeature.TIN_ORE_PLACED_KEY)
        ),
        GenerationStep.Decoration.UNDERGROUND_ORES
      )
    );

    // 在所有主世界群系的地下矿石生成阶段注入铅矿放置特征。
    // Inject lead ore placement into all overworld biomes during the UNDERGROUND_ORES step.
    context.register(
      ADD_LEAD_ORE,
      new BiomeModifiers.AddFeaturesBiomeModifier(
        biomes.getOrThrow(BiomeTags.IS_OVERWORLD),
        HolderSet.direct(
          placedFeatures.getOrThrow(ModPlacementFeature.LEAD_ORE_PLACED_KEY)
        ),
        GenerationStep.Decoration.UNDERGROUND_ORES
      )
    );

    // 在所有主世界群系的地下矿石生成阶段注入银矿放置特征。
    // Inject silver ore placement into all overworld biomes during the UNDERGROUND_ORES step.
    context.register(
      ADD_SILVER_ORE,
      new BiomeModifiers.AddFeaturesBiomeModifier(
        biomes.getOrThrow(BiomeTags.IS_OVERWORLD),
        HolderSet.direct(
          placedFeatures.getOrThrow(ModPlacementFeature.SILVER_ORE_PLACED_KEY)
        ),
        GenerationStep.Decoration.UNDERGROUND_ORES
      )
    );

    // 在所有主世界群系的地下矿石生成阶段注入黄昏矿的普通与稀有放置特征。
    // Inject both normal and rare dusk ore placements into all overworld
    // biomes during the UNDERGROUND_ORES step.
    context.register(
      ADD_DUSK_ORE,
      new BiomeModifiers.AddFeaturesBiomeModifier(
        biomes.getOrThrow(BiomeTags.IS_OVERWORLD),
        HolderSet.direct(
          placedFeatures.getOrThrow(ModPlacementFeature.DUSK_ORE_PLACED_KEY),
          placedFeatures.getOrThrow(
            ModPlacementFeature.DUSK_ORE_RARE_PLACED_KEY
          )
        ),
        GenerationStep.Decoration.UNDERGROUND_ORES
      )
    );

    // 在所有下界群系的地下矿石生成阶段注入下界黄昏矿。
    // Inject nether dusk ore into all nether biomes during UNDERGROUND_ORES.
    context.register(
      ADD_NETHER_DUSK_ORE,
      new BiomeModifiers.AddFeaturesBiomeModifier(
        biomes.getOrThrow(BiomeTags.IS_NETHER),
        HolderSet.direct(
          placedFeatures.getOrThrow(
            ModPlacementFeature.NETHER_DUSK_ORE_PLACED_KEY
          )
        ),
        GenerationStep.Decoration.UNDERGROUND_ORES
      )
    );

    // 在所有末地群系的地下矿石生成阶段注入末地黄昏矿。
    // Inject end dusk ore into all end biomes during UNDERGROUND_ORES.
    context.register(
      ADD_END_DUSK_ORE,
      new BiomeModifiers.AddFeaturesBiomeModifier(
        biomes.getOrThrow(BiomeTags.IS_END),
        HolderSet.direct(
          placedFeatures.getOrThrow(
            ModPlacementFeature.END_DUSK_ORE_PLACED_KEY
          )
        ),
        GenerationStep.Decoration.UNDERGROUND_ORES
      )
    );

    // 仅在平原、森林、丛林与繁花森林的地表植被阶段注入黄昏花。
    // Inject dusk flowers only in Plains, Forest, Jungle, and Flower Forest during VEGETAL_DECORATION.
    context.register(
      ADD_DUSK_FLOWER,
      new BiomeModifiers.AddFeaturesBiomeModifier(
        HolderSet.direct(
          biomes.getOrThrow(Biomes.PLAINS),
          biomes.getOrThrow(Biomes.FOREST),
          biomes.getOrThrow(Biomes.JUNGLE),
          biomes.getOrThrow(Biomes.FLOWER_FOREST)
        ),
        HolderSet.direct(
          placedFeatures.getOrThrow(ModPlacementFeature.DUSK_FLOWER_PLACED_KEY)
        ),
        GenerationStep.Decoration.VEGETAL_DECORATION
      )
    );
  }

  /**
   * 创建属于本模组命名空间的群系修饰器资源键。
   *
   * <p>Creates a {@link BiomeModifier} resource key under the mod namespace.
   */
  public static ResourceKey<BiomeModifier> registerKey(String name) {
    return ResourceKey.create(
      NeoForgeRegistries.Keys.BIOME_MODIFIERS,
      ResourceLocation.fromNamespaceAndPath(CoraconicTech.MODID, name)
    );
  }
}
