/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.creativetab;

import aestastel.coraconic.CoraconicTech;
import aestastel.coraconic.common.enchantment.ModEnchantments;
import aestastel.coraconic.common.item.ModItems;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 创造模式物品栏统一注册器。
 *
 * <p>负责持有创造栏延迟注册器，并挂载各个独立的创造栏类。具体图标与
 * 展示条目分别由 {@link CoraconicTechCreativeTab}、
 * {@link CoraconicTechMachineCreativeTab}、
 * {@link CoraconicTechStorageUnitCreativeTab} 和
 * {@link CoraconicTechToolCreativeTab} 定义。
 *
 * <p>Unified creative tab registry. It owns the deferred register and attaches
 * the tab classes; each tab class defines its own icon and display items.
 */
public final class ModCreativeModeTabs {

  public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
    DeferredRegister.create(Registries.CREATIVE_MODE_TAB, CoraconicTech.MODID);

  public static final Supplier<CreativeModeTab> CORACONIC_TECH =
    CoraconicTechCreativeTab.register(CREATIVE_MODE_TABS);

  public static final Supplier<CreativeModeTab> CORACONIC_TECH_MACHINE =
    CoraconicTechMachineCreativeTab.register(CREATIVE_MODE_TABS);

  public static final Supplier<CreativeModeTab> CORACONIC_TECH_STORAGE_UNIT =
    CoraconicTechStorageUnitCreativeTab.register(CREATIVE_MODE_TABS);

  public static final Supplier<CreativeModeTab> CORACONIC_TECH_TOOL =
    CoraconicTechToolCreativeTab.register(CREATIVE_MODE_TABS);

  public static final Supplier<CreativeModeTab> CORACONIC_TECH_SUITE =
    CoraconicTechSuiteCreativeTab.register(CREATIVE_MODE_TABS);

  private ModCreativeModeTabs() {}

  /**
   * 将创造栏延迟注册器挂到模组事件总线。
   *
   * <p>Attaches the deferred creative tab register to the mod event bus.
   */
  public static void register(IEventBus eventBus) {
    CREATIVE_MODE_TABS.register(eventBus);
    eventBus.addListener(ModCreativeModeTabs::onBuildCreativeModeTabContents);
  }

  /**
   * 将衰朽（Decayed）附魔书加入原版「工具与实用物品」及「战斗用品」创造栏，
   * 并将复活薄荷（Revival Mint）加入原版「食物与饮品」创造栏。
   */
  private static void onBuildCreativeModeTabContents(
    BuildCreativeModeTabContentsEvent event
  ) {
    if (event.getTabKey() == CreativeModeTabs.FOOD_AND_DRINKS) {
      ItemStack mint = new ItemStack(ModItems.REVIVAL_MINT.get());
      if (!event.getParentEntries().contains(mint)) {
        event.accept(mint);
      }
      return;
    }
    if (
      event.getTabKey() != CreativeModeTabs.TOOLS_AND_UTILITIES &&
      event.getTabKey() != CreativeModeTabs.COMBAT
    ) {
      return;
    }
    event
      .getParameters()
      .holders()
      .lookup(Registries.ENCHANTMENT)
      .flatMap(reg -> reg.get(ModEnchantments.DECAYED))
      .ifPresent(decayed -> {
        ItemStack book = EnchantedBookItem.createForEnchantment(
          new EnchantmentInstance(decayed, decayed.value().getMaxLevel())
        );
        if (!event.getParentEntries().contains(book)) {
          event.accept(book);
        }
      });
  }
}
