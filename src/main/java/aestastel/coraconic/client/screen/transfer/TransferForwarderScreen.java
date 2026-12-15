/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.client.screen.transfer;

import aestastel.coraconic.common.menu.TransferForwarderMenu;
import aestastel.coraconic.common.network.TransferForwarderActionPayload;
import aestastel.coraconic.common.network.TransferForwarderActionPayload.Action;
import aestastel.coraconic.common.transfer.TransferChannelKey;
import aestastel.coraconic.common.transfer.TransferChannelScope;
import java.util.List;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/**
 * 远程转发子频道配置界面（原版灰白风格）。
 *
 * <p>顶部展示当前绑定频道、作用域与已加载节点数，中部提供频道名称输入框、
 * 公共/私有切换与创建/绑定/解绑按钮，下方提供可滚动频道列表与删除操作。
 *
 * <p>Vanilla-styled screen for configuring a Remote Transfer Forwarder channel:
 * current binding badge, channel name input, PUBLIC/PRIVATE scope toggle,
 * bind/unbind buttons, and scrollable visible channel list with delete icons.
 */
public class TransferForwarderScreen
  extends AbstractContainerScreen<TransferForwarderMenu>
{

  private static final ResourceLocation BUTTON_SPRITE =
    ResourceLocation.withDefaultNamespace("widget/button");
  private static final ResourceLocation BUTTON_HIGHLIGHTED_SPRITE =
    ResourceLocation.withDefaultNamespace("widget/button_highlighted");
  private static final ResourceLocation BUTTON_DISABLED_SPRITE =
    ResourceLocation.withDefaultNamespace("widget/button_disabled");

  private static final int INPUT_X = 8;
  private static final int INPUT_Y = 45;
  private static final int INPUT_W = 104;
  private static final int INPUT_H = 16;

  private static final int SCOPE_BTN_X = 116;
  private static final int SCOPE_BTN_Y = 45;
  private static final int SCOPE_BTN_W = 52;
  private static final int SCOPE_BTN_H = 16;

  private static final int BIND_BTN_X = 8;
  private static final int BIND_BTN_Y = 65;
  private static final int BIND_BTN_W = 78;
  private static final int BIND_BTN_H = 16;

  private static final int UNBIND_BTN_X = 90;
  private static final int UNBIND_BTN_Y = 65;
  private static final int UNBIND_BTN_W = 78;
  private static final int UNBIND_BTN_H = 16;

  private static final int STATUS_X = 8;
  private static final int STATUS_Y = 18;
  private static final int STATUS_W = 160;
  private static final int STATUS_H = 22;

  private static final int LIST_BOX_X = 8;
  private static final int LIST_BOX_Y = 97;
  private static final int LIST_BOX_W = 160;
  private static final int LIST_BOX_H = 74;
  private static final int ROW_HEIGHT = 18;
  private static final int VISIBLE_ROWS = 4;
  private static final int DELETE_BTN_SIZE = 14;

  private static final int TITLE_COLOR = 0xFF404040;
  private static final int BUTTON_TEXT_COLOR = 0xFFFFFFFF;
  private static final int BUTTON_HOVER_TEXT_COLOR = 0xFFFFFFA0;
  private static final int BUTTON_DISABLED_TEXT_COLOR = 0xFFA0A0A0;

  private EditBox channelInput;
  private TransferChannelScope selectedScope = TransferChannelScope.PUBLIC;
  private int scrollOffset;

  public TransferForwarderScreen(
    TransferForwarderMenu menu,
    Inventory playerInventory,
    Component title
  ) {
    super(menu, playerInventory, title);
    this.imageWidth = 176;
    this.imageHeight = 180;
    this.titleLabelX = 8;
    this.titleLabelY = 6;
  }

  @Override
  protected void init() {
    super.init();
    String previousText =
      this.channelInput != null ? this.channelInput.getValue() : "";
    this.channelInput = new EditBox(
      this.font,
      this.leftPos + INPUT_X,
      this.topPos + INPUT_Y,
      INPUT_W,
      INPUT_H,
      Component.translatable("gui.coraconic.transfer_forwarder.name_hint")
    );
    this.channelInput.setMaxLength(TransferChannelKey.MAX_NAME_LENGTH);
    this.channelInput.setHint(
      Component.translatable("gui.coraconic.transfer_forwarder.name_hint")
        .withStyle(ChatFormatting.GRAY)
    );
    this.channelInput.setValue(previousText);
    addRenderableWidget(this.channelInput);
    setInitialFocus(this.channelInput);

    TransferChannelKey bound = this.menu.getBoundChannel();
    if (bound != null) {
      this.selectedScope = bound.scope();
    }
    this.menu.setSyncListener(this::clampScrollOffset);
    clampScrollOffset();
  }

  private void clampScrollOffset() {
    int maxOffset = Math.max(
      0,
      this.menu.getVisibleChannels().size() - VISIBLE_ROWS
    );
    this.scrollOffset = Mth.clamp(this.scrollOffset, 0, maxOffset);
  }

  @Override
  public void render(
    GuiGraphics graphics,
    int mouseX,
    int mouseY,
    float partialTick
  ) {
    super.render(graphics, mouseX, mouseY, partialTick);
    renderHoverTooltips(graphics, mouseX, mouseY);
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
  }

  @Override
  protected void renderBg(
    GuiGraphics graphics,
    float partialTick,
    int mouseX,
    int mouseY
  ) {
    drawVanillaWindow(
      graphics,
      this.leftPos,
      this.topPos,
      this.imageWidth,
      this.imageHeight
    );

    // 1. 当前绑定状态框
    int statusX = this.leftPos + STATUS_X;
    int statusY = this.topPos + STATUS_Y;
    drawSunkenWell(graphics, statusX, statusY, STATUS_W, STATUS_H, 0xFF2B2B2B);
    graphics.fill(
      statusX + 2,
      statusY + 2,
      statusX + 5,
      statusY + STATUS_H - 2,
      this.menu.getTransferType().accentColor()
    );

    TransferChannelKey bound = this.menu.getBoundChannel();
    Component line1;
    Component line2;
    if (this.menu.isBoundToOtherPrivate()) {
      line1 = Component.translatable(
        "gui.coraconic.transfer_forwarder.other_private"
      ).withStyle(ChatFormatting.GOLD);
      line2 = Component.translatable(
        "gui.coraconic.transfer_forwarder.override_hint"
      ).withStyle(ChatFormatting.GRAY);
    } else if (bound != null) {
      line1 = Component.literal(
        truncateText(bound.name(), STATUS_W - 58) + " "
      ).append(
        Component.translatable(bound.scope().translationKey()).withStyle(
          bound.scope() == TransferChannelScope.PUBLIC
            ? ChatFormatting.GREEN
            : ChatFormatting.GOLD
        )
      );
      line2 = Component.translatable(
        "gui.coraconic.transfer_forwarder.loaded_peers",
        this.menu.getLoadedPeerCount()
      ).withStyle(ChatFormatting.GRAY);
    } else {
      line1 = Component.translatable(
        "gui.coraconic.transfer_forwarder.unbound"
      ).withStyle(ChatFormatting.GRAY);
      line2 = Component.translatable(
        "gui.coraconic.transfer_forwarder.channel_type",
        Component.translatable(this.menu.getTransferType().translationKey())
      ).withStyle(ChatFormatting.DARK_GRAY);
    }
    graphics.drawString(
      this.font,
      line1,
      statusX + 8,
      statusY + 3,
      0xFFFFFFFF,
      false
    );
    graphics.drawString(
      this.font,
      line2,
      statusX + 8,
      statusY + 12,
      0xFFFFFFFF,
      false
    );

    // 2. 作用域切换、绑定/创建、解绑按钮
    renderSpriteButton(
      graphics,
      this.leftPos + SCOPE_BTN_X,
      this.topPos + SCOPE_BTN_Y,
      SCOPE_BTN_W,
      SCOPE_BTN_H,
      Component.translatable(this.selectedScope.translationKey()),
      true,
      isInside(
        mouseX,
        mouseY,
        this.leftPos + SCOPE_BTN_X,
        this.topPos + SCOPE_BTN_Y,
        SCOPE_BTN_W,
        SCOPE_BTN_H
      )
    );

    boolean canCreate = !TransferChannelKey.normalizeName(
      this.channelInput != null ? this.channelInput.getValue() : ""
    ).isEmpty();
    renderSpriteButton(
      graphics,
      this.leftPos + BIND_BTN_X,
      this.topPos + BIND_BTN_Y,
      BIND_BTN_W,
      BIND_BTN_H,
      Component.translatable("gui.coraconic.transfer_forwarder.create_bind"),
      canCreate,
      isInside(
        mouseX,
        mouseY,
        this.leftPos + BIND_BTN_X,
        this.topPos + BIND_BTN_Y,
        BIND_BTN_W,
        BIND_BTN_H
      )
    );

    boolean canUnbind = this.menu.hasAnyBinding();
    renderSpriteButton(
      graphics,
      this.leftPos + UNBIND_BTN_X,
      this.topPos + UNBIND_BTN_Y,
      UNBIND_BTN_W,
      UNBIND_BTN_H,
      Component.translatable("gui.coraconic.transfer_forwarder.unbind"),
      canUnbind,
      isInside(
        mouseX,
        mouseY,
        this.leftPos + UNBIND_BTN_X,
        this.topPos + UNBIND_BTN_Y,
        UNBIND_BTN_W,
        UNBIND_BTN_H
      )
    );

    // 3. 列表标题与可滚动频道列表
    List<TransferChannelKey> channels = this.menu.getVisibleChannels();
    graphics.drawString(
      this.font,
      Component.translatable(
        "gui.coraconic.transfer_forwarder.channel_list",
        channels.size()
      ),
      this.leftPos + LIST_BOX_X,
      this.topPos + 86,
      TITLE_COLOR,
      false
    );

    int listX = this.leftPos + LIST_BOX_X;
    int listY = this.topPos + LIST_BOX_Y;
    drawSunkenWell(graphics, listX, listY, LIST_BOX_W, LIST_BOX_H, 0xFF242424);

    if (channels.isEmpty()) {
      Component emptyText = Component.translatable(
        "gui.coraconic.transfer_forwarder.empty"
      ).withStyle(ChatFormatting.DARK_GRAY);
      int textWidth = this.font.width(emptyText);
      graphics.drawString(
        this.font,
        emptyText,
        listX + (LIST_BOX_W - textWidth) / 2,
        listY + (LIST_BOX_H - this.font.lineHeight) / 2,
        0xFFFFFFFF,
        false
      );
      return;
    }

    boolean needsScrollbar = channels.size() > VISIBLE_ROWS;
    int rowW = needsScrollbar ? LIST_BOX_W - 8 : LIST_BOX_W - 2;
    int rowX = listX + 1;

    for (int i = 0; i < VISIBLE_ROWS; i++) {
      int index = this.scrollOffset + i;
      if (index >= channels.size()) {
        break;
      }
      TransferChannelKey channel = channels.get(index);
      int rowY = listY + 1 + i * ROW_HEIGHT;
      boolean active = channel.equals(bound);
      boolean rowHovered = isInside(
        mouseX,
        mouseY,
        rowX,
        rowY,
        rowW,
        ROW_HEIGHT
      );

      if (active) {
        graphics.fill(rowX, rowY, rowX + rowW, rowY + ROW_HEIGHT, 0xFF3E5E8A);
      } else if (rowHovered) {
        graphics.fill(rowX, rowY, rowX + rowW, rowY + ROW_HEIGHT, 0x35FFFFFF);
      } else if (i % 2 == 1) {
        graphics.fill(rowX, rowY, rowX + rowW, rowY + ROW_HEIGHT, 0x16000000);
      }

      // 作用域标识
      Component scopeBadge = Component.translatable(
        channel.scope() == TransferChannelScope.PUBLIC
          ? "gui.coraconic.transfer_forwarder.badge_public"
          : "gui.coraconic.transfer_forwarder.badge_private"
      ).withStyle(
        channel.scope() == TransferChannelScope.PUBLIC
          ? ChatFormatting.GREEN
          : ChatFormatting.GOLD
      );
      graphics.drawString(
        this.font,
        scopeBadge,
        rowX + 3,
        rowY + 5,
        0xFFFFFFFF,
        false
      );

      int nameX = rowX + 25;
      int maxNameWidth = rowW - 44;
      String displayName = truncateText(channel.name(), maxNameWidth);
      graphics.drawString(
        this.font,
        displayName,
        nameX,
        rowY + 5,
        active ? 0xFFFFFFA0 : 0xFFEAEAEA,
        false
      );

      // 删除按钮
      int delX = rowX + rowW - DELETE_BTN_SIZE - 2;
      int delY = rowY + 2;
      boolean delHovered = isInside(
        mouseX,
        mouseY,
        delX,
        delY,
        DELETE_BTN_SIZE,
        DELETE_BTN_SIZE
      );
      graphics.fill(
        delX,
        delY,
        delX + DELETE_BTN_SIZE,
        delY + DELETE_BTN_SIZE,
        delHovered ? 0xFFB83333 : 0xFF5A2525
      );
      graphics.drawString(
        this.font,
        "×",
        delX + (DELETE_BTN_SIZE - this.font.width("×")) / 2 + 1,
        delY + 3,
        0xFFFFFFFF,
        false
      );
    }

    if (needsScrollbar) {
      int barX = listX + LIST_BOX_W - 6;
      int barY = listY + 2;
      int barH = LIST_BOX_H - 4;
      graphics.fill(barX, barY, barX + 4, barY + barH, 0xFF151515);
      int thumbH = Math.max(
        10,
        (barH * VISIBLE_ROWS) / channels.size()
      );
      int maxOffset = channels.size() - VISIBLE_ROWS;
      int thumbY =
        barY +
        (maxOffset > 0 ? ((barH - thumbH) * this.scrollOffset) / maxOffset : 0);
      graphics.fill(barX, thumbY, barX + 4, thumbY + thumbH, 0xFF9C9C9C);
    }
  }

  private void renderHoverTooltips(GuiGraphics graphics, int mouseX, int mouseY) {
    if (
      isInside(
        mouseX,
        mouseY,
        this.leftPos + SCOPE_BTN_X,
        this.topPos + SCOPE_BTN_Y,
        SCOPE_BTN_W,
        SCOPE_BTN_H
      )
    ) {
      graphics.renderTooltip(
        this.font,
        Component.translatable(
          this.selectedScope == TransferChannelScope.PUBLIC
            ? "tooltip.coraconic.transfer_forwarder.scope_public"
            : "tooltip.coraconic.transfer_forwarder.scope_private"
        ),
        mouseX,
        mouseY
      );
      return;
    }

    List<TransferChannelKey> channels = this.menu.getVisibleChannels();
    if (channels.isEmpty()) {
      return;
    }
    int listX = this.leftPos + LIST_BOX_X;
    int listY = this.topPos + LIST_BOX_Y;
    boolean needsScrollbar = channels.size() > VISIBLE_ROWS;
    int rowW = needsScrollbar ? LIST_BOX_W - 8 : LIST_BOX_W - 2;
    int rowX = listX + 1;

    for (int i = 0; i < VISIBLE_ROWS; i++) {
      int index = this.scrollOffset + i;
      if (index >= channels.size()) {
        break;
      }
      int rowY = listY + 1 + i * ROW_HEIGHT;
      if (!isInside(mouseX, mouseY, rowX, rowY, rowW, ROW_HEIGHT)) {
        continue;
      }
      int delX = rowX + rowW - DELETE_BTN_SIZE - 2;
      int delY = rowY + 2;
      if (isInside(mouseX, mouseY, delX, delY, DELETE_BTN_SIZE, DELETE_BTN_SIZE)) {
        graphics.renderTooltip(
          this.font,
          Component.translatable("tooltip.coraconic.transfer_forwarder.delete"),
          mouseX,
          mouseY
        );
      } else {
        TransferChannelKey channel = channels.get(index);
        graphics.renderTooltip(
          this.font,
          List.of(
            Component.literal(channel.name()).withStyle(ChatFormatting.WHITE),
            Component.translatable(channel.scope().translationKey()).withStyle(
              channel.scope() == TransferChannelScope.PUBLIC
                ? ChatFormatting.GREEN
                : ChatFormatting.GOLD
            )
          ),
          Optional.empty(),
          mouseX,
          mouseY
        );
      }
      return;
    }
  }

  @Override
  public boolean mouseClicked(double mouseX, double mouseY, int button) {
    if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
      if (
        isInside(
          mouseX,
          mouseY,
          this.leftPos + SCOPE_BTN_X,
          this.topPos + SCOPE_BTN_Y,
          SCOPE_BTN_W,
          SCOPE_BTN_H
        )
      ) {
        this.selectedScope = this.selectedScope.toggle();
        playClick();
        return true;
      }

      if (
        isInside(
          mouseX,
          mouseY,
          this.leftPos + BIND_BTN_X,
          this.topPos + BIND_BTN_Y,
          BIND_BTN_W,
          BIND_BTN_H
        )
      ) {
        submitCreateAndBind();
        return true;
      }

      if (
        isInside(
          mouseX,
          mouseY,
          this.leftPos + UNBIND_BTN_X,
          this.topPos + UNBIND_BTN_Y,
          UNBIND_BTN_W,
          UNBIND_BTN_H
        ) &&
        this.menu.hasAnyBinding()
      ) {
        sendAction(Action.UNBIND, TransferChannelScope.PUBLIC, "");
        playClick();
        return true;
      }

      List<TransferChannelKey> channels = this.menu.getVisibleChannels();
      int listX = this.leftPos + LIST_BOX_X;
      int listY = this.topPos + LIST_BOX_Y;
      boolean needsScrollbar = channels.size() > VISIBLE_ROWS;
      int rowW = needsScrollbar ? LIST_BOX_W - 8 : LIST_BOX_W - 2;
      int rowX = listX + 1;
      for (int i = 0; i < VISIBLE_ROWS; i++) {
        int index = this.scrollOffset + i;
        if (index >= channels.size()) {
          break;
        }
        int rowY = listY + 1 + i * ROW_HEIGHT;
        if (!isInside(mouseX, mouseY, rowX, rowY, rowW, ROW_HEIGHT)) {
          continue;
        }
        TransferChannelKey channel = channels.get(index);
        int delX = rowX + rowW - DELETE_BTN_SIZE - 2;
        int delY = rowY + 2;
        if (
          isInside(mouseX, mouseY, delX, delY, DELETE_BTN_SIZE, DELETE_BTN_SIZE)
        ) {
          sendAction(Action.DELETE_CHANNEL, channel.scope(), channel.name());
        } else {
          sendAction(Action.SELECT_CHANNEL, channel.scope(), channel.name());
        }
        playClick();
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
    if (
      isInside(
        mouseX,
        mouseY,
        this.leftPos + LIST_BOX_X,
        this.topPos + LIST_BOX_Y,
        LIST_BOX_W,
        LIST_BOX_H
      )
    ) {
      int maxOffset = Math.max(
        0,
        this.menu.getVisibleChannels().size() - VISIBLE_ROWS
      );
      if (maxOffset > 0) {
        int delta = scrollY > 0 ? -1 : 1;
        this.scrollOffset = Mth.clamp(this.scrollOffset + delta, 0, maxOffset);
        return true;
      }
    }
    return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
  }

  @Override
  public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
    if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
      return super.keyPressed(keyCode, scanCode, modifiers);
    }
    if (
      this.channelInput != null &&
      this.channelInput.isFocused() &&
      (keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER)
    ) {
      submitCreateAndBind();
      return true;
    }
    if (
      this.channelInput != null &&
      (this.channelInput.keyPressed(keyCode, scanCode, modifiers) ||
        this.channelInput.canConsumeInput())
    ) {
      return true;
    }
    return super.keyPressed(keyCode, scanCode, modifiers);
  }

  private void submitCreateAndBind() {
    if (this.channelInput == null) {
      return;
    }
    String normalized = TransferChannelKey.normalizeName(
      this.channelInput.getValue()
    );
    if (normalized.isEmpty()) {
      return;
    }
    sendAction(Action.CREATE_AND_BIND, this.selectedScope, normalized);
    playClick();
  }

  private void sendAction(
    Action action,
    TransferChannelScope scope,
    String channelName
  ) {
    PacketDistributor.sendToServer(
      new TransferForwarderActionPayload(
        this.menu.containerId,
        this.menu.getBlockPos(),
        action,
        scope,
        channelName
      )
    );
  }

  private String truncateText(String text, int maxWidth) {
    if (this.font.width(text) <= maxWidth) {
      return text;
    }
    return this.font.plainSubstrByWidth(text, Math.max(4, maxWidth - 6)) + "...";
  }

  private void renderSpriteButton(
    GuiGraphics graphics,
    int x,
    int y,
    int width,
    int height,
    Component label,
    boolean enabled,
    boolean hovered
  ) {
    ResourceLocation sprite = !enabled
      ? BUTTON_DISABLED_SPRITE
      : (hovered ? BUTTON_HIGHLIGHTED_SPRITE : BUTTON_SPRITE);
    graphics.blitSprite(sprite, x, y, width, height);
    int color = !enabled
      ? BUTTON_DISABLED_TEXT_COLOR
      : (hovered ? BUTTON_HOVER_TEXT_COLOR : BUTTON_TEXT_COLOR);
    int textWidth = this.font.width(label);
    graphics.drawString(
      this.font,
      label,
      x + (width - textWidth) / 2,
      y + (height - this.font.lineHeight) / 2 + 1,
      color,
      true
    );
  }

  private static void drawVanillaWindow(
    GuiGraphics graphics,
    int x,
    int y,
    int w,
    int h
  ) {
    graphics.fill(x + 1, y, x + w - 1, y + h, 0xFF000000);
    graphics.fill(x, y + 1, x + w, y + h - 1, 0xFF000000);
    graphics.fill(x + 1, y + 1, x + w - 1, y + h - 1, 0xFFC6C6C6);
    graphics.fill(x + 1, y + 1, x + w - 2, y + 3, 0xFFFFFFFF);
    graphics.fill(x + 1, y + 1, x + 3, y + h - 2, 0xFFFFFFFF);
    graphics.fill(x + 2, y + h - 3, x + w - 1, y + h - 1, 0xFF555555);
    graphics.fill(x + w - 3, y + 2, x + w - 1, y + h - 1, 0xFF555555);
    graphics.fill(x + w - 3, y + 1, x + w - 1, y + 3, 0xFFC6C6C6);
    graphics.fill(x + 1, y + h - 3, x + 3, y + h - 1, 0xFFC6C6C6);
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
    double mouseX,
    double mouseY,
    int x,
    int y,
    int width,
    int height
  ) {
    return (
      mouseX >= x &&
      mouseX < x + width &&
      mouseY >= y &&
      mouseY < y + height
    );
  }

  private static void playClick() {
    Minecraft.getInstance()
      .getSoundManager()
      .play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
  }
}
