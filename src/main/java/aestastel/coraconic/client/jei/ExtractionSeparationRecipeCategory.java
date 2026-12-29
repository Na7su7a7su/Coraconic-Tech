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
import aestastel.coraconic.common.recipe.ExtractionSeparationRecipe;
import java.util.Arrays;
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
 * JEI 萃取分离机配方分类。
 *
 * <p>JEI recipe category for the Extraction Separator.
 */
public final class ExtractionSeparationRecipeCategory
  extends AbstractRecipeCategory<RecipeHolder<ExtractionSeparationRecipe>>
{

  private static final int WIDTH = 128;
  private static final int HEIGHT = 64;
  private static final int INPUT_X = 8;
  private static final int INPUT_Y = 20;
  private static final int OUTPUT_X = 102;

  public ExtractionSeparationRecipeCategory(IGuiHelper guiHelper) {
    super(
      CoraconicJeiPlugin.EXTRACTION_SEPARATION_RECIPE_TYPE,
      Component.translatable("jei.coraconic.extraction_separation"),
      guiHelper.createDrawableItemStack(
        new ItemStack(ModBlocks.EXTRACTION_SEPARATOR_PRIMITIVE.get())
      ),
      WIDTH,
      HEIGHT
    );
  }

  @Override
  public void setRecipe(
    IRecipeLayoutBuilder builder,
    RecipeHolder<ExtractionSeparationRecipe> holder,
    IFocusGroup focuses
  ) {
    ExtractionSeparationRecipe recipe = holder.value();
    builder
      .addInputSlot(INPUT_X, INPUT_Y)
      .addItemStacks(Arrays.asList(recipe.ingredient().getItems()))
      .setStandardSlotBackground();

    builder
      .addOutputSlot(OUTPUT_X, INPUT_Y)
      .addItemStack(recipe.result().resolve())
      .setOutputSlotBackground();
  }

  @Override
  public void draw(
    RecipeHolder<ExtractionSeparationRecipe> holder,
    IRecipeSlotsView recipeSlots,
    GuiGraphics graphics,
    double mouseX,
    double mouseY
  ) {
    ExtractionSeparationRecipe recipe = holder.value();
    JeiProgressArrow.draw(graphics, 72, INPUT_Y, recipe.time());
    var font = Minecraft.getInstance().font;
    graphics.drawString(
      font,
      Component.translatable(
        "jei.coraconic.extraction_separation.energy",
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
        "jei.coraconic.extraction_separation.time",
        recipe.time()
      ).getString(),
      8,
      56,
      ChatFormatting.DARK_GRAY.getColor(),
      false
    );
  }
}
