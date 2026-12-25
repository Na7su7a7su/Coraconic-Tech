/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.client.screen.machine;

import aestastel.coraconic.CoraconicTech;
import aestastel.coraconic.client.screen.widget.EnergyConfigurableScreen;
import aestastel.coraconic.common.blockentity.FluidExtractionPumpBlockEntity;
import aestastel.coraconic.common.energy.EnergyFormat;
import aestastel.coraconic.common.menu.FluidExtractionPumpMenu;
import com.mojang.blaze3d.systems.RenderSystem;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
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
 * 流体提取泵客户端界面：显示能量缓存条、能量输入物品槽、96 B 流体储罐观察窗、
 * 抽液进度箭头、流体输出容器槽、运行状态以及左侧双分栏面配置与右侧插件升级弹窗。
 */
public class FluidExtractionPumpScreen
  extends EnergyConfigurableScreen<FluidExtractionPumpMenu>
{

  private static final ResourceLocation TEXTURE =
    ResourceLocation.fromNamespaceAndPath(
      CoraconicTech.MODID,
      "textures/gui/fluid_extraction_pump.png"
    );

  private static final int GUI_W = 176;
  private static final int GUI_H = 192;

  private static final int ENERGY_BAR_X = 15;
  private static final int ENERGY_BAR_Y = 19;
  private static final int ENERGY_BAR_W = 14;
  private static final int ENERGY_BAR_H = 54;
  private static final int ENERGY_COLOR = 0x9A4FD784;

  private static final int FLUID_BAR_X = 46;
  private static final int FLUID_BAR_Y = 17;
  private static final int FLUID_BAR_W = 56;
  private static final int FLUID_BAR_H = 58;

  public FluidExtractionPumpScreen(
    FluidExtractionPumpMenu menu,
    Inventory playerInventory,
    Component title
  ) {
    super(menu, playerInventory, title);
    this.imageWidth = GUI_W;
    this.imageHeight = GUI_H;
    this.inventoryLabelX = FluidExtractionPumpMenu.PLAYER_INV_X;
    this.inventoryLabelY = FluidExtractionPumpMenu.PLAYER_INV_Y - 11;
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
      isHovering(
        ENERGY_BAR_X - 1,
        ENERGY_BAR_Y - 1,
        ENERGY_BAR_W + 2,
        ENERGY_BAR_H + 2,
        mouseX,
        mouseY
      )
    ) {
      List<Component> lines = List.of(
        Component.literal(energyText()),
        Component.translatable(
          "gui.coraconic.fluid_extraction_pump.tooltip.energy_rate",
          EnergyFormat.abbreviate(this.menu.getEffectiveEnergyPerTick()),
          this.menu.getEffectiveFluidPerTick()
        ).withStyle(ChatFormatting.GRAY)
      );
      graphics.renderComponentTooltip(this.font, lines, mouseX, mouseY);
    } else if (
      isHovering(
        FLUID_BAR_X,
        FLUID_BAR_Y,
        FLUID_BAR_W,
        FLUID_BAR_H,
        mouseX,
        mouseY
      )
    ) {
      FluidStack fluid = this.menu.getFluid();
      Component fluidName = fluid.isEmpty()
        ? Component.translatable("gui.coraconic.fluid_storage_unit.empty")
        : fluid.getHoverName();
      Component amountLine = Component.translatable(
        "gui.coraconic.fluid_storage_unit.amount",
        formatFull(this.menu.getFluidAmount()),
        formatFull(this.menu.getFluidCapacity())
      ).withStyle(ChatFormatting.GRAY);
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

    // 1. 左侧能量缓存条
    int ex = this.leftPos + ENERGY_BAR_X;
    int ey = this.topPos + ENERGY_BAR_Y;
    long energyCap = this.menu.getEnergyCapacity();
    double energyRatio = energyCap <= 0L
      ? 0.0D
      : Mth.clamp(
          (double) this.menu.getEnergy() / (double) energyCap,
          0.0D,
          1.0D
        );
    int energyFilled = (int) Math.round(ENERGY_BAR_H * energyRatio);
    if (energyFilled > 0) {
      graphics.fill(
        ex,
        ey + ENERGY_BAR_H - energyFilled,
        ex + ENERGY_BAR_W,
        ey + ENERGY_BAR_H,
        ENERGY_COLOR
      );
    }

    // 2. 中央 96 B 流体储罐观察窗（右侧以流体单元同款蓝色管路直连流体输出槽）
    renderFluidTank(graphics);

    RenderSystem.disableBlend();
  }

  private void renderFluidTank(GuiGraphics graphics) {
    FluidStack fluid = this.menu.getFluid();
    int amount = this.menu.getFluidAmount();
    int capacity = this.menu.getFluidCapacity();
    if (fluid.isEmpty() || amount <= 0 || capacity <= 0) {
      return;
    }

    double ratio = Mth.clamp((double) amount / (double) capacity, 0.0D, 1.0D);
    int innerHeight = FLUID_BAR_H - 2;
    int filled = Math.max(1, (int) Math.round(innerHeight * ratio));

    IClientFluidTypeExtensions ext = IClientFluidTypeExtensions.of(
      fluid.getFluid()
    );
    ResourceLocation still = ext.getStillTexture(fluid);
    if (still == null) {
      return;
    }
    TextureAtlasSprite sprite = Minecraft.getInstance()
      .getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
      .apply(still);

    int x0 = this.leftPos + FLUID_BAR_X + 1;
    int x1 = this.leftPos + FLUID_BAR_X + FLUID_BAR_W - 1;
    int y1 = this.topPos + FLUID_BAR_Y + FLUID_BAR_H - 1;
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

    // 储罐刻度线覆盖在液面上便于读数
    for (int i = 1; i <= 3; i++) {
      int tickY = this.topPos + FLUID_BAR_Y + (FLUID_BAR_H * i) / 4;
      int len = (i == 2) ? 9 : 6;
      graphics.fill(x0, tickY, x0 + len, tickY + 1, 0xAA3A3A3A);
      graphics.fill(x1 - len, tickY, x1, tickY + 1, 0xAA3A3A3A);
    }
  }

  @Override
  protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
    graphics.drawString(this.font, this.title, 8, 6, 0x404040, false);
    graphics.drawString(
      this.font,
      this.playerInventoryTitle,
      this.inventoryLabelX,
      this.inventoryLabelY,
      0x404040,
      false
    );

    // 储罐下方显示简洁液量
    String amt = fluidAmountShort();
    int amtX = FLUID_BAR_X + (FLUID_BAR_W - this.font.width(amt)) / 2;
    graphics.drawString(this.font, amt, amtX, 79, 0x404040, false);

    // 右侧显示状态文本
    Component status = statusComponent(this.menu.getStatusCode());
    int statusColor = statusColor(this.menu.getStatusCode());
    int statusX = 136 - this.font.width(status) / 2;
    graphics.drawString(
      this.font,
      status,
      Math.max(106, Math.min(168 - this.font.width(status), statusX)),
      75,
      statusColor,
      false
    );
  }

  private String energyText() {
    long energy = this.menu.getEnergy();
    long capacity = this.menu.getEnergyCapacity();
    if (Screen.hasShiftDown()) {
      return EnergyFormat.detail(energy) + " / " + EnergyFormat.detail(capacity);
    }
    return (
      EnergyFormat.abbreviate(energy) +
      " / " +
      EnergyFormat.abbreviate(capacity)
    );
  }

  private String fluidAmountShort() {
    int amount = this.menu.getFluidAmount();
    int capacity = this.menu.getFluidCapacity();
    if (Screen.hasShiftDown()) {
      return formatFull(amount) + "/" + formatFull(capacity);
    }
    return String.format(
      Locale.ROOT,
      "%.1f / %.0f B",
      amount / 1000.0D,
      capacity / 1000.0D
    );
  }

  private static String formatFull(int value) {
    return NumberFormat.getIntegerInstance(Locale.US).format(value);
  }

  private static Component statusComponent(int statusCode) {
    return switch (statusCode) {
      case FluidExtractionPumpBlockEntity.STATUS_PUMPING -> Component.translatable(
        "gui.coraconic.fluid_extraction_pump.status.pumping"
      );
      case FluidExtractionPumpBlockEntity.STATUS_NO_ENERGY -> Component.translatable(
        "gui.coraconic.fluid_extraction_pump.status.no_energy"
      );
      case FluidExtractionPumpBlockEntity.STATUS_TANK_FULL -> Component.translatable(
        "gui.coraconic.fluid_extraction_pump.status.tank_full"
      );
      case FluidExtractionPumpBlockEntity.STATUS_FLUID_MISMATCH -> Component.translatable(
        "gui.coraconic.fluid_extraction_pump.status.fluid_mismatch"
      );
      default -> Component.translatable(
        "gui.coraconic.fluid_extraction_pump.status.idle"
      );
    };
  }

  private static int statusColor(int statusCode) {
    return switch (statusCode) {
      case FluidExtractionPumpBlockEntity.STATUS_PUMPING -> 0x267A3F;
      case FluidExtractionPumpBlockEntity.STATUS_NO_ENERGY -> 0xB33A3A;
      case FluidExtractionPumpBlockEntity.STATUS_TANK_FULL -> 0xB37A20;
      case FluidExtractionPumpBlockEntity.STATUS_FLUID_MISMATCH -> 0x9A3B9A;
      default -> 0x555555;
    };
  }
}
