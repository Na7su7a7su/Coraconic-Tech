/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.client.screen.transfer;

import aestastel.coraconic.common.energy.EnergyFormat;
import aestastel.coraconic.common.menu.TransferTerminalMenu;
import aestastel.coraconic.common.transfer.TransferTerminalMode;
import aestastel.coraconic.common.transfer.TransferType;
import com.mojang.blaze3d.systems.RenderSystem;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.InventoryMenu;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.fluids.FluidStack;
import org.lwjgl.glfw.GLFW;

/**
 * 普通传输端子界面（原版灰白风格）：支持输入/输出/阻断三态切换，能量与流体实时缓存条，
 * 以及物品端子每行 8 列的紧凑格位与分页控制（8/48/96/128 格）。
 *
 * <p>Vanilla-styled screen for Transfer Terminals: three-way mode switcher,
 * live energy/fluid buffer displays, and compact 8-column paginated item slots.
 */
public class TransferTerminalScreen
  extends AbstractContainerScreen<TransferTerminalMenu>
{

  private static final ResourceLocation BUTTON_SPRITE =
    ResourceLocation.withDefaultNamespace("widget/button");
  private static final ResourceLocation BUTTON_HIGHLIGHTED_SPRITE =
    ResourceLocation.withDefaultNamespace("widget/button_highlighted");
  private static final ResourceLocation BUTTON_DISABLED_SPRITE =
    ResourceLocation.withDefaultNamespace("widget/button_disabled");
  private static final ResourceLocation SLOT_SPRITE =
    ResourceLocation.withDefaultNamespace("container/slot");

  private static final int MODE_ROW_Y = 20;
  private static final int MODE_BTN_W = 50;
  private static final int MODE_BTN_H = 16;
  private static final int MODE_BTN_GAP = 5;
  private static final int MODE_START_X = 8;

  private static final int BAR_X = 12;
  private static final int BAR_Y = 52;
  private static final int BAR_W = 152;
  private static final int BAR_H = 26;

  private static final int PAGE_BTN_SIZE = 11;
  private static final int PAGE_CONTROL_Y = 4;
  private static final int PAGE_RIGHT_MARGIN = 7;
  private static final int PAGE_BTN_GAP = 2;
  private static final int PAGE_TEXT_GAP = 4;

  private static final int TITLE_COLOR = 0xFF404040;
  private static final int ENERGY_BAR_FILL = 0xFF42D40A;
  private static final int ENERGY_BAR_HIGHLIGHT = 0xFF9BFF70;

  public TransferTerminalScreen(
    TransferTerminalMenu menu,
    Inventory playerInventory,
    Component title
  ) {
    super(menu, playerInventory, title);
    this.imageWidth = TransferTerminalMenu.IMAGE_WIDTH;
    this.imageHeight = menu.getImageHeight();
    this.titleLabelX = 8;
    this.titleLabelY = 6;
    if (menu.getTransferType() == TransferType.ITEM) {
      this.inventoryLabelX = TransferTerminalMenu.PLAYER_INVENTORY_X;
      this.inventoryLabelY = menu.getPlayerInventoryY() - 11;
    } else {
      this.inventoryLabelY = -1000;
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
    this.renderTooltip(graphics, mouseX, mouseY);

    TransferType type = this.menu.getTransferType();
    if (
      type != TransferType.ITEM &&
      isInside(
        mouseX,
        mouseY,
        this.leftPos + BAR_X,
        this.topPos + BAR_Y,
        BAR_W,
        BAR_H
      )
    ) {
      if (type == TransferType.ENERGY) {
        Component line1 = Component.translatable(
          "gui.coraconic.transfer_terminal.energy_tooltip",
          EnergyFormat.detail(this.menu.getEnergy()),
          EnergyFormat.detail(this.menu.getCapacity())
        );
        Component line2 = Component.translatable(
          "gui.coraconic.transfer_terminal.rate_energy",
          EnergyFormat.abbreviate(this.menu.getTransferRate())
        );
        graphics.renderComponentTooltip(
          this.font,
          List.of(line1, line2),
          mouseX,
          mouseY
        );
      } else {
        FluidStack fluid = this.menu.getFluid();
        Component fluidName = fluid.isEmpty()
          ? Component.translatable("gui.coraconic.fluid_storage_unit.empty")
          : fluid.getHoverName();
        Component amountLine = Component.translatable(
          "gui.coraconic.fluid_storage_unit.amount",
          formatFull(this.menu.getFluidAmount()),
          formatFull((int) this.menu.getCapacity())
        );
        Component rateLine = Component.translatable(
          "gui.coraconic.transfer_terminal.rate_fluid",
          formatFull((int) this.menu.getTransferRate())
        );
        graphics.renderComponentTooltip(
          this.font,
          List.of(fluidName, amountLine, rateLine),
          mouseX,
          mouseY
        );
      }
      return;
    }

    if (this.menu.isPaged()) {
      int nextX = nextButtonX();
      int prevX = prevButtonX(nextX);
      int y = this.topPos + PAGE_CONTROL_Y;
      if (isInside(mouseX, mouseY, prevX, y, PAGE_BTN_SIZE, PAGE_BTN_SIZE)) {
        graphics.renderTooltip(
          this.font,
          Component.translatable("gui.coraconic.item_storage_unit.prev_page"),
          mouseX,
          mouseY
        );
      } else if (
        isInside(mouseX, mouseY, nextX, y, PAGE_BTN_SIZE, PAGE_BTN_SIZE)
      ) {
        graphics.renderTooltip(
          this.font,
          Component.translatable("gui.coraconic.item_storage_unit.next_page"),
          mouseX,
          mouseY
        );
      }
    }
  }

  @Override
  protected void renderBg(
    GuiGraphics graphics,
    float partialTick,
    int mouseX,
    int mouseY
  ) {
    int x0 = this.leftPos;
    int y0 = this.topPos;
    drawVanillaPanel(graphics, x0, y0, this.imageWidth, this.imageHeight);

    TransferTerminalMode activeMode = this.menu.getMode();
    for (int i = 0; i < 3; i++) {
      TransferTerminalMode option = TransferTerminalMode.values()[i];
      int bx = x0 + MODE_START_X + i * (MODE_BTN_W + MODE_BTN_GAP);
      int by = y0 + MODE_ROW_Y;
      boolean active = activeMode == option;
      boolean hovered = isInside(mouseX, mouseY, bx, by, MODE_BTN_W, MODE_BTN_H);
      drawButtonBg(graphics, bx, by, MODE_BTN_W, MODE_BTN_H, !active, hovered);

      if (active) {
        int accent = modeAccentColor(option);
        graphics.fill(bx + 1, by + MODE_BTN_H - 3, bx + MODE_BTN_W - 1, by + MODE_BTN_H - 1, accent);
      }

      Component label = Component.translatable(option.translationKey());
      int textColor = active ? 0xFFFFEE88 : (hovered ? 0xFFFFFFA0 : 0xFFFFFFFF);
      graphics.drawCenteredString(
        this.font,
        label,
        bx + MODE_BTN_W / 2,
        by + 4,
        textColor
      );
    }

    TransferType type = this.menu.getTransferType();
    if (type == TransferType.ITEM) {
      drawItemSlotsBg(graphics, x0, y0);
      if (this.menu.isPaged()) {
        int nextX = nextButtonX();
        int prevX = prevButtonX(nextX);
        int py = y0 + PAGE_CONTROL_Y;
        int currentPage = this.menu.getCurrentPage();
        int pageCount = this.menu.getPageCount();
        drawPageButton(
          graphics,
          prevX,
          py,
          true,
          currentPage > 0,
          isInside(mouseX, mouseY, prevX, py, PAGE_BTN_SIZE, PAGE_BTN_SIZE)
        );
        drawPageButton(
          graphics,
          nextX,
          py,
          false,
          currentPage < pageCount - 1,
          isInside(mouseX, mouseY, nextX, py, PAGE_BTN_SIZE, PAGE_BTN_SIZE)
        );
      }
    } else if (type == TransferType.ENERGY) {
      drawEnergyBar(graphics, x0, y0);
    } else {
      drawFluidBar(graphics, x0, y0);
    }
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

    if (this.menu.getTransferType() == TransferType.ITEM) {
      graphics.drawString(
        this.font,
        this.playerInventoryTitle,
        this.inventoryLabelX,
        this.inventoryLabelY,
        TITLE_COLOR,
        false
      );
      if (this.menu.isPaged()) {
        Component pageLabel = pageIndicatorComponent();
        int nextRelX = this.imageWidth - PAGE_RIGHT_MARGIN - PAGE_BTN_SIZE;
        int prevRelX = nextRelX - PAGE_BTN_GAP - PAGE_BTN_SIZE;
        int labelX = prevRelX - PAGE_TEXT_GAP - this.font.width(pageLabel);
        graphics.drawString(
          this.font,
          pageLabel,
          labelX,
          this.titleLabelY,
          0x404040,
          false
        );
      }
    }

    Component subInfo = Component.translatable(
      "gui.coraconic.transfer_terminal.attached_side",
      Component.translatable(
        "direction.coraconic." + this.menu.getAttachedSide().getName()
      )
    );
    graphics.drawString(this.font, subInfo, 8, 39, 0xFF555555, false);

    TransferType type = this.menu.getTransferType();
    if (type == TransferType.ENERGY) {
      String energy = Screen.hasShiftDown()
        ? EnergyFormat.detail(this.menu.getEnergy()) +
          " / " +
          EnergyFormat.detail(this.menu.getCapacity()) +
          " FE"
        : EnergyFormat.abbreviate(this.menu.getEnergy()) +
          " / " +
          EnergyFormat.abbreviate(this.menu.getCapacity()) +
          " FE";
      graphics.drawCenteredString(this.font, energy, this.imageWidth / 2, 84, 0xFF333333);

      Component rate = Component.translatable(
        "gui.coraconic.transfer_terminal.rate_energy",
        EnergyFormat.abbreviate(this.menu.getTransferRate())
      );
      graphics.drawCenteredString(this.font, rate, this.imageWidth / 2, 100, 0xFF555555);
    } else if (type == TransferType.FLUID) {
      String fluidText = Screen.hasShiftDown()
        ? formatFull(this.menu.getFluidAmount()) +
          " / " +
          formatFull((int) this.menu.getCapacity()) +
          " mB"
        : abbreviateMb(this.menu.getFluidAmount()) +
          " / " +
          abbreviateMb((int) this.menu.getCapacity());
      graphics.drawCenteredString(this.font, fluidText, this.imageWidth / 2, 84, 0xFF333333);

      Component rate = Component.translatable(
        "gui.coraconic.transfer_terminal.rate_fluid",
        formatFull((int) this.menu.getTransferRate())
      );
      graphics.drawCenteredString(this.font, rate, this.imageWidth / 2, 100, 0xFF555555);
    }
  }

  @Override
  public boolean mouseClicked(double mouseX, double mouseY, int button) {
    if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
      for (int i = 0; i < 3; i++) {
        int bx =
          this.leftPos + MODE_START_X + i * (MODE_BTN_W + MODE_BTN_GAP);
        int by = this.topPos + MODE_ROW_Y;
        if (isInside(mouseX, mouseY, bx, by, MODE_BTN_W, MODE_BTN_H)) {
          TransferTerminalMode target = TransferTerminalMode.values()[i];
          if (target != this.menu.getMode()) {
            sendButtonClick(i);
          }
          return true;
        }
      }

      if (this.menu.isPaged()) {
        int nextX = nextButtonX();
        int prevX = prevButtonX(nextX);
        int py = this.topPos + PAGE_CONTROL_Y;
        if (
          this.menu.getCurrentPage() > 0 &&
          isInside(mouseX, mouseY, prevX, py, PAGE_BTN_SIZE, PAGE_BTN_SIZE)
        ) {
          sendButtonClick(TransferTerminalMenu.BUTTON_PREV_PAGE);
          return true;
        }
        if (
          this.menu.getCurrentPage() < this.menu.getPageCount() - 1 &&
          isInside(mouseX, mouseY, nextX, py, PAGE_BTN_SIZE, PAGE_BTN_SIZE)
        ) {
          sendButtonClick(TransferTerminalMenu.BUTTON_NEXT_PAGE);
          return true;
        }
      }
    }
    return super.mouseClicked(mouseX, mouseY, button);
  }

  private void sendButtonClick(int buttonId) {
    Minecraft mc = Minecraft.getInstance();
    if (mc.gameMode != null) {
      mc.getSoundManager().play(
        SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F)
      );
      mc.gameMode.handleInventoryButtonClick(this.menu.containerId, buttonId);
    }
  }

  private void drawItemSlotsBg(GuiGraphics graphics, int x0, int y0) {
    int pageSlots = this.menu.getPageSlots();
    for (int i = 0; i < pageSlots; i++) {
      int row = i / TransferTerminalMenu.ITEM_COLUMNS;
      int col = i % TransferTerminalMenu.ITEM_COLUMNS;
      int sx = x0 + TransferTerminalMenu.CONTAINER_X + col * TransferTerminalMenu.SLOT_SIZE - 1;
      int sy = y0 + TransferTerminalMenu.CONTAINER_Y + row * TransferTerminalMenu.SLOT_SIZE - 1;
      if (this.menu.isSlotIndexActive(i)) {
        graphics.blitSprite(SLOT_SPRITE, sx, sy, 18, 18);
      } else {
        graphics.fill(sx, sy, sx + 18, sy + 18, 0xFF9C9C9C);
        graphics.fill(sx + 1, sy + 1, sx + 17, sy + 17, 0xFFB0B0B0);
      }
    }

    int py = y0 + this.menu.getPlayerInventoryY();
    for (int row = 0; row < 3; row++) {
      for (int col = 0; col < 9; col++) {
        graphics.blitSprite(
          SLOT_SPRITE,
          x0 + TransferTerminalMenu.PLAYER_INVENTORY_X + col * 18 - 1,
          py + row * 18 - 1,
          18,
          18
        );
      }
    }
    for (int col = 0; col < 9; col++) {
      graphics.blitSprite(
        SLOT_SPRITE,
        x0 + TransferTerminalMenu.PLAYER_INVENTORY_X + col * 18 - 1,
        py + TransferTerminalMenu.HOTBAR_OFFSET - 1,
        18,
        18
      );
    }
  }

  private void drawEnergyBar(GuiGraphics graphics, int x0, int y0) {
    int bx = x0 + BAR_X;
    int by = y0 + BAR_Y;
    graphics.fill(bx, by, bx + BAR_W, by + BAR_H, 0xFF373737);
    graphics.fill(bx + 1, by + 1, bx + BAR_W - 1, by + BAR_H - 1, 0xFF1F1F1F);

    long cap = this.menu.getCapacity();
    double ratio = cap <= 0L
      ? 0.0D
      : Mth.clamp((double) this.menu.getEnergy() / (double) cap, 0.0D, 1.0D);
    int innerW = BAR_W - 2;
    int filled = (int) Math.round(innerW * ratio);
    if (filled > 0) {
      graphics.fill(bx + 1, by + 1, bx + 1 + filled, by + BAR_H - 1, ENERGY_BAR_FILL);
      graphics.fill(bx + 1, by + 1, bx + 1 + filled, by + 4, ENERGY_BAR_HIGHLIGHT);
    }
  }

  private void drawFluidBar(GuiGraphics graphics, int x0, int y0) {
    int bx = x0 + BAR_X;
    int by = y0 + BAR_Y;
    graphics.fill(bx, by, bx + BAR_W, by + BAR_H, 0xFF373737);
    graphics.fill(bx + 1, by + 1, bx + BAR_W - 1, by + BAR_H - 1, 0xFF1F1F1F);

    FluidStack fluid = this.menu.getFluid();
    int amount = this.menu.getFluidAmount();
    int cap = (int) Math.min(this.menu.getCapacity(), Integer.MAX_VALUE);
    if (fluid.isEmpty() || amount <= 0 || cap <= 0) {
      return;
    }

    double ratio = Mth.clamp((double) amount / (double) cap, 0.0D, 1.0D);
    int innerW = BAR_W - 2;
    int filled = Math.max(1, (int) Math.round(innerW * ratio));

    IClientFluidTypeExtensions ext = IClientFluidTypeExtensions.of(
      fluid.getFluid()
    );
    ResourceLocation still = ext.getStillTexture(fluid);
    if (still == null) {
      return;
    }
    TextureAtlasSprite sprite = Minecraft.getInstance()
      .getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
      .apply(still);

    int fx0 = bx + 1;
    int fx1 = fx0 + filled;
    int fy0 = by + 1;
    int fy1 = by + BAR_H - 1;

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
    graphics.enableScissor(fx0, fy0, fx1, fy1);
    RenderSystem.setShaderColor(r, g, b, a);
    for (int tx = fx0; tx < fx1; tx += 16) {
      for (int ty = fy0; ty < fy1; ty += 16) {
        graphics.blit(tx, ty, 0, 16, 16, sprite);
      }
    }
    RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
    graphics.disableScissor();
    RenderSystem.disableBlend();
  }

  private void drawVanillaPanel(
    GuiGraphics graphics,
    int x,
    int y,
    int width,
    int height
  ) {
    graphics.fill(x, y, x + width, y + height, 0xFF000000);
    graphics.fill(x + 1, y + 1, x + width - 1, y + height - 1, 0xFFC6C6C6);
    graphics.fill(x + 1, y + 1, x + width - 2, y + 2, 0xFFFFFFFF);
    graphics.fill(x + 1, y + 1, x + 2, y + height - 2, 0xFFFFFFFF);
    graphics.fill(x + 2, y + height - 2, x + width - 1, y + height - 1, 0xFF555555);
    graphics.fill(x + width - 2, y + 2, x + width - 1, y + height - 1, 0xFF555555);
  }

  private void drawButtonBg(
    GuiGraphics graphics,
    int x,
    int y,
    int w,
    int h,
    boolean enabled,
    boolean hovered
  ) {
    ResourceLocation sprite = !enabled
      ? BUTTON_DISABLED_SPRITE
      : (hovered ? BUTTON_HIGHLIGHTED_SPRITE : BUTTON_SPRITE);
    graphics.blitSprite(sprite, x, y, w, h);
  }

  private void drawPageButton(
    GuiGraphics graphics,
    int x,
    int y,
    boolean prev,
    boolean enabled,
    boolean hovered
  ) {
    drawButtonBg(graphics, x, y, PAGE_BTN_SIZE, PAGE_BTN_SIZE, enabled, hovered);
    String glyph = prev ? "<" : ">";
    int textColor = enabled ? (hovered ? 0xFFFFFFA0 : 0xFFFFFFFF) : 0xFFA0A0A0;
    graphics.drawCenteredString(this.font, glyph, x + PAGE_BTN_SIZE / 2 + 1, y + 2, textColor);
  }

  private int nextButtonX() {
    return this.leftPos + this.imageWidth - PAGE_RIGHT_MARGIN - PAGE_BTN_SIZE;
  }

  private int prevButtonX(int nextX) {
    return nextX - PAGE_BTN_GAP - PAGE_BTN_SIZE;
  }

  private Component pageIndicatorComponent() {
    return Component.translatable(
      "gui.coraconic.item_storage_unit.page",
      this.menu.getCurrentPage() + 1,
      this.menu.getPageCount()
    );
  }

  private static int modeAccentColor(TransferTerminalMode mode) {
    return switch (mode) {
      case INPUT -> 0xFF33B5E5;
      case OUTPUT -> 0xFFFF9800;
      case BLOCKED -> 0xFFCC4444;
    };
  }

  private static boolean isInside(
    double mx,
    double my,
    int x,
    int y,
    int w,
    int h
  ) {
    return mx >= x && mx < x + w && my >= y && my < y + h;
  }

  private static String formatFull(int value) {
    return NumberFormat.getIntegerInstance(Locale.US).format(value);
  }

  private static String abbreviateMb(int value) {
    if (value >= 1_000_000) {
      return String.format(Locale.ROOT, "%.2f M mB", value / 1_000_000.0D);
    }
    if (value >= 1_000) {
      return String.format(Locale.ROOT, "%.2f k mB", value / 1_000.0D);
    }
    return value + " mB";
  }
}
