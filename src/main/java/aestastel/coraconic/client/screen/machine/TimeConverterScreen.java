/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.client.screen.machine;

import aestastel.coraconic.client.screen.widget.EnergyConfigurableScreen;
import aestastel.coraconic.client.screen.widget.VanillaGuiWidgets;
import aestastel.coraconic.common.blockentity.TimeConverterBlockEntity;
import aestastel.coraconic.common.energy.EnergyFormat;
import aestastel.coraconic.common.menu.TimeConverterMenu;
import aestastel.coraconic.common.mining.active.RedstoneControlMode;
import aestastel.coraconic.common.network.C2STimeConverterActionPayload;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/**
 * 时间转换器客户端界面：
 * <ul>
 *   <li>左侧：符合 AGENTS.md §4 规范的 18×58 竖向能量缓存槽 + 连接引脚 + 红色能量输入物品槽</li>
 *   <li>右侧：实时世界时间栏、5 个预设时段（day/noon/evening/night/midnight）、0~24000 可拖动昼夜滑条与数字输入框</li>
 *   <li>底部控制行：立即切换时间按钮、跳过一天按钮、红石控制模式（忽略/高电平/低电平）与红石触发动作（目标时间/跳过一天）</li>
 *   <li>左外侧：6 面能量输入配置悬浮窗</li>
 * </ul>
 */
public class TimeConverterScreen
  extends EnergyConfigurableScreen<TimeConverterMenu>
{

  private static final int GUI_W = 212;
  private static final int GUI_H = 204;

  private static final int ENERGY_OUTER_X = 11;
  private static final int ENERGY_OUTER_Y = 17;
  private static final int ENERGY_OUTER_W = 18;
  private static final int ENERGY_OUTER_H = 58;

  private static final int DISCHARGE_OUTER_X = 11;
  private static final int DISCHARGE_OUTER_Y = 77;

  private static final int CTRL_X = 36;
  private static final int CTRL_W = 166;

  private static final int CLOCK_BAR_X = CTRL_X;
  private static final int CLOCK_BAR_Y = 17;
  private static final int CLOCK_BAR_W = CTRL_W;
  private static final int CLOCK_BAR_H = 14;

  private static final int PRESET_Y = 35;
  private static final int PRESET_W = 31;
  private static final int PRESET_H = 15;
  private static final int PRESET_GAP = 2;

  private static final int SLIDER_X = 37;
  private static final int SLIDER_Y = 54;
  private static final int SLIDER_W = 112;
  private static final int SLIDER_H = 14;

  private static final int INPUT_X = 153;
  private static final int INPUT_Y = 54;
  private static final int INPUT_W = 48;
  private static final int INPUT_H = 14;

  private static final int ACTION_Y = 72;
  private static final int ACTION_H = 16;
  private static final int CONVERT_X = 37;
  private static final int CONVERT_W = 82;
  private static final int SKIP_X = 122;
  private static final int SKIP_W = 79;

  private static final int REDSTONE_Y = 92;
  private static final int REDSTONE_H = 15;

  private static final int[] PRESET_TICKS = {
    TimeConverterBlockEntity.PRESET_DAY,
    TimeConverterBlockEntity.PRESET_NOON,
    TimeConverterBlockEntity.PRESET_EVENING,
    TimeConverterBlockEntity.PRESET_NIGHT,
    TimeConverterBlockEntity.PRESET_MIDNIGHT,
  };

  private static final String[] PRESET_KEYS = {
    "gui.coraconic.time_converter.preset.day",
    "gui.coraconic.time_converter.preset.noon",
    "gui.coraconic.time_converter.preset.evening",
    "gui.coraconic.time_converter.preset.night",
    "gui.coraconic.time_converter.preset.midnight",
  };

  private EditBox targetInput;
  private SkyTimelineSlider timelineSlider;
  private final List<Button> presetButtons = new ArrayList<>(5);
  private Button convertButton;
  private Button skipDayButton;
  private Button redstoneModeButton;
  private Button redstoneActionButton;

  private int localTargetTime;
  private int lastSyncedTargetTime = -1;
  private boolean suppressInputCallback = false;

  public TimeConverterScreen(
    TimeConverterMenu menu,
    Inventory playerInventory,
    Component title
  ) {
    super(menu, playerInventory, title);
    this.imageWidth = GUI_W;
    this.imageHeight = GUI_H;
    this.inventoryLabelX = TimeConverterMenu.PLAYER_INV_X;
    this.inventoryLabelY = TimeConverterMenu.PLAYER_INV_Y - 11;
    this.localTargetTime = menu.getTargetTime();
  }

  @Override
  protected void init() {
    super.init();
    this.presetButtons.clear();

    this.localTargetTime = this.menu.getTargetTime();
    this.lastSyncedTargetTime = this.localTargetTime;

    // 5 个时间预设按钮：day, noon, evening, night, midnight
    for (int i = 0; i < PRESET_TICKS.length; i++) {
      final int presetTick = PRESET_TICKS[i];
      int bx = this.leftPos + 37 + i * (PRESET_W + PRESET_GAP);
      int by = this.topPos + PRESET_Y;
      Button btn = Button.builder(Component.translatable(PRESET_KEYS[i]), b -> {
        applyLocalTargetTime(presetTick, true);
      })
        .bounds(bx, by, PRESET_W, PRESET_H)
        .build();
      this.presetButtons.add(btn);
      addRenderableWidget(btn);
    }

    // 0~24000 昼夜可视化滑条
    this.timelineSlider = new SkyTimelineSlider(
      this.leftPos + SLIDER_X,
      this.topPos + SLIDER_Y,
      SLIDER_W,
      SLIDER_H
    );
    addRenderableWidget(this.timelineSlider);

    // 0~24000 精确数字输入框
    this.targetInput = new EditBox(
      this.font,
      this.leftPos + INPUT_X,
      this.topPos + INPUT_Y,
      INPUT_W,
      INPUT_H,
      Component.translatable("gui.coraconic.time_converter.target_input")
    );
    this.targetInput.setMaxLength(5);
    this.targetInput.setFilter(s -> s.isEmpty() || s.chars().allMatch(Character::isDigit));
    setInputTextSilently(Integer.toString(this.localTargetTime));
    this.targetInput.setResponder(text -> {
      if (this.suppressInputCallback || text.isEmpty()) {
        return;
      }
      try {
        int parsed = Integer.parseInt(text);
        int clamped = TimeConverterBlockEntity.clampTargetTime(parsed);
        this.localTargetTime = clamped;
        sendSetTargetTime(clamped);
      } catch (NumberFormatException ignored) {}
    });
    addRenderableWidget(this.targetInput);

    // 切换时间按钮
    this.convertButton = Button.builder(
      Component.translatable("gui.coraconic.time_converter.action.convert"),
      b -> {
        commitInputTextIfNeeded();
        PacketDistributor.sendToServer(
          C2STimeConverterActionPayload.executeTargetTime(
            this.menu.containerId,
            this.menu.getBlockPos(),
            this.localTargetTime
          )
        );
      }
    )
      .bounds(
        this.leftPos + CONVERT_X,
        this.topPos + ACTION_Y,
        CONVERT_W,
        ACTION_H
      )
      .build();
    addRenderableWidget(this.convertButton);

    // 跳过一天按钮
    this.skipDayButton = Button.builder(
      Component.translatable("gui.coraconic.time_converter.action.skip_day"),
      b ->
        PacketDistributor.sendToServer(
          C2STimeConverterActionPayload.executeSkipDay(
            this.menu.containerId,
            this.menu.getBlockPos()
          )
        )
    )
      .bounds(
        this.leftPos + SKIP_X,
        this.topPos + ACTION_Y,
        SKIP_W,
        ACTION_H
      )
      .build();
    addRenderableWidget(this.skipDayButton);

    // 红石模式按钮（忽略 / 高电平 / 低电平）
    this.redstoneModeButton = Button.builder(redstoneModeLabel(), b ->
      PacketDistributor.sendToServer(
        C2STimeConverterActionPayload.cycleRedstoneMode(
          this.menu.containerId,
          this.menu.getBlockPos()
        )
      )
    )
      .bounds(
        this.leftPos + CONVERT_X,
        this.topPos + REDSTONE_Y,
        CONVERT_W,
        REDSTONE_H
      )
      .build();
    addRenderableWidget(this.redstoneModeButton);

    // 红石触发动作按钮（目标时间 / 跳过一天）
    this.redstoneActionButton = Button.builder(redstoneActionLabel(), b ->
      PacketDistributor.sendToServer(
        C2STimeConverterActionPayload.cycleRedstoneAction(
          this.menu.containerId,
          this.menu.getBlockPos()
        )
      )
    )
      .bounds(
        this.leftPos + SKIP_X,
        this.topPos + REDSTONE_Y,
        SKIP_W,
        REDSTONE_H
      )
      .build();
    addRenderableWidget(this.redstoneActionButton);
  }

  @Override
  protected void containerTick() {
    super.containerTick();
    int syncedTarget = this.menu.getTargetTime();
    if (
      syncedTarget != this.lastSyncedTargetTime &&
      (this.targetInput == null || !this.targetInput.isFocused()) &&
      (this.timelineSlider == null || !this.timelineSlider.dragging)
    ) {
      this.lastSyncedTargetTime = syncedTarget;
      this.localTargetTime = syncedTarget;
      setInputTextSilently(Integer.toString(syncedTarget));
    }
    if (this.redstoneModeButton != null) {
      this.redstoneModeButton.setMessage(redstoneModeLabel());
    }
    if (this.redstoneActionButton != null) {
      this.redstoneActionButton.setMessage(redstoneActionLabel());
    }
  }

  private void setInputTextSilently(String value) {
    if (this.targetInput == null) {
      return;
    }
    this.suppressInputCallback = true;
    this.targetInput.setValue(value);
    this.suppressInputCallback = false;
  }

  private void applyLocalTargetTime(int tick, boolean sendPacket) {
    int clamped = TimeConverterBlockEntity.clampTargetTime(tick);
    this.localTargetTime = clamped;
    this.lastSyncedTargetTime = clamped;
    setInputTextSilently(Integer.toString(clamped));
    if (sendPacket) {
      sendSetTargetTime(clamped);
    }
  }

  private void commitInputTextIfNeeded() {
    if (this.targetInput == null) {
      return;
    }
    String text = this.targetInput.getValue().trim();
    if (text.isEmpty()) {
      setInputTextSilently(Integer.toString(this.localTargetTime));
      return;
    }
    try {
      int clamped = TimeConverterBlockEntity.clampTargetTime(
        Integer.parseInt(text)
      );
      applyLocalTargetTime(clamped, true);
    } catch (NumberFormatException ignored) {
      setInputTextSilently(Integer.toString(this.localTargetTime));
    }
  }

  private void sendSetTargetTime(int targetTime) {
    PacketDistributor.sendToServer(
      C2STimeConverterActionPayload.setTargetTime(
        this.menu.containerId,
        this.menu.getBlockPos(),
        targetTime
      )
    );
  }

  @Override
  public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
    if (this.targetInput != null && this.targetInput.isFocused()) {
      if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
        commitInputTextIfNeeded();
        this.targetInput.setFocused(false);
        return true;
      }
      if (
        keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER
      ) {
        commitInputTextIfNeeded();
        this.targetInput.setFocused(false);
        return true;
      }
      return this.targetInput.keyPressed(keyCode, scanCode, modifiers);
    }
    return super.keyPressed(keyCode, scanCode, modifiers);
  }

  @Override
  public boolean charTyped(char codePoint, int modifiers) {
    if (this.targetInput != null && this.targetInput.isFocused()) {
      return this.targetInput.charTyped(codePoint, modifiers);
    }
    return super.charTyped(codePoint, modifiers);
  }

  @Override
  public void render(
    GuiGraphics graphics,
    int mouseX,
    int mouseY,
    float partialTick
  ) {
    super.render(graphics, mouseX, mouseY, partialTick);

    // 高亮当前选中的预设按钮边框
    for (int i = 0; i < this.presetButtons.size(); i++) {
      if (this.localTargetTime == PRESET_TICKS[i]) {
        Button b = this.presetButtons.get(i);
        graphics.renderOutline(
          b.getX(),
          b.getY(),
          b.getWidth(),
          b.getHeight(),
          0xFF54FB0D
        );
      }
    }

    this.renderTooltip(graphics, mouseX, mouseY);
    renderCustomTooltips(graphics, mouseX, mouseY);
    renderFaceConfigPanel(graphics, mouseX, mouseY);
  }

  private void renderCustomTooltips(
    GuiGraphics graphics,
    int mouseX,
    int mouseY
  ) {
    if (
      isHovering(
        ENERGY_OUTER_X,
        ENERGY_OUTER_Y,
        ENERGY_OUTER_W,
        ENERGY_OUTER_H,
        mouseX,
        mouseY
      )
    ) {
      List<Component> lines = List.of(
        Component.literal(energyText()),
        Component.translatable(
          "gui.coraconic.time_converter.tooltip.energy_rate",
          formatEnergyRate(this.menu.getEffectiveEnergyPerShiftTick())
        ).withStyle(ChatFormatting.GRAY)
      );
      graphics.renderComponentTooltip(this.font, lines, mouseX, mouseY);
      return;
    }

    for (int i = 0; i < this.presetButtons.size(); i++) {
      Button b = this.presetButtons.get(i);
      if (b.isHoveredOrFocused() && b.isMouseOver(mouseX, mouseY)) {
        int tick = PRESET_TICKS[i];
        long shift = TimeConverterBlockEntity.computeForwardShift(
          this.menu.getCurrentFullDayTime(),
          tick
        );
        long cost = this.menu.getEffectiveEnergyCost(shift);
        graphics.renderComponentTooltip(
          this.font,
          List.of(
            Component.translatable(
              "gui.coraconic.time_converter.tooltip.preset",
              formatClock(tick),
              formatInt(tick)
            ).withStyle(ChatFormatting.AQUA),
            Component.translatable(
              "gui.coraconic.time_converter.tooltip.shift_cost",
              formatLong(shift),
              EnergyFormat.abbreviate(cost)
            ).withStyle(
              this.menu.getEnergy() >= cost
                ? ChatFormatting.GRAY
                : ChatFormatting.RED
            )
          ),
          mouseX,
          mouseY
        );
        return;
      }
    }

    if (
      this.convertButton != null &&
      this.convertButton.isMouseOver(mouseX, mouseY)
    ) {
      long shift = TimeConverterBlockEntity.computeForwardShift(
        this.menu.getCurrentFullDayTime(),
        this.localTargetTime
      );
      long cost = this.menu.getEffectiveEnergyCost(shift);
      graphics.renderComponentTooltip(
        this.font,
        List.of(
          Component.translatable(
            "gui.coraconic.time_converter.tooltip.convert_target",
            formatClock(this.localTargetTime),
            formatInt(this.localTargetTime)
          ).withStyle(ChatFormatting.GOLD),
          Component.translatable(
            "gui.coraconic.time_converter.tooltip.shift_cost",
            formatLong(shift),
            EnergyFormat.abbreviate(cost)
          ).withStyle(
            this.menu.getEnergy() >= cost
              ? ChatFormatting.GREEN
              : ChatFormatting.RED
          )
        ),
        mouseX,
        mouseY
      );
      return;
    }

    if (
      this.skipDayButton != null &&
      this.skipDayButton.isMouseOver(mouseX, mouseY)
    ) {
      long cost = this.menu.getEffectiveEnergyCost(
        TimeConverterBlockEntity.TICKS_PER_DAY
      );
      graphics.renderComponentTooltip(
        this.font,
        List.of(
          Component.translatable(
            "gui.coraconic.time_converter.tooltip.skip_day_desc"
          ).withStyle(ChatFormatting.AQUA),
          Component.translatable(
            "gui.coraconic.time_converter.tooltip.shift_cost",
            formatLong(TimeConverterBlockEntity.TICKS_PER_DAY),
            EnergyFormat.abbreviate(cost)
          ).withStyle(
            this.menu.getEnergy() >= cost
              ? ChatFormatting.GREEN
              : ChatFormatting.RED
          )
        ),
        mouseX,
        mouseY
      );
      return;
    }

    if (
      this.redstoneModeButton != null &&
      this.redstoneModeButton.isMouseOver(mouseX, mouseY)
    ) {
      RedstoneControlMode mode = this.menu.getRedstoneMode();
      String key = switch (mode) {
        case IGNORE -> "gui.coraconic.time_converter.tooltip.redstone_ignore";
        case HIGH -> "gui.coraconic.time_converter.tooltip.redstone_high";
        case LOW -> "gui.coraconic.time_converter.tooltip.redstone_low";
      };
      graphics.renderComponentTooltip(
        this.font,
        List.of(Component.translatable(key).withStyle(ChatFormatting.GRAY)),
        mouseX,
        mouseY
      );
      return;
    }

    if (
      this.redstoneActionButton != null &&
      this.redstoneActionButton.isMouseOver(mouseX, mouseY)
    ) {
      TimeConverterBlockEntity.RedstoneAction action =
        this.menu.getRedstoneAction();
      String key =
        action == TimeConverterBlockEntity.RedstoneAction.SKIP_DAY
          ? "gui.coraconic.time_converter.tooltip.rs_action_skip_day"
          : "gui.coraconic.time_converter.tooltip.rs_action_target";
      graphics.renderComponentTooltip(
        this.font,
        List.of(Component.translatable(key).withStyle(ChatFormatting.GRAY)),
        mouseX,
        mouseY
      );
    }
  }

  @Override
  protected void renderBg(
    GuiGraphics graphics,
    float partialTick,
    int mouseX,
    int mouseY
  ) {
    // 1. 原版圆角灰白主窗口
    VanillaGuiWidgets.drawRoundedWindow(
      graphics,
      this.leftPos,
      this.topPos,
      this.imageWidth,
      this.imageHeight
    );

    // 2. 左侧能量缓存槽（18×58，合金炉圆角胶囊 + 底部 2px 红连接引脚）
    double energyRatio = this.menu.getEnergyCapacity() <= 0L
      ? 0.0D
      : Mth.clamp(
          (double) this.menu.getEnergy() /
          (double) this.menu.getEnergyCapacity(),
          0.0D,
          1.0D
        );
    VanillaGuiWidgets.drawVerticalEnergyBar(
      graphics,
      this.leftPos + ENERGY_OUTER_X,
      this.topPos + ENERGY_OUTER_Y,
      ENERGY_OUTER_W,
      ENERGY_OUTER_H,
      energyRatio,
      true
    );

    // 3. 能量输入物品槽（红色分类标志色）
    VanillaGuiWidgets.drawStyledSlot(
      graphics,
      this.leftPos + DISCHARGE_OUTER_X,
      this.topPos + DISCHARGE_OUTER_Y,
      VanillaGuiWidgets.SlotStyle.ENERGY_INPUT
    );

    // 4. 实时世界时间显示条（深岩灰凹槽）
    int cx = this.leftPos + CLOCK_BAR_X;
    int cy = this.topPos + CLOCK_BAR_Y;
    graphics.fill(cx, cy, cx + CLOCK_BAR_W, cy + CLOCK_BAR_H, 0xFF222A30);
    graphics.fill(
      cx + 1,
      cy + 1,
      cx + CLOCK_BAR_W - 1,
      cy + CLOCK_BAR_H - 1,
      0xFF1A2128
    );

    // 5. 玩家背包 3×9 与快捷栏 1×9
    for (int row = 0; row < 3; row++) {
      for (int col = 0; col < 9; col++) {
        VanillaGuiWidgets.drawStyledSlot(
          graphics,
          this.leftPos + TimeConverterMenu.PLAYER_INV_X - 1 + col * 18,
          this.topPos + TimeConverterMenu.PLAYER_INV_Y - 1 + row * 18,
          VanillaGuiWidgets.SlotStyle.PLAIN
        );
      }
    }
    for (int col = 0; col < 9; col++) {
      VanillaGuiWidgets.drawStyledSlot(
        graphics,
        this.leftPos + TimeConverterMenu.PLAYER_INV_X - 1 + col * 18,
        this.topPos + TimeConverterMenu.HOTBAR_Y - 1,
        VanillaGuiWidgets.SlotStyle.PLAIN
      );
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

    // 实时时间显示栏文字
    int timeOfDay = this.menu.getCurrentTimeOfDay();
    long dayCount = this.menu.getCurrentDayCount();
    Component leftClock = Component.translatable(
      "gui.coraconic.time_converter.current_day_clock",
      dayCount,
      formatClock(timeOfDay)
    );
    String rightTicks = timeOfDay + " / 24000";
    graphics.drawString(
      this.font,
      leftClock,
      CLOCK_BAR_X + 5,
      CLOCK_BAR_Y + 3,
      0xFF7CE8FF,
      false
    );
    graphics.drawString(
      this.font,
      rightTicks,
      CLOCK_BAR_X + CLOCK_BAR_W - 5 - this.font.width(rightTicks),
      CLOCK_BAR_Y + 3,
      0xFFE8D89C,
      false
    );

    // 状态或实时预估耗能（位于物品栏标题同行右侧）
    int status = this.menu.getStatusCode();
    Component infoText;
    int infoColor;
    if (status == TimeConverterBlockEntity.STATUS_SUCCESS) {
      infoText = Component.translatable(
        "gui.coraconic.time_converter.status.success"
      );
      infoColor = 0x267A3F;
    } else if (status == TimeConverterBlockEntity.STATUS_NO_ENERGY) {
      infoText = Component.translatable(
        "gui.coraconic.time_converter.status.no_energy"
      );
      infoColor = 0xB33A3A;
    } else if (status == TimeConverterBlockEntity.STATUS_SAME_TIME) {
      infoText = Component.translatable(
        "gui.coraconic.time_converter.status.same_time"
      );
      infoColor = 0x9A6B1A;
    } else {
      long shift = TimeConverterBlockEntity.computeForwardShift(
        this.menu.getCurrentFullDayTime(),
        this.localTargetTime
      );
      long cost = this.menu.getEffectiveEnergyCost(shift);
      infoText = Component.translatable(
        "gui.coraconic.time_converter.cost_preview",
        EnergyFormat.abbreviate(cost)
      );
      infoColor = this.menu.getEnergy() >= cost ? 0x404040 : 0xB33A3A;
    }
    int infoX = GUI_W - 10 - this.font.width(infoText);
    graphics.drawString(
      this.font,
      infoText,
      Math.max(82, infoX),
      this.inventoryLabelY,
      infoColor,
      false
    );
  }

  private Component redstoneModeLabel() {
    RedstoneControlMode mode = this.menu.getRedstoneMode();
    String key = switch (mode) {
      case IGNORE -> "gui.coraconic.time_converter.redstone.ignore";
      case HIGH -> "gui.coraconic.time_converter.redstone.high";
      case LOW -> "gui.coraconic.time_converter.redstone.low";
    };
    return Component.translatable(key);
  }

  private Component redstoneActionLabel() {
    TimeConverterBlockEntity.RedstoneAction action =
      this.menu.getRedstoneAction();
    String key =
      action == TimeConverterBlockEntity.RedstoneAction.SKIP_DAY
        ? "gui.coraconic.time_converter.rs_action.skip_day"
        : "gui.coraconic.time_converter.rs_action.target";
    return Component.translatable(key);
  }

  private String energyText() {
    long energy = this.menu.getEnergy();
    long capacity = this.menu.getEnergyCapacity();
    if (Screen.hasShiftDown()) {
      return EnergyFormat.detail(energy) + " / " + EnergyFormat.detail(capacity);
    }
    return (
      EnergyFormat.abbreviate(energy) +
      " / " +
      EnergyFormat.abbreviate(capacity)
    );
  }

  /** 将 Minecraft 时刻（0..24000，0 = 06:00）格式化为 24 小时制 HH:MM。 */
  private static String formatClock(int tick) {
    int normalized = Math.floorMod(
      tick,
      (int) TimeConverterBlockEntity.TICKS_PER_DAY
    );
    int totalMinutes = (int) Math.floor((normalized * 1440.0D) / 24000.0D);
    int hour = (6 + totalMinutes / 60) % 24;
    int minute = totalMinutes % 60;
    return String.format(Locale.ROOT, "%02d:%02d", hour, minute);
  }

  private static String formatInt(int value) {
    return NumberFormat.getIntegerInstance(Locale.US).format(value);
  }

  private static String formatLong(long value) {
    return NumberFormat.getIntegerInstance(Locale.US).format(value);
  }

  private static String formatEnergyRate(double rate) {
    if (Math.abs(rate - Math.rint(rate)) < 1.0E-4D) {
      return Long.toString(Math.round(rate));
    }
    return String.format(Locale.ROOT, "%.1f", rate);
  }

  /**
   * 0~24000 昼夜色带可拖动滑条控件。
   */
  private final class SkyTimelineSlider extends AbstractWidget {

    boolean dragging = false;

    SkyTimelineSlider(int x, int y, int width, int height) {
      super(
        x,
        y,
        width,
        height,
        Component.translatable("gui.coraconic.time_converter.slider")
      );
    }

    @Override
    protected void renderWidget(
      GuiGraphics graphics,
      int mouseX,
      int mouseY,
      float partialTick
    ) {
      int x = getX();
      int y = getY();
      int w = getWidth();
      int h = getHeight();

      // 凹槽外框
      graphics.fill(x, y, x + w - 1, y + 1, 0xFF373737);
      graphics.fill(x, y + 1, x + 1, y + h - 1, 0xFF373737);
      graphics.fill(x, y + h - 1, x + w, y + h, 0xFFFFFFFF);
      graphics.fill(x + w - 1, y, x + w, y + h - 1, 0xFFFFFFFF);

      int innerX = x + 1;
      int innerY = y + 1;
      int innerW = w - 2;
      int innerH = h - 2;

      // 按 0..24000 绘制昼夜天空渐变色带
      for (int px = 0; px < innerW; px++) {
        float tick = (px * 24000.0F) / Math.max(1, innerW - 1);
        int color = skyColorForTick(tick);
        graphics.fill(
          innerX + px,
          innerY,
          innerX + px + 1,
          innerY + innerH,
          color
        );
      }

      // 预设刻度标记（底边 2px）
      for (int preset : PRESET_TICKS) {
        int px =
          innerX +
          Math.round((preset / 24000.0F) * Math.max(1, innerW - 1));
        graphics.fill(px, innerY + innerH - 2, px + 1, innerY + innerH, 0xCCFFFFFF);
      }

      // 当前世界时间白线指示器
      int curTick = TimeConverterScreen.this.menu.getCurrentTimeOfDay();
      int curX =
        innerX + Math.round((curTick / 24000.0F) * Math.max(1, innerW - 1));
      graphics.fill(curX, innerY, curX + 1, innerY + innerH, 0xDDFFFFFF);

      // 目标时间可拖动滑块（金黄色高亮游标）
      int targetX =
        innerX +
        Math.round(
          (TimeConverterScreen.this.localTargetTime / 24000.0F) *
          Math.max(1, innerW - 1)
        );
      int thumbLeft = Mth.clamp(targetX - 2, innerX, innerX + innerW - 5);
      graphics.fill(
        thumbLeft,
        innerY,
        thumbLeft + 5,
        innerY + innerH,
        0xFF222222
      );
      graphics.fill(
        thumbLeft + 1,
        innerY + 1,
        thumbLeft + 4,
        innerY + innerH - 1,
        isHoveredOrFocused() || this.dragging ? 0xFFFFF199 : 0xFFFFD84D
      );
    }

    @Override
    public void onClick(double mouseX, double mouseY) {
      this.dragging = true;
      if (TimeConverterScreen.this.targetInput != null) {
        TimeConverterScreen.this.targetInput.setFocused(false);
      }
      updateFromMouse(mouseX, true);
    }

    @Override
    protected void onDrag(
      double mouseX,
      double mouseY,
      double dragX,
      double dragY
    ) {
      if (this.dragging) {
        updateFromMouse(mouseX, false);
      }
    }

    @Override
    public void onRelease(double mouseX, double mouseY) {
      if (this.dragging) {
        this.dragging = false;
        updateFromMouse(mouseX, true);
      }
    }

    private void updateFromMouse(double mouseX, boolean sendPacket) {
      int innerX = getX() + 1;
      int innerW = Math.max(1, getWidth() - 2);
      double ratio = Mth.clamp((mouseX - innerX) / (innerW - 1.0D), 0.0D, 1.0D);
      int rawTick = (int) Math.round(ratio * 24000.0D);
      int snapped = Screen.hasShiftDown()
        ? rawTick
        : (rawTick <= 25
            ? 0
            : (rawTick >= 23975 ? 24000 : ((rawTick + 25) / 50) * 50));
      applyLocalTargetTime(snapped, sendPacket);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
      defaultButtonNarrationText(output);
    }

    private static int skyColorForTick(float tick) {
      float[] stops = {
        0.0F,
        1000.0F,
        6000.0F,
        11000.0F,
        12500.0F,
        13800.0F,
        18000.0F,
        22500.0F,
        24000.0F,
      };
      int[] colors = {
        0xFFE89A54, // 06:00 日出
        0xFF69B7F0, // 07:00 白天
        0xFF429BF5, // 12:00 正午
        0xFF79A7D6, // 17:00 午后
        0xFFDC7336, // 18:30 傍晚
        0xFF262D5A, // 19:48 入夜
        0xFF10152E, // 00:00 午夜
        0xFF232B54, // 04:30 拂晓前
        0xFFE89A54, // 06:00 黎明
      };
      for (int i = 0; i < stops.length - 1; i++) {
        if (tick <= stops[i + 1]) {
          float span = stops[i + 1] - stops[i];
          float f = span <= 0.0F ? 0.0F : Mth.clamp((tick - stops[i]) / span, 0.0F, 1.0F);
          return lerpRgb(colors[i], colors[i + 1], f);
        }
      }
      return colors[colors.length - 1];
    }

    private static int lerpRgb(int c1, int c2, float t) {
      int r1 = (c1 >>> 16) & 0xFF;
      int g1 = (c1 >>> 8) & 0xFF;
      int b1 = c1 & 0xFF;
      int r2 = (c2 >>> 16) & 0xFF;
      int g2 = (c2 >>> 8) & 0xFF;
      int b2 = c2 & 0xFF;
      int r = Math.round(Mth.lerp(t, r1, r2));
      int g = Math.round(Mth.lerp(t, g1, g2));
      int b = Math.round(Mth.lerp(t, b1, b2));
      return 0xFF000000 | (r << 16) | (g << 8) | b;
    }
  }
}
