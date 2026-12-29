/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.block;

import com.mojang.serialization.MapCodec;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.AbstractCauldronBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.HitResult;

/**
 * 4 层液位模组流体炼药锅（每层 250 mB，满层 4 层恰好等于 1 桶 1000 mB）。
 *
 * <p>用于黄昏炼药锅与龙息炼药锅：支持桶/瓶守恒存取、比较器信号输出（1..4）及踩入锅内效果。
 */
public class ModLayeredCauldronBlock extends AbstractCauldronBlock {

  public static final int MIN_LEVEL = 1;
  public static final int MAX_LEVEL = 4;
  public static final IntegerProperty LEVEL = IntegerProperty.create(
    "level",
    MIN_LEVEL,
    MAX_LEVEL
  );

  private final BiConsumer<Level, Entity> insideContentEffect;
  private final MapCodec<ModLayeredCauldronBlock> codec;

  public ModLayeredCauldronBlock(
    Properties properties,
    CauldronInteraction.InteractionMap interactions,
    BiConsumer<Level, Entity> insideContentEffect
  ) {
    super(properties, interactions);
    this.insideContentEffect = insideContentEffect;
    this.codec = simpleCodec(props ->
      new ModLayeredCauldronBlock(props, interactions, insideContentEffect)
    );
    registerDefaultState(
      this.stateDefinition.any().setValue(LEVEL, MIN_LEVEL)
    );
  }

  @Override
  protected MapCodec<? extends AbstractCauldronBlock> codec() {
    return this.codec;
  }

  @Override
  protected void createBlockStateDefinition(
    StateDefinition.Builder<Block, BlockState> builder
  ) {
    builder.add(LEVEL);
  }

  @Override
  public boolean isFull(BlockState state) {
    return state.getValue(LEVEL) == MAX_LEVEL;
  }

  @Override
  protected double getContentHeight(BlockState state) {
    return (3.0D + 3.0D * state.getValue(LEVEL)) / 16.0D;
  }

  @Override
  protected int getAnalogOutputSignal(
    BlockState state,
    Level level,
    BlockPos pos
  ) {
    return state.getValue(LEVEL);
  }

  @Override
  protected void entityInside(
    BlockState state,
    Level level,
    BlockPos pos,
    Entity entity
  ) {
    if (!level.isClientSide && isEntityInsideContent(state, pos, entity)) {
      this.insideContentEffect.accept(level, entity);
    }
  }

  @Override
  public ItemStack getCloneItemStack(
    BlockState state,
    HitResult target,
    LevelReader level,
    BlockPos pos,
    Player player
  ) {
    return new ItemStack(Blocks.CAULDRON);
  }

  public static void lowerFillLevel(
    BlockState state,
    Level level,
    BlockPos pos
  ) {
    int next = state.getValue(LEVEL) - 1;
    BlockState target = next <= 0
      ? Blocks.CAULDRON.defaultBlockState()
      : state.setValue(LEVEL, next);
    level.setBlockAndUpdate(pos, target);
  }
}
