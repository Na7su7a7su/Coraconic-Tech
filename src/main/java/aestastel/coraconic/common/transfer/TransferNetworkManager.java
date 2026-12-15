/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.transfer;

import aestastel.coraconic.common.blockentity.transfer.TransferForwarderBlockEntity;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.concurrent.atomic.AtomicLong;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * 转运传递网络运行时拓扑版本、活跃远程转发子索引与频道协调器。
 *
 * <p>Phase 2 起追踪拓扑版本号，Phase 4 扩展已加载远程转发子的按频道运行时索引
 * 与跨区块/跨维度频道管理接口（严格只索引已加载节点，不触发强制加载）。
 *
 * <p>Runtime topology version tracker and loaded remote-forwarder channel index
 * for transfer relay networks. Never forces chunk loads.
 */
public final class TransferNetworkManager {

  private static final AtomicLong TOPOLOGY_VERSION = new AtomicLong(1L);
  private static final Map<MinecraftServer, ServerForwarderIndex> SERVER_INDICES =
    Collections.synchronizedMap(new WeakHashMap<>());

  private TransferNetworkManager() {}

  /** {@return 当前全局网络拓扑版本号} */
  public static long getTopologyVersion() {
    return TOPOLOGY_VERSION.get();
  }

  /** 递增网络拓扑版本号，通知所有输入端在下次传输时重算路由。 */
  public static void bumpTopologyVersion() {
    TOPOLOGY_VERSION.incrementAndGet();
  }

  /** 更新已加载远程转发子在频道运行时索引中的位置与频道绑定。 */
  public static void updateLoadedForwarder(
    TransferForwarderBlockEntity forwarder
  ) {
    if (!(forwarder.getLevel() instanceof ServerLevel serverLevel)) {
      return;
    }
    GlobalPos pos = GlobalPos.of(
      serverLevel.dimension(),
      forwarder.getBlockPos().immutable()
    );
    ServerForwarderIndex index = getIndex(serverLevel.getServer());
    synchronized (index) {
      index.remove(pos);
      TransferChannelKey key = forwarder.getChannelKey();
      if (key != null && !forwarder.isRemoved()) {
        index.put(pos, key);
      }
    }
  }

  /** 从频道运行时索引中注销已卸载或已拆除的远程转发子。 */
  public static void unregisterLoadedForwarder(
    TransferForwarderBlockEntity forwarder
  ) {
    if (!(forwarder.getLevel() instanceof ServerLevel serverLevel)) {
      return;
    }
    GlobalPos pos = GlobalPos.of(
      serverLevel.dimension(),
      forwarder.getBlockPos().immutable()
    );
    ServerForwarderIndex index = getIndex(serverLevel.getServer());
    synchronized (index) {
      index.remove(pos);
    }
  }

  /**
   * 查询与指定节点处于同一频道的其他已加载转发子坐标（绝不强制加载区块）。
   *
   * <p>Returns loaded peer forwarder positions sharing {@code key}, excluding
   * {@code selfPos}. Prunes any stale unloaded entries lazily without loading
   * chunks.
   */
  public static List<GlobalPos> getLoadedChannelPeers(
    MinecraftServer server,
    @Nullable GlobalPos selfPos,
    @Nullable TransferChannelKey key
  ) {
    if (server == null || key == null) {
      return List.of();
    }
    List<GlobalPos> candidates;
    ServerForwarderIndex index = getIndex(server);
    synchronized (index) {
      Set<GlobalPos> set = index.byChannel.get(key);
      if (set == null || set.isEmpty()) {
        return List.of();
      }
      candidates = List.copyOf(set);
    }

    List<GlobalPos> active = new ArrayList<>(candidates.size());
    for (GlobalPos candidate : candidates) {
      ServerLevel peerLevel = server.getLevel(candidate.dimension());
      if (peerLevel == null || !peerLevel.isLoaded(candidate.pos())) {
        synchronized (index) {
          index.remove(candidate);
        }
        continue;
      }
      if (
        !(peerLevel.getBlockEntity(candidate.pos()) instanceof
          TransferForwarderBlockEntity peerForwarder) ||
        !Objects.equals(peerForwarder.getChannelKey(), key)
      ) {
        synchronized (index) {
          index.remove(candidate);
        }
        continue;
      }
      if (!candidate.equals(selfPos)) {
        active.add(candidate);
      }
    }
    return active;
  }

  /** {@return 当前已加载并绑定到该频道的转发子总数（不含未加载区块）} */
  public static int countLoadedPeers(
    MinecraftServer server,
    @Nullable TransferChannelKey key
  ) {
    if (server == null || key == null) {
      return 0;
    }
    return getLoadedChannelPeers(server, null, key).size();
  }

  /** 列出玩家与指定介质类型可见的全部频道。 */
  public static List<TransferChannelKey> listVisibleChannels(
    MinecraftServer server,
    TransferType type,
    UUID playerId
  ) {
    return TransferNetworkSavedData.get(server).listVisibleChannels(
      type,
      playerId
    );
  }

  /**
   * 为转发子创建（若不存在）并绑定频道，强制按玩家 UUID 校验私有频道归属。
   *
   * @return 若成功创建/绑定返回绑定后的 {@link TransferChannelKey}，否则返回 {@code null}
   */
  @Nullable
  public static TransferChannelKey createAndBindChannel(
    TransferForwarderBlockEntity forwarder,
    UUID playerId,
    TransferChannelScope scope,
    String rawName
  ) {
    if (!(forwarder.getLevel() instanceof ServerLevel serverLevel)) {
      return null;
    }
    TransferChannelKey key = TransferChannelKey.create(
      forwarder.getTransferType(),
      scope,
      scope == TransferChannelScope.PRIVATE ? playerId : null,
      rawName
    );
    if (key == null) {
      return null;
    }
    TransferNetworkSavedData.get(serverLevel.getServer()).ensureChannel(key);
    forwarder.setChannelKey(key);
    return key;
  }

  /**
   * 将转发子绑定至已存在的可见频道（用于列表点击选中），服务端校验存在性与权限。
   */
  public static boolean selectAndBindExistingChannel(
    TransferForwarderBlockEntity forwarder,
    UUID playerId,
    TransferChannelScope scope,
    String rawName
  ) {
    if (!(forwarder.getLevel() instanceof ServerLevel serverLevel)) {
      return false;
    }
    TransferChannelKey key = TransferChannelKey.create(
      forwarder.getTransferType(),
      scope,
      scope == TransferChannelScope.PRIVATE ? playerId : null,
      rawName
    );
    if (key == null || !key.canModify(playerId)) {
      return false;
    }
    TransferNetworkSavedData data = TransferNetworkSavedData.get(
      serverLevel.getServer()
    );
    if (!data.contains(key)) {
      return false;
    }
    forwarder.setChannelKey(key);
    return true;
  }

  /** 解除转发子当前绑定的频道。 */
  public static boolean unbindForwarder(TransferForwarderBlockEntity forwarder) {
    if (forwarder.getChannelKey() == null) {
      return false;
    }
    forwarder.setChannelKey(null);
    return true;
  }

  /**
   * 删除频道并立即解绑所有当前已加载的关联转发子（未加载节点将在加载时自动清理）。
   */
  public static boolean deleteChannel(
    MinecraftServer server,
    UUID playerId,
    TransferType type,
    TransferChannelScope scope,
    String rawName
  ) {
    TransferChannelKey key = TransferChannelKey.create(
      type,
      scope,
      scope == TransferChannelScope.PRIVATE ? playerId : null,
      rawName
    );
    if (key == null || !key.canModify(playerId)) {
      return false;
    }
    TransferNetworkSavedData data = TransferNetworkSavedData.get(server);
    if (!data.removeChannel(key)) {
      return false;
    }

    // 仅解绑当前已加载节点，绝不强制加载未加载区块
    for (GlobalPos loadedPos : getLoadedChannelPeers(server, null, key)) {
      ServerLevel peerLevel = server.getLevel(loadedPos.dimension());
      if (
        peerLevel != null &&
        peerLevel.isLoaded(loadedPos.pos()) &&
        peerLevel.getBlockEntity(loadedPos.pos()) instanceof
          TransferForwarderBlockEntity peerForwarder &&
        Objects.equals(peerForwarder.getChannelKey(), key)
      ) {
        peerForwarder.setChannelKey(null);
      }
    }
    bumpTopologyVersion();
    return true;
  }

  private static ServerForwarderIndex getIndex(MinecraftServer server) {
    return SERVER_INDICES.computeIfAbsent(
      server,
      ignored -> new ServerForwarderIndex()
    );
  }

  private static final class ServerForwarderIndex {

    private final Map<TransferChannelKey, Set<GlobalPos>> byChannel =
      new HashMap<>();
    private final Map<GlobalPos, TransferChannelKey> byPos = new HashMap<>();

    private void put(GlobalPos pos, TransferChannelKey key) {
      this.byPos.put(pos, key);
      this.byChannel
        .computeIfAbsent(key, ignored -> new LinkedHashSet<>())
        .add(pos);
    }

    private void remove(GlobalPos pos) {
      TransferChannelKey existing = this.byPos.remove(pos);
      if (existing == null) {
        return;
      }
      Set<GlobalPos> peers = this.byChannel.get(existing);
      if (peers != null) {
        peers.remove(pos);
        if (peers.isEmpty()) {
          this.byChannel.remove(existing);
        }
      }
    }
  }
}
