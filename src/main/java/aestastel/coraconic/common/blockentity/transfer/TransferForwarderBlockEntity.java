/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.blockentity.transfer;

import aestastel.coraconic.common.menu.TransferForwarderMenu;
import aestastel.coraconic.common.transfer.TransferChannelKey;
import aestastel.coraconic.common.transfer.TransferNetworkManager;
import aestastel.coraconic.common.transfer.TransferNetworkSavedData;
import aestastel.coraconic.common.transfer.TransferNodeProfile;
import java.util.Objects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * 远程转发子方块实体：无内部缓存，通过 {@link TransferChannelKey} 实现跨区块与跨维度多对多中继。
 *
 * <p>Transfer Forwarder block entity: bufferless remote relay node bound to an
 * optional {@link TransferChannelKey}. Validates channel existence on chunk
 * load without ever forcing chunk loads on peers.
 */
public class TransferForwarderBlockEntity
  extends AbstractTransferNodeBlockEntity
  implements MenuProvider
{

  private static final String CHANNEL_TAG = "channel";

  @Nullable
  private TransferChannelKey channelKey;

  public TransferForwarderBlockEntity(
    BlockEntityType<?> type,
    BlockPos pos,
    BlockState state,
    TransferNodeProfile profile
  ) {
    super(type, pos, state, profile);
  }

  @Nullable
  public TransferChannelKey getChannelKey() {
    return this.channelKey;
  }

  public void setChannelKey(@Nullable TransferChannelKey key) {
    if (key != null && key.type() != getTransferType()) {
      return;
    }
    if (Objects.equals(this.channelKey, key)) {
      return;
    }
    this.channelKey = key;
    TransferNetworkManager.updateLoadedForwarder(this);
    markSynced();
    TransferNetworkManager.bumpTopologyVersion();
  }

  @Override
  public void onLoad() {
    super.onLoad();
    syncChannelStateOnServer();
  }

  private void syncChannelStateOnServer() {
    if (this.level instanceof ServerLevel serverLevel && !serverLevel.isClientSide) {
      if (this.channelKey != null) {
        if (
          !TransferNetworkSavedData.get(serverLevel.getServer()).contains(
            this.channelKey
          )
        ) {
          this.channelKey = null;
          markSynced();
        } else {
          TransferNetworkManager.updateLoadedForwarder(this);
          TransferNetworkManager.bumpTopologyVersion();
        }
      }
    }
  }

  @Override
  public void onChunkUnloaded() {
    TransferNetworkManager.unregisterLoadedForwarder(this);
    super.onChunkUnloaded();
  }

  @Override
  public void unlinkAllNodes() {
    TransferNetworkManager.unregisterLoadedForwarder(this);
    super.unlinkAllNodes();
  }

  @Override
  public boolean hasNonDefaultDropData() {
    return this.channelKey != null;
  }

  @Deprecated
  @Override
  public void removeComponentsFromTag(CompoundTag tag) {
    tag.remove(CHANNEL_TAG);
  }

  @Override
  public void saveAdditional(
    CompoundTag tag,
    HolderLookup.Provider registries
  ) {
    super.saveAdditional(tag, registries);
    if (this.channelKey != null) {
      tag.put(CHANNEL_TAG, this.channelKey.save());
    }
  }

  @Override
  public void loadAdditional(
    CompoundTag tag,
    HolderLookup.Provider registries
  ) {
    super.loadAdditional(tag, registries);
    if (tag.contains(CHANNEL_TAG, Tag.TAG_COMPOUND)) {
      TransferChannelKey loaded = TransferChannelKey.load(
        tag.getCompound(CHANNEL_TAG)
      );
      this.channelKey =
        loaded != null && loaded.type() == getTransferType() ? loaded : null;
    } else {
      this.channelKey = null;
    }
    syncChannelStateOnServer();
  }

  @Override
  public Component getDisplayName() {
    return getBlockState().getBlock().getName();
  }

  @Override
  public AbstractContainerMenu createMenu(
    int containerId,
    Inventory playerInventory,
    Player player
  ) {
    return new TransferForwarderMenu(containerId, playerInventory, this);
  }
}
