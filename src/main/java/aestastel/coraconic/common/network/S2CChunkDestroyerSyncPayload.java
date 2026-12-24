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
import aestastel.coraconic.client.ChunkDestroyerClientHandler;
import aestastel.coraconic.common.blockentity.mining.ChunkDestroyerBlockEntity;
import aestastel.coraconic.common.mining.active.ActiveMinerState;
import aestastel.coraconic.common.mining.active.RedstoneControlMode;
import aestastel.coraconic.common.mining.active.ReplaceDepletedPolicy;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * 服务端到客户端的区块破坏器完整配置与运行状态快照同步包。
 */
public record S2CChunkDestroyerSyncPayload(
  int containerId,
  BlockPos masterPos,
  Direction facing,
  long energyStored,
  long energyCapacity,
  long maxEnergyInput,
  long blockEnergyBase,
  long blockEnergyReplace,
  int blocksPerTick,
  int negX,
  int posX,
  int negZ,
  int posZ,
  boolean silkTouch,
  boolean voidOutput,
  boolean replaceBlocks,
  ReplaceDepletedPolicy replacePolicy,
  boolean autoEject,
  RedstoneControlMode redstoneMode,
  boolean particles,
  boolean running,
  ActiveMinerState minerState,
  int queuedTargets,
  long scannedPositions,
  long totalScanPositions,
  boolean scanComplete
)
  implements CustomPacketPayload
{

  public static final Type<S2CChunkDestroyerSyncPayload> TYPE = new Type<>(
    ResourceLocation.fromNamespaceAndPath(
      CoraconicTech.MODID,
      "chunk_destroyer_sync"
    )
  );

  public static final StreamCodec<
    RegistryFriendlyByteBuf,
    S2CChunkDestroyerSyncPayload
  > STREAM_CODEC = new StreamCodec<>() {
    @Override
    public S2CChunkDestroyerSyncPayload decode(RegistryFriendlyByteBuf buf) {
      return readFromBuf(buf);
    }

    @Override
    public void encode(
      RegistryFriendlyByteBuf buf,
      S2CChunkDestroyerSyncPayload value
    ) {
      writeToBuf(buf, value);
    }
  };

  public static void writeToBuf(
    RegistryFriendlyByteBuf buf,
    S2CChunkDestroyerSyncPayload payload
  ) {
    buf.writeVarInt(payload.containerId());
    buf.writeBlockPos(payload.masterPos());
    buf.writeEnum(payload.facing());
    buf.writeLong(payload.energyStored());
    buf.writeLong(payload.energyCapacity());
    buf.writeLong(payload.maxEnergyInput());
    buf.writeLong(payload.blockEnergyBase());
    buf.writeLong(payload.blockEnergyReplace());
    buf.writeVarInt(payload.blocksPerTick());
    buf.writeVarInt(payload.negX());
    buf.writeVarInt(payload.posX());
    buf.writeVarInt(payload.negZ());
    buf.writeVarInt(payload.posZ());
    buf.writeBoolean(payload.silkTouch());
    buf.writeBoolean(payload.voidOutput());
    buf.writeBoolean(payload.replaceBlocks());
    buf.writeEnum(payload.replacePolicy());
    buf.writeBoolean(payload.autoEject());
    buf.writeEnum(payload.redstoneMode());
    buf.writeBoolean(payload.particles());
    buf.writeBoolean(payload.running());
    buf.writeEnum(payload.minerState());
    buf.writeVarInt(payload.queuedTargets());
    buf.writeLong(payload.scannedPositions());
    buf.writeLong(payload.totalScanPositions());
    buf.writeBoolean(payload.scanComplete());
  }

  public static S2CChunkDestroyerSyncPayload readFromBuf(
    RegistryFriendlyByteBuf buf
  ) {
    int containerId = buf.readVarInt();
    BlockPos masterPos = buf.readBlockPos();
    Direction facing = buf.readEnum(Direction.class);
    long energyStored = buf.readLong();
    long energyCapacity = buf.readLong();
    long maxEnergyInput = buf.readLong();
    long blockEnergyBase = buf.readLong();
    long blockEnergyReplace = buf.readLong();
    int blocksPerTick = buf.readVarInt();
    int negX = buf.readVarInt();
    int posX = buf.readVarInt();
    int negZ = buf.readVarInt();
    int posZ = buf.readVarInt();
    boolean silkTouch = buf.readBoolean();
    boolean voidOutput = buf.readBoolean();
    boolean replaceBlocks = buf.readBoolean();
    ReplaceDepletedPolicy replacePolicy = buf.readEnum(
      ReplaceDepletedPolicy.class
    );
    boolean autoEject = buf.readBoolean();
    RedstoneControlMode redstoneMode = buf.readEnum(RedstoneControlMode.class);
    boolean particles = buf.readBoolean();
    boolean running = buf.readBoolean();
    ActiveMinerState minerState = buf.readEnum(ActiveMinerState.class);
    int queuedTargets = buf.readVarInt();
    long scannedPositions = buf.readLong();
    long totalScanPositions = buf.readLong();
    boolean scanComplete = buf.readBoolean();
    return new S2CChunkDestroyerSyncPayload(
      containerId,
      masterPos,
      facing,
      energyStored,
      energyCapacity,
      maxEnergyInput,
      blockEnergyBase,
      blockEnergyReplace,
      blocksPerTick,
      negX,
      posX,
      negZ,
      posZ,
      silkTouch,
      voidOutput,
      replaceBlocks,
      replacePolicy,
      autoEject,
      redstoneMode,
      particles,
      running,
      minerState,
      queuedTargets,
      scannedPositions,
      totalScanPositions,
      scanComplete
    );
  }

  public static S2CChunkDestroyerSyncPayload fromServer(
    int containerId,
    ChunkDestroyerBlockEntity destroyer
  ) {
    return new S2CChunkDestroyerSyncPayload(
      containerId,
      destroyer.getBlockPos(),
      destroyer.getFacing(),
      destroyer.getEnergyStoredLong(),
      destroyer.getCapacity(),
      destroyer.getMaxEnergyInput(),
      destroyer.effectiveBlockEnergy(false),
      destroyer.effectiveBlockEnergy(true),
      destroyer.effectiveBlocksPerTick(),
      destroyer.getNegX(),
      destroyer.getPosX(),
      destroyer.getNegZ(),
      destroyer.getPosZ(),
      destroyer.isSilkTouch(),
      destroyer.isVoidOutput(),
      destroyer.isReplaceBlocks(),
      destroyer.getReplaceDepletedPolicy(),
      destroyer.isAutoEject(),
      destroyer.getRedstoneMode(),
      destroyer.isParticlesEnabled(),
      destroyer.isRunning(),
      destroyer.getMinerState(),
      destroyer.getQueuedTargetCount(),
      destroyer.getScannedPositions(),
      destroyer.getTotalScanPositions(),
      destroyer.isScanComplete()
    );
  }

  public int totalChunks() {
    return (this.negX + this.posX + 1) * (this.negZ + this.posZ + 1);
  }

  @Override
  public Type<? extends CustomPacketPayload> type() {
    return TYPE;
  }

  public static void handle(
    S2CChunkDestroyerSyncPayload payload,
    IPayloadContext context
  ) {
    if (FMLEnvironment.dist == Dist.CLIENT) {
      context.enqueueWork(() -> ChunkDestroyerClientHandler.handleSync(payload));
    }
  }
}
