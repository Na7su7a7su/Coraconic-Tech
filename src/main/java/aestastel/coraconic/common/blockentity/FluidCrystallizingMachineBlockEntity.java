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
import aestastel.coraconic.common.fluid.FluidFaceModeHolder;
import aestastel.coraconic.common.fluid.FluidIOConfigurable;
import aestastel.coraconic.common.item.ItemFaceConfigurable;
import aestastel.coraconic.common.item.ItemFaceModeHolder;
import aestastel.coraconic.common.item.ItemFaceTransfer;
import aestastel.coraconic.common.machine.MachineAutoBalanceHelper;
import aestastel.coraconic.common.machine.SimpleMachineProfile;
import aestastel.coraconic.common.machine.upgrade.MachineBatchSupport;
import aestastel.coraconic.common.machine.upgrade.MachineUpgradeConfigurable;
import aestastel.coraconic.common.machine.upgrade.MachineUpgradeHolder;
import aestastel.coraconic.common.machine.upgrade.MachineUpgradeTable;
import aestastel.coraconic.common.machine.upgrade.MachineUpgradeType;
import aestastel.coraconic.common.menu.FluidCrystallizingMachineMenu;
import aestastel.coraconic.common.recipe.FluidCrystallizingRecipe;
import aestastel.coraconic.common.recipe.FluidCrystallizingRecipeInput;
import aestastel.coraconic.common.recipe.ModRecipes;
import aestastel.coraconic.common.recipe.RecipeProcessState;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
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
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.FluidActionResult;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

/**
 * 流体结晶器 方块实体。
 *
 * <p>每个线程拥有 1 个独立流体输入槽（FluidTank）、1 个容器物品输入槽（将储存流体的容器
 * 灌入对应流体槽）与 1 个物品输出槽；整机共享 1 个能源物品放电槽、能量缓存与四种标准升级插件。
 *
 * <p>Fluid Crystallizer block entity. Each thread has 1 fluid input tank,
 * 1 container item input slot that drains into that tank, and 1 item output slot.
 * Shares 1 energy-item discharge slot, an energy buffer, and 4 standard upgrades.
 */
public class FluidCrystallizingMachineBlockEntity
  extends BlockEntity
  implements
    Container,
    MenuProvider,
    EnergyFaceConfigurable,
    ItemFaceConfigurable,
    FluidIOConfigurable,
    MachineUpgradeConfigurable
{

  private final SimpleMachineProfile profile;
  private final int threadCount;
  private final int tankCapacity;
  private final int energySlot;
  private final int slotCount;

  private final ModEnergyStorage energyStorage;
  private final EnergyFaceModeHolder faceModes;
  private final ItemFaceModeHolder itemFaceModes;
  private final FluidFaceModeHolder fluidFaceModes;
  private final MachineUpgradeHolder upgrades;
  private final ItemStackHandler inventory;
  private final FluidTank[] tanks;
  private final IFluidHandler compositeFluidHandler;
  private final FluidStack[] lastSyncedFluids;
  private final List<
    RecipeProcessState<FluidCrystallizingRecipeInput, FluidCrystallizingRecipe>
  > processStates;
  private final int[] batchSizes;
  private boolean autoBalance;
  private boolean tanksDirtyForSync = false;

  public FluidCrystallizingMachineBlockEntity(
    BlockEntityType<?> type,
    BlockPos pos,
    BlockState state,
    SimpleMachineProfile profile,
    int tankCapacity
  ) {
    super(type, pos, state);
    this.profile = profile;
    this.threadCount = Math.max(1, profile.processingCapacity());
    this.tankCapacity = tankCapacity;
    this.energySlot = this.threadCount * 2;
    this.slotCount = this.threadCount * 2 + 1;

    this.inventory = new ItemStackHandler(this.slotCount) {
      @Override
      protected void onContentsChanged(int slot) {
        FluidCrystallizingMachineBlockEntity.this.setChanged();
      }
    };

    this.tanks = new FluidTank[this.threadCount];
    this.lastSyncedFluids = new FluidStack[this.threadCount];
    this.processStates = new ArrayList<>(this.threadCount);
    this.batchSizes = new int[this.threadCount];

    for (int i = 0; i < this.threadCount; i++) {
      final int lineIndex = i;
      this.lastSyncedFluids[i] = FluidStack.EMPTY;
      this.tanks[i] = new FluidTank(tankCapacity) {
        @Override
        protected void onContentsChanged() {
          FluidCrystallizingMachineBlockEntity.this.onTankChanged(lineIndex);
        }
      };
      this.processStates.add(new RecipeProcessState<>(0));
      this.batchSizes[i] = 1;
    }

    this.compositeFluidHandler = new IFluidHandler() {
      @Override
      public int getTanks() {
        return tanks.length;
      }

      @Override
      public FluidStack getFluidInTank(int tank) {
        return (tank >= 0 && tank < tanks.length)
          ? tanks[tank].getFluid()
          : FluidStack.EMPTY;
      }

      @Override
      public int getTankCapacity(int tank) {
        return (tank >= 0 && tank < tanks.length)
          ? tanks[tank].getCapacity()
          : 0;
      }

      @Override
      public boolean isFluidValid(int tank, FluidStack stack) {
        return (
          tank >= 0 &&
          tank < tanks.length &&
          tanks[tank].isFluidValid(stack)
        );
      }

      @Override
      public int fill(FluidStack resource, FluidAction action) {
        if (resource.isEmpty()) {
          return 0;
        }
        // First pass: fill any tank already holding the same fluid.
        for (FluidTank tank : tanks) {
          FluidStack current = tank.getFluid();
          if (
            !current.isEmpty() &&
            FluidStack.isSameFluidSameComponents(current, resource) &&
            tank.getSpace() > 0
          ) {
            return tank.fill(resource, action);
          }
        }
        // Second pass: fill the first empty tank.
        for (FluidTank tank : tanks) {
          if (tank.isEmpty()) {
            return tank.fill(resource, action);
          }
        }
        return 0;
      }

      @Override
      public FluidStack drain(FluidStack resource, FluidAction action) {
        return FluidStack.EMPTY;
      }

      @Override
      public FluidStack drain(int maxDrain, FluidAction action) {
        return FluidStack.EMPTY;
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
      this.threadCount,
      this.threadCount,
      this.threadCount,
      this::setChanged
    );
    this.fluidFaceModes = FluidFaceModeHolder.inputOnly(
      this,
      this.compositeFluidHandler,
      this::setChanged
    );
    this.upgrades = new MachineUpgradeHolder(this::onUpgradesChanged);
  }

  private void onUpgradesChanged() {
    this.energyStorage.setCapacity(getCapacity());
    setChanged();
  }

  private void onTankChanged(int lineIndex) {
    setChanged();
    if (this.level != null && !this.level.isClientSide) {
      FluidStack current = this.tanks[lineIndex].getFluid();
      FluidStack last = this.lastSyncedFluids[lineIndex];
      boolean changed =
        (current.isEmpty() != last.isEmpty()) ||
        (current.getAmount() != last.getAmount()) ||
        (!current.isEmpty() &&
          !FluidStack.isSameFluidSameComponents(current, last));
      if (changed) {
        this.lastSyncedFluids[lineIndex] = current.copy();
        this.tanksDirtyForSync = true;
      }
    }
  }

  public void tick() {
    if (this.level == null || this.level.isClientSide) {
      return;
    }
    this.upgrades.tryInstallFromSlot();
    if (this.autoBalance && this.threadCount > 1) {
      MachineAutoBalanceHelper.balanceColumns(
        this.inventory,
        this.threadCount,
        1
      );
    }
    for (int line = 0; line < this.threadCount; line++) {
      drainContainerIntoTank(line);
      processLine(line);
    }
    dischargeEnergySlot();
    ItemFaceTransfer.transferFaces(
      this.level,
      this.worldPosition,
      this,
      this.inventory,
      0,
      this.threadCount,
      this.threadCount,
      this.threadCount
    );
    if (this.tanksDirtyForSync) {
      this.tanksDirtyForSync = false;
      this.level.sendBlockUpdated(
        this.worldPosition,
        getBlockState(),
        getBlockState(),
        Block.UPDATE_CLIENTS
      );
    }
  }

  private void drainContainerIntoTank(int line) {
    ItemStack stack = this.inventory.getStackInSlot(line);
    FluidTank tank = this.tanks[line];
    if (stack.isEmpty() || tank.getSpace() <= 0) {
      return;
    }
    int maxDrain = Math.min(this.tankCapacity, tank.getSpace());
    if (stack.getCount() == 1) {
      FluidActionResult result = FluidUtil.tryEmptyContainer(
        stack,
        tank,
        maxDrain,
        null,
        true
      );
      if (result.isSuccess()) {
        this.inventory.setStackInSlot(line, result.getResult());
      }
      return;
    }
    ItemStack single = stack.copyWithCount(1);
    FluidActionResult sim = FluidUtil.tryEmptyContainer(
      single,
      tank,
      maxDrain,
      null,
      false
    );
    if (sim.isSuccess() && sim.getResult().isEmpty()) {
      FluidActionResult exec = FluidUtil.tryEmptyContainer(
        single,
        tank,
        maxDrain,
        null,
        true
      );
      if (exec.isSuccess()) {
        stack.shrink(1);
        this.inventory.setStackInSlot(line, stack);
      }
    }
  }

  private void processLine(int line) {
    FluidTank tank = this.tanks[line];
    int outputSlot = this.threadCount + line;
    RecipeProcessState<FluidCrystallizingRecipeInput, FluidCrystallizingRecipe> state =
      this.processStates.get(line);
    FluidCrystallizingRecipeInput input = new FluidCrystallizingRecipeInput(
      tank.getFluid()
    );

    if (!state.hasRecipe() && state.getRecipeId() != null) {
      state.restore(
        this.level,
        ModRecipes.FLUID_CRYSTALLIZING_TYPE.get(),
        input,
        recipe ->
          MachineUpgradeTable.effectiveProcessTime(
            Math.max(
              1,
              (int) Math.round(recipe.time() / this.profile.processingSpeed())
            ),
            this.upgrades.getCount(MachineUpgradeType.SPEED)
          )
      );
    }

    if (state.hasRecipe()) {
      FluidCrystallizingRecipe active = state.getRecipe();
      int requiredFluid = active.fluid().amount() * this.batchSizes[line];
      boolean valid =
        active.matches(input, this.level) &&
        tank.getFluidAmount() >= requiredFluid;
      if (!valid) {
        resetLine(line);
      }
    }

    if (!state.hasRecipe()) {
      RecipeHolder<FluidCrystallizingRecipe> holder = this.level
        .getRecipeManager()
        .getRecipeFor(
          ModRecipes.FLUID_CRYSTALLIZING_TYPE.get(),
          input,
          this.level
        )
        .orElse(null);
      if (holder == null) {
        resetLineProgressOnly(line);
        return;
      }
      FluidCrystallizingRecipe matched = holder.value();
      ItemStack preview = matched.assemble(input, this.level.registryAccess());
      int outCap = MachineBatchSupport.outputCapacityBatches(
        this.inventory.getStackInSlot(outputSlot),
        preview
      );
      if (outCap <= 0) {
        resetLineProgressOnly(line);
        return;
      }
      int maxBatch = MachineUpgradeTable.batchSize(
        this.upgrades.getCount(MachineUpgradeType.BATCH)
      );
      int fluidPerBatch = Math.max(1, matched.fluid().amount());
      int fluidBatches = tank.getFluidAmount() / fluidPerBatch;
      if (fluidBatches <= 0) {
        resetLineProgressOnly(line);
        return;
      }
      this.batchSizes[line] = Math.max(
        1,
        Math.min(maxBatch, Math.min(fluidBatches, outCap))
      );
      int baseTime = Math.max(
        1,
        (int) Math.round(matched.time() / this.profile.processingSpeed())
      );
      state.select(
        holder,
        MachineUpgradeTable.effectiveProcessTime(
          baseTime,
          this.upgrades.getCount(MachineUpgradeType.SPEED)
        )
      );
      setChanged();
    }

    FluidCrystallizingRecipe recipe = state.getRecipe();
    if (recipe == null) {
      resetLine(line);
      return;
    }

    ItemStack preview = recipe.assemble(input, this.level.registryAccess());
    if (
      MachineBatchSupport.outputCapacityBatches(
        this.inventory.getStackInSlot(outputSlot),
        preview
      ) < this.batchSizes[line]
    ) {
      return;
    }

    int energyForTick = MachineUpgradeTable.effectiveEnergyPerTick(
      recipe.energyForTick(state.getProgress()) * this.batchSizes[line],
      this.upgrades.getCount(MachineUpgradeType.ENERGY_CONSUMPTION)
    );
    if (
      energyForTick > 0 &&
      this.energyStorage.getEnergyStoredLong() < energyForTick
    ) {
      return;
    }
    if (energyForTick > 0) {
      this.energyStorage.consumeEnergy(energyForTick);
    }

    state.addProgress(1);
    setChanged();

    if (state.getProgress() >= state.getMaxProgress()) {
      int totalFluid = recipe.fluid().amount() * this.batchSizes[line];
      FluidStack drained = tank.drain(totalFluid, IFluidHandler.FluidAction.SIMULATE);
      if (drained.getAmount() < totalFluid) {
        resetLine(line);
        return;
      }
      tank.drain(totalFluid, IFluidHandler.FluidAction.EXECUTE);
      MachineBatchSupport.insertBatchOutput(
        this.inventory,
        outputSlot,
        preview,
        this.batchSizes[line]
      );
      resetLine(line);
    }
  }

  private void resetLine(int line) {
    RecipeProcessState<?, ?> state = this.processStates.get(line);
    if (
      state.hasRecipe() ||
      state.hasProgress() ||
      state.getMaxProgress() != 0 ||
      this.batchSizes[line] != 1
    ) {
      state.reset();
      this.batchSizes[line] = 1;
      setChanged();
    }
  }

  private void resetLineProgressOnly(int line) {
    RecipeProcessState<?, ?> state = this.processStates.get(line);
    if (
      state.hasProgress() ||
      state.getMaxProgress() != 0 ||
      this.batchSizes[line] != 1
    ) {
      state.resetProgressOnly();
      this.batchSizes[line] = 1;
      setChanged();
    }
  }

  private void dischargeEnergySlot() {
    ItemStack stack = this.inventory.getStackInSlot(this.energySlot);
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
      this.setChanged();
    }
  }

  public int getThreadCount() {
    return this.threadCount;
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

  public int getTankCapacity() {
    return this.tankCapacity;
  }

  public int getEnergySlotIndex() {
    return this.energySlot;
  }

  public FluidStack getFluidInLine(int line) {
    if (line < 0 || line >= this.threadCount) {
      return FluidStack.EMPTY;
    }
    return this.tanks[line].getFluid();
  }

  public FluidTank getTank(int line) {
    return this.tanks[line];
  }

  public int getLineProgress(int line) {
    return (line >= 0 && line < this.threadCount)
      ? this.processStates.get(line).getProgress()
      : 0;
  }

  public int getLineMaxProgress(int line) {
    return (line >= 0 && line < this.threadCount)
      ? this.processStates.get(line).getMaxProgress()
      : 0;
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

  public SimpleMachineProfile getProfile() {
    return this.profile;
  }

  public boolean hasPreservableState() {
    if (this.energyStorage.getEnergyStoredLong() > 0L || !isEmpty()) {
      return true;
    }
    for (FluidTank tank : this.tanks) {
      if (!tank.isEmpty()) {
        return true;
      }
    }
    return (
      hasNonDefaultFaceModes() ||
      this.itemFaceModes.hasNonDefaultModes() ||
      this.fluidFaceModes.hasNonDefaultModes() ||
      this.upgrades.hasNonDefaultState()
    );
  }

  @Override
  public MachineUpgradeHolder getUpgradeHolder() {
    return this.upgrades;
  }

  public IEnergyStorage getEnergyStorageForSide(@Nullable Direction side) {
    return this.faceModes.getStorageForSide(side);
  }

  public IItemHandler getItemHandlerForSide(@Nullable Direction side) {
    return this.itemFaceModes.getHandlerForSide(side);
  }

  public IFluidHandler getFluidHandlerForSide(@Nullable Direction side) {
    return this.fluidFaceModes.getHandlerForSide(side);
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
  public EnergyFaceMode getRelativeFluidFaceMode(EnergyRelativeFace face) {
    return this.fluidFaceModes.get(face);
  }

  @Override
  public void setRelativeFluidFaceMode(
    EnergyRelativeFace face,
    EnergyFaceMode mode
  ) {
    this.fluidFaceModes.set(face, mode);
  }

  @Override
  public EnergyFaceMode getDefaultFluidFaceMode() {
    return this.fluidFaceModes.getDefaultMode();
  }

  @Override
  public boolean allowsFluidMode(EnergyFaceMode mode) {
    return this.fluidFaceModes.allowsMode(mode);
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
  public FluidCrystallizingMachineMenu createMenu(
    int containerId,
    Inventory playerInventory,
    Player player
  ) {
    return new FluidCrystallizingMachineMenu(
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
    if (!hasPreservableState() || this.level == null) {
      return;
    }
    CompoundTag tag = new CompoundTag();
    saveAdditional(tag, this.level.registryAccess());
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
    tag.remove("tanks");
    tag.remove("lines");
    tag.remove(EnergyFaceModeHolder.TAG_KEY);
    tag.remove(ItemFaceModeHolder.TAG_KEY);
    tag.remove(FluidFaceModeHolder.TAG_KEY);
    tag.remove(MachineUpgradeHolder.TAG_KEY);
  }

  @Override
  public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
    CompoundTag tag = new CompoundTag();
    saveTanks(tag, registries);
    return tag;
  }

  @Nullable
  @Override
  public Packet<ClientGamePacketListener> getUpdatePacket() {
    return ClientboundBlockEntityDataPacket.create(this);
  }

  private void saveTanks(CompoundTag tag, HolderLookup.Provider registries) {
    ListTag tankList = new ListTag();
    for (FluidTank tank : this.tanks) {
      CompoundTag tankTag = new CompoundTag();
      tank.writeToNBT(registries, tankTag);
      tankList.add(tankTag);
    }
    tag.put("tanks", tankList);
  }

  private void loadTanks(CompoundTag tag, HolderLookup.Provider registries) {
    if (!tag.contains("tanks", Tag.TAG_LIST)) {
      return;
    }
    ListTag tankList = tag.getList("tanks", Tag.TAG_COMPOUND);
    int limit = Math.min(this.tanks.length, tankList.size());
    for (int i = 0; i < limit; i++) {
      this.tanks[i].readFromNBT(registries, tankList.getCompound(i));
      this.lastSyncedFluids[i] = this.tanks[i].getFluid().copy();
    }
  }

  @Override
  public void saveAdditional(
    CompoundTag tag,
    HolderLookup.Provider registries
  ) {
    super.saveAdditional(tag, registries);
    tag.putLong("energy", this.energyStorage.getEnergyStoredLong());
    tag.put("inventory", this.inventory.serializeNBT(registries));
    saveTanks(tag, registries);

    ListTag linesTag = new ListTag();
    for (int i = 0; i < this.threadCount; i++) {
      CompoundTag lineTag = new CompoundTag();
      this.processStates.get(i).saveTo(lineTag, "recipe", "progress");
      if (this.batchSizes[i] > 1) {
        lineTag.putInt("batch", this.batchSizes[i]);
      }
      linesTag.add(lineTag);
    }
    tag.put("lines", linesTag);

    this.faceModes.save(tag);
    this.itemFaceModes.save(tag);
    this.fluidFaceModes.save(tag);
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
    loadTanks(tag, registries);

    if (tag.contains("lines", Tag.TAG_LIST)) {
      ListTag linesTag = tag.getList("lines", Tag.TAG_COMPOUND);
      int limit = Math.min(this.threadCount, linesTag.size());
      for (int i = 0; i < limit; i++) {
        CompoundTag lineTag = linesTag.getCompound(i);
        this.processStates.get(i).loadFrom(lineTag, "recipe", "progress");
        this.batchSizes[i] = Math.max(1, lineTag.getInt("batch"));
      }
    }

    this.faceModes.load(tag);
    this.itemFaceModes.load(tag);
    this.fluidFaceModes.load(tag);
  }
}
