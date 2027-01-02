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
 * 触及距离增强模块（一/二/三/四型，武器/工具专属，单槽上限 4 个）：
 * <ul>
 *   <li>一型（核龙）：每个 +0.5 格触及距离（上限 +2）；</li>
 *   <li>二型（腾龙）：每个 +0.75 格触及距离（上限 +3）；</li>
 *   <li>三型（烬龙）：每个 +1.5 格触及距离（上限 +6）；</li>
 *   <li>四型（穹龙，烬龙及以上套件均可安装）：每个 +2 格触及距离（上限 +8，穹龙套件 4× 增幅后 +32）。</li>
 * </ul>
 * 同时加成方块交互距离（{@link Attributes#BLOCK_INTERACTION_RANGE}）与实体攻击距离（{@link Attributes#ENTITY_INTERACTION_RANGE}）。
 */
public final class ReachExtensionAugment implements SuiteAugment {

  public static final int MAX_PER_SLOT = 4;
  public static final String CONFLICT_GROUP = "reach_extension";
  private static final Set<SuiteTargetCategory> CATEGORIES = Set.of(
    SuiteTargetCategory.WEAPON,
    SuiteTargetCategory.TOOL
  );
  private static final ResourceLocation BLOCK_REACH_MODIFIER_ID =
    ResourceLocation.fromNamespaceAndPath(
      CoraconicTech.MODID,
      "suite_reach_block"
    );
  private static final ResourceLocation ENTITY_REACH_MODIFIER_ID =
    ResourceLocation.fromNamespaceAndPath(
      CoraconicTech.MODID,
      "suite_reach_entity"
    );

  public static final ReachExtensionAugment MK1 = new ReachExtensionAugment(
    1,
    2, // 0.50
    "0.5",
    SuiteMaterialTier.CORACONIC,
    SuiteMaterialTier.CORACONIC.colorRgb()
  );
  public static final ReachExtensionAugment MK2 = new ReachExtensionAugment(
    2,
    3, // 0.75
    "0.75",
    SuiteMaterialTier.AVIRACONIC,
    SuiteMaterialTier.AVIRACONIC.colorRgb()
  );
  public static final ReachExtensionAugment MK3 = new ReachExtensionAugment(
    3,
    6, // 1.50
    "1.5",
    SuiteMaterialTier.EMBERACONIC,
    SuiteMaterialTier.EMBERACONIC.colorRgb()
  );
  public static final ReachExtensionAugment MK4 = new ReachExtensionAugment(
    4,
    8, // 2.00
    "2",
    SuiteMaterialTier.EMBERACONIC,
    SuiteMaterialTier.ASTRACONIC.colorRgb()
  );

  private final int markIndex;
  private final int quarterBlocksPerModule;
  private final String perModuleLabel;
  private final SuiteMaterialTier minCoreTier;
  private final int displayColorRgb;
  private final ResourceLocation id;

  private ReachExtensionAugment(
    int markIndex,
    int quarterBlocksPerModule,
    String perModuleLabel,
    SuiteMaterialTier minCoreTier,
    int displayColorRgb
  ) {
    this.markIndex = markIndex;
    this.quarterBlocksPerModule = quarterBlocksPerModule;
    this.perModuleLabel = perModuleLabel;
    this.minCoreTier = minCoreTier;
    this.displayColorRgb = displayColorRgb;
    this.id = ResourceLocation.fromNamespaceAndPath(
      CoraconicTech.MODID,
      "reach_extension_module_" + markIndex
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

  /**
   * 判断指定套件数据中是否已启用任一型号的触及距离模块。
   */
  public static boolean isActiveIn(EquipmentSuiteData data) {
    if (data == null || !data.hasAnyAugment()) {
      return false;
    }
    for (InstalledAugmentEntry entry : data.installedEntries()) {
      if (!entry.enabled()) {
        continue;
      }
      ResourceLocation id = entry.augmentId();
      if (
        MK1.id.equals(id) ||
        MK2.id.equals(id) ||
        MK3.id.equals(id) ||
        MK4.id.equals(id)
      ) {
        return true;
      }
    }
    return false;
  }

  public static boolean isActiveOn(ItemStack stack) {
    if (stack.isEmpty()) {
      return false;
    }
    return isActiveIn(stack.get(ModDataComponents.EQUIPMENT_SUITE.get()));
  }

  public int markIndex() {
    return this.markIndex;
  }

  public String perModuleLabel() {
    return this.perModuleLabel;
  }

  public double reachBonusForCount(int count) {
    return (clampCount(count) * this.quarterBlocksPerModule) * 0.25D;
  }

  public String formatBonusForCount(int count) {
    int quarters = clampCount(count) * this.quarterBlocksPerModule;
    int whole = quarters >> 2;
    return switch (quarters & 3) {
      case 1 -> whole + ".25";
      case 2 -> whole + ".5";
      case 3 -> whole + ".75";
      default -> Integer.toString(whole);
    };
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
      : formatScaledBonus(reachBonusForCount(count) * amp);
    return Component.translatable(
      "tooltip.coraconic.suite.augment.reach_extension_entry",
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
    double bonus = reachBonusForCount(entry.count()) * amp;
    if (bonus <= 0.0D) {
      return;
    }
    event.replaceModifier(
      Attributes.BLOCK_INTERACTION_RANGE,
      new AttributeModifier(
        BLOCK_REACH_MODIFIER_ID,
        bonus,
        AttributeModifier.Operation.ADD_VALUE
      ),
      EquipmentSlotGroup.MAINHAND
    );
    event.replaceModifier(
      Attributes.ENTITY_INTERACTION_RANGE,
      new AttributeModifier(
        ENTITY_REACH_MODIFIER_ID,
        bonus,
        AttributeModifier.Operation.ADD_VALUE
      ),
      EquipmentSlotGroup.MAINHAND
    );
  }
}
