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
import aestastel.coraconic.common.menu.AlloyingMachineAscendantMenu;
import aestastel.coraconic.common.menu.VerticalMultiLineLayout;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;

/**
 * 合金仪多线程（强化 3 线 / 跃升 5 线 / 卓越 7 线）客户端界面，采用竖直线程列布局。
 */
public class AlloyingMachineAscendantScreen
  extends EnergyConfigurableScreen<AlloyingMachineAscendantMenu>
{

  private final VerticalMultiLineLayout layout;

  public AlloyingMachineAscendantScreen(
    AlloyingMachineAscendantMenu menu,
    Inventory playerInventory,
    Component title
  ) {
    super(menu, playerInventory, title);
    this.layout = menu.getLayout();
    this.imageWidth = this.layout.guiWidth();
    this.imageHeight = this.layout.guiHeight();
    this.inventoryLabelX = this.layout.inventoryLabelX();
    this.inventoryLabelY = this.layout.inventoryLabelY();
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
        this.layout.energyBarInnerX(),
        this.layout.energyBarInnerY(),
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

    renderFaceConfigPanel(graphics, mouseX, mouseY);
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

    for (int lineIndex = 0; lineIndex < this.layout.lineCount(); lineIndex++) {
      int colX = x + this.layout.colOuterX(lineIndex);
      for (int i = 0; i < 3; i++) {
        VanillaGuiWidgets.drawStyledSlot(
          graphics,
          colX,
          y + this.layout.inputOuterY(i),
          SlotStyle.ITEM_INPUT
        );
      }

      int maxProgress = menu.getMaxProgress(lineIndex);
      double progressRatio = maxProgress <= 0
        ? 0.0D
        : Mth.clamp(
            (double) menu.getProgress(lineIndex) / (double) maxProgress,
            0.0D,
            1.0D
          );
      VanillaGuiWidgets.drawDownProgressArrow(
        graphics,
        x + this.layout.arrowX(lineIndex),
        y + this.layout.arrowY(),
        progressRatio
      );

      VanillaGuiWidgets.drawStyledSlot(
        graphics,
        colX,
        y + this.layout.outputOuterY(),
        SlotStyle.ITEM_OUTPUT
      );
    }

    long capacity = menu.getCapacity();
    double energyRatio = capacity <= 0L
      ? 0.0D
      : Mth.clamp((double) menu.getEnergy() / (double) capacity, 0.0D, 1.0D);
    VanillaGuiWidgets.drawVerticalEnergyBar(
      graphics,
      x + this.layout.energyBarOuterX(),
      y + this.layout.energyBarOuterY(),
      VerticalMultiLineLayout.ENERGY_BAR_OUTER_W,
      VerticalMultiLineLayout.ENERGY_BAR_OUTER_H,
      energyRatio,
      true
    );
    VanillaGuiWidgets.drawStyledSlot(
      graphics,
      x + this.layout.energySlotOuterX(),
      y + this.layout.energySlotOuterY(),
      SlotStyle.ENERGY_INPUT
    );

    for (int row = 0; row < 3; row++) {
      int slotY = y + this.layout.playerInventoryOuterY(row);
      for (int col = 0; col < 9; col++) {
        VanillaGuiWidgets.drawStyledSlot(
          graphics,
          x + this.layout.inventoryOuterX(col),
          slotY,
          SlotStyle.PLAIN
        );
      }
    }
    int hotbarY = y + this.layout.hotbarOuterY();
    for (int col = 0; col < 9; col++) {
      VanillaGuiWidgets.drawStyledSlot(
        graphics,
        x + this.layout.inventoryOuterX(col),
        hotbarY,
        SlotStyle.PLAIN
      );
    }
  }

  private String energyText() {
    long energy = menu.getEnergy();
    long capacity = menu.getCapacity();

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
}
