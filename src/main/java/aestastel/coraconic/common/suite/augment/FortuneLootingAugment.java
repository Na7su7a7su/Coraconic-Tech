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
import net.minecraft.world.item.enchantment.Enchantments;
import net.neoforged.neoforge.event.enchanting.GetEnchantmentLevelEvent;

/**
 * 时运抢夺增强模块（一/二/三型）：
 * <ul>
 *   <li>一型（核龙）：单槽最多 3 个，等效时运/抢夺等级 {1, 2, 3}；</li>
 *   <li>二型（腾龙）：单槽最多 7 个，等效时运/抢夺等级 {1, 2, 3, 4, 5, 7, 9}；</li>
 *   <li>三型（烬龙）：单槽最多 8 个，等效时运/抢夺等级 {1, 2, 3, 4, 6, 9, 13, 18}。</li>
 * </ul>
 * 仅在结算阶段通过 {@link GetEnchantmentLevelEvent} 叠加等效时运与抢夺等级，不向装备写入真实附魔。
 */
public final class FortuneLootingAugment implements SuiteAugment {

  public static final String CONFLICT_GROUP = "fortune_looting";
  private static final Set<SuiteTargetCategory> CATEGORIES = Set.of(
    SuiteTargetCategory.WEAPON,
    SuiteTargetCategory.TOOL
  );

  public static final FortuneLootingAugment MK1 = new FortuneLootingAugment(
    1,
    new int[] { 1, 2, 3 },
    SuiteMaterialTier.CORACONIC
  );
  public static final FortuneLootingAugment MK2 = new FortuneLootingAugment(
    2,
    new int[] { 1, 2, 3, 4, 5, 7, 9 },
    SuiteMaterialTier.AVIRACONIC
  );
  public static final FortuneLootingAugment MK3 = new FortuneLootingAugment(
    3,
    new int[] { 1, 2, 3, 4, 6, 9, 13, 18 },
    SuiteMaterialTier.EMBERACONIC
  );

  private final int markIndex;
  private final int[] bonusLevels;
  private final SuiteMaterialTier minCoreTier;
  private final ResourceLocation id;

  private FortuneLootingAugment(
    int markIndex,
    int[] bonusLevels,
    SuiteMaterialTier minCoreTier
  ) {
    this.markIndex = markIndex;
    this.bonusLevels = bonusLevels;
    this.minCoreTier = minCoreTier;
    this.id = ResourceLocation.fromNamespaceAndPath(
      CoraconicTech.MODID,
      "fortune_looting_module_" + markIndex
    );
  }

  private int clampCount(int count) {
    if (count < 1) {
      return 1;
    }
    if (count > this.bonusLevels.length) {
      return this.bonusLevels.length;
    }
    return count;
  }

  public int markIndex() {
    return this.markIndex;
  }

  public int maxBonusLevel() {
    return this.bonusLevels[this.bonusLevels.length - 1];
  }

  public int bonusLevelForCount(int count) {
    return this.bonusLevels[clampCount(count) - 1];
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
    return this.bonusLevels.length;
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
    int level = this.bonusLevels[count - 1];
    return Component.translatable(
      "tooltip.coraconic.suite.augment.fortune_looting_entry",
      Component.translatable(
        "tooltip.coraconic.suite.augment.damage_boost.mark." + this.markIndex
      ),
      count,
      level
    );
  }

  @Override
  public void onGetEnchantmentLevel(
    GetEnchantmentLevelEvent event,
    ItemStack stack,
    InstalledAugmentEntry entry
  ) {
    int bonus = bonusLevelForCount(entry.count());
    if (bonus <= 0) {
      return;
    }
    if (
      event.isTargetting(Enchantments.FORTUNE) &&
      !SilkTouchAugment.isActiveOn(stack)
    ) {
      event
        .getHolder(Enchantments.FORTUNE)
        .ifPresent(holder -> {
          int current = event.getEnchantments().getLevel(holder);
          event.getEnchantments().set(holder, current + bonus);
        });
    }
    if (event.isTargetting(Enchantments.LOOTING)) {
      event
        .getHolder(Enchantments.LOOTING)
        .ifPresent(holder -> {
          int current = event.getEnchantments().getLevel(holder);
          event.getEnchantments().set(holder, current + bonus);
        });
    }
  }
}
