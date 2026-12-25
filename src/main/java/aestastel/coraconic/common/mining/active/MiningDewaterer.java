/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.mining.active;

import aestastel.coraconic.CoraconicTech;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.KelpBlock;
import net.minecraft.world.level.block.KelpPlantBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.SeagrassBlock;
import net.minecraft.world.level.block.TallSeagrassBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.level.block.CreateFluidSourceEvent;

/**
 * 主动采矿机与区块破坏器「除水升级」公共判定与防回填处理工具：
 * <ul>
 *   <li>纯水（水源/流动水）与气泡柱：使用无邻居更新标志清除为空气，避免唤醒周围水源导致大面积倒灌与卡顿；</li>
 *   <li>含水方块（{@code WATERLOGGED == true}）：仅清除水，保留原方块及所有方块实体数据；</li>
 *   <li>海带（{@code kelp}/{@code kelp_plant}）与海草（{@code seagrass}/{@code tall_seagrass}）：
 *       先按虚拟剪刀战利品表采集掉落物，再静默清除植物与水体；</li>
 *   <li>运行期注册活跃除水区域并通过 {@link CreateFluidSourceEvent} 禁止范围内无限水源再生。</li>
 * </ul>
 */
@EventBusSubscriber(modid = CoraconicTech.MODID)
public final class MiningDewaterer {

  /** 仅同步客户端与方块光影/存档，不唤醒相邻水源的流体流动计划刻。 */
  private static final int SILENT_DEWATER_FLAGS =
    Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;

  private record DewateringZone(
    int minX,
    int maxX,
    int minY,
    int maxY,
    int minZ,
    int maxZ
  ) {
    boolean contains(BlockPos pos) {
      int x = pos.getX();
      int y = pos.getY();
      int z = pos.getZ();
      return (
        x >= this.minX &&
        x <= this.maxX &&
        y >= this.minY &&
        y <= this.maxY &&
        z >= this.minZ &&
        z <= this.maxZ
      );
    }
  }

  private static final Map<
    ResourceKey<Level>,
    Map<BlockPos, DewateringZone>
  > ACTIVE_ZONES = new ConcurrentHashMap<>();

  private MiningDewaterer() {}

  public static void registerActiveZone(
    ServerLevel level,
    BlockPos ownerPos,
    int minX,
    int maxX,
    int minY,
    int maxY,
    int minZ,
    int maxZ
  ) {
    ACTIVE_ZONES
      .computeIfAbsent(level.dimension(), k -> new ConcurrentHashMap<>())
      .put(
        ownerPos.immutable(),
        new DewateringZone(minX, maxX, minY, maxY, minZ, maxZ)
      );
  }

  public static void unregisterActiveZone(
    ServerLevel level,
    BlockPos ownerPos
  ) {
    Map<BlockPos, DewateringZone> dimZones = ACTIVE_ZONES.get(
      level.dimension()
    );
    if (dimZones != null) {
      dimZones.remove(ownerPos);
      if (dimZones.isEmpty()) {
        ACTIVE_ZONES.remove(level.dimension(), dimZones);
      }
    }
  }

  public static boolean isInActiveDewateringZone(Level level, BlockPos pos) {
    Map<BlockPos, DewateringZone> dimZones = ACTIVE_ZONES.get(
      level.dimension()
    );
    if (dimZones == null || dimZones.isEmpty()) {
      return false;
    }
    for (DewateringZone zone : dimZones.values()) {
      if (zone.contains(pos)) {
        return true;
      }
    }
    return false;
  }

  @SubscribeEvent
  public static void onCreateFluidSource(CreateFluidSourceEvent event) {
    if (!event.canConvert()) {
      return;
    }
    if (!event.getFluidState().is(FluidTags.WATER)) {
      return;
    }
    Level level = event.getLevel();
    if (level.isClientSide()) {
      return;
    }
    if (isInActiveDewateringZone(level, event.getPos())) {
      event.setCanConvert(false);
    }
  }

  @SubscribeEvent
  public static void onLevelUnload(LevelEvent.Unload event) {
    if (event.getLevel() instanceof ServerLevel serverLevel) {
      ACTIVE_ZONES.remove(serverLevel.dimension());
    }
  }

  public static boolean isPureWater(BlockState state) {
    FluidState fluidState = state.getFluidState();
    if (fluidState.isEmpty() || !fluidState.is(FluidTags.WATER)) {
      return false;
    }
    return (
      state.getBlock() instanceof LiquidBlock ||
      state.is(Blocks.BUBBLE_COLUMN)
    );
  }

  public static boolean isWaterloggedBlock(BlockState state) {
    return (
      state.hasProperty(BlockStateProperties.WATERLOGGED) &&
      state.getValue(BlockStateProperties.WATERLOGGED)
    );
  }

  public static boolean isHarvestableWaterPlant(BlockState state) {
    Block block = state.getBlock();
    return (
      block instanceof KelpBlock ||
      block instanceof KelpPlantBlock ||
      block instanceof SeagrassBlock ||
      block instanceof TallSeagrassBlock
    );
  }

  public static boolean isDewaterTarget(BlockState state) {
    return (
      isPureWater(state) ||
      isWaterloggedBlock(state) ||
      isHarvestableWaterPlant(state)
    );
  }

  /**
   * 计算海带/海草的采集掉落物（使用虚拟剪刀，确保海草与高海草可正确采集掉落）。
   */
  public static List<ItemStack> computeWaterPlantDrops(
    ServerLevel level,
    BlockPos pos,
    BlockState state
  ) {
    if (!isHarvestableWaterPlant(state)) {
      return List.of();
    }
    ItemStack virtualShears = new ItemStack(Items.SHEARS);
    LootParams.Builder params = new LootParams.Builder(level)
      .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos))
      .withParameter(LootContextParams.TOOL, virtualShears);
    return state.getDrops(params);
  }

  /**
   * 对已确认的除水目标执行静默方块替换/排液（不触发相邻水源流体计划刻）：
   * <ul>
   *   <li>含水方块：仅将 {@code WATERLOGGED} 置为 {@code false}，保留原方块与所有数据；</li>
   *   <li>高海草：同步将上下两格静默置为空气，防止残留另一半含水方块；</li>
   *   <li>海带/矮海草/纯水/气泡柱：直接静默置为空气。</li>
   * </ul>
   */
  public static void applyDewater(
    ServerLevel level,
    BlockPos pos,
    BlockState state
  ) {
    if (isWaterloggedBlock(state)) {
      level.setBlock(
        pos,
        state.setValue(BlockStateProperties.WATERLOGGED, false),
        SILENT_DEWATER_FLAGS
      );
      return;
    }

    if (state.getBlock() instanceof TallSeagrassBlock) {
      DoubleBlockHalf half = state.getValue(TallSeagrassBlock.HALF);
      BlockPos otherHalf =
        half == DoubleBlockHalf.UPPER ? pos.below() : pos.above();
      if (
        level.isLoaded(otherHalf) &&
        level.getBlockState(otherHalf).getBlock() instanceof TallSeagrassBlock
      ) {
        level.setBlock(
          otherHalf,
          Blocks.AIR.defaultBlockState(),
          SILENT_DEWATER_FLAGS
        );
      }
      level.setBlock(
        pos,
        Blocks.AIR.defaultBlockState(),
        SILENT_DEWATER_FLAGS
      );
      return;
    }

    level.setBlock(pos, Blocks.AIR.defaultBlockState(), SILENT_DEWATER_FLAGS);
  }
}
