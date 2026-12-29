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
import aestastel.coraconic.common.fluid.FluidFaceTransfer;
import aestastel.coraconic.common.fluid.FluidIOConfigurable;
import aestastel.coraconic.common.fluid.ModFluids;
import aestastel.coraconic.common.machine.SimpleMachineProfile;
import aestastel.coraconic.common.menu.NeutrinoCapturerMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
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
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

/**
 * 中微子俘获仪方块实体：
 * <ul>
 *   <li>检测上、左、右、前、后 5 个相邻格（除底面 {@link Direction#DOWN} 外）处于 {@code Radiation} 模式的太阳能发电机；</li>
 *   <li>每工作 {@code 1t} 固定耗能 {@code 8,000 FE}，产率随辐射源台数线性提升（{@code N × 2 mB/t}，1~5 台为 {@code 2~10 mB/t}，能效 ×N）；</li>
 *   <li>配备 {@code 64B} 流体缓存、1 个流体输出容器槽、{@code 8M FE} 能量缓存（最大输入 {@code 160k FE/t}）与 1 个能源放电槽。</li>
 * </ul>
 */
public class NeutrinoCapturerBlockEntity
  extends BlockEntity
  implements
    Container,
    MenuProvider,
    EnergyFaceConfigurable,
    FluidIOConfigurable
{

  public static final int SLOT_FLUID_OUTPUT = 0;
  public static final int SLOT_ENERGY = 1;
  public static final int SLOT_COUNT = 2;

  public static final int TANK_CAPACITY = 64_000;
  public static final int NEUTRINO_PER_SOLAR_PER_TICK = 2;
  public static final int WORK_CYCLE_TICKS = 20;
  public static final long ENERGY_PER_WORK_TICK = 8_000L;

  private static final Direction[] CAPTURE_DIRECTIONS = {
    Direction.UP,
    Direction.NORTH,
    Direction.SOUTH,
    Direction.EAST,
    Direction.WEST,
  };

  private final SimpleMachineProfile profile;
  private final ModEnergyStorage energyStorage;
  private final EnergyFaceModeHolder faceModes;
  private final FluidFaceModeHolder fluidFaceModes;
  private final ItemStackHandler inventory;
  private final FluidTank tank;
  private final IFluidHandler outputOnlyFluidHandler;
  private FluidStack lastSyncedFluid = FluidStack.EMPTY;
  private boolean tankDirtyForSync = false;

  private int activeRadiationSolars = 0;
  private boolean working = false;
  private int cycleProgress = 0;

  public NeutrinoCapturerBlockEntity(
    BlockEntityType<?> type,
    BlockPos pos,
    BlockState state,
    SimpleMachineProfile profile
  ) {
    super(type, pos, state);
    this.profile = profile;

    this.inventory = new ItemStackHandler(SLOT_COUNT) {
      @Override
      protected void onContentsChanged(int slot) {
        NeutrinoCapturerBlockEntity.this.setChanged();
      }
    };

    this.tank = new FluidTank(TANK_CAPACITY) {
      @Override
      protected void onContentsChanged() {
        NeutrinoCapturerBlockEntity.this.onTankChanged();
      }
    };

    this.outputOnlyFluidHandler = new IFluidHandler() {
      @Override
      public int getTanks() {
        return 1;
      }

      @Override
      public FluidStack getFluidInTank(int t) {
        return t == 0 ? tank.getFluid() : FluidStack.EMPTY;
      }

      @Override
      public int getTankCapacity(int t) {
        return t == 0 ? tank.getCapacity() : 0;
      }

      @Override
      public boolean isFluidValid(int t, FluidStack stack) {
        return false;
      }

      @Override
      public int fill(FluidStack resource, FluidAction action) {
        return 0;
      }

      @Override
      public FluidStack drain(FluidStack resource, FluidAction action) {
        return tank.drain(resource, action);
      }

      @Override
      public FluidStack drain(int maxDrain, FluidAction action) {
        return tank.drain(maxDrain, action);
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
    this.fluidFaceModes = FluidFaceModeHolder.outputOnly(
      this,
      this.outputOnlyFluidHandler,
      this::setChanged
    );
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
        this.tankDirtyForSync = true;
      }
    }
  }

  public void tick() {
    if (this.level == null || this.level.isClientSide) {
      return;
    }

    dischargeEnergySlot();

    int radiationCount = countAdjacentRadiationSolars();
    this.activeRadiationSolars = radiationCount;

    if (radiationCount > 0) {
      int produceAmount = radiationCount * NEUTRINO_PER_SOLAR_PER_TICK;
      long energyCost = ENERGY_PER_WORK_TICK;
      boolean tankCanAccept =
        this.tank.getSpace() >= produceAmount &&
        (this.tank.isEmpty() ||
          this.tank.getFluid().getFluid().isSame(ModFluids.NEUTRINO.get()));

      if (
        tankCanAccept &&
        this.energyStorage.getEnergyStoredLong() >= energyCost
      ) {
        this.energyStorage.consumeEnergy(energyCost);
        this.tank.fill(
          new FluidStack(ModFluids.NEUTRINO.get(), produceAmount),
          IFluidHandler.FluidAction.EXECUTE
        );
        this.working = true;
        this.cycleProgress = (this.cycleProgress + 1) % WORK_CYCLE_TICKS;
        setChanged();
      } else {
        this.working = false;
        if (this.cycleProgress != 0) {
          this.cycleProgress = 0;
          setChanged();
        }
      }
    } else {
      this.working = false;
      if (this.cycleProgress != 0) {
        this.cycleProgress = 0;
        setChanged();
      }
    }

    fillFluidOutputSlot();
    FluidFaceTransfer.transferFluidFaces(
      this.level,
      this.worldPosition,
      this,
      TANK_CAPACITY,
      this::getFluidHandlerForSide
    );

    if (this.tankDirtyForSync) {
      this.tankDirtyForSync = false;
      this.level.sendBlockUpdated(
        this.worldPosition,
        getBlockState(),
        getBlockState(),
        Block.UPDATE_CLIENTS
      );
    }
  }

  /**
   * 统计上、左、右、前、后 5 个相邻面正在 {@code Radiation} 模式运行的太阳能发电机数量。
   */
  public int countAdjacentRadiationSolars() {
    if (this.level == null) {
      return 0;
    }
    int count = 0;
    for (Direction dir : CAPTURE_DIRECTIONS) {
      BlockEntity neighbor = this.level.getBlockEntity(
        this.worldPosition.relative(dir)
      );
      if (
        neighbor instanceof SolarGeneratorBlockEntity solar &&
        solar.isInRadiationMode()
      ) {
        count++;
      }
    }
    return count;
  }

  private void fillFluidOutputSlot() {
    ItemStack stack = this.inventory.getStackInSlot(SLOT_FLUID_OUTPUT);
    if (stack.isEmpty() || this.tank.isEmpty() || stack.getCount() != 1) {
      return;
    }
    FluidActionResult result = FluidUtil.tryFillContainer(
      stack,
      this.tank,
      this.tank.getFluidAmount(),
      null,
      true
    );
    if (result.isSuccess()) {
      this.inventory.setStackInSlot(SLOT_FLUID_OUTPUT, result.getResult());
    }
  }

  private void dischargeEnergySlot() {
    ItemStack stack = this.inventory.getStackInSlot(SLOT_ENERGY);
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

  public FluidStack getFluid() {
    return this.tank.getFluid();
  }

  public FluidTank getTank() {
    return this.tank;
  }

  public int getTankCapacity() {
    return TANK_CAPACITY;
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

  public int getActiveRadiationSolars() {
    return this.activeRadiationSolars;
  }

  public boolean isWorking() {
    return this.working;
  }

  public int getCycleProgress() {
    return this.cycleProgress;
  }

  public SimpleMachineProfile getProfile() {
    return this.profile;
  }

  public boolean hasPreservableState() {
    return (
      this.energyStorage.getEnergyStoredLong() > 0L ||
      !this.tank.isEmpty() ||
      !isEmpty() ||
      hasNonDefaultFaceModes() ||
      this.fluidFaceModes.hasNonDefaultModes()
    );
  }

  public IEnergyStorage getEnergyStorageForSide(@Nullable Direction side) {
    return this.faceModes.getStorageForSide(side);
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
    return this.inventory.extractItem(slot, amount, false);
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
  public Component getDisplayName() {
    return getBlockState().getBlock().getName();
  }

  @Override
  public NeutrinoCapturerMenu createMenu(
    int containerId,
    Inventory playerInventory,
    Player player
  ) {
    return new NeutrinoCapturerMenu(containerId, playerInventory, this);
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
    tag.remove("tank");
    tag.remove(EnergyFaceModeHolder.TAG_KEY);
    tag.remove(FluidFaceModeHolder.TAG_KEY);
  }

  @Override
  public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
    CompoundTag tag = new CompoundTag();
    CompoundTag tankTag = new CompoundTag();
    this.tank.writeToNBT(registries, tankTag);
    tag.put("tank", tankTag);
    return tag;
  }

  @Nullable
  @Override
  public Packet<ClientGamePacketListener> getUpdatePacket() {
    return ClientboundBlockEntityDataPacket.create(this);
  }

  @Override
  public void saveAdditional(
    CompoundTag tag,
    HolderLookup.Provider registries
  ) {
    super.saveAdditional(tag, registries);
    tag.putLong("energy", this.energyStorage.getEnergyStoredLong());
    tag.put("inventory", this.inventory.serializeNBT(registries));
    CompoundTag tankTag = new CompoundTag();
    this.tank.writeToNBT(registries, tankTag);
    tag.put("tank", tankTag);
    this.faceModes.save(tag);
    this.fluidFaceModes.save(tag);
  }

  @Override
  public void loadAdditional(
    CompoundTag tag,
    HolderLookup.Provider registries
  ) {
    super.loadAdditional(tag, registries);
    this.energyStorage.setEnergyStored(
      MachineStateSupport.clampEnergy(tag.getLong("energy"), getCapacity())
    );
    if (tag.contains("inventory")) {
      this.inventory.deserializeNBT(registries, tag.getCompound("inventory"));
    }
    MachineStateSupport.sanitizeInventory(this.inventory, SLOT_COUNT);
    if (tag.contains("tank", Tag.TAG_COMPOUND)) {
      this.tank.readFromNBT(registries, tag.getCompound("tank"));
      this.lastSyncedFluid = this.tank.getFluid().copy();
    }
    this.faceModes.load(tag);
    this.fluidFaceModes.load(tag);
  }
}
