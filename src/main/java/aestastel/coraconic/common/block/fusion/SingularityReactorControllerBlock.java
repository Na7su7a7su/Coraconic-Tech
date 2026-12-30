/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.block.fusion;

import aestastel.coraconic.common.blockentity.ModBlockEntityType;
import aestastel.coraconic.common.blockentity.fusion.SingularityReactorBlockEntity;
import aestastel.coraconic.common.item.InstallationRodItem;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/**
 * 高能中微子奇点聚变堆主控台方块。
 */
public class SingularityReactorControllerBlock
  extends HorizontalDirectionalBlock
  implements EntityBlock
{

  public static final MapCodec<SingularityReactorControllerBlock> CODEC =
    simpleCodec(SingularityReactorControllerBlock::new);

  public SingularityReactorControllerBlock(Properties properties) {
    super(properties);
    this.registerDefaultState(
      this.stateDefinition.any().setValue(FACING, Direction.NORTH)
    );
  }

  @Override
  protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
    return CODEC;
  }

  @Override
  protected void createBlockStateDefinition(
    StateDefinition.Builder<Block, BlockState> builder
  ) {
    builder.add(FACING);
  }

  @Override
  public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
    return this.defaultBlockState().setValue(
      FACING,
      context.getHorizontalDirection().getOpposite()
    );
  }

  @Override
  public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
    return new SingularityReactorBlockEntity(
      ModBlockEntityType.SINGULARITY_REACTOR_ENTITY.get(),
      pos,
      state
    );
  }

  @Override
  public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(
    Level level,
    BlockState state,
    BlockEntityType<T> type
  ) {
    if (type != ModBlockEntityType.SINGULARITY_REACTOR_ENTITY.get()) {
      return null;
    }
    return level.isClientSide
      ? (lvl, pos, st, be) -> ((SingularityReactorBlockEntity) be).clientTick()
      : (lvl, pos, st, be) -> ((SingularityReactorBlockEntity) be).tick();
  }

  @Override
  protected ItemInteractionResult useItemOn(
    ItemStack stack,
    BlockState state,
    Level level,
    BlockPos pos,
    Player player,
    InteractionHand hand,
    BlockHitResult hitResult
  ) {
    if (stack.getItem() instanceof InstallationRodItem) {
      return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }
    return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
  }

  @Override
  protected InteractionResult useWithoutItem(
    BlockState state,
    Level level,
    BlockPos pos,
    Player player,
    BlockHitResult hitResult
  ) {
    if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
      if (
        level.getBlockEntity(pos) instanceof SingularityReactorBlockEntity be
      ) {
        be.markStructureDirty();
        serverPlayer.openMenu(be, pos);
      }
    }
    return InteractionResult.sidedSuccess(level.isClientSide);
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
      if (
        level.getBlockEntity(pos) instanceof SingularityReactorBlockEntity be
      ) {
        be.unbindAllPorts();
        Containers.dropContents(level, pos, be);
      }
    }
    super.onRemove(state, level, pos, newState, movedByPiston);
  }
}
