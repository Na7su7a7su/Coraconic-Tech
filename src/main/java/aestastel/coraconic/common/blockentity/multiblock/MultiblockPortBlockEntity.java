/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.blockentity.multiblock;

import aestastel.coraconic.common.block.multiblock.MultiblockPortBlock;
import aestastel.coraconic.common.blockentity.reactor.ResonanceReactorBlockEntity;
import aestastel.coraconic.common.energy.ILongEnergyStorage;
import aestastel.coraconic.common.multiblock.MultiblockPortHost;
import aestastel.coraconic.common.multiblock.MultiblockPortType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.Nullable;

/**
 * 通用多方块端口轻量代理方块实体（零 tick 开销）。
 *
 * <p>仅保存绑定的宿主坐标 {@code masterPos}，对外按端口类型转发
 * {@link MultiblockPortHost} 的定向能量/物品能力。
 */
public class MultiblockPortBlockEntity extends BlockEntity {

  private static final int NOTIFY_HORIZONTAL_RADIUS = 6;
  private static final int NOTIFY_VERTICAL_RADIUS = 6;

  private @Nullable BlockPos masterPos;

  public MultiblockPortBlockEntity(
    BlockEntityType<?> type,
    BlockPos pos,
    BlockState blockState
  ) {
    super(type, pos, blockState);
  }

  public @Nullable BlockPos getMasterPos() {
    return this.masterPos;
  }

  public void setMasterPos(@Nullable BlockPos masterPos) {
    BlockPos immutable = masterPos != null ? masterPos.immutable() : null;
    if (
      (this.masterPos == null && immutable == null) ||
      (this.masterPos != null && this.masterPos.equals(immutable))
    ) {
      return;
    }
    this.masterPos = immutable;
    setChanged();
    if (this.level != null) {
      this.level.invalidateCapabilities(this.worldPosition);
    }
  }

  public @Nullable MultiblockPortHost getMasterHost() {
    if (this.level == null || this.masterPos == null) {
      return null;
    }
    if (!this.level.isLoaded(this.masterPos)) {
      return null;
    }
    if (
      this.level.getBlockEntity(this.masterPos)
        instanceof MultiblockPortHost host &&
      host.isStructureFormed()
    ) {
      return host;
    }
    return null;
  }

  public @Nullable IEnergyStorage getForwardedEnergy() {
    if (!(getBlockState().getBlock() instanceof MultiblockPortBlock portBlock)) {
      return null;
    }
    MultiblockPortType type = portBlock.getPortType();
    if (!type.isEnergy()) {
      return null;
    }
    MultiblockPortHost host = getMasterHost();
    if (host == null) {
      return null;
    }
    if (type.isHighFluxEnergy()) {
      return host.getPortHighFluxEnergy();
    }
    return type.isInput()
      ? host.getPortEnergyInput()
      : host.getPortEnergyOutput();
  }

  public @Nullable ILongEnergyStorage getForwardedLongEnergy() {
    if (!(getBlockState().getBlock() instanceof MultiblockPortBlock portBlock)) {
      return null;
    }
    if (!portBlock.getPortType().isHighFluxEnergy()) {
      return null;
    }
    MultiblockPortHost host = getMasterHost();
    return host != null ? host.getPortLongEnergy() : null;
  }

  public @Nullable IItemHandler getForwardedItems() {
    if (!(getBlockState().getBlock() instanceof MultiblockPortBlock portBlock)) {
      return null;
    }
    MultiblockPortType type = portBlock.getPortType();
    if (!type.isItem()) {
      return null;
    }
    MultiblockPortHost host = getMasterHost();
    if (host == null) {
      return null;
    }
    return type.isInput() ? host.getPortItemInput() : host.getPortItemOutput();
  }

  public @Nullable IFluidHandler getForwardedFluids() {
    if (!(getBlockState().getBlock() instanceof MultiblockPortBlock portBlock)) {
      return null;
    }
    MultiblockPortType type = portBlock.getPortType();
    if (!type.isFluid()) {
      return null;
    }
    MultiblockPortHost host = getMasterHost();
    if (host == null) {
      return null;
    }
    return type.isInput() ? host.getPortFluidInput() : host.getPortFluidOutput();
  }

  /**
   * 通知附近可能覆盖该端口位置的所有 {@link MultiblockPortHost} 宿主重新校验结构。
   */
  public static void notifyNearbyHosts(Level level, BlockPos changedPos) {
    ResonanceReactorBlockEntity.notifyNearbyReactors(level, changedPos);
    aestastel.coraconic.common.blockentity.fusion.SingularityReactorBlockEntity.notifyNearbyReactors(
      level,
      changedPos
    );
    BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
    for (int dx = -NOTIFY_HORIZONTAL_RADIUS; dx <= NOTIFY_HORIZONTAL_RADIUS; dx++) {
      for (int dz = -NOTIFY_HORIZONTAL_RADIUS; dz <= NOTIFY_HORIZONTAL_RADIUS; dz++) {
        for (int dy = -NOTIFY_VERTICAL_RADIUS; dy <= NOTIFY_VERTICAL_RADIUS; dy++) {
          cursor.set(
            changedPos.getX() + dx,
            changedPos.getY() + dy,
            changedPos.getZ() + dz
          );
          if (!level.isLoaded(cursor)) {
            continue;
          }
          if (
            level.getBlockEntity(cursor) instanceof MultiblockPortHost host
          ) {
            host.markStructureDirty();
          }
        }
      }
    }
  }

  @Override
  protected void saveAdditional(
    CompoundTag tag,
    HolderLookup.Provider registries
  ) {
    super.saveAdditional(tag, registries);
    if (this.masterPos != null) {
      tag.putLong("MasterPos", this.masterPos.asLong());
    }
  }

  @Override
  protected void loadAdditional(
    CompoundTag tag,
    HolderLookup.Provider registries
  ) {
    super.loadAdditional(tag, registries);
    this.masterPos = tag.contains("MasterPos")
      ? BlockPos.of(tag.getLong("MasterPos"))
      : null;
  }
}
