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
import net.minecraft.world.item.ItemStack;

/**
 * 伤害反射增强模块（一/二/三型，护甲专属）：
 * <ul>
 *   <li>一型（核龙）：单槽最多 8 个，指数上升至最高 40%（4/6/8/11/15/21/29/40%）；</li>
 *   <li>二型（腾龙）：单槽最多 8 个，指数上升至最高 60%（6/9/12/17/23/32/44/60%）；</li>
 *   <li>三型（烬龙）：单槽最多 8 个，指数上升至最高 100%（10/14/20/28/39/54/74/100%）。</li>
 * </ul>
 * 仅对攻击者施加反伤（原伤害仍作用于穿戴者），全身多件护甲的反伤比例叠加后单次结算。
 */
public final class DamageReflectionAugment implements SuiteAugment {

  public static final int MAX_PER_SLOT = 8;
  public static final String CONFLICT_GROUP = "damage_reflection";
  private static final Set<SuiteTargetCategory> CATEGORIES = Set.of(
    SuiteTargetCategory.ARMOR
  );

  public static final DamageReflectionAugment MK1 = new DamageReflectionAugment(
    1,
    new int[] { 4, 6, 8, 11, 15, 21, 29, 40 },
    new float[] { 0.04F, 0.06F, 0.08F, 0.11F, 0.15F, 0.21F, 0.29F, 0.40F },
    SuiteMaterialTier.CORACONIC
  );
  public static final DamageReflectionAugment MK2 = new DamageReflectionAugment(
    2,
    new int[] { 6, 9, 12, 17, 23, 32, 44, 60 },
    new float[] { 0.06F, 0.09F, 0.12F, 0.17F, 0.23F, 0.32F, 0.44F, 0.60F },
    SuiteMaterialTier.AVIRACONIC
  );
  public static final DamageReflectionAugment MK3 = new DamageReflectionAugment(
    3,
    new int[] { 10, 14, 20, 28, 39, 54, 74, 100 },
    new float[] { 0.10F, 0.14F, 0.20F, 0.28F, 0.39F, 0.54F, 0.74F, 1.00F },
    SuiteMaterialTier.EMBERACONIC
  );

  private final int markIndex;
  private final int[] reflectPercents;
  private final float[] reflectRatios;
  private final SuiteMaterialTier minCoreTier;
  private final ResourceLocation id;

  private DamageReflectionAugment(
    int markIndex,
    int[] reflectPercents,
    float[] reflectRatios,
    SuiteMaterialTier minCoreTier
  ) {
    this.markIndex = markIndex;
    this.reflectPercents = reflectPercents;
    this.reflectRatios = reflectRatios;
    this.minCoreTier = minCoreTier;
    this.id = ResourceLocation.fromNamespaceAndPath(
      CoraconicTech.MODID,
      "damage_reflection_module_" + markIndex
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

  public int maxReflectPercent() {
    return this.reflectPercents[MAX_PER_SLOT - 1];
  }

  public int reflectPercentForCount(int count) {
    return this.reflectPercents[clampCount(count) - 1];
  }

  public float reflectRatioForCount(int count) {
    return this.reflectRatios[clampCount(count) - 1];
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
  public float damageReflectionRatio(
    ItemStack armorStack,
    InstalledAugmentEntry entry
  ) {
    int amp = SuiteMaterialTier.augmentAmplifierOf(armorStack);
    return reflectRatioForCount(entry.count()) * amp;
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
    int pct = this.reflectPercents[count - 1] * amp;
    return Component.translatable(
      "tooltip.coraconic.suite.augment.damage_reflection_entry",
      Component.translatable(
        "tooltip.coraconic.suite.augment.damage_boost.mark." + this.markIndex
      ),
      count,
      pct
    );
  }
}
