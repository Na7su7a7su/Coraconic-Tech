/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.client.screen.reactor;

import aestastel.coraconic.client.screen.widget.VanillaGuiWidgets;
import aestastel.coraconic.client.screen.widget.VanillaGuiWidgets.SlotStyle;
import aestastel.coraconic.common.blockentity.reactor.ResonanceReactorBlockEntity;
import aestastel.coraconic.common.energy.EnergyFormat;
import aestastel.coraconic.common.menu.ResonanceReactorMenu;
import aestastel.coraconic.common.network.C2SResonanceReactorActionPayload;
import aestastel.coraconic.common.network.C2SResonanceReactorActionPayload.Action;
import aestastel.coraconic.common.network.S2CResonanceReactorSyncPayload;
import aestastel.coraconic.common.reactor.ResonanceReactorState;
import aestastel.coraconic.common.reactor.ResonanceReactorValidator.ReactorSummary;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.InventoryMenu;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * 5×5×5 共振热核反应堆主控界面（严格遵守 AGENTS.md §4 原版灰白面板与槽位/能量条规范）。
 */
public class ResonanceReactorScreen
  extends AbstractContainerScreen<ResonanceReactorMenu>
{

  private static final int GUI_W = 186;
  private static final int GUI_H = 224;

  private static final int ENERGY_BAR_X = 9;
  private static final int ENERGY_BAR_Y = 70;
  private static final int ENERGY_BAR_W = 18;
  private static final int ENERGY_BAR_H = 58;

  private static final int TANK_X = 32;
  private static final int TANK_Y = 70;
  private static final int TANK_W = 18;
  private static final int TANK_H = 38;

  private static final int TEMP_BAR_X = 8;
  private static final int TEMP_BAR_Y = 28;
  private static final int TEMP_BAR_W = 170;
  private static final int TEMP_BAR_H = 8;

  private Button runBtn;
  private Button rsBtn;
  private Button holoBtn;
  private Button recheckBtn;

  private Button rodMinus10Btn;
  private Button rodMinus1Btn;
  private Button rodPlus1Btn;
  private Button rodPlus10Btn;

  public ResonanceReactorScreen(
    ResonanceReactorMenu menu,
    Inventory playerInventory,
    Component title
  ) {
    super(menu, playerInventory, title);
    this.imageWidth = GUI_W;
    this.imageHeight = GUI_H;
    this.inventoryLabelX = ResonanceReactorMenu.PLAYER_INV_X;
    this.inventoryLabelY = ResonanceReactorMenu.PLAYER_INV_Y - 10;
  }

  @Override
  protected void init() {
    super.init();
    this.menu.setSyncListener(this::refreshButtons);

    this.runBtn = addRenderableWidget(
      Button.builder(Component.empty(), b ->
        sendAction(Action.TOGGLE_RUNNING, 0)
      )
        .bounds(this.leftPos + 8, this.topPos + 39, 38, 13)
        .build()
    );
    this.rsBtn = addRenderableWidget(
      Button.builder(Component.empty(), b ->
        sendAction(Action.CYCLE_REDSTONE, 0)
      )
        .bounds(this.leftPos + 48, this.topPos + 39, 46, 13)
        .build()
    );
    this.holoBtn = addRenderableWidget(
      Button.builder(Component.empty(), b ->
        sendAction(Action.TOGGLE_HOLOGRAM, 0)
      )
        .bounds(this.leftPos + 96, this.topPos + 39, 42, 13)
        .build()
    );
    this.recheckBtn = addRenderableWidget(
      Button.builder(
        Component.translatable("gui.coraconic.resonance_reactor.btn.recheck"),
        b -> sendAction(Action.RECHECK_STRUCTURE, 0)
      )
        .bounds(this.leftPos + 140, this.topPos + 39, 38, 13)
        .build()
    );

    this.rodMinus10Btn = addRenderableWidget(
      Button.builder(Component.literal("-10"), b ->
        sendAction(Action.ADJUST_CONTROL_ROD, -10)
      )
        .bounds(this.leftPos + 102, this.topPos + 54, 22, 13)
        .build()
    );
    this.rodMinus1Btn = addRenderableWidget(
      Button.builder(Component.literal("-1"), b ->
        sendAction(Action.ADJUST_CONTROL_ROD, -1)
      )
        .bounds(this.leftPos + 125, this.topPos + 54, 15, 13)
        .build()
    );
    this.rodPlus1Btn = addRenderableWidget(
      Button.builder(Component.literal("+1"), b ->
        sendAction(Action.ADJUST_CONTROL_ROD, 1)
      )
        .bounds(this.leftPos + 141, this.topPos + 54, 15, 13)
        .build()
    );
    this.rodPlus10Btn = addRenderableWidget(
      Button.builder(Component.literal("+10"), b ->
        sendAction(Action.ADJUST_CONTROL_ROD, 10)
      )
        .bounds(this.leftPos + 157, this.topPos + 54, 21, 13)
        .build()
    );

    refreshButtons();
  }

  private void sendAction(Action action, int value) {
    PacketDistributor.sendToServer(
      new C2SResonanceReactorActionPayload(
        this.menu.getControllerPos(),
        action,
        value
      )
    );
  }

  private void refreshButtons() {
    S2CResonanceReactorSyncPayload sync = this.menu.getSyncedState();
    this.runBtn.setMessage(
      Component.translatable(
        sync.running()
          ? "gui.coraconic.resonance_reactor.btn.stop"
          : "gui.coraconic.resonance_reactor.btn.start"
      )
    );
    this.runBtn.active = !sync.scrammed();

    String rsKey = switch (sync.redstoneMode()) {
      case IGNORE -> "gui.coraconic.active_miner.redstone.ignore";
      case HIGH -> "gui.coraconic.active_miner.redstone.high";
      case LOW -> "gui.coraconic.active_miner.redstone.low";
    };
    this.rsBtn.setMessage(Component.translatable(rsKey));
    this.holoBtn.setMessage(
      Component.translatable(
        sync.hologramEnabled()
          ? "gui.coraconic.void_extractor.btn.holo_on"
          : "gui.coraconic.void_extractor.btn.holo_off"
      )
    );

    int rod = sync.controlRodInsertion();
    this.rodMinus10Btn.active = rod > 0;
    this.rodMinus1Btn.active = rod > 0;
    this.rodPlus1Btn.active = rod < 100;
    this.rodPlus10Btn.active = rod < 100;
  }

  @Override
  protected void renderBg(
    GuiGraphics graphics,
    float partialTick,
    int mouseX,
    int mouseY
  ) {
    int wx = this.leftPos;
    int wy = this.topPos;
    VanillaGuiWidgets.drawRoundedWindow(graphics, wx, wy, GUI_W, GUI_H);

    S2CResonanceReactorSyncPayload sync = this.menu.getSyncedState();

    // 1. 温度条 (8, 28, 170x8)
    renderTempBar(graphics, wx + TEMP_BAR_X, wy + TEMP_BAR_Y, sync.temperature());

    // 2. 合金炉标准 18×58 竖向能量缓存槽
    double energyRatio = sync.energyCapacity() <= 0L
      ? 0.0D
      : Mth.clamp(
          (double) sync.energyStored() / (double) sync.energyCapacity(),
          0.0D,
          1.0D
        );
    VanillaGuiWidgets.drawVerticalEnergyBar(
      graphics,
      wx + ENERGY_BAR_X,
      wy + ENERGY_BAR_Y,
      ENERGY_BAR_W,
      ENERGY_BAR_H,
      energyRatio,
      false
    );

    // 3. 冷却液储罐 (32, 70, 18x38) + 紫框流体输入槽 (32, 109)
    renderCoolantTank(graphics, wx + TANK_X, wy + TANK_Y, sync);
    VanillaGuiWidgets.drawStyledSlot(
      graphics,
      wx + ResonanceReactorMenu.BUCKET_X - 1,
      wy + ResonanceReactorMenu.BUCKET_Y - 1,
      SlotStyle.FLUID_INPUT
    );

    // 4. 燃料输入 3×3 (蓝框) + 乏燃料输出 3×3 (金框)
    for (int row = 0; row < 3; row++) {
      for (int col = 0; col < 3; col++) {
        VanillaGuiWidgets.drawStyledSlot(
          graphics,
          wx + ResonanceReactorMenu.INPUT_X + col * 18 - 1,
          wy + ResonanceReactorMenu.INPUT_Y + row * 18 - 1,
          SlotStyle.ITEM_INPUT
        );
        VanillaGuiWidgets.drawStyledSlot(
          graphics,
          wx + ResonanceReactorMenu.OUTPUT_X + col * 18 - 1,
          wy + ResonanceReactorMenu.OUTPUT_Y + row * 18 - 1,
          SlotStyle.ITEM_OUTPUT
        );
      }
    }

    // 5. 玩家背包 3×9 + 快捷栏 1×9 (普通灰框)
    for (int row = 0; row < 3; row++) {
      for (int col = 0; col < 9; col++) {
        VanillaGuiWidgets.drawStyledSlot(
          graphics,
          wx + ResonanceReactorMenu.PLAYER_INV_X + col * 18 - 1,
          wy + ResonanceReactorMenu.PLAYER_INV_Y + row * 18 - 1,
          SlotStyle.PLAIN
        );
      }
    }
    for (int col = 0; col < 9; col++) {
      VanillaGuiWidgets.drawStyledSlot(
        graphics,
        wx + ResonanceReactorMenu.PLAYER_INV_X + col * 18 - 1,
        wy + ResonanceReactorMenu.HOTBAR_Y - 1,
        SlotStyle.PLAIN
      );
    }
  }

  private void renderTempBar(GuiGraphics graphics, int x, int y, double tempK) {
    graphics.fill(x, y, x + TEMP_BAR_W, y + TEMP_BAR_H, 0xFF373737);
    graphics.fill(x + 1, y + 1, x + TEMP_BAR_W - 1, y + TEMP_BAR_H - 1, 0xFF8B8B8B);

    double norm = Mth.clamp(
      (tempK - ResonanceReactorBlockEntity.AMBIENT_TEMP_K) /
        (ResonanceReactorBlockEntity.SCRAM_TEMP_K -
          ResonanceReactorBlockEntity.AMBIENT_TEMP_K),
      0.0D,
      1.0D
    );
    int innerW = TEMP_BAR_W - 2;
    int fillW = (int) Math.round(innerW * norm);
    if (fillW > 0) {
      int color;
      if (tempK < 600.0D) {
        color = 0xFF3E95E5;
      } else if (tempK <= 1200.0D) {
        color = 0xFF4FD784;
      } else if (tempK < 1500.0D) {
        color = 0xFFF2B63D;
      } else {
        color = 0xFFE54B4B;
      }
      graphics.fill(x + 1, y + 1, x + 1 + fillW, y + TEMP_BAR_H - 1, color);
    }

    // 600K 与 1200K 最佳区间刻度标记
    int tick600 = x + 1 + (int) Math.round(innerW * (300.0D / 1500.0D));
    int tick1200 = x + 1 + (int) Math.round(innerW * (900.0D / 1500.0D));
    graphics.fill(tick600, y + 1, tick600 + 1, y + TEMP_BAR_H - 1, 0xFF2B2B2B);
    graphics.fill(tick1200, y + 1, tick1200 + 1, y + TEMP_BAR_H - 1, 0xFF2B2B2B);
  }

  private void renderCoolantTank(
    GuiGraphics graphics,
    int x,
    int y,
    S2CResonanceReactorSyncPayload sync
  ) {
    graphics.fill(x, y, x + TANK_W, y + TANK_H, 0xFF373737);
    graphics.fill(x + 1, y + 1, x + TANK_W - 1, y + TANK_H - 1, 0xFF8B8B8B);

    FluidStack fluid = sync.coolantFluid();
    int cap = sync.coolantCapacity();
    if (!fluid.isEmpty() && cap > 0) {
      int innerH = TANK_H - 2;
      int filled = Math.max(
        1,
        (int) Math.round(innerH * Mth.clamp((double) fluid.getAmount() / cap, 0.0D, 1.0D))
      );
      IClientFluidTypeExtensions ext = IClientFluidTypeExtensions.of(
        fluid.getFluid()
      );
      ResourceLocation still = ext.getStillTexture(fluid);
      if (still != null) {
        TextureAtlasSprite sprite = Minecraft.getInstance()
          .getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
          .apply(still);
        int x0 = x + 1;
        int x1 = x + TANK_W - 1;
        int y1 = y + TANK_H - 1;
        int y0 = y1 - filled;
        int tint = ext.getTintColor(fluid);
        float a = ((tint >>> 24) & 0xFF) / 255.0F;
        float r = ((tint >>> 16) & 0xFF) / 255.0F;
        float g = ((tint >>> 8) & 0xFF) / 255.0F;
        float b = (tint & 0xFF) / 255.0F;
        if (a <= 0.0F) a = 1.0F;

        graphics.enableScissor(x0, y0, x1, y1);
        RenderSystem.setShaderColor(r, g, b, a);
        for (int tx = x0; tx < x1; tx += 16) {
          for (int ty = y0; ty < y1; ty += 16) {
            graphics.blit(tx, ty, 0, 16, 16, sprite);
          }
        }
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        graphics.disableScissor();
      }
    }

    for (int i = 1; i <= 3; i++) {
      int lineY = y + (TANK_H * i) / 4;
      graphics.fill(x + 1, lineY, x + 5, lineY + 1, 0xFF373737);
    }
  }

  @Override
  protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
    graphics.drawString(
      this.font,
      this.title,
      this.titleLabelX,
      this.titleLabelY,
      0x404040,
      false
    );
    graphics.drawString(
      this.font,
      this.playerInventoryTitle,
      this.inventoryLabelX,
      this.inventoryLabelY,
      0x404040,
      false
    );

    S2CResonanceReactorSyncPayload sync = this.menu.getSyncedState();
    int stateColor = switch (sync.state()) {
      case RUNNING -> 0x1E8C3A;
      case UNFORMED, SCRAMMED -> 0xB02020;
      case NO_FUEL, ENERGY_FULL -> 0xA86B00;
      case STANDBY -> 0x404040;
    };

    String statusStr = Component.translatable(sync.state().translationKey())
      .getString();
    String rateStr = EnergyFormat.abbreviate(sync.powerPerTick()) + " FE/t";
    String tempStr = String.format("%.0fK", sync.temperature());
    graphics.drawString(
      this.font,
      statusStr + " | " + rateStr + " | " + tempStr,
      8,
      17,
      stateColor,
      false
    );

    graphics.drawString(
      this.font,
      Component.translatable(
        "gui.coraconic.resonance_reactor.control_rod",
        sync.controlRodInsertion()
      ),
      8,
      57,
      0x404040,
      false
    );

    if (!sync.structureFormed() && !sync.failureReasonKey().isEmpty()) {
      String err = Component.translatable(sync.failureReasonKey()).getString();
      if (err.length() > 28) {
        err = err.substring(0, 27) + "...";
      }
      graphics.drawString(this.font, err, 60, 129, 0xB02020, false);
    }
  }

  @Override
  public void render(
    GuiGraphics graphics,
    int mouseX,
    int mouseY,
    float partialTick
  ) {
    renderBackground(graphics, mouseX, mouseY, partialTick);
    super.render(graphics, mouseX, mouseY, partialTick);
    renderTooltip(graphics, mouseX, mouseY);
    renderExtraTooltips(graphics, mouseX, mouseY);
  }

  private void renderExtraTooltips(
    GuiGraphics graphics,
    int mouseX,
    int mouseY
  ) {
    S2CResonanceReactorSyncPayload sync = this.menu.getSyncedState();

    // 能量条 Tooltip
    if (
      isHovering(ENERGY_BAR_X, ENERGY_BAR_Y, ENERGY_BAR_W, ENERGY_BAR_H, mouseX, mouseY)
    ) {
      List<Component> lines = new ArrayList<>();
      lines.add(
        Component.literal(
          EnergyFormat.abbreviate(sync.energyStored()) +
          " / " +
          EnergyFormat.abbreviate(sync.energyCapacity()) +
          " FE"
        )
      );
      lines.add(
        Component.translatable(
          "gui.coraconic.resonance_reactor.tooltip.output",
          EnergyFormat.abbreviate(sync.powerPerTick())
        ).withStyle(ChatFormatting.GREEN)
      );
      ReactorSummary s = sync.summary();
      lines.add(
        Component.translatable(
          "gui.coraconic.resonance_reactor.tooltip.structure",
          sync.activeBurnColumns(),
          s.fuelColumns(),
          String.format("%.2fx", s.moderatorPowerMultiplier()),
          s.energyOutputPorts(),
          s.fluidInputPorts()
        ).withStyle(ChatFormatting.GRAY)
      );
      if (sync.tier().isAdvanced()) {
        double sizeScale =
          sync.tier().heightPowerScale(s.innerH()) *
          sync.tier().volumePowerMultiplier(s.interiorVolume());
        lines.add(
          Component.translatable(
            "gui.coraconic.resonance_reactor.tooltip.advanced_scale",
            s.innerW(),
            s.innerH(),
            s.innerD(),
            String.format("%.2fx", sizeScale)
          ).withStyle(ChatFormatting.AQUA)
        );
      }
      graphics.renderTooltip(this.font, lines, Optional.empty(), mouseX, mouseY);
      return;
    }

    // 温度条 Tooltip
    if (
      isHovering(TEMP_BAR_X, TEMP_BAR_Y, TEMP_BAR_W, TEMP_BAR_H, mouseX, mouseY)
    ) {
      double eff =
        ResonanceReactorBlockEntity.computeThermalEfficiency(sync.temperature()) *
        100.0D;
      List<Component> lines = new ArrayList<>();
      lines.add(
        Component.translatable(
          "gui.coraconic.resonance_reactor.tooltip.temperature",
          String.format("%.1f", sync.temperature()),
          String.format("%.0f", eff)
        )
      );
      lines.add(
        Component.translatable(
          "gui.coraconic.resonance_reactor.tooltip.temp_band"
        ).withStyle(ChatFormatting.GRAY)
      );
      if (sync.scrammed()) {
        lines.add(
          Component.translatable(
            "gui.coraconic.resonance_reactor.tooltip.scram_locked"
          ).withStyle(ChatFormatting.RED)
        );
      }
      graphics.renderTooltip(this.font, lines, Optional.empty(), mouseX, mouseY);
      return;
    }

    // 冷却液储罐 Tooltip
    if (isHovering(TANK_X, TANK_Y, TANK_W, TANK_H, mouseX, mouseY)) {
      List<Component> lines = new ArrayList<>();
      FluidStack fluid = sync.coolantFluid();
      if (fluid.isEmpty()) {
        lines.add(
          Component.translatable(
            "gui.coraconic.resonance_reactor.tooltip.coolant_empty",
            sync.coolantCapacity()
          )
        );
      } else {
        lines.add(
          Component.literal(
            fluid.getHoverName().getString() +
            ": " +
            String.format("%,d / %,d mB", fluid.getAmount(), sync.coolantCapacity())
          )
        );
      }
      lines.add(
        Component.translatable(
          "gui.coraconic.resonance_reactor.tooltip.coolant_types"
        ).withStyle(ChatFormatting.GRAY)
      );
      graphics.renderTooltip(this.font, lines, Optional.empty(), mouseX, mouseY);
      return;
    }

    // 结构未成型定位提示
    if (
      !sync.structureFormed() &&
      sync.firstInvalidPos() != null &&
      isHovering(8, 17, 170, 12, mouseX, mouseY)
    ) {
      BlockPos p = sync.firstInvalidPos();
      graphics.renderTooltip(
        this.font,
        List.of(
          Component.translatable(sync.failureReasonKey())
            .withStyle(ChatFormatting.RED),
          Component.literal(
            String.format("(%d, %d, %d)", p.getX(), p.getY(), p.getZ())
          ).withStyle(ChatFormatting.GRAY)
        ),
        Optional.empty(),
        mouseX,
        mouseY
      );
    }
  }
}
