/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.item.suite;

import aestastel.coraconic.common.suite.augment.EffectFilterAugment;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/**
 * 效果过滤模块物品（一/二/三型，护甲专属，单槽上限 1 个）。
 */
public class EffectFilterModuleItem extends AbstractSuiteAugmentItem {

  private final EffectFilterAugment filterAugment;

  public EffectFilterModuleItem(
    EffectFilterAugment augment,
    Properties properties
  ) {
    super(augment, properties);
    this.filterAugment = augment;
  }

  @Override
  public Component getName(ItemStack stack) {
    return super.getName(stack)
      .copy()
      .withStyle(style ->
        style.withColor(this.filterAugment.minCoreTier().colorRgb())
      );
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
        "tooltip.coraconic.suite.augment.effect_filter.desc." +
          this.filterAugment.markIndex()
      ).withColor(0xFFFFFF)
    );
    super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
  }
}
