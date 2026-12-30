/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.datagen.tag;

import aestastel.coraconic.CoraconicTech;
import aestastel.coraconic.common.block.ModBlocks;
import aestastel.coraconic.common.tag.ModBlockTags;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

/**
 * 方块标签生成器：定义金属块与矿石的挖掘工具和等级要求。
 *
 * <p>Block tag provider: defines mining tool and tier requirements for metal blocks and ores.
 */
public class ModBlockTagsProvider extends BlockTagsProvider {

  public ModBlockTagsProvider(
    PackOutput output,
    CompletableFuture<HolderLookup.Provider> lookupProvider,
    ExistingFileHelper existingFileHelper
  ) {
    super(
      output,
      lookupProvider,
      CoraconicTech.MODID,
      existingFileHelper
    );
  }

  /**
   * 注册方块标签及其成员。
   *
   * <p>Registers block tags and their members.
   */
  @Override
  protected void addTags(HolderLookup.Provider provider) {
    // 通用矿石标签：按矿物类型与生成岩层归类。
    // Common ore tags: classify by mineral type and host stone.
    tag(ModBlockTags.ORES_TIN).add(
      ModBlocks.TIN_ORE.get(),
      ModBlocks.DEEPSLAT_TIN_ORE.get()
    );
    tag(ModBlockTags.ORES_LEAD).add(
      ModBlocks.LEAD_ORE.get(),
      ModBlocks.DEEPSLAT_LEAD_ORE.get()
    );
    tag(ModBlockTags.ORES_SILVER).add(
      ModBlocks.SILVER_ORE.get(),
      ModBlocks.DEEPSLATE_SILVER_ORE.get()
    );
    tag(ModBlockTags.ORES_DUSK).add(
      ModBlocks.DUSK_ORE.get(),
      ModBlocks.DEEPSLATE_DUSK_ORE.get(),
      ModBlocks.NETHER_DUSK_ORE.get(),
      ModBlocks.END_DUSK_ORE.get()
    );
    tag(Tags.Blocks.ORES)
      .addTag(ModBlockTags.ORES_TIN)
      .addTag(ModBlockTags.ORES_LEAD)
      .addTag(ModBlockTags.ORES_SILVER)
      .addTag(ModBlockTags.ORES_DUSK);
    tag(Tags.Blocks.ORES_IN_GROUND_STONE).add(
      ModBlocks.TIN_ORE.get(),
      ModBlocks.LEAD_ORE.get(),
      ModBlocks.SILVER_ORE.get(),
      ModBlocks.DUSK_ORE.get()
    );
    tag(Tags.Blocks.ORES_IN_GROUND_DEEPSLATE).add(
      ModBlocks.DEEPSLAT_TIN_ORE.get(),
      ModBlocks.DEEPSLAT_LEAD_ORE.get(),
      ModBlocks.DEEPSLATE_SILVER_ORE.get(),
      ModBlocks.DEEPSLATE_DUSK_ORE.get()
    );
    tag(Tags.Blocks.ORES_IN_GROUND_NETHERRACK).add(
      ModBlocks.NETHER_DUSK_ORE.get()
    );

    // 核龙元素的额外掉落来源：石头、深板岩、下界岩、末地石。
    // Extra sources of coraconic elements: stone, deepslate, netherrack, end stone.
    tag(ModBlockTags.ELEMENT_SOURCE_STONES).add(
      Blocks.STONE,
      Blocks.DEEPSLATE,
      Blocks.NETHERRACK,
      Blocks.END_STONE
    );

    // 通用存储块标签：注册金属块并挂到 c:storage_blocks 父标签。
    // Common storage block tags: register metal blocks and attach them to c:storage_blocks.
    tag(ModBlockTags.STORAGE_BLOCKS_TIN).add(ModBlocks.TIN_BLOCK.get());
    tag(ModBlockTags.STORAGE_BLOCKS_LEAD).add(ModBlocks.LEAD_BLOCK.get());
    tag(ModBlockTags.STORAGE_BLOCKS_SILVER).add(
      ModBlocks.SILVER_BLOCK.get()
    );
    tag(ModBlockTags.STORAGE_BLOCKS_STEEL).add(
      ModBlocks.STEEL_BLOCK.get()
    );
    tag(ModBlockTags.STORAGE_BLOCKS_BRONZE).add(
      ModBlocks.BRONZE_BLOCK.get()
    );
    tag(ModBlockTags.STORAGE_BLOCKS_CORACONIC).add(
      ModBlocks.CORACONIC_METAL_BLOCK.get()
    );
    tag(ModBlockTags.STORAGE_BLOCKS_AVIRACONIC).add(
      ModBlocks.AVIRACONIC_METAL_BLOCK.get()
    );
    tag(ModBlockTags.STORAGE_BLOCKS_EMBERACONIC).add(
      ModBlocks.EMBERACONIC_METAL_BLOCK.get()
    );
    tag(ModBlockTags.STORAGE_BLOCKS_ASTRACONIC).add(
      ModBlocks.ASTRACONIC_METAL_BLOCK.get()
    );
    tag(ModBlockTags.STORAGE_BLOCKS_ROSE_GOLD).add(
      ModBlocks.ROSE_GOLD_BLOCK.get()
    );
    tag(ModBlockTags.STORAGE_BLOCKS_AMBER_GOLD).add(
      ModBlocks.AMBER_GOLD_BLOCK.get()
    );
    tag(ModBlockTags.STORAGE_BLOCKS_RAW_TIN).add(
      ModBlocks.RAW_TIN_BLOCK.get()
    );
    tag(ModBlockTags.STORAGE_BLOCKS_RAW_LEAD).add(
      ModBlocks.RAW_LEAD_BLOCK.get()
    );
    tag(ModBlockTags.STORAGE_BLOCKS_RAW_SILVER).add(
      ModBlocks.RAW_SILVER_BLOCK.get()
    );
    tag(Tags.Blocks.STORAGE_BLOCKS)
      .addTag(ModBlockTags.STORAGE_BLOCKS_TIN)
      .addTag(ModBlockTags.STORAGE_BLOCKS_LEAD)
      .addTag(ModBlockTags.STORAGE_BLOCKS_SILVER)
      .addTag(ModBlockTags.STORAGE_BLOCKS_STEEL)
      .addTag(ModBlockTags.STORAGE_BLOCKS_BRONZE)
      .addTag(ModBlockTags.STORAGE_BLOCKS_CORACONIC)
      .addTag(ModBlockTags.STORAGE_BLOCKS_AVIRACONIC)
      .addTag(ModBlockTags.STORAGE_BLOCKS_EMBERACONIC)
      .addTag(ModBlockTags.STORAGE_BLOCKS_ASTRACONIC)
      .addTag(ModBlockTags.STORAGE_BLOCKS_ROSE_GOLD)
      .addTag(ModBlockTags.STORAGE_BLOCKS_AMBER_GOLD)
      .addTag(ModBlockTags.STORAGE_BLOCKS_RAW_TIN)
      .addTag(ModBlockTags.STORAGE_BLOCKS_RAW_LEAD)
      .addTag(ModBlockTags.STORAGE_BLOCKS_RAW_SILVER);

    // 四种金属块可以作为信标基座。
    // All four metal blocks can be used as beacon base blocks.
    tag(BlockTags.BEACON_BASE_BLOCKS).add(
      ModBlocks.TIN_BLOCK.get(),
      ModBlocks.LEAD_BLOCK.get(),
      ModBlocks.STEEL_BLOCK.get(),
      ModBlocks.CORACONIC_METAL_BLOCK.get(),
      ModBlocks.AVIRACONIC_METAL_BLOCK.get(),
      ModBlocks.EMBERACONIC_METAL_BLOCK.get(),
      ModBlocks.ASTRACONIC_METAL_BLOCK.get(),
      ModBlocks.BRONZE_BLOCK.get()
    );

    // 金属块与矿石可由镐加速挖掘。
    // Metal blocks and ores can be mined faster with a pickaxe.
    tag(BlockTags.MINEABLE_WITH_PICKAXE).add(
      ModBlocks.TIN_BLOCK.get(),
      ModBlocks.LEAD_BLOCK.get(),
      ModBlocks.SILVER_BLOCK.get(),
      ModBlocks.STEEL_BLOCK.get(),
      ModBlocks.STEEL_CASING.get(),
      ModBlocks.BRONZE_BLOCK.get(),
      ModBlocks.CORACONIC_METAL_BLOCK.get(),
      ModBlocks.AVIRACONIC_METAL_BLOCK.get(),
      ModBlocks.EMBERACONIC_METAL_BLOCK.get(),
      ModBlocks.ASTRACONIC_METAL_BLOCK.get(),
      ModBlocks.ROSE_GOLD_BLOCK.get(),
      ModBlocks.AMBER_GOLD_BLOCK.get(),
      ModBlocks.RAW_TIN_BLOCK.get(),
      ModBlocks.RAW_LEAD_BLOCK.get(),
      ModBlocks.RAW_SILVER_BLOCK.get(),
      ModBlocks.TIN_ORE.get(),
      ModBlocks.DEEPSLAT_TIN_ORE.get(),
      ModBlocks.LEAD_ORE.get(),
      ModBlocks.DEEPSLAT_LEAD_ORE.get(),
      ModBlocks.SILVER_ORE.get(),
      ModBlocks.DEEPSLATE_SILVER_ORE.get(),
      ModBlocks.DUSK_ORE.get(),
      ModBlocks.DEEPSLATE_DUSK_ORE.get(),
      ModBlocks.NETHER_DUSK_ORE.get(),
      ModBlocks.END_DUSK_ORE.get()
    );

    // 锡块、铅块和四种矿石至少需要石镐。
    // Tin/lead blocks and all four ores require at least a stone pickaxe.
    tag(BlockTags.NEEDS_STONE_TOOL).add(
      ModBlocks.TIN_BLOCK.get(),
      ModBlocks.LEAD_BLOCK.get(),
      ModBlocks.RAW_TIN_BLOCK.get(),
      ModBlocks.RAW_LEAD_BLOCK.get(),
      ModBlocks.RAW_SILVER_BLOCK.get(),
      ModBlocks.TIN_ORE.get(),
      ModBlocks.DEEPSLAT_TIN_ORE.get(),
      ModBlocks.LEAD_ORE.get(),
      ModBlocks.DEEPSLAT_LEAD_ORE.get(),
      ModBlocks.SILVER_ORE.get(),
      ModBlocks.DEEPSLATE_SILVER_ORE.get()
    );

    // 锡块、铅块与黄昏矿石需要铁镐或更高级工具。
    // Tin/lead blocks and dusk ores require an iron pickaxe or better.
    tag(BlockTags.NEEDS_IRON_TOOL).add(
      ModBlocks.TIN_BLOCK.get(),
      ModBlocks.LEAD_BLOCK.get(),
      ModBlocks.SILVER_BLOCK.get(),
      ModBlocks.STEEL_BLOCK.get(),
      ModBlocks.STEEL_CASING.get(),
      ModBlocks.BRONZE_BLOCK.get(),
      ModBlocks.ROSE_GOLD_BLOCK.get(),
      ModBlocks.AMBER_GOLD_BLOCK.get(),
      ModBlocks.DUSK_ORE.get(),
      ModBlocks.DEEPSLATE_DUSK_ORE.get(),
      ModBlocks.NETHER_DUSK_ORE.get(),
      ModBlocks.END_DUSK_ORE.get()
    );

    // 核龙金属块和腾龙金属块需要钻石镐或更高级工具。
    // Coraconic and aviraconic blocks require a diamond pickaxe or better.
    tag(BlockTags.NEEDS_DIAMOND_TOOL).add(
      ModBlocks.CORACONIC_METAL_BLOCK.get(),
      ModBlocks.AVIRACONIC_METAL_BLOCK.get(),
      ModBlocks.EMBERACONIC_METAL_BLOCK.get(),
      ModBlocks.ASTRACONIC_METAL_BLOCK.get()
    );

    // 黄昏花及花盆变体接入原版小型花朵与花盆标签。
    // Register Dusk Flower and its potted variant under vanilla small flowers and flower pots tags.
    tag(BlockTags.SMALL_FLOWERS).add(ModBlocks.DUSK_FLOWER.get());
    tag(BlockTags.FLOWER_POTS).add(ModBlocks.POTTED_DUSK_FLOWER.get());
    tag(BlockTags.CAULDRONS).add(
      ModBlocks.DUSK_CAULDRON.get(),
      ModBlocks.DRAGON_BREATH_CAULDRON.get()
    );
    tag(BlockTags.MINEABLE_WITH_PICKAXE).add(
      ModBlocks.DUSK_CAULDRON.get(),
      ModBlocks.DRAGON_BREATH_CAULDRON.get()
    );

    // 转运传递节点可由镐快速挖掘。
    // Transfer relay nodes are mineable with a pickaxe.
    ModBlocks.allTransferNodes().forEach(block ->
      tag(BlockTags.MINEABLE_WITH_PICKAXE).add(block.get())
    );

    // 核龙（木级）与腾龙（石级）基础工具的挖掘限制标签。
    // Mining restriction tags for Coraconic (wood-level) and Aviraconic (stone-level) basic tools.
    tag(ModBlockTags.INCORRECT_FOR_CORACONICBASIC_TOOL).addTag(
      BlockTags.INCORRECT_FOR_WOODEN_TOOL
    );
    tag(ModBlockTags.INCORRECT_FOR_AVIRACONICBASIC_TOOL).addTag(
      BlockTags.INCORRECT_FOR_STONE_TOOL
    );

    // 主动采矿机主核与占位格可由镐快速挖掘。
    // Active Miner master and parts are mineable with a pickaxe.
    tag(BlockTags.MINEABLE_WITH_PICKAXE).add(
      ModBlocks.ACTIVE_MINER.get(),
      ModBlocks.ACTIVE_MINER_PART.get(),
      ModBlocks.CHUNK_DESTROYER.get(),
      ModBlocks.CHUNK_DESTROYER_PART.get(),
      ModBlocks.VOID_EXTRACTOR_CORE_PRIMITIVE.get(),
      ModBlocks.VOID_EXTRACTOR_CORE_ENHANCED.get(),
      ModBlocks.VOID_EXTRACTOR_CORE_ASCENDANT.get(),
      ModBlocks.VOID_EXTRACTOR_CORE_SUPERIOR.get(),
      ModBlocks.VOID_EXTRACTOR_FRAME_PRIMITIVE.get(),
      ModBlocks.VOID_EXTRACTOR_FRAME_ENHANCED.get(),
      ModBlocks.VOID_EXTRACTOR_FRAME_ASCENDANT.get(),
      ModBlocks.VOID_EXTRACTOR_FRAME_SUPERIOR.get(),
      ModBlocks.MULTIBLOCK_ENERGY_INPUT_PORT.get(),
      ModBlocks.MULTIBLOCK_ENERGY_OUTPUT_PORT.get(),
      ModBlocks.MULTIBLOCK_ITEM_INPUT_PORT.get(),
      ModBlocks.MULTIBLOCK_ITEM_OUTPUT_PORT.get(),
      ModBlocks.MULTIBLOCK_FLUID_INPUT_PORT.get(),
      ModBlocks.MULTIBLOCK_FLUID_OUTPUT_PORT.get(),
      ModBlocks.MULTIBLOCK_HIGH_FLUX_ENERGY_PORT.get(),
      ModBlocks.SINGULARITY_REACTOR_CONTROLLER.get(),
      ModBlocks.MAGNETIC_CONTAINMENT_RING.get(),
      ModBlocks.SUPERCONDUCTING_FUSION_COIL.get(),
      ModBlocks.FUSION_PHASE_INJECTOR.get(),
      ModBlocks.SINGULARITY_FOCAL_PEDESTAL.get(),
      ModBlocks.MULTIBLOCK_BLANK_PORT.get(),
      ModBlocks.RESONANCE_REACTOR_CONTROLLER.get(),
      ModBlocks.ADVANCED_RESONANCE_REACTOR_CONTROLLER.get(),
      ModBlocks.RESONANCE_REACTOR_CASING.get(),
      ModBlocks.RESONANCE_REACTOR_GLASS.get(),
      ModBlocks.REACTOR_FUEL_ROD.get(),
      ModBlocks.REACTOR_CONTROL_ROD.get(),
      ModBlocks.VOID_EXTRACTOR_SPEED_MODULE.get(),
      ModBlocks.VOID_EXTRACTOR_EFFICIENCY_MODULE.get(),
      ModBlocks.VOID_EXTRACTOR_FORTUNE_MODULE.get(),
      ModBlocks.VOID_EXTRACTOR_PRECISION_MODULE.get(),
      ModBlocks.VOID_EXTRACTOR_BUFFER_MODULE.get(),
      ModBlocks.SYSTEM_INSTALLER.get(),
      ModBlocks.FLUID_EXTRACTION_PUMP.get(),
      ModBlocks.TIME_CONVERTER.get(),
      ModBlocks.WEATHER_CONVERTER.get(),
      ModBlocks.ELEMENT_TRANSMUTATION_MACHINE.get(),
      ModBlocks.NEUTRINO_CAPTURER.get(),
      ModBlocks.FLUID_CRYSTALLIZING_MACHINE_PRIMITIVE.get(),
      ModBlocks.FLUID_CRYSTALLIZING_MACHINE_ENHANCED.get(),
      ModBlocks.FLUID_CRYSTALLIZING_MACHINE_ASCENDANT.get(),
      ModBlocks.FLUID_CRYSTALLIZING_MACHINE_SUPERIOR.get(),
      ModBlocks.SOLID_LIQUEFIER_PRIMITIVE.get(),
      ModBlocks.SOLID_LIQUEFIER_ENHANCED.get(),
      ModBlocks.SOLID_LIQUEFIER_ASCENDANT.get(),
      ModBlocks.SOLID_LIQUEFIER_SUPERIOR.get(),
      ModBlocks.CABINET_ITEM_STORAGE_UNIT_PRIMITIVE.get(),
      ModBlocks.CABINET_ITEM_STORAGE_UNIT_ENHANCED.get(),
      ModBlocks.CABINET_ITEM_STORAGE_UNIT_ASCENDANT.get(),
      ModBlocks.CABINET_ITEM_STORAGE_UNIT_SUPERIOR.get(),
      ModBlocks.CABINET_ITEM_STORAGE_UNIT_CREATIVE.get()
    );
  }
}
