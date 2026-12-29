/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.client.renderer.transfer;

import aestastel.coraconic.common.blockentity.transfer.TransferTerminalBlockEntity;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.ChunkRenderTypeSet;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.jetbrains.annotations.Nullable;

/**
 * 多面普通端子动态烘焙模型：根据 {@link TransferTerminalBlockEntity#PARTS_MODEL_PROPERTY}
 * 按朝向实时组合同一格内任意类型与等级的 1~6 个端子烘焙几何，直接合入区块网格渲染。
 */
public final class TransferTerminalBakedModel
  extends BakedModelWrapper<BakedModel>
{

  private static final Map<Block, Map<Direction, BakedModel>> PART_MODELS =
    new IdentityHashMap<>();

  public TransferTerminalBakedModel(BakedModel originalModel) {
    super(originalModel);
  }

  public static void clearPartModels() {
    PART_MODELS.clear();
  }

  public static void registerPartModel(
    Block block,
    Direction facing,
    BakedModel unwrappedModel
  ) {
    PART_MODELS.computeIfAbsent(block, b ->
      new EnumMap<>(Direction.class)
    ).putIfAbsent(facing, unwrappedModel);
  }

  @Override
  public List<BakedQuad> getQuads(
    @Nullable BlockState state,
    @Nullable Direction side,
    RandomSource rand,
    ModelData extraData,
    @Nullable RenderType renderType
  ) {
    Map<Direction, Block> parts = extraData.get(
      TransferTerminalBlockEntity.PARTS_MODEL_PROPERTY
    );
    if (parts == null || parts.isEmpty()) {
      return this.originalModel.getQuads(
        state,
        side,
        rand,
        extraData,
        renderType
      );
    }

    List<BakedQuad> result = new ArrayList<>();
    for (Map.Entry<Direction, Block> entry : parts.entrySet()) {
      Map<Direction, BakedModel> dirMap = PART_MODELS.get(entry.getValue());
      if (dirMap == null) {
        continue;
      }
      BakedModel subModel = dirMap.get(entry.getKey());
      if (subModel == null) {
        continue;
      }
      result.addAll(
        subModel.getQuads(null, side, rand, ModelData.EMPTY, renderType)
      );
    }
    return result;
  }

  @Override
  public ChunkRenderTypeSet getRenderTypes(
    BlockState state,
    RandomSource rand,
    ModelData data
  ) {
    Map<Direction, Block> parts = data.get(
      TransferTerminalBlockEntity.PARTS_MODEL_PROPERTY
    );
    if (parts == null || parts.isEmpty()) {
      return this.originalModel.getRenderTypes(state, rand, data);
    }
    List<ChunkRenderTypeSet> sets = new ArrayList<>(parts.size());
    for (Map.Entry<Direction, Block> entry : parts.entrySet()) {
      Map<Direction, BakedModel> dirMap = PART_MODELS.get(entry.getValue());
      if (dirMap == null) {
        continue;
      }
      BakedModel subModel = dirMap.get(entry.getKey());
      if (subModel != null) {
        sets.add(
          subModel.getRenderTypes(
            entry.getValue().defaultBlockState(),
            rand,
            ModelData.EMPTY
          )
        );
      }
    }
    return sets.isEmpty()
      ? this.originalModel.getRenderTypes(state, rand, data)
      : ChunkRenderTypeSet.union(sets);
  }
}
