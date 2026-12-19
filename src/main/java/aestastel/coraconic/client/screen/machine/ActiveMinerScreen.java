/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.client.screen.machine;

import aestastel.coraconic.client.renderer.mining.ActiveMinerBoundsRenderer;
import aestastel.coraconic.client.screen.widget.MachineUpgradePanel;
import aestastel.coraconic.client.screen.widget.VanillaGuiWidgets;
import aestastel.coraconic.common.blockentity.mining.ActiveMinerBlockEntity;
import aestastel.coraconic.common.energy.EnergyFormat;
import aestastel.coraconic.common.machine.upgrade.MachineUpgradeType;
import aestastel.coraconic.common.menu.ActiveMinerMenu;
import aestastel.coraconic.common.mining.active.ActiveMinerState;
import aestastel.coraconic.common.mining.active.MinerFilterEntry;
import aestastel.coraconic.common.mining.active.MinerFilterMode;
import aestastel.coraconic.common.mining.active.MinerFilterType;
import aestastel.coraconic.common.network.C2SActiveMinerConfigPayload;
import aestastel.coraconic.common.network.C2SActiveMinerConfigPayload.Action;
import aestastel.coraconic.common.network.C2SActiveMinerFilterPayload;
import aestastel.coraconic.common.network.S2CActiveMinerSyncPayload;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/**
 * 主动采矿机界面（原版灰白风格 + 左侧插件悬浮窗，无面配置面板）。
 *
 * <p>顶部提供「控制」与「过滤」两个页签，下方常驻能量条、放电槽、27 格输出缓存、
 * 3 格替换方块供给槽及玩家背包。
 */
public class ActiveMinerScreen extends AbstractContainerScreen<ActiveMinerMenu> {

  private enum Tab {
    CONTROL,
    FILTER
  }

  private static final ResourceLocation BUTTON_SPRITE =
    ResourceLocation.withDefaultNamespace("widget/button");
  private static final ResourceLocation BUTTON_HIGHLIGHTED_SPRITE =
    ResourceLocation.withDefaultNamespace("widget/button_highlighted");
  private static final ResourceLocation BUTTON_DISABLED_SPRITE =
    ResourceLocation.withDefaultNamespace("widget/button_disabled");

  private static final int GUI_WIDTH = 256;
  private static final int GUI_HEIGHT = 270;

  private static final int TAB_CONTROL_X = 144;
  private static final int TAB_FILTER_X = 198;
  private static final int TAB_Y = 4;
  private static final int TAB_W = 50;
  private static final int TAB_H = 14;

  private static final int ENERGY_BAR_X = 8;
  private static final int ENERGY_BAR_Y = 22;
  private static final int ENERGY_BAR_W = 14;
  private static final int ENERGY_BAR_H = 54;
  private static final int ENERGY_FILL_COLOR = 0x9A4FD784;

  private static final int WORK_X = 28;
  private static final int WORK_W = 220;

  // 控制页坐标
  private static final int STATUS_Y = 21;
  private static final int STATUS_H = 16;

  private static final int ROW2_Y = 39;
  private static final int START_BTN_X = 28;
  private static final int START_BTN_W = 70;
  private static final int RESCAN_BTN_X = 101;
  private static final int RESCAN_BTN_W = 68;
  private static final int BOUNDS_BTN_X = 172;
  private static final int BOUNDS_BTN_W = 76;

  private static final int ROW3_Y = 57;
  private static final int STEPPER_W = 71;
  private static final int STEPPER_BTN_W = 13;
  private static final int STEPPER_R_X = 28;
  private static final int STEPPER_MINY_X = 102;
  private static final int STEPPER_MAXY_X = 176;

  private static final int ROW4_Y = 75;
  private static final int ROW5_Y = 93;
  private static final int BTN_C1_X = 28;
  private static final int BTN_C1_W = 70;
  private static final int BTN_C2_X = 101;
  private static final int BTN_C2_W = 72;
  private static final int BTN_C3_X = 176;
  private static final int BTN_C3_W = 72;
  private static final int BTN_H = 16;

  // 过滤页坐标
  private static final int FILTER_MODE_X = 28;
  private static final int FILTER_MODE_W = 68;
  private static final int FILTER_TYPE_X = 99;
  private static final int FILTER_TYPE_W = 52;
  private static final int FILTER_PRESET_X = 154;
  private static final int FILTER_PRESET_W = 70;
  private static final int GHOST_SLOT_X = 228;
  private static final int GHOST_SLOT_Y = 20;
  private static final int GHOST_SLOT_SIZE = 18;

  private static final int FILTER_INPUT_X = 28;
  private static final int FILTER_INPUT_Y = 40;
  private static final int FILTER_INPUT_W = 172;
  private static final int FILTER_INPUT_H = 15;
  private static final int FILTER_ADD_X = 203;
  private static final int FILTER_ADD_W = 45;

  private static final int FILTER_LIST_X = 28;
  private static final int FILTER_LIST_Y = 58;
  private static final int FILTER_LIST_W = 220;
  private static final int FILTER_LIST_H = 52;
  private static final int FILTER_ROW_H = 16;
  private static final int VISIBLE_FILTER_ROWS = 3;
  private static final int RULE_TOGGLE_SIZE = 12;
  private static final int RULE_DEL_SIZE = 12;

  private static final int TITLE_COLOR = 0xFF404040;
  private static final int BUTTON_TEXT_COLOR = 0xFFFFFFFF;
  private static final int BUTTON_HOVER_TEXT_COLOR = 0xFFFFFFA0;
  private static final int BUTTON_DISABLED_TEXT_COLOR = 0xFFA0A0A0;

  private final MachineUpgradePanel upgradePanel;
  private Tab activeTab = Tab.CONTROL;
  private MinerFilterType inputType = MinerFilterType.TAG;
  private EditBox filterInput;
  private int filterScrollOffset;

  public ActiveMinerScreen(
    ActiveMinerMenu menu,
    Inventory playerInventory,
    Component title
  ) {
    super(menu, playerInventory, title);
    this.imageWidth = GUI_WIDTH;
    this.imageHeight = GUI_HEIGHT;
    this.titleLabelX = 8;
    this.titleLabelY = 6;
    this.inventoryLabelX = ActiveMinerMenu.PLAYER_INV_X;
    this.inventoryLabelY = 178;
    this.upgradePanel = new MachineUpgradePanel(menu, menu.containerId);
  }

  @Override
  protected void init() {
    super.init();
    String prev = this.filterInput != null ? this.filterInput.getValue() : "";
    this.filterInput = new EditBox(
      this.font,
      this.leftPos + FILTER_INPUT_X,
      this.topPos + FILTER_INPUT_Y,
      FILTER_INPUT_W,
      FILTER_INPUT_H,
      Component.translatable("gui.coraconic.active_miner.filter_input_hint")
    );
    this.filterInput.setMaxLength(128);
    updateFilterInputHint();
    this.filterInput.setValue(prev);
    syncFilterWidgetVisibility();
    addRenderableWidget(this.filterInput);

    this.menu.setSyncListener(this::clampFilterScroll);
    clampFilterScroll();
  }

  private void syncFilterWidgetVisibility() {
    if (this.filterInput != null) {
      boolean visible = this.activeTab == Tab.FILTER;
      this.filterInput.visible = visible;
      this.filterInput.active = visible;
      if (!visible) {
        this.filterInput.setFocused(false);
      }
    }
  }

  private void updateFilterInputHint() {
    if (this.filterInput == null) {
      return;
    }
    String key = switch (this.inputType) {
      case TAG -> "gui.coraconic.active_miner.filter_hint.tag";
      case MOD_ID -> "gui.coraconic.active_miner.filter_hint.mod_id";
      case ITEM_STACK -> "gui.coraconic.active_miner.filter_hint.block";
    };
    this.filterInput.setHint(
      Component.translatable(key).withStyle(ChatFormatting.GRAY)
    );
  }

  private void clampFilterScroll() {
    int max = Math.max(
      0,
      this.menu.getFilters().size() - VISIBLE_FILTER_ROWS
    );
    this.filterScrollOffset = Mth.clamp(this.filterScrollOffset, 0, max);
  }

  @Override
  public void renderBackground(
    GuiGraphics graphics,
    int mouseX,
    int mouseY,
    float partialTick
  ) {
    super.renderBackground(graphics, mouseX, mouseY, partialTick);
    this.upgradePanel.syncPopupPosition(
      this.leftPos,
      this.topPos,
      this.width,
      this.height
    );
  }

  @Override
  protected void renderTooltip(GuiGraphics graphics, int mouseX, int mouseY) {
    if (
      this.upgradePanel.isInsideOpenPanel(
        mouseX,
        mouseY,
        this.leftPos,
        this.topPos,
        this.width,
        this.height
      ) &&
      !this.upgradePanel.isInsidePopupSlots(
        mouseX,
        mouseY,
        this.leftPos,
        this.topPos,
        this.width,
        this.height
      )
    ) {
      return;
    }
    super.renderTooltip(graphics, mouseX, mouseY);
  }

  @Override
  public void render(
    GuiGraphics graphics,
    int mouseX,
    int mouseY,
    float partialTick
  ) {
    super.render(graphics, mouseX, mouseY, partialTick);
    this.renderTooltip(graphics, mouseX, mouseY);

    this.upgradePanel.renderToggleButton(
      graphics,
      this.leftPos,
      this.topPos,
      mouseX,
      mouseY,
      this.font
    );
    if (this.upgradePanel.isOpen()) {
      graphics.pose().pushPose();
      graphics.pose().translate(0.0F, 0.0F, 320.0F);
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

      ItemStack carried = this.menu.getCarried();
      if (!carried.isEmpty()) {
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, 420.0F);
        graphics.renderItem(carried, mouseX - 8, mouseY - 8);
        graphics.renderItemDecorations(
          this.font,
          carried,
          mouseX - 8,
          mouseY - 8
        );
        graphics.pose().popPose();
      }
    }

    graphics.pose().pushPose();
    graphics.pose().translate(0.0F, 0.0F, 460.0F);
    if (
      !this.upgradePanel.isInsideOpenPanel(
        mouseX,
        mouseY,
        this.leftPos,
        this.topPos,
        this.width,
        this.height
      )
    ) {
      renderCustomTooltips(graphics, mouseX, mouseY);
    }
    this.upgradePanel.renderTooltips(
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
    return super.hasClickedOutside(mouseX, mouseY, guiLeft, guiTop, mouseButton);
  }

  @Override
  protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
    graphics.drawString(
      this.font,
      this.title,
      this.titleLabelX,
      this.titleLabelY,
      TITLE_COLOR,
      false
    );
    graphics.drawString(
      this.font,
      this.playerInventoryTitle,
      this.inventoryLabelX,
      this.inventoryLabelY,
      TITLE_COLOR,
      false
    );

    Component outputLabel = Component.translatable(
      "gui.coraconic.active_miner.output_slots"
    );
    graphics.drawString(
      this.font,
      outputLabel,
      ActiveMinerMenu.OUTPUT_SLOT_X,
      113,
      TITLE_COLOR,
      false
    );

    Component replaceLabel = Component.translatable(
      "gui.coraconic.active_miner.replace_slots"
    );
    graphics.drawString(
      this.font,
      replaceLabel,
      ActiveMinerMenu.REPLACE_SLOT_X +
        (16 - this.font.width(replaceLabel)) / 2,
      113,
      TITLE_COLOR,
      false
    );
  }

  @Override
  protected void renderBg(
    GuiGraphics graphics,
    float partialTick,
    int mouseX,
    int mouseY
  ) {
    VanillaGuiWidgets.drawRoundedWindow(
      graphics,
      this.leftPos,
      this.topPos,
      this.imageWidth,
      this.imageHeight
    );

    // 顶部页签按钮
    renderTabButton(
      graphics,
      this.leftPos + TAB_CONTROL_X,
      this.topPos + TAB_Y,
      TAB_W,
      TAB_H,
      Component.translatable("gui.coraconic.active_miner.tab.control"),
      this.activeTab == Tab.CONTROL,
      mouseX,
      mouseY
    );
    renderTabButton(
      graphics,
      this.leftPos + TAB_FILTER_X,
      this.topPos + TAB_Y,
      TAB_W,
      TAB_H,
      Component.translatable("gui.coraconic.active_miner.tab.filter"),
      this.activeTab == Tab.FILTER,
      mouseX,
      mouseY
    );

    // 左侧能量条 + 放电槽
    renderEnergyBar(graphics);
    drawSlotWell(
      graphics,
      this.leftPos + ActiveMinerMenu.DISCHARGE_SLOT_X - 1,
      this.topPos + ActiveMinerMenu.DISCHARGE_SLOT_Y - 1
    );
    if (
      this.menu
        .getSlot(ActiveMinerBlockEntity.DISCHARGE_SLOT)
        .getItem()
        .isEmpty()
    ) {
      graphics.drawCenteredString(
        this.font,
        "⚡",
        this.leftPos + ActiveMinerMenu.DISCHARGE_SLOT_X + 8,
        this.topPos + ActiveMinerMenu.DISCHARGE_SLOT_Y + 4,
        0xFF555555
      );
    }

    // 27 格输出槽 + 3 格替换供给槽 + 玩家背包槽
    for (int row = 0; row < 3; row++) {
      for (int col = 0; col < 9; col++) {
        drawSlotWell(
          graphics,
          this.leftPos + ActiveMinerMenu.OUTPUT_SLOT_X - 1 + col * 18,
          this.topPos + ActiveMinerMenu.OUTPUT_SLOT_Y - 1 + row * 18
        );
        drawSlotWell(
          graphics,
          this.leftPos + ActiveMinerMenu.PLAYER_INV_X - 1 + col * 18,
          this.topPos + ActiveMinerMenu.PLAYER_INV_Y - 1 + row * 18
        );
      }
      drawSlotWell(
        graphics,
        this.leftPos + ActiveMinerMenu.REPLACE_SLOT_X - 1,
        this.topPos + ActiveMinerMenu.REPLACE_SLOT_Y - 1 + row * 18
      );
    }
    for (int col = 0; col < 9; col++) {
      drawSlotWell(
        graphics,
        this.leftPos + ActiveMinerMenu.PLAYER_INV_X - 1 + col * 18,
        this.topPos + ActiveMinerMenu.HOTBAR_Y - 1
      );
    }

    S2CActiveMinerSyncPayload state = this.menu.getSyncedState();
    if (this.activeTab == Tab.CONTROL) {
      renderControlTab(graphics, state, mouseX, mouseY);
    } else {
      renderFilterTab(graphics, state, mouseX, mouseY);
    }
  }

  private void renderEnergyBar(GuiGraphics graphics) {
    int bx = this.leftPos + ENERGY_BAR_X;
    int by = this.topPos + ENERGY_BAR_Y;
    drawSunkenWell(
      graphics,
      bx - 1,
      by - 1,
      ENERGY_BAR_W + 2,
      ENERGY_BAR_H + 2,
      0xFF2B2B2B
    );
    long capacity = this.menu.getCapacity();
    double ratio = capacity <= 0L
      ? 0.0D
      : Mth.clamp(
          (double) this.menu.getEnergy() / (double) capacity,
          0.0D,
          1.0D
        );
    int filled = (int) Math.round(ENERGY_BAR_H * ratio);
    if (filled > 0) {
      graphics.fill(
        bx,
        by + ENERGY_BAR_H - filled,
        bx + ENERGY_BAR_W,
        by + ENERGY_BAR_H,
        ENERGY_FILL_COLOR
      );
    }
  }

  private void renderControlTab(
    GuiGraphics graphics,
    S2CActiveMinerSyncPayload state,
    int mouseX,
    int mouseY
  ) {
    // 1. 状态与扫描/队列摘要
    int statusX = this.leftPos + WORK_X;
    int statusY = this.topPos + STATUS_Y;
    drawSunkenWell(graphics, statusX, statusY, WORK_W, STATUS_H, 0xFF252830);
    graphics.fill(
      statusX + 2,
      statusY + 2,
      statusX + 5,
      statusY + STATUS_H - 2,
      stateAccentColor(state.minerState())
    );
    Component stateLabel = Component.translatable(
      "gui.coraconic.active_miner.state." + state.minerState().serializedName()
    );
    graphics.drawString(
      this.font,
      stateLabel,
      statusX + 8,
      statusY + 4,
      0xFFFFFFFF,
      false
    );

    int scanPct = state.totalScanPositions() <= 0L
      ? 0
      : (int) Math.min(
          100L,
          (state.scannedPositions() * 100L) / state.totalScanPositions()
        );
    String rightStats =
      "Q:" + state.queuedTargets() + " | " + (state.scanComplete() ? "100%" : scanPct + "%");
    graphics.drawString(
      this.font,
      rightStats,
      statusX + WORK_W - 5 - this.font.width(rightStats),
      statusY + 4,
      0xFFB8D4E8,
      false
    );

    // 2. 启动/暂停、重新扫描、范围显示开关
    renderBtn(
      graphics,
      this.leftPos + START_BTN_X,
      this.topPos + ROW2_Y,
      START_BTN_W,
      BTN_H,
      Component.translatable(
        state.running()
          ? "gui.coraconic.active_miner.btn.pause"
          : "gui.coraconic.active_miner.btn.start"
      ),
      true,
      mouseX,
      mouseY
    );
    renderBtn(
      graphics,
      this.leftPos + RESCAN_BTN_X,
      this.topPos + ROW2_Y,
      RESCAN_BTN_W,
      BTN_H,
      Component.translatable("gui.coraconic.active_miner.btn.rescan"),
      true,
      mouseX,
      mouseY
    );
    boolean boundsShown = isBoundsShown(state);
    renderBtn(
      graphics,
      this.leftPos + BOUNDS_BTN_X,
      this.topPos + ROW2_Y,
      BOUNDS_BTN_W,
      BTN_H,
      Component.translatable(
        boundsShown
          ? "gui.coraconic.active_miner.btn.bounds_on"
          : "gui.coraconic.active_miner.btn.bounds_off"
      ),
      true,
      mouseX,
      mouseY
    );

    // 3. 范围步进器: R, MinY, MaxY
    renderStepper(
      graphics,
      this.leftPos + STEPPER_R_X,
      this.topPos + ROW3_Y,
      "R:" + state.radius(),
      mouseX,
      mouseY
    );
    renderStepper(
      graphics,
      this.leftPos + STEPPER_MINY_X,
      this.topPos + ROW3_Y,
      "Y↓:" + state.minY(),
      mouseX,
      mouseY
    );
    renderStepper(
      graphics,
      this.leftPos + STEPPER_MAXY_X,
      this.topPos + ROW3_Y,
      "Y↑:" + state.maxY(),
      mouseX,
      mouseY
    );

    // 4. 精准采集、原位替换、耗尽策略
    renderBtn(
      graphics,
      this.leftPos + BTN_C1_X,
      this.topPos + ROW4_Y,
      BTN_C1_W,
      BTN_H,
      Component.translatable(
        state.silkTouch()
          ? "gui.coraconic.active_miner.btn.silk_on"
          : "gui.coraconic.active_miner.btn.silk_off"
      ),
      true,
      mouseX,
      mouseY
    );
    renderBtn(
      graphics,
      this.leftPos + BTN_C2_X,
      this.topPos + ROW4_Y,
      BTN_C2_W,
      BTN_H,
      Component.translatable(
        state.replaceBlocks()
          ? "gui.coraconic.active_miner.btn.replace_on"
          : "gui.coraconic.active_miner.btn.replace_off"
      ),
      true,
      mouseX,
      mouseY
    );
    renderBtn(
      graphics,
      this.leftPos + BTN_C3_X,
      this.topPos + ROW4_Y,
      BTN_C3_W,
      BTN_H,
      Component.translatable(
        "gui.coraconic.active_miner.policy." +
          state.replacePolicy().name().toLowerCase(java.util.Locale.ROOT)
      ),
      state.replaceBlocks(),
      mouseX,
      mouseY
    );

    // 5. 自动弹出、红石控制、粒子开关
    renderBtn(
      graphics,
      this.leftPos + BTN_C1_X,
      this.topPos + ROW5_Y,
      BTN_C1_W,
      BTN_H,
      Component.translatable(
        state.autoEject()
          ? "gui.coraconic.active_miner.btn.eject_on"
          : "gui.coraconic.active_miner.btn.eject_off"
      ),
      true,
      mouseX,
      mouseY
    );
    renderBtn(
      graphics,
      this.leftPos + BTN_C2_X,
      this.topPos + ROW5_Y,
      BTN_C2_W,
      BTN_H,
      Component.translatable(
        "gui.coraconic.active_miner.redstone." +
          state.redstoneMode().name().toLowerCase(java.util.Locale.ROOT)
      ),
      true,
      mouseX,
      mouseY
    );
    renderBtn(
      graphics,
      this.leftPos + BTN_C3_X,
      this.topPos + ROW5_Y,
      BTN_C3_W,
      BTN_H,
      Component.translatable(
        state.particles()
          ? "gui.coraconic.active_miner.btn.particles_on"
          : "gui.coraconic.active_miner.btn.particles_off"
      ),
      true,
      mouseX,
      mouseY
    );
  }

  private void renderFilterTab(
    GuiGraphics graphics,
    S2CActiveMinerSyncPayload state,
    int mouseX,
    int mouseY
  ) {
    // 1. 黑白名单、输入类型、矿石预设、幽灵方块槽
    renderBtn(
      graphics,
      this.leftPos + FILTER_MODE_X,
      this.topPos + STATUS_Y,
      FILTER_MODE_W,
      BTN_H,
      Component.translatable(
        state.filterMode() == MinerFilterMode.WHITELIST
          ? "gui.coraconic.active_miner.filter.whitelist"
          : "gui.coraconic.active_miner.filter.blacklist"
      ),
      true,
      mouseX,
      mouseY
    );
    renderBtn(
      graphics,
      this.leftPos + FILTER_TYPE_X,
      this.topPos + STATUS_Y,
      FILTER_TYPE_W,
      BTN_H,
      Component.translatable(
        "gui.coraconic.active_miner.filter_type." + this.inputType.id()
      ),
      true,
      mouseX,
      mouseY
    );
    renderBtn(
      graphics,
      this.leftPos + FILTER_PRESET_X,
      this.topPos + STATUS_Y,
      FILTER_PRESET_W,
      BTN_H,
      Component.literal("+#c:ores"),
      true,
      mouseX,
      mouseY
    );

    int gx = this.leftPos + GHOST_SLOT_X;
    int gy = this.topPos + GHOST_SLOT_Y;
    drawSunkenWell(graphics, gx, gy, GHOST_SLOT_SIZE, GHOST_SLOT_SIZE, 0xFF283A4E);
    boolean ghostHovered = isInside(
      mouseX,
      mouseY,
      gx,
      gy,
      GHOST_SLOT_SIZE,
      GHOST_SLOT_SIZE
    );
    if (ghostHovered) {
      graphics.fill(
        gx + 1,
        gy + 1,
        gx + GHOST_SLOT_SIZE - 1,
        gy + GHOST_SLOT_SIZE - 1,
        0x44FFFFFF
      );
    }
    graphics.drawCenteredString(
      this.font,
      "+",
      gx + GHOST_SLOT_SIZE / 2,
      gy + 5,
      0xFF7BE8FF
    );

    // 2. 添加按钮（EditBox 由 Widget 系统绘制）
    boolean canAdd =
      this.filterInput != null && !this.filterInput.getValue().trim().isEmpty();
    renderBtn(
      graphics,
      this.leftPos + FILTER_ADD_X,
      this.topPos + FILTER_INPUT_Y,
      FILTER_ADD_W,
      FILTER_INPUT_H,
      Component.translatable("gui.coraconic.active_miner.filter.add"),
      canAdd,
      mouseX,
      mouseY
    );

    // 3. 过滤规则列表
    int listX = this.leftPos + FILTER_LIST_X;
    int listY = this.topPos + FILTER_LIST_Y;
    drawSunkenWell(
      graphics,
      listX,
      listY,
      FILTER_LIST_W,
      FILTER_LIST_H,
      0xFF252830
    );

    List<MinerFilterEntry> filters = state.filters();
    if (filters.isEmpty()) {
      graphics.drawCenteredString(
        this.font,
        Component.translatable("gui.coraconic.active_miner.filter.empty"),
        listX + FILTER_LIST_W / 2,
        listY + (FILTER_LIST_H - this.font.lineHeight) / 2,
        0xFF888888
      );
      return;
    }

    boolean needsScrollbar = filters.size() > VISIBLE_FILTER_ROWS;
    int rowW = needsScrollbar ? FILTER_LIST_W - 8 : FILTER_LIST_W - 2;
    int rowX = listX + 1;

    for (int i = 0; i < VISIBLE_FILTER_ROWS; i++) {
      int idx = this.filterScrollOffset + i;
      if (idx >= filters.size()) {
        break;
      }
      MinerFilterEntry entry = filters.get(idx);
      int rowY = listY + 2 + i * FILTER_ROW_H;
      boolean hovered = isInside(mouseX, mouseY, rowX, rowY, rowW, FILTER_ROW_H);
      graphics.fill(
        rowX,
        rowY,
        rowX + rowW,
        rowY + FILTER_ROW_H - 1,
        hovered ? 0xFF364152 : 0xFF2C313B
      );

      // 启用勾选框
      int chkX = rowX + 2;
      int chkY = rowY + 2;
      drawSunkenWell(
        graphics,
        chkX,
        chkY,
        RULE_TOGGLE_SIZE,
        RULE_TOGGLE_SIZE,
        entry.enabled() ? 0xFF1F4E29 : 0xFF333333
      );
      if (entry.enabled()) {
        graphics.drawCenteredString(
          this.font,
          "✓",
          chkX + RULE_TOGGLE_SIZE / 2,
          chkY + 2,
          0xFF54FB0D
        );
      }

      // 类型标记与规则值
      String typePrefix = switch (entry.type()) {
        case TAG -> "#";
        case ITEM_STACK -> "[B]";
        case MOD_ID -> "@";
      };
      int prefixColor = switch (entry.type()) {
        case TAG -> 0xFF7BE8FF;
        case ITEM_STACK -> 0xFFFFD700;
        case MOD_ID -> 0xFFEA8B47;
      };
      String display = typePrefix + entry.value();
      int textMaxW = rowW - 34;
      if (this.font.width(display) > textMaxW) {
        display =
          this.font.plainSubstrByWidth(display, Math.max(8, textMaxW - 6)) +
          "...";
      }
      graphics.drawString(
        this.font,
        display,
        rowX + 17,
        rowY + 4,
        entry.enabled() ? prefixColor : 0xFF777777,
        false
      );

      // 删除按钮 [x]
      int delX = rowX + rowW - RULE_DEL_SIZE - 2;
      int delY = rowY + 2;
      boolean delHovered = isInside(
        mouseX,
        mouseY,
        delX,
        delY,
        RULE_DEL_SIZE,
        RULE_DEL_SIZE
      );
      graphics.blitSprite(
        delHovered ? BUTTON_HIGHLIGHTED_SPRITE : BUTTON_SPRITE,
        delX,
        delY,
        RULE_DEL_SIZE,
        RULE_DEL_SIZE
      );
      graphics.drawCenteredString(
        this.font,
        "x",
        delX + RULE_DEL_SIZE / 2 + 1,
        delY + 2,
        delHovered ? 0xFFFF8080 : 0xFFE0E0E0
      );
    }

    if (needsScrollbar) {
      int barX = listX + FILTER_LIST_W - 6;
      int barY = listY + 2;
      int barH = FILTER_LIST_H - 4;
      graphics.fill(barX, barY, barX + 4, barY + barH, 0xFF1A1A1A);
      int maxOff = filters.size() - VISIBLE_FILTER_ROWS;
      int thumbH = Math.max(
        10,
        (barH * VISIBLE_FILTER_ROWS) / filters.size()
      );
      int thumbY =
        barY +
        (maxOff <= 0 ? 0 : ((barH - thumbH) * this.filterScrollOffset) / maxOff);
      graphics.fill(barX, thumbY, barX + 4, thumbY + thumbH, 0xFF8A96A8);
    }
  }

  private void renderCustomTooltips(
    GuiGraphics graphics,
    int mouseX,
    int mouseY
  ) {
    S2CActiveMinerSyncPayload state = this.menu.getSyncedState();

    // 能量条悬停
    if (
      isInside(
        mouseX,
        mouseY,
        this.leftPos + ENERGY_BAR_X - 1,
        this.topPos + ENERGY_BAR_Y - 1,
        ENERGY_BAR_W + 2,
        ENERGY_BAR_H + 2
      )
    ) {
      boolean shift = Screen.hasShiftDown();
      String storedStr = shift
        ? EnergyFormat.detail(state.energyStored())
        : EnergyFormat.abbreviate(state.energyStored());
      String capStr = shift
        ? EnergyFormat.detail(state.energyCapacity())
        : EnergyFormat.abbreviate(state.energyCapacity());
      boolean usingFill =
        state.replaceBlocks() ||
        this.menu.getUpgradeCount(MachineUpgradeType.BACKFILL) > 0;
      List<Component> lines = List.of(
        Component.literal(storedStr + " / " + capStr + " FE"),
        Component.translatable(
          "gui.coraconic.active_miner.tooltip.energy_rate",
          EnergyFormat.abbreviate(state.maxEnergyInput())
        ).withStyle(ChatFormatting.GRAY),
        Component.translatable(
          "gui.coraconic.active_miner.tooltip.energy_per_block",
          EnergyFormat.detail(
            usingFill ? state.blockEnergyReplace() : state.blockEnergyBase()
          )
        ).withStyle(ChatFormatting.AQUA)
      );
      graphics.renderTooltip(this.font, lines, Optional.empty(), mouseX, mouseY);
      return;
    }

    if (this.activeTab == Tab.CONTROL) {
      if (
        isInside(
          mouseX,
          mouseY,
          this.leftPos + WORK_X,
          this.topPos + STATUS_Y,
          WORK_W,
          STATUS_H
        )
      ) {
        List<Component> lines = new ArrayList<>();
        lines.add(
          Component.translatable(
            "gui.coraconic.active_miner.tooltip.scan_progress",
            state.scannedPositions(),
            state.totalScanPositions()
          )
        );
        boolean usingFill =
          state.replaceBlocks() ||
          this.menu.getUpgradeCount(MachineUpgradeType.BACKFILL) > 0;
        lines.add(
          Component.translatable(
            "gui.coraconic.active_miner.tooltip.mining_stats",
            state.requiredTicks(),
            state.batchSize(),
            EnergyFormat.detail(
              usingFill ? state.blockEnergyReplace() : state.blockEnergyBase()
            )
          ).withStyle(ChatFormatting.GRAY)
        );
        graphics.renderTooltip(
          this.font,
          lines,
          Optional.empty(),
          mouseX,
          mouseY
        );
        return;
      }

      if (
        isInside(
          mouseX,
          mouseY,
          this.leftPos + STEPPER_R_X,
          this.topPos + ROW3_Y,
          STEPPER_W * 3 + 6,
          BTN_H
        )
      ) {
        graphics.renderTooltip(
          this.font,
          Component.translatable(
            "gui.coraconic.active_miner.tooltip.stepper_hint"
          ),
          mouseX,
          mouseY
        );
      }
    } else if (
      isInside(
        mouseX,
        mouseY,
        this.leftPos + GHOST_SLOT_X,
        this.topPos + GHOST_SLOT_Y,
        GHOST_SLOT_SIZE,
        GHOST_SLOT_SIZE
      )
    ) {
      graphics.renderTooltip(
        this.font,
        Component.translatable("gui.coraconic.active_miner.tooltip.ghost_slot"),
        mouseX,
        mouseY
      );
    }
  }

  @Override
  public boolean mouseClicked(double mouseX, double mouseY, int button) {
    if (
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
      return true;
    }
    if (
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
      return true;
    }
    if (
      this.upgradePanel.isInsidePopupSlots(
        mouseX,
        mouseY,
        this.leftPos,
        this.topPos,
        this.width,
        this.height
      )
    ) {
      return super.mouseClicked(mouseX, mouseY, button);
    }

    if (button == 0) {
      // 页签切换
      if (
        isInside(
          mouseX,
          mouseY,
          this.leftPos + TAB_CONTROL_X,
          this.topPos + TAB_Y,
          TAB_W,
          TAB_H
        )
      ) {
        if (this.activeTab != Tab.CONTROL) {
          this.activeTab = Tab.CONTROL;
          syncFilterWidgetVisibility();
          playClick();
        }
        return true;
      }
      if (
        isInside(
          mouseX,
          mouseY,
          this.leftPos + TAB_FILTER_X,
          this.topPos + TAB_Y,
          TAB_W,
          TAB_H
        )
      ) {
        if (this.activeTab != Tab.FILTER) {
          this.activeTab = Tab.FILTER;
          syncFilterWidgetVisibility();
          playClick();
        }
        return true;
      }

      if (this.activeTab == Tab.CONTROL) {
        if (handleControlTabClick(mouseX, mouseY)) {
          return true;
        }
      } else {
        if (handleFilterTabClick(mouseX, mouseY)) {
          return true;
        }
      }
    }

    return super.mouseClicked(mouseX, mouseY, button);
  }

  private boolean handleControlTabClick(double mouseX, double mouseY) {
    S2CActiveMinerSyncPayload state = this.menu.getSyncedState();

    // Row 2: 启动/暂停、重扫、范围显示
    if (
      isInside(
        mouseX,
        mouseY,
        this.leftPos + START_BTN_X,
        this.topPos + ROW2_Y,
        START_BTN_W,
        BTN_H
      )
    ) {
      sendConfig(
        C2SActiveMinerConfigPayload.toggleBool(
          this.menu.containerId,
          this.menu.getBlockPos(),
          Action.SET_RUNNING,
          !state.running()
        )
      );
      playClick();
      return true;
    }
    if (
      isInside(
        mouseX,
        mouseY,
        this.leftPos + RESCAN_BTN_X,
        this.topPos + ROW2_Y,
        RESCAN_BTN_W,
        BTN_H
      )
    ) {
      sendConfig(
        C2SActiveMinerConfigPayload.rescan(
          this.menu.containerId,
          this.menu.getBlockPos()
        )
      );
      playClick();
      return true;
    }
    if (
      isInside(
        mouseX,
        mouseY,
        this.leftPos + BOUNDS_BTN_X,
        this.topPos + ROW2_Y,
        BOUNDS_BTN_W,
        BTN_H
      )
    ) {
      if (this.minecraft != null && this.minecraft.level != null) {
        ActiveMinerBoundsRenderer.toggle(
          this.minecraft.level.dimension(),
          this.menu.getBlockPos(),
          state.facing(),
          state.radius(),
          state.minY(),
          state.maxY()
        );
      }
      playClick();
      return true;
    }

    // Row 3: 步进器
    int step = Screen.hasControlDown() ? 32 : (Screen.hasShiftDown() ? 8 : 1);
    int rDir = stepperClickDirection(mouseX, mouseY, STEPPER_R_X, ROW3_Y);
    if (rDir != 0) {
      applyBoundsChange(state, rDir * step, 0, 0);
      playClick();
      return true;
    }
    int minDir = stepperClickDirection(mouseX, mouseY, STEPPER_MINY_X, ROW3_Y);
    if (minDir != 0) {
      applyBoundsChange(state, 0, minDir * step, 0);
      playClick();
      return true;
    }
    int maxDir = stepperClickDirection(mouseX, mouseY, STEPPER_MAXY_X, ROW3_Y);
    if (maxDir != 0) {
      applyBoundsChange(state, 0, 0, maxDir * step);
      playClick();
      return true;
    }

    // Row 4: 精准采集、原位替换、耗尽策略
    if (
      isInside(
        mouseX,
        mouseY,
        this.leftPos + BTN_C1_X,
        this.topPos + ROW4_Y,
        BTN_C1_W,
        BTN_H
      )
    ) {
      sendConfig(
        C2SActiveMinerConfigPayload.toggleBool(
          this.menu.containerId,
          this.menu.getBlockPos(),
          Action.SET_SILK_TOUCH,
          !state.silkTouch()
        )
      );
      playClick();
      return true;
    }
    if (
      isInside(
        mouseX,
        mouseY,
        this.leftPos + BTN_C2_X,
        this.topPos + ROW4_Y,
        BTN_C2_W,
        BTN_H
      )
    ) {
      sendConfig(
        C2SActiveMinerConfigPayload.toggleBool(
          this.menu.containerId,
          this.menu.getBlockPos(),
          Action.SET_REPLACE_BLOCKS,
          !state.replaceBlocks()
        )
      );
      playClick();
      return true;
    }
    if (
      state.replaceBlocks() &&
      isInside(
        mouseX,
        mouseY,
        this.leftPos + BTN_C3_X,
        this.topPos + ROW4_Y,
        BTN_C3_W,
        BTN_H
      )
    ) {
      sendConfig(
        C2SActiveMinerConfigPayload.enumOrdinal(
          this.menu.containerId,
          this.menu.getBlockPos(),
          Action.SET_REPLACE_POLICY,
          state.replacePolicy().toggle().ordinal()
        )
      );
      playClick();
      return true;
    }

    // Row 5: 自动弹出、红石控制、粒子开关
    if (
      isInside(
        mouseX,
        mouseY,
        this.leftPos + BTN_C1_X,
        this.topPos + ROW5_Y,
        BTN_C1_W,
        BTN_H
      )
    ) {
      sendConfig(
        C2SActiveMinerConfigPayload.toggleBool(
          this.menu.containerId,
          this.menu.getBlockPos(),
          Action.SET_AUTO_EJECT,
          !state.autoEject()
        )
      );
      playClick();
      return true;
    }
    if (
      isInside(
        mouseX,
        mouseY,
        this.leftPos + BTN_C2_X,
        this.topPos + ROW5_Y,
        BTN_C2_W,
        BTN_H
      )
    ) {
      sendConfig(
        C2SActiveMinerConfigPayload.enumOrdinal(
          this.menu.containerId,
          this.menu.getBlockPos(),
          Action.SET_REDSTONE_MODE,
          state.redstoneMode().next().ordinal()
        )
      );
      playClick();
      return true;
    }
    if (
      isInside(
        mouseX,
        mouseY,
        this.leftPos + BTN_C3_X,
        this.topPos + ROW5_Y,
        BTN_C3_W,
        BTN_H
      )
    ) {
      sendConfig(
        C2SActiveMinerConfigPayload.toggleBool(
          this.menu.containerId,
          this.menu.getBlockPos(),
          Action.SET_PARTICLES,
          !state.particles()
        )
      );
      playClick();
      return true;
    }

    return false;
  }

  private boolean handleFilterTabClick(double mouseX, double mouseY) {
    S2CActiveMinerSyncPayload state = this.menu.getSyncedState();

    // 白名单/黑名单
    if (
      isInside(
        mouseX,
        mouseY,
        this.leftPos + FILTER_MODE_X,
        this.topPos + STATUS_Y,
        FILTER_MODE_W,
        BTN_H
      )
    ) {
      sendFilter(
        C2SActiveMinerFilterPayload.setMode(
          this.menu.containerId,
          this.menu.getBlockPos(),
          state.filterMode().toggle()
        )
      );
      playClick();
      return true;
    }

    // 规则类型循环
    if (
      isInside(
        mouseX,
        mouseY,
        this.leftPos + FILTER_TYPE_X,
        this.topPos + STATUS_Y,
        FILTER_TYPE_W,
        BTN_H
      )
    ) {
      MinerFilterType[] all = MinerFilterType.values();
      this.inputType = all[(this.inputType.ordinal() + 1) % all.length];
      updateFilterInputHint();
      playClick();
      return true;
    }

    // +#c:ores 快捷预设
    if (
      isInside(
        mouseX,
        mouseY,
        this.leftPos + FILTER_PRESET_X,
        this.topPos + STATUS_Y,
        FILTER_PRESET_W,
        BTN_H
      )
    ) {
      sendFilter(
        C2SActiveMinerFilterPayload.presetOres(
          this.menu.containerId,
          this.menu.getBlockPos()
        )
      );
      playClick();
      return true;
    }

    // 幽灵方块目标槽
    if (
      isInside(
        mouseX,
        mouseY,
        this.leftPos + GHOST_SLOT_X,
        this.topPos + GHOST_SLOT_Y,
        GHOST_SLOT_SIZE,
        GHOST_SLOT_SIZE
      )
    ) {
      ItemStack carried = this.menu.getCarried();
      MinerFilterEntry entry = MinerFilterEntry.fromGhostStack(carried);
      if (entry != null) {
        sendFilter(
          C2SActiveMinerFilterPayload.add(
            this.menu.containerId,
            this.menu.getBlockPos(),
            entry
          )
        );
        playClick();
      }
      return true;
    }

    // 添加按钮
    if (
      isInside(
        mouseX,
        mouseY,
        this.leftPos + FILTER_ADD_X,
        this.topPos + FILTER_INPUT_Y,
        FILTER_ADD_W,
        FILTER_INPUT_H
      )
    ) {
      submitFilterTextInput();
      return true;
    }

    // 过滤规则列表交互（勾选/删除）
    List<MinerFilterEntry> filters = state.filters();
    int listX = this.leftPos + FILTER_LIST_X;
    int listY = this.topPos + FILTER_LIST_Y;
    boolean needsScrollbar = filters.size() > VISIBLE_FILTER_ROWS;
    int rowW = needsScrollbar ? FILTER_LIST_W - 8 : FILTER_LIST_W - 2;
    int rowX = listX + 1;
    for (int i = 0; i < VISIBLE_FILTER_ROWS; i++) {
      int idx = this.filterScrollOffset + i;
      if (idx >= filters.size()) {
        break;
      }
      int rowY = listY + 2 + i * FILTER_ROW_H;
      if (!isInside(mouseX, mouseY, rowX, rowY, rowW, FILTER_ROW_H)) {
        continue;
      }
      int delX = rowX + rowW - RULE_DEL_SIZE - 2;
      int delY = rowY + 2;
      if (
        isInside(mouseX, mouseY, delX, delY, RULE_DEL_SIZE, RULE_DEL_SIZE)
      ) {
        sendFilter(
          C2SActiveMinerFilterPayload.remove(
            this.menu.containerId,
            this.menu.getBlockPos(),
            idx
          )
        );
      } else {
        sendFilter(
          C2SActiveMinerFilterPayload.toggle(
            this.menu.containerId,
            this.menu.getBlockPos(),
            idx
          )
        );
      }
      playClick();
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
    if (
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
    return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
  }

  @Override
  public boolean mouseReleased(double mouseX, double mouseY, int button) {
    if (this.upgradePanel.mouseReleased()) {
      return true;
    }
    return super.mouseReleased(mouseX, mouseY, button);
  }

  @Override
  public boolean mouseScrolled(
    double mouseX,
    double mouseY,
    double scrollX,
    double scrollY
  ) {
    if (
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
    if (this.activeTab == Tab.FILTER) {
      if (
        isInside(
          mouseX,
          mouseY,
          this.leftPos + FILTER_LIST_X,
          this.topPos + FILTER_LIST_Y,
          FILTER_LIST_W,
          FILTER_LIST_H
        )
      ) {
        int max = Math.max(
          0,
          this.menu.getFilters().size() - VISIBLE_FILTER_ROWS
        );
        if (max > 0) {
          int delta = scrollY > 0 ? -1 : 1;
          this.filterScrollOffset = Mth.clamp(
            this.filterScrollOffset + delta,
            0,
            max
          );
          return true;
        }
      }
    } else if (this.activeTab == Tab.CONTROL) {
      S2CActiveMinerSyncPayload state = this.menu.getSyncedState();
      int step =
        (scrollY > 0 ? 1 : -1) *
        (Screen.hasControlDown() ? 32 : (Screen.hasShiftDown() ? 8 : 1));
      if (
        isInside(
          mouseX,
          mouseY,
          this.leftPos + STEPPER_R_X,
          this.topPos + ROW3_Y,
          STEPPER_W,
          BTN_H
        )
      ) {
        applyBoundsChange(state, step, 0, 0);
        return true;
      }
      if (
        isInside(
          mouseX,
          mouseY,
          this.leftPos + STEPPER_MINY_X,
          this.topPos + ROW3_Y,
          STEPPER_W,
          BTN_H
        )
      ) {
        applyBoundsChange(state, 0, step, 0);
        return true;
      }
      if (
        isInside(
          mouseX,
          mouseY,
          this.leftPos + STEPPER_MAXY_X,
          this.topPos + ROW3_Y,
          STEPPER_W,
          BTN_H
        )
      ) {
        applyBoundsChange(state, 0, 0, step);
        return true;
      }
    }
    return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
  }

  @Override
  public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
    if (this.upgradePanel.keyPressed(keyCode)) {
      return true;
    }
    if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
      return super.keyPressed(keyCode, scanCode, modifiers);
    }
    if (
      this.activeTab == Tab.FILTER &&
      this.filterInput != null &&
      this.filterInput.isFocused()
    ) {
      if (keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER) {
        submitFilterTextInput();
        return true;
      }
      if (
        this.filterInput.keyPressed(keyCode, scanCode, modifiers) ||
        this.filterInput.canConsumeInput()
      ) {
        return true;
      }
    }
    return super.keyPressed(keyCode, scanCode, modifiers);
  }

  private void submitFilterTextInput() {
    if (this.filterInput == null) {
      return;
    }
    String raw = this.filterInput.getValue().trim();
    if (raw.isEmpty()) {
      return;
    }
    MinerFilterEntry entry = switch (this.inputType) {
      case TAG -> MinerFilterEntry.tag(raw);
      case MOD_ID -> MinerFilterEntry.modId(raw);
      case ITEM_STACK -> new MinerFilterEntry(
        MinerFilterType.ITEM_STACK,
        raw,
        true
      );
    };
    sendFilter(
      C2SActiveMinerFilterPayload.add(
        this.menu.containerId,
        this.menu.getBlockPos(),
        entry
      )
    );
    this.filterInput.setValue("");
    playClick();
  }

  private int stepperClickDirection(
    double mouseX,
    double mouseY,
    int relX,
    int relY
  ) {
    int sx = this.leftPos + relX;
    int sy = this.topPos + relY;
    if (isInside(mouseX, mouseY, sx, sy, STEPPER_BTN_W, BTN_H)) {
      return -1;
    }
    if (
      isInside(
        mouseX,
        mouseY,
        sx + STEPPER_W - STEPPER_BTN_W,
        sy,
        STEPPER_BTN_W,
        BTN_H
      )
    ) {
      return 1;
    }
    return 0;
  }

  private void applyBoundsChange(
    S2CActiveMinerSyncPayload state,
    int dR,
    int dMinY,
    int dMaxY
  ) {
    int nextR = Mth.clamp(
      state.radius() + dR,
      ActiveMinerBlockEntity.MIN_RADIUS,
      ActiveMinerBlockEntity.MAX_RADIUS
    );
    int worldMin =
      this.minecraft != null && this.minecraft.level != null
        ? this.minecraft.level.getMinBuildHeight()
        : -64;
    int worldMax =
      this.minecraft != null && this.minecraft.level != null
        ? this.minecraft.level.getMaxBuildHeight() - 1
        : 319;
    int nextMin = Mth.clamp(state.minY() + dMinY, worldMin, worldMax);
    int nextMax = Mth.clamp(state.maxY() + dMaxY, worldMin, worldMax);
    if (nextMin > nextMax) {
      if (dMinY != 0) {
        nextMin = nextMax;
      } else {
        nextMax = nextMin;
      }
    }
    sendConfig(
      C2SActiveMinerConfigPayload.bounds(
        this.menu.containerId,
        this.menu.getBlockPos(),
        nextR,
        nextMin,
        nextMax
      )
    );
  }

  private boolean isBoundsShown(S2CActiveMinerSyncPayload state) {
    if (this.minecraft == null || this.minecraft.level == null) {
      return false;
    }
    return ActiveMinerBoundsRenderer.isShown(
      this.minecraft.level.dimension(),
      state.masterPos()
    );
  }

  private void sendConfig(C2SActiveMinerConfigPayload payload) {
    PacketDistributor.sendToServer(payload);
  }

  private void sendFilter(C2SActiveMinerFilterPayload payload) {
    PacketDistributor.sendToServer(payload);
  }

  private void renderStepper(
    GuiGraphics graphics,
    int x,
    int y,
    String text,
    int mouseX,
    int mouseY
  ) {
    renderBtn(
      graphics,
      x,
      y,
      STEPPER_BTN_W,
      BTN_H,
      Component.literal("-"),
      true,
      mouseX,
      mouseY
    );
    int midW = STEPPER_W - STEPPER_BTN_W * 2;
    drawSunkenWell(graphics, x + STEPPER_BTN_W, y, midW, BTN_H, 0xFF2B2B2B);
    graphics.drawCenteredString(
      this.font,
      text,
      x + STEPPER_W / 2,
      y + 4,
      0xFFFFFFFF
    );
    renderBtn(
      graphics,
      x + STEPPER_W - STEPPER_BTN_W,
      y,
      STEPPER_BTN_W,
      BTN_H,
      Component.literal("+"),
      true,
      mouseX,
      mouseY
    );
  }

  private void renderTabButton(
    GuiGraphics graphics,
    int x,
    int y,
    int w,
    int h,
    Component label,
    boolean selected,
    int mouseX,
    int mouseY
  ) {
    boolean hovered = isInside(mouseX, mouseY, x, y, w, h);
    graphics.blitSprite(
      (selected || hovered) ? BUTTON_HIGHLIGHTED_SPRITE : BUTTON_SPRITE,
      x,
      y,
      w,
      h
    );
    graphics.drawString(
      this.font,
      label,
      x + (w - this.font.width(label)) / 2,
      y + (h - this.font.lineHeight) / 2 + 1,
      selected ? 0xFFFFFFA0 : (hovered ? BUTTON_HOVER_TEXT_COLOR : BUTTON_TEXT_COLOR),
      true
    );
  }

  private void renderBtn(
    GuiGraphics graphics,
    int x,
    int y,
    int w,
    int h,
    Component label,
    boolean enabled,
    int mouseX,
    int mouseY
  ) {
    boolean hovered = enabled && isInside(mouseX, mouseY, x, y, w, h);
    ResourceLocation sprite = !enabled
      ? BUTTON_DISABLED_SPRITE
      : (hovered ? BUTTON_HIGHLIGHTED_SPRITE : BUTTON_SPRITE);
    graphics.blitSprite(sprite, x, y, w, h);
    int color = !enabled
      ? BUTTON_DISABLED_TEXT_COLOR
      : (hovered ? BUTTON_HOVER_TEXT_COLOR : BUTTON_TEXT_COLOR);
    graphics.drawString(
      this.font,
      label,
      x + (w - this.font.width(label)) / 2,
      y + (h - this.font.lineHeight) / 2 + 1,
      color,
      true
    );
  }

  private static int stateAccentColor(ActiveMinerState state) {
    return switch (state) {
      case IDLE -> 0xFF9E9E9E;
      case SCANNING -> 0xFF38E0FF;
      case MINING -> 0xFF54FB0D;
      case FINISHED -> 0xFF6BC5FF;
      case STALLED_ENERGY, STALLED_OUTPUT, STALLED_REPLACE -> 0xFFFF6A00;
    };
  }

  private static void drawSlotWell(GuiGraphics graphics, int x, int y) {
    drawSunkenWell(graphics, x, y, 18, 18, 0xFF8B8B8B);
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

  private static boolean isInside(
    double mouseX,
    double mouseY,
    int x,
    int y,
    int width,
    int height
  ) {
    return (
      mouseX >= x &&
      mouseX < x + width &&
      mouseY >= y &&
      mouseY < y + height
    );
  }

  private static void playClick() {
    Minecraft.getInstance()
      .getSoundManager()
      .play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
  }
}
