/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.block.transfer;

import aestastel.coraconic.common.transfer.TransferNodeProfile;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 上下对称“悬空”转运节点基类（用于中继子与无线发信子）。
 *
 * <p>默认处于无底座的悬浮核心形态；仅当六个相邻方向中存在完整碰撞箱方块时，
 * 才会在对应方向自动生出机械固定支架，并同步扩展碰撞箱与轮廓箱。
 *
 * <p>Base block for vertically symmetric floating transfer nodes (Relays and
 * Emitters). Dynamically attaches directional mounting struts on any of the six
 * faces adjacent to a full-collision block.
 */
public abstract class AbstractFloatingTransferNodeBlock
  extends AbstractTransferNodeBlock
{

  public static final BooleanProperty NORTH = PipeBlock.NORTH;
  public static final BooleanProperty EAST = PipeBlock.EAST;
  public static final BooleanProperty SOUTH = PipeBlock.SOUTH;
  public static final BooleanProperty WEST = PipeBlock.WEST;
  public static final BooleanProperty UP = PipeBlock.UP;
  public static final BooleanProperty DOWN = PipeBlock.DOWN;

  public static final Map<Direction, BooleanProperty> STRUT_PROPERTIES =
    PipeBlock.PROPERTY_BY_DIRECTION;

  private static final Map<Direction, VoxelShape> STRUT_SHAPES =
    buildStrutShapes();

  private final VoxelShape[] shapeCache = new VoxelShape[64];

  protected AbstractFloatingTransferNodeBlock(
    Properties properties,
    Supplier<BlockEntityType<?>> typeSupplier,
    TransferNodeProfile profile
  ) {
    super(properties, typeSupplier, profile);
    BlockState defaultState = this.stateDefinition.any();
    for (BooleanProperty property : STRUT_PROPERTIES.values()) {
      defaultState = defaultState.setValue(property, false);
    }
    this.registerDefaultState(defaultState);
  }

  private static Map<Direction, VoxelShape> buildStrutShapes() {
    EnumMap<Direction, VoxelShape> map = new EnumMap<>(Direction.class);
    map.put(
      Direction.DOWN,
      Shapes.or(
        Block.box(5.0D, 0.0D, 5.0D, 11.0D, 1.5D, 11.0D),
        Block.box(6.1D, 1.5D, 6.1D, 9.9D, 4.8D, 9.9D)
      )
    );
    map.put(
      Direction.UP,
      Shapes.or(
        Block.box(5.0D, 14.5D, 5.0D, 11.0D, 16.0D, 11.0D),
        Block.box(6.1D, 11.2D, 6.1D, 9.9D, 14.5D, 9.9D)
      )
    );
    map.put(
      Direction.NORTH,
      Shapes.or(
        Block.box(5.0D, 5.0D, 0.0D, 11.0D, 11.0D, 1.5D),
        Block.box(6.1D, 6.1D, 1.5D, 9.9D, 9.9D, 4.8D)
      )
    );
    map.put(
      Direction.SOUTH,
      Shapes.or(
        Block.box(5.0D, 5.0D, 14.5D, 11.0D, 11.0D, 16.0D),
        Block.box(6.1D, 6.1D, 11.2D, 9.9D, 9.9D, 14.5D)
      )
    );
    map.put(
      Direction.WEST,
      Shapes.or(
        Block.box(0.0D, 5.0D, 5.0D, 1.5D, 11.0D, 11.0D),
        Block.box(1.5D, 6.1D, 6.1D, 4.8D, 9.9D, 9.9D)
      )
    );
    map.put(
      Direction.EAST,
      Shapes.or(
        Block.box(14.5D, 5.0D, 5.0D, 16.0D, 11.0D, 11.0D),
        Block.box(11.2D, 6.1D, 6.1D, 14.5D, 9.9D, 9.9D)
      )
    );
    return map;
  }

  protected abstract VoxelShape coreShape();

  /** 判断指定方向相邻方块是否具备完整碰撞箱以支撑支架连接。 */
  public static boolean shouldConnectStrut(
    LevelReader level,
    BlockPos selfPos,
    Direction direction
  ) {
    BlockPos neighborPos = selfPos.relative(direction);
    BlockState neighborState = level.getBlockState(neighborPos);
    return neighborState.isCollisionShapeFullBlock(level, neighborPos);
  }

  @Override
  protected void createBlockStateDefinition(
    StateDefinition.Builder<Block, BlockState> builder
  ) {
    builder.add(NORTH, EAST, SOUTH, WEST, UP, DOWN);
  }

  @Override
  public BlockState getStateForPlacement(BlockPlaceContext context) {
    BlockState state = defaultBlockState();
    LevelReader level = context.getLevel();
    BlockPos pos = context.getClickedPos();
    for (Direction dir : Direction.values()) {
      state = state.setValue(
        STRUT_PROPERTIES.get(dir),
        shouldConnectStrut(level, pos, dir)
      );
    }
    return state;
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
    BooleanProperty prop = STRUT_PROPERTIES.get(direction);
    if (prop != null) {
      return state.setValue(
        prop,
        neighborState.isCollisionShapeFullBlock(level, neighborPos)
      );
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

  @Override
  protected BlockState rotate(BlockState state, Rotation rotation) {
    BlockState rotated = state;
    for (Direction dir : Direction.values()) {
      rotated = rotated.setValue(
        STRUT_PROPERTIES.get(rotation.rotate(dir)),
        state.getValue(STRUT_PROPERTIES.get(dir))
      );
    }
    return rotated;
  }

  @Override
  protected BlockState mirror(BlockState state, Mirror mirror) {
    BlockState mirrored = state;
    for (Direction dir : Direction.values()) {
      mirrored = mirrored.setValue(
        STRUT_PROPERTIES.get(mirror.mirror(dir)),
        state.getValue(STRUT_PROPERTIES.get(dir))
      );
    }
    return mirrored;
  }

  @Override
  protected VoxelShape getShape(
    BlockState state,
    BlockGetter level,
    BlockPos pos,
    CollisionContext context
  ) {
    int mask = 0;
    for (Direction dir : Direction.values()) {
      if (state.getValue(STRUT_PROPERTIES.get(dir))) {
        mask |= 1 << dir.get3DDataValue();
      }
    }
    VoxelShape cached = this.shapeCache[mask];
    if (cached == null) {
      VoxelShape shape = coreShape();
      for (Direction dir : Direction.values()) {
        if ((mask & (1 << dir.get3DDataValue())) != 0) {
          shape = Shapes.or(shape, STRUT_SHAPES.get(dir));
        }
      }
      this.shapeCache[mask] = shape;
      cached = shape;
    }
    return cached;
  }
}
