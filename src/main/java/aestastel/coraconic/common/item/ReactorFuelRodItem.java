/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.item;

import java.util.List;
import java.util.function.Supplier;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import org.jetbrains.annotations.Nullable;

/**
 * 共振热核反应堆燃料棒（活跃燃料棒 / 乏燃料棒）。
 */
public class ReactorFuelRodItem extends Item {

  private final boolean depleted;
  private final long basePowerPerTick;
  private final int burnTicks;
  private final double heatPerTick;
  private final @Nullable Supplier<? extends Item> depletedRodSupplier;

  public ReactorFuelRodItem(
    boolean depleted,
    long basePowerPerTick,
    int burnTicks,
    double heatPerTick,
    Properties properties
  ) {
    this(depleted, basePowerPerTick, burnTicks, heatPerTick, null, properties);
  }

  public ReactorFuelRodItem(
    boolean depleted,
    long basePowerPerTick,
    int burnTicks,
    double heatPerTick,
    @Nullable Supplier<? extends Item> depletedRodSupplier,
    Properties properties
  ) {
    super(properties);
    this.depleted = depleted;
    this.basePowerPerTick = basePowerPerTick;
    this.burnTicks = burnTicks;
    this.heatPerTick = heatPerTick;
    this.depletedRodSupplier = depletedRodSupplier;
  }

  public @Nullable Item getDepletedRodItem() {
    return this.depletedRodSupplier != null
      ? this.depletedRodSupplier.get()
      : null;
  }

  public boolean isDepleted() {
    return this.depleted;
  }

  public long getBasePowerPerTick() {
    return this.basePowerPerTick;
  }

  public int getBurnTicks() {
    return this.burnTicks;
  }

  public double getHeatPerTick() {
    return this.heatPerTick;
  }

  @Override
  public void appendHoverText(
    ItemStack stack,
    TooltipContext context,
    List<Component> tooltipComponents,
    TooltipFlag tooltipFlag
  ) {
    super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
    if (this.depleted) {
      tooltipComponents.add(
        Component.translatable("tooltip.coraconic.reactor_fuel_rod.depleted")
          .withStyle(ChatFormatting.GRAY)
      );
    } else {
      tooltipComponents.add(
        Component.translatable(
          "tooltip.coraconic.reactor_fuel_rod.stats",
          String.format("%,d", this.basePowerPerTick),
          String.format("%,d", this.burnTicks / 20)
        ).withStyle(ChatFormatting.GOLD)
      );
    }
  }
}
