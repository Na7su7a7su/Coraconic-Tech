/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.menu;

import aestastel.coraconic.common.blockentity.WeatherConverterBlockEntity;
import aestastel.coraconic.common.blockentity.WeatherConverterBlockEntity.WeatherTarget;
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
 * 气象转换器容器菜单：管理能量输入物品槽、能量/目标天气/实时世界天气/红石模式同步、
 * 6 面能量输入配置与储能/能耗升级插件面板。
 */
public class WeatherConverterMenu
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
  private static final int DATA_TARGET_WEATHER = 2;
  private static final int DATA_CURRENT_WEATHER = 3;
  private static final int DATA_REDSTONE_MODE = 4;
  private static final int DATA_STATUS = 5;
  private static final int DATA_FACE_START = 6;
  private static final int DATA_UPGRADE_START =
    DATA_FACE_START + FACE_MODE_COUNT;
  private static final int DATA_COUNT =
    DATA_UPGRADE_START + MachineUpgradeMenu.UPGRADE_DATA_COUNT;

  private final @Nullable WeatherConverterBlockEntity blockEntity;
  private final BlockPos blockPos;
  private final boolean clientSide;
  private final Container container;
  private final ContainerData data;
  private final EnergyFaceMenuHelper faceMenuHelper;
  private final MachineUpgradeMenuHelper upgradeMenuHelper;

  private int syncedEnergyLow;
  private int syncedEnergyHigh;
  private int syncedTargetWeather;
  private int syncedCurrentWeather;
  private int syncedRedstoneMode;
  private int syncedStatus;

  public static WeatherConverterMenu fromNetwork(
    int containerId,
    Inventory playerInventory,
    FriendlyByteBuf buf
  ) {
    BlockPos pos = buf.readBlockPos();
    WeatherConverterBlockEntity be =
      playerInventory.player.level().getBlockEntity(pos)
        instanceof WeatherConverterBlockEntity converter
        ? converter
        : null;
    return new WeatherConverterMenu(containerId, playerInventory, be, pos);
  }

  public WeatherConverterMenu(
    int containerId,
    Inventory playerInventory,
    WeatherConverterBlockEntity blockEntity
  ) {
    this(containerId, playerInventory, blockEntity, blockEntity.getBlockPos());
  }

  private WeatherConverterMenu(
    int containerId,
    Inventory playerInventory,
    @Nullable WeatherConverterBlockEntity blockEntity,
    BlockPos blockPos
  ) {
    super(ModMenuType.WEATHER_CONVERTER.get(), containerId);
    this.blockEntity = blockEntity;
    this.blockPos = blockPos;
    this.clientSide = playerInventory.player.level().isClientSide;
    this.container =
      blockEntity != null
        ? blockEntity
        : new SimpleContainer(WeatherConverterBlockEntity.SLOT_COUNT);
    this.faceMenuHelper = new EnergyFaceMenuHelper(
      blockEntity,
      EnergyFaceMode.INPUT
    );
    this.upgradeMenuHelper = new MachineUpgradeMenuHelper(blockEntity);

    if (blockEntity != null) {
      long initialEnergy = blockEntity.getEnergyStoredLong();
      this.syncedEnergyLow = (int) (initialEnergy & 0xFFFFL);
      this.syncedEnergyHigh = (int) ((initialEnergy >>> 16) & 0xFFFFL);
      this.syncedTargetWeather = blockEntity.getTargetWeather().ordinal();
      this.syncedCurrentWeather = blockEntity.getCurrentWorldWeather().ordinal();
      this.syncedRedstoneMode = blockEntity.getRedstoneMode().ordinal();
      this.syncedStatus = blockEntity.getStatusCode();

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
            case DATA_TARGET_WEATHER -> clientSide
              ? syncedTargetWeather
              : blockEntity.getTargetWeather().ordinal();
            case DATA_CURRENT_WEATHER -> clientSide
              ? syncedCurrentWeather
              : blockEntity.getCurrentWorldWeather().ordinal();
            case DATA_REDSTONE_MODE -> clientSide
              ? syncedRedstoneMode
              : blockEntity.getRedstoneMode().ordinal();
            case DATA_STATUS -> clientSide
              ? syncedStatus
              : blockEntity.getStatusCode();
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
            case DATA_TARGET_WEATHER -> syncedTargetWeather = value;
            case DATA_CURRENT_WEATHER -> syncedCurrentWeather = value;
            case DATA_REDSTONE_MODE -> syncedRedstoneMode = value;
            case DATA_STATUS -> syncedStatus = value;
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
        WeatherConverterBlockEntity.SLOT_DISCHARGE,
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
      WeatherConverterBlockEntity.BASE_ENERGY_CAPACITY,
      getUpgradeCount(MachineUpgradeType.ENERGY_STORAGE)
    );
  }

  public long getEffectiveConvertCost() {
    return WeatherConverterBlockEntity.computeEnergyCost(
      getUpgradeCount(MachineUpgradeType.ENERGY_CONSUMPTION)
    );
  }

  public WeatherTarget getTargetWeather() {
    return WeatherTarget.fromOrdinal(this.data.get(DATA_TARGET_WEATHER));
  }

  public WeatherTarget getCurrentWorldWeather() {
    return WeatherTarget.fromOrdinal(this.data.get(DATA_CURRENT_WEATHER));
  }

  public RedstoneControlMode getRedstoneMode() {
    RedstoneControlMode[] values = RedstoneControlMode.values();
    return values[
      Math.floorMod(this.data.get(DATA_REDSTONE_MODE), values.length)
    ];
  }

  public int getStatusCode() {
    return this.data.get(DATA_STATUS);
  }

  // ---- EnergyFaceMenu ----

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
