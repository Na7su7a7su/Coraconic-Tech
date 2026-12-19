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

  private VanillaGuiWidgets() {}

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
