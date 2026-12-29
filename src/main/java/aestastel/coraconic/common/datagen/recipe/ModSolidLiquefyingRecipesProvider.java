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
import aestastel.coraconic.common.fluid.ModFluids;
import aestastel.coraconic.common.item.ModItems;
import aestastel.coraconic.common.recipe.SolidLiquefyingRecipe;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * 固体液化机配方生成器。
 *
 * <p>Solid liquefier recipe provider.
 */
public class ModSolidLiquefyingRecipesProvider extends RecipeProvider {

  public ModSolidLiquefyingRecipesProvider(
    PackOutput output,
    CompletableFuture<HolderLookup.Provider> registries
  ) {
    super(output, registries);
  }

  @Override
  protected void buildRecipes(RecipeOutput recipeOutput) {
    register(
      recipeOutput,
      "ice_to_water",
      Ingredient.of(Items.ICE),
      new FluidStack(Fluids.WATER, 1_000),
      10_000,
      60
    );
    register(
      recipeOutput,
      "packed_ice_to_water",
      Ingredient.of(Items.PACKED_ICE),
      new FluidStack(Fluids.WATER, 9_000),
      40_000,
      100
    );
    register(
      recipeOutput,
      "blue_ice_to_water",
      Ingredient.of(Items.BLUE_ICE),
      new FluidStack(Fluids.WATER, 81_000),
      160_000,
      160
    );
    register(
      recipeOutput,
      "dragon_breath_crystal_to_dragon_breath",
      Ingredient.of(ModItems.DRAGON_BREATH_CRYSTAL.get()),
      new FluidStack(ModFluids.DRAGON_BREATH.get(), 250),
      20_000,
      80
    );
    register(
      recipeOutput,
      "plume_of_dusk_to_dusk",
      Ingredient.of(ModItems.PLUME_OF_DUSK.get()),
      new FluidStack(ModFluids.DUSK.get(), 250),
      20_000,
      80
    );
    register(
      recipeOutput,
      "neutrino_aerogel_to_neutrino",
      Ingredient.of(ModItems.NEUTRINO_AEROGEL.get()),
      new FluidStack(ModFluids.NEUTRINO.get(), 250),
      40_000,
      100
    );
    register(
      recipeOutput,
      "high_energy_neutrino_cluster_to_fuel",
      Ingredient.of(ModItems.HIGH_ENERGY_NEUTRINO_CLUSTER.get()),
      new FluidStack(ModFluids.HIGH_ENERGY_NEUTRINO_FUEL.get(), 200),
      80_000,
      100
    );
    register(
      recipeOutput,
      "obsidian_to_lava",
      Ingredient.of(Items.OBSIDIAN),
      new FluidStack(Fluids.LAVA, 1_000),
      40_000,
      100
    );
  }

  private static void register(
    RecipeOutput recipeOutput,
    String name,
    Ingredient ingredient,
    FluidStack result,
    int energy,
    int time
  ) {
    recipeOutput.accept(
      ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        "solid_liquefying/" + name
      ),
      new SolidLiquefyingRecipe(ingredient, result, energy, time),
      null
    );
  }
}
