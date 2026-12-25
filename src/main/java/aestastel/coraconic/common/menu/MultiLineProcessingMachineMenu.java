/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.menu;

import aestastel.coraconic.common.blockentity.MultiLineProcessingMachineBlockEntity;
import aestastel.coraconic.common.energy.EnergyFaceMode;
import aestastel.coraconic.common.energy.EnergyRelativeFace;
import aestastel.coraconic.common.energy.FaceConfigCategory;
import aestastel.coraconic.common.machine.MultiLineMachineKind;
import aestastel.coraconic.common.machine.upgrade.MachineUpgradeType;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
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
 * 通用多线程工作机器菜单（3 线跃升 / 5 线卓越）。
 *
 * <p>Generic multi-line processing machine menu supporting 3-line Ascendant and
 * 5-line Superior tiers across horizontal input-slot layouts.
 */
public class MultiLineProcessingMachineMenu
  extends AbstractContainerMenu
  implements EnergyFaceMenu, MachineUpgradeMenu, AutoBalanceMenu
{

  private static final int ENERGY_LOW_INDEX = 0;
  private static final int ENERGY_HIGH_INDEX = 1;
  private static final int PROGRESS_START_INDEX = 2;

  private final @Nullable MultiLineProcessingMachineBlockEntity blockEntity;
  private final long capacity;
  private final MultiLineMachineKind kind;
  private final int lineCount;
  private final int inputSlots;
  private final int outputSlotStart;
  private final int dischargeSlot;
  private final int machineSlots;
  private final int maxProgressStartIndex;
  private final int faceModeDataStart;
  private final int itemFaceModeDataStart;
  private final int upgradeDataStart;
  private final int autoBalanceDataIndex;
  private final int dataCount;
  private final ContainerData data;
  private final boolean clientSide;
  private final EnergyFaceMenuHelper faceMenuHelper;
  private final MachineUpgradeMenuHelper upgradeMenuHelper;
  private final int[] progress;
  private final int[] maxProgress;
  private int energyLow;
  private int energyHigh;
  private int autoBalanceFlag;

  public MultiLineProcessingMachineMenu(
    int containerId,
    Inventory playerInventory,
    MultiLineProcessingMachineBlockEntity blockEntity
  ) {
    this(
      containerId,
      playerInventory,
      blockEntity,
      blockEntity,
      blockEntity.getCapacity(),
      blockEntity.getKind(),
      blockEntity.getLineCount()
    );
  }

  private MultiLineProcessingMachineMenu(
    int containerId,
    Inventory playerInventory,
    Container container,
    @Nullable MultiLineProcessingMachineBlockEntity blockEntity,
    long capacity,
    MultiLineMachineKind kind,
    int lineCount
  ) {
    super(ModMenuType.MULTI_LINE_PROCESSING_MACHINE.get(), containerId);
    this.kind = kind;
    this.lineCount = lineCount;
    this.inputSlots = lineCount * kind.inputsPerLine();
    this.outputSlotStart = this.inputSlots;
    this.dischargeSlot = this.outputSlotStart + lineCount;
    this.machineSlots = this.dischargeSlot + 1;
    this.maxProgressStartIndex = PROGRESS_START_INDEX + lineCount;
    this.faceModeDataStart = this.maxProgressStartIndex + lineCount;
    this.itemFaceModeDataStart = this.faceModeDataStart + FACE_MODE_COUNT;
    this.upgradeDataStart = this.itemFaceModeDataStart + FACE_MODE_COUNT;
    this.autoBalanceDataIndex = this.upgradeDataStart + UPGRADE_DATA_COUNT;
    this.dataCount = this.autoBalanceDataIndex + 1;
    this.progress = new int[lineCount];
    this.maxProgress = new int[lineCount];
    checkContainerSize(container, this.machineSlots);
    this.blockEntity = blockEntity;
    this.capacity = capacity;
    this.clientSide = playerInventory.player.level().isClientSide;
    this.faceMenuHelper = new EnergyFaceMenuHelper(
      blockEntity,
      EnergyFaceMode.INPUT,
      blockEntity,
      EnergyFaceMode.INPUT_OUTPUT
    );
    this.upgradeMenuHelper = new MachineUpgradeMenuHelper(blockEntity);

    if (blockEntity != null) {
      long stored = blockEntity.getEnergyStoredLong();
      this.energyLow = (int) stored;
      this.energyHigh = (int) (stored >>> 32);
      this.autoBalanceFlag = blockEntity.isAutoBalanceEnabled() ? 1 : 0;
      for (int lineIndex = 0; lineIndex < this.lineCount; lineIndex++) {
        this.progress[lineIndex] = blockEntity.getProgress(lineIndex);
        this.maxProgress[lineIndex] = blockEntity.getMaxProgress(lineIndex);
      }

      this.data = new ContainerData() {
        @Override
        public int get(int index) {
          if (index == ENERGY_LOW_INDEX) {
            return clientSide
              ? energyLow
              : (int) blockEntity.getEnergyStoredLong();
          }
          if (index == ENERGY_HIGH_INDEX) {
            return clientSide
              ? energyHigh
              : (int) (blockEntity.getEnergyStoredLong() >>> 32);
          }
          if (
            index >= PROGRESS_START_INDEX &&
            index < maxProgressStartIndex
          ) {
            int lineIndex = index - PROGRESS_START_INDEX;
            return clientSide
              ? progress[lineIndex]
              : blockEntity.getProgress(lineIndex);
          }
          if (index == autoBalanceDataIndex) {
            return clientSide
              ? autoBalanceFlag
              : (blockEntity.isAutoBalanceEnabled() ? 1 : 0);
          }
          if (index >= upgradeDataStart) {
            return upgradeMenuHelper.getData(
              index - upgradeDataStart,
              clientSide,
              blockEntity
            );
          }
          if (index >= itemFaceModeDataStart) {
            return faceMenuHelper.getItemData(
              index - itemFaceModeDataStart,
              clientSide,
              blockEntity
            );
          }
          if (index >= faceModeDataStart) {
            return faceMenuHelper.getData(
              index - faceModeDataStart,
              clientSide,
              blockEntity
            );
          }
          int lineIndex = index - maxProgressStartIndex;
          return clientSide
            ? maxProgress[lineIndex]
            : blockEntity.getMaxProgress(lineIndex);
        }

        @Override
        public void set(int index, int value) {
          if (index == ENERGY_LOW_INDEX) {
            energyLow = value;
            if (!clientSide) {
              blockEntity.setEnergyStored(join(energyLow, energyHigh));
            }
          } else if (index == ENERGY_HIGH_INDEX) {
            energyHigh = value;
            if (!clientSide) {
              blockEntity.setEnergyStored(join(energyLow, energyHigh));
            }
          } else if (
            index >= PROGRESS_START_INDEX &&
            index < maxProgressStartIndex
          ) {
            progress[index - PROGRESS_START_INDEX] = value;
          } else if (
            index >= maxProgressStartIndex &&
            index < faceModeDataStart
          ) {
            maxProgress[index - maxProgressStartIndex] = value;
          } else if (index == autoBalanceDataIndex) {
            autoBalanceFlag = value != 0 ? 1 : 0;
          } else if (index >= upgradeDataStart) {
            upgradeMenuHelper.setData(index - upgradeDataStart, value);
          } else if (index >= itemFaceModeDataStart) {
            faceMenuHelper.setItemData(
              index - itemFaceModeDataStart,
              value
            );
          } else if (index >= faceModeDataStart) {
            faceMenuHelper.setData(index - faceModeDataStart, value);
          }
        }

        @Override
        public int getCount() {
          return dataCount;
        }
      };
    } else {
      this.data = new SimpleContainerData(this.dataCount);
    }

    boolean fiveOrMore = this.lineCount >= 5;
    boolean sevenOrMore = this.lineCount >= 7;
    int lineSpacing = fiveOrMore ? 23 : 28;
    int dischargeY = sevenOrMore ? 118 : (fiveOrMore ? 95 : 76);
    int playerInventoryY = sevenOrMore ? 194 : (fiveOrMore ? 148 : 110);
    int hotbarY = sevenOrMore ? 252 : (fiveOrMore ? 206 : 168);
    int inputsPerLine = kind.inputsPerLine();
    int inputStartX = kind.inputStartX();
    int outputX = kind.outputX();
    int dischargeX = kind.dischargeSlotX();
    int invStartX = kind.inventoryStartX();

    for (int lineIndex = 0; lineIndex < this.lineCount; lineIndex++) {
      int inputBase = lineIndex * inputsPerLine;
      int rowY = 19 + lineIndex * lineSpacing;
      for (int i = 0; i < inputsPerLine; i++) {
        addSlot(
          new Slot(container, inputBase + i, inputStartX + i * 20, rowY) {
            @Override
            public boolean mayPlace(ItemStack stack) {
              return true;
            }
          }
        );
      }
      addSlot(
        new Slot(container, this.outputSlotStart + lineIndex, outputX, rowY) {
          @Override
          public boolean mayPlace(ItemStack stack) {
            return false;
          }
        }
      );
    }

    addSlot(new Slot(container, this.dischargeSlot, dischargeX, dischargeY) {
      @Override
      public boolean mayPlace(ItemStack stack) {
        return canDischarge(stack);
      }
    });

    for (int row = 0; row < 3; row++) {
      for (int column = 0; column < 9; column++) {
        addSlot(
          new Slot(
            playerInventory,
            column + row * 9 + 9,
            invStartX + column * 18,
            playerInventoryY + row * 18
          )
        );
      }
    }

    for (int column = 0; column < 9; column++) {
      addSlot(
        new Slot(
          playerInventory,
          column,
          invStartX + column * 18,
          hotbarY
        )
      );
    }

    this.upgradeMenuHelper.addSlots(this::addSlot);
    addDataSlots(this.data);
  }

  public static MultiLineProcessingMachineMenu fromNetwork(
    int containerId,
    Inventory playerInventory,
    RegistryFriendlyByteBuf buffer
  ) {
    BlockPos pos = buffer.readBlockPos();
    long capacity = buffer.readLong();
    MultiLineMachineKind kind = buffer.readEnum(MultiLineMachineKind.class);
    int lineCount = buffer.readVarInt();
    MultiLineProcessingMachineBlockEntity blockEntity =
      playerInventory.player.level().getBlockEntity(pos)
        instanceof MultiLineProcessingMachineBlockEntity machine
        ? machine
        : null;
    int slotCount = lineCount * (kind.inputsPerLine() + 1) + 1;
    Container container = blockEntity != null
      ? blockEntity
      : new SimpleContainer(slotCount);
    return new MultiLineProcessingMachineMenu(
      containerId,
      playerInventory,
      container,
      blockEntity,
      capacity,
      kind,
      lineCount
    );
  }

  public MultiLineMachineKind getKind() {
    return this.kind;
  }

  public int getLineCount() {
    return this.lineCount;
  }

  public long getEnergy() {
    return join(
      this.data.get(ENERGY_LOW_INDEX),
      this.data.get(ENERGY_HIGH_INDEX)
    );
  }

  public long getCapacity() {
    return this.capacity;
  }

  public int getProgress(int lineIndex) {
    return this.data.get(PROGRESS_START_INDEX + lineIndex);
  }

  public int getMaxProgress(int lineIndex) {
    return this.data.get(this.maxProgressStartIndex + lineIndex);
  }

  @Override
  public List<FaceConfigCategory> getSupportedFaceCategories() {
    return List.of(FaceConfigCategory.ENERGY, FaceConfigCategory.ITEM);
  }

  @Override
  public EnergyFaceMode getFaceMode(EnergyRelativeFace face) {
    return this.faceMenuHelper.getFaceMode(
      this.data,
      this.faceModeDataStart,
      face
    );
  }

  @Override
  public EnergyFaceMode getFaceMode(
    FaceConfigCategory category,
    EnergyRelativeFace face
  ) {
    if (category == FaceConfigCategory.ITEM) {
      return this.faceMenuHelper.getItemFaceMode(
        this.data,
        this.itemFaceModeDataStart,
        face
      );
    }
    return getFaceMode(face);
  }

  @Override
  public int getUpgradeCount(MachineUpgradeType type) {
    return this.upgradeMenuHelper.getUpgradeCount(
      this.data,
      this.upgradeDataStart,
      type
    );
  }

  @Override
  public boolean supportsUpgrade(MachineUpgradeType type) {
    return this.upgradeMenuHelper.supportsUpgrade(
      this.data,
      this.upgradeDataStart,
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
  public boolean hasAutoBalanceSupport() {
    return this.lineCount > 1;
  }

  @Override
  public boolean isAutoBalanceEnabled() {
    return this.data.get(this.autoBalanceDataIndex) != 0;
  }

  @Override
  public boolean clickMenuButton(Player player, int id) {
    BlockPos pos =
      this.blockEntity != null ? this.blockEntity.getBlockPos() : BlockPos.ZERO;
    if (id == AUTO_BALANCE_BUTTON_ID) {
      if (this.blockEntity != null && this.lineCount > 1 && stillValid(player)) {
        this.blockEntity.setAutoBalanceEnabled(
          !this.blockEntity.isAutoBalanceEnabled()
        );
        broadcastChanges();
        return true;
      }
      return false;
    }
    if (
      this.upgradeMenuHelper.handleExtractButtonClick(
        player,
        id,
        this.blockEntity,
        pos,
        stillValid(player),
        this::broadcastChanges
      )
    ) {
      return true;
    }
    return this.faceMenuHelper.handleButtonClick(
      player,
      id,
      this.blockEntity,
      this.blockEntity,
      pos,
      stillValid(player),
      this::broadcastChanges
    );
  }

  @Override
  public boolean stillValid(Player player) {
    return (
      this.blockEntity != null &&
      Container.stillValidBlockEntity(this.blockEntity, player)
    );
  }

  @Override
  public ItemStack quickMoveStack(Player player, int index) {
    Slot slot = this.slots.get(index);
    if (slot == null || !slot.hasItem()) {
      return ItemStack.EMPTY;
    }

    ItemStack stack = slot.getItem();
    ItemStack moved = stack.copy();

    if (index < this.machineSlots || index >= this.machineSlots + 36) {
      if (
        !moveItemStackTo(
          stack,
          this.machineSlots,
          this.machineSlots + 36,
          true
        )
      ) {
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
      boolean movedToDischarge =
        canDischarge(stack) &&
        moveItemStackTo(
          stack,
          this.dischargeSlot,
          this.dischargeSlot + 1,
          false
        );
      if (
        !movedToDischarge &&
        !moveItemStackTo(stack, 0, this.inputSlots, false)
      ) {
        return ItemStack.EMPTY;
      }
    }

    if (stack.isEmpty()) {
      slot.setByPlayer(ItemStack.EMPTY);
    } else {
      slot.setChanged();
    }

    return moved;
  }

  private static boolean canDischarge(ItemStack stack) {
    IEnergyStorage storage = stack.getCapability(
      Capabilities.EnergyStorage.ITEM
    );
    return storage != null && storage.canExtract();
  }

  private static long join(int low, int high) {
    return ((long) high << 32) | (low & 0xFFFFFFFFL);
  }
}
