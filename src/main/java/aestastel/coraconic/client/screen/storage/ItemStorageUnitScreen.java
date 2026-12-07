/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.client.screen.storage;

import aestastel.coraconic.CoraconicTech;
import aestastel.coraconic.common.block.ItemStorageUnitBlock;
import aestastel.coraconic.common.menu.ItemStorageUnitMenu;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;
import org.lwjgl.glfw.GLFW;

/**
 * 物品存储单元容器的客户端界面：高度固定，宽度随列数增长，卓越级在右上角提供翻页图标与页码提示。
 *
 * <p>四个等级共用本界面，按总槽位数选择不同的背景纹理：
 * <ul>
 *   <li>81 格（初始）使用 176×276 背景；</li>
 *   <li>162 格（强化）使用 338×276 背景；</li>
 *   <li>243 格（跃升）使用 500×276 背景；</li>
 *   <li>486 格（卓越）使用 500×276 卓越背景，分为 2 页（每页 243 格）。</li>
 * </ul>
 *
 * <p>Client screen shared by all tiers. Width grows with the slot grid; superior
 * tier uses two 243-slot pages controlled by top-right pagination icons and page
 * indicator.
 */
public class ItemStorageUnitScreen
  extends AbstractContainerScreen<ItemStorageUnitMenu>
{

  private static final int IMAGE_HEIGHT = 276;
  private static final int PAGE_BUTTON_SIZE = 11;
  private static final int PAGE_CONTROL_Y = 4;
  private static final int PAGE_RIGHT_MARGIN = 7;
  private static final int PAGE_BUTTON_GAP = 2;
  private static final int PAGE_TEXT_GAP = 4;

  private final ResourceLocation texture;

  public ItemStorageUnitScreen(
    ItemStorageUnitMenu menu,
    Inventory playerInventory,
    Component title
  ) {
    super(menu, playerInventory, title);
    this.imageWidth = menu.getImageWidth();
    this.imageHeight = IMAGE_HEIGHT;
    this.inventoryLabelX = menu.getPlayerInventoryX();
    // 父类构造时按默认高度计算了标题位置，这里按实际高度重新定位。
    // The super constructor used the default height, so re-position the label.
    this.inventoryLabelY = this.imageHeight - 94;
    this.texture = textureFor(menu.getTotalSlots());
  }

  /**
   * 按容器总槽位数选择背景纹理。
   *
   * <p>Selects the background texture for the given total slot capacity.
   */
  private static ResourceLocation textureFor(int totalSlots) {
    String tier = switch (totalSlots) {
      case ItemStorageUnitBlock.SLOTS_ENHANCED -> "enhanced";
      case ItemStorageUnitBlock.SLOTS_ASCENDANT -> "ascendant";
      case ItemStorageUnitBlock.SLOTS_SUPERIOR -> "superior";
      default -> "primitive";
    };
    return ResourceLocation.fromNamespaceAndPath(
      CoraconicTech.MODID,
      "textures/gui/item_storage_unit_" + tier + ".png"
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

    if (!this.menu.isPaged()) {
      return;
    }

    int nextX = nextButtonX();
    int prevX = prevButtonX(nextX);
    int y = this.topPos + PAGE_CONTROL_Y;
    Component pageLabel = pageIndicatorComponent();
    int labelWidth = this.font.width(pageLabel);
    int labelX = prevX - PAGE_TEXT_GAP - labelWidth;

    if (isInside(mouseX, mouseY, prevX, y, PAGE_BUTTON_SIZE, PAGE_BUTTON_SIZE)) {
      graphics.renderTooltip(
        this.font,
        Component.translatable("gui.coraconic.item_storage_unit.prev_page"),
        mouseX,
        mouseY
      );
    } else if (
      isInside(mouseX, mouseY, nextX, y, PAGE_BUTTON_SIZE, PAGE_BUTTON_SIZE)
    ) {
      graphics.renderTooltip(
        this.font,
        Component.translatable("gui.coraconic.item_storage_unit.next_page"),
        mouseX,
        mouseY
      );
    } else if (isInside(mouseX, mouseY, labelX, y, labelWidth, PAGE_BUTTON_SIZE)) {
      graphics.renderTooltip(this.font, pageLabel, mouseX, mouseY);
    }
  }

  @Override
  protected void renderBg(
    GuiGraphics graphics,
    float partialTick,
    int mouseX,
    int mouseY
  ) {
    graphics.blit(
      texture,
      this.leftPos,
      this.topPos,
      0f,
      0f,
      this.imageWidth,
      this.imageHeight,
      this.imageWidth,
      this.imageHeight
    );

    if (!this.menu.isPaged()) {
      return;
    }

    int nextX = nextButtonX();
    int prevX = prevButtonX(nextX);
    int y = this.topPos + PAGE_CONTROL_Y;
    int currentPage = this.menu.getCurrentPage();
    int pageCount = this.menu.getPageCount();

    drawPageButton(
      graphics,
      prevX,
      y,
      true,
      currentPage > 0,
      isInside(mouseX, mouseY, prevX, y, PAGE_BUTTON_SIZE, PAGE_BUTTON_SIZE)
    );
    drawPageButton(
      graphics,
      nextX,
      y,
      false,
      currentPage < pageCount - 1,
      isInside(mouseX, mouseY, nextX, y, PAGE_BUTTON_SIZE, PAGE_BUTTON_SIZE)
    );
  }

  @Override
  protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
    super.renderLabels(graphics, mouseX, mouseY);
    if (!this.menu.isPaged()) {
      return;
    }
    Component pageLabel = pageIndicatorComponent();
    int nextRelX = this.imageWidth - PAGE_RIGHT_MARGIN - PAGE_BUTTON_SIZE;
    int prevRelX = nextRelX - PAGE_BUTTON_GAP - PAGE_BUTTON_SIZE;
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

  @Override
  public boolean mouseClicked(double mouseX, double mouseY, int button) {
    if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT && this.menu.isPaged()) {
      int nextX = nextButtonX();
      int prevX = prevButtonX(nextX);
      int y = this.topPos + PAGE_CONTROL_Y;
      int currentPage = this.menu.getCurrentPage();
      int pageCount = this.menu.getPageCount();

      if (
        currentPage > 0 &&
        isInside(mouseX, mouseY, prevX, y, PAGE_BUTTON_SIZE, PAGE_BUTTON_SIZE)
      ) {
        sendPageButton(ItemStorageUnitMenu.BUTTON_PREV_PAGE);
        return true;
      }
      if (
        currentPage < pageCount - 1 &&
        isInside(mouseX, mouseY, nextX, y, PAGE_BUTTON_SIZE, PAGE_BUTTON_SIZE)
      ) {
        sendPageButton(ItemStorageUnitMenu.BUTTON_NEXT_PAGE);
        return true;
      }
    }
    return super.mouseClicked(mouseX, mouseY, button);
  }

  private void sendPageButton(int buttonId) {
    Minecraft mc = Minecraft.getInstance();
    mc
      .getSoundManager()
      .play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
    if (mc.gameMode != null) {
      mc.gameMode.handleInventoryButtonClick(this.menu.containerId, buttonId);
    }
  }

  private Component pageIndicatorComponent() {
    return Component.translatable(
      "gui.coraconic.item_storage_unit.page",
      this.menu.getCurrentPage() + 1,
      this.menu.getPageCount()
    );
  }

  private int nextButtonX() {
    return this.leftPos + this.imageWidth - PAGE_RIGHT_MARGIN - PAGE_BUTTON_SIZE;
  }

  private int prevButtonX(int nextButtonX) {
    return nextButtonX - PAGE_BUTTON_GAP - PAGE_BUTTON_SIZE;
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
      mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height
    );
  }

  private static void drawPageButton(
    GuiGraphics graphics,
    int x,
    int y,
    boolean prev,
    boolean enabled,
    boolean hovered
  ) {
    int bg = !enabled ? 0xFFA0A0A0 : (hovered ? 0xFFDADADA : 0xFFC6C6C6);
    int hi = enabled ? 0xFFFFFFFF : 0xFFB8B8B8;
    int lo = enabled ? 0xFF555555 : 0xFF707070;
    int icon = !enabled ? 0xFF6B6B6B : (hovered ? 0xFFE05C4F : 0xFF404040);

    // 外框描边 + 立体按钮底板
    graphics.fill(x, y, x + PAGE_BUTTON_SIZE, y + PAGE_BUTTON_SIZE, 0xFF373737);
    graphics.fill(
      x + 1,
      y + 1,
      x + PAGE_BUTTON_SIZE - 1,
      y + PAGE_BUTTON_SIZE - 1,
      bg
    );
    graphics.fill(x + 1, y + 1, x + PAGE_BUTTON_SIZE - 2, y + 2, hi);
    graphics.fill(x + 1, y + 1, x + 2, y + PAGE_BUTTON_SIZE - 2, hi);
    graphics.fill(
      x + 2,
      y + PAGE_BUTTON_SIZE - 2,
      x + PAGE_BUTTON_SIZE - 1,
      y + PAGE_BUTTON_SIZE - 1,
      lo
    );
    graphics.fill(
      x + PAGE_BUTTON_SIZE - 2,
      y + 2,
      x + PAGE_BUTTON_SIZE - 1,
      y + PAGE_BUTTON_SIZE - 1,
      lo
    );

    // 居中像素箭头图标（左箭头 ◀ / 右箭头 ▶）
    int cy = y + 5;
    if (prev) {
      graphics.fill(x + 4, cy, x + 5, cy + 1, icon);
      graphics.fill(x + 5, cy - 1, x + 6, cy + 2, icon);
      graphics.fill(x + 6, cy - 2, x + 7, cy + 3, icon);
    } else {
      graphics.fill(x + 4, cy - 2, x + 5, cy + 3, icon);
      graphics.fill(x + 5, cy - 1, x + 6, cy + 2, icon);
      graphics.fill(x + 6, cy, x + 7, cy + 1, icon);
    }
  }
}
