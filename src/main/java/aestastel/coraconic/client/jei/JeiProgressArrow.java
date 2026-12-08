/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.client.jei;

import aestastel.coraconic.CoraconicTech;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

/**
 * JEI 配方界面共用的原版熔炉风格贴图进度箭头绘制工具。
 *
 * <p>底槽使用 {@code textures/gui/jei_arrow_bg.png}（24×16，与原版
 * {@code container/furnace/burn_progress} 像素轮廓一致），填充层直接复用
 * Minecraft 1.21.1 原版白色进度箭头 sprite 并按配方耗时循环动画。
 *
 * <p>Texture-backed vanilla furnace-style animated progress arrow renderer for
 * JEI recipe categories.
 */
final class JeiProgressArrow {

  static final int WIDTH = 24;
  static final int HEIGHT = 16;

  private static final ResourceLocation ARROW_BG_TEXTURE =
    ResourceLocation.fromNamespaceAndPath(
      CoraconicTech.MODID,
      "textures/gui/jei_arrow_bg.png"
    );
  private static final ResourceLocation BURN_PROGRESS_SPRITE =
    ResourceLocation.withDefaultNamespace("container/furnace/burn_progress");

  private JeiProgressArrow() {}

  static void draw(GuiGraphics graphics, int x, int y, int recipeTimeTicks) {
    graphics.blit(ARROW_BG_TEXTURE, x, y, 0, 0, WIDTH, HEIGHT, WIDTH, HEIGHT);

    long cycleMs = Math.max(500L, (long) recipeTimeTicks * 50L);
    int filled = (int) (((Util.getMillis() % cycleMs) * (WIDTH + 1)) / cycleMs);
    if (filled > WIDTH) {
      filled = WIDTH;
    }
    if (filled > 0) {
      graphics.blitSprite(
        BURN_PROGRESS_SPRITE,
        WIDTH,
        HEIGHT,
        0,
        0,
        x,
        y,
        filled,
        HEIGHT
      );
    }
  }
}
