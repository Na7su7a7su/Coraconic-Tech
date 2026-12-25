/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.menu;

import aestastel.coraconic.common.blockentity.FluidExtractionPumpBlockEntity;
import aestastel.coraconic.common.energy.EnergyFaceMode;
import aestastel.coraconic.common.energy.EnergyRelativeFace;
import aestastel.coraconic.common.energy.FaceConfigCategory;
import aestastel.coraconic.common.item.MachineUpgradeItem;
import aestastel.coraconic.common.machine.upgrade.MachineUpgradeTable;
import aestastel.coraconic.common.machine.upgrade.MachineUpgradeType;
import java.util.List;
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
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

/**
 * 流体提取泵容器菜单：管理能量输入物品槽、流体输出容器槽、能量/流体/进度同步、
 * 双分栏面配置（四面能量输入 + 顶面流体输出）与插件升级面板。
 */
public class FluidExtractionPumpMenu
  extends AbstractContainerMenu
  implements EnergyFaceMenu, MachineUpgradeMenu
{

  public static final int SLOT_DISCHARGE_IDX = 0;
  public static final int SLOT_FLUID_OUTPUT_IDX = 1;
  public static final int MACHINE_SLOT_COUNT = 2;

  public static final int DISCHARGE_X = 14;
  public static final int DISCHARGE_Y = 78;
  public static final int FLUID_OUTPUT_X = 143;
  public static final int FLUID_OUTPUT_Y = 38;
  public static final int PLAYER_INV_X = 8;
  public static final int PLAYER_INV_Y = 110;
  public static final int HOTBAR_Y = 168;

  private static final int DATA_ENERGY_LOW = 0;
  private static final int DATA_ENERGY_HIGH = 1;
  private static final int DATA_FLUID_LOW = 2;
  private static final int DATA_FLUID_HIGH = 3;
  private static final int DATA_STATUS = 4;
  private static final int DATA_ENERGY_FACE_START = 5;
  private static final int DATA_FLUID_FACE_START =
    DATA_ENERGY_FACE_START + FACE_MODE_COUNT;
  private static final int DATA_UPGRADE_START =
    DATA_FLUID_FACE_START + FACE_MODE_COUNT;
  private static final int DATA_COUNT =
    DATA_UPGRADE_START + MachineUpgradeMenu.UPGRADE_DATA_COUNT;

  private final @Nullable FluidExtractionPumpBlockEntity blockEntity;
  private final BlockPos blockPos;
  private final boolean clientSide;
  private final Container container;
  private final ContainerData data;
  private final EnergyFaceMenuHelper faceMenuHelper;
  private final MachineUpgradeMenuHelper upgradeMenuHelper;

  private int syncedEnergyLow;
  private int syncedEnergyHigh;
  private int syncedFluidLow;
  private int syncedFluidHigh;
  private int syncedStatus;

  public static FluidExtractionPumpMenu fromNetwork(
    int containerId,
    Inventory playerInventory,
    FriendlyByteBuf buf
  ) {
    BlockPos pos = buf.readBlockPos();
    FluidExtractionPumpBlockEntity be =
      playerInventory.player.level().getBlockEntity(pos)
        instanceof FluidExtractionPumpBlockEntity pump
        ? pump
        : null;
    return new FluidExtractionPumpMenu(containerId, playerInventory, be, pos);
  }

  public FluidExtractionPumpMenu(
    int containerId,
    Inventory playerInventory,
    FluidExtractionPumpBlockEntity blockEntity
  ) {
    this(containerId, playerInventory, blockEntity, blockEntity.getBlockPos());
  }

  private FluidExtractionPumpMenu(
    int containerId,
    Inventory playerInventory,
    @Nullable FluidExtractionPumpBlockEntity blockEntity,
    BlockPos blockPos
  ) {
    super(ModMenuType.FLUID_EXTRACTION_PUMP.get(), containerId);
    this.blockEntity = blockEntity;
    this.blockPos = blockPos;
    this.clientSide = playerInventory.player.level().isClientSide;
    this.container =
      blockEntity != null
        ? blockEntity
        : new SimpleContainer(FluidExtractionPumpBlockEntity.SLOT_COUNT);
    this.faceMenuHelper = new EnergyFaceMenuHelper(
      blockEntity,
      EnergyFaceMode.INPUT,
      null,
      EnergyFaceMode.BLOCKED,
      blockEntity,
      EnergyFaceMode.BLOCKED
    );
    this.upgradeMenuHelper = new MachineUpgradeMenuHelper(blockEntity);

    if (blockEntity != null) {
      long initialEnergy = blockEntity.getEnergyStoredLong();
      this.syncedEnergyLow = (int) (initialEnergy & 0xFFFFL);
      this.syncedEnergyHigh = (int) ((initialEnergy >>> 16) & 0xFFFFL);
      int initialFluid = blockEntity.getFluidAmount();
      this.syncedFluidLow = initialFluid & 0xFFFF;
      this.syncedFluidHigh = (initialFluid >>> 16) & 0xFFFF;
      this.syncedStatus = blockEntity.getStatusCode();

      this.data = new ContainerData() {
        @Override
        public int get(int index) {
          if (
            index >= DATA_ENERGY_FACE_START && index < DATA_FLUID_FACE_START
          ) {
            return faceMenuHelper.getData(
              index - DATA_ENERGY_FACE_START,
              clientSide,
              blockEntity
            );
          }
          if (index >= DATA_FLUID_FACE_START && index < DATA_UPGRADE_START) {
            return faceMenuHelper.getFluidData(
              index - DATA_FLUID_FACE_START,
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
            case DATA_FLUID_LOW -> clientSide
              ? syncedFluidLow
              : (blockEntity.getFluidAmount() & 0xFFFF);
            case DATA_FLUID_HIGH -> clientSide
              ? syncedFluidHigh
              : ((blockEntity.getFluidAmount() >>> 16) & 0xFFFF);
            case DATA_STATUS -> clientSide
              ? syncedStatus
              : blockEntity.getStatusCode();
            default -> 0;
          };
        }

        @Override
        public void set(int index, int value) {
          if (
            index >= DATA_ENERGY_FACE_START && index < DATA_FLUID_FACE_START
          ) {
            faceMenuHelper.setData(index - DATA_ENERGY_FACE_START, value);
            return;
          }
          if (index >= DATA_FLUID_FACE_START && index < DATA_UPGRADE_START) {
            faceMenuHelper.setFluidData(index - DATA_FLUID_FACE_START, value);
            return;
          }
          if (index >= DATA_UPGRADE_START && index < DATA_COUNT) {
            upgradeMenuHelper.setData(index - DATA_UPGRADE_START, value);
            return;
          }
          switch (index) {
            case DATA_ENERGY_LOW -> syncedEnergyLow = value & 0xFFFF;
            case DATA_ENERGY_HIGH -> syncedEnergyHigh = value & 0xFFFF;
            case DATA_FLUID_LOW -> syncedFluidLow = value & 0xFFFF;
            case DATA_FLUID_HIGH -> syncedFluidHigh = value & 0xFFFF;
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
        FluidExtractionPumpBlockEntity.SLOT_DISCHARGE,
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

    // 1: 流体输出物品槽（装填空桶或便携储液容器）
    addSlot(
      new Slot(
        this.container,
        FluidExtractionPumpBlockEntity.SLOT_FLUID_OUTPUT,
        FLUID_OUTPUT_X,
        FLUID_OUTPUT_Y
      ) {
        @Override
        public boolean mayPlace(ItemStack stack) {
          return stack.getCapability(Capabilities.FluidHandler.ITEM) != null;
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
      FluidExtractionPumpBlockEntity.BASE_ENERGY_CAPACITY,
      getUpgradeCount(MachineUpgradeType.ENERGY_STORAGE)
    );
  }

  public long getMaxEnergyInput() {
    return MachineUpgradeTable.effectiveEnergyCapacity(
      FluidExtractionPumpBlockEntity.BASE_MAX_ENERGY_INPUT,
      getUpgradeCount(MachineUpgradeType.ENERGY_STORAGE)
    );
  }

  public int getFluidAmount() {
    int low = this.data.get(DATA_FLUID_LOW) & 0xFFFF;
    int high = this.data.get(DATA_FLUID_HIGH) & 0xFFFF;
    return (high << 16) | low;
  }

  public int getFluidCapacity() {
    return FluidExtractionPumpBlockEntity.FLUID_CAPACITY;
  }

  public FluidStack getFluid() {
    return this.blockEntity != null
      ? this.blockEntity.getFluid()
      : FluidStack.EMPTY;
  }

  public int getStatusCode() {
    return this.data.get(DATA_STATUS);
  }

  public int getEffectiveFluidPerTick() {
    double speedMult = MachineUpgradeTable.multiplier(
      MachineUpgradeType.SPEED,
      getUpgradeCount(MachineUpgradeType.SPEED)
    );
    return Math.max(
      FluidExtractionPumpBlockEntity.BASE_FLUID_PER_TICK,
      (int) Math.round(
        FluidExtractionPumpBlockEntity.BASE_FLUID_PER_TICK * speedMult
      )
    );
  }

  public long getEffectiveEnergyPerTick() {
    double speedMult = MachineUpgradeTable.multiplier(
      MachineUpgradeType.SPEED,
      getUpgradeCount(MachineUpgradeType.SPEED)
    );
    double consumptionMult = MachineUpgradeTable.multiplier(
      MachineUpgradeType.ENERGY_CONSUMPTION,
      getUpgradeCount(MachineUpgradeType.ENERGY_CONSUMPTION)
    );
    return Math.max(
      1L,
      Math.round(
        FluidExtractionPumpBlockEntity.BASE_ENERGY_PER_TICK *
        speedMult *
        consumptionMult
      )
    );
  }

  // ---- EnergyFaceMenu ----

  @Override
  public List<FaceConfigCategory> getSupportedFaceCategories() {
    return List.of(FaceConfigCategory.ENERGY, FaceConfigCategory.FLUID);
  }

  @Override
  public EnergyFaceMode getFaceMode(EnergyRelativeFace face) {
    if (!FluidExtractionPumpBlockEntity.isEnergySideSupported(face)) {
      return EnergyFaceMode.BLOCKED;
    }
    return this.faceMenuHelper.getFaceMode(
      this.data,
      DATA_ENERGY_FACE_START,
      face
    );
  }

  @Override
  public EnergyFaceMode getFaceMode(
    FaceConfigCategory category,
    EnergyRelativeFace face
  ) {
    if (category == FaceConfigCategory.FLUID) {
      if (!FluidExtractionPumpBlockEntity.isFluidSideSupported(face)) {
        return EnergyFaceMode.BLOCKED;
      }
      return this.faceMenuHelper.getFluidFaceMode(
        this.data,
        DATA_FLUID_FACE_START,
        face
      );
    }
    return getFaceMode(face);
  }

  @Override
  public boolean isFaceConfigurable(
    FaceConfigCategory category,
    EnergyRelativeFace face
  ) {
    if (category == FaceConfigCategory.FLUID) {
      return FluidExtractionPumpBlockEntity.isFluidSideSupported(face);
    }
    if (category == FaceConfigCategory.ENERGY) {
      return FluidExtractionPumpBlockEntity.isEnergySideSupported(face);
    }
    return false;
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
        null,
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
      boolean moved = false;
      IEnergyStorage itemEnergy = stack.getCapability(
        Capabilities.EnergyStorage.ITEM
      );
      if (itemEnergy != null && itemEnergy.canExtract()) {
        moved = moveItemStackTo(
          stack,
          SLOT_DISCHARGE_IDX,
          SLOT_DISCHARGE_IDX + 1,
          false
        );
      }
      if (
        !moved &&
        stack.getCapability(Capabilities.FluidHandler.ITEM) != null
      ) {
        moved = moveItemStackTo(
          stack,
          SLOT_FLUID_OUTPUT_IDX,
          SLOT_FLUID_OUTPUT_IDX + 1,
          false
        );
      }
      if (!moved) {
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
