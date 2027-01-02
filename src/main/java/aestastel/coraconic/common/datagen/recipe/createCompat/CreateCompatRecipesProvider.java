/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.datagen.recipe.createCompat;

import aestastel.coraconic.CoraconicTech;
import aestastel.coraconic.common.recipe.AlloyingIngredient;
import aestastel.coraconic.common.recipe.AlloyingRecipe;
import aestastel.coraconic.common.recipe.ItemStackReference;
import aestastel.coraconic.common.tag.ModItemTags;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.conditions.ModLoadedCondition;

/**
 * Create（机械动力）兼容配方生成器。
 *
 * <p>数据生成阶段无条件输出配方，输入通过通用标签（{@code #c:ingots/copper}、{@code #c:ingots/zinc}）匹配，
 * 产出跨模组物品以 {@link ResourceLocation} 引用；运行时通过 {@code mod_loaded} 条件限制在安装 Create 时加载，
 * 不依赖 Create 编译期类。
 *
 * <p>Create compatibility recipe provider. Recipes are always generated with
 * tag-based inputs and ResourceLocation-referenced outputs, guarded at runtime
 * by a {@code mod_loaded} condition for {@code create}.
 */
public class CreateCompatRecipesProvider extends RecipeProvider {

  public CreateCompatRecipesProvider(
    PackOutput output,
    CompletableFuture<HolderLookup.Provider> registries
  ) {
    super(output, registries);
  }

  @Override
  protected void buildRecipes(RecipeOutput recipeOutput) {
    RecipeOutput compatOutput = recipeOutput.withConditions(
      new ModLoadedCondition("create")
    );

    // 1*铜锭 (#c:ingots/copper) + 1*锌锭 (#c:ingots/zinc) -> 2*黄铜锭 (create:brass_ingot)
    compatOutput.accept(
      ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        "create_compat/alloying_brass_ingot"
      ),
      new AlloyingRecipe(
        List.of(
          new AlloyingIngredient(Ingredient.of(Tags.Items.INGOTS_COPPER), 1),
          new AlloyingIngredient(Ingredient.of(ModItemTags.INGOTS_ZINC), 1)
        ),
        new ItemStackReference(
          ResourceLocation.fromNamespaceAndPath("create", "brass_ingot"),
          2
        ),
        3_200,
        40
      ),
      null
    );
  }
}
