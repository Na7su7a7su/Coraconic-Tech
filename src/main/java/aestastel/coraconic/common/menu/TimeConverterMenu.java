/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.menu;

import aestastel.coraconic.common.blockentity.TimeConverterBlockEntity;
import aestastel.coraconic.common.energy.EnergyFaceMode;
import aestastel.coraconic.common.energy.EnergyRelativeFace;
import aestastel.coraconic.common.machine.upgrade.MachineUpgradeTable;
import aestastel.coraconic.common.machine.upgrade.MachineUpgradeType;
import aestastel.coraconic.common.mining.active.RedstoneControlMode;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import org.jetbrains.annotations.Nullable;

/**
 * 时间转换器容器菜单：管理能量输入物品槽、能量/目标时间/红石控制/实时世界时刻同步与 6 面能量输入配置。
 */
public class TimeConverterMenu
  extends AbstractContainerMenu
  implements EnergyFaceMenu, MachineUpgradeMenu
{

  public static final int SLOT_DISCHARGE_IDX = 0;
  public static final int MACHINE_SLOT_COUNT = 1;

  public static final int DISCHARGE_X = 12;
  public static final int DISCHARGE_Y = 78;
  public static final int PLAYER_INV_X = 25;
  public static final int PLAYER_INV_Y = 122;
  public static final int HOTBAR_Y = 180;

  private static final int DATA_ENERGY_LOW = 0;
  private static final int DATA_ENERGY_HIGH = 1;
  private static final int DATA_TARGET_TIME = 2;
  private static final int DATA_REDSTONE_MODE = 3;
  private static final int DATA_REDSTONE_ACTION = 4;
  private static final int DATA_STATUS = 5;
  private static final int DATA_DAY_TIME_OF_DAY = 6;
  private static final int DATA_DAY_COUNT_LOW = 7;
  private static final int DATA_DAY_COUNT_HIGH = 8;
  private static final int DATA_FACE_START = 9;
  private static final int DATA_UPGRADE_START =
    DATA_FACE_START + FACE_MODE_COUNT;
  private static final int DATA_COUNT =
    DATA_UPGRADE_START + MachineUpgradeMenu.UPGRADE_DATA_COUNT;

  private final @Nullable TimeConverterBlockEntity blockEntity;
  private final BlockPos blockPos;
  private final boolean clientSide;
  private final Container container;
  private final ContainerData data;
  private final EnergyFaceMenuHelper faceMenuHelper;
  private final MachineUpgradeMenuHelper upgradeMenuHelper;

  private int syncedEnergyLow;
  private int syncedEnergyHigh;
  private int syncedTargetTime = TimeConverterBlockEntity.PRESET_DAY;
  private int syncedRedstoneMode;
  private int syncedRedstoneAction;
  private int syncedStatus;
  private int syncedTimeOfDay;
  private int syncedDayCountLow;
  private int syncedDayCountHigh;

  public static TimeConverterMenu fromNetwork(
    int containerId,
    Inventory playerInventory,
    FriendlyByteBuf buf
  ) {
    BlockPos pos = buf.readBlockPos();
    TimeConverterBlockEntity be =
      playerInventory.player.level().getBlockEntity(pos)
        instanceof TimeConverterBlockEntity converter
        ? converter
        : null;
    return new TimeConverterMenu(containerId, playerInventory, be, pos);
  }

  public TimeConverterMenu(
    int containerId,
    Inventory playerInventory,
    TimeConverterBlockEntity blockEntity
  ) {
    this(containerId, playerInventory, blockEntity, blockEntity.getBlockPos());
  }

  private TimeConverterMenu(
    int containerId,
    Inventory playerInventory,
    @Nullable TimeConverterBlockEntity blockEntity,
    BlockPos blockPos
  ) {
    super(ModMenuType.TIME_CONVERTER.get(), containerId);
    this.blockEntity = blockEntity;
    this.blockPos = blockPos;
    this.clientSide = playerInventory.player.level().isClientSide;
    this.container =
      blockEntity != null
        ? blockEntity
        : new SimpleContainer(TimeConverterBlockEntity.SLOT_COUNT);
    this.faceMenuHelper = new EnergyFaceMenuHelper(
      blockEntity,
      EnergyFaceMode.INPUT
    );
    this.upgradeMenuHelper = new MachineUpgradeMenuHelper(blockEntity);

    if (blockEntity != null) {
      long initialEnergy = blockEntity.getEnergyStoredLong();
      this.syncedEnergyLow = (int) (initialEnergy & 0xFFFFL);
      this.syncedEnergyHigh = (int) ((initialEnergy >>> 16) & 0xFFFFL);
      this.syncedTargetTime = blockEntity.getTargetTime();
      this.syncedRedstoneMode = blockEntity.getRedstoneMode().ordinal();
      this.syncedRedstoneAction = blockEntity.getRedstoneAction().ordinal();
      this.syncedStatus = blockEntity.getStatusCode();
      long initialDayTime = blockEntity.getCurrentDayTime();
      this.syncedTimeOfDay = (int) Math.floorMod(
        initialDayTime,
        TimeConverterBlockEntity.TICKS_PER_DAY
      );
      long initialDayCount = Math.floorDiv(
        initialDayTime,
        TimeConverterBlockEntity.TICKS_PER_DAY
      );
      this.syncedDayCountLow = (int) (initialDayCount & 0xFFFFL);
      this.syncedDayCountHigh = (int) ((initialDayCount >>> 16) & 0xFFFFL);

      this.data = new ContainerData() {
        @Override
        public int get(int index) {
          if (index >= DATA_FACE_START && index < DATA_UPGRADE_START) {
            return faceMenuHelper.getData(
              index - DATA_FACE_START,
              clientSide,
              blockEntity
            );
          }
          if (index >= DATA_UPGRADE_START && index < DATA_COUNT) {
            return upgradeMenuHelper.getData(
              index - DATA_UPGRADE_START,
              clientSide,
              blockEntity
            );
          }
          return switch (index) {
            case DATA_ENERGY_LOW -> clientSide
              ? syncedEnergyLow
              : (int) (blockEntity.getEnergyStoredLong() & 0xFFFFL);
            case DATA_ENERGY_HIGH -> clientSide
              ? syncedEnergyHigh
              : (int) ((blockEntity.getEnergyStoredLong() >>> 16) & 0xFFFFL);
            case DATA_TARGET_TIME -> clientSide
              ? syncedTargetTime
              : blockEntity.getTargetTime();
            case DATA_REDSTONE_MODE -> clientSide
              ? syncedRedstoneMode
              : blockEntity.getRedstoneMode().ordinal();
            case DATA_REDSTONE_ACTION -> clientSide
              ? syncedRedstoneAction
              : blockEntity.getRedstoneAction().ordinal();
            case DATA_STATUS -> clientSide
              ? syncedStatus
              : blockEntity.getStatusCode();
            case DATA_DAY_TIME_OF_DAY -> clientSide
              ? syncedTimeOfDay
              : (int) Math.floorMod(
                  blockEntity.getCurrentDayTime(),
                  TimeConverterBlockEntity.TICKS_PER_DAY
                );
            case DATA_DAY_COUNT_LOW -> clientSide
              ? syncedDayCountLow
              : (int) (Math.floorDiv(
                  blockEntity.getCurrentDayTime(),
                  TimeConverterBlockEntity.TICKS_PER_DAY
                ) &
                0xFFFFL);
            case DATA_DAY_COUNT_HIGH -> clientSide
              ? syncedDayCountHigh
              : (int) ((Math.floorDiv(
                  blockEntity.getCurrentDayTime(),
                  TimeConverterBlockEntity.TICKS_PER_DAY
                ) >>>
                  16) &
                0xFFFFL);
            default -> 0;
          };
        }

        @Override
        public void set(int index, int value) {
          if (index >= DATA_FACE_START && index < DATA_UPGRADE_START) {
            faceMenuHelper.setData(index - DATA_FACE_START, value);
            return;
          }
          if (index >= DATA_UPGRADE_START && index < DATA_COUNT) {
            upgradeMenuHelper.setData(index - DATA_UPGRADE_START, value);
            return;
          }
          switch (index) {
            case DATA_ENERGY_LOW -> syncedEnergyLow = value & 0xFFFF;
            case DATA_ENERGY_HIGH -> syncedEnergyHigh = value & 0xFFFF;
            case DATA_TARGET_TIME -> syncedTargetTime =
              TimeConverterBlockEntity.clampTargetTime(value);
            case DATA_REDSTONE_MODE -> syncedRedstoneMode = value;
            case DATA_REDSTONE_ACTION -> syncedRedstoneAction = value;
            case DATA_STATUS -> syncedStatus = value;
            case DATA_DAY_TIME_OF_DAY -> syncedTimeOfDay = value & 0xFFFF;
            case DATA_DAY_COUNT_LOW -> syncedDayCountLow = value & 0xFFFF;
            case DATA_DAY_COUNT_HIGH -> syncedDayCountHigh = value & 0xFFFF;
            default -> {}
          }
        }

        @Override
        public int getCount() {
          return DATA_COUNT;
        }
      };
    } else {
      this.data = new SimpleContainerData(DATA_COUNT);
    }
    addDataSlots(this.data);

    // 0: 能量输入物品槽（电池放电）
    addSlot(
      new Slot(
        this.container,
        TimeConverterBlockEntity.SLOT_DISCHARGE,
        DISCHARGE_X,
        DISCHARGE_Y
      ) {
        @Override
        public boolean mayPlace(ItemStack stack) {
          IEnergyStorage itemEnergy = stack.getCapability(
            Capabilities.EnergyStorage.ITEM
          );
          return itemEnergy != null && itemEnergy.canExtract();
        }
      }
    );

    // 玩家背包（3×9）
    for (int row = 0; row < 3; row++) {
      for (int col = 0; col < 9; col++) {
        addSlot(
          new Slot(
            playerInventory,
            col + row * 9 + 9,
            PLAYER_INV_X + col * 18,
            PLAYER_INV_Y + row * 18
          )
        );
      }
    }

    // 玩家快捷栏
    for (int col = 0; col < 9; col++) {
      addSlot(
        new Slot(playerInventory, col, PLAYER_INV_X + col * 18, HOTBAR_Y)
      );
    }

    // 悬浮插件窗口槽位
    this.upgradeMenuHelper.addSlots(this::addSlot);
  }

  public BlockPos getBlockPos() {
    return this.blockPos;
  }

  public long getEnergy() {
    long low = this.data.get(DATA_ENERGY_LOW) & 0xFFFFL;
    long high = this.data.get(DATA_ENERGY_HIGH) & 0xFFFFL;
    return (high << 16) | low;
  }

  public long getEnergyCapacity() {
    return MachineUpgradeTable.effectiveEnergyCapacity(
      TimeConverterBlockEntity.ENERGY_CAPACITY,
      getUpgradeCount(MachineUpgradeType.ENERGY_STORAGE)
    );
  }

  public long getEffectiveEnergyCost(long shiftTicks) {
    return TimeConverterBlockEntity.computeEnergyCost(
      shiftTicks,
      getUpgradeCount(MachineUpgradeType.ENERGY_CONSUMPTION)
    );
  }

  public double getEffectiveEnergyPerShiftTick() {
    return (
      TimeConverterBlockEntity.ENERGY_PER_SHIFT_TICK *
      MachineUpgradeTable.multiplier(
        MachineUpgradeType.ENERGY_CONSUMPTION,
        getUpgradeCount(MachineUpgradeType.ENERGY_CONSUMPTION)
      )
    );
  }

  public int getTargetTime() {
    return TimeConverterBlockEntity.clampTargetTime(
      this.data.get(DATA_TARGET_TIME)
    );
  }

  public RedstoneControlMode getRedstoneMode() {
    RedstoneControlMode[] values = RedstoneControlMode.values();
    return values[Math.floorMod(this.data.get(DATA_REDSTONE_MODE), values.length)];
  }

  public TimeConverterBlockEntity.RedstoneAction getRedstoneAction() {
    TimeConverterBlockEntity.RedstoneAction[] values =
      TimeConverterBlockEntity.RedstoneAction.values();
    return values[
      Math.floorMod(this.data.get(DATA_REDSTONE_ACTION), values.length)
    ];
  }

  public int getStatusCode() {
    return this.data.get(DATA_STATUS);
  }

  public int getCurrentTimeOfDay() {
    return Math.floorMod(
      this.data.get(DATA_DAY_TIME_OF_DAY),
      (int) TimeConverterBlockEntity.TICKS_PER_DAY
    );
  }

  public long getCurrentDayCount() {
    long low = this.data.get(DATA_DAY_COUNT_LOW) & 0xFFFFL;
    long high = this.data.get(DATA_DAY_COUNT_HIGH) & 0xFFFFL;
    return (high << 16) | low;
  }

  public long getCurrentFullDayTime() {
    return (
      getCurrentDayCount() * TimeConverterBlockEntity.TICKS_PER_DAY +
      getCurrentTimeOfDay()
    );
  }

  @Override
  public EnergyFaceMode getFaceMode(EnergyRelativeFace face) {
    return this.faceMenuHelper.getFaceMode(this.data, DATA_FACE_START, face);
  }

  // ---- MachineUpgradeMenu ----

  @Override
  public int getUpgradeCount(MachineUpgradeType type) {
    return this.upgradeMenuHelper.getUpgradeCount(
      this.data,
      DATA_UPGRADE_START,
      type
    );
  }

  @Override
  public boolean supportsUpgrade(MachineUpgradeType type) {
    return this.upgradeMenuHelper.supportsUpgrade(
      this.data,
      DATA_UPGRADE_START,
      type
    );
  }

  @Override
  public void setUpgradePopupVisible(boolean visible) {
    this.upgradeMenuHelper.setPopupVisible(visible);
  }

  @Override
  public void setUpgradePopupPosition(int panelRelX, int panelRelY) {
    this.upgradeMenuHelper.setPopupPosition(this, panelRelX, panelRelY);
  }

  @Override
  public Slot getUpgradeInstallSlot() {
    return this.upgradeMenuHelper.getInstallSlot();
  }

  @Override
  public Slot getUpgradeExtractSlot() {
    return this.upgradeMenuHelper.getExtractSlot();
  }

  @Override
  public boolean clickMenuButton(Player player, int id) {
    if (
      this.faceMenuHelper.handleButtonClick(
        player,
        id,
        this.blockEntity,
        this.blockPos,
        stillValid(player),
        this::broadcastChanges
      )
    ) {
      return true;
    }
    if (
      this.upgradeMenuHelper.handleExtractButtonClick(
        player,
        id,
        this.blockEntity,
        this.blockPos,
        stillValid(player),
        this::broadcastChanges
      )
    ) {
      return true;
    }
    return super.clickMenuButton(player, id);
  }

  @Override
  public boolean stillValid(Player player) {
    return this.container.stillValid(player);
  }

  @Override
  public ItemStack quickMoveStack(Player player, int index) {
    Slot slot = this.slots.get(index);
    if (!slot.hasItem()) {
      return ItemStack.EMPTY;
    }
    ItemStack stack = slot.getItem();
    ItemStack copy = stack.copy();

    int playerStart = MACHINE_SLOT_COUNT;
    int playerEnd = playerStart + 36;

    if (index >= playerEnd) {
      if (!moveItemStackTo(stack, playerStart, playerEnd, true)) {
        return ItemStack.EMPTY;
      }
      if (stack.isEmpty()) {
        slot.set(ItemStack.EMPTY);
      } else {
        slot.setChanged();
      }
      return copy;
    }

    if (index < MACHINE_SLOT_COUNT) {
      if (!moveItemStackTo(stack, playerStart, playerEnd, true)) {
        return ItemStack.EMPTY;
      }
    } else if (this.upgradeMenuHelper.isQuickInstallCandidate(stack)) {
      if (
        !this.upgradeMenuHelper.tryQuickInstallFromPlayer(
          player,
          stack,
          this.blockEntity,
          this::broadcastChanges
        )
      ) {
        return ItemStack.EMPTY;
      }
    } else {
      IEnergyStorage itemEnergy = stack.getCapability(
        Capabilities.EnergyStorage.ITEM
      );
      if (itemEnergy == null || !itemEnergy.canExtract()) {
        return ItemStack.EMPTY;
      }
      if (
        !moveItemStackTo(
          stack,
          SLOT_DISCHARGE_IDX,
          SLOT_DISCHARGE_IDX + 1,
          false
        )
      ) {
        return ItemStack.EMPTY;
      }
    }

    if (stack.isEmpty()) {
      slot.set(ItemStack.EMPTY);
    } else {
      slot.setChanged();
    }
    return copy;
  }
}
