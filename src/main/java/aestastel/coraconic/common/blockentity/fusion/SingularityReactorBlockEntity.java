/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.blockentity.fusion;

import aestastel.coraconic.common.block.ModBlocks;
import aestastel.coraconic.common.block.fusion.SingularityReactorControllerBlock;
import aestastel.coraconic.common.block.multiblock.MultiblockPortBlock;
import aestastel.coraconic.common.blockentity.multiblock.MultiblockPortBlockEntity;
import aestastel.coraconic.common.config.CoraconicServerConfig;
import aestastel.coraconic.common.energy.ILongEnergyStorage;
import aestastel.coraconic.common.fusion.SingularityReactorState;
import aestastel.coraconic.common.fusion.SingularityReactorStructure;
import aestastel.coraconic.common.fusion.SingularityReactorStructure.ValidationResult;
import aestastel.coraconic.common.item.ModItems;
import aestastel.coraconic.common.menu.SingularityReactorMenu;
import aestastel.coraconic.common.multiblock.MultiblockPortHost;
import aestastel.coraconic.common.multiblock.MultiblockPortType;
import aestastel.coraconic.common.network.S2CSingularityReactorSyncPayload;
import aestastel.coraconic.common.tag.ModFluidTags;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * 11×11×11 高能中微子奇点聚变堆主控方块实体。
 */
public class SingularityReactorBlockEntity
  extends BlockEntity
  implements Container, MenuProvider, MultiblockPortHost
{

  public static final int SLOT_CATALYST = 0;
  public static final int SLOT_COUNT = 1;

  public static final long ENERGY_CAPACITY = 100_000_000_000L; // 100 GFE
  public static final long IGNITION_ENERGY_REQUIRED = 10_000_000_000L; // 10 GFE

  public static final int FUEL_TANK_CAPACITY = 64_000;
  public static final int COOLANT_TANK_CAPACITY = 64_000;

  public static final int TUNING_MIN = 25; // 0.25x
  public static final int TUNING_MAX = 400; // 4.00x
  public static final int TUNING_STEP = 25;

  public static final double AMBIENT_TEMP = 300.0D;
  public static final double SAFE_TEMP_MAX = 10_000.0D;
  public static final double CRITICAL_TEMP = 15_000.0D;
  public static final double MAX_TEMP = 20_000.0D;

  public static final long BASE_POWER_STANDARD = 200_000_000L; // 200M FE/t
  public static final long BASE_POWER_CLUSTER = 600_000_000L; // 600M FE/t
  public static final long BASE_POWER_ASTRACONIC = 1_200_000_000L; // 1.2G FE/t (M4 预留)
  public static final double BASE_FIELD_DRAIN = 20_000_000.0D; // 20M FE/t

  public static final int EVACUATION_TICKS = 2_400; // 2 分钟不可逆紧急护盾疏散期
  public static final int QUENCH_COOLDOWN_TICKS = 1_200; // 60 秒安全磁泄能冷却
  public static final double MELTDOWN_SHOCKWAVE_RADIUS = 64.0D;

  private static final int STRUCTURE_RECHECK_INTERVAL = 40;
  private static final int NOTIFY_RADIUS = 11;
  private static final ResourceLocation MEKANISM_HEAVY_WATER_ID =
    ResourceLocation.fromNamespaceAndPath("mekanism", "heavy_water");

  private boolean structureFormed = false;
  private boolean structureDirty = true;
  private int recheckTicker = 0;
  private int syncTicker = 0;
  private String validationErrorKey = "";
  private final List<BlockPos> boundPorts = new ArrayList<>();
  private int highFluxPortCount = 0;
  private int fluidInputPortCount = 0;
  private int itemInputPortCount = 0;

  private SingularityReactorState state = SingularityReactorState.OFFLINE;
  private long energyStored = 0L;
  private long ignitionProgress = 0L;
  private int tuningPercent = 100; // 25..400 (0.25x..4.00x)
  private double temperature = AMBIENT_TEMP;
  private double stability = 100.0D;
  private int catalystBurnTicks = 0;
  private int activeCatalystTier = 0; // 0=standard, 1=cluster, 2=astraconic
  private int evacuationTicksRemaining = 0;
  private int quenchTicksRemaining = 0;
  private boolean hologramEnabled = false;

  private long lastGrossOutput = 0L;
  private long lastFieldDrain = 0L;
  private long lastNetOutput = 0L;
  private double lastCoolantMultiplier = 1.0D;

  private final ItemStackHandler inventory = new ItemStackHandler(SLOT_COUNT) {
    @Override
    protected void onContentsChanged(int slot) {
      SingularityReactorBlockEntity.this.setChanged();
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
      return slot == SLOT_CATALYST && isSupportedCatalyst(stack);
    }
  };

  private final FluidTank fuelTank = new FluidTank(
    FUEL_TANK_CAPACITY,
    SingularityReactorBlockEntity::isFuelFluid
  ) {
    @Override
    protected void onContentsChanged() {
      SingularityReactorBlockEntity.this.setChanged();
    }
  };

  private final FluidTank coolantTank = new FluidTank(
    COOLANT_TANK_CAPACITY,
    SingularityReactorBlockEntity::isCoolantFluid
  ) {
    @Override
    protected void onContentsChanged() {
      SingularityReactorBlockEntity.this.setChanged();
    }
  };

  private final IFluidHandler combinedFluidInput = new IFluidHandler() {
    @Override
    public int getTanks() {
      return 2;
    }

    @Override
    public FluidStack getFluidInTank(int tank) {
      return tank == 0 ? fuelTank.getFluid() : coolantTank.getFluid();
    }

    @Override
    public int getTankCapacity(int tank) {
      return tank == 0 ? fuelTank.getCapacity() : coolantTank.getCapacity();
    }

    @Override
    public boolean isFluidValid(int tank, FluidStack stack) {
      return tank == 0 ? isFuelFluid(stack) : isCoolantFluid(stack);
    }

    @Override
    public int fill(FluidStack resource, FluidAction action) {
      if (resource.isEmpty()) {
        return 0;
      }
      if (isFuelFluid(resource)) {
        return fuelTank.fill(resource, action);
      }
      if (isCoolantFluid(resource)) {
        return coolantTank.fill(resource, action);
      }
      return 0;
    }

    @Override
    public FluidStack drain(FluidStack resource, FluidAction action) {
      return FluidStack.EMPTY;
    }

    @Override
    public FluidStack drain(int maxDrain, FluidAction action) {
      return FluidStack.EMPTY;
    }
  };

  private final ILongEnergyStorage longEnergyStorage = new ILongEnergyStorage() {
    @Override
    public long receiveLong(long maxReceive, boolean simulate) {
      if (!canReceive() || maxReceive <= 0L) {
        return 0L;
      }
      long space = ENERGY_CAPACITY - energyStored;
      long accepted = Math.min(space, maxReceive);
      if (!simulate && accepted > 0L) {
        energyStored += accepted;
        setChanged();
      }
      return accepted;
    }

    @Override
    public long extractLong(long maxExtract, boolean simulate) {
      if (!canExtract() || maxExtract <= 0L) {
        return 0L;
      }
      long extracted = Math.min(energyStored, maxExtract);
      if (!simulate && extracted > 0L) {
        energyStored -= extracted;
        setChanged();
      }
      return extracted;
    }

    @Override
    public long getLongEnergyStored() {
      return energyStored;
    }

    @Override
    public long getLongMaxEnergyStored() {
      return ENERGY_CAPACITY;
    }

    @Override
    public boolean canReceive() {
      return state == SingularityReactorState.OFFLINE ||
      state == SingularityReactorState.IGNITING;
    }

    @Override
    public boolean canExtract() {
      return state != SingularityReactorState.IGNITING && energyStored > 0L;
    }
  };

  private final IEnergyStorage highFluxEnergyAdapter = new IEnergyStorage() {
    @Override
    public int receiveEnergy(int maxReceive, boolean simulate) {
      return (int) Math.min(
        Integer.MAX_VALUE,
        longEnergyStorage.receiveLong(maxReceive, simulate)
      );
    }

    @Override
    public int extractEnergy(int maxExtract, boolean simulate) {
      return (int) Math.min(
        Integer.MAX_VALUE,
        longEnergyStorage.extractLong(maxExtract, simulate)
      );
    }

    @Override
    public int getEnergyStored() {
      return (int) Math.min(Integer.MAX_VALUE, energyStored);
    }

    @Override
    public int getMaxEnergyStored() {
      return Integer.MAX_VALUE;
    }

    @Override
    public boolean canExtract() {
      return longEnergyStorage.canExtract();
    }

    @Override
    public boolean canReceive() {
      return longEnergyStorage.canReceive();
    }
  };

  private final IEnergyStorage energyInputOnlyAdapter = new IEnergyStorage() {
    @Override
    public int receiveEnergy(int maxReceive, boolean simulate) {
      return highFluxEnergyAdapter.receiveEnergy(maxReceive, simulate);
    }

    @Override
    public int extractEnergy(int maxExtract, boolean simulate) {
      return 0;
    }

    @Override
    public int getEnergyStored() {
      return highFluxEnergyAdapter.getEnergyStored();
    }

    @Override
    public int getMaxEnergyStored() {
      return highFluxEnergyAdapter.getMaxEnergyStored();
    }

    @Override
    public boolean canExtract() {
      return false;
    }

    @Override
    public boolean canReceive() {
      return highFluxEnergyAdapter.canReceive();
    }
  };

  private final IEnergyStorage energyOutputOnlyAdapter = new IEnergyStorage() {
    @Override
    public int receiveEnergy(int maxReceive, boolean simulate) {
      return 0;
    }

    @Override
    public int extractEnergy(int maxExtract, boolean simulate) {
      return highFluxEnergyAdapter.extractEnergy(maxExtract, simulate);
    }

    @Override
    public int getEnergyStored() {
      return highFluxEnergyAdapter.getEnergyStored();
    }

    @Override
    public int getMaxEnergyStored() {
      return highFluxEnergyAdapter.getMaxEnergyStored();
    }

    @Override
    public boolean canExtract() {
      return highFluxEnergyAdapter.canExtract();
    }

    @Override
    public boolean canReceive() {
      return false;
    }
  };

  public SingularityReactorBlockEntity(
    BlockEntityType<?> type,
    BlockPos pos,
    BlockState state
  ) {
    super(type, pos, state);
  }

  public static boolean isFuelFluid(FluidStack stack) {
    if (stack.isEmpty()) {
      return false;
    }
    return stack
      .getFluid()
      .builtInRegistryHolder()
      .is(ModFluidTags.HIGH_ENERGY_NEUTRINO_FUEL);
  }

  public static boolean isCoolantFluid(FluidStack stack) {
    if (stack.isEmpty()) {
      return false;
    }
    Fluid fluid = stack.getFluid();
    if (fluid.isSame(Fluids.WATER)) {
      return true;
    }
    if (fluid.builtInRegistryHolder().is(ModFluidTags.DRAGON_BREATH)) {
      return true;
    }
    if (fluid.builtInRegistryHolder().is(ModFluidTags.DUSK)) {
      return true;
    }
    ResourceLocation id = BuiltInRegistries.FLUID.getKey(fluid);
    return MEKANISM_HEAVY_WATER_ID.equals(id);
  }

  public static double coolantMultiplierFor(FluidStack stack) {
    if (stack.isEmpty()) {
      return 1.0D;
    }
    Fluid fluid = stack.getFluid();
    ResourceLocation id = BuiltInRegistries.FLUID.getKey(fluid);
    if (MEKANISM_HEAVY_WATER_ID.equals(id)) {
      return 1.35D;
    }
    if (fluid.builtInRegistryHolder().is(ModFluidTags.DUSK)) {
      return 1.25D;
    }
    if (fluid.builtInRegistryHolder().is(ModFluidTags.DRAGON_BREATH)) {
      return 1.15D;
    }
    return 1.0D;
  }

  public static boolean isDuskCoolant(FluidStack stack) {
    return (
      !stack.isEmpty() &&
      stack.getFluid().builtInRegistryHolder().is(ModFluidTags.DUSK)
    );
  }

  public static double coolantCoolingPowerFor(FluidStack stack) {
    if (stack.isEmpty()) {
      return 6.0D;
    }
    Fluid fluid = stack.getFluid();
    ResourceLocation id = BuiltInRegistries.FLUID.getKey(fluid);
    if (MEKANISM_HEAVY_WATER_ID.equals(id)) {
      return 1_100.0D;
    }
    if (fluid.builtInRegistryHolder().is(ModFluidTags.DUSK)) {
      return 720.0D;
    }
    if (fluid.builtInRegistryHolder().is(ModFluidTags.DRAGON_BREATH)) {
      return 360.0D;
    }
    return 140.0D; // Water
  }

  public static boolean isSupportedCatalyst(ItemStack stack) {
    if (stack.isEmpty()) {
      return false;
    }
    return stack.is(ModItems.HIGH_ENERGY_NEUTRINO_CLUSTER.get());
  }

  public Direction getFacing() {
    return getBlockState()
      .getOptionalValue(SingularityReactorControllerBlock.FACING)
      .orElse(Direction.NORTH);
  }

  public BlockPos getCenterPos() {
    return SingularityReactorStructure.centerPos(this.worldPosition, getFacing());
  }

  /**
   * 客户端粒子特效循环：在奇点球、4 座相位注入炮与奇点聚焦底座周围生成高能等离子与电弧粒子。
   */
  public void clientTick() {
    if (this.level == null || !this.level.isClientSide || !this.structureFormed) {
      return;
    }
    var rand = this.level.getRandom();
    BlockPos center = getCenterPos();
    double cx = center.getX() + 0.5D;
    double cy = center.getY() + 0.5D;
    double cz = center.getZ() + 0.5D;

    if (this.state == SingularityReactorState.OFFLINE) {
      if (rand.nextInt(4) == 0) {
        double ang = rand.nextDouble() * Math.PI * 2.0D;
        this.level.addParticle(
          net.minecraft.core.particles.ParticleTypes.END_ROD,
          cx + Math.cos(ang) * 0.75D,
          cy + (rand.nextDouble() - 0.5D) * 0.75D,
          cz + Math.sin(ang) * 0.75D,
          0.0D,
          0.015D,
          0.0D
        );
      }
      return;
    }

    boolean meltdown = this.state == SingularityReactorState.MELTDOWN_EVACUATION;
    boolean unstable = this.state == SingularityReactorState.UNSTABLE;
    org.joml.Vector3f dustColor = meltdown
      ? new org.joml.Vector3f(1.0F, 0.14F, 0.10F)
      : unstable
        ? new org.joml.Vector3f(1.0F, 0.56F, 0.14F)
        : this.state == SingularityReactorState.IGNITING
          ? new org.joml.Vector3f(0.32F, 0.90F, 0.88F)
          : new org.joml.Vector3f(0.64F, 1.0F, 0.18F);
    var plasmaDust = new net.minecraft.core.particles.DustParticleOptions(
      dustColor,
      meltdown ? 1.8F : 1.25F
    );

    // 1. 环绕奇点核的旋涡等离子粒子
    int swirlCount = meltdown ? 6 : (this.state.isRunning() ? 4 : 2);
    for (int i = 0; i < swirlCount; i++) {
      double theta = rand.nextDouble() * Math.PI * 2.0D;
      double phi = (rand.nextDouble() - 0.5D) * Math.PI;
      double r = (meltdown ? 3.2D : 1.8D) + rand.nextDouble() * 1.1D;
      double px = cx + Math.cos(theta) * Math.cos(phi) * r;
      double py = cy + Math.sin(phi) * r;
      double pz = cz + Math.sin(theta) * Math.cos(phi) * r;
      double vx = (cx - px) * 0.04D - Math.sin(theta) * 0.05D;
      double vy = (cy - py) * 0.04D;
      double vz = (cz - pz) * 0.04D + Math.cos(theta) * 0.05D;
      this.level.addParticle(plasmaDust, px, py, pz, vx, vy, vz);
    }

    // 2. 底座向球心上升的聚焦粒子流
    if (rand.nextInt(2) == 0) {
      double px = cx + (rand.nextDouble() - 0.5D) * 0.45D;
      double py = cy - SingularityReactorStructure.RADIUS + 1.0D + rand.nextDouble() * 1.5D;
      double pz = cz + (rand.nextDouble() - 0.5D) * 0.45D;
      this.level.addParticle(
        net.minecraft.core.particles.ParticleTypes.ELECTRIC_SPARK,
        px,
        py,
        pz,
        0.0D,
        0.22D,
        0.0D
      );
    }

    // 3. 失稳 / 紧急疏散期额外迸发危险电弧与熔岩火花
    if (meltdown || unstable) {
      for (int i = 0; i < (meltdown ? 4 : 2); i++) {
        this.level.addParticle(
          meltdown
            ? net.minecraft.core.particles.ParticleTypes.LAVA
            : net.minecraft.core.particles.ParticleTypes.FLAME,
          cx + (rand.nextDouble() - 0.5D) * 3.0D,
          cy + (rand.nextDouble() - 0.5D) * 3.0D,
          cz + (rand.nextDouble() - 0.5D) * 3.0D,
          (rand.nextDouble() - 0.5D) * 0.25D,
          (rand.nextDouble() - 0.5D) * 0.25D,
          (rand.nextDouble() - 0.5D) * 0.25D
        );
      }
    }
  }

  public void tick() {
    if (this.level == null || this.level.isClientSide) {
      return;
    }

    // 1. 事件驱动 + 低频抽检结构校验
    this.recheckTicker++;
    if (this.structureDirty || this.recheckTicker >= STRUCTURE_RECHECK_INTERVAL) {
      this.recheckTicker = 0;
      this.structureDirty = false;
      revalidateStructure();
    }

    // 2. 不可逆 2 分钟紧急护盾疏散倒计时（优先级最高，绝不可中止）
    if (this.state == SingularityReactorState.MELTDOWN_EVACUATION) {
      tickMeltdownEvacuation();
      syncClientStatePeriodic();
      return;
    }

    // 3. 安全磁泄能冷却期（60s）
    if (this.state == SingularityReactorState.QUENCH_COOLDOWN) {
      this.lastGrossOutput = 0L;
      this.lastFieldDrain = 0L;
      this.lastNetOutput = 0L;
      this.quenchTicksRemaining--;
      if (this.quenchTicksRemaining <= 0) {
        this.quenchTicksRemaining = 0;
        this.state = SingularityReactorState.OFFLINE;
      }
      setChanged();
      syncClientStatePeriodic();
      return;
    }

    // 4. 点火阶段（累计吸收 10 GFE）
    if (this.state == SingularityReactorState.IGNITING) {
      this.lastGrossOutput = 0L;
      this.lastFieldDrain = 0L;
      this.lastNetOutput = 0L;
      if (!this.structureFormed || this.fuelTank.isEmpty()) {
        this.state = SingularityReactorState.OFFLINE;
        setChanged();
      } else {
        long needed = IGNITION_ENERGY_REQUIRED - this.ignitionProgress;
        if (needed > 0L && this.energyStored > 0L) {
          long pull = Math.min(needed, this.energyStored);
          this.energyStored -= pull;
          this.ignitionProgress += pull;
          setChanged();
        }
        if (this.ignitionProgress >= IGNITION_ENERGY_REQUIRED) {
          this.ignitionProgress = 0L;
          this.stability = 100.0D;
          this.state = this.tuningPercent > 100
            ? SingularityReactorState.OVERCLOCK
            : SingularityReactorState.ACTIVE;
          setChanged();
          syncToClientsNow();
        }
      }
      syncClientStatePeriodic();
      return;
    }

    // 5. 运行阶段（ACTIVE / OVERCLOCK / UNSTABLE）
    if (this.state.isRunning()) {
      tickRunningFusion();
    } else {
      this.lastGrossOutput = 0L;
      this.lastFieldDrain = 0L;
      this.lastNetOutput = 0L;
      if (this.temperature > AMBIENT_TEMP) {
        this.temperature = Math.max(AMBIENT_TEMP, this.temperature - 25.0D);
        setChanged();
      }
    }

    // 6. 主动对外高通量推送能量
    if (this.structureFormed && this.energyStored > 0L) {
      pushEnergyToAdjacent();
    }

    syncClientStatePeriodic();
  }

  private void tickRunningFusion() {
    double r = this.tuningPercent / 100.0D;

    int fuelNeeded = Math.max(1, (int) Math.ceil(20.0D * r));
    boolean hasEnoughFuel = this.fuelTank.getFluidAmount() >= fuelNeeded;
    boolean bufferSaturated =
      this.energyStored >= (ENERGY_CAPACITY / 100L) * 99L;

    // 1. 冷却液消耗、散热能力与增效倍率
    double coolantMult = 1.0D;
    double coolingPower = 6.0D; // 无冷却液时仅有极低被动散热
    boolean duskBonus = false;
    if (!this.coolantTank.isEmpty()) {
      FluidStack coolant = this.coolantTank.getFluid();
      boolean isWater = coolant.getFluid().isSame(Fluids.WATER);
      int coolantNeeded = Math.max(
        1,
        (int) Math.ceil((isWater ? 50.0D : 20.0D) * r)
      );
      if (coolant.getAmount() >= coolantNeeded) {
        coolantMult = coolantMultiplierFor(coolant);
        coolingPower = coolantCoolingPowerFor(coolant);
        duskBonus = isDuskCoolant(coolant);
        this.coolantTank.drain(coolantNeeded, IFluidHandler.FluidAction.EXECUTE);
      }
    }
    this.lastCoolantMultiplier = coolantMult;

    // 2. 催化物消耗与基础功率
    long pBase = resolveCatalystAndBasePower(r);

    // 3. 能量产生与约束场护盾维持耗能
    long fieldDrain = Math.round(BASE_FIELD_DRAIN * Math.pow(r, 2.1D));
    boolean shieldEnergyStarved = false;

    if (hasEnoughFuel && this.structureFormed) {
      this.fuelTank.drain(fuelNeeded, IFluidHandler.FluidAction.EXECUTE);
      long gross = Math.round(
        pBase *
        Math.pow(r, 1.60D) *
        (this.stability / 100.0D) *
        coolantMult *
        CoraconicServerConfig.fusionOutputMultiplier()
      );
      this.lastGrossOutput = gross;
      this.lastFieldDrain = fieldDrain;

      if (gross >= fieldDrain) {
        long net = gross - fieldDrain;
        this.lastNetOutput = net;
        long space = ENERGY_CAPACITY - this.energyStored;
        if (net > 0L && space > 0L) {
          this.energyStored += Math.min(space, net);
        }
      } else {
        long deficit = fieldDrain - gross;
        this.lastNetOutput = 0L;
        if (this.energyStored >= deficit) {
          this.energyStored -= deficit;
        } else {
          this.energyStored = 0L;
          shieldEnergyStarved = true;
        }
      }
    } else {
      // 断料或结构受损时，仍需消耗能量缓存维护约束护盾
      this.lastGrossOutput = 0L;
      this.lastFieldDrain = fieldDrain;
      this.lastNetOutput = 0L;
      if (this.energyStored >= fieldDrain) {
        this.energyStored -= fieldDrain;
      } else {
        this.energyStored = 0L;
        shieldEnergyStarved = true;
      }
    }

    // 4. 温度动力学：运行时持续产热，由冷却液散热压制；无冷却液时温度持续飙升
    double baseHeat = this.activeCatalystTier >= 1 ? 52.0D : 34.0D;
    double heatGen = (hasEnoughFuel && this.structureFormed)
      ? baseHeat * Math.pow(r, 1.85D)
      : 12.0D;
    this.temperature = Math.max(
      AMBIENT_TEMP,
      Math.min(MAX_TEMP, this.temperature + heatGen - coolingPower)
    );

    // 5. 护盾稳定度：同时受温度（过热侵蚀）与能量维护（约束场断电 / 满电反涌）决定
    double stabilityDelta = 0.0D;
    boolean unstableCause = false;

    if (this.temperature > CRITICAL_TEMP) {
      stabilityDelta -= 0.65D;
      unstableCause = true;
    } else if (this.temperature > SAFE_TEMP_MAX) {
      double overheatRatio =
        (this.temperature - SAFE_TEMP_MAX) / (CRITICAL_TEMP - SAFE_TEMP_MAX);
      stabilityDelta -= Math.max(0.10D, overheatRatio * 0.45D);
      unstableCause = true;
    }

    if (shieldEnergyStarved) {
      stabilityDelta -= 0.50D;
      unstableCause = true;
    }
    if (!this.structureFormed || !hasEnoughFuel || bufferSaturated) {
      stabilityDelta -= 0.25D;
      unstableCause = true;
    }

    if (unstableCause) {
      this.stability = Math.max(0.0D, this.stability + stabilityDelta);
      this.state = SingularityReactorState.UNSTABLE;
    } else {
      double recovery = duskBonus ? 0.25D : 0.20D;
      this.stability = Math.min(100.0D, this.stability + recovery);
      if (this.stability < 50.0D) {
        this.state = SingularityReactorState.UNSTABLE;
      } else {
        this.state = this.tuningPercent > 100
          ? SingularityReactorState.OVERCLOCK
          : SingularityReactorState.ACTIVE;
      }
    }

    // 6. 护盾稳定度归零：默认触发 2 分钟不可逆紧急护盾疏散，关闭配置则安全磁泄能
    if (this.stability <= 0.0D) {
      triggerZeroStabilityFailure();
    }

    setChanged();
  }

  private long resolveCatalystAndBasePower(double r) {
    if (this.catalystBurnTicks > 0) {
      this.catalystBurnTicks--;
      return this.activeCatalystTier == 2
        ? BASE_POWER_ASTRACONIC
        : this.activeCatalystTier == 1
          ? BASE_POWER_CLUSTER
          : BASE_POWER_STANDARD;
    }
    ItemStack stack = this.inventory.getStackInSlot(SLOT_CATALYST);
    if (!stack.isEmpty() && stack.is(ModItems.HIGH_ENERGY_NEUTRINO_CLUSTER.get())) {
      this.inventory.extractItem(SLOT_CATALYST, 1, false);
      this.activeCatalystTier = 1;
      this.catalystBurnTicks = Math.max(1, (int) Math.round(200.0D / r)) - 1;
      return BASE_POWER_CLUSTER;
    }
    this.activeCatalystTier = 0;
    return BASE_POWER_STANDARD;
  }

  private void triggerZeroStabilityFailure() {
    this.lastGrossOutput = 0L;
    this.lastFieldDrain = 0L;
    this.lastNetOutput = 0L;

    if (CoraconicServerConfig.allowFusionMeltdown()) {
      this.state = SingularityReactorState.MELTDOWN_EVACUATION;
      this.evacuationTicksRemaining = EVACUATION_TICKS;
      broadcastServerAlert(
        Component.translatable(
          "message.coraconic.singularity_reactor.evacuation_started",
          this.worldPosition.getX(),
          this.worldPosition.getY(),
          this.worldPosition.getZ()
        ).withStyle(ChatFormatting.RED, ChatFormatting.BOLD)
      );
    } else {
      this.fuelTank.setFluid(FluidStack.EMPTY);
      this.state = SingularityReactorState.QUENCH_COOLDOWN;
      this.quenchTicksRemaining = QUENCH_COOLDOWN_TICKS;
      broadcastServerAlert(
        Component.translatable(
          "message.coraconic.singularity_reactor.quench_engaged",
          this.worldPosition.getX(),
          this.worldPosition.getY(),
          this.worldPosition.getZ()
        ).withStyle(ChatFormatting.GOLD)
      );
    }
    syncToClientsNow();
  }

  private void tickMeltdownEvacuation() {
    this.lastGrossOutput = 0L;
    this.lastFieldDrain = 0L;
    this.lastNetOutput = 0L;
    this.evacuationTicksRemaining--;
    setChanged();

    if (
      this.evacuationTicksRemaining == 1_200 ||
      this.evacuationTicksRemaining == 600 ||
      this.evacuationTicksRemaining == 200 ||
      this.evacuationTicksRemaining == 100 ||
      this.evacuationTicksRemaining == 80 ||
      this.evacuationTicksRemaining == 60 ||
      this.evacuationTicksRemaining == 40 ||
      this.evacuationTicksRemaining == 20
    ) {
      int secs = this.evacuationTicksRemaining / 20;
      broadcastServerAlert(
        Component.translatable(
          "message.coraconic.singularity_reactor.evacuation_countdown",
          secs
        ).withStyle(secs <= 10 ? ChatFormatting.DARK_RED : ChatFormatting.RED)
      );
    }

    if (this.evacuationTicksRemaining <= 0) {
      detonateSingularityShockwave();
    }
  }

  private void detonateSingularityShockwave() {
    if (!(this.level instanceof ServerLevel serverLevel)) {
      return;
    }
    BlockPos center = getCenterPos();
    Vec3 centerVec = Vec3.atCenterOf(center);

    broadcastServerAlert(
      Component.translatable(
        "message.coraconic.singularity_reactor.meltdown_detonated",
        center.getX(),
        center.getY(),
        center.getZ()
      ).withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD)
    );

    // 1. 64 格半径奇点冲击波实体伤害
    AABB area = new AABB(center).inflate(MELTDOWN_SHOCKWAVE_RADIUS);
    for (LivingEntity entity : serverLevel.getEntitiesOfClass(
      LivingEntity.class,
      area
    )) {
      double dist = entity.position().distanceTo(centerVec);
      if (dist <= MELTDOWN_SHOCKWAVE_RADIUS) {
        float factor = (float) Math.max(
          0.15D,
          1.0D - (dist / MELTDOWN_SHOCKWAVE_RADIUS)
        );
        entity.hurt(serverLevel.damageSources().magic(), 400.0F * factor);
      }
    }

    // 2. 解绑端口并清除主控台（防止重复引爆）
    unbindAllPorts();
    this.state = SingularityReactorState.OFFLINE;
    serverLevel.setBlock(
      this.worldPosition,
      Blocks.AIR.defaultBlockState(),
      Block.UPDATE_ALL
    );

    // 3. 奇点核心气化空腔（半径 15 格，跳过基岩等不可破坏方块，确保高抗爆外壳彻底汽化）
    final int coreRadius = 15;
    final int coreRadiusSq = coreRadius * coreRadius;
    BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
    for (int dx = -coreRadius; dx <= coreRadius; dx++) {
      for (int dy = -coreRadius; dy <= coreRadius; dy++) {
        for (int dz = -coreRadius; dz <= coreRadius; dz++) {
          if (dx * dx + dy * dy + dz * dz > coreRadiusSq) {
            continue;
          }
          cursor.set(center.getX() + dx, center.getY() + dy, center.getZ() + dz);
          if (!serverLevel.isInWorldBounds(cursor)) {
            continue;
          }
          BlockState existing = serverLevel.getBlockState(cursor);
          if (
            !existing.isAir() && existing.getDestroySpeed(serverLevel, cursor) >= 0.0F
          ) {
            serverLevel.setBlock(cursor, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
          }
        }
      }
    }

    // 4. 多点同心超高能爆炸冲击波（中心 + 对角 + 四向扩环）
    serverLevel.explode(
      null,
      centerVec.x,
      centerVec.y,
      centerVec.z,
      36.0F,
      true,
      Level.ExplosionInteraction.BLOCK
    );
    int[] diagOffsets = { -14, 14 };
    for (int ox : diagOffsets) {
      for (int oz : diagOffsets) {
        serverLevel.explode(
          null,
          centerVec.x + ox,
          centerVec.y - 3.0D,
          centerVec.z + oz,
          22.0F,
          true,
          Level.ExplosionInteraction.BLOCK
        );
      }
    }
    int[][] cardinalOffsets = { { 20, 0 }, { -20, 0 }, { 0, 20 }, { 0, -20 } };
    for (int[] off : cardinalOffsets) {
      serverLevel.explode(
        null,
        centerVec.x + off[0],
        centerVec.y,
        centerVec.z + off[1],
        18.0F,
        true,
        Level.ExplosionInteraction.BLOCK
      );
    }

    // 5. 爆炸残余：在弹坑范围内随机残留中微子流体源方块
    RandomSource rand = serverLevel.getRandom();
    BlockState neutrinoState = ModBlocks.NEUTRINO_BLOCK.get().defaultBlockState();
    final int fluidRadius = 24;
    final int targetPools = 56;
    int placed = 0;
    for (int attempt = 0; attempt < 320 && placed < targetPools; attempt++) {
      double angle = rand.nextDouble() * Math.PI * 2.0D;
      double r = Math.sqrt(rand.nextDouble()) * fluidRadius;
      int fx = center.getX() + (int) Math.round(Math.cos(angle) * r);
      int fz = center.getZ() + (int) Math.round(Math.sin(angle) * r);
      int topY = Math.min(serverLevel.getMaxBuildHeight() - 2, center.getY() + 10);
      int minY = Math.max(serverLevel.getMinBuildHeight() + 1, center.getY() - 22);
      for (int fy = topY; fy >= minY; fy--) {
        cursor.set(fx, fy, fz);
        BlockState here = serverLevel.getBlockState(cursor);
        if (!here.isAir()) {
          // 找到弹坑地表固体层：在其上方一格放置中微子流体源
          if (here.getFluidState().isEmpty() && fy + 1 < serverLevel.getMaxBuildHeight()) {
            cursor.set(fx, fy + 1, fz);
            if (serverLevel.getBlockState(cursor).isAir()) {
              serverLevel.setBlock(cursor, neutrinoState, Block.UPDATE_ALL);
              placed++;
            }
          }
          break;
        }
      }
    }
  }

  private void broadcastServerAlert(Component message) {
    if (this.level instanceof ServerLevel serverLevel) {
      for (ServerPlayer player : serverLevel.getServer().getPlayerList().getPlayers()) {
        player.sendSystemMessage(message);
      }
    }
  }

  private void pushEnergyToAdjacent() {
    if (this.level == null) {
      return;
    }
    for (BlockPos portPos : this.boundPorts) {
      if (this.energyStored <= 0L) {
        break;
      }
      if (!this.level.isLoaded(portPos)) {
        continue;
      }
      BlockState portState = this.level.getBlockState(portPos);
      if (!(portState.getBlock() instanceof MultiblockPortBlock portBlock)) {
        continue;
      }
      MultiblockPortType type = portBlock.getPortType();
      if (
        type != MultiblockPortType.HIGH_FLUX_ENERGY &&
        type != MultiblockPortType.ENERGY_OUTPUT
      ) {
        continue;
      }
      for (Direction dir : Direction.values()) {
        if (this.energyStored <= 0L) {
          break;
        }
        BlockPos neighborPos = portPos.relative(dir);
        if (!this.level.isLoaded(neighborPos)) {
          continue;
        }
        if (this.boundPorts.contains(neighborPos)) {
          continue;
        }
        // 优先尝试长整型高通量接口
        ILongEnergyStorage longTarget = this.level.getCapability(
          ILongEnergyStorage.BLOCK_CAPABILITY,
          neighborPos,
          dir.getOpposite()
        );
        if (longTarget != null && longTarget.canReceive()) {
          long accepted = longTarget.receiveLong(this.energyStored, false);
          if (accepted > 0L) {
            this.energyStored -= accepted;
            setChanged();
            continue;
          }
        }
        // 兼容标准 NeoForge IEnergyStorage（单口每 tick 最高 Integer.MAX_VALUE）
        IEnergyStorage stdTarget = this.level.getCapability(
          Capabilities.EnergyStorage.BLOCK,
          neighborPos,
          dir.getOpposite()
        );
        if (stdTarget != null && stdTarget.canReceive()) {
          int offer = (int) Math.min(Integer.MAX_VALUE, this.energyStored);
          int accepted = stdTarget.receiveEnergy(offer, false);
          if (accepted > 0) {
            this.energyStored -= accepted;
            setChanged();
          }
        }
      }
    }
  }

  public void revalidateStructure() {
    if (this.level == null || this.level.isClientSide) {
      return;
    }
    ValidationResult res = SingularityReactorStructure.validate(
      this.level,
      this.worldPosition,
      getFacing()
    );
    boolean wasFormed = this.structureFormed;
    unbindAllPorts();
    this.structureFormed = res.valid();
    this.validationErrorKey = res.errorKey();
    this.highFluxPortCount = res.highFluxPortCount();
    this.fluidInputPortCount = res.fluidInputPortCount();
    this.itemInputPortCount = res.itemInputPortCount();
    if (res.valid()) {
      this.boundPorts.addAll(res.boundPorts());
      for (BlockPos portPos : this.boundPorts) {
        if (
          this.level.getBlockEntity(portPos)
            instanceof MultiblockPortBlockEntity portBe
        ) {
          portBe.setMasterPos(this.worldPosition);
        }
      }
    }
    if (wasFormed != this.structureFormed) {
      setChanged();
      syncToClientsNow();
    }
  }

  public void unbindAllPorts() {
    if (this.level != null) {
      for (BlockPos portPos : this.boundPorts) {
        if (
          this.level.isLoaded(portPos) &&
          this.level.getBlockEntity(portPos)
            instanceof MultiblockPortBlockEntity portBe &&
          this.worldPosition.equals(portBe.getMasterPos())
        ) {
          portBe.setMasterPos(null);
        }
      }
    }
    this.boundPorts.clear();
  }

  public static void notifyNearbyReactors(Level level, BlockPos changedPos) {
    BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
    for (int dx = -NOTIFY_RADIUS; dx <= NOTIFY_RADIUS; dx++) {
      for (int dz = -NOTIFY_RADIUS; dz <= NOTIFY_RADIUS; dz++) {
        for (int dy = -NOTIFY_RADIUS; dy <= NOTIFY_RADIUS; dy++) {
          cursor.set(
            changedPos.getX() + dx,
            changedPos.getY() + dy,
            changedPos.getZ() + dz
          );
          if (!level.isLoaded(cursor)) {
            continue;
          }
          if (
            level.getBlockEntity(cursor)
              instanceof SingularityReactorBlockEntity reactor
          ) {
            reactor.markStructureDirty();
          }
        }
      }
    }
  }

  // ---- 玩家交互操作 ----

  public void requestIgnition() {
    if (this.state != SingularityReactorState.OFFLINE) {
      return;
    }
    revalidateStructure();
    if (!this.structureFormed || this.fuelTank.isEmpty()) {
      return;
    }
    this.state = SingularityReactorState.IGNITING;
    setChanged();
    syncToClientsNow();
  }

  public void requestShutdown() {
    // 不可逆 2 分钟紧急疏散期与安全冷却期不可手动关闭
    if (
      this.state == SingularityReactorState.MELTDOWN_EVACUATION ||
      this.state == SingularityReactorState.QUENCH_COOLDOWN
    ) {
      return;
    }
    this.state = SingularityReactorState.OFFLINE;
    this.ignitionProgress = 0L;
    this.lastGrossOutput = 0L;
    this.lastFieldDrain = 0L;
    this.lastNetOutput = 0L;
    setChanged();
    syncToClientsNow();
  }

  public void adjustTuning(int deltaPercent) {
    if (this.state == SingularityReactorState.MELTDOWN_EVACUATION) {
      return;
    }
    int next = Math.max(
      TUNING_MIN,
      Math.min(TUNING_MAX, this.tuningPercent + deltaPercent)
    );
    if (next != this.tuningPercent) {
      this.tuningPercent = next;
      setChanged();
      syncToClientsNow();
    }
  }

  public void setTuningPercent(int percent) {
    this.tuningPercent = Math.max(TUNING_MIN, Math.min(TUNING_MAX, percent));
    setChanged();
  }

  public void toggleHologram() {
    this.hologramEnabled = !this.hologramEnabled;
    setChanged();
    syncToClientsNow();
  }

  public void setHologramEnabled(boolean enabled) {
    if (this.hologramEnabled != enabled) {
      this.hologramEnabled = enabled;
      setChanged();
      syncToClientsNow();
    }
  }

  // ---- MultiblockPortHost ----

  @Override
  public boolean isStructureFormed() {
    return this.structureFormed;
  }

  @Override
  public void markStructureDirty() {
    this.structureDirty = true;
  }

  @Override
  public @Nullable IEnergyStorage getPortEnergyInput() {
    return this.energyInputOnlyAdapter;
  }

  @Override
  public @Nullable IEnergyStorage getPortEnergyOutput() {
    return this.energyOutputOnlyAdapter;
  }

  @Override
  public @Nullable IEnergyStorage getPortHighFluxEnergy() {
    return this.highFluxEnergyAdapter;
  }

  @Override
  public @Nullable ILongEnergyStorage getPortLongEnergy() {
    return this.longEnergyStorage;
  }

  @Override
  public @Nullable IFluidHandler getPortFluidInput() {
    return this.combinedFluidInput;
  }

  @Override
  public @Nullable IItemHandler getPortItemInput() {
    return this.inventory;
  }

  // ---- Getters / Test Helpers ----

  public SingularityReactorState getState() {
    return this.state;
  }

  public long getEnergyStoredLong() {
    return this.energyStored;
  }

  public void setEnergyStoredLong(long value) {
    this.energyStored = Math.max(0L, Math.min(ENERGY_CAPACITY, value));
    setChanged();
  }

  public long getIgnitionProgress() {
    return this.ignitionProgress;
  }

  public int getTuningPercent() {
    return this.tuningPercent;
  }

  public double getStability() {
    return this.stability;
  }

  public double getTemperature() {
    return this.temperature;
  }

  public void setTemperatureForTest(double value) {
    this.temperature = Math.max(AMBIENT_TEMP, Math.min(MAX_TEMP, value));
    setChanged();
  }

  public void setStabilityForTest(double value) {
    this.stability = Math.max(0.0D, Math.min(100.0D, value));
    setChanged();
  }

  public int getActiveCatalystTier() {
    return this.activeCatalystTier;
  }

  public int getEvacuationTicksRemaining() {
    return this.evacuationTicksRemaining;
  }

  public int getQuenchTicksRemaining() {
    return this.quenchTicksRemaining;
  }

  public boolean isHologramEnabled() {
    return this.hologramEnabled;
  }

  public long getLastGrossOutput() {
    return this.lastGrossOutput;
  }

  public long getLastFieldDrain() {
    return this.lastFieldDrain;
  }

  public long getLastNetOutput() {
    return this.lastNetOutput;
  }

  public double getLastCoolantMultiplier() {
    return this.lastCoolantMultiplier;
  }

  public String getValidationErrorKey() {
    return this.validationErrorKey;
  }

  public int getHighFluxPortCount() {
    return this.highFluxPortCount;
  }

  public FluidTank getFuelTank() {
    return this.fuelTank;
  }

  public FluidTank getCoolantTank() {
    return this.coolantTank;
  }

  // ---- Container & MenuProvider ----

  @Override
  public int getContainerSize() {
    return SLOT_COUNT;
  }

  @Override
  public boolean isEmpty() {
    return this.inventory.getStackInSlot(SLOT_CATALYST).isEmpty();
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
  public boolean stillValid(Player player) {
    return Container.stillValidBlockEntity(this, player);
  }

  @Override
  public void clearContent() {
    this.inventory.setStackInSlot(SLOT_CATALYST, ItemStack.EMPTY);
  }

  @Override
  public Component getDisplayName() {
    return getBlockState().getBlock().getName();
  }

  @Override
  public SingularityReactorMenu createMenu(
    int containerId,
    Inventory playerInventory,
    Player player
  ) {
    if (player instanceof ServerPlayer serverPlayer) {
      PacketDistributor.sendToPlayer(
        serverPlayer,
        S2CSingularityReactorSyncPayload.fromServer(containerId, this)
      );
    }
    return new SingularityReactorMenu(containerId, playerInventory, this);
  }

  // ---- Sync & NBT ----

  private void syncClientStatePeriodic() {
    this.syncTicker++;
    if (this.syncTicker >= 10) {
      this.syncTicker = 0;
      syncToClientsNow();
    }
  }

  public void syncToClientsNow() {
    if (this.level instanceof ServerLevel serverLevel) {
      serverLevel.sendBlockUpdated(
        this.worldPosition,
        getBlockState(),
        getBlockState(),
        Block.UPDATE_CLIENTS
      );
      S2CSingularityReactorSyncPayload payload =
        S2CSingularityReactorSyncPayload.fromServer(-1, this);
      for (ServerPlayer player : serverLevel.players()) {
        if (
          player.blockPosition().distSqr(this.worldPosition) <= 128.0D * 128.0D
        ) {
          int menuId =
            player.containerMenu instanceof SingularityReactorMenu menu &&
              this.worldPosition.equals(menu.getBlockPos())
              ? menu.containerId
              : -1;
          PacketDistributor.sendToPlayer(
            player,
            menuId == -1
              ? payload
              : S2CSingularityReactorSyncPayload.fromServer(menuId, this)
          );
        }
      }
    }
  }

  public void applyClientRenderSync(S2CSingularityReactorSyncPayload msg) {
    this.structureFormed = msg.structureFormed();
    this.state = SingularityReactorState.byId(msg.stateId());
    this.energyStored = msg.energyStored();
    this.ignitionProgress = msg.ignitionProgress();
    this.tuningPercent = msg.tuningPercent();
    this.temperature = msg.temperatureTenths() / 10.0D;
    this.stability = msg.stabilityPermille() / 10.0D;
    this.lastGrossOutput = msg.grossOutput();
    this.lastFieldDrain = msg.fieldDrain();
    this.lastNetOutput = msg.netOutput();
    this.activeCatalystTier = msg.catalystTier();
    this.evacuationTicksRemaining = msg.evacuationTicks();
    this.quenchTicksRemaining = msg.quenchTicks();
    this.highFluxPortCount = msg.highFluxPortCount();
    this.hologramEnabled = msg.hologramEnabled();
    this.validationErrorKey = msg.errorKey();
  }

  @Override
  public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
    CompoundTag tag = new CompoundTag();
    tag.putBoolean("Formed", this.structureFormed);
    tag.putInt("State", this.state.id());
    tag.putInt("Tuning", this.tuningPercent);
    tag.putDouble("Temp", this.temperature);
    tag.putDouble("Stability", this.stability);
    tag.putLong("NetOut", this.lastNetOutput);
    tag.putInt("EvacTicks", this.evacuationTicksRemaining);
    tag.putInt("CatTier", this.activeCatalystTier);
    tag.putBoolean("Holo", this.hologramEnabled);
    return tag;
  }

  @Override
  public void handleUpdateTag(
    CompoundTag tag,
    HolderLookup.Provider registries
  ) {
    this.structureFormed = tag.getBoolean("Formed");
    this.state = SingularityReactorState.byId(tag.getInt("State"));
    this.tuningPercent = tag.contains("Tuning") ? tag.getInt("Tuning") : 100;
    this.temperature = tag.contains("Temp")
      ? Math.max(AMBIENT_TEMP, Math.min(MAX_TEMP, tag.getDouble("Temp")))
      : AMBIENT_TEMP;
    this.stability = tag.getDouble("Stability");
    this.lastNetOutput = tag.getLong("NetOut");
    this.evacuationTicksRemaining = tag.getInt("EvacTicks");
    this.activeCatalystTier = tag.getInt("CatTier");
    this.hologramEnabled = tag.getBoolean("Holo");
  }

  @Override
  public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
    return ClientboundBlockEntityDataPacket.create(this);
  }

  @Override
  protected void saveAdditional(
    CompoundTag tag,
    HolderLookup.Provider registries
  ) {
    super.saveAdditional(tag, registries);
    tag.putInt("State", this.state.id());
    tag.putLong("Energy", this.energyStored);
    tag.putLong("Ignition", this.ignitionProgress);
    tag.putInt("Tuning", this.tuningPercent);
    tag.putDouble("Temp", this.temperature);
    tag.putDouble("Stability", this.stability);
    tag.putInt("CatBurn", this.catalystBurnTicks);
    tag.putInt("CatTier", this.activeCatalystTier);
    tag.putInt("EvacTicks", this.evacuationTicksRemaining);
    tag.putInt("QuenchTicks", this.quenchTicksRemaining);
    tag.putBoolean("Holo", this.hologramEnabled);
    tag.put("Inventory", this.inventory.serializeNBT(registries));
    CompoundTag fuelTag = new CompoundTag();
    this.fuelTank.writeToNBT(registries, fuelTag);
    tag.put("FuelTank", fuelTag);
    CompoundTag coolantTag = new CompoundTag();
    this.coolantTank.writeToNBT(registries, coolantTag);
    tag.put("CoolantTank", coolantTag);
  }

  @Override
  protected void loadAdditional(
    CompoundTag tag,
    HolderLookup.Provider registries
  ) {
    super.loadAdditional(tag, registries);
    this.state = SingularityReactorState.byId(tag.getInt("State"));
    this.energyStored = Math.max(
      0L,
      Math.min(ENERGY_CAPACITY, tag.getLong("Energy"))
    );
    this.ignitionProgress = Math.max(0L, tag.getLong("Ignition"));
    this.tuningPercent = tag.contains("Tuning")
      ? Math.max(TUNING_MIN, Math.min(TUNING_MAX, tag.getInt("Tuning")))
      : 100;
    this.temperature = tag.contains("Temp")
      ? Math.max(AMBIENT_TEMP, Math.min(MAX_TEMP, tag.getDouble("Temp")))
      : AMBIENT_TEMP;
    this.stability = tag.contains("Stability")
      ? Math.max(0.0D, Math.min(100.0D, tag.getDouble("Stability")))
      : 100.0D;
    this.catalystBurnTicks = Math.max(0, tag.getInt("CatBurn"));
    this.activeCatalystTier = Math.max(0, tag.getInt("CatTier"));
    this.evacuationTicksRemaining = Math.max(0, tag.getInt("EvacTicks"));
    this.quenchTicksRemaining = Math.max(0, tag.getInt("QuenchTicks"));
    this.hologramEnabled = tag.getBoolean("Holo");
    if (tag.contains("Inventory", Tag.TAG_COMPOUND)) {
      this.inventory.deserializeNBT(registries, tag.getCompound("Inventory"));
    }
    if (tag.contains("FuelTank", Tag.TAG_COMPOUND)) {
      this.fuelTank.readFromNBT(registries, tag.getCompound("FuelTank"));
    }
    if (tag.contains("CoolantTank", Tag.TAG_COMPOUND)) {
      this.coolantTank.readFromNBT(registries, tag.getCompound("CoolantTank"));
    }
    this.structureDirty = true;
  }
}
