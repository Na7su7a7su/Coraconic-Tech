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
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;

/**
 * 伤害提升增强模块（一/二/三/四型）：
 * <ul>
 *   <li>一型（核龙）：每个 +2 攻击伤害，单槽最多 16 个（上限 +32）；</li>
 *   <li>二型（腾龙）：每个 +3 攻击伤害，单槽最多 16 个（上限 +48）；</li>
 *   <li>三型（烬龙）：每个 +5 攻击伤害，单槽最多 16 个（上限 +80）；</li>
 *   <li>四型（穹龙，烬龙及以上套件均可安装）：每个 +7 攻击伤害，单槽最多 16 个（上限 +112，穹龙套件 4× 增幅后 +448）。</li>
 * </ul>
 * 同件武器/工具仅允许安装 1 个槽位且各型号互斥。
 */
public final class DamageBoostAugment implements SuiteAugment {

  public static final int MAX_PER_SLOT = 16;
  public static final String CONFLICT_GROUP = "damage_boost";
  private static final Set<SuiteTargetCategory> CATEGORIES = Set.of(
    SuiteTargetCategory.WEAPON,
    SuiteTargetCategory.TOOL
  );

  public static final DamageBoostAugment MK1 = new DamageBoostAugment(
    1,
    2,
    SuiteMaterialTier.CORACONIC,
    SuiteMaterialTier.CORACONIC.colorRgb()
  );
  public static final DamageBoostAugment MK2 = new DamageBoostAugment(
    2,
    3,
    SuiteMaterialTier.AVIRACONIC,
    SuiteMaterialTier.AVIRACONIC.colorRgb()
  );
  public static final DamageBoostAugment MK3 = new DamageBoostAugment(
    3,
    5,
    SuiteMaterialTier.EMBERACONIC,
    SuiteMaterialTier.EMBERACONIC.colorRgb()
  );
  public static final DamageBoostAugment MK4 = new DamageBoostAugment(
    4,
    7,
    SuiteMaterialTier.EMBERACONIC,
    SuiteMaterialTier.ASTRACONIC.colorRgb()
  );

  private final int markIndex;
  private final int damagePerModule;
  private final SuiteMaterialTier minCoreTier;
  private final int displayColorRgb;
  private final ResourceLocation id;

  private DamageBoostAugment(
    int markIndex,
    int damagePerModule,
    SuiteMaterialTier minCoreTier,
    int displayColorRgb
  ) {
    this.markIndex = markIndex;
    this.damagePerModule = damagePerModule;
    this.minCoreTier = minCoreTier;
    this.displayColorRgb = displayColorRgb;
    this.id = ResourceLocation.fromNamespaceAndPath(
      CoraconicTech.MODID,
      "damage_boost_module_" + markIndex
    );
  }

  public int markIndex() {
    return this.markIndex;
  }

  public int damagePerModule() {
    return this.damagePerModule;
  }

  public int displayColorRgb() {
    return this.displayColorRgb;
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
    return formatInstalledEntry(entry, SuiteMaterialTier.CORACONIC);
  }

  @Override
  public Component formatInstalledEntry(
    InstalledAugmentEntry entry,
    SuiteMaterialTier coreTier
  ) {
    int count = Math.max(1, Math.min(entry.count(), MAX_PER_SLOT));
    int amp = coreTier == null ? 1 : coreTier.augmentAmplifier();
    int totalBonus = count * this.damagePerModule * amp;
    return Component.translatable(
      "tooltip.coraconic.suite.augment.damage_boost_entry",
      Component.translatable(
        "tooltip.coraconic.suite.augment.damage_boost.mark." + this.markIndex
      ),
      count,
      totalBonus
    );
  }

  @Override
  public void collectAttributeModifiers(
    ItemAttributeModifierEvent event,
    ItemStack stack,
    InstalledAugmentEntry entry
  ) {
    int count = Math.max(1, Math.min(entry.count(), MAX_PER_SLOT));
    int amp = SuiteMaterialTier.augmentAmplifierOf(stack);
    double totalBonus = (double) count * this.damagePerModule * amp;
    if (totalBonus <= 0.0D) {
      return;
    }
    double existingBase = 0.0D;
    EquipmentSlotGroup targetSlot = EquipmentSlotGroup.MAINHAND;
    for (var modEntry : event.getModifiers()) {
      if (
        modEntry.attribute().equals(Attributes.ATTACK_DAMAGE) &&
        modEntry.slot().test(EquipmentSlot.MAINHAND) &&
        modEntry.modifier().is(Item.BASE_ATTACK_DAMAGE_ID) &&
        modEntry.modifier().operation() == AttributeModifier.Operation.ADD_VALUE
      ) {
        existingBase = modEntry.modifier().amount();
        targetSlot = modEntry.slot();
        break;
      }
    }
    event.replaceModifier(
      Attributes.ATTACK_DAMAGE,
      new AttributeModifier(
        Item.BASE_ATTACK_DAMAGE_ID,
        existingBase + totalBonus,
        AttributeModifier.Operation.ADD_VALUE
      ),
      targetSlot
    );
  }
}
