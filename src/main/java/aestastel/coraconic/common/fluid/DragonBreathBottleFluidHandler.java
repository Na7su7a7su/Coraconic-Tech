/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.fluid;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;

/**
 * 原版龙息瓶（{@link Items#DRAGON_BREATH}）的物品流体处理器：
 * 每瓶含 {@value ModFluids#DRAGON_BREATH_BOTTLE_AMOUNT} mB 龙息流体，排空后变为玻璃瓶。
 *
 * <p>Item fluid handler for vanilla Dragon's Breath bottles: holds
 * {@value ModFluids#DRAGON_BREATH_BOTTLE_AMOUNT} mB of dragon breath fluid and
 * yields an empty {@link Items#GLASS_BOTTLE} when drained.
 */
public class DragonBreathBottleFluidHandler implements IFluidHandlerItem {

  private ItemStack container;

  public DragonBreathBottleFluidHandler(ItemStack container) {
    this.container = container;
  }

  @Override
  public ItemStack getContainer() {
    return this.container;
  }

  @Override
  public int getTanks() {
    return 1;
  }

  @Override
  public FluidStack getFluidInTank(int tank) {
    if (tank != 0 || !this.container.is(Items.DRAGON_BREATH)) {
      return FluidStack.EMPTY;
    }
    return new FluidStack(
      ModFluids.DRAGON_BREATH.get(),
      ModFluids.DRAGON_BREATH_BOTTLE_AMOUNT
    );
  }

  @Override
  public int getTankCapacity(int tank) {
    return tank == 0 ? ModFluids.DRAGON_BREATH_BOTTLE_AMOUNT : 0;
  }

  @Override
  public boolean isFluidValid(int tank, FluidStack stack) {
    return (
      tank == 0 && stack.getFluid().isSame(ModFluids.DRAGON_BREATH.get())
    );
  }

  @Override
  public int fill(FluidStack resource, FluidAction action) {
    return 0;
  }

  @Override
  public FluidStack drain(FluidStack resource, FluidAction action) {
    if (
      resource.isEmpty() ||
      !resource.getFluid().isSame(ModFluids.DRAGON_BREATH.get())
    ) {
      return FluidStack.EMPTY;
    }
    return drain(resource.getAmount(), action);
  }

  @Override
  public FluidStack drain(int maxDrain, FluidAction action) {
    if (
      !this.container.is(Items.DRAGON_BREATH) ||
      this.container.getCount() != 1 ||
      maxDrain < ModFluids.DRAGON_BREATH_BOTTLE_AMOUNT
    ) {
      return FluidStack.EMPTY;
    }
    FluidStack drained = new FluidStack(
      ModFluids.DRAGON_BREATH.get(),
      ModFluids.DRAGON_BREATH_BOTTLE_AMOUNT
    );
    if (action.execute()) {
      this.container = new ItemStack(Items.GLASS_BOTTLE);
    }
    return drained;
  }
}
