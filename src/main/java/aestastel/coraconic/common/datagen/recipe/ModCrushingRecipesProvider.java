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
import aestastel.coraconic.common.recipe.CrushingRecipe;
import aestastel.coraconic.common.tag.ModItemTags;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.Tags;

/**
 * 粉碎配方生成器：只负责粉碎仪配方。
 *
 * <p>Crushing recipe provider.
 */
public class ModCrushingRecipesProvider extends RecipeProvider {

  public ModCrushingRecipesProvider(
    PackOutput output,
    CompletableFuture<HolderLookup.Provider> registries
  ) {
    super(output, registries);
  }

  @Override
  protected void buildRecipes(RecipeOutput recipeOutput) {
    // 粉碎仪测试配方：一个圆石粉碎为一个沙砾。
    // Crushing machine test recipe: one cobblestone crushes into one gravel.
    recipeOutput.accept(
      ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        "crushing/cobblestone_to_gravel"
      ),
      new CrushingRecipe(
        Ingredient.of(Items.COBBLESTONE),
        new ItemStack(Items.GRAVEL),
        20,
        10
      ),
      null
    );

    // 金属锭粉碎为对应金属粉（1:1）。
    // Crush metal ingots into their corresponding metal dusts (1:1).
    registerIngotToDust(recipeOutput, "tin", ModItemTags.INGOTS_TIN, ModItems.TIN_DUST.get());
    registerIngotToDust(recipeOutput, "lead", ModItemTags.INGOTS_LEAD, ModItems.LEAD_DUST.get());
    registerIngotToDust(recipeOutput, "silver", ModItemTags.INGOTS_SILVER, ModItems.SILVER_DUST.get());
    registerIngotToDust(recipeOutput, "iron", Tags.Items.INGOTS_IRON, ModItems.IRON_DUST.get());
    registerIngotToDust(recipeOutput, "copper", Tags.Items.INGOTS_COPPER, ModItems.COPPER_DUST.get());
    registerIngotToDust(recipeOutput, "gold", Tags.Items.INGOTS_GOLD, ModItems.GOLD_DUST.get());
    registerIngotToDust(recipeOutput, "amber_gold", ModItemTags.INGOTS_AMBER_GOLD, ModItems.AMBER_GOLD_DUST.get());
    registerIngotToDust(recipeOutput, "rose_gold", ModItemTags.INGOTS_ROSE_GOLD, ModItems.ROSE_GOLD_DUST.get());
    registerIngotToDust(recipeOutput, "steel", ModItemTags.INGOTS_STEEL, ModItems.STEEL_DUST.get());
    registerIngotToDust(recipeOutput, "bronze", ModItemTags.INGOTS_BRONZE, ModItems.BRONZE_DUST.get());
    registerIngotToDust(recipeOutput, "coraconic", ModItemTags.INGOTS_CORACONIC, ModItems.CORACONIC_METAL_DUST.get());
    registerIngotToDust(recipeOutput, "aviraconic", ModItemTags.INGOTS_AVIRACONIC, ModItems.AVIRACONIC_METAL_DUST.get());
    registerIngotToDust(recipeOutput, "emberaconic", ModItemTags.INGOTS_EMBERACONIC, ModItems.EMBERACONIC_METAL_DUST.get());

    // 石英粉碎：1× 下界石英（c:gems/quartz）-> 1× 石英粉；1× 石英块变体 -> 4× 石英粉
    recipeOutput.accept(
      ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        "crushing/quartz_to_dust"
      ),
      new CrushingRecipe(
        Ingredient.of(Tags.Items.GEMS_QUARTZ),
        new ItemStack(ModItems.QUARTZ_DUST.get(), 1),
        20,
        10
      ),
      null
    );
    recipeOutput.accept(
      ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        "crushing/quartz_block_to_dust"
      ),
      new CrushingRecipe(
        Ingredient.of(
          Items.QUARTZ_BLOCK,
          Items.CHISELED_QUARTZ_BLOCK,
          Items.QUARTZ_PILLAR,
          Items.QUARTZ_BRICKS,
          Items.SMOOTH_QUARTZ
        ),
        new ItemStack(ModItems.QUARTZ_DUST.get(), 4),
        40,
        10
      ),
      null
    );

    // 浓缩矿粉碎：1× 浓缩矿（c:enriched_ores/*）-> 1× 对应金属粉（20 tick，10 FE/t，共 200 FE）
    registerEnrichedOreToDust(recipeOutput, "gold", ModItemTags.ENRICHED_ORES_GOLD, ModItems.GOLD_DUST.get());
    registerEnrichedOreToDust(recipeOutput, "iron", ModItemTags.ENRICHED_ORES_IRON, ModItems.IRON_DUST.get());
    registerEnrichedOreToDust(recipeOutput, "copper", ModItemTags.ENRICHED_ORES_COPPER, ModItems.COPPER_DUST.get());
    registerEnrichedOreToDust(recipeOutput, "tin", ModItemTags.ENRICHED_ORES_TIN, ModItems.TIN_DUST.get());
    registerEnrichedOreToDust(recipeOutput, "lead", ModItemTags.ENRICHED_ORES_LEAD, ModItems.LEAD_DUST.get());
    registerEnrichedOreToDust(recipeOutput, "silver", ModItemTags.ENRICHED_ORES_SILVER, ModItems.SILVER_DUST.get());

    // 乏核龙燃料棒粉碎回收：1× 乏核龙燃料棒 -> 8× 红石
    recipeOutput.accept(
      ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        "crushing/depleted_coraconic_fuel_rod_to_redstone"
      ),
      new CrushingRecipe(
        Ingredient.of(ModItems.DEPLETED_CORACONIC_FUEL_ROD.get()),
        new ItemStack(Items.REDSTONE, 8),
        40,
        20
      ),
      null
    );

    // 乏腾龙燃料棒粉碎回收：1× 乏腾龙燃料棒 -> 8× 龙息结晶
    recipeOutput.accept(
      ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        "crushing/depleted_aviraconic_fuel_rod_to_dragon_breath_crystal"
      ),
      new CrushingRecipe(
        Ingredient.of(ModItems.DEPLETED_AVIRACONIC_FUEL_ROD.get()),
        new ItemStack(ModItems.DRAGON_BREATH_CRYSTAL.get(), 8),
        80,
        20
      ),
      null
    );

    // 乏烬龙燃料棒粉碎回收：1× 乏烬龙燃料棒 -> 8× 黄昏羽毛
    recipeOutput.accept(
      ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        "crushing/depleted_emberaconic_fuel_rod_to_plume_of_dusk"
      ),
      new CrushingRecipe(
        Ingredient.of(ModItems.DEPLETED_EMBERACONIC_FUEL_ROD.get()),
        new ItemStack(ModItems.PLUME_OF_DUSK.get(), 8),
        160,
        20
      ),
      null
    );
  }

  /**
   * 注册单个“金属锭 -> 金属粉”1:1 粉碎配方。
   *
   * <p>Registers a 1:1 metal ingot to metal dust crushing recipe.
   */
  private void registerIngotToDust(
    RecipeOutput recipeOutput,
    String material,
    TagKey<Item> ingotTag,
    Item dust
  ) {
    recipeOutput.accept(
      ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        "crushing/" + material + "_ingot_to_dust"
      ),
      new CrushingRecipe(
        Ingredient.of(ingotTag),
        new ItemStack(dust),
        20,
        10
      ),
      null
    );
  }

  private void registerEnrichedOreToDust(
    RecipeOutput recipeOutput,
    String material,
    TagKey<Item> enrichedOreTag,
    Item dust
  ) {
    recipeOutput.accept(
      ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        "crushing/enriched_" + material + "_ore_to_" + material + "_dust"
      ),
      new CrushingRecipe(
        Ingredient.of(enrichedOreTag),
        new ItemStack(dust, 1),
        200,
        20
      ),
      null
    );
  }
}
