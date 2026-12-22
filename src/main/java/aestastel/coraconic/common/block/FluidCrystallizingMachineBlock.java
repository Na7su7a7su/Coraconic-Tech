/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.block;

import aestastel.coraconic.common.blockentity.FluidCrystallizingMachineBlockEntity;
import aestastel.coraconic.common.machine.SimpleMachineProfile;
import aestastel.coraconic.common.machine.TieredMachine;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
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
 * 流体结晶器 方块（四级：初始 1 线 / 强化 3 线 / 跃升 5 线 / 卓越 7 线）。
 *
 * <p>Fluid Crystallizer block (4 tiers: 1 / 3 / 5 / 7 processing lines).
 */
public class FluidCrystallizingMachineBlock
  extends Block
  implements EntityBlock, TieredMachine
{

  public static final DirectionProperty FACING =
    HorizontalDirectionalBlock.FACING;

  private final Supplier<BlockEntityType<?>> typeSupplier;
  private final SimpleMachineProfile profile;
  private final int tankCapacity;

  public FluidCrystallizingMachineBlock(
    Properties properties,
    Supplier<BlockEntityType<?>> typeSupplier,
    SimpleMachineProfile profile,
    int tankCapacity
  ) {
    super(properties);
    this.typeSupplier = typeSupplier;
    this.profile = profile;
    this.tankCapacity = tankCapacity;
    registerDefaultState(
      this.stateDefinition.any().setValue(FACING, Direction.NORTH)
    );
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
    return new FluidCrystallizingMachineBlockEntity(
      this.typeSupplier.get(),
      pos,
      state,
      this.profile,
      this.tankCapacity
    );
  }

  @Override
  public SimpleMachineProfile machineProfile() {
    return this.profile;
  }

  public int getTankCapacity() {
    return this.tankCapacity;
  }

  public BlockEntityType<?> getBlockEntityType() {
    return this.typeSupplier.get();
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
      if (
        blockEntity instanceof FluidCrystallizingMachineBlockEntity machine
      ) {
        machine.tick();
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
        FluidCrystallizingMachineBlockEntity blockEntity
    ) {
      player.openMenu(blockEntity, buffer -> {
        buffer.writeBlockPos(pos);
        buffer.writeVarInt(blockEntity.getThreadCount());
        buffer.writeVarInt(blockEntity.getTankCapacity());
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
        FluidCrystallizingMachineBlockEntity blockEntity &&
      blockEntity.hasPreservableState()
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
        FluidCrystallizingMachineBlockEntity blockEntity
    ) {
      blockEntity.saveToItem(stack, level.registryAccess());
    }
    return stack;
  }
}
