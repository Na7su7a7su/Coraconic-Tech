/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.item.suite;

import aestastel.coraconic.common.energy.EnergyFormat;
import aestastel.coraconic.common.suite.SuiteMaterialTier;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/**
 * 套件主系统安装套件物品（核龙 / 腾龙 / 烬龙）。
 */
public class SuiteCoreKitItem extends Item {

  private final SuiteMaterialTier tier;

  public SuiteCoreKitItem(SuiteMaterialTier tier, Properties properties) {
    super(properties);
    this.tier = tier;
  }

  public SuiteMaterialTier getTier() {
    return this.tier;
  }

  @Override
  public Component getName(ItemStack stack) {
    return super.getName(stack)
      .copy()
      .withStyle(style -> style.withColor(this.tier.colorRgb()));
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
        "tooltip.coraconic.suite_kit.slots",
        this.tier.slotCount()
      ).withColor(0xFFFFFF)
    );
    tooltipComponents.add(
      Component.translatable(
        "tooltip.coraconic.suite_kit.cost",
        EnergyFormat.abbreviate(this.tier.installEnergyTotal()),
        String.format(java.util.Locale.ROOT, "%.1f", this.tier.installTicks() / 20.0D)
      ).withColor(0xFFFFFF)
    );
    if (this.tier.augmentAmplifier() > 1) {
      tooltipComponents.add(
        Component.translatable(
          "tooltip.coraconic.suite_kit.amplify",
          this.tier.augmentAmplifier()
        ).withColor(0x05E1FF)
      );
    }
  }
}
