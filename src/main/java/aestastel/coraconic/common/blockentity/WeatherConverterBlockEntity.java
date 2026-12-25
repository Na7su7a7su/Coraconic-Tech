/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.blockentity;

import aestastel.coraconic.common.block.WeatherConverterBlock;
import aestastel.coraconic.common.energy.EnergyFaceConfigurable;
import aestastel.coraconic.common.energy.EnergyFaceMode;
import aestastel.coraconic.common.energy.EnergyFaceModeHolder;
import aestastel.coraconic.common.energy.EnergyRelativeFace;
import aestastel.coraconic.common.energy.ModEnergyStorage;
import aestastel.coraconic.common.machine.upgrade.MachineUpgradeConfigurable;
import aestastel.coraconic.common.machine.upgrade.MachineUpgradeHolder;
import aestastel.coraconic.common.machine.upgrade.MachineUpgradeTable;
import aestastel.coraconic.common.machine.upgrade.MachineUpgradeType;
import aestastel.coraconic.common.menu.WeatherConverterMenu;
import aestastel.coraconic.common.mining.active.RedstoneControlMode;
import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

/**
 * 气象转换器方块实体：
 * <ul>
 *   <li>1,000,000 FE 基础能量缓存（20,000 FE/t 基础输入）与 1 个能量输入物品槽</li>
 *   <li>支持储能升级与能耗升级两种插件（各自最高 8 个）</li>
 *   <li>单次天气切换基础统一消耗 100,000 FE，切换至晴天 / 降雨 / 雷暴并沿用原版随机自然持续时长</li>
 *   <li>支持 6 面能量输入配置与红石边沿脉冲控制（忽略 / 高电平上升沿 / 低电平下降沿）</li>
 * </ul>
 */
public class WeatherConverterBlockEntity
  extends BlockEntity
  implements
    Container,
    MenuProvider,
    EnergyFaceConfigurable,
    MachineUpgradeConfigurable
{

  public static final int SLOT_DISCHARGE = 0;
  public static final int SLOT_COUNT = 1;

  public static final EnumSet<MachineUpgradeType> SUPPORTED_UPGRADES =
    EnumSet.of(
      MachineUpgradeType.ENERGY_STORAGE,
      MachineUpgradeType.ENERGY_CONSUMPTION
    );

  public static final long BASE_ENERGY_CAPACITY = 1_000_000L;
  public static final long BASE_MAX_ENERGY_INPUT = 20_000L;
  public static final long BASE_CONVERT_COST = 100_000L;

  public static final int STATUS_READY = 0;
  public static final int STATUS_SUCCESS = 1;
  public static final int STATUS_NO_ENERGY = 2;
  public static final int STATUS_SAME_WEATHER = 3;

  private static final int STATUS_FEEDBACK_TICKS = 60;

  /** 可切换的世界天气类型。 */
  public enum WeatherTarget {
    CLEAR,
    RAIN,
    THUNDER;

    public static WeatherTarget fromOrdinal(int ordinal) {
      WeatherTarget[] values = values();
      return values[Math.floorMod(ordinal, values.length)];
    }

    public static WeatherTarget ofLevel(Level level) {
      if (level == null) {
        return CLEAR;
      }
      var data = level.getLevelData();
      if (data.isThundering()) {
        return THUNDER;
      }
      if (data.isRaining()) {
        return RAIN;
      }
      return CLEAR;
    }
  }

  private final ModEnergyStorage energyStorage;
  private final EnergyFaceModeHolder faceModes;
  private final MachineUpgradeHolder upgrades;

  private WeatherTarget targetWeather = WeatherTarget.CLEAR;
  private RedstoneControlMode redstoneMode = RedstoneControlMode.IGNORE;
  private boolean lastRedstonePowered = false;
  private boolean redstoneInitialized = false;

  private int statusCode = STATUS_READY;
  private int statusTimer = 0;

  private final ItemStackHandler inventory = new ItemStackHandler(SLOT_COUNT) {
    @Override
    protected void onContentsChanged(int slot) {
      WeatherConverterBlockEntity.this.setChanged();
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
      if (slot != SLOT_DISCHARGE) {
        return false;
      }
      IEnergyStorage itemEnergy = stack.getCapability(
        Capabilities.EnergyStorage.ITEM
      );
      return itemEnergy != null && itemEnergy.canExtract();
    }
  };

  public WeatherConverterBlockEntity(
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
    this.faceModes = EnergyFaceModeHolder.inputOnly(
      this,
      this.energyStorage,
      this::setChanged
    );
    this.upgrades = new MachineUpgradeHolder(
      SUPPORTED_UPGRADES,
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

  public static long computeEnergyCost(int consumptionUpgrades) {
    return MachineUpgradeTable.effectiveEnergyCost(
      BASE_CONVERT_COST,
      consumptionUpgrades
    );
  }

  public long computeEffectiveEnergyCost() {
    return computeEnergyCost(
      this.upgrades.getCount(MachineUpgradeType.ENERGY_CONSUMPTION)
    );
  }

  public void tick() {
    if (!(this.level instanceof ServerLevel serverLevel)) {
      return;
    }

    drainDischargeSlot();

    if (this.statusTimer > 0) {
      this.statusTimer--;
      if (this.statusTimer == 0 && this.statusCode != STATUS_READY) {
        this.statusCode = STATUS_READY;
        setChanged();
      }
    }

    boolean powered = serverLevel.hasNeighborSignal(this.worldPosition);
    if (!this.redstoneInitialized) {
      this.lastRedstonePowered = powered;
      this.redstoneInitialized = true;
    } else if (powered != this.lastRedstonePowered) {
      boolean risingEdge = !this.lastRedstonePowered && powered;
      boolean fallingEdge = this.lastRedstonePowered && !powered;
      this.lastRedstonePowered = powered;
      if (
        (this.redstoneMode == RedstoneControlMode.HIGH && risingEdge) ||
        (this.redstoneMode == RedstoneControlMode.LOW && fallingEdge)
      ) {
        executeConvertWeather();
      }
      setChanged();
    }
  }

  /**
   * 立即消耗能量并将主世界天气切换至当前设定的 {@link #targetWeather}（原版随机自然时长）。
   */
  public boolean executeConvertWeather() {
    if (!(this.level instanceof ServerLevel serverLevel)) {
      return false;
    }
    ServerLevel weatherLevel = resolveWeatherLevel(serverLevel);
    WeatherTarget current = WeatherTarget.ofLevel(weatherLevel);
    if (current == this.targetWeather) {
      setStatusWithFeedback(STATUS_SAME_WEATHER);
      return false;
    }
    long cost = computeEffectiveEnergyCost();
    if (this.energyStorage.getEnergyStoredLong() < cost) {
      setStatusWithFeedback(STATUS_NO_ENERGY);
      return false;
    }
    this.energyStorage.consumeEnergy(cost);

    switch (this.targetWeather) {
      case CLEAR -> {
        int clearTicks = ServerLevel.RAIN_DELAY.sample(
          weatherLevel.getRandom()
        );
        weatherLevel.setWeatherParameters(clearTicks, 0, false, false);
      }
      case RAIN -> {
        int rainTicks = ServerLevel.RAIN_DURATION.sample(
          weatherLevel.getRandom()
        );
        weatherLevel.setWeatherParameters(0, rainTicks, true, false);
      }
      case THUNDER -> {
        int thunderTicks = ServerLevel.THUNDER_DURATION.sample(
          weatherLevel.getRandom()
        );
        weatherLevel.setWeatherParameters(0, thunderTicks, true, true);
      }
    }

    float pitch = switch (this.targetWeather) {
      case CLEAR -> 1.25F;
      case RAIN -> 0.95F;
      case THUNDER -> 0.72F;
    };
    serverLevel.playSound(
      null,
      this.worldPosition,
      SoundEvents.AMETHYST_BLOCK_CHIME,
      SoundSource.BLOCKS,
      0.85F,
      pitch
    );
    setStatusWithFeedback(STATUS_SUCCESS);
    return true;
  }

  private static ServerLevel resolveWeatherLevel(ServerLevel serverLevel) {
    if (
      serverLevel.getServer() != null &&
      serverLevel.getServer().overworld() != null
    ) {
      return serverLevel.getServer().overworld();
    }
    return serverLevel;
  }

  private void setStatusWithFeedback(int code) {
    this.statusCode = code;
    this.statusTimer = STATUS_FEEDBACK_TICKS;
    setChanged();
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

  // ---- 状态与配置访问 ----

  public long getEnergyStoredLong() {
    return this.energyStorage.getEnergyStoredLong();
  }

  public long getEnergyCapacityLong() {
    return this.energyStorage.getCapacityLong();
  }

  public void setEnergyStored(long amount) {
    this.energyStorage.setEnergyStored(amount);
  }

  public WeatherTarget getTargetWeather() {
    return this.targetWeather;
  }

  public void setTargetWeather(WeatherTarget target) {
    if (target != null && this.targetWeather != target) {
      this.targetWeather = target;
      setChanged();
    }
  }

  public WeatherTarget getCurrentWorldWeather() {
    if (this.level instanceof ServerLevel serverLevel) {
      return WeatherTarget.ofLevel(resolveWeatherLevel(serverLevel));
    }
    return WeatherTarget.ofLevel(this.level);
  }

  public RedstoneControlMode getRedstoneMode() {
    return this.redstoneMode;
  }

  public void setRedstoneMode(RedstoneControlMode mode) {
    if (mode != null && this.redstoneMode != mode) {
      this.redstoneMode = mode;
      if (this.level instanceof ServerLevel serverLevel) {
        this.lastRedstonePowered = serverLevel.hasNeighborSignal(
          this.worldPosition
        );
        this.redstoneInitialized = true;
      }
      setChanged();
    }
  }

  public int getStatusCode() {
    return this.statusCode;
  }

  public boolean hasPreservedData() {
    return (
      this.energyStorage.getEnergyStoredLong() > 0L ||
      !isEmpty() ||
      this.targetWeather != WeatherTarget.CLEAR ||
      this.redstoneMode != RedstoneControlMode.IGNORE ||
      this.upgrades.hasNonDefaultState() ||
      hasNonDefaultFaceModes()
    );
  }

  // ---- MachineUpgradeConfigurable ----

  @Override
  public MachineUpgradeHolder getUpgradeHolder() {
    return this.upgrades;
  }

  // ---- 能力视图 ----

  public @Nullable IEnergyStorage getEnergyStorageForSide(
    @Nullable Direction side
  ) {
    return this.faceModes.getStorageForSide(side);
  }

  // ---- EnergyFaceConfigurable（全部 6 面能量输入 / 阻断） ----

  @Override
  public Direction getFacing() {
    BlockState state = getBlockState();
    return state.hasProperty(WeatherConverterBlock.FACING)
      ? state.getValue(WeatherConverterBlock.FACING)
      : Direction.NORTH;
  }

  @Override
  public EnergyFaceMode getRelativeFaceMode(EnergyRelativeFace face) {
    return this.faceModes.get(face);
  }

  @Override
  public void setRelativeFaceMode(
    EnergyRelativeFace face,
    EnergyFaceMode mode
  ) {
    this.faceModes.set(face, mode);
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
  public boolean hasNonDefaultFaceModes() {
    for (EnergyRelativeFace face : EnergyRelativeFace.values()) {
      if (getRelativeFaceMode(face) != EnergyFaceMode.INPUT) {
        return true;
      }
    }
    return false;
  }

  // ---- Container ----

  @Override
  public int getContainerSize() {
    return SLOT_COUNT;
  }

  @Override
  public boolean isEmpty() {
    return this.inventory.getStackInSlot(SLOT_DISCHARGE).isEmpty();
  }

  @Override
  public ItemStack getItem(int slot) {
    return slot == SLOT_DISCHARGE
      ? this.inventory.getStackInSlot(SLOT_DISCHARGE)
      : ItemStack.EMPTY;
  }

  @Override
  public ItemStack removeItem(int slot, int amount) {
    if (slot != SLOT_DISCHARGE || amount <= 0) {
      return ItemStack.EMPTY;
    }
    ItemStack stack = this.inventory.getStackInSlot(SLOT_DISCHARGE);
    if (stack.isEmpty()) {
      return ItemStack.EMPTY;
    }
    ItemStack split = stack.split(amount);
    this.inventory.setStackInSlot(SLOT_DISCHARGE, stack);
    return split;
  }

  @Override
  public ItemStack removeItemNoUpdate(int slot) {
    if (slot != SLOT_DISCHARGE) {
      return ItemStack.EMPTY;
    }
    ItemStack stack = this.inventory.getStackInSlot(SLOT_DISCHARGE);
    this.inventory.setStackInSlot(SLOT_DISCHARGE, ItemStack.EMPTY);
    return stack;
  }

  @Override
  public void setItem(int slot, ItemStack stack) {
    if (slot == SLOT_DISCHARGE) {
      this.inventory.setStackInSlot(SLOT_DISCHARGE, stack);
    }
  }

  @Override
  public boolean stillValid(Player player) {
    return Container.stillValidBlockEntity(this, player);
  }

  @Override
  public void clearContent() {
    this.inventory.setStackInSlot(SLOT_DISCHARGE, ItemStack.EMPTY);
  }

  // ---- MenuProvider ----

  @Override
  public Component getDisplayName() {
    return Component.translatable("block.coraconic.weather_converter");
  }

  @Override
  public AbstractContainerMenu createMenu(
    int containerId,
    Inventory playerInventory,
    Player player
  ) {
    return new WeatherConverterMenu(containerId, playerInventory, this);
  }

  // ---- NBT ----

  @Override
  protected void saveAdditional(
    CompoundTag tag,
    HolderLookup.Provider registries
  ) {
    super.saveAdditional(tag, registries);
    tag.putLong("energy", this.energyStorage.getEnergyStoredLong());
    tag.put("inventory", this.inventory.serializeNBT(registries));
    tag.putString("target_weather", this.targetWeather.name());
    tag.putString("redstone_mode", this.redstoneMode.name());
    tag.putBoolean("last_redstone_powered", this.lastRedstonePowered);
    this.faceModes.save(tag);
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
    if (tag.contains("inventory")) {
      this.inventory.deserializeNBT(registries, tag.getCompound("inventory"));
    }
    if (tag.contains("target_weather")) {
      try {
        this.targetWeather = WeatherTarget.valueOf(
          tag.getString("target_weather")
        );
      } catch (IllegalArgumentException ignored) {
        this.targetWeather = WeatherTarget.CLEAR;
      }
    } else {
      this.targetWeather = WeatherTarget.CLEAR;
    }
    if (tag.contains("redstone_mode")) {
      try {
        this.redstoneMode = RedstoneControlMode.valueOf(
          tag.getString("redstone_mode")
        );
      } catch (IllegalArgumentException ignored) {
        this.redstoneMode = RedstoneControlMode.IGNORE;
      }
    }
    if (tag.contains("last_redstone_powered")) {
      this.lastRedstonePowered = tag.getBoolean("last_redstone_powered");
      this.redstoneInitialized = true;
    } else {
      this.lastRedstonePowered = false;
      this.redstoneInitialized = false;
    }
    this.faceModes.load(tag);
  }
}
