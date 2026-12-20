/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.client.screen.machine;

import aestastel.coraconic.CoraconicTech;
import aestastel.coraconic.client.screen.widget.EnergyConfigurableScreen;
import aestastel.coraconic.common.blockentity.SystemInstallerBlockEntity;
import aestastel.coraconic.common.energy.EnergyFormat;
import aestastel.coraconic.common.menu.SystemInstallerMenu;
import aestastel.coraconic.common.network.C2SUninstallSuiteCorePayload;
import aestastel.coraconic.common.suite.EquipmentSuiteData;
import aestastel.coraconic.common.suite.SuiteMaterialTier;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * 系统安装器客户端界面：复用来去自由的左侧 I/O 弹窗、圆角原版灰白窗体、
 * 6 格动态锁态增强镜像槽、安装进度条与主系统无损卸载按钮。
 */
public class SystemInstallerScreen
  extends EnergyConfigurableScreen<SystemInstallerMenu>
{

  private static final ResourceLocation TEXTURE =
    ResourceLocation.fromNamespaceAndPath(
      CoraconicTech.MODID,
      "textures/gui/system_installer.png"
    );

  private static final int GUI_W = 176;
  private static final int GUI_H = 224;

  private static final int BAR_X = 149;
  private static final int BAR_Y = 19;
  private static final int BAR_W = 14;
  private static final int BAR_H = 54;
  private static final int ENERGY_COLOR = 0x9A4FD784;

  private static final ResourceLocation BURN_PROGRESS_SPRITE =
    ResourceLocation.withDefaultNamespace("container/furnace/burn_progress");
  private static final int PROGRESS_X = 75;
  private static final int PROGRESS_Y = 24;
  private static final int PROGRESS_W = 24;
  private static final int PROGRESS_H = 16;

  private Button uninstallButton;

  public SystemInstallerScreen(
    SystemInstallerMenu menu,
    Inventory playerInventory,
    Component title
  ) {
    super(menu, playerInventory, title);
    this.imageWidth = GUI_W;
    this.imageHeight = GUI_H;
    this.inventoryLabelX = SystemInstallerMenu.PLAYER_INV_X;
    this.inventoryLabelY = SystemInstallerMenu.PLAYER_INV_Y - 10;
  }

  @Override
  protected void init() {
    super.init();
    this.uninstallButton = addRenderableWidget(
      Button.builder(
        Component.translatable("gui.coraconic.system_installer.uninstall"),
        btn ->
          PacketDistributor.sendToServer(
            new C2SUninstallSuiteCorePayload(this.menu.getBlockPos())
          )
      )
        .bounds(this.leftPos + 19, this.topPos + 45, 86, 15)
        .build()
    );
    updateButtonState();
  }

  private void updateButtonState() {
    if (this.uninstallButton != null) {
      this.uninstallButton.active = this.menu.canUninstallCore();
    }
  }

  @Override
  public void render(
    GuiGraphics graphics,
    int mouseX,
    int mouseY,
    float partialTick
  ) {
    updateButtonState();
    super.render(graphics, mouseX, mouseY, partialTick);
    this.renderTooltip(graphics, mouseX, mouseY);

    if (isHovering(BAR_X, BAR_Y, BAR_W, BAR_H, mouseX, mouseY)) {
      graphics.renderTooltip(
        this.font,
        Component.literal(energyText()),
        mouseX,
        mouseY
      );
    }

    if (
      this.uninstallButton != null &&
      this.uninstallButton.isHovered() &&
      !this.uninstallButton.active
    ) {
      EquipmentSuiteData suite = this.menu.getEquipmentSuiteData();
      if (suite != null && suite.hasAnyAugment()) {
        graphics.renderTooltip(
          this.font,
          Component.translatable(
            "gui.coraconic.system_installer.status.uninstall_blocked_augments"
          ),
          mouseX,
          mouseY
        );
      }
    }

    renderFaceConfigPanel(graphics, mouseX, mouseY);
  }

  @Override
  protected void renderBg(
    GuiGraphics graphics,
    float partialTick,
    int mouseX,
    int mouseY
  ) {
    graphics.blit(
      TEXTURE,
      this.leftPos,
      this.topPos,
      0f,
      0f,
      this.imageWidth,
      this.imageHeight,
      this.imageWidth,
      this.imageHeight
    );

    // 能量条填充（与既有机器界面一致的半透明绿色叠加，保留刻度线）
    int energyX = this.leftPos + BAR_X;
    int energyY = this.topPos + BAR_Y;
    long capacity = this.menu.getCapacity();
    double energyRatio = capacity <= 0L
      ? 0.0D
      : Mth.clamp(
          (double) this.menu.getEnergy() / (double) capacity,
          0.0D,
          1.0D
        );
    int energyFilled = (int) Math.round(BAR_H * energyRatio);
    if (energyFilled > 0) {
      graphics.fill(
        energyX,
        energyY + BAR_H - energyFilled,
        energyX + BAR_W,
        energyY + BAR_H,
        ENERGY_COLOR
      );
    }

    // 原版进度箭头填充
    int progressX = this.leftPos + PROGRESS_X;
    int progressY = this.topPos + PROGRESS_Y;
    int maxProgress = this.menu.getMaxProgress();
    double progressRatio = maxProgress <= 0
      ? 0.0D
      : Mth.clamp(
          (double) this.menu.getProgress() / (double) maxProgress,
          0.0D,
          1.0D
        );
    int progressFilled = (int) Math.round(PROGRESS_W * progressRatio);
    if (progressFilled > 0) {
      graphics.blitSprite(
        BURN_PROGRESS_SPRITE,
        PROGRESS_W,
        PROGRESS_H,
        0,
        0,
        progressX,
        progressY,
        progressFilled,
        PROGRESS_H
      );
    }

    // 12 个增强镜像槽位（2 行 × 6 列）动态高亮/锁态遮罩
    int unlocked = this.menu.getUnlockedAugmentSlots();
    EquipmentSuiteData suite = this.menu.getEquipmentSuiteData();
    int accent = suite != null ? (0xFF000000 | suite.coreTier().colorRgb()) : 0xFF555555;
    for (int i = 0; i < SuiteMaterialTier.MAX_AUGMENT_SLOTS; i++) {
      int col = i % SystemInstallerMenu.AUGMENT_COLS;
      int row = i / SystemInstallerMenu.AUGMENT_COLS;
      int sx =
        this.leftPos +
        SystemInstallerMenu.AUGMENT_START_X -
        1 +
        col * SystemInstallerMenu.AUGMENT_STEP_X;
      int sy =
        this.topPos +
        SystemInstallerMenu.AUGMENT_Y -
        1 +
        row * SystemInstallerMenu.AUGMENT_STEP_Y;
      if (i < unlocked) {
        graphics.fill(sx, sy, sx + 18, sy + 1, accent);
        graphics.fill(sx, sy + 17, sx + 18, sy + 18, accent);
        graphics.fill(sx, sy, sx + 1, sy + 18, accent);
        graphics.fill(sx + 17, sy, sx + 18, sy + 18, accent);
      } else {
        graphics.fill(sx + 1, sy + 1, sx + 17, sy + 17, 0xAA3A3A3A);
        graphics.fill(sx + 6, sy + 5, sx + 12, sy + 6, 0xFF7A7A7A);
        graphics.fill(sx + 6, sy + 6, sx + 7, sy + 8, 0xFF7A7A7A);
        graphics.fill(sx + 11, sy + 6, sx + 12, sy + 8, 0xFF7A7A7A);
        graphics.fill(sx + 5, sy + 8, sx + 13, sy + 13, 0xFF5C5C5C);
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

    // 增强槽区标题与当前已装主系统等级
    EquipmentSuiteData suite = this.menu.getEquipmentSuiteData();
    Component augLabel = suite != null
      ? Component.translatable(suite.coreTier().tooltipTitleKey())
          .withStyle(style -> style.withColor(suite.coreTier().colorRgb()))
      : Component.translatable("gui.coraconic.system_installer.augments_locked");
    graphics.drawString(
      this.font,
      augLabel,
      12,
      63,
      suite != null ? suite.coreTier().colorRgb() : 0x555555,
      suite != null
    );

    // 状态栏提示
    Component statusComp = resolveStatusComponent();
    if (statusComp != null) {
      int color = switch (this.menu.getStatusCode()) {
        case SystemInstallerBlockEntity.STATUS_INSTALLING -> 0x228822;
        case SystemInstallerBlockEntity.STATUS_NO_ENERGY,
          SystemInstallerBlockEntity.STATUS_RETURN_FULL -> 0xB86000;
        default -> 0xB82020;
      };
      graphics.drawString(this.font, statusComp, 12, 117, color, false);
    }
  }

  private Component resolveStatusComponent() {
    return switch (this.menu.getStatusCode()) {
      case SystemInstallerBlockEntity.STATUS_INSTALLING -> Component.translatable(
        "gui.coraconic.system_installer.status.installing"
      );
      case SystemInstallerBlockEntity.STATUS_NO_ENERGY -> Component.translatable(
        "gui.coraconic.system_installer.status.no_energy"
      );
      case SystemInstallerBlockEntity.STATUS_SAME_OR_LOWER_TIER -> Component.translatable(
        "gui.coraconic.system_installer.status.same_or_lower_tier"
      );
      case SystemInstallerBlockEntity.STATUS_RETURN_FULL -> Component.translatable(
        "gui.coraconic.system_installer.status.return_full"
      );
      case SystemInstallerBlockEntity.STATUS_UNINSTALL_BLOCKED_AUGMENTS -> Component.translatable(
        "gui.coraconic.system_installer.status.uninstall_blocked_augments"
      );
      default -> null;
    };
  }

  private String energyText() {
    long energy = this.menu.getEnergy();
    long cap = this.menu.getCapacity();
    if (Screen.hasShiftDown()) {
      return EnergyFormat.detail(energy) + " / " + EnergyFormat.detail(cap) + " FE";
    }
    return EnergyFormat.abbreviate(energy) + " / " + EnergyFormat.abbreviate(cap) + " FE";
  }
}
