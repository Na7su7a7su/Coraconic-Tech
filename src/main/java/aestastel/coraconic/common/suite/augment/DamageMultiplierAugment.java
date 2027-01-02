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
 * 伤害倍增增强模块（一/二/三/四型）：
 * <ul>
 *   <li>一型（核龙）：单槽最多 4 个，指数上升至最高 2×（1.19× / 1.41× / 1.68× / 2×）；</li>
 *   <li>二型（腾龙）：单槽最多 4 个，指数上升至最高 4×（1.41× / 2× / 2.83× / 4×）；</li>
 *   <li>三型（烬龙）：单槽最多 4 个，指数上升至最高 8×（1.68× / 2.83× / 4.76× / 8×）；</li>
 *   <li>四型（穹龙，烬龙及以上套件均可安装）：单槽最多 4 个，指数上升至最高 12×（1.86× / 3.46× / 6.45× / 12×，穹龙套件 4× 增幅后最高 48×）。</li>
 * </ul>
 * 可与伤害提升模块共存，且保证“先加后乘”并合并写入原版绿色“攻击伤害”一栏；各型号之间互斥。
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
    2,
    new double[] { 1.19D, 1.41D, 1.68D, 2.0D },
    new String[] { "1.19", "1.41", "1.68", "2" },
    SuiteMaterialTier.CORACONIC,
    SuiteMaterialTier.CORACONIC.colorRgb()
  );
  public static final DamageMultiplierAugment MK2 = new DamageMultiplierAugment(
    2,
    4,
    new double[] { 1.41D, 2.0D, 2.83D, 4.0D },
    new String[] { "1.41", "2", "2.83", "4" },
    SuiteMaterialTier.AVIRACONIC,
    SuiteMaterialTier.AVIRACONIC.colorRgb()
  );
  public static final DamageMultiplierAugment MK3 = new DamageMultiplierAugment(
    3,
    8,
    new double[] { 1.68D, 2.83D, 4.76D, 8.0D },
    new String[] { "1.68", "2.83", "4.76", "8" },
    SuiteMaterialTier.EMBERACONIC,
    SuiteMaterialTier.EMBERACONIC.colorRgb()
  );
  public static final DamageMultiplierAugment MK4 = new DamageMultiplierAugment(
    4,
    12,
    new double[] { 1.86D, 3.46D, 6.45D, 12.0D },
    new String[] { "1.86", "3.46", "6.45", "12" },
    SuiteMaterialTier.EMBERACONIC,
    SuiteMaterialTier.ASTRACONIC.colorRgb()
  );

  private final int markIndex;
  private final int maxMultiplierInt;
  private final double[] multipliers;
  private final String[] multiplierLabels;
  private final SuiteMaterialTier minCoreTier;
  private final int displayColorRgb;
  private final ResourceLocation id;

  private DamageMultiplierAugment(
    int markIndex,
    int maxMultiplierInt,
    double[] multipliers,
    String[] multiplierLabels,
    SuiteMaterialTier minCoreTier,
    int displayColorRgb
  ) {
    this.markIndex = markIndex;
    this.maxMultiplierInt = maxMultiplierInt;
    this.multipliers = multipliers;
    this.multiplierLabels = multiplierLabels;
    this.minCoreTier = minCoreTier;
    this.displayColorRgb = displayColorRgb;
    this.id = ResourceLocation.fromNamespaceAndPath(
      CoraconicTech.MODID,
      "damage_multiplier_module_" + markIndex
    );
  }

  public int displayColorRgb() {
    return this.displayColorRgb;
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

  public double maxMultiplier() {
    return this.multipliers[MAX_PER_SLOT - 1];
  }

  public int maxMultiplierInt() {
    return this.maxMultiplierInt;
  }

  /**
   * 预计算指数倍率查表（n ∈ [1, 4]）。
   */
  public double multiplierForCount(int count) {
    return this.multipliers[clampCount(count) - 1];
  }

  public String multiplierLabelForCount(int count) {
    return this.multiplierLabels[clampCount(count) - 1];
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

  private static String formatScaledMultiplier(double value) {
    if (Math.abs(value - Math.rint(value)) < 1.0e-6D) {
      return Long.toString(Math.round(value));
    }
    String s = String.format(java.util.Locale.ROOT, "%.2f", value);
    while (s.endsWith("0")) {
      s = s.substring(0, s.length() - 1);
    }
    if (s.endsWith(".")) {
      s = s.substring(0, s.length() - 1);
    }
    return s;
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
    int count = clampCount(entry.count());
    int amp = coreTier == null ? 1 : coreTier.augmentAmplifier();
    String label = amp <= 1
      ? this.multiplierLabels[count - 1]
      : formatScaledMultiplier(multiplierForCount(count) * amp);
    return Component.translatable(
      "tooltip.coraconic.suite.augment.damage_multiplier_entry",
      Component.translatable(
        "tooltip.coraconic.suite.augment.damage_boost.mark." + this.markIndex
      ),
      count,
      label
    );
  }

  @Override
  public void collectAttributeModifiers(
    ItemAttributeModifierEvent event,
    ItemStack stack,
    InstalledAugmentEntry entry
  ) {
    int amp = SuiteMaterialTier.augmentAmplifierOf(stack);
    double multiplier = multiplierForCount(entry.count()) * amp;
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
