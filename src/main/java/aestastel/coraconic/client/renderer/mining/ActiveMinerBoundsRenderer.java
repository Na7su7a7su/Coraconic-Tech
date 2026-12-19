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
import aestastel.coraconic.common.block.mining.ActiveMinerBlock;
import aestastel.coraconic.common.blockentity.mining.ActiveMinerBlockEntity;
import aestastel.coraconic.common.mining.active.ActiveMinerStructure;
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
 * 主动采矿机 3D 采矿范围世界线框渲染器（由 GUI「显示范围」开关控制）。
 */
@EventBusSubscriber(modid = CoraconicTech.MODID, value = Dist.CLIENT)
public final class ActiveMinerBoundsRenderer {

  private record CachedBounds(
    Direction facing,
    int radius,
    int minY,
    int maxY
  ) {}

  private static final Map<GlobalPos, CachedBounds> VISIBLE_BOUNDS =
    new ConcurrentHashMap<>();

  private ActiveMinerBoundsRenderer() {}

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
    int radius,
    int minY,
    int maxY
  ) {
    GlobalPos key = GlobalPos.of(dimension, masterPos);
    if (VISIBLE_BOUNDS.containsKey(key)) {
      VISIBLE_BOUNDS.remove(key);
      return false;
    }
    VISIBLE_BOUNDS.put(key, new CachedBounds(facing, radius, minY, maxY));
    return true;
  }

  public static void updateIfShown(
    ResourceKey<Level> dimension,
    BlockPos masterPos,
    Direction facing,
    int radius,
    int minY,
    int maxY
  ) {
    GlobalPos key = GlobalPos.of(dimension, masterPos);
    VISIBLE_BOUNDS.computeIfPresent(key, (k, old) ->
      new CachedBounds(facing, radius, minY, maxY)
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
      int radius = cached.radius();
      int minY = cached.minY();
      int maxY = cached.maxY();

      if (level.isLoaded(masterPos)) {
        if (
          !(level.getBlockState(masterPos).getBlock() instanceof ActiveMinerBlock)
        ) {
          it.remove();
          continue;
        }
        if (
          level.getBlockEntity(masterPos) instanceof ActiveMinerBlockEntity miner
        ) {
          facing = miner.getFacing();
          radius = miner.getRadius();
          minY = miner.getMinY();
          maxY = miner.getMaxY();
        }
      }

      BlockPos center = ActiveMinerStructure.structureCenter(masterPos, facing);
      AABB miningBox = new AABB(
        center.getX() - radius,
        minY,
        center.getZ() - radius,
        center.getX() + radius + 1.0D,
        maxY + 1.0D,
        center.getZ() + radius + 1.0D
      ).inflate(0.012D);

      LevelRenderer.renderLineBox(
        poseStack,
        lineConsumer,
        miningBox,
        0.22F,
        0.88F,
        1.00F,
        0.88F
      );

      // 在机架核心 Y 层追加一条参考框，便于从深处或高处对照矿机水平中心
      AABB midSlice = new AABB(
        center.getX() - radius,
        center.getY(),
        center.getZ() - radius,
        center.getX() + radius + 1.0D,
        center.getY() + 1.0D,
        center.getZ() + radius + 1.0D
      ).inflate(0.014D);
      LevelRenderer.renderLineBox(
        poseStack,
        lineConsumer,
        midSlice,
        0.22F,
        0.88F,
        1.00F,
        0.38F
      );

      AABB multiblockBox = ActiveMinerStructure
        .multiblockAABB(masterPos, facing)
        .inflate(0.016D);
      LevelRenderer.renderLineBox(
        poseStack,
        lineConsumer,
        multiblockBox,
        0.33F,
        0.98F,
        0.05F,
        0.75F
      );
      drewAny = true;
    }

    if (drewAny) {
      bufferSource.endBatch(RenderType.lines());
    }
    poseStack.popPose();
  }
}
