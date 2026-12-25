/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.block;

import aestastel.coraconic.common.blockentity.FluidExtractionPumpBlockEntity;
import aestastel.coraconic.common.blockentity.ModBlockEntityType;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * 流体提取泵方块：12×12×16 像素的立柱式抽液机，抽取正下方 16×16×16 连通流体池。
 *
 * <p>顶部为流体输出口，四周四面为能量输入口，底部贴合流体表面抽吸；
 * 当东南西北四个水平相邻方向存在非空气不可替换方块时，向对应方向自动伸出固定支架（上下两面不伸出）。
 */
public class FluidExtractionPumpBlock extends Block implements EntityBlock {

  public static final DirectionProperty FACING =
    HorizontalDirectionalBlock.FACING;
  public static final BooleanProperty NORTH = PipeBlock.NORTH;
  public static final BooleanProperty EAST = PipeBlock.EAST;
  public static final BooleanProperty SOUTH = PipeBlock.SOUTH;
  public static final BooleanProperty WEST = PipeBlock.WEST;

  public static final Map<Direction, BooleanProperty> HORIZONTAL_STRUTS =
    Map.of(
      Direction.NORTH,
      NORTH,
      Direction.EAST,
      EAST,
      Direction.SOUTH,
      SOUTH,
      Direction.WEST,
      WEST
    );

  /** 12×12×16(Y) 像素主体模型碰撞箱（X: 2..14, Y: 0..16, Z: 2..14）。 */
  public static final VoxelShape SHAPE = Block.box(
    2.0D,
    0.0D,
    2.0D,
    14.0D,
    16.0D,
    14.0D
  );

  private static final Map<Direction, VoxelShape> STRUT_SHAPES =
    buildStrutShapes();
  private final VoxelShape[] shapeCache = new VoxelShape[16];

  public FluidExtractionPumpBlock(Properties properties) {
    super(properties);
    registerDefaultState(
      this.stateDefinition
        .any()
        .setValue(FACING, Direction.NORTH)
        .setValue(NORTH, false)
        .setValue(EAST, false)
        .setValue(SOUTH, false)
        .setValue(WEST, false)
    );
  }

  private static Map<Direction, VoxelShape> buildStrutShapes() {
    EnumMap<Direction, VoxelShape> map = new EnumMap<>(Direction.class);
    map.put(Direction.NORTH, Block.box(4.5D, 4.5D, 0.0D, 11.5D, 11.5D, 2.0D));
    map.put(Direction.SOUTH, Block.box(4.5D, 4.5D, 14.0D, 11.5D, 11.5D, 16.0D));
    map.put(Direction.WEST, Block.box(0.0D, 4.5D, 4.5D, 2.0D, 11.5D, 11.5D));
    map.put(Direction.EAST, Block.box(14.0D, 4.5D, 4.5D, 16.0D, 11.5D, 11.5D));
    return map;
  }

  /**
   * 判断指定水平方向相邻位置是否存在需要伸出支架连接的方块（排除空气、可替换方块/流体及无碰撞方块）。
   */
  public static boolean shouldConnectStrut(
    LevelReader level,
    BlockPos selfPos,
    Direction direction
  ) {
    if (!direction.getAxis().isHorizontal()) {
      return false;
    }
    BlockPos neighborPos = selfPos.relative(direction);
    BlockState neighborState = level.getBlockState(neighborPos);
    return (
      !neighborState.isAir() &&
      !neighborState.canBeReplaced() &&
      !neighborState.getCollisionShape(level, neighborPos).isEmpty()
    );
  }

  @Override
  protected void createBlockStateDefinition(
    StateDefinition.Builder<Block, BlockState> builder
  ) {
    builder.add(FACING, NORTH, EAST, SOUTH, WEST);
  }

  @Override
  public BlockState getStateForPlacement(BlockPlaceContext context) {
    BlockState state = defaultBlockState().setValue(
      FACING,
      context.getHorizontalDirection().getOpposite()
    );
    LevelReader level = context.getLevel();
    BlockPos pos = context.getClickedPos();
    for (Direction dir : Direction.Plane.HORIZONTAL) {
      state = state.setValue(
        HORIZONTAL_STRUTS.get(dir),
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
    BooleanProperty prop = HORIZONTAL_STRUTS.get(direction);
    if (prop != null) {
      boolean connected =
        !neighborState.isAir() &&
        !neighborState.canBeReplaced() &&
        !neighborState.getCollisionShape(level, neighborPos).isEmpty();
      return state.setValue(prop, connected);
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
    BlockState rotated = state.setValue(
      FACING,
      rotation.rotate(state.getValue(FACING))
    );
    for (Direction dir : Direction.Plane.HORIZONTAL) {
      rotated = rotated.setValue(
        HORIZONTAL_STRUTS.get(rotation.rotate(dir)),
        state.getValue(HORIZONTAL_STRUTS.get(dir))
      );
    }
    return rotated;
  }

  @Override
  protected BlockState mirror(BlockState state, Mirror mirror) {
    BlockState mirrored = state.setValue(
      FACING,
      mirror.mirror(state.getValue(FACING))
    );
    for (Direction dir : Direction.Plane.HORIZONTAL) {
      mirrored = mirrored.setValue(
        HORIZONTAL_STRUTS.get(mirror.mirror(dir)),
        state.getValue(HORIZONTAL_STRUTS.get(dir))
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
    int mask =
      (state.getValue(NORTH) ? 1 : 0) |
      (state.getValue(EAST) ? 2 : 0) |
      (state.getValue(SOUTH) ? 4 : 0) |
      (state.getValue(WEST) ? 8 : 0);
    if (mask == 0) {
      return SHAPE;
    }
    VoxelShape cached = this.shapeCache[mask];
    if (cached == null) {
      VoxelShape shape = SHAPE;
      if ((mask & 1) != 0) shape = Shapes.or(shape, STRUT_SHAPES.get(Direction.NORTH));
      if ((mask & 2) != 0) shape = Shapes.or(shape, STRUT_SHAPES.get(Direction.EAST));
      if ((mask & 4) != 0) shape = Shapes.or(shape, STRUT_SHAPES.get(Direction.SOUTH));
      if ((mask & 8) != 0) shape = Shapes.or(shape, STRUT_SHAPES.get(Direction.WEST));
      this.shapeCache[mask] = shape;
      cached = shape;
    }
    return cached;
  }

  @Override
  public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
    return new FluidExtractionPumpBlockEntity(
      ModBlockEntityType.FLUID_EXTRACTION_PUMP_ENTITY.get(),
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
    return type == ModBlockEntityType.FLUID_EXTRACTION_PUMP_ENTITY.get()
      ? (lvl, pos, st, be) -> ((FluidExtractionPumpBlockEntity) be).tick()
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
    if (level.getBlockEntity(pos) instanceof FluidExtractionPumpBlockEntity be) {
      player.openMenu(be, buf -> buf.writeBlockPos(pos));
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
      level.getBlockEntity(pos) instanceof FluidExtractionPumpBlockEntity be &&
      be.hasPreservedData()
    ) {
      ItemStack stack = new ItemStack(this);
      be.saveToItem(stack, level.registryAccess());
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
    if (level.getBlockEntity(pos) instanceof FluidExtractionPumpBlockEntity be) {
      be.saveToItem(stack, level.registryAccess());
    }
    return stack;
  }
}
