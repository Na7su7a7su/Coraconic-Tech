/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.block.mining;

import aestastel.coraconic.common.block.ModBlocks;
import aestastel.coraconic.common.blockentity.ModBlockEntityType;
import aestastel.coraconic.common.blockentity.mining.ChunkDestroyerBlockEntity;
import aestastel.coraconic.common.menu.ChunkDestroyerMenu;
import aestastel.coraconic.common.mining.active.ActiveMinerStructure;
import aestastel.coraconic.common.mining.active.ActiveMinerStructure.PartDefinition;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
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
import org.jetbrains.annotations.Nullable;

/**
 * 区块破坏器主核方块：单实体 {@code 3×2×3} 多方块的唯一核心方块。
 *
 * <p>复用主动采矿机的 {@code 3×2×3} 骨架与接口布局，按区块矩形偏移框选挖掘区域，
 * 跳过带方块实体的方块与不可破坏方块，并完整保留能量、升级与配置数据掉落。
 */
public class ChunkDestroyerBlock extends Block implements EntityBlock {

  public static final DirectionProperty FACING =
    HorizontalDirectionalBlock.FACING;

  private static final ThreadLocal<Boolean> DISMANTLING =
    ThreadLocal.withInitial(() -> Boolean.FALSE);

  public ChunkDestroyerBlock(Properties properties) {
    super(properties);
    registerDefaultState(
      this.stateDefinition.any().setValue(FACING, Direction.NORTH)
    );
  }

  public static boolean isDismantling() {
    return Boolean.TRUE.equals(DISMANTLING.get());
  }

  @Override
  protected void createBlockStateDefinition(
    StateDefinition.Builder<Block, BlockState> builder
  ) {
    builder.add(FACING);
  }

  @Override
  public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
    Direction facing = context.getHorizontalDirection().getOpposite();
    Level level = context.getLevel();
    BlockPos pos = context.getClickedPos();
    if (!ActiveMinerStructure.canPlace(level, pos, facing, context, Set.of())) {
      Player player = context.getPlayer();
      if (!level.isClientSide && player != null) {
        player.displayClientMessage(
          Component.translatable("block.coraconic.chunk_destroyer.no_space"),
          true
        );
      }
      return null;
    }
    return defaultBlockState().setValue(FACING, facing);
  }

  @Override
  public void setPlacedBy(
    Level level,
    BlockPos pos,
    BlockState state,
    @Nullable LivingEntity placer,
    ItemStack stack
  ) {
    super.setPlacedBy(level, pos, state, placer, stack);
    if (!level.isClientSide) {
      placeParts(level, pos, state.getValue(FACING));
    }
  }

  @Override
  public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
    return new ChunkDestroyerBlockEntity(
      ModBlockEntityType.CHUNK_DESTROYER_ENTITY.get(),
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
    if (level.isClientSide) {
      return null;
    }
    return (tickLevel, pos, tickState, blockEntity) -> {
      if (blockEntity instanceof ChunkDestroyerBlockEntity destroyer) {
        destroyer.tick();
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
    return interactWithMaster(level, pos, player);
  }

  public InteractionResult interactWithMaster(
    Level level,
    BlockPos masterPos,
    Player player
  ) {
    BlockState masterState = level.getBlockState(masterPos);
    if (!(masterState.getBlock() instanceof ChunkDestroyerBlock)) {
      return InteractionResult.PASS;
    }
    Direction facing = masterState.getValue(FACING);
    if (!ActiveMinerStructure.isWithinReach(masterPos, facing, player)) {
      return InteractionResult.PASS;
    }
    if (level.isClientSide) {
      return InteractionResult.SUCCESS;
    }
    if (
      !(level.getBlockEntity(masterPos) instanceof
        ChunkDestroyerBlockEntity destroyer) ||
      !destroyer.stillValid(player)
    ) {
      return InteractionResult.PASS;
    }
    if (player instanceof ServerPlayer serverPlayer) {
      serverPlayer.openMenu(destroyer, buf ->
        ChunkDestroyerMenu.writeOpenData(buf, destroyer)
      );
    }
    return InteractionResult.CONSUME;
  }

  public boolean tryRotateStructure(
    Level level,
    BlockPos masterPos,
    Direction newFacing
  ) {
    if (level.isClientSide) {
      return false;
    }
    BlockState masterState = level.getBlockState(masterPos);
    if (!(masterState.getBlock() instanceof ChunkDestroyerBlock)) {
      return false;
    }
    Direction oldFacing = masterState.getValue(FACING);
    if (oldFacing == newFacing) {
      return false;
    }
    Set<BlockPos> currentPositions = new HashSet<>(
      ActiveMinerStructure.allPositions(masterPos, oldFacing)
    );
    if (
      !ActiveMinerStructure.canPlace(
        level,
        masterPos,
        newFacing,
        null,
        currentPositions
      )
    ) {
      return false;
    }
    Boolean prev = DISMANTLING.get();
    DISMANTLING.set(Boolean.TRUE);
    try {
      for (PartDefinition def : ActiveMinerStructure.parts()) {
        BlockPos oldPartPos = ActiveMinerStructure.partWorldPos(
          masterPos,
          oldFacing,
          def.index()
        );
        if (
          level.getBlockState(oldPartPos).getBlock() instanceof
            ChunkDestroyerPartBlock
        ) {
          level.removeBlock(oldPartPos, false);
        }
      }
      level.setBlock(masterPos, masterState.setValue(FACING, newFacing), 3);
      placeParts(level, masterPos, newFacing);
      if (
        level.getBlockEntity(masterPos) instanceof
          ChunkDestroyerBlockEntity destroyer
      ) {
        destroyer.rescan();
      }
      return true;
    } finally {
      DISMANTLING.set(prev);
    }
  }

  @Override
  public BlockState playerWillDestroy(
    Level level,
    BlockPos pos,
    BlockState state,
    Player player
  ) {
    if (!level.isClientSide && !isDismantling()) {
      if (player.isCreative()) {
        spawnCreativeDropIfNeeded(level, pos);
      }
      dismantleParts(level, pos, state.getValue(FACING), null);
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
      !isDismantling()
    ) {
      dismantleParts(level, pos, state.getValue(FACING), null);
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
    ItemStack stack = new ItemStack(this);
    if (
      level.getBlockEntity(pos) instanceof ChunkDestroyerBlockEntity destroyer
    ) {
      destroyer.saveToItem(stack, level.registryAccess());
    }
    return stack;
  }

  public void spawnCreativeDropIfNeeded(Level level, BlockPos masterPos) {
    if (
      level.getBlockEntity(masterPos) instanceof
        ChunkDestroyerBlockEntity destroyer &&
      destroyer.hasNonDefaultDropData()
    ) {
      ItemStack stack = new ItemStack(this);
      destroyer.saveToItem(stack, level.registryAccess());
      ItemEntity entity = new ItemEntity(
        level,
        masterPos.getX() + 0.5,
        masterPos.getY() + 0.5,
        masterPos.getZ() + 0.5,
        stack
      );
      entity.setDefaultPickUpDelay();
      level.addFreshEntity(entity);
    }
  }

  public static void placeParts(
    Level level,
    BlockPos masterPos,
    Direction facing
  ) {
    Block partBlock = ModBlocks.CHUNK_DESTROYER_PART.get();
    for (PartDefinition def : ActiveMinerStructure.parts()) {
      BlockPos partPos = ActiveMinerStructure.partWorldPos(
        masterPos,
        facing,
        def.index()
      );
      BlockState partState = partBlock
        .defaultBlockState()
        .setValue(ChunkDestroyerPartBlock.FACING, facing)
        .setValue(ChunkDestroyerPartBlock.PART_INDEX, def.index());
      level.setBlock(partPos, partState, 3);
    }
  }

  public static void dismantleParts(
    Level level,
    BlockPos masterPos,
    Direction facing,
    @Nullable BlockPos skipPos
  ) {
    Boolean prev = DISMANTLING.get();
    DISMANTLING.set(Boolean.TRUE);
    try {
      for (PartDefinition def : ActiveMinerStructure.parts()) {
        BlockPos partPos = ActiveMinerStructure.partWorldPos(
          masterPos,
          facing,
          def.index()
        );
        if (partPos.equals(skipPos)) {
          continue;
        }
        if (
          level.getBlockState(partPos).getBlock() instanceof
            ChunkDestroyerPartBlock
        ) {
          level.removeBlock(partPos, false);
        }
      }
    } finally {
      DISMANTLING.set(prev);
    }
  }

  public static void dismantleFromPart(
    Level level,
    BlockPos partPos,
    BlockPos masterPos,
    Direction facing,
    @Nullable Player player
  ) {
    if (level.isClientSide || isDismantling()) {
      return;
    }
    Boolean prev = DISMANTLING.get();
    DISMANTLING.set(Boolean.TRUE);
    try {
      BlockState masterState = level.getBlockState(masterPos);
      if (masterState.getBlock() instanceof ChunkDestroyerBlock masterBlock) {
        if (player != null && player.isCreative()) {
          masterBlock.spawnCreativeDropIfNeeded(level, masterPos);
          level.removeBlock(masterPos, false);
        } else {
          level.destroyBlock(masterPos, true, player);
        }
      }
      for (PartDefinition def : ActiveMinerStructure.parts()) {
        BlockPos p = ActiveMinerStructure.partWorldPos(
          masterPos,
          facing,
          def.index()
        );
        if (p.equals(partPos)) {
          continue;
        }
        if (
          level.getBlockState(p).getBlock() instanceof ChunkDestroyerPartBlock
        ) {
          level.removeBlock(p, false);
        }
      }
    } finally {
      DISMANTLING.set(prev);
    }
  }
}
