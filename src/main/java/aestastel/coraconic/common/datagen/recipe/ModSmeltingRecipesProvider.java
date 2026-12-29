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
import aestastel.coraconic.common.item.ModItems;
import aestastel.coraconic.common.tag.ModItemTags;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.SimpleCookingRecipeBuilder;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.Tags;

/**
 * 熔炼配方生成器：只负责熔炉与高炉配方。
 *
 * <p>Smelting and blasting recipe provider.
 */
public class ModSmeltingRecipesProvider extends RecipeProvider {

  public ModSmeltingRecipesProvider(
    PackOutput output,
    CompletableFuture<HolderLookup.Provider> registries
  ) {
    super(output, registries);
  }

  @Override
  protected void buildRecipes(RecipeOutput recipeOutput) {
    // 粗锡/粗铅：熔炉与高炉均可冶炼为对应的金属锭。
    // Raw tin/lead: smelt or blast into the corresponding metal ingot.
    SimpleCookingRecipeBuilder.smelting(
      Ingredient.of(ModItems.RAW_TIN.get()),
      RecipeCategory.MISC,
      ModItems.TIN_INGOT.get(),
      0.7F,
      200
    )
      .unlockedBy("has_raw_tin", has(ModItems.RAW_TIN.get()))
      .save(
        recipeOutput,
        CoraconicTech.MODID + ":tin_ingot_from_smelting_raw_tin"
      );
    SimpleCookingRecipeBuilder.blasting(
      Ingredient.of(ModItems.RAW_TIN.get()),
      RecipeCategory.MISC,
      ModItems.TIN_INGOT.get(),
      0.7F,
      100
    )
      .unlockedBy("has_raw_tin", has(ModItems.RAW_TIN.get()))
      .save(
        recipeOutput,
        CoraconicTech.MODID + ":tin_ingot_from_blasting_raw_tin"
      );
    SimpleCookingRecipeBuilder.smelting(
      Ingredient.of(ModItems.RAW_LEAD.get()),
      RecipeCategory.MISC,
      ModItems.LEAD_INGOT.get(),
      0.7F,
      200
    )
      .unlockedBy("has_raw_lead", has(ModItems.RAW_LEAD.get()))
      .save(
        recipeOutput,
        CoraconicTech.MODID + ":lead_ingot_from_smelting_raw_lead"
      );
    SimpleCookingRecipeBuilder.blasting(
      Ingredient.of(ModItems.RAW_LEAD.get()),
      RecipeCategory.MISC,
      ModItems.LEAD_INGOT.get(),
      0.7F,
      100
    )
      .unlockedBy("has_raw_lead", has(ModItems.RAW_LEAD.get()))
      .save(
        recipeOutput,
        CoraconicTech.MODID + ":lead_ingot_from_blasting_raw_lead"
      );

    // 锡矿石/铅矿石：使用矿物标签，同时覆盖普通矿石与深板岩变种。
    // Tin/lead ores: use ore tags so both stone and deepslate variants are covered.
    SimpleCookingRecipeBuilder.smelting(
      Ingredient.of(ModItemTags.ORES_TIN),
      RecipeCategory.MISC,
      ModItems.TIN_INGOT.get(),
      0.7F,
      200
    )
      .unlockedBy("has_tin_ore", has(ModItemTags.ORES_TIN))
      .save(
        recipeOutput,
        CoraconicTech.MODID + ":tin_ingot_from_smelting_tin_ore"
      );
    SimpleCookingRecipeBuilder.blasting(
      Ingredient.of(ModItemTags.ORES_TIN),
      RecipeCategory.MISC,
      ModItems.TIN_INGOT.get(),
      0.7F,
      100
    )
      .unlockedBy("has_tin_ore", has(ModItemTags.ORES_TIN))
      .save(
        recipeOutput,
        CoraconicTech.MODID + ":tin_ingot_from_blasting_tin_ore"
      );
    SimpleCookingRecipeBuilder.smelting(
      Ingredient.of(ModItemTags.ORES_LEAD),
      RecipeCategory.MISC,
      ModItems.LEAD_INGOT.get(),
      0.7F,
      200
    )
      .unlockedBy("has_lead_ore", has(ModItemTags.ORES_LEAD))
      .save(
        recipeOutput,
        CoraconicTech.MODID + ":lead_ingot_from_smelting_lead_ore"
      );
    SimpleCookingRecipeBuilder.blasting(
      Ingredient.of(ModItemTags.ORES_LEAD),
      RecipeCategory.MISC,
      ModItems.LEAD_INGOT.get(),
      0.7F,
      100
    )
      .unlockedBy("has_lead_ore", has(ModItemTags.ORES_LEAD))
      .save(
        recipeOutput,
        CoraconicTech.MODID + ":lead_ingot_from_blasting_lead_ore"
      );

    // 粗银：熔炉与高炉均可冶炼为银锭。
    // Raw silver: smelt or blast into a silver ingot.
    SimpleCookingRecipeBuilder.smelting(
      Ingredient.of(ModItems.RAW_SILVER.get()),
      RecipeCategory.MISC,
      ModItems.SILVER_INGOT.get(),
      0.7F,
      200
    )
      .unlockedBy("has_raw_silver", has(ModItems.RAW_SILVER.get()))
      .save(
        recipeOutput,
        CoraconicTech.MODID + ":silver_ingot_from_smelting_raw_silver"
      );
    SimpleCookingRecipeBuilder.blasting(
      Ingredient.of(ModItems.RAW_SILVER.get()),
      RecipeCategory.MISC,
      ModItems.SILVER_INGOT.get(),
      0.7F,
      100
    )
      .unlockedBy("has_raw_silver", has(ModItems.RAW_SILVER.get()))
      .save(
        recipeOutput,
        CoraconicTech.MODID + ":silver_ingot_from_blasting_raw_silver"
      );

    // 银矿石：使用矿物标签，同时覆盖普通矿石与深板岩变种。
    // Silver ores: use the ore tag so both stone and deepslate variants are covered.
    SimpleCookingRecipeBuilder.smelting(
      Ingredient.of(ModItemTags.ORES_SILVER),
      RecipeCategory.MISC,
      ModItems.SILVER_INGOT.get(),
      0.7F,
      200
    )
      .unlockedBy("has_silver_ore", has(ModItemTags.ORES_SILVER))
      .save(
        recipeOutput,
        CoraconicTech.MODID + ":silver_ingot_from_smelting_silver_ore"
      );
    SimpleCookingRecipeBuilder.blasting(
      Ingredient.of(ModItemTags.ORES_SILVER),
      RecipeCategory.MISC,
      ModItems.SILVER_INGOT.get(),
      0.7F,
      100
    )
      .unlockedBy("has_silver_ore", has(ModItemTags.ORES_SILVER))
      .save(
        recipeOutput,
        CoraconicTech.MODID + ":silver_ingot_from_blasting_silver_ore"
      );

    // 黄昏矿石：使用 c:ores/dusk 标签覆盖普通、深板岩、下界与末地四种矿石。
    // Dusk ores: the c:ores/dusk tag covers stone, deepslate, nether, and end variants.
    SimpleCookingRecipeBuilder.smelting(
      Ingredient.of(ModItemTags.ORES_DUSK),
      RecipeCategory.MISC,
      ModItems.PLUME_OF_DUSK.get(),
      0.7F,
      200
    )
      .unlockedBy("has_dusk_ore", has(ModItemTags.ORES_DUSK))
      .save(
        recipeOutput,
        CoraconicTech.MODID + ":plume_of_dusk_from_smelting_dusk_ore"
      );
    SimpleCookingRecipeBuilder.blasting(
      Ingredient.of(ModItemTags.ORES_DUSK),
      RecipeCategory.MISC,
      ModItems.PLUME_OF_DUSK.get(),
      0.7F,
      100
    )
      .unlockedBy("has_dusk_ore", has(ModItemTags.ORES_DUSK))
      .save(
        recipeOutput,
        CoraconicTech.MODID + ":plume_of_dusk_from_blasting_dusk_ore"
      );
    SimpleCookingRecipeBuilder.blasting(
      Ingredient.of(ModItemTags.WAFER_BASIC),
      RecipeCategory.MISC,
      ModItems.CLEAR_WAFER,
      0.2F,
      300
    )
      .unlockedBy("has_wafer", has(ModItems.WAFER.get()))
      .save(
        recipeOutput,
        CoraconicTech.MODID + ":clear_wafer_from_blasting_wafer"
      );
    SimpleCookingRecipeBuilder.smelting(
      Ingredient.of(ModItemTags.WAFER_BASIC),
      RecipeCategory.MISC,
      ModItems.CLEAR_WAFER,
      0.2F,
      300
    )
      .unlockedBy("has_wafer", has(ModItems.WAFER.get()))
      .save(
        recipeOutput,
        CoraconicTech.MODID + ":clear_wafer_from_smelting_wafer"
      );

    // 金属粉：熔炉（同步支持熔炼冶金仪）与高炉均可冶炼为对应金属锭（1:1）。
    // Metal dusts: smelt (also used by the smelting metallurgy machine) or blast into ingots (1:1).
    registerDustToIngot(recipeOutput, "tin", ModItemTags.DUSTS_TIN, ModItems.TIN_INGOT.get());
    registerDustToIngot(recipeOutput, "lead", ModItemTags.DUSTS_LEAD, ModItems.LEAD_INGOT.get());
    registerDustToIngot(recipeOutput, "silver", ModItemTags.DUSTS_SILVER, ModItems.SILVER_INGOT.get());
    registerDustToIngot(recipeOutput, "iron", ModItemTags.DUSTS_IRON, Items.IRON_INGOT);
    registerDustToIngot(recipeOutput, "copper", ModItemTags.DUSTS_COPPER, Items.COPPER_INGOT);
    registerDustToIngot(recipeOutput, "gold", ModItemTags.DUSTS_GOLD, Items.GOLD_INGOT);
    registerDustToIngot(recipeOutput, "amber_gold", ModItemTags.DUSTS_AMBER_GOLD, ModItems.AMBER_GOLD_INGOT.get());
    registerDustToIngot(recipeOutput, "rose_gold", ModItemTags.DUSTS_ROSE_GOLD, ModItems.ROSE_GOLD_INGOT.get());
    registerDustToIngot(recipeOutput, "steel", ModItemTags.DUSTS_STEEL, ModItems.STEEL_INGOT.get());
    registerDustToIngot(recipeOutput, "bronze", ModItemTags.DUSTS_BRONZE, ModItems.BRONZE_INGOT.get());
    registerDustToIngot(recipeOutput, "coraconic", ModItemTags.DUSTS_CORACONIC, ModItems.CORACONIC_METAL_INGOT.get());
    registerDustToIngot(recipeOutput, "aviraconic", ModItemTags.DUSTS_AVIRACONIC, ModItems.AVIRACONIC_METAL_INGOT.get());
    registerDustToIngot(recipeOutput, "emberaconic", ModItemTags.DUSTS_EMBERACONIC, ModItems.EMBERACONIC_METAL_INGOT.get());

    // 硅：石英粉（c:dusts/quartz）经熔炉（含熔炼冶金仪）或高炉冶炼产出 1× 硅
    SimpleCookingRecipeBuilder.smelting(
      Ingredient.of(ModItemTags.DUSTS_QUARTZ),
      RecipeCategory.MISC,
      ModItems.SILICON.get(),
      0.35F,
      200
    )
      .unlockedBy("has_quartz_dust", has(ModItemTags.DUSTS_QUARTZ))
      .save(
        recipeOutput,
        CoraconicTech.MODID + ":silicon_from_smelting_quartz_dust"
      );
    SimpleCookingRecipeBuilder.blasting(
      Ingredient.of(ModItemTags.DUSTS_QUARTZ),
      RecipeCategory.MISC,
      ModItems.SILICON.get(),
      0.35F,
      100
    )
      .unlockedBy("has_quartz_dust", has(ModItemTags.DUSTS_QUARTZ))
      .save(
        recipeOutput,
        CoraconicTech.MODID + ":silicon_from_blasting_quartz_dust"
      );
  }

  /**
   * 注册单个“金属粉 -> 金属锭”1:1 熔炼（含熔炼冶金仪/熔炉）与高炉配方。
   *
   * <p>Registers 1:1 smelting (for furnace and smelting metallurgy machine) and blasting recipes from dust to ingot.
   */
  private void registerDustToIngot(
    RecipeOutput recipeOutput,
    String material,
    TagKey<Item> dustTag,
    Item ingot
  ) {
    SimpleCookingRecipeBuilder.smelting(
      Ingredient.of(dustTag),
      RecipeCategory.MISC,
      ingot,
      0.7F,
      200
    )
      .unlockedBy("has_" + material + "_dust", has(dustTag))
      .save(
        recipeOutput,
        CoraconicTech.MODID + ":" + material + "_ingot_from_smelting_" + material + "_dust"
      );
    SimpleCookingRecipeBuilder.blasting(
      Ingredient.of(dustTag),
      RecipeCategory.MISC,
      ingot,
      0.7F,
      100
    )
      .unlockedBy("has_" + material + "_dust", has(dustTag))
      .save(
        recipeOutput,
        CoraconicTech.MODID + ":" + material + "_ingot_from_blasting_" + material + "_dust"
      );
  }
}
