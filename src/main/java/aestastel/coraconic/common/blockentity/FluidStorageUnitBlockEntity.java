/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.blockentity;

import aestastel.coraconic.common.energy.EnergyFaceMode;
import aestastel.coraconic.common.energy.EnergyFaceModeHolder;
import aestastel.coraconic.common.energy.EnergyRelativeFace;
import aestastel.coraconic.common.fluid.FluidFaceConfigurable;
import aestastel.coraconic.common.fluid.FluidFaceStorage;
import aestastel.coraconic.common.fluid.FluidFaceTransfer;
import aestastel.coraconic.common.machine.FluidStorageUnitProfile;
import aestastel.coraconic.common.menu.FluidStorageUnitMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.Container;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.EmptyEnergyStorage;
import net.neoforged.neoforge.fluids.FluidActionResult;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

/**
 * 流体存储单元方块实体：单流体储罐、容器充放槽、六面流体推拉与客户端同步。
 *
 * <p>Fluid storage unit block entity: single-fluid {@link FluidTank}, fill/drain
 * container slots, six-face active fluid transfer, and client fluid sync.
 */
public class FluidStorageUnitBlockEntity
  extends BlockEntity
  implements MenuProvider, FluidUnitAccess
{

  public static final int FILL_SLOT = 0;
  public static final int DRAIN_SLOT = 1;
  public static final int SLOT_COUNT = 2;

  private final FluidStorageUnitProfile profile;
  private final int capacity;
  private final int transfer;
  private final FluidTank tank;
  private final EnergyFaceModeHolder faceModes;
  private final IFluidHandler[] sideHandlers = new IFluidHandler[6];
  private final IFluidHandler nullSideHandler;
  private FluidStack lastSyncedFluid = FluidStack.EMPTY;

  private final ItemStackHandler inventory = new ItemStackHandler(SLOT_COUNT) {
    @Override
    protected void onContentsChanged(int slot) {
      FluidStorageUnitBlockEntity.this.setChanged();
    }
  };

  public FluidStorageUnitBlockEntity(
    BlockEntityType<?> type,
    BlockPos pos,
    BlockState state,
    FluidStorageUnitProfile profile
  ) {
    super(type, pos, state);
    this.profile = profile;
    this.capacity = profile.fluidCapacity();
    this.transfer = profile.transfer();
    this.tank = new FluidTank(this.capacity) {
      @Override
      public boolean isFluidValid(FluidStack stack) {
        FluidStack current = getFluid();
        return (
          current.isEmpty() ||
          FluidStack.isSameFluidSameComponents(current, stack)
        );
      }

      @Override
      protected void onContentsChanged() {
        FluidStorageUnitBlockEntity.this.onTankChanged();
      }
    };

    this.faceModes = new EnergyFaceModeHolder(
      this,
      EnergyFaceMode.INPUT_OUTPUT,
      mode -> true,
      EmptyEnergyStorage.INSTANCE,
      this::setChanged
    );
    for (Direction side : Direction.values()) {
      this.sideHandlers[side.get3DDataValue()] = new FluidFaceStorage(
        this.tank,
        this,
        side
      );
    }
    this.nullSideHandler = new FluidFaceStorage(this.tank, this, null);
  }

  private void onTankChanged() {
    setChanged();
    if (this.level != null && !this.level.isClientSide) {
      FluidStack current = this.tank.getFluid();
      boolean changed =
        (current.isEmpty() != this.lastSyncedFluid.isEmpty()) ||
        (current.getAmount() != this.lastSyncedFluid.getAmount()) ||
        (!current.isEmpty() &&
          !FluidStack.isSameFluidSameComponents(current, this.lastSyncedFluid));
      if (changed) {
        this.lastSyncedFluid = current.copy();
        this.level.sendBlockUpdated(
          this.worldPosition,
          getBlockState(),
          getBlockState(),
          Block.UPDATE_CLIENTS
        );
      }
    }
  }

  /**
   * 每个服务器 tick 处理容器充放槽与六面主动流体推拉。
   *
   * <p>Runs container slot exchange and six-face fluid transfer on the server.
   */
  public void tick() {
    if (this.level == null || this.level.isClientSide) {
      return;
    }
    fillContainerSlot();
    drainContainerSlot();
    transferFaces();
  }

  private void fillContainerSlot() {
    ItemStack stack = this.inventory.getStackInSlot(FILL_SLOT);
    if (stack.isEmpty() || this.tank.isEmpty()) {
      return;
    }
    FluidActionResult result = FluidUtil.tryFillContainer(
      stack,
      this.tank,
      this.transfer,
      null,
      true
    );
    if (result.isSuccess()) {
      this.inventory.setStackInSlot(FILL_SLOT, result.getResult());
    }
  }

  private void drainContainerSlot() {
    ItemStack stack = this.inventory.getStackInSlot(DRAIN_SLOT);
    if (stack.isEmpty() || this.tank.getSpace() <= 0) {
      return;
    }
    int maxDrain = Math.min(this.transfer, this.tank.getSpace());
    if (stack.getCount() == 1) {
      FluidActionResult result = FluidUtil.tryEmptyContainer(
        stack,
        this.tank,
        maxDrain,
        null,
        true
      );
      if (result.isSuccess()) {
        this.inventory.setStackInSlot(DRAIN_SLOT, result.getResult());
      }
      return;
    }
    ItemStack single = stack.copyWithCount(1);
    FluidActionResult sim = FluidUtil.tryEmptyContainer(
      single,
      this.tank,
      maxDrain,
      null,
      false
    );
    if (sim.isSuccess() && sim.getResult().isEmpty()) {
      FluidActionResult exec = FluidUtil.tryEmptyContainer(
        single,
        this.tank,
        maxDrain,
        null,
        true
      );
      if (exec.isSuccess()) {
        stack.shrink(1);
        this.inventory.setStackInSlot(DRAIN_SLOT, stack);
      }
    }
  }

  private void transferFaces() {
    FluidFaceTransfer.transferFaces(
      this.level,
      this.worldPosition,
      this,
      this.transfer,
      this::getFluidHandlerForSide
    );
  }

  /** {@return 面向指定世界面的带模式门控流体处理器} */
  public IFluidHandler getFluidHandlerForSide(@Nullable Direction side) {
    return side == null
      ? this.nullSideHandler
      : this.sideHandlers[side.get3DDataValue()];
  }

  public FluidStorageUnitProfile getProfile() {
    return this.profile;
  }

  @Override
  public int getCapacity() {
    return this.capacity;
  }

  public int getTransfer() {
    return this.transfer;
  }

  @Override
  public int getFluidAmount() {
    return this.tank.getFluidAmount();
  }

  @Override
  public FluidStack getFluid() {
    return this.tank.getFluid();
  }

  @Override
  public void setFluidAmountClient(int amount) {
    FluidStack current = this.tank.getFluid();
    if (amount <= 0) {
      this.tank.setFluid(FluidStack.EMPTY);
    } else if (!current.isEmpty()) {
      this.tank.setFluid(
        current.copyWithAmount(Math.min(this.capacity, amount))
      );
    }
  }

  @Override
  public BlockPos getUnitPos() {
    return this.worldPosition;
  }

  @Override
  public Direction getFacing() {
    return getBlockState()
      .getOptionalValue(HorizontalDirectionalBlock.FACING)
      .orElse(Direction.NORTH);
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
    return this.faceModes.getDefaultMode();
  }

  @Override
  public int getContainerSize() {
    return SLOT_COUNT;
  }

  @Override
  public boolean isEmpty() {
    for (int slot = 0; slot < SLOT_COUNT; slot++) {
      if (!this.inventory.getStackInSlot(slot).isEmpty()) {
        return false;
      }
    }
    return true;
  }

  @Override
  public ItemStack getItem(int slot) {
    return this.inventory.getStackInSlot(slot);
  }

  @Override
  public ItemStack removeItem(int slot, int amount) {
    return this.inventory.extractItem(slot, amount, false);
  }

  @Override
  public ItemStack removeItemNoUpdate(int slot) {
    return this.inventory.extractItem(
      slot,
      this.inventory.getStackInSlot(slot).getCount(),
      false
    );
  }

  @Override
  public void setItem(int slot, ItemStack stack) {
    this.inventory.setStackInSlot(slot, stack);
  }

  @Override
  public boolean stillValid(Player player) {
    return Container.stillValidBlockEntity(this, player);
  }

  @Override
  public void clearContent() {
    for (int slot = 0; slot < SLOT_COUNT; slot++) {
      this.inventory.setStackInSlot(slot, ItemStack.EMPTY);
    }
  }

  @Override
  public Component getDisplayName() {
    return getBlockState().getBlock().getName();
  }

  @Override
  public FluidStorageUnitMenu createMenu(
    int containerId,
    Inventory playerInventory,
    Player player
  ) {
    return new FluidStorageUnitMenu(containerId, playerInventory, this);
  }

  @Override
  protected void collectImplicitComponents(
    DataComponentMap.Builder components
  ) {
    super.collectImplicitComponents(components);
    if (
      this.tank.isEmpty() &&
      isEmpty() &&
      !hasNonDefaultFaceModes()
    ) {
      return;
    }
    if (this.level == null) {
      return;
    }

    CompoundTag tag = new CompoundTag();
    saveAdditional(tag, this.level.registryAccess());
    if (!tag.isEmpty()) {
      BlockEntity.addEntityType(tag, this.getType());
      components.set(
        DataComponents.BLOCK_ENTITY_DATA,
        CustomData.of(tag)
      );
    }
  }

  @Deprecated
  @Override
  public void removeComponentsFromTag(CompoundTag tag) {
    tag.remove("Fluid");
    tag.remove("inventory");
    tag.remove(EnergyFaceModeHolder.TAG_KEY);
  }

  @Override
  public void saveAdditional(
    CompoundTag tag,
    HolderLookup.Provider registries
  ) {
    super.saveAdditional(tag, registries);
    this.tank.writeToNBT(registries, tag);
    tag.put("inventory", this.inventory.serializeNBT(registries));
    this.faceModes.save(tag);
  }

  @Override
  public void loadAdditional(
    CompoundTag tag,
    HolderLookup.Provider registries
  ) {
    super.loadAdditional(tag, registries);
    this.tank.readFromNBT(registries, tag);
    this.lastSyncedFluid = this.tank.getFluid().copy();
    if (tag.contains("inventory")) {
      this.inventory.deserializeNBT(registries, tag.getCompound("inventory"));
    }
    MachineStateSupport.sanitizeInventory(this.inventory, SLOT_COUNT);
    this.faceModes.load(tag);
  }

  @Override
  public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
    CompoundTag tag = new CompoundTag();
    this.tank.writeToNBT(registries, tag);
    return tag;
  }

  @Override
  public Packet<ClientGamePacketListener> getUpdatePacket() {
    return ClientboundBlockEntityDataPacket.create(this);
  }
}
