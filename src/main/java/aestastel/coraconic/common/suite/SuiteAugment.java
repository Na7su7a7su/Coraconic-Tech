/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.suite;

import java.util.List;
import java.util.Set;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
import net.neoforged.neoforge.event.enchanting.GetEnchantmentLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import org.jetbrains.annotations.Nullable;

/**
 * 增强系统可扩展接口契约：定义元数据、适配规则及默认空实现事件钩子。
 */
public interface SuiteAugment {

  ResourceLocation id();

  Set<SuiteTargetCategory> supportedCategories();

  SuiteMaterialTier minCoreTier();

  default int maxStackPerSlot() {
    return 1;
  }

  default int maxStackPerEquipment() {
    return 1;
  }

  default @Nullable String conflictGroup() {
    return null;
  }

  default Component displayName() {
    return Component.translatable(
      "augment." + id().getNamespace() + "." + id().getPath()
    );
  }

  default Component formatInstalledEntry(InstalledAugmentEntry entry) {
    return displayName();
  }

  default Component formatInstalledEntry(
    InstalledAugmentEntry entry,
    SuiteMaterialTier coreTier
  ) {
    return formatInstalledEntry(entry);
  }

  default void onEquipTick(
    ServerPlayer player,
    ItemStack stack,
    EquipmentSlot slot,
    InstalledAugmentEntry entry
  ) {}

  default void onAttackEntity(
    LivingIncomingDamageEvent event,
    ItemStack weapon,
    InstalledAugmentEntry entry
  ) {}

  default void onBreakBlock(
    BlockEvent.BreakEvent event,
    ItemStack tool,
    InstalledAugmentEntry entry
  ) {}

  default void onBreakSpeed(
    PlayerEvent.BreakSpeed event,
    ItemStack tool,
    InstalledAugmentEntry entry
  ) {}

  default void onGetEnchantmentLevel(
    GetEnchantmentLevelEvent event,
    ItemStack stack,
    InstalledAugmentEntry entry
  ) {}

  /**
   * 护甲受击反伤比例（0.0 表示无反伤；全身多件护甲会汇总后单次结算，避免被无敌帧吞掉）。
   */
  default float damageReflectionRatio(
    ItemStack armorStack,
    InstalledAugmentEntry entry
  ) {
    return 0.0F;
  }

  default void onArmorDamaged(
    LivingDamageEvent.Post event,
    LivingEntity victim,
    ItemStack armorStack,
    EquipmentSlot slot,
    InstalledAugmentEntry entry
  ) {}

  /**
   * 属性修饰符计算顺序（数值越小越先执行：如 0 = 固定加法，100 = 倍率乘法）。
   */
  default int attributeModifierOrder() {
    return 0;
  }

  default void collectAttributeModifiers(
    ItemAttributeModifierEvent event,
    ItemStack stack,
    InstalledAugmentEntry entry
  ) {}

  default void appendAugmentTooltip(
    ItemStack stack,
    List<Component> tooltip,
    TooltipFlag flag
  ) {}
}
