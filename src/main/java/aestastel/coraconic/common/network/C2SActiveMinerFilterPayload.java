/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.network;

import aestastel.coraconic.CoraconicTech;
import aestastel.coraconic.common.blockentity.mining.ActiveMinerBlockEntity;
import aestastel.coraconic.common.menu.ActiveMinerMenu;
import aestastel.coraconic.common.mining.active.MinerFilterEntry;
import aestastel.coraconic.common.mining.active.MinerFilterMode;
import aestastel.coraconic.common.mining.active.MinerFilterType;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * 客户端到服务端的主动采矿机过滤规则编辑包（黑白名单切换、添加/启用/删除规则、矿石预设）。
 */
public record C2SActiveMinerFilterPayload(
  int containerId,
  BlockPos masterPos,
  Action action,
  int index,
  MinerFilterEntry entry
)
  implements CustomPacketPayload
{

  public enum Action {
    SET_MODE,
    ADD,
    TOGGLE,
    REMOVE,
    PRESET_ORES
  }

  public static final Type<C2SActiveMinerFilterPayload> TYPE = new Type<>(
    ResourceLocation.fromNamespaceAndPath(
      CoraconicTech.MODID,
      "active_miner_filter"
    )
  );

  public static final StreamCodec<
    RegistryFriendlyByteBuf,
    C2SActiveMinerFilterPayload
  > STREAM_CODEC = new StreamCodec<>() {
    @Override
    public C2SActiveMinerFilterPayload decode(RegistryFriendlyByteBuf buf) {
      int containerId = buf.readVarInt();
      BlockPos masterPos = buf.readBlockPos();
      Action action = buf.readEnum(Action.class);
      int index = buf.readVarInt();
      MinerFilterEntry entry = MinerFilterEntry.STREAM_CODEC.decode(buf);
      return new C2SActiveMinerFilterPayload(
        containerId,
        masterPos,
        action,
        index,
        entry
      );
    }

    @Override
    public void encode(
      RegistryFriendlyByteBuf buf,
      C2SActiveMinerFilterPayload payload
    ) {
      buf.writeVarInt(payload.containerId());
      buf.writeBlockPos(payload.masterPos());
      buf.writeEnum(payload.action());
      buf.writeVarInt(payload.index());
      MinerFilterEntry.STREAM_CODEC.encode(buf, payload.entry());
    }
  };

  private static final MinerFilterEntry EMPTY_ENTRY = new MinerFilterEntry(
    MinerFilterType.TAG,
    "",
    true
  );

  public static C2SActiveMinerFilterPayload setMode(
    int containerId,
    BlockPos masterPos,
    MinerFilterMode mode
  ) {
    return new C2SActiveMinerFilterPayload(
      containerId,
      masterPos,
      Action.SET_MODE,
      mode.ordinal(),
      EMPTY_ENTRY
    );
  }

  public static C2SActiveMinerFilterPayload add(
    int containerId,
    BlockPos masterPos,
    MinerFilterEntry entry
  ) {
    return new C2SActiveMinerFilterPayload(
      containerId,
      masterPos,
      Action.ADD,
      0,
      entry
    );
  }

  public static C2SActiveMinerFilterPayload toggle(
    int containerId,
    BlockPos masterPos,
    int index
  ) {
    return new C2SActiveMinerFilterPayload(
      containerId,
      masterPos,
      Action.TOGGLE,
      index,
      EMPTY_ENTRY
    );
  }

  public static C2SActiveMinerFilterPayload remove(
    int containerId,
    BlockPos masterPos,
    int index
  ) {
    return new C2SActiveMinerFilterPayload(
      containerId,
      masterPos,
      Action.REMOVE,
      index,
      EMPTY_ENTRY
    );
  }

  public static C2SActiveMinerFilterPayload presetOres(
    int containerId,
    BlockPos masterPos
  ) {
    return new C2SActiveMinerFilterPayload(
      containerId,
      masterPos,
      Action.PRESET_ORES,
      0,
      EMPTY_ENTRY
    );
  }

  @Override
  public Type<? extends CustomPacketPayload> type() {
    return TYPE;
  }

  public static void applyToBlockEntity(
    ActiveMinerBlockEntity miner,
    C2SActiveMinerFilterPayload payload
  ) {
    switch (payload.action()) {
      case SET_MODE -> {
        MinerFilterMode[] modes = MinerFilterMode.values();
        miner.setFilterMode(modes[Math.floorMod(payload.index(), modes.length)]);
      }
      case ADD -> addRule(miner, payload.entry());
      case TOGGLE -> {
        List<MinerFilterEntry> list = new ArrayList<>(miner.getFilters());
        int idx = payload.index();
        if (idx >= 0 && idx < list.size()) {
          MinerFilterEntry cur = list.get(idx);
          list.set(idx, cur.withEnabled(!cur.enabled()));
          miner.setFilters(list);
        }
      }
      case REMOVE -> {
        List<MinerFilterEntry> list = new ArrayList<>(miner.getFilters());
        int idx = payload.index();
        if (idx >= 0 && idx < list.size()) {
          list.remove(idx);
          miner.setFilters(list);
        }
      }
      case PRESET_ORES -> addRule(miner, MinerFilterEntry.tag("c:ores"));
    }
  }

  private static void addRule(
    ActiveMinerBlockEntity miner,
    MinerFilterEntry rawEntry
  ) {
    String clean = rawEntry.value().trim();
    if (rawEntry.type() == MinerFilterType.TAG && clean.startsWith("#")) {
      clean = clean.substring(1).trim();
    }
    if (clean.isEmpty()) {
      return;
    }
    MinerFilterEntry normalized = new MinerFilterEntry(
      rawEntry.type(),
      clean,
      true
    );
    List<MinerFilterEntry> list = new ArrayList<>(miner.getFilters());
    for (int i = 0; i < list.size(); i++) {
      MinerFilterEntry existing = list.get(i);
      if (
        existing.type() == normalized.type() &&
        existing.value().equals(normalized.value())
      ) {
        if (!existing.enabled()) {
          list.set(i, existing.withEnabled(true));
          miner.setFilters(list);
        }
        return;
      }
    }
    if (list.size() < ActiveMinerBlockEntity.MAX_FILTERS) {
      list.add(normalized);
      miner.setFilters(list);
    }
  }

  public static void handle(
    C2SActiveMinerFilterPayload payload,
    IPayloadContext context
  ) {
    context.enqueueWork(() -> {
      if (!(context.player() instanceof ServerPlayer player)) {
        return;
      }
      if (
        !(player.containerMenu instanceof ActiveMinerMenu menu) ||
        menu.containerId != payload.containerId() ||
        !menu.getBlockPos().equals(payload.masterPos()) ||
        !menu.stillValid(player)
      ) {
        return;
      }
      if (!(player.level() instanceof ServerLevel serverLevel)) {
        return;
      }
      if (
        !serverLevel.isLoaded(payload.masterPos()) ||
        !(serverLevel.getBlockEntity(payload.masterPos()) instanceof
          ActiveMinerBlockEntity miner)
      ) {
        return;
      }
      applyToBlockEntity(miner, payload);
      PacketDistributor.sendToPlayer(
        player,
        S2CActiveMinerSyncPayload.fromServer(menu.containerId, miner)
      );
    });
  }
}
