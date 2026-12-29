/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.menu;

/**
 * 多线程工作机器竖直列布局计算器（服务端菜单与客户端界面共用，保证坐标零偏差）。
 *
 * <p>每个线程占一列（从上到下依次为输入槽[+竖直液槽] → 向下进度箭头 → 输出槽），
 * 多线程水平并排；当 7 线程超出 176px 时自动加宽至 200px 并将玩家背包水平居中。
 */
public record VerticalMultiLineLayout(
  int lineCount,
  int inputsPerLine,
  boolean hasFluidTank,
  int guiWidth,
  int guiHeight,
  int firstColOuterX,
  int colPitch,
  int inputStartOuterY,
  int fluidTankOuterY,
  int fluidTankOuterH,
  int arrowY,
  int outputOuterY,
  int energyBarOuterX,
  int energyBarOuterY,
  int energySlotOuterX,
  int energySlotOuterY,
  int inventoryStartX,
  int inventoryLabelY,
  int playerInventoryY,
  int hotbarY
) {
  public static final int SLOT_OUTER = 18;
  public static final int COL_PITCH_DEFAULT = 22;
  public static final int ARROW_W = 16;
  public static final int ARROW_H = 14;
  public static final int ENERGY_BAR_OUTER_W = 18;
  public static final int ENERGY_BAR_OUTER_H = 58;
  public static final int ENERGY_BAR_INNER_W = 14;
  public static final int ENERGY_BAR_INNER_H = 54;
  public static final int FLUID_TANK_OUTER_W = 18;
  public static final int FLUID_TANK_OUTER_H = 28;
  private static final int WORK_TOP_Y = 18;
  private static final int ENERGY_ASSEMBLY_H = ENERGY_BAR_OUTER_H + 2 + SLOT_OUTER; // 78

  public static VerticalMultiLineLayout compute(
    int lineCount,
    int inputsPerLine,
    boolean hasFluidTank
  ) {
    int lines = Math.max(1, lineCount);
    int inputs = Math.max(1, inputsPerLine);
    int colPitch = COL_PITCH_DEFAULT;
    int threadsSpanW = (lines - 1) * colPitch + SLOT_OUTER;

    int rawWidth = threadsSpanW + 46; // 10 left + 10 gap + 18 energy + 8 right
    int guiWidth = Math.max(176, ((rawWidth + 3) / 4) * 4);
    int energyBarOuterX = guiWidth - 26;
    int energySlotOuterX = energyBarOuterX;

    int workZoneW = (energyBarOuterX - 10) - 10;
    int firstColOuterX = 10 + Math.max(0, (workZoneW - threadsSpanW) / 2);

    int inputBlockH = inputs * SLOT_OUTER;
    int tankOuterY;
    int tankOuterH;
    int rawArrowY;
    int rawOutputOuterY;
    if (hasFluidTank) {
      tankOuterY = WORK_TOP_Y + inputBlockH + 2;
      tankOuterH = FLUID_TANK_OUTER_H;
      rawArrowY = tankOuterY + tankOuterH + 2;
      rawOutputOuterY = rawArrowY + ARROW_H + 2;
    } else {
      tankOuterY = 0;
      tankOuterH = 0;
      rawArrowY = WORK_TOP_Y + inputBlockH + 3;
      rawOutputOuterY = rawArrowY + ARROW_H + 3;
    }

    int threadColH = (rawOutputOuterY + SLOT_OUTER) - WORK_TOP_Y;
    int workAreaH = Math.max(threadColH, ENERGY_ASSEMBLY_H);
    int threadOffsetY = (workAreaH - threadColH) / 2;

    int inputStartOuterY = WORK_TOP_Y + threadOffsetY;
    int adjustedTankOuterY = hasFluidTank ? (tankOuterY + threadOffsetY) : 0;
    int arrowY = rawArrowY + threadOffsetY;
    int outputOuterY = rawOutputOuterY + threadOffsetY;

    int energyBarOuterY = WORK_TOP_Y + (workAreaH - ENERGY_ASSEMBLY_H) / 2;
    int energySlotOuterY = energyBarOuterY + ENERGY_BAR_OUTER_H + 2;

    int inventoryLabelY = WORK_TOP_Y + workAreaH + 6;
    int playerInventoryY = inventoryLabelY + 12;
    int hotbarY = playerInventoryY + 58;
    int guiHeight = hotbarY + SLOT_OUTER + 6;
    int inventoryStartX = (guiWidth - 162) / 2;

    return new VerticalMultiLineLayout(
      lines,
      inputs,
      hasFluidTank,
      guiWidth,
      guiHeight,
      firstColOuterX,
      colPitch,
      inputStartOuterY,
      adjustedTankOuterY,
      tankOuterH,
      arrowY,
      outputOuterY,
      energyBarOuterX,
      energyBarOuterY,
      energySlotOuterX,
      energySlotOuterY,
      inventoryStartX,
      inventoryLabelY,
      playerInventoryY,
      hotbarY
    );
  }

  public int colOuterX(int lineIndex) {
    return this.firstColOuterX + lineIndex * this.colPitch;
  }

  public int colSlotX(int lineIndex) {
    return colOuterX(lineIndex) + 1;
  }

  public int inputOuterY(int inputIndex) {
    return this.inputStartOuterY + inputIndex * SLOT_OUTER;
  }

  public int inputSlotY(int inputIndex) {
    return inputOuterY(inputIndex) + 1;
  }

  public int outputSlotY() {
    return this.outputOuterY + 1;
  }

  public int arrowX(int lineIndex) {
    return colOuterX(lineIndex) + 1;
  }

  public int energyBarInnerX() {
    return this.energyBarOuterX + 2;
  }

  public int energyBarInnerY() {
    return this.energyBarOuterY + 2;
  }

  public int energySlotX() {
    return this.energySlotOuterX + 1;
  }

  public int energySlotY() {
    return this.energySlotOuterY + 1;
  }

  public int inventoryOuterX(int col) {
    return this.inventoryStartX + col * SLOT_OUTER;
  }

  public int inventorySlotX(int col) {
    return inventoryOuterX(col) + 1;
  }

  public int inventoryLabelX() {
    return this.inventoryStartX + 1;
  }

  public int playerInventoryOuterY(int row) {
    return this.playerInventoryY + row * SLOT_OUTER;
  }

  public int playerInventorySlotY(int row) {
    return playerInventoryOuterY(row) + 1;
  }

  public int hotbarOuterY() {
    return this.hotbarY;
  }

  public int hotbarSlotY() {
    return this.hotbarY + 1;
  }
}
