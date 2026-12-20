/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.item.suite;

import aestastel.coraconic.common.suite.augment.DamageMultiplierAugment;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/**
 * 伤害倍增模块物品（一/二/三型），单槽最高可叠装 4 个，攻击伤害按指数倍率放大。
 */
public class DamageMultiplierModuleItem extends AbstractSuiteAugmentItem {

  private final DamageMultiplierAugment multiplierAugment;

  public DamageMultiplierModuleItem(
    DamageMultiplierAugment augment,
    Properties properties
  ) {
    super(augment, properties);
    this.multiplierAugment = augment;
  }

  @Override
  public Component getName(ItemStack stack) {
    return super.getName(stack)
      .copy()
      .withStyle(style ->
        style.withColor(this.multiplierAugment.minCoreTier().colorRgb())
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
        "tooltip.coraconic.suite.augment.damage_multiplier.desc",
        this.multiplierAugment.maxMultiplierInt(),
        DamageMultiplierAugment.MAX_PER_SLOT
      ).withColor(0xFFFFFF)
    );
    super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
  }
}
