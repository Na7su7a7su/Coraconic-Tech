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
import aestastel.coraconic.common.blockentity.reactor.ResonanceReactorBlockEntity;
import aestastel.coraconic.common.menu.ResonanceReactorMenu;
import aestastel.coraconic.common.mining.active.RedstoneControlMode;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * C2S：5×5×5 共振热核反应堆交互指令（启停、红石模式、全息开关、重检结构、控制棒插入度微调）。
 */
public record C2SResonanceReactorActionPayload(
  BlockPos controllerPos,
  Action action,
  int value
) implements CustomPacketPayload {

  public enum Action {
    TOGGLE_RUNNING,
    CYCLE_REDSTONE,
    TOGGLE_HOLOGRAM,
    RECHECK_STRUCTURE,
    ADJUST_CONTROL_ROD
  }

  public static final Type<C2SResonanceReactorActionPayload> TYPE = new Type<>(
    ResourceLocation.fromNamespaceAndPath(
      CoraconicTech.MODID,
      "resonance_reactor_action"
    )
  );

  public static final StreamCodec<
    RegistryFriendlyByteBuf,
    C2SResonanceReactorActionPayload
  > STREAM_CODEC = new StreamCodec<>() {
    @Override
    public C2SResonanceReactorActionPayload decode(RegistryFriendlyByteBuf buf) {
      return new C2SResonanceReactorActionPayload(
        buf.readBlockPos(),
        buf.readEnum(Action.class),
        buf.readVarInt()
      );
    }

    @Override
    public void encode(
      RegistryFriendlyByteBuf buf,
      C2SResonanceReactorActionPayload payload
    ) {
      buf.writeBlockPos(payload.controllerPos);
      buf.writeEnum(payload.action);
      buf.writeVarInt(payload.value);
    }
  };

  @Override
  public Type<? extends CustomPacketPayload> type() {
    return TYPE;
  }

  public static void applyToReactor(
    ResonanceReactorBlockEntity reactor,
    Action action,
    int value
  ) {
    switch (action) {
      case TOGGLE_RUNNING -> reactor.setRunning(!reactor.isRunning());
      case CYCLE_REDSTONE -> {
        RedstoneControlMode[] values = RedstoneControlMode.values();
        int next = (reactor.getRedstoneMode().ordinal() + 1) % values.length;
        reactor.setRedstoneMode(values[next]);
      }
      case TOGGLE_HOLOGRAM ->
        reactor.setHologramEnabled(!reactor.isHologramEnabled());
      case RECHECK_STRUCTURE -> reactor.revalidateStructure();
      case ADJUST_CONTROL_ROD ->
        reactor.setControlRodInsertion(
          reactor.getControlRodInsertion() + value
        );
    }
  }

  public static void handle(
    C2SResonanceReactorActionPayload payload,
    IPayloadContext context
  ) {
    context.enqueueWork(() -> {
      if (!(context.player() instanceof ServerPlayer player)) {
        return;
      }
      if (
        !(player.containerMenu instanceof ResonanceReactorMenu menu) ||
        !menu.getControllerPos().equals(payload.controllerPos) ||
        !menu.stillValid(player)
      ) {
        return;
      }
      if (
        player.level().getBlockEntity(payload.controllerPos)
          instanceof ResonanceReactorBlockEntity reactor
      ) {
        applyToReactor(reactor, payload.action, payload.value);
        PacketDistributor.sendToPlayer(
          player,
          S2CResonanceReactorSyncPayload.fromServer(menu.containerId, reactor)
        );
      }
    });
  }
}
