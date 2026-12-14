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
import aestastel.coraconic.common.machine.AlloyingMachineProfile;
import aestastel.coraconic.common.machine.upgrade.MachineBatchSupport;
import aestastel.coraconic.common.machine.upgrade.MachineUpgradeConfigurable;
import aestastel.coraconic.common.machine.upgrade.MachineUpgradeHolder;
import aestastel.coraconic.common.machine.upgrade.MachineUpgradeTable;
import aestastel.coraconic.common.machine.upgrade.MachineUpgradeType;
import aestastel.coraconic.common.menu.AlloyingMachineEnhancedMenu;
import aestastel.coraconic.common.recipe.AlloyingRecipe;
import aestastel.coraconic.common.recipe.AlloyingRecipeInput;
import aestastel.coraconic.common.recipe.ModRecipes;
import aestastel.coraconic.common.recipe.RecipeProcessState;
import java.util.List;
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
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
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
 * 合金仪（Enhanced）方块实体。
 *
 * <p>提供三个原料槽、一个成品槽、一个放电槽和进度条同步。能量规格来自
 * 机器 profile，机器从所有面接收能量。
 *
 * <p>Alloying Machine Enhanced block entity. It provides three input slots, one
 * output slot, one discharge slot, and progress synchronization. Energy
 * specifications come from the machine profile, and energy can be received
 * from every side.
 */
public class AlloyingMachineEnhancedBlockEntity
  extends BlockEntity
  implements
    Container,
    MenuProvider,
    EnergyFaceConfigurable,
    ItemFaceConfigurable,
    MachineUpgradeConfigurable
{

  public static final int INPUT_SLOT_COUNT = 3;
  public static final int OUTPUT_SLOT = 3;
  public static final int DISCHARGE_SLOT = 4;
  public static final int SLOT_COUNT = 5;
  public static final int MAX_PROGRESS = 100;

  private final AlloyingMachineProfile profile;
  private final ModEnergyStorage energyStorage;
  private final EnergyFaceModeHolder faceModes;
  private final ItemFaceModeHolder itemFaceModes;
  private final MachineUpgradeHolder upgrades;

  private final ItemStackHandler inventory = new ItemStackHandler(SLOT_COUNT) {
    @Override
    protected void onContentsChanged(int slot) {
      AlloyingMachineEnhancedBlockEntity.this.setChanged();
    }
  };

  private final RecipeProcessState<
    AlloyingRecipeInput,
    AlloyingRecipe
  > processState = new RecipeProcessState<>(MAX_PROGRESS);
  private int batchSize = 1;

  public AlloyingMachineEnhancedBlockEntity(
    BlockEntityType<?> type,
    BlockPos pos,
    BlockState state,
    AlloyingMachineProfile profile
  ) {
    super(type, pos, state);
    this.profile = profile;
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
      INPUT_SLOT_COUNT,
      OUTPUT_SLOT,
      1,
      this::setChanged
    );
    this.upgrades = new MachineUpgradeHolder(this::onUpgradesChanged);
  }

  private void onUpgradesChanged() {
    this.energyStorage.setCapacity(getCapacity());
    setChanged();
  }

  @Override
  public MachineUpgradeHolder getUpgradeHolder() {
    return this.upgrades;
  }

  /** {@return 该机器的固定规格} */
  public AlloyingMachineProfile getProfile() {
    return this.profile;
  }

  /**
   * 服务端 tick：先处理合金配方，再从放电槽物品提取能量。
   *
   * <p>Server tick: processes the alloying recipe first, then extracts energy
   * from the item in the discharge slot.
   */
  public void tick() {
    if (this.level == null || this.level.isClientSide) {
      return;
    }
    this.upgrades.tryInstallFromSlot();
    processRecipe();
    dischargeSlot();
    ItemFaceTransfer.transferFaces(
      this.level,
      this.worldPosition,
      this,
      this.inventory,
      0,
      INPUT_SLOT_COUNT,
      OUTPUT_SLOT,
      1
    );
  }

  private void processRecipe() {
    AlloyingRecipeInput input = createInput();
    if (
      !this.processState.hasRecipe() &&
      this.processState.getRecipeId() != null
    ) {
      this.processState.restore(
        this.level,
        ModRecipes.ALLOYING_TYPE.get(),
        input,
        recipe ->
          MachineUpgradeTable.effectiveProcessTime(
            recipe.time(),
            this.upgrades.getCount(MachineUpgradeType.SPEED)
          )
      );
    }

    if (this.processState.hasRecipe()) {
      AlloyingRecipe active = this.processState.getRecipe();
      boolean valid = active.matches(input, this.level);
      if (valid && this.batchSize > 1) {
        valid = availableInputBatches(active, this.batchSize) >= this.batchSize;
      }
      if (!valid) {
        resetProcessing();
      }
    }

    if (!this.processState.hasRecipe()) {
      RecipeHolder<AlloyingRecipe> holder = this.level
        .getRecipeManager()
        .getRecipeFor(ModRecipes.ALLOYING_TYPE.get(), input, this.level)
        .orElse(null);
      if (holder == null) {
        resetProgressOnly();
        return;
      }
      AlloyingRecipe matched = holder.value();
      ItemStack preview = matched.assemble(input, this.level.registryAccess());
      int outCap = MachineBatchSupport.outputCapacityBatches(
        this.inventory.getStackInSlot(OUTPUT_SLOT),
        preview
      );
      if (outCap <= 0) {
        resetProgressOnly();
        return;
      }
      int maxBatch = MachineUpgradeTable.batchSize(
        this.upgrades.getCount(MachineUpgradeType.BATCH)
      );
      int inputBatches = maxBatch <= 1
        ? 1
        : availableInputBatches(matched, Math.min(maxBatch, outCap));
      if (inputBatches <= 0) {
        resetProgressOnly();
        return;
      }
      this.batchSize = Math.max(
        1,
        Math.min(maxBatch, Math.min(inputBatches, outCap))
      );
      this.processState.select(
        holder,
        MachineUpgradeTable.effectiveProcessTime(
          matched.time(),
          this.upgrades.getCount(MachineUpgradeType.SPEED)
        )
      );
      setChanged();
    }

    AlloyingRecipe recipe = this.processState.getRecipe();
    if (recipe == null) {
      resetProcessing();
      return;
    }
    if (!canAcceptResult(recipe)) {
      return;
    }

    int energyPerTick = MachineUpgradeTable.effectiveEnergyPerTick(
      recipe.energyPerTick() * this.batchSize,
      this.upgrades.getCount(MachineUpgradeType.ENERGY_CONSUMPTION)
    );
    if (this.energyStorage.getEnergyStoredLong() < energyPerTick) {
      return;
    }

    this.energyStorage.consumeEnergy(energyPerTick);
    this.processState.addProgress(1);
    setChanged();

    if (
      this.processState.getProgress() >=
      this.processState.getMaxProgress()
    ) {
      finishRecipe(input);
    }
  }

  /**
   * 从放电槽物品向缓存提取能量，单 tick 上限由机器 profile 的最大输入决定。
   *
   * <p>Extracts energy from the discharge-slot item into the buffer, up to the
   * profile's maximum energy input per tick. It never charges the item.
   */
  private void dischargeSlot() {
    ItemStack stack = this.inventory.getStackInSlot(DISCHARGE_SLOT);
    if (stack.isEmpty()) {
      return;
    }
    IEnergyStorage itemEnergy = stack.getCapability(
      Capabilities.EnergyStorage.ITEM
    );
    if (itemEnergy == null || !itemEnergy.canExtract()) {
      return;
    }

    long space =
      this.profile.energyCapacity() -
      this.energyStorage.getEnergyStoredLong();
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

  /** {@return 面向指定面的带模式门控的能量缓存} */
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

  public int getProgress() {
    return this.processState.getProgress();
  }

  public int getMaxProgress() {
    return this.processState.getMaxProgress();
  }

  public ItemStackHandler getInventory() {
    return this.inventory;
  }

  private AlloyingRecipeInput createInput() {
    return new AlloyingRecipeInput(
      List.of(
        this.inventory.getStackInSlot(0),
        this.inventory.getStackInSlot(1),
        this.inventory.getStackInSlot(2)
      )
    );
  }

  private int availableInputBatches(AlloyingRecipe recipe, int limit) {
    return MachineBatchSupport.countAvailableBatches(
      limit,
      INPUT_SLOT_COUNT,
      this.inventory::getStackInSlot,
      dryRun ->
        recipe.matches(
          new AlloyingRecipeInput(
            List.of(dryRun.getItem(0), dryRun.getItem(1), dryRun.getItem(2))
          ),
          this.level
        ),
      dryRun -> recipe.consume(dryRun, 0)
    );
  }

  private boolean canAcceptResult(AlloyingRecipe recipe) {
    if (this.level == null) {
      return false;
    }
    ItemStack result = recipe.getResultItem(this.level.registryAccess());
    ItemStack output = this.inventory.getStackInSlot(OUTPUT_SLOT);
    return (
      MachineBatchSupport.outputCapacityBatches(output, result) >=
      this.batchSize
    );
  }

  private void finishRecipe(AlloyingRecipeInput input) {
    AlloyingRecipe recipe = this.processState.getRecipe();
    if (recipe == null || this.level == null) {
      return;
    }
    ItemStack result = recipe.assemble(
      input,
      this.level.registryAccess()
    );
    MachineBatchSupport.insertBatchOutput(
      this.inventory,
      OUTPUT_SLOT,
      result,
      this.batchSize
    );
    for (int i = 0; i < this.batchSize; i++) {
      recipe.consume(this);
    }
    resetProcessing();
  }

  private void resetProcessing() {
    if (
      this.processState.hasRecipe() ||
      this.processState.hasProgress() ||
      this.processState.getMaxProgress() != MAX_PROGRESS ||
      this.batchSize != 1
    ) {
      this.processState.reset();
      this.batchSize = 1;
      setChanged();
    }
  }

  private void resetProgressOnly() {
    if (
      this.processState.hasProgress() ||
      this.processState.getMaxProgress() != MAX_PROGRESS ||
      this.batchSize != 1
    ) {
      this.processState.resetProgressOnly();
      this.batchSize = 1;
      setChanged();
    }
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
    return getBlockState().getBlock().getName();
  }

  @Override
  public AlloyingMachineEnhancedMenu createMenu(
    int containerId,
    Inventory playerInventory,
    Player player
  ) {
    return new AlloyingMachineEnhancedMenu(containerId, playerInventory, this);
  }

  // ---------------------------------------------------------------------------
  // 物品组件 / Item components
  // ---------------------------------------------------------------------------

  @Override
  protected void collectImplicitComponents(
    DataComponentMap.Builder components
  ) {
    super.collectImplicitComponents(components);
    if (
      this.energyStorage.getEnergyStoredLong() <= 0L &&
      isEmpty() &&
      !this.processState.hasProgress() &&
      !hasNonDefaultFaceModes() &&
      !this.itemFaceModes.hasNonDefaultModes() &&
      !this.upgrades.hasNonDefaultState()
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
    tag.remove("energy");
    tag.remove("inventory");
    tag.remove("recipe");
    tag.remove("progress");
    tag.remove("batch");
    tag.remove(EnergyFaceModeHolder.TAG_KEY);
    tag.remove(ItemFaceModeHolder.TAG_KEY);
    tag.remove(MachineUpgradeHolder.TAG_KEY);
  }

  // ---------------------------------------------------------------------------
  // 存档 / Persistence
  // ---------------------------------------------------------------------------

  @Override
  public void saveAdditional(
    CompoundTag tag,
    HolderLookup.Provider registries
  ) {
    super.saveAdditional(tag, registries);
    tag.putLong("energy", this.energyStorage.getEnergyStoredLong());
    tag.put("inventory", this.inventory.serializeNBT(registries));
    this.processState.saveTo(tag, "recipe", "progress");
    if (this.batchSize > 1) {
      tag.putInt("batch", this.batchSize);
    }
    this.faceModes.save(tag);
    this.itemFaceModes.save(tag);
    this.upgrades.save(tag, registries);
  }

  @Override
  public void loadAdditional(
    CompoundTag tag,
    HolderLookup.Provider registries
  ) {
    super.loadAdditional(tag, registries);
    this.upgrades.load(tag, registries);
    this.energyStorage.setCapacity(getCapacity());
    this.energyStorage.setEnergyStored(
      MachineStateSupport.clampEnergy(tag.getLong("energy"), getCapacity())
    );
    if (tag.contains("inventory")) {
      this.inventory.deserializeNBT(registries, tag.getCompound("inventory"));
    }
    MachineStateSupport.sanitizeInventory(this.inventory, SLOT_COUNT);
    this.processState.loadFrom(tag, "recipe", "progress");
    this.batchSize = Math.max(1, tag.getInt("batch"));
    this.faceModes.load(tag);
    this.itemFaceModes.load(tag);
  }
}
