/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.blockentity;

import aestastel.coraconic.common.block.HeatGeneratorBlock;
import aestastel.coraconic.common.block.HeatGeneratorMode;
import aestastel.coraconic.common.energy.EnergyFaceConfigurable;
import aestastel.coraconic.common.energy.EnergyFaceMode;
import aestastel.coraconic.common.energy.EnergyFaceModeHolder;
import aestastel.coraconic.common.energy.EnergyFaceTransfer;
import aestastel.coraconic.common.energy.EnergyRelativeFace;
import aestastel.coraconic.common.energy.ModEnergyStorage;
import aestastel.coraconic.common.fluid.FluidFaceModeHolder;
import aestastel.coraconic.common.fluid.FluidFaceTransfer;
import aestastel.coraconic.common.fluid.FluidIOConfigurable;
import aestastel.coraconic.common.item.ItemFaceConfigurable;
import aestastel.coraconic.common.item.ItemFaceModeHolder;
import aestastel.coraconic.common.item.ItemFaceTransfer;
import aestastel.coraconic.common.machine.HeatGeneratorProfile;
import aestastel.coraconic.common.menu.HeatGeneratorMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.tags.FluidTags;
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
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

/**
 * 热力发电机 Primitive 方块实体。
 *
 * <p>燃料槽中的熔炉燃料会被转换为热量，每 1 tick 燃烧时间等于 1 单位热量。
 * 主动模式每 tick 消耗 40 单位热量并产生 80 FE。
 *
 * <p>Heat Generator Primitive block entity. Furnace fuel in the fuel slot is
 * converted into heat, with 1 tick of burn time equal to 1 heat unit. The
 * Initiactive mode consumes 40 heat and generates 80 FE per tick.
 */
public class HeatGeneratorBlockEntity
  extends BlockEntity
  implements
    Container,
    MenuProvider,
    EnergyFaceConfigurable,
    ItemFaceConfigurable,
    FluidIOConfigurable
{

  public static final int OUTPUT_SLOT = 0;
  public static final int FUEL_SLOT = 1;
  public static final int SLOT_COUNT = 2;

  private final HeatGeneratorProfile profile;
  private final ModEnergyStorage energyStorage;
  private final EnergyFaceModeHolder faceModes;
  private final ItemFaceModeHolder itemFaceModes;
  private final FluidFaceModeHolder fluidFaceModes;

  private final IFluidHandler fuelFluidHandler = new IFluidHandler() {
    @Override
    public int getTanks() {
      return 1;
    }

    @Override
    public FluidStack getFluidInTank(int tank) {
      return FluidStack.EMPTY;
    }

    @Override
    public int getTankCapacity(int tank) {
      return tank == 0 ? getFluidTransferLimit() : 0;
    }

    @Override
    public boolean isFluidValid(int tank, FluidStack stack) {
      return tank == 0 && FuelFluidHelper.getBurnTime(stack) > 0;
    }

    @Override
    public int fill(FluidStack resource, FluidAction action) {
      return fillCombustibleFluid(resource, action);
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

  private final ItemStackHandler inventory = new ItemStackHandler(SLOT_COUNT) {
    @Override
    protected void onContentsChanged(int slot) {
      HeatGeneratorBlockEntity.this.setChanged();
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
      return slot != FUEL_SLOT || isFuelItem(stack);
    }
  };

  private int heat;
  private int fluidHeatRemainder;
  private int currentGeneration;
  private HeatGeneratorMode currentMode = HeatGeneratorMode.NULL;

  public HeatGeneratorBlockEntity(
    BlockEntityType<?> type,
    BlockPos pos,
    BlockState state,
    HeatGeneratorProfile profile
  ) {
    super(type, pos, state);
    this.profile = profile;
    this.energyStorage = new ModEnergyStorage(
      profile.energyCapacity(),
      profile.maxTransfer(),
      profile.maxTransfer(),
      this::setChanged
    );
    this.faceModes = new EnergyFaceModeHolder(
      this,
      EnergyFaceMode.OUTPUT,
      mode -> true,
      this.energyStorage,
      this::setChanged
    );
    this.itemFaceModes = new ItemFaceModeHolder(
      this,
      EnergyFaceMode.INPUT_OUTPUT,
      this.inventory,
      FUEL_SLOT,
      1,
      0,
      0,
      true,
      this::setChanged
    );
    this.fluidFaceModes = FluidFaceModeHolder.inputOnly(
      this,
      this.fuelFluidHandler,
      this::setChanged
    );
  }

  /** {@return 该机器的固定规格} */
  public HeatGeneratorProfile getProfile() {
    return this.profile;
  }

  /**
   * 服务端 tick：燃料转热、主动发电、输出槽充能、六面主动传输。
   *
   * <p>Server tick: converts fuel, generates energy, charges the output slot,
   * and transfers energy across configured faces.
   */
  public void tick() {
    if (this.level == null || this.level.isClientSide) {
      return;
    }
    convertFuel();
    generateEnergy();
    updateLitState();
    chargeOutputItem();
    transferFaces();
    ItemFaceTransfer.transferFaces(
      this.level,
      this.worldPosition,
      this,
      this.inventory,
      FUEL_SLOT,
      1,
      0,
      0,
      true
    );
    FluidFaceTransfer.transferFluidFaces(
      this.level,
      this.worldPosition,
      this,
      getFluidTransferLimit(),
      this::getFluidHandlerForSide
    );
    setChanged();
  }

  /**
   * 同步热力发电机的运行/空闲方块状态（{@link HeatGeneratorBlock#LIT}）。
   *
   * <p>Synchronizes the running/idle {@link HeatGeneratorBlock#LIT} blockstate
   * whenever generation starts or stops.
   */
  private void updateLitState() {
    boolean running = this.currentGeneration > 0;
    BlockState state = getBlockState();
    if (
      state.hasProperty(HeatGeneratorBlock.LIT) &&
      state.getValue(HeatGeneratorBlock.LIT) != running
    ) {
      this.level.setBlock(
        this.worldPosition,
        state.setValue(HeatGeneratorBlock.LIT, running),
        Block.UPDATE_ALL
      );
    }
  }

  private void transferFaces() {
    int maxTransfer = (int) Math.min(
      this.profile.maxTransfer(),
      Integer.MAX_VALUE
    );
    EnergyFaceTransfer.transferFaces(
      this.level,
      this.worldPosition,
      this,
      maxTransfer,
      this::getEnergyStorageForSide,
      () -> (int) Math.min(getEnergyStoredLong(), Integer.MAX_VALUE),
      leftover ->
        this.energyStorage.setEnergyStored(
          Math.min(
            this.profile.energyCapacity(),
            getEnergyStoredLong() + leftover
          )
        )
    );
  }

  private void convertFuel() {
    ItemStack stack = this.inventory.getStackInSlot(FUEL_SLOT);
    if (stack.isEmpty()) {
      return;
    }
    if (tryConvertFluidFuel(stack)) {
      return;
    }

    int burnTime = stack.getBurnTime(RecipeType.SMELTING);
    if (burnTime <= 0) {
      return;
    }
    if (this.heat + burnTime > this.profile.heatCapacity()) {
      return;
    }

    ItemStack remainder = stack.getCraftingRemainingItem();
    if (remainder.isEmpty()) {
      this.inventory.extractItem(FUEL_SLOT, 1, false);
    } else {
      this.inventory.setStackInSlot(FUEL_SLOT, remainder);
    }
    this.heat += burnTime;
  }

  private boolean tryConvertFluidFuel(ItemStack stack) {
    IFluidHandlerItem handler = stack.getCapability(
      Capabilities.FluidHandler.ITEM
    );
    if (handler == null) {
      return false;
    }

    int tank = FuelFluidHelper.findFuelTank(handler);
    if (tank < 0) {
      return false;
    }

    FluidStack fluid = handler.getFluidInTank(tank);
    int burnTime = FuelFluidHelper.getBurnTime(fluid);
    if (burnTime <= 0) {
      return false;
    }
    if (this.heat + burnTime > this.profile.heatCapacity()) {
      return true;
    }

    FluidStack request = fluid.copyWithAmount(
      FuelFluidHelper.BUCKET_VOLUME
    );
    if (
      handler.drain(request, IFluidHandler.FluidAction.SIMULATE).getAmount() !=
      FuelFluidHelper.BUCKET_VOLUME
    ) {
      return true;
    }
    if (
      handler.drain(request, IFluidHandler.FluidAction.EXECUTE).getAmount() !=
      FuelFluidHelper.BUCKET_VOLUME
    ) {
      return true;
    }

    this.inventory.setStackInSlot(FUEL_SLOT, handler.getContainer());
    this.heat += burnTime;
    return true;
  }

  private void generateEnergy() {
    this.currentGeneration = 0;
    int lavaCount = getAdjacentLavaCount();
    int magmaCount = this.profile.supportsExtendedHeatSources()
      ? getAdjacentMagmaCount()
      : 0;
    boolean hotDimension =
      this.profile.supportsExtendedHeatSources() &&
      this.level.dimensionType().ultraWarm();
    int mixBonus =
      this.profile.mixBonusPerLava() * lavaCount +
      (this.profile.mixBonusPerLava() / 2) * magmaCount +
      (hotDimension ? this.profile.mixBonusPerLava() : 0);
    int passiveGeneration =
      this.profile.passiveGenerationPerLava() * lavaCount +
      (this.profile.passiveGenerationPerLava() / 2) * magmaCount +
      (hotDimension ? this.profile.passiveGenerationPerLava() : 0);

    if (this.heat > 0) {
      int consumed = Math.min(this.profile.heatPerTick(), this.heat);
      int generation;
      HeatGeneratorMode mode;
      if (mixBonus > 0) {
        generation =
          consumed *
          (this.profile.generationPerTick() + mixBonus) /
          this.profile.heatPerTick();
        mode = HeatGeneratorMode.MIX;
      } else {
        generation = consumed * this.profile.fePerHeat();
        mode = HeatGeneratorMode.INITIACTIVE;
      }

      if (
        this.energyStorage.getEnergyStoredLong() <=
        this.profile.energyCapacity() - generation
      ) {
        this.heat -= consumed;
        this.energyStorage.receiveEnergy(generation, false);
        this.currentGeneration = generation;
        this.currentMode = mode;
      } else {
        this.currentMode = HeatGeneratorMode.NULL;
      }
      return;
    }

    if (passiveGeneration > 0) {
      if (
        this.energyStorage.getEnergyStoredLong() <=
        this.profile.energyCapacity() - passiveGeneration
      ) {
        this.energyStorage.receiveEnergy(passiveGeneration, false);
        this.currentGeneration = passiveGeneration;
        this.currentMode = HeatGeneratorMode.PASSIVE;
      } else {
        this.currentMode = HeatGeneratorMode.NULL;
      }
      return;
    }

    this.currentMode = HeatGeneratorMode.NULL;
  }

  public int getAdjacentLavaCount() {
    int count = 0;
    for (Direction direction : Direction.values()) {
      if (
        this.level
          .getBlockState(this.worldPosition.relative(direction))
          .getFluidState()
          .is(FluidTags.LAVA)
      ) {
        count++;
      }
    }
    return count;
  }

  /** {@return 相邻岩浆块数量（供跃升及以上热力发电机使用）} */
  public int getAdjacentMagmaCount() {
    int count = 0;
    for (Direction direction : Direction.values()) {
      if (
        this.level
          .getBlockState(this.worldPosition.relative(direction))
          .is(Blocks.MAGMA_BLOCK)
      ) {
        count++;
      }
    }
    return count;
  }

  /** {@return 当前生效的外部热源计数（熔岩 + 扩展热源）} */
  public int getPassiveHeatSourceCount() {
    int count = getAdjacentLavaCount();
    if (this.profile.supportsExtendedHeatSources() && this.level != null) {
      count += getAdjacentMagmaCount();
      if (this.level.dimensionType().ultraWarm()) {
        count++;
      }
    }
    return count;
  }

  private void chargeOutputItem() {
    ItemStack stack = this.inventory.getStackInSlot(OUTPUT_SLOT);
    if (stack.isEmpty()) {
      return;
    }
    IEnergyStorage itemEnergy = stack.getCapability(
      Capabilities.EnergyStorage.ITEM
    );
    if (itemEnergy == null || !itemEnergy.canReceive()) {
      return;
    }

    int available = (int) Math.min(
      Math.min(
        this.energyStorage.getEnergyStoredLong(),
        this.profile.itemChargeRate()
      ),
      Integer.MAX_VALUE
    );
    int accepted = itemEnergy.receiveEnergy(available, true);
    if (accepted <= 0) {
      return;
    }
    int consumed = this.energyStorage.extractEnergy(accepted, false);
    if (consumed <= 0) {
      return;
    }
    int inserted = itemEnergy.receiveEnergy(consumed, false);
    if (inserted < consumed) {
      this.energyStorage.receiveEnergy(consumed - inserted, false);
    }
  }

  /** {@return 面向指定面的带模式门控的能量缓存} */
  public IEnergyStorage getEnergyStorageForSide(@Nullable Direction side) {
    return this.faceModes.getStorageForSide(side);
  }

  public IItemHandler getItemHandlerForSide(@Nullable Direction side) {
    return this.itemFaceModes.getHandlerForSide(side);
  }

  public IFluidHandler getFluidHandlerForSide(@Nullable Direction side) {
    return this.fluidFaceModes.getHandlerForSide(side);
  }

  private int getFluidTransferLimit() {
    return FuelFluidHelper.BUCKET_VOLUME << this.profile.tier().index();
  }

  private int fillCombustibleFluid(
    FluidStack resource,
    IFluidHandler.FluidAction action
  ) {
    if (resource.isEmpty()) {
      return 0;
    }
    int burnTime = FuelFluidHelper.getBurnTime(resource);
    if (burnTime <= 0) {
      return 0;
    }
    int availableHeat = this.profile.heatCapacity() - this.heat;
    if (availableHeat <= 0) {
      return 0;
    }
    long numeratorRoom =
      (long) availableHeat * FuelFluidHelper.BUCKET_VOLUME -
      this.fluidHeatRemainder;
    if (numeratorRoom <= 0L) {
      return 0;
    }
    long maxMb = numeratorRoom / burnTime;
    if (maxMb <= 0L) {
      return 0;
    }
    int accepted = (int) Math.min(resource.getAmount(), maxMb);
    if (accepted <= 0) {
      return 0;
    }
    if (action.execute()) {
      long totalNumerator =
        (long) accepted * burnTime + this.fluidHeatRemainder;
      int heatAdded = (int) (totalNumerator / FuelFluidHelper.BUCKET_VOLUME);
      this.fluidHeatRemainder =
        (int) (totalNumerator % FuelFluidHelper.BUCKET_VOLUME);
      this.heat = Math.min(this.profile.heatCapacity(), this.heat + heatAdded);
      setChanged();
    }
    return accepted;
  }

  private static boolean isFuelItem(ItemStack stack) {
    if (stack.isEmpty()) {
      return false;
    }
    if (stack.getBurnTime(RecipeType.SMELTING) > 0) {
      return true;
    }
    IFluidHandlerItem handler = stack.getCapability(
      Capabilities.FluidHandler.ITEM
    );
    if (handler == null) {
      return false;
    }
    int tank = FuelFluidHelper.findFuelTank(handler);
    return (
      tank >= 0 &&
      FuelFluidHelper.getBurnTime(handler.getFluidInTank(tank)) > 0
    );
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
  public boolean performsActiveEnergyTransfer() {
    return true;
  }

  public long getEnergyStoredLong() {
    return this.energyStorage.getEnergyStoredLong();
  }

  public long getCapacity() {
    return this.profile.energyCapacity();
  }

  public void setEnergyStored(long value) {
    this.energyStorage.setEnergyStored(value);
  }

  public int getHeat() {
    return this.heat;
  }

  public int getHeatCapacity() {
    return this.profile.heatCapacity();
  }

  public void setHeat(int value) {
    this.heat = Math.max(
      0,
      Math.min(value, this.profile.heatCapacity())
    );
  }

  public int getCurrentGeneration() {
    return this.currentGeneration;
  }

  public HeatGeneratorMode getCurrentMode() {
    return this.currentMode;
  }

  public ItemStackHandler getInventory() {
    return this.inventory;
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
  public HeatGeneratorMenu createMenu(
    int containerId,
    Inventory playerInventory,
    Player player
  ) {
    return new HeatGeneratorMenu(containerId, playerInventory, this);
  }

  @Override
  protected void collectImplicitComponents(
    DataComponentMap.Builder components
  ) {
    super.collectImplicitComponents(components);
    if (
      this.energyStorage.getEnergyStoredLong() <= 0L &&
      this.heat <= 0 &&
      this.fluidHeatRemainder <= 0 &&
      isEmpty() &&
      !hasNonDefaultFaceModes() &&
      !this.itemFaceModes.hasNonDefaultModes() &&
      !this.fluidFaceModes.hasNonDefaultModes()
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
    tag.remove("heat");
    tag.remove("fluid_heat_remainder");
    tag.remove("inventory");
    tag.remove(EnergyFaceModeHolder.TAG_KEY);
    tag.remove(ItemFaceModeHolder.TAG_KEY);
    tag.remove(FluidFaceModeHolder.TAG_KEY);
  }

  @Override
  public void saveAdditional(
    CompoundTag tag,
    HolderLookup.Provider registries
  ) {
    super.saveAdditional(tag, registries);
    tag.putLong("energy", this.energyStorage.getEnergyStoredLong());
    tag.putInt("heat", this.heat);
    if (this.fluidHeatRemainder > 0) {
      tag.putInt("fluid_heat_remainder", this.fluidHeatRemainder);
    }
    tag.put("inventory", this.inventory.serializeNBT(registries));
    this.faceModes.save(tag);
    this.itemFaceModes.save(tag);
    this.fluidFaceModes.save(tag);
  }

  @Override
  public void loadAdditional(
    CompoundTag tag,
    HolderLookup.Provider registries
  ) {
    super.loadAdditional(tag, registries);
    this.energyStorage.setEnergyStored(
      MachineStateSupport.clampEnergy(
        tag.getLong("energy"),
        this.profile.energyCapacity()
      )
    );
    this.heat = Math.max(
      0,
      Math.min(tag.getInt("heat"), this.profile.heatCapacity())
    );
    this.fluidHeatRemainder = Math.max(
      0,
      Math.min(
        tag.getInt("fluid_heat_remainder"),
        FuelFluidHelper.BUCKET_VOLUME - 1
      )
    );
    if (tag.contains("inventory")) {
      this.inventory.deserializeNBT(registries, tag.getCompound("inventory"));
    }
    MachineStateSupport.sanitizeInventory(this.inventory, SLOT_COUNT);
    this.faceModes.load(tag);
    this.itemFaceModes.load(tag);
    this.fluidFaceModes.load(tag);
  }
}
