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
import aestastel.coraconic.common.energy.EnergyFormat;
import aestastel.coraconic.common.menu.SolidLiquefierMenu;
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
import org.jetbrains.annotations.Nullable;

/**
 * 固体液化机客户端界面：
 * 初始 1 线采用紧凑水平布局，强化/跃升/卓越 3/5/7 线采用竖直列布局
 * （物品输入槽 → 进度箭头 → 流体缓存槽 → 流体输出容器槽）。
 */
public class SolidLiquefierScreen
  extends EnergyConfigurableScreen<SolidLiquefierMenu>
{

  private static final ResourceLocation BURN_PROGRESS_SPRITE =
    ResourceLocation.withDefaultNamespace("container/furnace/burn_progress");
  private static final int PROGRESS_WIDTH = 24;
  private static final int PROGRESS_HEIGHT = 16;

  @Nullable
  private final VerticalMultiLineLayout verticalLayout;

  public SolidLiquefierScreen(
    SolidLiquefierMenu menu,
    Inventory playerInventory,
    Component title
  ) {
    super(menu, playerInventory, title);
    this.verticalLayout = menu.getVerticalLayout();
    if (this.verticalLayout != null) {
      this.imageWidth = this.verticalLayout.guiWidth();
      this.imageHeight = this.verticalLayout.guiHeight();
      this.inventoryLabelX = this.verticalLayout.inventoryLabelX();
      this.inventoryLabelY = this.verticalLayout.inventoryLabelY();
    } else {
      this.imageWidth = SolidLiquefierMenu.IMAGE_WIDTH;
      this.imageHeight = SolidLiquefierMenu.IMAGE_HEIGHT_PRIMITIVE;
      this.inventoryLabelY = this.imageHeight - 94;
    }
  }

  private int verticalArrowY() {
    return (
      this.verticalLayout.inputOuterY(0) +
      VerticalMultiLineLayout.SLOT_OUTER +
      2
    );
  }

  private int verticalTankOuterY() {
    return verticalArrowY() + VerticalMultiLineLayout.ARROW_H + 2;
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

    int threads = this.menu.getThreadCount();
    if (this.verticalLayout != null) {
      if (
        isHovering(
          this.verticalLayout.energyBarInnerX(),
          this.verticalLayout.energyBarInnerY(),
          VerticalMultiLineLayout.ENERGY_BAR_INNER_W,
          VerticalMultiLineLayout.ENERGY_BAR_INNER_H,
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

      int tankInnerY = verticalTankOuterY() + 1;
      int tankInnerW = VerticalMultiLineLayout.FLUID_TANK_OUTER_W - 2;
      int tankInnerH = this.verticalLayout.fluidTankOuterH() - 2;
      for (int i = 0; i < threads; i++) {
        int tankInnerX = this.verticalLayout.colOuterX(i) + 1;
        if (
          isHovering(tankInnerX, tankInnerY, tankInnerW, tankInnerH, mouseX, mouseY)
        ) {
          renderFluidTooltip(graphics, i, mouseX, mouseY);
          break;
        }
      }
    } else {
      if (
        isHovering(
          SolidLiquefierMenu.ENERGY_BAR_INNER_X,
          SolidLiquefierMenu.ENERGY_BAR_INNER_Y,
          SolidLiquefierMenu.ENERGY_BAR_W,
          SolidLiquefierMenu.ENERGY_BAR_H,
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
          SolidLiquefierMenu.TANK_X,
          SolidLiquefierMenu.PRIMITIVE_ROW_Y,
          SolidLiquefierMenu.TANK_W,
          SolidLiquefierMenu.TANK_H,
          mouseX,
          mouseY
        )
      ) {
        renderFluidTooltip(graphics, 0, mouseX, mouseY);
      }
    }

    renderFaceConfigPanel(graphics, mouseX, mouseY);
  }

  private void renderFluidTooltip(
    GuiGraphics graphics,
    int lineIndex,
    int mouseX,
    int mouseY
  ) {
    FluidStack fluid = this.menu.getFluidInLine(lineIndex);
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
    int threads = this.menu.getThreadCount();
    int capacity = this.menu.getTankCapacity();

    VanillaGuiWidgets.drawRoundedWindow(
      graphics,
      x,
      y,
      this.imageWidth,
      this.imageHeight
    );

    if (this.verticalLayout != null) {
      int tankOuterW = VerticalMultiLineLayout.FLUID_TANK_OUTER_W;
      int tankOuterH = this.verticalLayout.fluidTankOuterH();
      int arrowY = y + verticalArrowY();
      int tankY = y + verticalTankOuterY();

      for (int i = 0; i < threads; i++) {
        int colX = x + this.verticalLayout.colOuterX(i);

        // 固体物品输入槽（蓝色分类标志边）
        VanillaGuiWidgets.drawStyledSlot(
          graphics,
          colX,
          y + this.verticalLayout.inputOuterY(0),
          SlotStyle.ITEM_INPUT
        );

        // 向下进度箭头
        int maxProg = this.menu.getLineMaxProgress(i);
        double ratio = maxProg <= 0
          ? 0.0D
          : Mth.clamp(
              (double) this.menu.getLineProgress(i) / (double) maxProg,
              0.0D,
              1.0D
            );
        VanillaGuiWidgets.drawDownProgressArrow(
          graphics,
          x + this.verticalLayout.arrowX(i),
          arrowY,
          ratio
        );

        // 竖直内凹流体缓存槽（18x28）
        drawFluidTankFrame(graphics, colX, tankY, tankOuterW, tankOuterH);
        renderFluidTankVertical(
          graphics,
          colX + 1,
          tankY + 1,
          tankOuterW - 2,
          tankOuterH - 2,
          this.menu.getFluidInLine(i),
          capacity
        );

        // 流体输出容器槽（橙色分类标志边）
        VanillaGuiWidgets.drawStyledSlot(
          graphics,
          colX,
          y + this.verticalLayout.outputOuterY(),
          SlotStyle.FLUID_OUTPUT
        );
      }

      long eCap = this.menu.getCapacity();
      double eRatio = eCap <= 0L
        ? 0.0D
        : Mth.clamp((double) this.menu.getEnergy() / (double) eCap, 0.0D, 1.0D);
      VanillaGuiWidgets.drawVerticalEnergyBar(
        graphics,
        x + this.verticalLayout.energyBarOuterX(),
        y + this.verticalLayout.energyBarOuterY(),
        VerticalMultiLineLayout.ENERGY_BAR_OUTER_W,
        VerticalMultiLineLayout.ENERGY_BAR_OUTER_H,
        eRatio,
        true
      );
      VanillaGuiWidgets.drawStyledSlot(
        graphics,
        x + this.verticalLayout.energySlotOuterX(),
        y + this.verticalLayout.energySlotOuterY(),
        SlotStyle.ENERGY_INPUT
      );

      for (int row = 0; row < 3; row++) {
        int slotY = y + this.verticalLayout.playerInventoryOuterY(row);
        for (int col = 0; col < 9; col++) {
          VanillaGuiWidgets.drawStyledSlot(
            graphics,
            x + this.verticalLayout.inventoryOuterX(col),
            slotY,
            SlotStyle.PLAIN
          );
        }
      }
      int hotbarY = y + this.verticalLayout.hotbarOuterY();
      for (int col = 0; col < 9; col++) {
        VanillaGuiWidgets.drawStyledSlot(
          graphics,
          x + this.verticalLayout.inventoryOuterX(col),
          hotbarY,
          SlotStyle.PLAIN
        );
      }
      return;
    }

    // 初始 1 线：全组件遵循 AGENTS.md §4 规范绘制
    int rowOuterY = y + SolidLiquefierMenu.PRIMITIVE_ROW_Y - 1;
    VanillaGuiWidgets.drawStyledSlot(
      graphics,
      x + SolidLiquefierMenu.INPUT_SLOT_X - 1,
      rowOuterY,
      SlotStyle.ITEM_INPUT
    );

    int arrowX = x + SolidLiquefierMenu.ARROW_X;
    int arrowY = y + SolidLiquefierMenu.PRIMITIVE_ROW_Y;
    drawHorizontalArrowBackground(graphics, arrowX, arrowY);
    int maxProg = this.menu.getLineMaxProgress(0);
    if (maxProg > 0) {
      double ratio = Mth.clamp(
        (double) this.menu.getLineProgress(0) / (double) maxProg,
        0.0D,
        1.0D
      );
      int progressFilled = (int) Math.round(PROGRESS_WIDTH * ratio);
      if (progressFilled > 0) {
        graphics.blitSprite(
          BURN_PROGRESS_SPRITE,
          PROGRESS_WIDTH,
          PROGRESS_HEIGHT,
          0,
          0,
          arrowX,
          arrowY,
          progressFilled,
          PROGRESS_HEIGHT
        );
      }
    }

    drawFluidTankFrame(
      graphics,
      x + SolidLiquefierMenu.TANK_X - 1,
      rowOuterY,
      SolidLiquefierMenu.TANK_W + 2,
      SolidLiquefierMenu.TANK_H + 2
    );
    renderFluidTankHorizontal(
      graphics,
      x + SolidLiquefierMenu.TANK_X,
      y + SolidLiquefierMenu.PRIMITIVE_ROW_Y,
      SolidLiquefierMenu.TANK_W,
      SolidLiquefierMenu.TANK_H,
      this.menu.getFluidInLine(0),
      capacity
    );

    VanillaGuiWidgets.drawStyledSlot(
      graphics,
      x + SolidLiquefierMenu.FLUID_OUTPUT_SLOT_X - 1,
      rowOuterY,
      SlotStyle.FLUID_OUTPUT
    );

    long eCap = this.menu.getCapacity();
    double eRatio = eCap <= 0L
      ? 0.0D
      : Mth.clamp((double) this.menu.getEnergy() / (double) eCap, 0.0D, 1.0D);
    VanillaGuiWidgets.drawVerticalEnergyBar(
      graphics,
      x + SolidLiquefierMenu.ENERGY_BAR_OUTER_X,
      y + SolidLiquefierMenu.ENERGY_BAR_OUTER_Y,
      VerticalMultiLineLayout.ENERGY_BAR_OUTER_W,
      VerticalMultiLineLayout.ENERGY_BAR_OUTER_H,
      eRatio,
      true
    );
    VanillaGuiWidgets.drawStyledSlot(
      graphics,
      x + SolidLiquefierMenu.ENERGY_SLOT_X - 1,
      y + SolidLiquefierMenu.ENERGY_SLOT_Y - 1,
      SlotStyle.ENERGY_INPUT
    );

    for (int row = 0; row < 3; row++) {
      int slotY = y + SolidLiquefierMenu.PRIMITIVE_PLAYER_INV_Y - 1 + row * 18;
      for (int col = 0; col < 9; col++) {
        VanillaGuiWidgets.drawStyledSlot(
          graphics,
          x + 7 + col * 18,
          slotY,
          SlotStyle.PLAIN
        );
      }
    }
    int hotbarY = y + SolidLiquefierMenu.PRIMITIVE_HOTBAR_Y - 1;
    for (int col = 0; col < 9; col++) {
      VanillaGuiWidgets.drawStyledSlot(
        graphics,
        x + 7 + col * 18,
        hotbarY,
        SlotStyle.PLAIN
      );
    }
  }

  private void drawHorizontalArrowBackground(
    GuiGraphics graphics,
    int x,
    int y
  ) {
    // 经典 24×16 向右凹槽箭身底色（对齐原版 container/furnace/burn_progress 轮廓）
    int bg = 0xFF8B8B8B;
    graphics.fill(x, y + 5, x + 15, y + 11, bg);
    for (int i = 0; i < 8; i++) {
      graphics.fill(x + 15 + i, y + i, x + 16 + i, y + 16 - i, bg);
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
          graphics.blit(x, drawY, 0, width, drawH, sprite);
        }
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.disableBlend();
      }
    }
    for (int i = 1; i <= 3; i++) {
      int ty = y + Math.round(height * i / 4.0F);
      int len = i == 2 ? 4 : 2;
      graphics.fill(x, ty, x + len, ty + 1, 0xFF373737);
    }
  }

  private void renderFluidTankHorizontal(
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
      int filledW = Math.max(1, (int) Math.round(width * ratio));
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
        int xRight = x + filledW;
        int drawX = x;
        while (drawX < xRight) {
          int drawW = Math.min(16, xRight - drawX);
          graphics.blit(drawX, y, 0, drawW, height, sprite);
          drawX += drawW;
        }
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.disableBlend();
      }
    }
    for (int i = 1; i <= 3; i++) {
      int tx = x + Math.round(width * i / 4.0F);
      int len = i == 2 ? 4 : 2;
      graphics.fill(tx, y, tx + 1, y + len, 0xFF373737);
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
}
