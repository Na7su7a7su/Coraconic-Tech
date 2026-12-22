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
import aestastel.coraconic.common.energy.EnergyFormat;
import aestastel.coraconic.common.menu.FluidCrystallizingMachineMenu;
import com.mojang.blaze3d.systems.RenderSystem;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.InventoryMenu;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * 流体结晶器 客户端界面（按线程数 1 / 3 / 5 / 7 动态绘制标准风格凹槽、流体槽与进度指示）。
 *
 * <p>Client screen for the Fluid Crystallizer with dynamic 1/3/5/7 thread layout
 * matching the mod's beveled gray GUI style.
 */
public class FluidCrystallizingMachineScreen
  extends EnergyConfigurableScreen<FluidCrystallizingMachineMenu>
{

  private static final ResourceLocation TEXTURE_PRIMITIVE =
    ResourceLocation.fromNamespaceAndPath(
      CoraconicTech.MODID,
      "textures/gui/fluid_crystallizing_machine_primitive.png"
    );
  private static final ResourceLocation TEXTURE_ENHANCED =
    ResourceLocation.fromNamespaceAndPath(
      CoraconicTech.MODID,
      "textures/gui/fluid_crystallizing_machine_enhanced.png"
    );
  private static final ResourceLocation TEXTURE_ASCENDANT =
    ResourceLocation.fromNamespaceAndPath(
      CoraconicTech.MODID,
      "textures/gui/fluid_crystallizing_machine_ascendant.png"
    );
  private static final ResourceLocation TEXTURE_SUPERIOR =
    ResourceLocation.fromNamespaceAndPath(
      CoraconicTech.MODID,
      "textures/gui/fluid_crystallizing_machine_superior.png"
    );

  private static final ResourceLocation BURN_PROGRESS_SPRITE =
    ResourceLocation.withDefaultNamespace("container/furnace/burn_progress");
  private static final int PROGRESS_WIDTH = 24;
  private static final int PROGRESS_HEIGHT = 16;
  private static final int ENERGY_COLOR = 0x9A4FD784;

  public FluidCrystallizingMachineScreen(
    FluidCrystallizingMachineMenu menu,
    Inventory playerInventory,
    Component title
  ) {
    super(menu, playerInventory, title);
    this.imageWidth = FluidCrystallizingMachineMenu.IMAGE_WIDTH;
    this.imageHeight = FluidCrystallizingMachineMenu.getImageHeight(
      menu.getThreadCount()
    );
    this.inventoryLabelY = this.imageHeight - 94;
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

    int threads = this.menu.getThreadCount();
    int energyBarY = FluidCrystallizingMachineMenu.getEnergyBarY(threads);

    // Energy bar tooltip
    if (
      isHovering(
        FluidCrystallizingMachineMenu.ENERGY_BAR_X,
        energyBarY,
        FluidCrystallizingMachineMenu.ENERGY_BAR_W,
        FluidCrystallizingMachineMenu.ENERGY_BAR_H,
        mouseX,
        mouseY
      )
    ) {
      graphics.renderTooltip(
        this.font,
        Component.literal(energyText()),
        mouseX,
        mouseY
      );
    }

    // Per-thread horizontal fluid tank tooltips
    for (int i = 0; i < threads; i++) {
      int rowY = FluidCrystallizingMachineMenu.getRowY(threads, i);
      if (
        isHovering(
          FluidCrystallizingMachineMenu.TANK_X,
          rowY,
          FluidCrystallizingMachineMenu.TANK_W,
          FluidCrystallizingMachineMenu.TANK_H,
          mouseX,
          mouseY
        )
      ) {
        FluidStack fluid = this.menu.getFluidInLine(i);
        Component name = fluid.isEmpty()
          ? Component.translatable("gui.coraconic.fluid_storage_unit.empty")
          : fluid.getHoverName();
        Component amt = Component.translatable(
          "gui.coraconic.fluid_storage_unit.amount",
          formatFull(fluid.getAmount()),
          formatFull(this.menu.getTankCapacity())
        );
        graphics.renderComponentTooltip(
          this.font,
          List.of(name, amt),
          mouseX,
          mouseY
        );
        break;
      }
    }

    renderFaceConfigPanel(graphics, mouseX, mouseY);
  }

  private ResourceLocation resolveTexture(int threads) {
    return switch (threads) {
      case 3 -> TEXTURE_ENHANCED;
      case 5 -> TEXTURE_ASCENDANT;
      case 7 -> TEXTURE_SUPERIOR;
      default -> TEXTURE_PRIMITIVE;
    };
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
    int threads = this.menu.getThreadCount();

    graphics.blit(
      resolveTexture(threads),
      x,
      y,
      0f,
      0f,
      this.imageWidth,
      this.imageHeight,
      this.imageWidth,
      this.imageHeight
    );

    // Per-thread horizontal rows: fluid tanks (left-to-right fill) & standard furnace arrows
    int capacity = this.menu.getTankCapacity();
    for (int i = 0; i < threads; i++) {
      int rowY = y + FluidCrystallizingMachineMenu.getRowY(threads, i);

      renderFluidTankHorizontal(
        graphics,
        x + FluidCrystallizingMachineMenu.TANK_X,
        rowY,
        FluidCrystallizingMachineMenu.TANK_W,
        FluidCrystallizingMachineMenu.TANK_H,
        this.menu.getFluidInLine(i),
        capacity
      );

      int maxProg = this.menu.getLineMaxProgress(i);
      if (maxProg > 0) {
        double ratio = Mth.clamp(
          (double) this.menu.getLineProgress(i) / (double) maxProg,
          0.0D,
          1.0D
        );
        int progressFilled = (int) Math.round(PROGRESS_WIDTH * ratio);
        if (progressFilled > 0) {
          graphics.blitSprite(
            BURN_PROGRESS_SPRITE,
            PROGRESS_WIDTH,
            PROGRESS_HEIGHT,
            0,
            0,
            x + FluidCrystallizingMachineMenu.ARROW_X,
            rowY,
            progressFilled,
            PROGRESS_HEIGHT
          );
        }
      }
    }

    // Dynamic energy bar fill (fixed 54px tall, vertically centered, semi-transparent over tick marks)
    int bx = x + FluidCrystallizingMachineMenu.ENERGY_BAR_X;
    int by = y + FluidCrystallizingMachineMenu.getEnergyBarY(threads);
    long eCap = this.menu.getCapacity();
    double eRatio = eCap <= 0L
      ? 0.0D
      : Mth.clamp((double) this.menu.getEnergy() / (double) eCap, 0.0D, 1.0D);
    int eFilled = (int) Math.round(
      FluidCrystallizingMachineMenu.ENERGY_BAR_H * eRatio
    );
    if (eFilled > 0) {
      graphics.fill(
        bx,
        by + FluidCrystallizingMachineMenu.ENERGY_BAR_H - eFilled,
        bx + FluidCrystallizingMachineMenu.ENERGY_BAR_W,
        by + FluidCrystallizingMachineMenu.ENERGY_BAR_H,
        ENERGY_COLOR
      );
    }
  }

  private void renderFluidTankHorizontal(
    GuiGraphics graphics,
    int x,
    int y,
    int width,
    int height,
    FluidStack fluid,
    int capacity
  ) {
    if (fluid.isEmpty() || capacity <= 0) {
      return;
    }
    double ratio = Mth.clamp(
      (double) fluid.getAmount() / (double) capacity,
      0.0D,
      1.0D
    );
    int filledW = Math.max(1, (int) Math.round(width * ratio));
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
    int xRight = x + filledW;
    int drawX = x;
    while (drawX < xRight) {
      int drawW = Math.min(16, xRight - drawX);
      graphics.blit(drawX, y, 0, drawW, height, sprite);
      drawX += drawW;
    }
    RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
    RenderSystem.disableBlend();
  }

  private String energyText() {
    long energy = this.menu.getEnergy();
    long capacity = this.menu.getCapacity();
    if (Screen.hasShiftDown()) {
      return (
        EnergyFormat.detail(energy) +
        " / " +
        EnergyFormat.detail(capacity) +
        " FE"
      );
    }
    return (
      EnergyFormat.abbreviate(energy) +
      " / " +
      EnergyFormat.abbreviate(capacity) +
      " FE"
    );
  }

  private static String formatFull(int value) {
    return NumberFormat.getIntegerInstance(Locale.ROOT).format(value);
  }
}
