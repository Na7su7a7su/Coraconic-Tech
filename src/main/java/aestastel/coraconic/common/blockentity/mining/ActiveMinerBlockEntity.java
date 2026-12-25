/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.blockentity.mining;

import aestastel.coraconic.common.block.mining.ActiveMinerBlock;
import aestastel.coraconic.common.block.mining.ActiveMinerPartBlock;
import aestastel.coraconic.common.block.mining.RangeBoundaryBlock;
import aestastel.coraconic.common.energy.ModEnergyStorage;
import aestastel.coraconic.common.machine.upgrade.MachineUpgradeConfigurable;
import aestastel.coraconic.common.machine.upgrade.MachineUpgradeHolder;
import aestastel.coraconic.common.machine.upgrade.MachineUpgradeTable;
import aestastel.coraconic.common.machine.upgrade.MachineUpgradeType;
import aestastel.coraconic.common.menu.ActiveMinerMenu;
import aestastel.coraconic.common.mining.active.ActiveMinerBackfillResolver;
import aestastel.coraconic.common.mining.active.ActiveMinerSolidifier;
import aestastel.coraconic.common.mining.active.ActiveMinerState;
import aestastel.coraconic.common.mining.active.ActiveMinerStructure;
import aestastel.coraconic.common.mining.active.MiningBoundarySealer;
import aestastel.coraconic.common.mining.active.MiningChunkLoader;
import aestastel.coraconic.common.mining.active.MiningDewaterer;
import aestastel.coraconic.common.mining.active.MiningFastScanner;
import aestastel.coraconic.common.mining.active.MinerFilterEntry;
import aestastel.coraconic.common.mining.active.MinerFilterMatcher;
import aestastel.coraconic.common.mining.active.MinerFilterMode;
import aestastel.coraconic.common.mining.active.RedstoneControlMode;
import aestastel.coraconic.common.mining.active.ReplaceDepletedPolicy;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

/**
 * 主动采矿机唯一核心方块实体。
 *
 * <p>负责能源缓存、31 格物品栏（27 输出 + 3 替换供给 + 1 放电槽）、升级插件倍率、
 * 分帧流式扫描游标、安全底线保护、过滤匹配、真实战利品生成、原位替换与自动弹出。
 */
public class ActiveMinerBlockEntity
  extends BlockEntity
  implements Container, MachineUpgradeConfigurable, MenuProvider
{

  public static final long BASE_ENERGY_CAPACITY = 2_000_000L;
  public static final long BASE_MAX_ENERGY_INPUT = 50_000L;
  public static final int BASE_TICKS_PER_BLOCK = 20;
  public static final long BASE_ENERGY_PER_BLOCK = 1_000L;
  public static final int SILK_TOUCH_ENERGY_MULTIPLIER = 4;
  public static final long REPLACE_EXTRA_ENERGY_PER_BLOCK = 200L;
  public static final long SOLIDIFY_ENERGY_PER_BLOCK = 200L;
  public static final int SCAN_CHECKS_PER_TICK = 512;
  public static final int MAX_SCAN_QUEUE_SIZE = 4_096;
  public static final int AUTO_EJECT_INTERVAL_TICKS = 1;

  public static final int OUTPUT_SLOT_START = 0;
  public static final int OUTPUT_SLOT_COUNT = 27;
  public static final int REPLACE_SLOT_START = OUTPUT_SLOT_START + OUTPUT_SLOT_COUNT;
  public static final int REPLACE_SLOT_COUNT = 3;
  public static final int DISCHARGE_SLOT = REPLACE_SLOT_START + REPLACE_SLOT_COUNT;
  public static final int SLOT_COUNT = DISCHARGE_SLOT + 1;

  public static final int MIN_RADIUS = 1;
  public static final int MAX_RADIUS = 32;
  public static final int DEFAULT_RADIUS = 16;
  public static final int DEFAULT_MIN_Y = -64;
  public static final int DEFAULT_MAX_Y = 64;
  public static final int MAX_FILTERS = 32;

  private final ModEnergyStorage energyStorage;
  private final MachineUpgradeHolder upgrades;
  private final ItemStackHandler inventory;
  private final IEnergyStorage portEnergyHandler;
  private final IItemHandler portItemHandler;

  // 配置参数
  private int radius = DEFAULT_RADIUS;
  private int minY = DEFAULT_MIN_Y;
  private int maxY = DEFAULT_MAX_Y;
  private MinerFilterMode filterMode = MinerFilterMode.WHITELIST;
  private final List<MinerFilterEntry> filters = new ArrayList<>();
  private boolean silkTouch = false;
  private boolean replaceBlocks = false;
  private ReplaceDepletedPolicy replaceDepletedPolicy = ReplaceDepletedPolicy.WAIT;
  private boolean autoEject = true;
  private RedstoneControlMode redstoneMode = RedstoneControlMode.IGNORE;
  private boolean particles = true;
  private boolean running = true;

  // 运行状态与扫描游标
  private ActiveMinerState state = ActiveMinerState.IDLE;
  private int miningProgress = 0;
  private int ejectCooldown = 0;
  private boolean scanInitialized = false;
  private boolean scanComplete = false;
  private int scanX;
  private int scanY;
  private int scanZ;
  private long scannedPositions = 0L;
  private long totalScanPositions = 0L;

  // 原始环形长整型队列（零装箱）
  private final long[] scanQueue = new long[MAX_SCAN_QUEUE_SIZE];
  private int queueHead = 0;
  private int queueSize = 0;
  private int lastSolidificationCount = 0;
  private int lastBoundaryCount = 0;
  private int lastDewateringCount = 0;
  private final LongSet forcedChunks = new LongOpenHashSet();

  private @Nullable MinerFilterMatcher compiledMatcher;

  public ActiveMinerBlockEntity(
    BlockEntityType<?> type,
    BlockPos pos,
    BlockState blockState
  ) {
    super(type, pos, blockState);
    this.inventory = new ItemStackHandler(SLOT_COUNT) {
      @Override
      protected void onContentsChanged(int slot) {
        ActiveMinerBlockEntity.this.setChanged();
      }
    };
    this.energyStorage = new ModEnergyStorage(
      BASE_ENERGY_CAPACITY,
      BASE_MAX_ENERGY_INPUT,
      0L,
      this::setChanged
    );
    this.upgrades = new MachineUpgradeHolder(
      EnumSet.allOf(MachineUpgradeType.class),
      this::onUpgradesChanged
    );
    this.portEnergyHandler = new ReceiveOnlyEnergyView(this.energyStorage);
    this.portItemHandler = new PortItemHandler();
    resetDefaultFilters();
  }

  private void resetDefaultFilters() {
    this.filters.clear();
    this.filters.add(MinerFilterEntry.tag("c:ores"));
    this.compiledMatcher = null;
  }

  private void onUpgradesChanged() {
    syncEnergyUpgrades();
    int solidificationCount = this.upgrades.getCount(
      MachineUpgradeType.SOLIDIFICATION
    );
    int boundaryCount = this.upgrades.getCount(MachineUpgradeType.BOUNDARY);
    int dewateringCount = this.upgrades.getCount(MachineUpgradeType.DEWATERING);
    boolean triggerRescan = false;
    if (solidificationCount != this.lastSolidificationCount) {
      this.lastSolidificationCount = solidificationCount;
      if (solidificationCount > 0 && this.scanInitialized) {
        triggerRescan = true;
      }
    }
    if (boundaryCount != this.lastBoundaryCount) {
      this.lastBoundaryCount = boundaryCount;
      if (boundaryCount > 0 && this.scanInitialized) {
        triggerRescan = true;
      }
    }
    if (dewateringCount != this.lastDewateringCount) {
      this.lastDewateringCount = dewateringCount;
      if (dewateringCount > 0 && this.scanInitialized) {
        triggerRescan = true;
      }
    }
    if (triggerRescan) {
      rescan();
    }
    setChanged();
  }

  private void syncEnergyUpgrades() {
    int storageCount = this.upgrades.getCount(MachineUpgradeType.ENERGY_STORAGE);
    this.energyStorage.setCapacity(
      MachineUpgradeTable.effectiveEnergyCapacity(BASE_ENERGY_CAPACITY, storageCount)
    );
    this.energyStorage.setMaxReceive(
      MachineUpgradeTable.effectiveEnergyCapacity(BASE_MAX_ENERGY_INPUT, storageCount)
    );
  }

  @Override
  public void onLoad() {
    super.onLoad();
    syncEnergyUpgrades();
    this.lastSolidificationCount = this.upgrades.getCount(
      MachineUpgradeType.SOLIDIFICATION
    );
    this.lastBoundaryCount = this.upgrades.getCount(
      MachineUpgradeType.BOUNDARY
    );
    this.lastDewateringCount = this.upgrades.getCount(
      MachineUpgradeType.DEWATERING
    );
    if (this.level != null) {
      clampHeightBounds();
    }
  }

  public void tick() {
    if (!(this.level instanceof ServerLevel serverLevel)) {
      return;
    }

    drainDischargeSlot();

    if (this.autoEject) {
      if (++this.ejectCooldown >= AUTO_EJECT_INTERVAL_TICKS) {
        this.ejectCooldown = 0;
        ejectOutputItems(serverLevel);
      }
    }

    if (!this.running || isRedstoneBlocked(serverLevel)) {
      releaseForcedChunks(serverLevel);
      if (this.state != ActiveMinerState.IDLE) {
        this.state = ActiveMinerState.IDLE;
        setChanged();
      }
      return;
    }

    if (!this.scanInitialized) {
      resetScanStateInternal();
    }

    if (this.scanComplete && this.queueSize == 0) {
      releaseForcedChunks(serverLevel);
    } else {
      syncForcedChunks(serverLevel);
    }

    if (!this.scanComplete && this.queueSize < MAX_SCAN_QUEUE_SIZE) {
      advanceScanCursor(serverLevel);
    }

    if (this.queueSize == 0) {
      ActiveMinerState nextState = this.scanComplete
        ? ActiveMinerState.FINISHED
        : ActiveMinerState.SCANNING;
      if (nextState == ActiveMinerState.FINISHED) {
        releaseForcedChunks(serverLevel);
      }
      if (this.state != nextState || this.miningProgress != 0) {
        this.state = nextState;
        this.miningProgress = 0;
        setChanged();
      }
      return;
    }

    MinerFilterMatcher matcher = getMatcher();
    discardInvalidFrontTargets(serverLevel, matcher, 16);
    if (this.queueSize == 0) {
      ActiveMinerState nextState = this.scanComplete
        ? ActiveMinerState.FINISHED
        : ActiveMinerState.SCANNING;
      if (nextState == ActiveMinerState.FINISHED) {
        releaseForcedChunks(serverLevel);
      }
      if (this.state != nextState || this.miningProgress != 0) {
        this.state = nextState;
        this.miningProgress = 0;
        setChanged();
      }
      return;
    }

    // 停滞前提前检查关键前置条件，保证面板状态直观准确（回填升级仅作用于 c:ores 矿石；凝固/除水作用于对应流体与水生植物）
    boolean hasBackfill = this.upgrades.getCount(MachineUpgradeType.BACKFILL) > 0;
    boolean hasSolidification =
      this.upgrades.getCount(MachineUpgradeType.SOLIDIFICATION) > 0;
    boolean hasDewatering =
      this.upgrades.getCount(MachineUpgradeType.DEWATERING) > 0;
    BlockPos frontPos = BlockPos.of(peekQueue());
    boolean frontLoaded = serverLevel.isLoaded(frontPos);
    BlockState frontState = frontLoaded
      ? serverLevel.getBlockState(frontPos)
      : Blocks.AIR.defaultBlockState();
    boolean frontIsDewater =
      hasDewatering &&
      frontLoaded &&
      MiningDewaterer.isDewaterTarget(frontState);
    boolean frontIsFluid =
      frontIsDewater ||
      (hasSolidification &&
        frontLoaded &&
        ActiveMinerSolidifier.isSolidifiableFluid(frontState, hasDewatering));
    boolean frontBackfillApplies =
      !frontIsFluid &&
      hasBackfill &&
      frontLoaded &&
      frontState.is(Tags.Blocks.ORES);
    int replaceCheckSlot = !frontIsFluid && this.replaceBlocks
      ? findReplacementSlot()
      : -1;
    if (
      !frontIsFluid &&
      !frontBackfillApplies &&
      this.replaceBlocks &&
      replaceCheckSlot < 0 &&
      this.replaceDepletedPolicy == ReplaceDepletedPolicy.WAIT
    ) {
      setStateIfChanged(ActiveMinerState.STALLED_REPLACE);
      return;
    }

    long minBlockEnergy = frontIsFluid
      ? effectiveSolidifyEnergy()
      : effectiveBlockEnergy(
          frontBackfillApplies || (this.replaceBlocks && replaceCheckSlot >= 0)
        );
    if (this.energyStorage.getEnergyStoredLong() < minBlockEnergy) {
      setStateIfChanged(ActiveMinerState.STALLED_ENERGY);
      return;
    }

    if (this.state == ActiveMinerState.STALLED_OUTPUT) {
      if (frontLoaded) {
        if (
          frontIsDewater &&
          MiningDewaterer.isHarvestableWaterPlant(frontState)
        ) {
          List<ItemStack> plantDrops = MiningDewaterer.computeWaterPlantDrops(
            serverLevel,
            frontPos,
            frontState
          );
          if (!canInsertAllOutputs(plantDrops)) {
            return;
          }
        } else if (!frontIsFluid) {
          List<ItemStack> testDrops = computeDrops(
            serverLevel,
            frontPos,
            frontState
          );
          if (!canInsertAllOutputs(testDrops)) {
            return;
          }
        }
      }
    }

    setStateIfChanged(ActiveMinerState.MINING);

    int speedCount = this.upgrades.getCount(MachineUpgradeType.SPEED);
    int requiredTicks = MachineUpgradeTable.effectiveProcessTime(
      BASE_TICKS_PER_BLOCK,
      speedCount
    );
    this.miningProgress++;
    if (this.miningProgress < requiredTicks) {
      setChanged();
      return;
    }
    this.miningProgress = 0;

    int batchCount = this.upgrades.getCount(MachineUpgradeType.BATCH);
    int batchLimit = MachineUpgradeTable.batchSize(batchCount);
    settleMiningBatch(serverLevel, matcher, batchLimit);
    if (this.autoEject) {
      ejectOutputItems(serverLevel);
    }
  }

  private void settleMiningBatch(
    ServerLevel serverLevel,
    MinerFilterMatcher matcher,
    int batchLimit
  ) {
    int mined = 0;
    int attempts = 0;
    int maxAttempts = Math.min(this.queueSize, batchLimit + 32);
    boolean hasSolidification =
      this.upgrades.getCount(MachineUpgradeType.SOLIDIFICATION) > 0;
    boolean hasDewatering =
      this.upgrades.getCount(MachineUpgradeType.DEWATERING) > 0;
    boolean hasBoundary =
      this.upgrades.getCount(MachineUpgradeType.BOUNDARY) > 0;
    BlockPos boundsCenter = hasBoundary ? getScanCenter() : BlockPos.ZERO;
    int bMinX = boundsCenter.getX() - this.radius;
    int bMaxX = boundsCenter.getX() + this.radius;
    int bMinZ = boundsCenter.getZ() - this.radius;
    int bMaxZ = boundsCenter.getZ() + this.radius;

    while (mined < batchLimit && this.queueSize > 0 && attempts < maxAttempts) {
      attempts++;
      BlockPos targetPos = BlockPos.of(peekQueue());
      if (!serverLevel.isLoaded(targetPos)) {
        pollQueue();
        continue;
      }

      BlockState targetState = serverLevel.getBlockState(targetPos);
      if (
        !canProcessTarget(
          serverLevel,
          targetPos,
          targetState,
          matcher,
          hasSolidification,
          hasDewatering
        )
      ) {
        pollQueue();
        continue;
      }

      if (hasDewatering && MiningDewaterer.isDewaterTarget(targetState)) {
        long dewaterEnergy = effectiveSolidifyEnergy();
        if (this.energyStorage.getEnergyStoredLong() < dewaterEnergy) {
          if (mined == 0) {
            setStateIfChanged(ActiveMinerState.STALLED_ENERGY);
          }
          return;
        }

        List<ItemStack> plantDrops = MiningDewaterer.isHarvestableWaterPlant(
          targetState
        )
          ? MiningDewaterer.computeWaterPlantDrops(
              serverLevel,
              targetPos,
              targetState
            )
          : List.of();
        if (!ensureOutputSpace(serverLevel, plantDrops)) {
          if (mined == 0) {
            setStateIfChanged(ActiveMinerState.STALLED_OUTPUT);
          }
          return;
        }

        pollQueue();
        this.energyStorage.consumeEnergy(dewaterEnergy);
        if (hasBoundary) {
          MiningBoundarySealer.sealOutsideFluidsAdjacentTo(
            serverLevel,
            targetPos,
            bMinX,
            bMaxX,
            this.minY,
            this.maxY,
            bMinZ,
            bMaxZ
          );
        }
        MiningDewaterer.applyDewater(serverLevel, targetPos, targetState);
        insertAllOutputs(plantDrops);
        mined++;
        continue;
      }

      if (
        hasSolidification &&
        ActiveMinerSolidifier.isSolidifiableFluid(targetState, hasDewatering)
      ) {
        long solidifyEnergy = effectiveSolidifyEnergy();
        if (this.energyStorage.getEnergyStoredLong() < solidifyEnergy) {
          if (mined == 0) {
            setStateIfChanged(ActiveMinerState.STALLED_ENERGY);
          }
          return;
        }

        pollQueue();
        this.energyStorage.consumeEnergy(solidifyEnergy);
        BlockState nextWorldState = ActiveMinerSolidifier.resolveResult(
          targetState
        );
        if (this.particles && !nextWorldState.isAir()) {
          serverLevel.levelEvent(
            LevelEvent.PARTICLES_DESTROY_BLOCK,
            targetPos,
            Block.getId(nextWorldState)
          );
        }
        serverLevel.setBlock(targetPos, nextWorldState, Block.UPDATE_ALL);
        mined++;
        continue;
      }

      boolean hasBackfill =
        this.upgrades.getCount(MachineUpgradeType.BACKFILL) > 0;
      boolean backfillApplies = hasBackfill && targetState.is(Tags.Blocks.ORES);
      int replaceSlot = this.replaceBlocks ? findReplacementSlot() : -1;
      if (
        !backfillApplies &&
        this.replaceBlocks &&
        replaceSlot < 0 &&
        this.replaceDepletedPolicy == ReplaceDepletedPolicy.WAIT
      ) {
        if (mined == 0) {
          setStateIfChanged(ActiveMinerState.STALLED_REPLACE);
        }
        return;
      }

      boolean doSlotReplace = this.replaceBlocks && replaceSlot >= 0;
      boolean doBackfill = !doSlotReplace && backfillApplies;
      long energyCost = effectiveBlockEnergy(doSlotReplace || doBackfill);
      if (this.energyStorage.getEnergyStoredLong() < energyCost) {
        if (mined == 0) {
          setStateIfChanged(ActiveMinerState.STALLED_ENERGY);
        }
        return;
      }

      List<ItemStack> drops = computeDrops(serverLevel, targetPos, targetState);
      if (!ensureOutputSpace(serverLevel, drops)) {
        if (mined == 0) {
          setStateIfChanged(ActiveMinerState.STALLED_OUTPUT);
        }
        return;
      }

      // 所有前置检查通过：出队、扣能、替换/自动回填/破坏方块、入槽
      pollQueue();
      this.energyStorage.consumeEnergy(energyCost);

      BlockState nextWorldState = Blocks.AIR.defaultBlockState();
      if (doSlotReplace) {
        ItemStack replaceStack = this.inventory.getStackInSlot(replaceSlot);
        if (replaceStack.getItem() instanceof BlockItem blockItem) {
          nextWorldState = blockItem.getBlock().defaultBlockState();
          replaceStack.shrink(1);
          this.inventory.setStackInSlot(replaceSlot, replaceStack);
        }
      } else if (doBackfill) {
        nextWorldState = ActiveMinerBackfillResolver.resolve(
          serverLevel,
          targetPos,
          targetState
        );
      }

      if (this.particles) {
        serverLevel.levelEvent(
          LevelEvent.PARTICLES_DESTROY_BLOCK,
          targetPos,
          Block.getId(targetState)
        );
      }
      if (hasBoundary) {
        MiningBoundarySealer.sealOutsideFluidsAdjacentTo(
          serverLevel,
          targetPos,
          bMinX,
          bMaxX,
          this.minY,
          this.maxY,
          bMinZ,
          bMaxZ
        );
      }
      serverLevel.setBlock(targetPos, nextWorldState, Block.UPDATE_ALL);
      insertAllOutputs(drops);
      mined++;
    }

    if (this.queueSize == 0 && this.scanComplete) {
      releaseForcedChunks(serverLevel);
      setStateIfChanged(ActiveMinerState.FINISHED);
    } else if (mined > 0) {
      setStateIfChanged(ActiveMinerState.MINING);
    }
    setChanged();
  }

  private void discardInvalidFrontTargets(
    ServerLevel level,
    MinerFilterMatcher matcher,
    int maxSkips
  ) {
    boolean hasSolidification =
      this.upgrades.getCount(MachineUpgradeType.SOLIDIFICATION) > 0;
    boolean hasDewatering =
      this.upgrades.getCount(MachineUpgradeType.DEWATERING) > 0;
    int skipped = 0;
    while (this.queueSize > 0 && skipped < maxSkips) {
      BlockPos pos = BlockPos.of(peekQueue());
      if (!level.isLoaded(pos)) {
        pollQueue();
        skipped++;
        continue;
      }
      BlockState blockState = level.getBlockState(pos);
      if (
        canProcessTarget(
          level,
          pos,
          blockState,
          matcher,
          hasSolidification,
          hasDewatering
        )
      ) {
        break;
      }
      pollQueue();
      skipped++;
    }
  }

  private void advanceScanCursor(ServerLevel level) {
    clampHeightBounds();
    BlockPos center = getScanCenter();
    int minX = center.getX() - this.radius;
    int maxX = center.getX() + this.radius;
    int minZ = center.getZ() - this.radius;
    int maxZ = center.getZ() + this.radius;

    MinerFilterMatcher matcher = getMatcher();
    boolean hasSolidification =
      this.upgrades.getCount(MachineUpgradeType.SOLIDIFICATION) > 0;
    boolean hasDewatering =
      this.upgrades.getCount(MachineUpgradeType.DEWATERING) > 0;
    boolean hasBoundary =
      this.upgrades.getCount(MachineUpgradeType.BOUNDARY) > 0;

    MiningFastScanner.CursorState cursor = new MiningFastScanner.CursorState(
      this.scanX,
      this.scanY,
      this.scanZ,
      this.scannedPositions,
      this.scanComplete
    );
    MiningFastScanner.advance(
      level,
      cursor,
      minX,
      maxX,
      this.minY,
      this.maxY,
      minZ,
      maxZ,
      SCAN_CHECKS_PER_TICK,
      hasBoundary,
      () -> this.queueSize < MAX_SCAN_QUEUE_SIZE,
      (pos, state) ->
        canProcessTarget(
          level,
          pos,
          state,
          matcher,
          hasSolidification,
          hasDewatering
        ),
      this::offerQueue
    );
    this.scanX = cursor.x;
    this.scanY = cursor.y;
    this.scanZ = cursor.z;
    this.scannedPositions = cursor.scannedPositions;
    this.scanComplete = cursor.complete;
    setChanged();
  }

  private void resetScanStateInternal() {
    clampHeightBounds();
    BlockPos center = getScanCenter();
    this.scanX = center.getX() - this.radius;
    this.scanY = this.maxY;
    this.scanZ = center.getZ() - this.radius;
    this.scanComplete = false;
    this.scanInitialized = true;
    this.scannedPositions = 0L;
    long width = 2L * this.radius + 1L;
    long height = (long) this.maxY - (long) this.minY + 1L;
    this.totalScanPositions = Math.max(1L, width * width * height);
    this.queueHead = 0;
    this.queueSize = 0;
    this.miningProgress = 0;
  }

  public void rescan() {
    resetScanStateInternal();
    this.state = this.running ? ActiveMinerState.SCANNING : ActiveMinerState.IDLE;
    setChanged();
  }

  private boolean isRedstoneBlocked(ServerLevel level) {
    if (this.redstoneMode == RedstoneControlMode.IGNORE) {
      return false;
    }
    boolean powered = isMultiblockPowered(level);
    return this.redstoneMode == RedstoneControlMode.HIGH ? !powered : powered;
  }

  private boolean isMultiblockPowered(ServerLevel level) {
    Direction facing = getFacing();
    for (BlockPos p : ActiveMinerStructure.allPositions(this.worldPosition, facing)) {
      if (level.isLoaded(p) && level.hasNeighborSignal(p)) {
        return true;
      }
    }
    return false;
  }

  private void drainDischargeSlot() {
    ItemStack battery = this.inventory.getStackInSlot(DISCHARGE_SLOT);
    if (battery.isEmpty()) {
      return;
    }
    IEnergyStorage itemEnergy = battery.getCapability(
      Capabilities.EnergyStorage.ITEM
    );
    if (itemEnergy == null || !itemEnergy.canExtract()) {
      return;
    }
    long space =
      this.energyStorage.getCapacityLong() -
      this.energyStorage.getEnergyStoredLong();
    if (space <= 0L) {
      return;
    }
    int maxPull = (int) Math.min(
      Integer.MAX_VALUE,
      Math.min(space, this.energyStorage.getMaxReceiveLong())
    );
    if (maxPull <= 0) {
      return;
    }
    int pulled = itemEnergy.extractEnergy(maxPull, true);
    if (pulled > 0) {
      int accepted = this.energyStorage.receiveEnergy(pulled, false);
      if (accepted > 0) {
        itemEnergy.extractEnergy(accepted, false);
        setChanged();
      }
    }
  }

  private boolean hasAnyOutputItem() {
    for (
      int slot = OUTPUT_SLOT_START;
      slot < OUTPUT_SLOT_START + OUTPUT_SLOT_COUNT;
      slot++
    ) {
      if (!this.inventory.getStackInSlot(slot).isEmpty()) {
        return true;
      }
    }
    return false;
  }

  private boolean ensureOutputSpace(ServerLevel level, List<ItemStack> drops) {
    if (canInsertAllOutputs(drops)) {
      return true;
    }
    if (!this.autoEject) {
      return false;
    }
    return ejectOutputItems(level) && canInsertAllOutputs(drops);
  }

  private boolean ejectOutputItems(ServerLevel level) {
    if (!hasAnyOutputItem()) {
      return false;
    }
    boolean movedAny = false;
    Direction facing = getFacing();
    List<BlockPos> itemPorts = ActiveMinerStructure.itemPortPositions(
      this.worldPosition,
      facing
    );
    for (BlockPos portPos : itemPorts) {
      if (!level.isLoaded(portPos)) {
        continue;
      }
      for (Direction side : Direction.values()) {
        BlockPos neighborPos = portPos.relative(side);
        if (!level.isLoaded(neighborPos)) {
          continue;
        }
        Block neighborBlock = level.getBlockState(neighborPos).getBlock();
        if (
          neighborBlock instanceof ActiveMinerBlock ||
          neighborBlock instanceof ActiveMinerPartBlock
        ) {
          continue;
        }
        IItemHandler target = level.getCapability(
          Capabilities.ItemHandler.BLOCK,
          neighborPos,
          side.getOpposite()
        );
        if (target == null) {
          continue;
        }
        for (
          int slot = OUTPUT_SLOT_START;
          slot < OUTPUT_SLOT_START + OUTPUT_SLOT_COUNT;
          slot++
        ) {
          ItemStack stack = this.inventory.getStackInSlot(slot);
          if (stack.isEmpty()) {
            continue;
          }
          ItemStack remainder = ItemHandlerHelper.insertItemStacked(
            target,
            stack.copy(),
            false
          );
          if (remainder.getCount() != stack.getCount()) {
            this.inventory.setStackInSlot(slot, remainder);
            movedAny = true;
            setChanged();
          }
        }
        if (!hasAnyOutputItem()) {
          return true;
        }
      }
    }
    return movedAny;
  }

  private List<ItemStack> computeDrops(
    ServerLevel level,
    BlockPos targetPos,
    BlockState targetState
  ) {
    ItemStack virtualTool = new ItemStack(Items.NETHERITE_PICKAXE);
    if (this.silkTouch) {
      Holder<Enchantment> silkTouchHolder = level
        .registryAccess()
        .lookupOrThrow(Registries.ENCHANTMENT)
        .getOrThrow(Enchantments.SILK_TOUCH);
      virtualTool.enchant(silkTouchHolder, 1);
    }
    LootParams.Builder params = new LootParams.Builder(level)
      .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(targetPos))
      .withParameter(LootContextParams.TOOL, virtualTool);
    return targetState.getDrops(params);
  }

  private boolean canInsertAllOutputs(List<ItemStack> drops) {
    if (drops.isEmpty()) {
      return true;
    }
    ItemStackHandler simulated = new ItemStackHandler(OUTPUT_SLOT_COUNT);
    for (int i = 0; i < OUTPUT_SLOT_COUNT; i++) {
      simulated.setStackInSlot(i, this.inventory.getStackInSlot(OUTPUT_SLOT_START + i).copy());
    }
    for (ItemStack drop : drops) {
      if (drop.isEmpty()) {
        continue;
      }
      ItemStack rem = ItemHandlerHelper.insertItemStacked(
        simulated,
        drop.copy(),
        false
      );
      if (!rem.isEmpty()) {
        return false;
      }
    }
    return true;
  }

  private void insertAllOutputs(List<ItemStack> drops) {
    for (ItemStack drop : drops) {
      if (drop.isEmpty()) {
        continue;
      }
      ItemStack remaining = drop.copy();
      for (int i = 0; i < OUTPUT_SLOT_COUNT && !remaining.isEmpty(); i++) {
        int slot = OUTPUT_SLOT_START + i;
        remaining = this.inventory.insertItem(slot, remaining, false);
      }
    }
  }

  private int findReplacementSlot() {
    for (
      int slot = REPLACE_SLOT_START;
      slot < REPLACE_SLOT_START + REPLACE_SLOT_COUNT;
      slot++
    ) {
      ItemStack stack = this.inventory.getStackInSlot(slot);
      if (!stack.isEmpty() && isValidReplacementItem(stack)) {
        return slot;
      }
    }
    return -1;
  }

  public static boolean isValidReplacementItem(ItemStack stack) {
    if (stack.isEmpty() || !(stack.getItem() instanceof BlockItem blockItem)) {
      return false;
    }
    Block block = blockItem.getBlock();
    if (block == Blocks.AIR) {
      return false;
    }
    BlockState defaultState = block.defaultBlockState();
    if (defaultState.hasBlockEntity()) {
      return false;
    }
    return Block.isShapeFullBlock(
      defaultState.getCollisionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO)
    );
  }

  private static boolean canProcessTarget(
    ServerLevel level,
    BlockPos pos,
    BlockState state,
    MinerFilterMatcher matcher,
    boolean hasSolidification,
    boolean hasDewatering
  ) {
    if (hasDewatering && MiningDewaterer.isDewaterTarget(state)) {
      return true;
    }
    if (
      hasSolidification &&
      ActiveMinerSolidifier.isSolidifiableFluid(state, hasDewatering)
    ) {
      return true;
    }
    return !isProtectedBlock(level, pos, state) && matcher.matches(state);
  }

  public static boolean isProtectedBlock(
    ServerLevel level,
    BlockPos pos,
    BlockState state
  ) {
    if (state.isAir()) {
      return true;
    }
    if (!state.getFluidState().isEmpty() && state.canBeReplaced()) {
      return true;
    }
    if (state.getDestroySpeed(level, pos) < 0.0F) {
      return true;
    }
    Block block = state.getBlock();
    if (
      block instanceof ActiveMinerBlock ||
      block instanceof ActiveMinerPartBlock ||
      block instanceof RangeBoundaryBlock
    ) {
      return true;
    }
    return state.hasBlockEntity() || level.getBlockEntity(pos) != null;
  }

  public long effectiveBlockEnergy(boolean withReplacement) {
    long base =
      BASE_ENERGY_PER_BLOCK * (this.silkTouch ? SILK_TOUCH_ENERGY_MULTIPLIER : 1L) +
      (withReplacement ? REPLACE_EXTRA_ENERGY_PER_BLOCK : 0L);
    int energyCount = this.upgrades.getCount(MachineUpgradeType.ENERGY_CONSUMPTION);
    return MachineUpgradeTable.effectiveEnergyCost(base, energyCount);
  }

  public long effectiveSolidifyEnergy() {
    int energyCount = this.upgrades.getCount(MachineUpgradeType.ENERGY_CONSUMPTION);
    return MachineUpgradeTable.effectiveEnergyCost(
      SOLIDIFY_ENERGY_PER_BLOCK,
      energyCount
    );
  }

  private MinerFilterMatcher getMatcher() {
    if (this.compiledMatcher == null) {
      this.compiledMatcher = MinerFilterMatcher.compile(
        this.filterMode,
        this.filters
      );
    }
    return this.compiledMatcher;
  }

  private void setStateIfChanged(ActiveMinerState next) {
    if (this.state != next) {
      this.state = next;
      setChanged();
    }
  }

  private void offerQueue(long packedPos) {
    if (this.queueSize >= MAX_SCAN_QUEUE_SIZE) {
      return;
    }
    int tail = (this.queueHead + this.queueSize) % MAX_SCAN_QUEUE_SIZE;
    this.scanQueue[tail] = packedPos;
    this.queueSize++;
  }

  private long peekQueue() {
    return this.scanQueue[this.queueHead];
  }

  private long pollQueue() {
    long val = this.scanQueue[this.queueHead];
    this.queueHead = (this.queueHead + 1) % MAX_SCAN_QUEUE_SIZE;
    this.queueSize--;
    return val;
  }

  private void clampHeightBounds() {
    if (this.level == null) {
      return;
    }
    int worldMin = this.level.getMinBuildHeight();
    int worldMax = this.level.getMaxBuildHeight() - 1;
    this.minY = Math.max(worldMin, Math.min(worldMax, this.minY));
    this.maxY = Math.max(this.minY, Math.min(worldMax, this.maxY));
  }

  public Direction getFacing() {
    BlockState blockState = getBlockState();
    return blockState.hasProperty(ActiveMinerBlock.FACING)
      ? blockState.getValue(ActiveMinerBlock.FACING)
      : Direction.NORTH;
  }

  public BlockPos getScanCenter() {
    return ActiveMinerStructure.structureCenter(this.worldPosition, getFacing());
  }

  public boolean stillValid(Player player) {
    if (this.level == null || this.level.getBlockEntity(this.worldPosition) != this) {
      return false;
    }
    return ActiveMinerStructure.isWithinReach(
      this.worldPosition,
      getFacing(),
      player
    );
  }

  // --- 端口能力访问接口 ---

  public IEnergyStorage getEnergyStorageForPort() {
    return this.portEnergyHandler;
  }

  public IItemHandler getItemHandlerForPort() {
    return this.portItemHandler;
  }

  public ModEnergyStorage getInternalEnergyStorage() {
    return this.energyStorage;
  }

  public long getEnergyStoredLong() {
    return this.energyStorage.getEnergyStoredLong();
  }

  public long getCapacity() {
    return this.energyStorage.getCapacityLong();
  }

  public long getMaxEnergyInput() {
    return this.energyStorage.getMaxReceiveLong();
  }

  public void setEnergyStored(long amount) {
    this.energyStorage.setEnergyStored(amount);
    setChanged();
  }

  // --- 升级插件 ---

  @Override
  public MachineUpgradeHolder getUpgradeHolder() {
    return this.upgrades;
  }

  @Override
  public Set<MachineUpgradeType> getSupportedUpgrades() {
    return EnumSet.allOf(MachineUpgradeType.class);
  }

  // --- 配置项 Getter/Setter ---

  public int getRadius() {
    return this.radius;
  }

  public void setRadius(int radius) {
    int clamped = Math.max(MIN_RADIUS, Math.min(MAX_RADIUS, radius));
    if (this.radius != clamped) {
      this.radius = clamped;
      rescan();
      syncClientBounds();
    }
  }

  public int getMinY() {
    return this.minY;
  }

  public void setMinY(int minY) {
    this.minY = minY;
    clampHeightBounds();
    rescan();
    syncClientBounds();
  }

  public int getMaxY() {
    return this.maxY;
  }

  public void setMaxY(int maxY) {
    this.maxY = maxY;
    clampHeightBounds();
    rescan();
    syncClientBounds();
  }

  public void setBounds(int radius, int minY, int maxY) {
    this.radius = Math.max(MIN_RADIUS, Math.min(MAX_RADIUS, radius));
    this.minY = Math.min(minY, maxY);
    this.maxY = Math.max(minY, maxY);
    clampHeightBounds();
    rescan();
    syncClientBounds();
  }

  private void syncClientBounds() {
    if (this.level instanceof ServerLevel serverLevel) {
      BlockState blockState = getBlockState();
      serverLevel.sendBlockUpdated(
        this.worldPosition,
        blockState,
        blockState,
        Block.UPDATE_CLIENTS
      );
    }
  }

  public MinerFilterMode getFilterMode() {
    return this.filterMode;
  }

  public void setFilterMode(MinerFilterMode filterMode) {
    if (this.filterMode != filterMode) {
      this.filterMode = filterMode;
      this.compiledMatcher = null;
      rescan();
    }
  }

  public List<MinerFilterEntry> getFilters() {
    return Collections.unmodifiableList(this.filters);
  }

  public void setFilters(List<MinerFilterEntry> nextFilters) {
    this.filters.clear();
    int limit = Math.min(MAX_FILTERS, nextFilters.size());
    for (int i = 0; i < limit; i++) {
      this.filters.add(nextFilters.get(i));
    }
    this.compiledMatcher = null;
    rescan();
  }

  public boolean isSilkTouch() {
    return this.silkTouch;
  }

  public void setSilkTouch(boolean silkTouch) {
    if (this.silkTouch != silkTouch) {
      this.silkTouch = silkTouch;
      setChanged();
    }
  }

  public boolean isReplaceBlocks() {
    return this.replaceBlocks;
  }

  public void setReplaceBlocks(boolean replaceBlocks) {
    if (this.replaceBlocks != replaceBlocks) {
      this.replaceBlocks = replaceBlocks;
      setChanged();
    }
  }

  public ReplaceDepletedPolicy getReplaceDepletedPolicy() {
    return this.replaceDepletedPolicy;
  }

  public void setReplaceDepletedPolicy(ReplaceDepletedPolicy policy) {
    if (this.replaceDepletedPolicy != policy) {
      this.replaceDepletedPolicy = policy;
      setChanged();
    }
  }

  public boolean isAutoEject() {
    return this.autoEject;
  }

  public void setAutoEject(boolean autoEject) {
    if (this.autoEject != autoEject) {
      this.autoEject = autoEject;
      setChanged();
    }
  }

  public RedstoneControlMode getRedstoneMode() {
    return this.redstoneMode;
  }

  public void setRedstoneMode(RedstoneControlMode redstoneMode) {
    if (this.redstoneMode != redstoneMode) {
      this.redstoneMode = redstoneMode;
      setChanged();
    }
  }

  public boolean isParticlesEnabled() {
    return this.particles;
  }

  public void setParticlesEnabled(boolean particles) {
    if (this.particles != particles) {
      this.particles = particles;
      setChanged();
    }
  }

  public boolean isRunning() {
    return this.running;
  }

  public boolean shouldForceLoadChunks(ServerLevel level) {
    return (
      this.running &&
      !isRedstoneBlocked(level) &&
      !(this.scanComplete && this.queueSize == 0)
    );
  }

  public int getForcedChunkCount() {
    return this.forcedChunks.size();
  }

  private void syncForcedChunks(ServerLevel level) {
    BlockPos center = getScanCenter();
    int minX = center.getX() - this.radius;
    int maxX = center.getX() + this.radius;
    int minZ = center.getZ() - this.radius;
    int maxZ = center.getZ() + this.radius;
    MiningChunkLoader.syncForcedRange(
      level,
      this.worldPosition,
      this.forcedChunks,
      minX >> 4,
      maxX >> 4,
      minZ >> 4,
      maxZ >> 4
    );
    if (this.upgrades.getCount(MachineUpgradeType.DEWATERING) > 0) {
      MiningDewaterer.registerActiveZone(
        level,
        this.worldPosition,
        minX,
        maxX,
        this.minY,
        this.maxY,
        minZ,
        maxZ
      );
    } else {
      MiningDewaterer.unregisterActiveZone(level, this.worldPosition);
    }
  }

  private void releaseForcedChunks(ServerLevel level) {
    MiningChunkLoader.releaseAll(level, this.worldPosition, this.forcedChunks);
    MiningDewaterer.unregisterActiveZone(level, this.worldPosition);
  }

  @Override
  public void setRemoved() {
    if (this.level instanceof ServerLevel serverLevel) {
      releaseForcedChunks(serverLevel);
    }
    super.setRemoved();
  }

  public void setRunning(boolean running) {
    if (this.running != running) {
      this.running = running;
      if (!running) {
        this.state = ActiveMinerState.IDLE;
        if (this.level instanceof ServerLevel serverLevel) {
          releaseForcedChunks(serverLevel);
        }
      }
      setChanged();
    }
  }

  public ActiveMinerState getMinerState() {
    return this.state;
  }

  public int getQueuedTargetCount() {
    return this.queueSize;
  }

  public long getScannedPositions() {
    return this.scannedPositions;
  }

  public long getTotalScanPositions() {
    return this.totalScanPositions;
  }

  public boolean isScanComplete() {
    return this.scanComplete;
  }

  public int getMiningProgress() {
    return this.miningProgress;
  }

  @Override
  public Component getDisplayName() {
    return getBlockState().getBlock().getName();
  }

  @Override
  public AbstractContainerMenu createMenu(
    int containerId,
    Inventory playerInventory,
    Player player
  ) {
    return new ActiveMinerMenu(containerId, playerInventory, this);
  }

  @Override
  public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
    CompoundTag tag = new CompoundTag();
    tag.putBoolean("ClientSyncOnly", true);
    tag.putInt("Radius", this.radius);
    tag.putInt("MinY", this.minY);
    tag.putInt("MaxY", this.maxY);
    return tag;
  }

  @Override
  public void handleUpdateTag(
    CompoundTag tag,
    HolderLookup.Provider registries
  ) {
    if (tag.getBoolean("ClientSyncOnly")) {
      this.radius = Math.max(
        MIN_RADIUS,
        Math.min(MAX_RADIUS, tag.getInt("Radius"))
      );
      this.minY = tag.getInt("MinY");
      this.maxY = tag.getInt("MaxY");
      return;
    }
    loadAdditional(tag, registries);
  }

  @Override
  public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
    return ClientboundBlockEntityDataPacket.create(this);
  }

  // --- NBT 持久化与掉落保留 ---

  public boolean hasNonDefaultDropData() {
    return (
      this.energyStorage.getEnergyStoredLong() > 0L ||
      !isEmpty() ||
      this.upgrades.hasNonDefaultState() ||
      this.radius != DEFAULT_RADIUS ||
      this.minY != DEFAULT_MIN_Y ||
      this.maxY != DEFAULT_MAX_Y ||
      this.filterMode != MinerFilterMode.WHITELIST ||
      this.silkTouch ||
      this.replaceBlocks ||
      this.replaceDepletedPolicy != ReplaceDepletedPolicy.WAIT ||
      !this.autoEject ||
      this.redstoneMode != RedstoneControlMode.IGNORE ||
      !this.particles ||
      !this.running ||
      hasNonDefaultFilters()
    );
  }

  private boolean hasNonDefaultFilters() {
    if (this.filters.size() != 1) {
      return true;
    }
    MinerFilterEntry first = this.filters.getFirst();
    return !first.equals(MinerFilterEntry.tag("c:ores"));
  }

  @Override
  protected void collectImplicitComponents(
    DataComponentMap.Builder components
  ) {
    super.collectImplicitComponents(components);
    if (!hasNonDefaultDropData() || this.level == null) {
      return;
    }
    CompoundTag tag = saveWithoutMetadata(this.level.registryAccess());
    // 移除与世界坐标强相关的游标，放置新位置后按配置自动重扫
    tag.remove("ScanInitialized");
    tag.remove("ScanComplete");
    tag.remove("ScanX");
    tag.remove("ScanY");
    tag.remove("ScanZ");
    tag.remove("ScannedPositions");
    tag.remove("TotalScanPositions");
    tag.remove("ScanQueue");
    tag.remove("MiningProgress");
    tag.remove("MinerState");
    BlockEntity.addEntityType(tag, this.getType());
    components.set(DataComponents.BLOCK_ENTITY_DATA, CustomData.of(tag));
  }

  @Override
  protected void saveAdditional(
    CompoundTag tag,
    HolderLookup.Provider registries
  ) {
    super.saveAdditional(tag, registries);
    tag.putLong("Energy", this.energyStorage.getEnergyStoredLong());
    tag.put("Inventory", this.inventory.serializeNBT(registries));
    this.upgrades.save(tag, registries);

    tag.putInt("Radius", this.radius);
    tag.putInt("MinY", this.minY);
    tag.putInt("MaxY", this.maxY);
    tag.putString("FilterMode", this.filterMode.name());
    ListTag filterList = new ListTag();
    for (MinerFilterEntry entry : this.filters) {
      filterList.add(entry.saveToTag());
    }
    tag.put("Filters", filterList);
    tag.putBoolean("SilkTouch", this.silkTouch);
    tag.putBoolean("ReplaceBlocks", this.replaceBlocks);
    tag.putString("ReplacePolicy", this.replaceDepletedPolicy.name());
    tag.putBoolean("AutoEject", this.autoEject);
    tag.putString("RedstoneMode", this.redstoneMode.name());
    tag.putBoolean("Particles", this.particles);
    tag.putBoolean("Running", this.running);
    tag.putString("MinerState", this.state.name());
    tag.putInt("MiningProgress", this.miningProgress);

    if (this.scanInitialized) {
      tag.putBoolean("ScanInitialized", true);
      tag.putBoolean("ScanComplete", this.scanComplete);
      tag.putInt("ScanX", this.scanX);
      tag.putInt("ScanY", this.scanY);
      tag.putInt("ScanZ", this.scanZ);
      tag.putLong("ScannedPositions", this.scannedPositions);
      tag.putLong("TotalScanPositions", this.totalScanPositions);
      long[] queueSnapshot = new long[this.queueSize];
      for (int i = 0; i < this.queueSize; i++) {
        queueSnapshot[i] = this.scanQueue[(this.queueHead + i) % MAX_SCAN_QUEUE_SIZE];
      }
      tag.putLongArray("ScanQueue", queueSnapshot);
    }
  }

  @Override
  protected void loadAdditional(
    CompoundTag tag,
    HolderLookup.Provider registries
  ) {
    super.loadAdditional(tag, registries);
    this.upgrades.load(tag, registries);
    this.lastSolidificationCount = this.upgrades.getCount(
      MachineUpgradeType.SOLIDIFICATION
    );
    this.lastBoundaryCount = this.upgrades.getCount(
      MachineUpgradeType.BOUNDARY
    );
    this.lastDewateringCount = this.upgrades.getCount(
      MachineUpgradeType.DEWATERING
    );
    syncEnergyUpgrades();
    this.energyStorage.setEnergyStored(tag.getLong("Energy"));

    if (tag.contains("Inventory", Tag.TAG_COMPOUND)) {
      this.inventory.deserializeNBT(registries, tag.getCompound("Inventory"));
      if (this.inventory.getSlots() != SLOT_COUNT) {
        ItemStackHandler resized = new ItemStackHandler(SLOT_COUNT);
        int limit = Math.min(SLOT_COUNT, this.inventory.getSlots());
        for (int i = 0; i < limit; i++) {
          resized.setStackInSlot(i, this.inventory.getStackInSlot(i));
        }
        this.inventory.setSize(SLOT_COUNT);
        for (int i = 0; i < SLOT_COUNT; i++) {
          this.inventory.setStackInSlot(i, resized.getStackInSlot(i));
        }
      }
    }

    if (tag.contains("Radius")) {
      this.radius = Math.max(MIN_RADIUS, Math.min(MAX_RADIUS, tag.getInt("Radius")));
    }
    if (tag.contains("MinY")) {
      this.minY = tag.getInt("MinY");
    }
    if (tag.contains("MaxY")) {
      this.maxY = tag.getInt("MaxY");
    }
    if (tag.contains("FilterMode")) {
      try {
        this.filterMode = MinerFilterMode.valueOf(tag.getString("FilterMode"));
      } catch (IllegalArgumentException ignored) {
        this.filterMode = MinerFilterMode.WHITELIST;
      }
    }
    if (tag.contains("Filters", Tag.TAG_LIST)) {
      ListTag filterList = tag.getList("Filters", Tag.TAG_COMPOUND);
      this.filters.clear();
      int count = Math.min(MAX_FILTERS, filterList.size());
      for (int i = 0; i < count; i++) {
        this.filters.add(MinerFilterEntry.loadFromTag(filterList.getCompound(i)));
      }
    } else {
      resetDefaultFilters();
    }
    this.compiledMatcher = null;

    this.silkTouch = tag.getBoolean("SilkTouch");
    this.replaceBlocks = tag.getBoolean("ReplaceBlocks");
    if (tag.contains("ReplacePolicy")) {
      try {
        this.replaceDepletedPolicy = ReplaceDepletedPolicy.valueOf(
          tag.getString("ReplacePolicy")
        );
      } catch (IllegalArgumentException ignored) {
        this.replaceDepletedPolicy = ReplaceDepletedPolicy.WAIT;
      }
    }
    this.autoEject = !tag.contains("AutoEject") || tag.getBoolean("AutoEject");
    if (tag.contains("RedstoneMode")) {
      try {
        this.redstoneMode = RedstoneControlMode.valueOf(
          tag.getString("RedstoneMode")
        );
      } catch (IllegalArgumentException ignored) {
        this.redstoneMode = RedstoneControlMode.IGNORE;
      }
    }
    this.particles = !tag.contains("Particles") || tag.getBoolean("Particles");
    this.running = !tag.contains("Running") || tag.getBoolean("Running");
    if (tag.contains("MinerState")) {
      try {
        this.state = ActiveMinerState.valueOf(tag.getString("MinerState"));
      } catch (IllegalArgumentException ignored) {
        this.state = ActiveMinerState.IDLE;
      }
    }
    this.miningProgress = tag.getInt("MiningProgress");

    if (tag.getBoolean("ScanInitialized")) {
      this.scanInitialized = true;
      this.scanComplete = tag.getBoolean("ScanComplete");
      this.scanX = tag.getInt("ScanX");
      this.scanY = tag.getInt("ScanY");
      this.scanZ = tag.getInt("ScanZ");
      this.scannedPositions = tag.getLong("ScannedPositions");
      this.totalScanPositions = tag.getLong("TotalScanPositions");
      long[] loaded = tag.getLongArray("ScanQueue");
      this.queueHead = 0;
      this.queueSize = Math.min(loaded.length, MAX_SCAN_QUEUE_SIZE);
      System.arraycopy(loaded, 0, this.scanQueue, 0, this.queueSize);
    } else {
      this.scanInitialized = false;
      this.scanComplete = false;
      this.queueHead = 0;
      this.queueSize = 0;
    }
  }

  // --- Container 接口 ---

  @Override
  public int getContainerSize() {
    return SLOT_COUNT;
  }

  @Override
  public boolean isEmpty() {
    for (int i = 0; i < SLOT_COUNT; i++) {
      if (!this.inventory.getStackInSlot(i).isEmpty()) {
        return false;
      }
    }
    return true;
  }

  @Override
  public ItemStack getItem(int slot) {
    return this.inventory.getStackInSlot(slot);
  }

  @Override
  public ItemStack removeItem(int slot, int amount) {
    return this.inventory.extractItem(slot, amount, false);
  }

  @Override
  public ItemStack removeItemNoUpdate(int slot) {
    ItemStack stack = this.inventory.getStackInSlot(slot);
    if (stack.isEmpty()) {
      return ItemStack.EMPTY;
    }
    this.inventory.setStackInSlot(slot, ItemStack.EMPTY);
    return stack;
  }

  @Override
  public void setItem(int slot, ItemStack stack) {
    this.inventory.setStackInSlot(slot, stack);
  }

  @Override
  public boolean canPlaceItem(int slot, ItemStack stack) {
    // 禁止原版漏斗/Container 自动化写入任意槽位；替换栏与放电槽仅限玩家在 GUI 手动放入。
    return false;
  }

  @Override
  public void clearContent() {
    for (int i = 0; i < SLOT_COUNT; i++) {
      this.inventory.setStackInSlot(i, ItemStack.EMPTY);
    }
  }

  private record ReceiveOnlyEnergyView(ModEnergyStorage delegate)
    implements IEnergyStorage
  {
    @Override
    public int receiveEnergy(int toReceive, boolean simulate) {
      return this.delegate.receiveEnergy(toReceive, simulate);
    }

    @Override
    public int extractEnergy(int toExtract, boolean simulate) {
      return 0;
    }

    @Override
    public int getEnergyStored() {
      return this.delegate.getEnergyStored();
    }

    @Override
    public int getMaxEnergyStored() {
      return this.delegate.getMaxEnergyStored();
    }

    @Override
    public boolean canExtract() {
      return false;
    }

    @Override
    public boolean canReceive() {
      return this.delegate.canReceive();
    }
  }

  private final class PortItemHandler implements IItemHandler {

    @Override
    public int getSlots() {
      return OUTPUT_SLOT_COUNT;
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
      if (slot < 0 || slot >= OUTPUT_SLOT_COUNT) {
        return ItemStack.EMPTY;
      }
      return ActiveMinerBlockEntity.this.inventory.getStackInSlot(slot);
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
      // 物品端口仅允许提取产物，禁止外部管道/双向端子向替换栏等槽位自动插入物品。
      return stack;
    }

    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
      if (
        slot < OUTPUT_SLOT_START ||
        slot >= OUTPUT_SLOT_START + OUTPUT_SLOT_COUNT
      ) {
        return ItemStack.EMPTY;
      }
      return ActiveMinerBlockEntity.this.inventory.extractItem(
        slot,
        amount,
        simulate
      );
    }

    @Override
    public int getSlotLimit(int slot) {
      if (slot < 0 || slot >= OUTPUT_SLOT_COUNT) {
        return 0;
      }
      return ActiveMinerBlockEntity.this.inventory.getSlotLimit(slot);
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
      return false;
    }
  }
}
