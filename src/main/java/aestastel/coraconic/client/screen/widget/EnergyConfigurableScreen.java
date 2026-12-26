/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.client.screen.widget;

import aestastel.coraconic.common.menu.AutoBalanceMenu;
import aestastel.coraconic.common.menu.EnergyFaceMenu;
import aestastel.coraconic.common.menu.MachineUpgradeMenu;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * 集成 {@link EnergyFaceConfigPanel} 与 {@link MachineUpgradePanel} 的容器界面基类。
 *
 * <p>统一处理左侧面配置弹窗与插件悬浮窗口的同时展开、可拖动位置记忆、Z 序置顶、
 * 槽位防丢弃与鼠标/键盘输入分发。
 *
 * <p>Base container screen integrating {@link EnergyFaceConfigPanel} and
 * optional {@link MachineUpgradePanel} for working machines.
 */
public abstract class EnergyConfigurableScreen<
  T extends AbstractContainerMenu & EnergyFaceMenu
>
  extends AbstractContainerScreen<T>
{

  private static final ResourceLocation AUTO_BALANCE_BTN_SPRITE =
    ResourceLocation.withDefaultNamespace("widget/button");
  private static final ResourceLocation AUTO_BALANCE_BTN_HI_SPRITE =
    ResourceLocation.withDefaultNamespace("widget/button_highlighted");
  private static final int AUTO_BALANCE_BTN_W = 22;
  private static final int AUTO_BALANCE_BTN_H = 16;
  private static final int AUTO_BALANCE_BTN_OFFSET_X = 26;
  private static final int AUTO_BALANCE_BTN_OFFSET_Y = 40;

  private final EnergyFaceConfigPanel faceConfigPanel;
  @Nullable
  private final MachineUpgradePanel upgradePanel;
  private boolean upgradeOnTop;

  protected EnergyConfigurableScreen(
    T menu,
    Inventory playerInventory,
    Component title
  ) {
    super(menu, playerInventory, title);
    this.faceConfigPanel = new EnergyFaceConfigPanel(menu, menu.containerId);
    this.upgradePanel =
      menu instanceof MachineUpgradeMenu upgradeMenu &&
        upgradeMenu.isUpgradePanelAvailable()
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
      this.upgradePanel.syncPopupPosition(
        this.leftPos,
        this.topPos,
        this.width,
        this.height
      );
    }
  }

  @Override
  protected void renderTooltip(GuiGraphics graphics, int mouseX, int mouseY) {
    if (isOccludedByPopup(mouseX, mouseY)) {
      return;
    }
    super.renderTooltip(graphics, mouseX, mouseY);
  }

  protected boolean isOccludedByPopup(int mouseX, int mouseY) {
    boolean inFace = this.faceConfigPanel.isInsideOpenPanel(
      mouseX,
      mouseY,
      this.leftPos,
      this.topPos,
      this.width,
      this.height
    );
    boolean inUpgrade =
      this.upgradePanel != null &&
      this.upgradePanel.isInsideOpenPanel(
        mouseX,
        mouseY,
        this.leftPos,
        this.topPos,
        this.width,
        this.height
      );
    boolean inUpgradeSlots =
      this.upgradePanel != null &&
      this.upgradePanel.isInsidePopupSlots(
        mouseX,
        mouseY,
        this.leftPos,
        this.topPos,
        this.width,
        this.height
      );
    if (inUpgradeSlots) {
      // 若面配置窗遮挡在插件窗之前，则屏蔽下层加装/取出槽提示
      return inFace && !this.upgradeOnTop;
    }
    return inFace || inUpgrade;
  }

  protected final void renderFaceConfigPanel(
    GuiGraphics graphics,
    int mouseX,
    int mouseY
  ) {
    this.faceConfigPanel.renderToggleButton(
      graphics,
      this.leftPos,
      this.topPos,
      mouseX,
      mouseY,
      this.font
    );
    if (this.upgradePanel != null) {
      this.upgradePanel.renderToggleButton(
        graphics,
        this.leftPos,
        this.topPos,
        mouseX,
        mouseY,
        this.font
      );
    }
    renderAutoBalanceToggleButton(graphics, mouseX, mouseY);

    if (this.upgradeOnTop) {
      renderFacePanelWithZ(graphics, mouseX, mouseY, 310.0F);
      renderUpgradePanelWithZ(graphics, mouseX, mouseY, 330.0F);
    } else {
      renderUpgradePanelWithZ(graphics, mouseX, mouseY, 310.0F);
      renderFacePanelWithZ(graphics, mouseX, mouseY, 330.0F);
    }

    ItemStack carried = this.menu.getCarried();
    if (
      !carried.isEmpty() &&
      (this.faceConfigPanel.isOpen() ||
        (this.upgradePanel != null && this.upgradePanel.isOpen()))
    ) {
      graphics.pose().pushPose();
      graphics.pose().translate(0.0F, 0.0F, 420.0F);
      graphics.renderItem(carried, mouseX - 8, mouseY - 8);
      graphics.renderItemDecorations(this.font, carried, mouseX - 8, mouseY - 8);
      graphics.pose().popPose();
    }

    graphics.pose().pushPose();
    graphics.pose().translate(0.0F, 0.0F, 460.0F);
    boolean tooltipHandled;
    if (this.upgradeOnTop && this.upgradePanel != null) {
      tooltipHandled = this.upgradePanel.renderTooltips(
        graphics,
        this.leftPos,
        this.topPos,
        this.width,
        this.height,
        mouseX,
        mouseY,
        this.font
      );
      if (!tooltipHandled) {
        this.faceConfigPanel.renderTooltips(
          graphics,
          this.leftPos,
          this.topPos,
          this.width,
          this.height,
          mouseX,
          mouseY,
          this.font
        );
      }
    } else {
      tooltipHandled = this.faceConfigPanel.renderTooltips(
        graphics,
        this.leftPos,
        this.topPos,
        this.width,
        this.height,
        mouseX,
        mouseY,
        this.font
      );
      if (!tooltipHandled && this.upgradePanel != null) {
        tooltipHandled = this.upgradePanel.renderTooltips(
          graphics,
          this.leftPos,
          this.topPos,
          this.width,
          this.height,
          mouseX,
          mouseY,
          this.font
        );
      }
    }
    if (!tooltipHandled && isHoveringAutoBalanceButton(mouseX, mouseY)) {
      if (this.menu instanceof AutoBalanceMenu autoMenu) {
        boolean on = autoMenu.isAutoBalanceEnabled();
        graphics.renderComponentTooltip(
          this.font,
          List.of(
            Component.translatable(
              on
                ? "gui.coraconic.auto_balance.tooltip_on"
                : "gui.coraconic.auto_balance.tooltip_off"
            ).withStyle(on ? ChatFormatting.GREEN : ChatFormatting.GRAY),
            Component.translatable("gui.coraconic.auto_balance.desc").withStyle(
              ChatFormatting.GRAY
            )
          ),
          mouseX,
          mouseY
        );
      }
    }
    graphics.pose().popPose();
  }

  private boolean showAutoBalanceButton() {
    return (
      this.menu instanceof AutoBalanceMenu autoMenu &&
      autoMenu.hasAutoBalanceSupport()
    );
  }

  private boolean isHoveringAutoBalanceButton(double mouseX, double mouseY) {
    if (!showAutoBalanceButton()) {
      return false;
    }
    int bx = this.leftPos - AUTO_BALANCE_BTN_OFFSET_X;
    int by = this.topPos + AUTO_BALANCE_BTN_OFFSET_Y;
    return (
      mouseX >= bx &&
      mouseX < bx + AUTO_BALANCE_BTN_W &&
      mouseY >= by &&
      mouseY < by + AUTO_BALANCE_BTN_H
    );
  }

  private void renderAutoBalanceToggleButton(
    GuiGraphics graphics,
    int mouseX,
    int mouseY
  ) {
    if (
      !(this.menu instanceof AutoBalanceMenu autoMenu) ||
      !autoMenu.hasAutoBalanceSupport()
    ) {
      return;
    }
    int bx = this.leftPos - AUTO_BALANCE_BTN_OFFSET_X;
    int by = this.topPos + AUTO_BALANCE_BTN_OFFSET_Y;
    boolean enabled = autoMenu.isAutoBalanceEnabled();
    boolean hovered = isHoveringAutoBalanceButton(mouseX, mouseY);
    graphics.blitSprite(
      hovered ? AUTO_BALANCE_BTN_HI_SPRITE : AUTO_BALANCE_BTN_SPRITE,
      bx,
      by,
      AUTO_BALANCE_BTN_W,
      AUTO_BALANCE_BTN_H
    );
    if (enabled) {
      graphics.renderOutline(
        bx,
        by,
        AUTO_BALANCE_BTN_W,
        AUTO_BALANCE_BTN_H,
        0xFF54FB0D
      );
    }
    Component label = Component.translatable("gui.coraconic.auto_balance.short");
    int color = enabled
      ? 0xFF54FB0D
      : (hovered ? 0xFFFFFFA0 : 0xFFE0E0E0);
    graphics.drawCenteredString(
      this.font,
      label,
      bx + AUTO_BALANCE_BTN_W / 2,
      by + (AUTO_BALANCE_BTN_H - 8) / 2,
      color
    );
  }

  private void renderFacePanelWithZ(
    GuiGraphics graphics,
    int mouseX,
    int mouseY,
    float z
  ) {
    if (!this.faceConfigPanel.isOpen()) {
      return;
    }
    graphics.pose().pushPose();
    graphics.pose().translate(0.0F, 0.0F, z);
    this.faceConfigPanel.renderPanel(
      graphics,
      this.leftPos,
      this.topPos,
      this.width,
      this.height,
      mouseX,
      mouseY,
      this.font
    );
    graphics.pose().popPose();
  }

  private void renderUpgradePanelWithZ(
    GuiGraphics graphics,
    int mouseX,
    int mouseY,
    float z
  ) {
    if (this.upgradePanel == null || !this.upgradePanel.isOpen()) {
      return;
    }
    graphics.pose().pushPose();
    graphics.pose().translate(0.0F, 0.0F, z);
    this.upgradePanel.renderPanel(
      graphics,
      this.leftPos,
      this.topPos,
      this.width,
      this.height,
      mouseX,
      mouseY,
      this.font
    );
    graphics.pose().popPose();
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
      this.faceConfigPanel.isInsideOpenPanel(
        mouseX,
        mouseY,
        guiLeft,
        guiTop,
        this.width,
        this.height
      )
    ) {
      return false;
    }
    if (
      this.upgradePanel != null &&
      this.upgradePanel.isInsideOpenPanel(
        mouseX,
        mouseY,
        guiLeft,
        guiTop,
        this.width,
        this.height
      )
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
    if (
      this.faceConfigPanel.handleToggleClick(
        mouseX,
        mouseY,
        button,
        this.leftPos,
        this.topPos
      )
    ) {
      if (this.faceConfigPanel.isOpen()) {
        this.upgradeOnTop = false;
      }
      return true;
    }
    if (
      this.upgradePanel != null &&
      this.upgradePanel.handleToggleClick(
        mouseX,
        mouseY,
        button,
        this.leftPos,
        this.topPos,
        this.width,
        this.height
      )
    ) {
      if (this.upgradePanel.isOpen()) {
        this.upgradeOnTop = true;
      }
      return true;
    }
    if (button == 0 && isHoveringAutoBalanceButton(mouseX, mouseY)) {
      if (this.minecraft != null && this.minecraft.gameMode != null) {
        this.minecraft.getSoundManager().play(
          SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F)
        );
        this.minecraft.gameMode.handleInventoryButtonClick(
          this.menu.containerId,
          AutoBalanceMenu.AUTO_BALANCE_BUTTON_ID
        );
        return true;
      }
    }

    if (this.upgradeOnTop) {
      if (tryHandleUpgradeClick(mouseX, mouseY, button)) {
        return true;
      }
      if (
        this.upgradePanel != null &&
        this.upgradePanel.isInsidePopupSlots(
          mouseX,
          mouseY,
          this.leftPos,
          this.topPos,
          this.width,
          this.height
        )
      ) {
        this.upgradeOnTop = true;
        return super.mouseClicked(mouseX, mouseY, button);
      }
      if (tryHandleFaceConfigClick(mouseX, mouseY, button)) {
        return true;
      }
    } else {
      if (tryHandleFaceConfigClick(mouseX, mouseY, button)) {
        return true;
      }
      if (tryHandleUpgradeClick(mouseX, mouseY, button)) {
        return true;
      }
      if (
        this.upgradePanel != null &&
        this.upgradePanel.isInsidePopupSlots(
          mouseX,
          mouseY,
          this.leftPos,
          this.topPos,
          this.width,
          this.height
        )
      ) {
        this.upgradeOnTop = true;
        return super.mouseClicked(mouseX, mouseY, button);
      }
    }

    return super.mouseClicked(mouseX, mouseY, button);
  }

  private boolean tryHandleFaceConfigClick(
    double mouseX,
    double mouseY,
    int button
  ) {
    if (
      this.faceConfigPanel.mouseClicked(
        mouseX,
        mouseY,
        button,
        this.leftPos,
        this.topPos,
        this.width,
        this.height
      )
    ) {
      this.upgradeOnTop = false;
      return true;
    }
    return false;
  }

  private boolean tryHandleUpgradeClick(
    double mouseX,
    double mouseY,
    int button
  ) {
    if (
      this.upgradePanel != null &&
      this.upgradePanel.mouseClicked(
        mouseX,
        mouseY,
        button,
        this.leftPos,
        this.topPos,
        this.width,
        this.height
      )
    ) {
      this.upgradeOnTop = true;
      return true;
    }
    return false;
  }

  @Override
  public boolean mouseDragged(
    double mouseX,
    double mouseY,
    int button,
    double dragX,
    double dragY
  ) {
    if (this.upgradeOnTop) {
      if (
        this.upgradePanel != null &&
        this.upgradePanel.mouseDragged(
          mouseX,
          mouseY,
          button,
          this.leftPos,
          this.topPos,
          this.width,
          this.height
        )
      ) {
        return true;
      }
      if (
        this.faceConfigPanel.mouseDragged(
          mouseX,
          mouseY,
          button,
          this.leftPos,
          this.topPos,
          this.width,
          this.height
        )
      ) {
        return true;
      }
    } else {
      if (
        this.faceConfigPanel.mouseDragged(
          mouseX,
          mouseY,
          button,
          this.leftPos,
          this.topPos,
          this.width,
          this.height
        )
      ) {
        return true;
      }
      if (
        this.upgradePanel != null &&
        this.upgradePanel.mouseDragged(
          mouseX,
          mouseY,
          button,
          this.leftPos,
          this.topPos,
          this.width,
          this.height
        )
      ) {
        return true;
      }
    }
    return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
  }

  @Override
  public boolean mouseScrolled(
    double mouseX,
    double mouseY,
    double scrollX,
    double scrollY
  ) {
    if (
      this.upgradePanel != null &&
      this.upgradePanel.mouseScrolled(
        mouseX,
        mouseY,
        scrollY,
        this.leftPos,
        this.topPos,
        this.width,
        this.height
      )
    ) {
      return true;
    }
    return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
  }

  @Override
  public boolean mouseReleased(double mouseX, double mouseY, int button) {
    boolean handled = this.faceConfigPanel.mouseReleased();
    if (this.upgradePanel != null && this.upgradePanel.mouseReleased()) {
      handled = true;
    }
    if (handled) {
      return true;
    }
    return super.mouseReleased(mouseX, mouseY, button);
  }

  @Override
  public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
    if (this.upgradeOnTop) {
      if (this.upgradePanel != null && this.upgradePanel.keyPressed(keyCode)) {
        return true;
      }
      if (this.faceConfigPanel.keyPressed(keyCode)) {
        return true;
      }
    } else {
      if (this.faceConfigPanel.keyPressed(keyCode)) {
        return true;
      }
      if (this.upgradePanel != null && this.upgradePanel.keyPressed(keyCode)) {
        return true;
      }
    }
    return super.keyPressed(keyCode, scanCode, modifiers);
  }
}
