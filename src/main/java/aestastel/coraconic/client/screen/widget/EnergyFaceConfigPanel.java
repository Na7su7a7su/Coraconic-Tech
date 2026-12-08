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
 * 原版风格的相对面输入/输出配置弹窗（上、下、左、右、前、后）。
 *
 * <p>顶部以原版标签页样式分栏展示机器支持的类型（物品、流体、能量等），
 * 主体采用原版灰白立体窗体贴图，内部以 3×3 展开式原版按钮网格排布六个
 * 相对面（中=前、四周=上/下/左/右、右下=后）。左键正向循环、右键反向循环，
 * 变更通过容器菜单按钮包同步到服务端。
 *
 * <p>Vanilla-styled relative-face I/O configuration popup with top category tabs
 * (item, fluid, energy) and a 3x3 unfolded face button grid using vanilla
 * {@code widget/button} sprites.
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

  private static final int TOGGLE_WIDTH = 22;
  private static final int TOGGLE_HEIGHT = 16;
  private static final int TOGGLE_OFFSET_X = 26;
  private static final int TOGGLE_OFFSET_Y = 4;

  private static final int PANEL_WIDTH = 94;
  private static final int PANEL_HEIGHT = 106;
  private static final int PANEL_OFFSET_Y = 38;
  private static final int PANEL_GAP = 4;

  private static final int TAB_WIDTH = 28;
  private static final int TAB_HEIGHT = 18;
  private static final int TAB_GAP = 1;
  private static final int TAB_OVERLAP = 3;
  private static final int TAB_START_X = 4;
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
  private boolean suppressNextRelease;
  private int selectedTabIndex;

  public EnergyFaceConfigPanel(EnergyFaceMenu menu, int containerId) {
    this.menu = menu;
    this.containerId = containerId;
  }

  public boolean isOpen() {
    return this.open;
  }

  public void close() {
    this.open = false;
  }

  public void render(
    GuiGraphics graphics,
    int leftPos,
    int topPos,
    int mouseX,
    int mouseY,
    Font font
  ) {
    renderToggleButton(graphics, leftPos, topPos, mouseX, mouseY, font);

    if (!this.open) {
      if (isHoveringToggleButton(leftPos, topPos, mouseX, mouseY)) {
        graphics.renderTooltip(
          font,
          Component.translatable("gui.coraconic.face_config.button_hint"),
          mouseX,
          mouseY
        );
      }
      return;
    }

    List<FaceConfigCategory> categories = supportedCategories();
    if (this.selectedTabIndex >= categories.size()) {
      this.selectedTabIndex = 0;
    }
    FaceConfigCategory activeCategory = categories.get(this.selectedTabIndex);

    int panelX = panelX(leftPos);
    int panelY = topPos + PANEL_OFFSET_Y;
    int tabY = panelY - TAB_HEIGHT + TAB_OVERLAP;

    // 1. 先绘制未选中标签页（位于面板顶边后方）
    FaceConfigCategory hoveredTab = null;
    for (int i = 0; i < categories.size(); i++) {
      int tabX = tabX(panelX, i);
      boolean hovered = isHovering(
        tabX,
        tabY,
        TAB_WIDTH,
        TAB_HEIGHT - TAB_OVERLAP,
        mouseX,
        mouseY
      );
      if (hovered) {
        hoveredTab = categories.get(i);
      }
      if (i == this.selectedTabIndex) {
        continue;
      }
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
    EnergyRelativeFace hoveredFace = null;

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
      if (hovered) {
        hoveredFace = cell.face();
      }

      EnergyFaceMode mode = this.menu.getFaceMode(activeCategory, cell.face());
      int modeColor = colorFor(activeCategory, mode);

      graphics.blitSprite(
        hovered ? BUTTON_HIGHLIGHTED_SPRITE : BUTTON_SPRITE,
        cellX,
        cellY,
        CELL_SIZE,
        CELL_SIZE
      );

      // 底部 2px 状态色条：双向模式按输入/输出颜色水平平分，其余模式使用单色
      int barTop = cellY + CELL_SIZE - 4;
      int barBottom = cellY + CELL_SIZE - 2;
      if (mode == EnergyFaceMode.INPUT_OUTPUT) {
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
        hovered ? BUTTON_HOVER_TEXT_COLOR : BUTTON_TEXT_COLOR
      );
      graphics.drawCenteredString(
        font,
        modeLabel,
        cellX + CELL_SIZE / 2,
        cellY + 11,
        modeColor
      );
    }

    // 6. 悬停提示
    if (hoveredFace != null) {
      EnergyFaceMode mode = this.menu.getFaceMode(activeCategory, hoveredFace);
      List<Component> lines = List.of(
        Component.translatable(
          "gui.coraconic.face_config.row_hint",
          Component.translatable(hoveredFace.translationKey()),
          Component.translatable(mode.translationKey())
        ),
        Component.translatable("gui.coraconic.face_config.click_hint")
          .withStyle(ChatFormatting.GRAY)
      );
      graphics.renderTooltip(font, lines, Optional.empty(), mouseX, mouseY);
    } else if (hoveredTab != null) {
      graphics.renderTooltip(
        font,
        Component.translatable(hoveredTab.translationKey()),
        mouseX,
        mouseY
      );
    }
  }

  /**
   * 处理面板、标签页和开关按钮的鼠标点击；返回 true 表示事件已被消费。
   *
   * <p>Handles toggle button, category tabs, close button, and face grid clicks.
   */
  public boolean mouseClicked(
    double mouseX,
    double mouseY,
    int button,
    int leftPos,
    int topPos
  ) {
    if (isHoveringToggleButton(leftPos, topPos, mouseX, mouseY)) {
      this.suppressNextRelease = true;
      if (button == 0) {
        this.open = !this.open;
        playClickSound();
      }
      return true;
    }

    if (!this.open) {
      return false;
    }

    this.suppressNextRelease = true;
    List<FaceConfigCategory> categories = supportedCategories();
    if (this.selectedTabIndex >= categories.size()) {
      this.selectedTabIndex = 0;
    }

    int panelX = panelX(leftPos);
    int panelY = topPos + PANEL_OFFSET_Y;
    int tabY = panelY - TAB_HEIGHT + TAB_OVERLAP;

    // 1. 顶部类型分栏标签点击
    for (int i = 0; i < categories.size(); i++) {
      int tabX = tabX(panelX, i);
      if (
        isHovering(
          tabX,
          tabY,
          TAB_WIDTH,
          TAB_HEIGHT - TAB_OVERLAP,
          mouseX,
          mouseY
        )
      ) {
        if (button == 0 && this.selectedTabIndex != i) {
          this.selectedTabIndex = i;
          playClickSound();
        }
        return true;
      }
    }

    // 2. 点击面板外部则关闭
    if (
      !isHovering(panelX, panelY, PANEL_WIDTH, PANEL_HEIGHT, mouseX, mouseY)
    ) {
      this.open = false;
      return true;
    }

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
        this.open = false;
        playClickSound();
      }
      return true;
    }

    // 4. 3×3 展开式六面按钮点击
    FaceConfigCategory activeCategory = categories.get(this.selectedTabIndex);
    int gridX = panelX + GRID_OFFSET_X;
    int gridY = panelY + GRID_OFFSET_Y;
    for (FaceCell cell : FACE_CELLS) {
      int cellX = gridX + cell.col() * CELL_STEP;
      int cellY = gridY + cell.row() * CELL_STEP;
      if (isHovering(cellX, cellY, CELL_SIZE, CELL_SIZE, mouseX, mouseY)) {
        if (button == 0 || button == 1) {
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

  /**
   * 防止面配置面板上的点击在释放时落到下层物品槽。
   *
   * <p>Consumes the matching release after a click handled by the panel, so
   * the release cannot reach a slot underneath.
   */
  public boolean mouseReleased() {
    if (this.suppressNextRelease) {
      this.suppressNextRelease = false;
      return true;
    }
    return false;
  }

  public boolean keyPressed(int keyCode) {
    if (this.open && keyCode == GLFW.GLFW_KEY_ESCAPE) {
      this.open = false;
      return true;
    }
    return false;
  }

  private List<FaceConfigCategory> supportedCategories() {
    List<FaceConfigCategory> categories =
      this.menu.getSupportedFaceCategories();
    return categories.isEmpty()
      ? List.of(FaceConfigCategory.ENERGY)
      : categories;
  }

  private void renderToggleButton(
    GuiGraphics graphics,
    int leftPos,
    int topPos,
    int mouseX,
    int mouseY,
    Font font
  ) {
    int x = toggleButtonX(leftPos);
    int y = topPos + TOGGLE_OFFSET_Y;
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
    graphics.drawCenteredString(
      font,
      Component.translatable("gui.coraconic.face_config.button"),
      x + TOGGLE_WIDTH / 2 + 1,
      y + (TOGGLE_HEIGHT - font.lineHeight) / 2,
      (this.open || hovered) ? BUTTON_HOVER_TEXT_COLOR : BUTTON_TEXT_COLOR
    );
  }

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
    graphics.blitSprite(
      hovered ? BUTTON_HIGHLIGHTED_SPRITE : BUTTON_SPRITE,
      x,
      y,
      CLOSE_SIZE,
      CLOSE_SIZE
    );
    graphics.drawCenteredString(
      font,
      "x",
      x + CLOSE_SIZE / 2 + 1,
      y + 1,
      hovered ? BUTTON_HOVER_TEXT_COLOR : BUTTON_TEXT_COLOR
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

  private static int toggleButtonX(int leftPos) {
    return Math.max(2, leftPos - TOGGLE_OFFSET_X);
  }

  private static int panelX(int leftPos) {
    return Math.max(2, leftPos - PANEL_WIDTH - PANEL_GAP);
  }

  private static int tabX(int panelX, int tabIndex) {
    return panelX + TAB_START_X + tabIndex * (TAB_WIDTH + TAB_GAP);
  }

  private static boolean isHoveringToggleButton(
    int leftPos,
    int topPos,
    double mouseX,
    double mouseY
  ) {
    return isHovering(
      toggleButtonX(leftPos),
      topPos + TOGGLE_OFFSET_Y,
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
