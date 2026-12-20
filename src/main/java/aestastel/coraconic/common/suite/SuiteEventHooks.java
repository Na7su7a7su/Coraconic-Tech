/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.suite;

import aestastel.coraconic.CoraconicTech;
import aestastel.coraconic.common.item.ModDataComponents;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * 套件增强系统集中事件分发器（当前各具体增强钩子为空实现占位，未知增强 ID 自动安全跳过）。
 */
@EventBusSubscriber(modid = CoraconicTech.MODID)
public final class SuiteEventHooks {

  private SuiteEventHooks() {}

  @SubscribeEvent
  public static void onPlayerTick(PlayerTickEvent.Post event) {
    if (!(event.getEntity() instanceof ServerPlayer player)) {
      return;
    }
    for (EquipmentSlot slot : EquipmentSlot.values()) {
      ItemStack stack = player.getItemBySlot(slot);
      if (stack.isEmpty()) {
        continue;
      }
      EquipmentSuiteData data = stack.get(
        ModDataComponents.EQUIPMENT_SUITE.get()
      );
      if (data == null || !data.hasAnyAugment()) {
        continue;
      }
      for (InstalledAugmentEntry entry : data.installedEntries()) {
        if (!entry.enabled()) {
          continue;
        }
        SuiteAugmentRegistry
          .getById(entry.augmentId())
          .ifPresent(aug -> aug.onEquipTick(player, stack, slot, entry));
      }
    }
  }

  @SubscribeEvent
  public static void onLivingIncomingDamage(LivingIncomingDamageEvent event) {
    if (!(event.getSource().getEntity() instanceof LivingEntity attacker)) {
      return;
    }
    ItemStack weapon = attacker.getMainHandItem();
    if (weapon.isEmpty()) {
      return;
    }
    EquipmentSuiteData data = weapon.get(
      ModDataComponents.EQUIPMENT_SUITE.get()
    );
    if (data == null || !data.hasAnyAugment()) {
      return;
    }
    for (InstalledAugmentEntry entry : data.installedEntries()) {
      if (!entry.enabled()) {
        continue;
      }
      SuiteAugmentRegistry
        .getById(entry.augmentId())
        .ifPresent(aug -> aug.onAttackEntity(event, weapon, entry));
    }
  }

  @SubscribeEvent
  public static void onBlockBreak(BlockEvent.BreakEvent event) {
    if (event.getPlayer() == null) {
      return;
    }
    ItemStack tool = event.getPlayer().getMainHandItem();
    if (tool.isEmpty()) {
      return;
    }
    EquipmentSuiteData data = tool.get(ModDataComponents.EQUIPMENT_SUITE.get());
    if (data == null || !data.hasAnyAugment()) {
      return;
    }
    for (InstalledAugmentEntry entry : data.installedEntries()) {
      if (!entry.enabled()) {
        continue;
      }
      SuiteAugmentRegistry
        .getById(entry.augmentId())
        .ifPresent(aug -> aug.onBreakBlock(event, tool, entry));
    }
  }

  @SubscribeEvent(priority = EventPriority.LOWEST)
  public static void onItemAttributeModifiers(
    ItemAttributeModifierEvent event
  ) {
    ItemStack stack = event.getItemStack();
    if (stack.isEmpty()) {
      return;
    }
    EquipmentSuiteData data = stack.get(
      ModDataComponents.EQUIPMENT_SUITE.get()
    );
    if (data == null || !data.hasAnyAugment()) {
      return;
    }
    List<InstalledAugmentEntry> entries = data.installedEntries();
    if (entries.size() == 1) {
      InstalledAugmentEntry entry = entries.get(0);
      if (entry.enabled()) {
        SuiteAugmentRegistry
          .getById(entry.augmentId())
          .ifPresent(aug -> aug.collectAttributeModifiers(event, stack, entry));
      }
      return;
    }
    record OrderedAugment(SuiteAugment augment, InstalledAugmentEntry entry) {}
    List<OrderedAugment> ordered = new ArrayList<>(entries.size());
    for (InstalledAugmentEntry entry : entries) {
      if (!entry.enabled()) {
        continue;
      }
      SuiteAugmentRegistry
        .getById(entry.augmentId())
        .ifPresent(aug -> ordered.add(new OrderedAugment(aug, entry)));
    }
    ordered.sort(
      Comparator.comparingInt(o -> o.augment().attributeModifierOrder())
    );
    for (OrderedAugment item : ordered) {
      item.augment().collectAttributeModifiers(event, stack, item.entry());
    }
  }
}
