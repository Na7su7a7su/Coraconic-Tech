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
import aestastel.coraconic.common.recipe.CircuitEtchingRecipe;
import aestastel.coraconic.common.recipe.InstrumentAssemblingIngredient;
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
 * 电路蚀刻配方生成器。
 *
 * <p>Circuit etching recipe provider.
 */
public class ModCircuitEtchingRecipesProvider extends RecipeProvider {

  public ModCircuitEtchingRecipesProvider(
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
        "circuit_etching/primitive_computation_circuit"
      ),
      new CircuitEtchingRecipe(
        List.of(
          new InstrumentAssemblingIngredient(
            Ingredient.of(ModItemTags.WAFER_BASIC),
            1
          ),
          new InstrumentAssemblingIngredient(
            Ingredient.of(Tags.Items.INGOTS_GOLD),
            1
          ),
          new InstrumentAssemblingIngredient(Ingredient.of(Items.REDSTONE), 1)
        ),
        new ItemStack(ModItems.PRIMITIVE_COMPUTATION_CIRCUIT.get(), 2),
        1_280,
        40
      ),
      null
    );

    recipeOutput.accept(
      ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        "circuit_etching/primitive_computation_circuit_from_clear_wafer"
      ),
      new CircuitEtchingRecipe(
        List.of(
          new InstrumentAssemblingIngredient(
            Ingredient.of(ModItemTags.WAFER_CLEAR),
            1
          ),
          new InstrumentAssemblingIngredient(
            Ingredient.of(Tags.Items.INGOTS_GOLD),
            1
          ),
          new InstrumentAssemblingIngredient(Ingredient.of(Items.REDSTONE), 1)
        ),
        new ItemStack(ModItems.PRIMITIVE_COMPUTATION_CIRCUIT.get(), 4),
        2_560,
        40
      ),
      null
    );

    recipeOutput.accept(
      ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        "circuit_etching/enhanced_computation_circuit"
      ),
      new CircuitEtchingRecipe(
        List.of(
          new InstrumentAssemblingIngredient(
            Ingredient.of(ModItemTags.CIRCUITS_PRIMITIVE),
            4
          ),
          new InstrumentAssemblingIngredient(
            Ingredient.of(ModItemTags.INGOTS_CORACONIC),
            1
          ),
          new InstrumentAssemblingIngredient(
            Ingredient.of(ModItemTags.ELEMENTS_CORACONIC),
            1
          )
        ),
        new ItemStack(ModItems.ENHANCED_COMPUTATION_CIRCUIT.get(), 4),
        5_120,
        60
      ),
      null
    );

    recipeOutput.accept(
      ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        "circuit_etching/ascendant_computation_circuit"
      ),
      new CircuitEtchingRecipe(
        List.of(
          new InstrumentAssemblingIngredient(
            Ingredient.of(ModItemTags.CIRCUITS_ENHANCED),
            4
          ),
          new InstrumentAssemblingIngredient(
            Ingredient.of(ModItemTags.INGOTS_AVIRACONIC),
            1
          ),
          new InstrumentAssemblingIngredient(
            Ingredient.of(ModItemTags.ELEMENTS_AVIRACONIC),
            1
          )
        ),
        new ItemStack(ModItems.ASCENDANT_COMPUTATION_CIRCUIT.get(), 4),
        10_240,
        80
      ),
      null
    );

    recipeOutput.accept(
      ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        "circuit_etching/superior_computation_circuit"
      ),
      new CircuitEtchingRecipe(
        List.of(
          new InstrumentAssemblingIngredient(
            Ingredient.of(ModItemTags.CIRCUITS_ASCENDANT),
            4
          ),
          new InstrumentAssemblingIngredient(
            Ingredient.of(ModItemTags.INGOTS_EMBERACONIC),
            1
          ),
          new InstrumentAssemblingIngredient(
            Ingredient.of(ModItemTags.ELEMENTS_EMBERACONIC),
            1
          )
        ),
        new ItemStack(ModItems.SUPERIOR_COMPUTATION_CIRCUIT.get(), 4),
        20_480,
        100
      ),
      null
    );

    recipeOutput.accept(
      ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        "circuit_etching/primitive_energy_center_chip"
      ),
      new CircuitEtchingRecipe(
        List.of(
          new InstrumentAssemblingIngredient(
            Ingredient.of(Blocks.COPPER_BLOCK),
            1
          ),
          new InstrumentAssemblingIngredient(Ingredient.of(Items.REDSTONE), 1),
          new InstrumentAssemblingIngredient(
            Ingredient.of(ModItemTags.INGOTS_TIN),
            1
          ),
          new InstrumentAssemblingIngredient(
            Ingredient.of(ModItemTags.INGOTS_LEAD),
            1
          )
        ),
        new ItemStack(ModItems.ENERGY_CENTER_CHIP_PRIMITIVE.get(), 4),
        2_560,
        40
      ),
      null
    );

    recipeOutput.accept(
      ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        "circuit_etching/enhanced_energy_center_chip"
      ),
      new CircuitEtchingRecipe(
        List.of(
          new InstrumentAssemblingIngredient(
            Ingredient.of(ModItems.ENERGY_CENTER_CHIP_PRIMITIVE.get()),
            4
          ),
          new InstrumentAssemblingIngredient(Ingredient.of(Items.REDSTONE), 1),
          new InstrumentAssemblingIngredient(
            Ingredient.of(ModItemTags.INGOTS_CORACONIC),
            1
          ),
          new InstrumentAssemblingIngredient(
            Ingredient.of(Tags.Items.INGOTS_GOLD),
            1
          )
        ),
        new ItemStack(ModItems.ENERGY_CENTER_CHIP_ENHANCED.get(), 4),
        5_120,
        60
      ),
      null
    );

    recipeOutput.accept(
      ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        "circuit_etching/ascendant_energy_center_chip"
      ),
      new CircuitEtchingRecipe(
        List.of(
          new InstrumentAssemblingIngredient(
            Ingredient.of(ModItems.ENERGY_CENTER_CHIP_ENHANCED.get()),
            4
          ),
          new InstrumentAssemblingIngredient(Ingredient.of(Items.REDSTONE), 1),
          new InstrumentAssemblingIngredient(
            Ingredient.of(ModItemTags.INGOTS_AVIRACONIC),
            1
          ),
          new InstrumentAssemblingIngredient(
            Ingredient.of(Items.DIAMOND),
            1
          )
        ),
        new ItemStack(ModItems.ENERGY_CENTER_CHIP_ASCENDANT.get(), 4),
        10_240,
        80
      ),
      null
    );

    recipeOutput.accept(
      ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        "circuit_etching/superior_energy_center_chip"
      ),
      new CircuitEtchingRecipe(
        List.of(
          new InstrumentAssemblingIngredient(
            Ingredient.of(ModItems.ENERGY_CENTER_CHIP_ASCENDANT.get()),
            4
          ),
          new InstrumentAssemblingIngredient(Ingredient.of(Items.REDSTONE), 1),
          new InstrumentAssemblingIngredient(
            Ingredient.of(ModItemTags.INGOTS_EMBERACONIC),
            1
          ),
          new InstrumentAssemblingIngredient(
            Ingredient.of(Items.NETHERITE_SCRAP),
            1
          )
        ),
        new ItemStack(ModItems.ENERGY_CENTER_CHIP_SUPERIOR.get(), 4),
        20_480,
        100
      ),
      null
    );
  }
}
