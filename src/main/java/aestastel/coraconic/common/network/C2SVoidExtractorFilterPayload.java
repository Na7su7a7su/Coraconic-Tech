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
import aestastel.coraconic.common.blockentity.mining.VoidExtractorCoreBlockEntity;
import aestastel.coraconic.common.menu.VoidExtractorCoreMenu;
import aestastel.coraconic.common.mining.active.MinerFilterMode;
import aestastel.coraconic.common.mining.voidextractor.VoidMiningPool;
import java.util.LinkedHashSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.Nullable;

/**
 * C2S：虚空提矿机内部 GUI 矿物过滤操作（切换黑/白名单、单击切换、全选、反选、清空）。
 */
public record C2SVoidExtractorFilterPayload(
  BlockPos corePos,
  Action action,
  @Nullable ResourceLocation targetItem
) implements CustomPacketPayload {

  public enum Action {
    TOGGLE_MODE,
    TOGGLE_ITEM,
    SELECT_ALL,
    INVERT,
    CLEAR
  }

  public static final Type<C2SVoidExtractorFilterPayload> TYPE = new Type<>(
    ResourceLocation.fromNamespaceAndPath(
      CoraconicTech.MODID,
      "void_extractor_filter"
    )
  );

  public static final StreamCodec<
    RegistryFriendlyByteBuf,
    C2SVoidExtractorFilterPayload
  > STREAM_CODEC = new StreamCodec<>() {
    @Override
    public C2SVoidExtractorFilterPayload decode(RegistryFriendlyByteBuf buf) {
      BlockPos pos = buf.readBlockPos();
      Action action = buf.readEnum(Action.class);
      ResourceLocation item = buf.readBoolean()
        ? buf.readResourceLocation()
        : null;
      return new C2SVoidExtractorFilterPayload(pos, action, item);
    }

    @Override
    public void encode(
      RegistryFriendlyByteBuf buf,
      C2SVoidExtractorFilterPayload payload
    ) {
      buf.writeBlockPos(payload.corePos);
      buf.writeEnum(payload.action);
      buf.writeBoolean(payload.targetItem != null);
      if (payload.targetItem != null) {
        buf.writeResourceLocation(payload.targetItem);
      }
    }
  };

  @Override
  public Type<? extends CustomPacketPayload> type() {
    return TYPE;
  }

  public static void applyToCore(
    VoidExtractorCoreBlockEntity core,
    C2SVoidExtractorFilterPayload payload
  ) {
    switch (payload.action) {
      case TOGGLE_MODE -> core.setFilterMode(
        core.getFilterMode() == MinerFilterMode.BLACKLIST
          ? MinerFilterMode.WHITELIST
          : MinerFilterMode.BLACKLIST
      );
      case TOGGLE_ITEM -> {
        if (payload.targetItem != null) {
          core.toggleFilteredItem(payload.targetItem);
        }
      }
      case SELECT_ALL -> {
        Set<ResourceLocation> all = new LinkedHashSet<>();
        for (VoidMiningPool.Entry entry : core.getUnlockedPoolEntries()) {
          all.add(entry.oreBlock());
        }
        core.setFilteredItems(all);
      }
      case INVERT -> {
        Set<ResourceLocation> current = core.getFilteredItems();
        Set<ResourceLocation> inverted = new LinkedHashSet<>();
        for (VoidMiningPool.Entry entry : core.getUnlockedPoolEntries()) {
          if (!current.contains(entry.oreBlock())) {
            inverted.add(entry.oreBlock());
          }
        }
        core.setFilteredItems(inverted);
      }
      case CLEAR -> core.setFilteredItems(Set.of());
    }
  }

  public static void handle(
    C2SVoidExtractorFilterPayload payload,
    IPayloadContext context
  ) {
    context.enqueueWork(() -> {
      if (!(context.player() instanceof ServerPlayer player)) {
        return;
      }
      if (
        !(player.containerMenu instanceof VoidExtractorCoreMenu menu) ||
        !menu.getCorePos().equals(payload.corePos) ||
        !menu.stillValid(player)
      ) {
        return;
      }
      if (
        player.level().getBlockEntity(payload.corePos)
          instanceof VoidExtractorCoreBlockEntity core
      ) {
        applyToCore(core, payload);
        PacketDistributor.sendToPlayer(
          player,
          S2CVoidExtractorPoolSyncPayload.fromServer(menu.containerId, core)
        );
      }
    });
  }
}
