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
import aestastel.coraconic.common.recipe.CrushingRecipe;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;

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
  }
}
