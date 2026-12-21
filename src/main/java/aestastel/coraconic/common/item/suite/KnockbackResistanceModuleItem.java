/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.item.suite;

import aestastel.coraconic.common.suite.augment.KnockbackResistanceAugment;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/**
 * 击退抗性模块物品（一/二/三型，仅护腿），单槽最高可叠装 8 个。
 */
public class KnockbackResistanceModuleItem extends AbstractSuiteAugmentItem {

  private final KnockbackResistanceAugment knockbackAugment;

  public KnockbackResistanceModuleItem(
    KnockbackResistanceAugment augment,
    Properties properties
  ) {
    super(augment, properties);
    this.knockbackAugment = augment;
  }

  @Override
  public Component getName(ItemStack stack) {
    return super.getName(stack)
      .copy()
      .withStyle(style ->
        style.withColor(this.knockbackAugment.minCoreTier().colorRgb())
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
        "tooltip.coraconic.suite.augment.knockback_resistance.desc",
        this.knockbackAugment.maxResistancePercent(),
        KnockbackResistanceAugment.MAX_PER_SLOT
      ).withColor(0xFFFFFF)
    );
    super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
  }
}
