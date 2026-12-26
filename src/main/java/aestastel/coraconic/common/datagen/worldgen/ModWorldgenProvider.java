/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.datagen.worldgen;

import aestastel.coraconic.CoraconicTech;
import aestastel.coraconic.common.enchantment.ModEnchantments;
import aestastel.coraconic.common.trim.ModTrimMaterials;
import aestastel.coraconic.worldgen.ModBiomeModifiers;
import aestastel.coraconic.worldgen.ModConfiguredFeatures;
import aestastel.coraconic.worldgen.ModPlacementFeature;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.DatapackBuiltinEntriesProvider;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * 世界生成数据包条目生成器：生成配置特征、放置特征与群系修饰器 JSON。
 *
 * <p>Worldgen datapack entries provider: generates configured features,
 * placed features, and biome modifier JSON files.
 */
public class ModWorldgenProvider extends DatapackBuiltinEntriesProvider {

  /**
   * 汇总所有需导出的世界生成注册表引导项。
   *
   * <p>Registry set builder collecting all worldgen datapack bootstrap entries.
   */
  public static final RegistrySetBuilder BUILDER = new RegistrySetBuilder()
    .add(Registries.CONFIGURED_FEATURE, ModConfiguredFeatures::bootstrap)
    .add(Registries.PLACED_FEATURE, ModPlacementFeature::bootstrap)
    .add(NeoForgeRegistries.Keys.BIOME_MODIFIERS, ModBiomeModifiers::bootstrap)
    .add(Registries.ENCHANTMENT, ModEnchantments::bootstrap)
    .add(Registries.TRIM_MATERIAL, ModTrimMaterials::bootstrap);

  /**
   * 创建世界生成数据生成器实例。
   *
   * <p>Constructs the worldgen datapack entries provider for this mod.
   */
  public ModWorldgenProvider(
    PackOutput output,
    CompletableFuture<HolderLookup.Provider> registries
  ) {
    super(output, registries, BUILDER, Set.of(CoraconicTech.MODID));
  }
}
