/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.client.screen.machine;

import aestastel.coraconic.client.screen.widget.EnergyConfigurableScreen;
import aestastel.coraconic.client.screen.widget.VanillaGuiWidgets;
import aestastel.coraconic.client.screen.widget.VanillaGuiWidgets.SlotStyle;
import aestastel.coraconic.common.blockentity.NeutrinoCapturerBlockEntity;
import aestastel.coraconic.common.energy.EnergyFormat;
import aestastel.coraconic.common.menu.NeutrinoCapturerMenu;
import aestastel.coraconic.common.menu.VerticalMultiLineLayout;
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
 * 中微子俘获仪客户端界面（遵循 AGENTS.md §4 原版灰白圆角窗口、分类标志槽与胶囊能量条规范）。
 */
public class NeutrinoCapturerScreen
  extends EnergyConfigurableScreen<NeutrinoCapturerMenu>
{

  public NeutrinoCapturerScreen(
    NeutrinoCapturerMenu menu,
    Inventory playerInventory,
    Component title
  ) {
    super(menu, playerInventory, title);
    this.imageWidth = NeutrinoCapturerMenu.IMAGE_WIDTH;
    this.imageHeight = NeutrinoCapturerMenu.IMAGE_HEIGHT;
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
      isHovering(
        NeutrinoCapturerMenu.ENERGY_BAR_INNER_X,
        NeutrinoCapturerMenu.ENERGY_BAR_INNER_Y,
        NeutrinoCapturerMenu.ENERGY_BAR_W,
        NeutrinoCapturerMenu.ENERGY_BAR_H,
        mouseX,
        mouseY
      )
    ) {
      graphics.renderTooltip(
        this.font,
        Component.literal(energyText()),
        mouseX,
        mouseY
      );
    }

    if (
      isHovering(
        NeutrinoCapturerMenu.TANK_OUTER_X + 1,
        NeutrinoCapturerMenu.TANK_OUTER_Y + 1,
        NeutrinoCapturerMenu.TANK_OUTER_W - 2,
        NeutrinoCapturerMenu.TANK_OUTER_H - 2,
        mouseX,
        mouseY
      )
    ) {
      renderFluidTooltip(graphics, mouseX, mouseY);
    }

    renderFaceConfigPanel(graphics, mouseX, mouseY);
  }

  private void renderFluidTooltip(
    GuiGraphics graphics,
    int mouseX,
    int mouseY
  ) {
    FluidStack fluid = this.menu.getFluid();
    Component name = fluid.isEmpty()
      ? Component.translatable("gui.coraconic.fluid_storage_unit.empty")
      : fluid.getHoverName();
    Component amt = Component.translatable(
      "gui.coraconic.fluid_storage_unit.amount",
      formatFull(fluid.getAmount()),
      formatFull(this.menu.getTankCapacity())
    );
    graphics.renderComponentTooltip(
      this.font,
      List.of(name, amt),
      mouseX,
      mouseY
    );
  }

  @Override
  protected void renderBg(
    GuiGraphics graphics,
    float partialTick,
    int mouseX,
    int mouseY
  ) {
    int x = this.leftPos;
    int y = this.topPos;

    VanillaGuiWidgets.drawRoundedWindow(
      graphics,
      x,
      y,
      this.imageWidth,
      this.imageHeight
    );

    // 左侧：64B 中微子竖直液槽
    int tankX = x + NeutrinoCapturerMenu.TANK_OUTER_X;
    int tankY = y + NeutrinoCapturerMenu.TANK_OUTER_Y;
    int tankW = NeutrinoCapturerMenu.TANK_OUTER_W;
    int tankH = NeutrinoCapturerMenu.TANK_OUTER_H;
    drawFluidTankFrame(graphics, tankX, tankY, tankW, tankH);
    renderFluidTankVertical(
      graphics,
      tankX + 1,
      tankY + 1,
      tankW - 2,
      tankH - 2,
      this.menu.getFluid(),
      this.menu.getTankCapacity()
    );

    // 流体输出容器槽（橙色分类标志边）
    VanillaGuiWidgets.drawStyledSlot(
      graphics,
      x + NeutrinoCapturerMenu.FLUID_OUTPUT_SLOT_X - 1,
      y + NeutrinoCapturerMenu.FLUID_OUTPUT_SLOT_Y - 1,
      SlotStyle.FLUID_OUTPUT
    );

    // 中间信息面板（原版浅凹槽框，展示 Radiation 太阳能数量、产率、耗能与运转脉冲）
    int infoX = x + 43;
    int infoY = y + 20;
    int infoW = 100;
    int infoH = 36;
    graphics.fill(infoX, infoY, infoX + infoW, infoY + infoH, 0xFF373737);
    graphics.fill(infoX + 1, infoY + 1, infoX + infoW - 1, infoY + infoH - 1, 0xFF20282C);

    int solars = this.menu.getActiveRadiationSolars();
    boolean active = this.menu.isWorking();
    int rateMb = active
      ? solars * NeutrinoCapturerBlockEntity.NEUTRINO_PER_SOLAR_PER_TICK
      : 0;
    long powerFe = active
      ? NeutrinoCapturerBlockEntity.ENERGY_PER_WORK_TICK
      : 0L;

    graphics.drawString(
      this.font,
      Component.translatable("gui.coraconic.neutrino_capturer.solars", solars),
      infoX + 5,
      infoY + 4,
      solars > 0 ? 0x7EFFA8 : 0xB8C2CC,
      false
    );
    graphics.drawString(
      this.font,
      Component.translatable("gui.coraconic.neutrino_capturer.rate", rateMb),
      infoX + 5,
      infoY + 14,
      active ? 0xD8FFE6 : 0x909CA6,
      false
    );
    graphics.drawString(
      this.font,
      Component.translatable(
        "gui.coraconic.neutrino_capturer.power",
        formatPowerCompact(powerFe)
      ),
      infoX + 5,
      infoY + 24,
      active ? 0xFFD97D : 0x909CA6,
      false
    );

    // 20t 周期脉冲进度条（位于流体输出槽右侧）
    int barX = x + 66;
    int barY = y + 66;
    int barW = 74;
    int barH = 8;
    graphics.fill(barX, barY, barX + barW, barY + barH, 0xFF373737);
    graphics.fill(barX + 1, barY + 1, barX + barW - 1, barY + barH - 1, 0xFF8B8B8B);
    if (active) {
      int filled = Math.max(
        1,
        Math.round(
          (barW - 2) *
          ((this.menu.getCycleProgress() + 1.0F) /
            NeutrinoCapturerBlockEntity.WORK_CYCLE_TICKS)
        )
      );
      graphics.fill(
        barX + 1,
        barY + 1,
        barX + 1 + filled,
        barY + barH - 1,
        0xFF7EFFA8
      );
    }

    // 右侧：标准竖向胶囊能量条 + 红色能源输入槽
    long eCap = this.menu.getCapacity();
    double eRatio = eCap <= 0L
      ? 0.0D
      : Mth.clamp((double) this.menu.getEnergy() / (double) eCap, 0.0D, 1.0D);
    VanillaGuiWidgets.drawVerticalEnergyBar(
      graphics,
      x + NeutrinoCapturerMenu.ENERGY_BAR_OUTER_X,
      y + NeutrinoCapturerMenu.ENERGY_BAR_OUTER_Y,
      VerticalMultiLineLayout.ENERGY_BAR_OUTER_W,
      VerticalMultiLineLayout.ENERGY_BAR_OUTER_H,
      eRatio,
      true
    );
    VanillaGuiWidgets.drawStyledSlot(
      graphics,
      x + NeutrinoCapturerMenu.ENERGY_SLOT_X - 1,
      y + NeutrinoCapturerMenu.ENERGY_SLOT_Y - 1,
      SlotStyle.ENERGY_INPUT
    );

    // 玩家背包与快捷栏
    for (int row = 0; row < 3; row++) {
      int slotY = y + NeutrinoCapturerMenu.PLAYER_INV_Y - 1 + row * 18;
      for (int col = 0; col < 9; col++) {
        VanillaGuiWidgets.drawStyledSlot(
          graphics,
          x + 7 + col * 18,
          slotY,
          SlotStyle.PLAIN
        );
      }
    }
    int hotbarY = y + NeutrinoCapturerMenu.HOTBAR_Y - 1;
    for (int col = 0; col < 9; col++) {
      VanillaGuiWidgets.drawStyledSlot(
        graphics,
        x + 7 + col * 18,
        hotbarY,
        SlotStyle.PLAIN
      );
    }
  }

  private void drawFluidTankFrame(
    GuiGraphics graphics,
    int x,
    int y,
    int w,
    int h
  ) {
    graphics.fill(x + 1, y + 1, x + w - 1, y + h - 1, 0xFF8B8B8B);
    graphics.fill(x, y, x + w - 1, y + 1, 0xFF373737);
    graphics.fill(x, y + 1, x + 1, y + h - 1, 0xFF373737);
    graphics.fill(x, y + h - 1, x + w, y + h, 0xFFFFFFFF);
    graphics.fill(x + w - 1, y, x + w, y + h - 1, 0xFFFFFFFF);
    graphics.fill(x + w - 1, y, x + w, y + 1, 0xFF8B8B8B);
    graphics.fill(x, y + h - 1, x + 1, y + h, 0xFF8B8B8B);
  }

  private void renderFluidTankVertical(
    GuiGraphics graphics,
    int x,
    int y,
    int width,
    int height,
    FluidStack fluid,
    int capacity
  ) {
    if (!fluid.isEmpty() && capacity > 0) {
      double ratio = Mth.clamp(
        (double) fluid.getAmount() / (double) capacity,
        0.0D,
        1.0D
      );
      int filledH = Math.max(1, (int) Math.round(height * ratio));
      IClientFluidTypeExtensions ext = IClientFluidTypeExtensions.of(
        fluid.getFluid()
      );
      ResourceLocation still = ext.getStillTexture(fluid);
      if (still != null) {
        TextureAtlasSprite sprite = Minecraft.getInstance()
          .getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
          .apply(still);
        int tint = ext.getTintColor(fluid);
        float a = ((tint >>> 24) & 0xFF) / 255.0F;
        float r = ((tint >>> 16) & 0xFF) / 255.0F;
        float g = ((tint >>> 8) & 0xFF) / 255.0F;
        float b = (tint & 0xFF) / 255.0F;
        if (a <= 0.0F) {
          a = 1.0F;
        }
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(r, g, b, a);
        int yTop = y + height - filledH;
        int drawY = y + height;
        while (drawY > yTop) {
          int drawH = Math.min(16, drawY - yTop);
          drawY -= drawH;
          int drawX = x;
          int xEnd = x + width;
          while (drawX < xEnd) {
            int drawW = Math.min(16, xEnd - drawX);
            graphics.blit(drawX, drawY, 0, drawW, drawH, sprite);
            drawX += drawW;
          }
        }
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.disableBlend();
      }
    }
    for (int i = 1; i <= 5; i++) {
      int ty = y + Math.round(height * i / 6.0F);
      int len = i == 3 ? 5 : 3;
      graphics.fill(x, ty, x + len, ty + 1, 0xFF373737);
    }
  }

  private String energyText() {
    long energy = this.menu.getEnergy();
    long capacity = this.menu.getCapacity();
    if (Screen.hasShiftDown()) {
      return (
        EnergyFormat.detail(energy) +
        " / " +
        EnergyFormat.detail(capacity) +
        " FE"
      );
    }
    return (
      EnergyFormat.abbreviate(energy) +
      " / " +
      EnergyFormat.abbreviate(capacity) +
      " FE"
    );
  }

  private static String formatFull(int value) {
    return NumberFormat.getIntegerInstance(Locale.ROOT).format(value);
  }

  private static String formatPowerCompact(long fePerTick) {
    if (fePerTick >= 1_000L && fePerTick % 1_000L == 0L) {
      return (fePerTick / 1_000L) + "k";
    }
    return NumberFormat.getIntegerInstance(Locale.ROOT).format(fePerTick);
  }
}
