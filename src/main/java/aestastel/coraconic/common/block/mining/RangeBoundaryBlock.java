/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.block.mining;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 范围边界方块（由主动采矿机/区块破坏器的「边界升级」在范围外 1 格流体处自动生成）：
 * <ul>
 *   <li>使用栅栏四向连接模型，淡绿色半透明条纹贴图；</li>
 *   <li>不可含水（不实现 {@code SimpleWaterloggedBlock}，无 {@code waterlogged} 属性）；</li>
 *   <li>玩家挖掘可秒破（硬度 0），无掉落物，爆炸抗性等于黑曜石（1200）。</li>
 * </ul>
 */
public class RangeBoundaryBlock extends Block {

  public static final BooleanProperty NORTH = BlockStateProperties.NORTH;
  public static final BooleanProperty EAST = BlockStateProperties.EAST;
  public static final BooleanProperty SOUTH = BlockStateProperties.SOUTH;
  public static final BooleanProperty WEST = BlockStateProperties.WEST;

  private static final VoxelShape POST = Block.box(
    6.0D,
    0.0D,
    6.0D,
    10.0D,
    16.0D,
    10.0D
  );
  private static final VoxelShape BAR_NORTH = Block.box(
    7.0D,
    0.0D,
    0.0D,
    9.0D,
    16.0D,
    6.0D
  );
  private static final VoxelShape BAR_SOUTH = Block.box(
    7.0D,
    0.0D,
    10.0D,
    9.0D,
    16.0D,
    16.0D
  );
  private static final VoxelShape BAR_WEST = Block.box(
    0.0D,
    0.0D,
    7.0D,
    6.0D,
    16.0D,
    9.0D
  );
  private static final VoxelShape BAR_EAST = Block.box(
    10.0D,
    0.0D,
    7.0D,
    16.0D,
    16.0D,
    9.0D
  );
  private static final VoxelShape[] SHAPES = buildShapes();

  public RangeBoundaryBlock(Properties properties) {
    super(properties);
    registerDefaultState(
      this.stateDefinition.any()
        .setValue(NORTH, false)
        .setValue(EAST, false)
        .setValue(SOUTH, false)
        .setValue(WEST, false)
    );
  }

  private static VoxelShape[] buildShapes() {
    VoxelShape[] table = new VoxelShape[16];
    for (int mask = 0; mask < 16; mask++) {
      VoxelShape shape = POST;
      if ((mask & 1) != 0) {
        shape = Shapes.or(shape, BAR_NORTH);
      }
      if ((mask & 2) != 0) {
        shape = Shapes.or(shape, BAR_EAST);
      }
      if ((mask & 4) != 0) {
        shape = Shapes.or(shape, BAR_SOUTH);
      }
      if ((mask & 8) != 0) {
        shape = Shapes.or(shape, BAR_WEST);
      }
      table[mask] = shape;
    }
    return table;
  }

  private static int shapeIndex(BlockState state) {
    int idx = 0;
    if (state.getValue(NORTH)) {
      idx |= 1;
    }
    if (state.getValue(EAST)) {
      idx |= 2;
    }
    if (state.getValue(SOUTH)) {
      idx |= 4;
    }
    if (state.getValue(WEST)) {
      idx |= 8;
    }
    return idx;
  }

  public static boolean connectsTo(
    BlockGetter level,
    BlockPos neighborPos,
    Direction directionToNeighbor
  ) {
    BlockState neighbor = level.getBlockState(neighborPos);
    if (neighbor.getBlock() instanceof RangeBoundaryBlock) {
      return true;
    }
    return neighbor.isFaceSturdy(
      level,
      neighborPos,
      directionToNeighbor.getOpposite()
    );
  }

  public BlockState stateForWorld(BlockGetter level, BlockPos pos) {
    return defaultBlockState()
      .setValue(NORTH, connectsTo(level, pos.north(), Direction.NORTH))
      .setValue(EAST, connectsTo(level, pos.east(), Direction.EAST))
      .setValue(SOUTH, connectsTo(level, pos.south(), Direction.SOUTH))
      .setValue(WEST, connectsTo(level, pos.west(), Direction.WEST));
  }

  @Override
  public BlockState getStateForPlacement(BlockPlaceContext context) {
    return stateForWorld(context.getLevel(), context.getClickedPos());
  }

  @Override
  protected BlockState updateShape(
    BlockState state,
    Direction direction,
    BlockState neighborState,
    LevelAccessor level,
    BlockPos pos,
    BlockPos neighborPos
  ) {
    if (direction.getAxis().isHorizontal()) {
      BooleanProperty prop = propertyFor(direction);
      if (prop != null) {
        return state.setValue(prop, connectsTo(level, neighborPos, direction));
      }
    }
    return super.updateShape(
      state,
      direction,
      neighborState,
      level,
      pos,
      neighborPos
    );
  }

  private static BooleanProperty propertyFor(Direction dir) {
    return switch (dir) {
      case NORTH -> NORTH;
      case EAST -> EAST;
      case SOUTH -> SOUTH;
      case WEST -> WEST;
      default -> null;
    };
  }

  @Override
  protected VoxelShape getShape(
    BlockState state,
    BlockGetter level,
    BlockPos pos,
    CollisionContext context
  ) {
    return SHAPES[shapeIndex(state)];
  }

  @Override
  protected VoxelShape getCollisionShape(
    BlockState state,
    BlockGetter level,
    BlockPos pos,
    CollisionContext context
  ) {
    return SHAPES[shapeIndex(state)];
  }

  @Override
  protected BlockState rotate(BlockState state, Rotation rotation) {
    return switch (rotation) {
      case CLOCKWISE_180 -> state
        .setValue(NORTH, state.getValue(SOUTH))
        .setValue(EAST, state.getValue(WEST))
        .setValue(SOUTH, state.getValue(NORTH))
        .setValue(WEST, state.getValue(EAST));
      case COUNTERCLOCKWISE_90 -> state
        .setValue(NORTH, state.getValue(EAST))
        .setValue(EAST, state.getValue(SOUTH))
        .setValue(SOUTH, state.getValue(WEST))
        .setValue(WEST, state.getValue(NORTH));
      case CLOCKWISE_90 -> state
        .setValue(NORTH, state.getValue(WEST))
        .setValue(EAST, state.getValue(NORTH))
        .setValue(SOUTH, state.getValue(EAST))
        .setValue(WEST, state.getValue(SOUTH));
      default -> state;
    };
  }

  @Override
  protected BlockState mirror(BlockState state, Mirror mirror) {
    return switch (mirror) {
      case LEFT_RIGHT -> state
        .setValue(NORTH, state.getValue(SOUTH))
        .setValue(SOUTH, state.getValue(NORTH));
      case FRONT_BACK -> state
        .setValue(EAST, state.getValue(WEST))
        .setValue(WEST, state.getValue(EAST));
      default -> super.mirror(state, mirror);
    };
  }

  @Override
  protected void createBlockStateDefinition(
    StateDefinition.Builder<Block, BlockState> builder
  ) {
    builder.add(NORTH, EAST, SOUTH, WEST);
  }
}
