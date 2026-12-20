/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.blockentity;

import aestastel.coraconic.common.block.SystemInstallerBlock;
import aestastel.coraconic.common.energy.EnergyFaceConfigurable;
import aestastel.coraconic.common.energy.EnergyFaceMode;
import aestastel.coraconic.common.energy.EnergyFaceModeHolder;
import aestastel.coraconic.common.energy.EnergyRelativeFace;
import aestastel.coraconic.common.energy.ModEnergyStorage;
import aestastel.coraconic.common.item.ModDataComponents;
import aestastel.coraconic.common.item.suite.SuiteCoreKitItem;
import aestastel.coraconic.common.machine.upgrade.MachineUpgradeConfigurable;
import aestastel.coraconic.common.machine.upgrade.MachineUpgradeHolder;
import aestastel.coraconic.common.machine.upgrade.MachineUpgradeTable;
import aestastel.coraconic.common.machine.upgrade.MachineUpgradeType;
import aestastel.coraconic.common.menu.SystemInstallerMenu;
import aestastel.coraconic.common.suite.EquipmentSuiteData;
import aestastel.coraconic.common.suite.SuiteCompatibility;
import aestastel.coraconic.common.suite.SuiteMaterialTier;
import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

/**
 * 系统安装器方块实体：管理 640,000 FE 缓存、相对面能量输入、放电槽抽电、
 * 主系统安装/高阶覆盖升级进度以及无损卸载逻辑。
 */
public class SystemInstallerBlockEntity
  extends BlockEntity
  implements
    Container,
    MenuProvider,
    EnergyFaceConfigurable,
    MachineUpgradeConfigurable
{

  public static final int SLOT_EQUIPMENT = 0;
  public static final int SLOT_CORE_KIT = 1;
  public static final int SLOT_RETURN = 2;
  public static final int SLOT_DISCHARGE = 3;
  public static final int SLOT_COUNT = 4;

  public static final long ENERGY_CAPACITY = 640_000L;
  public static final long MAX_ENERGY_INPUT = 10_000L;
  public static final EnumSet<MachineUpgradeType> SUPPORTED_UPGRADES =
    EnumSet.of(
      MachineUpgradeType.SPEED,
      MachineUpgradeType.ENERGY_STORAGE,
      MachineUpgradeType.ENERGY_CONSUMPTION
    );

  public static final int STATUS_IDLE = 0;
  public static final int STATUS_INSTALLING = 1;
  public static final int STATUS_NO_ENERGY = 2;
  public static final int STATUS_SAME_OR_LOWER_TIER = 3;
  public static final int STATUS_RETURN_FULL = 4;
  public static final int STATUS_UNINSTALL_BLOCKED_AUGMENTS = 5;

  private final ModEnergyStorage energyStorage;
  private final EnergyFaceModeHolder faceModes;
  private final MachineUpgradeHolder upgradeHolder;
  private int progress = 0;
  private int maxProgress = 0;
  private int statusCode = STATUS_IDLE;

  private final ItemStackHandler inventory = new ItemStackHandler(SLOT_COUNT) {
    @Override
    protected void onContentsChanged(int slot) {
      if (slot == SLOT_EQUIPMENT || slot == SLOT_CORE_KIT) {
        SystemInstallerBlockEntity.this.progress = 0;
        SystemInstallerBlockEntity.this.maxProgress = 0;
        SystemInstallerBlockEntity.this.statusCode = STATUS_IDLE;
      }
      SystemInstallerBlockEntity.this.setChanged();
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
      return switch (slot) {
        case SLOT_EQUIPMENT -> SuiteCompatibility.isCompatible(stack);
        case SLOT_CORE_KIT -> stack.getItem() instanceof SuiteCoreKitItem;
        case SLOT_RETURN -> false;
        case SLOT_DISCHARGE -> {
          IEnergyStorage itemEnergy = stack.getCapability(
            Capabilities.EnergyStorage.ITEM
          );
          yield itemEnergy != null && itemEnergy.canExtract();
        }
        default -> false;
      };
    }
  };

  public SystemInstallerBlockEntity(
    BlockEntityType<?> type,
    BlockPos pos,
    BlockState state
  ) {
    super(type, pos, state);
    this.energyStorage = new ModEnergyStorage(
      ENERGY_CAPACITY,
      MAX_ENERGY_INPUT,
      0L,
      this::setChanged
    );
    this.faceModes = EnergyFaceModeHolder.inputOnly(
      this,
      this.energyStorage,
      this::setChanged
    );
    this.upgradeHolder = new MachineUpgradeHolder(
      SUPPORTED_UPGRADES,
      this::onUpgradesChanged
    );
  }

  private void onUpgradesChanged() {
    this.energyStorage.setCapacity(getCapacity());
    setChanged();
  }

  public void tick() {
    if (this.level == null || this.level.isClientSide) {
      return;
    }

    chargeFromDischargeSlot();

    ItemStack equipment = this.inventory.getStackInSlot(SLOT_EQUIPMENT);
    ItemStack kitStack = this.inventory.getStackInSlot(SLOT_CORE_KIT);
    if (
      equipment.isEmpty() ||
      !SuiteCompatibility.isCompatible(equipment) ||
      kitStack.isEmpty() ||
      !(kitStack.getItem() instanceof SuiteCoreKitItem kitItem)
    ) {
      if (this.progress != 0 || this.maxProgress != 0) {
        this.progress = 0;
        this.maxProgress = 0;
        setChanged();
      }
      if (this.statusCode != STATUS_UNINSTALL_BLOCKED_AUGMENTS) {
        this.statusCode = STATUS_IDLE;
      }
      return;
    }

    SuiteMaterialTier targetTier = kitItem.getTier();
    EquipmentSuiteData existing = equipment.get(
      ModDataComponents.EQUIPMENT_SUITE.get()
    );

    if (existing != null && !targetTier.isHigherThan(existing.coreTier())) {
      this.progress = 0;
      this.maxProgress = 0;
      this.statusCode = STATUS_SAME_OR_LOWER_TIER;
      return;
    }

    int effectiveTicks = MachineUpgradeTable.effectiveProcessTime(
      targetTier.installTicks(),
      this.upgradeHolder.getCount(MachineUpgradeType.SPEED)
    );
    long effectiveTotalEnergy = MachineUpgradeTable.effectiveEnergyCost(
      targetTier.installEnergyTotal(),
      this.upgradeHolder.getCount(MachineUpgradeType.ENERGY_CONSUMPTION)
    );
    long costPerTick = (effectiveTotalEnergy + effectiveTicks - 1L) /
      effectiveTicks;
    if (costPerTick < 1L) {
      costPerTick = 1L;
    }

    if (existing != null && !canAcceptReturn(existing.coreTier().kitItem())) {
      this.maxProgress = effectiveTicks;
      this.statusCode = STATUS_RETURN_FULL;
      return;
    }

    this.maxProgress = effectiveTicks;
    if (this.energyStorage.getEnergyStoredLong() < costPerTick) {
      this.statusCode = STATUS_NO_ENERGY;
      return;
    }

    this.energyStorage.consumeEnergy(costPerTick);
    this.progress++;
    this.statusCode = STATUS_INSTALLING;

    if (this.progress >= this.maxProgress) {
      // 消耗 1 个主系统套件
      kitStack.shrink(1);
      if (kitStack.isEmpty()) {
        this.inventory.setStackInSlot(SLOT_CORE_KIT, ItemStack.EMPTY);
      }

      if (existing != null) {
        // 高阶覆盖升级：返还旧主系统套件并原样保留已安装增强列表与槽位位置
        insertReturnKit(existing.coreTier().kitItem());
        equipment.set(
          ModDataComponents.EQUIPMENT_SUITE.get(),
          existing.upgradedTo(targetTier)
        );
      } else {
        equipment.set(
          ModDataComponents.EQUIPMENT_SUITE.get(),
          EquipmentSuiteData.empty(targetTier)
        );
      }

      this.progress = 0;
      this.maxProgress = 0;
      this.statusCode = STATUS_IDLE;
    }
    setChanged();
  }

  private void chargeFromDischargeSlot() {
    ItemStack stack = this.inventory.getStackInSlot(SLOT_DISCHARGE);
    if (stack.isEmpty()) {
      return;
    }
    long space = getCapacity() - this.energyStorage.getEnergyStoredLong();
    if (space <= 0L) {
      return;
    }
    IEnergyStorage itemEnergy = stack.getCapability(
      Capabilities.EnergyStorage.ITEM
    );
    if (itemEnergy == null || !itemEnergy.canExtract()) {
      return;
    }
    int toPull = (int) Math.min(Math.min(space, MAX_ENERGY_INPUT), Integer.MAX_VALUE);
    int pulled = itemEnergy.extractEnergy(toPull, false);
    if (pulled > 0) {
      this.energyStorage.setEnergyStored(
        this.energyStorage.getEnergyStoredLong() + pulled
      );
      setChanged();
    }
  }

  public boolean canAcceptReturn(Item kitItem) {
    ItemStack current = this.inventory.getStackInSlot(SLOT_RETURN);
    if (current.isEmpty()) {
      return true;
    }
    return (
      current.is(kitItem) &&
      current.getCount() < current.getMaxStackSize()
    );
  }

  private void insertReturnKit(Item kitItem) {
    ItemStack current = this.inventory.getStackInSlot(SLOT_RETURN);
    if (current.isEmpty()) {
      this.inventory.setStackInSlot(SLOT_RETURN, new ItemStack(kitItem, 1));
    } else if (current.is(kitItem) && current.getCount() < current.getMaxStackSize()) {
      current.grow(1);
    }
  }

  public boolean canUninstallCore() {
    if (isInstalling()) {
      return false;
    }
    ItemStack equipment = this.inventory.getStackInSlot(SLOT_EQUIPMENT);
    if (equipment.isEmpty()) {
      return false;
    }
    EquipmentSuiteData data = equipment.get(
      ModDataComponents.EQUIPMENT_SUITE.get()
    );
    if (data == null || data.hasAnyAugment()) {
      return false;
    }
    return canAcceptReturn(data.coreTier().kitItem());
  }

  /**
   * 手动无损卸载当前装备槽中装备的主系统，并将原套件退入返还槽。
   */
  public boolean tryUninstallCore() {
    if (isInstalling()) {
      return false;
    }
    ItemStack equipment = this.inventory.getStackInSlot(SLOT_EQUIPMENT);
    if (equipment.isEmpty()) {
      return false;
    }
    EquipmentSuiteData data = equipment.get(
      ModDataComponents.EQUIPMENT_SUITE.get()
    );
    if (data == null) {
      return false;
    }
    if (data.hasAnyAugment()) {
      this.statusCode = STATUS_UNINSTALL_BLOCKED_AUGMENTS;
      setChanged();
      return false;
    }
    Item returnItem = data.coreTier().kitItem();
    if (!canAcceptReturn(returnItem)) {
      this.statusCode = STATUS_RETURN_FULL;
      setChanged();
      return false;
    }
    equipment.remove(ModDataComponents.EQUIPMENT_SUITE.get());
    insertReturnKit(returnItem);
    this.statusCode = STATUS_IDLE;
    setChanged();
    return true;
  }

  public boolean isInstalling() {
    return this.progress > 0;
  }

  public boolean hasProgress() {
    return this.progress > 0;
  }

  public int getProgress() {
    return this.progress;
  }

  public int getMaxProgress() {
    return this.maxProgress;
  }

  public int getStatusCode() {
    return this.statusCode;
  }

  public long getEnergyStoredLong() {
    return this.energyStorage.getEnergyStoredLong();
  }

  public void setEnergyStored(long energy) {
    this.energyStorage.setEnergyStored(energy);
  }

  public long getCapacity() {
    return MachineUpgradeTable.effectiveEnergyCapacity(
      ENERGY_CAPACITY,
      this.upgradeHolder.getCount(MachineUpgradeType.ENERGY_STORAGE)
    );
  }

  @Override
  public MachineUpgradeHolder getUpgradeHolder() {
    return this.upgradeHolder;
  }

  @Override
  public java.util.Set<MachineUpgradeType> getSupportedUpgrades() {
    return this.upgradeHolder.getSupportedTypes();
  }

  public IEnergyStorage getEnergyStorageForSide(@Nullable Direction side) {
    return this.faceModes.getStorageForSide(side);
  }

  public ItemStackHandler getInventory() {
    return this.inventory;
  }

  // --- EnergyFaceConfigurable ---

  @Override
  public Direction getFacing() {
    BlockState state = getBlockState();
    return state.hasProperty(SystemInstallerBlock.FACING)
      ? state.getValue(SystemInstallerBlock.FACING)
      : Direction.NORTH;
  }

  @Override
  public EnergyFaceMode getRelativeFaceMode(EnergyRelativeFace face) {
    return this.faceModes.get(face);
  }

  @Override
  public void setRelativeFaceMode(EnergyRelativeFace face, EnergyFaceMode mode) {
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

  // --- MenuProvider ---

  @Override
  public Component getDisplayName() {
    return Component.translatable("block.coraconic.system_installer");
  }

  @Override
  public @Nullable AbstractContainerMenu createMenu(
    int containerId,
    Inventory playerInventory,
    Player player
  ) {
    return new SystemInstallerMenu(containerId, playerInventory, this);
  }

  // --- Container ---

  @Override
  public int getContainerSize() {
    return SLOT_COUNT;
  }

  @Override
  public boolean isEmpty() {
    for (int i = 0; i < SLOT_COUNT; i++) {
      if (!this.inventory.getStackInSlot(i).isEmpty()) {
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
    ItemStack stack = this.inventory.getStackInSlot(slot);
    if (stack.isEmpty() || amount <= 0) {
      return ItemStack.EMPTY;
    }
    ItemStack split = stack.split(amount);
    if (stack.isEmpty()) {
      this.inventory.setStackInSlot(slot, ItemStack.EMPTY);
    } else {
      if (slot == SLOT_EQUIPMENT || slot == SLOT_CORE_KIT) {
        this.progress = 0;
        this.maxProgress = 0;
        this.statusCode = STATUS_IDLE;
      }
      setChanged();
    }
    return split;
  }

  @Override
  public ItemStack removeItemNoUpdate(int slot) {
    ItemStack stack = this.inventory.getStackInSlot(slot);
    if (stack.isEmpty()) {
      return ItemStack.EMPTY;
    }
    this.inventory.setStackInSlot(slot, ItemStack.EMPTY);
    return stack;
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
    for (int i = 0; i < SLOT_COUNT; i++) {
      this.inventory.setStackInSlot(i, ItemStack.EMPTY);
    }
  }

  @Override
  public boolean canPlaceItem(int slot, ItemStack stack) {
    return this.inventory.isItemValid(slot, stack);
  }

  // --- NBT ---

  @Override
  protected void saveAdditional(
    CompoundTag tag,
    HolderLookup.Provider registries
  ) {
    super.saveAdditional(tag, registries);
    tag.put("Inventory", this.inventory.serializeNBT(registries));
    tag.putLong("Energy", this.energyStorage.getEnergyStoredLong());
    tag.putInt("Progress", this.progress);
    tag.putInt("MaxProgress", this.maxProgress);
    this.faceModes.save(tag);
    this.upgradeHolder.save(tag, registries);
  }

  @Override
  protected void loadAdditional(
    CompoundTag tag,
    HolderLookup.Provider registries
  ) {
    super.loadAdditional(tag, registries);
    this.upgradeHolder.load(tag, registries);
    this.energyStorage.setCapacity(getCapacity());
    if (tag.contains("Inventory")) {
      this.inventory.deserializeNBT(registries, tag.getCompound("Inventory"));
    }
    this.energyStorage.setEnergyStored(tag.getLong("Energy"));
    this.progress = Math.max(0, tag.getInt("Progress"));
    this.maxProgress = Math.max(0, tag.getInt("MaxProgress"));
    this.faceModes.load(tag);
  }
}
