/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.item.suite;

import aestastel.coraconic.common.suite.SuiteAugment;
import aestastel.coraconic.common.suite.SuiteAugmentRegistry;
import aestastel.coraconic.common.suite.SuiteTargetCategory;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/**
 * 增强系统物品抽象基类（预留供后续具体增强模块继承）。
 */
public abstract class AbstractSuiteAugmentItem extends Item {

  private final SuiteAugment augment;

  protected AbstractSuiteAugmentItem(
    SuiteAugment augment,
    Properties properties
  ) {
    super(properties.stacksTo(augment.maxStackPerSlot()));
    this.augment = augment;
    SuiteAugmentRegistry.register(augment, this);
  }

  public SuiteAugment getAugment() {
    return this.augment;
  }

  protected int accentColorRgb() {
    return this.augment.minCoreTier().colorRgb();
  }

  @Override
  public void appendHoverText(
    ItemStack stack,
    TooltipContext context,
    List<Component> tooltipComponents,
    TooltipFlag tooltipFlag
  ) {
    tooltipComponents.add(
      buildInstallableTargetsComponent(
        this.augment.supportedCategories()
      ).withColor(accentColorRgb())
    );
    tooltipComponents.add(
      Component.translatable(
        "tooltip.coraconic.suite_augment.min_tier",
        Component.translatable(this.augment.minCoreTier().tooltipTitleKey())
      ).withColor(0xFFFFFF)
    );
    this.augment.appendAugmentTooltip(stack, tooltipComponents, tooltipFlag);
  }

  private static MutableComponent buildInstallableTargetsComponent(
    Set<SuiteTargetCategory> categories
  ) {
    boolean weaponTool =
      categories.contains(SuiteTargetCategory.WEAPON) ||
      categories.contains(SuiteTargetCategory.TOOL);
    boolean helmet = categories.contains(SuiteTargetCategory.HELMET);
    boolean chest = categories.contains(SuiteTargetCategory.CHESTPLATE);
    boolean legs = categories.contains(SuiteTargetCategory.LEGGINGS);
    boolean boots = categories.contains(SuiteTargetCategory.BOOTS);
    boolean anyArmor =
      categories.contains(SuiteTargetCategory.ARMOR) ||
      (helmet && chest && legs && boots);

    List<Component> parts = new ArrayList<>(5);
    if (anyArmor) {
      parts.add(
        Component.translatable("tooltip.coraconic.suite_augment.target.any_armor")
      );
    } else {
      if (helmet) {
        parts.add(
          Component.translatable("tooltip.coraconic.suite_augment.target.helmet")
        );
      }
      if (chest) {
        parts.add(
          Component.translatable(
            "tooltip.coraconic.suite_augment.target.chestplate"
          )
        );
      }
      if (legs) {
        parts.add(
          Component.translatable("tooltip.coraconic.suite_augment.target.leggings")
        );
      }
      if (boots) {
        parts.add(
          Component.translatable("tooltip.coraconic.suite_augment.target.boots")
        );
      }
    }
    if (weaponTool) {
      parts.add(
        Component.translatable(
          "tooltip.coraconic.suite_augment.target.weapon_tool"
        )
      );
    }

    MutableComponent joined = Component.empty();
    for (int i = 0; i < parts.size(); i++) {
      if (i > 0) {
        joined.append(
          Component.translatable(
            "tooltip.coraconic.suite_augment.target.separator"
          )
        );
      }
      joined.append(parts.get(i));
    }
    return Component.translatable(
      "tooltip.coraconic.suite_augment.installable_on",
      joined
    );
  }
}
