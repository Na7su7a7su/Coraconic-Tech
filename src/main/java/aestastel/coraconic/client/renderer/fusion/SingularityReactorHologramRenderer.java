/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.client.renderer.fusion;

import aestastel.coraconic.CoraconicTech;
import aestastel.coraconic.common.block.fusion.SingularityReactorControllerBlock;
import aestastel.coraconic.common.fusion.SingularityReactorStructure;
import aestastel.coraconic.common.fusion.SingularityReactorStructure.SlotKind;
import aestastel.coraconic.common.fusion.SingularityReactorStructure.StructureSlot;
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
 * 11×11×11 高能中微子奇点聚变堆客户端 3D 全息结构预览渲染器。
 *
 * <p>青色=缺失磁约束环/端口位、金色=缺失超导聚变线圈、亮黄绿=缺失相位注入炮/聚焦底座、红色=错放方块。
 */
@EventBusSubscriber(modid = CoraconicTech.MODID, value = Dist.CLIENT)
public final class SingularityReactorHologramRenderer {

  private record PreviewEntry(
    ResourceKey<Level> dimension,
    BlockPos controllerPos,
    Direction facing
  ) {}

  private static final Map<BlockPos, PreviewEntry> ACTIVE_PREVIEWS =
    new ConcurrentHashMap<>();

  private SingularityReactorHologramRenderer() {}

  public static void handleClientSync(
    aestastel.coraconic.common.network.S2CSingularityReactorSyncPayload payload
  ) {
    Minecraft mc = Minecraft.getInstance();
    Level level = mc.level;
    if (level == null) {
      return;
    }
    setPreviewState(
      level.dimension(),
      payload.pos(),
      payload.facing(),
      payload.hologramEnabled()
    );
    if (
      level.getBlockEntity(payload.pos())
        instanceof aestastel.coraconic.common.blockentity.fusion.SingularityReactorBlockEntity be
    ) {
      be.applyClientRenderSync(payload);
    }
    if (
      mc.player != null &&
      mc.player.containerMenu
        instanceof aestastel.coraconic.common.menu.SingularityReactorMenu menu &&
      (payload.containerId() == -1 ||
        menu.containerId == payload.containerId()) &&
      payload.pos().equals(menu.getBlockPos())
    ) {
      menu.applySync(payload);
    }
  }

  public static void setPreviewState(
    ResourceKey<Level> dimension,
    BlockPos controllerPos,
    Direction facing,
    boolean enabled
  ) {
    if (enabled) {
      ACTIVE_PREVIEWS.put(
        controllerPos.immutable(),
        new PreviewEntry(dimension, controllerPos.immutable(), facing)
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

    Iterator<Map.Entry<BlockPos, PreviewEntry>> it = ACTIVE_PREVIEWS.entrySet()
      .iterator();
    while (it.hasNext()) {
      PreviewEntry entry = it.next().getValue();
      if (!level.dimension().equals(entry.dimension())) {
        continue;
      }
      if (!level.isLoaded(entry.controllerPos())) {
        continue;
      }
      if (
        !(level.getBlockState(entry.controllerPos()).getBlock()
            instanceof SingularityReactorControllerBlock)
      ) {
        it.remove();
        continue;
      }

      for (StructureSlot slot : SingularityReactorStructure.slots()) {
        if (slot.kind() == SlotKind.CONTROLLER) {
          continue;
        }
        BlockPos p = slot.toWorld(entry.controllerPos(), entry.facing());
        BlockState actual = level.getBlockState(p);
        if (SingularityReactorStructure.matchesSlot(slot.kind(), actual)) {
          continue;
        }
        float r;
        float g;
        float b;
        if (!actual.isAir()) {
          r = 1.0F;
          g = 0.22F;
          b = 0.22F;
        } else if (slot.kind() == SlotKind.FUSION_COIL) {
          r = 0.95F;
          g = 0.72F;
          b = 0.22F;
        } else if (
          slot.kind() == SlotKind.PHASE_INJECTOR ||
          slot.kind() == SlotKind.FOCAL_PEDESTAL
        ) {
          r = 0.64F;
          g = 1.0F;
          b = 0.22F;
        } else {
          r = 0.30F;
          g = 0.86F;
          b = 0.96F;
        }
        LevelRenderer.renderLineBox(
          poseStack,
          lineConsumer,
          p.getX() + 0.04D,
          p.getY() + 0.04D,
          p.getZ() + 0.04D,
          p.getX() + 0.96D,
          p.getY() + 0.96D,
          p.getZ() + 0.96D,
          r,
          g,
          b,
          0.92F
        );
      }
    }

    poseStack.popPose();
    bufferSource.endBatch(RenderType.lines());
  }
}
