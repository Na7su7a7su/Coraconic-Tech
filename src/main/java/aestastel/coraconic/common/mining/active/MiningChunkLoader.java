/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.mining.active;

import aestastel.coraconic.CoraconicTech;
import aestastel.coraconic.common.blockentity.mining.ActiveMinerBlockEntity;
import aestastel.coraconic.common.blockentity.mining.ChunkDestroyerBlockEntity;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.common.world.chunk.RegisterTicketControllersEvent;
import net.neoforged.neoforge.common.world.chunk.TicketController;
import net.neoforged.neoforge.common.world.chunk.TicketHelper;

/**
 * 主动采矿机与区块破坏器共用区块强加载控制器（基于 NeoForge {@link TicketController}）：
 * <ul>
 *   <li>机器处于挖掘/扫描活动期时，自动强制加载范围内全部区块与主核所在区块；</li>
 *   <li>机器暂停、红石阻断、完工或被拆除时立即释放所有强加载票据；</li>
 *   <li>世界重载时自动校验并清理失效的孤儿票据。</li>
 * </ul>
 */
public final class MiningChunkLoader {

  public static final TicketController TICKET_CONTROLLER = new TicketController(
    ResourceLocation.fromNamespaceAndPath(
      CoraconicTech.MODID,
      "mining_chunk_loader"
    ),
    MiningChunkLoader::validateLoadedChunks
  );

  private MiningChunkLoader() {}

  public static void registerTicketControllers(
    RegisterTicketControllersEvent event
  ) {
    event.register(TICKET_CONTROLLER);
  }

  private static void validateLoadedChunks(
    ServerLevel level,
    TicketHelper ticketHelper
  ) {
    for (BlockPos ownerPos : ticketHelper.getBlockTickets().keySet()) {
      BlockEntity be = level.getBlockEntity(ownerPos);
      boolean validOwner =
        (be instanceof ActiveMinerBlockEntity miner &&
          miner.shouldForceLoadChunks(level)) ||
        (be instanceof ChunkDestroyerBlockEntity destroyer &&
          destroyer.shouldForceLoadChunks(level));
      if (!validOwner) {
        ticketHelper.removeAllTickets(ownerPos);
      }
    }
  }

  /**
   * 同步强制加载 {@code [minChunkX..maxChunkX] × [minChunkZ..maxChunkZ]} 范围内的所有区块
   * 以及主核所在区块，并释放不再处于目标范围内的旧区块票据。
   */
  public static void syncForcedRange(
    ServerLevel level,
    BlockPos ownerPos,
    LongSet activeForcedChunks,
    int minChunkX,
    int maxChunkX,
    int minChunkZ,
    int maxChunkZ
  ) {
    int loX = Math.min(minChunkX, maxChunkX);
    int hiX = Math.max(minChunkX, maxChunkX);
    int loZ = Math.min(minChunkZ, maxChunkZ);
    int hiZ = Math.max(minChunkZ, maxChunkZ);

    int expectedCount = (hiX - loX + 1) * (hiZ - loZ + 1) + 1;
    LongSet desired = new LongOpenHashSet(expectedCount);
    desired.add(ChunkPos.asLong(ownerPos.getX() >> 4, ownerPos.getZ() >> 4));
    for (int cx = loX; cx <= hiX; cx++) {
      for (int cz = loZ; cz <= hiZ; cz++) {
        desired.add(ChunkPos.asLong(cx, cz));
      }
    }

    // 1. 释放已移出范围的旧票据
    LongIterator existingIt = activeForcedChunks.iterator();
    while (existingIt.hasNext()) {
      long chunkKey = existingIt.nextLong();
      if (!desired.contains(chunkKey)) {
        TICKET_CONTROLLER.forceChunk(
          level,
          ownerPos,
          ChunkPos.getX(chunkKey),
          ChunkPos.getZ(chunkKey),
          false,
          true
        );
        existingIt.remove();
      }
    }

    // 2. 申请新进入范围的区块票据
    LongIterator desiredIt = desired.iterator();
    while (desiredIt.hasNext()) {
      long chunkKey = desiredIt.nextLong();
      if (activeForcedChunks.add(chunkKey)) {
        TICKET_CONTROLLER.forceChunk(
          level,
          ownerPos,
          ChunkPos.getX(chunkKey),
          ChunkPos.getZ(chunkKey),
          true,
          true
        );
      }
    }
  }

  /**
   * 释放指定机器当前持有的全部区块强加载票据。
   */
  public static void releaseAll(
    ServerLevel level,
    BlockPos ownerPos,
    LongSet activeForcedChunks
  ) {
    if (activeForcedChunks.isEmpty()) {
      return;
    }
    LongIterator it = activeForcedChunks.iterator();
    while (it.hasNext()) {
      long chunkKey = it.nextLong();
      TICKET_CONTROLLER.forceChunk(
        level,
        ownerPos,
        ChunkPos.getX(chunkKey),
        ChunkPos.getZ(chunkKey),
        false,
        true
      );
    }
    activeForcedChunks.clear();
  }
}
