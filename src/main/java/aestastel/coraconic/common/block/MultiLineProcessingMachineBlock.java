/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.block;

import aestastel.coraconic.common.blockentity.MultiLineProcessingMachineBlockEntity;
import aestastel.coraconic.common.machine.MachineProfile;
import aestastel.coraconic.common.machine.MultiLineMachineKind;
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
 * 通用多线程工作机器方块（用于各家族的跃升 3 线与卓越 5 线等级）。
 *
 * <p>Generic multi-line processing machine block shared across Ascendant (3-line)
 * and Superior (5-line) machine tiers.
 */
public class MultiLineProcessingMachineBlock
  extends Block
  implements EntityBlock, TieredMachine
{

  public static final DirectionProperty FACING =
    HorizontalDirectionalBlock.FACING;

  private final Supplier<BlockEntityType<?>> typeSupplier;
  private final MultiLineMachineKind kind;
  private final MachineProfile profile;

  public MultiLineProcessingMachineBlock(
    Properties properties,
    Supplier<BlockEntityType<?>> typeSupplier,
    MultiLineMachineKind kind,
    MachineProfile profile
  ) {
    super(properties);
    this.typeSupplier = typeSupplier;
    this.kind = kind;
    this.profile = profile;
    registerDefaultState(
      this.stateDefinition.any().setValue(FACING, Direction.NORTH)
    );
  }

  public MultiLineMachineKind getKind() {
    return this.kind;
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
    return new MultiLineProcessingMachineBlockEntity(
      this.typeSupplier.get(),
      pos,
      state,
      this.kind,
      this.profile
    );
  }

  @Override
  public MachineProfile machineProfile() {
    return this.profile;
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
      if (blockEntity instanceof MultiLineProcessingMachineBlockEntity machine) {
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
        MultiLineProcessingMachineBlockEntity blockEntity
    ) {
      player.openMenu(blockEntity, buffer -> {
        buffer.writeBlockPos(pos);
        buffer.writeLong(blockEntity.getCapacity());
        buffer.writeEnum(blockEntity.getKind());
        buffer.writeVarInt(blockEntity.getLineCount());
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
        MultiLineProcessingMachineBlockEntity blockEntity &&
      blockEntity.hasCustomDropData()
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
        MultiLineProcessingMachineBlockEntity blockEntity
    ) {
      blockEntity.saveToItem(stack, level.registryAccess());
    }
    return stack;
  }

  @Override
  protected void onRemove(
    BlockState state,
    Level level,
    BlockPos pos,
    BlockState newState,
    boolean movedByPiston
  ) {
    Containers.dropContentsOnDestroy(state, newState, level, pos);
    super.onRemove(state, level, pos, newState, movedByPiston);
  }
}
