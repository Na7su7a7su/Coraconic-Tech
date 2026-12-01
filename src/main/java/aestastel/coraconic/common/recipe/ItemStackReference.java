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
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/**
 * 以 ResourceLocation 表示的物品结果。
 *
 * <p>该类型在数据生成阶段不需要目标物品已注册，因此可以生成未安装模组的
 * 兼容配方 JSON；运行时再通过注册表解析为实际 {@link ItemStack}。
 *
 * <p>Item result represented by a ResourceLocation. Data generation does not
 * require the target item to be registered, allowing compatibility recipes to
 * be generated without the target mod installed. The result is resolved from
 * the registry at runtime.
 */
public record ItemStackReference(ResourceLocation id, int count) {

  public static final Codec<ItemStackReference> CODEC =
    RecordCodecBuilder.create(instance ->
      instance
        .group(
          ResourceLocation.CODEC
            .fieldOf("id")
            .forGetter(ItemStackReference::id),
          Codec.intRange(1, 99)
            .fieldOf("count")
            .forGetter(ItemStackReference::count)
        )
        .apply(instance, ItemStackReference::new)
    );

  public static final StreamCodec<
    RegistryFriendlyByteBuf,
    ItemStackReference
  > STREAM_CODEC = StreamCodec.of(
    (buffer, value) -> {
      buffer.writeUtf(value.id().toString());
      buffer.writeVarInt(value.count());
    },
    buffer ->
      new ItemStackReference(
        ResourceLocation.parse(buffer.readUtf()),
        buffer.readVarInt()
      )
  );

  public ItemStackReference {
    Objects.requireNonNull(id, "id");
    if (count < 1 || count > 99) {
      throw new IllegalArgumentException("count must be between 1 and 99");
    }
  }

  /** 从已解析的物品堆栈创建引用。 */
  public static ItemStackReference of(ItemStack stack) {
    if (stack.isEmpty()) {
      throw new IllegalArgumentException("result stack must not be empty");
    }
    return new ItemStackReference(
      BuiltInRegistries.ITEM.getKey(stack.getItem()),
      stack.getCount()
    );
  }

  /** {@return 当前运行环境中解析后的物品堆栈；物品不存在时为空堆栈} */
  public ItemStack resolve() {
    return BuiltInRegistries.ITEM.getOptional(this.id)
      .map(item -> new ItemStack(item, this.count))
      .orElse(ItemStack.EMPTY);
  }
}
