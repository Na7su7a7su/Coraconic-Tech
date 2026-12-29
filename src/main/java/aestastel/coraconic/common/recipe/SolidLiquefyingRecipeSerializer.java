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
 * 固体液化机配方序列化器。
 *
 * <p>Solid liquefying recipe serializer.
 */
public class SolidLiquefyingRecipeSerializer
  implements RecipeSerializer<SolidLiquefyingRecipe>
{

  @Override
  public MapCodec<SolidLiquefyingRecipe> codec() {
    return SolidLiquefyingRecipe.CODEC;
  }

  @Override
  public StreamCodec<
    RegistryFriendlyByteBuf,
    SolidLiquefyingRecipe
  > streamCodec() {
    return SolidLiquefyingRecipe.STREAM_CODEC;
  }
}
