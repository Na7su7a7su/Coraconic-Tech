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
import aestastel.coraconic.common.suite.SuiteCompatibility;
import aestastel.coraconic.common.suite.SuiteMaterialTier;
import aestastel.coraconic.common.suite.SuiteTargetCategory;
import java.util.Set;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;

/**
 * 击退抗性增强模块（一/二/三型，仅护腿，单槽上限 8 个）：
 * <ul>
 *   <li>一型（核龙）：指数上升至最高 -60% 击退（6/9/12/17/23/32/44/60%）；</li>
 *   <li>二型（腾龙）：指数上升至最高 -80% 击退（8/11/16/22/31/43/59/80%）；</li>
 *   <li>三型（烬龙）：指数上升至最高 -100% 击退（10/14/20/28/39/54/74/100%）。</li>
 * </ul>
 * 通过 {@link Attributes#KNOCKBACK_RESISTANCE} 属性生效（上限 1.0）。
 */
public final class KnockbackResistanceAugment implements SuiteAugment {

  public static final int MAX_PER_SLOT = 8;
  public static final String CONFLICT_GROUP = "knockback_resistance";
  private static final Set<SuiteTargetCategory> CATEGORIES = Set.of(
    SuiteTargetCategory.LEGGINGS
  );
  private static final ResourceLocation MODIFIER_ID =
    ResourceLocation.fromNamespaceAndPath(
      CoraconicTech.MODID,
      "suite_knockback_resistance"
    );

  public static final KnockbackResistanceAugment MK1 =
    new KnockbackResistanceAugment(
      1,
      new int[] { 6, 9, 12, 17, 23, 32, 44, 60 },
      new double[] { 0.06D, 0.09D, 0.12D, 0.17D, 0.23D, 0.32D, 0.44D, 0.60D },
      SuiteMaterialTier.CORACONIC
    );
  public static final KnockbackResistanceAugment MK2 =
    new KnockbackResistanceAugment(
      2,
      new int[] { 8, 11, 16, 22, 31, 43, 59, 80 },
      new double[] { 0.08D, 0.11D, 0.16D, 0.22D, 0.31D, 0.43D, 0.59D, 0.80D },
      SuiteMaterialTier.AVIRACONIC
    );
  public static final KnockbackResistanceAugment MK3 =
    new KnockbackResistanceAugment(
      3,
      new int[] { 10, 14, 20, 28, 39, 54, 74, 100 },
      new double[] { 0.10D, 0.14D, 0.20D, 0.28D, 0.39D, 0.54D, 0.74D, 1.00D },
      SuiteMaterialTier.EMBERACONIC
    );

  private final int markIndex;
  private final int[] resistancePercents;
  private final double[] resistanceRatios;
  private final SuiteMaterialTier minCoreTier;
  private final ResourceLocation id;

  private KnockbackResistanceAugment(
    int markIndex,
    int[] resistancePercents,
    double[] resistanceRatios,
    SuiteMaterialTier minCoreTier
  ) {
    this.markIndex = markIndex;
    this.resistancePercents = resistancePercents;
    this.resistanceRatios = resistanceRatios;
    this.minCoreTier = minCoreTier;
    this.id = ResourceLocation.fromNamespaceAndPath(
      CoraconicTech.MODID,
      "knockback_resistance_module_" + markIndex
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

  public int maxResistancePercent() {
    return this.resistancePercents[MAX_PER_SLOT - 1];
  }

  public int resistancePercentForCount(int count) {
    return this.resistancePercents[clampCount(count) - 1];
  }

  public double resistanceRatioForCount(int count) {
    return this.resistanceRatios[clampCount(count) - 1];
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
    int pct = this.resistancePercents[count - 1];
    return Component.translatable(
      "tooltip.coraconic.suite.augment.knockback_resistance_entry",
      Component.translatable(
        "tooltip.coraconic.suite.augment.damage_boost.mark." + this.markIndex
      ),
      count,
      pct
    );
  }

  @Override
  public void collectAttributeModifiers(
    ItemAttributeModifierEvent event,
    ItemStack stack,
    InstalledAugmentEntry entry
  ) {
    double ratio = resistanceRatioForCount(entry.count());
    if (ratio <= 0.0D) {
      return;
    }
    EquipmentSlotGroup slotGroup = SuiteCompatibility.resolveArmorSlotGroup(
      stack,
      EquipmentSlotGroup.LEGS
    );
    event.replaceModifier(
      Attributes.KNOCKBACK_RESISTANCE,
      new AttributeModifier(
        MODIFIER_ID,
        ratio,
        AttributeModifier.Operation.ADD_VALUE
      ),
      slotGroup
    );
  }
}
