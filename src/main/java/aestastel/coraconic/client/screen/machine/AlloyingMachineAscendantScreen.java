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
import aestastel.coraconic.common.energy.EnergyFormat;
import aestastel.coraconic.common.menu.AlloyingMachineAscendantMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;

/**
 * 合金仪 Ascendant 的客户端界面。
 *
 * <p>显示三条独立生产线、共享放电槽、能量缓存和三个独立进度条。
 *
 * <p>Client screen for Alloying Machine Ascendant. It shows three independent
 * production lines, the shared discharge slot, the energy buffer, and three
 * separate progress bars.
 */
public class AlloyingMachineAscendantScreen
  extends EnergyConfigurableScreen<AlloyingMachineAscendantMenu>
{

  private static final ResourceLocation ENHANCED_TEXTURE =
    ResourceLocation.fromNamespaceAndPath(
      CoraconicTech.MODID,
      "textures/gui/alloying_furnace_enhanced.png"
    );
  private static final ResourceLocation ASCENDANT_TEXTURE =
    ResourceLocation.fromNamespaceAndPath(
      CoraconicTech.MODID,
      "textures/gui/alloying_furnace_ascendant.png"
    );
  private static final ResourceLocation SUPERIOR_TEXTURE =
    ResourceLocation.fromNamespaceAndPath(
      CoraconicTech.MODID,
      "textures/gui/alloying_furnace_superior.png"
    );

  private static final int BAR_X = 149;
  private static final int BAR_WIDTH = 14;
  private static final int BAR_HEIGHT = 54;
  private static final int ENERGY_COLOR = 0x9A4FD784;

  private static final ResourceLocation BURN_PROGRESS_SPRITE =
    ResourceLocation.withDefaultNamespace("container/furnace/burn_progress");
  private static final int PROGRESS_X = 86;
  private static final int PROGRESS_START_Y = 19;
  private static final int ENHANCED_LINE_SPACING = 28;
  private static final int MULTI_COMPACT_LINE_SPACING = 23;
  private static final int PROGRESS_WIDTH = 24;
  private static final int PROGRESS_HEIGHT = 16;

  private final ResourceLocation texture;
  private final int barY;
  private final int progressLineSpacing;

  public AlloyingMachineAscendantScreen(
    AlloyingMachineAscendantMenu menu,
    Inventory playerInventory,
    Component title
  ) {
    super(menu, playerInventory, title);
    int lineCount = menu.getLineCount();
    boolean fiveOrMore = lineCount >= 5;
    boolean sevenOrMore = lineCount >= 7;
    this.texture = sevenOrMore
      ? SUPERIOR_TEXTURE
      : (fiveOrMore ? ASCENDANT_TEXTURE : ENHANCED_TEXTURE);
    this.barY = sevenOrMore ? 59 : (fiveOrMore ? 36 : 17);
    this.progressLineSpacing = fiveOrMore
      ? MULTI_COMPACT_LINE_SPACING
      : ENHANCED_LINE_SPACING;
    this.imageWidth = 176;
    this.imageHeight = sevenOrMore ? 276 : (fiveOrMore ? 230 : 192);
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

    if (isHovering(BAR_X, this.barY, BAR_WIDTH, BAR_HEIGHT, mouseX, mouseY)) {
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

    int energyX = this.leftPos + BAR_X;
    int energyY = this.topPos + this.barY;
    long capacity = menu.getCapacity();
    double energyRatio = capacity <= 0L
      ? 0.0D
      : Mth.clamp(
          (double) menu.getEnergy() / (double) capacity,
          0.0D,
          1.0D
        );
    int energyFilled = (int) Math.round(
      (BAR_HEIGHT - 2) * energyRatio
    );
    if (energyFilled > 0) {
      graphics.fill(
        energyX,
        energyY + BAR_HEIGHT - 2 - energyFilled,
        energyX + BAR_WIDTH,
        energyY + BAR_HEIGHT,
        ENERGY_COLOR
      );
    }

    for (
      int lineIndex = 0;
      lineIndex < menu.getLineCount();
      lineIndex++
    ) {
      int progressX = this.leftPos + PROGRESS_X;
      int progressY =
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
          progressX,
          progressY,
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
