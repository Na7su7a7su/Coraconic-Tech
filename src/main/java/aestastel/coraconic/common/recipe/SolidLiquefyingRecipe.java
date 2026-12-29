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
import java.util.Objects;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * 固体液化机配方：消耗单个固体原料与能量，液化产出指定流体。
 *
 * <p>Solid liquefying recipe: consumes a solid item ingredient and energy
 * over {@code time} ticks to liquefy it into a fluid output.
 */
public record SolidLiquefyingRecipe(
  Ingredient ingredient,
  FluidStack result,
  int energy,
  int time
) implements Recipe<SingleRecipeInput> {

  public static final MapCodec<SolidLiquefyingRecipe> CODEC =
    RecordCodecBuilder.mapCodec(instance ->
      instance
        .group(
          Ingredient.CODEC
            .fieldOf("ingredient")
            .forGetter(SolidLiquefyingRecipe::ingredient),
          FluidStack.CODEC
            .fieldOf("result")
            .forGetter(SolidLiquefyingRecipe::result),
          Codec.INT
            .optionalFieldOf("energy", 10_000)
            .forGetter(SolidLiquefyingRecipe::energy),
          Codec.intRange(1, 72_000)
            .optionalFieldOf("time", 60)
            .forGetter(SolidLiquefyingRecipe::time)
        )
        .apply(instance, SolidLiquefyingRecipe::new)
    );

  public static final StreamCodec<
    RegistryFriendlyByteBuf,
    SolidLiquefyingRecipe
  > STREAM_CODEC = StreamCodec.of(
    SolidLiquefyingRecipe::toNetwork,
    SolidLiquefyingRecipe::fromNetwork
  );

  public SolidLiquefyingRecipe {
    Objects.requireNonNull(ingredient, "ingredient");
    Objects.requireNonNull(result, "result");
    if (result.isEmpty()) {
      throw new IllegalArgumentException(
        "Solid liquefying recipe fluid result must not be empty"
      );
    }
    if (energy < 0) {
      throw new IllegalArgumentException(
        "Solid liquefying recipe energy must not be negative"
      );
    }
    if (time < 1) {
      throw new IllegalArgumentException(
        "Solid liquefying recipe time must be positive"
      );
    }
    result = result.copy();
  }

  public FluidStack resultCopy() {
    return this.result.copy();
  }

  @Override
  public boolean matches(SingleRecipeInput input, Level level) {
    return this.ingredient.test(input.getItem(0));
  }

  @Override
  public ItemStack assemble(
    SingleRecipeInput input,
    HolderLookup.Provider registries
  ) {
    return ItemStack.EMPTY;
  }

  @Override
  public boolean canCraftInDimensions(int width, int height) {
    return true;
  }

  @Override
  public ItemStack getResultItem(HolderLookup.Provider registries) {
    return ItemStack.EMPTY;
  }

  @Override
  public NonNullList<Ingredient> getIngredients() {
    NonNullList<Ingredient> list = NonNullList.create();
    list.add(this.ingredient);
    return list;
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
    return ModRecipes.SOLID_LIQUEFYING_SERIALIZER.get();
  }

  @Override
  public RecipeType<?> getType() {
    return ModRecipes.SOLID_LIQUEFYING_TYPE.get();
  }

  private static void toNetwork(
    RegistryFriendlyByteBuf buffer,
    SolidLiquefyingRecipe recipe
  ) {
    Ingredient.CONTENTS_STREAM_CODEC.encode(buffer, recipe.ingredient);
    FluidStack.STREAM_CODEC.encode(buffer, recipe.result);
    buffer.writeVarInt(recipe.energy);
    buffer.writeVarInt(recipe.time);
  }

  private static SolidLiquefyingRecipe fromNetwork(
    RegistryFriendlyByteBuf buffer
  ) {
    Ingredient ingredient = Ingredient.CONTENTS_STREAM_CODEC.decode(buffer);
    FluidStack result = FluidStack.STREAM_CODEC.decode(buffer);
    int energy = buffer.readVarInt();
    int time = buffer.readVarInt();
    return new SolidLiquefyingRecipe(ingredient, result, energy, time);
  }
}
