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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;
import net.neoforged.neoforge.event.enchanting.GetEnchantmentLevelEvent;

/**
 * 精准采集增强模块（单类别，武器/工具专属，单槽上限 1 个）：
 * 通过 {@link GetEnchantmentLevelEvent} 提供标准 1 级精准采集效果；
 * 可与时运抢夺模块共存，当两者开关同时开启时优先生效精准采集。
 */
public final class SilkTouchAugment implements SuiteAugment {

  public static final int ACCENT_COLOR_RGB = 0x00AE29;
  public static final String CONFLICT_GROUP = "silk_touch";
  private static final Set<SuiteTargetCategory> CATEGORIES = Set.of(
    SuiteTargetCategory.WEAPON,
    SuiteTargetCategory.TOOL
  );

  public static final SilkTouchAugment INSTANCE = new SilkTouchAugment();

  private final ResourceLocation id = ResourceLocation.fromNamespaceAndPath(
    CoraconicTech.MODID,
    "silk_touch_module"
  );

  private SilkTouchAugment() {}

  /**
   * 判断指定装备上是否已安装且开启了精准采集模块。
   */
  public static boolean isActiveOn(ItemStack stack) {
    if (stack.isEmpty()) {
      return false;
    }
    EquipmentSuiteData data = stack.get(
      ModDataComponents.EQUIPMENT_SUITE.get()
    );
    if (data == null || !data.hasAnyAugment()) {
      return false;
    }
    ResourceLocation silkId = INSTANCE.id();
    for (InstalledAugmentEntry entry : data.installedEntries()) {
      if (entry.enabled() && silkId.equals(entry.augmentId())) {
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
    return SuiteMaterialTier.CORACONIC;
  }

  @Override
  public int maxStackPerSlot() {
    return 1;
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
    return Component.translatable(
      "tooltip.coraconic.suite.augment.silk_touch_entry"
    );
  }

  @Override
  public void onGetEnchantmentLevel(
    GetEnchantmentLevelEvent event,
    ItemStack stack,
    InstalledAugmentEntry entry
  ) {
    if (event.isTargetting(Enchantments.SILK_TOUCH)) {
      event
        .getHolder(Enchantments.SILK_TOUCH)
        .ifPresent(holder -> {
          if (event.getEnchantments().getLevel(holder) < 1) {
            event.getEnchantments().set(holder, 1);
          }
        });
    }
  }
}
