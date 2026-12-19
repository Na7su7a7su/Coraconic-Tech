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
import aestastel.coraconic.client.ActiveMinerClientHandler;
import aestastel.coraconic.common.blockentity.mining.ActiveMinerBlockEntity;
import aestastel.coraconic.common.machine.upgrade.MachineUpgradeTable;
import aestastel.coraconic.common.machine.upgrade.MachineUpgradeType;
import aestastel.coraconic.common.mining.active.ActiveMinerState;
import aestastel.coraconic.common.mining.active.MinerFilterEntry;
import aestastel.coraconic.common.mining.active.MinerFilterMode;
import aestastel.coraconic.common.mining.active.RedstoneControlMode;
import aestastel.coraconic.common.mining.active.ReplaceDepletedPolicy;
import java.util.ArrayList;
import java.util.List;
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
 * 服务端到客户端的主动采矿机完整配置与运行状态快照同步包。
 */
public record S2CActiveMinerSyncPayload(
  int containerId,
  BlockPos masterPos,
  Direction facing,
  long energyStored,
  long energyCapacity,
  long maxEnergyInput,
  long blockEnergyBase,
  long blockEnergyReplace,
  int requiredTicks,
  int batchSize,
  int radius,
  int minY,
  int maxY,
  MinerFilterMode filterMode,
  List<MinerFilterEntry> filters,
  boolean silkTouch,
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
  boolean scanComplete,
  int miningProgress
)
  implements CustomPacketPayload
{

  public static final Type<S2CActiveMinerSyncPayload> TYPE = new Type<>(
    ResourceLocation.fromNamespaceAndPath(
      CoraconicTech.MODID,
      "active_miner_sync"
    )
  );

  public static final StreamCodec<
    RegistryFriendlyByteBuf,
    S2CActiveMinerSyncPayload
  > STREAM_CODEC = new StreamCodec<>() {
    @Override
    public S2CActiveMinerSyncPayload decode(RegistryFriendlyByteBuf buf) {
      return readFromBuf(buf);
    }

    @Override
    public void encode(
      RegistryFriendlyByteBuf buf,
      S2CActiveMinerSyncPayload value
    ) {
      writeToBuf(buf, value);
    }
  };

  public static void writeToBuf(
    RegistryFriendlyByteBuf buf,
    S2CActiveMinerSyncPayload payload
  ) {
    buf.writeVarInt(payload.containerId());
    buf.writeBlockPos(payload.masterPos());
    buf.writeEnum(payload.facing());
    buf.writeLong(payload.energyStored());
    buf.writeLong(payload.energyCapacity());
    buf.writeLong(payload.maxEnergyInput());
    buf.writeLong(payload.blockEnergyBase());
    buf.writeLong(payload.blockEnergyReplace());
    buf.writeVarInt(payload.requiredTicks());
    buf.writeVarInt(payload.batchSize());
    buf.writeVarInt(payload.radius());
    buf.writeInt(payload.minY());
    buf.writeInt(payload.maxY());
    buf.writeEnum(payload.filterMode());
    buf.writeVarInt(payload.filters().size());
    for (MinerFilterEntry entry : payload.filters()) {
      MinerFilterEntry.STREAM_CODEC.encode(buf, entry);
    }
    buf.writeBoolean(payload.silkTouch());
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
    buf.writeVarInt(payload.miningProgress());
  }

  public static S2CActiveMinerSyncPayload readFromBuf(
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
    int requiredTicks = buf.readVarInt();
    int batchSize = buf.readVarInt();
    int radius = buf.readVarInt();
    int minY = buf.readInt();
    int maxY = buf.readInt();
    MinerFilterMode filterMode = buf.readEnum(MinerFilterMode.class);
    int filterCount = Math.min(
      ActiveMinerBlockEntity.MAX_FILTERS,
      Math.max(0, buf.readVarInt())
    );
    List<MinerFilterEntry> filters = new ArrayList<>(filterCount);
    for (int i = 0; i < filterCount; i++) {
      filters.add(MinerFilterEntry.STREAM_CODEC.decode(buf));
    }
    boolean silkTouch = buf.readBoolean();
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
    int miningProgress = buf.readVarInt();
    return new S2CActiveMinerSyncPayload(
      containerId,
      masterPos,
      facing,
      energyStored,
      energyCapacity,
      maxEnergyInput,
      blockEnergyBase,
      blockEnergyReplace,
      requiredTicks,
      batchSize,
      radius,
      minY,
      maxY,
      filterMode,
      List.copyOf(filters),
      silkTouch,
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
      scanComplete,
      miningProgress
    );
  }

  public static S2CActiveMinerSyncPayload fromServer(
    int containerId,
    ActiveMinerBlockEntity miner
  ) {
    int speedCount = miner.getUpgradeCount(MachineUpgradeType.SPEED);
    int batchCount = miner.getUpgradeCount(MachineUpgradeType.BATCH);
    return new S2CActiveMinerSyncPayload(
      containerId,
      miner.getBlockPos(),
      miner.getFacing(),
      miner.getEnergyStoredLong(),
      miner.getCapacity(),
      miner.getMaxEnergyInput(),
      miner.effectiveBlockEnergy(false),
      miner.effectiveBlockEnergy(true),
      MachineUpgradeTable.effectiveProcessTime(
        ActiveMinerBlockEntity.BASE_TICKS_PER_BLOCK,
        speedCount
      ),
      MachineUpgradeTable.batchSize(batchCount),
      miner.getRadius(),
      miner.getMinY(),
      miner.getMaxY(),
      miner.getFilterMode(),
      List.copyOf(miner.getFilters()),
      miner.isSilkTouch(),
      miner.isReplaceBlocks(),
      miner.getReplaceDepletedPolicy(),
      miner.isAutoEject(),
      miner.getRedstoneMode(),
      miner.isParticlesEnabled(),
      miner.isRunning(),
      miner.getMinerState(),
      miner.getQueuedTargetCount(),
      miner.getScannedPositions(),
      miner.getTotalScanPositions(),
      miner.isScanComplete(),
      miner.getMiningProgress()
    );
  }

  @Override
  public Type<? extends CustomPacketPayload> type() {
    return TYPE;
  }

  public static void handle(
    S2CActiveMinerSyncPayload payload,
    IPayloadContext context
  ) {
    if (FMLEnvironment.dist == Dist.CLIENT) {
      context.enqueueWork(() -> ActiveMinerClientHandler.handleSync(payload));
    }
  }
}
