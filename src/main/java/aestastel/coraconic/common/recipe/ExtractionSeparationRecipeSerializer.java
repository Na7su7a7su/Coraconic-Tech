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
 * 萃取分离配方序列化器。
 *
 * <p>Extraction separation recipe serializer.
 */
public class ExtractionSeparationRecipeSerializer
  implements RecipeSerializer<ExtractionSeparationRecipe>
{

  @Override
  public MapCodec<ExtractionSeparationRecipe> codec() {
    return ExtractionSeparationRecipe.CODEC;
  }

  @Override
  public StreamCodec<
    RegistryFriendlyByteBuf,
    ExtractionSeparationRecipe
  > streamCodec() {
    return ExtractionSeparationRecipe.STREAM_CODEC;
  }
}
