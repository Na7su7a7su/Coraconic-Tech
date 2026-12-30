/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.menu;

import aestastel.coraconic.common.blockentity.fusion.SingularityReactorBlockEntity;
import aestastel.coraconic.common.fusion.SingularityReactorState;
import aestastel.coraconic.common.network.S2CSingularityReactorSyncPayload;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

/**
 * 高能中微子奇点聚变堆菜单。
 */
public class SingularityReactorMenu extends AbstractContainerMenu {

  public static final int IMAGE_WIDTH = 232;
  public static final int IMAGE_HEIGHT = 216;
  public static final int CATALYST_SLOT_X = 12;
  public static final int CATALYST_SLOT_Y = 82;
  public static final int PLAYER_INV_X = 35;
  public static final int PLAYER_INV_Y = 134;
  public static final int HOTBAR_Y = 192;

  private final @Nullable SingularityReactorBlockEntity blockEntity;
  private final BlockPos blockPos;
  private final Container container;

  // 客户端同步快照字段
  private boolean structureFormed;
  private SingularityReactorState state = SingularityReactorState.OFFLINE;
  private long energyStored;
  private long ignitionProgress;
  private int tuningPercent = 100;
  private double temperature = SingularityReactorBlockEntity.AMBIENT_TEMP;
  private double stability = 100.0D;
  private long grossOutput;
  private long fieldDrain;
  private long netOutput;
  private int catalystTier;
  private int evacuationTicks;
  private int quenchTicks;
  private int highFluxPortCount;
  private boolean hologramEnabled;
  private String errorKey = "";
  private FluidStack fuelFluid = FluidStack.EMPTY;
  private FluidStack coolantFluid = FluidStack.EMPTY;

  public SingularityReactorMenu(
    int containerId,
    Inventory playerInventory,
    SingularityReactorBlockEntity blockEntity
  ) {
    this(containerId, playerInventory, blockEntity, blockEntity.getBlockPos());
  }

  public SingularityReactorMenu(
    int containerId,
    Inventory playerInventory,
    RegistryFriendlyByteBuf buf
  ) {
    this(containerId, playerInventory, null, buf.readBlockPos());
  }

  private SingularityReactorMenu(
    int containerId,
    Inventory playerInventory,
    @Nullable SingularityReactorBlockEntity blockEntity,
    BlockPos blockPos
  ) {
    super(ModMenuType.SINGULARITY_REACTOR.get(), containerId);
    this.blockEntity = blockEntity;
    this.blockPos = blockPos;
    this.container = blockEntity != null ? blockEntity : new SimpleContainer(1);

    // 槽 0：催化物品槽（高能中微子团簇 / 未来穹龙奇点燃料棒）
    this.addSlot(
      new Slot(
        this.container,
        SingularityReactorBlockEntity.SLOT_CATALYST,
        CATALYST_SLOT_X,
        CATALYST_SLOT_Y
      ) {
        @Override
        public boolean mayPlace(ItemStack stack) {
          return SingularityReactorBlockEntity.isSupportedCatalyst(stack);
        }
      }
    );

    // 玩家背包与快捷栏
    for (int row = 0; row < 3; row++) {
      for (int col = 0; col < 9; col++) {
        this.addSlot(
          new Slot(
            playerInventory,
            col + row * 9 + 9,
            PLAYER_INV_X + col * 18,
            PLAYER_INV_Y + row * 18
          )
        );
      }
    }
    for (int col = 0; col < 9; col++) {
      this.addSlot(
        new Slot(playerInventory, col, PLAYER_INV_X + col * 18, HOTBAR_Y)
      );
    }
  }

  public BlockPos getBlockPos() {
    return this.blockPos;
  }

  public void applySync(S2CSingularityReactorSyncPayload msg) {
    this.structureFormed = msg.structureFormed();
    this.state = SingularityReactorState.byId(msg.stateId());
    this.energyStored = msg.energyStored();
    this.ignitionProgress = msg.ignitionProgress();
    this.tuningPercent = msg.tuningPercent();
    this.temperature = msg.temperatureTenths() / 10.0D;
    this.stability = msg.stabilityPermille() / 10.0D;
    this.grossOutput = msg.grossOutput();
    this.fieldDrain = msg.fieldDrain();
    this.netOutput = msg.netOutput();
    this.catalystTier = msg.catalystTier();
    this.evacuationTicks = msg.evacuationTicks();
    this.quenchTicks = msg.quenchTicks();
    this.highFluxPortCount = msg.highFluxPortCount();
    this.hologramEnabled = msg.hologramEnabled();
    this.errorKey = msg.errorKey();
    this.fuelFluid = msg.fuelFluid();
    this.coolantFluid = msg.coolantFluid();
  }

  public boolean isStructureFormed() {
    return this.structureFormed;
  }

  public SingularityReactorState getState() {
    return this.state;
  }

  public long getEnergyStored() {
    return this.energyStored;
  }

  public long getIgnitionProgress() {
    return this.ignitionProgress;
  }

  public int getTuningPercent() {
    return this.tuningPercent;
  }

  public double getStability() {
    return this.stability;
  }

  public double getTemperature() {
    return this.temperature;
  }

  public long getGrossOutput() {
    return this.grossOutput;
  }

  public long getFieldDrain() {
    return this.fieldDrain;
  }

  public long getNetOutput() {
    return this.netOutput;
  }

  public int getCatalystTier() {
    return this.catalystTier;
  }

  public int getEvacuationTicks() {
    return this.evacuationTicks;
  }

  public int getQuenchTicks() {
    return this.quenchTicks;
  }

  public int getHighFluxPortCount() {
    return this.highFluxPortCount;
  }

  public boolean isHologramEnabled() {
    return this.hologramEnabled;
  }

  public String getErrorKey() {
    return this.errorKey;
  }

  public FluidStack getFuelFluid() {
    return this.fuelFluid;
  }

  public FluidStack getCoolantFluid() {
    return this.coolantFluid;
  }

  @Override
  public ItemStack quickMoveStack(Player player, int index) {
    Slot slot = this.slots.get(index);
    if (!slot.hasItem()) {
      return ItemStack.EMPTY;
    }
    ItemStack stack = slot.getItem();
    ItemStack copy = stack.copy();
    if (index == 0) {
      if (!this.moveItemStackTo(stack, 1, this.slots.size(), true)) {
        return ItemStack.EMPTY;
      }
    } else if (SingularityReactorBlockEntity.isSupportedCatalyst(stack)) {
      if (!this.moveItemStackTo(stack, 0, 1, false)) {
        return ItemStack.EMPTY;
      }
    } else {
      return ItemStack.EMPTY;
    }
    if (stack.isEmpty()) {
      slot.set(ItemStack.EMPTY);
    } else {
      slot.setChanged();
    }
    return copy;
  }

  @Override
  public boolean stillValid(Player player) {
    return this.blockEntity == null || this.blockEntity.stillValid(player);
  }
}
