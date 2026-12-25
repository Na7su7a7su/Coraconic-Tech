/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.blockentity.transfer;

import aestastel.coraconic.common.transfer.TransferLinkEndpoint;
import aestastel.coraconic.common.transfer.TransferNetworkManager;
import aestastel.coraconic.common.transfer.TransferNodeProfile;
import aestastel.coraconic.common.transfer.TransferNodeRef;
import aestastel.coraconic.common.transfer.TransferNodeRole;
import aestastel.coraconic.common.transfer.TransferType;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 转运传递节点方块实体的公共基类。
 *
 * <p>维护该节点建立的无向无线邻居列表、NBT 存取、拆除断连清理以及客户端同步数据。
 *
 * <p>Base block entity for all transfer relay nodes. Stores bidirectional
 * wireless link endpoints, persists them in NBT, cleans up links on removal,
 * and syncs link endpoints to the client.
 */
public abstract class AbstractTransferNodeBlockEntity extends BlockEntity {

  private static final String LINKED_NODES_TAG = "linked_nodes";
  private static final String LINKED_ENDPOINTS_TAG = "linked_endpoints";

  private final TransferNodeProfile profile;
  private final Set<TransferLinkEndpoint> linkedEndpoints =
    new LinkedHashSet<>();

  protected AbstractTransferNodeBlockEntity(
    BlockEntityType<?> type,
    BlockPos pos,
    BlockState state,
    TransferNodeProfile profile
  ) {
    super(type, pos, state);
    this.profile = profile;
  }

  public TransferNodeProfile getProfile() {
    return this.profile;
  }

  public TransferType getTransferType() {
    return this.profile.type();
  }

  public TransferNodeRole getRole() {
    return this.profile.role();
  }

  public Collection<TransferLinkEndpoint> getLinkedEndpoints() {
    return Collections.unmodifiableSet(this.linkedEndpoints);
  }

  public Collection<BlockPos> getLinkedNodes() {
    Set<BlockPos> positions = new LinkedHashSet<>();
    for (TransferLinkEndpoint ep : this.linkedEndpoints) {
      positions.add(ep.pos());
    }
    return Collections.unmodifiableSet(positions);
  }

  public int getLinkedNodeCount() {
    return this.linkedEndpoints.size();
  }

  public boolean isLinkedTo(TransferLinkEndpoint endpoint) {
    if (this.linkedEndpoints.contains(endpoint)) {
      return true;
    }
    if (endpoint.face() != null) {
      return this.linkedEndpoints.contains(
        TransferLinkEndpoint.of(endpoint.pos())
      );
    }
    return false;
  }

  public boolean isLinkedTo(BlockPos pos) {
    for (TransferLinkEndpoint ep : this.linkedEndpoints) {
      if (ep.pos().equals(pos)) {
        return true;
      }
    }
    return false;
  }

  public void addLinkEndpointInternal(TransferLinkEndpoint endpoint) {
    if (this.linkedEndpoints.add(endpoint)) {
      markSynced();
    }
  }

  public void removeLinkEndpointInternal(TransferLinkEndpoint endpoint) {
    boolean removed = this.linkedEndpoints.remove(endpoint);
    if (!removed && endpoint.face() != null) {
      removed = this.linkedEndpoints.remove(
        TransferLinkEndpoint.of(endpoint.pos())
      );
    }
    if (!removed && endpoint.face() == null) {
      removed = this.linkedEndpoints.removeIf(ep ->
        ep.pos().equals(endpoint.pos())
      );
    }
    if (removed) {
      markSynced();
    }
  }

  public void addLinkInternal(BlockPos pos) {
    addLinkEndpointInternal(TransferLinkEndpoint.of(pos));
  }

  public void removeLinkInternal(BlockPos pos) {
    removeLinkEndpointInternal(TransferLinkEndpoint.of(pos));
  }

  /**
   * 仅检查当前已加载区块中的对端节点，清理已失效或类型不匹配的悬空连线。
   *
   * <p>Prunes stale links whose target chunk is loaded and no longer contains
   * a matching transfer node. Never forces chunk loads.
   */
  public void pruneStaleLoadedLinks() {
    if (this.level == null || this.linkedEndpoints.isEmpty()) {
      return;
    }
    boolean changed = false;
    for (TransferLinkEndpoint peerEp : List.copyOf(this.linkedEndpoints)) {
      if (!this.level.isLoaded(peerEp.pos())) {
        continue;
      }
      TransferNodeRef peer = TransferNodeRef.resolve(this.level, peerEp);
      if (peer == null || peer.transferType() != getTransferType()) {
        this.linkedEndpoints.remove(peerEp);
        changed = true;
      }
    }
    if (changed) {
      markSynced();
    }
  }

  /**
   * 节点被拆除前主动断开所有已加载对端节点上的反向引用。
   *
   * <p>Removes reciprocal link references on all currently loaded peers when
   * this node is removed.
   */
  public void unlinkAllNodes() {
    if (this.level == null || this.linkedEndpoints.isEmpty()) {
      this.linkedEndpoints.clear();
      return;
    }
    TransferLinkEndpoint selfEp = TransferLinkEndpoint.of(this.worldPosition);
    for (TransferLinkEndpoint peerEp : List.copyOf(this.linkedEndpoints)) {
      if (!this.level.isLoaded(peerEp.pos())) {
        continue;
      }
      TransferNodeRef peer = TransferNodeRef.resolve(this.level, peerEp);
      if (peer != null) {
        peer.removeLinkEndpointInternal(selfEp);
      } else if (
        this.level.getBlockEntity(peerEp.pos()) instanceof
          AbstractTransferNodeBlockEntity rawPeer
      ) {
        rawPeer.removeLinkEndpointInternal(selfEp);
      }
    }
    this.linkedEndpoints.clear();
  }

  @Override
  public void onChunkUnloaded() {
    super.onChunkUnloaded();
    if (this.level != null && !this.level.isClientSide) {
      TransferNetworkManager.bumpTopologyVersion();
    }
  }

  @Override
  public void onLoad() {
    super.onLoad();
    if (this.level != null && !this.level.isClientSide) {
      TransferNetworkManager.bumpTopologyVersion();
    }
  }

  protected void markSynced() {
    setChanged();
    if (this.level != null && !this.level.isClientSide) {
      BlockState state = getBlockState();
      this.level.sendBlockUpdated(
        this.worldPosition,
        state,
        state,
        Block.UPDATE_ALL
      );
    }
  }

  @Override
  public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
    CompoundTag tag = super.getUpdateTag(registries);
    saveAdditional(tag, registries);
    return tag;
  }

  @Override
  public Packet<ClientGamePacketListener> getUpdatePacket() {
    return ClientboundBlockEntityDataPacket.create(this);
  }

  public boolean hasNonDefaultDropData() {
    return false;
  }

  @Override
  protected void collectImplicitComponents(
    DataComponentMap.Builder components
  ) {
    super.collectImplicitComponents(components);
    if (!hasNonDefaultDropData() || this.level == null) {
      return;
    }
    CompoundTag tag = new CompoundTag();
    saveAdditional(tag, this.level.registryAccess());
    // 无线节点连接与外部目标面绑定属于世界坐标拓扑，不随掉落物品迁移
    tag.remove(LINKED_NODES_TAG);
    tag.remove(LINKED_ENDPOINTS_TAG);
    tag.remove("target_faces");
    if (!tag.isEmpty()) {
      BlockEntity.addEntityType(tag, this.getType());
      components.set(DataComponents.BLOCK_ENTITY_DATA, CustomData.of(tag));
    }
  }

  @Override
  public void saveAdditional(
    CompoundTag tag,
    HolderLookup.Provider registries
  ) {
    super.saveAdditional(tag, registries);
    if (!this.linkedEndpoints.isEmpty()) {
      ListTag list = new ListTag();
      for (TransferLinkEndpoint ep : this.linkedEndpoints) {
        list.add(ep.saveToTag());
      }
      tag.put(LINKED_ENDPOINTS_TAG, list);
    }
  }

  @Override
  public void loadAdditional(
    CompoundTag tag,
    HolderLookup.Provider registries
  ) {
    super.loadAdditional(tag, registries);
    this.linkedEndpoints.clear();
    if (tag.contains(LINKED_ENDPOINTS_TAG, Tag.TAG_LIST)) {
      ListTag list = tag.getList(LINKED_ENDPOINTS_TAG, Tag.TAG_COMPOUND);
      for (int i = 0; i < list.size(); i++) {
        this.linkedEndpoints.add(
          TransferLinkEndpoint.loadFromTag(list.getCompound(i))
        );
      }
    } else if (tag.contains(LINKED_NODES_TAG, Tag.TAG_LONG_ARRAY)) {
      for (long encoded : tag.getLongArray(LINKED_NODES_TAG)) {
        this.linkedEndpoints.add(
          TransferLinkEndpoint.of(BlockPos.of(encoded))
        );
      }
    }
  }
}
