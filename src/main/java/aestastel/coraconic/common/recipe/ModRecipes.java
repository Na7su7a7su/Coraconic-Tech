/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.recipe;

import aestastel.coraconic.CoraconicTech;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.crafting.IngredientType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * 模组配方类型与序列化器注册器。
 *
 * <p>Mod recipe type and serializer registry.
 */
public final class ModRecipes {

  public static final DeferredRegister<RecipeType<?>> RECIPE_TYPES =
    DeferredRegister.create(Registries.RECIPE_TYPE, CoraconicTech.MODID);

  public static final DeferredRegister<RecipeSerializer<?>>
    RECIPE_SERIALIZERS = DeferredRegister.create(
      Registries.RECIPE_SERIALIZER,
      CoraconicTech.MODID
    );

  public static final DeferredRegister<IngredientType<?>>
    INGREDIENT_TYPES = DeferredRegister.create(
      NeoForgeRegistries.Keys.INGREDIENT_TYPES,
      CoraconicTech.MODID
    );

  public static final DeferredHolder<
    IngredientType<?>,
    IngredientType<ResourceLocationIngredient>
  > RESOURCE_LOCATION_INGREDIENT = INGREDIENT_TYPES.register(
    "resource_location",
    () ->
      new IngredientType<>(
        ResourceLocationIngredient.CODEC,
        ResourceLocationIngredient.STREAM_CODEC
      )
  );

  public static final DeferredHolder<
    RecipeType<?>,
    RecipeType<AlloyingRecipe>
  > ALLOYING_TYPE = RECIPE_TYPES.register(
    "alloying",
    () ->
      RecipeType.simple(
        ResourceLocation.fromNamespaceAndPath(
          CoraconicTech.MODID,
          "alloying"
        )
      )
  );

  public static final DeferredHolder<
    RecipeSerializer<?>,
    RecipeSerializer<AlloyingRecipe>
  > ALLOYING_SERIALIZER = RECIPE_SERIALIZERS.register(
    "alloying",
    AlloyingRecipeSerializer::new
  );

  public static final DeferredHolder<
    RecipeType<?>,
    RecipeType<ResonanceCrystallizingRecipe>
  > RESONANCE_CRYSTALLIZING_TYPE = RECIPE_TYPES.register(
    "resonance_crystallizing",
    () ->
      RecipeType.simple(
        ResourceLocation.fromNamespaceAndPath(
          CoraconicTech.MODID,
          "resonance_crystallizing"
        )
      )
  );

  public static final DeferredHolder<
    RecipeSerializer<?>,
    RecipeSerializer<ResonanceCrystallizingRecipe>
  > RESONANCE_CRYSTALLIZING_SERIALIZER =
    RECIPE_SERIALIZERS.register(
      "resonance_crystallizing",
      ResonanceCrystallizingRecipeSerializer::new
    );

  public static final DeferredHolder<
    RecipeType<?>,
    RecipeType<FluidCrystallizingRecipe>
  > FLUID_CRYSTALLIZING_TYPE = RECIPE_TYPES.register(
    "fluid_crystallizing",
    () ->
      RecipeType.simple(
        ResourceLocation.fromNamespaceAndPath(
          CoraconicTech.MODID,
          "fluid_crystallizing"
        )
      )
  );

  public static final DeferredHolder<
    RecipeSerializer<?>,
    RecipeSerializer<FluidCrystallizingRecipe>
  > FLUID_CRYSTALLIZING_SERIALIZER = RECIPE_SERIALIZERS.register(
    "fluid_crystallizing",
    FluidCrystallizingRecipeSerializer::new
  );

  public static final DeferredHolder<
    RecipeType<?>,
    RecipeType<SolidLiquefyingRecipe>
  > SOLID_LIQUEFYING_TYPE = RECIPE_TYPES.register(
    "solid_liquefying",
    () ->
      RecipeType.simple(
        ResourceLocation.fromNamespaceAndPath(
          CoraconicTech.MODID,
          "solid_liquefying"
        )
      )
  );

  public static final DeferredHolder<
    RecipeSerializer<?>,
    RecipeSerializer<SolidLiquefyingRecipe>
  > SOLID_LIQUEFYING_SERIALIZER = RECIPE_SERIALIZERS.register(
    "solid_liquefying",
    SolidLiquefyingRecipeSerializer::new
  );

  public static final DeferredHolder<
    RecipeType<?>,
    RecipeType<InstrumentAssemblingRecipe>
  > INSTRUMENT_ASSEMBLING_TYPE = RECIPE_TYPES.register(
    "instrument_assembling",
    () ->
      RecipeType.simple(
        ResourceLocation.fromNamespaceAndPath(
          CoraconicTech.MODID,
          "instrument_assembling"
        )
      )
  );

  public static final DeferredHolder<
    RecipeSerializer<?>,
    RecipeSerializer<InstrumentAssemblingRecipe>
  > INSTRUMENT_ASSEMBLING_SERIALIZER =
    RECIPE_SERIALIZERS.register(
      "instrument_assembling",
      InstrumentAssemblingRecipeSerializer::new
    );

  public static final DeferredHolder<
    RecipeType<?>,
    RecipeType<ElementTransmutationRecipe>
  > ELEMENT_TRANSMUTATION_TYPE = RECIPE_TYPES.register(
    "element_transmutation",
    () ->
      RecipeType.simple(
        ResourceLocation.fromNamespaceAndPath(
          CoraconicTech.MODID,
          "element_transmutation"
        )
      )
  );

  public static final DeferredHolder<
    RecipeSerializer<?>,
    RecipeSerializer<ElementTransmutationRecipe>
  > ELEMENT_TRANSMUTATION_SERIALIZER =
    RECIPE_SERIALIZERS.register(
      "element_transmutation",
      ElementTransmutationRecipeSerializer::new
    );

  public static final DeferredHolder<
    RecipeType<?>,
    RecipeType<CircuitEtchingRecipe>
  > CIRCUIT_ETCHING_TYPE = RECIPE_TYPES.register(
    "circuit_etching",
    () ->
      RecipeType.simple(
        ResourceLocation.fromNamespaceAndPath(
          CoraconicTech.MODID,
          "circuit_etching"
        )
      )
  );

  public static final DeferredHolder<
    RecipeSerializer<?>,
    RecipeSerializer<CircuitEtchingRecipe>
  > CIRCUIT_ETCHING_SERIALIZER = RECIPE_SERIALIZERS.register(
    "circuit_etching",
    CircuitEtchingRecipeSerializer::new
  );

  public static final DeferredHolder<
    RecipeType<?>,
    RecipeType<CrushingRecipe>
  > CRUSHING_TYPE = RECIPE_TYPES.register(
    "crushing",
    () ->
      RecipeType.simple(
        ResourceLocation.fromNamespaceAndPath(
          CoraconicTech.MODID,
          "crushing"
        )
      )
  );

  public static final DeferredHolder<
    RecipeSerializer<?>,
    RecipeSerializer<CrushingRecipe>
  > CRUSHING_SERIALIZER = RECIPE_SERIALIZERS.register(
    "crushing",
    CrushingRecipeSerializer::new
  );

  public static final DeferredHolder<
    RecipeType<?>,
    RecipeType<ExtractionSeparationRecipe>
  > EXTRACTION_SEPARATION_TYPE = RECIPE_TYPES.register(
    "extraction_separation",
    () ->
      RecipeType.simple(
        ResourceLocation.fromNamespaceAndPath(
          CoraconicTech.MODID,
          "extraction_separation"
        )
      )
  );

  public static final DeferredHolder<
    RecipeSerializer<?>,
    RecipeSerializer<ExtractionSeparationRecipe>
  > EXTRACTION_SEPARATION_SERIALIZER = RECIPE_SERIALIZERS.register(
    "extraction_separation",
    ExtractionSeparationRecipeSerializer::new
  );

  private ModRecipes() {}

  public static void register(IEventBus eventBus) {
    RECIPE_TYPES.register(eventBus);
    RECIPE_SERIALIZERS.register(eventBus);
    INGREDIENT_TYPES.register(eventBus);
  }
}
