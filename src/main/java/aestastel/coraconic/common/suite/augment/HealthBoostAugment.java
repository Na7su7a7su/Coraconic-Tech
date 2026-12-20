/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.suite.augment;

import aestastel.coraconic.CoraconicTech;
import aestastel.coraconic.common.suite.InstalledAugmentEntry;
import aestastel.coraconic.common.suite.SuiteAugment;
import aestastel.coraconic.common.suite.SuiteMaterialTier;
import aestastel.coraconic.common.suite.SuiteTargetCategory;
import java.util.Set;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;

/**
 * 生命提升增强模块（一/二/三型，护甲专属，单槽上限 10 个）：
 * <ul>
 *   <li>一型（核龙）：每个 +0.5 最大生命值（上限 +5）；</li>
 *   <li>二型（腾龙）：每个 +1 最大生命值（上限 +10）；</li>
 *   <li>三型（烬龙）：每个 +2 最大生命值（上限 +20）。</li>
 * </ul>
 * 直接通过 {@link Attributes#MAX_HEALTH} 属性增加生命上限，不添加状态效果；
 * 修饰符 ID 按护甲部位区分，全身四件护甲可自然叠加。
 */
public final class HealthBoostAugment implements SuiteAugment {

  public static final int MAX_PER_SLOT = 10;
  public static final String CONFLICT_GROUP = "health_boost";
  private static final Set<SuiteTargetCategory> CATEGORIES = Set.of(
    SuiteTargetCategory.ARMOR
  );

  public static final HealthBoostAugment MK1 = new HealthBoostAugment(
    1,
    1, // 0.5 HP
    "0.5",
    SuiteMaterialTier.CORACONIC
  );
  public static final HealthBoostAugment MK2 = new HealthBoostAugment(
    2,
    2, // 1.0 HP
    "1",
    SuiteMaterialTier.AVIRACONIC
  );
  public static final HealthBoostAugment MK3 = new HealthBoostAugment(
    3,
    4, // 2.0 HP
    "2",
    SuiteMaterialTier.EMBERACONIC
  );

  private final int markIndex;
  private final int halfHealthPerModule;
  private final String perModuleLabel;
  private final SuiteMaterialTier minCoreTier;
  private final ResourceLocation id;

  private HealthBoostAugment(
    int markIndex,
    int halfHealthPerModule,
    String perModuleLabel,
    SuiteMaterialTier minCoreTier
  ) {
    this.markIndex = markIndex;
    this.halfHealthPerModule = halfHealthPerModule;
    this.perModuleLabel = perModuleLabel;
    this.minCoreTier = minCoreTier;
    this.id = ResourceLocation.fromNamespaceAndPath(
      CoraconicTech.MODID,
      "health_boost_module_" + markIndex
    );
  }

  private static int clampCount(int count) {
    if (count < 1) {
      return 1;
    }
    if (count > MAX_PER_SLOT) {
      return MAX_PER_SLOT;
    }
    return count;
  }

  public int markIndex() {
    return this.markIndex;
  }

  public String perModuleLabel() {
    return this.perModuleLabel;
  }

  public double healthBonusForCount(int count) {
    return (clampCount(count) * this.halfHealthPerModule) * 0.5D;
  }

  public String formatBonusForCount(int count) {
    int halfPoints = clampCount(count) * this.halfHealthPerModule;
    if ((halfPoints & 1) == 0) {
      return Integer.toString(halfPoints >> 1);
    }
    return (halfPoints >> 1) + ".5";
  }

  private static EquipmentSlotGroup resolveArmorSlotGroup(ItemStack stack) {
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
    return EquipmentSlotGroup.ARMOR;
  }

  @Override
  public ResourceLocation id() {
    return this.id;
  }

  @Override
  public Set<SuiteTargetCategory> supportedCategories() {
    return CATEGORIES;
  }

  @Override
  public SuiteMaterialTier minCoreTier() {
    return this.minCoreTier;
  }

  @Override
  public int maxStackPerSlot() {
    return MAX_PER_SLOT;
  }

  @Override
  public int maxStackPerEquipment() {
    return 1;
  }

  @Override
  public String conflictGroup() {
    return CONFLICT_GROUP;
  }

  @Override
  public Component formatInstalledEntry(InstalledAugmentEntry entry) {
    int count = clampCount(entry.count());
    return Component.translatable(
      "tooltip.coraconic.suite.augment.health_boost_entry",
      Component.translatable(
        "tooltip.coraconic.suite.augment.damage_boost.mark." + this.markIndex
      ),
      count,
      formatBonusForCount(count)
    );
  }

  @Override
  public void collectAttributeModifiers(
    ItemAttributeModifierEvent event,
    ItemStack stack,
    InstalledAugmentEntry entry
  ) {
    double bonus = healthBonusForCount(entry.count());
    if (bonus <= 0.0D) {
      return;
    }
    EquipmentSlotGroup slotGroup = resolveArmorSlotGroup(stack);
    ResourceLocation modifierId = ResourceLocation.fromNamespaceAndPath(
      CoraconicTech.MODID,
      "suite_health_boost_" + slotGroup.getSerializedName()
    );
    event.replaceModifier(
      Attributes.MAX_HEALTH,
      new AttributeModifier(
        modifierId,
        bonus,
        AttributeModifier.Operation.ADD_VALUE
      ),
      slotGroup
    );
  }
}
