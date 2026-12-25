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
import aestastel.coraconic.common.transfer.TransferLinkEndpoint;
import aestastel.coraconic.common.transfer.TransferNetworkManager;
import aestastel.coraconic.common.transfer.TransferNodeProfile;
import aestastel.coraconic.common.transfer.TransferRouteEndpoint;
import aestastel.coraconic.common.transfer.TransferTerminalMode;
import aestastel.coraconic.common.transfer.TransferTerminalPart;
import aestastel.coraconic.common.transfer.TransferType;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.data.ModelProperty;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

/**
 * 普通端子方块实体：在同一方块空间内托管 1~6 个独立朝向的 {@link TransferTerminalPart}。
 *
 * <p>每个已安装的朝向部件均可拥有各自的类型（能量/流体/物品）、等级（初始~卓越）、
 * 输入/输出/阻断三态模式、独立缓存、独立 GUI 以及独立无线连线与路由。
 */
public class TransferTerminalBlockEntity
  extends AbstractTransferNodeBlockEntity
  implements MenuProvider
{

  public static final ModelProperty<Map<Direction, Block>> PARTS_MODEL_PROPERTY =
    new ModelProperty<>();

  private static final String MULTI_PARTS_TAG = "multi_parts";

  private final EnumMap<Direction, TransferTerminalPart> parts =
    new EnumMap<>(Direction.class);
  private Direction primaryFacing;
  @Nullable
  private VoxelShape combinedShapeCache;

  public TransferTerminalBlockEntity(
    BlockEntityType<?> type,
    BlockPos pos,
    BlockState state,
    TransferNodeProfile profile
  ) {
    super(type, pos, state, profile);
    Direction initialFacing = state
      .getOptionalValue(TransferTerminalBlock.FACING)
      .orElse(Direction.UP);
    TransferTerminalMode initialMode = state
      .getOptionalValue(TransferTerminalBlock.MODE)
      .orElse(TransferTerminalMode.INPUT);
    this.primaryFacing = initialFacing;
    this.parts.put(
      initialFacing,
      new TransferTerminalPart(this, initialFacing, profile, initialMode)
    );
  }

  // ==================== 多面端子管理 API ====================

  public boolean hasTerminal(Direction facing) {
    return this.parts.containsKey(facing);
  }

  public @Nullable TransferTerminalPart getTerminal(Direction facing) {
    return this.parts.get(facing);
  }

  public @Nullable TransferTerminalPart getPrimaryTerminal() {
    TransferTerminalPart primary = this.parts.get(this.primaryFacing);
    if (primary != null) {
      return primary;
    }
    for (TransferTerminalPart part : this.parts.values()) {
      this.primaryFacing = part.getFacing();
      return part;
    }
    return null;
  }

  public Direction getPrimaryFacing() {
    TransferTerminalPart primary = getPrimaryTerminal();
    return primary != null ? primary.getFacing() : this.primaryFacing;
  }

  public int getTerminalCount() {
    return this.parts.size();
  }

  public Set<Direction> getInstalledFaces() {
    return Collections.unmodifiableSet(this.parts.keySet());
  }

  public Collection<TransferTerminalPart> getTerminals() {
    return Collections.unmodifiableCollection(this.parts.values());
  }

  /**
   * 在空闲朝向新增一个独立端子部件（允许与同格已有端子不同类型或不同等级）。
   */
  public boolean addTerminal(
    Direction facing,
    TransferNodeProfile partProfile,
    @Nullable CompoundTag itemEntityTag,
    HolderLookup.Provider registries
  ) {
    if (facing == null || partProfile == null || this.parts.containsKey(facing)) {
      return false;
    }
    TransferTerminalPart part = new TransferTerminalPart(
      this,
      facing,
      partProfile,
      TransferTerminalMode.INPUT
    );
    if (itemEntityTag != null && !itemEntityTag.isEmpty()) {
      part.loadStateFields(itemEntityTag, registries, false);
    }
    this.parts.put(facing, part);
    if (this.parts.size() == 1) {
      this.primaryFacing = facing;
    }
    invalidateGeometryAndCaps();
    TransferNetworkManager.bumpTopologyVersion();
    markPartSynced();
    return true;
  }

  /**
   * 仅移除指定朝向的端子部件并断开该部件的无线连线，保留同格其余朝向端子不受影响。
   */
  public @Nullable TransferTerminalPart removeTerminal(Direction facing) {
    TransferTerminalPart removed = this.parts.remove(facing);
    if (removed == null) {
      return null;
    }
    removed.unlinkAllNodes();
    if (this.primaryFacing == facing) {
      TransferTerminalPart nextPrimary = getPrimaryTerminal();
      if (nextPrimary != null) {
        this.primaryFacing = nextPrimary.getFacing();
      }
    }
    invalidateGeometryAndCaps();
    TransferNetworkManager.bumpTopologyVersion();
    if (!this.parts.isEmpty()) {
      syncPrimaryBlockState();
      markPartSynced();
    } else {
      setChanged();
    }
    return removed;
  }

  public VoxelShape getCombinedShape() {
    if (this.combinedShapeCache == null) {
      if (this.parts.isEmpty()) {
        this.combinedShapeCache = TransferTerminalBlock.shapeForFace(
          this.primaryFacing
        );
      } else {
        VoxelShape shape = Shapes.empty();
        for (Direction facing : this.parts.keySet()) {
          shape = Shapes.or(shape, TransferTerminalBlock.shapeForFace(facing));
        }
        this.combinedShapeCache = shape;
      }
    }
    return this.combinedShapeCache;
  }

  private void invalidateGeometryAndCaps() {
    this.combinedShapeCache = null;
    if (this.level != null) {
      if (this.level.isClientSide) {
        requestModelDataUpdate();
      } else {
        this.level.invalidateCapabilities(this.worldPosition);
      }
    }
  }

  public void markPartSynced() {
    this.combinedShapeCache = null;
    if (this.level != null && this.level.isClientSide) {
      requestModelDataUpdate();
    }
    super.markSynced();
  }

  public void onPartModeChanged(TransferTerminalPart part) {
    if (this.level != null && !this.level.isClientSide) {
      if (part.getFacing() == this.primaryFacing) {
        syncPrimaryBlockState();
      }
      this.level.invalidateCapabilities(this.worldPosition);
      TransferNetworkManager.bumpTopologyVersion();
    }
    markPartSynced();
  }

  private void syncPrimaryBlockState() {
    if (this.level == null || this.level.isClientSide) {
      return;
    }
    TransferTerminalPart primary = getPrimaryTerminal();
    if (primary == null) {
      return;
    }
    BlockState current = getBlockState();
    BlockState updated = current;
    if (
      updated.hasProperty(TransferTerminalBlock.FACING) &&
      updated.getValue(TransferTerminalBlock.FACING) != primary.getFacing()
    ) {
      updated = updated.setValue(
        TransferTerminalBlock.FACING,
        primary.getFacing()
      );
    }
    if (
      updated.hasProperty(TransferTerminalBlock.MODE) &&
      updated.getValue(TransferTerminalBlock.MODE) != primary.getMode()
    ) {
      updated = updated.setValue(TransferTerminalBlock.MODE, primary.getMode());
    }
    if (updated != current) {
      this.level.setBlock(this.worldPosition, updated, Block.UPDATE_ALL);
    }
  }

  @Override
  public ModelData getModelData() {
    EnumMap<Direction, Block> map = new EnumMap<>(Direction.class);
    for (TransferTerminalPart part : this.parts.values()) {
      map.put(part.getFacing(), part.getBlock());
    }
    return ModelData.builder()
      .with(PARTS_MODEL_PROPERTY, Collections.unmodifiableMap(map))
      .build();
  }

  // ==================== 分面能力视图（多面隔离 + 单面兼容） ====================

  private @Nullable TransferTerminalPart resolvePartForCapability(
    @Nullable Direction side,
    TransferType type
  ) {
    if (side != null) {
      TransferTerminalPart attached = this.parts.get(side.getOpposite());
      if (attached != null && attached.getTransferType() == type) {
        return attached;
      }
      if (this.parts.size() == 1) {
        TransferTerminalPart only = getPrimaryTerminal();
        return only != null && only.getTransferType() == type ? only : null;
      }
      return null;
    }
    for (TransferTerminalPart part : this.parts.values()) {
      if (part.getTransferType() == type) {
        return part;
      }
    }
    return null;
  }

  public @Nullable IEnergyStorage getEnergyCapabilityForSide(
    @Nullable Direction side
  ) {
    TransferTerminalPart part = resolvePartForCapability(
      side,
      TransferType.ENERGY
    );
    return part != null ? part.getEnergyCapability() : null;
  }

  public @Nullable IFluidHandler getFluidCapabilityForSide(
    @Nullable Direction side
  ) {
    TransferTerminalPart part = resolvePartForCapability(
      side,
      TransferType.FLUID
    );
    return part != null ? part.getFluidCapability() : null;
  }

  public @Nullable IItemHandler getItemCapabilityForSide(
    @Nullable Direction side
  ) {
    TransferTerminalPart part = resolvePartForCapability(
      side,
      TransferType.ITEM
    );
    return part != null ? part.getItemCapability() : null;
  }

  // ==================== 运行循环 ====================

  public void tick() {
    if (this.level == null || this.level.isClientSide) {
      return;
    }
    for (TransferTerminalPart part : this.parts.values()) {
      part.tick();
    }
  }

  // ==================== 单面菜单打开 ====================

  public MenuProvider createMenuProviderForFace(Direction facing) {
    return new MenuProvider() {
      @Override
      public Component getDisplayName() {
        TransferTerminalPart part = getTerminal(facing);
        return part != null
          ? part.getDisplayName()
          : TransferTerminalBlockEntity.this.getDisplayName();
      }

      @Override
      public @Nullable AbstractContainerMenu createMenu(
        int containerId,
        Inventory playerInventory,
        Player player
      ) {
        TransferTerminalPart part = getTerminal(facing);
        if (part == null) {
          part = getPrimaryTerminal();
        }
        return part != null
          ? new TransferTerminalMenu(
              containerId,
              playerInventory,
              TransferTerminalBlockEntity.this,
              part.getFacing()
            )
          : null;
      }
    };
  }

  @Override
  public Component getDisplayName() {
    TransferTerminalPart primary = getPrimaryTerminal();
    return primary != null
      ? primary.getDisplayName()
      : getBlockState().getBlock().getName();
  }

  @Override
  public @Nullable AbstractContainerMenu createMenu(
    int containerId,
    Inventory playerInventory,
    Player player
  ) {
    TransferTerminalPart primary = getPrimaryTerminal();
    return primary != null
      ? new TransferTerminalMenu(
          containerId,
          playerInventory,
          this,
          primary.getFacing()
        )
      : null;
  }

  // ==================== 向后兼容单端子委托方法 ====================

  @Override
  public TransferNodeProfile getProfile() {
    TransferTerminalPart primary = getPrimaryTerminal();
    return primary != null ? primary.getProfile() : super.getProfile();
  }

  @Override
  public TransferType getTransferType() {
    return getProfile().type();
  }

  @Override
  public Collection<TransferLinkEndpoint> getLinkedEndpoints() {
    TransferTerminalPart primary = getPrimaryTerminal();
    return primary != null ? primary.getLinkedEndpoints() : List.of();
  }

  @Override
  public Collection<BlockPos> getLinkedNodes() {
    Set<BlockPos> positions = new LinkedHashSet<>();
    for (TransferTerminalPart part : this.parts.values()) {
      for (TransferLinkEndpoint ep : part.getLinkedEndpoints()) {
        positions.add(ep.pos());
      }
    }
    return Collections.unmodifiableSet(positions);
  }

  @Override
  public int getLinkedNodeCount() {
    TransferTerminalPart primary = getPrimaryTerminal();
    return primary != null ? primary.getLinkedNodeCount() : 0;
  }

  @Override
  public boolean isLinkedTo(TransferLinkEndpoint endpoint) {
    for (TransferTerminalPart part : this.parts.values()) {
      if (part.isLinkedTo(endpoint)) {
        return true;
      }
    }
    return false;
  }

  @Override
  public boolean isLinkedTo(BlockPos pos) {
    for (TransferTerminalPart part : this.parts.values()) {
      if (part.isLinkedToPos(pos)) {
        return true;
      }
    }
    return false;
  }

  @Override
  public void addLinkEndpointInternal(TransferLinkEndpoint endpoint) {
    TransferTerminalPart primary = getPrimaryTerminal();
    if (primary != null) {
      primary.addLinkEndpointInternal(endpoint);
    }
  }

  @Override
  public void removeLinkEndpointInternal(TransferLinkEndpoint endpoint) {
    for (TransferTerminalPart part : this.parts.values()) {
      part.removeLinkEndpointInternal(endpoint);
    }
  }

  @Override
  public void pruneStaleLoadedLinks() {
    for (TransferTerminalPart part : this.parts.values()) {
      part.pruneStaleLoadedLinks();
    }
  }

  @Override
  public void unlinkAllNodes() {
    for (TransferTerminalPart part : this.parts.values()) {
      part.unlinkAllNodes();
    }
  }

  public TransferTerminalMode getMode() {
    TransferTerminalPart primary = getPrimaryTerminal();
    return primary != null ? primary.getMode() : TransferTerminalMode.INPUT;
  }

  public void setMode(TransferTerminalMode mode) {
    TransferTerminalPart primary = getPrimaryTerminal();
    if (primary != null) {
      primary.setMode(mode);
    }
  }

  public Direction getAttachedBlockFace() {
    return getPrimaryFacing();
  }

  public BlockPos getAttachedBlockPos() {
    return this.worldPosition.relative(getAttachedBlockFace().getOpposite());
  }

  @Nullable
  public IEnergyStorage getEnergyCapability() {
    TransferTerminalPart primary = getPrimaryTerminal();
    return primary != null ? primary.getEnergyCapability() : null;
  }

  @Nullable
  public IFluidHandler getFluidCapability() {
    TransferTerminalPart primary = getPrimaryTerminal();
    return primary != null ? primary.getFluidCapability() : null;
  }

  @Nullable
  public IItemHandler getItemCapability() {
    TransferTerminalPart primary = getPrimaryTerminal();
    return primary != null ? primary.getItemCapability() : null;
  }

  public long getEnergyStoredLong() {
    TransferTerminalPart primary = getPrimaryTerminal();
    return primary != null ? primary.getEnergyStoredLong() : 0L;
  }

  public int getFluidAmount() {
    TransferTerminalPart primary = getPrimaryTerminal();
    return primary != null ? primary.getFluidAmount() : 0;
  }

  public FluidStack getFluid() {
    TransferTerminalPart primary = getPrimaryTerminal();
    return primary != null ? primary.getFluid() : FluidStack.EMPTY;
  }

  public void setFluidAmountClient(int amount) {
    TransferTerminalPart primary = getPrimaryTerminal();
    if (primary != null) {
      primary.setFluidAmountClient(amount);
    }
  }

  @Nullable
  public ItemStackHandler getItemBuffer() {
    TransferTerminalPart primary = getPrimaryTerminal();
    return primary != null ? primary.getItemBuffer() : null;
  }

  public long receiveNetworkEnergy(
    ModEnergyStorage sourceBuffer,
    long pathBudget
  ) {
    TransferTerminalPart primary = getPrimaryTerminal();
    return primary != null
      ? primary.receiveNetworkEnergy(sourceBuffer, pathBudget)
      : 0L;
  }

  @Nullable
  public IFluidHandler getNetworkFluidReceiver() {
    TransferTerminalPart primary = getPrimaryTerminal();
    return primary != null ? primary.getNetworkFluidReceiver() : null;
  }

  @Nullable
  public IItemHandler getNetworkItemReceiver() {
    TransferTerminalPart primary = getPrimaryTerminal();
    return primary != null ? primary.getNetworkItemReceiver() : null;
  }

  public List<TransferRouteEndpoint> getOrResolveRoutes() {
    TransferTerminalPart primary = getPrimaryTerminal();
    return primary != null ? primary.getOrResolveRoutes() : List.of();
  }

  public void dropBufferedItems(Level level, BlockPos pos) {
    for (TransferTerminalPart part : this.parts.values()) {
      part.dropBufferedItems(level, pos);
    }
  }

  @Override
  public boolean hasNonDefaultDropData() {
    for (TransferTerminalPart part : this.parts.values()) {
      if (part.hasNonDefaultDropData()) {
        return true;
      }
    }
    return false;
  }

  @Override
  protected void collectImplicitComponents(
    DataComponentMap.Builder components
  ) {
    if (this.level == null) {
      return;
    }
    TransferTerminalPart primary = getPrimaryTerminal();
    if (primary == null || !primary.hasNonDefaultDropData()) {
      return;
    }
    CompoundTag tag = new CompoundTag();
    primary.saveStateFields(tag, this.level.registryAccess(), false);
    if (!tag.isEmpty()) {
      BlockEntity.addEntityType(tag, this.getType());
      components.set(DataComponents.BLOCK_ENTITY_DATA, CustomData.of(tag));
    }
  }

  @Deprecated
  @Override
  public void removeComponentsFromTag(CompoundTag tag) {
    tag.remove(TransferTerminalPart.MODE_TAG);
    tag.remove(TransferTerminalPart.ENERGY_TAG);
    tag.remove(TransferTerminalPart.FLUID_TAG);
    tag.remove(TransferTerminalPart.ITEMS_TAG);
    tag.remove(MULTI_PARTS_TAG);
  }

  // ==================== NBT 存取与客户端同步 ====================

  @Override
  public void saveAdditional(
    CompoundTag tag,
    HolderLookup.Provider registries
  ) {
    super.saveAdditional(tag, registries);
    ListTag partsList = new ListTag();
    for (TransferTerminalPart part : this.parts.values()) {
      partsList.add(part.saveToTag(registries));
    }
    tag.put(MULTI_PARTS_TAG, partsList);
    tag.putByte("primary_facing", (byte) this.primaryFacing.get3DDataValue());
  }

  @Override
  public void onLoad() {
    super.onLoad();
    this.combinedShapeCache = null;
    if (this.level != null && this.level.isClientSide) {
      requestModelDataUpdate();
    } else {
      syncPrimaryBlockState();
    }
  }

  @Override
  public void loadAdditional(
    CompoundTag tag,
    HolderLookup.Provider registries
  ) {
    super.loadAdditional(tag, registries);
    boolean hasTopLevelSingleState =
      tag.contains(TransferTerminalPart.MODE_TAG) ||
      tag.contains(TransferTerminalPart.ENERGY_TAG) ||
      tag.contains(TransferTerminalPart.FLUID_TAG) ||
      tag.contains(TransferTerminalPart.ITEMS_TAG);

    if (tag.contains(MULTI_PARTS_TAG, Tag.TAG_LIST)) {
      ListTag partsList = tag.getList(MULTI_PARTS_TAG, Tag.TAG_COMPOUND);
      this.parts.clear();
      for (int i = 0; i < partsList.size(); i++) {
        TransferTerminalPart loaded = TransferTerminalPart.loadFromTag(
          this,
          partsList.getCompound(i),
          registries
        );
        if (loaded != null) {
          this.parts.put(loaded.getFacing(), loaded);
        }
      }
      if (tag.contains("primary_facing")) {
        Direction pf = Direction.from3DDataValue(
          tag.getByte("primary_facing") & 0xFF
        );
        if (this.parts.containsKey(pf)) {
          this.primaryFacing = pf;
        }
      }
      if (!this.parts.containsKey(this.primaryFacing) && !this.parts.isEmpty()) {
        this.primaryFacing = this.parts.keySet().iterator().next();
      }
      // 当 CustomData.loadInto 将单端子物品 NBT 合并到默认多面 NBT 时，顶层单端子字段优先覆盖主部件状态
      if (hasTopLevelSingleState) {
        TransferTerminalPart primary = getPrimaryTerminal();
        if (primary != null) {
          primary.loadStateFields(tag, registries, false);
        }
      }
    } else {
      // 向下兼容旧存档或单端子物品 NBT（无 multi_parts 字段）
      TransferTerminalPart primary = getPrimaryTerminal();
      if (primary != null) {
        primary.loadStateFields(tag, registries, true);
      }
    }
    this.combinedShapeCache = null;
    if (this.level != null) {
      if (this.level.isClientSide) {
        requestModelDataUpdate();
        this.level.sendBlockUpdated(
          this.worldPosition,
          getBlockState(),
          getBlockState(),
          Block.UPDATE_ALL_IMMEDIATE
        );
      } else {
        syncPrimaryBlockState();
      }
    }
  }
}
