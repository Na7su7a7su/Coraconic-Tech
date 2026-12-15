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
import aestastel.coraconic.common.blockentity.transfer.TransferForwarderBlockEntity;
import aestastel.coraconic.common.menu.TransferForwarderMenu;
import aestastel.coraconic.common.transfer.TransferChannelKey;
import aestastel.coraconic.common.transfer.TransferChannelScope;
import aestastel.coraconic.common.transfer.TransferNetworkManager;
import io.netty.buffer.ByteBuf;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * 客户端到服务端的远程转发子频道操作包（创建/绑定、选中、解绑、删除）。
 *
 * <p>Client-to-server payload carrying channel operations initiated in the
 * {@link TransferForwarderMenu}. Private channel ownership is enforced
 * server-side using {@code player.getUUID()}.
 */
public record TransferForwarderActionPayload(
  int containerId,
  BlockPos pos,
  Action action,
  TransferChannelScope scope,
  String channelName
)
  implements CustomPacketPayload
{

  public enum Action {
    CREATE_AND_BIND,
    SELECT_CHANNEL,
    UNBIND,
    DELETE_CHANNEL;

    public static Action byOrdinal(int ordinal) {
      Action[] values = values();
      if (ordinal < 0 || ordinal >= values.length) {
        return UNBIND;
      }
      return values[ordinal];
    }
  }

  public static final Type<TransferForwarderActionPayload> TYPE = new Type<>(
    ResourceLocation.fromNamespaceAndPath(
      CoraconicTech.MODID,
      "transfer_forwarder_action"
    )
  );

  public static final StreamCodec<
    ByteBuf,
    TransferForwarderActionPayload
  > STREAM_CODEC = StreamCodec.composite(
    ByteBufCodecs.VAR_INT,
    TransferForwarderActionPayload::containerId,
    BlockPos.STREAM_CODEC,
    TransferForwarderActionPayload::pos,
    ByteBufCodecs.VAR_INT,
    payload -> payload.action().ordinal(),
    ByteBufCodecs.VAR_INT,
    payload -> payload.scope().ordinal(),
    ByteBufCodecs.stringUtf8(TransferChannelKey.MAX_NAME_LENGTH),
    TransferForwarderActionPayload::channelName,
    (containerId, pos, actionOrd, scopeOrd, name) ->
      new TransferForwarderActionPayload(
        containerId,
        pos,
        Action.byOrdinal(actionOrd),
        TransferChannelScope.byOrdinal(scopeOrd),
        name
      )
  );

  @Override
  public Type<? extends CustomPacketPayload> type() {
    return TYPE;
  }

  public static void handle(
    TransferForwarderActionPayload payload,
    IPayloadContext context
  ) {
    context.enqueueWork(() -> {
      if (!(context.player() instanceof ServerPlayer player)) {
        return;
      }
      if (
        !(player.containerMenu instanceof TransferForwarderMenu menu) ||
        menu.containerId != payload.containerId() ||
        !menu.getBlockPos().equals(payload.pos()) ||
        !menu.stillValid(player)
      ) {
        return;
      }
      if (!(player.level() instanceof ServerLevel serverLevel)) {
        return;
      }
      if (
        !serverLevel.isLoaded(payload.pos()) ||
        !(serverLevel.getBlockEntity(payload.pos()) instanceof
          TransferForwarderBlockEntity forwarder)
      ) {
        return;
      }

      UUID actorId = player.getUUID();
      switch (payload.action()) {
        case CREATE_AND_BIND -> TransferNetworkManager.createAndBindChannel(
          forwarder,
          actorId,
          payload.scope(),
          payload.channelName()
        );
        case SELECT_CHANNEL -> TransferNetworkManager.selectAndBindExistingChannel(
          forwarder,
          actorId,
          payload.scope(),
          payload.channelName()
        );
        case UNBIND -> TransferNetworkManager.unbindForwarder(forwarder);
        case DELETE_CHANNEL -> TransferNetworkManager.deleteChannel(
          serverLevel.getServer(),
          actorId,
          forwarder.getTransferType(),
          payload.scope(),
          payload.channelName()
        );
      }

      PacketDistributor.sendToPlayer(
        player,
        TransferForwarderSyncPayload.fromServer(
          menu.containerId,
          player,
          forwarder
        )
      );
    });
  }
}
