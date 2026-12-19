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
 * C2S：虚空提矿机主控操作指令（启停、红石模式、全息预览开关、手动重检结构）。
 */
public record C2SVoidExtractorActionPayload(
  BlockPos corePos,
  Action action
) implements CustomPacketPayload {

  public enum Action {
    TOGGLE_RUNNING,
    CYCLE_REDSTONE,
    TOGGLE_HOLOGRAM,
    RECHECK_STRUCTURE
  }

  public static final Type<C2SVoidExtractorActionPayload> TYPE = new Type<>(
    ResourceLocation.fromNamespaceAndPath(
      CoraconicTech.MODID,
      "void_extractor_action"
    )
  );

  public static final StreamCodec<
    RegistryFriendlyByteBuf,
    C2SVoidExtractorActionPayload
  > STREAM_CODEC = new StreamCodec<>() {
    @Override
    public C2SVoidExtractorActionPayload decode(RegistryFriendlyByteBuf buf) {
      return new C2SVoidExtractorActionPayload(
        buf.readBlockPos(),
        buf.readEnum(Action.class)
      );
    }

    @Override
    public void encode(
      RegistryFriendlyByteBuf buf,
      C2SVoidExtractorActionPayload payload
    ) {
      buf.writeBlockPos(payload.corePos);
      buf.writeEnum(payload.action);
    }
  };

  @Override
  public Type<? extends CustomPacketPayload> type() {
    return TYPE;
  }

  public static void applyToCore(
    VoidExtractorCoreBlockEntity core,
    Action action
  ) {
    switch (action) {
      case TOGGLE_RUNNING -> core.setRunning(!core.isRunning());
      case CYCLE_REDSTONE -> {
        RedstoneControlMode[] values = RedstoneControlMode.values();
        int next = (core.getRedstoneMode().ordinal() + 1) % values.length;
        core.setRedstoneMode(values[next]);
      }
      case TOGGLE_HOLOGRAM -> core.setHologramEnabled(!core.isHologramEnabled());
      case RECHECK_STRUCTURE -> core.revalidateStructure();
    }
  }

  public static void handle(
    C2SVoidExtractorActionPayload payload,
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
        applyToCore(core, payload.action);
        PacketDistributor.sendToPlayer(
          player,
          S2CVoidExtractorPoolSyncPayload.fromServer(menu.containerId, core)
        );
      }
    });
  }
}
