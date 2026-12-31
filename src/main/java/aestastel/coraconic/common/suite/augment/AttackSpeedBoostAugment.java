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
 * 攻击速度提升增强模块（一/二/三型）：
 * <ul>
 *   <li>一型（核龙）：每个 +2 攻击速度，单槽最多 16 个（上限 +32）；</li>
 *   <li>二型（腾龙）：每个 +3 攻击速度，单槽最多 16 个（上限 +48）；</li>
 *   <li>三型（烬龙）：每个 +5 攻击速度，单槽最多 16 个（上限 +80）。</li>
 * </ul>
 * 合并写入原版绿色“攻击速度”一栏（{@link Item#BASE_ATTACK_SPEED_ID}）；同件装备仅允许安装 1 个槽位且三型号互斥。
 */
public final class AttackSpeedBoostAugment implements SuiteAugment {

  public static final int MAX_PER_SLOT = 16;
  public static final String CONFLICT_GROUP = "attack_speed_boost";
  private static final Set<SuiteTargetCategory> CATEGORIES = Set.of(
    SuiteTargetCategory.WEAPON,
    SuiteTargetCategory.TOOL
  );

  public static final AttackSpeedBoostAugment MK1 = new AttackSpeedBoostAugment(
    1,
    2,
    SuiteMaterialTier.CORACONIC
  );
  public static final AttackSpeedBoostAugment MK2 = new AttackSpeedBoostAugment(
    2,
    3,
    SuiteMaterialTier.AVIRACONIC
  );
  public static final AttackSpeedBoostAugment MK3 = new AttackSpeedBoostAugment(
    3,
    5,
    SuiteMaterialTier.EMBERACONIC
  );

  private final int markIndex;
  private final int speedPerModule;
  private final SuiteMaterialTier minCoreTier;
  private final ResourceLocation id;

  private AttackSpeedBoostAugment(
    int markIndex,
    int speedPerModule,
    SuiteMaterialTier minCoreTier
  ) {
    this.markIndex = markIndex;
    this.speedPerModule = speedPerModule;
    this.minCoreTier = minCoreTier;
    this.id = ResourceLocation.fromNamespaceAndPath(
      CoraconicTech.MODID,
      "attack_speed_boost_module_" + markIndex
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

  public int speedPerModule() {
    return this.speedPerModule;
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
    int count = clampCount(entry.count());
    int amp = coreTier == null ? 1 : coreTier.augmentAmplifier();
    int totalBonus = count * this.speedPerModule * amp;
    return Component.translatable(
      "tooltip.coraconic.suite.augment.attack_speed_boost_entry",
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
    int count = clampCount(entry.count());
    int amp = SuiteMaterialTier.augmentAmplifierOf(stack);
    double totalBonus = (double) count * this.speedPerModule * amp;
    if (totalBonus <= 0.0D) {
      return;
    }
    double existingBase = 0.0D;
    EquipmentSlotGroup targetSlot = EquipmentSlotGroup.MAINHAND;
    for (var modEntry : event.getModifiers()) {
      if (
        modEntry.attribute().equals(Attributes.ATTACK_SPEED) &&
        modEntry.slot().test(EquipmentSlot.MAINHAND) &&
        modEntry.modifier().is(Item.BASE_ATTACK_SPEED_ID) &&
        modEntry.modifier().operation() == AttributeModifier.Operation.ADD_VALUE
      ) {
        existingBase = modEntry.modifier().amount();
        targetSlot = modEntry.slot();
        break;
      }
    }
    event.replaceModifier(
      Attributes.ATTACK_SPEED,
      new AttributeModifier(
        Item.BASE_ATTACK_SPEED_ID,
        existingBase + totalBonus,
        AttributeModifier.Operation.ADD_VALUE
      ),
      targetSlot
    );
  }
}
