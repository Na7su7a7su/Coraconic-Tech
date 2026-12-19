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
import aestastel.coraconic.common.block.mining.ActiveMinerBlock;
import aestastel.coraconic.common.block.mining.ActiveMinerPartBlock;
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
 * 主动采矿机物品渲染器：将 {@code 3×2×3}（1 个主核 + 17 个结构部件）完整多方块
 * 等比例缩放并居中绘制于物品栏、创造栏、手持、掉落物与展示框中。
 *
 * <p>Custom item renderer for the Active Miner: renders the full 3×2×3
 * 18-part multiblock assembly scaled and centered inside inventory slots,
 * hands, ground drops, and item frames.
 */
public class ActiveMinerItemRenderer extends BlockEntityWithoutLevelRenderer {

  private static final float MULTIBLOCK_SCALE = 0.35F;
  private static @Nullable BakedModel unwrappedMasterModel;

  public ActiveMinerItemRenderer() {
    super(
      Minecraft.getInstance().getBlockEntityRenderDispatcher(),
      Minecraft.getInstance().getEntityModels()
    );
  }

  /**
   * 缓存包装前的原始主核物品烘焙模型，避免回退时发生自递归调用。
   */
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

    BlockState masterState = ModBlocks.ACTIVE_MINER
      .get()
      .defaultBlockState()
      .setValue(ActiveMinerBlock.FACING, Direction.NORTH);
    BakedModel masterModel = blockRenderer.getBlockModel(masterState);
    if (masterModel == null) {
      masterModel = unwrappedMasterModel;
    }
    if (masterModel == null) {
      return;
    }

    BlockState partBaseState = ModBlocks.ACTIVE_MINER_PART
      .get()
      .defaultBlockState()
      .setValue(ActiveMinerPartBlock.FACING, Direction.NORTH);

    // 局部坐标范围为 x ∈ [0,1]±1 -> [-1,2]，y ∈ [0,2]，z ∈ [0,3]；
    // 平移 (-0.5, -1.0, -1.5) 使 3×2×3 整体几何中心落在原点后等比缩放再还原至 (0.5, 0.5, 0.5)。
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
        ActiveMinerPartBlock.PART_INDEX,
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
