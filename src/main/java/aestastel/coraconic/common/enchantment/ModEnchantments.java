/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.enchantment;

import aestastel.coraconic.CoraconicTech;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.Enchantment;

/**
 * 模组自定义附魔数据注册引导。
 */
public final class ModEnchantments {

  /** 衰朽（Decayed）附魔诅咒，共 3 级。 */
  public static final ResourceKey<Enchantment> DECAYED = ResourceKey.create(
    Registries.ENCHANTMENT,
    ResourceLocation.fromNamespaceAndPath(CoraconicTech.MODID, "decayed")
  );

  /** 与衰朽互斥的附魔标签（包含耐久与经验修补）。 */
  public static final TagKey<Enchantment> DECAYED_EXCLUSIVE = TagKey.create(
    Registries.ENCHANTMENT,
    ResourceLocation.fromNamespaceAndPath(
      CoraconicTech.MODID,
      "exclusive_set/decayed"
    )
  );

  private ModEnchantments() {}

  public static void bootstrap(BootstrapContext<Enchantment> context) {
    HolderGetter<Enchantment> enchantments = context.lookup(
      Registries.ENCHANTMENT
    );
    HolderGetter<Item> items = context.lookup(Registries.ITEM);

    // 加入 #minecraft:curse 标签，由原版统一渲染红色诅咒样式并阻止砂轮洗去
    Enchantment decayed = new Enchantment(
      Component.translatable("enchantment.coraconic.decayed"),
      Enchantment.definition(
        items.getOrThrow(ItemTags.DURABILITY_ENCHANTABLE),
        4,
        3,
        Enchantment.dynamicCost(15, 10),
        Enchantment.dynamicCost(65, 10),
        4,
        EquipmentSlotGroup.ANY
      ),
      enchantments.getOrThrow(DECAYED_EXCLUSIVE),
      net.minecraft.core.component.DataComponentMap.EMPTY
    );
    context.register(DECAYED, decayed);
  }
}
