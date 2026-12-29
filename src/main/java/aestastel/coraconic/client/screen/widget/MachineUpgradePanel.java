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
import aestastel.coraconic.common.menu.ChunkDestroyerMenu;
import aestastel.coraconic.common.menu.MachineUpgradeMenu;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * 原版风格的机器插件悬浮配置窗口（可自由拖动标题栏并记忆相对主界面的位置）。
 *
 * <p>主列表仅显示当前已安装的插件种类；顶部「?」按钮在侧边展开二级「支持插件」浮窗
 * 并自动跟随主插件窗移动；右键左侧「插件」开关按钮可重置回默认停靠位置。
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

  private static final int TOGGLE_WIDTH = 18;
  private static final int TOGGLE_HEIGHT = 18;
  private static final int TOGGLE_OFFSET_X = 21;
  private static final int TOGGLE_OFFSET_Y = 24;

  private static final int PANEL_WIDTH = 98;
  private static final int PANEL_HEIGHT = 148;
  private static final int DEFAULT_OFFSET_X = -(PANEL_WIDTH + 4);
  private static final int DEFAULT_OFFSET_Y = 24;
  private static final int TITLE_DRAG_HEIGHT = 17;

  private static final int CLOSE_SIZE = 11;
  private static final int CLOSE_OFFSET_X = PANEL_WIDTH - 16;
  private static final int CLOSE_OFFSET_Y = 4;
  private static final int HELP_OFFSET_X = PANEL_WIDTH - 29;
  private static final int HELP_OFFSET_Y = 4;

  private static final int LIST_X = 7;
  private static final int LIST_Y = 19;
  private static final int LIST_WIDTH = 84;
  private static final int LIST_HEIGHT = 64;
  private static final int ROW_HEIGHT = 16;
  private static final int VISIBLE_ROWS = 4;

  private static final int EXTRACT_BTN_X = 7;
  private static final int EXTRACT_BTN_Y = 90;
  private static final int EXTRACT_BTN_WIDTH = 84;
  private static final int EXTRACT_BTN_HEIGHT = 16;

  private static final int INSTALL_WELL_X = 18;
  private static final int EXTRACT_WELL_X = 62;
  private static final int SLOT_WELL_Y = 122;
  private static final int SLOT_WELL_SIZE = 18;

  private static final int SUB_WIDTH = 108;
  private static final int SUB_LIST_X = 6;
  private static final int SUB_LIST_Y = 19;
  private static final int SUB_LIST_W = SUB_WIDTH - 12;
  private static final int SUB_ROW_HEIGHT = 18;

  private static final int VANILLA_TITLE_COLOR = 0xFF404040;
  private static final int BUTTON_TEXT_COLOR = 0xFFFFFFFF;
  private static final int BUTTON_HOVER_TEXT_COLOR = 0xFFFFFFA0;
  private static final int BUTTON_DISABLED_TEXT_COLOR = 0xFFA0A0A0;
  private static final int ROW_SELECTED_BG = 0xFF4A6FA5;
  private static final int ROW_HOVER_BG = 0x35FFFFFF;

  private final MachineUpgradeMenu menu;
  private final int containerId;
  private boolean open;
  private boolean supportSubOpen;
  private boolean dragging;
  private double dragGrabX;
  private double dragGrabY;
  private boolean suppressNextRelease;
  private int listScrollOffset;
  private @Nullable MachineUpgradeType selectedType = MachineUpgradeType.SPEED;
  private boolean hasCustomTogglePos;
  private int customToggleX;
  private int customToggleY;

  public void setToggleButtonScreenPos(int x, int y) {
    this.hasCustomTogglePos = true;
    this.customToggleX = x;
    this.customToggleY = y;
  }

  public MachineUpgradePanel(MachineUpgradeMenu menu, int containerId) {
    this.menu = menu;
    this.containerId = containerId;
    this.menu.setUpgradePopupVisible(false);
  }

  public boolean isOpen() {
    return this.open;
  }

  public boolean isSupportSubOpen() {
    return this.open && this.supportSubOpen;
  }

  public void close() {
    if (this.open) {
      this.open = false;
      this.supportSubOpen = false;
      this.dragging = false;
      syncPopupVisibility(false);
    }
  }

  private void syncPopupVisibility(boolean visible) {
    this.menu.setUpgradePopupVisible(visible);
    Minecraft minecraft = Minecraft.getInstance();
    if (minecraft.gameMode != null) {
      minecraft.gameMode.handleInventoryButtonClick(
        this.containerId,
        visible
          ? MachineUpgradeMenu.POPUP_OPEN_BUTTON_ID
          : MachineUpgradeMenu.POPUP_CLOSE_BUTTON_ID
      );
    }
  }

  public void syncPopupPosition(
    int leftPos,
    int topPos,
    int screenW,
    int screenH
  ) {
    if (!this.open) {
      return;
    }
    int[] pos = resolvePanelPos(leftPos, topPos, screenW, screenH);
    this.menu.setUpgradePopupPosition(pos[0] - leftPos, pos[1] - topPos);
  }

  public boolean isInsideOpenPanel(
    double mouseX,
    double mouseY,
    int leftPos,
    int topPos,
    int screenW,
    int screenH
  ) {
    if (!this.open) {
      return false;
    }
    int[] pos = resolvePanelPos(leftPos, topPos, screenW, screenH);
    int panelX = pos[0];
    int panelY = pos[1];
    if (isHovering(panelX, panelY, PANEL_WIDTH, PANEL_HEIGHT, mouseX, mouseY)) {
      return true;
    }
    if (this.supportSubOpen) {
      int subH = subPanelHeight();
      int[] subPos = resolveSubPanelPos(
        panelX,
        panelY,
        screenW,
        screenH,
        subH
      );
      return isHovering(subPos[0], subPos[1], SUB_WIDTH, subH, mouseX, mouseY);
    }
    return false;
  }

  public boolean isInsidePopupSlots(
    double mouseX,
    double mouseY,
    int leftPos,
    int topPos,
    int screenW,
    int screenH
  ) {
    if (!this.open) {
      return false;
    }
    int[] pos = resolvePanelPos(leftPos, topPos, screenW, screenH);
    int panelX = pos[0];
    int panelY = pos[1];
    return (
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
    );
  }

  public void renderToggleButton(
    GuiGraphics graphics,
    int leftPos,
    int topPos,
    int mouseX,
    int mouseY,
    Font font
  ) {
    int x = resolveToggleX(leftPos);
    int y = resolveToggleY(topPos);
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
    VanillaGuiWidgets.drawUpgradeIcon(
      graphics,
      x + (TOGGLE_WIDTH - 12) / 2,
      y + (TOGGLE_HEIGHT - 12) / 2,
      this.open || hovered
    );
  }

  public void renderPanel(
    GuiGraphics graphics,
    int leftPos,
    int topPos,
    int screenW,
    int screenH,
    int mouseX,
    int mouseY,
    Font font
  ) {
    if (!this.open) {
      return;
    }

    int[] pos = resolvePanelPos(leftPos, topPos, screenW, screenH);
    int panelX = pos[0];
    int panelY = pos[1];
    this.menu.setUpgradePopupPosition(panelX - leftPos, panelY - topPos);

    List<MachineUpgradeType> installed = installedTypes();
    syncSelectedType(installed);
    int maxScroll = Math.max(0, installed.size() - VISIBLE_ROWS);
    this.listScrollOffset = Math.max(0, Math.min(this.listScrollOffset, maxScroll));
    int rowW = maxScroll > 0 ? LIST_WIDTH - 4 : LIST_WIDTH;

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

    // 2. 标题、支持列表二级菜单按钮（?）与关闭按钮（x）
    graphics.drawString(
      font,
      Component.translatable("gui.coraconic.upgrade.title"),
      panelX + 7,
      panelY + 6,
      VANILLA_TITLE_COLOR,
      false
    );
    renderHelpButton(graphics, panelX, panelY, mouseX, mouseY, font);
    renderCloseButton(
      graphics,
      panelX + CLOSE_OFFSET_X,
      panelY + CLOSE_OFFSET_Y,
      mouseX,
      mouseY,
      font
    );

    // 3. 仅展示当前已安装的升级项目
    if (installed.isEmpty()) {
      Component emptyHint = Component.translatable(
        "gui.coraconic.upgrade.none_installed"
      );
      List<FormattedCharSequence> lines = font.split(emptyHint, LIST_WIDTH - 8);
      int totalH = lines.size() * font.lineHeight;
      int startY = panelY + LIST_Y + Math.max(4, (LIST_HEIGHT - totalH) / 2);
      for (int i = 0; i < lines.size(); i++) {
        FormattedCharSequence line = lines.get(i);
        int lw = font.width(line);
        graphics.drawString(
          font,
          line,
          panelX + LIST_X + (LIST_WIDTH - lw) / 2,
          startY + i * font.lineHeight,
          0xFFB0B0B0,
          false
        );
      }
    } else {
      for (int i = 0; i < VISIBLE_ROWS; i++) {
        int idx = this.listScrollOffset + i;
        if (idx >= installed.size()) {
          break;
        }
        MachineUpgradeType type = installed.get(idx);
        int rowX = panelX + LIST_X;
        int rowY = panelY + LIST_Y + i * ROW_HEIGHT;
        boolean selected = type == this.selectedType;
        boolean hovered = isHovering(
          rowX,
          rowY,
          rowW,
          ROW_HEIGHT,
          mouseX,
          mouseY
        );

        if (selected) {
          graphics.fill(
            rowX,
            rowY,
            rowX + rowW,
            rowY + ROW_HEIGHT,
            ROW_SELECTED_BG
          );
        } else if (hovered) {
          graphics.fill(
            rowX,
            rowY,
            rowX + rowW,
            rowY + ROW_HEIGHT,
            ROW_HOVER_BG
          );
        }

        int count = this.menu.getUpgradeCount(type);
        int max = MachineUpgradeTable.maxCount(type);
        String name = Component.translatable(type.translationKey()).getString();
        String countText = count + "/" + max;
        int countX = rowX + rowW - 3 - font.width(countText);
        int maxNameW = countX - rowX - 5;
        if (font.width(name) > maxNameW) {
          name =
            font.plainSubstrByWidth(name, Math.max(4, maxNameW - 5)) + "...";
        }

        graphics.drawString(
          font,
          name,
          rowX + 3,
          rowY + 4,
          selected ? BUTTON_HOVER_TEXT_COLOR : BUTTON_TEXT_COLOR,
          true
        );
        graphics.drawString(font, countText, countX, rowY + 4, 0xFF7DFF9B, true);
      }

      if (maxScroll > 0) {
        int barX = panelX + LIST_X + LIST_WIDTH - 3;
        int barY = panelY + LIST_Y + 1;
        int barH = LIST_HEIGHT - 2;
        graphics.fill(barX, barY, barX + 2, barY + barH, 0xFF1C1C1C);
        int thumbH = Math.max(10, (barH * VISIBLE_ROWS) / installed.size());
        int thumbY = barY + ((barH - thumbH) * this.listScrollOffset) / maxScroll;
        graphics.fill(barX, thumbY, barX + 2, thumbY + thumbH, 0xFF9AA8BE);
      }
    }

    // 4. 取出按钮
    boolean canExtract =
      this.selectedType != null &&
      this.menu.getUpgradeCount(this.selectedType) > 0;
    int btnX = panelX + EXTRACT_BTN_X;
    int btnY = panelY + EXTRACT_BTN_Y;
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

    // 5. 底部加装槽 / 取出槽文字标签与实时物品内容渲染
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

    renderPopupSlot(
      graphics,
      font,
      this.menu.getUpgradeInstallSlot(),
      panelX + INSTALL_WELL_X + 1,
      panelY + SLOT_WELL_Y + 1,
      mouseX,
      mouseY
    );
    renderPopupSlot(
      graphics,
      font,
      this.menu.getUpgradeExtractSlot(),
      panelX + EXTRACT_WELL_X + 1,
      panelY + SLOT_WELL_Y + 1,
      mouseX,
      mouseY
    );

    // 6. 二级「支持插件」浮窗（自动选择未越界侧紧贴跟随）
    if (this.supportSubOpen) {
      renderSupportedSubPanel(
        graphics,
        panelX,
        panelY,
        screenW,
        screenH,
        mouseX,
        mouseY,
        font
      );
    }
  }

  private void renderPopupSlot(
    GuiGraphics graphics,
    Font font,
    Slot slot,
    int slotScreenX,
    int slotScreenY,
    int mouseX,
    int mouseY
  ) {
    ItemStack stack = slot.getItem();
    if (!stack.isEmpty()) {
      graphics.renderItem(stack, slotScreenX, slotScreenY);
      graphics.renderItemDecorations(font, stack, slotScreenX, slotScreenY);
    }
    if (isHovering(slotScreenX, slotScreenY, 16, 16, mouseX, mouseY)) {
      AbstractContainerScreen.renderSlotHighlight(
        graphics,
        slotScreenX,
        slotScreenY,
        0
      );
    }
  }

  private void renderSupportedSubPanel(
    GuiGraphics graphics,
    int panelX,
    int panelY,
    int screenW,
    int screenH,
    int mouseX,
    int mouseY,
    Font font
  ) {
    List<MachineUpgradeType> supported = supportedTypes();
    int subH = subPanelHeight(supported.size());
    int[] subPos = resolveSubPanelPos(panelX, panelY, screenW, screenH, subH);
    int subX = subPos[0];
    int subY = subPos[1];

    VanillaGuiWidgets.drawRoundedWindow(graphics, subX, subY, SUB_WIDTH, subH);
    graphics.drawString(
      font,
      Component.translatable("gui.coraconic.upgrade.supported_title"),
      subX + 6,
      subY + 6,
      VANILLA_TITLE_COLOR,
      false
    );
    renderCloseButton(
      graphics,
      subX + SUB_WIDTH - 15,
      subY + 4,
      mouseX,
      mouseY,
      font
    );

    int listX = subX + SUB_LIST_X;
    int listY = subY + SUB_LIST_Y;
    int listH = Math.max(1, supported.size()) * SUB_ROW_HEIGHT + 2;
    drawSunkenWell(graphics, listX, listY, SUB_LIST_W, listH, 0xFF2B2B2B);

    if (supported.isEmpty()) {
      graphics.drawCenteredString(
        font,
        Component.translatable("gui.coraconic.upgrade.none_supported"),
        listX + SUB_LIST_W / 2,
        listY + 6,
        0xFFA0A0A0
      );
      return;
    }

    for (int i = 0; i < supported.size(); i++) {
      MachineUpgradeType type = supported.get(i);
      int rowX = listX + 1;
      int rowY = listY + 1 + i * SUB_ROW_HEIGHT;
      int rowW = SUB_LIST_W - 2;
      boolean hovered = isHovering(
        rowX,
        rowY,
        rowW,
        SUB_ROW_HEIGHT,
        mouseX,
        mouseY
      );
      if (hovered) {
        graphics.fill(rowX, rowY, rowX + rowW, rowY + SUB_ROW_HEIGHT, ROW_HOVER_BG);
      }

      graphics.renderFakeItem(new ItemStack(type.pluginItem()), rowX + 1, rowY + 1);

      int count = this.menu.getUpgradeCount(type);
      int max = MachineUpgradeTable.maxCount(type);
      String name = Component.translatable(type.translationKey()).getString();
      String capText = "×" + max;
      int capW = font.width(capText);
      int maxNameW = rowW - 22 - capW;
      if (font.width(name) > maxNameW) {
        name = font.plainSubstrByWidth(name, Math.max(4, maxNameW - 6)) + "...";
      }

      graphics.drawString(
        font,
        name,
        rowX + 19,
        rowY + 5,
        count > 0 ? 0xFF7DFF9B : BUTTON_TEXT_COLOR,
        true
      );
      graphics.drawString(
        font,
        capText,
        rowX + rowW - 2 - capW,
        rowY + 5,
        0xFFE0E0E0,
        true
      );
    }
  }

  public boolean renderTooltips(
    GuiGraphics graphics,
    int leftPos,
    int topPos,
    int screenW,
    int screenH,
    int mouseX,
    int mouseY,
    Font font
  ) {
    if (isHoveringToggleButton(leftPos, topPos, mouseX, mouseY)) {
      graphics.renderTooltip(
        font,
        List.of(
          Component.translatable("gui.coraconic.upgrade.button_hint"),
          Component.translatable("gui.coraconic.subwindow.reset_hint")
            .withStyle(ChatFormatting.GRAY)
        ),
        Optional.empty(),
        mouseX,
        mouseY
      );
      return true;
    }

    if (!this.open) {
      return false;
    }

    int[] pos = resolvePanelPos(leftPos, topPos, screenW, screenH);
    int panelX = pos[0];
    int panelY = pos[1];

    if (
      isHovering(
        panelX + HELP_OFFSET_X,
        panelY + HELP_OFFSET_Y,
        CLOSE_SIZE,
        CLOSE_SIZE,
        mouseX,
        mouseY
      )
    ) {
      graphics.renderTooltip(
        font,
        Component.translatable("gui.coraconic.upgrade.supported_hint"),
        mouseX,
        mouseY
      );
      return true;
    }

    List<MachineUpgradeType> installed = installedTypes();
    int maxScroll = Math.max(0, installed.size() - VISIBLE_ROWS);
    int offset = Math.max(0, Math.min(this.listScrollOffset, maxScroll));
    int rowW = maxScroll > 0 ? LIST_WIDTH - 4 : LIST_WIDTH;
    for (int i = 0; i < VISIBLE_ROWS; i++) {
      int idx = offset + i;
      if (idx >= installed.size()) {
        break;
      }
      int rowX = panelX + LIST_X;
      int rowY = panelY + LIST_Y + i * ROW_HEIGHT;
      if (isHovering(rowX, rowY, rowW, ROW_HEIGHT, mouseX, mouseY)) {
        MachineUpgradeType type = installed.get(idx);
        renderUpgradeTooltip(
          graphics,
          font,
          type,
          this.menu.getUpgradeCount(type),
          mouseX,
          mouseY,
          false
        );
        return true;
      }
    }

    if (this.supportSubOpen) {
      List<MachineUpgradeType> supported = supportedTypes();
      int subH = subPanelHeight(supported.size());
      int[] subPos = resolveSubPanelPos(
        panelX,
        panelY,
        screenW,
        screenH,
        subH
      );
      int listX = subPos[0] + SUB_LIST_X + 1;
      int listY = subPos[1] + SUB_LIST_Y + 1;
      int subRowW = SUB_LIST_W - 2;
      for (int i = 0; i < supported.size(); i++) {
        int rowY = listY + i * SUB_ROW_HEIGHT;
        if (isHovering(listX, rowY, subRowW, SUB_ROW_HEIGHT, mouseX, mouseY)) {
          MachineUpgradeType type = supported.get(i);
          renderUpgradeTooltip(
            graphics,
            font,
            type,
            this.menu.getUpgradeCount(type),
            mouseX,
            mouseY,
            true
          );
          return true;
        }
      }
      if (isHovering(subPos[0], subPos[1], SUB_WIDTH, subH, mouseX, mouseY)) {
        return true;
      }
    }
    return isHovering(panelX, panelY, PANEL_WIDTH, PANEL_HEIGHT, mouseX, mouseY);
  }

  private void renderUpgradeTooltip(
    GuiGraphics graphics,
    Font font,
    MachineUpgradeType type,
    int count,
    int mouseX,
    int mouseY,
    boolean showMaxPreview
  ) {
    int max = MachineUpgradeTable.maxCount(type);
    int previewCount = showMaxPreview ? max : count;
    double mult = MachineUpgradeTable.multiplier(type, previewCount);
    Component detailLine;
    if (type == MachineUpgradeType.BACKFILL) {
      boolean isChunkDestroyer = this.menu instanceof ChunkDestroyerMenu;
      String key = isChunkDestroyer
        ? (showMaxPreview
            ? "gui.coraconic.upgrade.supported_chunk_backfill_hint"
            : "gui.coraconic.upgrade.chunk_backfill_active_hint")
        : (showMaxPreview
            ? "gui.coraconic.upgrade.supported_backfill_hint"
            : "gui.coraconic.upgrade.backfill_active_hint");
      detailLine = Component.translatable(key).withStyle(ChatFormatting.GRAY);
    } else if (type == MachineUpgradeType.SOLIDIFICATION) {
      detailLine = Component.translatable(
        showMaxPreview
          ? "gui.coraconic.upgrade.supported_solidification_hint"
          : "gui.coraconic.upgrade.solidification_active_hint"
      ).withStyle(ChatFormatting.GRAY);
    } else if (type == MachineUpgradeType.BOUNDARY) {
      detailLine = Component.translatable(
        showMaxPreview
          ? "gui.coraconic.upgrade.supported_boundary_hint"
          : "gui.coraconic.upgrade.boundary_active_hint"
      ).withStyle(ChatFormatting.GRAY);
    } else if (type == MachineUpgradeType.DEWATERING) {
      detailLine = Component.translatable(
        showMaxPreview
          ? "gui.coraconic.upgrade.supported_dewatering_hint"
          : "gui.coraconic.upgrade.dewatering_active_hint"
      ).withStyle(ChatFormatting.GRAY);
    } else if (type == MachineUpgradeType.FILTER) {
      detailLine = Component.translatable(
        showMaxPreview
          ? "gui.coraconic.upgrade.supported_filter_hint"
          : "gui.coraconic.upgrade.filter_active_hint"
      ).withStyle(ChatFormatting.GRAY);
    } else if (type == MachineUpgradeType.BATCH) {
      detailLine = Component.translatable(
        showMaxPreview
          ? "gui.coraconic.upgrade.supported_batch_max"
          : "gui.coraconic.upgrade.batch_limit_hint",
        MachineUpgradeTable.batchSize(previewCount)
      ).withStyle(ChatFormatting.GRAY);
    } else if (type == MachineUpgradeType.CAPACITY) {
      detailLine = Component.translatable(
        showMaxPreview
          ? "gui.coraconic.upgrade.supported_capacity_max"
          : "gui.coraconic.upgrade.capacity_mult_hint",
        MachineUpgradeTable.capacityMultiplier(previewCount)
      ).withStyle(ChatFormatting.GRAY);
    } else {
      detailLine = Component.translatable(
        showMaxPreview
          ? "gui.coraconic.upgrade.supported_mult_max"
          : "gui.coraconic.upgrade.multiplier_hint",
        String.format("%.2fx", mult)
      ).withStyle(ChatFormatting.GRAY);
    }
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
  }

  public boolean handleToggleClick(
    double mouseX,
    double mouseY,
    int button,
    int leftPos,
    int topPos,
    int screenW,
    int screenH
  ) {
    if (!isHoveringToggleButton(leftPos, topPos, mouseX, mouseY)) {
      return false;
    }
    this.suppressNextRelease = true;
    if (button == 0) {
      this.open = !this.open;
      if (!this.open) {
        this.supportSubOpen = false;
        this.dragging = false;
      } else {
        syncPopupPosition(leftPos, topPos, screenW, screenH);
      }
      syncPopupVisibility(this.open);
      playClickSound();
    } else if (button == 1) {
      GuiSubWindowLayout.resetOffset(
        GuiSubWindowLayout.UPGRADE_KEY,
        DEFAULT_OFFSET_X,
        DEFAULT_OFFSET_Y
      );
      syncPopupPosition(leftPos, topPos, screenW, screenH);
      playClickSound();
    }
    return true;
  }

  /**
   * 处理已打开面板及二级菜单鼠标点击；返回 true 表示事件已消费，返回 false 表示落到槽位或外部。
   */
  public boolean mouseClicked(
    double mouseX,
    double mouseY,
    int button,
    int leftPos,
    int topPos,
    int screenW,
    int screenH
  ) {
    if (!this.open) {
      return false;
    }

    int[] pos = resolvePanelPos(leftPos, topPos, screenW, screenH);
    int panelX = pos[0];
    int panelY = pos[1];

    // 先检查二级「支持插件」浮窗点击
    if (this.supportSubOpen) {
      int subH = subPanelHeight();
      int[] subPos = resolveSubPanelPos(
        panelX,
        panelY,
        screenW,
        screenH,
        subH
      );
      if (isHovering(subPos[0], subPos[1], SUB_WIDTH, subH, mouseX, mouseY)) {
        this.suppressNextRelease = true;
        if (
          button == 0 &&
          isHovering(
            subPos[0] + SUB_WIDTH - 15,
            subPos[1] + 4,
            CLOSE_SIZE,
            CLOSE_SIZE,
            mouseX,
            mouseY
          )
        ) {
          this.supportSubOpen = false;
          playClickSound();
        }
        return true;
      }
    }

    // 面板外部放行（不阻断主界面/背包或 I/O 面板交互）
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

    // 支持插件二级菜单按钮 (?)
    if (
      isHovering(
        panelX + HELP_OFFSET_X,
        panelY + HELP_OFFSET_Y,
        CLOSE_SIZE,
        CLOSE_SIZE,
        mouseX,
        mouseY
      )
    ) {
      if (button == 0) {
        this.supportSubOpen = !this.supportSubOpen;
        playClickSound();
      }
      return true;
    }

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

    // 顶部标题栏左键拖动
    if (
      button == 0 &&
      isHovering(panelX, panelY, PANEL_WIDTH, TITLE_DRAG_HEIGHT, mouseX, mouseY)
    ) {
      this.dragging = true;
      this.dragGrabX = mouseX - panelX;
      this.dragGrabY = mouseY - panelY;
      return true;
    }

    // 选择已安装的升级项目行
    List<MachineUpgradeType> installed = installedTypes();
    int maxScroll = Math.max(0, installed.size() - VISIBLE_ROWS);
    int offset = Math.max(0, Math.min(this.listScrollOffset, maxScroll));
    int rowW = maxScroll > 0 ? LIST_WIDTH - 4 : LIST_WIDTH;
    for (int i = 0; i < VISIBLE_ROWS; i++) {
      int idx = offset + i;
      if (idx >= installed.size()) {
        break;
      }
      int rowX = panelX + LIST_X;
      int rowY = panelY + LIST_Y + i * ROW_HEIGHT;
      if (isHovering(rowX, rowY, rowW, ROW_HEIGHT, mouseX, mouseY)) {
        if (button == 0) {
          this.selectedType = installed.get(idx);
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
      if (
        button == 0 &&
        this.selectedType != null &&
        this.menu.getUpgradeCount(this.selectedType) > 0
      ) {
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

  public boolean mouseDragged(
    double mouseX,
    double mouseY,
    int button,
    int leftPos,
    int topPos,
    int screenW,
    int screenH
  ) {
    if (!this.open || !this.dragging || button != 0) {
      return false;
    }
    int rawX = (int) Math.round(mouseX - this.dragGrabX);
    int rawY = (int) Math.round(mouseY - this.dragGrabY);
    int[] clamped = GuiSubWindowLayout.resolveClampedPosition(
      0,
      0,
      rawX,
      rawY,
      PANEL_WIDTH,
      PANEL_HEIGHT,
      0,
      screenW,
      screenH
    );
    GuiSubWindowLayout.setOffset(
      GuiSubWindowLayout.UPGRADE_KEY,
      clamped[0] - leftPos,
      clamped[1] - topPos
    );
    syncPopupPosition(leftPos, topPos, screenW, screenH);
    return true;
  }

  public boolean mouseReleased() {
    if (this.dragging) {
      this.dragging = false;
      this.suppressNextRelease = false;
      GuiSubWindowLayout.save();
      return true;
    }
    if (this.suppressNextRelease) {
      this.suppressNextRelease = false;
      return true;
    }
    return false;
  }

  public boolean mouseScrolled(
    double mouseX,
    double mouseY,
    double scrollY,
    int leftPos,
    int topPos,
    int screenW,
    int screenH
  ) {
    if (!this.open) {
      return false;
    }
    int[] pos = resolvePanelPos(leftPos, topPos, screenW, screenH);
    int panelX = pos[0];
    int panelY = pos[1];
    if (
      isHovering(
        panelX + LIST_X,
        panelY + LIST_Y,
        LIST_WIDTH,
        LIST_HEIGHT,
        mouseX,
        mouseY
      )
    ) {
      int maxScroll = Math.max(0, installedTypes().size() - VISIBLE_ROWS);
      if (maxScroll > 0) {
        int delta = scrollY > 0 ? -1 : 1;
        this.listScrollOffset = Math.max(
          0,
          Math.min(maxScroll, this.listScrollOffset + delta)
        );
        return true;
      }
    }
    return false;
  }

  public boolean keyPressed(int keyCode) {
    if (this.open && keyCode == GLFW.GLFW_KEY_ESCAPE) {
      if (this.supportSubOpen) {
        this.supportSubOpen = false;
      } else {
        close();
      }
      return true;
    }
    return false;
  }

  private int[] resolvePanelPos(
    int leftPos,
    int topPos,
    int screenW,
    int screenH
  ) {
    GuiSubWindowLayout.Offset offset = GuiSubWindowLayout.getOffset(
      GuiSubWindowLayout.UPGRADE_KEY,
      DEFAULT_OFFSET_X,
      DEFAULT_OFFSET_Y
    );
    return GuiSubWindowLayout.resolveClampedPosition(
      leftPos,
      topPos,
      offset.x(),
      offset.y(),
      PANEL_WIDTH,
      PANEL_HEIGHT,
      0,
      screenW,
      screenH
    );
  }

  private static int[] resolveSubPanelPos(
    int panelX,
    int panelY,
    int screenW,
    int screenH,
    int subH
  ) {
    int leftX = panelX - SUB_WIDTH - 4;
    int rightX = panelX + PANEL_WIDTH + 4;
    int subX;
    if (leftX >= 4) {
      subX = leftX;
    } else if (screenW > 0 && rightX + SUB_WIDTH <= screenW - 4) {
      subX = rightX;
    } else if (screenW > 0) {
      subX = Math.max(4, Math.min(screenW - SUB_WIDTH - 4, leftX));
    } else {
      subX = leftX;
    }
    int subY = screenH > 0
      ? Math.max(4, Math.min(screenH - subH - 4, panelY))
      : panelY;
    return new int[] { subX, subY };
  }

  private List<MachineUpgradeType> installedTypes() {
    List<MachineUpgradeType> list = new ArrayList<>(MachineUpgradeType.COUNT);
    for (MachineUpgradeType type : MachineUpgradeType.values()) {
      if (this.menu.getUpgradeCount(type) > 0) {
        list.add(type);
      }
    }
    return list;
  }

  private List<MachineUpgradeType> supportedTypes() {
    List<MachineUpgradeType> list = new ArrayList<>(MachineUpgradeType.COUNT);
    for (MachineUpgradeType type : MachineUpgradeType.values()) {
      if (this.menu.supportsUpgrade(type)) {
        list.add(type);
      }
    }
    return list;
  }

  private void syncSelectedType(List<MachineUpgradeType> installed) {
    if (installed.isEmpty()) {
      this.selectedType = null;
      return;
    }
    if (
      this.selectedType == null ||
      this.menu.getUpgradeCount(this.selectedType) <= 0
    ) {
      this.selectedType = installed.getFirst();
    }
  }

  private static final ResourceLocation PANEL_BUTTONS_TEXTURE =
    ResourceLocation.fromNamespaceAndPath(
      CoraconicTech.MODID,
      "textures/gui/panel_buttons.png"
    );
  private static final int PANEL_BUTTONS_TEX_SIZE = 22;

  private void renderHelpButton(
    GuiGraphics graphics,
    int panelX,
    int panelY,
    int mouseX,
    int mouseY,
    Font font
  ) {
    int x = panelX + HELP_OFFSET_X;
    int y = panelY + HELP_OFFSET_Y;
    boolean hovered = isHovering(x, y, CLOSE_SIZE, CLOSE_SIZE, mouseX, mouseY);
    int u = (this.supportSubOpen || hovered) ? CLOSE_SIZE : 0;
    graphics.blit(
      PANEL_BUTTONS_TEXTURE,
      x,
      y,
      u,
      CLOSE_SIZE,
      CLOSE_SIZE,
      CLOSE_SIZE,
      PANEL_BUTTONS_TEX_SIZE,
      PANEL_BUTTONS_TEX_SIZE
    );
  }

  private static void renderCloseButton(
    GuiGraphics graphics,
    int x,
    int y,
    int mouseX,
    int mouseY,
    Font font
  ) {
    boolean hovered = isHovering(x, y, CLOSE_SIZE, CLOSE_SIZE, mouseX, mouseY);
    int u = hovered ? CLOSE_SIZE : 0;
    graphics.blit(
      PANEL_BUTTONS_TEXTURE,
      x,
      y,
      u,
      0,
      CLOSE_SIZE,
      CLOSE_SIZE,
      PANEL_BUTTONS_TEX_SIZE,
      PANEL_BUTTONS_TEX_SIZE
    );
  }

  private int subPanelHeight() {
    return subPanelHeight(supportedTypes().size());
  }

  private static int subPanelHeight(int supportedCount) {
    return SUB_LIST_Y + Math.max(1, supportedCount) * SUB_ROW_HEIGHT + 8;
  }

  private int resolveToggleX(int leftPos) {
    return this.hasCustomTogglePos ? this.customToggleX : Math.max(2, leftPos - TOGGLE_OFFSET_X);
  }

  private int resolveToggleY(int topPos) {
    return this.hasCustomTogglePos ? this.customToggleY : (topPos + TOGGLE_OFFSET_Y);
  }

  private boolean isHoveringToggleButton(
    int leftPos,
    int topPos,
    double mouseX,
    double mouseY
  ) {
    return isHovering(
      resolveToggleX(leftPos),
      resolveToggleY(topPos),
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

  private static void drawSunkenWell(
    GuiGraphics graphics,
    int x,
    int y,
    int w,
    int h,
    int fillColor
  ) {
    graphics.fill(x, y, x + w, y + h, fillColor);
    graphics.fill(x, y, x + w - 1, y + 1, 0xFF373737);
    graphics.fill(x, y, x + 1, y + h - 1, 0xFF373737);
    graphics.fill(x + 1, y + h - 1, x + w, y + h, 0xFFFFFFFF);
    graphics.fill(x + w - 1, y + 1, x + w, y + h, 0xFFFFFFFF);
  }

  private static void playClickSound() {
    Minecraft.getInstance()
      .getSoundManager()
      .play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
  }
}
