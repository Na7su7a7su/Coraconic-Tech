/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.block;

import aestastel.coraconic.common.blockentity.FluidStorageUnitBlockEntity;
import aestastel.coraconic.common.machine.FluidStorageUnitProfile;
import aestastel.coraconic.common.machine.TieredMachine;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/**
 * 流体存储单元方块：创建方块实体、提供 ticker 并打开流体界面。
 *
 * <p>四个等级共用本类，容量与传输速率由构造参数传入。ticker 只在服务端
 * 运行，用于处理容器槽交换与六面主动流体推拉。
 *
 * <p>Fluid storage unit block shared by all four tiers. It creates the block
 * entity, drives server-side container-slot and six-face fluid transfer, and
 * opens the GUI.
 */
public class FluidStorageUnitBlock
  extends Block
  implements EntityBlock, TieredMachine
{

  public static final DirectionProperty FACING =
    HorizontalDirectionalBlock.FACING;

  private final Supplier<BlockEntityType<?>> typeSupplier;
  private final FluidStorageUnitProfile profile;

  public FluidStorageUnitBlock(
    Properties properties,
    Supplier<BlockEntityType<?>> typeSupplier,
    FluidStorageUnitProfile profile
  ) {
    super(properties);
    this.typeSupplier = typeSupplier;
    this.profile = profile;
    registerDefaultState(
      this.stateDefinition.any().setValue(FACING, Direction.NORTH)
    );
  }

  @Override
  public FluidStorageUnitProfile machineProfile() {
    return this.profile;
  }

  @Override
  protected void createBlockStateDefinition(
    StateDefinition.Builder<Block, BlockState> builder
  ) {
    builder.add(FACING);
  }

  @Override
  public BlockState getStateForPlacement(BlockPlaceContext context) {
    return defaultBlockState().setValue(
      FACING,
      context.getHorizontalDirection().getOpposite()
    );
  }

  @Override
  public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
    return new FluidStorageUnitBlockEntity(
      this.typeSupplier.get(),
      pos,
      state,
      this.profile
    );
  }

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
      if (blockEntity instanceof FluidStorageUnitBlockEntity fluidUnit) {
        fluidUnit.tick();
      }
    };
  }

  /** {@return 本等级对应的方块实体类型} */
  public BlockEntityType<?> getBlockEntityType() {
    return this.typeSupplier.get();
  }

  /** {@return 本等级的容量（mB）} */
  public int getCapacity() {
    return this.profile.fluidCapacity();
  }

  /** {@return 本等级的单面传输上限（mB/t）} */
  public int getTransfer() {
    return this.profile.transfer();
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
        FluidStorageUnitBlockEntity blockEntity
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
        FluidStorageUnitBlockEntity blockEntity &&
      (!blockEntity.getFluid().isEmpty() ||
        !blockEntity.isEmpty() ||
        blockEntity.hasNonDefaultFaceModes())
    ) {
      ItemStack stack = new ItemStack(this);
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
    ItemStack stack = new ItemStack(this);
    if (
      level.getBlockEntity(pos) instanceof
        FluidStorageUnitBlockEntity blockEntity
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
