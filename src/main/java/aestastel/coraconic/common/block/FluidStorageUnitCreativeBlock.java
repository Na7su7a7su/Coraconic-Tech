/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.block;

import aestastel.coraconic.common.blockentity.FluidStorageUnitCreativeBlockEntity;
import aestastel.coraconic.common.blockentity.ModBlockEntityType;
import aestastel.coraconic.common.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import org.jetbrains.annotations.Nullable;

/**
 * 流体存储单元 创造方块：中空玻璃观察窗，不设朝向属性，支持空态销毁流体与满态无限输出。
 *
 * <p>Fluid Storage Unit Creative block with hollow glass chamber and no facing
 * property; voids all input fluids when empty and outputs infinite fluid when
 * filled.
 */
public class FluidStorageUnitCreativeBlock extends Block implements EntityBlock {

  public FluidStorageUnitCreativeBlock(Properties properties) {
    super(properties);
  }

  @Nullable
  @Override
  public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
    return new FluidStorageUnitCreativeBlockEntity(
      ModBlockEntityType.FLUID_STORAGE_UNIT_CREATIVE_ENTITY.get(),
      pos,
      state
    );
  }

  @Nullable
  @Override
  public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
    Level level,
    BlockState state,
    BlockEntityType<T> type
  ) {
    if (level.isClientSide) {
      return null;
    }
    return (tickLevel, pos, tickState, blockEntity) -> {
      if (
        blockEntity instanceof FluidStorageUnitCreativeBlockEntity creativeUnit
      ) {
        creativeUnit.tick();
      }
    };
  }

  @Override
  protected InteractionResult useWithoutItem(
    BlockState state,
    Level level,
    BlockPos pos,
    Player player,
    BlockHitResult hitResult
  ) {
    if (level.isClientSide) {
      return InteractionResult.SUCCESS;
    }
    if (
      level.getBlockEntity(pos) instanceof
        FluidStorageUnitCreativeBlockEntity blockEntity
    ) {
      player.openMenu(blockEntity, buffer -> {
        buffer.writeBlockPos(pos);
        buffer.writeInt(blockEntity.getCapacity());
      });
    }
    return InteractionResult.CONSUME;
  }

  @Override
  public BlockState playerWillDestroy(
    Level level,
    BlockPos pos,
    BlockState state,
    Player player
  ) {
    if (
      !level.isClientSide &&
      player.isCreative() &&
      level.getBlockEntity(pos) instanceof
        FluidStorageUnitCreativeBlockEntity blockEntity &&
      (!blockEntity.getFluid().isEmpty() ||
        !blockEntity.isEmpty() ||
        blockEntity.hasNonDefaultFaceModes())
    ) {
      ItemStack stack = new ItemStack(
        ModItems.FLUID_STORAGE_UNIT_CREATIVE.get()
      );
      blockEntity.saveToItem(stack, level.registryAccess());
      ItemEntity entity = new ItemEntity(
        level,
        pos.getX() + 0.5,
        pos.getY() + 0.5,
        pos.getZ() + 0.5,
        stack
      );
      entity.setDefaultPickUpDelay();
      level.addFreshEntity(entity);
    }
    return super.playerWillDestroy(level, pos, state, player);
  }

  @Override
  public ItemStack getCloneItemStack(
    BlockState state,
    HitResult target,
    LevelReader level,
    BlockPos pos,
    Player player
  ) {
    ItemStack stack = new ItemStack(ModItems.FLUID_STORAGE_UNIT_CREATIVE.get());
    if (
      level.getBlockEntity(pos) instanceof
        FluidStorageUnitCreativeBlockEntity blockEntity
    ) {
      blockEntity.saveToItem(stack, level.registryAccess());
    }
    return stack;
  }

  @Override
  protected int getLightBlock(
    BlockState state,
    BlockGetter level,
    BlockPos pos
  ) {
    return 0;
  }

  @Override
  protected boolean propagatesSkylightDown(
    BlockState state,
    BlockGetter level,
    BlockPos pos
  ) {
    return true;
  }

  @Override
  protected float getShadeBrightness(
    BlockState state,
    BlockGetter level,
    BlockPos pos
  ) {
    return 1.0F;
  }

  @Override
  protected void onRemove(
    BlockState state,
    Level level,
    BlockPos pos,
    BlockState newState,
    boolean movedByPiston
  ) {
    if (!state.is(newState.getBlock())) {
      Containers.dropContentsOnDestroy(state, newState, level, pos);
    }
    super.onRemove(state, level, pos, newState, movedByPiston);
  }
}
