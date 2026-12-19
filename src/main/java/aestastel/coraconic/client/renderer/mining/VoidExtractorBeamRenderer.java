/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.client.renderer.mining;

import aestastel.coraconic.common.block.mining.VoidExtractorCoreBlock;
import aestastel.coraconic.common.blockentity.mining.VoidExtractorCoreBlockEntity;
import aestastel.coraconic.common.mining.voidextractor.VoidExtractorState;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BeaconRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

/**
 * 虚空提矿机垂直谐振光束渲染器：运行状态下自主核正下方发射按等级着色的垂直采矿光束。
 */
public class VoidExtractorBeamRenderer
  implements BlockEntityRenderer<VoidExtractorCoreBlockEntity>
{

  private static final ResourceLocation BEAM_TEXTURE =
    ResourceLocation.withDefaultNamespace("textures/entity/beacon_beam.png");

  public VoidExtractorBeamRenderer(
    BlockEntityRendererProvider.Context context
  ) {}

  @Override
  public void render(
    VoidExtractorCoreBlockEntity be,
    float partialTick,
    PoseStack poseStack,
    MultiBufferSource bufferSource,
    int packedLight,
    int packedOverlay
  ) {
    Level level = be.getLevel();
    if (level == null) {
      return;
    }
    boolean active =
      be.getExtractorState() == VoidExtractorState.RUNNING ||
      (be.getBlockState().hasProperty(VoidExtractorCoreBlock.ACTIVE) &&
        be.getBlockState().getValue(VoidExtractorCoreBlock.ACTIVE));
    if (!active) {
      return;
    }

    int height = Math.max(
      2,
      Math.min(256, be.getBlockPos().getY() - level.getMinBuildHeight())
    );
    int argb = be.getProfile().beamColorArgb();

    poseStack.pushPose();
    // 从主核底面 (y=0) 向下延伸至世界底界
    poseStack.translate(0.0D, -height, 0.0D);
    BeaconRenderer.renderBeaconBeam(
      poseStack,
      bufferSource,
      BEAM_TEXTURE,
      partialTick,
      1.0F,
      level.getGameTime(),
      0,
      height,
      argb,
      0.16F,
      0.22F
    );
    poseStack.popPose();
  }

  @Override
  public boolean shouldRenderOffScreen(VoidExtractorCoreBlockEntity be) {
    return true;
  }

  @Override
  public int getViewDistance() {
    return 128;
  }

  @Override
  public AABB getRenderBoundingBox(VoidExtractorCoreBlockEntity be) {
    Level level = be.getLevel();
    int minY = level != null ? level.getMinBuildHeight() : -64;
    return new AABB(
      be.getBlockPos().getX() - 1,
      minY,
      be.getBlockPos().getZ() - 1,
      be.getBlockPos().getX() + 2,
      be.getBlockPos().getY() + 1,
      be.getBlockPos().getZ() + 2
    );
  }
}
