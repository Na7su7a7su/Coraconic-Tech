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
import aestastel.coraconic.common.blockentity.WeatherConverterBlockEntity;
import aestastel.coraconic.common.blockentity.WeatherConverterBlockEntity.WeatherTarget;
import aestastel.coraconic.common.energy.EnergyFormat;
import aestastel.coraconic.common.menu.WeatherConverterMenu;
import aestastel.coraconic.common.mining.active.RedstoneControlMode;
import aestastel.coraconic.common.network.C2SWeatherConverterActionPayload;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * 气象转换器客户端界面：
 * <ul>
 *   <li>左侧：符合 AGENTS.md §4 规范的 18×58 竖向能量缓存槽 + 连接引脚 + 红色能量输入物品槽</li>
 *   <li>右侧：实时世界天气栏、3 个目标天气切换选项（晴天/降雨/雷暴）、切换天气执行按钮与红石脉冲控制按钮</li>
 *   <li>左外侧：6 面能量输入配置与储能/能耗升级插件弹窗</li>
 * </ul>
 */
public class WeatherConverterScreen
  extends EnergyConfigurableScreen<WeatherConverterMenu>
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

  private static final int WEATHER_BAR_X = CTRL_X;
  private static final int WEATHER_BAR_Y = 17;
  private static final int WEATHER_BAR_W = CTRL_W;
  private static final int WEATHER_BAR_H = 16;

  private static final int TARGET_Y = 39;
  private static final int TARGET_W = 52;
  private static final int TARGET_H = 22;
  private static final int TARGET_GAP = 5;

  private static final int CONVERT_Y = 67;
  private static final int CONVERT_H = 18;

  private static final int REDSTONE_Y = 91;
  private static final int REDSTONE_H = 16;

  private static final WeatherTarget[] TARGETS = {
    WeatherTarget.CLEAR,
    WeatherTarget.RAIN,
    WeatherTarget.THUNDER,
  };

  private static final int[] TARGET_ACCENT_COLORS = {
    0xFFFFD84D, // 晴天：金黄
    0xFF4EB6FF, // 降雨：天蓝
    0xFFBA76F9, // 雷暴：电紫
  };

  private final List<Button> targetButtons = new ArrayList<>(3);
  private Button convertButton;
  private Button redstoneModeButton;

  public WeatherConverterScreen(
    WeatherConverterMenu menu,
    Inventory playerInventory,
    Component title
  ) {
    super(menu, playerInventory, title);
    this.imageWidth = GUI_W;
    this.imageHeight = GUI_H;
    this.inventoryLabelX = WeatherConverterMenu.PLAYER_INV_X;
    this.inventoryLabelY = WeatherConverterMenu.PLAYER_INV_Y - 11;
  }

  @Override
  protected void init() {
    super.init();
    this.targetButtons.clear();

    // 晴天 / 降雨 / 雷暴 3 个目标选择按钮
    for (int i = 0; i < TARGETS.length; i++) {
      final WeatherTarget target = TARGETS[i];
      int bx = this.leftPos + CTRL_X + i * (TARGET_W + TARGET_GAP);
      int by = this.topPos + TARGET_Y;
      Button btn = Button.builder(weatherName(target), b ->
        PacketDistributor.sendToServer(
          C2SWeatherConverterActionPayload.setTargetWeather(
            this.menu.containerId,
            this.menu.getBlockPos(),
            target
          )
        )
      )
        .bounds(bx, by, TARGET_W, TARGET_H)
        .build();
      this.targetButtons.add(btn);
      addRenderableWidget(btn);
    }

    // 切换天气执行按钮
    this.convertButton = Button.builder(
      Component.translatable("gui.coraconic.weather_converter.action.convert"),
      b ->
        PacketDistributor.sendToServer(
          C2SWeatherConverterActionPayload.executeConvert(
            this.menu.containerId,
            this.menu.getBlockPos(),
            this.menu.getTargetWeather()
          )
        )
    )
      .bounds(
        this.leftPos + CTRL_X,
        this.topPos + CONVERT_Y,
        CTRL_W,
        CONVERT_H
      )
      .build();
    addRenderableWidget(this.convertButton);

    // 红石脉冲模式循环按钮（忽略 / 高电平 / 低电平）
    this.redstoneModeButton = Button.builder(redstoneModeLabel(), b ->
      PacketDistributor.sendToServer(
        C2SWeatherConverterActionPayload.cycleRedstoneMode(
          this.menu.containerId,
          this.menu.getBlockPos()
        )
      )
    )
      .bounds(
        this.leftPos + CTRL_X,
        this.topPos + REDSTONE_Y,
        CTRL_W,
        REDSTONE_H
      )
      .build();
    addRenderableWidget(this.redstoneModeButton);
  }

  @Override
  protected void containerTick() {
    super.containerTick();
    if (this.redstoneModeButton != null) {
      this.redstoneModeButton.setMessage(redstoneModeLabel());
    }
  }

  @Override
  public void render(
    GuiGraphics graphics,
    int mouseX,
    int mouseY,
    float partialTick
  ) {
    super.render(graphics, mouseX, mouseY, partialTick);

    // 为 3 个天气按钮绘制顶部色条与当前选中高亮框
    WeatherTarget selected = this.menu.getTargetWeather();
    for (int i = 0; i < this.targetButtons.size(); i++) {
      Button b = this.targetButtons.get(i);
      graphics.fill(
        b.getX() + 2,
        b.getY() + 2,
        b.getX() + b.getWidth() - 2,
        b.getY() + 4,
        TARGET_ACCENT_COLORS[i]
      );
      if (TARGETS[i] == selected) {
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
    long cost = this.menu.getEffectiveConvertCost();
    boolean hasEnoughEnergy = this.menu.getEnergy() >= cost;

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
          "gui.coraconic.weather_converter.tooltip.energy_cost",
          EnergyFormat.abbreviate(cost)
        ).withStyle(ChatFormatting.GRAY)
      );
      graphics.renderComponentTooltip(this.font, lines, mouseX, mouseY);
      return;
    }

    for (int i = 0; i < this.targetButtons.size(); i++) {
      Button b = this.targetButtons.get(i);
      if (b.isMouseOver(mouseX, mouseY)) {
        WeatherTarget target = TARGETS[i];
        graphics.renderComponentTooltip(
          this.font,
          List.of(
            Component.translatable(
              "gui.coraconic.weather_converter.tooltip.select_target",
              weatherName(target)
            ).withStyle(ChatFormatting.AQUA),
            Component.translatable(
              "gui.coraconic.weather_converter.tooltip.natural_duration"
            ).withStyle(ChatFormatting.GRAY)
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
      WeatherTarget target = this.menu.getTargetWeather();
      graphics.renderComponentTooltip(
        this.font,
        List.of(
          Component.translatable(
            "gui.coraconic.weather_converter.tooltip.convert_target",
            weatherName(target)
          ).withStyle(ChatFormatting.GOLD),
          Component.translatable(
            "gui.coraconic.weather_converter.tooltip.energy_cost",
            EnergyFormat.abbreviate(cost)
          ).withStyle(hasEnoughEnergy ? ChatFormatting.GREEN : ChatFormatting.RED)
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
        case IGNORE -> "gui.coraconic.weather_converter.tooltip.redstone_ignore";
        case HIGH -> "gui.coraconic.weather_converter.tooltip.redstone_high";
        case LOW -> "gui.coraconic.weather_converter.tooltip.redstone_low";
      };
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

    // 4. 实时世界天气显示栏（深岩灰凹槽 + 像素天气小徽标）
    int bx = this.leftPos + WEATHER_BAR_X;
    int by = this.topPos + WEATHER_BAR_Y;
    graphics.fill(bx, by, bx + WEATHER_BAR_W, by + WEATHER_BAR_H, 0xFF222A30);
    graphics.fill(
      bx + 1,
      by + 1,
      bx + WEATHER_BAR_W - 1,
      by + WEATHER_BAR_H - 1,
      0xFF1A2128
    );
    drawWeatherBadge(
      graphics,
      bx + WEATHER_BAR_W - 14,
      by + 3,
      this.menu.getCurrentWorldWeather()
    );

    // 5. 玩家背包 3×9 与快捷栏 1×9
    for (int row = 0; row < 3; row++) {
      for (int col = 0; col < 9; col++) {
        VanillaGuiWidgets.drawStyledSlot(
          graphics,
          this.leftPos + WeatherConverterMenu.PLAYER_INV_X - 1 + col * 18,
          this.topPos + WeatherConverterMenu.PLAYER_INV_Y - 1 + row * 18,
          VanillaGuiWidgets.SlotStyle.PLAIN
        );
      }
    }
    for (int col = 0; col < 9; col++) {
      VanillaGuiWidgets.drawStyledSlot(
        graphics,
        this.leftPos + WeatherConverterMenu.PLAYER_INV_X - 1 + col * 18,
        this.topPos + WeatherConverterMenu.HOTBAR_Y - 1,
        VanillaGuiWidgets.SlotStyle.PLAIN
      );
    }
  }

  private static void drawWeatherBadge(
    GuiGraphics graphics,
    int x,
    int y,
    WeatherTarget weather
  ) {
    switch (weather) {
      case CLEAR -> {
        // 像素太阳（金黄核心 + 四向光芒）
        graphics.fill(x + 3, y + 3, x + 7, y + 7, 0xFFFFD84D);
        graphics.fill(x + 4, y + 1, x + 6, y + 2, 0xFFFFB830);
        graphics.fill(x + 4, y + 8, x + 6, y + 9, 0xFFFFB830);
        graphics.fill(x + 1, y + 4, x + 2, y + 6, 0xFFFFB830);
        graphics.fill(x + 8, y + 4, x + 9, y + 6, 0xFFFFB830);
      }
      case RAIN -> {
        // 像素云 + 蓝色雨滴
        graphics.fill(x + 2, y + 2, x + 8, y + 5, 0xFF9EB4C8);
        graphics.fill(x + 1, y + 3, x + 9, y + 5, 0xFF7D95AB);
        graphics.fill(x + 2, y + 6, x + 3, y + 9, 0xFF4EB6FF);
        graphics.fill(x + 5, y + 7, x + 6, y + 10, 0xFF4EB6FF);
        graphics.fill(x + 8, y + 6, x + 9, y + 9, 0xFF4EB6FF);
      }
      case THUNDER -> {
        // 像素乌云 + 金色闪电
        graphics.fill(x + 1, y + 1, x + 9, y + 4, 0xFF566074);
        graphics.fill(x + 5, y + 4, x + 7, y + 6, 0xFFFFE04A);
        graphics.fill(x + 3, y + 6, x + 6, y + 8, 0xFFFFE04A);
        graphics.fill(x + 4, y + 8, x + 6, y + 10, 0xFFFFA826);
      }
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

    // 实时世界天气文字
    WeatherTarget current = this.menu.getCurrentWorldWeather();
    Component currentLine = Component.translatable(
      "gui.coraconic.weather_converter.current_weather",
      weatherName(current)
    );
    int weatherColor = switch (current) {
      case CLEAR -> 0xFFFFE070;
      case RAIN -> 0xFF7CD4FF;
      case THUNDER -> 0xFFD2A4FF;
    };
    graphics.drawString(
      this.font,
      currentLine,
      WEATHER_BAR_X + 6,
      WEATHER_BAR_Y + 4,
      weatherColor,
      false
    );

    // 状态或耗能预览（与物品栏同行右对齐）
    int status = this.menu.getStatusCode();
    Component infoText;
    int infoColor;
    if (status == WeatherConverterBlockEntity.STATUS_SUCCESS) {
      infoText = Component.translatable(
        "gui.coraconic.weather_converter.status.success"
      );
      infoColor = 0x267A3F;
    } else if (status == WeatherConverterBlockEntity.STATUS_NO_ENERGY) {
      infoText = Component.translatable(
        "gui.coraconic.weather_converter.status.no_energy"
      );
      infoColor = 0xB33A3A;
    } else if (status == WeatherConverterBlockEntity.STATUS_SAME_WEATHER) {
      infoText = Component.translatable(
        "gui.coraconic.weather_converter.status.same_weather"
      );
      infoColor = 0x9A6B1A;
    } else {
      long cost = this.menu.getEffectiveConvertCost();
      infoText = Component.translatable(
        "gui.coraconic.weather_converter.cost_preview",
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

  private static Component weatherName(WeatherTarget target) {
    return switch (target) {
      case CLEAR -> Component.translatable(
        "gui.coraconic.weather_converter.weather.clear"
      );
      case RAIN -> Component.translatable(
        "gui.coraconic.weather_converter.weather.rain"
      );
      case THUNDER -> Component.translatable(
        "gui.coraconic.weather_converter.weather.thunder"
      );
    };
  }

  private Component redstoneModeLabel() {
    RedstoneControlMode mode = this.menu.getRedstoneMode();
    String key = switch (mode) {
      case IGNORE -> "gui.coraconic.weather_converter.redstone.ignore";
      case HIGH -> "gui.coraconic.weather_converter.redstone.high";
      case LOW -> "gui.coraconic.weather_converter.redstone.low";
    };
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
}
