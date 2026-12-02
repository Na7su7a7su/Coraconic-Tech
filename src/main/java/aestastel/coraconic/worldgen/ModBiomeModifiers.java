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
