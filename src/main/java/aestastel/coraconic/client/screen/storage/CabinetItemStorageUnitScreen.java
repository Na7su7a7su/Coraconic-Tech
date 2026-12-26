/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.client.screen.storage;

import aestastel.coraconic.client.screen.widget.EnergyConfigurableScreen;
import aestastel.coraconic.client.screen.widget.VanillaGuiWidgets;
import aestastel.coraconic.common.machine.upgrade.MachineUpgradeTable;
import aestastel.coraconic.common.machine.upgrade.MachineUpgradeType;
import aestastel.coraconic.common.menu.CabinetItemStorageUnitMenu;
import aestastel.coraconic.common.network.C2SCabinetActionPayload;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * 物品箱柜式存储单元客户端界面：
 * <ul>
 *   <li>严格遵循 AGENTS.md §4：标准浅灰圆角原版窗体、左侧蓝色物品输入槽、右侧金色物品输出槽</li>
 *   <li>中央：54×54 内凹展示框以 3× 缩放渲染所存物品大贴图，支持点击直存/直取</li>
 *   <li>展示框下方：已存储数量 / 抽屉容量文字与填充进度条，以及「锁定物品」「溢出销毁」开关按钮</li>
 *   <li>左外侧：6 面物品 I/O 配置窗与独占「扩容升级」插件窗</li>
 * </ul>
 */
public class CabinetItemStorageUnitScreen
  extends EnergyConfigurableScreen<CabinetItemStorageUnitMenu>
{

  private static final int GUI_W = 176;
  private static final int GUI_H = 204;

  private static final int DISPLAY_X = 61;
  private static final int DISPLAY_Y = 20;
  private static final int DISPLAY_SIZE = 54;

  private static final int BAR_X = 24;
  private static final int BAR_Y = 78;
  private static final int BAR_W = 128;
  private static final int BAR_H = 5;

  private static final int BTN_Y = 95;
  private static final int BTN_H = 14;
  private static final int LOCK_BTN_X = 16;
  private static final int LOCK_BTN_W = 68;
  private static final int VOID_BTN_X = 92;
  private static final int VOID_BTN_W = 68;

  private Button lockButton;
  private Button voidButton;
  private Button clearMarkButton;

  public CabinetItemStorageUnitScreen(
    CabinetItemStorageUnitMenu menu,
    Inventory playerInventory,
    Component title
  ) {
    super(menu, playerInventory, title);
    this.imageWidth = GUI_W;
    this.imageHeight = GUI_H;
    this.inventoryLabelX = CabinetItemStorageUnitMenu.PLAYER_INV_X;
    this.inventoryLabelY = CabinetItemStorageUnitMenu.PLAYER_INV_Y - 11;
  }

  @Override
  protected void init() {
    super.init();
    this.lockButton = null;
    this.voidButton = null;
    this.clearMarkButton = null;
    if (this.menu.isCreative()) {
      this.clearMarkButton = addRenderableWidget(
        Button.builder(
          Component.translatable("gui.coraconic.cabinet_storage.btn.clear_mark"),
          b ->
            PacketDistributor.sendToServer(
              new C2SCabinetActionPayload(
                this.menu.getBlockPos(),
                C2SCabinetActionPayload.ACTION_CLEAR_CREATIVE_MARK
              )
            )
        )
          .bounds(this.leftPos + 44, this.topPos + BTN_Y, 88, BTN_H)
          .build()
      );
    } else {
      this.lockButton = addRenderableWidget(
        Button.builder(Component.empty(), b ->
          PacketDistributor.sendToServer(
            new C2SCabinetActionPayload(
              this.menu.getBlockPos(),
              C2SCabinetActionPayload.ACTION_TOGGLE_LOCK
            )
          )
        )
          .bounds(this.leftPos + LOCK_BTN_X, this.topPos + BTN_Y, LOCK_BTN_W, BTN_H)
          .build()
      );
      this.voidButton = addRenderableWidget(
        Button.builder(Component.empty(), b ->
          PacketDistributor.sendToServer(
            new C2SCabinetActionPayload(
              this.menu.getBlockPos(),
              C2SCabinetActionPayload.ACTION_TOGGLE_VOID
            )
          )
        )
          .bounds(this.leftPos + VOID_BTN_X, this.topPos + BTN_Y, VOID_BTN_W, BTN_H)
          .build()
      );
    }
    refreshButtonLabels();
  }

  @Override
  protected void containerTick() {
    super.containerTick();
    refreshButtonLabels();
  }

  private void refreshButtonLabels() {
    if (this.clearMarkButton != null) {
      this.clearMarkButton.active = !this.menu.getDisplayItem().isEmpty();
    }
    if (this.lockButton != null) {
      boolean locked = this.menu.isLocked();
      this.lockButton.setMessage(
        Component.translatable(
          locked
            ? "gui.coraconic.cabinet_storage.btn.lock_on"
            : "gui.coraconic.cabinet_storage.btn.lock_off"
        )
      );
      this.lockButton.active = locked || !this.menu.getDisplayItem().isEmpty();
    }
    if (this.voidButton != null) {
      this.voidButton.setMessage(
        Component.translatable(
          this.menu.isVoidOverflow()
            ? "gui.coraconic.cabinet_storage.btn.void_on"
            : "gui.coraconic.cabinet_storage.btn.void_off"
        )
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
    int x = this.leftPos;
    int y = this.topPos;

    // 1. 原版灰白圆角窗体底板
    VanillaGuiWidgets.drawRoundedWindow(graphics, x, y, this.imageWidth, this.imageHeight);

    // 2. 蓝/金功能物品槽（AGENTS.md §4.1）
    VanillaGuiWidgets.drawStyledSlot(
      graphics,
      x + CabinetItemStorageUnitMenu.INPUT_SLOT_X - 1,
      y + CabinetItemStorageUnitMenu.INPUT_SLOT_Y - 1,
      VanillaGuiWidgets.SlotStyle.ITEM_INPUT
    );
    VanillaGuiWidgets.drawStyledSlot(
      graphics,
      x + CabinetItemStorageUnitMenu.OUTPUT_SLOT_X - 1,
      y + CabinetItemStorageUnitMenu.OUTPUT_SLOT_Y - 1,
      VanillaGuiWidgets.SlotStyle.ITEM_OUTPUT
    );

    // 3. 玩家背包与快捷栏原版普通槽
    for (int row = 0; row < 3; row++) {
      for (int col = 0; col < 9; col++) {
        VanillaGuiWidgets.drawStyledSlot(
          graphics,
          x + CabinetItemStorageUnitMenu.PLAYER_INV_X - 1 + col * 18,
          y + CabinetItemStorageUnitMenu.PLAYER_INV_Y - 1 + row * 18,
          VanillaGuiWidgets.SlotStyle.PLAIN
        );
      }
    }
    for (int col = 0; col < 9; col++) {
      VanillaGuiWidgets.drawStyledSlot(
        graphics,
        x + CabinetItemStorageUnitMenu.PLAYER_INV_X - 1 + col * 18,
        y + CabinetItemStorageUnitMenu.PLAYER_INV_Y - 1 + 58,
        VanillaGuiWidgets.SlotStyle.PLAIN
      );
    }

    // 4. 输入/输出引导小箭头（原版灰深凹风格）
    drawMiniArrow(graphics, x + 46, y + 49);
    drawMiniArrow(graphics, x + 120, y + 49);

    // 5. 中央大物品展示框（54×54 内凹原版框 + 深岩灰屏幕底）
    int dx = x + DISPLAY_X;
    int dy = y + DISPLAY_Y;
    graphics.fill(dx, dy, dx + DISPLAY_SIZE - 1, dy + 1, 0xFF373737);
    graphics.fill(dx, dy + 1, dx + 1, dy + DISPLAY_SIZE - 1, 0xFF373737);
    graphics.fill(dx, dy + DISPLAY_SIZE - 1, dx + DISPLAY_SIZE, dy + DISPLAY_SIZE, 0xFFFFFFFF);
    graphics.fill(dx + DISPLAY_SIZE - 1, dy, dx + DISPLAY_SIZE, dy + DISPLAY_SIZE - 1, 0xFFFFFFFF);
    graphics.fill(dx + 1, dy + 1, dx + DISPLAY_SIZE - 1, dy + DISPLAY_SIZE - 1, 0xFF262D36);
    graphics.fill(dx + 2, dy + 2, dx + DISPLAY_SIZE - 2, dy + DISPLAY_SIZE - 2, 0xFF1A2027);

    // 悬停高亮框
    if (isHoveringDisplay(mouseX, mouseY)) {
      graphics.fill(dx + 2, dy + 2, dx + DISPLAY_SIZE - 2, dy + DISPLAY_SIZE - 2, 0x28FFFFFF);
    }

    // 渲染中央 3× 放大物品大贴图（48×48 像素居中）
    ItemStack displayItem = this.menu.getDisplayItem();
    if (!displayItem.isEmpty()) {
      graphics.pose().pushPose();
      graphics.pose().translate(dx + 3.0F, dy + 3.0F, 100.0F);
      graphics.pose().scale(3.0F, 3.0F, 1.0F);
      graphics.renderFakeItem(displayItem, 0, 0);
      graphics.pose().popPose();
    } else {
      Component emptyTxt = Component.translatable(
        "gui.coraconic.cabinet_storage.empty"
      );
      int ew = this.font.width(emptyTxt);
      graphics.drawString(
        this.font,
        emptyTxt,
        dx + (DISPLAY_SIZE - ew) / 2,
        dy + (DISPLAY_SIZE - 8) / 2,
        0xFF6B7685,
        false
      );
    }

    // 6. 容量进度条
    int bx = x + BAR_X;
    int by = y + BAR_Y;
    graphics.fill(bx, by, bx + BAR_W, by + BAR_H, 0xFF373737);
    graphics.fill(bx + 1, by + 1, bx + BAR_W - 1, by + BAR_H - 1, 0xFF8B8B8B);
    String readout;
    if (this.menu.isCreative()) {
      boolean marked = !displayItem.isEmpty();
      if (marked) {
        graphics.fill(bx + 1, by + 1, bx + BAR_W - 1, by + BAR_H - 1, 0xFF75B870);
      }
      readout = marked ? "∞ / ∞" : "0 / ∞";
    } else {
      int stored = this.menu.getStoredCount();
      int maxCap = Math.max(1, this.menu.getMaxCapacity());
      float ratio = Mth.clamp((float) stored / (float) maxCap, 0.0F, 1.0F);
      int fillW = Math.round((BAR_W - 2) * ratio);
      if (fillW > 0) {
        int barColor = ratio >= 0.999F ? 0xFFE89A3C : 0xFF4FD784;
        graphics.fill(bx + 1, by + 1, bx + 1 + fillW, by + BAR_H - 1, barColor);
      }
      NumberFormat fmt = NumberFormat.getIntegerInstance(Locale.US);
      readout = fmt.format(stored) + " / " + fmt.format(maxCap);
    }

    // 7. 进度条下方居中显示「已存储 / 抽屉容量」
    int rw = this.font.width(readout);
    graphics.drawString(
      this.font,
      readout,
      x + (this.imageWidth - rw) / 2,
      y + BAR_Y + BAR_H + 2,
      0xFF404040,
      false
    );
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
    renderFaceConfigPanel(graphics, mouseX, mouseY);
  }

  private static void drawMiniArrow(GuiGraphics graphics, int x, int y) {
    // 10×7 像素精简灰箭头指向右侧
    graphics.fill(x, y + 2, x + 6, y + 5, 0xFF6E6E6E);
    graphics.fill(x + 6, y, x + 7, y + 7, 0xFF6E6E6E);
    graphics.fill(x + 7, y + 1, x + 8, y + 6, 0xFF6E6E6E);
    graphics.fill(x + 8, y + 2, x + 9, y + 5, 0xFF6E6E6E);
    graphics.fill(x + 9, y + 3, x + 10, y + 4, 0xFF6E6E6E);
  }

  @Override
  public boolean mouseClicked(double mouseX, double mouseY, int button) {
    if (super.mouseClicked(mouseX, mouseY, button)) {
      return true;
    }
    if ((button == 0 || button == 1) && isHoveringDisplay(mouseX, mouseY)) {
      int action = Screen.hasShiftDown()
        ? C2SCabinetActionPayload.ACTION_DISPLAY_SHIFT_CLICK
        : (button == 1
            ? C2SCabinetActionPayload.ACTION_DISPLAY_RIGHT_CLICK
            : C2SCabinetActionPayload.ACTION_DISPLAY_LEFT_CLICK);
      PacketDistributor.sendToServer(
        new C2SCabinetActionPayload(this.menu.getBlockPos(), action)
      );
      return true;
    }
    return false;
  }

  @Override
  protected void renderTooltip(GuiGraphics graphics, int mouseX, int mouseY) {
    super.renderTooltip(graphics, mouseX, mouseY);
    if (isOccludedByPopup(mouseX, mouseY)) {
      return;
    }
    if (isHoveringDisplay(mouseX, mouseY)) {
      List<Component> tips = new ArrayList<>();
      ItemStack item = this.menu.getDisplayItem();
      NumberFormat fmt = NumberFormat.getIntegerInstance(Locale.US);
      int stored = this.menu.getStoredCount();
      int maxCap = this.menu.getMaxCapacity();
      int upCount = this.menu.getUpgradeCount(MachineUpgradeType.CAPACITY);
      int mult = MachineUpgradeTable.capacityMultiplier(upCount);
      if (this.menu.isCreative()) {
        if (!item.isEmpty()) {
          tips.add(item.getHoverName());
          tips.add(
            Component.translatable(
              "gui.coraconic.cabinet_storage.tooltip.creative_infinite"
            ).withStyle(ChatFormatting.GREEN)
          );
        } else {
          tips.add(
            Component.translatable("gui.coraconic.cabinet_storage.empty")
              .withStyle(ChatFormatting.GRAY)
          );
          tips.add(
            Component.translatable(
              "gui.coraconic.cabinet_storage.tooltip.creative_void_hint"
            ).withStyle(ChatFormatting.GRAY)
          );
        }
        graphics.renderComponentTooltip(this.font, tips, mouseX, mouseY);
        return;
      }
      if (!item.isEmpty()) {
        tips.add(item.getHoverName());
        tips.add(
          Component.translatable(
            "gui.coraconic.cabinet_storage.tooltip.count",
            fmt.format(stored),
            fmt.format(maxCap)
          ).withStyle(ChatFormatting.GRAY)
        );
      } else {
        tips.add(
          Component.translatable("gui.coraconic.cabinet_storage.empty")
            .withStyle(ChatFormatting.GRAY)
        );
      }
      if (upCount > 0) {
        tips.add(
          Component.translatable(
            "tooltip.coraconic.cabinet_storage.upgrades",
            upCount,
            mult
          ).withStyle(ChatFormatting.GOLD)
        );
      }
      tips.add(
        Component.translatable("gui.coraconic.cabinet_storage.tooltip.click_hint")
          .withStyle(ChatFormatting.DARK_GRAY)
      );
      graphics.renderComponentTooltip(this.font, tips, mouseX, mouseY);
    }
  }

  private boolean isHoveringDisplay(double mouseX, double mouseY) {
    int dx = this.leftPos + DISPLAY_X;
    int dy = this.topPos + DISPLAY_Y;
    return (
      mouseX >= dx &&
      mouseX < dx + DISPLAY_SIZE &&
      mouseY >= dy &&
      mouseY < dy + DISPLAY_SIZE
    );
  }
}
