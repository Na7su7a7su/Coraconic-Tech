/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.suite;

import aestastel.coraconic.common.compat.DraconicEvolutionCompat;
import aestastel.coraconic.common.item.ModDataComponents;
import aestastel.coraconic.common.tag.ModItemTags;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Optional;
import java.util.Set;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MaceItem;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.TridentItem;
import net.neoforged.neoforge.common.Tags;

/**
 * 通用装备适配判定与增强系统安装校验器。
 */
public final class SuiteCompatibility {

  private SuiteCompatibility() {}

  public static boolean isCompatible(ItemStack stack) {
    return !getCategories(stack).isEmpty();
  }

  /**
   * 识别任意物品所属的套件装备分类集合（支持多分类命中，如斧同时属于武器与工具）。
   */
  public static Set<SuiteTargetCategory> getCategories(ItemStack stack) {
    if (stack.isEmpty() || stack.getMaxStackSize() != 1) {
      return Set.of();
    }
    if (stack.is(ModItemTags.SUITE_INCOMPATIBLE)) {
      return Set.of();
    }

    EnumSet<SuiteTargetCategory> categories = EnumSet.noneOf(
      SuiteTargetCategory.class
    );
    Item item = stack.getItem();

    if (
      item instanceof SwordItem ||
      item instanceof BowItem ||
      item instanceof CrossbowItem ||
      item instanceof TridentItem ||
      item instanceof MaceItem ||
      stack.is(ItemTags.SWORDS) ||
      stack.is(ItemTags.AXES) ||
      stack.is(Tags.Items.MELEE_WEAPON_TOOLS) ||
      stack.is(Tags.Items.RANGED_WEAPON_TOOLS) ||
      stack.is(ModItemTags.SUITE_WEAPONS)
    ) {
      categories.add(SuiteTargetCategory.WEAPON);
    }

    if (
      item instanceof DiggerItem ||
      item instanceof TieredItem ||
      item instanceof ShearsItem ||
      item instanceof FishingRodItem ||
      stack.is(ItemTags.PICKAXES) ||
      stack.is(ItemTags.AXES) ||
      stack.is(ItemTags.SHOVELS) ||
      stack.is(ItemTags.HOES) ||
      stack.is(Tags.Items.TOOLS) ||
      stack.is(ModItemTags.SUITE_TOOLS)
    ) {
      categories.add(SuiteTargetCategory.TOOL);
    }

    EquipmentSlot armorSlot = null;
    if (item instanceof ArmorItem armorItem) {
      armorSlot = armorItem.getEquipmentSlot();
    } else if (
      item instanceof Equipable equipable &&
      equipable.getEquipmentSlot().getType() == EquipmentSlot.Type.HUMANOID_ARMOR
    ) {
      armorSlot = equipable.getEquipmentSlot();
    } else if (stack.is(ItemTags.HEAD_ARMOR)) {
      armorSlot = EquipmentSlot.HEAD;
    } else if (stack.is(ItemTags.CHEST_ARMOR)) {
      armorSlot = EquipmentSlot.CHEST;
    } else if (stack.is(ItemTags.LEG_ARMOR)) {
      armorSlot = EquipmentSlot.LEGS;
    } else if (stack.is(ItemTags.FOOT_ARMOR)) {
      armorSlot = EquipmentSlot.FEET;
    }

    if (
      armorSlot != null ||
      stack.is(Tags.Items.ARMORS) ||
      stack.is(ModItemTags.SUITE_ARMORS)
    ) {
      categories.add(SuiteTargetCategory.ARMOR);
      if (armorSlot != null) {
        switch (armorSlot) {
          case HEAD -> categories.add(SuiteTargetCategory.HELMET);
          case CHEST -> categories.add(SuiteTargetCategory.CHESTPLATE);
          case LEGS -> categories.add(SuiteTargetCategory.LEGGINGS);
          case FEET -> categories.add(SuiteTargetCategory.BOOTS);
          default -> {}
        }
      }
    }

    DraconicEvolutionCompat.appendSuiteCategories(stack, categories);

    return categories.isEmpty()
      ? Set.of()
      : Collections.unmodifiableSet(categories);
  }

  /**
   * 解析护甲物品实际生效的 {@link EquipmentSlotGroup}（兼容龙之进化一体化胸甲等非常规护甲）。
   */
  public static EquipmentSlotGroup resolveArmorSlotGroup(
    ItemStack stack,
    EquipmentSlotGroup fallback
  ) {
    if (DraconicEvolutionCompat.isAllArmorChestpiece(stack)) {
      return EquipmentSlotGroup.CHEST;
    }
    Item item = stack.getItem();
    if (item instanceof ArmorItem armorItem) {
      return EquipmentSlotGroup.bySlot(armorItem.getEquipmentSlot());
    }
    if (item instanceof Equipable equipable) {
      EquipmentSlot slot = equipable.getEquipmentSlot();
      if (slot.getType() == EquipmentSlot.Type.HUMANOID_ARMOR) {
        return EquipmentSlotGroup.bySlot(slot);
      }
    }
    if (stack.is(ItemTags.HEAD_ARMOR)) {
      return EquipmentSlotGroup.HEAD;
    }
    if (stack.is(ItemTags.CHEST_ARMOR)) {
      return EquipmentSlotGroup.CHEST;
    }
    if (stack.is(ItemTags.LEG_ARMOR)) {
      return EquipmentSlotGroup.LEGS;
    }
    if (stack.is(ItemTags.FOOT_ARMOR)) {
      return EquipmentSlotGroup.FEET;
    }
    return fallback;
  }

  /**
   * 校验将指定增强物品安装到装备的指定槽位是否合法。
   */
  public static SuiteValidationResult validateAugmentInstall(
    ItemStack equipment,
    int slotIndex,
    ItemStack augmentStack,
    boolean installingCore
  ) {
    if (installingCore) {
      return SuiteValidationResult.INSTALLING_LOCKED;
    }
    if (equipment.isEmpty()) {
      return SuiteValidationResult.NO_SUITE_CORE;
    }
    EquipmentSuiteData data = equipment.get(
      ModDataComponents.EQUIPMENT_SUITE.get()
    );
    if (data == null) {
      return SuiteValidationResult.NO_SUITE_CORE;
    }
    if (slotIndex < 0 || slotIndex >= data.maxSlots()) {
      return SuiteValidationResult.SLOT_LOCKED;
    }
    Optional<SuiteAugment> augmentOpt = SuiteAugmentRegistry.getByStack(
      augmentStack
    );
    if (augmentOpt.isEmpty()) {
      return SuiteValidationResult.NOT_AUGMENT_ITEM;
    }
    SuiteAugment augment = augmentOpt.get();

    // 若目标槽位已有增强：仅允许同类增强在未达单槽上限时继续叠加
    Optional<InstalledAugmentEntry> existingInSlot = data.getSlot(slotIndex);
    if (existingInSlot.isPresent()) {
      InstalledAugmentEntry current = existingInSlot.get();
      if (
        current.augmentId().equals(augment.id()) &&
        current.count() < augment.maxStackPerSlot()
      ) {
        return SuiteValidationResult.OK;
      }
      return SuiteValidationResult.SLOT_OCCUPIED;
    }

    // 1. 装备分类匹配
    Set<SuiteTargetCategory> eqCats = getCategories(equipment);
    boolean categoryMatched = false;
    for (SuiteTargetCategory cat : eqCats) {
      if (augment.supportedCategories().contains(cat)) {
        categoryMatched = true;
        break;
      }
    }
    if (!categoryMatched) {
      return SuiteValidationResult.CATEGORY_MISMATCH;
    }

    // 2. 主系统最低等级要求
    if (!data.coreTier().meetsRequirement(augment.minCoreTier())) {
      return SuiteValidationResult.TIER_TOO_LOW;
    }

    // 3. 同类最大安装数限制
    if (data.countById(augment.id()) >= augment.maxStackPerEquipment()) {
      return SuiteValidationResult.DUPLICATE_LIMIT;
    }

    // 4. 互斥组校验
    String conflict = augment.conflictGroup();
    if (conflict != null && !conflict.isEmpty()) {
      for (InstalledAugmentEntry installed : data.installedEntries()) {
        Optional<SuiteAugment> existing = SuiteAugmentRegistry.getById(
          installed.augmentId()
        );
        if (
          existing.isPresent() &&
          conflict.equals(existing.get().conflictGroup())
        ) {
          return SuiteValidationResult.CONFLICT_GROUP;
        }
      }
    }

    return SuiteValidationResult.OK;
  }
}
