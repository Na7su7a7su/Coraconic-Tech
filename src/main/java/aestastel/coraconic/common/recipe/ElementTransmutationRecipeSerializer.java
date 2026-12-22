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
 * 元素嬗变配方序列化器。
 *
 * <p>Element transmutation recipe serializer.
 */
public class ElementTransmutationRecipeSerializer
  implements RecipeSerializer<ElementTransmutationRecipe>
{

  @Override
  public MapCodec<ElementTransmutationRecipe> codec() {
    return ElementTransmutationRecipe.CODEC;
  }

  @Override
  public StreamCodec<
    RegistryFriendlyByteBuf,
    ElementTransmutationRecipe
  > streamCodec() {
    return ElementTransmutationRecipe.STREAM_CODEC;
  }
}
