/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.block.mining;

import aestastel.coraconic.common.blockentity.ModBlockEntityType;
import aestastel.coraconic.common.blockentity.mining.VoidExtractorCoreBlockEntity;
import aestastel.coraconic.common.machine.MachineTier;
import aestastel.coraconic.common.menu.VoidExtractorCoreMenu;
import aestastel.coraconic.common.mining.voidextractor.VoidExtractorProfile;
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
 * 虚空提矿机四阶主核方块：持有唯一逻辑 {@link VoidExtractorCoreBlockEntity}。
 */
public class VoidExtractorCoreBlock extends Block implements EntityBlock {

  public static final DirectionProperty FACING =
    HorizontalDirectionalBlock.FACING;
  public static final BooleanProperty ACTIVE = BooleanProperty.create("active");

  private final VoidExtractorProfile profile;

  public VoidExtractorCoreBlock(
    VoidExtractorProfile profile,
    Properties properties
  ) {
    super(properties);
    this.profile = profile;
    registerDefaultState(
      this.stateDefinition.any()
        .setValue(FACING, Direction.NORTH)
        .setValue(ACTIVE, false)
    );
  }

  public VoidExtractorProfile getProfile() {
    return this.profile;
  }

  public MachineTier getTier() {
    return this.profile.tier();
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
    return new VoidExtractorCoreBlockEntity(
      ModBlockEntityType.VOID_EXTRACTOR_CORE_ENTITY.get(),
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
    return type == ModBlockEntityType.VOID_EXTRACTOR_CORE_ENTITY.get()
      ? (lvl, pos, st, be) -> ((VoidExtractorCoreBlockEntity) be).tick()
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
      level.getBlockEntity(pos) instanceof VoidExtractorCoreBlockEntity core
    ) {
      core.revalidateStructure();
      serverPlayer.openMenu(core, buf ->
        VoidExtractorCoreMenu.writeOpenData(buf, core)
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
    if (!state.is(newState.getBlock())) {
      if (
        !level.isClientSide &&
        level.getBlockEntity(pos) instanceof VoidExtractorCoreBlockEntity core
      ) {
        core.unbindAllPorts();
      }
    }
    super.onRemove(state, level, pos, newState, movedByPiston);
  }
}
