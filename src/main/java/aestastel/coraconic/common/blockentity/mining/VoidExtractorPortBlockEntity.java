/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.blockentity.mining;

import aestastel.coraconic.common.block.mining.VoidExtractorPortBlock;
import aestastel.coraconic.common.mining.voidextractor.VoidExtractorModuleType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.Nullable;

/**
 * 虚空提矿机端口轻量代理方块实体（零 tick 开销）。
 *
 * <p>仅保存绑定的主核坐标 {@code masterPos}，对外转发主核的能量接收与产物提取能力，
 * 不在端口内重复存储能量或物品。
 */
public class VoidExtractorPortBlockEntity extends BlockEntity {

  private @Nullable BlockPos masterPos;

  public VoidExtractorPortBlockEntity(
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

  public @Nullable VoidExtractorCoreBlockEntity getMasterCore() {
    if (this.level == null || this.masterPos == null) {
      return null;
    }
    if (!this.level.isLoaded(this.masterPos)) {
      return null;
    }
    if (
      this.level.getBlockEntity(this.masterPos)
        instanceof VoidExtractorCoreBlockEntity core &&
      core.isStructureFormed()
    ) {
      return core;
    }
    return null;
  }

  public @Nullable IEnergyStorage getForwardedEnergy() {
    if (
      !(getBlockState().getBlock() instanceof VoidExtractorPortBlock portBlock) ||
      portBlock.getPortType() != VoidExtractorModuleType.ENERGY_PORT
    ) {
      return null;
    }
    VoidExtractorCoreBlockEntity core = getMasterCore();
    return core != null ? core.getEnergyStorageForPort() : null;
  }

  public @Nullable IItemHandler getForwardedItems() {
    if (
      !(getBlockState().getBlock() instanceof VoidExtractorPortBlock portBlock) ||
      portBlock.getPortType() != VoidExtractorModuleType.ITEM_PORT
    ) {
      return null;
    }
    VoidExtractorCoreBlockEntity core = getMasterCore();
    return core != null ? core.getItemHandlerForPort() : null;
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
