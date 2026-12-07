/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.blockentity;

import aestastel.coraconic.common.energy.EnergyFaceMode;
import aestastel.coraconic.common.energy.EnergyFaceModeHolder;
import aestastel.coraconic.common.energy.EnergyRelativeFace;
import aestastel.coraconic.common.fluid.FluidFaceStorage;
import aestastel.coraconic.common.fluid.FluidFaceTransfer;
import aestastel.coraconic.common.menu.FluidStorageUnitMenu;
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
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.EmptyEnergyStorage;
import net.neoforged.neoforge.fluids.FluidActionResult;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

/**
 * 流体存储单元 创造方块实体：空状态销毁所有输入流体，满状态按 {@link #CAPACITY}（2,147,483,647 mB）
 * 无限输出对应流体且接收同种流体并销毁。
 *
 * <p>Creative fluid storage unit block entity: voids all incoming fluids when
 * empty; when full ({@link Integer#MAX_VALUE} mB), infinitely outputs its fluid
 * and voids matching incoming fluid without changing stored volume.
 */
public class FluidStorageUnitCreativeBlockEntity
  extends BlockEntity
  implements MenuProvider, FluidUnitAccess
{

  public static final int CAPACITY = Integer.MAX_VALUE;
  public static final int SLOT_COUNT = 2;

  private FluidStack storedFluid = FluidStack.EMPTY;
  private final EnergyFaceModeHolder faceModes;
  private final IFluidHandler[] sideHandlers = new IFluidHandler[6];
  private final IFluidHandler nullSideHandler;

  private final IFluidHandler rawHandler = new IFluidHandler() {
    @Override
    public int getTanks() {
      return 1;
    }

    @Override
    public FluidStack getFluidInTank(int tank) {
      return tank == 0
        ? FluidStorageUnitCreativeBlockEntity.this.storedFluid
        : FluidStack.EMPTY;
    }

    @Override
    public int getTankCapacity(int tank) {
      return tank == 0 ? CAPACITY : 0;
    }

    @Override
    public boolean isFluidValid(int tank, FluidStack stack) {
      if (tank != 0 || stack.isEmpty()) {
        return false;
      }
      FluidStack current = FluidStorageUnitCreativeBlockEntity.this.storedFluid;
      return (
        current.isEmpty() ||
        FluidStack.isSameFluidSameComponents(current, stack)
      );
    }

    @Override
    public int fill(FluidStack resource, FluidAction action) {
      if (resource.isEmpty()) {
        return 0;
      }
      FluidStack current = FluidStorageUnitCreativeBlockEntity.this.storedFluid;
      if (
        !current.isEmpty() &&
        !FluidStack.isSameFluidSameComponents(current, resource)
      ) {
        return 0;
      }
      // 空态销毁所有输入流体；满态销毁同种流体输入，自身内容量不变。
      return resource.getAmount();
    }

    @Override
    public FluidStack drain(FluidStack resource, FluidAction action) {
      FluidStack current = FluidStorageUnitCreativeBlockEntity.this.storedFluid;
      if (
        resource.isEmpty() ||
        current.isEmpty() ||
        !FluidStack.isSameFluidSameComponents(current, resource)
      ) {
        return FluidStack.EMPTY;
      }
      return current.copyWithAmount(resource.getAmount());
    }

    @Override
    public FluidStack drain(int maxDrain, FluidAction action) {
      FluidStack current = FluidStorageUnitCreativeBlockEntity.this.storedFluid;
      if (maxDrain <= 0 || current.isEmpty()) {
        return FluidStack.EMPTY;
      }
      return current.copyWithAmount(maxDrain);
    }
  };

  private final ItemStackHandler inventory = new ItemStackHandler(SLOT_COUNT) {
    @Override
    protected void onContentsChanged(int slot) {
      FluidStorageUnitCreativeBlockEntity.this.setChanged();
    }
  };

  public FluidStorageUnitCreativeBlockEntity(
    BlockEntityType<?> type,
    BlockPos pos,
    BlockState state
  ) {
    super(type, pos, state);
    this.faceModes = new EnergyFaceModeHolder(
      this,
      () -> isFull() ? EnergyFaceMode.OUTPUT : EnergyFaceMode.INPUT,
      mode -> true,
      EmptyEnergyStorage.INSTANCE,
      this::setChanged
    );
    for (Direction side : Direction.values()) {
      this.sideHandlers[side.get3DDataValue()] = new FluidFaceStorage(
        this.rawHandler,
        this,
        side
      );
    }
    this.nullSideHandler = new FluidFaceStorage(this.rawHandler, this, null);
  }

  public boolean isFull() {
    return !this.storedFluid.isEmpty();
  }

  /** 每个服务器 tick 处理容器充放槽与六面主动流体传输。 */
  public void tick() {
    if (this.level == null || this.level.isClientSide) {
      return;
    }
    fillContainerSlot();
    drainContainerSlot();
    FluidFaceTransfer.transferFaces(
      this.level,
      this.worldPosition,
      this,
      CAPACITY,
      this::getFluidHandlerForSide
    );
  }

  private void fillContainerSlot() {
    if (!isFull()) {
      return;
    }
    ItemStack stack = this.inventory.getStackInSlot(
      FluidStorageUnitBlockEntity.FILL_SLOT
    );
    if (stack.isEmpty()) {
      return;
    }
    FluidActionResult result = FluidUtil.tryFillContainer(
      stack,
      this.rawHandler,
      CAPACITY,
      null,
      true
    );
    if (result.isSuccess()) {
      this.inventory.setStackInSlot(
        FluidStorageUnitBlockEntity.FILL_SLOT,
        result.getResult()
      );
    }
  }

  private void drainContainerSlot() {
    ItemStack stack = this.inventory.getStackInSlot(
      FluidStorageUnitBlockEntity.DRAIN_SLOT
    );
    if (stack.isEmpty()) {
      return;
    }
    FluidActionResult result = FluidUtil.tryEmptyContainer(
      stack,
      this.rawHandler,
      CAPACITY,
      null,
      true
    );
    if (result.isSuccess()) {
      this.inventory.setStackInSlot(
        FluidStorageUnitBlockEntity.DRAIN_SLOT,
        result.getResult()
      );
    }
  }

  /** {@return 面向指定世界面的带模式门控流体处理器} */
  public IFluidHandler getFluidHandlerForSide(@Nullable Direction side) {
    return side == null
      ? this.nullSideHandler
      : this.sideHandlers[side.get3DDataValue()];
  }

  // ---------------------------------------------------------------------------
  // FluidUnitAccess / FluidFaceConfigurable
  // ---------------------------------------------------------------------------

  @Override
  public int getCapacity() {
    return CAPACITY;
  }

  @Override
  public int getFluidAmount() {
    return this.storedFluid.isEmpty() ? 0 : CAPACITY;
  }

  @Override
  public FluidStack getFluid() {
    return this.storedFluid;
  }

  @Override
  public void setFluidAmountClient(int amount) {
    // 创造流体单元内容量由是否含流体决定（0 或 Integer.MAX_VALUE），不由液量数据槽修改。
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
    return Component.translatable("block.coraconic.fluid_storage_unit_creative");
  }

  @Override
  public FluidStorageUnitMenu createMenu(
    int containerId,
    Inventory playerInventory,
    Player player
  ) {
    return new FluidStorageUnitMenu(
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
    if (
      this.storedFluid.isEmpty() &&
      isEmpty() &&
      !hasNonDefaultFaceModes()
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
    tag.remove("Fluid");
    tag.remove("inventory");
    tag.remove(EnergyFaceModeHolder.TAG_KEY);
  }

  @Override
  public void saveAdditional(
    CompoundTag tag,
    HolderLookup.Provider registries
  ) {
    super.saveAdditional(tag, registries);
    if (!this.storedFluid.isEmpty()) {
      tag.put("Fluid", this.storedFluid.save(registries));
    }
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
    if (tag.contains("Fluid", Tag.TAG_COMPOUND)) {
      FluidStack parsed = FluidStack.parseOptional(
        registries,
        tag.getCompound("Fluid")
      );
      this.storedFluid = parsed.isEmpty()
        ? FluidStack.EMPTY
        : parsed.copyWithAmount(CAPACITY);
    } else {
      this.storedFluid = FluidStack.EMPTY;
    }
    if (tag.contains("inventory")) {
      this.inventory.deserializeNBT(registries, tag.getCompound("inventory"));
    } else {
      clearContent();
    }
    MachineStateSupport.sanitizeInventory(this.inventory, SLOT_COUNT);
    this.faceModes.load(tag);
  }

  @Override
  public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
    CompoundTag tag = new CompoundTag();
    if (!this.storedFluid.isEmpty()) {
      tag.put("Fluid", this.storedFluid.save(registries));
    }
    return tag;
  }

  @Override
  public Packet<ClientGamePacketListener> getUpdatePacket() {
    return ClientboundBlockEntityDataPacket.create(this);
  }
}
