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
 * 电路蚀刻配方序列化器。
 *
 * <p>Circuit etching recipe serializer.
 */
public class CircuitEtchingRecipeSerializer
  implements RecipeSerializer<CircuitEtchingRecipe>
{

  @Override
  public MapCodec<CircuitEtchingRecipe> codec() {
    return CircuitEtchingRecipe.CODEC;
  }

  @Override
  public StreamCodec<
    RegistryFriendlyByteBuf,
    CircuitEtchingRecipe
  > streamCodec() {
    return CircuitEtchingRecipe.STREAM_CODEC;
  }
}
