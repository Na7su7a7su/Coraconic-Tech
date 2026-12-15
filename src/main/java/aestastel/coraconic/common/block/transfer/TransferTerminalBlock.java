/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.block.transfer;

import aestastel.coraconic.common.blockentity.transfer.TransferTerminalBlockEntity;
import aestastel.coraconic.common.item.TransferLinkerItem;
import aestastel.coraconic.common.menu.TransferTerminalMenu;
import aestastel.coraconic.common.transfer.TransferNodeProfile;
import aestastel.coraconic.common.transfer.TransferTerminalMode;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 普通端子方块：六向贴面非完整节点，连接范围 16 格，支持输入/输出/阻断三态模式。
 *
 * <p>Transfer Terminal block: six-way surface-mounted compact node with a
 * 16-block connection range and INPUT/OUTPUT/BLOCKED modes.
 */
public class TransferTerminalBlock extends AbstractTransferNodeBlock {

  public static final DirectionProperty FACING = BlockStateProperties.FACING;
  public static final EnumProperty<TransferTerminalMode> MODE =
    EnumProperty.create("mode", TransferTerminalMode.class);

  private static final Map<Direction, VoxelShape> SHAPES = new EnumMap<>(
    Direction.class
  );

  static {
    SHAPES.put(
      Direction.UP,
      Shapes.or(
        Block.box(4.0D, 0.0D, 4.0D, 12.0D, 3.0D, 12.0D),
        Block.box(6.0D, 3.0D, 6.0D, 10.0D, 4.0D, 10.0D)
      )
    );
    SHAPES.put(
      Direction.DOWN,
      Shapes.or(
        Block.box(4.0D, 13.0D, 4.0D, 12.0D, 16.0D, 12.0D),
        Block.box(6.0D, 12.0D, 6.0D, 10.0D, 13.0D, 10.0D)
      )
    );
    SHAPES.put(
      Direction.NORTH,
      Shapes.or(
        Block.box(4.0D, 4.0D, 13.0D, 12.0D, 12.0D, 16.0D),
        Block.box(6.0D, 6.0D, 12.0D, 10.0D, 10.0D, 13.0D)
      )
    );
    SHAPES.put(
      Direction.SOUTH,
      Shapes.or(
        Block.box(4.0D, 4.0D, 0.0D, 12.0D, 12.0D, 3.0D),
        Block.box(6.0D, 6.0D, 3.0D, 10.0D, 10.0D, 4.0D)
      )
    );
    SHAPES.put(
      Direction.WEST,
      Shapes.or(
        Block.box(13.0D, 4.0D, 4.0D, 16.0D, 12.0D, 12.0D),
        Block.box(12.0D, 6.0D, 6.0D, 13.0D, 10.0D, 10.0D)
      )
    );
    SHAPES.put(
      Direction.EAST,
      Shapes.or(
        Block.box(0.0D, 4.0D, 4.0D, 3.0D, 12.0D, 12.0D),
        Block.box(3.0D, 6.0D, 6.0D, 4.0D, 10.0D, 10.0D)
      )
    );
  }

  public TransferTerminalBlock(
    Properties properties,
    Supplier<BlockEntityType<?>> typeSupplier,
    TransferNodeProfile profile
  ) {
    super(properties, typeSupplier, profile);
    registerDefaultState(
      this.stateDefinition
        .any()
        .setValue(FACING, Direction.UP)
        .setValue(MODE, TransferTerminalMode.INPUT)
    );
  }

  @Override
  protected void createBlockStateDefinition(
    StateDefinition.Builder<Block, BlockState> builder
  ) {
    builder.add(FACING, MODE);
  }

  @Override
  public BlockState getStateForPlacement(BlockPlaceContext context) {
    return defaultBlockState().setValue(FACING, context.getClickedFace());
  }

  @Override
  protected BlockState rotate(BlockState state, Rotation rotation) {
    return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
  }

  @Override
  protected BlockState mirror(BlockState state, Mirror mirror) {
    return state.rotate(mirror.getRotation(state.getValue(FACING)));
  }

  @Override
  protected VoxelShape getShape(
    BlockState state,
    BlockGetter level,
    BlockPos pos,
    CollisionContext context
  ) {
    return SHAPES.getOrDefault(
      state.getValue(FACING),
      SHAPES.get(Direction.UP)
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
      if (blockEntity instanceof TransferTerminalBlockEntity terminal) {
        terminal.tick();
      }
    };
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
    if (TransferLinkerItem.isHoldingLinker(player)) {
      return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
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
    if (TransferLinkerItem.isHoldingLinker(player)) {
      return InteractionResult.PASS;
    }
    if (level.isClientSide) {
      return InteractionResult.SUCCESS;
    }
    if (
      level.getBlockEntity(pos) instanceof
        TransferTerminalBlockEntity terminal
    ) {
      player.openMenu(terminal, buffer ->
        TransferTerminalMenu.writeOpenData(buffer, terminal)
      );
    }
    return InteractionResult.CONSUME;
  }

  @Override
  public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
    return new TransferTerminalBlockEntity(
      getBlockEntityType(),
      pos,
      state,
      transferProfile()
    );
  }
}
