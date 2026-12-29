/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.client.screen.widget;

import aestastel.coraconic.CoraconicTech;
import aestastel.coraconic.common.energy.EnergyFaceMode;
import aestastel.coraconic.common.energy.EnergyRelativeFace;
import aestastel.coraconic.common.energy.FaceConfigCategory;
import aestastel.coraconic.common.menu.EnergyFaceMenu;
import java.util.List;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import org.lwjgl.glfw.GLFW;

/**
 * 原版风格的机器多类型面配置悬浮窗口（可自由拖动并记忆相对主界面的位置）。
 *
 * <p>拖动顶部标题栏可自由摆放；右键左侧 {@code I/O} 开关按钮可复位至默认位置。
 * 允许与 {@link MachineUpgradePanel} 同时展开。
 */
public final class EnergyFaceConfigPanel {

  private static final ResourceLocation PANEL_TEXTURE =
    ResourceLocation.fromNamespaceAndPath(
      CoraconicTech.MODID,
      "textures/gui/face_config_panel.png"
    );
  private static final int TEXTURE_SIZE = 128;

  private static final ResourceLocation BUTTON_SPRITE =
    ResourceLocation.withDefaultNamespace("widget/button");
  private static final ResourceLocation BUTTON_HIGHLIGHTED_SPRITE =
    ResourceLocation.withDefaultNamespace("widget/button_highlighted");

  private static final int TOGGLE_WIDTH = 18;
  private static final int TOGGLE_HEIGHT = 18;
  private static final int TOGGLE_OFFSET_X = 21;
  private static final int TOGGLE_OFFSET_Y = 4;

  private static final int PANEL_WIDTH = 94;
  private static final int PANEL_HEIGHT = 106;
  private static final int PANEL_GAP = 4;
  private static final int DEFAULT_OFFSET_X = -(PANEL_WIDTH + PANEL_GAP);
  private static final int DEFAULT_OFFSET_Y = 38;
  private static final int TITLE_DRAG_HEIGHT = 17;

  private static final int TAB_WIDTH = 28;
  private static final int TAB_HEIGHT = 18;
  private static final int TAB_GAP = 1;
  private static final int TAB_OVERLAP = 3;
  private static final int TAB_START_X = 4;
  private static final int TAB_TOP_EXTRA = TAB_HEIGHT - TAB_OVERLAP;
  private static final int TAB_V = 108;
  private static final int TAB_SELECTED_U = 0;
  private static final int TAB_UNSELECTED_U = 30;
  private static final int TAB_HOVERED_U = 60;

  private static final int ICON_U = 96;
  private static final int ICON_SIZE = 9;

  private static final int CLOSE_SIZE = 11;
  private static final int CLOSE_OFFSET_X = PANEL_WIDTH - 16;
  private static final int CLOSE_OFFSET_Y = 4;

  private static final int GRID_OFFSET_X = 9;
  private static final int GRID_OFFSET_Y = 21;
  private static final int CELL_SIZE = 24;
  private static final int CELL_GAP = 2;
  private static final int CELL_STEP = CELL_SIZE + CELL_GAP;

  private static final int VANILLA_TITLE_COLOR = 0xFF404040;
  private static final int BUTTON_TEXT_COLOR = 0xFFFFFFFF;
  private static final int BUTTON_HOVER_TEXT_COLOR = 0xFFFFFFA0;

  private record FaceCell(EnergyRelativeFace face, int col, int row) {}

  private static final FaceCell[] FACE_CELLS = {
    new FaceCell(EnergyRelativeFace.UP, 1, 0),
    new FaceCell(EnergyRelativeFace.LEFT, 0, 1),
    new FaceCell(EnergyRelativeFace.FRONT, 1, 1),
    new FaceCell(EnergyRelativeFace.RIGHT, 2, 1),
    new FaceCell(EnergyRelativeFace.DOWN, 1, 2),
    new FaceCell(EnergyRelativeFace.BACK, 2, 2),
  };

  private final EnergyFaceMenu menu;
  private final int containerId;
  private boolean open;
  private boolean dragging;
  private double dragGrabX;
  private double dragGrabY;
  private boolean suppressNextRelease;
  private int selectedTabIndex;
  private boolean hasCustomTogglePos;
  private int customToggleX;
  private int customToggleY;

  public void setToggleButtonScreenPos(int x, int y) {
    this.hasCustomTogglePos = true;
    this.customToggleX = x;
    this.customToggleY = y;
  }

  public EnergyFaceConfigPanel(EnergyFaceMenu menu, int containerId) {
    this.menu = menu;
    this.containerId = containerId;
  }

  public boolean isOpen() {
    return this.open;
  }

  public void close() {
    this.open = false;
    this.dragging = false;
  }

  public boolean isHoveringToggle(int leftPos, int topPos, double mouseX, double mouseY) {
    return isHoveringToggleButton(leftPos, topPos, mouseX, mouseY);
  }

  public boolean isInsideOpenPanel(
    double mouseX,
    double mouseY,
    int leftPos,
    int topPos,
    int screenW,
    int screenH
  ) {
    if (!this.open) {
      return false;
    }
    int[] pos = resolvePanelPos(leftPos, topPos, screenW, screenH);
    int panelX = pos[0];
    int panelY = pos[1];
    if (isHovering(panelX, panelY, PANEL_WIDTH, PANEL_HEIGHT, mouseX, mouseY)) {
      return true;
    }
    int tabY = panelY - TAB_TOP_EXTRA;
    int count = supportedCategories().size();
    for (int i = 0; i < count; i++) {
      if (
        isHovering(
          tabX(panelX, i),
          tabY,
          TAB_WIDTH,
          TAB_TOP_EXTRA,
          mouseX,
          mouseY
        )
      ) {
        return true;
      }
    }
    return false;
  }

  public void renderToggleButton(
    GuiGraphics graphics,
    int leftPos,
    int topPos,
    int mouseX,
    int mouseY,
    Font font
  ) {
    int x = resolveToggleX(leftPos);
    int y = resolveToggleY(topPos);
    boolean hovered = isHovering(
      x,
      y,
      TOGGLE_WIDTH,
      TOGGLE_HEIGHT,
      mouseX,
      mouseY
    );

    graphics.blitSprite(
      (this.open || hovered) ? BUTTON_HIGHLIGHTED_SPRITE : BUTTON_SPRITE,
      x,
      y,
      TOGGLE_WIDTH,
      TOGGLE_HEIGHT
    );
    VanillaGuiWidgets.drawFaceConfigIcon(
      graphics,
      x + (TOGGLE_WIDTH - 12) / 2,
      y + (TOGGLE_HEIGHT - 12) / 2,
      this.open || hovered
    );
  }

  public void renderPanel(
    GuiGraphics graphics,
    int leftPos,
    int topPos,
    int screenW,
    int screenH,
    int mouseX,
    int mouseY,
    Font font
  ) {
    if (!this.open) {
      return;
    }

    List<FaceConfigCategory> categories = supportedCategories();
    if (this.selectedTabIndex >= categories.size()) {
      this.selectedTabIndex = 0;
    }
    FaceConfigCategory activeCategory = categories.get(this.selectedTabIndex);

    int[] pos = resolvePanelPos(leftPos, topPos, screenW, screenH);
    int panelX = pos[0];
    int panelY = pos[1];
    int tabY = panelY - TAB_HEIGHT + TAB_OVERLAP;

    // 1. 先绘制未选中标签页（位于面板顶边后方）
    for (int i = 0; i < categories.size(); i++) {
      if (i == this.selectedTabIndex) {
        continue;
      }
      int tabX = tabX(panelX, i);
      boolean hovered = isHovering(
        tabX,
        tabY,
        TAB_WIDTH,
        TAB_TOP_EXTRA,
        mouseX,
        mouseY
      );
      graphics.blit(
        PANEL_TEXTURE,
        tabX,
        tabY,
        hovered ? TAB_HOVERED_U : TAB_UNSELECTED_U,
        TAB_V,
        TAB_WIDTH,
        TAB_HEIGHT,
        TEXTURE_SIZE,
        TEXTURE_SIZE
      );
      renderCategoryIcon(graphics, categories.get(i), tabX, tabY + 5);
    }

    // 2. 绘制原版风格主窗体底板与内部 3×3 凹槽
    graphics.blit(
      PANEL_TEXTURE,
      panelX,
      panelY,
      0,
      0,
      PANEL_WIDTH,
      PANEL_HEIGHT,
      TEXTURE_SIZE,
      TEXTURE_SIZE
    );

    // 3. 绘制选中标签页（与面板顶边无缝融合）
    int selectedTabX = tabX(panelX, this.selectedTabIndex);
    graphics.blit(
      PANEL_TEXTURE,
      selectedTabX,
      tabY,
      TAB_SELECTED_U,
      TAB_V,
      TAB_WIDTH,
      TAB_HEIGHT,
      TEXTURE_SIZE,
      TEXTURE_SIZE
    );
    renderCategoryIcon(graphics, activeCategory, selectedTabX, tabY + 4);

    // 4. 标题与关闭按钮
    graphics.drawString(
      font,
      Component.translatable(activeCategory.translationKey()),
      panelX + 7,
      panelY + 6,
      VANILLA_TITLE_COLOR,
      false
    );
    renderCloseButton(graphics, panelX, panelY, mouseX, mouseY, font);

    // 5. 绘制 3×3 展开式六面按钮网格
    int gridX = panelX + GRID_OFFSET_X;
    int gridY = panelY + GRID_OFFSET_Y;

    for (FaceCell cell : FACE_CELLS) {
      int cellX = gridX + cell.col() * CELL_STEP;
      int cellY = gridY + cell.row() * CELL_STEP;
      boolean hovered = isHovering(
        cellX,
        cellY,
        CELL_SIZE,
        CELL_SIZE,
        mouseX,
        mouseY
      );

      boolean configurable = this.menu.isFaceConfigurable(
        activeCategory,
        cell.face()
      );
      EnergyFaceMode mode = this.menu.getFaceMode(activeCategory, cell.face());
      int modeColor = configurable
        ? colorFor(activeCategory, mode)
        : 0xFF6E6E6E;

      graphics.blitSprite(
        (configurable && hovered) ? BUTTON_HIGHLIGHTED_SPRITE : BUTTON_SPRITE,
        cellX,
        cellY,
        CELL_SIZE,
        CELL_SIZE
      );
      if (!configurable) {
        graphics.fill(
          cellX + 1,
          cellY + 1,
          cellX + CELL_SIZE - 1,
          cellY + CELL_SIZE - 1,
          0x661E1E1E
        );
      }

      int barTop = cellY + CELL_SIZE - 4;
      int barBottom = cellY + CELL_SIZE - 2;
      if (configurable && mode == EnergyFaceMode.INPUT_OUTPUT) {
        int barMid = cellX + CELL_SIZE / 2;
        graphics.fill(
          cellX + 2,
          barTop,
          barMid,
          barBottom,
          colorFor(activeCategory, EnergyFaceMode.INPUT)
        );
        graphics.fill(
          barMid,
          barTop,
          cellX + CELL_SIZE - 2,
          barBottom,
          colorFor(activeCategory, EnergyFaceMode.OUTPUT)
        );
      } else {
        graphics.fill(
          cellX + 2,
          barTop,
          cellX + CELL_SIZE - 2,
          barBottom,
          modeColor
        );
      }

      String faceLabel = Component.translatable(
        cell.face().shortTranslationKey()
      ).getString();
      String modeLabel = Component.translatable(shortModeKey(mode)).getString();

      graphics.drawCenteredString(
        font,
        faceLabel,
        cellX + CELL_SIZE / 2,
        cellY + 3,
        !configurable
          ? 0xFF8C8C8C
          : (hovered ? BUTTON_HOVER_TEXT_COLOR : BUTTON_TEXT_COLOR)
      );
      graphics.drawCenteredString(
        font,
        modeLabel,
        cellX + CELL_SIZE / 2,
        cellY + 11,
        modeColor
      );
    }
  }

  public boolean renderTooltips(
    GuiGraphics graphics,
    int leftPos,
    int topPos,
    int screenW,
    int screenH,
    int mouseX,
    int mouseY,
    Font font
  ) {
    if (isHoveringToggleButton(leftPos, topPos, mouseX, mouseY)) {
      graphics.renderTooltip(
        font,
        List.of(
          Component.translatable("gui.coraconic.face_config.button_hint"),
          Component.translatable("gui.coraconic.subwindow.reset_hint")
            .withStyle(ChatFormatting.GRAY)
        ),
        Optional.empty(),
        mouseX,
        mouseY
      );
      return true;
    }

    if (!this.open) {
      return false;
    }

    List<FaceConfigCategory> categories = supportedCategories();
    if (this.selectedTabIndex >= categories.size()) {
      this.selectedTabIndex = 0;
    }
    FaceConfigCategory activeCategory = categories.get(this.selectedTabIndex);

    int[] pos = resolvePanelPos(leftPos, topPos, screenW, screenH);
    int panelX = pos[0];
    int panelY = pos[1];
    int tabY = panelY - TAB_TOP_EXTRA;

    for (int i = 0; i < categories.size(); i++) {
      if (
        isHovering(
          tabX(panelX, i),
          tabY,
          TAB_WIDTH,
          TAB_TOP_EXTRA,
          mouseX,
          mouseY
        )
      ) {
        graphics.renderTooltip(
          font,
          Component.translatable(categories.get(i).translationKey()),
          mouseX,
          mouseY
        );
        return true;
      }
    }

    int gridX = panelX + GRID_OFFSET_X;
    int gridY = panelY + GRID_OFFSET_Y;
    for (FaceCell cell : FACE_CELLS) {
      int cellX = gridX + cell.col() * CELL_STEP;
      int cellY = gridY + cell.row() * CELL_STEP;
      if (isHovering(cellX, cellY, CELL_SIZE, CELL_SIZE, mouseX, mouseY)) {
        boolean configurable = this.menu.isFaceConfigurable(
          activeCategory,
          cell.face()
        );
        EnergyFaceMode mode = this.menu.getFaceMode(activeCategory, cell.face());
        List<Component> lines = List.of(
          Component.translatable(
            "gui.coraconic.face_config.row_hint",
            Component.translatable(cell.face().translationKey()),
            Component.translatable(mode.translationKey())
          ),
          Component.translatable(
            configurable
              ? "gui.coraconic.face_config.click_hint"
              : "gui.coraconic.face_config.locked_hint"
          ).withStyle(ChatFormatting.GRAY)
        );
        graphics.renderTooltip(font, lines, Optional.empty(), mouseX, mouseY);
        return true;
      }
    }
    return isHovering(panelX, panelY, PANEL_WIDTH, PANEL_HEIGHT, mouseX, mouseY);
  }

  public boolean handleToggleClick(double mouseX, double mouseY, int button, int leftPos, int topPos) {
    if (!isHoveringToggleButton(leftPos, topPos, mouseX, mouseY)) {
      return false;
    }
    this.suppressNextRelease = true;
    if (button == 0) {
      this.open = !this.open;
      if (!this.open) {
        this.dragging = false;
      }
      playClickSound();
    } else if (button == 1) {
      GuiSubWindowLayout.resetOffset(
        GuiSubWindowLayout.FACE_CONFIG_KEY,
        DEFAULT_OFFSET_X,
        DEFAULT_OFFSET_Y
      );
      playClickSound();
    }
    return true;
  }

  /**
   * 处理已打开面板与标签页交互；点击面板外部返回 {@code false}（不关闭面板）。
   */
  public boolean mouseClicked(
    double mouseX,
    double mouseY,
    int button,
    int leftPos,
    int topPos,
    int screenW,
    int screenH
  ) {
    if (!this.open) {
      return false;
    }

    List<FaceConfigCategory> categories = supportedCategories();
    if (this.selectedTabIndex >= categories.size()) {
      this.selectedTabIndex = 0;
    }

    int[] pos = resolvePanelPos(leftPos, topPos, screenW, screenH);
    int panelX = pos[0];
    int panelY = pos[1];
    int tabY = panelY - TAB_TOP_EXTRA;

    // 1. 顶部类型分栏标签点击
    for (int i = 0; i < categories.size(); i++) {
      int tabX = tabX(panelX, i);
      if (
        isHovering(
          tabX,
          tabY,
          TAB_WIDTH,
          TAB_TOP_EXTRA,
          mouseX,
          mouseY
        )
      ) {
        this.suppressNextRelease = true;
        if (button == 0 && this.selectedTabIndex != i) {
          this.selectedTabIndex = i;
          playClickSound();
        }
        return true;
      }
    }

    // 2. 点击面板外部放行给其他面板或主界面（支持同时展开）
    if (
      !isHovering(panelX, panelY, PANEL_WIDTH, PANEL_HEIGHT, mouseX, mouseY)
    ) {
      return false;
    }

    this.suppressNextRelease = true;

    // 3. 右上角关闭按钮
    if (
      isHovering(
        panelX + CLOSE_OFFSET_X,
        panelY + CLOSE_OFFSET_Y,
        CLOSE_SIZE,
        CLOSE_SIZE,
        mouseX,
        mouseY
      )
    ) {
      if (button == 0) {
        close();
        playClickSound();
      }
      return true;
    }

    // 4. 顶部标题栏左键拖动
    if (
      button == 0 &&
      isHovering(panelX, panelY, PANEL_WIDTH, TITLE_DRAG_HEIGHT, mouseX, mouseY)
    ) {
      this.dragging = true;
      this.dragGrabX = mouseX - panelX;
      this.dragGrabY = mouseY - panelY;
      return true;
    }

    // 5. 3×3 展开式六面按钮点击
    FaceConfigCategory activeCategory = categories.get(this.selectedTabIndex);
    int gridX = panelX + GRID_OFFSET_X;
    int gridY = panelY + GRID_OFFSET_Y;
    for (FaceCell cell : FACE_CELLS) {
      int cellX = gridX + cell.col() * CELL_STEP;
      int cellY = gridY + cell.row() * CELL_STEP;
      if (isHovering(cellX, cellY, CELL_SIZE, CELL_SIZE, mouseX, mouseY)) {
        if (
          (button == 0 || button == 1) &&
          this.menu.isFaceConfigurable(activeCategory, cell.face())
        ) {
          Minecraft minecraft = Minecraft.getInstance();
          if (minecraft.gameMode != null) {
            minecraft.gameMode.handleInventoryButtonClick(
              this.containerId,
              this.menu.faceModeButtonId(
                activeCategory,
                cell.face(),
                button == 1
              )
            );
          }
        }
        return true;
      }
    }

    return true;
  }

  public boolean mouseDragged(
    double mouseX,
    double mouseY,
    int button,
    int leftPos,
    int topPos,
    int screenW,
    int screenH
  ) {
    if (!this.open || !this.dragging || button != 0) {
      return false;
    }
    int rawX = (int) Math.round(mouseX - this.dragGrabX);
    int rawY = (int) Math.round(mouseY - this.dragGrabY);
    int[] clamped = GuiSubWindowLayout.resolveClampedPosition(
      0,
      0,
      rawX,
      rawY,
      PANEL_WIDTH,
      PANEL_HEIGHT,
      TAB_TOP_EXTRA,
      screenW,
      screenH
    );
    GuiSubWindowLayout.setOffset(
      GuiSubWindowLayout.FACE_CONFIG_KEY,
      clamped[0] - leftPos,
      clamped[1] - topPos
    );
    return true;
  }

  public boolean mouseReleased() {
    if (this.dragging) {
      this.dragging = false;
      this.suppressNextRelease = false;
      GuiSubWindowLayout.save();
      return true;
    }
    if (this.suppressNextRelease) {
      this.suppressNextRelease = false;
      return true;
    }
    return false;
  }

  public boolean keyPressed(int keyCode) {
    if (this.open && keyCode == GLFW.GLFW_KEY_ESCAPE) {
      close();
      return true;
    }
    return false;
  }

  private int[] resolvePanelPos(
    int leftPos,
    int topPos,
    int screenW,
    int screenH
  ) {
    GuiSubWindowLayout.Offset offset = GuiSubWindowLayout.getOffset(
      GuiSubWindowLayout.FACE_CONFIG_KEY,
      DEFAULT_OFFSET_X,
      DEFAULT_OFFSET_Y
    );
    return GuiSubWindowLayout.resolveClampedPosition(
      leftPos,
      topPos,
      offset.x(),
      offset.y(),
      PANEL_WIDTH,
      PANEL_HEIGHT,
      TAB_TOP_EXTRA,
      screenW,
      screenH
    );
  }

  private List<FaceConfigCategory> supportedCategories() {
    List<FaceConfigCategory> categories =
      this.menu.getSupportedFaceCategories();
    return categories.isEmpty()
      ? List.of(FaceConfigCategory.ENERGY)
      : categories;
  }

  private static final ResourceLocation PANEL_BUTTONS_TEXTURE =
    ResourceLocation.fromNamespaceAndPath(
      CoraconicTech.MODID,
      "textures/gui/panel_buttons.png"
    );
  private static final int PANEL_BUTTONS_TEX_SIZE = 22;

  private void renderCloseButton(
    GuiGraphics graphics,
    int panelX,
    int panelY,
    int mouseX,
    int mouseY,
    Font font
  ) {
    int x = panelX + CLOSE_OFFSET_X;
    int y = panelY + CLOSE_OFFSET_Y;
    boolean hovered = isHovering(x, y, CLOSE_SIZE, CLOSE_SIZE, mouseX, mouseY);
    int u = hovered ? CLOSE_SIZE : 0;
    graphics.blit(
      PANEL_BUTTONS_TEXTURE,
      x,
      y,
      u,
      0,
      CLOSE_SIZE,
      CLOSE_SIZE,
      PANEL_BUTTONS_TEX_SIZE,
      PANEL_BUTTONS_TEX_SIZE
    );
  }

  private static void renderCategoryIcon(
    GuiGraphics graphics,
    FaceConfigCategory category,
    int tabX,
    int iconY
  ) {
    int iconV = switch (category) {
      case ENERGY -> 0;
      case FLUID -> 12;
      case ITEM -> 24;
    };
    int iconX = tabX + (TAB_WIDTH - ICON_SIZE) / 2;
    graphics.blit(
      PANEL_TEXTURE,
      iconX,
      iconY,
      ICON_U,
      iconV,
      ICON_SIZE,
      ICON_SIZE,
      TEXTURE_SIZE,
      TEXTURE_SIZE
    );
  }

  private int resolveToggleX(int leftPos) {
    return this.hasCustomTogglePos ? this.customToggleX : Math.max(2, leftPos - TOGGLE_OFFSET_X);
  }

  private int resolveToggleY(int topPos) {
    return this.hasCustomTogglePos ? this.customToggleY : (topPos + TOGGLE_OFFSET_Y);
  }

  private static int tabX(int panelX, int tabIndex) {
    return panelX + TAB_START_X + tabIndex * (TAB_WIDTH + TAB_GAP);
  }

  private boolean isHoveringToggleButton(
    int leftPos,
    int topPos,
    double mouseX,
    double mouseY
  ) {
    return isHovering(
      resolveToggleX(leftPos),
      resolveToggleY(topPos),
      TOGGLE_WIDTH,
      TOGGLE_HEIGHT,
      mouseX,
      mouseY
    );
  }

  private static boolean isHovering(
    int x,
    int y,
    int width,
    int height,
    double mouseX,
    double mouseY
  ) {
    return (
      mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height
    );
  }

  private static void playClickSound() {
    Minecraft.getInstance()
      .getSoundManager()
      .play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
  }

  private static String shortModeKey(EnergyFaceMode mode) {
    return switch (mode) {
      case INPUT -> "gui.coraconic.face_config.mode.input";
      case OUTPUT -> "gui.coraconic.face_config.mode.output";
      case INPUT_OUTPUT -> "gui.coraconic.face_config.mode.input_output";
      case BLOCKED -> "gui.coraconic.face_config.mode.blocked";
    };
  }

  private static int colorFor(
    FaceConfigCategory category,
    EnergyFaceMode mode
  ) {
    return switch (mode) {
      case INPUT -> switch (category) {
        case ENERGY -> 0xFFFF0000;
        case FLUID -> 0xFFB200FF;
        case ITEM -> 0xFF0094FF;
      };
      case OUTPUT -> switch (category) {
        case ENERGY -> 0xFF4CFF00;
        case FLUID -> 0xFFFF6A00;
        case ITEM -> 0xFFFFD700;
      };
      case INPUT_OUTPUT -> BUTTON_TEXT_COLOR;
      case BLOCKED -> 0xFF9A9A9A;
    };
  }
}
