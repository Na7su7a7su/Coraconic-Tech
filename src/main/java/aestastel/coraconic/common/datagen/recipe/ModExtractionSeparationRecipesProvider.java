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
import aestastel.coraconic.common.recipe.ExtractionSeparationRecipe;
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
import net.neoforged.neoforge.common.crafting.DifferenceIngredient;

/**
 * 萃取分离配方生成器：只负责萃取分离机配方。
 *
 * <p>Extraction separation recipe provider.
 */
public class ModExtractionSeparationRecipesProvider extends RecipeProvider {

  public ModExtractionSeparationRecipesProvider(
    PackOutput output,
    CompletableFuture<HolderLookup.Provider> registries
  ) {
    super(output, registries);
  }

  @Override
  protected void buildRecipes(RecipeOutput recipeOutput) {
    // 红石矿石萃取：1× 红石矿石（c:ores/redstone）-> 12× 红石（40 tick，20 FE/t，共 800 FE）
    registerExtraction(
      recipeOutput,
      "redstone_ore_to_redstone",
      Ingredient.of(Tags.Items.ORES_REDSTONE),
      new ItemStack(Items.REDSTONE, 12)
    );

    // 矿物与晶体萃取浓缩配方（40 tick，20 FE/t，共 800 FE）
    registerExtraction(
      recipeOutput,
      "diamond_ore_to_diamond",
      Ingredient.of(Tags.Items.ORES_DIAMOND),
      new ItemStack(Items.DIAMOND, 3)
    );
    registerExtraction(
      recipeOutput,
      "emerald_ore_to_emerald",
      Ingredient.of(Tags.Items.ORES_EMERALD),
      new ItemStack(Items.EMERALD, 3)
    );
    registerExtraction(
      recipeOutput,
      "lapis_ore_to_lapis_lazuli",
      Ingredient.of(Tags.Items.ORES_LAPIS),
      new ItemStack(Items.LAPIS_LAZULI, 12)
    );
    registerExtraction(
      recipeOutput,
      "nether_quartz_ore_to_quartz",
      Ingredient.of(Tags.Items.ORES_QUARTZ),
      new ItemStack(Items.QUARTZ, 12)
    );
    registerExtraction(
      recipeOutput,
      "quartz_block_to_quartz",
      Ingredient.of(
        Items.QUARTZ_BLOCK,
        Items.CHISELED_QUARTZ_BLOCK,
        Items.QUARTZ_PILLAR,
        Items.QUARTZ_BRICKS,
        Items.SMOOTH_QUARTZ
      ),
      new ItemStack(Items.QUARTZ, 4)
    );
    registerExtraction(
      recipeOutput,
      "glowstone_to_glowstone_dust",
      Ingredient.of(Items.GLOWSTONE),
      new ItemStack(Items.GLOWSTONE_DUST, 4)
    );
    registerExtraction(
      recipeOutput,
      "prismarine_to_prismarine_shard",
      Ingredient.of(Items.PRISMARINE),
      new ItemStack(Items.PRISMARINE_SHARD, 4)
    );
    registerExtraction(
      recipeOutput,
      "coal_ore_to_coal",
      Ingredient.of(Tags.Items.ORES_COAL),
      new ItemStack(Items.COAL, 12)
    );
    registerExtraction(
      recipeOutput,
      "amethyst_block_to_amethyst_shard",
      Ingredient.of(Items.AMETHYST_BLOCK),
      new ItemStack(Items.AMETHYST_SHARD, 4)
    );
    registerExtraction(
      recipeOutput,
      "nether_gold_ore_to_gold_nugget",
      Ingredient.of(Items.NETHER_GOLD_ORE),
      new ItemStack(Items.GOLD_NUGGET, 16)
    );
    registerExtraction(
      recipeOutput,
      "dusk_ore_to_plume_of_dusk",
      Ingredient.of(ModItemTags.ORES_DUSK),
      new ItemStack(ModItems.PLUME_OF_DUSK.get(), 2)
    );

    // 浓缩矿萃取：1× 矿石 -> 3× 浓缩矿；1× 粗矿 -> 2× 浓缩矿（金矿排除下界金矿避免与金粒配方冲突）
    registerExtraction(
      recipeOutput,
      "gold_ore_to_enriched_gold_ore",
      DifferenceIngredient.of(
        Ingredient.of(Tags.Items.ORES_GOLD),
        Ingredient.of(Items.NETHER_GOLD_ORE)
      ),
      new ItemStack(ModItems.ENRICHED_GOLD_ORE.get(), 3)
    );
    registerExtraction(
      recipeOutput,
      "raw_gold_to_enriched_gold_ore",
      Ingredient.of(Tags.Items.RAW_MATERIALS_GOLD),
      new ItemStack(ModItems.ENRICHED_GOLD_ORE.get(), 2)
    );
    registerEnrichedOreRecipes(
      recipeOutput,
      "iron",
      Tags.Items.ORES_IRON,
      Tags.Items.RAW_MATERIALS_IRON,
      ModItems.ENRICHED_IRON_ORE.get()
    );
    registerEnrichedOreRecipes(
      recipeOutput,
      "copper",
      Tags.Items.ORES_COPPER,
      Tags.Items.RAW_MATERIALS_COPPER,
      ModItems.ENRICHED_COPPER_ORE.get()
    );
    registerEnrichedOreRecipes(
      recipeOutput,
      "tin",
      ModItemTags.ORES_TIN,
      ModItemTags.RAW_MATERIALS_TIN,
      ModItems.ENRICHED_TIN_ORE.get()
    );
    registerEnrichedOreRecipes(
      recipeOutput,
      "lead",
      ModItemTags.ORES_LEAD,
      ModItemTags.RAW_MATERIALS_LEAD,
      ModItems.ENRICHED_LEAD_ORE.get()
    );
    registerEnrichedOreRecipes(
      recipeOutput,
      "silver",
      ModItemTags.ORES_SILVER,
      ModItemTags.RAW_MATERIALS_SILVER,
      ModItems.ENRICHED_SILVER_ORE.get()
    );
  }

  private void registerExtraction(
    RecipeOutput recipeOutput,
    String id,
    Ingredient input,
    ItemStack output
  ) {
    recipeOutput.accept(
      ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        "extraction_separation/" + id
      ),
      new ExtractionSeparationRecipe(input, output, 800, 40),
      null
    );
  }

  private void registerEnrichedOreRecipes(
    RecipeOutput recipeOutput,
    String material,
    TagKey<Item> oreTag,
    TagKey<Item> rawTag,
    Item enrichedOre
  ) {
    recipeOutput.accept(
      ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        "extraction_separation/" + material + "_ore_to_enriched_" + material + "_ore"
      ),
      new ExtractionSeparationRecipe(
        Ingredient.of(oreTag),
        new ItemStack(enrichedOre, 3),
        800,
        40
      ),
      null
    );
    recipeOutput.accept(
      ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        "extraction_separation/raw_" + material + "_to_enriched_" + material + "_ore"
      ),
      new ExtractionSeparationRecipe(
        Ingredient.of(rawTag),
        new ItemStack(enrichedOre, 2),
        800,
        40
      ),
      null
    );
  }
}
