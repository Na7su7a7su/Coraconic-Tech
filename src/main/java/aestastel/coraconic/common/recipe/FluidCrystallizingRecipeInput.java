/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.recipe;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * 流体结晶器的配方输入视图，包装单个流体槽内的流体。
 *
 * <p>Recipe input view for the fluid crystallizer wrapping a single fluid tank.
 */
public record FluidCrystallizingRecipeInput(FluidStack fluid)
  implements RecipeInput
{

  public FluidCrystallizingRecipeInput {
    fluid = fluid == null ? FluidStack.EMPTY : fluid;
  }

  @Override
  public ItemStack getItem(int index) {
    return ItemStack.EMPTY;
  }

  @Override
  public int size() {
    return 0;
  }

  @Override
  public boolean isEmpty() {
    return this.fluid.isEmpty();
  }
}
