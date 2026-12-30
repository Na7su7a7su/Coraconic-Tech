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
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * 服务端 → 客户端：高能中微子奇点聚变堆实时遥测与全息状态同步包。
 */
public record S2CSingularityReactorSyncPayload(
  int containerId,
  BlockPos pos,
  Direction facing,
  boolean structureFormed,
  int stateId,
  long energyStored,
  long ignitionProgress,
  int tuningPercent,
  int temperatureTenths,
  int stabilityPermille,
  long grossOutput,
  long fieldDrain,
  long netOutput,
  int catalystTier,
  int evacuationTicks,
  int quenchTicks,
  int highFluxPortCount,
  boolean hologramEnabled,
  String errorKey,
  FluidStack fuelFluid,
  FluidStack coolantFluid
) implements CustomPacketPayload {

  public static final Type<S2CSingularityReactorSyncPayload> TYPE = new Type<>(
    ResourceLocation.fromNamespaceAndPath(
      CoraconicTech.MODID,
      "singularity_reactor_sync"
    )
  );

  public static final StreamCodec<
    RegistryFriendlyByteBuf,
    S2CSingularityReactorSyncPayload
  > STREAM_CODEC = StreamCodec.of(
    S2CSingularityReactorSyncPayload::encode,
    S2CSingularityReactorSyncPayload::decode
  );

  private static void encode(
    RegistryFriendlyByteBuf buf,
    S2CSingularityReactorSyncPayload msg
  ) {
    buf.writeVarInt(msg.containerId);
    buf.writeBlockPos(msg.pos);
    buf.writeVarInt(msg.facing.get3DDataValue());
    buf.writeBoolean(msg.structureFormed);
    buf.writeVarInt(msg.stateId);
    buf.writeVarLong(msg.energyStored);
    buf.writeVarLong(msg.ignitionProgress);
    buf.writeVarInt(msg.tuningPercent);
    buf.writeVarInt(msg.temperatureTenths);
    buf.writeVarInt(msg.stabilityPermille);
    buf.writeVarLong(msg.grossOutput);
    buf.writeVarLong(msg.fieldDrain);
    buf.writeVarLong(msg.netOutput);
    buf.writeVarInt(msg.catalystTier);
    buf.writeVarInt(msg.evacuationTicks);
    buf.writeVarInt(msg.quenchTicks);
    buf.writeVarInt(msg.highFluxPortCount);
    buf.writeBoolean(msg.hologramEnabled);
    buf.writeUtf(msg.errorKey);
    FluidStack.OPTIONAL_STREAM_CODEC.encode(buf, msg.fuelFluid);
    FluidStack.OPTIONAL_STREAM_CODEC.encode(buf, msg.coolantFluid);
  }

  private static S2CSingularityReactorSyncPayload decode(
    RegistryFriendlyByteBuf buf
  ) {
    int containerId = buf.readVarInt();
    BlockPos pos = buf.readBlockPos();
    Direction facing = Direction.from3DDataValue(buf.readVarInt());
    boolean formed = buf.readBoolean();
    int stateId = buf.readVarInt();
    long energy = buf.readVarLong();
    long ignition = buf.readVarLong();
    int tuning = buf.readVarInt();
    int tempTenths = buf.readVarInt();
    int stabilityPermille = buf.readVarInt();
    long gross = buf.readVarLong();
    long field = buf.readVarLong();
    long net = buf.readVarLong();
    int catTier = buf.readVarInt();
    int evac = buf.readVarInt();
    int quench = buf.readVarInt();
    int hfPorts = buf.readVarInt();
    boolean holo = buf.readBoolean();
    String err = buf.readUtf();
    FluidStack fuel = FluidStack.OPTIONAL_STREAM_CODEC.decode(buf);
    FluidStack coolant = FluidStack.OPTIONAL_STREAM_CODEC.decode(buf);
    return new S2CSingularityReactorSyncPayload(
      containerId,
      pos,
      facing,
      formed,
      stateId,
      energy,
      ignition,
      tuning,
      tempTenths,
      stabilityPermille,
      gross,
      field,
      net,
      catTier,
      evac,
      quench,
      hfPorts,
      holo,
      err,
      fuel,
      coolant
    );
  }

  public static S2CSingularityReactorSyncPayload fromServer(
    int containerId,
    SingularityReactorBlockEntity be
  ) {
    return new S2CSingularityReactorSyncPayload(
      containerId,
      be.getBlockPos(),
      be.getFacing(),
      be.isStructureFormed(),
      be.getState().id(),
      be.getEnergyStoredLong(),
      be.getIgnitionProgress(),
      be.getTuningPercent(),
      (int) Math.round(be.getTemperature() * 10.0D),
      (int) Math.round(be.getStability() * 10.0D),
      be.getLastGrossOutput(),
      be.getLastFieldDrain(),
      be.getLastNetOutput(),
      be.getActiveCatalystTier(),
      be.getEvacuationTicksRemaining(),
      be.getQuenchTicksRemaining(),
      be.getHighFluxPortCount(),
      be.isHologramEnabled(),
      be.getValidationErrorKey(),
      be.getFuelTank().getFluid().copy(),
      be.getCoolantTank().getFluid().copy()
    );
  }

  @Override
  public Type<? extends CustomPacketPayload> type() {
    return TYPE;
  }

  public static void handle(
    S2CSingularityReactorSyncPayload payload,
    IPayloadContext context
  ) {
    if (!FMLEnvironment.dist.isClient()) {
      return;
    }
    context.enqueueWork(() ->
      aestastel.coraconic.client.renderer.fusion.SingularityReactorHologramRenderer.handleClientSync(
        payload
      )
    );
  }
}
