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
import aestastel.coraconic.common.energy.EnergyFormat;
import aestastel.coraconic.common.machine.MultiLineMachineKind;
import aestastel.coraconic.common.menu.MultiLineProcessingMachineMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;

/**
 * 通用多线程工作机器界面（支持 3 线跃升与 5 线卓越的 1/2/5 输入槽水平布局）。
 *
 * <p>Generic client screen for multi-line processing machines across Ascendant
 * (3-line) and Superior (5-line) tiers.
 */
public class MultiLineProcessingMachineScreen
  extends EnergyConfigurableScreen<MultiLineProcessingMachineMenu>
{

  private static final int BAR_Y = 17;
  private static final int BAR_WIDTH = 14;
  private static final int ASCENDANT_BAR_HEIGHT = 54;
  private static final int SUPERIOR_BAR_HEIGHT = 90;
  private static final int ENERGY_COLOR = 0x9A4FD784;

  private static final ResourceLocation BURN_PROGRESS_SPRITE =
    ResourceLocation.withDefaultNamespace("container/furnace/burn_progress");
  private static final int PROGRESS_START_Y = 19;
  private static final int ASCENDANT_LINE_SPACING = 28;
  private static final int SUPERIOR_LINE_SPACING = 23;
  private static final int PROGRESS_WIDTH = 24;
  private static final int PROGRESS_HEIGHT = 16;

  private final ResourceLocation texture;
  private final int barX;
  private final int barHeight;
  private final int progressX;
  private final int progressLineSpacing;

  public MultiLineProcessingMachineScreen(
    MultiLineProcessingMachineMenu menu,
    Inventory playerInventory,
    Component title
  ) {
    super(menu, playerInventory, title);
    MultiLineMachineKind kind = menu.getKind();
    int lineCount = menu.getLineCount();
    boolean superior = lineCount >= 5;
    this.texture = kind.texture(lineCount);
    this.barX = kind.energyBarX();
    this.barHeight = superior ? SUPERIOR_BAR_HEIGHT : ASCENDANT_BAR_HEIGHT;
    this.progressX = kind.arrowX();
    this.progressLineSpacing = superior
      ? SUPERIOR_LINE_SPACING
      : ASCENDANT_LINE_SPACING;
    this.imageWidth = kind.guiWidth();
    this.imageHeight = superior ? 230 : 192;
    this.inventoryLabelX = kind.inventoryStartX();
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
      isHovering(this.barX, BAR_Y, BAR_WIDTH, this.barHeight, mouseX, mouseY)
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
    graphics.blit(
      this.texture,
      this.leftPos,
      this.topPos,
      0f,
      0f,
      this.imageWidth,
      this.imageHeight,
      this.imageWidth,
      this.imageHeight
    );

    int energyX = this.leftPos + this.barX;
    int energyY = this.topPos + BAR_Y;
    long capacity = menu.getCapacity();
    double energyRatio = capacity <= 0L
      ? 0.0D
      : Mth.clamp(
          (double) menu.getEnergy() / (double) capacity,
          0.0D,
          1.0D
        );
    int energyFilled = (int) Math.round(
      (this.barHeight - 2) * energyRatio
    );
    if (energyFilled > 0) {
      graphics.fill(
        energyX,
        energyY + this.barHeight - 2 - energyFilled,
        energyX + BAR_WIDTH,
        energyY + this.barHeight,
        ENERGY_COLOR
      );
    }

    for (
      int lineIndex = 0;
      lineIndex < menu.getLineCount();
      lineIndex++
    ) {
      int progressScreenX = this.leftPos + this.progressX;
      int progressScreenY =
        this.topPos +
        PROGRESS_START_Y +
        lineIndex * this.progressLineSpacing;
      int maxProgress = menu.getMaxProgress(lineIndex);
      double progressRatio = maxProgress <= 0
        ? 0.0D
        : Mth.clamp(
            (double) menu.getProgress(lineIndex) / (double) maxProgress,
            0.0D,
            1.0D
          );
      int progressFilled = (int) Math.round(
        PROGRESS_WIDTH * progressRatio
      );
      if (progressFilled > 0) {
        graphics.blitSprite(
          BURN_PROGRESS_SPRITE,
          PROGRESS_WIDTH,
          PROGRESS_HEIGHT,
          0,
          0,
          progressScreenX,
          progressScreenY,
          progressFilled,
          PROGRESS_HEIGHT
        );
      }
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
