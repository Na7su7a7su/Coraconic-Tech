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
import aestastel.coraconic.common.recipe.FluidCrystallizingRecipe;
import aestastel.coraconic.common.tag.ModFluidTags;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

/**
 * 流体结晶器配方生成器。
 *
 * <p>Fluid crystallizer recipe provider.
 */
public class ModFluidCrystallizingRecipesProvider extends RecipeProvider {

  public ModFluidCrystallizingRecipesProvider(
    PackOutput output,
    CompletableFuture<HolderLookup.Provider> registries
  ) {
    super(output, registries);
  }

  @Override
  protected void buildRecipes(RecipeOutput recipeOutput) {
    register(
      recipeOutput,
      "water_to_ice",
      SizedFluidIngredient.of(Fluids.WATER, 1_000),
      new ItemStack(Items.ICE, 1),
      10_000,
      60
    );
    register(
      recipeOutput,
      "lava_to_obsidian",
      SizedFluidIngredient.of(Fluids.LAVA, 1_000),
      new ItemStack(Items.OBSIDIAN, 1),
      40_000,
      100
    );
    register(
      recipeOutput,
      "dragon_breath_to_crystal",
      SizedFluidIngredient.of(ModFluidTags.DRAGON_BREATH, 250),
      new ItemStack(ModItems.DRAGON_BREATH_CRYSTAL.get(), 1),
      20_000,
      80
    );
    register(
      recipeOutput,
      "dusk_to_plume_of_dusk",
      SizedFluidIngredient.of(ModFluidTags.DUSK, 250),
      new ItemStack(ModItems.PLUME_OF_DUSK.get(), 1),
      20_000,
      80
    );
    register(
      recipeOutput,
      "neutrino_to_aerogel",
      SizedFluidIngredient.of(ModFluidTags.NEUTRINO, 250),
      new ItemStack(ModItems.NEUTRINO_AEROGEL.get(), 1),
      40_000,
      100
    );
    register(
      recipeOutput,
      "high_energy_neutrino_fuel_to_cluster",
      SizedFluidIngredient.of(ModFluidTags.HIGH_ENERGY_NEUTRINO_FUEL, 200),
      new ItemStack(ModItems.HIGH_ENERGY_NEUTRINO_CLUSTER.get(), 1),
      80_000,
      100
    );
  }

  private static void register(
    RecipeOutput recipeOutput,
    String name,
    SizedFluidIngredient fluid,
    ItemStack result,
    int energy,
    int time
  ) {
    recipeOutput.accept(
      ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        "fluid_crystallizing/" + name
      ),
      new FluidCrystallizingRecipe(fluid, result, energy, time),
      null
    );
  }
}
