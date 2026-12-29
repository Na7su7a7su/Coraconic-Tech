/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.client.screen.widget;

import net.minecraft.client.gui.GuiGraphics;

/**
 * 原版灰白容器窗体通用绘制工具（严格对齐原版 4 格圆角与高光/阴影倒角）。
 */
public final class VanillaGuiWidgets {

  private static final int BLACK = 0xFF000000;
  private static final int WHITE = 0xFFFFFFFF;
  private static final int GREY = 0xFFC6C6C6;
  private static final int DARK = 0xFF555555;
  private static final int SLOT_FILL = 0xFF8B8B8B;
  private static final int CAPSULE_DARK = 0xFF373737;
  private static final int CAPSULE_LIGHT = 0xFFEBEBEB;
  private static final int ENERGY_PIN_LEFT = 0xFF7F0000;
  private static final int ENERGY_PIN_RIGHT = 0xFFFF0000;

  /** 合金炉标准能量条运行时半透明绿色填充（保留底下刻度线可见）。 */
  public static final int ENERGY_FILL_COLOR = 0x9A4FD784;

  /**
   * 绘制 12×12 正方体六面展开图图标（与 I/O 面配置面板内部 3×3 展开布局同款，居中于 18×18 按钮）。
   *
   * <p>展开布局：上(1,0)、左(0,1)、前(1,1)、右(2,1)、下(1,2)、后(2,2)，每格 3×3 像素、间距 1px。
   */
  public static void drawFaceConfigIcon(
    GuiGraphics graphics,
    int x,
    int y,
    boolean highlighted
  ) {
    int border = 0xFF232A32;
    int faceNormal = highlighted ? 0xFFE8EEF5 : 0xFFC8D2DC;
    int faceFront = highlighted ? 0xFF64D8FF : 0xFF29B6F6;
    int faceBack = highlighted ? 0xFFFFC44D : 0xFFECAA4D;

    // 6 faces in exact EnergyFaceConfigPanel net: (col, row)
    int[][] cells = {
      { 1, 0, faceNormal }, // UP
      { 0, 1, faceNormal }, // LEFT
      { 1, 1, faceFront },  // FRONT
      { 2, 1, faceNormal }, // RIGHT
      { 1, 2, faceNormal }, // DOWN
      { 2, 2, faceBack },   // BACK
    };
    int ox = x + 1;
    int oy = y + 1;
    for (int[] cell : cells) {
      int cx = ox + cell[0] * 4;
      int cy = oy + cell[1] * 4;
      // 1px 暗色底框 + 3x3 面块（右下 1px 阴影增强立体感）
      graphics.fill(cx - 1, cy - 1, cx + 3, cy + 3, border);
      graphics.fill(cx, cy, cx + 3, cy + 3, cell[2]);
    }
  }

  /**
   * 绘制 12×12 插件/升级芯片图标（居中于 18×18 正方形侧边按钮）。
   */
  public static void drawUpgradeIcon(
    GuiGraphics graphics,
    int x,
    int y,
    boolean highlighted
  ) {
    int pinCol = highlighted ? 0xFFFFD878 : 0xFFECAA4D;
    int bodyBorder = 0xFF232C36;
    int bodyFill = 0xFF394654;
    int chevron = highlighted ? 0xFFA6FF70 : 0xFF54FB0D;

    // 四周 8 根金手指引脚
    for (int p : new int[] { 4, 7 }) {
      graphics.fill(x + p, y + 1, x + p + 1, y + 3, pinCol);
      graphics.fill(x + p, y + 9, x + p + 1, y + 11, pinCol);
      graphics.fill(x + 1, y + p, x + 3, y + p + 1, pinCol);
      graphics.fill(x + 9, y + p, x + 11, y + p + 1, pinCol);
    }
    // 芯片主体 (6x6)
    graphics.fill(x + 3, y + 3, x + 9, y + 9, bodyBorder);
    graphics.fill(x + 4, y + 4, x + 8, y + 8, bodyFill);
    // 内部向上升级箭头 (^)
    graphics.fill(x + 5, y + 4, x + 7, y + 5, chevron);
    graphics.fill(x + 4, y + 5, x + 8, y + 6, chevron);
    graphics.fill(x + 5, y + 6, x + 7, y + 8, chevron);
  }

  /**
   * 绘制 12×12 线程自动均分图标（上 1 格对下 3 格，中间以对称虚线分流相连，居中于 18×18 按钮）。
   */
  public static void drawAutoBalanceIcon(
    GuiGraphics graphics,
    int x,
    int y,
    boolean enabled,
    boolean hovered
  ) {
    int border = enabled ? 0xFF143C08 : 0xFF232A32;
    int cellCol = enabled
      ? 0xFF54FB0D
      : (hovered ? 0xFFFFFFA0 : 0xFFD8E0E8);
    int dashCol = enabled
      ? 0xFFA6FF70
      : (hovered ? 0xFFFFFFC8 : 0xFFAEB8C4);

    int ox = x + 1;
    int oy = y + 1;
    // 上 1 格 (4,0) + 下 3 格 (0,8), (4,8), (8,8)，每格 3×3
    int[][] boxes = { { 4, 0 }, { 0, 8 }, { 4, 8 }, { 8, 8 } };
    for (int[] b : boxes) {
      int cx = ox + b[0];
      int cy = oy + b[1];
      graphics.fill(cx - 1, cy - 1, cx + 3, cy + 3, border);
      graphics.fill(cx, cy, cx + 3, cy + 3, cellCol);
    }

    // 中间 1 对 3 虚线分流连接：上引点 (5,4) -> 水平虚线 (1,3,5,7,9 @ y=5) -> 下三路引点 (1,5,9 @ y=6)
    graphics.fill(ox + 5, oy + 4, ox + 6, oy + 5, dashCol);
    for (int dx : new int[] { 1, 3, 5, 7, 9 }) {
      graphics.fill(ox + dx, oy + 5, ox + dx + 1, oy + 6, dashCol);
    }
    for (int dx : new int[] { 1, 5, 9 }) {
      graphics.fill(ox + dx, oy + 6, ox + dx + 1, oy + 7, dashCol);
    }
  }

  /**
   * 绘制 16×14 竖直向下进度箭头（用于多线程竖直列布局，底槽 #8B8B8B，进度填充 #FFFFFF）。
   */
  public static void drawDownProgressArrow(
    GuiGraphics graphics,
    int x,
    int y,
    double progressRatio
  ) {
    // 16x14 downward arrow pixel rows (startX, width) relative to (x, y)
    int[] rowStart = { 6, 6, 6, 6, 6, 6, 6, 2, 3, 4, 5, 6, 7, 7 };
    int[] rowWidth = { 4, 4, 4, 4, 4, 4, 4, 12, 10, 8, 6, 4, 2, 2 };
    double clamped = Math.max(0.0D, Math.min(1.0D, progressRatio));
    int filledRows = (int) Math.round(rowStart.length * clamped);
    for (int row = 0; row < rowStart.length; row++) {
      int rx = x + rowStart[row];
      int rw = rowWidth[row];
      int color = row < filledRows ? WHITE : SLOT_FILL;
      graphics.fill(rx, y + row, rx + rw, y + row + 1, color);
    }
  }

  /**
   * 固定六类功能物品槽与普通槽的分类标志色（详见根目录 AGENTS.md §4.1）。
   */
  public enum SlotStyle {
    PLAIN(0xFF373737, 0xFFFFFFFF, true),
    ITEM_INPUT(0xFF004A7F, 0xFF0094FF, false),
    ITEM_OUTPUT(0xFF7F6A00, 0xFFFFD800, false),
    ENERGY_INPUT(0xFF7F0000, 0xFFFF0000, false),
    ENERGY_OUTPUT(0xFF267F00, 0xFF4CFF00, false),
    FLUID_INPUT(0xFF57007F, 0xFFB200FF, false),
    FLUID_OUTPUT(0xFF7F3300, 0xFFFF6A00, false);

    public final int shadowColor;
    public final int highlightColor;
    public final boolean neutralCorners;

    SlotStyle(int shadowColor, int highlightColor, boolean neutralCorners) {
      this.shadowColor = shadowColor;
      this.highlightColor = highlightColor;
      this.neutralCorners = neutralCorners;
    }
  }

  private VanillaGuiWidgets() {}

  /**
   * 按 AGENTS.md §4.1 规范绘制 18×18 分类物品槽。
   */
  public static void drawStyledSlot(
    GuiGraphics graphics,
    int x,
    int y,
    SlotStyle style
  ) {
    graphics.fill(x + 1, y + 1, x + 17, y + 17, SLOT_FILL);
    // 左/上阴影边
    graphics.fill(x, y, x + 17, y + 1, style.shadowColor);
    graphics.fill(x, y + 1, x + 1, y + 17, style.shadowColor);
    // 右/下亮边
    graphics.fill(x, y + 17, x + 18, y + 18, style.highlightColor);
    graphics.fill(x + 17, y, x + 18, y + 17, style.highlightColor);
    if (style.neutralCorners) {
      graphics.fill(x + 17, y, x + 18, y + 1, SLOT_FILL);
      graphics.fill(x, y + 17, x + 1, y + 18, SLOT_FILL);
    }
  }

  /**
   * 按合金炉规范（AGENTS.md §4.2）绘制竖向圆角胶囊能量缓存槽与动态绿条。
   *
   * <p>标准尺寸外框 18×58（内部填充区 14×54 位于 {@code (outerX+2, outerY+2)}）。
   */
  public static void drawVerticalEnergyBar(
    GuiGraphics graphics,
    int outerX,
    int outerY,
    int outerW,
    int outerH,
    double ratio,
    boolean withBottomPins
  ) {
    // 1. 圆角外框 (#373737)
    graphics.fill(outerX + 1, outerY, outerX + outerW - 1, outerY + 1, CAPSULE_DARK);
    graphics.fill(
      outerX + 1,
      outerY + outerH - 1,
      outerX + outerW - 1,
      outerY + outerH,
      CAPSULE_DARK
    );
    graphics.fill(outerX, outerY + 1, outerX + 1, outerY + outerH - 1, CAPSULE_DARK);
    graphics.fill(
      outerX + outerW - 1,
      outerY + 1,
      outerX + outerW,
      outerY + outerH - 1,
      CAPSULE_DARK
    );

    // 2. 内圈亮边框 (#EBEBEB)，四个内角留 #C6C6C6
    graphics.fill(
      outerX + 2,
      outerY + 1,
      outerX + outerW - 2,
      outerY + 2,
      CAPSULE_LIGHT
    );
    graphics.fill(
      outerX + 2,
      outerY + outerH - 2,
      outerX + outerW - 2,
      outerY + outerH - 1,
      CAPSULE_LIGHT
    );
    graphics.fill(
      outerX + 1,
      outerY + 2,
      outerX + 2,
      outerY + outerH - 2,
      CAPSULE_LIGHT
    );
    graphics.fill(
      outerX + outerW - 2,
      outerY + 2,
      outerX + outerW - 1,
      outerY + outerH - 2,
      CAPSULE_LIGHT
    );
    graphics.fill(outerX + 1, outerY + 1, outerX + 2, outerY + 2, GREY);
    graphics.fill(
      outerX + outerW - 2,
      outerY + 1,
      outerX + outerW - 1,
      outerY + 2,
      GREY
    );
    graphics.fill(
      outerX + 1,
      outerY + outerH - 2,
      outerX + 2,
      outerY + outerH - 1,
      GREY
    );
    graphics.fill(
      outerX + outerW - 2,
      outerY + outerH - 2,
      outerX + outerW - 1,
      outerY + outerH - 1,
      GREY
    );

    // 3. 槽内底色 (#8B8B8B)
    int innerX = outerX + 2;
    int innerY = outerY + 2;
    int innerW = outerW - 4;
    int innerH = outerH - 4;
    graphics.fill(innerX, innerY, innerX + innerW, innerY + innerH, SLOT_FILL);

    // 4. 合金炉标准 5 条刻度线 (#373737)
    int[] tickOffsets = outerH == 58
      ? new int[] { 10, 19, 28, 37, 46 }
      : new int[] {
          2 + Math.round(innerH * 1.0F / 6.0F),
          2 + Math.round(innerH * 2.0F / 6.0F),
          2 + Math.round(innerH * 3.0F / 6.0F),
          2 + Math.round(innerH * 4.0F / 6.0F),
          2 + Math.round(innerH * 5.0F / 6.0F),
        };
    for (int i = 0; i < tickOffsets.length; i++) {
      int ty = outerY + tickOffsets[i];
      if (i == 2) {
        graphics.fill(outerX + 1, ty, outerX + Math.min(5, outerW - 2), ty + 1, CAPSULE_DARK);
        graphics.fill(outerX + outerW - 2, ty, outerX + outerW - 1, ty + 1, CAPSULE_DARK);
      } else {
        graphics.fill(outerX + 1, ty, outerX + 3, ty + 1, CAPSULE_DARK);
      }
    }

    // 5. 底部 2px 能量输入连接引脚
    if (withBottomPins) {
      graphics.fill(
        outerX + 6,
        outerY + outerH,
        outerX + 7,
        outerY + outerH + 2,
        ENERGY_PIN_LEFT
      );
      graphics.fill(
        outerX + 11,
        outerY + outerH,
        outerX + 12,
        outerY + outerH + 2,
        ENERGY_PIN_RIGHT
      );
    }

    // 6. 半透明绿色能量填充（覆盖在刻度之上保持清晰）
    double clamped = Math.max(0.0D, Math.min(1.0D, ratio));
    int filled = (int) Math.round(innerH * clamped);
    if (filled > 0) {
      graphics.fill(
        innerX,
        innerY + innerH - filled,
        innerX + innerW,
        innerY + innerH,
        ENERGY_FILL_COLOR
      );
    }
  }

  /**
   * 按合金炉规范（AGENTS.md §4.2）绘制水平圆角胶囊能量缓存条与动态绿条。
   */
  public static void drawHorizontalEnergyBar(
    GuiGraphics graphics,
    int outerX,
    int outerY,
    int outerW,
    int outerH,
    double ratio
  ) {
    // 1. 圆角外框 (#373737)
    graphics.fill(outerX + 1, outerY, outerX + outerW - 1, outerY + 1, CAPSULE_DARK);
    graphics.fill(
      outerX + 1,
      outerY + outerH - 1,
      outerX + outerW - 1,
      outerY + outerH,
      CAPSULE_DARK
    );
    graphics.fill(outerX, outerY + 1, outerX + 1, outerY + outerH - 1, CAPSULE_DARK);
    graphics.fill(
      outerX + outerW - 1,
      outerY + 1,
      outerX + outerW,
      outerY + outerH - 1,
      CAPSULE_DARK
    );

    // 2. 内圈亮边框 (#EBEBEB)
    graphics.fill(
      outerX + 2,
      outerY + 1,
      outerX + outerW - 2,
      outerY + 2,
      CAPSULE_LIGHT
    );
    graphics.fill(
      outerX + 2,
      outerY + outerH - 2,
      outerX + outerW - 2,
      outerY + outerH - 1,
      CAPSULE_LIGHT
    );
    graphics.fill(
      outerX + 1,
      outerY + 2,
      outerX + 2,
      outerY + outerH - 2,
      CAPSULE_LIGHT
    );
    graphics.fill(
      outerX + outerW - 2,
      outerY + 2,
      outerX + outerW - 1,
      outerY + outerH - 2,
      CAPSULE_LIGHT
    );
    graphics.fill(outerX + 1, outerY + 1, outerX + 2, outerY + 2, GREY);
    graphics.fill(
      outerX + outerW - 2,
      outerY + 1,
      outerX + outerW - 1,
      outerY + 2,
      GREY
    );
    graphics.fill(
      outerX + 1,
      outerY + outerH - 2,
      outerX + 2,
      outerY + outerH - 1,
      GREY
    );
    graphics.fill(
      outerX + outerW - 2,
      outerY + outerH - 2,
      outerX + outerW - 1,
      outerY + outerH - 1,
      GREY
    );

    // 3. 槽内底色 (#8B8B8B)
    int innerX = outerX + 2;
    int innerY = outerY + 2;
    int innerW = outerW - 4;
    int innerH = outerH - 4;
    if (innerW > 0 && innerH > 0) {
      graphics.fill(innerX, innerY, innerX + innerW, innerY + innerH, SLOT_FILL);
    }

    // 4. 5 条竖向刻度线 (#373737)
    for (int i = 1; i <= 5; i++) {
      int tx = innerX + Math.round(innerW * i / 6.0F);
      if (i == 3) {
        graphics.fill(tx, outerY + 1, tx + 1, outerY + Math.min(5, outerH - 2), CAPSULE_DARK);
        graphics.fill(tx, outerY + outerH - 2, tx + 1, outerY + outerH - 1, CAPSULE_DARK);
      } else {
        graphics.fill(tx, outerY + 1, tx + 1, outerY + 3, CAPSULE_DARK);
      }
    }

    // 5. 半透明绿色能量填充
    double clamped = Math.max(0.0D, Math.min(1.0D, ratio));
    int filled = (int) Math.round(innerW * clamped);
    if (filled > 0 && innerH > 0) {
      graphics.fill(
        innerX,
        innerY,
        innerX + filled,
        innerY + innerH,
        ENERGY_FILL_COLOR
      );
    }
  }

  /**
   * 按 Minecraft 原版容器窗体像素规范绘制带标准圆角的灰白窗口背景与边框。
   */
  public static void drawRoundedWindow(
    GuiGraphics graphics,
    int x,
    int y,
    int w,
    int h
  ) {
    if (w < 10 || h < 10) {
      graphics.fill(x, y, x + w, y + h, GREY);
      return;
    }

    // 主体灰底
    graphics.fill(x + 3, y + 3, x + w - 3, y + h - 3, GREY);

    // 顶边 (y+0..y+2)
    graphics.fill(x + 2, y, x + w - 3, y + 1, BLACK);
    graphics.fill(x + 2, y + 1, x + w - 3, y + 2, WHITE);
    graphics.fill(x + 1, y + 2, x + w - 3, y + 3, WHITE);

    // 底边 (y+h-3..y+h-1)
    graphics.fill(x + 3, y + h - 3, x + w - 1, y + h - 2, DARK);
    graphics.fill(x + 3, y + h - 2, x + w - 2, y + h - 1, DARK);
    graphics.fill(x + 3, y + h - 1, x + w - 3, y + h, BLACK);

    // 左边 (x+0..x+2)
    graphics.fill(x, y + 2, x + 1, y + h - 3, BLACK);
    graphics.fill(x + 1, y + 2, x + 2, y + h - 3, WHITE);
    graphics.fill(x + 2, y + 3, x + 3, y + h - 3, WHITE);

    // 右边 (x+w-3..x+w-1)
    graphics.fill(x + w - 3, y + 3, x + w - 2, y + h - 1, DARK);
    graphics.fill(x + w - 2, y + 3, x + w - 1, y + h - 2, DARK);
    graphics.fill(x + w - 1, y + 3, x + w, y + h - 3, BLACK);

    // 左上圆角补丁
    graphics.fill(x + 1, y + 1, x + 2, y + 2, BLACK);
    graphics.fill(x + 3, y + 3, x + 4, y + 4, WHITE);

    // 右上圆角补丁
    graphics.fill(x + w - 3, y + 1, x + w - 2, y + 2, BLACK);
    graphics.fill(x + w - 3, y + 2, x + w - 2, y + 3, GREY);
    graphics.fill(x + w - 2, y + 2, x + w - 1, y + 3, BLACK);

    // 左下圆角补丁
    graphics.fill(x + 2, y + h - 5, x + 3, y + h - 4, GREY);
    graphics.fill(x + 1, y + h - 3, x + 2, y + h - 2, BLACK);
    graphics.fill(x + 2, y + h - 3, x + 3, y + h - 2, GREY);
    graphics.fill(x + 2, y + h - 2, x + 3, y + h - 1, BLACK);

    // 右下圆角补丁
    graphics.fill(x + w - 4, y + h - 4, x + w - 3, y + h - 3, DARK);
    graphics.fill(x + w - 2, y + h - 2, x + w - 1, y + h - 1, BLACK);
  }
}
