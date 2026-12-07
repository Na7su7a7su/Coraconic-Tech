/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.blockentity;

import aestastel.coraconic.common.block.EnergyStorageUnitCreativeBlock;
import aestastel.coraconic.common.energy.EnergyFaceMode;
import aestastel.coraconic.common.energy.EnergyFaceModeHolder;
import aestastel.coraconic.common.energy.EnergyFaceTransfer;
import aestastel.coraconic.common.energy.EnergyRelativeFace;
import aestastel.coraconic.common.menu.EnergyStorageUnitMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

/**
 * 能量存储单元 创造方块实体：按 {@code full} 状态恒定为空（0 FE）或满（2,147,483,647 FE）。
 *
 * <p>支持与常规能量存储单元相同的六个相对面配置、主动推拉以及充/放电物品槽位，
 * 但任何外部或内部充放电都不会改变其自身电量。
 *
 * <p>Energy Storage Unit Creative block entity with fixed energy (0 FE when
 * empty, {@link Integer#MAX_VALUE} when full). Supports per-face I/O
 * configuration, active transfer, and charge/discharge slots without mutating
 * stored energy.
 */
public class EnergyStorageUnitCreativeBlockEntity
  extends BlockEntity
  implements MenuProvider, EnergyUnitAccess
{

  public static final int CAPACITY = Integer.MAX_VALUE;
  public static final int SLOT_COUNT = 2;

  private final boolean full;
  private final EnergyFaceModeHolder faceModes;

  private final IEnergyStorage rawStorage = new IEnergyStorage() {
    @Override
    public int receiveEnergy(int maxReceive, boolean simulate) {
      if (maxReceive <= 0 || isFull()) {
        return 0;
      }
      return maxReceive;
    }

    @Override
    public int extractEnergy(int maxExtract, boolean simulate) {
      if (maxExtract <= 0 || !isFull()) {
        return 0;
      }
      return maxExtract;
    }

    @Override
    public int getEnergyStored() {
      return isFull() ? CAPACITY : 0;
    }

    @Override
    public int getMaxEnergyStored() {
      return CAPACITY;
    }

    @Override
    public boolean canExtract() {
      return isFull();
    }

    @Override
    public boolean canReceive() {
      return !isFull();
    }
  };

  private final ItemStackHandler inventory = new ItemStackHandler(SLOT_COUNT) {
    @Override
    protected void onContentsChanged(int slot) {
      EnergyStorageUnitCreativeBlockEntity.this.setChanged();
    }
  };

  public EnergyStorageUnitCreativeBlockEntity(
    BlockEntityType<?> type,
    BlockPos pos,
    BlockState state
  ) {
    super(type, pos, state);
    this.full = state.getValue(EnergyStorageUnitCreativeBlock.FULL);
    this.faceModes = new EnergyFaceModeHolder(
      this,
      this.full ? EnergyFaceMode.OUTPUT : EnergyFaceMode.INPUT,
      mode -> true,
      this.rawStorage,
      this::setChanged
    );
  }

  public boolean isFull() {
    return this.full;
  }

  /** {@return 按世界面门控后的 FE 能力视图} */
  public IEnergyStorage getEnergyStorageForSide(@Nullable Direction side) {
    return this.faceModes.getStorageForSide(side);
  }

  /** 每个服务器 tick 处理充/放电槽位与六面主动能量传输。 */
  public void tick() {
    if (this.level == null || this.level.isClientSide) {
      return;
    }
    chargeItem();
    dischargeItem();
    EnergyFaceTransfer.transferFaces(
      this.level,
      this.worldPosition,
      this,
      CAPACITY,
      this::getEnergyStorageForSide,
      () -> isFull() ? CAPACITY : 0,
      refunded -> {}
    );
  }

  private void chargeItem() {
    if (!isFull()) {
      return;
    }
    ItemStack stack = this.inventory.getStackInSlot(
      EnergyStorageUnitBlockEntity.CHARGE_SLOT
    );
    if (stack.isEmpty()) {
      return;
    }
    IEnergyStorage itemEnergy = stack.getCapability(
      Capabilities.EnergyStorage.ITEM
    );
    if (itemEnergy == null || !itemEnergy.canReceive()) {
      return;
    }
    int inserted = itemEnergy.receiveEnergy(CAPACITY, false);
    if (inserted > 0) {
      setChanged();
    }
  }

  private void dischargeItem() {
    if (isFull()) {
      return;
    }
    ItemStack stack = this.inventory.getStackInSlot(
      EnergyStorageUnitBlockEntity.DISCHARGE_SLOT
    );
    if (stack.isEmpty()) {
      return;
    }
    IEnergyStorage itemEnergy = stack.getCapability(
      Capabilities.EnergyStorage.ITEM
    );
    if (itemEnergy == null || !itemEnergy.canExtract()) {
      return;
    }
    int extracted = itemEnergy.extractEnergy(CAPACITY, false);
    if (extracted > 0) {
      setChanged();
    }
  }

  // ---------------------------------------------------------------------------
  // EnergyUnitAccess / EnergyFaceConfigurable
  // ---------------------------------------------------------------------------

  @Override
  public long getEnergyStoredLong() {
    return isFull() ? CAPACITY : 0L;
  }

  @Override
  public long getCapacityLong() {
    return CAPACITY;
  }

  @Override
  public void setEnergyStored(long value) {
    // 能量存储单元 创造的电量由 full 状态唯一决定，不允许修改。
  }

  @Override
  public BlockPos getUnitPos() {
    return this.worldPosition;
  }

  @Override
  public Direction getFacing() {
    return Direction.NORTH;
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
  public boolean performsActiveEnergyTransfer() {
    return true;
  }

  // ---------------------------------------------------------------------------
  // Container
  // ---------------------------------------------------------------------------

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

  // ---------------------------------------------------------------------------
  // MenuProvider
  // ---------------------------------------------------------------------------

  @Override
  public Component getDisplayName() {
    return Component.translatable(
      "block.coraconic.energy_storage_unit_creative"
    );
  }

  @Override
  public EnergyStorageUnitMenu createMenu(
    int containerId,
    Inventory playerInventory,
    Player player
  ) {
    return new EnergyStorageUnitMenu(
      containerId,
      playerInventory,
      this,
      this,
      CAPACITY
    );
  }

  // ---------------------------------------------------------------------------
  // 物品组件与存档 / Item components & persistence
  // ---------------------------------------------------------------------------

  @Override
  protected void collectImplicitComponents(
    DataComponentMap.Builder components
  ) {
    super.collectImplicitComponents(components);
    if (this.level == null) {
      return;
    }
    CompoundTag tag = new CompoundTag();
    this.saveAdditional(tag, this.level.registryAccess());
    if (!tag.isEmpty()) {
      BlockEntity.addEntityType(tag, this.getType());
      components.set(DataComponents.BLOCK_ENTITY_DATA, CustomData.of(tag));
    }
  }

  @Deprecated
  @Override
  public void removeComponentsFromTag(CompoundTag tag) {
    tag.remove("energy");
    tag.remove("inventory");
    tag.remove("face_modes");
  }

  @Override
  public void saveAdditional(
    CompoundTag tag,
    HolderLookup.Provider registries
  ) {
    super.saveAdditional(tag, registries);
    tag.putInt("energy", isFull() ? CAPACITY : 0);
    if (!isEmpty()) {
      tag.put("inventory", this.inventory.serializeNBT(registries));
    }
    if (this.faceModes.hasNonDefault()) {
      this.faceModes.save(tag);
    }
  }

  @Override
  public void loadAdditional(
    CompoundTag tag,
    HolderLookup.Provider registries
  ) {
    super.loadAdditional(tag, registries);
    // energy 始终按 full 状态钳制为固定值（0 或 Integer.MAX_VALUE），忽略外部篡改。
    if (tag.contains("inventory")) {
      this.inventory.deserializeNBT(registries, tag.getCompound("inventory"));
    } else {
      clearContent();
    }
    this.faceModes.load(tag);
  }
}
