/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.client.renderer.mining;

import aestastel.coraconic.common.block.ModBlocks;
import aestastel.coraconic.common.block.mining.ChunkDestroyerBlock;
import aestastel.coraconic.common.block.mining.ChunkDestroyerPartBlock;
import aestastel.coraconic.common.mining.active.ActiveMinerStructure;
import aestastel.coraconic.common.mining.active.ActiveMinerStructure.PartDefinition;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * 区块破坏器自定义物品渲染器：完整缩放渲染 {@code 3×2×3} 18 格重型破坏器多方块。
 */
public class ChunkDestroyerItemRenderer extends BlockEntityWithoutLevelRenderer {

  private static final float MULTIBLOCK_SCALE = 0.35F;
  private static @Nullable BakedModel unwrappedMasterModel;

  public ChunkDestroyerItemRenderer() {
    super(
      Minecraft.getInstance().getBlockEntityRenderDispatcher(),
      Minecraft.getInstance().getEntityModels()
    );
  }

  public static void registerUnwrappedMasterModel(BakedModel model) {
    unwrappedMasterModel = model;
  }

  @Override
  public void renderByItem(
    ItemStack stack,
    ItemDisplayContext displayContext,
    PoseStack poseStack,
    MultiBufferSource bufferSource,
    int packedLight,
    int packedOverlay
  ) {
    Minecraft mc = Minecraft.getInstance();
    BlockRenderDispatcher blockRenderer = mc.getBlockRenderer();
    ItemRenderer itemRenderer = mc.getItemRenderer();

    BlockState masterState = ModBlocks.CHUNK_DESTROYER
      .get()
      .defaultBlockState()
      .setValue(ChunkDestroyerBlock.FACING, Direction.NORTH);
    BakedModel masterModel = blockRenderer.getBlockModel(masterState);
    if (masterModel == null) {
      masterModel = unwrappedMasterModel;
    }
    if (masterModel == null) {
      return;
    }

    BlockState partBaseState = ModBlocks.CHUNK_DESTROYER_PART
      .get()
      .defaultBlockState()
      .setValue(ChunkDestroyerPartBlock.FACING, Direction.NORTH);

    poseStack.pushPose();
    poseStack.translate(0.5F, 0.5F, 0.5F);
    poseStack.scale(MULTIBLOCK_SCALE, MULTIBLOCK_SCALE, MULTIBLOCK_SCALE);
    poseStack.translate(-0.5F, -1.0F, -1.5F);

    renderPartModel(
      itemRenderer,
      masterModel,
      stack,
      poseStack,
      bufferSource,
      packedLight,
      packedOverlay
    );

    for (PartDefinition def : ActiveMinerStructure.parts()) {
      BlockState partState = partBaseState.setValue(
        ChunkDestroyerPartBlock.PART_INDEX,
        def.index()
      );
      BakedModel partModel = blockRenderer.getBlockModel(partState);
      if (partModel == null) {
        continue;
      }
      poseStack.pushPose();
      poseStack.translate(def.localX(), def.localY(), def.localZ());
      renderPartModel(
        itemRenderer,
        partModel,
        stack,
        poseStack,
        bufferSource,
        packedLight,
        packedOverlay
      );
      poseStack.popPose();
    }

    poseStack.popPose();
  }

  private static void renderPartModel(
    ItemRenderer itemRenderer,
    BakedModel model,
    ItemStack stack,
    PoseStack poseStack,
    MultiBufferSource bufferSource,
    int packedLight,
    int packedOverlay
  ) {
    for (BakedModel pass : model.getRenderPasses(stack, true)) {
      for (RenderType renderType : pass.getRenderTypes(stack, true)) {
        VertexConsumer consumer = ItemRenderer.getFoilBufferDirect(
          bufferSource,
          renderType,
          true,
          stack.hasFoil()
        );
        itemRenderer.renderModelLists(
          pass,
          stack,
          packedLight,
          packedOverlay,
          poseStack,
          consumer
        );
      }
    }
  }
}
