/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.blockentity;

import aestastel.coraconic.common.energy.EnergyFaceConfigurable;
import aestastel.coraconic.common.energy.EnergyFaceMode;
import aestastel.coraconic.common.energy.EnergyFaceModeHolder;
import aestastel.coraconic.common.energy.EnergyRelativeFace;
import aestastel.coraconic.common.energy.ModEnergyStorage;
import aestastel.coraconic.common.item.ItemFaceConfigurable;
import aestastel.coraconic.common.item.ItemFaceModeHolder;
import aestastel.coraconic.common.item.ItemFaceTransfer;
import aestastel.coraconic.common.machine.MachineAutoBalanceHelper;
import aestastel.coraconic.common.machine.MachineProfile;
import aestastel.coraconic.common.machine.MultiLineMachineKind;
import aestastel.coraconic.common.machine.MultiLineMachineKind.LineState;
import aestastel.coraconic.common.machine.SmeltingMetallurgyMachineProfile;
import aestastel.coraconic.common.machine.upgrade.MachineUpgradeConfigurable;
import aestastel.coraconic.common.machine.upgrade.MachineUpgradeHolder;
import aestastel.coraconic.common.machine.upgrade.MachineUpgradeTable;
import aestastel.coraconic.common.machine.upgrade.MachineUpgradeType;
import aestastel.coraconic.common.menu.MultiLineProcessingMachineMenu;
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
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

/**
 * 通用多线程工作机器方块实体（支持 3 线跃升与 5 线卓越）。
 *
 * <p>Generic multi-line processing block entity supporting 3-line Ascendant and
 * 5-line Superior tiers across crushing, smelting-metallurgy, resonance
 * crystallizing, circuit etching, and instrument assembling.
 */
public class MultiLineProcessingMachineBlockEntity
  extends BlockEntity
  implements
    Container,
    MenuProvider,
    EnergyFaceConfigurable,
    ItemFaceConfigurable,
    MachineUpgradeConfigurable
{

  private final MultiLineMachineKind kind;
  private final MachineProfile profile;
  private final int lineCount;
  private final int inputsPerLine;
  private final int inputSlotCount;
  private final int outputSlotStart;
  private final int outputSlotCount;
  private final int dischargeSlot;
  private final int slotCount;
  private final int speedNumerator;
  private final int speedDenominator;
  private final ModEnergyStorage energyStorage;
  private final EnergyFaceModeHolder faceModes;
  private final ItemFaceModeHolder itemFaceModes;
  private final MachineUpgradeHolder upgrades;
  private final ItemStackHandler inventory;
  private final LineState[] lines;
  private boolean autoBalance;

  public MultiLineProcessingMachineBlockEntity(
    BlockEntityType<?> type,
    BlockPos pos,
    BlockState state,
    MultiLineMachineKind kind,
    MachineProfile profile
  ) {
    super(type, pos, state);
    this.kind = kind;
    this.profile = profile;
    this.lineCount = profile.processingCapacity();
    this.inputsPerLine = kind.inputsPerLine();
    this.inputSlotCount = this.lineCount * this.inputsPerLine;
    this.outputSlotStart = this.inputSlotCount;
    this.outputSlotCount = this.lineCount;
    this.dischargeSlot = this.outputSlotStart + this.outputSlotCount;
    this.slotCount = this.dischargeSlot + 1;

    if (profile instanceof SmeltingMetallurgyMachineProfile smelt) {
      this.speedNumerator = smelt.speedNumerator();
      this.speedDenominator = smelt.speedDenominator();
    } else if (Math.abs(profile.processingSpeed() - 1.5D) < 1e-6D) {
      this.speedNumerator = 3;
      this.speedDenominator = 2;
    } else if (Math.abs(profile.processingSpeed() - 1.2D) < 1e-6D) {
      this.speedNumerator = 6;
      this.speedDenominator = 5;
    } else {
      this.speedNumerator = 1;
      this.speedDenominator = 1;
    }

    this.inventory = new ItemStackHandler(this.slotCount) {
      @Override
      protected void onContentsChanged(int slot) {
        MultiLineProcessingMachineBlockEntity.this.setChanged();
      }
    };
    this.energyStorage = new ModEnergyStorage(
      profile.energyCapacity(),
      profile.maxEnergyInput(),
      0L,
      this::setChanged
    );
    this.faceModes = EnergyFaceModeHolder.inputOnly(
      this,
      this.energyStorage,
      this::setChanged
    );
    this.itemFaceModes = new ItemFaceModeHolder(
      this,
      EnergyFaceMode.INPUT_OUTPUT,
      this.inventory,
      0,
      this.inputSlotCount,
      this.outputSlotStart,
      this.outputSlotCount,
      this::setChanged
    );
    this.upgrades = new MachineUpgradeHolder(this::onUpgradesChanged);
    this.lines = new LineState[this.lineCount];
    for (int index = 0; index < this.lineCount; index++) {
      this.lines[index] = kind.createLineState();
    }
  }

  private void onUpgradesChanged() {
    this.energyStorage.setCapacity(getCapacity());
    setChanged();
  }

  @Override
  public MachineUpgradeHolder getUpgradeHolder() {
    return this.upgrades;
  }

  public MultiLineMachineKind getKind() {
    return this.kind;
  }

  public MachineProfile getProfile() {
    return this.profile;
  }

  public int getLineCount() {
    return this.lineCount;
  }

  public boolean isAutoBalanceEnabled() {
    return this.autoBalance;
  }

  public void setAutoBalanceEnabled(boolean enabled) {
    if (this.autoBalance != enabled) {
      this.autoBalance = enabled;
      setChanged();
    }
  }

  public int getInputSlotCount() {
    return this.inputSlotCount;
  }

  public int getOutputSlotStart() {
    return this.outputSlotStart;
  }

  public int getDischargeSlot() {
    return this.dischargeSlot;
  }

  public int getSlotCount() {
    return this.slotCount;
  }

  public void tick() {
    if (this.level == null || this.level.isClientSide) {
      return;
    }
    this.upgrades.tryInstallFromSlot();
    if (this.autoBalance && this.lineCount > 1) {
      MachineAutoBalanceHelper.balanceColumns(
        this.inventory,
        this.lineCount,
        this.inputsPerLine
      );
    }
    int speedCount = this.upgrades.getCount(MachineUpgradeType.SPEED);
    int energyCount = this.upgrades.getCount(
      MachineUpgradeType.ENERGY_CONSUMPTION
    );
    int maxBatch = MachineUpgradeTable.batchSize(
      this.upgrades.getCount(MachineUpgradeType.BATCH)
    );
    for (int lineIndex = 0; lineIndex < this.lineCount; lineIndex++) {
      this.lines[lineIndex].processTick(
        this.level,
        this,
        this.inventory,
        lineIndex * this.inputsPerLine,
        this.outputSlotStart + lineIndex,
        this.profile,
        this.speedNumerator,
        this.speedDenominator,
        speedCount,
        energyCount,
        maxBatch,
        this::tryConsumeEnergy,
        this::setChanged
      );
    }
    dischargeSlot();
    ItemFaceTransfer.transferFaces(
      this.level,
      this.worldPosition,
      this,
      this.inventory,
      0,
      this.inputSlotCount,
      this.outputSlotStart,
      this.outputSlotCount
    );
  }

  private boolean tryConsumeEnergy(int amount) {
    if (this.energyStorage.getEnergyStoredLong() < amount) {
      return false;
    }
    this.energyStorage.consumeEnergy(amount);
    return true;
  }

  private void dischargeSlot() {
    ItemStack stack = this.inventory.getStackInSlot(this.dischargeSlot);
    if (stack.isEmpty()) {
      return;
    }
    IEnergyStorage itemEnergy = stack.getCapability(
      Capabilities.EnergyStorage.ITEM
    );
    if (itemEnergy == null || !itemEnergy.canExtract()) {
      return;
    }

    long space = getCapacity() - this.energyStorage.getEnergyStoredLong();
    if (space <= 0L) {
      return;
    }
    int request = (int) Math.min(
      Math.min(space, this.profile.maxEnergyInput()),
      Integer.MAX_VALUE
    );
    int available = itemEnergy.extractEnergy(request, true);
    if (available <= 0) {
      return;
    }
    int accepted = this.energyStorage.receiveEnergy(available, true);
    if (accepted <= 0) {
      return;
    }

    int extracted = itemEnergy.extractEnergy(accepted, false);
    if (extracted <= 0) {
      return;
    }
    int inserted = this.energyStorage.receiveEnergy(extracted, false);
    if (inserted < extracted) {
      itemEnergy.receiveEnergy(extracted - inserted, false);
    }
    if (inserted > 0) {
      setChanged();
    }
  }

  public IEnergyStorage getEnergyStorageForSide(@Nullable Direction side) {
    return this.faceModes.getStorageForSide(side);
  }

  public IItemHandler getItemHandlerForSide(@Nullable Direction side) {
    return this.itemFaceModes.getHandlerForSide(side);
  }

  @Override
  public EnergyFaceMode getRelativeItemFaceMode(EnergyRelativeFace face) {
    return this.itemFaceModes.get(face);
  }

  @Override
  public void setRelativeItemFaceMode(
    EnergyRelativeFace face,
    EnergyFaceMode mode
  ) {
    this.itemFaceModes.set(face, mode);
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
  public boolean allowsMode(EnergyFaceMode mode) {
    return this.faceModes.allowsMode(mode);
  }

  public long getEnergyStoredLong() {
    return this.energyStorage.getEnergyStoredLong();
  }

  public long getCapacity() {
    return MachineUpgradeTable.effectiveEnergyCapacity(
      this.profile.energyCapacity(),
      this.upgrades.getCount(MachineUpgradeType.ENERGY_STORAGE)
    );
  }

  public void setEnergyStored(long value) {
    this.energyStorage.setEnergyStored(value);
  }

  public int getProgress(int lineIndex) {
    if (lineIndex < 0 || lineIndex >= this.lineCount) {
      return 0;
    }
    return this.lines[lineIndex].getProgress();
  }

  public int getMaxProgress(int lineIndex) {
    if (lineIndex < 0 || lineIndex >= this.lineCount) {
      return 0;
    }
    return this.lines[lineIndex].getMaxProgress();
  }

  public boolean hasProgress() {
    for (LineState line : this.lines) {
      if (line.hasProgress()) {
        return true;
      }
    }
    return false;
  }

  public boolean hasCustomDropData() {
    return (
      this.energyStorage.getEnergyStoredLong() > 0L ||
      !isEmpty() ||
      hasProgress() ||
      hasNonDefaultFaceModes() ||
      this.itemFaceModes.hasNonDefaultModes() ||
      this.upgrades.hasNonDefaultState()
    );
  }

  public ItemStackHandler getInventory() {
    return this.inventory;
  }

  @Override
  public int getContainerSize() {
    return this.slotCount;
  }

  @Override
  public boolean isEmpty() {
    for (int slot = 0; slot < this.slotCount; slot++) {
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
    for (int slot = 0; slot < this.slotCount; slot++) {
      this.inventory.setStackInSlot(slot, ItemStack.EMPTY);
    }
  }

  @Override
  public Component getDisplayName() {
    return getBlockState().getBlock().getName();
  }

  @Override
  public MultiLineProcessingMachineMenu createMenu(
    int containerId,
    Inventory playerInventory,
    Player player
  ) {
    return new MultiLineProcessingMachineMenu(
      containerId,
      playerInventory,
      this
    );
  }

  @Override
  protected void collectImplicitComponents(
    DataComponentMap.Builder components
  ) {
    super.collectImplicitComponents(components);
    if (!hasCustomDropData()) {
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
    tag.remove("energy");
    tag.remove("inventory");
    for (int lineIndex = 0; lineIndex < this.lineCount; lineIndex++) {
      tag.remove("recipe" + lineIndex);
      tag.remove("progress" + lineIndex);
      tag.remove("batch" + lineIndex);
    }
    tag.remove(EnergyFaceModeHolder.TAG_KEY);
    tag.remove(ItemFaceModeHolder.TAG_KEY);
    tag.remove(MachineUpgradeHolder.TAG_KEY);
    tag.remove(MachineAutoBalanceHelper.TAG_AUTO_BALANCE);
  }

  @Override
  public void saveAdditional(
    CompoundTag tag,
    HolderLookup.Provider registries
  ) {
    super.saveAdditional(tag, registries);
    tag.putLong("energy", this.energyStorage.getEnergyStoredLong());
    tag.put("inventory", this.inventory.serializeNBT(registries));
    for (int lineIndex = 0; lineIndex < this.lineCount; lineIndex++) {
      this.lines[lineIndex].saveTo(
        tag,
        "recipe" + lineIndex,
        "progress" + lineIndex,
        "batch" + lineIndex
      );
    }
    this.faceModes.save(tag);
    this.itemFaceModes.save(tag);
    this.upgrades.save(tag, registries);
    if (this.autoBalance) {
      tag.putBoolean(MachineAutoBalanceHelper.TAG_AUTO_BALANCE, true);
    }
  }

  @Override
  public void loadAdditional(
    CompoundTag tag,
    HolderLookup.Provider registries
  ) {
    super.loadAdditional(tag, registries);
    this.upgrades.load(tag, registries);
    this.autoBalance = tag.getBoolean(
      MachineAutoBalanceHelper.TAG_AUTO_BALANCE
    );
    this.energyStorage.setCapacity(getCapacity());
    this.energyStorage.setEnergyStored(
      MachineStateSupport.clampEnergy(tag.getLong("energy"), getCapacity())
    );
    if (tag.contains("inventory")) {
      this.inventory.deserializeNBT(registries, tag.getCompound("inventory"));
    }
    MachineStateSupport.sanitizeInventory(this.inventory, this.slotCount);
    for (int lineIndex = 0; lineIndex < this.lineCount; lineIndex++) {
      this.lines[lineIndex].loadFrom(
        tag,
        "recipe" + lineIndex,
        "progress" + lineIndex,
        "batch" + lineIndex
      );
    }
    this.faceModes.load(tag);
    this.itemFaceModes.load(tag);
  }
}
