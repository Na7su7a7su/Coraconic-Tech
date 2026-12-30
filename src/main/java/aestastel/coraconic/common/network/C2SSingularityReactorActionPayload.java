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
import aestastel.coraconic.common.blockentity.fusion.SingularityReactorBlockEntity;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * 客户端 → 服务端：高能中微子奇点聚变堆控制操作包。
 */
public record C2SSingularityReactorActionPayload(
  BlockPos pos,
  int actionId,
  int value
) implements CustomPacketPayload {

  public static final int ACTION_IGNITE = 0;
  public static final int ACTION_SHUTDOWN = 1;
  public static final int ACTION_ADJUST_TUNING = 2;
  public static final int ACTION_TOGGLE_HOLOGRAM = 3;
  public static final int ACTION_RECHECK = 4;

  public static final Type<C2SSingularityReactorActionPayload> TYPE = new Type<>(
    ResourceLocation.fromNamespaceAndPath(
      CoraconicTech.MODID,
      "singularity_reactor_action"
    )
  );

  public static final StreamCodec<
    ByteBuf,
    C2SSingularityReactorActionPayload
  > STREAM_CODEC = StreamCodec.composite(
    BlockPos.STREAM_CODEC,
    C2SSingularityReactorActionPayload::pos,
    ByteBufCodecs.VAR_INT,
    C2SSingularityReactorActionPayload::actionId,
    ByteBufCodecs.VAR_INT,
    C2SSingularityReactorActionPayload::value,
    C2SSingularityReactorActionPayload::new
  );

  @Override
  public Type<? extends CustomPacketPayload> type() {
    return TYPE;
  }

  public static void handle(
    C2SSingularityReactorActionPayload payload,
    IPayloadContext context
  ) {
    context.enqueueWork(() -> {
      if (!(context.player() instanceof ServerPlayer player)) {
        return;
      }
      if (player.blockPosition().distSqr(payload.pos()) > 64.0D * 64.0D) {
        return;
      }
      if (
        player.level().getBlockEntity(payload.pos())
          instanceof SingularityReactorBlockEntity reactor
      ) {
        switch (payload.actionId()) {
          case ACTION_IGNITE -> reactor.requestIgnition();
          case ACTION_SHUTDOWN -> reactor.requestShutdown();
          case ACTION_ADJUST_TUNING -> reactor.adjustTuning(payload.value());
          case ACTION_TOGGLE_HOLOGRAM -> reactor.toggleHologram();
          case ACTION_RECHECK -> {
            reactor.revalidateStructure();
            reactor.syncToClientsNow();
          }
          default -> {}
        }
      }
    });
  }
}
