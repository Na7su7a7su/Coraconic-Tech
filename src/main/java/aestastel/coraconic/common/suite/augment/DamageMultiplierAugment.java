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
import java.util.Locale;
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
 * 伤害倍增增强模块（一/二/三型）：
 * <ul>
 *   <li>一型（核龙）：单槽最多 4 个，指数上升至最高 2×（1.19× / 1.41× / 1.68× / 2×）；</li>
 *   <li>二型（腾龙）：单槽最多 4 个，指数上升至最高 4×（1.41× / 2× / 2.83× / 4×）；</li>
 *   <li>三型（烬龙）：单槽最多 4 个，指数上升至最高 8×（1.68× / 2.83× / 4.76× / 8×）。</li>
 * </ul>
 * 可与伤害提升模块共存，且保证“先加后乘”并合并写入原版绿色“攻击伤害”一栏；三型号之间互斥。
 */
public final class DamageMultiplierAugment implements SuiteAugment {

  public static final int MAX_PER_SLOT = 4;
  public static final int ATTRIBUTE_ORDER = 100;
  public static final String CONFLICT_GROUP = "damage_multiplier";
  private static final double PLAYER_BASE_ATTACK_DAMAGE = 1.0D;
  private static final Set<SuiteTargetCategory> CATEGORIES = Set.of(
    SuiteTargetCategory.WEAPON,
    SuiteTargetCategory.TOOL
  );

  public static final DamageMultiplierAugment MK1 = new DamageMultiplierAugment(
    1,
    2.0D,
    SuiteMaterialTier.CORACONIC
  );
  public static final DamageMultiplierAugment MK2 = new DamageMultiplierAugment(
    2,
    4.0D,
    SuiteMaterialTier.AVIRACONIC
  );
  public static final DamageMultiplierAugment MK3 = new DamageMultiplierAugment(
    3,
    8.0D,
    SuiteMaterialTier.EMBERACONIC
  );

  private final int markIndex;
  private final double maxMultiplier;
  private final SuiteMaterialTier minCoreTier;
  private final ResourceLocation id;

  private DamageMultiplierAugment(
    int markIndex,
    double maxMultiplier,
    SuiteMaterialTier minCoreTier
  ) {
    this.markIndex = markIndex;
    this.maxMultiplier = maxMultiplier;
    this.minCoreTier = minCoreTier;
    this.id = ResourceLocation.fromNamespaceAndPath(
      CoraconicTech.MODID,
      "damage_multiplier_module_" + markIndex
    );
  }

  public int markIndex() {
    return this.markIndex;
  }

  public double maxMultiplier() {
    return this.maxMultiplier;
  }

  public int maxMultiplierInt() {
    return (int) Math.round(this.maxMultiplier);
  }

  /**
   * 指数曲线：M(n) = maxMultiplier^(n / 4)，n ∈ [1, 4]。
   */
  public double multiplierForCount(int count) {
    int clamped = Math.max(1, Math.min(count, MAX_PER_SLOT));
    return Math.pow(this.maxMultiplier, clamped / (double) MAX_PER_SLOT);
  }

  public static String formatMultiplier(double multiplier) {
    double rounded = Math.rint(multiplier);
    if (Math.abs(multiplier - rounded) < 1.0e-6D) {
      return Long.toString((long) rounded);
    }
    return String.format(Locale.ROOT, "%.2f", multiplier);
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
  public int attributeModifierOrder() {
    return ATTRIBUTE_ORDER;
  }

  @Override
  public Component formatInstalledEntry(InstalledAugmentEntry entry) {
    int count = Math.max(1, Math.min(entry.count(), MAX_PER_SLOT));
    double mult = multiplierForCount(count);
    return Component.translatable(
      "tooltip.coraconic.suite.augment.damage_multiplier_entry",
      Component.translatable(
        "tooltip.coraconic.suite.augment.damage_boost.mark." + this.markIndex
      ),
      count,
      formatMultiplier(mult)
    );
  }

  @Override
  public void collectAttributeModifiers(
    ItemAttributeModifierEvent event,
    ItemStack stack,
    InstalledAugmentEntry entry
  ) {
    double multiplier = multiplierForCount(entry.count());
    if (multiplier <= 1.0D) {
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
    double displayedBase = PLAYER_BASE_ATTACK_DAMAGE + existingBase;
    double newDisplayed = displayedBase * multiplier;
    double newModifierAmount = newDisplayed - PLAYER_BASE_ATTACK_DAMAGE;
    event.replaceModifier(
      Attributes.ATTACK_DAMAGE,
      new AttributeModifier(
        Item.BASE_ATTACK_DAMAGE_ID,
        newModifierAmount,
        AttributeModifier.Operation.ADD_VALUE
      ),
      targetSlot
    );
  }
}
