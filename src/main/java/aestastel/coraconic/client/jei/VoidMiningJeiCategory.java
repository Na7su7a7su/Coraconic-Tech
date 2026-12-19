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
import aestastel.coraconic.common.mining.voidextractor.VoidExtractorProfile;
import java.util.Locale;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/**
 * JEI 虚空提矿机维度矿池查询页：展示各维度矿物、常规产出、精准原矿、最低主核等级与权重占比。
 */
public class VoidMiningJeiCategory
  implements IRecipeCategory<VoidMiningJeiCategory.VoidMiningJeiEntry>
{

  public record VoidMiningJeiEntry(
    ResourceLocation dimension,
    ItemStack normalDrop,
    ItemStack oreBlock,
    VoidExtractorProfile minProfile,
    int weight,
    double weightPercent,
    int minCount,
    int maxCount
  ) {}

  private final IDrawable icon;
  private final Component title;

  public VoidMiningJeiCategory(IGuiHelper guiHelper) {
    this.icon = guiHelper.createDrawableIngredient(
      VanillaTypes.ITEM_STACK,
      new ItemStack(ModBlocks.VOID_EXTRACTOR_CORE_SUPERIOR.get())
    );
    this.title = Component.translatable("jei.coraconic.void_mining");
  }

  @Override
  public RecipeType<VoidMiningJeiEntry> getRecipeType() {
    return CoraconicJeiPlugin.VOID_MINING_RECIPE_TYPE;
  }

  @Override
  public Component getTitle() {
    return this.title;
  }

  @Override
  public int getWidth() {
    return 156;
  }

  @Override
  public int getHeight() {
    return 46;
  }

  @Override
  public IDrawable getIcon() {
    return this.icon;
  }

  @Override
  public void setRecipe(
    IRecipeLayoutBuilder builder,
    VoidMiningJeiEntry recipe,
    IFocusGroup focuses
  ) {
    builder
      .addSlot(RecipeIngredientRole.OUTPUT, 8, 14)
      .addItemStack(recipe.normalDrop());
    builder
      .addSlot(RecipeIngredientRole.OUTPUT, 32, 14)
      .addItemStack(recipe.oreBlock());
  }

  @Override
  public void draw(
    VoidMiningJeiEntry recipe,
    IRecipeSlotsView recipeSlotsView,
    GuiGraphics guiGraphics,
    double mouseX,
    double mouseY
  ) {
    Font font = Minecraft.getInstance().font;
    // 槽位底框
    guiGraphics.fill(7, 13, 25, 31, 0xFF8B8B8B);
    guiGraphics.fill(31, 13, 49, 31, 0xFF8B8B8B);

    String dimText = recipe.dimension().getPath();
    guiGraphics.drawString(
      font,
      Component.translatable("jei.coraconic.void_mining.dimension", dimText),
      56,
      6,
      0x404040,
      false
    );
    guiGraphics.drawString(
      font,
      Component.translatable(
        "jei.coraconic.void_mining.min_tier",
        Component.translatable(
          "gui.coraconic.void_extractor.tier." + recipe.minProfile().id()
        )
      ),
      56,
      18,
      0x404040,
      false
    );
    guiGraphics.drawString(
      font,
      Component.translatable(
        "jei.coraconic.void_mining.weight",
        String.format(Locale.ROOT, "%.2f%%", recipe.weightPercent()),
        recipe.minCount(),
        recipe.maxCount()
      ),
      56,
      30,
      0x555555,
      false
    );
  }
}
