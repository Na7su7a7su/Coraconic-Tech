/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.menu;

import aestastel.coraconic.common.block.transfer.TransferForwarderBlock;
import aestastel.coraconic.common.blockentity.transfer.TransferForwarderBlockEntity;
import aestastel.coraconic.common.network.TransferForwarderSyncPayload;
import aestastel.coraconic.common.transfer.TransferChannelKey;
import aestastel.coraconic.common.transfer.TransferNetworkManager;
import aestastel.coraconic.common.transfer.TransferType;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * 远程转发子频道管理菜单（无玩家背包槽，同步当前绑定频道、已加载同频节点数与可见频道列表）。
 *
 * <p>Container menu for {@link TransferForwarderBlockEntity} channel binding,
 * creation, deletion, and live loaded-peer synchronization.
 */
public class TransferForwarderMenu extends AbstractContainerMenu {

  private final Level level;
  private final BlockPos blockPos;
  private final TransferType transferType;
  @Nullable
  private final TransferForwarderBlockEntity blockEntity;
  private final Player player;

  @Nullable
  private TransferChannelKey boundChannel;
  private boolean boundToOtherPrivate;
  private int loadedPeerCount;
  private final List<TransferChannelKey> visibleChannels = new ArrayList<>();
  @Nullable
  private Runnable syncListener;
  private long lastSyncedTopologyVersion = -1L;

  public TransferForwarderMenu(
    int containerId,
    Inventory playerInventory,
    TransferForwarderBlockEntity blockEntity
  ) {
    super(ModMenuType.TRANSFER_FORWARDER.get(), containerId);
    this.player = playerInventory.player;
    this.level = blockEntity.getLevel() != null
      ? blockEntity.getLevel()
      : this.player.level();
    this.blockPos = blockEntity.getBlockPos();
    this.transferType = blockEntity.getTransferType();
    this.blockEntity = blockEntity;
    refreshFromServerBlockEntity();
  }

  private TransferForwarderMenu(
    int containerId,
    Inventory playerInventory,
    BlockPos pos,
    TransferType transferType,
    @Nullable TransferChannelKey boundChannel,
    boolean boundToOtherPrivate,
    int loadedPeerCount,
    List<TransferChannelKey> visibleChannels
  ) {
    super(ModMenuType.TRANSFER_FORWARDER.get(), containerId);
    this.player = playerInventory.player;
    this.level = this.player.level();
    this.blockPos = pos;
    this.transferType = transferType;
    this.blockEntity =
      this.level.getBlockEntity(pos) instanceof
        TransferForwarderBlockEntity forwarder
        ? forwarder
        : null;
    this.boundChannel = boundChannel;
    this.boundToOtherPrivate = boundToOtherPrivate;
    this.loadedPeerCount = loadedPeerCount;
    this.visibleChannels.addAll(visibleChannels);
  }

  public static void writeOpenData(
    RegistryFriendlyByteBuf buf,
    TransferForwarderBlockEntity forwarder,
    ServerPlayer player
  ) {
    TransferForwarderSyncPayload snapshot =
      TransferForwarderSyncPayload.fromServer(0, player, forwarder);
    buf.writeBlockPos(forwarder.getBlockPos());
    buf.writeVarInt(forwarder.getTransferType().ordinal());
    buf.writeBoolean(snapshot.boundToOtherPrivate());
    buf.writeBoolean(snapshot.boundChannel() != null);
    if (snapshot.boundChannel() != null) {
      TransferChannelKey.STREAM_CODEC.encode(buf, snapshot.boundChannel());
    }
    buf.writeVarInt(snapshot.loadedPeerCount());
    buf.writeVarInt(snapshot.visibleChannels().size());
    for (TransferChannelKey key : snapshot.visibleChannels()) {
      TransferChannelKey.STREAM_CODEC.encode(buf, key);
    }
  }

  public static TransferForwarderMenu fromNetwork(
    int containerId,
    Inventory playerInventory,
    RegistryFriendlyByteBuf buf
  ) {
    BlockPos pos = buf.readBlockPos();
    int typeOrd = buf.readVarInt();
    TransferType[] types = TransferType.values();
    TransferType type =
      typeOrd >= 0 && typeOrd < types.length ? types[typeOrd] : TransferType.ENERGY;
    boolean otherPrivate = buf.readBoolean();
    TransferChannelKey bound = buf.readBoolean()
      ? TransferChannelKey.STREAM_CODEC.decode(buf)
      : null;
    int peerCount = buf.readVarInt();
    int size = Math.max(0, buf.readVarInt());
    List<TransferChannelKey> channels = new ArrayList<>(size);
    for (int i = 0; i < size; i++) {
      channels.add(TransferChannelKey.STREAM_CODEC.decode(buf));
    }
    return new TransferForwarderMenu(
      containerId,
      playerInventory,
      pos,
      type,
      bound,
      otherPrivate,
      peerCount,
      channels
    );
  }

  public BlockPos getBlockPos() {
    return this.blockPos;
  }

  public TransferType getTransferType() {
    return this.transferType;
  }

  @Nullable
  public TransferForwarderBlockEntity getBlockEntity() {
    return this.blockEntity;
  }

  @Nullable
  public TransferChannelKey getBoundChannel() {
    return this.boundChannel;
  }

  public boolean isBoundToOtherPrivate() {
    return this.boundToOtherPrivate;
  }

  public boolean hasAnyBinding() {
    return this.boundChannel != null || this.boundToOtherPrivate;
  }

  public int getLoadedPeerCount() {
    return this.loadedPeerCount;
  }

  public List<TransferChannelKey> getVisibleChannels() {
    return Collections.unmodifiableList(this.visibleChannels);
  }

  public void setSyncListener(@Nullable Runnable syncListener) {
    this.syncListener = syncListener;
  }

  public void applySync(TransferForwarderSyncPayload payload) {
    this.boundChannel = payload.boundChannel();
    this.boundToOtherPrivate = payload.boundToOtherPrivate();
    this.loadedPeerCount = payload.loadedPeerCount();
    this.visibleChannels.clear();
    this.visibleChannels.addAll(payload.visibleChannels());
    if (this.syncListener != null) {
      this.syncListener.run();
    }
  }

  private void refreshFromServerBlockEntity() {
    if (
      this.blockEntity == null ||
      !(this.blockEntity.getLevel() instanceof ServerLevel serverLevel)
    ) {
      return;
    }
    UUID playerId = this.player.getUUID();
    TransferChannelKey bound = this.blockEntity.getChannelKey();
    boolean otherPrivate = bound != null && !bound.isVisibleTo(playerId);
    this.boundToOtherPrivate = otherPrivate;
    this.boundChannel = otherPrivate ? null : bound;
    this.loadedPeerCount =
      this.boundChannel != null
        ? TransferNetworkManager.countLoadedPeers(
          serverLevel.getServer(),
          this.boundChannel
        )
        : 0;
    this.visibleChannels.clear();
    this.visibleChannels.addAll(
      TransferNetworkManager.listVisibleChannels(
        serverLevel.getServer(),
        this.transferType,
        playerId
      )
    );
    this.lastSyncedTopologyVersion =
      TransferNetworkManager.getTopologyVersion();
  }

  @Override
  public void broadcastChanges() {
    super.broadcastChanges();
    if (
      this.player instanceof ServerPlayer serverPlayer &&
      this.blockEntity != null &&
      !this.blockEntity.isRemoved()
    ) {
      long version = TransferNetworkManager.getTopologyVersion();
      if (version != this.lastSyncedTopologyVersion) {
        this.lastSyncedTopologyVersion = version;
        refreshFromServerBlockEntity();
        PacketDistributor.sendToPlayer(
          serverPlayer,
          TransferForwarderSyncPayload.fromServer(
            this.containerId,
            serverPlayer,
            this.blockEntity
          )
        );
      }
    }
  }

  @Override
  public ItemStack quickMoveStack(Player player, int index) {
    return ItemStack.EMPTY;
  }

  @Override
  public boolean stillValid(Player player) {
    if (
      this.level == null ||
      !(this.level.getBlockState(this.blockPos).getBlock() instanceof
        TransferForwarderBlock)
    ) {
      return false;
    }
    if (this.blockEntity != null && this.blockEntity.isRemoved()) {
      return false;
    }
    return (
      player.distanceToSqr(
        this.blockPos.getX() + 0.5D,
        this.blockPos.getY() + 0.5D,
        this.blockPos.getZ() + 0.5D
      ) <= 64.0D
    );
  }
}
