/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.client.screen.storage;

import aestastel.coraconic.CoraconicTech;
import aestastel.coraconic.client.screen.widget.EnergyConfigurableScreen;
import aestastel.coraconic.common.menu.FluidStorageUnitMenu;
import com.mojang.blaze3d.systems.RenderSystem;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.InventoryMenu;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * 流体存储单元的客户端界面。
 *
 * <p>显示两个容器槽位（填充/抽取）、按比例平铺流体材质的观察窗、流体名称与
 * 液量，以及复用左侧六面 I/O 配置面板。
 *
 * <p>Client screen for fluid storage units: displays fill/drain slots, a
 * tiled-sprite fluid tank viewport, fluid name and amount, and the shared
 * relative-face I/O config panel.
 */
public class FluidStorageUnitScreen
  extends EnergyConfigurableScreen<FluidStorageUnitMenu>
{

  private static final ResourceLocation TEXTURE =
    ResourceLocation.fromNamespaceAndPath(
      CoraconicTech.MODID,
      "textures/gui/fluid_storage_unit.png"
    );

  private static final int BAR_X = 80;
  private static final int BAR_Y = 20;
  private static final int BAR_WIDTH = 68;
  private static final int BAR_HEIGHT = 54;
  private static final int TEXT_Y = 78;
  private static final int SLOT_CENTER_X = 33;
  private static final int FLUID_NAME_Y = 43;

  public FluidStorageUnitScreen(
    FluidStorageUnitMenu menu,
    Inventory playerInventory,
    Component title
  ) {
    super(menu, playerInventory, title);
    this.imageWidth = 176;
    this.imageHeight = 184;
    this.inventoryLabelY = this.imageHeight - 94;
  }

  @Override
  public void render(
    GuiGraphics graphics,
    int mouseX,
    int mouseY,
    float partialTick
  ) {
    super.render(graphics, mouseX, mouseY, partialTick);
    this.renderTooltip(graphics, mouseX, mouseY);

    if (
      isHovering(BAR_X, BAR_Y, BAR_WIDTH, BAR_HEIGHT, mouseX, mouseY)
    ) {
      FluidStack fluid = this.menu.getFluid();
      Component fluidName = fluid.isEmpty()
        ? Component.translatable("gui.coraconic.fluid_storage_unit.empty")
        : fluid.getHoverName();
      Component amountLine = Component.translatable(
        "gui.coraconic.fluid_storage_unit.amount",
        formatFull(this.menu.getFluidAmount()),
        formatFull(this.menu.getCapacity())
      );
      graphics.renderComponentTooltip(
        this.font,
        List.of(fluidName, amountLine),
        mouseX,
        mouseY
      );
    }

    renderFaceConfigPanel(graphics, mouseX, mouseY);
  }

  @Override
  protected void renderBg(
    GuiGraphics graphics,
    float partialTick,
    int mouseX,
    int mouseY
  ) {
    RenderSystem.enableBlend();
    RenderSystem.defaultBlendFunc();
    graphics.blit(
      TEXTURE,
      this.leftPos,
      this.topPos,
      0f,
      0f,
      this.imageWidth,
      this.imageHeight,
      this.imageWidth,
      this.imageHeight
    );

    FluidStack fluid = this.menu.getFluid();
    int amount = this.menu.getFluidAmount();
    int capacity = this.menu.getCapacity();
    if (fluid.isEmpty() || amount <= 0 || capacity <= 0) {
      RenderSystem.disableBlend();
      return;
    }

    double ratio = Mth.clamp((double) amount / (double) capacity, 0.0D, 1.0D);
    int innerHeight = BAR_HEIGHT - 2;
    int filled = Math.max(1, (int) Math.round(innerHeight * ratio));

    IClientFluidTypeExtensions ext = IClientFluidTypeExtensions.of(
      fluid.getFluid()
    );
    ResourceLocation still = ext.getStillTexture(fluid);
    if (still == null) {
      RenderSystem.disableBlend();
      return;
    }
    TextureAtlasSprite sprite = Minecraft.getInstance()
      .getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
      .apply(still);

    int x0 = this.leftPos + BAR_X + 1;
    int x1 = this.leftPos + BAR_X + BAR_WIDTH - 1;
    int y1 = this.topPos + BAR_Y + BAR_HEIGHT - 1;
    int y0 = y1 - filled;

    int tint = ext.getTintColor(fluid);
    float a = ((tint >>> 24) & 0xFF) / 255.0F;
    float r = ((tint >>> 16) & 0xFF) / 255.0F;
    float g = ((tint >>> 8) & 0xFF) / 255.0F;
    float b = (tint & 0xFF) / 255.0F;
    if (a <= 0.0F) {
      a = 1.0F;
    }

    graphics.enableScissor(x0, y0, x1, y1);
    RenderSystem.setShaderColor(r, g, b, a);
    for (int tx = x0; tx < x1; tx += 16) {
      for (int ty = y0; ty < y1; ty += 16) {
        graphics.blit(tx, ty, 0, 16, 16, sprite);
      }
    }
    RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
    graphics.disableScissor();
    RenderSystem.disableBlend();
  }

  @Override
  protected void renderLabels(
    GuiGraphics graphics,
    int mouseX,
    int mouseY
  ) {
    super.renderLabels(graphics, mouseX, mouseY);

    FluidStack fluid = this.menu.getFluid();
    Component fluidName = fluid.isEmpty()
      ? Component.translatable("gui.coraconic.fluid_storage_unit.empty")
      : fluid.getHoverName();
    int nameX = Math.max(8, SLOT_CENTER_X - this.font.width(fluidName) / 2);
    graphics.drawString(
      this.font,
      fluidName,
      nameX,
      FLUID_NAME_Y,
      4210752,
      false
    );

    String amount = amountText();
    int amountX = BAR_X + (BAR_WIDTH - this.font.width(amount)) / 2;
    graphics.drawString(
      this.font,
      amount,
      amountX,
      TEXT_Y,
      4210752,
      false
    );
  }

  private String amountText() {
    int amount = this.menu.getFluidAmount();
    int capacity = this.menu.getCapacity();
    if (Screen.hasShiftDown()) {
      return formatFull(amount) + " / " + formatFull(capacity) + " mB";
    }
    return abbreviateMb(amount) + " / " + abbreviateMb(capacity);
  }

  private static String formatFull(int value) {
    return NumberFormat.getIntegerInstance(Locale.US).format(value);
  }

  private static String abbreviateMb(int value) {
    if (value >= 1_000_000) {
      return String.format(Locale.ROOT, "%.2f M mB", value / 1_000_000.0D);
    }
    if (value >= 1_000) {
      return String.format(Locale.ROOT, "%.2f k mB", value / 1_000.0D);
    }
    return value + " mB";
  }
}
