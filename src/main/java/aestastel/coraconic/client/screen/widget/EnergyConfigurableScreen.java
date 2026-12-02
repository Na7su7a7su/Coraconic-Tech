/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.client.screen.widget;

import aestastel.coraconic.common.menu.EnergyFaceMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;

/**
 * 集成 {@link EnergyFaceConfigPanel} 的容器界面基类。
 *
 * <p>统一处理左侧面配置弹窗的点击、释放与 Esc 关闭事件，避免各机器和发电机
 * 界面重复编写相同输入分发代码。
 *
 * <p>Base container screen integrating {@link EnergyFaceConfigPanel} input
 * handling so machine and generator screens share one implementation.
 */
public abstract class EnergyConfigurableScreen<
  T extends AbstractContainerMenu & EnergyFaceMenu
>
  extends AbstractContainerScreen<T>
{

  private final EnergyFaceConfigPanel faceConfigPanel;

  protected EnergyConfigurableScreen(
    T menu,
    Inventory playerInventory,
    Component title
  ) {
    super(menu, playerInventory, title);
    this.faceConfigPanel = new EnergyFaceConfigPanel(menu, menu.containerId);
  }

  protected final void renderFaceConfigPanel(
    GuiGraphics graphics,
    int mouseX,
    int mouseY
  ) {
    this.faceConfigPanel.render(
      graphics,
      this.leftPos,
      this.topPos,
      mouseX,
      mouseY,
      this.font
    );
  }

  @Override
  public boolean mouseClicked(double mouseX, double mouseY, int button) {
    if (
      this.faceConfigPanel.mouseClicked(
        mouseX,
        mouseY,
        button,
        this.leftPos,
        this.topPos
      )
    ) {
      return true;
    }
    return super.mouseClicked(mouseX, mouseY, button);
  }

  @Override
  public boolean mouseReleased(double mouseX, double mouseY, int button) {
    if (this.faceConfigPanel.mouseReleased()) {
      return true;
    }
    return super.mouseReleased(mouseX, mouseY, button);
  }

  @Override
  public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
    if (this.faceConfigPanel.keyPressed(keyCode)) {
      return true;
    }
    return super.keyPressed(keyCode, scanCode, modifiers);
  }
}
