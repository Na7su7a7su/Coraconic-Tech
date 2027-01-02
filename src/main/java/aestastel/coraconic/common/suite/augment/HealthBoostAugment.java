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
 * 生命提升增强模块（一/二/三/四型，护甲专属，单槽上限 10 个）：
 * <ul>
 *   <li>一型（核龙）：每个 +0.5 最大生命值（上限 +5）；</li>
 *   <li>二型（腾龙）：每个 +1 最大生命值（上限 +10）；</li>
 *   <li>三型（烬龙）：每个 +2 最大生命值（上限 +20）；</li>
 *   <li>四型（穹龙，烬龙及以上套件均可安装）：每个 +4 最大生命值（上限 +40，穹龙套件 4× 增幅后单件 +160）。</li>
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
    SuiteMaterialTier.CORACONIC,
    SuiteMaterialTier.CORACONIC.colorRgb()
  );
  public static final HealthBoostAugment MK2 = new HealthBoostAugment(
    2,
    2, // 1.0 HP
    "1",
    SuiteMaterialTier.AVIRACONIC,
    SuiteMaterialTier.AVIRACONIC.colorRgb()
  );
  public static final HealthBoostAugment MK3 = new HealthBoostAugment(
    3,
    4, // 2.0 HP
    "2",
    SuiteMaterialTier.EMBERACONIC,
    SuiteMaterialTier.EMBERACONIC.colorRgb()
  );
  public static final HealthBoostAugment MK4 = new HealthBoostAugment(
    4,
    8, // 4.0 HP
    "4",
    SuiteMaterialTier.EMBERACONIC,
    SuiteMaterialTier.ASTRACONIC.colorRgb()
  );

  private final int markIndex;
  private final int halfHealthPerModule;
  private final String perModuleLabel;
  private final SuiteMaterialTier minCoreTier;
  private final int displayColorRgb;
  private final ResourceLocation id;

  private HealthBoostAugment(
    int markIndex,
    int halfHealthPerModule,
    String perModuleLabel,
    SuiteMaterialTier minCoreTier,
    int displayColorRgb
  ) {
    this.markIndex = markIndex;
    this.halfHealthPerModule = halfHealthPerModule;
    this.perModuleLabel = perModuleLabel;
    this.minCoreTier = minCoreTier;
    this.displayColorRgb = displayColorRgb;
    this.id = ResourceLocation.fromNamespaceAndPath(
      CoraconicTech.MODID,
      "health_boost_module_" + markIndex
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
    return SuiteCompatibility.resolveArmorSlotGroup(
      stack,
      EquipmentSlotGroup.ARMOR
    );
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

  private static String formatScaledBonus(double value) {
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
      ? formatBonusForCount(count)
      : formatScaledBonus(healthBonusForCount(count) * amp);
    return Component.translatable(
      "tooltip.coraconic.suite.augment.health_boost_entry",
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
    double bonus = healthBonusForCount(entry.count()) * amp;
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
