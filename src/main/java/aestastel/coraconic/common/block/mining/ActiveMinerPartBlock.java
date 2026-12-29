/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.block.mining;

import aestastel.coraconic.common.mining.active.ActiveMinerGeometry;
import aestastel.coraconic.common.mining.active.ActiveMinerPartRole;
import aestastel.coraconic.common.mining.active.ActiveMinerStructure;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 主动采矿机轻量化边界占位方块（无 {@code BlockEntity}，零物品形态）。
 *
 * <p>通过 {@link #FACING} 与 {@link #PART_INDEX} 静态映射局部偏移与部位角色
 * （结构外壳 / 能量接口 / 物品接口），并将右键交互、破坏、选取与能力查询
 * 全部转发至唯一主核 {@link ActiveMinerBlock}。
 */
public class ActiveMinerPartBlock extends Block {

  public static final DirectionProperty FACING =
    HorizontalDirectionalBlock.FACING;
  public static final IntegerProperty PART_INDEX = IntegerProperty.create(
    "part_index",
    0,
    ActiveMinerStructure.PART_COUNT - 1
  );

  public ActiveMinerPartBlock(Properties properties) {
    super(properties);
    registerDefaultState(
      this.stateDefinition.any()
        .setValue(FACING, Direction.NORTH)
        .setValue(PART_INDEX, 0)
    );
  }

  @Override
  protected void createBlockStateDefinition(
    StateDefinition.Builder<Block, BlockState> builder
  ) {
    builder.add(FACING, PART_INDEX);
  }

  @Override
  protected boolean useShapeForLightOcclusion(BlockState state) {
    return true;
  }

  @Override
  protected VoxelShape getShape(
    BlockState state,
    BlockGetter level,
    BlockPos pos,
    CollisionContext context
  ) {
    return ActiveMinerGeometry.getPartShape(
      state.getValue(FACING),
      state.getValue(PART_INDEX)
    );
  }

  public static BlockPos resolveMasterPos(BlockPos partPos, BlockState state) {
    return ActiveMinerStructure.masterPosFromPart(
      partPos,
      state.getValue(FACING),
      state.getValue(PART_INDEX)
    );
  }

  public static ActiveMinerPartRole getRole(BlockState state) {
    return ActiveMinerStructure.part(state.getValue(PART_INDEX)).role();
  }

  @Override
  protected InteractionResult useWithoutItem(
    BlockState state,
    Level level,
    BlockPos pos,
    Player player,
    BlockHitResult hitResult
  ) {
    BlockPos masterPos = resolveMasterPos(pos, state);
    BlockState masterState = level.getBlockState(masterPos);
    if (masterState.getBlock() instanceof ActiveMinerBlock masterBlock) {
      return masterBlock.interactWithMaster(level, masterPos, player);
    }
    return InteractionResult.PASS;
  }

  @Override
  public BlockState playerWillDestroy(
    Level level,
    BlockPos pos,
    BlockState state,
    Player player
  ) {
    if (!level.isClientSide && !ActiveMinerBlock.isDismantling()) {
      BlockPos masterPos = resolveMasterPos(pos, state);
      ActiveMinerBlock.dismantleFromPart(
        level,
        pos,
        masterPos,
        state.getValue(FACING),
        player
      );
    }
    return super.playerWillDestroy(level, pos, state, player);
  }

  @Override
  protected void onRemove(
    BlockState state,
    Level level,
    BlockPos pos,
    BlockState newState,
    boolean movedByPiston
  ) {
    if (
      !state.is(newState.getBlock()) &&
      !level.isClientSide &&
      !ActiveMinerBlock.isDismantling()
    ) {
      BlockPos masterPos = resolveMasterPos(pos, state);
      ActiveMinerBlock.dismantleFromPart(
        level,
        pos,
        masterPos,
        state.getValue(FACING),
        null
      );
    }
    super.onRemove(state, level, pos, newState, movedByPiston);
  }

  @Override
  public ItemStack getCloneItemStack(
    BlockState state,
    HitResult target,
    LevelReader level,
    BlockPos pos,
    Player player
  ) {
    BlockPos masterPos = resolveMasterPos(pos, state);
    BlockState masterState = level.getBlockState(masterPos);
    if (masterState.getBlock() instanceof ActiveMinerBlock masterBlock) {
      return masterBlock.getCloneItemStack(
        masterState,
        target,
        level,
        masterPos,
        player
      );
    }
    return ItemStack.EMPTY;
  }
}
