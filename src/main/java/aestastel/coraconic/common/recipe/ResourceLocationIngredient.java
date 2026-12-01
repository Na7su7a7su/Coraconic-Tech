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
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Objects;
import java.util.stream.Stream;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.crafting.ICustomIngredient;
import net.neoforged.neoforge.common.crafting.IngredientType;

/**
 * 以 ResourceLocation 表示的配方原料。
 *
 * <p>该原料在数据生成阶段不需要目标物品已注册，因此可以生成未安装模组的
 * 兼容配方 JSON；运行时再通过注册表解析。
 *
 * <p>Recipe ingredient represented by a ResourceLocation. Data generation does
 * not require the target item to be registered; resolution happens at runtime.
 */
public record ResourceLocationIngredient(ResourceLocation id)
  implements ICustomIngredient
{

  public static final MapCodec<ResourceLocationIngredient> CODEC =
    RecordCodecBuilder.mapCodec(instance ->
      instance
        .group(
          ResourceLocation.CODEC
            .fieldOf("id")
            .forGetter(ResourceLocationIngredient::id)
        )
        .apply(instance, ResourceLocationIngredient::new)
    );

  public static final StreamCodec<
    RegistryFriendlyByteBuf,
    ResourceLocationIngredient
  > STREAM_CODEC = StreamCodec.of(
    (buffer, value) -> buffer.writeUtf(value.id().toString()),
    buffer ->
      new ResourceLocationIngredient(ResourceLocation.parse(buffer.readUtf()))
  );

  public ResourceLocationIngredient {
    Objects.requireNonNull(id, "id");
  }

  /** 创建一个可供配方使用的原版原料包装。 */
  public static Ingredient of(ResourceLocation id) {
    return new Ingredient(new ResourceLocationIngredient(id));
  }

  @Override
  public boolean test(ItemStack stack) {
    return BuiltInRegistries.ITEM.getOptional(this.id)
      .map(stack::is)
      .orElse(false);
  }

  @Override
  public Stream<ItemStack> getItems() {
    return BuiltInRegistries.ITEM.getOptional(this.id)
      .map(item -> Stream.of(new ItemStack(item)))
      .orElseGet(Stream::empty);
  }

  @Override
  public boolean isSimple() {
    return true;
  }

  @Override
  public IngredientType<?> getType() {
    return ModRecipes.RESOURCE_LOCATION_INGREDIENT.get();
  }
}
