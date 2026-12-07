/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.client.renderer;

import aestastel.coraconic.common.blockentity.FluidUnitAccess;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * 流体存储单元方块实体渲染器：在方块中空观察腔内按液量比例渲染存储流体的材质。
 *
 * <p>Block entity renderer for fluid storage units. Renders the stored fluid
 * cuboid inside the hollow chamber scaled by fill ratio using the fluid's still
 * texture and tint color.
 */
public class FluidStorageUnitRenderer<
  T extends BlockEntity & FluidUnitAccess
> implements BlockEntityRenderer<T> {

  private static final float MIN_XZ = 3.1F / 16.0F;
  private static final float MAX_XZ = 12.9F / 16.0F;
  private static final float MIN_Y = 3.1F / 16.0F;
  private static final float MAX_HEIGHT = 9.8F / 16.0F;

  public FluidStorageUnitRenderer(
    BlockEntityRendererProvider.Context context
  ) {}

  @Override
  public void render(
    T blockEntity,
    float partialTick,
    PoseStack poseStack,
    MultiBufferSource bufferSource,
    int packedLight,
    int packedOverlay
  ) {
    FluidStack fluid = blockEntity.getFluid();
    int capacity = blockEntity.getCapacity();
    if (fluid.isEmpty() || capacity <= 0) {
      return;
    }

    float ratio = Mth.clamp(
      (float) fluid.getAmount() / (float) capacity,
      0.0F,
      1.0F
    );
    if (ratio <= 0.0F) {
      return;
    }

    int blockLight = LightTexture.block(packedLight);
    int skyLight = LightTexture.sky(packedLight);
    Level level = blockEntity.getLevel();
    if (level != null) {
      BlockPos pos = blockEntity.getBlockPos();
      for (Direction dir : Direction.values()) {
        int neighbourLight = LevelRenderer.getLightColor(
          level,
          pos.relative(dir)
        );
        blockLight = Math.max(blockLight, LightTexture.block(neighbourLight));
        skyLight = Math.max(skyLight, LightTexture.sky(neighbourLight));
      }
    }
    int baseLight = LightTexture.pack(blockLight, skyLight);
    renderFluidCuboid(
      fluid,
      capacity,
      poseStack,
      bufferSource,
      Sheets.translucentCullBlockSheet(),
      baseLight,
      packedOverlay
    );
  }

  /**
   * 在容器内腔几何范围内绘制流体立方体（供方块实体渲染器与物品渲染器复用）。
   *
   * <p>Renders the fluid cuboid inside the storage unit chamber. Shared by
   * both the in-world block entity renderer and the custom item renderer.
   */
  public static void renderFluidCuboid(
    FluidStack fluid,
    int capacity,
    PoseStack poseStack,
    MultiBufferSource bufferSource,
    RenderType renderType,
    int packedLight,
    int packedOverlay
  ) {
    if (fluid.isEmpty() || capacity <= 0) {
      return;
    }

    float ratio = Mth.clamp(
      (float) fluid.getAmount() / (float) capacity,
      0.0F,
      1.0F
    );
    if (ratio <= 0.0F) {
      return;
    }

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
    int a = (tint >>> 24) & 0xFF;
    if (a == 0) {
      a = 255;
    }
    int r = (tint >>> 16) & 0xFF;
    int g = (tint >>> 8) & 0xFF;
    int b = tint & 0xFF;

    int fluidLuminosity = fluid.getFluid().getFluidType().getLightLevel(fluid);
    int fluidLight = LightTexture.pack(
      Math.max(LightTexture.block(packedLight), fluidLuminosity),
      LightTexture.sky(packedLight)
    );

    float maxY = MIN_Y + Math.max(0.02F, MAX_HEIGHT * ratio);
    float u0 = sprite.getU0();
    float u1 = sprite.getU1();
    float v0 = sprite.getV0();
    float v1 = sprite.getV1();
    float vSide = Mth.lerp(ratio, v0, v1);

    VertexConsumer consumer = bufferSource.getBuffer(renderType);
    PoseStack.Pose pose = poseStack.last();

    // Top face (+Y)
    addQuad(
      consumer, pose,
      MIN_XZ, maxY, MIN_XZ, u0, v0,
      MIN_XZ, maxY, MAX_XZ, u0, v1,
      MAX_XZ, maxY, MAX_XZ, u1, v1,
      MAX_XZ, maxY, MIN_XZ, u1, v0,
      r, g, b, a, fluidLight, packedOverlay, 0, 1, 0
    );

    // Bottom face (-Y)
    addQuad(
      consumer, pose,
      MIN_XZ, MIN_Y, MAX_XZ, u0, v1,
      MIN_XZ, MIN_Y, MIN_XZ, u0, v0,
      MAX_XZ, MIN_Y, MIN_XZ, u1, v0,
      MAX_XZ, MIN_Y, MAX_XZ, u1, v1,
      r, g, b, a, fluidLight, packedOverlay, 0, -1, 0
    );

    // North face (-Z)
    addQuad(
      consumer, pose,
      MAX_XZ, maxY, MIN_XZ, u0, v0,
      MAX_XZ, MIN_Y, MIN_XZ, u0, vSide,
      MIN_XZ, MIN_Y, MIN_XZ, u1, vSide,
      MIN_XZ, maxY, MIN_XZ, u1, v0,
      r, g, b, a, fluidLight, packedOverlay, 0, 0, -1
    );

    // South face (+Z)
    addQuad(
      consumer, pose,
      MIN_XZ, maxY, MAX_XZ, u0, v0,
      MIN_XZ, MIN_Y, MAX_XZ, u0, vSide,
      MAX_XZ, MIN_Y, MAX_XZ, u1, vSide,
      MAX_XZ, maxY, MAX_XZ, u1, v0,
      r, g, b, a, fluidLight, packedOverlay, 0, 0, 1
    );

    // West face (-X)
    addQuad(
      consumer, pose,
      MIN_XZ, maxY, MIN_XZ, u0, v0,
      MIN_XZ, MIN_Y, MIN_XZ, u0, vSide,
      MIN_XZ, MIN_Y, MAX_XZ, u1, vSide,
      MIN_XZ, maxY, MAX_XZ, u1, v0,
      r, g, b, a, fluidLight, packedOverlay, -1, 0, 0
    );

    // East face (+X)
    addQuad(
      consumer, pose,
      MAX_XZ, maxY, MAX_XZ, u0, v0,
      MAX_XZ, MIN_Y, MAX_XZ, u0, vSide,
      MAX_XZ, MIN_Y, MIN_XZ, u1, vSide,
      MAX_XZ, maxY, MIN_XZ, u1, v0,
      r, g, b, a, fluidLight, packedOverlay, 1, 0, 0
    );
  }

  private static void addQuad(
    VertexConsumer consumer,
    PoseStack.Pose pose,
    float x0, float y0, float z0, float u0, float v0,
    float x1, float y1, float z1, float u1, float v1,
    float x2, float y2, float z2, float u2, float v2,
    float x3, float y3, float z3, float u3, float v3,
    int r, int g, int b, int a,
    int light, int overlay,
    float nx, float ny, float nz
  ) {
    consumer.addVertex(pose, x0, y0, z0).setColor(r, g, b, a).setUv(u0, v0).setOverlay(overlay).setLight(light).setNormal(pose, nx, ny, nz);
    consumer.addVertex(pose, x1, y1, z1).setColor(r, g, b, a).setUv(u1, v1).setOverlay(overlay).setLight(light).setNormal(pose, nx, ny, nz);
    consumer.addVertex(pose, x2, y2, z2).setColor(r, g, b, a).setUv(u2, v2).setOverlay(overlay).setLight(light).setNormal(pose, nx, ny, nz);
    consumer.addVertex(pose, x3, y3, z3).setColor(r, g, b, a).setUv(u3, v3).setOverlay(overlay).setLight(light).setNormal(pose, nx, ny, nz);
  }
}
