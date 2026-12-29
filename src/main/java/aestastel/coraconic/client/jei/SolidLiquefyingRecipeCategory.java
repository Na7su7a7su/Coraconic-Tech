/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.client.jei;

import aestastel.coraconic.CoraconicTech;
import aestastel.coraconic.common.block.ModBlocks;
import aestastel.coraconic.common.recipe.SolidLiquefyingRecipe;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.neoforge.NeoForgeTypes;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * JEI 固体液化机配方分类。
 *
 * <p>JEI recipe category for the solid liquefier.
 */
public final class SolidLiquefyingRecipeCategory
  extends AbstractRecipeCategory<RecipeHolder<SolidLiquefyingRecipe>>
{

  private static final int WIDTH = 128;
  private static final int HEIGHT = 64;
  private static final int TANK_X = 76;
  private static final int TANK_Y = 18;
  private static final int TANK_W = 40;
  private static final int TANK_H = 16;

  private static final ResourceLocation TANK_BG_TEXTURE =
    ResourceLocation.fromNamespaceAndPath(
      CoraconicTech.MODID,
      "textures/gui/jei_fluid_tank_bg.png"
    );
  private static final ResourceLocation TANK_OVERLAY_TEXTURE =
    ResourceLocation.fromNamespaceAndPath(
      CoraconicTech.MODID,
      "textures/gui/jei_fluid_tank_overlay.png"
    );

  private final IDrawable tankBackground;
  private final IDrawable tankOverlay;

  public SolidLiquefyingRecipeCategory(IGuiHelper guiHelper) {
    super(
      CoraconicJeiPlugin.SOLID_LIQUEFYING_RECIPE_TYPE,
      Component.translatable("jei.coraconic.solid_liquefying"),
      guiHelper.createDrawableItemStack(
        new ItemStack(ModBlocks.SOLID_LIQUEFIER_ENHANCED.get())
      ),
      WIDTH,
      HEIGHT
    );
    this.tankBackground = guiHelper
      .drawableBuilder(TANK_BG_TEXTURE, 0, 0, TANK_W + 2, TANK_H + 2)
      .setTextureSize(TANK_W + 2, TANK_H + 2)
      .build();
    this.tankOverlay = guiHelper
      .drawableBuilder(TANK_OVERLAY_TEXTURE, 0, 0, TANK_W, TANK_H)
      .setTextureSize(TANK_W, TANK_H)
      .build();
  }

  @Override
  public void setRecipe(
    IRecipeLayoutBuilder builder,
    RecipeHolder<SolidLiquefyingRecipe> holder,
    IFocusGroup focuses
  ) {
    SolidLiquefyingRecipe recipe = holder.value();
    builder
      .addInputSlot(14, 18)
      .addIngredients(recipe.ingredient())
      .setStandardSlotBackground();

    FluidStack output = recipe.resultCopy();
    int displayAmount = Math.max(1, output.getAmount());
    builder
      .addOutputSlot(TANK_X, TANK_Y)
      .setFluidRenderer(displayAmount, false, TANK_W, TANK_H)
      .setBackground(this.tankBackground, -1, -1)
      .setOverlay(this.tankOverlay, 0, 0)
      .addIngredient(NeoForgeTypes.FLUID_STACK, output);
  }

  @Override
  public void draw(
    RecipeHolder<SolidLiquefyingRecipe> holder,
    IRecipeSlotsView recipeSlots,
    GuiGraphics graphics,
    double mouseX,
    double mouseY
  ) {
    SolidLiquefyingRecipe recipe = holder.value();
    JeiProgressArrow.draw(graphics, 42, 18, recipe.time());
    var font = Minecraft.getInstance().font;
    graphics.drawString(
      font,
      Component.translatable(
        "jei.coraconic.solid_liquefying.energy",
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
        "jei.coraconic.solid_liquefying.time",
        recipe.time()
      ).getString(),
      8,
      56,
      ChatFormatting.DARK_GRAY.getColor(),
      false
    );
  }
}
