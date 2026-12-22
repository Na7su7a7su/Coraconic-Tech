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
import aestastel.coraconic.common.recipe.FluidCrystallizingRecipe;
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
 * JEI 流体结晶器配方分类。
 *
 * <p>JEI recipe category for the fluid crystallizer.
 */
public final class FluidCrystallizingRecipeCategory
  extends AbstractRecipeCategory<RecipeHolder<FluidCrystallizingRecipe>>
{

  private static final int WIDTH = 128;
  private static final int HEIGHT = 64;
  private static final int TANK_X = 8;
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

  public FluidCrystallizingRecipeCategory(IGuiHelper guiHelper) {
    super(
      CoraconicJeiPlugin.FLUID_CRYSTALLIZING_RECIPE_TYPE,
      Component.translatable("jei.coraconic.fluid_crystallizing"),
      guiHelper.createDrawableItemStack(
        new ItemStack(ModBlocks.FLUID_CRYSTALLIZING_MACHINE_ENHANCED.get())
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
    RecipeHolder<FluidCrystallizingRecipe> holder,
    IFocusGroup focuses
  ) {
    FluidCrystallizingRecipe recipe = holder.value();
    int displayAmount = Math.max(1, recipe.fluid().amount());
    var inputSlot = builder
      .addInputSlot(TANK_X, TANK_Y)
      .setFluidRenderer(displayAmount, false, TANK_W, TANK_H)
      .setBackground(this.tankBackground, -1, -1)
      .setOverlay(this.tankOverlay, 0, 0);
    for (FluidStack stack : recipe.fluid().getFluids()) {
      inputSlot.addIngredient(NeoForgeTypes.FLUID_STACK, stack.copy());
    }

    builder
      .addOutputSlot(92, 18)
      .addItemStack(recipe.result().resolve())
      .setOutputSlotBackground();
  }

  @Override
  public void draw(
    RecipeHolder<FluidCrystallizingRecipe> holder,
    IRecipeSlotsView recipeSlots,
    GuiGraphics graphics,
    double mouseX,
    double mouseY
  ) {
    FluidCrystallizingRecipe recipe = holder.value();
    JeiProgressArrow.draw(graphics, 56, 18, recipe.time());
    var font = Minecraft.getInstance().font;
    graphics.drawString(
      font,
      Component.translatable(
        "jei.coraconic.fluid_crystallizing.energy",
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
        "jei.coraconic.fluid_crystallizing.time",
        recipe.time()
      ).getString(),
      8,
      56,
      ChatFormatting.DARK_GRAY.getColor(),
      false
    );
  }
}
