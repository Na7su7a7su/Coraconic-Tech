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
import aestastel.coraconic.common.mining.active.RedstoneControlMode;
import aestastel.coraconic.common.mining.active.ReplaceDepletedPolicy;
import io.netty.buffer.ByteBuf;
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
 * 客户端到服务端的主动采矿机控制参数修改包（范围、模式开关、启动/暂停、重扫）。
 */
public record C2SActiveMinerConfigPayload(
  int containerId,
  BlockPos masterPos,
  Action action,
  int intVal1,
  int intVal2,
  int intVal3,
  boolean boolVal
)
  implements CustomPacketPayload
{

  public enum Action {
    SET_BOUNDS,
    SET_SILK_TOUCH,
    SET_REPLACE_BLOCKS,
    SET_REPLACE_POLICY,
    SET_AUTO_EJECT,
    SET_REDSTONE_MODE,
    SET_PARTICLES,
    SET_RUNNING,
    RESCAN
  }

  public static final Type<C2SActiveMinerConfigPayload> TYPE = new Type<>(
    ResourceLocation.fromNamespaceAndPath(
      CoraconicTech.MODID,
      "active_miner_config"
    )
  );

  public static final StreamCodec<
    RegistryFriendlyByteBuf,
    C2SActiveMinerConfigPayload
  > STREAM_CODEC = new StreamCodec<>() {
    @Override
    public C2SActiveMinerConfigPayload decode(RegistryFriendlyByteBuf buf) {
      int containerId = buf.readVarInt();
      BlockPos masterPos = buf.readBlockPos();
      Action action = buf.readEnum(Action.class);
      int v1 = buf.readInt();
      int v2 = buf.readInt();
      int v3 = buf.readInt();
      boolean b = buf.readBoolean();
      return new C2SActiveMinerConfigPayload(
        containerId,
        masterPos,
        action,
        v1,
        v2,
        v3,
        b
      );
    }

    @Override
    public void encode(
      RegistryFriendlyByteBuf buf,
      C2SActiveMinerConfigPayload payload
    ) {
      buf.writeVarInt(payload.containerId());
      buf.writeBlockPos(payload.masterPos());
      buf.writeEnum(payload.action());
      buf.writeInt(payload.intVal1());
      buf.writeInt(payload.intVal2());
      buf.writeInt(payload.intVal3());
      buf.writeBoolean(payload.boolVal());
    }
  };

  public static C2SActiveMinerConfigPayload bounds(
    int containerId,
    BlockPos masterPos,
    int radius,
    int minY,
    int maxY
  ) {
    return new C2SActiveMinerConfigPayload(
      containerId,
      masterPos,
      Action.SET_BOUNDS,
      radius,
      minY,
      maxY,
      false
    );
  }

  public static C2SActiveMinerConfigPayload toggleBool(
    int containerId,
    BlockPos masterPos,
    Action action,
    boolean value
  ) {
    return new C2SActiveMinerConfigPayload(
      containerId,
      masterPos,
      action,
      0,
      0,
      0,
      value
    );
  }

  public static C2SActiveMinerConfigPayload enumOrdinal(
    int containerId,
    BlockPos masterPos,
    Action action,
    int ordinal
  ) {
    return new C2SActiveMinerConfigPayload(
      containerId,
      masterPos,
      action,
      ordinal,
      0,
      0,
      false
    );
  }

  public static C2SActiveMinerConfigPayload rescan(
    int containerId,
    BlockPos masterPos
  ) {
    return new C2SActiveMinerConfigPayload(
      containerId,
      masterPos,
      Action.RESCAN,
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
    ActiveMinerBlockEntity miner,
    C2SActiveMinerConfigPayload payload
  ) {
    switch (payload.action()) {
      case SET_BOUNDS -> miner.setBounds(
        payload.intVal1(),
        payload.intVal2(),
        payload.intVal3()
      );
      case SET_SILK_TOUCH -> miner.setSilkTouch(payload.boolVal());
      case SET_REPLACE_BLOCKS -> miner.setReplaceBlocks(payload.boolVal());
      case SET_REPLACE_POLICY -> {
        ReplaceDepletedPolicy[] values = ReplaceDepletedPolicy.values();
        int idx = Math.floorMod(payload.intVal1(), values.length);
        miner.setReplaceDepletedPolicy(values[idx]);
      }
      case SET_AUTO_EJECT -> miner.setAutoEject(payload.boolVal());
      case SET_REDSTONE_MODE -> {
        RedstoneControlMode[] values = RedstoneControlMode.values();
        int idx = Math.floorMod(payload.intVal1(), values.length);
        miner.setRedstoneMode(values[idx]);
      }
      case SET_PARTICLES -> miner.setParticlesEnabled(payload.boolVal());
      case SET_RUNNING -> miner.setRunning(payload.boolVal());
      case RESCAN -> miner.rescan();
    }
  }

  public static void handle(
    C2SActiveMinerConfigPayload payload,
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
