/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.client.screen.widget;

import aestastel.coraconic.CoraconicTech;
import aestastel.coraconic.common.machine.upgrade.MachineUpgradeTable;
import aestastel.coraconic.common.machine.upgrade.MachineUpgradeType;
import aestastel.coraconic.common.menu.MachineUpgradeMenu;
import java.util.List;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import org.lwjgl.glfw.GLFW;

/**
 * 原版风格的机器插件悬浮配置窗口。
 *
 * <p>按钮位于 GUI 左侧 {@code I/O} 按钮正下方。展开后以原版灰白窗体展示全部
 * 升级项目枚举与当前数量/上限，提供选中并取出按钮，以及底部的加装槽与取出槽。
 *
 * <p>Vanilla-styled floating machine upgrade popup placed beneath the I/O
 * toggle button. Shows upgrade attribute rows, an Extract button, and paired
 * install/extract item slots.
 */
public final class MachineUpgradePanel {

  private static final ResourceLocation PANEL_TEXTURE =
    ResourceLocation.fromNamespaceAndPath(
      CoraconicTech.MODID,
      "textures/gui/upgrade_panel.png"
    );
  private static final int TEXTURE_WIDTH = 128;
  private static final int TEXTURE_HEIGHT = 160;

  private static final ResourceLocation BUTTON_SPRITE =
    ResourceLocation.withDefaultNamespace("widget/button");
  private static final ResourceLocation BUTTON_HIGHLIGHTED_SPRITE =
    ResourceLocation.withDefaultNamespace("widget/button_highlighted");
  private static final ResourceLocation BUTTON_DISABLED_SPRITE =
    ResourceLocation.withDefaultNamespace("widget/button_disabled");

  private static final int TOGGLE_WIDTH = 22;
  private static final int TOGGLE_HEIGHT = 16;
  private static final int TOGGLE_OFFSET_X = 26;
  private static final int TOGGLE_OFFSET_Y = 22;

  private static final int PANEL_WIDTH = 98;
  private static final int PANEL_HEIGHT = 148;
  private static final int PANEL_OFFSET_X = PANEL_WIDTH + 4;
  private static final int PANEL_OFFSET_Y = 24;

  private static final int CLOSE_SIZE = 11;
  private static final int CLOSE_OFFSET_X = PANEL_WIDTH - 16;
  private static final int CLOSE_OFFSET_Y = 4;

  private static final int LIST_X = 7;
  private static final int LIST_Y = 19;
  private static final int LIST_WIDTH = 84;
  private static final int ROW_HEIGHT = 16;

  private static final int EXTRACT_BTN_X = 7;
  private static final int EXTRACT_BTN_Y = 90;
  private static final int EXTRACT_BTN_WIDTH = 84;
  private static final int EXTRACT_BTN_HEIGHT = 16;

  private static final int INSTALL_WELL_X = 18;
  private static final int EXTRACT_WELL_X = 62;
  private static final int SLOT_WELL_Y = 122;
  private static final int SLOT_WELL_SIZE = 18;

  private static final int VANILLA_TITLE_COLOR = 0xFF404040;
  private static final int BUTTON_TEXT_COLOR = 0xFFFFFFFF;
  private static final int BUTTON_HOVER_TEXT_COLOR = 0xFFFFFFA0;
  private static final int BUTTON_DISABLED_TEXT_COLOR = 0xFFA0A0A0;
  private static final int ROW_SELECTED_BG = 0xFF4A6FA5;
  private static final int ROW_HOVER_BG = 0x35FFFFFF;

  private final MachineUpgradeMenu menu;
  private final int containerId;
  private boolean open;
  private boolean suppressNextRelease;
  private MachineUpgradeType selectedType = MachineUpgradeType.SPEED;

  public MachineUpgradePanel(MachineUpgradeMenu menu, int containerId) {
    this.menu = menu;
    this.containerId = containerId;
    this.menu.setUpgradePopupVisible(false);
  }

  public boolean isOpen() {
    return this.open;
  }

  public void close() {
    if (this.open) {
      this.open = false;
      this.menu.setUpgradePopupVisible(false);
    }
  }

  public boolean isInsideOpenPanel(
    double mouseX,
    double mouseY,
    int leftPos,
    int topPos
  ) {
    if (!this.open) {
      return false;
    }
    int panelX = panelX(leftPos);
    int panelY = topPos + PANEL_OFFSET_Y;
    return isHovering(panelX, panelY, PANEL_WIDTH, PANEL_HEIGHT, mouseX, mouseY);
  }

  /**
   * 在槽位渲染之前绘制悬浮窗背景与控件，使容器槽位中的插件物品正确显示在窗体之上。
   */
  public void renderPanel(
    GuiGraphics graphics,
    int leftPos,
    int topPos,
    int mouseX,
    int mouseY,
    Font font
  ) {
    renderToggleButton(graphics, leftPos, topPos, mouseX, mouseY, font);
    if (!this.open) {
      return;
    }

    int panelX = panelX(leftPos);
    int panelY = topPos + PANEL_OFFSET_Y;

    // 1. 原版灰白窗体 + 列表凹槽 + 加装/取出双槽位底框
    graphics.blit(
      PANEL_TEXTURE,
      panelX,
      panelY,
      0,
      0,
      PANEL_WIDTH,
      PANEL_HEIGHT,
      TEXTURE_WIDTH,
      TEXTURE_HEIGHT
    );

    // 2. 标题与关闭按钮
    graphics.drawString(
      font,
      Component.translatable("gui.coraconic.upgrade.title"),
      panelX + 7,
      panelY + 6,
      VANILLA_TITLE_COLOR,
      false
    );
    renderCloseButton(graphics, panelX, panelY, mouseX, mouseY, font);

    // 3. 升级项目枚举列表
    MachineUpgradeType[] types = MachineUpgradeType.values();
    for (int i = 0; i < types.length; i++) {
      MachineUpgradeType type = types[i];
      int rowX = panelX + LIST_X;
      int rowY = panelY + LIST_Y + i * ROW_HEIGHT;
      boolean selected = type == this.selectedType;
      boolean hovered = isHovering(
        rowX,
        rowY,
        LIST_WIDTH,
        ROW_HEIGHT,
        mouseX,
        mouseY
      );

      if (selected) {
        graphics.fill(
          rowX,
          rowY,
          rowX + LIST_WIDTH,
          rowY + ROW_HEIGHT,
          ROW_SELECTED_BG
        );
      } else if (hovered) {
        graphics.fill(
          rowX,
          rowY,
          rowX + LIST_WIDTH,
          rowY + ROW_HEIGHT,
          ROW_HOVER_BG
        );
      }

      int count = this.menu.getUpgradeCount(type);
      int max = MachineUpgradeTable.maxCount(type);
      String name = Component.translatable(type.translationKey()).getString();
      String countText = count + "/" + max;
      int countX = rowX + LIST_WIDTH - 3 - font.width(countText);
      int countColor = count > 0 ? 0xFF7DFF9B : 0xFFE0E0E0;

      graphics.drawString(
        font,
        name,
        rowX + 3,
        rowY + 4,
        selected ? BUTTON_HOVER_TEXT_COLOR : BUTTON_TEXT_COLOR,
        true
      );
      graphics.drawString(font, countText, countX, rowY + 4, countColor, true);
    }

    // 4. 取出按钮
    int selectedCount = this.menu.getUpgradeCount(this.selectedType);
    int btnX = panelX + EXTRACT_BTN_X;
    int btnY = panelY + EXTRACT_BTN_Y;
    boolean canExtract = selectedCount > 0;
    boolean btnHovered =
      canExtract &&
      isHovering(
        btnX,
        btnY,
        EXTRACT_BTN_WIDTH,
        EXTRACT_BTN_HEIGHT,
        mouseX,
        mouseY
      );
    graphics.blitSprite(
      !canExtract
        ? BUTTON_DISABLED_SPRITE
        : btnHovered ? BUTTON_HIGHLIGHTED_SPRITE : BUTTON_SPRITE,
      btnX,
      btnY,
      EXTRACT_BTN_WIDTH,
      EXTRACT_BTN_HEIGHT
    );
    graphics.drawCenteredString(
      font,
      Component.translatable("gui.coraconic.upgrade.extract"),
      btnX + EXTRACT_BTN_WIDTH / 2,
      btnY + (EXTRACT_BTN_HEIGHT - font.lineHeight) / 2,
      !canExtract
        ? BUTTON_DISABLED_TEXT_COLOR
        : btnHovered ? BUTTON_HOVER_TEXT_COLOR : BUTTON_TEXT_COLOR
    );

    // 5. 底部加装槽 / 取出槽文字标签
    String installLabel = Component.translatable(
      "gui.coraconic.upgrade.install_slot"
    ).getString();
    String extractLabel = Component.translatable(
      "gui.coraconic.upgrade.extract_slot"
    ).getString();
    graphics.drawString(
      font,
      installLabel,
      panelX + INSTALL_WELL_X + (SLOT_WELL_SIZE - font.width(installLabel)) / 2,
      panelY + 111,
      VANILLA_TITLE_COLOR,
      false
    );
    graphics.drawString(
      font,
      extractLabel,
      panelX + EXTRACT_WELL_X + (SLOT_WELL_SIZE - font.width(extractLabel)) / 2,
      panelY + 111,
      VANILLA_TITLE_COLOR,
      false
    );
  }

  /** 在槽位与界面内容之后绘制悬停提示，避免被槽位遮挡。 */
  public void renderTooltips(
    GuiGraphics graphics,
    int leftPos,
    int topPos,
    int mouseX,
    int mouseY,
    Font font
  ) {
    if (isHoveringToggleButton(leftPos, topPos, mouseX, mouseY)) {
      graphics.renderTooltip(
        font,
        Component.translatable("gui.coraconic.upgrade.button_hint"),
        mouseX,
        mouseY
      );
      return;
    }

    if (!this.open) {
      return;
    }

    int panelX = panelX(leftPos);
    int panelY = topPos + PANEL_OFFSET_Y;
    MachineUpgradeType[] types = MachineUpgradeType.values();
    for (int i = 0; i < types.length; i++) {
      int rowX = panelX + LIST_X;
      int rowY = panelY + LIST_Y + i * ROW_HEIGHT;
      if (isHovering(rowX, rowY, LIST_WIDTH, ROW_HEIGHT, mouseX, mouseY)) {
        MachineUpgradeType type = types[i];
        int count = this.menu.getUpgradeCount(type);
        int max = MachineUpgradeTable.maxCount(type);
        double mult = MachineUpgradeTable.multiplier(type, count);
        Component detailLine = type == MachineUpgradeType.BATCH
          ? Component.translatable(
              "gui.coraconic.upgrade.batch_limit_hint",
              MachineUpgradeTable.batchSize(count)
            ).withStyle(ChatFormatting.GRAY)
          : Component.translatable(
              "gui.coraconic.upgrade.multiplier_hint",
              String.format("%.2fx", mult)
            ).withStyle(ChatFormatting.GRAY);
        List<Component> lines = List.of(
          Component.translatable(
            "gui.coraconic.upgrade.row_hint",
            Component.translatable(type.translationKey()),
            count,
            max
          ),
          detailLine
        );
        graphics.renderTooltip(font, lines, Optional.empty(), mouseX, mouseY);
        return;
      }
    }
  }

  /**
   * 处理插件按钮与悬浮窗交互；返回 true 表示事件已消费，返回 false 允许落到容器槽位。
   */
  public boolean mouseClicked(
    double mouseX,
    double mouseY,
    int button,
    int leftPos,
    int topPos,
    Runnable onOpened
  ) {
    if (isHoveringToggleButton(leftPos, topPos, mouseX, mouseY)) {
      this.suppressNextRelease = true;
      if (button == 0) {
        this.open = !this.open;
        this.menu.setUpgradePopupVisible(this.open);
        if (this.open) {
          onOpened.run();
        }
        playClickSound();
      }
      return true;
    }

    if (!this.open) {
      return false;
    }

    int panelX = panelX(leftPos);
    int panelY = topPos + PANEL_OFFSET_Y;

    // 如果点击在面板外部（非悬浮窗区域），不阻断玩家操作主背包/机器槽位，方便拿取插件物品拖入加装槽！
    if (
      !isHovering(panelX, panelY, PANEL_WIDTH, PANEL_HEIGHT, mouseX, mouseY)
    ) {
      return false;
    }

    // 放行底部加装槽与取出槽的鼠标点击给 AbstractContainerScreen 处理物品放入/取出
    if (
      isHovering(
        panelX + INSTALL_WELL_X,
        panelY + SLOT_WELL_Y,
        SLOT_WELL_SIZE,
        SLOT_WELL_SIZE,
        mouseX,
        mouseY
      ) ||
      isHovering(
        panelX + EXTRACT_WELL_X,
        panelY + SLOT_WELL_Y,
        SLOT_WELL_SIZE,
        SLOT_WELL_SIZE,
        mouseX,
        mouseY
      )
    ) {
      return false;
    }

    this.suppressNextRelease = true;

    // 关闭按钮
    if (
      isHovering(
        panelX + CLOSE_OFFSET_X,
        panelY + CLOSE_OFFSET_Y,
        CLOSE_SIZE,
        CLOSE_SIZE,
        mouseX,
        mouseY
      )
    ) {
      if (button == 0) {
        close();
        playClickSound();
      }
      return true;
    }

    // 选择升级项目行
    MachineUpgradeType[] types = MachineUpgradeType.values();
    for (int i = 0; i < types.length; i++) {
      int rowX = panelX + LIST_X;
      int rowY = panelY + LIST_Y + i * ROW_HEIGHT;
      if (isHovering(rowX, rowY, LIST_WIDTH, ROW_HEIGHT, mouseX, mouseY)) {
        if (button == 0) {
          this.selectedType = types[i];
          playClickSound();
        }
        return true;
      }
    }

    // 点击取出按钮
    if (
      isHovering(
        panelX + EXTRACT_BTN_X,
        panelY + EXTRACT_BTN_Y,
        EXTRACT_BTN_WIDTH,
        EXTRACT_BTN_HEIGHT,
        mouseX,
        mouseY
      )
    ) {
      if (button == 0 && this.menu.getUpgradeCount(this.selectedType) > 0) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.gameMode != null) {
          minecraft.gameMode.handleInventoryButtonClick(
            this.containerId,
            this.menu.extractUpgradeButtonId(this.selectedType)
          );
        }
        playClickSound();
      }
      return true;
    }

    return true;
  }

  public boolean mouseReleased() {
    if (this.suppressNextRelease) {
      this.suppressNextRelease = false;
      return true;
    }
    return false;
  }

  public boolean keyPressed(int keyCode) {
    if (this.open && keyCode == GLFW.GLFW_KEY_ESCAPE) {
      close();
      return true;
    }
    return false;
  }

  private void renderToggleButton(
    GuiGraphics graphics,
    int leftPos,
    int topPos,
    int mouseX,
    int mouseY,
    Font font
  ) {
    int x = toggleButtonX(leftPos);
    int y = topPos + TOGGLE_OFFSET_Y;
    boolean hovered = isHovering(
      x,
      y,
      TOGGLE_WIDTH,
      TOGGLE_HEIGHT,
      mouseX,
      mouseY
    );
    graphics.blitSprite(
      (this.open || hovered) ? BUTTON_HIGHLIGHTED_SPRITE : BUTTON_SPRITE,
      x,
      y,
      TOGGLE_WIDTH,
      TOGGLE_HEIGHT
    );
    graphics.drawCenteredString(
      font,
      Component.translatable("gui.coraconic.upgrade.button"),
      x + TOGGLE_WIDTH / 2 + 1,
      y + (TOGGLE_HEIGHT - font.lineHeight) / 2,
      (this.open || hovered) ? BUTTON_HOVER_TEXT_COLOR : BUTTON_TEXT_COLOR
    );
  }

  private void renderCloseButton(
    GuiGraphics graphics,
    int panelX,
    int panelY,
    int mouseX,
    int mouseY,
    Font font
  ) {
    int x = panelX + CLOSE_OFFSET_X;
    int y = panelY + CLOSE_OFFSET_Y;
    boolean hovered = isHovering(x, y, CLOSE_SIZE, CLOSE_SIZE, mouseX, mouseY);
    graphics.blitSprite(
      hovered ? BUTTON_HIGHLIGHTED_SPRITE : BUTTON_SPRITE,
      x,
      y,
      CLOSE_SIZE,
      CLOSE_SIZE
    );
    graphics.drawCenteredString(
      font,
      "x",
      x + CLOSE_SIZE / 2 + 1,
      y + 1,
      hovered ? BUTTON_HOVER_TEXT_COLOR : BUTTON_TEXT_COLOR
    );
  }

  private static int toggleButtonX(int leftPos) {
    return Math.max(2, leftPos - TOGGLE_OFFSET_X);
  }

  private static int panelX(int leftPos) {
    return leftPos - PANEL_OFFSET_X;
  }

  private static boolean isHoveringToggleButton(
    int leftPos,
    int topPos,
    double mouseX,
    double mouseY
  ) {
    return isHovering(
      toggleButtonX(leftPos),
      topPos + TOGGLE_OFFSET_Y,
      TOGGLE_WIDTH,
      TOGGLE_HEIGHT,
      mouseX,
      mouseY
    );
  }

  private static boolean isHovering(
    int x,
    int y,
    int width,
    int height,
    double mouseX,
    double mouseY
  ) {
    return (
      mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height
    );
  }

  private static void playClickSound() {
    Minecraft.getInstance()
      .getSoundManager()
      .play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
  }
}
