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
import aestastel.coraconic.common.recipe.AlloyingIngredient;
import aestastel.coraconic.common.recipe.AlloyingRecipe;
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
import net.neoforged.neoforge.common.Tags;

/**
 * 合金配方生成器：只负责合金仪配方。
 *
 * <p>Alloying recipe provider.
 */
public class ModAlloyingRecipesProvider extends RecipeProvider {

  public ModAlloyingRecipesProvider(
    PackOutput output,
    CompletableFuture<HolderLookup.Provider> registries
  ) {
    super(output, registries);
  }

  @Override
  protected void buildRecipes(RecipeOutput recipeOutput) {
    // 合金仪测试配方：四个金锭和四个下界合金碎片合成一个下界合金锭。
    // Alloying machine test recipe: four gold ingots and four netherite
    // scraps produce one netherite ingot.
    recipeOutput.accept(
      ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        "alloying/netherite_ingot"
      ),
      new AlloyingRecipe(
        List.of(
          new AlloyingIngredient(Ingredient.of(Items.GOLD_INGOT), 2),
          new AlloyingIngredient(Ingredient.of(Items.NETHERITE_SCRAP), 4)
        ),
        new ItemStack(Items.NETHERITE_INGOT),
        20,
        10
      ),
      null
    );

    recipeOutput.accept(
      ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        "alloying/coraconic_metal_ingot"
      ),
      new AlloyingRecipe(
        List.of(
          new AlloyingIngredient(Ingredient.of(ModItemTags.INGOTS_LEAD), 1),
          new AlloyingIngredient(Ingredient.of(ModItemTags.INGOTS_TIN), 1),
          new AlloyingIngredient(
            Ingredient.of(ModItemTags.ELEMENTS_CORACONIC),
            1
          )
        ),
        new ItemStack(ModItems.CORACONIC_METAL_INGOT.get()),
        640,
        40
      ),
      null
    );

    recipeOutput.accept(
      ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        "alloying/aviraconic_metal_ingot"
      ),
      new AlloyingRecipe(
        List.of(
          new AlloyingIngredient(Ingredient.of(Items.DIAMOND), 1),
          new AlloyingIngredient(Ingredient.of(Items.EMERALD), 1),
          new AlloyingIngredient(
            Ingredient.of(ModItemTags.ELEMENTS_AVIRACONIC),
            1
          )
        ),
        new ItemStack(ModItems.AVIRACONIC_METAL_INGOT.get()),
        265300,
        50
      ),
      null
    );

    recipeOutput.accept(
      ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        "alloying/emberaconic_metal_ingot"
      ),
      new AlloyingRecipe(
        List.of(
          new AlloyingIngredient(Ingredient.of(Items.NETHERITE_INGOT), 1),
          new AlloyingIngredient(Ingredient.of(Items.GOLD_INGOT), 1),
          new AlloyingIngredient(
            Ingredient.of(ModItemTags.ELEMENTS_EMBERACONIC),
            1
          )
        ),
        new ItemStack(ModItems.EMBERACONIC_METAL_INGOT.get()),
        1069000,
        60
      ),
      null
    );

    recipeOutput.accept(
      ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        "alloying/astraconic_metal_ingot"
      ),
      new AlloyingRecipe(
        List.of(
          new AlloyingIngredient(
            Ingredient.of(ModItemTags.INGOTS_EMBERACONIC),
            1
          ),
          new AlloyingIngredient(
            Ingredient.of(ModItems.HIGH_ENERGY_NEUTRINO_CLUSTER.get()),
            1
          ),
          new AlloyingIngredient(
            Ingredient.of(ModItemTags.ELEMENTS_ASTRACONIC),
            1
          )
        ),
        new ItemStack(ModItems.ASTRACONIC_METAL_INGOT.get()),
        4096000,
        80
      ),
      null
    );

    recipeOutput.accept(
      ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        "alloying/rose_gold_ingot"
      ),
      new AlloyingRecipe(
        List.of(
          new AlloyingIngredient(Ingredient.of(Items.GOLD_INGOT), 3),
          new AlloyingIngredient(Ingredient.of(Items.COPPER_INGOT), 1)
        ),
        new ItemStack(ModItems.ROSE_GOLD_INGOT.get(), 4),
        6400,
        50
      ),
      null
    );
    recipeOutput.accept(
      ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        "alloying/rose_gold_block"
      ),
      new AlloyingRecipe(
        List.of(
          new AlloyingIngredient(Ingredient.of(Items.GOLD_BLOCK), 3),
          new AlloyingIngredient(Ingredient.of(Items.COPPER_BLOCK), 1)
        ),
        new ItemStack(ModBlocks.ROSE_GOLD_BLOCK.get(), 4),
        51400,
        50
      ),
      null
    );
    recipeOutput.accept(
      ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        "alloying/amber_gold_ingot"
      ),
      new AlloyingRecipe(
        List.of(
          new AlloyingIngredient(Ingredient.of(Items.GOLD_INGOT), 1),
          new AlloyingIngredient(Ingredient.of(ModItemTags.INGOTS_SILVER), 1)
        ),
        new ItemStack(ModItems.AMBER_GOLD_INGOT.get(), 2),
        6400,
        50
      ),
      null
    );
    recipeOutput.accept(
      ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        "alloying/amber_gold_block"
      ),
      new AlloyingRecipe(
        List.of(
          new AlloyingIngredient(Ingredient.of(Items.GOLD_BLOCK), 1),
          new AlloyingIngredient(
            Ingredient.of(ModItemTags.STORAGE_BLOCKS_SILVER),
            1
          )
        ),
        new ItemStack(ModBlocks.AMBER_GOLD_BLOCK, 2),
        51400,
        50
      ),
      null
    );
    recipeOutput.accept(
      ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        "alloying/steel_ingot_from_charcoal"
      ),
      new AlloyingRecipe(
        List.of(
          new AlloyingIngredient(Ingredient.of(Items.IRON_INGOT), 3),
          new AlloyingIngredient(Ingredient.of(Items.CHARCOAL), 1)
        ),
        new ItemStack(ModItems.STEEL_INGOT.get(), 4),
        6400,
        50
      ),
      null
    );
    recipeOutput.accept(
      ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        "alloying/steel_ingot_from_coal"
      ),
      new AlloyingRecipe(
        List.of(
          new AlloyingIngredient(Ingredient.of(Items.IRON_INGOT), 8),
          new AlloyingIngredient(Ingredient.of(Items.COAL), 1)
        ),
        new ItemStack(ModItems.STEEL_INGOT.get(), 9),
        51400,
        50
      ),
      null
    );
    recipeOutput.accept(
      ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        "alloying/bronze_ingot"
      ),
      new AlloyingRecipe(
        List.of(
          new AlloyingIngredient(
            Ingredient.of(Tags.Items.INGOTS_COPPER),
            3
          ),
          new AlloyingIngredient(Ingredient.of(ModItemTags.INGOTS_TIN), 1)
        ),
        new ItemStack(ModItems.BRONZE_INGOT.get(), 4),
        6400,
        50
      ),
      null
    );
    recipeOutput.accept(
      ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        "alloying/bronze_block"
      ),
      new AlloyingRecipe(
        List.of(
          new AlloyingIngredient(
            Ingredient.of(Tags.Items.STORAGE_BLOCKS_COPPER),
            3
          ),
          new AlloyingIngredient(
            Ingredient.of(ModItemTags.STORAGE_BLOCKS_TIN),
            1
          )
        ),
        new ItemStack(ModBlocks.BRONZE_BLOCK.get(), 4),
        51400,
        50
      ),
      null
    );

    // 高能物质团（三原料 2:1:3）：烬龙耗能最少，腾龙次之，核龙最高；产出 1 / 3 / 9 个
    recipeOutput.accept(
      ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        "alloying/high_energy_matter_cluster_coraconic"
      ),
      new AlloyingRecipe(
        List.of(
          new AlloyingIngredient(
            Ingredient.of(ModItems.DEPLETED_CORACONIC_FUEL_ROD.get()),
            2
          ),
          new AlloyingIngredient(Ingredient.of(Items.REDSTONE), 1),
          new AlloyingIngredient(
            Ingredient.of(ModItemTags.ELEMENTS_CORACONIC),
            3
          )
        ),
        new ItemStack(ModItems.HIGH_ENERGY_MATTER_CLUSTER.get(), 1),
        320_000,
        100
      ),
      null
    );
    recipeOutput.accept(
      ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        "alloying/high_energy_matter_cluster_aviraconic"
      ),
      new AlloyingRecipe(
        List.of(
          new AlloyingIngredient(
            Ingredient.of(ModItems.DEPLETED_AVIRACONIC_FUEL_ROD.get()),
            2
          ),
          new AlloyingIngredient(
            Ingredient.of(ModItems.DRAGON_BREATH_CRYSTAL.get()),
            1
          ),
          new AlloyingIngredient(
            Ingredient.of(ModItemTags.ELEMENTS_AVIRACONIC),
            3
          )
        ),
        new ItemStack(ModItems.HIGH_ENERGY_MATTER_CLUSTER.get(), 3),
        160_000,
        80
      ),
      null
    );
    recipeOutput.accept(
      ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        "alloying/high_energy_matter_cluster_emberaconic"
      ),
      new AlloyingRecipe(
        List.of(
          new AlloyingIngredient(
            Ingredient.of(ModItems.DEPLETED_EMBERACONIC_FUEL_ROD.get()),
            2
          ),
          new AlloyingIngredient(
            Ingredient.of(ModItems.PLUME_OF_DUSK.get()),
            1
          ),
          new AlloyingIngredient(
            Ingredient.of(ModItemTags.ELEMENTS_EMBERACONIC),
            3
          )
        ),
        new ItemStack(ModItems.HIGH_ENERGY_MATTER_CLUSTER.get(), 9),
        80_000,
        60
      ),
      null
    );
  }
}
