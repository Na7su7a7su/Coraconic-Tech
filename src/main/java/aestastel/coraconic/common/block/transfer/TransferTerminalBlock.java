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
import aestastel.coraconic.common.transfer.TransferTerminalPart;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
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
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LevelEvent;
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
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 普通端子方块：支持在同一方块空间内安装 1~6 个任意类型与等级的独立贴面端子，
 * 提供精确子部件碰撞箱合并、单面点击打开对应 GUI、单面中键拾取与精准单面拆除。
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

  public static VoxelShape shapeForFace(Direction facing) {
    return SHAPES.getOrDefault(facing, SHAPES.get(Direction.UP));
  }

  /**
   * 根据命中点世界坐标解析该点最接近的已安装端子朝向。
   */
  public static Direction resolveHitFace(
    TransferTerminalBlockEntity terminal,
    BlockPos pos,
    Vec3 hitLocation
  ) {
    if (terminal.getTerminalCount() <= 1 || hitLocation == null) {
      return terminal.getPrimaryFacing();
    }
    double lx = hitLocation.x - pos.getX();
    double ly = hitLocation.y - pos.getY();
    double lz = hitLocation.z - pos.getZ();

    Direction best = terminal.getPrimaryFacing();
    double bestDistSq = Double.MAX_VALUE;
    for (Direction facing : terminal.getInstalledFaces()) {
      double distSq = distanceSqToShape(shapeForFace(facing), lx, ly, lz);
      if (distSq < bestDistSq) {
        bestDistSq = distSq;
        best = facing;
      }
    }
    return best;
  }

  /**
   * 从玩家视线出发对同格内各已安装端子的 VoxelShape 做精确射线检测，返回最近命中的朝向。
   */
  public static Direction raycastHitFace(
    TransferTerminalBlockEntity terminal,
    BlockPos pos,
    Player player
  ) {
    if (terminal.getTerminalCount() <= 1 || player == null) {
      return terminal.getPrimaryFacing();
    }
    Vec3 start = player.getEyePosition();
    double reach = player.blockInteractionRange() + 1.5D;
    Vec3 end = start.add(player.getLookAngle().scale(reach));

    Direction best = null;
    double bestDistSq = Double.MAX_VALUE;
    for (Direction facing : terminal.getInstalledFaces()) {
      BlockHitResult clip = shapeForFace(facing).clip(start, end, pos);
      if (clip != null) {
        double distSq = clip.getLocation().distanceToSqr(start);
        if (distSq < bestDistSq) {
          bestDistSq = distSq;
          best = facing;
        }
      }
    }
    return best != null ? best : terminal.getPrimaryFacing();
  }

  private static double distanceSqToShape(
    VoxelShape shape,
    double x,
    double y,
    double z
  ) {
    double minDistSq = Double.MAX_VALUE;
    for (AABB box : shape.toAabbs()) {
      double dx = x < box.minX ? box.minX - x : (x > box.maxX ? x - box.maxX : 0.0D);
      double dy = y < box.minY ? box.minY - y : (y > box.maxY ? y - box.maxY : 0.0D);
      double dz = z < box.minZ ? box.minZ - z : (z > box.maxZ ? z - box.maxZ : 0.0D);
      double d2 = dx * dx + dy * dy + dz * dz;
      if (d2 < minDistSq) {
        minDistSq = d2;
      }
    }
    return minDistSq;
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
    if (
      level.getBlockEntity(pos) instanceof TransferTerminalBlockEntity terminal
    ) {
      return terminal.getCombinedShape();
    }
    return shapeForFace(state.getValue(FACING));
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
      Direction hitFace = resolveHitFace(terminal, pos, hitResult.getLocation());
      TransferTerminalPart part = terminal.getTerminal(hitFace);
      if (part == null) {
        part = terminal.getPrimaryTerminal();
      }
      if (part != null) {
        Direction openFace = part.getFacing();
        player.openMenu(
          terminal.createMenuProviderForFace(openFace),
          buffer -> TransferTerminalMenu.writeOpenData(buffer, terminal, openFace)
        );
      }
    }
    return InteractionResult.CONSUME;
  }

  @Override
  public boolean onDestroyedByPlayer(
    BlockState state,
    Level level,
    BlockPos pos,
    Player player,
    boolean willHarvest,
    FluidState fluid
  ) {
    if (
      !(level.getBlockEntity(pos) instanceof TransferTerminalBlockEntity terminal) ||
      terminal.getTerminalCount() <= 0
    ) {
      return super.onDestroyedByPlayer(
        state,
        level,
        pos,
        player,
        willHarvest,
        fluid
      );
    }

    Direction targetFace = raycastHitFace(terminal, pos, player);
    if (terminal.getTerminalCount() > 1) {
      if (level.isClientSide) {
        return false;
      }
      TransferTerminalPart removed = terminal.removeTerminal(targetFace);
      if (removed != null) {
        level.levelEvent(
          null,
          LevelEvent.PARTICLES_DESTROY_BLOCK,
          pos,
          Block.getId(removed.getBlock().defaultBlockState())
        );
        boolean shouldDrop =
          (!player.isCreative() && willHarvest) ||
          (player.isCreative() && removed.hasNonDefaultDropData());
        if (shouldDrop) {
          Block.popResource(
            level,
            pos,
            removed.createDropStack(level.registryAccess())
          );
        }
      }
      return false;
    }

    // 最后一个端子：精准按其真实类型与等级掉落后移除方块
    if (level.isClientSide) {
      return true;
    }
    TransferTerminalPart removed = terminal.removeTerminal(targetFace);
    if (removed != null) {
      boolean shouldDrop =
        (!player.isCreative() && willHarvest) ||
        (player.isCreative() && removed.hasNonDefaultDropData());
      if (shouldDrop) {
        Block.popResource(
          level,
          pos,
          removed.createDropStack(level.registryAccess())
        );
      }
    }
    level.setBlock(pos, fluid.createLegacyBlock(), Block.UPDATE_ALL);
    return false;
  }

  @Override
  public BlockState playerWillDestroy(
    Level level,
    BlockPos pos,
    BlockState state,
    Player player
  ) {
    // 创造模式与单面拆除掉落均由 onDestroyedByPlayer 统一按具体端子部件处理
    return state;
  }

  @Override
  protected List<ItemStack> getDrops(
    BlockState state,
    LootParams.Builder params
  ) {
    BlockEntity be = params.getOptionalParameter(LootContextParams.BLOCK_ENTITY);
    if (
      be instanceof TransferTerminalBlockEntity terminal &&
      terminal.getTerminalCount() > 0
    ) {
      List<ItemStack> drops = new ArrayList<>(terminal.getTerminalCount());
      var registries = params.getLevel().registryAccess();
      for (TransferTerminalPart part : terminal.getTerminals()) {
        drops.add(part.createDropStack(registries));
      }
      return drops;
    }
    return super.getDrops(state, params);
  }

  @Override
  public ItemStack getCloneItemStack(
    BlockState state,
    HitResult target,
    LevelReader level,
    BlockPos pos,
    Player player
  ) {
    if (
      level.getBlockEntity(pos) instanceof TransferTerminalBlockEntity terminal
    ) {
      Direction hitFace = resolveHitFace(terminal, pos, target.getLocation());
      TransferTerminalPart part = terminal.getTerminal(hitFace);
      if (part == null) {
        part = terminal.getPrimaryTerminal();
      }
      if (part != null && level instanceof Level realLevel) {
        return part.createDropStack(realLevel.registryAccess());
      }
      if (part != null) {
        return new ItemStack(part.getBlock());
      }
    }
    return new ItemStack(this);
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
