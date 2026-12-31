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
import aestastel.coraconic.common.item.ModDataComponents;
import aestastel.coraconic.common.suite.EquipmentSuiteData;
import aestastel.coraconic.common.suite.InstalledAugmentEntry;
import aestastel.coraconic.common.suite.SuiteAugment;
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
 * 横扫增强模块（一/二/三型，武器与工具通用，单槽上限 8 个）：
 * <ul>
 *   <li>一型（核龙）：指数上升至满级 80% 横扫伤害（8/11/16/22/31/43/59/80%）；</li>
 *   <li>二型（腾龙）：指数上升至满级 90% 横扫伤害（9/13/18/25/35/48/66/90%）；</li>
 *   <li>三型（烬龙）：指数上升至满级 100% 横扫伤害（10/14/20/28/39/54/74/100%）。</li>
 * </ul>
 * 若武器/工具原本不支持横扫攻击，安装并启用本模块后将同时赋予横扫能力（{@code ItemAbilities.SWORD_SWEEP}），
 * 并通过 {@link Attributes#SWEEPING_DAMAGE_RATIO} 属性提升横扫伤害比例。
 */
public final class SweepingBoostAugment implements SuiteAugment {

  public static final int MAX_PER_SLOT = 8;
  public static final String CONFLICT_GROUP = "sweeping_boost";
  private static final Set<SuiteTargetCategory> CATEGORIES = Set.of(
    SuiteTargetCategory.WEAPON,
    SuiteTargetCategory.TOOL
  );
  private static final ResourceLocation MODIFIER_ID =
    ResourceLocation.fromNamespaceAndPath(
      CoraconicTech.MODID,
      "suite_sweeping_boost"
    );

  public static final SweepingBoostAugment MK1 = new SweepingBoostAugment(
    1,
    new int[] { 8, 11, 16, 22, 31, 43, 59, 80 },
    new double[] { 0.08D, 0.11D, 0.16D, 0.22D, 0.31D, 0.43D, 0.59D, 0.80D },
    SuiteMaterialTier.CORACONIC
  );
  public static final SweepingBoostAugment MK2 = new SweepingBoostAugment(
    2,
    new int[] { 9, 13, 18, 25, 35, 48, 66, 90 },
    new double[] { 0.09D, 0.13D, 0.18D, 0.25D, 0.35D, 0.48D, 0.66D, 0.90D },
    SuiteMaterialTier.AVIRACONIC
  );
  public static final SweepingBoostAugment MK3 = new SweepingBoostAugment(
    3,
    new int[] { 10, 14, 20, 28, 39, 54, 74, 100 },
    new double[] { 0.10D, 0.14D, 0.20D, 0.28D, 0.39D, 0.54D, 0.74D, 1.00D },
    SuiteMaterialTier.EMBERACONIC
  );

  private final int markIndex;
  private final int[] sweepingPercents;
  private final double[] sweepingRatios;
  private final SuiteMaterialTier minCoreTier;
  private final ResourceLocation id;

  private SweepingBoostAugment(
    int markIndex,
    int[] sweepingPercents,
    double[] sweepingRatios,
    SuiteMaterialTier minCoreTier
  ) {
    this.markIndex = markIndex;
    this.sweepingPercents = sweepingPercents;
    this.sweepingRatios = sweepingRatios;
    this.minCoreTier = minCoreTier;
    this.id = ResourceLocation.fromNamespaceAndPath(
      CoraconicTech.MODID,
      "sweeping_boost_module_" + markIndex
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

  public int maxSweepingPercent() {
    return this.sweepingPercents[MAX_PER_SLOT - 1];
  }

  public int sweepingPercentForCount(int count) {
    return this.sweepingPercents[clampCount(count) - 1];
  }

  public double sweepingRatioForCount(int count) {
    return this.sweepingRatios[clampCount(count) - 1];
  }

  /**
   * 判断指定物品是否已安装并启用任意型号的横扫增强模块。
   */
  public static boolean hasEnabledSweepingModule(ItemStack stack) {
    if (stack == null || stack.isEmpty()) {
      return false;
    }
    EquipmentSuiteData data = stack.get(
      ModDataComponents.EQUIPMENT_SUITE.get()
    );
    if (data == null || !data.hasAnyAugment()) {
      return false;
    }
    for (InstalledAugmentEntry entry : data.installedEntries()) {
      if (!entry.enabled()) {
        continue;
      }
      ResourceLocation augId = entry.augmentId();
      if (
        MK1.id.equals(augId) || MK2.id.equals(augId) || MK3.id.equals(augId)
      ) {
        return true;
      }
    }
    return false;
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
    int pct = this.sweepingPercents[count - 1];
    return Component.translatable(
      "tooltip.coraconic.suite.augment.sweeping_boost_entry",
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
    double ratio = sweepingRatioForCount(entry.count());
    if (ratio <= 0.0D) {
      return;
    }
    event.replaceModifier(
      Attributes.SWEEPING_DAMAGE_RATIO,
      new AttributeModifier(
        MODIFIER_ID,
        ratio,
        AttributeModifier.Operation.ADD_VALUE
      ),
      EquipmentSlotGroup.MAINHAND
    );
  }
}
