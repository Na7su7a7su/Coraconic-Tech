/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.item.suite;

import aestastel.coraconic.common.suite.augment.FortuneLootingAugment;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/**
 * 时运抢夺模块物品（一/二/三型），单槽最高分别可叠装 3/7/8 个。
 */
public class FortuneLootingModuleItem extends AbstractSuiteAugmentItem {

  private final FortuneLootingAugment fortuneAugment;

  public FortuneLootingModuleItem(
    FortuneLootingAugment augment,
    Properties properties
  ) {
    super(augment, properties);
    this.fortuneAugment = augment;
  }

  @Override
  public Component getName(ItemStack stack) {
    return super.getName(stack)
      .copy()
      .withStyle(style ->
        style.withColor(this.fortuneAugment.minCoreTier().colorRgb())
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
        "tooltip.coraconic.suite.augment.fortune_looting.desc",
        this.fortuneAugment.maxBonusLevel(),
        this.fortuneAugment.maxStackPerSlot()
      ).withColor(0xFFFFFF)
    );
    super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
  }
}
