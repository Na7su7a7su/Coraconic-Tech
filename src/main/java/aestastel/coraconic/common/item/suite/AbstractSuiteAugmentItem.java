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
import java.util.List;
import net.minecraft.network.chat.Component;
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

  @Override
  public void appendHoverText(
    ItemStack stack,
    TooltipContext context,
    List<Component> tooltipComponents,
    TooltipFlag tooltipFlag
  ) {
    tooltipComponents.add(
      Component.translatable(
        "tooltip.coraconic.suite_augment.min_tier",
        Component.translatable(this.augment.minCoreTier().tooltipTitleKey())
      ).withColor(0xFFFFFF)
    );
    this.augment.appendAugmentTooltip(stack, tooltipComponents, tooltipFlag);
  }
}
