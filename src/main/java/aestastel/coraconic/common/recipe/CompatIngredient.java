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
import java.util.Objects;
import java.util.function.Predicate;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.fml.ModList;
import org.jetbrains.annotations.Nullable;

/**
 * 带模组存在检查与数量的通用配方原料。
 *
 * <p>该类型独立于合金仪、器械组合仪与电路蚀刻仪的专用原料记录。调用方应
 * 先通过 {@link #isAvailable()} 确认所需模组存在，再使用该原料构建或注册
 * 配方。
 *
 * <p>Generic counted recipe ingredient with a required-mod check. It is
 * independent from the machine-specific ingredient records. Callers should
 * check {@link #isAvailable()} before using it in a recipe.
 */
public record CompatIngredient(
  String requiredModId,
  Ingredient ingredient,
  int count
) implements Predicate<ItemStack> {

  public static final Codec<CompatIngredient> CODEC =
    RecordCodecBuilder.create(instance ->
      instance
        .group(
          Codec.STRING
            .fieldOf("required_mod_id")
            .forGetter(CompatIngredient::requiredModId),
          Ingredient.CODEC
            .fieldOf("ingredient")
            .forGetter(CompatIngredient::ingredient),
          Codec.intRange(1, 64)
            .fieldOf("count")
            .forGetter(CompatIngredient::count)
        )
        .apply(instance, CompatIngredient::new)
    );

  public static final StreamCodec<
    RegistryFriendlyByteBuf,
    CompatIngredient
  > STREAM_CODEC = StreamCodec.of(
    (buffer, value) -> {
      buffer.writeUtf(value.requiredModId());
      Ingredient.CONTENTS_STREAM_CODEC.encode(buffer, value.ingredient());
      buffer.writeVarInt(value.count());
    },
    buffer ->
      new CompatIngredient(
        buffer.readUtf(),
        Ingredient.CONTENTS_STREAM_CODEC.decode(buffer),
        buffer.readVarInt()
      )
  );

  public CompatIngredient {
    Objects.requireNonNull(requiredModId, "requiredModId");
    Objects.requireNonNull(ingredient, "ingredient");
    if (requiredModId.isBlank()) {
      throw new IllegalArgumentException("requiredModId must not be blank");
    }
    if (count < 1 || count > 64) {
      throw new IllegalArgumentException("count must be between 1 and 64");
    }
  }

  /** {@return 所需模组当前是否已加载} */
  public boolean isAvailable() {
    return ModList.get().isLoaded(this.requiredModId);
  }

  @Override
  public boolean test(@Nullable ItemStack stack) {
    return this.ingredient.test(stack);
  }
}
