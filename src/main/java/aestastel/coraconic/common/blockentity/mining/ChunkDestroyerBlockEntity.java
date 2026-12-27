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
import aestastel.coraconic.common.block.mining.ChunkDestroyerBlock;
import aestastel.coraconic.common.block.mining.ChunkDestroyerPartBlock;
import aestastel.coraconic.common.energy.ModEnergyStorage;
import aestastel.coraconic.common.machine.upgrade.MachineUpgradeConfigurable;
import aestastel.coraconic.common.machine.upgrade.MachineUpgradeHolder;
import aestastel.coraconic.common.machine.upgrade.MachineUpgradeTable;
import aestastel.coraconic.common.machine.upgrade.MachineUpgradeType;
import aestastel.coraconic.common.menu.ChunkDestroyerMenu;
import aestastel.coraconic.common.mining.active.ActiveMinerSolidifier;
import aestastel.coraconic.common.mining.active.ActiveMinerState;
import aestastel.coraconic.common.mining.active.ActiveMinerStructure;
import aestastel.coraconic.common.mining.active.MiningBoundarySealer;
import aestastel.coraconic.common.mining.active.MiningChunkLoader;
import aestastel.coraconic.common.mining.active.MiningDewaterer;
import aestastel.coraconic.common.mining.active.MiningFastScanner;
import aestastel.coraconic.common.mining.active.RedstoneControlMode;
import aestastel.coraconic.common.mining.active.ReplaceDepletedPolicy;
import aestastel.coraconic.common.mining.chunk.ChunkDestroyerBounds;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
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
import net.minecraft.world.level.Level;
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
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

/**
 * 区块破坏器唯一核心方块实体（极速高耗能单实体 {@code 3×2×3} 多方块）：
 * <ul>
 *   <li>以相对朝向的区块矩形偏移（宽/深/左右偏移/前后偏移）与 Y 轴范围框选挖掘区域；</li>
 *   <li>基础速度为 {@code 1 tick/格}，速度与批处理升级可进一步叠加为单 tick 多格极速掘进；</li>
 *   <li>接受与主动采矿机相同的全部升级插件（速度、能效、储能、批处理、回填、凝固）；</li>
 *   <li>不支持方块筛选，自动跳过所有带方块实体的方块与不可破坏方块；</li>
 *   <li>提供可选「销毁产出」开关，开启后直接销毁掉落物以避免输出栏爆满。</li>
 * </ul>
 */
public class ChunkDestroyerBlockEntity
  extends BlockEntity
  implements Container, MachineUpgradeConfigurable, MenuProvider
{

  public static final long BASE_ENERGY_CAPACITY = 16_000_000L;
  public static final long BASE_MAX_ENERGY_INPUT = 500_000L;
  public static final int BASE_TICKS_PER_BLOCK = 1;
  public static final int BASE_BLOCKS_PER_TICK = 32;
  public static final long BASE_ENERGY_PER_BLOCK = 2_000L;
  public static final int SILK_TOUCH_ENERGY_MULTIPLIER = 4;
  public static final long REPLACE_EXTRA_ENERGY_PER_BLOCK = 200L;
  public static final long SOLIDIFY_ENERGY_PER_BLOCK = 200L;
  public static final int MAX_BLOCKS_PER_TICK = 768;
  public static final int SCAN_CHECKS_PER_TICK = 2_048;
  public static final int MAX_SCAN_QUEUE_SIZE = 8_192;
  public static final int AUTO_EJECT_INTERVAL_TICKS = 1;

  public static final int OUTPUT_SLOT_START = 0;
  public static final int OUTPUT_SLOT_COUNT = 27;
  public static final int REPLACE_SLOT_START =
    OUTPUT_SLOT_START + OUTPUT_SLOT_COUNT;
  public static final int REPLACE_SLOT_COUNT = 3;
  public static final int DISCHARGE_SLOT =
    REPLACE_SLOT_START + REPLACE_SLOT_COUNT;
  public static final int SLOT_COUNT = DISCHARGE_SLOT + 1;

  public static final int DEFAULT_NEG_X = 0;
  public static final int DEFAULT_POS_X = 0;
  public static final int DEFAULT_NEG_Z = 0;
  public static final int DEFAULT_POS_Z = 0;

  private final ModEnergyStorage energyStorage;
  private final MachineUpgradeHolder upgrades;
  private final ItemStackHandler inventory;
  private final IEnergyStorage portEnergyHandler;
  private final IItemHandler portItemHandler;

  // 以机器所在区块为中心的 X/Z 正负扩展区块数（整区块全高度）
  private int negX = DEFAULT_NEG_X;
  private int posX = DEFAULT_POS_X;
  private int negZ = DEFAULT_NEG_Z;
  private int posZ = DEFAULT_POS_Z;
  private boolean silkTouch = false;
  private boolean voidOutput = false;
  private boolean replaceBlocks = false;
  private ReplaceDepletedPolicy replaceDepletedPolicy =
    ReplaceDepletedPolicy.WAIT;
  private boolean autoEject = true;
  private RedstoneControlMode redstoneMode = RedstoneControlMode.IGNORE;
  private boolean particles = true;
  private boolean running = true;

  // 运行状态与扫描游标
  private ActiveMinerState state = ActiveMinerState.IDLE;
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
  private int lastBackfillCount = 0;
  private final LongSet forcedChunks = new LongOpenHashSet();

  public ChunkDestroyerBlockEntity(
    BlockEntityType<?> type,
    BlockPos pos,
    BlockState blockState
  ) {
    super(type, pos, blockState);
    this.inventory = new ItemStackHandler(SLOT_COUNT) {
      @Override
      protected void onContentsChanged(int slot) {
        ChunkDestroyerBlockEntity.this.setChanged();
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
  }

  private void onUpgradesChanged() {
    syncEnergyUpgrades();
    int solidificationCount = this.upgrades.getCount(
      MachineUpgradeType.SOLIDIFICATION
    );
    int boundaryCount = this.upgrades.getCount(MachineUpgradeType.BOUNDARY);
    int dewateringCount = this.upgrades.getCount(MachineUpgradeType.DEWATERING);
    int backfillCount = this.upgrades.getCount(MachineUpgradeType.BACKFILL);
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
    if (backfillCount != this.lastBackfillCount) {
      this.lastBackfillCount = backfillCount;
      if (backfillCount > 0 && this.scanInitialized) {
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
      MachineUpgradeTable.effectiveEnergyCapacity(
        BASE_ENERGY_CAPACITY,
        storageCount
      )
    );
    this.energyStorage.setMaxReceive(
      MachineUpgradeTable.effectiveEnergyCapacity(
        BASE_MAX_ENERGY_INPUT,
        storageCount
      )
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
    this.lastBackfillCount = this.upgrades.getCount(
      MachineUpgradeType.BACKFILL
    );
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
      setStateIfChanged(nextState);
      return;
    }

    discardInvalidFrontTargets(serverLevel, 32);
    if (this.queueSize == 0) {
      ActiveMinerState nextState = this.scanComplete
        ? ActiveMinerState.FINISHED
        : ActiveMinerState.SCANNING;
      if (nextState == ActiveMinerState.FINISHED) {
        releaseForcedChunks(serverLevel);
      }
      setStateIfChanged(nextState);
      return;
    }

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
      frontLoaded &&
      appliesBottomBackfill(serverLevel, frontPos, hasBackfill) &&
      !frontState.is(Blocks.SMOOTH_STONE);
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
      : (frontBackfillApplies && frontState.isAir()
          ? effectiveSolidifyEnergy()
          : effectiveBlockEnergy(
              frontBackfillApplies || (this.replaceBlocks && replaceCheckSlot >= 0)
            ));
    if (this.energyStorage.getEnergyStoredLong() < minBlockEnergy) {
      setStateIfChanged(ActiveMinerState.STALLED_ENERGY);
      return;
    }

    if (this.state == ActiveMinerState.STALLED_OUTPUT && !this.voidOutput) {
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
    settleMiningBatch(serverLevel, effectiveBlocksPerTick());
    if (this.autoEject) {
      ejectOutputItems(serverLevel);
    }
  }

  /**
   * 基础 32 格/tick；速度插件与批处理插件叠加单 tick 批量掘进上限（上限 {@link #MAX_BLOCKS_PER_TICK}）。
   */
  public int effectiveBlocksPerTick() {
    int speedCount = this.upgrades.getCount(MachineUpgradeType.SPEED);
    int batchCount = this.upgrades.getCount(MachineUpgradeType.BATCH);
    int speedFactor = Math.max(
      BASE_BLOCKS_PER_TICK,
      (int) Math.round(
        BASE_BLOCKS_PER_TICK *
        MachineUpgradeTable.multiplier(MachineUpgradeType.SPEED, speedCount)
      )
    );
    int batchFactor = MachineUpgradeTable.batchSize(batchCount);
    long combined = (long) speedFactor * (long) batchFactor;
    return (int) Math.max(
      BASE_BLOCKS_PER_TICK,
      Math.min(MAX_BLOCKS_PER_TICK, combined)
    );
  }

  private void settleMiningBatch(ServerLevel serverLevel, int batchLimit) {
    int mined = 0;
    int attempts = 0;
    int maxAttempts = Math.min(this.queueSize, batchLimit + 64);
    boolean hasSolidification =
      this.upgrades.getCount(MachineUpgradeType.SOLIDIFICATION) > 0;
    boolean hasDewatering =
      this.upgrades.getCount(MachineUpgradeType.DEWATERING) > 0;
    boolean hasBackfill =
      this.upgrades.getCount(MachineUpgradeType.BACKFILL) > 0;
    boolean hasBoundary =
      this.upgrades.getCount(MachineUpgradeType.BOUNDARY) > 0;
    ChunkDestroyerBounds boundaryBox = hasBoundary ? computeChunkBounds() : null;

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
          hasSolidification,
          hasDewatering,
          hasBackfill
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

        List<ItemStack> plantDrops = List.of();
        if (
          !this.voidOutput &&
          MiningDewaterer.isHarvestableWaterPlant(targetState)
        ) {
          plantDrops = MiningDewaterer.computeWaterPlantDrops(
            serverLevel,
            targetPos,
            targetState
          );
          if (!ensureOutputSpace(serverLevel, plantDrops)) {
            if (mined == 0) {
              setStateIfChanged(ActiveMinerState.STALLED_OUTPUT);
            }
            return;
          }
        }

        pollQueue();
        this.energyStorage.consumeEnergy(dewaterEnergy);
        if (hasBoundary && boundaryBox != null) {
          MiningBoundarySealer.sealOutsideFluidsAdjacentTo(
            serverLevel,
            targetPos,
            boundaryBox.minBlockX(),
            boundaryBox.maxBlockX(),
            boundaryBox.minY(),
            boundaryBox.maxY(),
            boundaryBox.minBlockZ(),
            boundaryBox.maxBlockZ()
          );
        }
        MiningDewaterer.applyDewater(serverLevel, targetPos, targetState);
        if (!this.voidOutput) {
          insertAllOutputs(plantDrops);
        }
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

      boolean backfillApplies =
        appliesBottomBackfill(serverLevel, targetPos, hasBackfill) &&
        !targetState.is(Blocks.SMOOTH_STONE);
      int replaceSlot = !backfillApplies && this.replaceBlocks
        ? findReplacementSlot()
        : -1;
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

      boolean doBackfill = backfillApplies;
      boolean targetIsAir = targetState.isAir();
      boolean doSlotReplace =
        !doBackfill && this.replaceBlocks && replaceSlot >= 0;
      long energyCost = doBackfill && targetIsAir
        ? effectiveSolidifyEnergy()
        : effectiveBlockEnergy(doSlotReplace || doBackfill);
      if (this.energyStorage.getEnergyStoredLong() < energyCost) {
        if (mined == 0) {
          setStateIfChanged(ActiveMinerState.STALLED_ENERGY);
        }
        return;
      }

      List<ItemStack> drops = List.of();
      if (!this.voidOutput && !targetIsAir) {
        drops = computeDrops(serverLevel, targetPos, targetState);
        if (!ensureOutputSpace(serverLevel, drops)) {
          if (mined == 0) {
            setStateIfChanged(ActiveMinerState.STALLED_OUTPUT);
          }
          return;
        }
      }

      pollQueue();
      this.energyStorage.consumeEnergy(energyCost);

      BlockState nextWorldState = Blocks.AIR.defaultBlockState();
      if (doBackfill) {
        nextWorldState = Blocks.SMOOTH_STONE.defaultBlockState();
      } else if (doSlotReplace) {
        ItemStack replaceStack = this.inventory.getStackInSlot(replaceSlot);
        if (replaceStack.getItem() instanceof BlockItem blockItem) {
          nextWorldState = blockItem.getBlock().defaultBlockState();
          replaceStack.shrink(1);
          this.inventory.setStackInSlot(replaceSlot, replaceStack);
        }
      }

      if (this.particles && !targetIsAir) {
        serverLevel.levelEvent(
          LevelEvent.PARTICLES_DESTROY_BLOCK,
          targetPos,
          Block.getId(targetState)
        );
      }
      if (hasBoundary && boundaryBox != null) {
        MiningBoundarySealer.sealOutsideFluidsAdjacentTo(
          serverLevel,
          targetPos,
          boundaryBox.minBlockX(),
          boundaryBox.maxBlockX(),
          boundaryBox.minY(),
          boundaryBox.maxY(),
          boundaryBox.minBlockZ(),
          boundaryBox.maxBlockZ()
        );
      }
      serverLevel.setBlock(targetPos, nextWorldState, Block.UPDATE_ALL);
      if (!this.voidOutput && !targetIsAir) {
        insertAllOutputs(drops);
      }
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

  private void discardInvalidFrontTargets(ServerLevel level, int maxSkips) {
    boolean hasSolidification =
      this.upgrades.getCount(MachineUpgradeType.SOLIDIFICATION) > 0;
    boolean hasDewatering =
      this.upgrades.getCount(MachineUpgradeType.DEWATERING) > 0;
    boolean hasBackfill =
      this.upgrades.getCount(MachineUpgradeType.BACKFILL) > 0;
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
          hasSolidification,
          hasDewatering,
          hasBackfill
        )
      ) {
        break;
      }
      pollQueue();
      skipped++;
    }
  }

  private void advanceScanCursor(ServerLevel level) {
    ChunkDestroyerBounds bounds = computeChunkBounds();
    boolean hasSolidification =
      this.upgrades.getCount(MachineUpgradeType.SOLIDIFICATION) > 0;
    boolean hasDewatering =
      this.upgrades.getCount(MachineUpgradeType.DEWATERING) > 0;
    boolean hasBoundary =
      this.upgrades.getCount(MachineUpgradeType.BOUNDARY) > 0;
    boolean hasBackfill =
      this.upgrades.getCount(MachineUpgradeType.BACKFILL) > 0;
    int forceScanAirMaxY =
      hasBackfill && level.dimension() != Level.END
        ? level.getMinBuildHeight() + BOTTOM_BACKFILL_MAX_OFFSET
        : Integer.MIN_VALUE;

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
      bounds.minBlockX(),
      bounds.maxBlockX(),
      bounds.minY(),
      bounds.maxY(),
      bounds.minBlockZ(),
      bounds.maxBlockZ(),
      SCAN_CHECKS_PER_TICK,
      hasBoundary,
      forceScanAirMaxY,
      () -> this.queueSize < MAX_SCAN_QUEUE_SIZE,
      (pos, state) ->
        canProcessTarget(
          level,
          pos,
          state,
          hasSolidification,
          hasDewatering,
          hasBackfill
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
    ChunkDestroyerBounds bounds = computeChunkBounds();
    this.scanX = bounds.minBlockX();
    this.scanY = bounds.maxY();
    this.scanZ = bounds.minBlockZ();
    this.scanComplete = false;
    this.scanInitialized = true;
    this.scannedPositions = 0L;
    this.totalScanPositions = bounds.totalPositions();
    this.queueHead = 0;
    this.queueSize = 0;
  }

  public void rescan() {
    resetScanStateInternal();
    this.state = this.running ? ActiveMinerState.SCANNING : ActiveMinerState.IDLE;
    setChanged();
  }

  public ChunkDestroyerBounds computeChunkBounds() {
    int worldMinY = this.level != null ? this.level.getMinBuildHeight() : -64;
    int worldMaxY =
      this.level != null ? this.level.getMaxBuildHeight() - 1 : 319;
    return ChunkDestroyerBounds.compute(
      this.worldPosition,
      this.negX,
      this.posX,
      this.negZ,
      this.posZ,
      worldMinY,
      worldMaxY
    );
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
    for (BlockPos p : ActiveMinerStructure.allPositions(
      this.worldPosition,
      facing
    )) {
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
          neighborBlock instanceof ChunkDestroyerBlock ||
          neighborBlock instanceof ChunkDestroyerPartBlock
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
      simulated.setStackInSlot(
        i,
        this.inventory.getStackInSlot(OUTPUT_SLOT_START + i).copy()
      );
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
      if (!stack.isEmpty() && ActiveMinerBlockEntity.isValidReplacementItem(stack)) {
        return slot;
      }
    }
    return -1;
  }

  public static final int BOTTOM_BACKFILL_MAX_OFFSET = 4;

  /**
   * 区块破坏器专属回填条件：安装回填升级、非末地维度，且目标处于世界底层至底层+4 格（{@code [minBuildHeight, minBuildHeight + 4]}）。
   */
  public static boolean appliesBottomBackfill(
    ServerLevel level,
    BlockPos pos,
    boolean hasBackfill
  ) {
    if (!hasBackfill || level.dimension() == Level.END) {
      return false;
    }
    int minY = level.getMinBuildHeight();
    return pos.getY() >= minY && pos.getY() <= minY + BOTTOM_BACKFILL_MAX_OFFSET;
  }

  private static boolean canProcessTarget(
    ServerLevel level,
    BlockPos pos,
    BlockState state,
    boolean hasSolidification,
    boolean hasDewatering,
    boolean hasBackfill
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
    boolean bottomBackfill = appliesBottomBackfill(level, pos, hasBackfill);
    if (bottomBackfill && state.isAir()) {
      return true;
    }
    if (isProtectedBlock(level, pos, state)) {
      return false;
    }
    // 底层回填后生成的平滑石不再重复挖掘，防止反复刷石陷入死循环
    return !bottomBackfill || !state.is(Blocks.SMOOTH_STONE);
  }

  /**
   * 跳过空气、可替换流体、不可破坏方块、自身多方块部件以及所有带方块实体的方块。
   */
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
      block instanceof ChunkDestroyerBlock ||
      block instanceof ChunkDestroyerPartBlock ||
      block instanceof ActiveMinerBlock ||
      block instanceof ActiveMinerPartBlock
    ) {
      return true;
    }
    return state.hasBlockEntity() || level.getBlockEntity(pos) != null;
  }

  public long effectiveBlockEnergy(boolean withReplacement) {
    long base =
      BASE_ENERGY_PER_BLOCK *
        (this.silkTouch ? SILK_TOUCH_ENERGY_MULTIPLIER : 1L) +
      (withReplacement ? REPLACE_EXTRA_ENERGY_PER_BLOCK : 0L);
    int energyCount = this.upgrades.getCount(
      MachineUpgradeType.ENERGY_CONSUMPTION
    );
    return MachineUpgradeTable.effectiveEnergyCost(base, energyCount);
  }

  public long effectiveSolidifyEnergy() {
    int energyCount = this.upgrades.getCount(
      MachineUpgradeType.ENERGY_CONSUMPTION
    );
    return MachineUpgradeTable.effectiveEnergyCost(
      SOLIDIFY_ENERGY_PER_BLOCK,
      energyCount
    );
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

  public Direction getFacing() {
    BlockState blockState = getBlockState();
    return blockState.hasProperty(ChunkDestroyerBlock.FACING)
      ? blockState.getValue(ChunkDestroyerBlock.FACING)
      : Direction.NORTH;
  }

  public boolean stillValid(Player player) {
    if (
      this.level == null || this.level.getBlockEntity(this.worldPosition) != this
    ) {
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

  public int getNegX() {
    return this.negX;
  }

  public int getPosX() {
    return this.posX;
  }

  public int getNegZ() {
    return this.negZ;
  }

  public int getPosZ() {
    return this.posZ;
  }

  public void setChunkExtents(int negX, int posX, int negZ, int posZ) {
    this.negX = ChunkDestroyerBounds.clampExtent(negX);
    this.posX = ChunkDestroyerBounds.clampExtent(posX);
    this.negZ = ChunkDestroyerBounds.clampExtent(negZ);
    this.posZ = ChunkDestroyerBounds.clampExtent(posZ);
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

  public boolean isSilkTouch() {
    return this.silkTouch;
  }

  public void setSilkTouch(boolean silkTouch) {
    if (this.silkTouch != silkTouch) {
      this.silkTouch = silkTouch;
      setChanged();
    }
  }

  public boolean isVoidOutput() {
    return this.voidOutput;
  }

  public void setVoidOutput(boolean voidOutput) {
    if (this.voidOutput != voidOutput) {
      this.voidOutput = voidOutput;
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
    ChunkDestroyerBounds bounds = computeChunkBounds();
    MiningChunkLoader.syncForcedRange(
      level,
      this.worldPosition,
      this.forcedChunks,
      bounds.minChunkX(),
      bounds.maxChunkX(),
      bounds.minChunkZ(),
      bounds.maxChunkZ()
    );
    if (this.upgrades.getCount(MachineUpgradeType.DEWATERING) > 0) {
      MiningDewaterer.registerActiveZone(
        level,
        this.worldPosition,
        bounds.minBlockX(),
        bounds.maxBlockX(),
        bounds.minY(),
        bounds.maxY(),
        bounds.minBlockZ(),
        bounds.maxBlockZ()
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
    return new ChunkDestroyerMenu(containerId, playerInventory, this);
  }

  @Override
  public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
    CompoundTag tag = new CompoundTag();
    tag.putBoolean("ClientSyncOnly", true);
    tag.putInt("NegX", this.negX);
    tag.putInt("PosX", this.posX);
    tag.putInt("NegZ", this.negZ);
    tag.putInt("PosZ", this.posZ);
    return tag;
  }

  @Override
  public void handleUpdateTag(
    CompoundTag tag,
    HolderLookup.Provider registries
  ) {
    if (tag.getBoolean("ClientSyncOnly")) {
      this.negX = ChunkDestroyerBounds.clampExtent(tag.getInt("NegX"));
      this.posX = ChunkDestroyerBounds.clampExtent(tag.getInt("PosX"));
      this.negZ = ChunkDestroyerBounds.clampExtent(tag.getInt("NegZ"));
      this.posZ = ChunkDestroyerBounds.clampExtent(tag.getInt("PosZ"));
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
      this.negX != DEFAULT_NEG_X ||
      this.posX != DEFAULT_POS_X ||
      this.negZ != DEFAULT_NEG_Z ||
      this.posZ != DEFAULT_POS_Z ||
      this.silkTouch ||
      this.voidOutput ||
      this.replaceBlocks ||
      this.replaceDepletedPolicy != ReplaceDepletedPolicy.WAIT ||
      !this.autoEject ||
      this.redstoneMode != RedstoneControlMode.IGNORE ||
      !this.particles ||
      !this.running
    );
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
    tag.remove("ScanInitialized");
    tag.remove("ScanComplete");
    tag.remove("ScanX");
    tag.remove("ScanY");
    tag.remove("ScanZ");
    tag.remove("ScannedPositions");
    tag.remove("TotalScanPositions");
    tag.remove("ScanQueue");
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

    tag.putInt("NegX", this.negX);
    tag.putInt("PosX", this.posX);
    tag.putInt("NegZ", this.negZ);
    tag.putInt("PosZ", this.posZ);
    tag.putBoolean("SilkTouch", this.silkTouch);
    tag.putBoolean("VoidOutput", this.voidOutput);
    tag.putBoolean("ReplaceBlocks", this.replaceBlocks);
    tag.putString("ReplacePolicy", this.replaceDepletedPolicy.name());
    tag.putBoolean("AutoEject", this.autoEject);
    tag.putString("RedstoneMode", this.redstoneMode.name());
    tag.putBoolean("Particles", this.particles);
    tag.putBoolean("Running", this.running);
    tag.putString("MinerState", this.state.name());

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
        queueSnapshot[i] =
          this.scanQueue[(this.queueHead + i) % MAX_SCAN_QUEUE_SIZE];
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

    if (tag.contains("NegX")) {
      this.negX = ChunkDestroyerBounds.clampExtent(tag.getInt("NegX"));
    }
    if (tag.contains("PosX")) {
      this.posX = ChunkDestroyerBounds.clampExtent(tag.getInt("PosX"));
    }
    if (tag.contains("NegZ")) {
      this.negZ = ChunkDestroyerBounds.clampExtent(tag.getInt("NegZ"));
    }
    if (tag.contains("PosZ")) {
      this.posZ = ChunkDestroyerBounds.clampExtent(tag.getInt("PosZ"));
    }
    this.silkTouch = tag.getBoolean("SilkTouch");
    this.voidOutput = tag.getBoolean("VoidOutput");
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
      return ChunkDestroyerBlockEntity.this.inventory.getStackInSlot(slot);
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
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
      return ChunkDestroyerBlockEntity.this.inventory.extractItem(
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
      return ChunkDestroyerBlockEntity.this.inventory.getSlotLimit(slot);
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
      return false;
    }
  }
}
