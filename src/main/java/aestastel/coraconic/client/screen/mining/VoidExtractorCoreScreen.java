/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.client.screen.mining;

import aestastel.coraconic.client.screen.widget.VanillaGuiWidgets;
import aestastel.coraconic.common.menu.VoidExtractorCoreMenu;
import aestastel.coraconic.common.mining.active.MinerFilterMode;
import aestastel.coraconic.common.mining.voidextractor.VoidExtractorState;
import aestastel.coraconic.common.mining.voidextractor.VoidExtractorValidator.ModuleSummary;
import aestastel.coraconic.common.network.C2SVoidExtractorActionPayload;
import aestastel.coraconic.common.network.C2SVoidExtractorActionPayload.Action;
import aestastel.coraconic.common.network.C2SVoidExtractorFilterPayload;
import aestastel.coraconic.common.network.S2CVoidExtractorPoolSyncPayload;
import aestastel.coraconic.common.network.S2CVoidExtractorPoolSyncPayload.PoolEntryView;
import aestastel.coraconic.common.energy.EnergyFormat;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * 虚空提矿机主核界面：双标签页设计（控制总览 + 矿物过滤网格）。
 */
public class VoidExtractorCoreScreen
  extends AbstractContainerScreen<VoidExtractorCoreMenu>
{

  private enum Tab {
    OVERVIEW,
    FILTER
  }

  private static final int GUI_W = 176;
  private static final int GUI_H = 218;
  private static final int GRID_X = 8;
  private static final int GRID_Y = 60;
  private static final int GRID_COLS = 8;
  private static final int GRID_ROWS = 3;
  private static final int CELL_SIZE = 20;

  private Tab activeTab = Tab.OVERVIEW;
  private int filterScrollRow = 0;

  private Button tabOverviewBtn;
  private Button tabFilterBtn;
  private Button runToggleBtn;
  private Button redstoneBtn;
  private Button hologramBtn;
  private Button recheckBtn;

  private EditBox searchBox;
  private Button modeBtn;
  private Button selectAllBtn;
  private Button invertBtn;
  private Button clearBtn;

  public VoidExtractorCoreScreen(
    VoidExtractorCoreMenu menu,
    Inventory playerInventory,
    Component title
  ) {
    super(menu, playerInventory, title);
    this.imageWidth = GUI_W;
    this.imageHeight = GUI_H;
    this.inventoryLabelX = VoidExtractorCoreMenu.PLAYER_INV_X;
    this.inventoryLabelY = VoidExtractorCoreMenu.PLAYER_INV_Y - 10;
  }

  @Override
  protected void init() {
    super.init();
    this.menu.setSyncListener(this::refreshWidgetState);

    this.tabOverviewBtn = addRenderableWidget(
      Button.builder(
        Component.translatable("gui.coraconic.void_extractor.tab.overview"),
        btn -> switchTab(Tab.OVERVIEW)
      )
        .bounds(this.leftPos + 4, this.topPos - 18, 72, 18)
        .build()
    );
    this.tabFilterBtn = addRenderableWidget(
      Button.builder(
        Component.translatable("gui.coraconic.void_extractor.tab.filter"),
        btn -> switchTab(Tab.FILTER)
      )
        .bounds(this.leftPos + 78, this.topPos - 18, 72, 18)
        .build()
    );

    // 控制总览按钮
    this.runToggleBtn = addRenderableWidget(
      Button.builder(Component.empty(), btn ->
        sendAction(Action.TOGGLE_RUNNING)
      )
        .bounds(this.leftPos + 8, this.topPos + 52, 38, 16)
        .build()
    );
    this.redstoneBtn = addRenderableWidget(
      Button.builder(Component.empty(), btn ->
        sendAction(Action.CYCLE_REDSTONE)
      )
        .bounds(this.leftPos + 48, this.topPos + 52, 42, 16)
        .build()
    );
    this.hologramBtn = addRenderableWidget(
      Button.builder(Component.empty(), btn ->
        sendAction(Action.TOGGLE_HOLOGRAM)
      )
        .bounds(this.leftPos + 92, this.topPos + 52, 40, 16)
        .build()
    );
    this.recheckBtn = addRenderableWidget(
      Button.builder(
        Component.translatable("gui.coraconic.void_extractor.btn.recheck"),
        btn -> sendAction(Action.RECHECK_STRUCTURE)
      )
        .bounds(this.leftPos + 134, this.topPos + 52, 34, 16)
        .build()
    );

    // 矿物过滤页控件
    this.searchBox = addRenderableWidget(
      new EditBox(
        this.font,
        this.leftPos + 8,
        this.topPos + 20,
        98,
        14,
        Component.translatable("gui.coraconic.void_extractor.filter.search")
      )
    );
    this.searchBox.setMaxLength(48);
    this.searchBox.setResponder(s -> this.filterScrollRow = 0);

    this.modeBtn = addRenderableWidget(
      Button.builder(Component.empty(), btn ->
        sendFilter(C2SVoidExtractorFilterPayload.Action.TOGGLE_MODE, null)
      )
        .bounds(this.leftPos + 110, this.topPos + 19, 58, 16)
        .build()
    );
    this.selectAllBtn = addRenderableWidget(
      Button.builder(
        Component.translatable("gui.coraconic.void_extractor.filter.all"),
        btn -> sendFilter(C2SVoidExtractorFilterPayload.Action.SELECT_ALL, null)
      )
        .bounds(this.leftPos + 8, this.topPos + 38, 36, 16)
        .build()
    );
    this.invertBtn = addRenderableWidget(
      Button.builder(
        Component.translatable("gui.coraconic.void_extractor.filter.invert"),
        btn -> sendFilter(C2SVoidExtractorFilterPayload.Action.INVERT, null)
      )
        .bounds(this.leftPos + 46, this.topPos + 38, 36, 16)
        .build()
    );
    this.clearBtn = addRenderableWidget(
      Button.builder(
        Component.translatable("gui.coraconic.void_extractor.filter.clear"),
        btn -> sendFilter(C2SVoidExtractorFilterPayload.Action.CLEAR, null)
      )
        .bounds(this.leftPos + 84, this.topPos + 38, 36, 16)
        .build()
    );

    switchTab(this.activeTab);
    refreshWidgetState();
  }

  private void switchTab(Tab tab) {
    this.activeTab = tab;
    boolean overview = tab == Tab.OVERVIEW;
    this.menu.setFilterTabActive(!overview);
    this.tabOverviewBtn.active = !overview;
    this.tabFilterBtn.active = overview;

    this.runToggleBtn.visible = overview;
    this.redstoneBtn.visible = overview;
    this.hologramBtn.visible = overview;
    this.recheckBtn.visible = overview;

    this.searchBox.visible = !overview;
    this.modeBtn.visible = !overview;
    this.selectAllBtn.visible = !overview;
    this.invertBtn.visible = !overview;
    this.clearBtn.visible = !overview;
  }

  private void refreshWidgetState() {
    S2CVoidExtractorPoolSyncPayload s = this.menu.getSyncedState();
    this.runToggleBtn.setMessage(
      Component.translatable(
        s.running()
          ? "gui.coraconic.void_extractor.btn.stop"
          : "gui.coraconic.void_extractor.btn.start"
      )
    );
    this.redstoneBtn.setMessage(
      Component.translatable(
        "gui.coraconic.active_miner.redstone." +
          s.redstoneMode().name().toLowerCase(Locale.ROOT)
      )
    );
    this.hologramBtn.setMessage(
      Component.translatable(
        s.hologramEnabled()
          ? "gui.coraconic.void_extractor.btn.holo_on"
          : "gui.coraconic.void_extractor.btn.holo_off"
      )
    );
    this.modeBtn.setMessage(
      Component.translatable(
        s.filterMode() == MinerFilterMode.BLACKLIST
          ? "gui.coraconic.void_extractor.filter.blacklist"
          : "gui.coraconic.void_extractor.filter.whitelist"
      )
    );
  }

  private void sendAction(Action action) {
    PacketDistributor.sendToServer(
      new C2SVoidExtractorActionPayload(this.menu.getCorePos(), action)
    );
  }

  private void sendFilter(
    C2SVoidExtractorFilterPayload.Action action,
    ResourceLocation target
  ) {
    PacketDistributor.sendToServer(
      new C2SVoidExtractorFilterPayload(this.menu.getCorePos(), action, target)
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

    // 玩家物品栏槽框
    for (int row = 0; row < 3; row++) {
      for (int col = 0; col < 9; col++) {
        drawSlotFrame(
          graphics,
          this.leftPos + VoidExtractorCoreMenu.PLAYER_INV_X - 1 + col * 18,
          this.topPos + VoidExtractorCoreMenu.PLAYER_INV_Y - 1 + row * 18
        );
      }
    }
    for (int col = 0; col < 9; col++) {
      drawSlotFrame(
        graphics,
        this.leftPos + VoidExtractorCoreMenu.PLAYER_INV_X - 1 + col * 18,
        this.topPos + VoidExtractorCoreMenu.HOTBAR_Y - 1
      );
    }

    S2CVoidExtractorPoolSyncPayload s = this.menu.getSyncedState();
    if (this.activeTab == Tab.OVERVIEW) {
      renderOverviewBg(graphics, s);
    } else {
      renderFilterBg(graphics, s, mouseX, mouseY);
    }
  }

  private void renderOverviewBg(
    GuiGraphics graphics,
    S2CVoidExtractorPoolSyncPayload s
  ) {
    // 27 格输出槽框
    for (int row = 0; row < 3; row++) {
      for (int col = 0; col < 9; col++) {
        drawSlotFrame(
          graphics,
          this.leftPos + VoidExtractorCoreMenu.OUTPUT_X - 1 + col * 18,
          this.topPos + VoidExtractorCoreMenu.OUTPUT_Y - 1 + row * 18
        );
      }
    }

    // 能量条（x=8..168, y=20..28）
    int barX = this.leftPos + 8;
    int barY = this.topPos + 20;
    int barW = 160;
    int barH = 8;
    graphics.fill(barX, barY, barX + barW, barY + barH, 0xFF2B2B2B);
    double energyRatio = s.energyCapacity() > 0
      ? Math.min(1.0D, (double) s.energyStored() / s.energyCapacity())
      : 0.0D;
    int fillW = (int) Math.round((barW - 2) * energyRatio);
    if (fillW > 0) {
      graphics.fill(
        barX + 1,
        barY + 1,
        barX + 1 + fillW,
        barY + barH - 1,
        0xFF54FB0D
      );
    }

    // 提矿进度条（x=8..168, y=31..37）
    int progY = this.topPos + 31;
    graphics.fill(barX, progY, barX + barW, progY + 6, 0xFF2B2B2B);
    double progRatio = s.periodTicks() > 0
      ? Math.min(1.0D, (double) s.progress() / s.periodTicks())
      : 0.0D;
    int progW = (int) Math.round((barW - 2) * progRatio);
    if (progW > 0) {
      graphics.fill(
        barX + 1,
        progY + 1,
        barX + 1 + progW,
        progY + 5,
        s.profile().beamColorArgb()
      );
    }
  }

  private void renderFilterBg(
    GuiGraphics graphics,
    S2CVoidExtractorPoolSyncPayload s,
    int mouseX,
    int mouseY
  ) {
    int gx = this.leftPos + GRID_X;
    int gy = this.topPos + GRID_Y;
    int gw = GRID_COLS * CELL_SIZE;
    int gh = GRID_ROWS * CELL_SIZE;
    graphics.fill(gx - 1, gy - 1, gx + gw + 1, gy + gh + 1, 0xFF373737);
    graphics.fill(gx, gy, gx + gw, gy + gh, 0xFF222222);

    List<PoolEntryView> visible = filteredVisibleEntries(s);
    Set<ResourceLocation> filterSet = new HashSet<>(s.filteredItems());
    int startIdx = this.filterScrollRow * GRID_COLS;
    boolean precision = s.summary().precision() > 0;

    for (int i = 0; i < GRID_COLS * GRID_ROWS; i++) {
      int idx = startIdx + i;
      if (idx >= visible.size()) {
        break;
      }
      PoolEntryView entry = visible.get(idx);
      int col = i % GRID_COLS;
      int row = i / GRID_COLS;
      int cx = gx + col * CELL_SIZE;
      int cy = gy + row * CELL_SIZE;

      boolean inSet = filterSet.contains(entry.oreBlock());
      boolean allowed = s.filterMode() == MinerFilterMode.BLACKLIST
        ? !inSet
        : inSet;
      int borderColor = allowed ? 0xFF4CFF50 : 0xFFE04848;
      int fillColor = allowed ? 0xFF2A3B2A : 0xFF3B2222;
      graphics.fill(cx + 1, cy + 1, cx + CELL_SIZE - 1, cy + CELL_SIZE - 1, borderColor);
      graphics.fill(cx + 2, cy + 2, cx + CELL_SIZE - 2, cy + CELL_SIZE - 2, fillColor);

      Item displayItem = BuiltInRegistries.ITEM
        .getOptional(entry.oreBlock())
        .orElse(Items.BARRIER);
      graphics.renderItem(new ItemStack(displayItem), cx + 2, cy + 2);
    }
  }

  @Override
  protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
    graphics.drawString(this.font, this.title, 8, 6, 0x404040, false);
    graphics.drawString(
      this.font,
      this.playerInventoryTitle,
      this.inventoryLabelX,
      this.inventoryLabelY,
      0x404040,
      false
    );

    S2CVoidExtractorPoolSyncPayload s = this.menu.getSyncedState();
    if (this.activeTab == Tab.OVERVIEW) {
      int statusColor = switch (s.state()) {
        case RUNNING -> 0x228822;
        case IDLE -> 0x404040;
        case UNFORMED, BLOCKED_BEAM -> 0xB82020;
        case STALLED_ENERGY, STALLED_OUTPUT -> 0xB86000;
      };
      Component statusLine = Component.translatable(s.state().translationKey());
      if (s.state() == VoidExtractorState.BLOCKED_BEAM && s.blockedBeamPos() != null) {
        BlockPos bp = s.blockedBeamPos();
        statusLine = Component.literal(
          statusLine.getString() +
            " (" +
            bp.getX() +
            "," +
            bp.getY() +
            "," +
            bp.getZ() +
            ")"
        );
      } else if (s.summary().hasPrecisionFortuneConflict()) {
        statusLine = Component.translatable(
          "gui.coraconic.void_extractor.conflict_precision_fortune"
        );
        statusColor = 0xB86000;
      }
      graphics.drawString(this.font, statusLine, 8, 41, statusColor, false);
    } else {
      String passText = String.format(Locale.ROOT, "%.1f%%", s.passRate() * 100.0D);
      graphics.drawString(
        this.font,
        Component.translatable(
          "gui.coraconic.void_extractor.filter.pass_rate",
          passText
        ),
        122,
        42,
        0x404040,
        false
      );
    }
  }

  @Override
  public void render(
    GuiGraphics graphics,
    int mouseX,
    int mouseY,
    float partialTick
  ) {
    refreshWidgetState();
    super.render(graphics, mouseX, mouseY, partialTick);
    renderTooltip(graphics, mouseX, mouseY);

    S2CVoidExtractorPoolSyncPayload s = this.menu.getSyncedState();
    if (this.activeTab == Tab.OVERVIEW) {
      renderOverviewTooltips(graphics, s, mouseX, mouseY);
    } else {
      renderFilterTooltips(graphics, s, mouseX, mouseY);
    }
  }

  private void renderOverviewTooltips(
    GuiGraphics graphics,
    S2CVoidExtractorPoolSyncPayload s,
    int mouseX,
    int mouseY
  ) {
    int bx = this.leftPos + 8;
    int by = this.topPos + 20;
    if (mouseX >= bx && mouseX < bx + 160 && mouseY >= by && mouseY < by + 18) {
      ModuleSummary sum = s.summary();
      List<Component> lines = new ArrayList<>();
      lines.add(
        Component.literal(
          EnergyFormat.abbreviate(s.energyStored()) +
            " / " +
            EnergyFormat.abbreviate(s.energyCapacity()) +
            " FE"
        )
      );
      lines.add(
        Component.translatable(
          "gui.coraconic.void_extractor.tooltip.power_cycle",
          EnergyFormat.abbreviate(s.energyPerTick()),
          s.periodTicks(),
          String.format(Locale.ROOT, "%.1f%%", s.passRate() * 100.0D)
        ).withStyle(ChatFormatting.GRAY)
      );
      lines.add(
        Component.translatable(
          "gui.coraconic.void_extractor.tooltip.modules",
          sum.speed(),
          sum.efficiency(),
          sum.fortune(),
          sum.precision(),
          sum.buffer(),
          sum.energyPorts(),
          sum.itemPorts()
        ).withStyle(ChatFormatting.AQUA)
      );
      if (!s.structureFormed() && !s.failureReasonKey().isEmpty()) {
        lines.add(
          Component.translatable(s.failureReasonKey()).withStyle(ChatFormatting.RED)
        );
      }
      graphics.renderTooltip(this.font, lines, Optional.empty(), mouseX, mouseY);
    }
  }

  private void renderFilterTooltips(
    GuiGraphics graphics,
    S2CVoidExtractorPoolSyncPayload s,
    int mouseX,
    int mouseY
  ) {
    PoolEntryView hovered = findHoveredEntry(s, mouseX, mouseY);
    if (hovered == null) {
      return;
    }
    long totalWeight = 0L;
    for (PoolEntryView v : s.poolEntries()) {
      totalWeight += v.weight();
    }
    double pct = totalWeight > 0L ? (hovered.weight() * 100.0D) / totalWeight : 0.0D;
    boolean inSet = s.filteredItems().contains(hovered.oreBlock());
    boolean allowed = s.filterMode() == MinerFilterMode.BLACKLIST ? !inSet : inSet;
    Item oreItem = BuiltInRegistries.ITEM
      .getOptional(hovered.oreBlock())
      .orElse(Items.BARRIER);
    Item dropItem = BuiltInRegistries.ITEM
      .getOptional(hovered.normalDrop())
      .orElse(Items.BARRIER);
    List<Component> lines = List.of(
      new ItemStack(oreItem).getHoverName(),
      Component.translatable(
        "gui.coraconic.void_extractor.filter.drop_info",
        new ItemStack(dropItem).getHoverName(),
        hovered.minCount(),
        hovered.maxCount()
      ).withStyle(ChatFormatting.AQUA),
      Component.translatable(
        "gui.coraconic.void_extractor.filter.weight",
        String.format(Locale.ROOT, "%.2f%%", pct),
        hovered.minCount(),
        hovered.maxCount()
      ).withStyle(ChatFormatting.GRAY),
      Component.translatable(
        allowed
          ? "gui.coraconic.void_extractor.filter.status_allowed"
          : "gui.coraconic.void_extractor.filter.status_blocked"
      ).withStyle(allowed ? ChatFormatting.GREEN : ChatFormatting.RED)
    );
    graphics.renderTooltip(this.font, lines, Optional.empty(), mouseX, mouseY);
  }

  @Override
  public boolean mouseClicked(double mouseX, double mouseY, int button) {
    if (this.activeTab == Tab.FILTER && button == 0) {
      PoolEntryView hovered = findHoveredEntry(
        this.menu.getSyncedState(),
        (int) mouseX,
        (int) mouseY
      );
      if (hovered != null) {
        sendFilter(
          C2SVoidExtractorFilterPayload.Action.TOGGLE_ITEM,
          hovered.oreBlock()
        );
        return true;
      }
    }
    return super.mouseClicked(mouseX, mouseY, button);
  }

  @Override
  public boolean mouseScrolled(
    double mouseX,
    double mouseY,
    double scrollX,
    double scrollY
  ) {
    if (this.activeTab == Tab.FILTER) {
      int totalRows =
        (filteredVisibleEntries(this.menu.getSyncedState()).size() + GRID_COLS - 1) /
        GRID_COLS;
      int maxScroll = Math.max(0, totalRows - GRID_ROWS);
      if (scrollY < 0 && this.filterScrollRow < maxScroll) {
        this.filterScrollRow++;
        return true;
      }
      if (scrollY > 0 && this.filterScrollRow > 0) {
        this.filterScrollRow--;
        return true;
      }
    }
    return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
  }

  @Override
  public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
    if (this.activeTab == Tab.FILTER && this.searchBox.isFocused()) {
      if (keyCode == 256) {
        this.searchBox.setFocused(false);
        return true;
      }
      return this.searchBox.keyPressed(keyCode, scanCode, modifiers);
    }
    return super.keyPressed(keyCode, scanCode, modifiers);
  }

  private List<PoolEntryView> filteredVisibleEntries(
    S2CVoidExtractorPoolSyncPayload s
  ) {
    String q = this.searchBox != null
      ? this.searchBox.getValue().trim().toLowerCase(Locale.ROOT)
      : "";
    if (q.isEmpty()) {
      return s.poolEntries();
    }
    List<PoolEntryView> result = new ArrayList<>();
    for (PoolEntryView entry : s.poolEntries()) {
      Item oreItem = BuiltInRegistries.ITEM
        .getOptional(entry.oreBlock())
        .orElse(Items.AIR);
      Item dropItem = BuiltInRegistries.ITEM
        .getOptional(entry.normalDrop())
        .orElse(Items.AIR);
      String oreName = new ItemStack(oreItem)
        .getHoverName()
        .getString()
        .toLowerCase(Locale.ROOT);
      String dropName = new ItemStack(dropItem)
        .getHoverName()
        .getString()
        .toLowerCase(Locale.ROOT);
      if (
        oreName.contains(q) ||
        dropName.contains(q) ||
        entry.oreBlock().toString().toLowerCase(Locale.ROOT).contains(q) ||
        entry.normalDrop().toString().toLowerCase(Locale.ROOT).contains(q)
      ) {
        result.add(entry);
      }
    }
    return result;
  }

  private PoolEntryView findHoveredEntry(
    S2CVoidExtractorPoolSyncPayload s,
    int mouseX,
    int mouseY
  ) {
    int gx = this.leftPos + GRID_X;
    int gy = this.topPos + GRID_Y;
    if (
      mouseX < gx ||
      mouseY < gy ||
      mouseX >= gx + GRID_COLS * CELL_SIZE ||
      mouseY >= gy + GRID_ROWS * CELL_SIZE
    ) {
      return null;
    }
    int col = (mouseX - gx) / CELL_SIZE;
    int row = (mouseY - gy) / CELL_SIZE;
    int idx = (this.filterScrollRow + row) * GRID_COLS + col;
    List<PoolEntryView> visible = filteredVisibleEntries(s);
    return idx >= 0 && idx < visible.size() ? visible.get(idx) : null;
  }

  private static void drawSlotFrame(GuiGraphics graphics, int x, int y) {
    graphics.fill(x, y, x + 18, y + 18, 0xFF8B8B8B);
    graphics.fill(x, y, x + 17, y + 1, 0xFF373737);
    graphics.fill(x, y, x + 1, y + 17, 0xFF373737);
    graphics.fill(x + 1, y + 17, x + 18, y + 18, 0xFFFFFFFF);
    graphics.fill(x + 17, y + 1, x + 18, y + 18, 0xFFFFFFFF);
  }
}
