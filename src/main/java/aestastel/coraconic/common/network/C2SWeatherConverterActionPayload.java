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
import aestastel.coraconic.common.blockentity.WeatherConverterBlockEntity;
import aestastel.coraconic.common.blockentity.WeatherConverterBlockEntity.WeatherTarget;
import aestastel.coraconic.common.menu.WeatherConverterMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * 客户端到服务端的气象转换器操作与配置同步包。
 */
public record C2SWeatherConverterActionPayload(
  int containerId,
  BlockPos pos,
  Action action,
  int value
)
  implements CustomPacketPayload
{

  public enum Action {
    SET_TARGET_WEATHER,
    EXECUTE_CONVERT,
    CYCLE_REDSTONE_MODE
  }

  public static final Type<C2SWeatherConverterActionPayload> TYPE = new Type<>(
    ResourceLocation.fromNamespaceAndPath(
      CoraconicTech.MODID,
      "weather_converter_action"
    )
  );

  public static final StreamCodec<
    RegistryFriendlyByteBuf,
    C2SWeatherConverterActionPayload
  > STREAM_CODEC = new StreamCodec<>() {
    @Override
    public C2SWeatherConverterActionPayload decode(
      RegistryFriendlyByteBuf buf
    ) {
      int containerId = buf.readVarInt();
      BlockPos pos = buf.readBlockPos();
      Action action = buf.readEnum(Action.class);
      int value = buf.readInt();
      return new C2SWeatherConverterActionPayload(
        containerId,
        pos,
        action,
        value
      );
    }

    @Override
    public void encode(
      RegistryFriendlyByteBuf buf,
      C2SWeatherConverterActionPayload payload
    ) {
      buf.writeVarInt(payload.containerId());
      buf.writeBlockPos(payload.pos());
      buf.writeEnum(payload.action());
      buf.writeInt(payload.value());
    }
  };

  public static C2SWeatherConverterActionPayload setTargetWeather(
    int containerId,
    BlockPos pos,
    WeatherTarget target
  ) {
    return new C2SWeatherConverterActionPayload(
      containerId,
      pos,
      Action.SET_TARGET_WEATHER,
      target.ordinal()
    );
  }

  public static C2SWeatherConverterActionPayload executeConvert(
    int containerId,
    BlockPos pos,
    WeatherTarget target
  ) {
    return new C2SWeatherConverterActionPayload(
      containerId,
      pos,
      Action.EXECUTE_CONVERT,
      target.ordinal()
    );
  }

  public static C2SWeatherConverterActionPayload cycleRedstoneMode(
    int containerId,
    BlockPos pos
  ) {
    return new C2SWeatherConverterActionPayload(
      containerId,
      pos,
      Action.CYCLE_REDSTONE_MODE,
      0
    );
  }

  @Override
  public Type<? extends CustomPacketPayload> type() {
    return TYPE;
  }

  public static void applyToBlockEntity(
    WeatherConverterBlockEntity converter,
    C2SWeatherConverterActionPayload payload
  ) {
    switch (payload.action()) {
      case SET_TARGET_WEATHER -> converter.setTargetWeather(
        WeatherTarget.fromOrdinal(payload.value())
      );
      case EXECUTE_CONVERT -> {
        converter.setTargetWeather(WeatherTarget.fromOrdinal(payload.value()));
        converter.executeConvertWeather();
      }
      case CYCLE_REDSTONE_MODE -> converter.setRedstoneMode(
        converter.getRedstoneMode().next()
      );
    }
  }

  public static void handle(
    C2SWeatherConverterActionPayload payload,
    IPayloadContext context
  ) {
    context.enqueueWork(() -> {
      if (!(context.player() instanceof ServerPlayer player)) {
        return;
      }
      if (
        !(player.containerMenu instanceof WeatherConverterMenu menu) ||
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
          WeatherConverterBlockEntity converter)
      ) {
        return;
      }
      applyToBlockEntity(converter, payload);
      menu.broadcastChanges();
    });
  }
}
