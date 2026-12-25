/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.transfer;

import aestastel.coraconic.common.blockentity.transfer.AbstractTransferNodeBlockEntity;
import aestastel.coraconic.common.blockentity.transfer.TransferEmitterBlockEntity;
import aestastel.coraconic.common.blockentity.transfer.TransferTerminalBlockEntity;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/**
 * 转运传递系统的拓扑图路由解析器（支持多面普通端子按具体朝向独立路由）。
 */
public final class TransferRouter {

  public static final int MAX_HOPS = 64;

  private TransferRouter() {}

  private record NodeVisitKey(
    ResourceKey<Level> dimension,
    TransferLinkEndpoint endpoint
  ) {}

  private record SearchState(
    ResourceKey<Level> dimension,
    TransferLinkEndpoint endpoint,
    long pathRate,
    int hops
  ) {}

  private record EndpointKey(
    TransferRouteEndpoint.EndpointKind kind,
    ResourceKey<Level> dimension,
    BlockPos pos,
    @Nullable Direction face
  ) {}

  public static List<TransferRouteEndpoint> resolveEndpoints(
    TransferTerminalBlockEntity source
  ) {
    TransferTerminalPart primary = source.getPrimaryTerminal();
    return primary != null ? resolveEndpoints(primary) : List.of();
  }

  /**
   * 从指定输入端子部件出发解析当前所有可达且处于已加载区块的传输终点。
   */
  public static List<TransferRouteEndpoint> resolveEndpoints(
    TransferTerminalPart source
  ) {
    Level rawLevel = source.getOwner().getLevel();
    if (!(rawLevel instanceof ServerLevel sourceLevel)) {
      return List.of();
    }
    if (source.getMode() != TransferTerminalMode.INPUT) {
      return List.of();
    }

    TransferType type = source.getTransferType();
    long initialRate = source.getProfile().transferRate();
    MinecraftServer server = sourceLevel.getServer();

    Map<NodeVisitKey, Long> bestNodeRates = new HashMap<>();
    Queue<SearchState> queue = new ArrayDeque<>();
    Map<EndpointKey, TransferRouteEndpoint> endpoints = new LinkedHashMap<>();

    TransferLinkEndpoint startEp = source.getEndpoint();
    NodeVisitKey startKey = new NodeVisitKey(sourceLevel.dimension(), startEp);
    bestNodeRates.put(startKey, initialRate);
    queue.add(
      new SearchState(sourceLevel.dimension(), startEp, initialRate, 0)
    );

    while (!queue.isEmpty()) {
      SearchState current = queue.poll();
      NodeVisitKey currentKey = new NodeVisitKey(
        current.dimension(),
        current.endpoint()
      );
      Long recordedBest = bestNodeRates.get(currentKey);
      if (recordedBest == null || current.pathRate() < recordedBest) {
        continue;
      }
      if (current.hops() >= MAX_HOPS) {
        continue;
      }

      ServerLevel currentLevel = server.getLevel(current.dimension());
      if (
        currentLevel == null ||
        !currentLevel.isLoaded(current.endpoint().pos())
      ) {
        continue;
      }
      TransferNodeRef currentRef = TransferNodeRef.resolve(
        currentLevel,
        current.endpoint()
      );
      if (currentRef == null || currentRef.transferType() != type) {
        continue;
      }

      // 1. 扩展同一维度内的直连无线邻接节点（支持同格不同面端子）
      for (TransferLinkEndpoint peerEp : currentRef.getLinkedEndpoints()) {
        if (!currentLevel.isLoaded(peerEp.pos())) {
          continue;
        }
        TransferNodeRef peerRef = TransferNodeRef.resolve(currentLevel, peerEp);
        if (peerRef == null || peerRef.transferType() != type) {
          continue;
        }
        if (
          !TransferLinkService.isTopologyPairAllowed(
            currentRef.role(),
            peerRef.role()
          )
        ) {
          continue;
        }

        long edgeRate = Math.min(
          current.pathRate(),
          peerRef.profile().transferRate()
        );
        if (edgeRate <= 0L) {
          continue;
        }

        TransferTerminalPart peerPart = peerRef.terminalPart();
        if (peerPart != null) {
          if (
            peerPart.getMode() == TransferTerminalMode.OUTPUT &&
            !peerRef.endpoint().equals(startEp)
          ) {
            recordEndpoint(
              endpoints,
              new TransferRouteEndpoint(
                TransferRouteEndpoint.EndpointKind.TERMINAL_OUTPUT,
                currentLevel.dimension(),
                peerRef.pos().immutable(),
                peerPart.getFacing(),
                edgeRate
              )
            );
          }
          // 普通端子为网络终端，不再作为中继向后继节点扩散
          continue;
        }

        if (peerRef.blockEntity() instanceof TransferEmitterBlockEntity emitter) {
          if (currentRef.role() == TransferNodeRole.RELAY) {
            for (TransferTargetFace targetFace : emitter.getTargetFaces()) {
              if (!currentLevel.isLoaded(targetFace.pos())) {
                continue;
              }
              recordEndpoint(
                endpoints,
                new TransferRouteEndpoint(
                  TransferRouteEndpoint.EndpointKind.EMITTER_TARGET,
                  currentLevel.dimension(),
                  targetFace.pos().immutable(),
                  targetFace.face(),
                  edgeRate
                )
              );
            }
          }
          continue;
        }

        enqueueIfImproved(
          queue,
          bestNodeRates,
          new NodeVisitKey(currentLevel.dimension(), peerRef.endpoint()),
          edgeRate,
          current.hops() + 1
        );
      }

      // 2. 远程转发子跨区块/跨维度频道扩展
      for (GlobalPos channelPeer : getLoadedChannelPeers(
        currentRef.blockEntity()
      )) {
        ServerLevel peerLevel = server.getLevel(channelPeer.dimension());
        if (
          peerLevel == null ||
          !peerLevel.isLoaded(channelPeer.pos()) ||
          !(peerLevel.getBlockEntity(channelPeer.pos()) instanceof
            AbstractTransferNodeBlockEntity peerNode) ||
          peerNode.getTransferType() != type
        ) {
          continue;
        }
        long edgeRate = Math.min(
          current.pathRate(),
          peerNode.getProfile().transferRate()
        );
        if (edgeRate <= 0L) {
          continue;
        }
        enqueueIfImproved(
          queue,
          bestNodeRates,
          new NodeVisitKey(
            channelPeer.dimension(),
            TransferLinkEndpoint.of(channelPeer.pos())
          ),
          edgeRate,
          current.hops() + 1
        );
      }
    }

    return new ArrayList<>(endpoints.values());
  }

  private static void enqueueIfImproved(
    Queue<SearchState> queue,
    Map<NodeVisitKey, Long> bestNodeRates,
    NodeVisitKey nextKey,
    long nextRate,
    int nextHops
  ) {
    Long prevBest = bestNodeRates.get(nextKey);
    if (prevBest != null && prevBest >= nextRate) {
      return;
    }
    bestNodeRates.put(nextKey, nextRate);
    queue.add(
      new SearchState(
        nextKey.dimension(),
        nextKey.endpoint(),
        nextRate,
        nextHops
      )
    );
  }

  private static void recordEndpoint(
    Map<EndpointKey, TransferRouteEndpoint> endpoints,
    TransferRouteEndpoint candidate
  ) {
    EndpointKey key = new EndpointKey(
      candidate.kind(),
      candidate.dimension(),
      candidate.targetPos(),
      candidate.targetFace()
    );
    TransferRouteEndpoint existing = endpoints.get(key);
    if (
      existing == null || candidate.bottleneckRate() > existing.bottleneckRate()
    ) {
      endpoints.put(key, candidate);
    }
  }

  private static Collection<GlobalPos> getLoadedChannelPeers(
    AbstractTransferNodeBlockEntity node
  ) {
    if (
      node instanceof
        aestastel.coraconic.common.blockentity.transfer.TransferForwarderBlockEntity forwarder &&
      forwarder.getLevel() instanceof ServerLevel serverLevel &&
      forwarder.getChannelKey() != null
    ) {
      return TransferNetworkManager.getLoadedChannelPeers(
        serverLevel.getServer(),
        GlobalPos.of(serverLevel.dimension(), forwarder.getBlockPos()),
        forwarder.getChannelKey()
      );
    }
    return List.of();
  }
}
