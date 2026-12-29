/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.menu;

import aestastel.coraconic.common.blockentity.SolidLiquefierBlockEntity;
import aestastel.coraconic.common.energy.EnergyFaceMode;
import aestastel.coraconic.common.energy.EnergyRelativeFace;
import aestastel.coraconic.common.energy.FaceConfigCategory;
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
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;

/**
 * 固体液化机菜单（初始 1 线采用水平布局，强化/跃升/卓越 3/5/7 线采用竖直列布局）。
 *
 * <p>Solid Liquefier menu supporting 1 / 3 / 5 / 7 thread layouts.
 */
public class SolidLiquefierMenu
  extends AbstractContainerMenu
  implements EnergyFaceMenu, MachineUpgradeMenu, AutoBalanceMenu
{

  public static final int IMAGE_WIDTH = 176;
  public static final int IMAGE_HEIGHT_PRIMITIVE = 184;
  public static final int PRIMITIVE_ROW_Y = 42;
  public static final int INPUT_SLOT_X = 13;
  public static final int ARROW_X = 36;
  public static final int TANK_X = 66;
  public static final int TANK_W = 40;
  public static final int TANK_H = 16;
  public static final int FLUID_OUTPUT_SLOT_X = 114;

  public static final int ENERGY_BAR_OUTER_X = 147;
  public static final int ENERGY_BAR_OUTER_Y = 11;
  public static final int ENERGY_BAR_INNER_X = 149;
  public static final int ENERGY_BAR_INNER_Y = 13;
  public static final int ENERGY_BAR_W = 14;
  public static final int ENERGY_BAR_H = 54;
  public static final int ENERGY_SLOT_X = 148;
  public static final int ENERGY_SLOT_Y = 72;

  public static final int PRIMITIVE_PLAYER_INV_Y = IMAGE_HEIGHT_PRIMITIVE - 82;
  public static final int PRIMITIVE_HOTBAR_Y = IMAGE_HEIGHT_PRIMITIVE - 24;

  private static final int ENERGY_LOW_INDEX = 0;
  private static final int ENERGY_HIGH_INDEX = 1;
  private static final int FACE_MODE_DATA_START = 2;
  private static final int ITEM_FACE_MODE_DATA_START =
    FACE_MODE_DATA_START + FACE_MODE_COUNT;
  private static final int FLUID_FACE_MODE_DATA_START =
    ITEM_FACE_MODE_DATA_START + FACE_MODE_COUNT;
  private static final int UPGRADE_DATA_START =
    FLUID_FACE_MODE_DATA_START + FACE_MODE_COUNT;
  private static final int PROGRESS_DATA_START =
    UPGRADE_DATA_START + UPGRADE_DATA_COUNT;

  private final SolidLiquefierBlockEntity blockEntity;
  private final int threadCount;
  private final VerticalMultiLineLayout verticalLayout;
  private final int tankCapacity;
  private final int machineSlots;
  private final int energySlot;
  private final long capacity;
  private final ContainerData data;
  private final boolean clientSide;
  private final EnergyFaceMenuHelper faceMenuHelper;
  private final MachineUpgradeMenuHelper upgradeMenuHelper;
  private int energyLow;
  private int energyHigh;
  private final int[] progress;
  private final int[] maxProgress;
  private int autoBalanceFlag;
  private final int autoBalanceDataIndex;

  public SolidLiquefierMenu(
    int containerId,
    Inventory playerInventory,
    SolidLiquefierBlockEntity blockEntity
  ) {
    this(
      containerId,
      playerInventory,
      blockEntity,
      blockEntity,
      blockEntity.getThreadCount(),
      blockEntity.getTankCapacity(),
      blockEntity.getCapacity()
    );
  }

  public SolidLiquefierMenu(
    int containerId,
    Inventory playerInventory,
    Container container,
    SolidLiquefierBlockEntity blockEntity,
    int threadCount,
    int tankCapacity,
    long capacity
  ) {
    super(ModMenuType.SOLID_LIQUEFIER.get(), containerId);
    this.blockEntity = blockEntity;
    this.threadCount = Math.max(1, threadCount);
    this.verticalLayout = this.threadCount >= 3
      ? VerticalMultiLineLayout.compute(this.threadCount, 1, true)
      : null;
    this.tankCapacity = tankCapacity;
    this.energySlot = this.threadCount * 2;
    this.machineSlots = this.threadCount * 2 + 1;
    this.capacity = capacity;
    checkContainerSize(container, this.machineSlots);
    this.clientSide = playerInventory.player.level().isClientSide;
    this.faceMenuHelper = new EnergyFaceMenuHelper(
      blockEntity,
      EnergyFaceMode.INPUT,
      blockEntity,
      EnergyFaceMode.INPUT,
      blockEntity,
      EnergyFaceMode.OUTPUT
    );
    this.upgradeMenuHelper = new MachineUpgradeMenuHelper(blockEntity);
    this.progress = new int[this.threadCount];
    this.maxProgress = new int[this.threadCount];

    this.autoBalanceDataIndex = PROGRESS_DATA_START + this.threadCount * 2;
    int dataCount = this.autoBalanceDataIndex + 1;
    if (blockEntity != null) {
      long initialEnergy = blockEntity.getEnergyStoredLong();
      this.energyLow = (int) initialEnergy;
      this.energyHigh = (int) (initialEnergy >>> 32);
      this.autoBalanceFlag = blockEntity.isAutoBalanceEnabled() ? 1 : 0;
      for (int i = 0; i < this.threadCount; i++) {
        this.progress[i] = blockEntity.getLineProgress(i);
        this.maxProgress[i] = blockEntity.getLineMaxProgress(i);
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
          if (index == autoBalanceDataIndex) {
            return clientSide
              ? autoBalanceFlag
              : (blockEntity.isAutoBalanceEnabled() ? 1 : 0);
          }
          if (index >= PROGRESS_DATA_START) {
            int offset = index - PROGRESS_DATA_START;
            int line = offset / 2;
            boolean isMax = (offset % 2) == 1;
            if (clientSide) {
              return isMax ? maxProgress[line] : progress[line];
            }
            return isMax
              ? blockEntity.getLineMaxProgress(line)
              : blockEntity.getLineProgress(line);
          }
          if (index >= UPGRADE_DATA_START) {
            return upgradeMenuHelper.getData(
              index - UPGRADE_DATA_START,
              clientSide,
              blockEntity
            );
          }
          if (index >= FLUID_FACE_MODE_DATA_START) {
            return faceMenuHelper.getFluidData(
              index - FLUID_FACE_MODE_DATA_START,
              clientSide,
              blockEntity
            );
          }
          if (index >= ITEM_FACE_MODE_DATA_START) {
            return faceMenuHelper.getItemData(
              index - ITEM_FACE_MODE_DATA_START,
              clientSide,
              blockEntity
            );
          }
          return faceMenuHelper.getData(
            index - FACE_MODE_DATA_START,
            clientSide,
            blockEntity
          );
        }

        @Override
        public void set(int index, int value) {
          if (index == ENERGY_LOW_INDEX) {
            energyLow = value;
            if (!clientSide) {
              long combined =
                ((long) energyHigh << 32) | (energyLow & 0xFFFFFFFFL);
              blockEntity.setEnergyStored(combined);
            }
          } else if (index == ENERGY_HIGH_INDEX) {
            energyHigh = value;
            if (!clientSide) {
              long combined =
                ((long) energyHigh << 32) | (energyLow & 0xFFFFFFFFL);
              blockEntity.setEnergyStored(combined);
            }
          } else if (index == autoBalanceDataIndex) {
            autoBalanceFlag = value != 0 ? 1 : 0;
          } else if (index >= PROGRESS_DATA_START) {
            int offset = index - PROGRESS_DATA_START;
            int line = offset / 2;
            if ((offset % 2) == 1) {
              maxProgress[line] = value;
            } else {
              progress[line] = value;
            }
          } else if (index >= UPGRADE_DATA_START) {
            upgradeMenuHelper.setData(index - UPGRADE_DATA_START, value);
          } else if (index >= FLUID_FACE_MODE_DATA_START) {
            faceMenuHelper.setFluidData(
              index - FLUID_FACE_MODE_DATA_START,
              value
            );
          } else if (index >= ITEM_FACE_MODE_DATA_START) {
            faceMenuHelper.setItemData(
              index - ITEM_FACE_MODE_DATA_START,
              value
            );
          } else {
            faceMenuHelper.setData(index - FACE_MODE_DATA_START, value);
          }
        }

        @Override
        public int getCount() {
          return dataCount;
        }
      };
    } else {
      this.data = new SimpleContainerData(dataCount);
    }

    if (this.verticalLayout != null) {
      // 多线程（3/5/7 线）采用竖直列布局：物品输入槽 -> 向下箭头 -> 竖直液槽 -> 流体输出容器槽
      for (int i = 0; i < this.threadCount; i++) {
        addSlot(
          new Slot(
            container,
            i,
            this.verticalLayout.colSlotX(i),
            this.verticalLayout.inputSlotY(0)
          )
        );
      }
      for (int i = 0; i < this.threadCount; i++) {
        addSlot(
          new Slot(
            container,
            this.threadCount + i,
            this.verticalLayout.colSlotX(i),
            this.verticalLayout.outputSlotY()
          ) {
            @Override
            public boolean mayPlace(ItemStack stack) {
              return FluidUtil.getFluidHandler(stack).isPresent();
            }
          }
        );
      }

      addSlot(
        new Slot(
          container,
          this.energySlot,
          this.verticalLayout.energySlotX(),
          this.verticalLayout.energySlotY()
        ) {
          @Override
          public boolean mayPlace(ItemStack stack) {
            return canDischarge(stack);
          }
        }
      );

      for (int row = 0; row < 3; row++) {
        for (int column = 0; column < 9; column++) {
          addSlot(
            new Slot(
              playerInventory,
              column + row * 9 + 9,
              this.verticalLayout.inventorySlotX(column),
              this.verticalLayout.playerInventorySlotY(row)
            )
          );
        }
      }
      for (int column = 0; column < 9; column++) {
        addSlot(
          new Slot(
            playerInventory,
            column,
            this.verticalLayout.inventorySlotX(column),
            this.verticalLayout.hotbarSlotY()
          )
        );
      }
    } else {
      // 初始 1 线采用紧凑水平布局：物品输入槽 -> 进度箭头 -> 水平液槽 -> 流体输出容器槽
      addSlot(new Slot(container, 0, INPUT_SLOT_X, PRIMITIVE_ROW_Y));
      addSlot(
        new Slot(container, 1, FLUID_OUTPUT_SLOT_X, PRIMITIVE_ROW_Y) {
          @Override
          public boolean mayPlace(ItemStack stack) {
            return FluidUtil.getFluidHandler(stack).isPresent();
          }
        }
      );

      addSlot(
        new Slot(container, this.energySlot, ENERGY_SLOT_X, ENERGY_SLOT_Y) {
          @Override
          public boolean mayPlace(ItemStack stack) {
            return canDischarge(stack);
          }
        }
      );

      for (int row = 0; row < 3; row++) {
        for (int column = 0; column < 9; column++) {
          addSlot(
            new Slot(
              playerInventory,
              column + row * 9 + 9,
              8 + column * 18,
              PRIMITIVE_PLAYER_INV_Y + row * 18
            )
          );
        }
      }
      for (int column = 0; column < 9; column++) {
        addSlot(
          new Slot(
            playerInventory,
            column,
            8 + column * 18,
            PRIMITIVE_HOTBAR_Y
          )
        );
      }
    }

    this.upgradeMenuHelper.addSlots(this::addSlot);
    addDataSlots(this.data);
  }

  public VerticalMultiLineLayout getVerticalLayout() {
    return this.verticalLayout;
  }

  public static SolidLiquefierMenu fromNetwork(
    int containerId,
    Inventory playerInventory,
    RegistryFriendlyByteBuf buffer
  ) {
    BlockPos pos = buffer.readBlockPos();
    int threadCount = buffer.readVarInt();
    int tankCapacity = buffer.readVarInt();
    SolidLiquefierBlockEntity blockEntity =
      playerInventory.player.level().getBlockEntity(pos)
        instanceof SolidLiquefierBlockEntity machine
        ? machine
        : null;
    int slots = threadCount * 2 + 1;
    Container container = blockEntity != null
      ? blockEntity
      : new SimpleContainer(slots);
    return new SolidLiquefierMenu(
      containerId,
      playerInventory,
      container,
      blockEntity,
      threadCount,
      tankCapacity,
      blockEntity != null ? blockEntity.getCapacity() : 0L
    );
  }

  public int getThreadCount() {
    return this.threadCount;
  }

  public int getTankCapacity() {
    return this.tankCapacity;
  }

  public FluidStack getFluidInLine(int line) {
    return this.blockEntity != null
      ? this.blockEntity.getFluidInLine(line)
      : FluidStack.EMPTY;
  }

  public long getEnergy() {
    long low = this.data.get(ENERGY_LOW_INDEX) & 0xFFFFFFFFL;
    long high = (long) this.data.get(ENERGY_HIGH_INDEX) << 32;
    return high | low;
  }

  public long getCapacity() {
    return this.capacity;
  }

  public int getLineProgress(int line) {
    return this.data.get(PROGRESS_DATA_START + line * 2);
  }

  public int getLineMaxProgress(int line) {
    return this.data.get(PROGRESS_DATA_START + line * 2 + 1);
  }

  @Override
  public List<FaceConfigCategory> getSupportedFaceCategories() {
    return List.of(
      FaceConfigCategory.ENERGY,
      FaceConfigCategory.ITEM,
      FaceConfigCategory.FLUID
    );
  }

  @Override
  public EnergyFaceMode getFaceMode(EnergyRelativeFace face) {
    return this.faceMenuHelper.getFaceMode(
      this.data,
      FACE_MODE_DATA_START,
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
        ITEM_FACE_MODE_DATA_START,
        face
      );
    }
    if (category == FaceConfigCategory.FLUID) {
      return this.faceMenuHelper.getFluidFaceMode(
        this.data,
        FLUID_FACE_MODE_DATA_START,
        face
      );
    }
    return getFaceMode(face);
  }

  @Override
  public int getUpgradeCount(MachineUpgradeType type) {
    return this.upgradeMenuHelper.getUpgradeCount(
      this.data,
      UPGRADE_DATA_START,
      type
    );
  }

  @Override
  public boolean supportsUpgrade(MachineUpgradeType type) {
    return this.upgradeMenuHelper.supportsUpgrade(
      this.data,
      UPGRADE_DATA_START,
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
    return this.threadCount > 1;
  }

  @Override
  public boolean isAutoBalanceEnabled() {
    return this.data.get(this.autoBalanceDataIndex) != 0;
  }

  @Override
  public boolean clickMenuButton(Player player, int id) {
    BlockPos pos = this.blockEntity != null
      ? this.blockEntity.getBlockPos()
      : BlockPos.ZERO;
    if (id == AUTO_BALANCE_BUTTON_ID) {
      if (this.blockEntity != null && this.threadCount > 1 && stillValid(player)) {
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
      boolean movedToEnergy =
        canDischarge(stack) &&
        moveItemStackTo(stack, this.energySlot, this.energySlot + 1, false);
      boolean movedToFluidOut =
        !movedToEnergy &&
        FluidUtil.getFluidHandler(stack).isPresent() &&
        moveItemStackTo(stack, this.threadCount, this.threadCount * 2, false);
      boolean movedToInput =
        !movedToEnergy &&
        !movedToFluidOut &&
        moveItemStackTo(stack, 0, this.threadCount, false);
      if (!movedToEnergy && !movedToFluidOut && !movedToInput) {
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
}
