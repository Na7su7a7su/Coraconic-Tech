/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.datagen.recipe;

import aestastel.coraconic.CoraconicTech;
import aestastel.coraconic.common.block.ModBlocks;
import aestastel.coraconic.common.item.ModItems;
import aestastel.coraconic.common.recipe.InstrumentAssemblingIngredient;
import aestastel.coraconic.common.recipe.InstrumentAssemblingRecipe;
import aestastel.coraconic.common.tag.ModItemTags;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.Tags;

/**
 * 器械组合配方生成器：生成器械组合仪的配方。
 *
 * <p>Instrument assembling recipe provider.
 */
public class ModInstrumentAssemblingRecipesProvider extends RecipeProvider {

  public ModInstrumentAssemblingRecipesProvider(
    PackOutput output,
    CompletableFuture<HolderLookup.Provider> registries
  ) {
    super(output, registries);
  }

  @Override
  protected void buildRecipes(RecipeOutput recipeOutput) {
    recipeOutput.accept(
      ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        "instrument_assembling/solar_generator_primitive"
      ),
      new InstrumentAssemblingRecipe(
        List.of(
          new InstrumentAssemblingIngredient(
            Ingredient.of(ModItems.COMMONMETAL_CORE.get()),
            1
          ),
          new InstrumentAssemblingIngredient(
            Ingredient.of(Tags.Items.GLASS_PANES),
            3
          ),
          new InstrumentAssemblingIngredient(
            Ingredient.of(ModBlocks.STEEL_CASING.get()),
            1
          ),
          new InstrumentAssemblingIngredient(
            Ingredient.of(ModItemTags.INGOTS_AMBER_GOLD),
            1
          ),
          new InstrumentAssemblingIngredient(
            Ingredient.of(Items.COPPER_INGOT),
            2
          )
        ),
        new ItemStack(ModBlocks.SOLAR_GENERATOR_PRIMITIVE, 1),
        640,
        40
      ),
      null
    );

    recipeOutput.accept(
      ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        "instrument_assembling/geomagnetic_generator_primitive"
      ),
      new InstrumentAssemblingRecipe(
        List.of(
          new InstrumentAssemblingIngredient(
            Ingredient.of(ModItems.COMMONMETAL_CORE.get()),
            1
          ),
          new InstrumentAssemblingIngredient(
            Ingredient.of(Blocks.DEEPSLATE),
            4
          ),
          new InstrumentAssemblingIngredient(
            Ingredient.of(ModItemTags.INGOTS_LEAD),
            4
          ),
          new InstrumentAssemblingIngredient(
            Ingredient.of(ModItems.ENERGY_CENTER_CHIP_PRIMITIVE.get()),
            2
          ),
          new InstrumentAssemblingIngredient(
            Ingredient.of(ModBlocks.STEEL_CASING.get()),
            1
          )
        ),
        new ItemStack(ModBlocks.GEOMAGNETIC_GENERATOR_PRIMITIVE, 1),
        640,
        40
      ),
      null
    );

    // 热力发电机升级链（强化 / 跃升 / 卓越）：消耗上一级并继承内部能量、热量、槽位与面配置。
    // Heat Generator upgrade chain (Enhanced / Ascendant / Superior): consumes the
    // previous tier and inherits internal energy, heat, slots, and face config.
    registerGeneratorUpgrade(
      recipeOutput,
      "heat_generator_enhanced",
      ModBlocks.HEAT_GENERATOR_PRIMITIVE,
      ModItems.CORACONIC_CORE.get(),
      Ingredient.of(ModBlocks.STEEL_CASING.get()),
      1,
      Ingredient.of(ModItemTags.CIRCUITS_ADVANCED),
      2,
      Ingredient.of(ModItemTags.INGOTS_CORACONIC),
      4,
      ModBlocks.HEAT_GENERATOR_ENHANCED,
      2_560,
      60
    );
    // 合金炉 强化：首次引入钢制机壳并继承初始合金炉内部数据。
    registerGeneratorUpgrade(
      recipeOutput,
      "alloying_furnace_enhanced",
      ModBlocks.ALLOYING_MACHINE_PRIMITIVE,
      ModItems.CORACONIC_CORE.get(),
      Ingredient.of(ModBlocks.STEEL_CASING.get()),
      1,
      Ingredient.of(ModItemTags.CIRCUITS_ADVANCED),
      2,
      Ingredient.of(ModItemTags.INGOTS_CORACONIC),
      4,
      ModBlocks.ALLOYING_MACHINE_ENHANCED,
      2_560,
      60
    );
    registerGeneratorUpgrade(
      recipeOutput,
      "heat_generator_ascendant",
      ModBlocks.HEAT_GENERATOR_ENHANCED,
      ModItems.AVIRACONIC_CORE.get(),
      Ingredient.of(Blocks.MAGMA_BLOCK),
      4,
      Ingredient.of(ModItemTags.CIRCUITS_ELITE),
      2,
      Ingredient.of(ModItemTags.INGOTS_AVIRACONIC),
      4,
      ModBlocks.HEAT_GENERATOR_ASCENDANT,
      10_240,
      80
    );
    registerGeneratorUpgrade(
      recipeOutput,
      "heat_generator_superior",
      ModBlocks.HEAT_GENERATOR_ASCENDANT,
      ModItems.EMBERACONIC_CORE.get(),
      Ingredient.of(Items.NETHERITE_INGOT),
      4,
      Ingredient.of(ModItemTags.CIRCUITS_ULTIMATE),
      2,
      Ingredient.of(ModItemTags.INGOTS_EMBERACONIC),
      4,
      ModBlocks.HEAT_GENERATOR_SUPERIOR,
      40_960,
      100
    );

    // 太阳能发电机升级链（强化 / 跃升 / 卓越）：卓越级使用信标 ×2，继承内部能量与面配置。
    // Solar Generator upgrade chain (Enhanced / Ascendant / Superior).
    registerGeneratorUpgrade(
      recipeOutput,
      "solar_generator_enhanced",
      ModBlocks.SOLAR_GENERATOR_PRIMITIVE,
      ModItems.CORACONIC_CORE.get(),
      Ingredient.of(Blocks.DAYLIGHT_DETECTOR),
      2,
      Ingredient.of(ModItemTags.CIRCUITS_ADVANCED),
      2,
      Ingredient.of(ModItemTags.INGOTS_CORACONIC),
      4,
      ModBlocks.SOLAR_GENERATOR_ENHANCED,
      2_560,
      60
    );
    registerGeneratorUpgrade(
      recipeOutput,
      "solar_generator_ascendant",
      ModBlocks.SOLAR_GENERATOR_ENHANCED,
      ModItems.AVIRACONIC_CORE.get(),
      Ingredient.of(Blocks.SEA_LANTERN),
      4,
      Ingredient.of(ModItemTags.CIRCUITS_ELITE),
      2,
      Ingredient.of(ModItemTags.INGOTS_AVIRACONIC),
      4,
      ModBlocks.SOLAR_GENERATOR_ASCENDANT,
      10_240,
      80
    );
    registerGeneratorUpgrade(
      recipeOutput,
      "solar_generator_superior",
      ModBlocks.SOLAR_GENERATOR_ASCENDANT,
      ModItems.EMBERACONIC_CORE.get(),
      Ingredient.of(Blocks.BEACON),
      2,
      Ingredient.of(ModItemTags.CIRCUITS_ULTIMATE),
      2,
      Ingredient.of(ModItemTags.INGOTS_EMBERACONIC),
      4,
      ModBlocks.SOLAR_GENERATOR_SUPERIOR,
      40_960,
      100
    );

    // 地磁发电机升级链（强化 / 跃升 / 卓越）：使用对应等级金刚晶体，继承内部能量与面配置。
    // Geomagnetic Generator upgrade chain using each tier's diamond-structured crystal.
    registerGeneratorUpgrade(
      recipeOutput,
      "geomagnetic_generator_enhanced",
      ModBlocks.GEOMAGNETIC_GENERATOR_PRIMITIVE,
      ModItems.CORACONIC_CORE.get(),
      Ingredient.of(ModItemTags.GEMS_CORACONIC_DS),
      2,
      Ingredient.of(ModItemTags.CIRCUITS_ADVANCED),
      2,
      Ingredient.of(ModItemTags.INGOTS_CORACONIC),
      4,
      ModBlocks.GEOMAGNETIC_GENERATOR_ENHANCED,
      2_560,
      60
    );
    registerGeneratorUpgrade(
      recipeOutput,
      "geomagnetic_generator_ascendant",
      ModBlocks.GEOMAGNETIC_GENERATOR_ENHANCED,
      ModItems.AVIRACONIC_CORE.get(),
      Ingredient.of(ModItemTags.GEMS_AVIRACONIC_DS),
      2,
      Ingredient.of(ModItemTags.CIRCUITS_ELITE),
      2,
      Ingredient.of(ModItemTags.INGOTS_AVIRACONIC),
      4,
      ModBlocks.GEOMAGNETIC_GENERATOR_ASCENDANT,
      10_240,
      80
    );
    registerGeneratorUpgrade(
      recipeOutput,
      "geomagnetic_generator_superior",
      ModBlocks.GEOMAGNETIC_GENERATOR_ASCENDANT,
      ModItems.EMBERACONIC_CORE.get(),
      Ingredient.of(ModItemTags.GEMS_EMBERACONIC_DS),
      2,
      Ingredient.of(ModItemTags.CIRCUITS_ULTIMATE),
      2,
      Ingredient.of(ModItemTags.INGOTS_EMBERACONIC),
      4,
      ModBlocks.GEOMAGNETIC_GENERATOR_SUPERIOR,
      40_960,
      100
    );

    recipeOutput.accept(
      ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        "instrument_assembling/item_storage_unit_enhanced"
      ),
      new InstrumentAssemblingRecipe(
        List.of(
          new InstrumentAssemblingIngredient(
            Ingredient.of(ModItems.CORACONIC_CORE.get()),
            1
          ),
          new InstrumentAssemblingIngredient(
            Ingredient.of(Items.SHULKER_SHELL),
            4
          ),
          new InstrumentAssemblingIngredient(
            Ingredient.of(ModItemTags.STORAGE_BLOCKS_ROSE_GOLD),
            1
          ),
          new InstrumentAssemblingIngredient(
            Ingredient.of(ModItemTags.CIRCUITS_ADVANCED),
            2
          ),
          new InstrumentAssemblingIngredient(
            Ingredient.of(ModItems.CORACONIC_METAL_INGOT),
            4
          )
        ),
        new ItemStack(ModBlocks.ITEM_STORAGE_UNIT_ENHANCED, 1),
        640,
        40
      ),
      null
    );

    recipeOutput.accept(
      ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        "instrument_assembling/item_storage_unit_ascendant"
      ),
      new InstrumentAssemblingRecipe(
        List.of(
          new InstrumentAssemblingIngredient(
            Ingredient.of(ModItems.AVIRACONIC_CORE.get()),
            1
          ),
          new InstrumentAssemblingIngredient(
            Ingredient.of(Blocks.CRYING_OBSIDIAN),
            4
          ),
          new InstrumentAssemblingIngredient(
            Ingredient.of(ModItemTags.STORAGE_BLOCKS_ROSE_GOLD),
            2
          ),
          new InstrumentAssemblingIngredient(
            Ingredient.of(ModItemTags.CIRCUITS_ELITE),
            2
          ),
          new InstrumentAssemblingIngredient(
            Ingredient.of(ModItems.AVIRACONIC_METAL_INGOT),
            4
          )
        ),
        new ItemStack(ModBlocks.ITEM_STORAGE_UNIT_ASCENDANT, 1),
        640,
        40
      ),
      null
    );

    recipeOutput.accept(
      ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        "instrument_assembling/item_storage_unit_superior"
      ),
      new InstrumentAssemblingRecipe(
        List.of(
          new InstrumentAssemblingIngredient(
            Ingredient.of(ModItems.EMBERACONIC_CORE.get()),
            1
          ),
          new InstrumentAssemblingIngredient(
            Ingredient.of(Blocks.SCULK_CATALYST),
            4
          ),
          new InstrumentAssemblingIngredient(
            Ingredient.of(ModItemTags.STORAGE_BLOCKS_ROSE_GOLD),
            4
          ),
          new InstrumentAssemblingIngredient(
            Ingredient.of(ModItemTags.CIRCUITS_ULTIMATE),
            4
          ),
          new InstrumentAssemblingIngredient(
            Ingredient.of(ModItems.EMBERACONIC_METAL_INGOT),
            3
          )
        ),
        new ItemStack(ModBlocks.ITEM_STORAGE_UNIT_SUPERIOR, 1),
        640,
        40
      ),
      null
    );

    recipeOutput.accept(
      ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        "instrument_assembling/energy_storage_unit_enhanced"
      ),
      new InstrumentAssemblingRecipe(
        List.of(
          new InstrumentAssemblingIngredient(
            Ingredient.of(ModItems.CORACONIC_CORE.get()),
            1
          ),
          new InstrumentAssemblingIngredient(
            Ingredient.of(ModItems.ENERGY_CENTER_CHIP_ENHANCED.get()),
            2
          ),
          new InstrumentAssemblingIngredient(
            Ingredient.of(ModItemTags.STORAGE_BLOCKS_AMBER_GOLD),
            2
          ),
          new InstrumentAssemblingIngredient(
            Ingredient.of(ModItemTags.CIRCUITS_ADVANCED),
            2
          ),
          new InstrumentAssemblingIngredient(
            Ingredient.of(ModItems.CORACONIC_METAL_INGOT),
            4
          )
        ),
        new ItemStack(ModBlocks.ENERGY_STORAGE_UNIT_ENHANCED, 1),
        640,
        40
      ),
      null
    );

    recipeOutput.accept(
      ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        "instrument_assembling/energy_storage_unit_ascendant"
      ),
      new InstrumentAssemblingRecipe(
        List.of(
          new InstrumentAssemblingIngredient(
            Ingredient.of(ModItems.AVIRACONIC_CORE.get()),
            1
          ),
          new InstrumentAssemblingIngredient(
            Ingredient.of(ModItems.ENERGY_CENTER_CHIP_ASCENDANT.get()),
            2
          ),
          new InstrumentAssemblingIngredient(
            Ingredient.of(ModItemTags.STORAGE_BLOCKS_AMBER_GOLD),
            4
          ),
          new InstrumentAssemblingIngredient(
            Ingredient.of(ModItemTags.CIRCUITS_ELITE),
            2
          ),
          new InstrumentAssemblingIngredient(
            Ingredient.of(ModItems.AVIRACONIC_METAL_INGOT),
            4
          )
        ),
        new ItemStack(ModBlocks.ENERGY_STORAGE_UNIT_ASCENDANT, 1),
        640,
        40
      ),
      null
    );

    recipeOutput.accept(
      ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        "instrument_assembling/energy_storage_unit_superior"
      ),
      new InstrumentAssemblingRecipe(
        List.of(
          new InstrumentAssemblingIngredient(
            Ingredient.of(ModItems.EMBERACONIC_CORE.get()),
            1
          ),
          new InstrumentAssemblingIngredient(
            Ingredient.of(ModItems.ENERGY_CENTER_CHIP_SUPERIOR.get()),
            2
          ),
          new InstrumentAssemblingIngredient(
            Ingredient.of(ModItemTags.STORAGE_BLOCKS_AMBER_GOLD),
            4
          ),
          new InstrumentAssemblingIngredient(
            Ingredient.of(ModItemTags.CIRCUITS_ULTIMATE),
            2
          ),
          new InstrumentAssemblingIngredient(
            Ingredient.of(ModItems.EMBERACONIC_METAL_INGOT),
            4
          )
        ),
        new ItemStack(ModBlocks.ENERGY_STORAGE_UNIT_SUPERIOR, 1),
        640,
        40
      ),
      null
    );

    recipeOutput.accept(
      ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        "instrument_assembling/fluid_storage_unit_enhanced"
      ),
      new InstrumentAssemblingRecipe(
        List.of(
          new InstrumentAssemblingIngredient(
            Ingredient.of(ModItems.CORACONIC_CORE.get()),
            1
          ),
          new InstrumentAssemblingIngredient(Ingredient.of(Items.BUCKET), 2),
          new InstrumentAssemblingIngredient(
            Ingredient.of(ModItemTags.STORAGE_BLOCKS_BRONZE),
            2
          ),
          new InstrumentAssemblingIngredient(
            Ingredient.of(ModItemTags.CIRCUITS_ADVANCED),
            2
          ),
          new InstrumentAssemblingIngredient(
            Ingredient.of(ModItems.CORACONIC_METAL_INGOT),
            4
          )
        ),
        new ItemStack(ModBlocks.FLUID_STORAGE_UNIT_ENHANCED, 1),
        640,
        40
      ),
      null
    );

    recipeOutput.accept(
      ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        "instrument_assembling/fluid_storage_unit_ascendant"
      ),
      new InstrumentAssemblingRecipe(
        List.of(
          new InstrumentAssemblingIngredient(
            Ingredient.of(ModItems.AVIRACONIC_CORE.get()),
            1
          ),
          new InstrumentAssemblingIngredient(
            Ingredient.of(Blocks.SEA_LANTERN),
            4
          ),
          new InstrumentAssemblingIngredient(
            Ingredient.of(ModItemTags.STORAGE_BLOCKS_BRONZE),
            2
          ),
          new InstrumentAssemblingIngredient(
            Ingredient.of(ModItemTags.CIRCUITS_ELITE),
            2
          ),
          new InstrumentAssemblingIngredient(
            Ingredient.of(ModItems.AVIRACONIC_METAL_INGOT),
            4
          )
        ),
        new ItemStack(ModBlocks.FLUID_STORAGE_UNIT_ASCENDANT, 1),
        640,
        40
      ),
      null
    );

    recipeOutput.accept(
      ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        "instrument_assembling/fluid_storage_unit_superior"
      ),
      new InstrumentAssemblingRecipe(
        List.of(
          new InstrumentAssemblingIngredient(
            Ingredient.of(ModItems.EMBERACONIC_CORE.get()),
            1
          ),
          new InstrumentAssemblingIngredient(
            Ingredient.of(Items.NETHERITE_INGOT),
            4
          ),
          new InstrumentAssemblingIngredient(
            Ingredient.of(ModItemTags.STORAGE_BLOCKS_BRONZE),
            2
          ),
          new InstrumentAssemblingIngredient(
            Ingredient.of(ModItemTags.CIRCUITS_ULTIMATE),
            2
          ),
          new InstrumentAssemblingIngredient(
            Ingredient.of(ModItems.EMBERACONIC_METAL_INGOT),
            4
          )
        ),
        new ItemStack(ModBlocks.FLUID_STORAGE_UNIT_SUPERIOR, 1),
        640,
        40
      ),
      null
    );

    recipeOutput.accept(
      ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        "instrument_assembling/element_transmutation_machine"
      ),
      new InstrumentAssemblingRecipe(
        List.of(
          new InstrumentAssemblingIngredient(
            Ingredient.of(ModItems.EMBERACONIC_CORE.get()),
            2
          ),
          new InstrumentAssemblingIngredient(
            Ingredient.of(ModItemTags.CIRCUITS_ULTIMATE),
            4
          ),
          new InstrumentAssemblingIngredient(
            Ingredient.of(ModItemTags.INGOTS_EMBERACONIC),
            8
          ),
          new InstrumentAssemblingIngredient(
            Ingredient.of(ModItems.ENERGY_CENTER_CHIP_SUPERIOR.get()),
            2
          ),
          new InstrumentAssemblingIngredient(
            Ingredient.of(ModItems.PLUME_OF_DUSK.get()),
            4
          )
        ),
        new ItemStack(ModBlocks.ELEMENT_TRANSMUTATION_MACHINE.get(), 1),
        327_680,
        200
      ),
      null
    );

    // 共振钻探头（主动采矿机远程采掘执行组件）
    recipeOutput.accept(
      ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        "instrument_assembling/resonance_drill_head"
      ),
      new InstrumentAssemblingRecipe(
        List.of(
          new InstrumentAssemblingIngredient(
            Ingredient.of(ModItems.CORACONIC_CORE.get()),
            1
          ),
          new InstrumentAssemblingIngredient(
            Ingredient.of(ModItemTags.GEMS_CORACONIC_DS),
            2
          ),
          new InstrumentAssemblingIngredient(
            Ingredient.of(ModBlocks.STEEL_CASING.get()),
            1
          ),
          new InstrumentAssemblingIngredient(
            Ingredient.of(Items.DIAMOND_PICKAXE),
            1
          ),
          new InstrumentAssemblingIngredient(
            Ingredient.of(ModItemTags.CIRCUITS_ADVANCED),
            2
          )
        ),
        new ItemStack(ModItems.RESONANCE_DRILL_HEAD.get(), 1),
        10_240,
        80
      ),
      null
    );

    // 主动采矿机（复用钢制机壳 + 共振钻探头 + 地质扫描阵列）
    recipeOutput.accept(
      ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        "instrument_assembling/active_miner"
      ),
      new InstrumentAssemblingRecipe(
        List.of(
          new InstrumentAssemblingIngredient(
            Ingredient.of(ModItems.AVIRACONIC_CORE.get()),
            1
          ),
          new InstrumentAssemblingIngredient(
            Ingredient.of(ModBlocks.STEEL_CASING.get()),
            4
          ),
          new InstrumentAssemblingIngredient(
            Ingredient.of(ModItems.RESONANCE_DRILL_HEAD.get()),
            1
          ),
          new InstrumentAssemblingIngredient(
            Ingredient.of(ModItems.GEOLOGICAL_SCANNER_ARRAY.get()),
            1
          ),
          new InstrumentAssemblingIngredient(
            Ingredient.of(ModItemTags.CIRCUITS_ELITE),
            2
          )
        ),
        new ItemStack(ModBlocks.ACTIVE_MINER.get(), 1),
        40_960,
        120
      ),
      null
    );

    // 回填升级插件（主动采矿机原位替换增强）
    recipeOutput.accept(
      ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        "instrument_assembling/backfill_upgrade_plugin"
      ),
      new InstrumentAssemblingRecipe(
        List.of(
          new InstrumentAssemblingIngredient(
            Ingredient.of(ModItemTags.CIRCUITS_ADVANCED),
            1
          ),
          new InstrumentAssemblingIngredient(
            Ingredient.of(ModItems.WIRELESS_TRANSCEIVER.get()),
            2
          ),
          new InstrumentAssemblingIngredient(
            Ingredient.of(ModItemTags.INGOTS_CORACONIC),
            4
          ),
          new InstrumentAssemblingIngredient(Ingredient.of(Blocks.PISTON), 2),
          new InstrumentAssemblingIngredient(Ingredient.of(Blocks.COBBLESTONE), 4)
        ),
        new ItemStack(ModItems.BACKFILL_UPGRADE_PLUGIN.get(), 1),
        5_120,
        60
      ),
      null
    );

    // 固化升级插件（主动采矿机流体固化增强）
    recipeOutput.accept(
      ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        "instrument_assembling/solidification_upgrade_plugin"
      ),
      new InstrumentAssemblingRecipe(
        List.of(
          new InstrumentAssemblingIngredient(
            Ingredient.of(ModItemTags.CIRCUITS_ADVANCED),
            1
          ),
          new InstrumentAssemblingIngredient(
            Ingredient.of(ModItemTags.GEMS_CORACONIC_DS),
            2
          ),
          new InstrumentAssemblingIngredient(
            Ingredient.of(ModItemTags.INGOTS_CORACONIC),
            4
          ),
          new InstrumentAssemblingIngredient(Ingredient.of(Blocks.OBSIDIAN), 2),
          new InstrumentAssemblingIngredient(Ingredient.of(Blocks.BLUE_ICE), 2)
        ),
        new ItemStack(ModItems.SOLIDIFICATION_UPGRADE_PLUGIN.get(), 1),
        5_120,
        60
      ),
      null
    );
  }

  /**
   * 注册消耗上一级发电机并继承内部数据的器械组合仪升级配方。
   *
   * <p>Registers an upgrade recipe that consumes the previous-tier generator as
   * its first ingredient and inherits internal data onto the upgraded block.
   */
  private void registerGeneratorUpgrade(
    RecipeOutput recipeOutput,
    String recipeName,
    net.minecraft.world.level.ItemLike previousTier,
    net.minecraft.world.level.ItemLike core,
    Ingredient featureMaterial,
    int featureCount,
    Ingredient circuit,
    int circuitCount,
    Ingredient metal,
    int metalCount,
    net.minecraft.world.level.ItemLike resultBlock,
    int energy,
    int time
  ) {
    recipeOutput.accept(
      ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        "instrument_assembling/" + recipeName
      ),
      new InstrumentAssemblingRecipe(
        List.of(
          new InstrumentAssemblingIngredient(
            Ingredient.of(previousTier),
            1
          ),
          new InstrumentAssemblingIngredient(Ingredient.of(core), 1),
          new InstrumentAssemblingIngredient(featureMaterial, featureCount),
          new InstrumentAssemblingIngredient(circuit, circuitCount),
          new InstrumentAssemblingIngredient(metal, metalCount)
        ),
        new ItemStack(resultBlock, 1),
        energy,
        time,
        true
      ),
      null
    );
  }
}
