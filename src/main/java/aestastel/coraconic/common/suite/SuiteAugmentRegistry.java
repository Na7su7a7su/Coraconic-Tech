/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.suite;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * 增强系统与对应物品的双向注册查询中心。
 */
public final class SuiteAugmentRegistry {

  private static final Map<ResourceLocation, SuiteAugment> BY_ID =
    new ConcurrentHashMap<>();
  private static final Map<Item, SuiteAugment> BY_ITEM =
    new ConcurrentHashMap<>();
  private static final Map<ResourceLocation, Item> ITEM_BY_ID =
    new ConcurrentHashMap<>();

  private SuiteAugmentRegistry() {}

  public static void register(SuiteAugment augment, Item item) {
    ResourceLocation id = augment.id();
    BY_ID.put(id, augment);
    BY_ITEM.put(item, augment);
    ITEM_BY_ID.put(id, item);
  }

  public static void unregister(ResourceLocation id) {
    BY_ID.remove(id);
    Item item = ITEM_BY_ID.remove(id);
    if (item != null) {
      BY_ITEM.remove(item);
    }
  }

  public static Optional<SuiteAugment> getById(@Nullable ResourceLocation id) {
    return id == null ? Optional.empty() : Optional.ofNullable(BY_ID.get(id));
  }

  public static Optional<SuiteAugment> getByItem(@Nullable Item item) {
    return item == null ? Optional.empty() : Optional.ofNullable(BY_ITEM.get(item));
  }

  public static Optional<SuiteAugment> getByStack(ItemStack stack) {
    return stack.isEmpty() ? Optional.empty() : getByItem(stack.getItem());
  }

  public static Optional<Item> getItemById(@Nullable ResourceLocation id) {
    return id == null ? Optional.empty() : Optional.ofNullable(ITEM_BY_ID.get(id));
  }

  public static ItemStack createItemStack(@Nullable ResourceLocation id) {
    return createItemStack(id, 1);
  }

  public static ItemStack createItemStack(
    @Nullable ResourceLocation id,
    int count
  ) {
    if (count <= 0) {
      return ItemStack.EMPTY;
    }
    return getItemById(id)
      .map(item -> new ItemStack(item, count))
      .orElse(ItemStack.EMPTY);
  }

  public static Collection<SuiteAugment> allAugments() {
    return Collections.unmodifiableCollection(BY_ID.values());
  }
}
