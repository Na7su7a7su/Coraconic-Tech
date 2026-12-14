/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.menu;

import aestastel.coraconic.common.block.HeatGeneratorMode;
import aestastel.coraconic.common.blockentity.FuelFluidHelper;
import aestastel.coraconic.common.blockentity.HeatGeneratorBlockEntity;
import aestastel.coraconic.common.energy.EnergyFaceMode;
import aestastel.coraconic.common.energy.EnergyRelativeFace;
import aestastel.coraconic.common.energy.FaceConfigCategory;
import java.util.List;
import aestastel.coraconic.common.machine.MachineProfiles;
import aestastel.coraconic.common.machine.MachineTier;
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
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;

/**
 * 热力发电机 Primitive 菜单。
 *
 * <p>输出槽只接受可接收能量的物品；燃料槽只接受熔炉燃料。
 *
 * <p>Heat Generator Primitive menu. The output slot only accepts energy-receiving
 * items, and the fuel slot only accepts furnace fuel.
 */
public class HeatGeneratorMenu
  extends AbstractContainerMenu
  implements EnergyFaceMenu
{

  public static final int MACHINE_SLOTS =
    HeatGeneratorBlockEntity.SLOT_COUNT;
  public static final int OUTPUT_SLOT =
    HeatGeneratorBlockEntity.OUTPUT_SLOT;
  public static final int FUEL_SLOT = HeatGeneratorBlockEntity.FUEL_SLOT;

  private static final int PLAYER_INVENTORY_Y = 102;
  private static final int HOTBAR_Y = 160;
  private static final int ENERGY_INDEX = 0;
  private static final int HEAT_INDEX = 1;
  private static final int GENERATION_INDEX = 2;
  private static final int MODE_INDEX = 3;
  private static final int LAVA_COUNT_INDEX = 4;
  private static final int FACE_MODE_DATA_START = 5;
  private static final int ITEM_FACE_MODE_DATA_START =
    FACE_MODE_DATA_START + FACE_MODE_COUNT;
  private static final int FLUID_FACE_MODE_DATA_START =
    ITEM_FACE_MODE_DATA_START + FACE_MODE_COUNT;
  private static final int DATA_COUNT =
    FLUID_FACE_MODE_DATA_START + FACE_MODE_COUNT;

  private final HeatGeneratorBlockEntity blockEntity;
  private final ContainerData data;
  private final boolean clientSide;
  private final EnergyFaceMenuHelper faceMenuHelper;
  private int energy;
  private int heat;
  private int currentGeneration;
  private HeatGeneratorMode currentMode = HeatGeneratorMode.NULL;
  private int adjacentLavaCount;

  public HeatGeneratorMenu(
    int containerId,
    Inventory playerInventory,
    HeatGeneratorBlockEntity blockEntity
  ) {
    this(
      containerId,
      playerInventory,
      blockEntity,
      blockEntity
    );
  }

  public HeatGeneratorMenu(
    int containerId,
    Inventory playerInventory,
    Container container,
    HeatGeneratorBlockEntity blockEntity
  ) {
    super(ModMenuType.HEAT_GENERATOR.get(), containerId);
    checkContainerSize(container, MACHINE_SLOTS);
    this.blockEntity = blockEntity;
    this.clientSide = playerInventory.player.level().isClientSide;
    this.faceMenuHelper = new EnergyFaceMenuHelper(
      blockEntity,
      EnergyFaceMode.OUTPUT,
      blockEntity,
      EnergyFaceMode.INPUT_OUTPUT,
      blockEntity,
      EnergyFaceMode.INPUT
    );

    if (blockEntity != null) {
      this.energy = (int) blockEntity.getEnergyStoredLong();
      this.heat = blockEntity.getHeat();
      this.currentGeneration = blockEntity.getCurrentGeneration();
      this.currentMode = blockEntity.getCurrentMode();
      this.adjacentLavaCount = blockEntity.getPassiveHeatSourceCount();

      this.data = new ContainerData() {
        @Override
        public int get(int index) {
          if (index == ENERGY_INDEX) {
            return clientSide
              ? energy
              : (int) blockEntity.getEnergyStoredLong();
          }
          if (index == HEAT_INDEX) {
            return clientSide ? heat : blockEntity.getHeat();
          }
          if (index == GENERATION_INDEX) {
            return clientSide
              ? currentGeneration
              : blockEntity.getCurrentGeneration();
          }
          if (index == MODE_INDEX) {
            return (
              clientSide ? currentMode : blockEntity.getCurrentMode()
            ).ordinal();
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
          if (index >= FACE_MODE_DATA_START) {
            return faceMenuHelper.getData(
              index - FACE_MODE_DATA_START,
              clientSide,
              blockEntity
            );
          }
          return clientSide
            ? adjacentLavaCount
            : blockEntity.getPassiveHeatSourceCount();
        }

        @Override
        public void set(int index, int value) {
          if (index == ENERGY_INDEX) {
            energy = value;
            if (!clientSide) {
              blockEntity.setEnergyStored(value);
            }
          } else if (index == HEAT_INDEX) {
            heat = value;
          } else if (index == GENERATION_INDEX) {
            currentGeneration = value;
          } else if (index == MODE_INDEX) {
            currentMode = HeatGeneratorMode.byOrdinal(value);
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
          } else if (index >= FACE_MODE_DATA_START) {
            faceMenuHelper.setData(index - FACE_MODE_DATA_START, value);
          } else {
            adjacentLavaCount = value;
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

    addSlot(new Slot(container, OUTPUT_SLOT, 146, 39) {
      @Override
      public boolean mayPlace(ItemStack stack) {
        return canCharge(stack);
      }
    });
    addSlot(new Slot(container, FUEL_SLOT, 146, 76) {
      @Override
      public boolean mayPlace(ItemStack stack) {
        return isFuel(stack);
      }
    });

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
        new Slot(
          playerInventory,
          column,
          8 + column * 18,
          HOTBAR_Y
        )
      );
    }

    addDataSlots(this.data);
  }

  public static HeatGeneratorMenu fromNetwork(
    int containerId,
    Inventory playerInventory,
    RegistryFriendlyByteBuf buffer
  ) {
    BlockPos pos = buffer.readBlockPos();
    HeatGeneratorBlockEntity blockEntity =
      playerInventory.player.level().getBlockEntity(pos)
        instanceof HeatGeneratorBlockEntity generator
        ? generator
        : null;
    Container container = blockEntity != null
      ? blockEntity
      : new SimpleContainer(MACHINE_SLOTS);
    return new HeatGeneratorMenu(
      containerId,
      playerInventory,
      container,
      blockEntity
    );
  }

  public long getEnergy() {
    return this.data.get(ENERGY_INDEX);
  }

  public long getCapacity() {
    return this.blockEntity != null
      ? this.blockEntity.getCapacity()
      : MachineProfiles.HEAT_GENERATOR_PRIMITIVE.energyCapacity();
  }

  public int getHeat() {
    return this.data.get(HEAT_INDEX);
  }

  public int getHeatCapacity() {
    return this.blockEntity != null
      ? this.blockEntity.getHeatCapacity()
      : MachineProfiles.HEAT_GENERATOR_PRIMITIVE.heatCapacity();
  }

  public int getCurrentGeneration() {
    return this.data.get(GENERATION_INDEX);
  }

  public HeatGeneratorMode getMode() {
    return HeatGeneratorMode.byOrdinal(this.data.get(MODE_INDEX));
  }

  public int getAdjacentLavaCount() {
    return this.data.get(LAVA_COUNT_INDEX);
  }

  public MachineTier getTier() {
    return this.blockEntity != null
      ? this.blockEntity.getProfile().tier()
      : MachineTier.PRIMITIVE;
  }

  public boolean supportsExtendedHeatSources() {
    return (
      this.blockEntity != null &&
      this.blockEntity.getProfile().supportsExtendedHeatSources()
    );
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
  public int faceModeButtonId(
    FaceConfigCategory category,
    EnergyRelativeFace face,
    boolean reverse
  ) {
    if (category == FaceConfigCategory.FLUID) {
      return (
        FLUID_BUTTON_OFFSET + face.ordinal() + (reverse ? FACE_MODE_COUNT : 0)
      );
    }
    return EnergyFaceMenu.super.faceModeButtonId(category, face, reverse);
  }

  @Override
  public boolean clickMenuButton(Player player, int id) {
    return this.faceMenuHelper.handleButtonClick(
      player,
      id,
      this.blockEntity,
      this.blockEntity,
      this.blockEntity,
      this.blockEntity != null ? this.blockEntity.getBlockPos() : BlockPos.ZERO,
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

    if (index < MACHINE_SLOTS) {
      if (!moveItemStackTo(stack, MACHINE_SLOTS, this.slots.size(), true)) {
        return ItemStack.EMPTY;
      }
    } else {
      boolean movedToOutput =
        canCharge(stack) &&
        moveItemStackTo(stack, OUTPUT_SLOT, OUTPUT_SLOT + 1, false);
      if (
        !movedToOutput &&
        !(
          isFuel(stack) &&
          moveItemStackTo(stack, FUEL_SLOT, FUEL_SLOT + 1, false)
        )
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

  private static boolean canCharge(ItemStack stack) {
    IEnergyStorage storage = stack.getCapability(
      Capabilities.EnergyStorage.ITEM
    );
    return storage != null && storage.canReceive();
  }

  private static boolean isFuel(ItemStack stack) {
    return (
      !stack.isEmpty() &&
      (
        stack.getBurnTime(RecipeType.SMELTING) > 0 ||
        FuelFluidHelper.hasFuelFluid(stack)
      )
    );
  }
}
