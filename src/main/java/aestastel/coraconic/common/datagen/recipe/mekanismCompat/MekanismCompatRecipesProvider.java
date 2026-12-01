/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.datagen.recipe.mekanismCompat;

import aestastel.coraconic.CoraconicTech;
import aestastel.coraconic.common.recipe.AlloyingIngredient;
import aestastel.coraconic.common.recipe.AlloyingRecipe;
import aestastel.coraconic.common.recipe.ItemStackReference;
import aestastel.coraconic.common.recipe.ResourceLocationIngredient;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.conditions.ModLoadedCondition;

/**
 * Mekanism 兼容配方生成器。
 *
 * <p>仅在 Mekanism 已加载时生成配方，并在运行时通过 mod_loaded 条件再次
 * 限制加载。输出物品只通过 Registry ID 获取，不依赖 Mekanism 编译类。
 *
 * <p>Mekanism compatibility recipe provider. Recipes are generated only when
 * Mekanism is loaded and are guarded again at runtime with a mod_loaded
 * condition. Output items are resolved by registry ID without a compile-time
 * Mekanism dependency.
 */
public class MekanismCompatRecipesProvider extends RecipeProvider {

  public MekanismCompatRecipesProvider(
    PackOutput output,
    CompletableFuture<HolderLookup.Provider> registries
  ) {
    super(output, registries);
  }

  @Override
  protected void buildRecipes(RecipeOutput recipeOutput) {
    RecipeOutput compatOutput = recipeOutput.withConditions(
      new ModLoadedCondition("mekanism")
    );
    compatOutput.accept(
      ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        "mekanism_compat/alloy_infused"
      ),
      new AlloyingRecipe(
        List.of(
          new AlloyingIngredient(Ingredient.of(Items.COPPER_INGOT), 4),
          new AlloyingIngredient(Ingredient.of(Items.REDSTONE), 1)
        ),
        new ItemStackReference(
          ResourceLocation.fromNamespaceAndPath("mekanism", "alloy_infused"),
          4
        ),
        6_400,
        50
      ),
      null
    );
    compatOutput.accept(
      ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        "mekanism_compat/alloy_reinforced"
      ),
      new AlloyingRecipe(
        List.of(
          new AlloyingIngredient(
            ResourceLocationIngredient.of(
              ResourceLocation.fromNamespaceAndPath("mekanism", "alloy_infused")
            ),
            4
          ),
          new AlloyingIngredient(Ingredient.of(Items.DIAMOND), 1)
        ),
        new ItemStackReference(
          ResourceLocation.fromNamespaceAndPath("mekanism", "alloy_reinforced"),
          4
        ),
        6_400,
        60
      ),
      null
    );
    compatOutput.accept(
      ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        "mekanism_compat/alloy_atomic"
      ),
      new AlloyingRecipe(
        List.of(
          new AlloyingIngredient(
            ResourceLocationIngredient.of(
              ResourceLocation.fromNamespaceAndPath(
                "mekanism",
                "alloy_reinforced"
              )
            ),
            4
          ),
          new AlloyingIngredient(
            ResourceLocationIngredient.of(
              ResourceLocation.fromNamespaceAndPath(
                "mekanism",
                "dust_refined_obsidian"
              )
            ),
            1
          )
        ),
        new ItemStackReference(
          ResourceLocation.fromNamespaceAndPath("mekanism", "alloy_atomic"),
          4
        ),
        6_400,
        60
      ),
      null
    );
  }
}
