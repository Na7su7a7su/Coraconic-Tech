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
import aestastel.coraconic.common.menu.MachineUpgradeMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.jetbrains.annotations.Nullable;

/**
 * 集成 {@link EnergyFaceConfigPanel} 与 {@link MachineUpgradePanel} 的容器界面基类。
 *
 * <p>统一处理左侧面配置弹窗与插件悬浮窗口的渲染层级、互斥展开、槽位防丢弃与
 * 鼠标/键盘输入分发。
 *
 * <p>Base container screen integrating {@link EnergyFaceConfigPanel} and
 * optional {@link MachineUpgradePanel} for working machines.
 */
public abstract class EnergyConfigurableScreen<
  T extends AbstractContainerMenu & EnergyFaceMenu
>
  extends AbstractContainerScreen<T>
{

  private final EnergyFaceConfigPanel faceConfigPanel;
  @Nullable
  private final MachineUpgradePanel upgradePanel;

  protected EnergyConfigurableScreen(
    T menu,
    Inventory playerInventory,
    Component title
  ) {
    super(menu, playerInventory, title);
    this.faceConfigPanel = new EnergyFaceConfigPanel(menu, menu.containerId);
    this.upgradePanel =
      menu instanceof MachineUpgradeMenu upgradeMenu
        ? new MachineUpgradePanel(upgradeMenu, menu.containerId)
        : null;
  }

  @Override
  public void renderBackground(
    GuiGraphics graphics,
    int mouseX,
    int mouseY,
    float partialTick
  ) {
    super.renderBackground(graphics, mouseX, mouseY, partialTick);
    if (this.upgradePanel != null) {
      this.upgradePanel.renderPanel(
        graphics,
        this.leftPos,
        this.topPos,
        mouseX,
        mouseY,
        this.font
      );
    }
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
    if (this.upgradePanel != null) {
      this.upgradePanel.renderTooltips(
        graphics,
        this.leftPos,
        this.topPos,
        mouseX,
        mouseY,
        this.font
      );
    }
  }

  @Override
  protected boolean hasClickedOutside(
    double mouseX,
    double mouseY,
    int guiLeft,
    int guiTop,
    int mouseButton
  ) {
    if (
      this.upgradePanel != null &&
      this.upgradePanel.isInsideOpenPanel(mouseX, mouseY, guiLeft, guiTop)
    ) {
      return false;
    }
    return super.hasClickedOutside(
      mouseX,
      mouseY,
      guiLeft,
      guiTop,
      mouseButton
    );
  }

  @Override
  public boolean mouseClicked(double mouseX, double mouseY, int button) {
    boolean faceWasOpen = this.faceConfigPanel.isOpen();
    if (
      this.faceConfigPanel.mouseClicked(
        mouseX,
        mouseY,
        button,
        this.leftPos,
        this.topPos
      )
    ) {
      if (!faceWasOpen && this.faceConfigPanel.isOpen() && this.upgradePanel != null) {
        this.upgradePanel.close();
      }
      return true;
    }
    if (
      this.upgradePanel != null &&
      this.upgradePanel.mouseClicked(
        mouseX,
        mouseY,
        button,
        this.leftPos,
        this.topPos,
        this.faceConfigPanel::close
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
    if (this.upgradePanel != null && this.upgradePanel.mouseReleased()) {
      return true;
    }
    return super.mouseReleased(mouseX, mouseY, button);
  }

  @Override
  public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
    if (this.faceConfigPanel.keyPressed(keyCode)) {
      return true;
    }
    if (this.upgradePanel != null && this.upgradePanel.keyPressed(keyCode)) {
      return true;
    }
    return super.keyPressed(keyCode, scanCode, modifiers);
  }
}
