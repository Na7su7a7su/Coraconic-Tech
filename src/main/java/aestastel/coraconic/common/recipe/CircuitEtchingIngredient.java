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
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

/**
 * 带数量的电路蚀刻原料。
 *
 * <p>与器械组合原料分开声明，使电路蚀刻配方拥有独立的序列化结构，后续可以
 * 单独扩展原料槽位或其他约束而不影响器械组合仪配方。
 *
 * <p>A circuit etching ingredient with a required stack count. It is declared
 * separately from the instrument assembling ingredient so the circuit etching
 * recipe can evolve its ingredient structure independently.
 */
public record CircuitEtchingIngredient(Ingredient ingredient, int count) {
  public static final Codec<CircuitEtchingIngredient> CODEC =
    RecordCodecBuilder.create(instance ->
      instance
        .group(
          Ingredient.CODEC
            .fieldOf("ingredient")
            .forGetter(CircuitEtchingIngredient::ingredient),
          Codec.intRange(1, 64)
            .fieldOf("count")
            .forGetter(CircuitEtchingIngredient::count)
        )
        .apply(instance, CircuitEtchingIngredient::new)
    );

  public static final StreamCodec<
    RegistryFriendlyByteBuf,
    CircuitEtchingIngredient
  > STREAM_CODEC = StreamCodec.of(
    (buffer, value) -> {
      Ingredient.CONTENTS_STREAM_CODEC.encode(buffer, value.ingredient());
      buffer.writeVarInt(value.count());
    },
    buffer ->
      new CircuitEtchingIngredient(
        Ingredient.CONTENTS_STREAM_CODEC.decode(buffer),
        buffer.readVarInt()
      )
  );

  public boolean test(ItemStack stack) {
    return this.ingredient.test(stack);
  }
}
