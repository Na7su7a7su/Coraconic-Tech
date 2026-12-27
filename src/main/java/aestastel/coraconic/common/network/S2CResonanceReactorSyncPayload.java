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
import aestastel.coraconic.client.renderer.reactor.ResonanceReactorHologramRenderer;
import aestastel.coraconic.common.block.reactor.ResonanceReactorControllerBlock;
import aestastel.coraconic.common.blockentity.reactor.ResonanceReactorBlockEntity;
import aestastel.coraconic.common.menu.ResonanceReactorMenu;
import aestastel.coraconic.common.mining.active.RedstoneControlMode;
import aestastel.coraconic.common.reactor.ResonanceReactorState;
import aestastel.coraconic.common.reactor.ResonanceReactorStructure.ReactorBounds;
import aestastel.coraconic.common.reactor.ResonanceReactorTier;
import aestastel.coraconic.common.reactor.ResonanceReactorValidator.ReactorSummary;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.Nullable;

/**
 * S2C：同步 5×5×5 共振热核反应堆完整状态、能量、冷却液、温度与结构统计。
 */
public record S2CResonanceReactorSyncPayload(
  int containerId,
  BlockPos controllerPos,
  Direction facing,
  ResonanceReactorTier tier,
  ReactorBounds bounds,
  boolean structureFormed,
  @Nullable BlockPos firstInvalidPos,
  String failureReasonKey,
  int invalidCount,
  ResonanceReactorState state,
  boolean running,
  boolean scrammed,
  boolean hologramEnabled,
  RedstoneControlMode redstoneMode,
  int controlRodInsertion,
  long energyStored,
  long energyCapacity,
  long powerPerTick,
  double temperature,
  int activeBurnColumns,
  ReactorSummary summary,
  FluidStack coolantFluid,
  int coolantCapacity
) implements CustomPacketPayload {

  public static final Type<S2CResonanceReactorSyncPayload> TYPE = new Type<>(
    ResourceLocation.fromNamespaceAndPath(
      CoraconicTech.MODID,
      "resonance_reactor_sync"
    )
  );

  public static final StreamCodec<
    RegistryFriendlyByteBuf,
    S2CResonanceReactorSyncPayload
  > STREAM_CODEC = new StreamCodec<>() {
    @Override
    public S2CResonanceReactorSyncPayload decode(RegistryFriendlyByteBuf buf) {
      return readFromBuf(buf);
    }

    @Override
    public void encode(
      RegistryFriendlyByteBuf buf,
      S2CResonanceReactorSyncPayload payload
    ) {
      writeToBuf(buf, payload);
    }
  };

  @Override
  public Type<? extends CustomPacketPayload> type() {
    return TYPE;
  }

  public static void writeToBuf(
    RegistryFriendlyByteBuf buf,
    S2CResonanceReactorSyncPayload p
  ) {
    buf.writeInt(p.containerId);
    buf.writeBlockPos(p.controllerPos);
    buf.writeEnum(p.facing);
    buf.writeEnum(p.tier);
    buf.writeVarInt(p.bounds.minDx());
    buf.writeVarInt(p.bounds.maxDx());
    buf.writeVarInt(p.bounds.minDy());
    buf.writeVarInt(p.bounds.maxDy());
    buf.writeVarInt(p.bounds.minDz());
    buf.writeVarInt(p.bounds.maxDz());
    buf.writeBoolean(p.structureFormed);
    buf.writeBoolean(p.firstInvalidPos != null);
    if (p.firstInvalidPos != null) {
      buf.writeBlockPos(p.firstInvalidPos);
    }
    buf.writeUtf(p.failureReasonKey);
    buf.writeVarInt(p.invalidCount);
    buf.writeEnum(p.state);
    buf.writeBoolean(p.running);
    buf.writeBoolean(p.scrammed);
    buf.writeBoolean(p.hologramEnabled);
    buf.writeEnum(p.redstoneMode);
    buf.writeVarInt(p.controlRodInsertion);
    buf.writeLong(p.energyStored);
    buf.writeLong(p.energyCapacity);
    buf.writeLong(p.powerPerTick);
    buf.writeDouble(p.temperature);
    buf.writeVarInt(p.activeBurnColumns);

    ReactorSummary s = p.summary;
    buf.writeVarInt(s.fuelColumns());
    buf.writeDouble(s.totalPowerAdjacency());
    buf.writeDouble(s.totalHeatAdjacency());
    buf.writeDouble(s.moderatorPowerMultiplier());
    buf.writeDouble(s.passiveCoolingPerTick());
    buf.writeVarInt(s.energyOutputPorts());
    buf.writeVarInt(s.itemInputPorts());
    buf.writeVarInt(s.itemOutputPorts());
    buf.writeVarInt(s.fluidInputPorts());
    buf.writeVarInt(s.innerW());
    buf.writeVarInt(s.innerH());
    buf.writeVarInt(s.innerD());

    FluidStack.OPTIONAL_STREAM_CODEC.encode(buf, p.coolantFluid);
    buf.writeVarInt(p.coolantCapacity);
  }

  public static S2CResonanceReactorSyncPayload readFromBuf(
    RegistryFriendlyByteBuf buf
  ) {
    int containerId = buf.readInt();
    BlockPos controllerPos = buf.readBlockPos();
    Direction facing = buf.readEnum(Direction.class);
    ResonanceReactorTier tier = buf.readEnum(ResonanceReactorTier.class);
    ReactorBounds bounds = new ReactorBounds(
      buf.readVarInt(),
      buf.readVarInt(),
      buf.readVarInt(),
      buf.readVarInt(),
      buf.readVarInt(),
      buf.readVarInt()
    );
    boolean formed = buf.readBoolean();
    BlockPos firstInvalid = buf.readBoolean() ? buf.readBlockPos() : null;
    String failKey = buf.readUtf();
    int invalidCount = buf.readVarInt();
    ResonanceReactorState state = buf.readEnum(ResonanceReactorState.class);
    boolean running = buf.readBoolean();
    boolean scrammed = buf.readBoolean();
    boolean hologram = buf.readBoolean();
    RedstoneControlMode rs = buf.readEnum(RedstoneControlMode.class);
    int controlRod = buf.readVarInt();
    long energy = buf.readLong();
    long capacity = buf.readLong();
    long power = buf.readLong();
    double temp = buf.readDouble();
    int activeCols = buf.readVarInt();

    ReactorSummary summary = new ReactorSummary(
      buf.readVarInt(),
      buf.readDouble(),
      buf.readDouble(),
      buf.readDouble(),
      buf.readDouble(),
      buf.readVarInt(),
      buf.readVarInt(),
      buf.readVarInt(),
      buf.readVarInt(),
      buf.readVarInt(),
      buf.readVarInt(),
      buf.readVarInt()
    );

    FluidStack fluid = FluidStack.OPTIONAL_STREAM_CODEC.decode(buf);
    int coolantCap = buf.readVarInt();

    return new S2CResonanceReactorSyncPayload(
      containerId,
      controllerPos,
      facing,
      tier,
      bounds,
      formed,
      firstInvalid,
      failKey,
      invalidCount,
      state,
      running,
      scrammed,
      hologram,
      rs,
      controlRod,
      energy,
      capacity,
      power,
      temp,
      activeCols,
      summary,
      fluid,
      coolantCap
    );
  }

  public static S2CResonanceReactorSyncPayload fromServer(
    int containerId,
    ResonanceReactorBlockEntity reactor
  ) {
    Direction facing = reactor
      .getBlockState()
      .hasProperty(ResonanceReactorControllerBlock.FACING)
      ? reactor.getBlockState().getValue(ResonanceReactorControllerBlock.FACING)
      : Direction.NORTH;
    return new S2CResonanceReactorSyncPayload(
      containerId,
      reactor.getBlockPos(),
      facing,
      reactor.getTier(),
      reactor.getDiscoveredBounds(),
      reactor.isStructureFormed(),
      reactor.getFirstInvalidPos(),
      reactor.getFailureReasonKey(),
      reactor.getInvalidCount(),
      reactor.getState(),
      reactor.isRunning(),
      reactor.isScrammed(),
      reactor.isHologramEnabled(),
      reactor.getRedstoneMode(),
      reactor.getControlRodInsertion(),
      reactor.getEnergyStorage().getEnergyStoredLong(),
      reactor.getEnergyStorage().getCapacityLong(),
      reactor.getCurrentPowerPerTick(),
      reactor.getTemperature(),
      reactor.getActiveBurnColumns(),
      reactor.getSummary(),
      reactor.getCoolantTank().getFluid().copy(),
      reactor.getCoolantTank().getCapacity()
    );
  }

  public static void handle(
    S2CResonanceReactorSyncPayload payload,
    IPayloadContext context
  ) {
    context.enqueueWork(() -> {
      Minecraft mc = Minecraft.getInstance();
      if (mc.level != null) {
        ResonanceReactorHologramRenderer.setPreviewState(
          mc.level.dimension(),
          payload.controllerPos,
          payload.facing,
          payload.bounds,
          payload.hologramEnabled
        );
      }
      if (
        mc.player != null &&
        mc.player.containerMenu instanceof ResonanceReactorMenu menu &&
        menu.containerId == payload.containerId
      ) {
        menu.applyServerSync(payload);
      }
    });
  }
}
