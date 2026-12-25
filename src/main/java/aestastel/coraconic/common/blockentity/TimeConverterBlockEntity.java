/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.blockentity;

import aestastel.coraconic.common.block.TimeConverterBlock;
import aestastel.coraconic.common.energy.EnergyFaceConfigurable;
import aestastel.coraconic.common.energy.EnergyFaceMode;
import aestastel.coraconic.common.energy.EnergyFaceModeHolder;
import aestastel.coraconic.common.energy.EnergyRelativeFace;
import aestastel.coraconic.common.energy.ModEnergyStorage;
import aestastel.coraconic.common.machine.upgrade.MachineUpgradeConfigurable;
import aestastel.coraconic.common.machine.upgrade.MachineUpgradeHolder;
import aestastel.coraconic.common.machine.upgrade.MachineUpgradeTable;
import aestastel.coraconic.common.machine.upgrade.MachineUpgradeType;
import aestastel.coraconic.common.menu.TimeConverterMenu;
import aestastel.coraconic.common.mining.active.RedstoneControlMode;
import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetTimePacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

/**
 * 时间转换器方块实体：
 * <ul>
 *   <li>1,000,000 FE 能量缓存（20,000 FE/t 最大输入）与 1 个能量输入物品槽</li>
 *   <li>仅向前推进世界时间至任意 0~24000 时刻（不倒退天数），或直接跳过一整天（+24,000 ticks）</li>
 *   <li>按实际推进刻数耗能：10 FE/tick（跳过一整天 240,000 FE）</li>
 *   <li>支持 6 面能量输入配置与红石脉冲控制（忽略 / 高电平上升沿 / 低电平下降沿）</li>
 * </ul>
 */
public class TimeConverterBlockEntity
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

  public static final long TICKS_PER_DAY = 24_000L;
  public static final int MIN_TARGET_TIME = 0;
  public static final int MAX_TARGET_TIME = 24_000;

  public static final int PRESET_DAY = 1_000;
  public static final int PRESET_NOON = 6_000;
  public static final int PRESET_EVENING = 12_000;
  public static final int PRESET_NIGHT = 13_000;
  public static final int PRESET_MIDNIGHT = 18_000;

  public static final long ENERGY_CAPACITY = 1_000_000L;
  public static final long MAX_ENERGY_INPUT = 20_000L;
  public static final long ENERGY_PER_SHIFT_TICK = 10L;

  public static final int STATUS_READY = 0;
  public static final int STATUS_SUCCESS = 1;
  public static final int STATUS_NO_ENERGY = 2;
  public static final int STATUS_SAME_TIME = 3;

  private static final int STATUS_FEEDBACK_TICKS = 60;

  /** 红石脉冲触发时执行的动作类型。 */
  public enum RedstoneAction {
    TARGET_TIME,
    SKIP_DAY;

    public RedstoneAction next() {
      return this == TARGET_TIME ? SKIP_DAY : TARGET_TIME;
    }
  }

  private final ModEnergyStorage energyStorage;
  private final EnergyFaceModeHolder faceModes;
  private final MachineUpgradeHolder upgrades;

  private int targetTime = PRESET_DAY;
  private RedstoneControlMode redstoneMode = RedstoneControlMode.IGNORE;
  private RedstoneAction redstoneAction = RedstoneAction.TARGET_TIME;
  private boolean lastRedstonePowered = false;
  private boolean redstoneInitialized = false;

  private int statusCode = STATUS_READY;
  private int statusTimer = 0;

  private final ItemStackHandler inventory = new ItemStackHandler(SLOT_COUNT) {
    @Override
    protected void onContentsChanged(int slot) {
      TimeConverterBlockEntity.this.setChanged();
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

  public TimeConverterBlockEntity(
    BlockEntityType<?> type,
    BlockPos pos,
    BlockState state
  ) {
    super(type, pos, state);
    this.energyStorage = new ModEnergyStorage(
      ENERGY_CAPACITY,
      MAX_ENERGY_INPUT,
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
      MachineUpgradeTable.effectiveEnergyCapacity(ENERGY_CAPACITY, storageCount)
    );
    this.energyStorage.setMaxReceive(
      MachineUpgradeTable.effectiveEnergyCapacity(
        MAX_ENERGY_INPUT,
        storageCount
      )
    );
  }

  @Override
  public void onLoad() {
    super.onLoad();
    syncEnergyUpgrades();
  }

  /**
   * 计算从当前世界时间向前推进到目标时刻所需的刻数（不倒退天数）。
   *
   * <p>目标为 24000 时固定推进至次日 0 刻（跨度 1..24000）；目标为 0..23999 时，
   * 若已处于该时刻返回 0，若目标小于当前时刻则推进到次日对应时刻。
   */
  public static long computeForwardShift(long currentDayTime, int targetTime) {
    int clamped = clampTargetTime(targetTime);
    long currentOfDay = Math.floorMod(currentDayTime, TICKS_PER_DAY);
    if (clamped == MAX_TARGET_TIME) {
      return TICKS_PER_DAY - currentOfDay;
    }
    long delta = clamped - currentOfDay;
    if (delta < 0L) {
      delta += TICKS_PER_DAY;
    }
    return delta;
  }

  public static long computeEnergyCost(long shiftTicks) {
    return Math.max(0L, shiftTicks) * ENERGY_PER_SHIFT_TICK;
  }

  public static long computeEnergyCost(
    long shiftTicks,
    int consumptionUpgrades
  ) {
    long base = computeEnergyCost(shiftTicks);
    if (base <= 0L) {
      return 0L;
    }
    return MachineUpgradeTable.effectiveEnergyCost(base, consumptionUpgrades);
  }

  public long computeEffectiveEnergyCost(long shiftTicks) {
    return computeEnergyCost(
      shiftTicks,
      this.upgrades.getCount(MachineUpgradeType.ENERGY_CONSUMPTION)
    );
  }

  public static int clampTargetTime(int value) {
    return Math.max(MIN_TARGET_TIME, Math.min(MAX_TARGET_TIME, value));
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
        triggerConfiguredRedstoneAction();
      }
      setChanged();
    }
  }

  private void triggerConfiguredRedstoneAction() {
    if (this.redstoneAction == RedstoneAction.SKIP_DAY) {
      executeSkipDay();
    } else {
      executeConvertToTargetTime();
    }
  }

  /**
   * 立即消耗能量并将世界时间向前推进至当前设定的 {@link #targetTime}。
   */
  public boolean executeConvertToTargetTime() {
    if (!(this.level instanceof ServerLevel serverLevel)) {
      return false;
    }
    long currentDayTime = serverLevel.getDayTime();
    long shiftTicks = computeForwardShift(currentDayTime, this.targetTime);
    if (shiftTicks <= 0L) {
      setStatusWithFeedback(STATUS_SAME_TIME);
      return false;
    }
    return applyTimeShift(serverLevel, currentDayTime, shiftTicks);
  }

  /**
   * 立即消耗能量并向前跳过一整天（+24,000 ticks）。
   */
  public boolean executeSkipDay() {
    if (!(this.level instanceof ServerLevel serverLevel)) {
      return false;
    }
    return applyTimeShift(
      serverLevel,
      serverLevel.getDayTime(),
      TICKS_PER_DAY
    );
  }

  private boolean applyTimeShift(
    ServerLevel serverLevel,
    long currentDayTime,
    long shiftTicks
  ) {
    long cost = computeEffectiveEnergyCost(shiftTicks);
    if (this.energyStorage.getEnergyStoredLong() < cost) {
      setStatusWithFeedback(STATUS_NO_ENERGY);
      return false;
    }
    this.energyStorage.consumeEnergy(cost);
    long newDayTime = currentDayTime + shiftTicks;
    if (serverLevel.getServer() != null) {
      for (ServerLevel lvl : serverLevel.getServer().getAllLevels()) {
        lvl.setDayTime(newDayTime);
        ClientboundSetTimePacket pkt = new ClientboundSetTimePacket(
          lvl.getGameTime(),
          lvl.getDayTime(),
          lvl.getGameRules().getBoolean(GameRules.RULE_DAYLIGHT)
        );
        for (ServerPlayer player : lvl.players()) {
          player.connection.send(pkt);
        }
      }
    } else {
      serverLevel.setDayTime(newDayTime);
    }

    serverLevel.playSound(
      null,
      this.worldPosition,
      SoundEvents.AMETHYST_BLOCK_CHIME,
      SoundSource.BLOCKS,
      0.85F,
      1.15F
    );
    setStatusWithFeedback(STATUS_SUCCESS);
    return true;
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

  public int getTargetTime() {
    return this.targetTime;
  }

  public void setTargetTime(int targetTime) {
    int clamped = clampTargetTime(targetTime);
    if (this.targetTime != clamped) {
      this.targetTime = clamped;
      setChanged();
    }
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

  public RedstoneAction getRedstoneAction() {
    return this.redstoneAction;
  }

  public void setRedstoneAction(RedstoneAction action) {
    if (action != null && this.redstoneAction != action) {
      this.redstoneAction = action;
      setChanged();
    }
  }

  public int getStatusCode() {
    return this.statusCode;
  }

  public long getCurrentDayTime() {
    return this.level != null ? this.level.getDayTime() : 0L;
  }

  public boolean hasPreservedData() {
    return (
      this.energyStorage.getEnergyStoredLong() > 0L ||
      !isEmpty() ||
      this.targetTime != PRESET_DAY ||
      this.redstoneMode != RedstoneControlMode.IGNORE ||
      this.redstoneAction != RedstoneAction.TARGET_TIME ||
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
    return state.hasProperty(TimeConverterBlock.FACING)
      ? state.getValue(TimeConverterBlock.FACING)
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
    return Component.translatable("block.coraconic.time_converter");
  }

  @Override
  public AbstractContainerMenu createMenu(
    int containerId,
    Inventory playerInventory,
    Player player
  ) {
    return new TimeConverterMenu(containerId, playerInventory, this);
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
    tag.putInt("target_time", this.targetTime);
    tag.putString("redstone_mode", this.redstoneMode.name());
    tag.putString("redstone_action", this.redstoneAction.name());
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
    if (tag.contains("target_time")) {
      this.targetTime = clampTargetTime(tag.getInt("target_time"));
    } else {
      this.targetTime = PRESET_DAY;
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
    if (tag.contains("redstone_action")) {
      try {
        this.redstoneAction = RedstoneAction.valueOf(
          tag.getString("redstone_action")
        );
      } catch (IllegalArgumentException ignored) {
        this.redstoneAction = RedstoneAction.TARGET_TIME;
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
