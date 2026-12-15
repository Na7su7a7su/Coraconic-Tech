/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.blockentity.transfer;

import aestastel.coraconic.common.block.transfer.TransferTerminalBlock;
import aestastel.coraconic.common.energy.ModEnergyStorage;
import aestastel.coraconic.common.menu.TransferTerminalMenu;
import aestastel.coraconic.common.transfer.TransferExecutors;
import aestastel.coraconic.common.transfer.TransferNetworkManager;
import aestastel.coraconic.common.transfer.TransferNodeProfile;
import aestastel.coraconic.common.transfer.TransferRouteEndpoint;
import aestastel.coraconic.common.transfer.TransferRouter;
import aestastel.coraconic.common.transfer.TransferTerminalMode;
import aestastel.coraconic.common.transfer.TransferType;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

/**
 * 普通端子方块实体：维护三类介质独立缓存、相邻面主动推拉、外部能力门控、
 * 懒加载网络路由缓存以及无线轮询分发。
 *
 * <p>Transfer Terminal block entity holding type-specific buffer, attached-face
 * push/pull, mode-gated capability views, cached BFS routes, and round-robin
 * network distribution.
 */
public class TransferTerminalBlockEntity
  extends AbstractTransferNodeBlockEntity
  implements MenuProvider
{

  private static final String MODE_TAG = "terminal_mode";
  private static final String ENERGY_TAG = "energy";
  private static final String ITEMS_TAG = "items";

  private TransferTerminalMode mode = TransferTerminalMode.INPUT;
  private int tickCounter;
  private int roundRobinCursor;
  private long cachedTopologyVersion = -1L;
  private List<TransferRouteEndpoint> cachedRoutes = List.of();

  @Nullable
  private final ModEnergyStorage energyBuffer;
  @Nullable
  private final IEnergyStorage energyCapabilityView;

  @Nullable
  private final FluidTank fluidBuffer;
  @Nullable
  private final IFluidHandler fluidCapabilityView;
  private FluidStack lastSyncedFluid = FluidStack.EMPTY;

  @Nullable
  private final ItemStackHandler itemBuffer;
  @Nullable
  private final IItemHandler itemCapabilityView;

  public TransferTerminalBlockEntity(
    BlockEntityType<?> type,
    BlockPos pos,
    BlockState state,
    TransferNodeProfile profile
  ) {
    super(type, pos, state, profile);
    if (state.hasProperty(TransferTerminalBlock.MODE)) {
      this.mode = state.getValue(TransferTerminalBlock.MODE);
    }

    if (profile.type() == TransferType.ENERGY) {
      this.energyBuffer = new ModEnergyStorage(
        profile.bufferCapacity(),
        profile.transferRate(),
        profile.transferRate(),
        this::setChanged
      );
      this.energyCapabilityView = createEnergyView(this.energyBuffer);
      this.fluidBuffer = null;
      this.fluidCapabilityView = null;
      this.itemBuffer = null;
      this.itemCapabilityView = null;
    } else if (profile.type() == TransferType.FLUID) {
      this.energyBuffer = null;
      this.energyCapabilityView = null;
      int cap = (int) Math.min(profile.bufferCapacity(), Integer.MAX_VALUE);
      this.fluidBuffer = new FluidTank(cap) {
        @Override
        protected void onContentsChanged() {
          TransferTerminalBlockEntity.this.setChanged();
          FluidStack current = this.getFluid();
          if (
            !FluidStack.isSameFluidSameComponents(
              TransferTerminalBlockEntity.this.lastSyncedFluid,
              current
            )
          ) {
            TransferTerminalBlockEntity.this.lastSyncedFluid = current.copy();
            TransferTerminalBlockEntity.this.markSynced();
          }
        }
      };
      this.fluidCapabilityView = createFluidView(this.fluidBuffer);
      this.itemBuffer = null;
      this.itemCapabilityView = null;
    } else {
      this.energyBuffer = null;
      this.energyCapabilityView = null;
      this.fluidBuffer = null;
      this.fluidCapabilityView = null;
      this.itemBuffer = new ItemStackHandler(profile.itemSlots()) {
        @Override
        protected void onContentsChanged(int slot) {
          TransferTerminalBlockEntity.this.setChanged();
        }
      };
      this.itemCapabilityView = createItemView(this.itemBuffer);
    }
  }

  private IEnergyStorage createEnergyView(ModEnergyStorage buffer) {
    return new IEnergyStorage() {
      @Override
      public int receiveEnergy(int toReceive, boolean simulate) {
        return getMode().allowsInput()
          ? buffer.receiveEnergy(toReceive, simulate)
          : 0;
      }

      @Override
      public int extractEnergy(int toExtract, boolean simulate) {
        return getMode().allowsOutput()
          ? buffer.extractEnergy(toExtract, simulate)
          : 0;
      }

      @Override
      public int getEnergyStored() {
        return buffer.getEnergyStored();
      }

      @Override
      public int getMaxEnergyStored() {
        return buffer.getMaxEnergyStored();
      }

      @Override
      public boolean canExtract() {
        return getMode().allowsOutput() && buffer.canExtract();
      }

      @Override
      public boolean canReceive() {
        return getMode().allowsInput() && buffer.canReceive();
      }
    };
  }

  private IFluidHandler createFluidView(FluidTank tank) {
    return new IFluidHandler() {
      @Override
      public int getTanks() {
        return tank.getTanks();
      }

      @Override
      public FluidStack getFluidInTank(int t) {
        return tank.getFluidInTank(t);
      }

      @Override
      public int getTankCapacity(int t) {
        return tank.getTankCapacity(t);
      }

      @Override
      public boolean isFluidValid(int t, FluidStack stack) {
        return getMode().allowsInput() && tank.isFluidValid(t, stack);
      }

      @Override
      public int fill(FluidStack resource, FluidAction action) {
        return getMode().allowsInput()
          ? tank.fill(resource, action)
          : 0;
      }

      @Override
      public FluidStack drain(FluidStack resource, FluidAction action) {
        return getMode().allowsOutput()
          ? tank.drain(resource, action)
          : FluidStack.EMPTY;
      }

      @Override
      public FluidStack drain(int maxDrain, FluidAction action) {
        return getMode().allowsOutput()
          ? tank.drain(maxDrain, action)
          : FluidStack.EMPTY;
      }
    };
  }

  private IItemHandler createItemView(ItemStackHandler handler) {
    return new IItemHandler() {
      @Override
      public int getSlots() {
        return handler.getSlots();
      }

      @Override
      public ItemStack getStackInSlot(int slot) {
        return handler.getStackInSlot(slot);
      }

      @Override
      public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        return getMode().allowsInput()
          ? handler.insertItem(slot, stack, simulate)
          : stack;
      }

      @Override
      public ItemStack extractItem(int slot, int amount, boolean simulate) {
        return getMode().allowsOutput()
          ? handler.extractItem(slot, amount, simulate)
          : ItemStack.EMPTY;
      }

      @Override
      public int getSlotLimit(int slot) {
        return handler.getSlotLimit(slot);
      }

      @Override
      public boolean isItemValid(int slot, ItemStack stack) {
        return getMode().allowsInput() && handler.isItemValid(slot, stack);
      }
    };
  }

  public TransferTerminalMode getMode() {
    return this.mode;
  }

  public void setMode(TransferTerminalMode mode) {
    if (this.mode == mode) {
      return;
    }
    this.mode = mode;
    if (
      this.level != null &&
      !this.level.isClientSide &&
      getBlockState().hasProperty(TransferTerminalBlock.MODE)
    ) {
      this.level.setBlock(
        this.worldPosition,
        getBlockState().setValue(TransferTerminalBlock.MODE, mode),
        Block.UPDATE_ALL
      );
      TransferNetworkManager.bumpTopologyVersion();
    }
    markSynced();
  }

  public Direction getAttachedBlockFace() {
    return getBlockState()
      .getOptionalValue(TransferTerminalBlock.FACING)
      .orElse(Direction.UP);
  }

  public BlockPos getAttachedBlockPos() {
    return this.worldPosition.relative(getAttachedBlockFace().getOpposite());
  }

  @Nullable
  public IEnergyStorage getEnergyCapability() {
    return this.energyCapabilityView;
  }

  @Nullable
  public IFluidHandler getFluidCapability() {
    return this.fluidCapabilityView;
  }

  @Nullable
  public IItemHandler getItemCapability() {
    return this.itemCapabilityView;
  }

  public long getEnergyStoredLong() {
    return this.energyBuffer != null
      ? this.energyBuffer.getEnergyStoredLong()
      : 0L;
  }

  public int getFluidAmount() {
    return this.fluidBuffer != null ? this.fluidBuffer.getFluidAmount() : 0;
  }

  public FluidStack getFluid() {
    return this.fluidBuffer != null
      ? this.fluidBuffer.getFluid()
      : FluidStack.EMPTY;
  }

  public void setFluidAmountClient(int amount) {
    if (this.fluidBuffer == null) {
      return;
    }
    FluidStack current = this.fluidBuffer.getFluid();
    int cap = this.fluidBuffer.getCapacity();
    if (amount <= 0) {
      this.fluidBuffer.setFluid(FluidStack.EMPTY);
    } else if (!current.isEmpty()) {
      this.fluidBuffer.setFluid(
        current.copyWithAmount(Math.min(cap, amount))
      );
    }
  }

  @Override
  public Component getDisplayName() {
    return getBlockState().getBlock().getName();
  }

  @Override
  public @Nullable AbstractContainerMenu createMenu(
    int containerId,
    Inventory playerInventory,
    Player player
  ) {
    return new TransferTerminalMenu(containerId, playerInventory, this);
  }

  @Nullable
  public ItemStackHandler getItemBuffer() {
    return this.itemBuffer;
  }

  /**
   * 仅由上游无线传输执行器调用，将网络能量直接写入 {@code OUTPUT} 端子内部缓存。
   */
  public long receiveNetworkEnergy(
    ModEnergyStorage sourceBuffer,
    long pathBudget
  ) {
    if (
      this.energyBuffer == null ||
      this.mode != TransferTerminalMode.OUTPUT ||
      pathBudget <= 0L
    ) {
      return 0L;
    }
    long space =
      this.energyBuffer.getCapacityLong() -
      this.energyBuffer.getEnergyStoredLong();
    long allowed = Math.min(
      space,
      Math.min(pathBudget, getProfile().transferRate())
    );
    if (allowed <= 0L) {
      return 0L;
    }
    long consumed = sourceBuffer.consumeEnergy(allowed);
    if (consumed > 0L) {
      this.energyBuffer.setEnergyStored(
        this.energyBuffer.getEnergyStoredLong() + consumed
      );
      setChanged();
    }
    return consumed;
  }

  @Nullable
  public IFluidHandler getNetworkFluidReceiver() {
    return this.mode == TransferTerminalMode.OUTPUT ? this.fluidBuffer : null;
  }

  @Nullable
  public IItemHandler getNetworkItemReceiver() {
    return this.mode == TransferTerminalMode.OUTPUT ? this.itemBuffer : null;
  }

  public void tick() {
    if (this.level == null || this.level.isClientSide) {
      return;
    }
    if (++this.tickCounter < getProfile().tickInterval()) {
      return;
    }
    this.tickCounter = 0;

    if (this.mode == TransferTerminalMode.BLOCKED) {
      return;
    }

    if (this.mode == TransferTerminalMode.INPUT) {
      pullFromAttached();
      broadcastToNetwork();
    } else if (this.mode == TransferTerminalMode.OUTPUT) {
      pushToAttached();
    }
  }

  private void pullFromAttached() {
    if (this.level == null) {
      return;
    }
    BlockPos attachedPos = getAttachedBlockPos();
    Direction attachedFace = getAttachedBlockFace();
    long rate = getProfile().transferRate();
    switch (getTransferType()) {
      case ENERGY -> {
        if (this.energyBuffer != null) {
          TransferExecutors.pullEnergyFromAttached(
            this.level,
            attachedPos,
            attachedFace,
            this.energyBuffer,
            rate
          );
        }
      }
      case FLUID -> {
        if (this.fluidBuffer != null) {
          TransferExecutors.pullFluidFromAttached(
            this.level,
            attachedPos,
            attachedFace,
            this.fluidBuffer,
            (int) Math.min(rate, Integer.MAX_VALUE)
          );
        }
      }
      case ITEM -> {
        if (this.itemBuffer != null) {
          TransferExecutors.pullItemsFromAttached(
            this.level,
            attachedPos,
            attachedFace,
            this.itemBuffer,
            (int) Math.min(rate, Integer.MAX_VALUE)
          );
        }
      }
    }
  }

  private void pushToAttached() {
    if (this.level == null) {
      return;
    }
    BlockPos attachedPos = getAttachedBlockPos();
    Direction attachedFace = getAttachedBlockFace();
    long rate = getProfile().transferRate();
    switch (getTransferType()) {
      case ENERGY -> {
        if (this.energyBuffer != null) {
          TransferExecutors.pushEnergyToAttached(
            this.level,
            attachedPos,
            attachedFace,
            this.energyBuffer,
            rate
          );
        }
      }
      case FLUID -> {
        if (this.fluidBuffer != null) {
          TransferExecutors.pushFluidToAttached(
            this.level,
            attachedPos,
            attachedFace,
            this.fluidBuffer,
            (int) Math.min(rate, Integer.MAX_VALUE)
          );
        }
      }
      case ITEM -> {
        if (this.itemBuffer != null) {
          TransferExecutors.pushItemsToAttached(
            this.level,
            attachedPos,
            attachedFace,
            this.itemBuffer,
            (int) Math.min(rate, Integer.MAX_VALUE)
          );
        }
      }
    }
  }

  private void broadcastToNetwork() {
    if (!(this.level instanceof ServerLevel serverLevel)) {
      return;
    }
    List<TransferRouteEndpoint> endpoints = getOrResolveRoutes();
    if (endpoints.isEmpty()) {
      return;
    }
    long rate = getProfile().transferRate();
    switch (getTransferType()) {
      case ENERGY -> {
        if (this.energyBuffer != null) {
          this.roundRobinCursor = TransferExecutors.distributeEnergy(
            serverLevel,
            this.energyBuffer,
            rate,
            endpoints,
            this.roundRobinCursor
          );
        }
      }
      case FLUID -> {
        if (this.fluidBuffer != null) {
          this.roundRobinCursor = TransferExecutors.distributeFluid(
            serverLevel,
            this.fluidBuffer,
            rate,
            endpoints,
            this.roundRobinCursor
          );
        }
      }
      case ITEM -> {
        if (this.itemBuffer != null) {
          this.roundRobinCursor = TransferExecutors.distributeItems(
            serverLevel,
            this.itemBuffer,
            rate,
            endpoints,
            this.roundRobinCursor
          );
        }
      }
    }
  }

  public List<TransferRouteEndpoint> getOrResolveRoutes() {
    long version = TransferNetworkManager.getTopologyVersion();
    if (this.cachedTopologyVersion != version) {
      this.cachedRoutes = TransferRouter.resolveEndpoints(this);
      this.cachedTopologyVersion = version;
    }
    return this.cachedRoutes;
  }

  public void dropBufferedItems(Level level, BlockPos pos) {
    if (this.itemBuffer == null) {
      return;
    }
    for (int i = 0; i < this.itemBuffer.getSlots(); i++) {
      ItemStack stack = this.itemBuffer.getStackInSlot(i);
      if (!stack.isEmpty()) {
        Containers.dropItemStack(
          level,
          pos.getX() + 0.5D,
          pos.getY() + 0.5D,
          pos.getZ() + 0.5D,
          stack
        );
        this.itemBuffer.setStackInSlot(i, ItemStack.EMPTY);
      }
    }
  }

  @Override
  public boolean hasNonDefaultDropData() {
    return (
      this.mode != TransferTerminalMode.INPUT ||
      getEnergyStoredLong() > 0L ||
      getFluidAmount() > 0 ||
      hasStoredItems()
    );
  }

  private boolean hasStoredItems() {
    if (this.itemBuffer == null) {
      return false;
    }
    for (int i = 0; i < this.itemBuffer.getSlots(); i++) {
      if (!this.itemBuffer.getStackInSlot(i).isEmpty()) {
        return true;
      }
    }
    return false;
  }

  @Deprecated
  @Override
  public void removeComponentsFromTag(CompoundTag tag) {
    tag.remove(MODE_TAG);
    tag.remove(ENERGY_TAG);
    tag.remove("Fluid");
    tag.remove(ITEMS_TAG);
  }

  @Override
  public void saveAdditional(
    CompoundTag tag,
    HolderLookup.Provider registries
  ) {
    super.saveAdditional(tag, registries);
    tag.putInt(MODE_TAG, this.mode.ordinal());
    if (
      this.energyBuffer != null &&
      this.energyBuffer.getEnergyStoredLong() > 0L
    ) {
      tag.putLong(ENERGY_TAG, this.energyBuffer.getEnergyStoredLong());
    }
    if (this.fluidBuffer != null && !this.fluidBuffer.isEmpty()) {
      this.fluidBuffer.writeToNBT(registries, tag);
    }
    if (this.itemBuffer != null && hasStoredItems()) {
      tag.put(ITEMS_TAG, this.itemBuffer.serializeNBT(registries));
    }
  }

  @Override
  public void onLoad() {
    super.onLoad();
    syncModeBlockState();
  }

  private void syncModeBlockState() {
    if (this.level != null && !this.level.isClientSide) {
      BlockState state = getBlockState();
      if (
        state.hasProperty(TransferTerminalBlock.MODE) &&
        state.getValue(TransferTerminalBlock.MODE) != this.mode
      ) {
        this.level.setBlock(
          this.worldPosition,
          state.setValue(TransferTerminalBlock.MODE, this.mode),
          Block.UPDATE_ALL
        );
      }
    }
  }

  @Override
  public void loadAdditional(
    CompoundTag tag,
    HolderLookup.Provider registries
  ) {
    super.loadAdditional(tag, registries);
    if (tag.contains(MODE_TAG)) {
      this.mode = TransferTerminalMode.byOrdinal(tag.getInt(MODE_TAG));
    }
    if (this.energyBuffer != null) {
      this.energyBuffer.setEnergyStored(tag.getLong(ENERGY_TAG));
    }
    if (this.fluidBuffer != null) {
      this.fluidBuffer.readFromNBT(registries, tag);
      this.lastSyncedFluid = this.fluidBuffer.getFluid().copy();
    }
    if (this.itemBuffer != null && tag.contains(ITEMS_TAG)) {
      this.itemBuffer.deserializeNBT(registries, tag.getCompound(ITEMS_TAG));
    }
    syncModeBlockState();
  }
}
