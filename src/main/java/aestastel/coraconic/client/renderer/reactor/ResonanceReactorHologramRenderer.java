/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.client.renderer.reactor;

import aestastel.coraconic.CoraconicTech;
import aestastel.coraconic.common.block.multiblock.MultiblockPortBlock;
import aestastel.coraconic.common.block.reactor.ReactorControlRodBlock;
import aestastel.coraconic.common.block.reactor.ReactorFuelRodBlock;
import aestastel.coraconic.common.block.reactor.ResonanceReactorControllerBlock;
import aestastel.coraconic.common.reactor.ResonanceReactorStructure;
import aestastel.coraconic.common.reactor.ResonanceReactorStructure.ReactorBounds;
import aestastel.coraconic.common.reactor.ResonanceReactorStructure.SlotKind;
import aestastel.coraconic.common.reactor.ResonanceReactorStructure.StructureSlot;
import aestastel.coraconic.common.reactor.ResonanceReactorValidator;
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
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

/**
 * 5×5×5 共振热核反应堆客户端全息结构预览渲染器。
 *
 * <p>青色=缺失外壳框线、黄色=墙面/顶盖开放区、红色=错放或不支持的方块。
 */
@EventBusSubscriber(modid = CoraconicTech.MODID, value = Dist.CLIENT)
public final class ResonanceReactorHologramRenderer {

  private record PreviewEntry(
    ResourceKey<Level> dimension,
    BlockPos controllerPos,
    Direction facing,
    ReactorBounds bounds
  ) {}

  private static final Map<BlockPos, PreviewEntry> ACTIVE_PREVIEWS =
    new ConcurrentHashMap<>();

  private ResonanceReactorHologramRenderer() {}

  public static void setPreviewState(
    ResourceKey<Level> dimension,
    BlockPos controllerPos,
    Direction facing,
    boolean enabled
  ) {
    setPreviewState(
      dimension,
      controllerPos,
      facing,
      ResonanceReactorStructure.STANDARD_BOUNDS,
      enabled
    );
  }

  public static void setPreviewState(
    ResourceKey<Level> dimension,
    BlockPos controllerPos,
    Direction facing,
    ReactorBounds bounds,
    boolean enabled
  ) {
    if (enabled) {
      ACTIVE_PREVIEWS.put(
        controllerPos.immutable(),
        new PreviewEntry(dimension, controllerPos.immutable(), facing, bounds)
      );
    } else {
      ACTIVE_PREVIEWS.remove(controllerPos);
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
        !level.isLoaded(entry.controllerPos()) ||
        !(level.getBlockState(entry.controllerPos()).getBlock()
          instanceof ResonanceReactorControllerBlock)
      ) {
        it.remove();
        continue;
      }

      for (StructureSlot slot : ResonanceReactorStructure.slotsFor(
        entry.facing(),
        entry.bounds()
      )) {
        if (
          slot.kind() == SlotKind.CONTROLLER ||
          slot.kind() == SlotKind.CORE_INTERIOR
        ) {
          continue;
        }
        BlockPos pos = entry.controllerPos().offset(slot.offset());
        BlockState state = level.getBlockState(pos);
        float r;
        float g;
        float b;

        if (slot.kind() == SlotKind.EDGE_CASING) {
          if (ResonanceReactorValidator.isCasing(state)) {
            continue;
          }
          boolean wrong = !state.isAir();
          r = wrong ? 1.0F : 0.33F;
          g = wrong ? 0.2F : 0.85F;
          b = wrong ? 0.2F : 0.95F;
        } else {
          boolean validWall =
            ResonanceReactorValidator.isWallDecorative(state) ||
            (state.getBlock() instanceof MultiblockPortBlock port &&
              ResonanceReactorValidator.isSupportedPortType(
                port.getPortType()
              ));
          boolean validTopControl =
            slot.kind() == SlotKind.TOP_CAP &&
            state.getBlock() instanceof ReactorControlRodBlock &&
            level.getBlockState(pos.below()).getBlock() instanceof ReactorFuelRodBlock;
          if (validWall || validTopControl) {
            continue;
          }
          boolean wrong = !state.isAir();
          r = wrong ? 1.0F : 0.95F;
          g = wrong ? 0.2F : 0.72F;
          b = wrong ? 0.2F : 0.22F;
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
          0.75F
        );
      }
    }

    poseStack.popPose();
    bufferSource.endBatch(RenderType.lines());
  }
}
