/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.client.renderer;

import aestastel.coraconic.common.block.CabinetItemStorageUnitBlock;
import aestastel.coraconic.common.blockentity.CabinetItemStorageUnitBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 物品箱柜式存储单元方块实体渲染器：在方块正面展示屏内渲染所存物品图标与实时数量。
 */
public class CabinetItemStorageUnitRenderer
  implements BlockEntityRenderer<CabinetItemStorageUnitBlockEntity>
{

  private final ItemRenderer itemRenderer;
  private final Font font;

  public CabinetItemStorageUnitRenderer(
    BlockEntityRendererProvider.Context context
  ) {
    this.itemRenderer = context.getItemRenderer();
    this.font = context.getFont();
  }

  @Override
  public void render(
    CabinetItemStorageUnitBlockEntity be,
    float partialTick,
    PoseStack poseStack,
    MultiBufferSource bufferSource,
    int packedLight,
    int packedOverlay
  ) {
    ItemStack displayItem = be.getStoredItemTemplate();
    int count = be.getStoredCount();
    boolean locked = be.isLocked();
    if (displayItem.isEmpty()) {
      return;
    }

    BlockState state = be.getBlockState();
    Direction facing = state.hasProperty(CabinetItemStorageUnitBlock.FACING)
      ? state.getValue(CabinetItemStorageUnitBlock.FACING)
      : Direction.NORTH;

    Level level = be.getLevel();
    int frontLight = packedLight;
    if (level != null) {
      frontLight = LevelRenderer.getLightColor(
        level,
        be.getBlockPos().relative(facing)
      );
      int b = Math.max(LightTexture.block(frontLight), 8);
      int s = LightTexture.sky(frontLight);
      frontLight = LightTexture.pack(b, s);
    }

    poseStack.pushPose();
    // 移至方块中心并按 6 向正面朝向旋转，使局部 +Z 指向方块外侧正面（含朝上与朝下）
    poseStack.translate(0.5D, 0.5D, 0.5D);
    switch (facing) {
      case NORTH -> poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
      case SOUTH -> {
      }
      case WEST -> poseStack.mulPose(Axis.YP.rotationDegrees(-90.0F));
      case EAST -> poseStack.mulPose(Axis.YP.rotationDegrees(90.0F));
      case UP -> poseStack.mulPose(Axis.XP.rotationDegrees(-90.0F));
      case DOWN -> poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
    }

    // 正面 10×10 内凹屏幕位于 2/16 处（距中心 6/16 = 0.375，屏幕范围 ±5/16 = ±0.3125）
    // 1. 中上方物品渲染（压薄 Z 轴以完美嵌在 10×10 屏幕内）
    poseStack.pushPose();
    poseStack.translate(0.0D, 0.075D, 0.382D);
    poseStack.scale(0.40F, 0.40F, 0.015F);
    this.itemRenderer.renderStatic(
      displayItem,
      ItemDisplayContext.GUI,
      frontLight,
      OverlayTexture.NO_OVERLAY,
      poseStack,
      bufferSource,
      level,
      0
    );
    poseStack.popPose();

    // 2. 下方存储数量文字（创造态显示 ∞，常规态显示紧凑数量；锁定时右上角极简锁标）
    String countText = be.isCreative() ? "∞" : formatCompactCount(count);
    poseStack.pushPose();
    poseStack.translate(0.0D, -0.165D, 0.386D);
    float textScale = be.isCreative()
      ? 0.0160F
      : countText.length() >= 6
        ? 0.0120F
        : 0.0140F;
    poseStack.scale(textScale, -textScale, textScale);
    int textWidth = this.font.width(countText);
    int textColor = be.isCreative()
      ? 0xFFB9E3B4
      : count == 0
        ? 0xFFB8B8B8
        : 0xFFFFFFFF;
    this.font.drawInBatch(
      countText,
      -textWidth / 2.0F,
      0.0F,
      textColor,
      false,
      poseStack.last().pose(),
      bufferSource,
      Font.DisplayMode.NORMAL,
      0,
      LightTexture.FULL_BRIGHT
    );
    poseStack.popPose();

    if (locked) {
      poseStack.pushPose();
      poseStack.translate(0.245D, 0.255D, 0.386D);
      float lockScale = 0.010F;
      poseStack.scale(lockScale, -lockScale, lockScale);
      this.font.drawInBatch(
        "L",
        -this.font.width("L") / 2.0F,
        0.0F,
        0xFFFFD84D,
        false,
        poseStack.last().pose(),
        bufferSource,
        Font.DisplayMode.NORMAL,
        0,
        LightTexture.FULL_BRIGHT
      );
      poseStack.popPose();
    }

    poseStack.popPose();
  }

  public static String formatCompactCount(int count) {
    if (count < 10_000) {
      return Integer.toString(count);
    }
    if (count < 1_000_000) {
      double k = count / 1_000.0D;
      return k >= 100.0D
        ? String.format("%.0fk", k)
        : String.format("%.1fk", k);
    }
    return String.format("%.2fM", count / 1_000_000.0D);
  }
}
