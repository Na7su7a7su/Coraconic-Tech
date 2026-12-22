/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.client.jei;

import aestastel.coraconic.common.block.ModBlocks;
import aestastel.coraconic.common.recipe.ElementTransmutationIngredient;
import aestastel.coraconic.common.recipe.ElementTransmutationRecipe;
import java.util.Arrays;
import java.util.List;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;

/**
 * JEI 元素嬗变仪配方分类。
 *
 * <p>显示最多五个带数量的原料槽、加工箭头、成品槽以及总耗能和加工时间。
 *
 * <p>JEI recipe category for the element transmutation machine.
 */
public final class ElementTransmutationRecipeCategory
  extends AbstractRecipeCategory<RecipeHolder<ElementTransmutationRecipe>>
{

  private static final int WIDTH = 166;
  private static final int HEIGHT = 64;
  private static final int INPUT_Y = 20;
  private static final int[] INPUT_X = { 8, 30, 52, 74, 96 };
  private static final int OUTPUT_X = 144;

  public ElementTransmutationRecipeCategory(IGuiHelper guiHelper) {
    super(
      CoraconicJeiPlugin.ELEMENT_TRANSMUTATION_RECIPE_TYPE,
      Component.translatable("jei.coraconic.element_transmutation"),
      guiHelper.createDrawableItemStack(
        new ItemStack(ModBlocks.ELEMENT_TRANSMUTATION_MACHINE.get())
      ),
      WIDTH,
      HEIGHT
    );
  }

  @Override
  public void setRecipe(
    IRecipeLayoutBuilder builder,
    RecipeHolder<ElementTransmutationRecipe> holder,
    IFocusGroup focuses
  ) {
    ElementTransmutationRecipe recipe = holder.value();
    builder.setShapeless();

    for (
      int index = 0;
      index < recipe.ingredients().size() && index < INPUT_X.length;
      index++
    ) {
      ElementTransmutationIngredient ingredient = recipe
        .ingredients()
        .get(index);
      builder
        .addInputSlot(INPUT_X[index], INPUT_Y)
        .addItemStacks(displayStacks(ingredient))
        .setStandardSlotBackground();
    }

    builder
      .addOutputSlot(OUTPUT_X, INPUT_Y)
      .addItemStack(recipe.result().copy())
      .setOutputSlotBackground();
  }

  @Override
  public void draw(
    RecipeHolder<ElementTransmutationRecipe> holder,
    IRecipeSlotsView recipeSlots,
    GuiGraphics graphics,
    double mouseX,
    double mouseY
  ) {
    ElementTransmutationRecipe recipe = holder.value();
    JeiProgressArrow.draw(graphics, 115, INPUT_Y, recipe.time());
    var font = Minecraft.getInstance().font;
    graphics.drawString(
      font,
      Component.translatable(
        "jei.coraconic.element_transmutation.energy",
        recipe.energy()
      ).getString(),
      8,
      46,
      ChatFormatting.DARK_GRAY.getColor(),
      false
    );
    graphics.drawString(
      font,
      Component.translatable(
        "jei.coraconic.element_transmutation.time",
        recipe.time()
      ).getString(),
      8,
      56,
      ChatFormatting.DARK_GRAY.getColor(),
      false
    );
  }

  private static List<ItemStack> displayStacks(
    ElementTransmutationIngredient ingredient
  ) {
    return Arrays
      .stream(ingredient.ingredient().getItems())
      .map(stack -> {
        ItemStack copy = stack.copy();
        copy.setCount(ingredient.count());
        return copy;
      })
      .toList();
  }
}
