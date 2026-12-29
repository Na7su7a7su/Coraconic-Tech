/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.menu;

import aestastel.coraconic.common.blockentity.NeutrinoCapturerBlockEntity;
import aestastel.coraconic.common.energy.EnergyFaceMode;
import aestastel.coraconic.common.energy.EnergyRelativeFace;
import aestastel.coraconic.common.energy.FaceConfigCategory;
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
 * 中微子俘获仪菜单：包含 1 个流体输出容器槽、1 个能源输入槽与能量/流体面配置。
 */
public class NeutrinoCapturerMenu
  extends AbstractContainerMenu
  implements EnergyFaceMenu
{

  public static final int IMAGE_WIDTH = 176;
  public static final int IMAGE_HEIGHT = 184;

  public static final int TANK_OUTER_X = 14;
  public static final int TANK_OUTER_Y = 20;
  public static final int TANK_OUTER_W = 24;
  public static final int TANK_OUTER_H = 58;

  public static final int FLUID_OUTPUT_SLOT_X = 44;
  public static final int FLUID_OUTPUT_SLOT_Y = 61;

  public static final int ENERGY_BAR_OUTER_X = 147;
  public static final int ENERGY_BAR_OUTER_Y = 11;
  public static final int ENERGY_BAR_INNER_X = 149;
  public static final int ENERGY_BAR_INNER_Y = 13;
  public static final int ENERGY_BAR_W = 14;
  public static final int ENERGY_BAR_H = 54;
  public static final int ENERGY_SLOT_X = 148;
  public static final int ENERGY_SLOT_Y = 72;

  public static final int PLAYER_INV_Y = IMAGE_HEIGHT - 82;
  public static final int HOTBAR_Y = IMAGE_HEIGHT - 24;

  private static final int ENERGY_LOW_INDEX = 0;
  private static final int ENERGY_HIGH_INDEX = 1;
  private static final int RADIATION_SOLARS_INDEX = 2;
  private static final int WORKING_INDEX = 3;
  private static final int CYCLE_PROGRESS_INDEX = 4;
  private static final int FACE_MODE_DATA_START = 5;
  private static final int FLUID_FACE_MODE_DATA_START =
    FACE_MODE_DATA_START + FACE_MODE_COUNT;
  private static final int DATA_COUNT =
    FLUID_FACE_MODE_DATA_START + FACE_MODE_COUNT;

  private final NeutrinoCapturerBlockEntity blockEntity;
  private final long capacity;
  private final ContainerData data;
  private final boolean clientSide;
  private final EnergyFaceMenuHelper faceMenuHelper;
  private int energyLow;
  private int energyHigh;
  private int radiationSolars;
  private int workingFlag;
  private int cycleProgress;

  public NeutrinoCapturerMenu(
    int containerId,
    Inventory playerInventory,
    NeutrinoCapturerBlockEntity blockEntity
  ) {
    this(
      containerId,
      playerInventory,
      blockEntity,
      blockEntity,
      blockEntity.getCapacity()
    );
  }

  public NeutrinoCapturerMenu(
    int containerId,
    Inventory playerInventory,
    Container container,
    NeutrinoCapturerBlockEntity blockEntity,
    long capacity
  ) {
    super(ModMenuType.NEUTRINO_CAPTURER.get(), containerId);
    this.blockEntity = blockEntity;
    this.capacity = capacity;
    checkContainerSize(container, NeutrinoCapturerBlockEntity.SLOT_COUNT);
    this.clientSide = playerInventory.player.level().isClientSide;
    this.faceMenuHelper = new EnergyFaceMenuHelper(
      blockEntity,
      EnergyFaceMode.INPUT,
      null,
      EnergyFaceMode.BLOCKED,
      blockEntity,
      EnergyFaceMode.OUTPUT
    );

    if (blockEntity != null) {
      long initialEnergy = blockEntity.getEnergyStoredLong();
      this.energyLow = (int) initialEnergy;
      this.energyHigh = (int) (initialEnergy >>> 32);
      this.radiationSolars = blockEntity.getActiveRadiationSolars();
      this.workingFlag = blockEntity.isWorking() ? 1 : 0;
      this.cycleProgress = blockEntity.getCycleProgress();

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
          if (index == RADIATION_SOLARS_INDEX) {
            return clientSide
              ? radiationSolars
              : blockEntity.getActiveRadiationSolars();
          }
          if (index == WORKING_INDEX) {
            return clientSide
              ? workingFlag
              : (blockEntity.isWorking() ? 1 : 0);
          }
          if (index == CYCLE_PROGRESS_INDEX) {
            return clientSide
              ? cycleProgress
              : blockEntity.getCycleProgress();
          }
          if (index >= FLUID_FACE_MODE_DATA_START) {
            return faceMenuHelper.getFluidData(
              index - FLUID_FACE_MODE_DATA_START,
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
          } else if (index == RADIATION_SOLARS_INDEX) {
            radiationSolars = value;
          } else if (index == WORKING_INDEX) {
            workingFlag = value != 0 ? 1 : 0;
          } else if (index == CYCLE_PROGRESS_INDEX) {
            cycleProgress = value;
          } else if (index >= FLUID_FACE_MODE_DATA_START) {
            faceMenuHelper.setFluidData(
              index - FLUID_FACE_MODE_DATA_START,
              value
            );
          } else {
            faceMenuHelper.setData(index - FACE_MODE_DATA_START, value);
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

    // 流体输出容器槽（橙色分类标志边）
    addSlot(
      new Slot(
        container,
        NeutrinoCapturerBlockEntity.SLOT_FLUID_OUTPUT,
        FLUID_OUTPUT_SLOT_X,
        FLUID_OUTPUT_SLOT_Y
      ) {
        @Override
        public boolean mayPlace(ItemStack stack) {
          return FluidUtil.getFluidHandler(stack).isPresent();
        }
      }
    );

    // 能源输入槽（红色分类标志边）
    addSlot(
      new Slot(
        container,
        NeutrinoCapturerBlockEntity.SLOT_ENERGY,
        ENERGY_SLOT_X,
        ENERGY_SLOT_Y
      ) {
        @Override
        public boolean mayPlace(ItemStack stack) {
          return canDischarge(stack);
        }
      }
    );

    for (int row = 0; row < 3; row++) {
      for (int col = 0; col < 9; col++) {
        addSlot(
          new Slot(
            playerInventory,
            col + row * 9 + 9,
            8 + col * 18,
            PLAYER_INV_Y + row * 18
          )
        );
      }
    }
    for (int col = 0; col < 9; col++) {
      addSlot(new Slot(playerInventory, col, 8 + col * 18, HOTBAR_Y));
    }

    addDataSlots(this.data);
  }

  public static NeutrinoCapturerMenu fromNetwork(
    int containerId,
    Inventory playerInventory,
    RegistryFriendlyByteBuf buffer
  ) {
    BlockPos pos = buffer.readBlockPos();
    NeutrinoCapturerBlockEntity be =
      playerInventory.player.level().getBlockEntity(pos)
        instanceof NeutrinoCapturerBlockEntity machine
        ? machine
        : null;
    Container container = be != null
      ? be
      : new SimpleContainer(NeutrinoCapturerBlockEntity.SLOT_COUNT);
    return new NeutrinoCapturerMenu(
      containerId,
      playerInventory,
      container,
      be,
      be != null ? be.getCapacity() : 320_000L
    );
  }

  public FluidStack getFluid() {
    return this.blockEntity != null
      ? this.blockEntity.getFluid()
      : FluidStack.EMPTY;
  }

  public int getTankCapacity() {
    return NeutrinoCapturerBlockEntity.TANK_CAPACITY;
  }

  public long getEnergy() {
    long low = this.data.get(ENERGY_LOW_INDEX) & 0xFFFFFFFFL;
    long high = (long) this.data.get(ENERGY_HIGH_INDEX) << 32;
    return high | low;
  }

  public long getCapacity() {
    return this.capacity;
  }

  public int getActiveRadiationSolars() {
    return this.data.get(RADIATION_SOLARS_INDEX);
  }

  public boolean isWorking() {
    return this.data.get(WORKING_INDEX) != 0;
  }

  public int getCycleProgress() {
    return this.data.get(CYCLE_PROGRESS_INDEX);
  }

  @Override
  public List<FaceConfigCategory> getSupportedFaceCategories() {
    return List.of(FaceConfigCategory.ENERGY, FaceConfigCategory.FLUID);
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
  public boolean clickMenuButton(Player player, int id) {
    BlockPos pos = this.blockEntity != null
      ? this.blockEntity.getBlockPos()
      : BlockPos.ZERO;
    return this.faceMenuHelper.handleButtonClick(
      player,
      id,
      this.blockEntity,
      null,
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

    if (index < NeutrinoCapturerBlockEntity.SLOT_COUNT) {
      if (
        !moveItemStackTo(
          stack,
          NeutrinoCapturerBlockEntity.SLOT_COUNT,
          NeutrinoCapturerBlockEntity.SLOT_COUNT + 36,
          true
        )
      ) {
        return ItemStack.EMPTY;
      }
    } else {
      boolean movedToEnergy =
        canDischarge(stack) &&
        moveItemStackTo(
          stack,
          NeutrinoCapturerBlockEntity.SLOT_ENERGY,
          NeutrinoCapturerBlockEntity.SLOT_ENERGY + 1,
          false
        );
      boolean movedToFluid =
        !movedToEnergy &&
        FluidUtil.getFluidHandler(stack).isPresent() &&
        moveItemStackTo(
          stack,
          NeutrinoCapturerBlockEntity.SLOT_FLUID_OUTPUT,
          NeutrinoCapturerBlockEntity.SLOT_FLUID_OUTPUT + 1,
          false
        );
      if (!movedToEnergy && !movedToFluid) {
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
