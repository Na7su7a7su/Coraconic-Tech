/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.block.reactor;

import aestastel.coraconic.common.blockentity.ModBlockEntityType;
import aestastel.coraconic.common.blockentity.reactor.ResonanceReactorBlockEntity;
import aestastel.coraconic.common.menu.ResonanceReactorMenu;
import aestastel.coraconic.common.reactor.ResonanceReactorTier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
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
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/**
 * 5×5×5 共振热核反应堆主核方块：持有唯一 {@link ResonanceReactorBlockEntity}。
 */
public class ResonanceReactorControllerBlock extends Block implements EntityBlock {

  public static final DirectionProperty FACING =
    HorizontalDirectionalBlock.FACING;
  public static final BooleanProperty ACTIVE = BooleanProperty.create("active");

  private final ResonanceReactorTier tier;

  public ResonanceReactorControllerBlock(Properties properties) {
    this(ResonanceReactorTier.STANDARD, properties);
  }

  public ResonanceReactorControllerBlock(
    ResonanceReactorTier tier,
    Properties properties
  ) {
    super(properties);
    this.tier = tier;
    registerDefaultState(
      this.stateDefinition.any()
        .setValue(FACING, Direction.NORTH)
        .setValue(ACTIVE, false)
    );
  }

  public ResonanceReactorTier getTier() {
    return this.tier;
  }

  @Override
  protected void createBlockStateDefinition(
    StateDefinition.Builder<Block, BlockState> builder
  ) {
    builder.add(FACING, ACTIVE);
  }

  @Override
  public BlockState getStateForPlacement(BlockPlaceContext context) {
    return defaultBlockState()
      .setValue(FACING, context.getHorizontalDirection().getOpposite())
      .setValue(ACTIVE, false);
  }

  @Override
  public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
    return new ResonanceReactorBlockEntity(
      ModBlockEntityType.RESONANCE_REACTOR_ENTITY.get(),
      pos,
      state
    );
  }

  @Override
  public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(
    Level level,
    BlockState state,
    BlockEntityType<T> type
  ) {
    if (level.isClientSide) {
      return null;
    }
    return type == ModBlockEntityType.RESONANCE_REACTOR_ENTITY.get()
      ? (lvl, pos, st, be) -> ((ResonanceReactorBlockEntity) be).tick()
      : null;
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
      player instanceof ServerPlayer serverPlayer &&
      level.getBlockEntity(pos) instanceof ResonanceReactorBlockEntity reactor
    ) {
      reactor.revalidateStructure();
      serverPlayer.openMenu(reactor, buf ->
        ResonanceReactorMenu.writeOpenData(buf, reactor)
      );
      return InteractionResult.CONSUME;
    }
    return InteractionResult.PASS;
  }

  @Override
  protected void onRemove(
    BlockState state,
    Level level,
    BlockPos pos,
    BlockState newState,
    boolean movedByPiston
  ) {
    if (!state.is(newState.getBlock()) && !level.isClientSide) {
      if (
        level.getBlockEntity(pos) instanceof ResonanceReactorBlockEntity reactor
      ) {
        reactor.unbindAllPorts();
        reactor.dropInventoryContents();
      }
    }
    super.onRemove(state, level, pos, newState, movedByPiston);
  }
}
