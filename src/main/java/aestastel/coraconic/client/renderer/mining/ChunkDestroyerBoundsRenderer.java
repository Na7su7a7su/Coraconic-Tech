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
import aestastel.coraconic.common.block.mining.ChunkDestroyerBlock;
import aestastel.coraconic.common.blockentity.mining.ChunkDestroyerBlockEntity;
import aestastel.coraconic.common.mining.active.ActiveMinerStructure;
import aestastel.coraconic.common.mining.chunk.ChunkDestroyerBounds;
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
import net.minecraft.core.GlobalPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

/**
 * 区块破坏器 3D 整区块范围世界线框渲染器（全高度区块柱 + 区块网格参考线）。
 */
@EventBusSubscriber(modid = CoraconicTech.MODID, value = Dist.CLIENT)
public final class ChunkDestroyerBoundsRenderer {

  private record CachedBounds(
    Direction facing,
    int negX,
    int posX,
    int negZ,
    int posZ
  ) {}

  private static final Map<GlobalPos, CachedBounds> VISIBLE_BOUNDS =
    new ConcurrentHashMap<>();

  private ChunkDestroyerBoundsRenderer() {}

  public static boolean isShown(
    ResourceKey<Level> dimension,
    BlockPos masterPos
  ) {
    return VISIBLE_BOUNDS.containsKey(GlobalPos.of(dimension, masterPos));
  }

  public static boolean toggle(
    ResourceKey<Level> dimension,
    BlockPos masterPos,
    Direction facing,
    int negX,
    int posX,
    int negZ,
    int posZ
  ) {
    GlobalPos key = GlobalPos.of(dimension, masterPos);
    if (VISIBLE_BOUNDS.containsKey(key)) {
      VISIBLE_BOUNDS.remove(key);
      return false;
    }
    VISIBLE_BOUNDS.put(key, new CachedBounds(facing, negX, posX, negZ, posZ));
    return true;
  }

  public static void updateIfShown(
    ResourceKey<Level> dimension,
    BlockPos masterPos,
    Direction facing,
    int negX,
    int posX,
    int negZ,
    int posZ
  ) {
    GlobalPos key = GlobalPos.of(dimension, masterPos);
    VISIBLE_BOUNDS.computeIfPresent(key, (k, old) ->
      new CachedBounds(facing, negX, posX, negZ, posZ)
    );
  }

  @SubscribeEvent
  static void onRenderLevelStage(RenderLevelStageEvent event) {
    if (
      event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES ||
      VISIBLE_BOUNDS.isEmpty()
    ) {
      return;
    }

    Minecraft mc = Minecraft.getInstance();
    Level level = mc.level;
    if (level == null) {
      return;
    }

    ResourceKey<Level> dim = level.dimension();
    Vec3 camPos = event.getCamera().getPosition();
    PoseStack poseStack = event.getPoseStack();
    MultiBufferSource.BufferSource bufferSource =
      mc.renderBuffers().bufferSource();
    VertexConsumer lineConsumer = bufferSource.getBuffer(RenderType.lines());

    poseStack.pushPose();
    poseStack.translate(-camPos.x, -camPos.y, -camPos.z);

    boolean drewAny = false;
    Iterator<Map.Entry<GlobalPos, CachedBounds>> it = VISIBLE_BOUNDS
      .entrySet()
      .iterator();
    while (it.hasNext()) {
      Map.Entry<GlobalPos, CachedBounds> entry = it.next();
      GlobalPos gp = entry.getKey();
      if (!gp.dimension().equals(dim)) {
        continue;
      }

      BlockPos masterPos = gp.pos();
      CachedBounds cached = entry.getValue();
      Direction facing = cached.facing();
      int negX = cached.negX();
      int posX = cached.posX();
      int negZ = cached.negZ();
      int posZ = cached.posZ();

      if (level.isLoaded(masterPos)) {
        if (
          !(level.getBlockState(masterPos).getBlock() instanceof
            ChunkDestroyerBlock)
        ) {
          it.remove();
          continue;
        }
        if (
          level.getBlockEntity(masterPos) instanceof
            ChunkDestroyerBlockEntity destroyer
        ) {
          facing = destroyer.getFacing();
          negX = destroyer.getNegX();
          posX = destroyer.getPosX();
          negZ = destroyer.getNegZ();
          posZ = destroyer.getPosZ();
        }
      }

      ChunkDestroyerBounds bounds = ChunkDestroyerBounds.compute(
        masterPos,
        negX,
        posX,
        negZ,
        posZ,
        level.getMinBuildHeight(),
        level.getMaxBuildHeight() - 1
      );

      AABB miningBox = new AABB(
        bounds.minBlockX(),
        bounds.minY(),
        bounds.minBlockZ(),
        bounds.maxBlockX() + 1.0D,
        bounds.maxY() + 1.0D,
        bounds.maxBlockZ() + 1.0D
      ).inflate(0.014D);
      LevelRenderer.renderLineBox(
        poseStack,
        lineConsumer,
        miningBox,
        1.00F,
        0.42F,
        0.10F,
        0.92F
      );

      int sliceY = masterPos.getY();
      for (int cx = bounds.minChunkX(); cx <= bounds.maxChunkX(); cx++) {
        for (int cz = bounds.minChunkZ(); cz <= bounds.maxChunkZ(); cz++) {
          AABB chunkCell = new AABB(
            cx << 4,
            sliceY,
            cz << 4,
            (cx << 4) + 16.0D,
            sliceY + 1.0D,
            (cz << 4) + 16.0D
          ).inflate(0.012D);
          LevelRenderer.renderLineBox(
            poseStack,
            lineConsumer,
            chunkCell,
            1.00F,
            0.70F,
            0.22F,
            0.40F
          );
        }
      }

      AABB multiblockBox = ActiveMinerStructure
        .multiblockAABB(masterPos, facing)
        .inflate(0.016D);
      LevelRenderer.renderLineBox(
        poseStack,
        lineConsumer,
        multiblockBox,
        1.00F,
        0.82F,
        0.18F,
        0.78F
      );
      drewAny = true;
    }

    if (drewAny) {
      bufferSource.endBatch(RenderType.lines());
    }
    poseStack.popPose();
  }
}
