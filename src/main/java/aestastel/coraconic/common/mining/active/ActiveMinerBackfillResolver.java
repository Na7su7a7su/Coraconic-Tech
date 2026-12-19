/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.mining.active;

import aestastel.coraconic.common.blockentity.mining.ActiveMinerBlockEntity;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.Tags;

/**
 * 主动采矿机「回填升级」的维度与矿石围岩解析器。
 *
 * <p>优先级：
 * <ol>
 *   <li>矿石自身母岩标签与方块 ID（深板岩 / 下界岩 / 黑石 / 末地石 / 凝灰岩 / 石头）；</li>
 *   <li>原版维度兜底（下界 → 下界岩，末地 → 末地石，主世界按 Y 坐标划分深板岩/石头）；</li>
 *   <li>其他自定义维度：采样目标矿石周围相邻非矿石完整实体方块作为围岩，无有效样本时回退石头。</li>
 * </ol>
 */
public final class ActiveMinerBackfillResolver {

  private static final TagKey<Block> ORE_IN_DEEPSLATE = TagKey.create(
    Registries.BLOCK,
    ResourceLocation.fromNamespaceAndPath("c", "ores_in_ground/deepslate")
  );
  private static final TagKey<Block> ORE_IN_NETHERRACK = TagKey.create(
    Registries.BLOCK,
    ResourceLocation.fromNamespaceAndPath("c", "ores_in_ground/netherrack")
  );
  private static final TagKey<Block> ORE_IN_STONE = TagKey.create(
    Registries.BLOCK,
    ResourceLocation.fromNamespaceAndPath("c", "ores_in_ground/stone")
  );
  private static final TagKey<Block> ORE_IN_END_STONE = TagKey.create(
    Registries.BLOCK,
    ResourceLocation.fromNamespaceAndPath("c", "ores_in_ground/end_stone")
  );

  private static final Direction[] SAMPLE_ORDER = {
    Direction.DOWN,
    Direction.NORTH,
    Direction.SOUTH,
    Direction.WEST,
    Direction.EAST,
    Direction.UP
  };

  private ActiveMinerBackfillResolver() {}

  public static BlockState resolve(
    ServerLevel level,
    BlockPos pos,
    BlockState minedState
  ) {
    String path = BuiltInRegistries.BLOCK
      .getKey(minedState.getBlock())
      .getPath()
      .toLowerCase(Locale.ROOT);

    // 1. 优先识别矿石所属母岩标签与命名特征
    if (
      minedState.is(ORE_IN_DEEPSLATE) ||
      path.startsWith("deepslate_") ||
      path.contains("_deepslate")
    ) {
      return Blocks.DEEPSLATE.defaultBlockState();
    }
    if (
      minedState.is(ORE_IN_NETHERRACK) ||
      minedState.is(Blocks.ANCIENT_DEBRIS) ||
      path.startsWith("nether_") ||
      path.contains("netherrack")
    ) {
      return Blocks.NETHERRACK.defaultBlockState();
    }
    if (path.contains("blackstone")) {
      return Blocks.BLACKSTONE.defaultBlockState();
    }
    if (
      minedState.is(ORE_IN_END_STONE) ||
      path.startsWith("end_") ||
      path.contains("_end_") ||
      path.contains("end_stone") ||
      path.contains("endstone")
    ) {
      return Blocks.END_STONE.defaultBlockState();
    }
    if (path.contains("tuff")) {
      return Blocks.TUFF.defaultBlockState();
    }
    if (minedState.is(ORE_IN_STONE)) {
      return Blocks.STONE.defaultBlockState();
    }

    // 2. 按所在维度判断兜底围岩
    if (level.dimension() == Level.NETHER) {
      return Blocks.NETHERRACK.defaultBlockState();
    }
    if (level.dimension() == Level.END) {
      return Blocks.END_STONE.defaultBlockState();
    }
    if (level.dimension() == Level.OVERWORLD) {
      return pos.getY() < 0
        ? Blocks.DEEPSLATE.defaultBlockState()
        : Blocks.STONE.defaultBlockState();
    }

    // 3. 其他/模组自定义维度：就近采样周围相邻天然实体方块，无有效样本时回退石头
    for (Direction dir : SAMPLE_ORDER) {
      BlockPos neighborPos = pos.relative(dir);
      if (!level.isLoaded(neighborPos)) {
        continue;
      }
      BlockState neighborState = level.getBlockState(neighborPos);
      if (isValidHostRockSample(level, neighborPos, neighborState, minedState)) {
        return neighborState.getBlock().defaultBlockState();
      }
    }
    return Blocks.STONE.defaultBlockState();
  }

  private static boolean isValidHostRockSample(
    ServerLevel level,
    BlockPos pos,
    BlockState state,
    BlockState minedState
  ) {
    if (state.getBlock() == minedState.getBlock()) {
      return false;
    }
    if (ActiveMinerBlockEntity.isProtectedBlock(level, pos, state)) {
      return false;
    }
    if (state.is(Tags.Blocks.ORES)) {
      return false;
    }
    String neighborPath = BuiltInRegistries.BLOCK
      .getKey(state.getBlock())
      .getPath()
      .toLowerCase(Locale.ROOT);
    if (neighborPath.contains("ore")) {
      return false;
    }
    return Block.isShapeFullBlock(state.getCollisionShape(level, pos));
  }
}
