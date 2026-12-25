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
import aestastel.coraconic.common.blockentity.TimeConverterBlockEntity;
import aestastel.coraconic.common.menu.TimeConverterMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * 客户端到服务端的时间转换器操作与配置同步包。
 */
public record C2STimeConverterActionPayload(
  int containerId,
  BlockPos pos,
  Action action,
  int value
)
  implements CustomPacketPayload
{

  public enum Action {
    SET_TARGET_TIME,
    EXECUTE_TARGET_TIME,
    EXECUTE_SKIP_DAY,
    CYCLE_REDSTONE_MODE,
    CYCLE_REDSTONE_ACTION
  }

  public static final Type<C2STimeConverterActionPayload> TYPE = new Type<>(
    ResourceLocation.fromNamespaceAndPath(
      CoraconicTech.MODID,
      "time_converter_action"
    )
  );

  public static final StreamCodec<
    RegistryFriendlyByteBuf,
    C2STimeConverterActionPayload
  > STREAM_CODEC = new StreamCodec<>() {
    @Override
    public C2STimeConverterActionPayload decode(RegistryFriendlyByteBuf buf) {
      int containerId = buf.readVarInt();
      BlockPos pos = buf.readBlockPos();
      Action action = buf.readEnum(Action.class);
      int value = buf.readInt();
      return new C2STimeConverterActionPayload(containerId, pos, action, value);
    }

    @Override
    public void encode(
      RegistryFriendlyByteBuf buf,
      C2STimeConverterActionPayload payload
    ) {
      buf.writeVarInt(payload.containerId());
      buf.writeBlockPos(payload.pos());
      buf.writeEnum(payload.action());
      buf.writeInt(payload.value());
    }
  };

  public static C2STimeConverterActionPayload setTargetTime(
    int containerId,
    BlockPos pos,
    int targetTime
  ) {
    return new C2STimeConverterActionPayload(
      containerId,
      pos,
      Action.SET_TARGET_TIME,
      TimeConverterBlockEntity.clampTargetTime(targetTime)
    );
  }

  public static C2STimeConverterActionPayload executeTargetTime(
    int containerId,
    BlockPos pos,
    int targetTime
  ) {
    return new C2STimeConverterActionPayload(
      containerId,
      pos,
      Action.EXECUTE_TARGET_TIME,
      TimeConverterBlockEntity.clampTargetTime(targetTime)
    );
  }

  public static C2STimeConverterActionPayload executeSkipDay(
    int containerId,
    BlockPos pos
  ) {
    return new C2STimeConverterActionPayload(
      containerId,
      pos,
      Action.EXECUTE_SKIP_DAY,
      0
    );
  }

  public static C2STimeConverterActionPayload cycleRedstoneMode(
    int containerId,
    BlockPos pos
  ) {
    return new C2STimeConverterActionPayload(
      containerId,
      pos,
      Action.CYCLE_REDSTONE_MODE,
      0
    );
  }

  public static C2STimeConverterActionPayload cycleRedstoneAction(
    int containerId,
    BlockPos pos
  ) {
    return new C2STimeConverterActionPayload(
      containerId,
      pos,
      Action.CYCLE_REDSTONE_ACTION,
      0
    );
  }

  @Override
  public Type<? extends CustomPacketPayload> type() {
    return TYPE;
  }

  public static void applyToBlockEntity(
    TimeConverterBlockEntity converter,
    C2STimeConverterActionPayload payload
  ) {
    switch (payload.action()) {
      case SET_TARGET_TIME -> converter.setTargetTime(payload.value());
      case EXECUTE_TARGET_TIME -> {
        converter.setTargetTime(payload.value());
        converter.executeConvertToTargetTime();
      }
      case EXECUTE_SKIP_DAY -> converter.executeSkipDay();
      case CYCLE_REDSTONE_MODE -> converter.setRedstoneMode(
        converter.getRedstoneMode().next()
      );
      case CYCLE_REDSTONE_ACTION -> converter.setRedstoneAction(
        converter.getRedstoneAction().next()
      );
    }
  }

  public static void handle(
    C2STimeConverterActionPayload payload,
    IPayloadContext context
  ) {
    context.enqueueWork(() -> {
      if (!(context.player() instanceof ServerPlayer player)) {
        return;
      }
      if (
        !(player.containerMenu instanceof TimeConverterMenu menu) ||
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
          TimeConverterBlockEntity converter)
      ) {
        return;
      }
      applyToBlockEntity(converter, payload);
      menu.broadcastChanges();
    });
  }
}
