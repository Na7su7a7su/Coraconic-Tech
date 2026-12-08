/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.menu;

import aestastel.coraconic.common.blockentity.FluidStorageUnitBlockEntity;
import aestastel.coraconic.common.blockentity.FluidUnitAccess;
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
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;

/**
 * 流体存储单元菜单：两个容器槽（填充/抽取）与玩家背包，并同步液量与六个面模式。
 *
 * <p>Menu for fluid storage units: fill/drain container slots, player inventory,
 * and synchronization for fluid amount plus the six relative face modes.
 */
public class FluidStorageUnitMenu
  extends AbstractContainerMenu
  implements EnergyFaceMenu
{

  public static final int MACHINE_SLOTS = 2;
  private static final int PLAYER_INVENTORY_Y = 102;
  private static final int HOTBAR_Y = 160;
  private static final int FLUID_AMOUNT_DATA = 0;
  private static final int FACE_MODE_DATA_START = 1;
  private static final int DATA_COUNT =
    FACE_MODE_DATA_START + FACE_MODE_COUNT;

  private final FluidUnitAccess blockEntity;
  private final int capacity;
  private final ContainerData data;
  private final boolean clientSide;
  private final EnergyFaceMenuHelper faceMenuHelper;
  private int fluidAmount;

  public FluidStorageUnitMenu(
    int containerId,
    Inventory playerInventory,
    FluidUnitAccess blockEntity
  ) {
    this(
      containerId,
      playerInventory,
      blockEntity,
      blockEntity,
      blockEntity.getCapacity()
    );
  }

  public FluidStorageUnitMenu(
    int containerId,
    Inventory playerInventory,
    Container container,
    FluidUnitAccess blockEntity,
    int capacity
  ) {
    super(ModMenuType.FLUID_STORAGE_UNIT.get(), containerId);
    checkContainerSize(container, MACHINE_SLOTS);
    this.blockEntity = blockEntity;
    this.capacity = capacity;
    this.clientSide = playerInventory.player.level().isClientSide;
    this.faceMenuHelper = new EnergyFaceMenuHelper(
      blockEntity,
      blockEntity != null
        ? blockEntity.getDefaultFaceMode()
        : EnergyFaceMode.INPUT_OUTPUT
    );

    if (blockEntity != null) {
      this.fluidAmount = blockEntity.getFluidAmount();
      this.data = new ContainerData() {
        @Override
        public int get(int index) {
          if (index >= FACE_MODE_DATA_START) {
            return faceMenuHelper.getData(
              index - FACE_MODE_DATA_START,
              clientSide,
              blockEntity
            );
          }
          return clientSide ? fluidAmount : blockEntity.getFluidAmount();
        }

        @Override
        public void set(int index, int value) {
          if (index >= FACE_MODE_DATA_START) {
            faceMenuHelper.setData(index - FACE_MODE_DATA_START, value);
            return;
          }
          fluidAmount = value;
          blockEntity.setFluidAmountClient(value);
        }

        @Override
        public int getCount() {
          return DATA_COUNT;
        }
      };
    } else {
      this.data = new SimpleContainerData(DATA_COUNT);
    }

    addSlot(
      new Slot(container, FluidStorageUnitBlockEntity.FILL_SLOT, 25, 17) {
        @Override
        public boolean mayPlace(ItemStack stack) {
          return hasFluidHandler(stack);
        }
      }
    );

    addSlot(
      new Slot(container, FluidStorageUnitBlockEntity.DRAIN_SLOT, 25, 60) {
        @Override
        public boolean mayPlace(ItemStack stack) {
          return canDrainFromItem(stack);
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
            PLAYER_INVENTORY_Y + row * 18
          )
        );
      }
    }

    for (int column = 0; column < 9; column++) {
      addSlot(
        new Slot(playerInventory, column, 8 + column * 18, HOTBAR_Y)
      );
    }

    addDataSlots(this.data);
  }

  public static FluidStorageUnitMenu fromNetwork(
    int containerId,
    Inventory playerInventory,
    RegistryFriendlyByteBuf buffer
  ) {
    BlockPos pos = buffer.readBlockPos();
    int capacity = buffer.readInt();
    FluidUnitAccess blockEntity =
      playerInventory.player.level().getBlockEntity(pos)
        instanceof FluidUnitAccess fluidUnit
        ? fluidUnit
        : null;
    Container container = blockEntity != null
      ? blockEntity
      : new SimpleContainer(MACHINE_SLOTS);
    return new FluidStorageUnitMenu(
      containerId,
      playerInventory,
      container,
      blockEntity,
      capacity
    );
  }

  public int getFluidAmount() {
    return this.data.get(FLUID_AMOUNT_DATA);
  }

  public int getCapacity() {
    return this.capacity;
  }

  public FluidStack getFluid() {
    return this.blockEntity != null
      ? this.blockEntity.getFluid()
      : FluidStack.EMPTY;
  }

  @Override
  public List<FaceConfigCategory> getSupportedFaceCategories() {
    return List.of(FaceConfigCategory.FLUID);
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
  public boolean clickMenuButton(Player player, int id) {
    return this.faceMenuHelper.handleButtonClick(
      player,
      id,
      this.blockEntity,
      this.blockEntity != null ? this.blockEntity.getUnitPos() : BlockPos.ZERO,
      stillValid(player),
      this::broadcastChanges
    );
  }

  @Override
  public boolean stillValid(Player player) {
    return (
      this.blockEntity != null &&
      this.blockEntity.stillValid(player)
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

    if (index < MACHINE_SLOTS) {
      if (!moveItemStackTo(stack, MACHINE_SLOTS, this.slots.size(), true)) {
        return ItemStack.EMPTY;
      }
    } else {
      boolean didMove = false;
      if (canDrainFromItem(stack)) {
        didMove = moveItemStackTo(stack, 1, 2, false);
      }
      if (!didMove && hasFluidHandler(stack)) {
        didMove = moveItemStackTo(stack, 0, 1, false);
      }
      if (!didMove) {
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

  private static boolean hasFluidHandler(ItemStack stack) {
    return stack.getCapability(Capabilities.FluidHandler.ITEM) != null;
  }

  private static boolean canDrainFromItem(ItemStack stack) {
    IFluidHandlerItem handler = stack.getCapability(
      Capabilities.FluidHandler.ITEM
    );
    return (
      handler != null &&
      !handler.drain(Integer.MAX_VALUE, IFluidHandler.FluidAction.SIMULATE).isEmpty()
    );
  }
}
