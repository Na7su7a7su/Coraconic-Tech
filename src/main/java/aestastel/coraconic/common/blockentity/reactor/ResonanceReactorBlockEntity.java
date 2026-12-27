/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.blockentity.reactor;

import aestastel.coraconic.common.block.multiblock.MultiblockPortBlock;
import aestastel.coraconic.common.block.reactor.ReactorFuelRodBlock;
import aestastel.coraconic.common.block.reactor.ResonanceReactorControllerBlock;
import aestastel.coraconic.common.blockentity.ModBlockEntityType;
import aestastel.coraconic.common.blockentity.multiblock.MultiblockPortBlockEntity;
import aestastel.coraconic.common.compat.MekanismCompat;
import aestastel.coraconic.common.energy.ModEnergyStorage;
import aestastel.coraconic.common.fluid.ModFluids;
import aestastel.coraconic.common.item.ModItems;
import aestastel.coraconic.common.item.ReactorFuelRodItem;
import aestastel.coraconic.common.menu.ResonanceReactorMenu;
import aestastel.coraconic.common.mining.active.RedstoneControlMode;
import aestastel.coraconic.common.multiblock.MultiblockPortHost;
import aestastel.coraconic.common.network.S2CResonanceReactorSyncPayload;
import aestastel.coraconic.common.reactor.ResonanceReactorState;
import aestastel.coraconic.common.reactor.ResonanceReactorStructure;
import aestastel.coraconic.common.reactor.ResonanceReactorStructure.ReactorBounds;
import aestastel.coraconic.common.reactor.ResonanceReactorTier;
import aestastel.coraconic.common.reactor.ResonanceReactorValidator;
import aestastel.coraconic.common.reactor.ResonanceReactorValidator.ReactorSummary;
import aestastel.coraconic.common.reactor.ResonanceReactorValidator.ValidationResult;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.FluidActionResult;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

/**
 * 5×5×5 共振热核反应堆主控方块实体：
 * <ul>
 *   <li>事件驱动多方块结构校验与端口绑定（能量输出、物品输入/输出、流体冷却输入）</li>
 *   <li>最多 9 根燃料棒柱，支持四向邻接增益与内腔金属/流体慢化倍率</li>
 *   <li>600–1200 K 最佳热效率区间；1800 K 触发自动全插控制棒安全停机（SCRAM，冷却至 &lt;800 K 可重启）</li>
 *   <li>支持水、龙息流体与 Mekanism 重水（{@code +35%} 发电 / {@code +50%} 散热）主动冷却</li>
 * </ul>
 */
public class ResonanceReactorBlockEntity
  extends BlockEntity
  implements Container, MenuProvider, MultiblockPortHost
{

  public static final long ENERGY_CAPACITY = 64_000_000L;
  public static final long MAX_ENERGY_OUTPUT = 10_000_000L;
  public static final int FLUID_CAPACITY = 64_000;

  public static final int INPUT_SLOTS = 9;
  public static final int OUTPUT_SLOTS = 9;
  public static final int BUCKET_SLOT = 18;
  public static final int TOTAL_SLOTS = INPUT_SLOTS + OUTPUT_SLOTS + 1;

  public static final double AMBIENT_TEMP_K = 300.0D;
  public static final double OPTIMAL_MIN_K = 600.0D;
  public static final double OPTIMAL_MAX_K = 1200.0D;
  public static final double SCRAM_TEMP_K = 1800.0D;
  public static final double SCRAM_RESET_TEMP_K = 800.0D;
  private static final double THERMAL_CAPACITY = 45.0D;

  public static final int STRUCTURE_RECHECK_INTERVAL = 40;
  public static final int AUTO_EJECT_INTERVAL = 10;

  private static final Map<Level, Set<BlockPos>> ACTIVE_REACTORS =
    Collections.synchronizedMap(new WeakHashMap<>());

  private final ResonanceReactorTier tier;
  private final ModEnergyStorage energyStorage;
  private final FluidTank coolantTank;
  private final ItemStackHandler inventory;

  private final IEnergyStorage portEnergyOutput;
  private final IItemHandler portItemInput;
  private final IItemHandler portItemOutput;

  // 结构与绑定缓存
  private boolean structureDirty = true;
  private int recheckCooldown = 0;
  private int ejectCooldown = 0;
  private boolean structureFormed = false;
  private ReactorBounds discoveredBounds;
  private @Nullable BlockPos firstInvalidPos;
  private String failureReasonKey = "";
  private int invalidCount = 0;
  private ReactorSummary summary = ReactorSummary.EMPTY;
  private List<BlockPos> boundEnergyPorts = List.of();
  private List<BlockPos> boundAllPorts = List.of();

  // 运行与控制参数
  private ResonanceReactorState state = ResonanceReactorState.UNFORMED;
  private boolean running = false;
  private boolean scrammed = false;
  private boolean hologramEnabled = false;
  private RedstoneControlMode redstoneMode = RedstoneControlMode.IGNORE;
  private int controlRodInsertion = 0; // 0..100 %
  private double temperature = AMBIENT_TEMP_K;
  private long currentPowerPerTick = 0L;
  private int activeBurnColumns = 0;

  // 每根燃料柱（标准最多 9 根，高级最多 169 根）当前残留燃烧刻数、基准数值与对应乏燃料产物
  private final double[] columnRemainingTicks = new double[ResonanceReactorTier.MAX_ADVANCED_FUEL_COLUMNS];
  private final double[] columnMaxTicks = new double[ResonanceReactorTier.MAX_ADVANCED_FUEL_COLUMNS];
  private final long[] columnBasePower = new long[ResonanceReactorTier.MAX_ADVANCED_FUEL_COLUMNS];
  private final double[] columnBaseHeat = new double[ResonanceReactorTier.MAX_ADVANCED_FUEL_COLUMNS];
  private final @Nullable Item[] columnDepletedRod = new Item[ResonanceReactorTier.MAX_ADVANCED_FUEL_COLUMNS];
  private final List<Item> pendingDepletedQueue = new ArrayList<>();

  public ResonanceReactorBlockEntity(
    BlockEntityType<?> type,
    BlockPos pos,
    BlockState blockState
  ) {
    super(type, pos, blockState);
    this.tier =
      blockState.getBlock() instanceof ResonanceReactorControllerBlock ctrl
        ? ctrl.getTier()
        : ResonanceReactorTier.STANDARD;
    this.discoveredBounds = this.tier.isAdvanced()
      ? ResonanceReactorStructure.DEFAULT_ADVANCED_BOUNDS
      : ResonanceReactorStructure.STANDARD_BOUNDS;
    this.energyStorage = new ModEnergyStorage(
      this.tier.energyCapacity(),
      0L,
      this.tier.maxEnergyOutput(),
      this::setChanged
    );
    this.coolantTank = new FluidTank(
      this.tier.coolantCapacity(),
      this::isAcceptedCoolant
    ) {
      @Override
      protected void onContentsChanged() {
        ResonanceReactorBlockEntity.this.setChanged();
      }
    };
    this.inventory = new ItemStackHandler(TOTAL_SLOTS) {
      @Override
      protected void onContentsChanged(int slot) {
        ResonanceReactorBlockEntity.this.setChanged();
      }

      @Override
      public boolean isItemValid(int slot, ItemStack stack) {
        if (slot < INPUT_SLOTS) {
          return (
            stack.getItem() instanceof ReactorFuelRodItem rod &&
            !rod.isDepleted()
          );
        }
        if (slot == BUCKET_SLOT) {
          return FluidUtil.getFluidContained(stack)
            .map(ResonanceReactorBlockEntity.this::isAcceptedCoolant)
            .orElse(false);
        }
        return false;
      }
    };
    this.portEnergyOutput = new ExtractOnlyEnergyView(this.energyStorage);
    this.portItemInput = new FuelInputView(this.inventory);
    this.portItemOutput = new DepletedOutputView(this.inventory);
  }

  public boolean isAcceptedCoolant(FluidStack fluid) {
    if (fluid.isEmpty()) {
      return false;
    }
    Fluid type = fluid.getFluid();
    if (type == Fluids.WATER || type == ModFluids.DRAGON_BREATH.get()) {
      return true;
    }
    return MekanismCompat.isHeavyWaterId(BuiltInRegistries.FLUID.getKey(type));
  }

  @Override
  public boolean isStructureFormed() {
    return this.structureFormed;
  }

  @Override
  public void markStructureDirty() {
    this.structureDirty = true;
  }

  @Override
  public @Nullable IEnergyStorage getPortEnergyOutput() {
    return this.structureFormed ? this.portEnergyOutput : null;
  }

  @Override
  public @Nullable IItemHandler getPortItemInput() {
    return this.structureFormed ? this.portItemInput : null;
  }

  @Override
  public @Nullable IItemHandler getPortItemOutput() {
    return this.structureFormed ? this.portItemOutput : null;
  }

  @Override
  public @Nullable IFluidHandler getPortFluidInput() {
    return this.structureFormed ? this.coolantTank : null;
  }

  @Override
  public void onLoad() {
    super.onLoad();
    this.energyStorage.setCapacity(this.tier.energyCapacity());
    this.energyStorage.setMaxExtract(this.tier.maxEnergyOutput());
    this.coolantTank.setCapacity(this.tier.coolantCapacity());
    if (this.level != null && !this.level.isClientSide) {
      synchronized (ACTIVE_REACTORS) {
        ACTIVE_REACTORS.computeIfAbsent(this.level, l -> new HashSet<>())
          .add(this.worldPosition.immutable());
      }
    }
  }

  @Override
  public void setRemoved() {
    if (this.level != null && !this.level.isClientSide) {
      synchronized (ACTIVE_REACTORS) {
        Set<BlockPos> set = ACTIVE_REACTORS.get(this.level);
        if (set != null) {
          set.remove(this.worldPosition);
        }
      }
    }
    super.setRemoved();
  }

  /**
   * 通知附近所有标准/高级共振热核反应堆主核标记结构待重检（兼容 15×15×15 大型高级反应堆）。
   */
  public static void notifyNearbyReactors(Level level, BlockPos changedPos) {
    if (level.isClientSide) {
      return;
    }
    List<BlockPos> registered = List.of();
    synchronized (ACTIVE_REACTORS) {
      Set<BlockPos> set = ACTIVE_REACTORS.get(level);
      if (set != null && !set.isEmpty()) {
        registered = List.copyOf(set);
      }
    }
    for (BlockPos reactorPos : registered) {
      if (
        Math.abs(reactorPos.getX() - changedPos.getX()) <= 15 &&
        Math.abs(reactorPos.getY() - changedPos.getY()) <= 15 &&
        Math.abs(reactorPos.getZ() - changedPos.getZ()) <= 15 &&
        level.isLoaded(reactorPos) &&
        level.getBlockEntity(reactorPos)
          instanceof ResonanceReactorBlockEntity reactor
      ) {
        reactor.markStructureDirty();
      }
    }
  }

  public void revalidateStructure() {
    if (this.level == null || this.level.isClientSide) {
      return;
    }
    Direction facing = getControllerFacing();
    ValidationResult res = ResonanceReactorValidator.validate(
      this.level,
      this.worldPosition,
      facing,
      this.tier
    );
    boolean prevFormed = this.structureFormed;
    this.structureFormed = res.structureFormed();
    this.discoveredBounds = res.bounds();
    this.firstInvalidPos = res.firstInvalidPos();
    this.failureReasonKey = res.failureReasonKey();
    this.invalidCount = res.invalidCount();
    this.summary = res.summary();
    this.structureDirty = false;
    this.recheckCooldown = STRUCTURE_RECHECK_INTERVAL;

    if (!this.structureFormed) {
      unbindAllPorts();
      this.boundEnergyPorts = List.of();
      this.boundAllPorts = List.of();
      this.state = ResonanceReactorState.UNFORMED;
      this.currentPowerPerTick = 0L;
      this.activeBurnColumns = 0;
    } else {
      bindPorts(res.energyOutputPorts(), res.allPortPositions());
    }

    if (prevFormed != this.structureFormed) {
      syncControllerAndRods(false);
    }
    setChanged();
    syncClientBlockEntity();
  }

  private Direction getControllerFacing() {
    BlockState state = getBlockState();
    return state.hasProperty(ResonanceReactorControllerBlock.FACING)
      ? state.getValue(ResonanceReactorControllerBlock.FACING)
      : Direction.NORTH;
  }

  private void bindPorts(List<BlockPos> energyPorts, List<BlockPos> allPorts) {
    if (this.level == null) {
      return;
    }
    for (BlockPos oldPos : this.boundAllPorts) {
      if (
        !allPorts.contains(oldPos) &&
        this.level.isLoaded(oldPos) &&
        this.level.getBlockEntity(oldPos)
          instanceof MultiblockPortBlockEntity port
      ) {
        if (this.worldPosition.equals(port.getMasterPos())) {
          port.setMasterPos(null);
        }
      }
    }
    for (BlockPos pos : allPorts) {
      if (
        this.level.isLoaded(pos) &&
        this.level.getBlockEntity(pos)
          instanceof MultiblockPortBlockEntity port
      ) {
        port.setMasterPos(this.worldPosition);
      }
    }
    this.boundEnergyPorts = energyPorts;
    this.boundAllPorts = allPorts;
  }

  public void unbindAllPorts() {
    if (this.level == null || this.boundAllPorts.isEmpty()) {
      return;
    }
    for (BlockPos pos : this.boundAllPorts) {
      if (
        this.level.isLoaded(pos) &&
        this.level.getBlockEntity(pos)
          instanceof MultiblockPortBlockEntity port
      ) {
        if (this.worldPosition.equals(port.getMasterPos())) {
          port.setMasterPos(null);
        }
      }
    }
    this.boundEnergyPorts = List.of();
    this.boundAllPorts = List.of();
  }

  public void dropInventoryContents() {
    if (this.level == null || this.level.isClientSide) {
      return;
    }
    for (int i = 0; i < TOTAL_SLOTS; i++) {
      ItemStack stack = this.inventory.getStackInSlot(i);
      if (!stack.isEmpty()) {
        Containers.dropItemStack(
          this.level,
          this.worldPosition.getX() + 0.5D,
          this.worldPosition.getY() + 0.5D,
          this.worldPosition.getZ() + 0.5D,
          stack
        );
        this.inventory.setStackInSlot(i, ItemStack.EMPTY);
      }
    }
  }

  public void tick() {
    if (this.level == null || this.level.isClientSide) {
      return;
    }

    if (this.structureDirty || --this.recheckCooldown <= 0) {
      revalidateStructure();
    }

    drainBucketSlot();
    flushPendingDepleted();

    if (!this.structureFormed) {
      coolDownPassively();
      this.currentPowerPerTick = 0L;
      this.activeBurnColumns = 0;
      this.state = ResonanceReactorState.UNFORMED;
      syncControllerAndRods(false);
      return;
    }

    // 超温自动停机解除检查（冷却至 < 800 K）
    if (this.scrammed && this.temperature < SCRAM_RESET_TEMP_K) {
      this.scrammed = false;
      setChanged();
    }

    boolean redstoneOk = isRedstoneActive();
    double rateMultiplier = (100 - this.controlRodInsertion) / 100.0D;

    if (this.scrammed) {
      this.running = false;
      this.currentPowerPerTick = 0L;
      this.activeBurnColumns = countFueledColumns();
      this.state = ResonanceReactorState.SCRAMMED;
      coolDownPassively();
      pushOutputs();
      syncControllerAndRods(false);
      return;
    }

    if (!this.running || !redstoneOk || rateMultiplier <= 0.0D) {
      this.currentPowerPerTick = 0L;
      this.activeBurnColumns = countFueledColumns();
      this.state = ResonanceReactorState.STANDBY;
      coolDownPassively();
      pushOutputs();
      syncControllerAndRods(false);
      return;
    }

    long energyCap = this.tier.energyCapacity();
    if (this.energyStorage.getEnergyStoredLong() >= energyCap) {
      this.currentPowerPerTick = 0L;
      this.activeBurnColumns = countFueledColumns();
      this.state = ResonanceReactorState.ENERGY_FULL;
      coolDownPassively();
      pushOutputs();
      syncControllerAndRods(false);
      return;
    }

    // 尝试为所有空余燃料柱补充燃料棒（标准上限 9，高级最高 169）
    int cols = Math.min(
      ResonanceReactorTier.MAX_ADVANCED_FUEL_COLUMNS,
      Math.max(1, this.summary.fuelColumns())
    );
    refillFuelColumns(cols);

    int fueledCount = 0;
    double sumBasePower = 0.0D;
    double sumBaseHeat = 0.0D;
    for (int i = 0; i < cols; i++) {
      if (this.columnRemainingTicks[i] > 0.0D) {
        fueledCount++;
        sumBasePower += this.columnBasePower[i];
        sumBaseHeat += this.columnBaseHeat[i];
      }
    }
    this.activeBurnColumns = fueledCount;

    if (fueledCount == 0) {
      this.currentPowerPerTick = 0L;
      this.state = ResonanceReactorState.NO_FUEL;
      coolDownPassively();
      pushOutputs();
      syncControllerAndRods(false);
      return;
    }

    // 计算邻接、高度缩放、内腔容积共振倍率、慢化、温度效率与冷却流体增效
    double avgAdjPower = this.summary.totalPowerAdjacency() / cols;
    double avgAdjHeat = this.summary.totalHeatAdjacency() / cols;
    double heightPowerScale = this.tier.heightPowerScale(this.summary.innerH());
    double heightHeatScale = this.tier.heightHeatScale(this.summary.innerH());
    double volumeMultiplier = this.tier.volumePowerMultiplier(
      this.summary.interiorVolume()
    );
    double thermalEfficiency = computeThermalEfficiency(this.temperature);
    CoolantStats coolantStats = inspectActiveCoolant();

    double powerPerTickDouble =
      sumBasePower *
      heightPowerScale *
      volumeMultiplier *
      avgAdjPower *
      this.summary.moderatorPowerMultiplier() *
      coolantStats.powerMultiplier() *
      rateMultiplier *
      thermalEfficiency;
    long generated = Math.max(1L, Math.round(powerPerTickDouble));

    long space = energyCap - this.energyStorage.getEnergyStoredLong();
    long actualAdded = Math.min(generated, space);
    if (actualAdded > 0L) {
      this.energyStorage.setEnergyStored(
        this.energyStorage.getEnergyStoredLong() + actualAdded
      );
    }
    this.currentPowerPerTick = generated;
    this.state = ResonanceReactorState.RUNNING;

    // 消耗燃料刻数并产出对应等级乏燃料棒
    for (int i = 0; i < cols; i++) {
      if (this.columnRemainingTicks[i] > 0.0D) {
        this.columnRemainingTicks[i] -= rateMultiplier;
        if (this.columnRemainingTicks[i] <= 0.0D) {
          this.columnRemainingTicks[i] = 0.0D;
          this.columnMaxTicks[i] = 0.0D;
          this.columnBasePower[i] = 0L;
          this.columnBaseHeat[i] = 0.0D;
          Item depletedItem = this.columnDepletedRod[i] != null
            ? this.columnDepletedRod[i]
            : ModItems.DEPLETED_CORACONIC_FUEL_ROD.get();
          this.columnDepletedRod[i] = null;
          this.pendingDepletedQueue.add(depletedItem);
        }
      }
    }
    flushPendingDepleted();

    // 热力学更新（高级大图体反应堆热容按内腔体积比例缩放）
    double thermalCap =
      THERMAL_CAPACITY *
      Math.max(1.0D, this.summary.interiorVolume() / 27.0D);
    double heatAdded = sumBaseHeat * heightHeatScale * avgAdjHeat * rateMultiplier;
    double heatRemoved = computeCooling(coolantStats, Math.max(1, fueledCount));
    this.temperature = Mth.clamp(
      this.temperature + (heatAdded - heatRemoved) / thermalCap,
      AMBIENT_TEMP_K,
      2000.0D
    );

    if (this.temperature >= SCRAM_TEMP_K) {
      this.scrammed = true;
      this.running = false;
      this.currentPowerPerTick = 0L;
      this.state = ResonanceReactorState.SCRAMMED;
      syncControllerAndRods(false);
    } else {
      syncControllerAndRods(true);
    }

    pushOutputs();
    setChanged();
  }

  private void coolDownPassively() {
    if (this.temperature <= AMBIENT_TEMP_K) {
      this.temperature = AMBIENT_TEMP_K;
      return;
    }
    CoolantStats coolantStats = inspectActiveCoolant();
    double cooled = computeCooling(
      coolantStats,
      Math.max(1, this.summary.fuelColumns())
    );
    double thermalCap =
      THERMAL_CAPACITY *
      Math.max(1.0D, this.summary.interiorVolume() / 27.0D);
    this.temperature = Math.max(
      AMBIENT_TEMP_K,
      this.temperature - cooled / thermalCap
    );
    setChanged();
  }

  private double computeCooling(CoolantStats coolantStats, int activeCols) {
    double excess = Math.max(0.0D, this.temperature - AMBIENT_TEMP_K);
    double naturalAndPassive =
      excess * 0.0022D * (5.0D + this.summary.passiveCoolingPerTick());
    double activeCool = 0.0D;
    if (excess > 20.0D && coolantStats.coolingPerMb() > 0.0D) {
      double scale = Math.max(1.0D, activeCols / 9.0D);
      int maxDraw = (int) Math.max(120L, Math.round(120.0D * scale));
      int desiredMb = Mth.clamp(
        (int) Math.ceil(excess * 0.12D * scale),
        1,
        maxDraw
      );
      int available = this.coolantTank.getFluidAmount();
      int consumed = Math.min(desiredMb, available);
      if (consumed > 0) {
        this.coolantTank.drain(consumed, IFluidHandler.FluidAction.EXECUTE);
        activeCool = consumed * coolantStats.coolingPerMb();
      }
    }
    return naturalAndPassive + activeCool;
  }

  public static double computeThermalEfficiency(double tempK) {
    if (tempK < OPTIMAL_MIN_K) {
      double t = Mth.clamp(
        (tempK - AMBIENT_TEMP_K) / (OPTIMAL_MIN_K - AMBIENT_TEMP_K),
        0.0D,
        1.0D
      );
      return 0.65D + 0.35D * t;
    }
    if (tempK <= OPTIMAL_MAX_K) {
      return 1.0D;
    }
    if (tempK <= 1500.0D) {
      double t = (tempK - OPTIMAL_MAX_K) / (1500.0D - OPTIMAL_MAX_K);
      return 1.0D - 0.15D * t;
    }
    double t = Mth.clamp((tempK - 1500.0D) / (SCRAM_TEMP_K - 1500.0D), 0.0D, 1.0D);
    return 0.85D - 0.25D * t;
  }

  private record CoolantStats(double powerMultiplier, double coolingPerMb) {}

  private CoolantStats inspectActiveCoolant() {
    FluidStack fluid = this.coolantTank.getFluid();
    if (fluid.isEmpty()) {
      return new CoolantStats(1.0D, 0.0D);
    }
    Fluid type = fluid.getFluid();
    if (MekanismCompat.isHeavyWaterId(BuiltInRegistries.FLUID.getKey(type))) {
      return new CoolantStats(1.35D, 2.7D);
    }
    if (type == ModFluids.DRAGON_BREATH.get()) {
      return new CoolantStats(1.15D, 2.4D);
    }
    if (type == Fluids.WATER) {
      return new CoolantStats(1.0D, 1.8D);
    }
    return new CoolantStats(1.0D, 0.0D);
  }

  private void refillFuelColumns(int cols) {
    double burnMult = this.tier.burnDurationMultiplier(this.summary.innerH());
    for (int col = 0; col < cols; col++) {
      if (this.columnRemainingTicks[col] > 0.0D) {
        continue;
      }
      for (int slot = 0; slot < INPUT_SLOTS; slot++) {
        ItemStack stack = this.inventory.getStackInSlot(slot);
        if (
          !stack.isEmpty() &&
          stack.getItem() instanceof ReactorFuelRodItem rod &&
          !rod.isDepleted()
        ) {
          double burnTicks = rod.getBurnTicks() * burnMult;
          this.columnRemainingTicks[col] = burnTicks;
          this.columnMaxTicks[col] = burnTicks;
          this.columnBasePower[col] = rod.getBasePowerPerTick();
          this.columnBaseHeat[col] = rod.getHeatPerTick();
          Item depleted = rod.getDepletedRodItem();
          this.columnDepletedRod[col] = depleted != null
            ? depleted
            : ModItems.DEPLETED_CORACONIC_FUEL_ROD.get();
          stack.shrink(1);
          this.inventory.setStackInSlot(slot, stack);
          break;
        }
      }
    }
  }

  private void flushPendingDepleted() {
    while (!this.pendingDepletedQueue.isEmpty()) {
      Item nextDepleted = this.pendingDepletedQueue.get(0);
      ItemStack depleted = new ItemStack(nextDepleted, 1);
      ItemStack rem = insertIntoOutputBuffer(depleted);
      if (!rem.isEmpty()) {
        break;
      }
      this.pendingDepletedQueue.remove(0);
    }
  }

  private ItemStack insertIntoOutputBuffer(ItemStack stack) {
    ItemStack remaining = stack.copy();
    for (int slot = INPUT_SLOTS; slot < INPUT_SLOTS + OUTPUT_SLOTS; slot++) {
      ItemStack existing = this.inventory.getStackInSlot(slot);
      if (existing.isEmpty()) {
        this.inventory.setStackInSlot(slot, remaining);
        return ItemStack.EMPTY;
      }
      if (
        ItemStack.isSameItemSameComponents(existing, remaining) &&
        existing.getCount() < existing.getMaxStackSize()
      ) {
        int move = Math.min(
          remaining.getCount(),
          existing.getMaxStackSize() - existing.getCount()
        );
        existing.grow(move);
        this.inventory.setStackInSlot(slot, existing);
        remaining.shrink(move);
        if (remaining.isEmpty()) {
          return ItemStack.EMPTY;
        }
      }
    }
    return remaining;
  }

  private void drainBucketSlot() {
    ItemStack container = this.inventory.getStackInSlot(BUCKET_SLOT);
    if (container.isEmpty()) {
      return;
    }
    FluidActionResult res = FluidUtil.tryEmptyContainer(
      container,
      this.coolantTank,
      this.coolantTank.getCapacity() - this.coolantTank.getFluidAmount(),
      null,
      true
    );
    if (res.isSuccess()) {
      this.inventory.setStackInSlot(BUCKET_SLOT, res.getResult());
    }
  }

  private void pushOutputs() {
    pushEnergyToNeighbors();
    if (--this.ejectCooldown <= 0) {
      this.ejectCooldown = AUTO_EJECT_INTERVAL;
      ejectDepletedToNeighbors();
    }
  }

  private void pushEnergyToNeighbors() {
    if (
      this.level == null ||
      this.energyStorage.getEnergyStoredLong() <= 0L ||
      this.boundEnergyPorts.isEmpty()
    ) {
      return;
    }
    long budget = Math.min(
      this.tier.maxEnergyOutput(),
      this.energyStorage.getEnergyStoredLong()
    );
    for (BlockPos portPos : this.boundEnergyPorts) {
      if (budget <= 0L) {
        break;
      }
      if (!this.level.isLoaded(portPos)) {
        continue;
      }
      for (Direction dir : Direction.values()) {
        if (budget <= 0L) {
          break;
        }
        BlockPos neighborPos = portPos.relative(dir);
        if (!this.level.isLoaded(neighborPos)) {
          continue;
        }
        BlockEntity neighborBe = this.level.getBlockEntity(neighborPos);
        if (
          neighborBe instanceof MultiblockPortBlockEntity ||
          neighborBe instanceof ResonanceReactorBlockEntity
        ) {
          continue;
        }
        IEnergyStorage sink = this.level.getCapability(
          Capabilities.EnergyStorage.BLOCK,
          neighborPos,
          dir.getOpposite()
        );
        if (sink == null || !sink.canReceive()) {
          continue;
        }
        int offer = (int) Math.min(Integer.MAX_VALUE, budget);
        int accepted = sink.receiveEnergy(offer, false);
        if (accepted > 0) {
          this.energyStorage.setEnergyStored(
            this.energyStorage.getEnergyStoredLong() - accepted
          );
          budget -= accepted;
        }
      }
    }
  }

  private void ejectDepletedToNeighbors() {
    if (this.level == null || this.boundAllPorts.isEmpty()) {
      return;
    }
    for (BlockPos portPos : this.boundAllPorts) {
      if (!this.level.isLoaded(portPos)) {
        continue;
      }
      BlockState portState = this.level.getBlockState(portPos);
      if (
        !(portState.getBlock() instanceof MultiblockPortBlock portBlock) ||
        !portBlock.getPortType().isItem() ||
        !portBlock.getPortType().isOutput()
      ) {
        continue;
      }
      for (Direction dir : Direction.values()) {
        BlockPos neighborPos = portPos.relative(dir);
        if (!this.level.isLoaded(neighborPos)) {
          continue;
        }
        IItemHandler target = this.level.getCapability(
          Capabilities.ItemHandler.BLOCK,
          neighborPos,
          dir.getOpposite()
        );
        if (target == null) {
          continue;
        }
        for (int s = INPUT_SLOTS; s < INPUT_SLOTS + OUTPUT_SLOTS; s++) {
          ItemStack stack = this.inventory.getStackInSlot(s);
          if (stack.isEmpty()) {
            continue;
          }
          ItemStack rem = ItemHandlerHelper.insertItemStacked(
            target,
            stack.copy(),
            false
          );
          if (rem.getCount() != stack.getCount()) {
            this.inventory.setStackInSlot(s, rem);
          }
        }
      }
    }
  }

  private void syncControllerAndRods(boolean active) {
    if (this.level == null || this.level.isClientSide) {
      return;
    }
    BlockState ctrlState = getBlockState();
    if (
      ctrlState.hasProperty(ResonanceReactorControllerBlock.ACTIVE) &&
      ctrlState.getValue(ResonanceReactorControllerBlock.ACTIVE) != active
    ) {
      this.level.setBlock(
        this.worldPosition,
        ctrlState.setValue(ResonanceReactorControllerBlock.ACTIVE, active),
        Block.UPDATE_CLIENTS
      );
    }

    Direction facing = getControllerFacing();
    ReactorBounds bounds = this.discoveredBounds != null
      ? this.discoveredBounds
      : ResonanceReactorStructure.STANDARD_BOUNDS;
    for (int dx = bounds.minDx() + 1; dx <= bounds.maxDx() - 1; dx++) {
      for (int dz = bounds.minDz() + 1; dz <= bounds.maxDz() - 1; dz++) {
        for (int dy = bounds.minDy() + 1; dy <= bounds.maxDy() - 1; dy++) {
          BlockPos cellPos = ResonanceReactorStructure.worldPos(
            this.worldPosition,
            facing,
            dx,
            dy,
            dz
          );
          if (!this.level.isLoaded(cellPos)) {
            continue;
          }
          BlockState cellState = this.level.getBlockState(cellPos);
          if (
            cellState.getBlock() instanceof ReactorFuelRodBlock &&
            cellState.getValue(ReactorFuelRodBlock.LIT) != active
          ) {
            this.level.setBlock(
              cellPos,
              cellState.setValue(ReactorFuelRodBlock.LIT, active),
              Block.UPDATE_CLIENTS
            );
          }
        }
      }
    }
  }

  private boolean isRedstoneActive() {
    if (this.level == null) {
      return false;
    }
    boolean powered = this.level.hasNeighborSignal(this.worldPosition);
    return switch (this.redstoneMode) {
      case IGNORE -> true;
      case HIGH -> powered;
      case LOW -> !powered;
    };
  }

  private int countFueledColumns() {
    int count = 0;
    for (double rem : this.columnRemainingTicks) {
      if (rem > 0.0D) {
        count++;
      }
    }
    return count;
  }

  private void syncClientBlockEntity() {
    if (this.level instanceof ServerLevel serverLevel) {
      serverLevel
        .getChunkSource()
        .blockChanged(this.worldPosition);
    }
  }

  // ==================== Getters / Setters ====================

  public ModEnergyStorage getEnergyStorage() {
    return this.energyStorage;
  }

  public FluidTank getCoolantTank() {
    return this.coolantTank;
  }

  public ItemStackHandler getInventory() {
    return this.inventory;
  }

  public ResonanceReactorState getState() {
    return this.state;
  }

  public boolean isRunning() {
    return this.running;
  }

  public void setRunning(boolean running) {
    if (running && this.scrammed) {
      return;
    }
    this.running = running;
    setChanged();
  }

  public boolean isScrammed() {
    return this.scrammed;
  }

  public boolean isHologramEnabled() {
    return this.hologramEnabled;
  }

  public void setHologramEnabled(boolean enabled) {
    this.hologramEnabled = enabled;
    setChanged();
  }

  public RedstoneControlMode getRedstoneMode() {
    return this.redstoneMode;
  }

  public void setRedstoneMode(RedstoneControlMode mode) {
    this.redstoneMode = mode;
    setChanged();
  }

  public int getControlRodInsertion() {
    return this.controlRodInsertion;
  }

  public void setControlRodInsertion(int insertion) {
    this.controlRodInsertion = Mth.clamp(insertion, 0, 100);
    setChanged();
  }

  public double getTemperature() {
    return this.temperature;
  }

  public long getCurrentPowerPerTick() {
    return this.currentPowerPerTick;
  }

  public int getActiveBurnColumns() {
    return this.activeBurnColumns;
  }

  public ReactorSummary getSummary() {
    return this.summary;
  }

  public @Nullable BlockPos getFirstInvalidPos() {
    return this.firstInvalidPos;
  }

  public String getFailureReasonKey() {
    return this.failureReasonKey;
  }

  public ResonanceReactorTier getTier() {
    return this.tier;
  }

  public ReactorBounds getDiscoveredBounds() {
    return this.discoveredBounds;
  }

  public int getInvalidCount() {
    return this.invalidCount;
  }

  // ==================== Container / MenuProvider ====================

  @Override
  public Component getDisplayName() {
    return Component.translatable(
      this.tier.isAdvanced()
        ? "block.coraconic.advanced_resonance_reactor_controller"
        : "block.coraconic.resonance_reactor_controller"
    );
  }

  @Override
  public AbstractContainerMenu createMenu(
    int containerId,
    Inventory playerInventory,
    Player player
  ) {
    return new ResonanceReactorMenu(
      containerId,
      playerInventory,
      this,
      this,
      S2CResonanceReactorSyncPayload.fromServer(containerId, this)
    );
  }

  @Override
  public int getContainerSize() {
    return TOTAL_SLOTS;
  }

  @Override
  public boolean isEmpty() {
    for (int i = 0; i < TOTAL_SLOTS; i++) {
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
    ItemStack stack = this.inventory.getStackInSlot(slot);
    if (stack.isEmpty() || amount <= 0) {
      return ItemStack.EMPTY;
    }
    ItemStack split = stack.split(amount);
    this.inventory.setStackInSlot(slot, stack);
    return split;
  }

  @Override
  public ItemStack removeItemNoUpdate(int slot) {
    ItemStack stack = this.inventory.getStackInSlot(slot);
    this.inventory.setStackInSlot(slot, ItemStack.EMPTY);
    return stack;
  }

  @Override
  public void setItem(int slot, ItemStack stack) {
    this.inventory.setStackInSlot(slot, stack);
  }

  @Override
  public boolean stillValid(Player player) {
    return Container.stillValidBlockEntity(this, player);
  }

  @Override
  public void clearContent() {
    for (int i = 0; i < TOTAL_SLOTS; i++) {
      this.inventory.setStackInSlot(i, ItemStack.EMPTY);
    }
  }

  // ==================== NBT Persistence & Client Sync ====================

  @Override
  protected void saveAdditional(
    CompoundTag tag,
    HolderLookup.Provider registries
  ) {
    super.saveAdditional(tag, registries);
    tag.putLong("Energy", this.energyStorage.getEnergyStoredLong());
    tag.put("Coolant", this.coolantTank.writeToNBT(registries, new CompoundTag()));
    tag.put("Inventory", this.inventory.serializeNBT(registries));
    tag.putBoolean("Running", this.running);
    tag.putBoolean("Scrammed", this.scrammed);
    tag.putBoolean("Hologram", this.hologramEnabled);
    tag.putInt("RedstoneMode", this.redstoneMode.ordinal());
    tag.putInt("ControlRod", this.controlRodInsertion);
    tag.putDouble("Temperature", this.temperature);
    ListTag pendingList = new ListTag();
    for (Item pendingItem : this.pendingDepletedQueue) {
      ResourceLocation key = BuiltInRegistries.ITEM.getKey(pendingItem);
      if (key != null) {
        pendingList.add(StringTag.valueOf(key.toString()));
      }
    }
    tag.put("PendingDepletedItems", pendingList);

    CompoundTag colsTag = new CompoundTag();
    for (int i = 0; i < ResonanceReactorTier.MAX_ADVANCED_FUEL_COLUMNS; i++) {
      if (this.columnRemainingTicks[i] > 0.0D) {
        CompoundTag col = new CompoundTag();
        col.putDouble("Rem", this.columnRemainingTicks[i]);
        col.putDouble("Max", this.columnMaxTicks[i]);
        col.putLong("Pwr", this.columnBasePower[i]);
        col.putDouble("Heat", this.columnBaseHeat[i]);
        if (this.columnDepletedRod[i] != null) {
          ResourceLocation depKey = BuiltInRegistries.ITEM.getKey(
            this.columnDepletedRod[i]
          );
          if (depKey != null) {
            col.putString("Depleted", depKey.toString());
          }
        }
        colsTag.put("C" + i, col);
      }
    }
    tag.put("FuelCols", colsTag);
  }

  @Override
  protected void loadAdditional(
    CompoundTag tag,
    HolderLookup.Provider registries
  ) {
    super.loadAdditional(tag, registries);
    this.energyStorage.setEnergyStored(tag.getLong("Energy"));
    if (tag.contains("Coolant")) {
      this.coolantTank.readFromNBT(registries, tag.getCompound("Coolant"));
    }
    if (tag.contains("Inventory")) {
      this.inventory.deserializeNBT(registries, tag.getCompound("Inventory"));
    }
    this.running = tag.getBoolean("Running");
    this.scrammed = tag.getBoolean("Scrammed");
    this.hologramEnabled = tag.getBoolean("Hologram");
    RedstoneControlMode[] modes = RedstoneControlMode.values();
    int rsOrd = tag.getInt("RedstoneMode");
    this.redstoneMode = rsOrd >= 0 && rsOrd < modes.length
      ? modes[rsOrd]
      : RedstoneControlMode.IGNORE;
    this.controlRodInsertion = Mth.clamp(tag.getInt("ControlRod"), 0, 100);
    this.temperature = tag.contains("Temperature")
      ? Mth.clamp(tag.getDouble("Temperature"), AMBIENT_TEMP_K, 2000.0D)
      : AMBIENT_TEMP_K;
    this.pendingDepletedQueue.clear();
    if (tag.contains("PendingDepletedItems", Tag.TAG_LIST)) {
      ListTag pendingList = tag.getList("PendingDepletedItems", Tag.TAG_STRING);
      for (int i = 0; i < pendingList.size(); i++) {
        ResourceLocation id = ResourceLocation.tryParse(pendingList.getString(i));
        Item item = id != null ? BuiltInRegistries.ITEM.get(id) : null;
        if (item != null && item != net.minecraft.world.item.Items.AIR) {
          this.pendingDepletedQueue.add(item);
        }
      }
    } else {
      int legacyPending = Math.max(0, tag.getInt("PendingDepleted"));
      for (int i = 0; i < legacyPending; i++) {
        this.pendingDepletedQueue.add(ModItems.DEPLETED_CORACONIC_FUEL_ROD.get());
      }
    }

    CompoundTag colsTag = tag.getCompound("FuelCols");
    for (int i = 0; i < ResonanceReactorTier.MAX_ADVANCED_FUEL_COLUMNS; i++) {
      if (colsTag.contains("C" + i)) {
        CompoundTag col = colsTag.getCompound("C" + i);
        this.columnRemainingTicks[i] = col.getDouble("Rem");
        this.columnMaxTicks[i] = col.getDouble("Max");
        this.columnBasePower[i] = col.getLong("Pwr");
        this.columnBaseHeat[i] = col.getDouble("Heat");
        ResourceLocation depId = col.contains("Depleted", Tag.TAG_STRING)
          ? ResourceLocation.tryParse(col.getString("Depleted"))
          : null;
        Item depItem = depId != null ? BuiltInRegistries.ITEM.get(depId) : null;
        this.columnDepletedRod[i] =
          depItem != null && depItem != net.minecraft.world.item.Items.AIR
            ? depItem
            : ModItems.DEPLETED_CORACONIC_FUEL_ROD.get();
      } else {
        this.columnRemainingTicks[i] = 0.0D;
        this.columnMaxTicks[i] = 0.0D;
        this.columnBasePower[i] = 0L;
        this.columnBaseHeat[i] = 0.0D;
        this.columnDepletedRod[i] = null;
      }
    }
    this.structureDirty = true;
  }

  @Override
  public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
    CompoundTag tag = super.getUpdateTag(registries);
    tag.putBoolean("Formed", this.structureFormed);
    tag.putBoolean("Hologram", this.hologramEnabled);
    return tag;
  }

  @Override
  public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
    return ClientboundBlockEntityDataPacket.create(this);
  }

  // ==================== Port Capability Views ====================

  private record ExtractOnlyEnergyView(ModEnergyStorage delegate)
    implements IEnergyStorage
  {
    @Override
    public int receiveEnergy(int maxReceive, boolean simulate) {
      return 0;
    }

    @Override
    public int extractEnergy(int maxExtract, boolean simulate) {
      return this.delegate.extractEnergy(maxExtract, simulate);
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
      return true;
    }

    @Override
    public boolean canReceive() {
      return false;
    }
  }

  private record FuelInputView(ItemStackHandler inv) implements IItemHandler {
    @Override
    public int getSlots() {
      return INPUT_SLOTS;
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
      return this.inv.getStackInSlot(slot);
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
      if (slot < 0 || slot >= INPUT_SLOTS || !isItemValid(slot, stack)) {
        return stack;
      }
      return this.inv.insertItem(slot, stack, simulate);
    }

    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
      return ItemStack.EMPTY;
    }

    @Override
    public int getSlotLimit(int slot) {
      return this.inv.getSlotLimit(slot);
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
      return (
        stack.getItem() instanceof ReactorFuelRodItem rod && !rod.isDepleted()
      );
    }
  }

  private record DepletedOutputView(ItemStackHandler inv)
    implements IItemHandler
  {
    @Override
    public int getSlots() {
      return OUTPUT_SLOTS;
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
      return this.inv.getStackInSlot(INPUT_SLOTS + slot);
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
      return stack;
    }

    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
      if (slot < 0 || slot >= OUTPUT_SLOTS) {
        return ItemStack.EMPTY;
      }
      return this.inv.extractItem(INPUT_SLOTS + slot, amount, simulate);
    }

    @Override
    public int getSlotLimit(int slot) {
      return this.inv.getSlotLimit(INPUT_SLOTS + slot);
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
      return false;
    }
  }
}
