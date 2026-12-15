/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.transfer;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * 远程转发子频道注册表持久化数据（存储在主世界 SavedData 中）。
 *
 * <p>保存全服已创建的公共与玩家私有频道列表；支持查询可见频道、创建与显式删除。
 *
 * <p>Overworld {@link SavedData} storing all created transfer forwarder channels
 * across public and private scopes.
 */
public class TransferNetworkSavedData extends SavedData {

  public static final String DATA_NAME = "coraconic_transfer_channels";
  private static final String CHANNELS_TAG = "channels";

  private static final Comparator<TransferChannelKey> DISPLAY_ORDER = Comparator
    .comparing(TransferChannelKey::scope)
    .thenComparing(key -> key.name().toLowerCase())
    .thenComparing(TransferChannelKey::name);

  public static final Factory<TransferNetworkSavedData> FACTORY = new Factory<>(
    TransferNetworkSavedData::new,
    TransferNetworkSavedData::load
  );

  private final Set<TransferChannelKey> channels = new LinkedHashSet<>();

  public static TransferNetworkSavedData get(MinecraftServer server) {
    return server
      .overworld()
      .getDataStorage()
      .computeIfAbsent(FACTORY, DATA_NAME);
  }

  public boolean contains(TransferChannelKey key) {
    return this.channels.contains(key);
  }

  /** 注册频道（若已存在则返回 {@code false}）。 */
  public boolean ensureChannel(TransferChannelKey key) {
    if (this.channels.add(key)) {
      setDirty();
      return true;
    }
    return false;
  }

  /** 删除频道（若不存在则返回 {@code false}）。 */
  public boolean removeChannel(TransferChannelKey key) {
    if (this.channels.remove(key)) {
      setDirty();
      return true;
    }
    return false;
  }

  /** 列出指定玩家与介质类型可见的所有频道（公共 + 本人私有），按作用域与名称排序。 */
  public List<TransferChannelKey> listVisibleChannels(
    TransferType type,
    UUID playerId
  ) {
    List<TransferChannelKey> result = new ArrayList<>();
    for (TransferChannelKey key : this.channels) {
      if (key.type() == type && key.isVisibleTo(playerId)) {
        result.add(key);
      }
    }
    result.sort(DISPLAY_ORDER);
    return result;
  }

  @Override
  public CompoundTag save(
    CompoundTag tag,
    HolderLookup.Provider registries
  ) {
    ListTag list = new ListTag();
    for (TransferChannelKey key : this.channels) {
      list.add(key.save());
    }
    tag.put(CHANNELS_TAG, list);
    return tag;
  }

  public static TransferNetworkSavedData load(
    CompoundTag tag,
    HolderLookup.Provider registries
  ) {
    TransferNetworkSavedData data = new TransferNetworkSavedData();
    if (tag.contains(CHANNELS_TAG, Tag.TAG_LIST)) {
      ListTag list = tag.getList(CHANNELS_TAG, Tag.TAG_COMPOUND);
      for (int i = 0; i < list.size(); i++) {
        TransferChannelKey loaded = TransferChannelKey.load(
          list.getCompound(i)
        );
        if (loaded != null) {
          data.channels.add(loaded);
        }
      }
    }
    return data;
  }
}
