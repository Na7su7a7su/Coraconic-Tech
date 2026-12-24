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
import aestastel.coraconic.common.blockentity.mining.ChunkDestroyerBlockEntity;
import aestastel.coraconic.common.menu.ChunkDestroyerMenu;
import aestastel.coraconic.common.mining.active.RedstoneControlMode;
import aestastel.coraconic.common.mining.active.ReplaceDepletedPolicy;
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
 * 客户端到服务端的区块破坏器控制参数修改包。
 */
public record C2SChunkDestroyerConfigPayload(
  int containerId,
  BlockPos masterPos,
  Action action,
  int intVal1,
  int intVal2,
  int intVal3,
  int intVal4,
  boolean boolVal
)
  implements CustomPacketPayload
{

  public enum Action {
    SET_CHUNK_EXTENTS,
    SET_SILK_TOUCH,
    SET_VOID_OUTPUT,
    SET_REPLACE_BLOCKS,
    SET_REPLACE_POLICY,
    SET_AUTO_EJECT,
    SET_REDSTONE_MODE,
    SET_PARTICLES,
    SET_RUNNING,
    RESCAN
  }

  public static final Type<C2SChunkDestroyerConfigPayload> TYPE = new Type<>(
    ResourceLocation.fromNamespaceAndPath(
      CoraconicTech.MODID,
      "chunk_destroyer_config"
    )
  );

  public static final StreamCodec<
    RegistryFriendlyByteBuf,
    C2SChunkDestroyerConfigPayload
  > STREAM_CODEC = new StreamCodec<>() {
    @Override
    public C2SChunkDestroyerConfigPayload decode(RegistryFriendlyByteBuf buf) {
      int containerId = buf.readVarInt();
      BlockPos masterPos = buf.readBlockPos();
      Action action = buf.readEnum(Action.class);
      int v1 = buf.readInt();
      int v2 = buf.readInt();
      int v3 = buf.readInt();
      int v4 = buf.readInt();
      boolean b = buf.readBoolean();
      return new C2SChunkDestroyerConfigPayload(
        containerId,
        masterPos,
        action,
        v1,
        v2,
        v3,
        v4,
        b
      );
    }

    @Override
    public void encode(
      RegistryFriendlyByteBuf buf,
      C2SChunkDestroyerConfigPayload payload
    ) {
      buf.writeVarInt(payload.containerId());
      buf.writeBlockPos(payload.masterPos());
      buf.writeEnum(payload.action());
      buf.writeInt(payload.intVal1());
      buf.writeInt(payload.intVal2());
      buf.writeInt(payload.intVal3());
      buf.writeInt(payload.intVal4());
      buf.writeBoolean(payload.boolVal());
    }
  };

  public static C2SChunkDestroyerConfigPayload extents(
    int containerId,
    BlockPos masterPos,
    int negX,
    int posX,
    int negZ,
    int posZ
  ) {
    return new C2SChunkDestroyerConfigPayload(
      containerId,
      masterPos,
      Action.SET_CHUNK_EXTENTS,
      negX,
      posX,
      negZ,
      posZ,
      false
    );
  }

  public static C2SChunkDestroyerConfigPayload toggleBool(
    int containerId,
    BlockPos masterPos,
    Action action,
    boolean value
  ) {
    return new C2SChunkDestroyerConfigPayload(
      containerId,
      masterPos,
      action,
      0,
      0,
      0,
      0,
      value
    );
  }

  public static C2SChunkDestroyerConfigPayload enumOrdinal(
    int containerId,
    BlockPos masterPos,
    Action action,
    int ordinal
  ) {
    return new C2SChunkDestroyerConfigPayload(
      containerId,
      masterPos,
      action,
      ordinal,
      0,
      0,
      0,
      false
    );
  }

  public static C2SChunkDestroyerConfigPayload rescan(
    int containerId,
    BlockPos masterPos
  ) {
    return new C2SChunkDestroyerConfigPayload(
      containerId,
      masterPos,
      Action.RESCAN,
      0,
      0,
      0,
      0,
      false
    );
  }

  @Override
  public Type<? extends CustomPacketPayload> type() {
    return TYPE;
  }

  public static void applyToBlockEntity(
    ChunkDestroyerBlockEntity destroyer,
    C2SChunkDestroyerConfigPayload payload
  ) {
    switch (payload.action()) {
      case SET_CHUNK_EXTENTS -> destroyer.setChunkExtents(
        payload.intVal1(),
        payload.intVal2(),
        payload.intVal3(),
        payload.intVal4()
      );
      case SET_SILK_TOUCH -> destroyer.setSilkTouch(payload.boolVal());
      case SET_VOID_OUTPUT -> destroyer.setVoidOutput(payload.boolVal());
      case SET_REPLACE_BLOCKS -> destroyer.setReplaceBlocks(payload.boolVal());
      case SET_REPLACE_POLICY -> {
        ReplaceDepletedPolicy[] values = ReplaceDepletedPolicy.values();
        int idx = Math.floorMod(payload.intVal1(), values.length);
        destroyer.setReplaceDepletedPolicy(values[idx]);
      }
      case SET_AUTO_EJECT -> destroyer.setAutoEject(payload.boolVal());
      case SET_REDSTONE_MODE -> {
        RedstoneControlMode[] values = RedstoneControlMode.values();
        int idx = Math.floorMod(payload.intVal1(), values.length);
        destroyer.setRedstoneMode(values[idx]);
      }
      case SET_PARTICLES -> destroyer.setParticlesEnabled(payload.boolVal());
      case SET_RUNNING -> destroyer.setRunning(payload.boolVal());
      case RESCAN -> destroyer.rescan();
    }
  }

  public static void handle(
    C2SChunkDestroyerConfigPayload payload,
    IPayloadContext context
  ) {
    context.enqueueWork(() -> {
      if (!(context.player() instanceof ServerPlayer player)) {
        return;
      }
      if (
        !(player.containerMenu instanceof ChunkDestroyerMenu menu) ||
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
          ChunkDestroyerBlockEntity destroyer)
      ) {
        return;
      }
      applyToBlockEntity(destroyer, payload);
      PacketDistributor.sendToPlayer(
        player,
        S2CChunkDestroyerSyncPayload.fromServer(menu.containerId, destroyer)
      );
    });
  }
}
