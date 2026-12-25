/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.blockentity;

import aestastel.coraconic.common.block.FluidExtractionPumpBlock;
import aestastel.coraconic.common.compat.MekanismCompat;
import aestastel.coraconic.common.energy.EnergyFaceConfigurable;
import aestastel.coraconic.common.energy.EnergyFaceMode;
import aestastel.coraconic.common.energy.EnergyFaceModeHolder;
import aestastel.coraconic.common.energy.EnergyRelativeFace;
import aestastel.coraconic.common.energy.ModEnergyStorage;
import aestastel.coraconic.common.fluid.FluidFaceModeHolder;
import aestastel.coraconic.common.fluid.FluidFaceTransfer;
import aestastel.coraconic.common.fluid.FluidIOConfigurable;
import aestastel.coraconic.common.machine.upgrade.MachineUpgradeConfigurable;
import aestastel.coraconic.common.machine.upgrade.MachineUpgradeHolder;
import aestastel.coraconic.common.machine.upgrade.MachineUpgradeTable;
import aestastel.coraconic.common.machine.upgrade.MachineUpgradeType;
import aestastel.coraconic.common.menu.FluidExtractionPumpMenu;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.Container;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BucketPickup;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.FluidActionResult;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

/**
 * 流体提取泵方块实体：
 * <ul>
 *   <li>96 B（96,000 mB）内部流体缓存，640,000 FE 基础能量缓存（10,000 FE/t 基础输入）</li>
 *   <li>支持速度、能量存储、能量消耗 3 类升级插件（不支持批处理）</li>
 *   <li>面配置限定：顶面流体输出（输出/阻断），四周四面能量输入（输入/阻断）</li>
 *   <li>抽取范围：正下方 16×16×16 盒内（X/Z: -8..+7, Y: -1..-16）与正下方连通的流体池；
 *       水不消耗源方块，非水流体按最外/最底层优先抽取并消耗源方块</li>
 * </ul>
 */
public class FluidExtractionPumpBlockEntity
  extends BlockEntity
  implements
    Container,
    MenuProvider,
    EnergyFaceConfigurable,
    FluidIOConfigurable,
    MachineUpgradeConfigurable
{

  public static final int SLOT_DISCHARGE = 0;
  public static final int SLOT_FLUID_OUTPUT = 1;
  public static final int SLOT_COUNT = 2;

  public static final int FLUID_CAPACITY = 96_000;
  public static final long BASE_ENERGY_CAPACITY = 640_000L;
  public static final long BASE_MAX_ENERGY_INPUT = 10_000L;
  public static final int BASE_FLUID_PER_TICK = 50;
  public static final long BASE_ENERGY_PER_TICK = 50L;
  public static final int SOURCE_BLOCK_FLUID_MB = 1_000;
  public static final int BASE_FLUID_TRANSFER = 4_000;

  public static final int RANGE_X_NEG = 8;
  public static final int RANGE_X_POS = 7;
  public static final int RANGE_Z_NEG = 8;
  public static final int RANGE_Z_POS = 7;
  public static final int RANGE_DEPTH = 16;

  public static final EnumSet<MachineUpgradeType> SUPPORTED_UPGRADES =
    EnumSet.of(
      MachineUpgradeType.SPEED,
      MachineUpgradeType.ENERGY_STORAGE,
      MachineUpgradeType.ENERGY_CONSUMPTION
    );

  /**
   * 构造流体提取泵当前运行时支持的插件集合：
   * 基础支持速度/能量存储/能量消耗；当通用机械已加载且过滤升级与重水可用时额外支持过滤升级。
   */
  public static EnumSet<MachineUpgradeType> buildSupportedUpgrades() {
    EnumSet<MachineUpgradeType> set = EnumSet.copyOf(SUPPORTED_UPGRADES);
    if (MekanismCompat.isFilterUpgradeAvailable()) {
      set.add(MachineUpgradeType.FILTER);
    }
    return set;
  }

  public static final int STATUS_IDLE = 0;
  public static final int STATUS_PUMPING = 1;
  public static final int STATUS_NO_ENERGY = 2;
  public static final int STATUS_TANK_FULL = 3;
  public static final int STATUS_FLUID_MISMATCH = 4;

  private static final int MAX_BFS_NODES = 16 * 16 * 16;
  private static final int RESCAN_INTERVAL_TICKS = 40;

  private final ModEnergyStorage energyStorage;
  private final FluidTank tank;
  private final EnergyFaceModeHolder energyFaceModes;
  private final FluidFaceModeHolder fluidFaceModes;
  private final MachineUpgradeHolder upgrades;

  private int statusCode = STATUS_IDLE;
  private FluidStack lastSyncedFluid = FluidStack.EMPTY;
  // 非水流体消耗源方块后的守恒待收集余量（每消耗 1 格源方块补入 1,000 mB，按每 tick 固定速率平滑注入储罐）
  private FluidStack pendingSourceFluid = FluidStack.EMPTY;

  // 非水连通源队列缓存（按 BFS 距离最远 -> Y 最低 -> 水平最远排序）
  private final ArrayDeque<BlockPos> cachedSources = new ArrayDeque<>();
  private @Nullable Fluid cachedSourceFluid = null;
  private int emptyRescanCooldown = 0;

  private final ItemStackHandler inventory = new ItemStackHandler(SLOT_COUNT) {
    @Override
    protected void onContentsChanged(int slot) {
      FluidExtractionPumpBlockEntity.this.setChanged();
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
      return switch (slot) {
        case SLOT_DISCHARGE -> {
          IEnergyStorage itemEnergy = stack.getCapability(
            Capabilities.EnergyStorage.ITEM
          );
          yield itemEnergy != null && itemEnergy.canExtract();
        }
        case SLOT_FLUID_OUTPUT -> stack.getCapability(
          Capabilities.FluidHandler.ITEM
        ) !=
        null;
        default -> false;
      };
    }
  };

  public FluidExtractionPumpBlockEntity(
    BlockEntityType<?> type,
    BlockPos pos,
    BlockState state
  ) {
    super(type, pos, state);
    this.energyStorage = new ModEnergyStorage(
      BASE_ENERGY_CAPACITY,
      BASE_MAX_ENERGY_INPUT,
      0L,
      this::setChanged
    );
    this.tank = new FluidTank(FLUID_CAPACITY) {
      @Override
      public boolean isFluidValid(FluidStack stack) {
        FluidStack current = getFluid();
        return (
          current.isEmpty() ||
          FluidStack.isSameFluidSameComponents(current, stack)
        );
      }

      @Override
      protected void onContentsChanged() {
        FluidExtractionPumpBlockEntity.this.onTankChanged();
      }
    };
    this.energyFaceModes = EnergyFaceModeHolder.inputOnly(
      this,
      this.energyStorage,
      this::setChanged
    );
    this.energyFaceModes.set(EnergyRelativeFace.UP, EnergyFaceMode.BLOCKED);
    this.energyFaceModes.set(EnergyRelativeFace.DOWN, EnergyFaceMode.BLOCKED);

    this.fluidFaceModes = new FluidFaceModeHolder(
      this,
      EnergyFaceMode.OUTPUT,
      mode -> mode == EnergyFaceMode.OUTPUT || mode == EnergyFaceMode.BLOCKED,
      this.tank,
      this::setChanged
    );
    for (EnergyRelativeFace face : EnergyRelativeFace.values()) {
      if (!isFluidSideSupported(face)) {
        this.fluidFaceModes.set(face, EnergyFaceMode.BLOCKED);
      }
    }

    this.upgrades = new MachineUpgradeHolder(
      buildSupportedUpgrades(),
      this::onUpgradesChanged
    );
  }

  private void onUpgradesChanged() {
    syncEnergyUpgrades();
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
  }

  private void onTankChanged() {
    setChanged();
    if (this.level != null && !this.level.isClientSide) {
      FluidStack current = this.tank.getFluid();
      boolean changed =
        (current.isEmpty() != this.lastSyncedFluid.isEmpty()) ||
        (current.getAmount() != this.lastSyncedFluid.getAmount()) ||
        (!current.isEmpty() &&
          !FluidStack.isSameFluidSameComponents(current, this.lastSyncedFluid));
      if (changed) {
        this.lastSyncedFluid = current.copy();
        this.level.sendBlockUpdated(
          this.worldPosition,
          getBlockState(),
          getBlockState(),
          Block.UPDATE_CLIENTS
        );
      }
    }
  }

  public void tick() {
    if (!(this.level instanceof ServerLevel serverLevel)) {
      return;
    }

    drainDischargeSlot();
    fillFluidOutputSlot();

    // 顶面主动向邻接管道/容器推送流体
    if (
      !this.tank.isEmpty() &&
      getRelativeFluidFaceMode(EnergyRelativeFace.UP) == EnergyFaceMode.OUTPUT
    ) {
      FluidFaceTransfer.transferFluidFaces(
        serverLevel,
        this.worldPosition,
        this,
        effectiveFluidTransfer(),
        this::getFluidHandlerForSide
      );
    }

    int tankSpace = this.tank.getSpace();
    if (tankSpace <= 0) {
      setStatusIfChanged(STATUS_TANK_FULL);
      return;
    }

    int ratePerTick = effectiveFluidPerTick();
    int maxGain = Math.min(ratePerTick, tankSpace);
    long energyPerTick = effectiveEnergyPerTick();
    long minEnergy = calcEnergyForAmount(1, ratePerTick, energyPerTick);
    if (this.energyStorage.getEnergyStoredLong() < minEnergy) {
      setStatusIfChanged(STATUS_NO_ENERGY);
      return;
    }

    FluidStack existing = this.tank.getFluid();

    // 若上 tick 消耗的非水源方块仍有待收集余量，优先按固定速率继续平滑注入（并按需续抽同种连通源）
    if (!this.pendingSourceFluid.isEmpty()) {
      Fluid pendingFluid = this.pendingSourceFluid.getFluid();
      if (!existing.isEmpty() && !existing.getFluid().isSame(pendingFluid)) {
        setStatusIfChanged(STATUS_FLUID_MISMATCH);
        return;
      }
      if (this.pendingSourceFluid.getAmount() < maxGain) {
        AnchorResult anchor = findAnchorFluid(serverLevel);
        if (anchor != null && anchor.fluid().isSame(pendingFluid)) {
          refillPendingNonWaterSources(
            serverLevel,
            anchor.pos(),
            pendingFluid,
            maxGain
          );
        }
      }
      int desired = Math.min(maxGain, this.pendingSourceFluid.getAmount());
      int deliverable = clampAmountByEnergy(desired, ratePerTick, energyPerTick);
      if (deliverable <= 0) {
        setStatusIfChanged(STATUS_NO_ENERGY);
        return;
      }
      long cost = calcEnergyForAmount(deliverable, ratePerTick, energyPerTick);
      this.energyStorage.consumeEnergy(cost);
      int filled = this.tank.fill(
        new FluidStack(pendingFluid, deliverable),
        IFluidHandler.FluidAction.EXECUTE
      );
      if (filled > 0) {
        this.pendingSourceFluid.shrink(filled);
        if (this.pendingSourceFluid.isEmpty()) {
          this.pendingSourceFluid = FluidStack.EMPTY;
        }
        setStatusIfChanged(STATUS_PUMPING);
        setChanged();
      }
      return;
    }

    AnchorResult anchor = findAnchorFluid(serverLevel);
    if (anchor == null) {
      clearSourceCache();
      setStatusIfChanged(STATUS_IDLE);
      return;
    }

    Fluid targetFluid = anchor.fluid();
    boolean isWater = isInfiniteWater(targetFluid);
    Fluid outputFluid = isWater
      ? MekanismCompat.resolvePumpWaterOutput(
          targetFluid,
          this.upgrades.getCount(MachineUpgradeType.FILTER) > 0
        )
      : targetFluid;
    if (!existing.isEmpty() && !existing.getFluid().isSame(outputFluid)) {
      setStatusIfChanged(STATUS_FLUID_MISMATCH);
      return;
    }

    if (isWater) {
      clearSourceCache();
      if (!hasConnectedWaterSource(serverLevel, anchor.pos(), targetFluid)) {
        setStatusIfChanged(STATUS_IDLE);
        return;
      }
      int deliverable = clampAmountByEnergy(maxGain, ratePerTick, energyPerTick);
      if (deliverable <= 0) {
        setStatusIfChanged(STATUS_NO_ENERGY);
        return;
      }
      long cost = calcEnergyForAmount(deliverable, ratePerTick, energyPerTick);
      this.energyStorage.consumeEnergy(cost);
      this.tank.fill(
        new FluidStack(outputFluid, deliverable),
        IFluidHandler.FluidAction.EXECUTE
      );
      setStatusIfChanged(STATUS_PUMPING);
      setChanged();
      return;
    }

    // 非水流体：消耗连通源方块补充待收集余量，再按每 tick 固定速率平滑入罐
    refillPendingNonWaterSources(serverLevel, anchor.pos(), targetFluid, maxGain);
    if (this.pendingSourceFluid.isEmpty()) {
      setStatusIfChanged(STATUS_IDLE);
      return;
    }
    int desired = Math.min(maxGain, this.pendingSourceFluid.getAmount());
    int deliverable = clampAmountByEnergy(desired, ratePerTick, energyPerTick);
    if (deliverable <= 0) {
      setStatusIfChanged(STATUS_NO_ENERGY);
      return;
    }
    long cost = calcEnergyForAmount(deliverable, ratePerTick, energyPerTick);
    this.energyStorage.consumeEnergy(cost);
    int filled = this.tank.fill(
      new FluidStack(targetFluid, deliverable),
      IFluidHandler.FluidAction.EXECUTE
    );
    if (filled > 0) {
      this.pendingSourceFluid.shrink(filled);
      if (this.pendingSourceFluid.isEmpty()) {
        this.pendingSourceFluid = FluidStack.EMPTY;
      }
      setStatusIfChanged(STATUS_PUMPING);
      setChanged();
    }
  }

  private void refillPendingNonWaterSources(
    ServerLevel serverLevel,
    BlockPos anchorPos,
    Fluid targetFluid,
    int requiredAmount
  ) {
    if (
      this.cachedSourceFluid == null ||
      !this.cachedSourceFluid.isSame(targetFluid)
    ) {
      clearSourceCache();
    }
    while (this.pendingSourceFluid.getAmount() < requiredAmount) {
      if (this.cachedSources.isEmpty()) {
        if (this.emptyRescanCooldown > 0) {
          this.emptyRescanCooldown--;
          return;
        }
        rebuildConnectedSourceQueue(serverLevel, anchorPos, targetFluid);
        if (this.cachedSources.isEmpty()) {
          this.emptyRescanCooldown = RESCAN_INTERVAL_TICKS;
          return;
        }
      }
      BlockPos sourcePos = pollNextValidSource(serverLevel, targetFluid);
      if (sourcePos == null) {
        rebuildConnectedSourceQueue(serverLevel, anchorPos, targetFluid);
        sourcePos = pollNextValidSource(serverLevel, targetFluid);
      }
      if (sourcePos == null) {
        this.emptyRescanCooldown = RESCAN_INTERVAL_TICKS;
        return;
      }
      if (consumeFluidSource(serverLevel, sourcePos)) {
        if (this.pendingSourceFluid.isEmpty()) {
          this.pendingSourceFluid = new FluidStack(
            targetFluid,
            SOURCE_BLOCK_FLUID_MB
          );
        } else {
          this.pendingSourceFluid.grow(SOURCE_BLOCK_FLUID_MB);
        }
      }
    }
  }

  private static long calcEnergyForAmount(
    int amount,
    int ratePerTick,
    long energyPerTick
  ) {
    if (amount <= 0) {
      return 0L;
    }
    if (amount >= ratePerTick) {
      return energyPerTick;
    }
    return Math.max(
      1L,
      Math.round((double) energyPerTick * amount / Math.max(1, ratePerTick))
    );
  }

  private int clampAmountByEnergy(
    int desiredAmount,
    int ratePerTick,
    long energyPerTick
  ) {
    long stored = this.energyStorage.getEnergyStoredLong();
    long fullCost = calcEnergyForAmount(desiredAmount, ratePerTick, energyPerTick);
    if (stored >= fullCost) {
      return desiredAmount;
    }
    if (stored <= 0L || energyPerTick <= 0L) {
      return 0;
    }
    int affordable = (int) Math.floor(
      (double) stored * Math.max(1, ratePerTick) / energyPerTick
    );
    return Math.max(0, Math.min(desiredAmount, affordable));
  }

  private void setStatusIfChanged(int nextStatus) {
    if (this.statusCode != nextStatus) {
      this.statusCode = nextStatus;
      setChanged();
    }
  }

  private void clearSourceCache() {
    this.cachedSources.clear();
    this.cachedSourceFluid = null;
    this.emptyRescanCooldown = 0;
  }

  private record AnchorResult(BlockPos pos, Fluid fluid) {}

  /**
   * 从泵正下方开始竖直向下搜索（最多 16 格），穿透空气直至遇到首个流体或实心方块。
   */
  private @Nullable AnchorResult findAnchorFluid(ServerLevel level) {
    int minY = Math.max(
      level.getMinBuildHeight(),
      this.worldPosition.getY() - RANGE_DEPTH
    );
    int px = this.worldPosition.getX();
    int pz = this.worldPosition.getZ();
    for (int y = this.worldPosition.getY() - 1; y >= minY; y--) {
      BlockPos pos = new BlockPos(px, y, pz);
      if (!level.isLoaded(pos)) {
        return null;
      }
      BlockState state = level.getBlockState(pos);
      FluidState fluidState = state.getFluidState();
      if (!fluidState.isEmpty()) {
        Fluid sourceType = normalizeSourceFluid(fluidState.getType());
        if (sourceType != Fluids.EMPTY) {
          return new AnchorResult(pos, sourceType);
        }
      }
      if (!state.isAir()) {
        return null;
      }
    }
    return null;
  }

  private static Fluid normalizeSourceFluid(Fluid fluid) {
    if (fluid == Fluids.FLOWING_WATER) {
      return Fluids.WATER;
    }
    if (fluid == Fluids.FLOWING_LAVA) {
      return Fluids.LAVA;
    }
    if (
      fluid instanceof net.minecraft.world.level.material.FlowingFluid flowing
    ) {
      return flowing.getSource();
    }
    return fluid;
  }

  private static boolean isInfiniteWater(Fluid fluid) {
    return (
      fluid.isSame(Fluids.WATER) ||
      fluid.defaultFluidState().is(FluidTags.WATER)
    );
  }

  private boolean isWithinBox(ServerLevel level, BlockPos pos) {
    int px = this.worldPosition.getX();
    int py = this.worldPosition.getY();
    int pz = this.worldPosition.getZ();
    int minY = Math.max(level.getMinBuildHeight(), py - RANGE_DEPTH);
    return (
      pos.getX() >= px - RANGE_X_NEG &&
      pos.getX() <= px + RANGE_X_POS &&
      pos.getZ() >= pz - RANGE_Z_NEG &&
      pos.getZ() <= pz + RANGE_Z_POS &&
      pos.getY() >= minY &&
      pos.getY() <= py - 1
    );
  }

  private boolean hasConnectedWaterSource(
    ServerLevel level,
    BlockPos anchorPos,
    Fluid waterFluid
  ) {
    FluidState anchorFluidState = level.getFluidState(anchorPos);
    if (
      anchorFluidState.isSource() &&
      normalizeSourceFluid(anchorFluidState.getType()).isSame(waterFluid)
    ) {
      return true;
    }
    ArrayDeque<BlockPos> queue = new ArrayDeque<>();
    java.util.HashSet<Long> visited = new java.util.HashSet<>();
    queue.add(anchorPos);
    visited.add(anchorPos.asLong());
    while (!queue.isEmpty() && visited.size() < MAX_BFS_NODES) {
      BlockPos cur = queue.poll();
      for (Direction dir : Direction.values()) {
        BlockPos next = cur.relative(dir);
        long key = next.asLong();
        if (visited.contains(key) || !isWithinBox(level, next)) {
          continue;
        }
        if (!level.isLoaded(next)) {
          continue;
        }
        FluidState fs = level.getFluidState(next);
        if (fs.isEmpty()) {
          continue;
        }
        if (!normalizeSourceFluid(fs.getType()).isSame(waterFluid)) {
          continue;
        }
        if (fs.isSource()) {
          return true;
        }
        visited.add(key);
        queue.add(next);
      }
    }
    return false;
  }

  private record CandidateSource(
    BlockPos pos,
    int bfsDistance,
    int y,
    int horizontalDistSq
  ) {}

  private void rebuildConnectedSourceQueue(
    ServerLevel level,
    BlockPos anchorPos,
    Fluid targetFluid
  ) {
    this.cachedSources.clear();
    this.cachedSourceFluid = targetFluid;

    ArrayDeque<BlockPos> queue = new ArrayDeque<>();
    Map<Long, Integer> distances = new HashMap<>();
    List<CandidateSource> found = new ArrayList<>();

    int px = this.worldPosition.getX();
    int pz = this.worldPosition.getZ();

    queue.add(anchorPos);
    distances.put(anchorPos.asLong(), 0);

    while (!queue.isEmpty() && distances.size() <= MAX_BFS_NODES) {
      BlockPos cur = queue.poll();
      int curDist = distances.get(cur.asLong());
      FluidState curFs = level.getFluidState(cur);
      if (
        curFs.isSource() &&
        normalizeSourceFluid(curFs.getType()).isSame(targetFluid)
      ) {
        int dx = cur.getX() - px;
        int dz = cur.getZ() - pz;
        found.add(
          new CandidateSource(cur, curDist, cur.getY(), dx * dx + dz * dz)
        );
      }

      for (Direction dir : Direction.values()) {
        BlockPos next = cur.relative(dir);
        long key = next.asLong();
        if (distances.containsKey(key) || !isWithinBox(level, next)) {
          continue;
        }
        if (!level.isLoaded(next)) {
          continue;
        }
        FluidState nextFs = level.getFluidState(next);
        if (nextFs.isEmpty()) {
          continue;
        }
        if (!normalizeSourceFluid(nextFs.getType()).isSame(targetFluid)) {
          continue;
        }
        distances.put(key, curDist + 1);
        queue.add(next);
      }
    }

    // 按 BFS 距离由远及近（保证不破坏连通性）、同距优先低 Y、再优先水平最远排序
    found.sort(
      Comparator.comparingInt(CandidateSource::bfsDistance)
        .reversed()
        .thenComparingInt(CandidateSource::y)
        .thenComparing(
          Comparator.comparingInt(CandidateSource::horizontalDistSq).reversed()
        )
    );
    for (CandidateSource candidate : found) {
      this.cachedSources.addLast(candidate.pos());
    }
  }

  private @Nullable BlockPos pollNextValidSource(
    ServerLevel level,
    Fluid targetFluid
  ) {
    while (!this.cachedSources.isEmpty()) {
      BlockPos pos = this.cachedSources.pollFirst();
      if (!level.isLoaded(pos) || !isWithinBox(level, pos)) {
        continue;
      }
      FluidState fs = level.getFluidState(pos);
      if (
        fs.isSource() && normalizeSourceFluid(fs.getType()).isSame(targetFluid)
      ) {
        return pos;
      }
    }
    return null;
  }

  private static boolean consumeFluidSource(ServerLevel level, BlockPos pos) {
    BlockState state = level.getBlockState(pos);
    if (state.getBlock() instanceof LiquidBlock || state.canBeReplaced()) {
      return level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
    }
    if (state.getBlock() instanceof BucketPickup pickup) {
      ItemStack picked = pickup.pickupBlock(null, level, pos, state);
      return !picked.isEmpty();
    }
    return false;
  }

  private void drainDischargeSlot() {
    ItemStack battery = this.inventory.getStackInSlot(SLOT_DISCHARGE);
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

  private void fillFluidOutputSlot() {
    ItemStack stack = this.inventory.getStackInSlot(SLOT_FLUID_OUTPUT);
    if (stack.isEmpty() || this.tank.isEmpty()) {
      return;
    }
    FluidActionResult result = FluidUtil.tryFillContainer(
      stack,
      this.tank,
      effectiveFluidTransfer(),
      null,
      true
    );
    if (result.isSuccess()) {
      this.inventory.setStackInSlot(SLOT_FLUID_OUTPUT, result.getResult());
    }
  }

  public int effectiveFluidPerTick() {
    int speedCount = this.upgrades.getCount(MachineUpgradeType.SPEED);
    double speedMult = MachineUpgradeTable.multiplier(
      MachineUpgradeType.SPEED,
      speedCount
    );
    return Math.max(
      BASE_FLUID_PER_TICK,
      (int) Math.round(BASE_FLUID_PER_TICK * speedMult)
    );
  }

  public long effectiveEnergyPerTick() {
    int speedCount = this.upgrades.getCount(MachineUpgradeType.SPEED);
    int consumptionCount = this.upgrades.getCount(
      MachineUpgradeType.ENERGY_CONSUMPTION
    );
    double speedMult = MachineUpgradeTable.multiplier(
      MachineUpgradeType.SPEED,
      speedCount
    );
    double consumptionMult = MachineUpgradeTable.multiplier(
      MachineUpgradeType.ENERGY_CONSUMPTION,
      consumptionCount
    );
    return Math.max(
      1L,
      Math.round(BASE_ENERGY_PER_TICK * speedMult * consumptionMult)
    );
  }

  public int effectiveFluidTransfer() {
    int speedCount = this.upgrades.getCount(MachineUpgradeType.SPEED);
    double mult = MachineUpgradeTable.multiplier(
      MachineUpgradeType.SPEED,
      speedCount
    );
    return Math.max(
      BASE_FLUID_TRANSFER,
      (int) Math.round(BASE_FLUID_TRANSFER * mult)
    );
  }

  // ---- 状态读取 ----

  public long getEnergyStoredLong() {
    return this.energyStorage.getEnergyStoredLong();
  }

  public long getEnergyCapacityLong() {
    return this.energyStorage.getCapacityLong();
  }

  public long getMaxEnergyInputLong() {
    return this.energyStorage.getMaxReceiveLong();
  }

  public void setEnergyStored(long amount) {
    this.energyStorage.setEnergyStored(amount);
  }

  public FluidStack getFluid() {
    return this.tank.getFluid();
  }

  public int getFluidAmount() {
    return this.tank.getFluidAmount();
  }

  public int getFluidCapacity() {
    return FLUID_CAPACITY;
  }

  public int getStatusCode() {
    return this.statusCode;
  }

  public boolean hasPreservedData() {
    return (
      this.energyStorage.getEnergyStoredLong() > 0L ||
      !this.tank.isEmpty() ||
      !this.pendingSourceFluid.isEmpty() ||
      !isEmpty() ||
      this.upgrades.hasNonDefaultState() ||
      hasNonDefaultFaceModes() ||
      getRelativeFluidFaceMode(EnergyRelativeFace.UP) != EnergyFaceMode.OUTPUT
    );
  }

  // ---- 能力视图 ----

  /**
   * 仅四侧水平面暴露能量输入能力，顶面与底面返回 {@code null} 以禁止线缆连接。
   */
  public @Nullable IEnergyStorage getEnergyStorageForSide(
    @Nullable Direction side
  ) {
    if (side == Direction.UP || side == Direction.DOWN) {
      return null;
    }
    return this.energyFaceModes.getStorageForSide(side);
  }

  /**
   * 仅顶面暴露流体输出能力，其余五面返回 {@code null} 以禁止流体管道连接。
   */
  public @Nullable IFluidHandler getFluidHandlerForSide(
    @Nullable Direction side
  ) {
    if (side != null && side != Direction.UP) {
      return null;
    }
    return this.fluidFaceModes.getHandlerForSide(side);
  }

  // ---- EnergyFaceConfigurable（四面能量输入，顶/底面锁定阻断） ----

  @Override
  public Direction getFacing() {
    BlockState state = getBlockState();
    return state.hasProperty(FluidExtractionPumpBlock.FACING)
      ? state.getValue(FluidExtractionPumpBlock.FACING)
      : Direction.NORTH;
  }

  public static boolean isEnergySideSupported(EnergyRelativeFace face) {
    return face != EnergyRelativeFace.UP && face != EnergyRelativeFace.DOWN;
  }

  public static boolean isFluidSideSupported(EnergyRelativeFace face) {
    return face == EnergyRelativeFace.UP;
  }

  @Override
  public EnergyFaceMode getRelativeFaceMode(EnergyRelativeFace face) {
    if (!isEnergySideSupported(face)) {
      return EnergyFaceMode.BLOCKED;
    }
    return this.energyFaceModes.get(face);
  }

  @Override
  public void setRelativeFaceMode(
    EnergyRelativeFace face,
    EnergyFaceMode mode
  ) {
    if (!isEnergySideSupported(face)) {
      return;
    }
    this.energyFaceModes.set(face, mode);
  }

  @Override
  public EnergyFaceMode getDefaultFaceMode() {
    return EnergyFaceMode.INPUT;
  }

  @Override
  public boolean allowsMode(EnergyFaceMode mode) {
    return mode == EnergyFaceMode.INPUT || mode == EnergyFaceMode.BLOCKED;
  }

  @Override
  public boolean allowsMode(EnergyRelativeFace face, EnergyFaceMode mode) {
    if (!isEnergySideSupported(face)) {
      return mode == EnergyFaceMode.BLOCKED;
    }
    return mode == EnergyFaceMode.INPUT || mode == EnergyFaceMode.BLOCKED;
  }

  @Override
  public boolean hasNonDefaultFaceModes() {
    for (EnergyRelativeFace face : EnergyRelativeFace.values()) {
      EnergyFaceMode expected = isEnergySideSupported(face)
        ? EnergyFaceMode.INPUT
        : EnergyFaceMode.BLOCKED;
      if (getRelativeFaceMode(face) != expected) {
        return true;
      }
    }
    return false;
  }

  // ---- FluidIOConfigurable（仅顶面流体输出，其余五面锁定阻断） ----

  @Override
  public EnergyFaceMode getRelativeFluidFaceMode(EnergyRelativeFace face) {
    if (!isFluidSideSupported(face)) {
      return EnergyFaceMode.BLOCKED;
    }
    return this.fluidFaceModes.get(face);
  }

  @Override
  public void setRelativeFluidFaceMode(
    EnergyRelativeFace face,
    EnergyFaceMode mode
  ) {
    if (!isFluidSideSupported(face)) {
      return;
    }
    this.fluidFaceModes.set(face, mode);
  }

  @Override
  public EnergyFaceMode getDefaultFluidFaceMode() {
    return EnergyFaceMode.BLOCKED;
  }

  @Override
  public boolean allowsFluidMode(EnergyFaceMode mode) {
    return mode == EnergyFaceMode.OUTPUT || mode == EnergyFaceMode.BLOCKED;
  }

  @Override
  public boolean allowsFluidMode(EnergyRelativeFace face, EnergyFaceMode mode) {
    if (!isFluidSideSupported(face)) {
      return mode == EnergyFaceMode.BLOCKED;
    }
    return mode == EnergyFaceMode.OUTPUT || mode == EnergyFaceMode.BLOCKED;
  }

  // ---- MachineUpgradeConfigurable ----

  @Override
  public MachineUpgradeHolder getUpgradeHolder() {
    return this.upgrades;
  }

  // ---- Container ----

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
    return slot >= 0 && slot < SLOT_COUNT
      ? this.inventory.getStackInSlot(slot)
      : ItemStack.EMPTY;
  }

  @Override
  public ItemStack removeItem(int slot, int amount) {
    if (slot < 0 || slot >= SLOT_COUNT || amount <= 0) {
      return ItemStack.EMPTY;
    }
    ItemStack stack = this.inventory.getStackInSlot(slot);
    if (stack.isEmpty()) {
      return ItemStack.EMPTY;
    }
    ItemStack split = stack.split(amount);
    this.inventory.setStackInSlot(slot, stack);
    return split;
  }

  @Override
  public ItemStack removeItemNoUpdate(int slot) {
    if (slot < 0 || slot >= SLOT_COUNT) {
      return ItemStack.EMPTY;
    }
    ItemStack stack = this.inventory.getStackInSlot(slot);
    this.inventory.setStackInSlot(slot, ItemStack.EMPTY);
    return stack;
  }

  @Override
  public void setItem(int slot, ItemStack stack) {
    if (slot < 0 || slot >= SLOT_COUNT) {
      return;
    }
    this.inventory.setStackInSlot(slot, stack);
  }

  @Override
  public boolean stillValid(Player player) {
    return Container.stillValidBlockEntity(this, player);
  }

  @Override
  public void clearContent() {
    for (int i = 0; i < SLOT_COUNT; i++) {
      this.inventory.setStackInSlot(i, ItemStack.EMPTY);
    }
  }

  // ---- MenuProvider ----

  @Override
  public Component getDisplayName() {
    return Component.translatable("block.coraconic.fluid_extraction_pump");
  }

  @Override
  public AbstractContainerMenu createMenu(
    int containerId,
    Inventory playerInventory,
    Player player
  ) {
    return new FluidExtractionPumpMenu(containerId, playerInventory, this);
  }

  // ---- NBT & Client Sync ----

  @Override
  protected void saveAdditional(
    CompoundTag tag,
    HolderLookup.Provider registries
  ) {
    super.saveAdditional(tag, registries);
    tag.putLong("energy", this.energyStorage.getEnergyStoredLong());
    tag.put("tank", this.tank.writeToNBT(registries, new CompoundTag()));
    if (!this.pendingSourceFluid.isEmpty()) {
      tag.put("pending_source", this.pendingSourceFluid.save(registries));
    }
    tag.put("inventory", this.inventory.serializeNBT(registries));
    tag.putInt("status", this.statusCode);
    this.energyFaceModes.save(tag);
    this.fluidFaceModes.save(tag);
    this.upgrades.save(tag, registries);
  }

  @Override
  protected void loadAdditional(
    CompoundTag tag,
    HolderLookup.Provider registries
  ) {
    super.loadAdditional(tag, registries);
    this.upgrades.load(tag, registries);
    syncEnergyUpgrades();
    if (tag.contains("energy")) {
      this.energyStorage.setEnergyStored(tag.getLong("energy"));
    }
    if (tag.contains("tank")) {
      this.tank.readFromNBT(registries, tag.getCompound("tank"));
    } else {
      this.tank.setFluid(FluidStack.EMPTY);
    }
    if (tag.contains("pending_source")) {
      this.pendingSourceFluid = FluidStack.parseOptional(
        registries,
        tag.getCompound("pending_source")
      );
    } else {
      this.pendingSourceFluid = FluidStack.EMPTY;
    }
    if (tag.contains("inventory")) {
      this.inventory.deserializeNBT(registries, tag.getCompound("inventory"));
    }
    this.statusCode = tag.getInt("status");
    this.energyFaceModes.load(tag);
    this.energyFaceModes.set(EnergyRelativeFace.UP, EnergyFaceMode.BLOCKED);
    this.energyFaceModes.set(EnergyRelativeFace.DOWN, EnergyFaceMode.BLOCKED);
    this.fluidFaceModes.load(tag);
    for (EnergyRelativeFace face : EnergyRelativeFace.values()) {
      if (!isFluidSideSupported(face)) {
        this.fluidFaceModes.set(face, EnergyFaceMode.BLOCKED);
      }
    }
    this.lastSyncedFluid = this.tank.getFluid().copy();
  }

  @Override
  public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
    CompoundTag tag = new CompoundTag();
    tag.put("tank", this.tank.writeToNBT(registries, new CompoundTag()));
    return tag;
  }

  @Override
  public void handleUpdateTag(
    CompoundTag tag,
    HolderLookup.Provider registries
  ) {
    if (tag.contains("tank")) {
      this.tank.readFromNBT(registries, tag.getCompound("tank"));
    } else {
      this.tank.setFluid(FluidStack.EMPTY);
    }
  }

  @Override
  public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
    return ClientboundBlockEntityDataPacket.create(this);
  }

  @Override
  public void onDataPacket(
    net.minecraft.network.Connection net,
    ClientboundBlockEntityDataPacket pkt,
    HolderLookup.Provider lookupProvider
  ) {
    CompoundTag tag = pkt.getTag();
    if (tag != null) {
      handleUpdateTag(tag, lookupProvider);
    }
  }
}
