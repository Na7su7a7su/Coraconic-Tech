/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.transfer;

import aestastel.coraconic.common.block.ModBlocks;
import aestastel.coraconic.common.block.transfer.AbstractTransferNodeBlock;
import aestastel.coraconic.common.blockentity.ModBlockEntityType;
import aestastel.coraconic.common.blockentity.transfer.AbstractTransferNodeBlockEntity;
import aestastel.coraconic.common.blockentity.transfer.TransferTerminalBlockEntity;
import aestastel.coraconic.common.energy.ModEnergyStorage;
import aestastel.coraconic.common.machine.MachineTier;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

/**
 * 同一方块空间内单个朝向的独立普通端子部件：
 * 拥有各自的类型、等级、输入/输出/阻断模式、独立缓存、独立无线连线列表与独立路由。
 */
public final class TransferTerminalPart {

  public static final String FACING_TAG = "facing";
  public static final String TYPE_TAG = "type";
  public static final String TIER_TAG = "tier";
  public static final String MODE_TAG = "terminal_mode";
  public static final String ENERGY_TAG = "energy";
  public static final String FLUID_TAG = "Fluid";
  public static final String ITEMS_TAG = "items";
  public static final String LINKED_ENDPOINTS_TAG = "linked_endpoints";

  private final TransferTerminalBlockEntity owner;
  private final Direction facing;
  private final TransferNodeProfile profile;
  private TransferTerminalMode mode;

  private final Set<TransferLinkEndpoint> linkedEndpoints =
    new LinkedHashSet<>();

  private int tickCounter;
  private int roundRobinCursor;
  private long cachedTopologyVersion = -1L;
  private List<TransferRouteEndpoint> cachedRoutes = List.of();
  // 物品端子每 tick 平滑令牌桶（单位：1/20 个物品，保持精确 16/64/144/512 个/秒同时消除 5 tick 休眠掉速）
  private int itemPullCreditTwentieths;
  private int itemPushCreditTwentieths;
  private int itemNetworkCreditTwentieths;
  private int[] itemEndpointCreditTwentieths = new int[0];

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

  public TransferTerminalPart(
    TransferTerminalBlockEntity owner,
    Direction facing,
    TransferNodeProfile profile,
    TransferTerminalMode initialMode
  ) {
    this.owner = owner;
    this.facing = facing;
    this.profile = profile;
    this.mode = initialMode != null ? initialMode : TransferTerminalMode.INPUT;

    if (profile.type() == TransferType.ENERGY) {
      this.energyBuffer = new ModEnergyStorage(
        profile.bufferCapacity(),
        profile.transferRate(),
        profile.transferRate(),
        owner::setChanged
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
          owner.setChanged();
          FluidStack current = this.getFluid();
          if (
            !FluidStack.isSameFluidSameComponents(
              TransferTerminalPart.this.lastSyncedFluid,
              current
            )
          ) {
            TransferTerminalPart.this.lastSyncedFluid = current.copy();
            owner.markPartSynced();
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
          owner.setChanged();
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
        return getMode().allowsInput() ? tank.fill(resource, action) : 0;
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

  public TransferTerminalBlockEntity getOwner() {
    return this.owner;
  }

  public Direction getFacing() {
    return this.facing;
  }

  public Direction getAttachedSide() {
    return this.facing.getOpposite();
  }

  public BlockPos getAttachedBlockPos() {
    return this.owner.getBlockPos().relative(getAttachedSide());
  }

  public TransferNodeProfile getProfile() {
    return this.profile;
  }

  public TransferType getTransferType() {
    return this.profile.type();
  }

  public MachineTier getTier() {
    return this.profile.tier();
  }

  public AbstractTransferNodeBlock getBlock() {
    return ModBlocks.getTransferNode(
      this.profile.type(),
      TransferNodeRole.TERMINAL,
      this.profile.tier()
    ).get();
  }

  public Component getDisplayName() {
    return getBlock().getName();
  }

  public TransferLinkEndpoint getEndpoint() {
    return TransferLinkEndpoint.of(this.owner.getBlockPos(), this.facing);
  }

  public TransferTerminalMode getMode() {
    return this.mode;
  }

  public void setMode(TransferTerminalMode mode) {
    if (mode == null || this.mode == mode) {
      return;
    }
    this.mode = mode;
    this.owner.onPartModeChanged(this);
  }

  // ---- 无线连线管理 ----

  public Collection<TransferLinkEndpoint> getLinkedEndpoints() {
    return Collections.unmodifiableSet(this.linkedEndpoints);
  }

  public int getLinkedNodeCount() {
    return this.linkedEndpoints.size();
  }

  public boolean isLinkedTo(TransferLinkEndpoint target) {
    if (this.linkedEndpoints.contains(target)) {
      return true;
    }
    if (target.face() != null) {
      return this.linkedEndpoints.contains(
        TransferLinkEndpoint.of(target.pos())
      );
    }
    return false;
  }

  public boolean isLinkedToPos(BlockPos pos) {
    for (TransferLinkEndpoint ep : this.linkedEndpoints) {
      if (ep.pos().equals(pos)) {
        return true;
      }
    }
    return false;
  }

  public void addLinkEndpointInternal(TransferLinkEndpoint target) {
    if (this.linkedEndpoints.add(target)) {
      this.owner.markPartSynced();
    }
  }

  public void removeLinkEndpointInternal(TransferLinkEndpoint target) {
    boolean removed = this.linkedEndpoints.remove(target);
    if (!removed && target.face() != null) {
      removed = this.linkedEndpoints.remove(
        TransferLinkEndpoint.of(target.pos())
      );
    }
    if (!removed && target.face() == null) {
      removed = this.linkedEndpoints.removeIf(ep -> ep.pos().equals(target.pos()));
    }
    if (removed) {
      this.owner.markPartSynced();
    }
  }

  public void pruneStaleLoadedLinks() {
    Level level = this.owner.getLevel();
    if (level == null || this.linkedEndpoints.isEmpty()) {
      return;
    }
    boolean changed = false;
    for (TransferLinkEndpoint peerEp : List.copyOf(this.linkedEndpoints)) {
      if (!level.isLoaded(peerEp.pos())) {
        continue;
      }
      TransferNodeRef peer = TransferNodeRef.resolve(level, peerEp);
      if (peer == null || peer.transferType() != getTransferType()) {
        this.linkedEndpoints.remove(peerEp);
        changed = true;
      }
    }
    if (changed) {
      this.owner.markPartSynced();
    }
  }

  public void unlinkAllNodes() {
    Level level = this.owner.getLevel();
    if (level == null || this.linkedEndpoints.isEmpty()) {
      this.linkedEndpoints.clear();
      return;
    }
    TransferLinkEndpoint selfEp = getEndpoint();
    for (TransferLinkEndpoint peerEp : List.copyOf(this.linkedEndpoints)) {
      if (!level.isLoaded(peerEp.pos())) {
        continue;
      }
      TransferNodeRef peer = TransferNodeRef.resolve(level, peerEp);
      if (peer != null) {
        peer.removeLinkEndpointInternal(selfEp);
      } else if (
        level.getBlockEntity(peerEp.pos()) instanceof
          AbstractTransferNodeBlockEntity rawPeer
      ) {
        rawPeer.removeLinkEndpointInternal(selfEp);
      }
    }
    this.linkedEndpoints.clear();
  }

  // ---- 能力与缓存访问 ----

  public @Nullable IEnergyStorage getEnergyCapability() {
    return this.energyCapabilityView;
  }

  public @Nullable IFluidHandler getFluidCapability() {
    return this.fluidCapabilityView;
  }

  public @Nullable IItemHandler getItemCapability() {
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

  public @Nullable ItemStackHandler getItemBuffer() {
    return this.itemBuffer;
  }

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
      Math.min(pathBudget, this.profile.transferRate())
    );
    if (allowed <= 0L) {
      return 0L;
    }
    long consumed = sourceBuffer.consumeEnergy(allowed);
    if (consumed > 0L) {
      this.energyBuffer.setEnergyStored(
        this.energyBuffer.getEnergyStoredLong() + consumed
      );
      this.owner.setChanged();
    }
    return consumed;
  }

  public @Nullable IFluidHandler getNetworkFluidReceiver() {
    return this.mode == TransferTerminalMode.OUTPUT ? this.fluidBuffer : null;
  }

  public @Nullable IItemHandler getNetworkItemReceiver() {
    return this.mode == TransferTerminalMode.OUTPUT ? this.itemBuffer : null;
  }

  // ---- 运行逻辑 ----

  public void tick() {
    Level level = this.owner.getLevel();
    if (level == null || level.isClientSide) {
      return;
    }

    if (this.mode == TransferTerminalMode.BLOCKED) {
      return;
    }

    if (getTransferType() == TransferType.ITEM) {
      tickItemSmooth(level);
      return;
    }

    if (++this.tickCounter < this.profile.tickInterval()) {
      return;
    }
    this.tickCounter = 0;

    if (this.mode == TransferTerminalMode.INPUT) {
      pullFromAttached(level);
      broadcastToNetwork(level);
    } else if (this.mode == TransferTerminalMode.OUTPUT) {
      pushToAttached(level);
    }
  }

  /**
   * 物品端子每 tick 平滑令牌桶调度：精确保持标称 {@code 16/64/144/512 物品/秒} 速率，
   * 每 tick 实时补充并仅按实际搬运数量扣减预算（上限缓存 1 个 5-tick 周期的余量），
   * 彻底消除原先每 5 tick 才尝试一次导致的容器/机器槽位空窗掉速。
   */
  private void tickItemSmooth(Level level) {
    if (this.itemBuffer == null) {
      return;
    }
    int perSecond = (int) Math.min(
      Integer.MAX_VALUE,
      this.profile.transferRate() * (20L / Math.max(1, this.profile.tickInterval()))
    );
    int maxBucket = (int) Math.min(
      Integer.MAX_VALUE,
      this.profile.transferRate() * 20L
    );

    if (this.mode == TransferTerminalMode.INPUT) {
      this.itemPullCreditTwentieths = Math.min(
        maxBucket,
        this.itemPullCreditTwentieths + perSecond
      );
      int pullBudget = this.itemPullCreditTwentieths / 20;
      if (pullBudget > 0) {
        int pulled = TransferExecutors.pullItemsFromAttached(
          level,
          getAttachedBlockPos(),
          this.facing,
          this.itemBuffer,
          pullBudget
        );
        if (pulled > 0) {
          this.itemPullCreditTwentieths = Math.max(
            0,
            this.itemPullCreditTwentieths - pulled * 20
          );
        }
      }

      this.itemNetworkCreditTwentieths = Math.min(
        maxBucket,
        this.itemNetworkCreditTwentieths + perSecond
      );
      if (level instanceof ServerLevel serverLevel) {
        List<TransferRouteEndpoint> endpoints = getOrResolveRoutes();
        if (!endpoints.isEmpty()) {
          if (this.itemEndpointCreditTwentieths.length != endpoints.size()) {
            this.itemEndpointCreditTwentieths = new int[endpoints.size()];
          }
          for (int i = 0; i < endpoints.size(); i++) {
            long epPerCycle = endpoints.get(i).bottleneckRate();
            int epPerSecond = (int) Math.min(
              Integer.MAX_VALUE,
              epPerCycle * (20L / Math.max(1, this.profile.tickInterval()))
            );
            int epMaxBucket = (int) Math.min(
              Integer.MAX_VALUE,
              epPerCycle * 20L
            );
            this.itemEndpointCreditTwentieths[i] = Math.min(
              epMaxBucket,
              this.itemEndpointCreditTwentieths[i] + epPerSecond
            );
          }
          int netBudget = this.itemNetworkCreditTwentieths / 20;
          if (netBudget > 0) {
            TransferExecutors.ItemDistributionResult res =
              TransferExecutors.distributeItemsWithBudgets(
                serverLevel,
                this.itemBuffer,
                netBudget,
                endpoints,
                this.itemEndpointCreditTwentieths,
                this.roundRobinCursor
              );
            this.roundRobinCursor = res.nextCursor();
            if (res.totalMoved() > 0) {
              this.itemNetworkCreditTwentieths = Math.max(
                0,
                this.itemNetworkCreditTwentieths - res.totalMoved() * 20
              );
            }
          }
        }
      }
    } else if (this.mode == TransferTerminalMode.OUTPUT) {
      this.itemPushCreditTwentieths = Math.min(
        maxBucket,
        this.itemPushCreditTwentieths + perSecond
      );
      int pushBudget = this.itemPushCreditTwentieths / 20;
      if (pushBudget > 0) {
        int pushed = TransferExecutors.pushItemsToAttached(
          level,
          getAttachedBlockPos(),
          this.facing,
          this.itemBuffer,
          pushBudget
        );
        if (pushed > 0) {
          this.itemPushCreditTwentieths = Math.max(
            0,
            this.itemPushCreditTwentieths - pushed * 20
          );
        }
      }
    }
  }

  private void pullFromAttached(Level level) {
    BlockPos attachedPos = getAttachedBlockPos();
    Direction attachedFace = this.facing;
    long rate = this.profile.transferRate();
    switch (getTransferType()) {
      case ENERGY -> {
        if (this.energyBuffer != null) {
          TransferExecutors.pullEnergyFromAttached(
            level,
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
            level,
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
            level,
            attachedPos,
            attachedFace,
            this.itemBuffer,
            (int) Math.min(rate, Integer.MAX_VALUE)
          );
        }
      }
    }
  }

  private void pushToAttached(Level level) {
    BlockPos attachedPos = getAttachedBlockPos();
    Direction attachedFace = this.facing;
    long rate = this.profile.transferRate();
    switch (getTransferType()) {
      case ENERGY -> {
        if (this.energyBuffer != null) {
          TransferExecutors.pushEnergyToAttached(
            level,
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
            level,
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
            level,
            attachedPos,
            attachedFace,
            this.itemBuffer,
            (int) Math.min(rate, Integer.MAX_VALUE)
          );
        }
      }
    }
  }

  private void broadcastToNetwork(Level level) {
    if (!(level instanceof ServerLevel serverLevel)) {
      return;
    }
    List<TransferRouteEndpoint> endpoints = getOrResolveRoutes();
    if (endpoints.isEmpty()) {
      return;
    }
    long rate = this.profile.transferRate();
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
      this.itemEndpointCreditTwentieths = new int[this.cachedRoutes.size()];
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

  /**
   * 构造该部件对应的掉落物堆栈（若含非默认模式或缓存则自动附带单端子格式 BLOCK_ENTITY_DATA，不含连线）。
   */
  public ItemStack createDropStack(HolderLookup.Provider registries) {
    ItemStack stack = new ItemStack(getBlock());
    if (hasNonDefaultDropData()) {
      CompoundTag tag = new CompoundTag();
      saveStateFields(tag, registries, false);
      if (!tag.isEmpty()) {
        BlockEntity.addEntityType(
          tag,
          ModBlockEntityType.TRANSFER_TERMINAL_ENTITY.get()
        );
        stack.set(DataComponents.BLOCK_ENTITY_DATA, CustomData.of(tag));
      }
    }
    return stack;
  }

  public CompoundTag saveToTag(HolderLookup.Provider registries) {
    CompoundTag tag = new CompoundTag();
    tag.putByte(FACING_TAG, (byte) this.facing.get3DDataValue());
    tag.putString(TYPE_TAG, this.profile.type().id());
    tag.putString(TIER_TAG, this.profile.tier().id());
    saveStateFields(tag, registries, true);
    return tag;
  }

  public void saveStateFields(
    CompoundTag tag,
    HolderLookup.Provider registries,
    boolean includeLinks
  ) {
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
    if (includeLinks && !this.linkedEndpoints.isEmpty()) {
      ListTag list = new ListTag();
      for (TransferLinkEndpoint ep : this.linkedEndpoints) {
        list.add(ep.saveToTag());
      }
      tag.put(LINKED_ENDPOINTS_TAG, list);
    }
  }

  public void loadStateFields(
    CompoundTag tag,
    HolderLookup.Provider registries,
    boolean loadLinks
  ) {
    if (tag.contains(MODE_TAG)) {
      this.mode = TransferTerminalMode.byOrdinal(tag.getInt(MODE_TAG));
    }
    if (this.energyBuffer != null) {
      this.energyBuffer.setEnergyStored(tag.getLong(ENERGY_TAG));
    }
    if (this.fluidBuffer != null) {
      if (tag.contains(FLUID_TAG)) {
        this.fluidBuffer.readFromNBT(registries, tag);
      } else {
        this.fluidBuffer.setFluid(FluidStack.EMPTY);
      }
      this.lastSyncedFluid = this.fluidBuffer.getFluid().copy();
    }
    if (this.itemBuffer != null) {
      if (tag.contains(ITEMS_TAG)) {
        this.itemBuffer.deserializeNBT(registries, tag.getCompound(ITEMS_TAG));
      } else {
        for (int i = 0; i < this.itemBuffer.getSlots(); i++) {
          this.itemBuffer.setStackInSlot(i, ItemStack.EMPTY);
        }
      }
    }
    if (loadLinks) {
      this.linkedEndpoints.clear();
      if (tag.contains(LINKED_ENDPOINTS_TAG, Tag.TAG_LIST)) {
        ListTag list = tag.getList(LINKED_ENDPOINTS_TAG, Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
          this.linkedEndpoints.add(
            TransferLinkEndpoint.loadFromTag(list.getCompound(i))
          );
        }
      } else if (tag.contains("linked_nodes", Tag.TAG_LONG_ARRAY)) {
        for (long encoded : tag.getLongArray("linked_nodes")) {
          this.linkedEndpoints.add(
            TransferLinkEndpoint.of(BlockPos.of(encoded))
          );
        }
      }
    }
  }

  public static @Nullable TransferTerminalPart loadFromTag(
    TransferTerminalBlockEntity owner,
    CompoundTag tag,
    HolderLookup.Provider registries
  ) {
    if (!tag.contains(FACING_TAG) || !tag.contains(TYPE_TAG) || !tag.contains(TIER_TAG)) {
      return null;
    }
    Direction facing = Direction.from3DDataValue(
      tag.getByte(FACING_TAG) & 0xFF
    );
    TransferType type = TransferType.byId(tag.getString(TYPE_TAG));
    MachineTier tier = parseTier(tag.getString(TIER_TAG));
    TransferNodeProfile profile = TransferProfiles.get(
      type,
      TransferNodeRole.TERMINAL,
      tier
    );
    TransferTerminalPart part = new TransferTerminalPart(
      owner,
      facing,
      profile,
      TransferTerminalMode.INPUT
    );
    part.loadStateFields(tag, registries, true);
    return part;
  }

  private static MachineTier parseTier(String id) {
    for (MachineTier tier : MachineTier.values()) {
      if (tier.id().equals(id)) {
        return tier;
      }
    }
    return MachineTier.PRIMITIVE;
  }
}
