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
import aestastel.coraconic.common.machine.MachineAutoBalanceHelper;
import aestastel.coraconic.common.machine.MachineProfiles;
import aestastel.coraconic.common.machine.upgrade.MachineBatchSupport;
import aestastel.coraconic.common.machine.upgrade.MachineUpgradeConfigurable;
import aestastel.coraconic.common.machine.upgrade.MachineUpgradeHolder;
import aestastel.coraconic.common.machine.upgrade.MachineUpgradeTable;
import aestastel.coraconic.common.machine.upgrade.MachineUpgradeType;
import aestastel.coraconic.common.menu.AlloyingMachineAscendantMenu;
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
 * 合金仪（Ascendant）方块实体。
 *
 * <p>提供三条独立生产线、一个共享放电槽和独立进度同步。每条生产线拥有
 * 三个原料槽和一个成品槽，三条生产线可以同时工作。处理速度来自机器
 * profile，单次配方总耗能保持不变。
 *
 * <p>Alloying Machine Ascendant block entity. It provides three independent
 * production lines, one shared discharge slot, and separate progress
 * synchronization. Each line has three input slots and one output slot, and all
 * three lines can work at the same time. Processing speed comes from the
 * machine profile while preserving each recipe's total energy cost.
 */
public class AlloyingMachineAscendantBlockEntity
  extends BlockEntity
  implements
    Container,
    MenuProvider,
    EnergyFaceConfigurable,
    ItemFaceConfigurable,
    MachineUpgradeConfigurable
{

  public static final int LINE_COUNT =
    MachineProfiles.ALLOYING_ASCENDANT.processingCapacity();
  public static final int INPUTS_PER_LINE = 3;
  public static final int INPUT_SLOT_COUNT = LINE_COUNT * INPUTS_PER_LINE;
  public static final int OUTPUT_SLOT_START = INPUT_SLOT_COUNT;
  public static final int OUTPUT_SLOT_COUNT = LINE_COUNT;
  public static final int DISCHARGE_SLOT = OUTPUT_SLOT_START + OUTPUT_SLOT_COUNT;
  public static final int SLOT_COUNT = DISCHARGE_SLOT + 1;
  public static final int MAX_PROGRESS = 100;

  private final AlloyingMachineProfile profile;
  private final int lineCount;
  private final int inputSlotCount;
  private final int outputSlotStart;
  private final int outputSlotCount;
  private final int dischargeSlot;
  private final int slotCount;
  private final ModEnergyStorage energyStorage;
  private final EnergyFaceModeHolder faceModes;
  private final ItemFaceModeHolder itemFaceModes;
  private final MachineUpgradeHolder upgrades;

  private final ItemStackHandler inventory;

  private final Line[] lines;
  private boolean autoBalance;

  public AlloyingMachineAscendantBlockEntity(
    BlockEntityType<?> type,
    BlockPos pos,
    BlockState state,
    AlloyingMachineProfile profile
  ) {
    super(type, pos, state);
    this.profile = profile;
    this.lineCount = profile.processingCapacity();
    this.inputSlotCount = this.lineCount * INPUTS_PER_LINE;
    this.outputSlotStart = this.inputSlotCount;
    this.outputSlotCount = this.lineCount;
    this.dischargeSlot = this.outputSlotStart + this.outputSlotCount;
    this.slotCount = this.dischargeSlot + 1;
    this.inventory = new ItemStackHandler(this.slotCount) {
      @Override
      protected void onContentsChanged(int slot) {
        AlloyingMachineAscendantBlockEntity.this.setChanged();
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
    this.lines = new Line[this.lineCount];
    for (int index = 0; index < this.lines.length; index++) {
      this.lines[index] = new Line();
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

  /** {@return 该机器的生产线数量} */
  public int getLineCount() {
    return this.lineCount;
  }

  /** {@return 原料槽数量} */
  public int getInputSlotCount() {
    return this.inputSlotCount;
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

  /** {@return 成品槽起始下标} */
  public int getOutputSlotStart() {
    return this.outputSlotStart;
  }

  /** {@return 放电槽下标} */
  public int getDischargeSlot() {
    return this.dischargeSlot;
  }

  /** {@return 容器总槽位数} */
  public int getSlotCount() {
    return this.slotCount;
  }

  /** {@return 该机器的固定规格} */
  public AlloyingMachineProfile getProfile() {
    return this.profile;
  }

  /**
   * 服务端 tick：依次推进三条独立生产线，再处理共享放电槽。
   *
   * <p>Server tick: advances all three independent production lines, then
   * processes the shared discharge slot.
   */
  public void tick() {
    if (this.level == null || this.level.isClientSide) {
      return;
    }
    this.upgrades.tryInstallFromSlot();
    if (this.autoBalance && this.lineCount > 1) {
      MachineAutoBalanceHelper.balanceColumns(
        this.inventory,
        this.lineCount,
        INPUTS_PER_LINE
      );
    }
    for (int lineIndex = 0; lineIndex < this.lines.length; lineIndex++) {
      processLine(lineIndex);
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

  private void processLine(int lineIndex) {
    Line line = this.lines[lineIndex];
    RecipeProcessState<
      AlloyingRecipeInput,
      AlloyingRecipe
    > state = line.state;
    AlloyingRecipeInput input = createInput(lineIndex);
    if (!state.hasRecipe() && state.getRecipeId() != null) {
      state.restore(
        this.level,
        ModRecipes.ALLOYING_TYPE.get(),
        input,
        recipe ->
          MachineUpgradeTable.effectiveProcessTime(
            recipe.time(),
            this.upgrades.getCount(MachineUpgradeType.SPEED)
          ) *
          this.profile.speedDenominator()
      );
    }

    if (state.hasRecipe()) {
      AlloyingRecipe active = state.getRecipe();
      boolean valid = active.matches(input, this.level);
      if (valid && line.batchSize > 1) {
        int available = availableInputBatches(lineIndex, active, line.batchSize);
        valid = available >= line.batchSize;
      }
      if (!valid) {
        resetLine(line);
      }
    }

    if (!state.hasRecipe()) {
      RecipeHolder<AlloyingRecipe> holder = this.level
        .getRecipeManager()
        .getRecipeFor(ModRecipes.ALLOYING_TYPE.get(), input, this.level)
        .orElse(null);
      if (holder == null) {
        resetLineProgressOnly(line);
        return;
      }
      AlloyingRecipe matched = holder.value();
      ItemStack preview = matched.assemble(input, this.level.registryAccess());
      int outCap = MachineBatchSupport.outputCapacityBatches(
        this.inventory.getStackInSlot(this.outputSlotStart + lineIndex),
        preview
      );
      if (outCap <= 0) {
        resetLineProgressOnly(line);
        return;
      }
      int maxBatch = MachineUpgradeTable.batchSize(
        this.upgrades.getCount(MachineUpgradeType.BATCH)
      );
      int inputBatches = maxBatch <= 1
        ? 1
        : availableInputBatches(
            lineIndex,
            matched,
            Math.min(maxBatch, outCap)
          );
      if (inputBatches <= 0) {
        resetLineProgressOnly(line);
        return;
      }
      line.batchSize = Math.max(
        1,
        Math.min(maxBatch, Math.min(inputBatches, outCap))
      );
      state.select(
        holder,
        MachineUpgradeTable.effectiveProcessTime(
          matched.time(),
          this.upgrades.getCount(MachineUpgradeType.SPEED)
        ) *
          this.profile.speedDenominator()
      );
      setChanged();
    }

    AlloyingRecipe recipe = state.getRecipe();
    if (recipe == null) {
      resetLine(line);
      return;
    }
    if (!canAcceptResult(lineIndex, recipe, line.batchSize)) {
      return;
    }

    int energyPerTick = MachineUpgradeTable.effectiveEnergyPerTick(
      energyForTick(
        recipe,
        line.batchSize,
        state.getProgress(),
        state.getMaxProgress()
      ),
      this.upgrades.getCount(MachineUpgradeType.ENERGY_CONSUMPTION)
    );
    if (this.energyStorage.getEnergyStoredLong() < energyPerTick) {
      return;
    }

    this.energyStorage.consumeEnergy(energyPerTick);
    state.addProgress(this.profile.speedNumerator());
    setChanged();

    if (state.getProgress() >= state.getMaxProgress()) {
      finishLine(lineIndex, line, input);
    }
  }

  /**
   * 计算当前 tick 的能量消耗，并保持整条配方的总耗能不变。
   *
   * <p>Calculates the current tick's energy cost while preserving the recipe's
   * total energy cost.
   */
  private int energyForTick(
    AlloyingRecipe recipe,
    int batchSize,
    int progress,
    int maxProgress
  ) {
    int totalTicks = Math.max(
      1,
      (maxProgress + this.profile.speedNumerator() - 1) /
        this.profile.speedNumerator()
    );
    int tickIndex = Math.min(
      progress / this.profile.speedNumerator(),
      totalTicks - 1
    );
    long totalEnergy = Math.max(0L, (long) recipe.energy() * batchSize);
    long before =
      totalEnergy * tickIndex / totalTicks;
    long after =
      totalEnergy * (tickIndex + 1L) / totalTicks;
    return (int) Math.min(
      Integer.MAX_VALUE,
      Math.max(0L, after - before)
    );
  }

  private AlloyingRecipeInput createInput(int lineIndex) {
    int firstSlot = lineIndex * INPUTS_PER_LINE;
    return new AlloyingRecipeInput(
      List.of(
        this.inventory.getStackInSlot(firstSlot),
        this.inventory.getStackInSlot(firstSlot + 1),
        this.inventory.getStackInSlot(firstSlot + 2)
      )
    );
  }

  private int availableInputBatches(
    int lineIndex,
    AlloyingRecipe recipe,
    int limit
  ) {
    int first = lineIndex * INPUTS_PER_LINE;
    return MachineBatchSupport.countAvailableBatches(
      limit,
      INPUTS_PER_LINE,
      slot -> this.inventory.getStackInSlot(first + slot),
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

  private boolean canAcceptResult(
    int lineIndex,
    AlloyingRecipe recipe,
    int batchSize
  ) {
    if (this.level == null) {
      return false;
    }
    ItemStack result = recipe.getResultItem(this.level.registryAccess());
    ItemStack output = this.inventory.getStackInSlot(
      this.outputSlotStart + lineIndex
    );
    return (
      MachineBatchSupport.outputCapacityBatches(output, result) >= batchSize
    );
  }

  private void finishLine(
    int lineIndex,
    Line line,
    AlloyingRecipeInput input
  ) {
    AlloyingRecipe recipe = line.state.getRecipe();
    if (recipe == null || this.level == null) {
      return;
    }
    ItemStack result = recipe.assemble(
      input,
      this.level.registryAccess()
    );
    MachineBatchSupport.insertBatchOutput(
      this.inventory,
      this.outputSlotStart + lineIndex,
      result,
      line.batchSize
    );
    for (int i = 0; i < line.batchSize; i++) {
      recipe.consume(this, lineIndex * INPUTS_PER_LINE);
    }
    resetLine(line);
  }

  private void resetLine(Line line) {
    if (
      line.state.hasRecipe() ||
      line.state.hasProgress() ||
      line.state.getMaxProgress() != MAX_PROGRESS ||
      line.batchSize != 1
    ) {
      line.state.reset();
      line.batchSize = 1;
      setChanged();
    }
  }

  private void resetLineProgressOnly(Line line) {
    if (
      line.state.hasProgress() ||
      line.state.getMaxProgress() != MAX_PROGRESS ||
      line.batchSize != 1
    ) {
      line.state.resetProgressOnly();
      line.batchSize = 1;
      setChanged();
    }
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

    long space =
      getCapacity() -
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

  public int getProgress(int lineIndex) {
    if (lineIndex < 0 || lineIndex >= this.lineCount) {
      return 0;
    }
    return this.lines[lineIndex].state.getProgress();
  }

  public int getMaxProgress(int lineIndex) {
    if (lineIndex < 0 || lineIndex >= this.lineCount) {
      return MAX_PROGRESS;
    }
    return this.lines[lineIndex].state.getMaxProgress();
  }

  public boolean hasProgress() {
    for (Line line : this.lines) {
      if (line.state.hasProgress()) {
        return true;
      }
    }
    return false;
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
  public AlloyingMachineAscendantMenu createMenu(
    int containerId,
    Inventory playerInventory,
    Player player
  ) {
    return new AlloyingMachineAscendantMenu(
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
    if (
      this.energyStorage.getEnergyStoredLong() <= 0L &&
      isEmpty() &&
      !hasProgress() &&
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
      this.lines[lineIndex].state.saveTo(
        tag,
        "recipe" + lineIndex,
        "progress" + lineIndex
      );
      if (this.lines[lineIndex].batchSize > 1) {
        tag.putInt("batch" + lineIndex, this.lines[lineIndex].batchSize);
      }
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
      this.lines[lineIndex].state.loadFrom(
        tag,
        "recipe" + lineIndex,
        "progress" + lineIndex
      );
      this.lines[lineIndex].batchSize = Math.max(
        1,
        tag.getInt("batch" + lineIndex)
      );
    }
    this.faceModes.load(tag);
    this.itemFaceModes.load(tag);
  }

  private static final class Line {

    private final RecipeProcessState<
      AlloyingRecipeInput,
      AlloyingRecipe
    > state = new RecipeProcessState<>(MAX_PROGRESS);
    private int batchSize = 1;
  }
}
