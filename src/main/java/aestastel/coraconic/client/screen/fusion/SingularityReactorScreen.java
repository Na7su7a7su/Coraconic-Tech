/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.client.screen.fusion;

import aestastel.coraconic.client.screen.widget.VanillaGuiWidgets;
import aestastel.coraconic.client.screen.widget.VanillaGuiWidgets.SlotStyle;
import aestastel.coraconic.common.blockentity.fusion.SingularityReactorBlockEntity;
import aestastel.coraconic.common.energy.EnergyFormat;
import aestastel.coraconic.common.fusion.SingularityReactorState;
import aestastel.coraconic.common.menu.SingularityReactorMenu;
import aestastel.coraconic.common.network.C2SSingularityReactorActionPayload;
import com.mojang.blaze3d.systems.RenderSystem;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.InventoryMenu;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * 高能中微子奇点聚变堆客户端主界面（遵循 AGENTS.md §4 原版灰白圆角窗口、分类标志槽与胶囊能量条规范）。
 */
public class SingularityReactorScreen
  extends AbstractContainerScreen<SingularityReactorMenu>
{

  private static final int FUEL_TANK_X = 11;
  private static final int FUEL_TANK_Y = 20;
  private static final int COOLANT_TANK_X = 33;
  private static final int COOLANT_TANK_Y = 20;
  private static final int TANK_W = 18;
  private static final int TANK_H = 58;

  private static final int TEMP_BAR_X = 176;
  private static final int SHIELD_BAR_X = 191;
  private static final int GAUGE_BAR_Y = 20;
  private static final int GAUGE_BAR_W = 12;
  private static final int GAUGE_BAR_H = 58;

  private static final int ENERGY_BAR_X = 206;
  private static final int ENERGY_BAR_Y = 20;

  private Button igniteButton;
  private Button shutdownButton;
  private Button tuneDownButton;
  private Button tuneUpButton;
  private Button holoButton;

  public SingularityReactorScreen(
    SingularityReactorMenu menu,
    Inventory playerInventory,
    Component title
  ) {
    super(menu, playerInventory, title);
    this.imageWidth = SingularityReactorMenu.IMAGE_WIDTH;
    this.imageHeight = SingularityReactorMenu.IMAGE_HEIGHT;
    this.inventoryLabelX = SingularityReactorMenu.PLAYER_INV_X;
    this.inventoryLabelY = SingularityReactorMenu.PLAYER_INV_Y - 11;
  }

  @Override
  protected void init() {
    super.init();
    int x = this.leftPos;
    int y = this.topPos;

    this.igniteButton = this.addRenderableWidget(
      Button.builder(
        Component.translatable("gui.coraconic.singularity_reactor.btn.ignite"),
        btn -> sendAction(C2SSingularityReactorActionPayload.ACTION_IGNITE, 0)
      )
        .bounds(x + 55, y + 84, 38, 16)
        .build()
    );
    this.shutdownButton = this.addRenderableWidget(
      Button.builder(
        Component.translatable(
          "gui.coraconic.singularity_reactor.btn.shutdown"
        ),
        btn -> sendAction(C2SSingularityReactorActionPayload.ACTION_SHUTDOWN, 0)
      )
        .bounds(x + 95, y + 84, 38, 16)
        .build()
    );
    this.tuneDownButton = this.addRenderableWidget(
      Button.builder(Component.literal("-"), btn ->
        sendAction(
          C2SSingularityReactorActionPayload.ACTION_ADJUST_TUNING,
          -SingularityReactorBlockEntity.TUNING_STEP
        )
      )
        .bounds(x + 135, y + 84, 17, 16)
        .build()
    );
    this.tuneUpButton = this.addRenderableWidget(
      Button.builder(Component.literal("+"), btn ->
        sendAction(
          C2SSingularityReactorActionPayload.ACTION_ADJUST_TUNING,
          SingularityReactorBlockEntity.TUNING_STEP
        )
      )
        .bounds(x + 154, y + 84, 17, 16)
        .build()
    );
    this.holoButton = this.addRenderableWidget(
      Button.builder(
        Component.translatable("gui.coraconic.singularity_reactor.btn.holo"),
        btn ->
          sendAction(
            C2SSingularityReactorActionPayload.ACTION_TOGGLE_HOLOGRAM,
            0
          )
      )
        .bounds(x + 55, y + 103, 57, 16)
        .build()
    );
    this.addRenderableWidget(
      Button.builder(
        Component.translatable("gui.coraconic.singularity_reactor.btn.recheck"),
        btn -> sendAction(C2SSingularityReactorActionPayload.ACTION_RECHECK, 0)
      )
        .bounds(x + 114, y + 103, 57, 16)
        .build()
    );
  }

  private void sendAction(int actionId, int value) {
    PacketDistributor.sendToServer(
      new C2SSingularityReactorActionPayload(
        this.menu.getBlockPos(),
        actionId,
        value
      )
    );
  }

  @Override
  public void render(
    GuiGraphics graphics,
    int mouseX,
    int mouseY,
    float partialTick
  ) {
    SingularityReactorState st = this.menu.getState();
    boolean evac = st == SingularityReactorState.MELTDOWN_EVACUATION;
    boolean quench = st == SingularityReactorState.QUENCH_COOLDOWN;
    this.igniteButton.active =
      st == SingularityReactorState.OFFLINE &&
      this.menu.isStructureFormed() &&
      !this.menu.getFuelFluid().isEmpty();
    this.shutdownButton.active =
      !evac && !quench && st != SingularityReactorState.OFFLINE;
    this.tuneDownButton.active =
      !evac && this.menu.getTuningPercent() > SingularityReactorBlockEntity.TUNING_MIN;
    this.tuneUpButton.active =
      !evac && this.menu.getTuningPercent() < SingularityReactorBlockEntity.TUNING_MAX;

    super.render(graphics, mouseX, mouseY, partialTick);
    this.renderTooltip(graphics, mouseX, mouseY);

    if (
      isHovering(
        TEMP_BAR_X + 1,
        GAUGE_BAR_Y + 1,
        GAUGE_BAR_W - 2,
        GAUGE_BAR_H - 2,
        mouseX,
        mouseY
      )
    ) {
      graphics.renderTooltip(
        this.font,
        Component.translatable(
          "gui.coraconic.singularity_reactor.tooltip.temp",
          formatInt((int) Math.round(this.menu.getTemperature())),
          formatInt((int) SingularityReactorBlockEntity.SAFE_TEMP_MAX)
        ),
        mouseX,
        mouseY
      );
    }

    if (
      isHovering(
        SHIELD_BAR_X + 1,
        GAUGE_BAR_Y + 1,
        GAUGE_BAR_W - 2,
        GAUGE_BAR_H - 2,
        mouseX,
        mouseY
      )
    ) {
      graphics.renderTooltip(
        this.font,
        Component.translatable(
          "gui.coraconic.singularity_reactor.tooltip.shield",
          String.format(Locale.ROOT, "%.1f", this.menu.getStability()),
          EnergyFormat.abbreviate(this.menu.getFieldDrain())
        ),
        mouseX,
        mouseY
      );
    }

    if (
      isHovering(ENERGY_BAR_X + 2, ENERGY_BAR_Y + 2, 14, 54, mouseX, mouseY)
    ) {
      long e = this.menu.getEnergyStored();
      long cap = SingularityReactorBlockEntity.ENERGY_CAPACITY;
      String text = Screen.hasShiftDown()
        ? EnergyFormat.detail(e) + " / " + EnergyFormat.detail(cap) + " FE"
        : EnergyFormat.abbreviate(e) +
        " / " +
        EnergyFormat.abbreviate(cap) +
        " FE";
      graphics.renderTooltip(this.font, Component.literal(text), mouseX, mouseY);
    }

    if (
      isHovering(
        FUEL_TANK_X + 1,
        FUEL_TANK_Y + 1,
        TANK_W - 2,
        TANK_H - 2,
        mouseX,
        mouseY
      )
    ) {
      renderFluidTooltip(
        graphics,
        this.menu.getFuelFluid(),
        SingularityReactorBlockEntity.FUEL_TANK_CAPACITY,
        mouseX,
        mouseY
      );
    }

    if (
      isHovering(
        COOLANT_TANK_X + 1,
        COOLANT_TANK_Y + 1,
        TANK_W - 2,
        TANK_H - 2,
        mouseX,
        mouseY
      )
    ) {
      renderFluidTooltip(
        graphics,
        this.menu.getCoolantFluid(),
        SingularityReactorBlockEntity.COOLANT_TANK_CAPACITY,
        mouseX,
        mouseY
      );
    }
  }

  private void renderFluidTooltip(
    GuiGraphics graphics,
    FluidStack fluid,
    int capacity,
    int mouseX,
    int mouseY
  ) {
    Component name = fluid.isEmpty()
      ? Component.translatable("gui.coraconic.fluid_storage_unit.empty")
      : fluid.getHoverName();
    Component amt = Component.translatable(
      "gui.coraconic.fluid_storage_unit.amount",
      formatInt(fluid.getAmount()),
      formatInt(capacity)
    );
    graphics.renderComponentTooltip(
      this.font,
      List.of(name, amt),
      mouseX,
      mouseY
    );
  }

  @Override
  protected void renderBg(
    GuiGraphics graphics,
    float partialTick,
    int mouseX,
    int mouseY
  ) {
    int x = this.leftPos;
    int y = this.topPos;

    VanillaGuiWidgets.drawRoundedWindow(
      graphics,
      x,
      y,
      this.imageWidth,
      this.imageHeight
    );

    // 左侧双液槽（燃料 + 冷却液）
    drawTankFrame(graphics, x + FUEL_TANK_X, y + FUEL_TANK_Y, TANK_W, TANK_H);
    renderFluidVertical(
      graphics,
      x + FUEL_TANK_X + 1,
      y + FUEL_TANK_Y + 1,
      TANK_W - 2,
      TANK_H - 2,
      this.menu.getFuelFluid(),
      SingularityReactorBlockEntity.FUEL_TANK_CAPACITY
    );

    drawTankFrame(
      graphics,
      x + COOLANT_TANK_X,
      y + COOLANT_TANK_Y,
      TANK_W,
      TANK_H
    );
    renderFluidVertical(
      graphics,
      x + COOLANT_TANK_X + 1,
      y + COOLANT_TANK_Y + 1,
      TANK_W - 2,
      TANK_H - 2,
      this.menu.getCoolantFluid(),
      SingularityReactorBlockEntity.COOLANT_TANK_CAPACITY
    );

    // 催化物品槽（物品输入蓝框）
    VanillaGuiWidgets.drawStyledSlot(
      graphics,
      x + SingularityReactorMenu.CATALYST_SLOT_X - 1,
      y + SingularityReactorMenu.CATALYST_SLOT_Y - 1,
      SlotStyle.ITEM_INPUT
    );

    // 中央工业遥测屏
    int screenX = x + 55;
    int screenY = y + 20;
    int screenW = 116;
    int screenH = 58;
    graphics.fill(
      screenX,
      screenY,
      screenX + screenW,
      screenY + screenH,
      0xFF373737
    );
    graphics.fill(
      screenX + 1,
      screenY + 1,
      screenX + screenW - 1,
      screenY + screenH - 1,
      0xFF1A2026
    );

    SingularityReactorState st = this.menu.getState();
    int stateColor = switch (st) {
      case ACTIVE -> 0xFF7EFFA8;
      case OVERCLOCK -> 0xFFA2FF28;
      case IGNITING -> 0xFF54D2CA;
      case UNSTABLE -> 0xFFFFB84D;
      case MELTDOWN_EVACUATION -> 0xFFFF3B3B;
      case QUENCH_COOLDOWN -> 0xFFE0A44F;
      default -> 0xFFB8C2CC;
    };

    graphics.drawString(
      this.font,
      Component.translatable(st.translationKey()),
      screenX + 5,
      screenY + 4,
      stateColor,
      false
    );

    if (!this.menu.isStructureFormed() && !this.menu.getErrorKey().isEmpty()) {
      graphics.drawString(
        this.font,
        Component.translatable(this.menu.getErrorKey()),
        screenX + 5,
        screenY + 16,
        0xFFFF6B6B,
        false
      );
    } else if (st == SingularityReactorState.MELTDOWN_EVACUATION) {
      int sec = Math.max(0, (this.menu.getEvacuationTicks() + 19) / 20);
      graphics.drawString(
        this.font,
        Component.translatable(
          "gui.coraconic.singularity_reactor.evac_timer",
          sec
        ),
        screenX + 5,
        screenY + 16,
        0xFFFF4040,
        false
      );
      graphics.drawString(
        this.font,
        Component.translatable("gui.coraconic.singularity_reactor.irreversible"),
        screenX + 5,
        screenY + 28,
        0xFFFFD84D,
        false
      );
    } else if (st == SingularityReactorState.IGNITING) {
      int pct = (int) Math.min(
        100L,
        (this.menu.getIgnitionProgress() * 100L) /
          SingularityReactorBlockEntity.IGNITION_ENERGY_REQUIRED
      );
      graphics.drawString(
        this.font,
        Component.translatable(
          "gui.coraconic.singularity_reactor.ignition",
          pct
        ),
        screenX + 5,
        screenY + 16,
        0xFF54D2CA,
        false
      );
    } else {
      graphics.drawString(
        this.font,
        Component.translatable(
          "gui.coraconic.singularity_reactor.net_output",
          EnergyFormat.abbreviate(this.menu.getNetOutput())
        ),
        screenX + 5,
        screenY + 16,
        0xFFD8FF7A,
        false
      );
      graphics.drawString(
        this.font,
        Component.translatable(
          "gui.coraconic.singularity_reactor.stability",
          String.format(Locale.ROOT, "%.1f", this.menu.getStability())
        ),
        screenX + 5,
        screenY + 27,
        this.menu.getStability() < 50.0D ? 0xFFFF6B6B : 0xFF7EFFA8,
        false
      );
      graphics.drawString(
        this.font,
        Component.translatable(
          "gui.coraconic.singularity_reactor.tuning",
          String.format(Locale.ROOT, "%.2f", this.menu.getTuningPercent() / 100.0D)
        ),
        screenX + 5,
        screenY + 38,
        0xFFE6EEF5,
        false
      );
      graphics.drawString(
        this.font,
        Component.translatable(
          "gui.coraconic.singularity_reactor.field_drain",
          EnergyFormat.abbreviate(this.menu.getFieldDrain())
        ),
        screenX + 5,
        screenY + 48,
        0xFF9FB0BF,
        false
      );
    }

    // 右侧三竖直条：1. 核心温度条 | 2. 护盾稳定度条 | 3. 标准 18×58 胶囊能量缓存槽
    double tempRatio = Mth.clamp(
      (this.menu.getTemperature() - SingularityReactorBlockEntity.AMBIENT_TEMP) /
        (SingularityReactorBlockEntity.MAX_TEMP -
          SingularityReactorBlockEntity.AMBIENT_TEMP),
      0.0D,
      1.0D
    );
    int tempColor = this.menu.getTemperature() >
      SingularityReactorBlockEntity.CRITICAL_TEMP
      ? 0xD8FF2B2B
      : this.menu.getTemperature() > SingularityReactorBlockEntity.SAFE_TEMP_MAX
        ? 0xD8FF8C24
        : 0xD845D4E8;
    drawVerticalGaugeBar(
      graphics,
      x + TEMP_BAR_X,
      y + GAUGE_BAR_Y,
      GAUGE_BAR_W,
      GAUGE_BAR_H,
      tempRatio,
      tempColor
    );

    double shieldRatio = Mth.clamp(
      this.menu.getStability() / 100.0D,
      0.0D,
      1.0D
    );
    int shieldColor = st == SingularityReactorState.MELTDOWN_EVACUATION
      ? 0xD8FF2020
      : this.menu.getStability() < 50.0D
        ? 0xD8FFA832
        : 0xD854E2D8;
    drawVerticalGaugeBar(
      graphics,
      x + SHIELD_BAR_X,
      y + GAUGE_BAR_Y,
      GAUGE_BAR_W,
      GAUGE_BAR_H,
      shieldRatio,
      shieldColor
    );

    double eRatio = Mth.clamp(
      (double) this.menu.getEnergyStored() /
        (double) SingularityReactorBlockEntity.ENERGY_CAPACITY,
      0.0D,
      1.0D
    );
    VanillaGuiWidgets.drawVerticalEnergyBar(
      graphics,
      x + ENERGY_BAR_X,
      y + ENERGY_BAR_Y,
      18,
      58,
      eRatio,
      false
    );

    // 玩家背包与快捷栏
    for (int row = 0; row < 3; row++) {
      int sy = y + SingularityReactorMenu.PLAYER_INV_Y - 1 + row * 18;
      for (int col = 0; col < 9; col++) {
        VanillaGuiWidgets.drawStyledSlot(
          graphics,
          x + SingularityReactorMenu.PLAYER_INV_X - 1 + col * 18,
          sy,
          SlotStyle.PLAIN
        );
      }
    }
    int hy = y + SingularityReactorMenu.HOTBAR_Y - 1;
    for (int col = 0; col < 9; col++) {
      VanillaGuiWidgets.drawStyledSlot(
        graphics,
        x + SingularityReactorMenu.PLAYER_INV_X - 1 + col * 18,
        hy,
        SlotStyle.PLAIN
      );
    }
  }

  private void drawTankFrame(GuiGraphics g, int x, int y, int w, int h) {
    g.fill(x + 1, y + 1, x + w - 1, y + h - 1, 0xFF8B8B8B);
    g.fill(x, y, x + w - 1, y + 1, 0xFF373737);
    g.fill(x, y + 1, x + 1, y + h - 1, 0xFF373737);
    g.fill(x, y + h - 1, x + w, y + h, 0xFFFFFFFF);
    g.fill(x + w - 1, y, x + w, y + h - 1, 0xFFFFFFFF);
  }

  private void drawVerticalGaugeBar(
    GuiGraphics g,
    int x,
    int y,
    int w,
    int h,
    double ratio,
    int fillColor
  ) {
    drawTankFrame(g, x, y, w, h);
    int innerH = h - 2;
    int filled = ratio <= 0.0D
      ? 0
      : Math.max(1, (int) Math.round(innerH * Mth.clamp(ratio, 0.0D, 1.0D)));
    if (filled > 0) {
      g.fill(x + 1, y + 1 + innerH - filled, x + w - 1, y + 1 + innerH, fillColor);
    }
    for (int i = 1; i <= 5; i++) {
      int ty = y + 1 + Math.round(innerH * i / 6.0F);
      g.fill(x + 1, ty, x + 1 + (i == 3 ? 4 : 2), ty + 1, 0xFF373737);
    }
  }

  private void renderFluidVertical(
    GuiGraphics graphics,
    int x,
    int y,
    int width,
    int height,
    FluidStack fluid,
    int capacity
  ) {
    if (!fluid.isEmpty() && capacity > 0) {
      double ratio = Mth.clamp(
        (double) fluid.getAmount() / (double) capacity,
        0.0D,
        1.0D
      );
      int filledH = Math.max(1, (int) Math.round(height * ratio));
      IClientFluidTypeExtensions ext = IClientFluidTypeExtensions.of(
        fluid.getFluid()
      );
      ResourceLocation still = ext.getStillTexture(fluid);
      if (still != null) {
        TextureAtlasSprite sprite = Minecraft.getInstance()
          .getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
          .apply(still);
        int tint = ext.getTintColor(fluid);
        float a = ((tint >>> 24) & 0xFF) / 255.0F;
        float r = ((tint >>> 16) & 0xFF) / 255.0F;
        float g = ((tint >>> 8) & 0xFF) / 255.0F;
        float b = (tint & 0xFF) / 255.0F;
        if (a <= 0.0F) {
          a = 1.0F;
        }
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(r, g, b, a);
        int yTop = y + height - filledH;
        int drawY = y + height;
        while (drawY > yTop) {
          int drawH = Math.min(16, drawY - yTop);
          drawY -= drawH;
          graphics.blit(x, drawY, 0, width, drawH, sprite);
        }
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.disableBlend();
      }
    }
    for (int i = 1; i <= 5; i++) {
      int ty = y + Math.round(height * i / 6.0F);
      graphics.fill(x, ty, x + (i == 3 ? 5 : 3), ty + 1, 0xFF373737);
    }
  }

  private static String formatInt(int value) {
    return NumberFormat.getIntegerInstance(Locale.ROOT).format(value);
  }
}
