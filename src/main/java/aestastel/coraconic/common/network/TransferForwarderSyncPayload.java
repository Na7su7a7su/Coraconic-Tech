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
import aestastel.coraconic.client.TransferForwarderClientHandler;
import aestastel.coraconic.common.blockentity.transfer.TransferForwarderBlockEntity;
import aestastel.coraconic.common.transfer.TransferChannelKey;
import aestastel.coraconic.common.transfer.TransferNetworkManager;
import io.netty.buffer.ByteBuf;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.Nullable;

/**
 * 服务端到客户端的远程转发子频道快照同步包。
 *
 * <p>Server-to-client snapshot payload updating the open
 * {@link TransferForwarderMenu} with the visible channel list, current binding
 * (masked when bound to another player's private channel), and loaded peer
 * count.
 */
public record TransferForwarderSyncPayload(
  int containerId,
  @Nullable TransferChannelKey boundChannel,
  boolean boundToOtherPrivate,
  int loadedPeerCount,
  List<TransferChannelKey> visibleChannels
)
  implements CustomPacketPayload
{

  public static final Type<TransferForwarderSyncPayload> TYPE = new Type<>(
    ResourceLocation.fromNamespaceAndPath(
      CoraconicTech.MODID,
      "transfer_forwarder_sync"
    )
  );

  public static final StreamCodec<
    ByteBuf,
    TransferForwarderSyncPayload
  > STREAM_CODEC = StreamCodec.composite(
    ByteBufCodecs.VAR_INT,
    TransferForwarderSyncPayload::containerId,
    ByteBufCodecs.optional(TransferChannelKey.STREAM_CODEC),
    payload -> Optional.ofNullable(payload.boundChannel()),
    ByteBufCodecs.BOOL,
    TransferForwarderSyncPayload::boundToOtherPrivate,
    ByteBufCodecs.VAR_INT,
    TransferForwarderSyncPayload::loadedPeerCount,
    TransferChannelKey.STREAM_CODEC.apply(ByteBufCodecs.list()),
    TransferForwarderSyncPayload::visibleChannels,
    (containerId, optionalBound, otherPrivate, peerCount, channels) ->
      new TransferForwarderSyncPayload(
        containerId,
        optionalBound.orElse(null),
        otherPrivate,
        peerCount,
        channels
      )
  );

  public static TransferForwarderSyncPayload fromServer(
    int containerId,
    ServerPlayer viewer,
    TransferForwarderBlockEntity forwarder
  ) {
    UUID viewerId = viewer.getUUID();
    TransferChannelKey rawBound = forwarder.getChannelKey();
    boolean otherPrivate =
      rawBound != null && !rawBound.isVisibleTo(viewerId);
    TransferChannelKey visibleBound = otherPrivate ? null : rawBound;
    int loadedPeers = 0;
    List<TransferChannelKey> channels = List.of();
    if (forwarder.getLevel() instanceof ServerLevel serverLevel) {
      channels = TransferNetworkManager.listVisibleChannels(
        serverLevel.getServer(),
        forwarder.getTransferType(),
        viewerId
      );
      if (visibleBound != null) {
        loadedPeers = TransferNetworkManager.countLoadedPeers(
          serverLevel.getServer(),
          visibleBound
        );
      }
    }
    return new TransferForwarderSyncPayload(
      containerId,
      visibleBound,
      otherPrivate,
      loadedPeers,
      channels
    );
  }

  @Override
  public Type<? extends CustomPacketPayload> type() {
    return TYPE;
  }

  public static void handle(
    TransferForwarderSyncPayload payload,
    IPayloadContext context
  ) {
    if (FMLEnvironment.dist == Dist.CLIENT) {
      context.enqueueWork(() ->
        TransferForwarderClientHandler.handleSync(payload)
      );
    }
  }
}
