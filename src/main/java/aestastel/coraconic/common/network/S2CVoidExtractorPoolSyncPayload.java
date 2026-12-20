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
import aestastel.coraconic.client.VoidExtractorClientHandler;
import aestastel.coraconic.common.blockentity.mining.VoidExtractorCoreBlockEntity;
import aestastel.coraconic.common.mining.active.MinerFilterMode;
import aestastel.coraconic.common.mining.active.RedstoneControlMode;
import aestastel.coraconic.common.mining.voidextractor.VoidExtractorProfile;
import aestastel.coraconic.common.mining.voidextractor.VoidExtractorState;
import aestastel.coraconic.common.mining.voidextractor.VoidExtractorValidator.ModuleSummary;
import aestastel.coraconic.common.mining.voidextractor.VoidMiningPool;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.Nullable;

/**
 * S2C：同步虚空提矿机完整运行快照、结构状态、模块汇总、当前维度解锁矿池与过滤集合。
 */
public record S2CVoidExtractorPoolSyncPayload(
  int containerId,
  BlockPos corePos,
  VoidExtractorProfile profile,
  VoidExtractorState state,
  boolean structureFormed,
  boolean beamClear,
  @Nullable BlockPos blockedBeamPos,
  @Nullable BlockPos firstInvalidPos,
  String failureReasonKey,
  int missingOrWrongCount,
  boolean running,
  boolean hologramEnabled,
  RedstoneControlMode redstoneMode,
  long energyStored,
  long energyCapacity,
  long maxEnergyInput,
  long energyPerTick,
  int progress,
  int periodTicks,
  int activeOutputSlots,
  ModuleSummary summary,
  MinerFilterMode filterMode,
  List<ResourceLocation> filteredItems,
  double passRate,
  List<PoolEntryView> poolEntries
) implements CustomPacketPayload {

  public record PoolEntryView(
    ResourceLocation oreBlock,
    ResourceLocation normalDrop,
    int weight,
    int minCount,
    int maxCount
  ) {}

  public static final Type<S2CVoidExtractorPoolSyncPayload> TYPE = new Type<>(
    ResourceLocation.fromNamespaceAndPath(
      CoraconicTech.MODID,
      "void_extractor_pool_sync"
    )
  );

  public static final StreamCodec<
    RegistryFriendlyByteBuf,
    S2CVoidExtractorPoolSyncPayload
  > STREAM_CODEC = new StreamCodec<>() {
    @Override
    public S2CVoidExtractorPoolSyncPayload decode(RegistryFriendlyByteBuf buf) {
      return readFromBuf(buf);
    }

    @Override
    public void encode(
      RegistryFriendlyByteBuf buf,
      S2CVoidExtractorPoolSyncPayload payload
    ) {
      writeToBuf(buf, payload);
    }
  };

  @Override
  public Type<? extends CustomPacketPayload> type() {
    return TYPE;
  }

  public static S2CVoidExtractorPoolSyncPayload fromServer(
    int containerId,
    VoidExtractorCoreBlockEntity core
  ) {
    List<VoidMiningPool.Entry> unlocked = core.getUnlockedPoolEntries();
    List<PoolEntryView> views = new ArrayList<>(unlocked.size());
    for (VoidMiningPool.Entry entry : unlocked) {
      views.add(
        new PoolEntryView(
          entry.oreBlock(),
          entry.normalDrop(),
          entry.weight(),
          entry.minCount(),
          entry.maxCount()
        )
      );
    }
    return new S2CVoidExtractorPoolSyncPayload(
      containerId,
      core.getBlockPos(),
      core.getProfile(),
      core.getExtractorState(),
      core.isStructureFormed(),
      core.isBeamClear(),
      core.getBlockedBeamPos(),
      core.getFirstInvalidPos(),
      core.getFailureReasonKey(),
      core.getMissingOrWrongCount(),
      core.isRunning(),
      core.isHologramEnabled(),
      core.getRedstoneMode(),
      core.getEnergyStoredLong(),
      core.effectiveEnergyCapacity(),
      core.effectiveMaxEnergyInput(),
      core.effectiveEnergyPerTick(),
      core.getProgress(),
      core.effectivePeriodTicks(),
      core.getActiveOutputSlotCount(),
      core.getModuleSummary(),
      core.getFilterMode(),
      List.copyOf(core.getFilteredItems()),
      core.computePassRate(),
      List.copyOf(views)
    );
  }

  public static void writeToBuf(
    RegistryFriendlyByteBuf buf,
    S2CVoidExtractorPoolSyncPayload p
  ) {
    buf.writeVarInt(p.containerId);
    buf.writeBlockPos(p.corePos);
    buf.writeEnum(p.profile);
    buf.writeEnum(p.state);
    buf.writeBoolean(p.structureFormed);
    buf.writeBoolean(p.beamClear);
    buf.writeBoolean(p.blockedBeamPos != null);
    if (p.blockedBeamPos != null) {
      buf.writeBlockPos(p.blockedBeamPos);
    }
    buf.writeBoolean(p.firstInvalidPos != null);
    if (p.firstInvalidPos != null) {
      buf.writeBlockPos(p.firstInvalidPos);
    }
    buf.writeUtf(p.failureReasonKey, 128);
    buf.writeVarInt(p.missingOrWrongCount);
    buf.writeBoolean(p.running);
    buf.writeBoolean(p.hologramEnabled);
    buf.writeEnum(p.redstoneMode);
    buf.writeLong(p.energyStored);
    buf.writeLong(p.energyCapacity);
    buf.writeLong(p.maxEnergyInput);
    buf.writeLong(p.energyPerTick);
    buf.writeVarInt(p.progress);
    buf.writeVarInt(p.periodTicks);
    buf.writeVarInt(p.activeOutputSlots);
    buf.writeVarInt(p.summary.speed());
    buf.writeVarInt(p.summary.efficiency());
    buf.writeVarInt(p.summary.fortune());
    buf.writeVarInt(p.summary.precision());
    buf.writeVarInt(p.summary.buffer());
    buf.writeVarInt(p.summary.energyPorts());
    buf.writeVarInt(p.summary.itemPorts());
    buf.writeEnum(p.filterMode);
    buf.writeVarInt(p.filteredItems.size());
    for (ResourceLocation id : p.filteredItems) {
      buf.writeResourceLocation(id);
    }
    buf.writeDouble(p.passRate);
    buf.writeVarInt(p.poolEntries.size());
    for (PoolEntryView v : p.poolEntries) {
      buf.writeResourceLocation(v.oreBlock());
      buf.writeResourceLocation(v.normalDrop());
      buf.writeVarInt(v.weight());
      buf.writeVarInt(v.minCount());
      buf.writeVarInt(v.maxCount());
    }
  }

  public static S2CVoidExtractorPoolSyncPayload readFromBuf(
    RegistryFriendlyByteBuf buf
  ) {
    int containerId = buf.readVarInt();
    BlockPos corePos = buf.readBlockPos();
    VoidExtractorProfile profile = buf.readEnum(VoidExtractorProfile.class);
    VoidExtractorState state = buf.readEnum(VoidExtractorState.class);
    boolean formed = buf.readBoolean();
    boolean beamClear = buf.readBoolean();
    BlockPos blockedBeamPos = buf.readBoolean() ? buf.readBlockPos() : null;
    BlockPos firstInvalidPos = buf.readBoolean() ? buf.readBlockPos() : null;
    String failureReasonKey = buf.readUtf(128);
    int missingOrWrongCount = buf.readVarInt();
    boolean running = buf.readBoolean();
    boolean hologramEnabled = buf.readBoolean();
    RedstoneControlMode redstoneMode = buf.readEnum(RedstoneControlMode.class);
    long energyStored = buf.readLong();
    long energyCapacity = buf.readLong();
    long maxEnergyInput = buf.readLong();
    long energyPerTick = buf.readLong();
    int progress = buf.readVarInt();
    int periodTicks = buf.readVarInt();
    int activeOutputSlots = buf.readVarInt();
    ModuleSummary summary = new ModuleSummary(
      buf.readVarInt(),
      buf.readVarInt(),
      buf.readVarInt(),
      buf.readVarInt(),
      buf.readVarInt(),
      buf.readVarInt(),
      buf.readVarInt()
    );
    MinerFilterMode filterMode = buf.readEnum(MinerFilterMode.class);
    int filterCount = Math.min(4096, Math.max(0, buf.readVarInt()));
    List<ResourceLocation> filtered = new ArrayList<>(filterCount);
    for (int i = 0; i < filterCount; i++) {
      filtered.add(buf.readResourceLocation());
    }
    double passRate = buf.readDouble();
    int poolCount = Math.min(4096, Math.max(0, buf.readVarInt()));
    List<PoolEntryView> poolEntries = new ArrayList<>(poolCount);
    for (int i = 0; i < poolCount; i++) {
      poolEntries.add(
        new PoolEntryView(
          buf.readResourceLocation(),
          buf.readResourceLocation(),
          buf.readVarInt(),
          buf.readVarInt(),
          buf.readVarInt()
        )
      );
    }
    return new S2CVoidExtractorPoolSyncPayload(
      containerId,
      corePos,
      profile,
      state,
      formed,
      beamClear,
      blockedBeamPos,
      firstInvalidPos,
      failureReasonKey,
      missingOrWrongCount,
      running,
      hologramEnabled,
      redstoneMode,
      energyStored,
      energyCapacity,
      maxEnergyInput,
      energyPerTick,
      progress,
      periodTicks,
      activeOutputSlots,
      summary,
      filterMode,
      List.copyOf(filtered),
      passRate,
      List.copyOf(poolEntries)
    );
  }

  public static void handle(
    S2CVoidExtractorPoolSyncPayload payload,
    IPayloadContext context
  ) {
    context.enqueueWork(() -> VoidExtractorClientHandler.handleSync(payload));
  }
}
