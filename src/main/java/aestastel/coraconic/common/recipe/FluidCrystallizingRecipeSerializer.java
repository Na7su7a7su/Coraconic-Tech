/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.recipe;

import com.mojang.serialization.MapCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.RecipeSerializer;

/**
 * 流体结晶配方序列化器。
 *
 * <p>Fluid crystallizing recipe serializer.
 */
public class FluidCrystallizingRecipeSerializer
  implements RecipeSerializer<FluidCrystallizingRecipe>
{

  @Override
  public MapCodec<FluidCrystallizingRecipe> codec() {
    return FluidCrystallizingRecipe.CODEC;
  }

  @Override
  public StreamCodec<
    RegistryFriendlyByteBuf,
    FluidCrystallizingRecipe
  > streamCodec() {
    return FluidCrystallizingRecipe.STREAM_CODEC;
  }
}
