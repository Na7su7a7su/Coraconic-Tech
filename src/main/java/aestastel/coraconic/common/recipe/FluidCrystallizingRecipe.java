/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

/**
 * 流体结晶器配方：消耗指定流体与能量，结晶产出物品。
 *
 * <p>Fluid crystallizing recipe: consumes a sized fluid ingredient and energy
 * over {@code time} ticks to crystallize an item output.
 */
public record FluidCrystallizingRecipe(
  SizedFluidIngredient fluid,
  ItemStackReference result,
  int energy,
  int time
) implements Recipe<FluidCrystallizingRecipeInput> {

  public FluidCrystallizingRecipe(
    SizedFluidIngredient fluid,
    ItemStack result,
    int energy,
    int time
  ) {
    this(fluid, ItemStackReference.of(result), energy, time);
  }

  public static final MapCodec<FluidCrystallizingRecipe> CODEC =
    RecordCodecBuilder.mapCodec(instance ->
      instance
        .group(
          SizedFluidIngredient.FLAT_CODEC
            .fieldOf("fluid")
            .forGetter(FluidCrystallizingRecipe::fluid),
          ItemStackReference.CODEC
            .fieldOf("result")
            .forGetter(FluidCrystallizingRecipe::result),
          Codec.INT
            .optionalFieldOf("energy", 20_000)
            .forGetter(FluidCrystallizingRecipe::energy),
          Codec.intRange(1, 72_000)
            .optionalFieldOf("time", 80)
            .forGetter(FluidCrystallizingRecipe::time)
        )
        .apply(instance, FluidCrystallizingRecipe::new)
    );

  public static final StreamCodec<
    RegistryFriendlyByteBuf,
    FluidCrystallizingRecipe
  > STREAM_CODEC = StreamCodec.of(
    FluidCrystallizingRecipe::toNetwork,
    FluidCrystallizingRecipe::fromNetwork
  );

  public FluidCrystallizingRecipe {
    if (energy < 0) {
      throw new IllegalArgumentException(
        "Fluid crystallizing recipe energy must not be negative"
      );
    }
    if (time < 1) {
      throw new IllegalArgumentException(
        "Fluid crystallizing recipe time must be positive"
      );
    }
  }

  @Override
  public boolean matches(FluidCrystallizingRecipeInput input, Level level) {
    return this.fluid.test(input.fluid());
  }

  @Override
  public ItemStack assemble(
    FluidCrystallizingRecipeInput input,
    HolderLookup.Provider registries
  ) {
    return this.result.resolve();
  }

  @Override
  public boolean canCraftInDimensions(int width, int height) {
    return true;
  }

  @Override
  public ItemStack getResultItem(HolderLookup.Provider registries) {
    return this.result.resolve();
  }

  @Override
  public NonNullList<Ingredient> getIngredients() {
    return NonNullList.create();
  }

  public int energyForTick(int progress) {
    if (this.energy <= 0) {
      return 0;
    }

    int clampedProgress = Math.max(0, Math.min(progress, this.time - 1));
    int perTick = Math.max(1, this.energy / this.time);
    long consumedBefore = (long) perTick * clampedProgress;
    long remaining = (long) this.energy - consumedBefore;
    if (remaining <= 0L) {
      return 0;
    }
    if (progress >= this.time - 1) {
      return (int) Math.min(remaining, Integer.MAX_VALUE);
    }
    return (int) Math.min((long) perTick, remaining);
  }

  @Override
  public RecipeSerializer<?> getSerializer() {
    return ModRecipes.FLUID_CRYSTALLIZING_SERIALIZER.get();
  }

  @Override
  public RecipeType<?> getType() {
    return ModRecipes.FLUID_CRYSTALLIZING_TYPE.get();
  }

  private static void toNetwork(
    RegistryFriendlyByteBuf buffer,
    FluidCrystallizingRecipe recipe
  ) {
    SizedFluidIngredient.STREAM_CODEC.encode(buffer, recipe.fluid);
    ItemStackReference.STREAM_CODEC.encode(buffer, recipe.result);
    buffer.writeVarInt(recipe.energy);
    buffer.writeVarInt(recipe.time);
  }

  private static FluidCrystallizingRecipe fromNetwork(
    RegistryFriendlyByteBuf buffer
  ) {
    SizedFluidIngredient fluid = SizedFluidIngredient.STREAM_CODEC.decode(
      buffer
    );
    ItemStackReference result = ItemStackReference.STREAM_CODEC.decode(buffer);
    int energy = buffer.readVarInt();
    int time = buffer.readVarInt();
    return new FluidCrystallizingRecipe(fluid, result, energy, time);
  }
}
