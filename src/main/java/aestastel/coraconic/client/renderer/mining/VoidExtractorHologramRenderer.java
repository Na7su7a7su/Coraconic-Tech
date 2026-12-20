/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.client.renderer.mining;

import aestastel.coraconic.CoraconicTech;
import aestastel.coraconic.common.block.mining.VoidExtractorCoreBlock;
import aestastel.coraconic.common.block.mining.VoidExtractorModuleBlock;
import aestastel.coraconic.common.block.multiblock.MultiblockBlankPortBlock;
import aestastel.coraconic.common.block.multiblock.MultiblockPortBlock;
import aestastel.coraconic.common.mining.voidextractor.VoidExtractorProfile;
import aestastel.coraconic.common.mining.voidextractor.VoidExtractorStructurePattern;
import aestastel.coraconic.common.mining.voidextractor.VoidExtractorStructurePattern.PatternSlot;
import aestastel.coraconic.common.mining.voidextractor.VoidExtractorValidator;
import aestastel.coraconic.common.multiblock.MultiblockPortType;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

/**
 * 虚空提矿机客户端全息搭建预览渲染器。
 *
 * <p>开启预览后，在世界中为缺失或错放的结构位置渲染高辨识度线框：
 * 青色=框架位、金色=模块位、绿色=端口位、红色=错放/阻挡方块。
 */
@EventBusSubscriber(modid = CoraconicTech.MODID, value = Dist.CLIENT)
public final class VoidExtractorHologramRenderer {

  private record PreviewEntry(
    ResourceKey<Level> dimension,
    BlockPos corePos,
    VoidExtractorProfile profile
  ) {}

  private static final Map<BlockPos, PreviewEntry> ACTIVE_PREVIEWS =
    new ConcurrentHashMap<>();

  private VoidExtractorHologramRenderer() {}

  public static void setPreviewState(
    ResourceKey<Level> dimension,
    BlockPos corePos,
    VoidExtractorProfile profile,
    boolean enabled
  ) {
    if (enabled) {
      ACTIVE_PREVIEWS.put(
        corePos.immutable(),
        new PreviewEntry(dimension, corePos.immutable(), profile)
      );
    } else {
      ACTIVE_PREVIEWS.remove(corePos);
    }
  }

  @SubscribeEvent
  public static void onRenderLevelStage(RenderLevelStageEvent event) {
    if (
      event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS ||
      ACTIVE_PREVIEWS.isEmpty()
    ) {
      return;
    }
    Minecraft mc = Minecraft.getInstance();
    Level level = mc.level;
    if (level == null) {
      ACTIVE_PREVIEWS.clear();
      return;
    }

    PoseStack poseStack = event.getPoseStack();
    Vec3 cam = event.getCamera().getPosition();
    MultiBufferSource.BufferSource bufferSource = mc
      .renderBuffers()
      .bufferSource();
    VertexConsumer lineConsumer = bufferSource.getBuffer(RenderType.lines());

    poseStack.pushPose();
    poseStack.translate(-cam.x, -cam.y, -cam.z);

    Iterator<Map.Entry<BlockPos, PreviewEntry>> it = ACTIVE_PREVIEWS
      .entrySet()
      .iterator();
    while (it.hasNext()) {
      PreviewEntry entry = it.next().getValue();
      if (!entry.dimension().equals(level.dimension())) {
        continue;
      }
      if (
        !level.isLoaded(entry.corePos()) ||
        !(level.getBlockState(entry.corePos()).getBlock()
          instanceof VoidExtractorCoreBlock)
      ) {
        it.remove();
        continue;
      }

      for (PatternSlot slot : VoidExtractorStructurePattern.slotsFor(
        entry.profile()
      )) {
        BlockPos pos = entry.corePos().offset(slot.offset());
        BlockState state = level.getBlockState(pos);
        float r;
        float g;
        float b;
        switch (slot.kind()) {
          case CORE -> {
            continue;
          }
          case FOCUS_CHANNEL -> {
            if (!VoidExtractorValidator.isBeamBlocker(level, pos, state)) {
              continue;
            }
            r = 1.0F;
            g = 0.2F;
            b = 0.2F;
          }
          case FRAME -> {
            if (VoidExtractorValidator.isCompatibleFrame(state, entry.profile())) {
              continue;
            }
            boolean wrongBlock = !state.isAir();
            r = wrongBlock ? 1.0F : 0.33F;
            g = wrongBlock ? 0.2F : 0.85F;
            b = wrongBlock ? 0.2F : 0.95F;
          }
          case MODULE_SLOT -> {
            if (
              state.getBlock() instanceof VoidExtractorModuleBlock ||
              VoidExtractorValidator.isCompatibleFrame(state, entry.profile())
            ) {
              continue;
            }
            boolean wrongBlock = !state.isAir();
            r = wrongBlock ? 1.0F : 0.95F;
            g = wrongBlock ? 0.2F : 0.72F;
            b = wrongBlock ? 0.2F : 0.22F;
          }
          case PORT_SLOT -> {
            if (
              (state.getBlock() instanceof MultiblockPortBlock portBlock &&
                (portBlock.getPortType() == MultiblockPortType.ENERGY_INPUT ||
                  portBlock.getPortType() == MultiblockPortType.ITEM_OUTPUT)) ||
              state.getBlock() instanceof MultiblockBlankPortBlock ||
              VoidExtractorValidator.isCompatibleFrame(state, entry.profile())
            ) {
              continue;
            }
            boolean wrongBlock = !state.isAir();
            r = wrongBlock ? 1.0F : 0.35F;
            g = wrongBlock ? 0.2F : 0.95F;
            b = wrongBlock ? 0.2F : 0.42F;
          }
          default -> {
            continue;
          }
        }
        LevelRenderer.renderLineBox(
          poseStack,
          lineConsumer,
          pos.getX() + 0.04D,
          pos.getY() + 0.04D,
          pos.getZ() + 0.04D,
          pos.getX() + 0.96D,
          pos.getY() + 0.96D,
          pos.getZ() + 0.96D,
          r,
          g,
          b,
          0.85F
        );
      }
    }

    poseStack.popPose();
    bufferSource.endBatch(RenderType.lines());
  }
}
