/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.datagen.model;

import aestastel.coraconic.CoraconicTech;
import aestastel.coraconic.common.block.EnergyStorageUnitBlock;
import aestastel.coraconic.common.block.ModBlocks;
import aestastel.coraconic.common.machine.TieredMachine;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * 方块状态与方块模型生成器：为已注册方块生成方块状态与模型资源。
 *
 * <p>Block state and block model provider: generates block state and model resources
 * for registered blocks.
 */
public class ModBlockStatesProvider extends BlockStateProvider {

  public ModBlockStatesProvider(
    PackOutput output,
    ExistingFileHelper exFileHelper
  ) {
    super(output, CoraconicTech.MODID, exFileHelper);
  }

  /**
   * 遍历模组方块注册表并生成方块状态与模型。
   *
   * <p>Iterates the mod block registry and generates block states and models.
   */
  @Override
  protected void registerStatesAndModels() {
    ResourceLocation placeholderFront = modLoc(
      "block/primitive_smelting_metallurgy_machine_front"
    );
    ResourceLocation machineTop = modLoc("block/primitive_machine_top");
    ResourceLocation machineBottom = modLoc("block/primitive_machine_bottom");
    ResourceLocation machineBack = modLoc("block/primitive_machine_back");
    ResourceLocation machineSide = modLoc("block/primitive_machine_side");

    for (DeferredHolder<Block, ? extends Block> block : ModBlocks.BLOCK.getEntries()) {
      // 三个物品存储单元使用手写模型，跳过自动生成以免覆盖。
      // All three item storage units use hand-authored models; skip datagen.
      Block blockObject = block.get();
      if (
        blockObject == ModBlocks.ITEM_STORAGE_UNIT_PRIMITIVE.get() ||
        blockObject == ModBlocks.ITEM_STORAGE_UNIT_ENHANCED.get() ||
        blockObject == ModBlocks.ITEM_STORAGE_UNIT_ASCENDANT.get()
      ) {
        continue;
      }

      String path = BuiltInRegistries.BLOCK
        .getKey(blockObject)
        .getPath();

      // 能量存储单元保留现有贴图，并支持水平朝向。
      // Energy storage units keep their dedicated cube_all textures and horizontal facing.
      if (blockObject instanceof EnergyStorageUnitBlock) {
        horizontalBlock(
          blockObject,
          models().cubeAll(path, modLoc("block/" + path))
        );
        continue;
      }

      // 所有加工机器与发电机支持水平朝向，当前统一复用初始级分面占位贴图；
      // 尚未绘制专属正面的机器暂以初始熔炼冶金仪正面占位。
      // All processing machines and generators use horizontal facing and the
      // primitive multi-face placeholder textures until dedicated fronts exist.
      if (blockObject instanceof TieredMachine) {
        horizontalBlock(
          blockObject,
          models()
            .cube(
              path,
              machineBottom,
              machineTop,
              placeholderFront,
              machineBack,
              machineSide,
              machineSide
            )
            .texture("particle", placeholderFront)
        );
        continue;
      }

      simpleBlock(blockObject);
    }
  }
}
