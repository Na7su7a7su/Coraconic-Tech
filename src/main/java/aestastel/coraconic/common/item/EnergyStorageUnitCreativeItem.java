/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.item;

import aestastel.coraconic.common.block.EnergyStorageUnitCreativeBlock;
import aestastel.coraconic.common.blockentity.EnergyStorageUnitCreativeBlockEntity;
import aestastel.coraconic.common.energy.EnergyFormat;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.IEnergyStorage;
import org.jetbrains.annotations.Nullable;

/**
 * 能量存储单元 创造方块物品：分别对应空（无限汇）与满（无限源）两种物品形态。
 *
 * <p>两个物品共享同一个方块，放置时将 {@link EnergyStorageUnitCreativeBlock#FULL}
 * 强制写入为对应状态；在物品形态下暴露不可变电量的 {@link IEnergyStorage} 能力，
 * 充放电不会修改物品 NBT。
 *
 * <p>Block item for the Energy Storage Unit Creative in either empty (infinite
 * sink) or full (infinite source) form. Both items place the same block with
 * the corresponding {@code full} state and expose constant-energy item
 * capability.
 */
public class EnergyStorageUnitCreativeItem extends BlockItem {

  /** 与能量 GUI 一致的绿色电量条颜色（RGB）。 */
  private static final int BAR_COLOR = 0x4FD784;

  private final boolean full;
  private final IEnergyStorage itemEnergyStorage;

  public EnergyStorageUnitCreativeItem(
    Block block,
    Item.Properties properties,
    boolean full
  ) {
    super(block, properties.stacksTo(1));
    this.full = full;
    this.itemEnergyStorage = new IEnergyStorage() {
      @Override
      public int receiveEnergy(int maxReceive, boolean simulate) {
        if (maxReceive <= 0 || EnergyStorageUnitCreativeItem.this.full) {
          return 0;
        }
        return maxReceive;
      }

      @Override
      public int extractEnergy(int maxExtract, boolean simulate) {
        if (maxExtract <= 0 || !EnergyStorageUnitCreativeItem.this.full) {
          return 0;
        }
        return maxExtract;
      }

      @Override
      public int getEnergyStored() {
        return EnergyStorageUnitCreativeItem.this.full
          ? EnergyStorageUnitCreativeBlockEntity.CAPACITY
          : 0;
      }

      @Override
      public int getMaxEnergyStored() {
        return EnergyStorageUnitCreativeBlockEntity.CAPACITY;
      }

      @Override
      public boolean canExtract() {
        return EnergyStorageUnitCreativeItem.this.full;
      }

      @Override
      public boolean canReceive() {
        return !EnergyStorageUnitCreativeItem.this.full;
      }
    };
  }

  public boolean isFull() {
    return this.full;
  }

  /** {@return 物品形态的恒定电量 FE 能力} */
  public IEnergyStorage getEnergyStorage(ItemStack stack) {
    return this.itemEnergyStorage;
  }

  @Nullable
  @Override
  protected BlockState getPlacementState(BlockPlaceContext context) {
    BlockState state = super.getPlacementState(context);
    return state == null
      ? null
      : state.setValue(EnergyStorageUnitCreativeBlock.FULL, this.full);
  }

  @Override
  public String getDescriptionId() {
    return "block.coraconic.energy_storage_unit_creative";
  }

  @Override
  public boolean isBarVisible(ItemStack stack) {
    return true;
  }

  @Override
  public int getBarWidth(ItemStack stack) {
    return this.full ? 13 : 0;
  }

  @Override
  public int getBarColor(ItemStack stack) {
    return BAR_COLOR;
  }

  @Override
  public void appendHoverText(
    ItemStack stack,
    Item.TooltipContext context,
    List<Component> tooltipComponents,
    TooltipFlag tooltipFlag
  ) {
    super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
    long stored = this.full
      ? EnergyStorageUnitCreativeBlockEntity.CAPACITY
      : 0L;
    tooltipComponents.add(
      Component.translatable(
        "tooltip.coraconic.energy_storage_unit.energy",
        EnergyFormat.abbreviate(stored),
        EnergyFormat.abbreviate(EnergyStorageUnitCreativeBlockEntity.CAPACITY)
      ).withStyle(ChatFormatting.GRAY)
    );
  }
}
