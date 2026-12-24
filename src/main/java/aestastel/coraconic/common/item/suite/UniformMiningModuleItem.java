/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.item.suite;

import aestastel.coraconic.common.suite.augment.UniformMiningAugment;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/**
 * 统速挖掘模块物品（单类别，武器/工具专属，单槽上限 8 个，标志色 #BA76F9）。
 */
public class UniformMiningModuleItem extends AbstractSuiteAugmentItem {

  public UniformMiningModuleItem(Properties properties) {
    super(UniformMiningAugment.INSTANCE, properties);
  }

  @Override
  protected int accentColorRgb() {
    return UniformMiningAugment.ACCENT_COLOR_RGB;
  }

  @Override
  public Component getName(ItemStack stack) {
    return super.getName(stack)
      .copy()
      .withStyle(style ->
        style.withColor(UniformMiningAugment.ACCENT_COLOR_RGB)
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
        "tooltip.coraconic.suite.augment.uniform_mining.desc",
        UniformMiningAugment.MAX_PER_SLOT
      ).withColor(0xFFFFFF)
    );
    super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
  }
}
