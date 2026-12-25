/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.client.screen.machine;

import aestastel.coraconic.client.renderer.mining.ChunkDestroyerBoundsRenderer;
import aestastel.coraconic.client.screen.widget.MachineUpgradePanel;
import aestastel.coraconic.client.screen.widget.VanillaGuiWidgets;
import aestastel.coraconic.common.blockentity.mining.ChunkDestroyerBlockEntity;
import aestastel.coraconic.common.energy.EnergyFormat;
import aestastel.coraconic.common.menu.ChunkDestroyerMenu;
import aestastel.coraconic.common.mining.active.ActiveMinerState;
import aestastel.coraconic.common.mining.chunk.ChunkDestroyerBounds;
import aestastel.coraconic.common.network.C2SChunkDestroyerConfigPayload;
import aestastel.coraconic.common.network.C2SChunkDestroyerConfigPayload.Action;
import aestastel.coraconic.common.network.S2CChunkDestroyerSyncPayload;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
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

/**
 * 区块破坏器精简界面：
 * 以机器所在区块为中心调整 {@code -X / +X / -Z / +Z} 整区块扩展范围（全高度，无 Y 坐标配置与方块过滤）。
 */
public class ChunkDestroyerScreen
  extends AbstractContainerScreen<ChunkDestroyerMenu>
{

  private static final ResourceLocation BUTTON_SPRITE =
    ResourceLocation.withDefaultNamespace("widget/button");
  private static final ResourceLocation BUTTON_HIGHLIGHTED_SPRITE =
    ResourceLocation.withDefaultNamespace("widget/button_highlighted");
  private static final ResourceLocation BUTTON_DISABLED_SPRITE =
    ResourceLocation.withDefaultNamespace("widget/button_disabled");

  private static final int GUI_WIDTH = 256;
  private static final int GUI_HEIGHT = 270;

  private static final int ENERGY_BAR_X = 9;
  private static final int ENERGY_BAR_Y = 24;
  private static final int ENERGY_BAR_W = 14;
  private static final int ENERGY_BAR_H = 54;

  private static final int WORK_X = 28;
  private static final int WORK_W = 220;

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
  private static final int EXTENT_W = 53;
  private static final int EXTENT_GAP = 2;
  private static final int STEPPER_BTN_W = 11;
  private static final int STEPPER_NEG_X = 28;
  private static final int STEPPER_POS_X = STEPPER_NEG_X + EXTENT_W + EXTENT_GAP;
  private static final int STEPPER_NEG_Z = STEPPER_POS_X + EXTENT_W + EXTENT_GAP;
  private static final int STEPPER_POS_Z = STEPPER_NEG_Z + EXTENT_W + EXTENT_GAP;

  private static final int ROW4_Y = 75;
  private static final int ROW5_Y = 93;
  private static final int BTN_C1_X = 28;
  private static final int BTN_C1_W = 70;
  private static final int BTN_C2_X = 101;
  private static final int BTN_C2_W = 72;
  private static final int BTN_C3_X = 176;
  private static final int BTN_C3_W = 72;
  private static final int BTN_H = 16;

  private static final int TITLE_COLOR = 0xFF404040;
  private static final int BUTTON_TEXT_COLOR = 0xFFFFFFFF;
  private static final int BUTTON_HOVER_TEXT_COLOR = 0xFFFFFFA0;
  private static final int BUTTON_DISABLED_TEXT_COLOR = 0xFFA0A0A0;

  private final MachineUpgradePanel upgradePanel;

  public ChunkDestroyerScreen(
    ChunkDestroyerMenu menu,
    Inventory playerInventory,
    Component title
  ) {
    super(menu, playerInventory, title);
    this.imageWidth = GUI_WIDTH;
    this.imageHeight = GUI_HEIGHT;
    this.titleLabelX = 8;
    this.titleLabelY = 6;
    this.inventoryLabelX = ChunkDestroyerMenu.PLAYER_INV_X;
    this.inventoryLabelY = 178;
    this.upgradePanel = new MachineUpgradePanel(menu, menu.containerId);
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

    S2CChunkDestroyerSyncPayload state = this.menu.getSyncedState();
    Component summary = Component.translatable(
      "gui.coraconic.chunk_destroyer.chunk_summary",
      state.totalChunks(),
      state.blocksPerTick()
    );
    graphics.drawString(
      this.font,
      summary,
      GUI_WIDTH - 8 - this.font.width(summary),
      this.titleLabelY,
      0xFF555555,
      false
    );

    Component outputLabel = Component.translatable(
      "gui.coraconic.active_miner.output_slots"
    );
    graphics.drawString(
      this.font,
      outputLabel,
      ChunkDestroyerMenu.OUTPUT_SLOT_X,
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
      ChunkDestroyerMenu.REPLACE_SLOT_X +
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

    renderEnergyBar(graphics);
    VanillaGuiWidgets.drawStyledSlot(
      graphics,
      this.leftPos + ChunkDestroyerMenu.DISCHARGE_SLOT_X - 1,
      this.topPos + ChunkDestroyerMenu.DISCHARGE_SLOT_Y - 1,
      VanillaGuiWidgets.SlotStyle.ENERGY_INPUT
    );

    for (int row = 0; row < 3; row++) {
      for (int col = 0; col < 9; col++) {
        VanillaGuiWidgets.drawStyledSlot(
          graphics,
          this.leftPos + ChunkDestroyerMenu.OUTPUT_SLOT_X - 1 + col * 18,
          this.topPos + ChunkDestroyerMenu.OUTPUT_SLOT_Y - 1 + row * 18,
          VanillaGuiWidgets.SlotStyle.ITEM_OUTPUT
        );
        VanillaGuiWidgets.drawStyledSlot(
          graphics,
          this.leftPos + ChunkDestroyerMenu.PLAYER_INV_X - 1 + col * 18,
          this.topPos + ChunkDestroyerMenu.PLAYER_INV_Y - 1 + row * 18,
          VanillaGuiWidgets.SlotStyle.PLAIN
        );
      }
      VanillaGuiWidgets.drawStyledSlot(
        graphics,
        this.leftPos + ChunkDestroyerMenu.REPLACE_SLOT_X - 1,
        this.topPos + ChunkDestroyerMenu.REPLACE_SLOT_Y - 1 + row * 18,
        VanillaGuiWidgets.SlotStyle.ITEM_INPUT
      );
    }
    for (int col = 0; col < 9; col++) {
      VanillaGuiWidgets.drawStyledSlot(
        graphics,
        this.leftPos + ChunkDestroyerMenu.PLAYER_INV_X - 1 + col * 18,
        this.topPos + ChunkDestroyerMenu.HOTBAR_Y - 1,
        VanillaGuiWidgets.SlotStyle.PLAIN
      );
    }

    renderControls(graphics, this.menu.getSyncedState(), mouseX, mouseY);
  }

  private void renderEnergyBar(GuiGraphics graphics) {
    long capacity = this.menu.getCapacity();
    double ratio = capacity <= 0L
      ? 0.0D
      : Mth.clamp(
          (double) this.menu.getEnergy() / (double) capacity,
          0.0D,
          1.0D
        );
    VanillaGuiWidgets.drawVerticalEnergyBar(
      graphics,
      this.leftPos + ENERGY_BAR_X - 2,
      this.topPos + ENERGY_BAR_Y - 2,
      ENERGY_BAR_W + 4,
      ENERGY_BAR_H + 4,
      ratio,
      true
    );
  }

  private void renderControls(
    GuiGraphics graphics,
    S2CChunkDestroyerSyncPayload state,
    int mouseX,
    int mouseY
  ) {
    // 1. 状态与扫描进度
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

    int pct = state.totalScanPositions() <= 0L
      ? 0
      : (int) Math.min(
          100L,
          (state.scannedPositions() * 100L) / state.totalScanPositions()
        );
    String rightInfo = pct + "% | Q:" + state.queuedTargets();
    graphics.drawString(
      this.font,
      rightInfo,
      statusX + WORK_W - 4 - this.font.width(rightInfo),
      statusY + 4,
      0xFFBFC8D6,
      false
    );

    // 2. 启动/暂停、重扫、显示范围
    renderButton(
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
      state.running(),
      mouseX,
      mouseY
    );
    renderButton(
      graphics,
      this.leftPos + RESCAN_BTN_X,
      this.topPos + ROW2_Y,
      RESCAN_BTN_W,
      BTN_H,
      Component.translatable("gui.coraconic.active_miner.btn.rescan"),
      true,
      false,
      mouseX,
      mouseY
    );
    boolean boundsShown = isBoundsShown();
    renderButton(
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
      boundsShown,
      mouseX,
      mouseY
    );

    // 3. 以机器所在区块为中心的 X/Z 正负扩展范围
    renderStepper(
      graphics,
      this.leftPos + STEPPER_NEG_X,
      this.topPos + ROW3_Y,
      EXTENT_W,
      BTN_H,
      "-X:" + state.negX(),
      mouseX,
      mouseY
    );
    renderStepper(
      graphics,
      this.leftPos + STEPPER_POS_X,
      this.topPos + ROW3_Y,
      EXTENT_W,
      BTN_H,
      "+X:" + state.posX(),
      mouseX,
      mouseY
    );
    renderStepper(
      graphics,
      this.leftPos + STEPPER_NEG_Z,
      this.topPos + ROW3_Y,
      EXTENT_W,
      BTN_H,
      "-Z:" + state.negZ(),
      mouseX,
      mouseY
    );
    renderStepper(
      graphics,
      this.leftPos + STEPPER_POS_Z,
      this.topPos + ROW3_Y,
      EXTENT_W,
      BTN_H,
      "+Z:" + state.posZ(),
      mouseX,
      mouseY
    );

    // 4. 销毁产出 / 精准采集 / 替换方块
    renderButton(
      graphics,
      this.leftPos + BTN_C1_X,
      this.topPos + ROW4_Y,
      BTN_C1_W,
      BTN_H,
      Component.translatable(
        state.voidOutput()
          ? "gui.coraconic.chunk_destroyer.btn.void_on"
          : "gui.coraconic.chunk_destroyer.btn.void_off"
      ),
      true,
      state.voidOutput(),
      mouseX,
      mouseY
    );
    renderButton(
      graphics,
      this.leftPos + BTN_C2_X,
      this.topPos + ROW4_Y,
      BTN_C2_W,
      BTN_H,
      Component.translatable(
        state.silkTouch()
          ? "gui.coraconic.active_miner.btn.silk_on"
          : "gui.coraconic.active_miner.btn.silk_off"
      ),
      true,
      state.silkTouch(),
      mouseX,
      mouseY
    );
    renderButton(
      graphics,
      this.leftPos + BTN_C3_X,
      this.topPos + ROW4_Y,
      BTN_C3_W,
      BTN_H,
      Component.translatable(
        state.replaceBlocks()
          ? "gui.coraconic.active_miner.btn.replace_on"
          : "gui.coraconic.active_miner.btn.replace_off"
      ),
      true,
      state.replaceBlocks(),
      mouseX,
      mouseY
    );

    // 5. 自动弹出 / 红石控制 / 粒子效果
    renderButton(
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
      state.autoEject(),
      mouseX,
      mouseY
    );
    renderButton(
      graphics,
      this.leftPos + BTN_C2_X,
      this.topPos + ROW5_Y,
      BTN_C2_W,
      BTN_H,
      Component.translatable(
        "gui.coraconic.active_miner.redstone." +
          state.redstoneMode().name().toLowerCase()
      ),
      true,
      false,
      mouseX,
      mouseY
    );
    renderButton(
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
      state.particles(),
      mouseX,
      mouseY
    );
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
      S2CChunkDestroyerSyncPayload state = this.menu.getSyncedState();
      if (handleControlClick((int) mouseX, (int) mouseY, state)) {
        playClickSound();
        return true;
      }
    }

    return super.mouseClicked(mouseX, mouseY, button);
  }

  private boolean handleControlClick(
    int mx,
    int my,
    S2CChunkDestroyerSyncPayload state
  ) {
    if (isInside(mx, my, this.leftPos + START_BTN_X, this.topPos + ROW2_Y, START_BTN_W, BTN_H)) {
      sendConfig(
        C2SChunkDestroyerConfigPayload.toggleBool(
          this.menu.containerId,
          this.menu.getBlockPos(),
          Action.SET_RUNNING,
          !state.running()
        )
      );
      return true;
    }
    if (isInside(mx, my, this.leftPos + RESCAN_BTN_X, this.topPos + ROW2_Y, RESCAN_BTN_W, BTN_H)) {
      sendConfig(
        C2SChunkDestroyerConfigPayload.rescan(
          this.menu.containerId,
          this.menu.getBlockPos()
        )
      );
      return true;
    }
    if (isInside(mx, my, this.leftPos + BOUNDS_BTN_X, this.topPos + ROW2_Y, BOUNDS_BTN_W, BTN_H)) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.level != null) {
        ChunkDestroyerBoundsRenderer.toggle(
          mc.level.dimension(),
          this.menu.getBlockPos(),
          state.facing(),
          state.negX(),
          state.posX(),
          state.negZ(),
          state.posZ()
        );
      }
      return true;
    }

    int dNegX = checkStepperClick(mx, my, this.leftPos + STEPPER_NEG_X, this.topPos + ROW3_Y, EXTENT_W, BTN_H);
    if (dNegX != 0) {
      sendExtents(state.negX() + dNegX, state.posX(), state.negZ(), state.posZ());
      return true;
    }
    int dPosX = checkStepperClick(mx, my, this.leftPos + STEPPER_POS_X, this.topPos + ROW3_Y, EXTENT_W, BTN_H);
    if (dPosX != 0) {
      sendExtents(state.negX(), state.posX() + dPosX, state.negZ(), state.posZ());
      return true;
    }
    int dNegZ = checkStepperClick(mx, my, this.leftPos + STEPPER_NEG_Z, this.topPos + ROW3_Y, EXTENT_W, BTN_H);
    if (dNegZ != 0) {
      sendExtents(state.negX(), state.posX(), state.negZ() + dNegZ, state.posZ());
      return true;
    }
    int dPosZ = checkStepperClick(mx, my, this.leftPos + STEPPER_POS_Z, this.topPos + ROW3_Y, EXTENT_W, BTN_H);
    if (dPosZ != 0) {
      sendExtents(state.negX(), state.posX(), state.negZ(), state.posZ() + dPosZ);
      return true;
    }

    if (isInside(mx, my, this.leftPos + BTN_C1_X, this.topPos + ROW4_Y, BTN_C1_W, BTN_H)) {
      sendConfig(
        C2SChunkDestroyerConfigPayload.toggleBool(
          this.menu.containerId,
          this.menu.getBlockPos(),
          Action.SET_VOID_OUTPUT,
          !state.voidOutput()
        )
      );
      return true;
    }
    if (isInside(mx, my, this.leftPos + BTN_C2_X, this.topPos + ROW4_Y, BTN_C2_W, BTN_H)) {
      sendConfig(
        C2SChunkDestroyerConfigPayload.toggleBool(
          this.menu.containerId,
          this.menu.getBlockPos(),
          Action.SET_SILK_TOUCH,
          !state.silkTouch()
        )
      );
      return true;
    }
    if (isInside(mx, my, this.leftPos + BTN_C3_X, this.topPos + ROW4_Y, BTN_C3_W, BTN_H)) {
      sendConfig(
        C2SChunkDestroyerConfigPayload.toggleBool(
          this.menu.containerId,
          this.menu.getBlockPos(),
          Action.SET_REPLACE_BLOCKS,
          !state.replaceBlocks()
        )
      );
      return true;
    }

    if (isInside(mx, my, this.leftPos + BTN_C1_X, this.topPos + ROW5_Y, BTN_C1_W, BTN_H)) {
      sendConfig(
        C2SChunkDestroyerConfigPayload.toggleBool(
          this.menu.containerId,
          this.menu.getBlockPos(),
          Action.SET_AUTO_EJECT,
          !state.autoEject()
        )
      );
      return true;
    }
    if (isInside(mx, my, this.leftPos + BTN_C2_X, this.topPos + ROW5_Y, BTN_C2_W, BTN_H)) {
      sendConfig(
        C2SChunkDestroyerConfigPayload.enumOrdinal(
          this.menu.containerId,
          this.menu.getBlockPos(),
          Action.SET_REDSTONE_MODE,
          state.redstoneMode().ordinal() + 1
        )
      );
      return true;
    }
    if (isInside(mx, my, this.leftPos + BTN_C3_X, this.topPos + ROW5_Y, BTN_C3_W, BTN_H)) {
      sendConfig(
        C2SChunkDestroyerConfigPayload.toggleBool(
          this.menu.containerId,
          this.menu.getBlockPos(),
          Action.SET_PARTICLES,
          !state.particles()
        )
      );
      return true;
    }
    return false;
  }

  private void sendExtents(int negX, int posX, int negZ, int posZ) {
    sendConfig(
      C2SChunkDestroyerConfigPayload.extents(
        this.menu.containerId,
        this.menu.getBlockPos(),
        ChunkDestroyerBounds.clampExtent(negX),
        ChunkDestroyerBounds.clampExtent(posX),
        ChunkDestroyerBounds.clampExtent(negZ),
        ChunkDestroyerBounds.clampExtent(posZ)
      )
    );
  }

  private void sendConfig(C2SChunkDestroyerConfigPayload payload) {
    PacketDistributor.sendToServer(payload);
  }

  private void renderCustomTooltips(GuiGraphics graphics, int mx, int my) {
    S2CChunkDestroyerSyncPayload state = this.menu.getSyncedState();

    if (
      isInside(
        mx,
        my,
        this.leftPos + ENERGY_BAR_X - 1,
        this.topPos + ENERGY_BAR_Y - 1,
        ENERGY_BAR_W + 2,
        ENERGY_BAR_H + 2
      )
    ) {
      boolean shift = Screen.hasShiftDown();
      List<Component> lines = new ArrayList<>();
      lines.add(
        Component.literal(
          (shift
            ? EnergyFormat.detail(state.energyStored())
            : EnergyFormat.abbreviate(state.energyStored())) +
            " / " +
            (shift
              ? EnergyFormat.detail(state.energyCapacity())
              : EnergyFormat.abbreviate(state.energyCapacity())) +
            " FE"
        )
      );
      lines.add(
        Component.translatable(
          "gui.coraconic.chunk_destroyer.tooltip.rate",
          EnergyFormat.abbreviate(state.blockEnergyBase()),
          state.blocksPerTick()
        ).withStyle(ChatFormatting.GRAY)
      );
      lines.add(
        Component.translatable(
          "gui.coraconic.chunk_destroyer.tooltip.max_in",
          EnergyFormat.abbreviate(state.maxEnergyInput())
        ).withStyle(ChatFormatting.DARK_GRAY)
      );
      graphics.renderTooltip(this.font, lines, Optional.empty(), mx, my);
      return;
    }

    if (isInside(mx, my, this.leftPos + STEPPER_NEG_X, this.topPos + ROW3_Y, EXTENT_W, BTN_H)) {
      graphics.renderTooltip(
        this.font,
        Component.translatable("gui.coraconic.chunk_destroyer.tooltip.neg_x"),
        mx,
        my
      );
      return;
    }
    if (isInside(mx, my, this.leftPos + STEPPER_POS_X, this.topPos + ROW3_Y, EXTENT_W, BTN_H)) {
      graphics.renderTooltip(
        this.font,
        Component.translatable("gui.coraconic.chunk_destroyer.tooltip.pos_x"),
        mx,
        my
      );
      return;
    }
    if (isInside(mx, my, this.leftPos + STEPPER_NEG_Z, this.topPos + ROW3_Y, EXTENT_W, BTN_H)) {
      graphics.renderTooltip(
        this.font,
        Component.translatable("gui.coraconic.chunk_destroyer.tooltip.neg_z"),
        mx,
        my
      );
      return;
    }
    if (isInside(mx, my, this.leftPos + STEPPER_POS_Z, this.topPos + ROW3_Y, EXTENT_W, BTN_H)) {
      graphics.renderTooltip(
        this.font,
        Component.translatable("gui.coraconic.chunk_destroyer.tooltip.pos_z"),
        mx,
        my
      );
      return;
    }
    if (isInside(mx, my, this.leftPos + BTN_C1_X, this.topPos + ROW4_Y, BTN_C1_W, BTN_H)) {
      graphics.renderTooltip(
        this.font,
        Component.translatable("gui.coraconic.chunk_destroyer.tooltip.void_output"),
        mx,
        my
      );
    }
  }

  private boolean isBoundsShown() {
    Minecraft mc = Minecraft.getInstance();
    return (
      mc.level != null &&
      ChunkDestroyerBoundsRenderer.isShown(
        mc.level.dimension(),
        this.menu.getBlockPos()
      )
    );
  }

  private int checkStepperClick(
    int mx,
    int my,
    int x,
    int y,
    int w,
    int h
  ) {
    if (isInside(mx, my, x, y, STEPPER_BTN_W, h)) {
      return -1;
    }
    if (isInside(mx, my, x + w - STEPPER_BTN_W, y, STEPPER_BTN_W, h)) {
      return 1;
    }
    return 0;
  }

  private void renderStepper(
    GuiGraphics graphics,
    int x,
    int y,
    int w,
    int h,
    String text,
    int mouseX,
    int mouseY
  ) {
    renderButton(
      graphics,
      x,
      y,
      STEPPER_BTN_W,
      h,
      Component.literal("-"),
      true,
      false,
      mouseX,
      mouseY
    );
    drawSunkenWell(
      graphics,
      x + STEPPER_BTN_W,
      y,
      w - STEPPER_BTN_W * 2,
      h,
      0xFF2B2F37
    );
    graphics.drawCenteredString(
      this.font,
      text,
      x + w / 2,
      y + (h - 8) / 2,
      0xFFE8EEF6
    );
    renderButton(
      graphics,
      x + w - STEPPER_BTN_W,
      y,
      STEPPER_BTN_W,
      h,
      Component.literal("+"),
      true,
      false,
      mouseX,
      mouseY
    );
  }

  private void renderButton(
    GuiGraphics graphics,
    int x,
    int y,
    int w,
    int h,
    Component label,
    boolean enabled,
    boolean activeAccent,
    int mouseX,
    int mouseY
  ) {
    boolean hovered = enabled && isInside(mouseX, mouseY, x, y, w, h);
    ResourceLocation sprite = !enabled
      ? BUTTON_DISABLED_SPRITE
      : hovered
        ? BUTTON_HIGHLIGHTED_SPRITE
        : BUTTON_SPRITE;
    graphics.blitSprite(sprite, x, y, w, h);
    if (activeAccent && enabled) {
      graphics.fill(x + 1, y + h - 2, x + w - 1, y + h - 1, 0xFFFF8833);
    }
    int color = !enabled
      ? BUTTON_DISABLED_TEXT_COLOR
      : hovered
        ? BUTTON_HOVER_TEXT_COLOR
        : BUTTON_TEXT_COLOR;
    graphics.drawCenteredString(
      this.font,
      label,
      x + w / 2,
      y + (h - 8) / 2,
      color
    );
  }

  private static int stateAccentColor(ActiveMinerState state) {
    return switch (state) {
      case MINING -> 0xFFFF7A26;
      case SCANNING -> 0xFF3FD6FF;
      case FINISHED -> 0xFF66E07A;
      case STALLED_ENERGY, STALLED_OUTPUT, STALLED_REPLACE -> 0xFFFF4B4B;
      case IDLE -> 0xFF8A94A3;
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
    int mx,
    int my,
    int x,
    int y,
    int w,
    int h
  ) {
    return mx >= x && mx < x + w && my >= y && my < y + h;
  }

  private static void playClickSound() {
    Minecraft
      .getInstance()
      .getSoundManager()
      .play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
  }
}
