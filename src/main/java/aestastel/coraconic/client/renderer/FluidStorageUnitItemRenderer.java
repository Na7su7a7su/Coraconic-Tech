/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.client.renderer;

import aestastel.coraconic.common.blockentity.FluidStorageUnitCreativeBlockEntity;
import aestastel.coraconic.common.item.FluidStorageUnitCreativeItem;
import aestastel.coraconic.common.item.FluidStorageUnitItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * 流体存储单元的物品自定义渲染器：先绘制内腔中的流体立方体，再绘制半透明方块外壳，
 * 使物品栏、创造模式标签页、手持与掉落状态均与放置在世界中的外观一致。
 *
 * <p>Custom item renderer for fluid storage units: renders the stored fluid
 * cuboid inside the chamber before drawing the translucent block shell so
 * items in inventories, hands, and dropped entities match their in-world look.
 */
public class FluidStorageUnitItemRenderer
  extends BlockEntityWithoutLevelRenderer {

  private static final Map<Item, BakedModel> UNWRAPPED_MODELS =
    new IdentityHashMap<>();

  public FluidStorageUnitItemRenderer() {
    super(
      Minecraft.getInstance().getBlockEntityRenderDispatcher(),
      Minecraft.getInstance().getEntityModels()
    );
  }

  /**
   * 缓存包装前的原始物品烘焙模型，以便在自定义渲染中直接复用原模型几何体。
   *
   * <p>Records the unwrapped inventory baked model for reuse during custom
   * item rendering.
   */
  public static void registerUnwrappedModel(Item item, BakedModel model) {
    UNWRAPPED_MODELS.put(item, model);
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
    FluidStack fluid = FluidStack.EMPTY;
    int capacity = 0;
    if (stack.getItem() instanceof FluidStorageUnitItem unitItem) {
      fluid = unitItem.getStoredFluid(stack);
      capacity = unitItem.getCapacity();
    } else if (stack.getItem() instanceof FluidStorageUnitCreativeItem) {
      fluid = FluidStorageUnitCreativeItem.getStoredFluid(stack);
      capacity = FluidStorageUnitCreativeBlockEntity.CAPACITY;
    }

    if (!fluid.isEmpty() && capacity > 0) {
      RenderType fluidRenderType = Sheets.translucentItemSheet();
      FluidStorageUnitRenderer.renderFluidCuboid(
        fluid,
        capacity,
        poseStack,
        bufferSource,
        fluidRenderType,
        packedLight,
        packedOverlay
      );
      if (bufferSource instanceof MultiBufferSource.BufferSource immediate) {
        immediate.endBatch(fluidRenderType);
      }
    }

    Minecraft mc = Minecraft.getInstance();
    BakedModel baseModel = UNWRAPPED_MODELS.get(stack.getItem());
    if (baseModel == null && stack.getItem() instanceof BlockItem blockItem) {
      baseModel = mc
        .getBlockRenderer()
        .getBlockModel(blockItem.getBlock().defaultBlockState());
    }
    if (baseModel == null) {
      return;
    }

    ItemRenderer itemRenderer = mc.getItemRenderer();
    for (BakedModel pass : baseModel.getRenderPasses(stack, true)) {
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
