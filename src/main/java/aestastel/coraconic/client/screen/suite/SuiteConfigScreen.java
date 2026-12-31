/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.client.screen.suite;

import aestastel.coraconic.client.event.SuiteConfigKeyHandler;
import aestastel.coraconic.client.event.SuiteTooltipEvents;
import aestastel.coraconic.client.screen.widget.VanillaGuiWidgets;
import aestastel.coraconic.common.item.ModDataComponents;
import aestastel.coraconic.common.network.C2SSetSuiteNameColorPayload;
import aestastel.coraconic.common.network.C2SToggleSuiteAugmentPayload;
import aestastel.coraconic.common.suite.EquipmentSuiteData;
import aestastel.coraconic.common.suite.InstalledAugmentEntry;
import aestastel.coraconic.common.suite.SuiteAugment;
import aestastel.coraconic.common.suite.SuiteAugmentRegistry;
import aestastel.coraconic.common.suite.SuiteNameColor;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * 升级套件配置界面（默认热键 L 打开）：
 * 左侧列出玩家身上及背包中所有已安装升级套件的装备，
 * 右侧提供单个模块开关及全开/全关快捷控制。
 */
public class SuiteConfigScreen extends Screen {

  private static final int WINDOW_WIDTH = 324;
  private static final int WINDOW_HEIGHT = 240;

  private static final int LEFT_LIST_X = 8;
  private static final int LEFT_LIST_Y = 24;
  private static final int LEFT_LIST_W = 118;
  private static final int LEFT_LIST_H = 208;
  private static final int EQUIP_ROW_H = 30;
  private static final int EQUIP_VISIBLE_ROWS = 6;

  private static final int RIGHT_PANEL_X = 132;
  private static final int RIGHT_PANEL_Y = 24;
  private static final int RIGHT_PANEL_W = 184;
  private static final int RIGHT_PANEL_H = 208;

  private static final int COLOR_BAR_Y_OFFSET = 34;
  private static final int COLOR_BAR_H = 22;
  private static final int MODULE_LIST_Y_OFFSET = 60;
  private static final int MODULE_LIST_H = RIGHT_PANEL_H - MODULE_LIST_Y_OFFSET - 4;
  private static final int MODULE_ROW_H = 28;
  private static final int MODULE_VISIBLE_ROWS = 5;

  private static final int[] PRESET_COLORS = new int[] {
    0xFFFFFF,
    0xFF5555,
    0xECAA4D,
    0xFFFF55,
    0x54FB0D,
    0x54D2CA,
    0x55AAFF,
    0xBA76F9,
  };

  private static final ResourceLocation PANEL_BUTTONS_TEXTURE =
    ResourceLocation.fromNamespaceAndPath(
      aestastel.coraconic.CoraconicTech.MODID,
      "textures/gui/panel_buttons.png"
    );
  private static final int PANEL_BUTTONS_TEX_SIZE = 22;
  private static final int CLOSE_BTN_SIZE = 11;

  private int leftPos;
  private int topPos;
  private int selectedInventorySlot = -1;
  private int equipScroll = 0;
  private int moduleScroll = 0;
  @Nullable
  private EditBox hexColorBox;
  private int syncedHexSlot = -1;
  private boolean suppressingHexChange;

  public SuiteConfigScreen() {
    super(Component.translatable("gui.coraconic.suite_config.title"));
  }

  @Override
  public boolean isPauseScreen() {
    return false;
  }

  @Override
  protected void init() {
    super.init();
    this.leftPos = (this.width - WINDOW_WIDTH) / 2;
    this.topPos = (this.height - WINDOW_HEIGHT) / 2;

    int rx = this.leftPos + RIGHT_PANEL_X;
    int ry = this.topPos + RIGHT_PANEL_Y;
    int hexX = rx + RIGHT_PANEL_W - 48;
    int hexY = ry + COLOR_BAR_Y_OFFSET + 4;
    this.hexColorBox = new EditBox(
      this.font,
      hexX,
      hexY,
      43,
      14,
      Component.literal("HEX")
    );
    this.hexColorBox.setMaxLength(7);
    this.hexColorBox.setFilter(s -> s.matches("^#?[0-9a-fA-F]{0,6}$"));
    this.hexColorBox.setResponder(this::onHexChanged);
    this.hexColorBox.setVisible(false);
    this.addRenderableWidget(this.hexColorBox);
    this.syncedHexSlot = -1;
  }

  private void onHexChanged(String text) {
    if (this.suppressingHexChange) {
      return;
    }
    String clean = text.startsWith("#") ? text.substring(1) : text;
    if (clean.length() != 6) {
      return;
    }
    int parsed;
    try {
      parsed = Integer.parseInt(clean, 16) & 0xFFFFFF;
    } catch (NumberFormatException ignored) {
      return;
    }
    EquippedItemEntry selected = resolveSelected(collectSuiteItems());
    if (selected == null) {
      return;
    }
    sendNameColor(selected, SuiteNameColor.solid(parsed), false);
  }

  private void syncHexBox(@Nullable EquippedItemEntry selected) {
    if (this.hexColorBox == null) {
      return;
    }
    boolean show =
      selected != null &&
      selected.data().nameColor().mode() == SuiteNameColor.Mode.SOLID;
    this.hexColorBox.setVisible(show);
    this.hexColorBox.active = show;
    if (show && this.syncedHexSlot != selected.inventorySlot()) {
      this.syncedHexSlot = selected.inventorySlot();
      this.suppressingHexChange = true;
      try {
        this.hexColorBox.setValue("#" + selected.data().nameColor().hexString());
      } finally {
        this.suppressingHexChange = false;
      }
    } else if (!show) {
      this.hexColorBox.setFocused(false);
      this.syncedHexSlot = -1;
    }
  }

  private record EquippedItemEntry(
    int inventorySlot,
    String slotLabelKey,
    ItemStack stack,
    EquipmentSuiteData data
  ) {}

  private record ModuleRow(
    int augmentSlot,
    InstalledAugmentEntry entry,
    @Nullable SuiteAugment augment,
    ItemStack iconStack,
    Component label
  ) {}

  private List<EquippedItemEntry> collectSuiteItems() {
    List<EquippedItemEntry> result = new ArrayList<>();
    Player player = this.minecraft != null ? this.minecraft.player : null;
    if (player == null) {
      return result;
    }
    Inventory inv = player.getInventory();
    int mainHandSlot = inv.selected;

    // 1. 穿戴护甲：头盔、胸甲、护腿、靴子
    addIfSuite(result, inv, 39, "gui.coraconic.suite_config.slot.head");
    addIfSuite(result, inv, 38, "gui.coraconic.suite_config.slot.chest");
    addIfSuite(result, inv, 37, "gui.coraconic.suite_config.slot.legs");
    addIfSuite(result, inv, 36, "gui.coraconic.suite_config.slot.feet");

    // 2. 主手、副手
    addIfSuite(
      result,
      inv,
      mainHandSlot,
      "gui.coraconic.suite_config.slot.mainhand"
    );
    addIfSuite(result, inv, 40, "gui.coraconic.suite_config.slot.offhand");

    // 3. 快捷栏与背包中其余带套件的装备
    for (int i = 0; i < 36; i++) {
      if (i == mainHandSlot) {
        continue;
      }
      addIfSuite(result, inv, i, "gui.coraconic.suite_config.slot.inventory");
    }
    return result;
  }

  private static void addIfSuite(
    List<EquippedItemEntry> out,
    Inventory inv,
    int inventorySlot,
    String slotLabelKey
  ) {
    if (inventorySlot < 0 || inventorySlot >= inv.getContainerSize()) {
      return;
    }
    ItemStack stack = inv.getItem(inventorySlot);
    if (stack.isEmpty()) {
      return;
    }
    EquipmentSuiteData data = stack.get(
      ModDataComponents.EQUIPMENT_SUITE.get()
    );
    if (data == null) {
      return;
    }
    out.add(new EquippedItemEntry(inventorySlot, slotLabelKey, stack, data));
  }

  @Nullable
  private EquippedItemEntry resolveSelected(List<EquippedItemEntry> items) {
    if (items.isEmpty()) {
      this.selectedInventorySlot = -1;
      return null;
    }
    for (EquippedItemEntry item : items) {
      if (item.inventorySlot() == this.selectedInventorySlot) {
        return item;
      }
    }
    EquippedItemEntry first = items.get(0);
    this.selectedInventorySlot = first.inventorySlot();
    this.moduleScroll = 0;
    return first;
  }

  private static List<ModuleRow> collectModules(EquipmentSuiteData data) {
    List<ModuleRow> rows = new ArrayList<>();
    List<Optional<InstalledAugmentEntry>> slots = data.slots();
    for (int i = 0; i < slots.size(); i++) {
      Optional<InstalledAugmentEntry> opt = slots.get(i);
      if (opt.isEmpty()) {
        continue;
      }
      InstalledAugmentEntry entry = opt.get();
      SuiteAugment augment = SuiteAugmentRegistry
        .getById(entry.augmentId())
        .orElse(null);
      ItemStack icon = SuiteAugmentRegistry.createItemStack(entry.augmentId());
      Component label = !icon.isEmpty()
        ? icon.getHoverName()
        : (augment != null
          ? augment.formatInstalledEntry(entry, data.coreTier())
          : Component.literal(entry.augmentId().toString()));
      rows.add(new ModuleRow(i, entry, augment, icon, label));
    }
    return rows;
  }

  private static int countEnabled(EquipmentSuiteData data) {
    int enabled = 0;
    for (InstalledAugmentEntry entry : data.installedEntries()) {
      if (entry.enabled()) {
        enabled++;
      }
    }
    return enabled;
  }

  @Override
  public void render(
    GuiGraphics graphics,
    int mouseX,
    int mouseY,
    float partialTick
  ) {
    this.renderBackground(graphics, mouseX, mouseY, partialTick);

    int wx = this.leftPos;
    int wy = this.topPos;

    // 外层圆角原版灰白窗体
    VanillaGuiWidgets.drawRoundedWindow(
      graphics,
      wx,
      wy,
      WINDOW_WIDTH,
      WINDOW_HEIGHT
    );

    // 标题与右上角关闭按钮
    graphics.drawString(
      this.font,
      this.title,
      wx + 10,
      wy + 9,
      0x404040,
      false
    );
    drawCloseButton(graphics, mouseX, mouseY);

    List<EquippedItemEntry> items = collectSuiteItems();
    EquippedItemEntry selected = resolveSelected(items);

    int maxEquipScroll = Math.max(0, items.size() - EQUIP_VISIBLE_ROWS);
    if (this.equipScroll > maxEquipScroll) {
      this.equipScroll = maxEquipScroll;
    }

    // 左侧装备列表凹槽
    int lx = wx + LEFT_LIST_X;
    int ly = wy + LEFT_LIST_Y;
    drawInsetPanel(graphics, lx, ly, LEFT_LIST_W, LEFT_LIST_H);

    // 右侧模块配置凹槽
    int rx = wx + RIGHT_PANEL_X;
    int ry = wy + RIGHT_PANEL_Y;
    drawInsetPanel(graphics, rx, ry, RIGHT_PANEL_W, RIGHT_PANEL_H);

    Component hoveredTooltip = null;
    ItemStack hoveredItemTooltip = ItemStack.EMPTY;

    if (items.isEmpty()) {
      graphics.drawCenteredString(
        this.font,
        Component.translatable("gui.coraconic.suite_config.empty"),
        wx + WINDOW_WIDTH / 2,
        wy + WINDOW_HEIGHT / 2 - 4,
        0xFFE0E0E0
      );
      return;
    }

    // 绘制左侧装备列表
    int listInnerW = items.size() > EQUIP_VISIBLE_ROWS
      ? LEFT_LIST_W - 8
      : LEFT_LIST_W - 4;
    for (int vis = 0; vis < EQUIP_VISIBLE_ROWS; vis++) {
      int idx = this.equipScroll + vis;
      if (idx >= items.size()) {
        break;
      }
      EquippedItemEntry eq = items.get(idx);
      int rowX = lx + 2;
      int rowY = ly + 2 + vis * EQUIP_ROW_H;
      int rowH = EQUIP_ROW_H - 2;
      boolean isSelected = eq.inventorySlot() == this.selectedInventorySlot;
      boolean isHovered =
        mouseX >= rowX &&
        mouseX < rowX + listInnerW &&
        mouseY >= rowY &&
        mouseY < rowY + rowH;

      int bgColor = isSelected
        ? 0xFF475569
        : (isHovered ? 0xFF3E4652 : 0xFF2D333B);
      graphics.fill(rowX, rowY, rowX + listInnerW, rowY + rowH, bgColor);

      // 左侧核心等级色条
      int tierColor = 0xFF000000 | eq.data().coreTier().colorRgb();
      graphics.fill(rowX, rowY, rowX + 3, rowY + rowH, tierColor);
      if (isSelected) {
        graphics.renderOutline(rowX, rowY, listInnerW, rowH, tierColor);
      }

      // 物品图标
      graphics.renderItem(eq.stack(), rowX + 5, rowY + 6);

      // 物品名称 + 部位与启用计数
      int textX = rowX + 24;
      int maxTextW = listInnerW - 27;
      String nameStr = this.font.plainSubstrByWidth(
        eq.stack().getHoverName().getString(),
        maxTextW
      );
      graphics.drawString(
        this.font,
        nameStr,
        textX,
        rowY + 4,
        isSelected ? 0xFFFFFFFF : 0xFFE2E8F0,
        false
      );

      int total = eq.data().installedCount();
      int enabledCount = countEnabled(eq.data());
      Component subText = Component.translatable(
        eq.slotLabelKey()
      ).append(" · " + enabledCount + "/" + total);
      graphics.drawString(
        this.font,
        this.font.plainSubstrByWidth(subText.getString(), maxTextW),
        textX,
        rowY + 15,
        0xFFA0AEC0,
        false
      );

      if (isHovered && mouseX < rowX + 23) {
        hoveredItemTooltip = eq.stack();
      }
    }

    if (items.size() > EQUIP_VISIBLE_ROWS) {
      drawScrollbar(
        graphics,
        lx + LEFT_LIST_W - 5,
        ly + 2,
        LEFT_LIST_H - 4,
        this.equipScroll,
        items.size(),
        EQUIP_VISIBLE_ROWS
      );
    }

    // 绘制右侧模块面板
    if (selected != null) {
      List<ModuleRow> modules = collectModules(selected.data());
      int maxModScroll = Math.max(0, modules.size() - MODULE_VISIBLE_ROWS);
      if (this.moduleScroll > maxModScroll) {
        this.moduleScroll = maxModScroll;
      }

      // 顶部选中装备摘要栏
      int headerX = rx + 2;
      int headerY = ry + 2;
      int headerW = RIGHT_PANEL_W - 4;
      int headerH = 30;
      graphics.fill(
        headerX,
        headerY,
        headerX + headerW,
        headerY + headerH,
        0xFF252B33
      );
      graphics.renderItem(selected.stack(), headerX + 4, headerY + 7);

      int btnW = 28;
      int btnH = 13;
      int offBtnX = headerX + headerW - btnW - 3;
      int onBtnX = offBtnX - btnW - 3;
      int btnY = headerY + 8;

      int titleMaxW = onBtnX - (headerX + 24) - 4;
      Component hoverTitle = selected.stack().getHoverName();
      if (this.font.width(hoverTitle.getString()) <= Math.max(20, titleMaxW)) {
        graphics.drawString(
          this.font,
          hoverTitle,
          headerX + 24,
          headerY + 5,
          0xFFFFFFFF,
          false
        );
      } else {
        String clippedTitle = this.font.plainSubstrByWidth(
          hoverTitle.getString(),
          Math.max(20, titleMaxW)
        );
        graphics.drawString(
          this.font,
          clippedTitle,
          headerX + 24,
          headerY + 5,
          0xFFFFFFFF,
          false
        );
      }
      Component tierLabel = Component.translatable(
        selected.data().coreTier().tooltipTitleKey()
      );
      graphics.drawString(
        this.font,
        this.font.plainSubstrByWidth(
          tierLabel.getString(),
          Math.max(20, titleMaxW)
        ),
        headerX + 24,
        headerY + 16,
        0xFF000000 | selected.data().coreTier().colorRgb(),
        false
      );

      boolean hasModules = !modules.isEmpty();
      drawMiniButton(
        graphics,
        onBtnX,
        btnY,
        btnW,
        btnH,
        Component.translatable("gui.coraconic.suite_config.all_on"),
        hasModules,
        mouseX,
        mouseY,
        0xFF2E7D32
      );
      drawMiniButton(
        graphics,
        offBtnX,
        btnY,
        btnW,
        btnH,
        Component.translatable("gui.coraconic.suite_config.all_off"),
        hasModules,
        mouseX,
        mouseY,
        0xFF7F1D1D
      );

      // 名称色彩配置栏（默认 / 纯色 / 整体循环 / 逐字滚动）
      syncHexBox(selected);
      int cbarX = rx + 2;
      int cbarY = ry + COLOR_BAR_Y_OFFSET;
      int cbarW = RIGHT_PANEL_W - 4;
      graphics.fill(cbarX, cbarY, cbarX + cbarW, cbarY + COLOR_BAR_H, 0xFF21262D);
      graphics.renderOutline(cbarX, cbarY, cbarW, COLOR_BAR_H, 0xFF374151);

      SuiteNameColor nameColor = selected.data().nameColor();
      int modeBtnX = cbarX + 3;
      int modeBtnY = cbarY + 4;
      int modeBtnW = 36;
      int modeBtnH = 14;
      drawMiniButton(
        graphics,
        modeBtnX,
        modeBtnY,
        modeBtnW,
        modeBtnH,
        Component.translatable(nameColor.mode().translationKey()),
        true,
        mouseX,
        mouseY,
        0xFF334155
      );
      if (
        mouseX >= modeBtnX &&
        mouseX < modeBtnX + modeBtnW &&
        mouseY >= modeBtnY &&
        mouseY < modeBtnY + modeBtnH
      ) {
        hoveredTooltip = Component.translatable(
          "gui.coraconic.suite_config.color_mode.hint"
        );
      }

      if (nameColor.mode() == SuiteNameColor.Mode.SOLID) {
        int swatchStartX = modeBtnX + modeBtnW + 4;
        int swatchY = cbarY + 6;
        int swatchSize = 10;
        int swatchStep = 11;
        for (int s = 0; s < PRESET_COLORS.length; s++) {
          int sx = swatchStartX + s * swatchStep;
          int rgb = PRESET_COLORS[s];
          graphics.fill(
            sx,
            swatchY,
            sx + swatchSize,
            swatchY + swatchSize,
            0xFF000000 | rgb
          );
          if ((nameColor.rgb() & 0xFFFFFF) == rgb) {
            graphics.renderOutline(
              sx - 1,
              swatchY - 1,
              swatchSize + 2,
              swatchSize + 2,
              0xFFFFFFFF
            );
          }
        }
        if (this.hexColorBox != null) {
          this.hexColorBox.render(graphics, mouseX, mouseY, partialTick);
        }
      } else {
        Component preview = Component.translatable(
          nameColor.mode().translationKey()
        );
        Component styledPreview = SuiteTooltipEvents.formatSuiteNameColor(
          preview,
          nameColor
        );
        graphics.drawString(
          this.font,
          styledPreview,
          modeBtnX + modeBtnW + 6,
          cbarY + 7,
          0xFFE2E8F0,
          false
        );
      }

      int modTop = ry + MODULE_LIST_Y_OFFSET;
      if (modules.isEmpty()) {
        graphics.drawCenteredString(
          this.font,
          Component.translatable("gui.coraconic.suite_config.no_modules"),
          rx + RIGHT_PANEL_W / 2,
          modTop + MODULE_LIST_H / 2 - 4,
          0xFF94A3B8
        );
      } else {
        int modInnerW = modules.size() > MODULE_VISIBLE_ROWS
          ? RIGHT_PANEL_W - 8
          : RIGHT_PANEL_W - 4;
        for (int vis = 0; vis < MODULE_VISIBLE_ROWS; vis++) {
          int idx = this.moduleScroll + vis;
          if (idx >= modules.size()) {
            break;
          }
          ModuleRow row = modules.get(idx);
          int rowX = rx + 2;
          int rowY = modTop + vis * MODULE_ROW_H;
          int rowH = MODULE_ROW_H - 2;
          boolean enabled = row.entry().enabled();
          boolean isHovered =
            mouseX >= rowX &&
            mouseX < rowX + modInnerW &&
            mouseY >= rowY &&
            mouseY < rowY + rowH;

          int rowBg = isHovered
            ? (enabled ? 0xFF3A4856 : 0xFF333840)
            : (enabled ? 0xFF2D3742 : 0xFF252930);
          graphics.fill(rowX, rowY, rowX + modInnerW, rowY + rowH, rowBg);
          graphics.renderOutline(
            rowX,
            rowY,
            modInnerW,
            rowH,
            enabled ? 0xFF475569 : 0xFF374151
          );

          // 模块图标
          if (!row.iconStack().isEmpty()) {
            graphics.renderItem(row.iconStack(), rowX + 4, rowY + 5);
          }

          // 右侧开关药丸
          int toggleW = 34;
          int toggleH = 14;
          int toggleX = rowX + modInnerW - toggleW - 4;
          int toggleY = rowY + (rowH - toggleH) / 2;
          drawTogglePill(graphics, toggleX, toggleY, toggleW, toggleH, enabled);

          // 模块名称（仅显示模块本身名称）
          int textX = rowX + 24;
          int maxLabelW = toggleX - textX - 4;
          Component displayLabel = row.label();
          String fullLabel = displayLabel.getString();
          int maxW = Math.max(20, maxLabelW);
          if (this.font.width(fullLabel) <= maxW) {
            graphics.drawString(
              this.font,
              fullLabel,
              textX,
              rowY + 9,
              enabled ? 0xFFFFFFFF : 0xFF8B949E,
              false
            );
          } else {
            String clipped = this.font.plainSubstrByWidth(fullLabel, maxW);
            graphics.drawString(
              this.font,
              clipped,
              textX,
              rowY + 9,
              enabled ? 0xFFFFFFFF : 0xFF8B949E,
              false
            );
          }

          if (isHovered) {
            if (mouseX < rowX + 22 && !row.iconStack().isEmpty()) {
              hoveredItemTooltip = row.iconStack();
            } else {
              hoveredTooltip = displayLabel
                .copy()
                .append(" — ")
                .append(
                  Component.translatable(
                    enabled
                      ? "gui.coraconic.suite_config.state.on"
                      : "gui.coraconic.suite_config.state.off"
                  )
                );
            }
          }
        }

        if (modules.size() > MODULE_VISIBLE_ROWS) {
          drawScrollbar(
            graphics,
            rx + RIGHT_PANEL_W - 5,
            modTop,
            MODULE_LIST_H,
            this.moduleScroll,
            modules.size(),
            MODULE_VISIBLE_ROWS
          );
        }
      }
    }

    if (!hoveredItemTooltip.isEmpty()) {
      graphics.renderTooltip(this.font, hoveredItemTooltip, mouseX, mouseY);
    } else if (hoveredTooltip != null) {
      graphics.renderTooltip(this.font, hoveredTooltip, mouseX, mouseY);
    }
  }

  private void drawCloseButton(GuiGraphics graphics, int mouseX, int mouseY) {
    int bx = this.leftPos + WINDOW_WIDTH - CLOSE_BTN_SIZE - 6;
    int by = this.topPos + 6;
    boolean hovered =
      mouseX >= bx &&
      mouseX < bx + CLOSE_BTN_SIZE &&
      mouseY >= by &&
      mouseY < by + CLOSE_BTN_SIZE;
    int u = hovered ? CLOSE_BTN_SIZE : 0;
    graphics.blit(
      PANEL_BUTTONS_TEXTURE,
      bx,
      by,
      u,
      0,
      CLOSE_BTN_SIZE,
      CLOSE_BTN_SIZE,
      PANEL_BUTTONS_TEX_SIZE,
      PANEL_BUTTONS_TEX_SIZE
    );
  }

  private static void drawInsetPanel(
    GuiGraphics graphics,
    int x,
    int y,
    int w,
    int h
  ) {
    graphics.fill(x, y, x + w, y + h, 0xFF1E232A);
    graphics.fill(x, y, x + w, y + 1, 0xFF373737);
    graphics.fill(x, y, x + 1, y + h, 0xFF373737);
    graphics.fill(x, y + h - 1, x + w, y + h, 0xFFFFFFFF);
    graphics.fill(x + w - 1, y, x + w, y + h, 0xFFFFFFFF);
  }

  private void drawMiniButton(
    GuiGraphics graphics,
    int x,
    int y,
    int w,
    int h,
    Component label,
    boolean active,
    int mouseX,
    int mouseY,
    int activeColor
  ) {
    boolean hovered =
      active &&
      mouseX >= x &&
      mouseX < x + w &&
      mouseY >= y &&
      mouseY < y + h;
    int bg = !active
      ? 0xFF374151
      : (hovered ? brighten(activeColor) : activeColor);
    graphics.fill(x, y, x + w, y + h, bg);
    graphics.renderOutline(x, y, w, h, active ? 0xFF94A3B8 : 0xFF4B5563);
    graphics.drawCenteredString(
      this.font,
      label,
      x + w / 2,
      y + 3,
      active ? 0xFFFFFFFF : 0xFF9CA3AF
    );
  }

  private void drawTogglePill(
    GuiGraphics graphics,
    int x,
    int y,
    int w,
    int h,
    boolean enabled
  ) {
    int bg = enabled ? 0xFF1E5631 : 0xFF3B3F46;
    int border = enabled ? 0xFF54FB0D : 0xFF6B7280;
    graphics.fill(x, y, x + w, y + h, bg);
    graphics.renderOutline(x, y, w, h, border);

    int knobW = 8;
    int knobX = enabled ? x + w - knobW - 2 : x + 2;
    graphics.fill(
      knobX,
      y + 2,
      knobX + knobW,
      y + h - 2,
      enabled ? 0xFF54FB0D : 0xFF9CA3AF
    );

    Component text = Component.translatable(
      enabled
        ? "gui.coraconic.suite_config.toggle.on"
        : "gui.coraconic.suite_config.toggle.off"
    );
    int textX = enabled ? x + 4 : x + knobW + 4;
    graphics.drawString(
      this.font,
      text,
      textX,
      y + 3,
      enabled ? 0xFFFFFFFF : 0xFFD1D5DB,
      false
    );
  }

  private static void drawScrollbar(
    GuiGraphics graphics,
    int x,
    int y,
    int trackH,
    int scroll,
    int total,
    int visible
  ) {
    graphics.fill(x, y, x + 3, y + trackH, 0xFF14181D);
    int thumbH = Math.max(12, (trackH * visible) / total);
    int maxScroll = Math.max(1, total - visible);
    int thumbY = y + ((trackH - thumbH) * scroll) / maxScroll;
    graphics.fill(x, thumbY, x + 3, thumbY + thumbH, 0xFF94A3B8);
  }

  private static int brighten(int argb) {
    int a = (argb >>> 24) & 0xFF;
    int r = Math.min(255, ((argb >>> 16) & 0xFF) + 28);
    int g = Math.min(255, ((argb >>> 8) & 0xFF) + 28);
    int b = Math.min(255, (argb & 0xFF) + 28);
    return (a << 24) | (r << 16) | (g << 8) | b;
  }

  @Override
  public boolean mouseClicked(double mouseX, double mouseY, int button) {
    if (button != 0) {
      return super.mouseClicked(mouseX, mouseY, button);
    }

    // 关闭按钮
    int closeX = this.leftPos + WINDOW_WIDTH - CLOSE_BTN_SIZE - 6;
    int closeY = this.topPos + 6;
    if (
      mouseX >= closeX &&
      mouseX < closeX + CLOSE_BTN_SIZE &&
      mouseY >= closeY &&
      mouseY < closeY + CLOSE_BTN_SIZE
    ) {
      playClickSound();
      this.onClose();
      return true;
    }

    List<EquippedItemEntry> items = collectSuiteItems();
    if (items.isEmpty()) {
      return super.mouseClicked(mouseX, mouseY, button);
    }

    // 左侧装备选择
    int lx = this.leftPos + LEFT_LIST_X;
    int ly = this.topPos + LEFT_LIST_Y;
    int listInnerW = items.size() > EQUIP_VISIBLE_ROWS
      ? LEFT_LIST_W - 8
      : LEFT_LIST_W - 4;
    for (int vis = 0; vis < EQUIP_VISIBLE_ROWS; vis++) {
      int idx = this.equipScroll + vis;
      if (idx >= items.size()) {
        break;
      }
      int rowX = lx + 2;
      int rowY = ly + 2 + vis * EQUIP_ROW_H;
      int rowH = EQUIP_ROW_H - 2;
      if (
        mouseX >= rowX &&
        mouseX < rowX + listInnerW &&
        mouseY >= rowY &&
        mouseY < rowY + rowH
      ) {
        EquippedItemEntry clicked = items.get(idx);
        if (this.selectedInventorySlot != clicked.inventorySlot()) {
          this.selectedInventorySlot = clicked.inventorySlot();
          this.moduleScroll = 0;
          playClickSound();
        }
        return true;
      }
    }

    EquippedItemEntry selected = resolveSelected(items);
    if (selected == null) {
      return super.mouseClicked(mouseX, mouseY, button);
    }

    int rx = this.leftPos + RIGHT_PANEL_X;
    int ry = this.topPos + RIGHT_PANEL_Y;

    // 名称色彩模式切换按钮与纯色色块
    int cbarX = rx + 2;
    int cbarY = ry + COLOR_BAR_Y_OFFSET;
    int modeBtnX = cbarX + 3;
    int modeBtnY = cbarY + 4;
    int modeBtnW = 36;
    int modeBtnH = 14;
    if (
      mouseX >= modeBtnX &&
      mouseX < modeBtnX + modeBtnW &&
      mouseY >= modeBtnY &&
      mouseY < modeBtnY + modeBtnH
    ) {
      SuiteNameColor cur = selected.data().nameColor();
      SuiteNameColor.Mode nextMode = cur.mode().next();
      SuiteNameColor nextColor = new SuiteNameColor(nextMode, cur.rgb());
      sendNameColor(selected, nextColor, true);
      syncHexBox(selected);
      return true;
    }
    if (selected.data().nameColor().mode() == SuiteNameColor.Mode.SOLID) {
      int swatchStartX = modeBtnX + modeBtnW + 4;
      int swatchY = cbarY + 6;
      int swatchSize = 10;
      int swatchStep = 11;
      for (int s = 0; s < PRESET_COLORS.length; s++) {
        int sx = swatchStartX + s * swatchStep;
        if (
          mouseX >= sx &&
          mouseX < sx + swatchSize &&
          mouseY >= swatchY &&
          mouseY < swatchY + swatchSize
        ) {
          int rgb = PRESET_COLORS[s];
          sendNameColor(selected, SuiteNameColor.solid(rgb), true);
          if (this.hexColorBox != null) {
            this.suppressingHexChange = true;
            try {
              this.hexColorBox.setValue(
                String.format(Locale.ROOT, "#%06X", rgb)
              );
            } finally {
              this.suppressingHexChange = false;
            }
          }
          return true;
        }
      }
      if (
        this.hexColorBox != null &&
        this.hexColorBox.mouseClicked(mouseX, mouseY, button)
      ) {
        this.setFocused(this.hexColorBox);
        return true;
      }
    }

    List<ModuleRow> modules = collectModules(selected.data());
    if (modules.isEmpty()) {
      return super.mouseClicked(mouseX, mouseY, button);
    }

    // 右侧顶部全开 / 全关按钮
    int headerX = rx + 2;
    int headerY = ry + 2;
    int headerW = RIGHT_PANEL_W - 4;
    int btnW = 28;
    int btnH = 13;
    int offBtnX = headerX + headerW - btnW - 3;
    int onBtnX = offBtnX - btnW - 3;
    int btnY = headerY + 8;

    if (
      mouseX >= onBtnX &&
      mouseX < onBtnX + btnW &&
      mouseY >= btnY &&
      mouseY < btnY + btnH
    ) {
      sendToggle(
        selected,
        C2SToggleSuiteAugmentPayload.ALL_AUGMENTS_SLOT,
        true
      );
      return true;
    }
    if (
      mouseX >= offBtnX &&
      mouseX < offBtnX + btnW &&
      mouseY >= btnY &&
      mouseY < btnY + btnH
    ) {
      sendToggle(
        selected,
        C2SToggleSuiteAugmentPayload.ALL_AUGMENTS_SLOT,
        false
      );
      return true;
    }

    // 右侧单个模块行点击切换
    int modTop = ry + MODULE_LIST_Y_OFFSET;
    int modInnerW = modules.size() > MODULE_VISIBLE_ROWS
      ? RIGHT_PANEL_W - 8
      : RIGHT_PANEL_W - 4;
    for (int vis = 0; vis < MODULE_VISIBLE_ROWS; vis++) {
      int idx = this.moduleScroll + vis;
      if (idx >= modules.size()) {
        break;
      }
      int rowX = rx + 2;
      int rowY = modTop + vis * MODULE_ROW_H;
      int rowH = MODULE_ROW_H - 2;
      if (
        mouseX >= rowX &&
        mouseX < rowX + modInnerW &&
        mouseY >= rowY &&
        mouseY < rowY + rowH
      ) {
        ModuleRow clicked = modules.get(idx);
        sendToggle(selected, clicked.augmentSlot(), !clicked.entry().enabled());
        return true;
      }
    }

    return super.mouseClicked(mouseX, mouseY, button);
  }

  private void sendToggle(
    EquippedItemEntry selected,
    int augmentSlot,
    boolean enabled
  ) {
    playClickSound();
    // 客户端乐观更新，避免等待网络同步时的视觉闪烁
    EquipmentSuiteData updated = augmentSlot < 0
      ? selected.data().withAllEnabled(enabled)
      : selected.data().withSlotEnabled(augmentSlot, enabled);
    if (!updated.equals(selected.data())) {
      selected.stack().set(ModDataComponents.EQUIPMENT_SUITE.get(), updated);
    }
    PacketDistributor.sendToServer(
      new C2SToggleSuiteAugmentPayload(
        selected.inventorySlot(),
        augmentSlot,
        enabled
      )
    );
  }

  private void sendNameColor(
    EquippedItemEntry selected,
    SuiteNameColor color,
    boolean playSound
  ) {
    if (playSound) {
      playClickSound();
    }
    EquipmentSuiteData updated = selected.data().withNameColor(color);
    if (!updated.equals(selected.data())) {
      selected.stack().set(ModDataComponents.EQUIPMENT_SUITE.get(), updated);
      PacketDistributor.sendToServer(
        new C2SSetSuiteNameColorPayload(selected.inventorySlot(), color)
      );
    }
  }

  @Override
  public boolean mouseScrolled(
    double mouseX,
    double mouseY,
    double scrollX,
    double scrollY
  ) {
    int dir = scrollY > 0 ? -1 : (scrollY < 0 ? 1 : 0);
    if (dir == 0) {
      return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }
    List<EquippedItemEntry> items = collectSuiteItems();
    int lx = this.leftPos + LEFT_LIST_X;
    int ly = this.topPos + LEFT_LIST_Y;
    if (
      mouseX >= lx &&
      mouseX < lx + LEFT_LIST_W &&
      mouseY >= ly &&
      mouseY < ly + LEFT_LIST_H
    ) {
      int maxScroll = Math.max(0, items.size() - EQUIP_VISIBLE_ROWS);
      this.equipScroll = Math.max(0, Math.min(maxScroll, this.equipScroll + dir));
      return true;
    }

    int rx = this.leftPos + RIGHT_PANEL_X;
    int ry = this.topPos + RIGHT_PANEL_Y;
    if (
      mouseX >= rx &&
      mouseX < rx + RIGHT_PANEL_W &&
      mouseY >= ry &&
      mouseY < ry + RIGHT_PANEL_H
    ) {
      EquippedItemEntry selected = resolveSelected(items);
      if (selected != null) {
        int maxScroll = Math.max(
          0,
          selected.data().installedCount() - MODULE_VISIBLE_ROWS
        );
        this.moduleScroll = Math.max(
          0,
          Math.min(maxScroll, this.moduleScroll + dir)
        );
        return true;
      }
    }
    return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
  }

  @Override
  public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
    if (this.hexColorBox != null && this.hexColorBox.isFocused()) {
      if (this.hexColorBox.keyPressed(keyCode, scanCode, modifiers)) {
        return true;
      }
      if (keyCode == 256) {
        this.hexColorBox.setFocused(false);
        return true;
      }
    }
    if (SuiteConfigKeyHandler.OPEN_SUITE_CONFIG.matches(keyCode, scanCode)) {
      this.onClose();
      return true;
    }
    return super.keyPressed(keyCode, scanCode, modifiers);
  }

  private static void playClickSound() {
    Minecraft.getInstance()
      .getSoundManager()
      .play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
  }
}
