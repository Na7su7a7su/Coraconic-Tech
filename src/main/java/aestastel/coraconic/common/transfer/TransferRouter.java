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
 * 转运传递系统的拓扑图路由解析器。
 *
 * <p>基于广度优先最大瓶颈路径搜索，从 {@code INPUT} 模式普通端子出发遍历无线邻接边：
 * <ul>
 *   <li>严格防环：仅当路径能以更大的瓶颈吞吐率到达节点且未超过 {@link #MAX_HOPS} 时继续扩展；</li>
 *   <li>严守拓扑规则：禁止跨介质类型、禁止非中继子流入无线发信子、不在普通端子/发信子后继续转发；</li>
 *   <li>区块安全：跨节点或跨区块前校验 {@code isLoaded}，绝不触发强制加载；</li>
 *   <li>支持聚合同一终点的多条路径并保留更大瓶颈速率。</li>
 * </ul>
 *
 * <p>Graph route solver for wireless transfer networks using cycle-safe
 * widest-bottleneck BFS over loaded chunks.
 */
public final class TransferRouter {

  public static final int MAX_HOPS = 64;

  private TransferRouter() {}

  private record SearchState(
    ResourceKey<Level> dimension,
    BlockPos pos,
    long pathRate,
    int hops
  ) {}

  private record EndpointKey(
    TransferRouteEndpoint.EndpointKind kind,
    ResourceKey<Level> dimension,
    BlockPos pos,
    @Nullable Direction face
  ) {}

  /**
   * 从指定输入端子出发解析当前所有可达且处于已加载区块的传输终点。
   *
   * <p>Resolves all reachable endpoints from {@code source} along loaded links.
   */
  public static List<TransferRouteEndpoint> resolveEndpoints(
    TransferTerminalBlockEntity source
  ) {
    Level rawLevel = source.getLevel();
    if (!(rawLevel instanceof ServerLevel sourceLevel)) {
      return List.of();
    }
    if (source.getMode() != TransferTerminalMode.INPUT) {
      return List.of();
    }

    TransferType type = source.getTransferType();
    long initialRate = source.getProfile().transferRate();
    MinecraftServer server = sourceLevel.getServer();

    Map<GlobalPos, Long> bestNodeRates = new HashMap<>();
    Queue<SearchState> queue = new ArrayDeque<>();
    Map<EndpointKey, TransferRouteEndpoint> endpoints = new LinkedHashMap<>();

    GlobalPos startGlobal = GlobalPos.of(
      sourceLevel.dimension(),
      source.getBlockPos()
    );
    bestNodeRates.put(startGlobal, initialRate);
    queue.add(
      new SearchState(
        sourceLevel.dimension(),
        source.getBlockPos(),
        initialRate,
        0
      )
    );

    while (!queue.isEmpty()) {
      SearchState current = queue.poll();
      GlobalPos currentKey = GlobalPos.of(current.dimension(), current.pos());
      Long recordedBest = bestNodeRates.get(currentKey);
      if (recordedBest == null || current.pathRate() < recordedBest) {
        continue;
      }
      if (current.hops() >= MAX_HOPS) {
        continue;
      }

      ServerLevel currentLevel = server.getLevel(current.dimension());
      if (currentLevel == null || !currentLevel.isLoaded(current.pos())) {
        continue;
      }
      if (
        !(currentLevel.getBlockEntity(current.pos()) instanceof
          AbstractTransferNodeBlockEntity currentNode) ||
        currentNode.getTransferType() != type
      ) {
        continue;
      }

      // 1. 扩展同一维度内的直连无线邻接节点
      for (BlockPos peerPos : currentNode.getLinkedNodes()) {
        if (!currentLevel.isLoaded(peerPos)) {
          continue;
        }
        if (
          !(currentLevel.getBlockEntity(peerPos) instanceof
            AbstractTransferNodeBlockEntity peerNode) ||
          peerNode.getTransferType() != type
        ) {
          continue;
        }
        if (
          !TransferLinkService.isTopologyPairAllowed(
            currentNode.getRole(),
            peerNode.getRole()
          )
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

        if (peerNode instanceof TransferTerminalBlockEntity peerTerminal) {
          if (peerTerminal.getMode() == TransferTerminalMode.OUTPUT) {
            recordEndpoint(
              endpoints,
              new TransferRouteEndpoint(
                TransferRouteEndpoint.EndpointKind.TERMINAL_OUTPUT,
                currentLevel.dimension(),
                peerPos.immutable(),
                null,
                edgeRate
              )
            );
          }
          // 普通端子为网络终端，不再作为中继向后继节点扩散
          continue;
        }

        if (peerNode instanceof TransferEmitterBlockEntity emitter) {
          if (currentNode.getRole() == TransferNodeRole.RELAY) {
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
          // 无线发信子仅向绑定的外部方块面发射，不向网络节点回传
          continue;
        }

        GlobalPos peerGlobal = GlobalPos.of(currentLevel.dimension(), peerPos);
        enqueueIfImproved(
          queue,
          bestNodeRates,
          peerGlobal,
          edgeRate,
          current.hops() + 1
        );
      }

      // 2. 远程转发子跨区块/跨维度频道扩展（将在 Phase 4 接入频道网络表）
      for (GlobalPos channelPeer : getLoadedChannelPeers(currentNode)) {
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
          channelPeer,
          edgeRate,
          current.hops() + 1
        );
      }
    }

    return new ArrayList<>(endpoints.values());
  }

  private static void enqueueIfImproved(
    Queue<SearchState> queue,
    Map<GlobalPos, Long> bestNodeRates,
    GlobalPos nextPos,
    long nextRate,
    int nextHops
  ) {
    Long prevBest = bestNodeRates.get(nextPos);
    if (prevBest != null && prevBest >= nextRate) {
      return;
    }
    bestNodeRates.put(nextPos, nextRate);
    queue.add(
      new SearchState(nextPos.dimension(), nextPos.pos(), nextRate, nextHops)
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
