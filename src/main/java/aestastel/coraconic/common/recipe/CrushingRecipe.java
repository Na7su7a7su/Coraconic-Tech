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

/**
 * 粉碎仪配方：把单个原料加工为单个结果。
 *
 * <p>能量为完整加工过程的总耗能，{@code time} 为所需 tick 数。结果以
 * {@link ItemStackReference} 表示，便于后续加入跨模组粉碎配方。
 *
 * <p>Crushing recipe: processes a single ingredient into a single result.
 * Energy is the total cost of the process and time is the number of ticks. The
 * result uses {@link ItemStackReference} so cross-mod crushing recipes can be
 * added later.
 */
public record CrushingRecipe(
  Ingredient ingredient,
  ItemStackReference result,
  int energy,
  int time
) implements Recipe<SingleRecipeInput> {

  public CrushingRecipe(
    Ingredient ingredient,
    ItemStack result,
    int energy,
    int time
  ) {
    this(ingredient, ItemStackReference.of(result), energy, time);
  }

  public static final MapCodec<CrushingRecipe> CODEC =
    RecordCodecBuilder.mapCodec(instance ->
      instance
        .group(
          Ingredient.CODEC
            .fieldOf("ingredient")
            .forGetter(CrushingRecipe::ingredient),
          ItemStackReference.CODEC
            .fieldOf("result")
            .forGetter(CrushingRecipe::result),
          Codec.INT
            .fieldOf("energy")
            .forGetter(CrushingRecipe::energy),
          Codec.intRange(1, 72_000)
            .fieldOf("time")
            .forGetter(CrushingRecipe::time)
        )
        .apply(instance, CrushingRecipe::new)
    );

  public static final StreamCodec<
    RegistryFriendlyByteBuf,
    CrushingRecipe
  > STREAM_CODEC = StreamCodec.of(
    CrushingRecipe::toNetwork,
    CrushingRecipe::fromNetwork
  );

  public CrushingRecipe {
    Objects.requireNonNull(ingredient, "ingredient");
    if (energy < 0) {
      throw new IllegalArgumentException(
        "Crushing recipe energy must not be negative"
      );
    }
    if (time < 1) {
      throw new IllegalArgumentException(
        "Crushing recipe time must be positive"
      );
    }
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
    NonNullList<Ingredient> list = NonNullList.create();
    list.add(this.ingredient);
    return list;
  }

  /**
   * {@return 单个 tick 的能量消耗}
   *
   * <p>无耗能配方返回 0，其余配方向上取整，保证每 tick 都能推进进度。
   *
   * <p>Returns the energy cost per tick. Recipes without energy cost return 0;
   * other recipes round up so progress advances every tick.
   */
  public int energyPerTick() {
    if (this.energy <= 0) {
      return 0;
    }
    return Math.max(1, (this.energy + this.time - 1) / this.time);
  }

  @Override
  public RecipeSerializer<?> getSerializer() {
    return ModRecipes.CRUSHING_SERIALIZER.get();
  }

  @Override
  public RecipeType<?> getType() {
    return ModRecipes.CRUSHING_TYPE.get();
  }

  private static void toNetwork(
    RegistryFriendlyByteBuf buffer,
    CrushingRecipe recipe
  ) {
    Ingredient.CONTENTS_STREAM_CODEC.encode(buffer, recipe.ingredient);
    ItemStackReference.STREAM_CODEC.encode(buffer, recipe.result);
    buffer.writeVarInt(recipe.energy);
    buffer.writeVarInt(recipe.time);
  }

  private static CrushingRecipe fromNetwork(
    RegistryFriendlyByteBuf buffer
  ) {
    return new CrushingRecipe(
      Ingredient.CONTENTS_STREAM_CODEC.decode(buffer),
      ItemStackReference.STREAM_CODEC.decode(buffer),
      buffer.readVarInt(),
      buffer.readVarInt()
    );
  }
}
