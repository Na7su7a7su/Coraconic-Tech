/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.compat;

import aestastel.coraconic.common.suite.SuiteTargetCategory;
import java.util.EnumSet;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;

/**
 * 龙之进化（Draconic Evolution）模组适配：
 * 当检测到 {@code draconicevolution} 已加载时，将双足飞龙胸甲（{@code wyvern_chestpiece}）、
 * 神龙胸甲（{@code draconic_chestpiece}）与混沌胸甲（{@code chaotic_chestpiece}）
 * 标记为支持全部四种护甲部位（头盔 / 胸甲 / 护腿 / 靴子）及通用护甲的增强模块。
 */
public final class DraconicEvolutionCompat {

  public static final String MOD_ID = "draconicevolution";

  public static final ResourceLocation WYVERN_CHESTPIECE_ID =
    ResourceLocation.fromNamespaceAndPath(MOD_ID, "wyvern_chestpiece");
  public static final ResourceLocation DRACONIC_CHESTPIECE_ID =
    ResourceLocation.fromNamespaceAndPath(MOD_ID, "draconic_chestpiece");
  public static final ResourceLocation CHAOTIC_CHESTPIECE_ID =
    ResourceLocation.fromNamespaceAndPath(MOD_ID, "chaotic_chestpiece");

  private static final Set<ResourceLocation> ALL_ARMOR_CHESTPIECES = Set.of(
    WYVERN_CHESTPIECE_ID,
    DRACONIC_CHESTPIECE_ID,
    CHAOTIC_CHESTPIECE_ID
  );

  private DraconicEvolutionCompat() {}

  /**
   * 检测龙之进化模组（{@code draconicevolution}）是否已加载。
   */
  public static boolean isLoaded() {
    ModList modList = ModList.get();
    return modList != null && modList.isLoaded(MOD_ID);
  }

  /**
   * 判断物品注册 ID 是否为龙之进化三阶一体化胸甲之一。
   */
  public static boolean isAllArmorChestpieceId(ResourceLocation itemId) {
    return itemId != null && ALL_ARMOR_CHESTPIECES.contains(itemId);
  }

  /**
   * 当龙之进化已加载时，判断物品堆是否为 {@code wyvern_chestpiece} /
   * {@code draconic_chestpiece} / {@code chaotic_chestpiece}。
   */
  public static boolean isAllArmorChestpiece(ItemStack stack) {
    if (stack.isEmpty() || !isLoaded()) {
      return false;
    }
    return isAllArmorChestpieceId(
      BuiltInRegistries.ITEM.getKey(stack.getItem())
    );
  }

  /**
   * 将龙之进化三阶一体化胸甲标记为支持通用护甲及全部四种护甲部位的专用模块。
   */
  public static void appendSuiteCategories(
    ItemStack stack,
    EnumSet<SuiteTargetCategory> categories
  ) {
    if (!isAllArmorChestpiece(stack)) {
      return;
    }
    appendAllArmorCategories(categories);
  }

  /**
   * 根据物品注册 ID 追加全护甲分类（用于无龙之进化运行时环境的单元测试校验）。
   */
  public static void appendSuiteCategoriesForId(
    ResourceLocation itemId,
    EnumSet<SuiteTargetCategory> categories
  ) {
    if (isAllArmorChestpieceId(itemId)) {
      appendAllArmorCategories(categories);
    }
  }

  private static void appendAllArmorCategories(
    EnumSet<SuiteTargetCategory> categories
  ) {
    categories.add(SuiteTargetCategory.ARMOR);
    categories.add(SuiteTargetCategory.HELMET);
    categories.add(SuiteTargetCategory.CHESTPLATE);
    categories.add(SuiteTargetCategory.LEGGINGS);
    categories.add(SuiteTargetCategory.BOOTS);
  }
}
