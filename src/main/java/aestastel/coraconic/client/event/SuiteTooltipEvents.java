/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.client.event;

import aestastel.coraconic.CoraconicTech;
import aestastel.coraconic.common.item.ModDataComponents;
import aestastel.coraconic.common.suite.EquipmentSuiteData;
import aestastel.coraconic.common.suite.InstalledAugmentEntry;
import aestastel.coraconic.common.suite.SuiteAugment;
import aestastel.coraconic.common.suite.SuiteAugmentRegistry;
import java.util.List;
import java.util.Optional;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/**
 * 为任意附加了 {@code coraconic:equipment_suite} 组件的装备追加升级系统 Tooltip 信息。
 */
@EventBusSubscriber(modid = CoraconicTech.MODID, value = Dist.CLIENT)
public final class SuiteTooltipEvents {

  private SuiteTooltipEvents() {}

  @SubscribeEvent
  public static void onItemTooltip(ItemTooltipEvent event) {
    ItemStack stack = event.getItemStack();
    if (stack.isEmpty()) {
      return;
    }
    EquipmentSuiteData data = stack.get(
      ModDataComponents.EQUIPMENT_SUITE.get()
    );
    if (data == null) {
      return;
    }

    List<Component> tooltip = event.getToolTip();
    int colorRgb = data.coreTier().colorRgb();

    tooltip.add(
      Component.translatable(data.coreTier().tooltipTitleKey())
        .withStyle(style -> style.withColor(colorRgb))
    );

    List<InstalledAugmentEntry> installed = data.installedEntries();
    if (installed.isEmpty()) {
      tooltip.add(
        Component.translatable("tooltip.coraconic.suite.entry_empty")
          .withStyle(style -> style.withColor(colorRgb))
      );
      return;
    }

    for (InstalledAugmentEntry entry : installed) {
      Optional<SuiteAugment> augOpt = SuiteAugmentRegistry.getById(
        entry.augmentId()
      );
      Component name = augOpt.isPresent()
        ? augOpt.get().formatInstalledEntry(entry)
        : Component.literal(entry.augmentId().toString());
      if (entry.enabled()) {
        tooltip.add(
          Component.translatable("tooltip.coraconic.suite.entry", name)
            .withStyle(style -> style.withColor(colorRgb))
        );
      } else {
        tooltip.add(
          Component.translatable("tooltip.coraconic.suite.entry_disabled", name)
            .withStyle(style -> style.withColor(0x888888))
        );
      }
      augOpt.ifPresent(aug ->
        aug.appendAugmentTooltip(stack, tooltip, event.getFlags())
      );
    }
  }
}
