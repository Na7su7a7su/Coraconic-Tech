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
import aestastel.coraconic.common.item.ModItems;
import aestastel.coraconic.common.tag.ModBlockTags;
import aestastel.coraconic.common.tag.ModItemTags;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

/**
 * 物品标签生成器：为锭、粒、粗矿、矿石、存储块、晶体、工具与食物生成标签。
 *
 * <p>Item tag provider: generates tags for ingots, nuggets, raw materials, ores, storage blocks, gems, tools, and foods.
 */
public class ModItemTagsProvider extends ItemTagsProvider {

  public ModItemTagsProvider(
    PackOutput output,
    CompletableFuture<HolderLookup.Provider> lookupProvider,
    CompletableFuture<TagsProvider.TagLookup<Block>> blockTags,
    ExistingFileHelper existingFileHelper
  ) {
    // blockTags 用于在需要时复制方块标签内容。
    // blockTags is used to copy block tag contents when needed.
    super(
      output,
      lookupProvider,
      blockTags,
      CoraconicTech.MODID,
      existingFileHelper
    );
  }

  /**
   * 注册物品标签及其成员。
   *
   * <p>Registers item tags and their members.
   */
  @Override
  protected void addTags(HolderLookup.Provider provider) {
    // 锭：注册具体金属标签，并挂到 c:ingots 父标签。
    // Ingots: register metal-specific tags and attach them to the c:ingots parent tag.
    tag(ModItemTags.INGOTS_TIN).add(ModItems.TIN_INGOT.get());
    tag(ModItemTags.INGOTS_LEAD).add(ModItems.LEAD_INGOT.get());
    tag(ModItemTags.INGOTS_SILVER).add(ModItems.SILVER_INGOT.get());
    tag(ModItemTags.INGOTS_STEEL).add(ModItems.STEEL_INGOT.get());
    tag(ModItemTags.INGOTS_BRONZE).add(ModItems.BRONZE_INGOT.get());
    tag(ModItemTags.INGOTS_CORACONIC).add(ModItems.CORACONIC_METAL_INGOT.get());
    tag(ModItemTags.INGOTS_AVIRACONIC).add(
      ModItems.AVIRACONIC_METAL_INGOT.get()
    );
    tag(ModItemTags.INGOTS_EMBERACONIC).add(
      ModItems.EMBERACONIC_METAL_INGOT.get()
    );
    tag(ModItemTags.INGOTS_ASTRACONIC).add(
      ModItems.ASTRACONIC_METAL_INGOT.get()
    );
    tag(ModItemTags.INGOTS_ROSE_GOLD).add(ModItems.ROSE_GOLD_INGOT.get());
    tag(ModItemTags.INGOTS_AMBER_GOLD).add(ModItems.AMBER_GOLD_INGOT.get());
    tag(Tags.Items.INGOTS)
      .addTag(ModItemTags.INGOTS_TIN)
      .addTag(ModItemTags.INGOTS_LEAD)
      .addTag(ModItemTags.INGOTS_SILVER)
      .addTag(ModItemTags.INGOTS_STEEL)
      .addTag(ModItemTags.INGOTS_BRONZE)
      .addTag(ModItemTags.INGOTS_CORACONIC)
      .addTag(ModItemTags.INGOTS_AVIRACONIC)
      .addTag(ModItemTags.INGOTS_EMBERACONIC)
      .addTag(ModItemTags.INGOTS_ASTRACONIC)
      .addTag(ModItemTags.INGOTS_ROSE_GOLD)
      .addTag(ModItemTags.INGOTS_AMBER_GOLD);

    // 粒：注册具体金属标签，并挂到 c:nuggets 父标签。
    // Nuggets: register metal-specific tags and attach them to the c:nuggets parent tag.
    tag(ModItemTags.NUGGETS_TIN).add(ModItems.TIN_NUGGET.get());
    tag(ModItemTags.NUGGETS_LEAD).add(ModItems.LEAD_NUGGET.get());
    tag(ModItemTags.NUGGETS_SILVER).add(ModItems.SILVER_NUGGET.get());
    tag(ModItemTags.NUGGETS_STEEL).add(ModItems.STEEL_NUGGET.get());
    tag(ModItemTags.NUGGETS_BRONZE).add(ModItems.BRONZE_NUGGET.get());
    tag(ModItemTags.NUGGETS_CORACONIC).add(ModItems.CORACONIC_NUGGET.get());
    tag(ModItemTags.NUGGETS_AVIRACONIC).add(ModItems.AVIRACONIC_NUGGET.get());
    tag(ModItemTags.NUGGETS_EMBERACONIC).add(
      ModItems.EMBERACONIC_METAL_NUGGET.get()
    );
    tag(ModItemTags.NUGGETS_ASTRACONIC).add(
      ModItems.ASTRACONIC_METAL_NUGGET.get()
    );
    tag(ModItemTags.NUGGETS_ROSE_GOLD).add(
      ModItems.ROSE_GOLD_NUGGET.get()
    );
    tag(ModItemTags.NUGGETS_AMBER_GOLD).add(
      ModItems.AMBER_GOLD_NUGGET.get()
    );
    tag(Tags.Items.NUGGETS)
      .addTag(ModItemTags.NUGGETS_TIN)
      .addTag(ModItemTags.NUGGETS_LEAD)
      .addTag(ModItemTags.NUGGETS_SILVER)
      .addTag(ModItemTags.NUGGETS_STEEL)
      .addTag(ModItemTags.NUGGETS_BRONZE)
      .addTag(ModItemTags.NUGGETS_CORACONIC)
      .addTag(ModItemTags.NUGGETS_AVIRACONIC)
      .addTag(ModItemTags.NUGGETS_EMBERACONIC)
      .addTag(ModItemTags.NUGGETS_ASTRACONIC)
      .addTag(ModItemTags.NUGGETS_ROSE_GOLD)
      .addTag(ModItemTags.NUGGETS_AMBER_GOLD);

    // 金属粉：注册具体金属标签，并挂到 c:dusts 父标签。
    // Dusts: register metal-specific tags and attach them to the c:dusts parent tag.
    tag(ModItemTags.DUSTS_TIN).add(ModItems.TIN_DUST.get());
    tag(ModItemTags.DUSTS_LEAD).add(ModItems.LEAD_DUST.get());
    tag(ModItemTags.DUSTS_SILVER).add(ModItems.SILVER_DUST.get());
    tag(ModItemTags.DUSTS_IRON).add(ModItems.IRON_DUST.get());
    tag(ModItemTags.DUSTS_COPPER).add(ModItems.COPPER_DUST.get());
    tag(ModItemTags.DUSTS_GOLD).add(ModItems.GOLD_DUST.get());
    tag(ModItemTags.DUSTS_AMBER_GOLD).add(ModItems.AMBER_GOLD_DUST.get());
    tag(ModItemTags.DUSTS_ROSE_GOLD).add(ModItems.ROSE_GOLD_DUST.get());
    tag(ModItemTags.DUSTS_STEEL).add(ModItems.STEEL_DUST.get());
    tag(ModItemTags.DUSTS_BRONZE).add(ModItems.BRONZE_DUST.get());
    tag(ModItemTags.DUSTS_CORACONIC).add(ModItems.CORACONIC_METAL_DUST.get());
    tag(ModItemTags.DUSTS_AVIRACONIC).add(
      ModItems.AVIRACONIC_METAL_DUST.get()
    );
    tag(ModItemTags.DUSTS_EMBERACONIC).add(
      ModItems.EMBERACONIC_METAL_DUST.get()
    );
    tag(ModItemTags.DUSTS_QUARTZ).add(ModItems.QUARTZ_DUST.get());
    tag(Tags.Items.DUSTS)
      .addTag(ModItemTags.DUSTS_TIN)
      .addTag(ModItemTags.DUSTS_LEAD)
      .addTag(ModItemTags.DUSTS_SILVER)
      .addTag(ModItemTags.DUSTS_IRON)
      .addTag(ModItemTags.DUSTS_COPPER)
      .addTag(ModItemTags.DUSTS_GOLD)
      .addTag(ModItemTags.DUSTS_AMBER_GOLD)
      .addTag(ModItemTags.DUSTS_ROSE_GOLD)
      .addTag(ModItemTags.DUSTS_STEEL)
      .addTag(ModItemTags.DUSTS_BRONZE)
      .addTag(ModItemTags.DUSTS_CORACONIC)
      .addTag(ModItemTags.DUSTS_AVIRACONIC)
      .addTag(ModItemTags.DUSTS_EMBERACONIC)
      .addTag(ModItemTags.DUSTS_QUARTZ);

    // 浓缩矿：注册各金属浓缩矿标签并挂到 c:enriched_ores 父标签。
    tag(ModItemTags.ENRICHED_ORES_GOLD).add(ModItems.ENRICHED_GOLD_ORE.get());
    tag(ModItemTags.ENRICHED_ORES_IRON).add(ModItems.ENRICHED_IRON_ORE.get());
    tag(ModItemTags.ENRICHED_ORES_COPPER).add(ModItems.ENRICHED_COPPER_ORE.get());
    tag(ModItemTags.ENRICHED_ORES_TIN).add(ModItems.ENRICHED_TIN_ORE.get());
    tag(ModItemTags.ENRICHED_ORES_LEAD).add(ModItems.ENRICHED_LEAD_ORE.get());
    tag(ModItemTags.ENRICHED_ORES_SILVER).add(ModItems.ENRICHED_SILVER_ORE.get());
    tag(ModItemTags.ENRICHED_ORES_OSMIUM).addOptional(
      net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        "enriched_osmium_ore"
      )
    );
    tag(ModItemTags.ENRICHED_ORES_URANIUM).addOptional(
      net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        "enriched_uranium_ore"
      )
    );
    tag(ModItemTags.ENRICHED_ORES)
      .addTag(ModItemTags.ENRICHED_ORES_GOLD)
      .addTag(ModItemTags.ENRICHED_ORES_IRON)
      .addTag(ModItemTags.ENRICHED_ORES_COPPER)
      .addTag(ModItemTags.ENRICHED_ORES_TIN)
      .addTag(ModItemTags.ENRICHED_ORES_LEAD)
      .addTag(ModItemTags.ENRICHED_ORES_SILVER)
      .addOptionalTag(ModItemTags.ENRICHED_ORES_OSMIUM.location())
      .addOptionalTag(ModItemTags.ENRICHED_ORES_URANIUM.location());

    // 粗矿：注册粗锡/粗铅并挂到 c:raw_materials 父标签。
    // Raw materials: register raw tin/lead and attach them to the c:raw_materials parent tag.
    tag(ModItemTags.RAW_MATERIALS_TIN).add(ModItems.RAW_TIN.get());
    tag(ModItemTags.RAW_MATERIALS_LEAD).add(ModItems.RAW_LEAD.get());
    tag(ModItemTags.RAW_MATERIALS_SILVER).add(ModItems.RAW_SILVER.get());
    tag(Tags.Items.RAW_MATERIALS)
      .addTag(ModItemTags.RAW_MATERIALS_TIN)
      .addTag(ModItemTags.RAW_MATERIALS_LEAD)
      .addTag(ModItemTags.RAW_MATERIALS_SILVER);

    // 矿石：从方块标签复制，按矿物类型与生成岩层归类。
    // Ores: copy from block tags and classify by mineral type and host stone.
    copy(ModBlockTags.ORES_TIN, ModItemTags.ORES_TIN);
    copy(ModBlockTags.ORES_LEAD, ModItemTags.ORES_LEAD);
    copy(ModBlockTags.ORES_SILVER, ModItemTags.ORES_SILVER);
    copy(ModBlockTags.ORES_DUSK, ModItemTags.ORES_DUSK);
    tag(Tags.Items.ORES)
      .addTag(ModItemTags.ORES_TIN)
      .addTag(ModItemTags.ORES_LEAD)
      .addTag(ModItemTags.ORES_SILVER)
      .addTag(ModItemTags.ORES_DUSK);
    copy(Tags.Blocks.ORES_IN_GROUND_STONE, Tags.Items.ORES_IN_GROUND_STONE);
    copy(
      Tags.Blocks.ORES_IN_GROUND_DEEPSLATE,
      Tags.Items.ORES_IN_GROUND_DEEPSLATE
    );
    copy(
      Tags.Blocks.ORES_IN_GROUND_NETHERRACK,
      Tags.Items.ORES_IN_GROUND_NETHERRACK
    );

    // 存储块：从方块标签复制并挂到 c:storage_blocks 父标签。
    // Storage blocks: copy from block tags and attach them to the c:storage_blocks parent tag.
    copy(ModBlockTags.STORAGE_BLOCKS_TIN, ModItemTags.STORAGE_BLOCKS_TIN);
    copy(ModBlockTags.STORAGE_BLOCKS_LEAD, ModItemTags.STORAGE_BLOCKS_LEAD);
    copy(
      ModBlockTags.STORAGE_BLOCKS_SILVER,
      ModItemTags.STORAGE_BLOCKS_SILVER
    );
    copy(
      ModBlockTags.STORAGE_BLOCKS_STEEL,
      ModItemTags.STORAGE_BLOCKS_STEEL
    );
    copy(
      ModBlockTags.STORAGE_BLOCKS_BRONZE,
      ModItemTags.STORAGE_BLOCKS_BRONZE
    );
    copy(
      ModBlockTags.STORAGE_BLOCKS_CORACONIC,
      ModItemTags.STORAGE_BLOCKS_CORACONIC
    );
    copy(
      ModBlockTags.STORAGE_BLOCKS_AVIRACONIC,
      ModItemTags.STORAGE_BLOCKS_AVIRACONIC
    );
    copy(
      ModBlockTags.STORAGE_BLOCKS_EMBERACONIC,
      ModItemTags.STORAGE_BLOCKS_EMBERACONIC
    );
    copy(
      ModBlockTags.STORAGE_BLOCKS_ASTRACONIC,
      ModItemTags.STORAGE_BLOCKS_ASTRACONIC
    );
    copy(
      ModBlockTags.STORAGE_BLOCKS_ROSE_GOLD,
      ModItemTags.STORAGE_BLOCKS_ROSE_GOLD
    );
    copy(
      ModBlockTags.STORAGE_BLOCKS_AMBER_GOLD,
      ModItemTags.STORAGE_BLOCKS_AMBER_GOLD
    );
    copy(
      ModBlockTags.STORAGE_BLOCKS_RAW_TIN,
      ModItemTags.STORAGE_BLOCKS_RAW_TIN
    );
    copy(
      ModBlockTags.STORAGE_BLOCKS_RAW_LEAD,
      ModItemTags.STORAGE_BLOCKS_RAW_LEAD
    );
    copy(
      ModBlockTags.STORAGE_BLOCKS_RAW_SILVER,
      ModItemTags.STORAGE_BLOCKS_RAW_SILVER
    );
    tag(Tags.Items.STORAGE_BLOCKS)
      .addTag(ModItemTags.STORAGE_BLOCKS_TIN)
      .addTag(ModItemTags.STORAGE_BLOCKS_LEAD)
      .addTag(ModItemTags.STORAGE_BLOCKS_SILVER)
      .addTag(ModItemTags.STORAGE_BLOCKS_STEEL)
      .addTag(ModItemTags.STORAGE_BLOCKS_BRONZE)
      .addTag(ModItemTags.STORAGE_BLOCKS_CORACONIC)
      .addTag(ModItemTags.STORAGE_BLOCKS_AVIRACONIC)
      .addTag(ModItemTags.STORAGE_BLOCKS_EMBERACONIC)
      .addTag(ModItemTags.STORAGE_BLOCKS_ASTRACONIC)
      .addTag(ModItemTags.STORAGE_BLOCKS_ROSE_GOLD)
      .addTag(ModItemTags.STORAGE_BLOCKS_AMBER_GOLD)
      .addTag(ModItemTags.STORAGE_BLOCKS_RAW_TIN)
      .addTag(ModItemTags.STORAGE_BLOCKS_RAW_LEAD)
      .addTag(ModItemTags.STORAGE_BLOCKS_RAW_SILVER);

    // 硅与晶圆：注册通用材料标签。
    // Silicon and wafers: register their common material tags.
    tag(ModItemTags.SILICON).add(ModItems.SILICON.get());
    tag(ModItemTags.WAFER)
      .add(ModItems.WAFER.get())
      .add(ModItems.CLEAR_WAFER.get());
    tag(ModItemTags.WAFERS)
      .add(ModItems.WAFER.get())
      .add(ModItems.CLEAR_WAFER.get());
    tag(ModItemTags.WAFER_BASIC).add(ModItems.WAFER.get());
    tag(ModItemTags.WAFER_CLEAR).add(ModItems.CLEAR_WAFER.get());

    // 元素：注册核龙元素与腾龙元素的通用标签。
    // Elements: register common tags for coraconic and aviraconic elements.
    tag(ModItemTags.ELEMENTS_CORACONIC).add(ModItems.CORACONIC_ELEMENT.get());
    tag(ModItemTags.ELEMENTS_AVIRACONIC).add(ModItems.AVIRACONIC_ELEMENT.get());
    tag(ModItemTags.ELEMENTS_EMBERACONIC).add(
      ModItems.EMBERACONIC_ELEMENT.get()
    );
    tag(ModItemTags.ELEMENTS_ASTRACONIC).add(
      ModItems.ASTRACONIC_ELEMENT.get()
    );

    // 晶体：注册核龙晶体与腾龙晶体的通用宝石标签，并挂到 c:gems 父标签。
    // Gems: register common gem tags for the coraconic and aviraconic crystals, and attach them to c:gems.
    tag(ModItemTags.GEMS_CORACONIC_DS).add(
      ModItems.CORACONIC_DIAMOND_STRUCTURED_CRYSTAL.get()
    );
    tag(ModItemTags.GEMS_AVIRACONIC_DS).add(
      ModItems.AVIRACONIC_DIAMOND_STRUCTURED_CRYSTAL.get()
    );
    tag(ModItemTags.GEMS_EMBERACONIC_DS).add(
      ModItems.EMBERACONIC_DIAMOND_STRUCTURED_CRYSTAL.get()
    );
    tag(ModItemTags.GEMS_ASTRACONIC_DS).add(
      ModItems.ASTRACONIC_DIAMOND_STRUCTURED_CRYSTAL.get()
    );
    tag(Tags.Items.GEMS)
      .addTag(ModItemTags.GEMS_CORACONIC_DS)
      .addTag(ModItemTags.GEMS_AVIRACONIC_DS)
      .addTag(ModItemTags.GEMS_EMBERACONIC_DS)
      .addTag(ModItemTags.GEMS_ASTRACONIC_DS);

    // 电路板：注册总标签、等级别名标签与兼容标签。
    // Circuits: register the parent tag, tier aliases, and compatibility tags.
    tag(ModItemTags.CIRCUITS_BASIC).add(
      ModItems.PRIMITIVE_COMPUTATION_CIRCUIT.get()
    );
    tag(ModItemTags.CIRCUITS_PRIMITIVE).add(
      ModItems.PRIMITIVE_COMPUTATION_CIRCUIT.get()
    );
    tag(ModItemTags.CIRCUITS_ADVANCED).add(
      ModItems.ENHANCED_COMPUTATION_CIRCUIT.get()
    );
    tag(ModItemTags.CIRCUITS_ENHANCED).add(
      ModItems.ENHANCED_COMPUTATION_CIRCUIT.get()
    );
    tag(ModItemTags.CIRCUITS_ELITE).add(
      ModItems.ASCENDANT_COMPUTATION_CIRCUIT.get()
    );
    tag(ModItemTags.CIRCUITS_ASCENDANT).add(
      ModItems.ASCENDANT_COMPUTATION_CIRCUIT.get()
    );
    tag(ModItemTags.CIRCUITS_ULTIMATE).add(
      ModItems.SUPERIOR_COMPUTATION_CIRCUIT.get()
    );
    tag(ModItemTags.CIRCUITS_SUPERIOR).add(
      ModItems.SUPERIOR_COMPUTATION_CIRCUIT.get()
    );
    tag(ModItemTags.CIRCUITS_BEYOND).add(
      ModItems.BEYOND_COMPUTATION_CIRCUIT.get()
    );
    tag(ModItemTags.CIRCUITS)
      .add(ModItems.PRIMITIVE_COMPUTATION_CIRCUIT.get())
      .add(ModItems.ENHANCED_COMPUTATION_CIRCUIT.get())
      .add(ModItems.ASCENDANT_COMPUTATION_CIRCUIT.get())
      .add(ModItems.SUPERIOR_COMPUTATION_CIRCUIT.get())
      .add(ModItems.BEYOND_COMPUTATION_CIRCUIT.get());

    // 工具：将锡、铅、核龙金属与腾龙金属四套工具挂到原版工具标签。
    // Tools: attach the tin, lead, coraconic, and aviraconic tool sets to vanilla tool tags.
    tag(ItemTags.SWORDS)
      .add(ModItems.TIN_SWORD.get())
      .add(ModItems.LEAD_SWORD.get())
      .add(ModItems.CORACONIC_SWORD.get())
      .add(ModItems.AVIRACONIC_SWORD.get());
    tag(ItemTags.PICKAXES)
      .add(ModItems.TIN_PICKAXE.get())
      .add(ModItems.LEAD_PICKAXE.get())
      .add(ModItems.CORACONIC_PICKAXE.get())
      .add(ModItems.AVIRACONIC_PICKAXE.get());
    tag(ItemTags.AXES)
      .add(ModItems.TIN_AXE.get())
      .add(ModItems.LEAD_AXE.get())
      .add(ModItems.CORACONIC_AXE.get())
      .add(ModItems.AVIRACONIC_AXE.get());
    tag(ItemTags.SHOVELS)
      .add(ModItems.TIN_SHOVEL.get())
      .add(ModItems.LEAD_SHOVEL.get())
      .add(ModItems.CORACONIC_SHOVEL.get())
      .add(ModItems.AVIRACONIC_SHOVEL.get());
    tag(ItemTags.HOES)
      .add(ModItems.TIN_HOE.get())
      .add(ModItems.LEAD_HOE.get())
      .add(ModItems.CORACONIC_HOE.get())
      .add(ModItems.AVIRACONIC_HOE.get());

    // NeoForge 通用工具子标签：剑与斧属于近战武器，镐属于采矿工具。
    // NeoForge common tool sub-tags: swords and axes are melee weapons, pickaxes are mining tools.
    tag(Tags.Items.MELEE_WEAPON_TOOLS)
      .add(ModItems.TIN_SWORD.get())
      .add(ModItems.LEAD_SWORD.get())
      .add(ModItems.CORACONIC_SWORD.get())
      .add(ModItems.AVIRACONIC_SWORD.get())
      .add(ModItems.TIN_AXE.get())
      .add(ModItems.LEAD_AXE.get())
      .add(ModItems.CORACONIC_AXE.get())
      .add(ModItems.AVIRACONIC_AXE.get());
    tag(Tags.Items.MINING_TOOL_TOOLS)
      .add(ModItems.TIN_PICKAXE.get())
      .add(ModItems.LEAD_PICKAXE.get())
      .add(ModItems.CORACONIC_PICKAXE.get())
      .add(ModItems.AVIRACONIC_PICKAXE.get());

    // 食物：将 HCV2 标记为可食用物品。
    // Foods: mark HCV2 as a food item.
    tag(Tags.Items.FOODS).add(ModItems.HCV2.get());

    // 花朵：使黄昏花可参与迷之炖菜合成与棕色哞菇交互。
    // Flowers: allow Dusk Flower in suspicious stew crafting and brown mooshroom feeding.
    tag(ItemTags.SMALL_FLOWERS).add(ModBlocks.DUSK_FLOWER.asItem());

    // 套件系统装备分类与兼容黑名单标签（预留空标签便于数据包扩展）
    tag(ModItemTags.SUITE_WEAPONS);
    tag(ModItemTags.SUITE_TOOLS);
    tag(ModItemTags.SUITE_ARMORS);
    tag(ModItemTags.SUITE_INCOMPATIBLE);

    // 套件增强模块分类标签：当前 5 类（15 个）模块均标识为工具/武器专属
    tag(ModItemTags.SUITE_MODULES_WEAPON_TOOL)
      .add(ModItems.DAMAGE_BOOST_MODULE_1.get())
      .add(ModItems.DAMAGE_BOOST_MODULE_2.get())
      .add(ModItems.DAMAGE_BOOST_MODULE_3.get())
      .add(ModItems.DAMAGE_BOOST_MODULE_4.get())
      .add(ModItems.DAMAGE_MULTIPLIER_MODULE_1.get())
      .add(ModItems.DAMAGE_MULTIPLIER_MODULE_2.get())
      .add(ModItems.DAMAGE_MULTIPLIER_MODULE_3.get())
      .add(ModItems.DAMAGE_MULTIPLIER_MODULE_4.get())
      .add(ModItems.MINING_SPEED_MODULE_1.get())
      .add(ModItems.MINING_SPEED_MODULE_2.get())
      .add(ModItems.MINING_SPEED_MODULE_3.get())
      .add(ModItems.ATTACK_SPEED_BOOST_MODULE_1.get())
      .add(ModItems.ATTACK_SPEED_BOOST_MODULE_2.get())
      .add(ModItems.ATTACK_SPEED_BOOST_MODULE_3.get())
      .add(ModItems.FORTUNE_LOOTING_MODULE_1.get())
      .add(ModItems.FORTUNE_LOOTING_MODULE_2.get())
      .add(ModItems.FORTUNE_LOOTING_MODULE_3.get())
      .add(ModItems.FORTUNE_LOOTING_MODULE_4.get())
      .add(ModItems.REACH_EXTENSION_MODULE_1.get())
      .add(ModItems.REACH_EXTENSION_MODULE_2.get())
      .add(ModItems.REACH_EXTENSION_MODULE_3.get())
      .add(ModItems.REACH_EXTENSION_MODULE_4.get())
      .add(ModItems.SILK_TOUCH_MODULE.get())
      .add(ModItems.ANTI_ADAPTATION_MODULE.get())
      .add(ModItems.UNIFORM_MINING_MODULE.get())
      .add(ModItems.SWEEPING_BOOST_MODULE_1.get())
      .add(ModItems.SWEEPING_BOOST_MODULE_2.get())
      .add(ModItems.SWEEPING_BOOST_MODULE_3.get());
    tag(ModItemTags.SUITE_MODULES_ARMOR)
      .add(ModItems.DAMAGE_REFLECTION_MODULE_1.get())
      .add(ModItems.DAMAGE_REFLECTION_MODULE_2.get())
      .add(ModItems.DAMAGE_REFLECTION_MODULE_3.get())
      .add(ModItems.EFFECT_FILTER_MODULE_1.get())
      .add(ModItems.EFFECT_FILTER_MODULE_2.get())
      .add(ModItems.EFFECT_FILTER_MODULE_3.get())
      .add(ModItems.HEALTH_BOOST_MODULE_1.get())
      .add(ModItems.HEALTH_BOOST_MODULE_2.get())
      .add(ModItems.HEALTH_BOOST_MODULE_3.get())
      .add(ModItems.HEALTH_BOOST_MODULE_4.get());
    tag(ModItemTags.SUITE_MODULES_HELMET);
    tag(ModItemTags.SUITE_MODULES_CHESTPLATE);
    tag(ModItemTags.SUITE_MODULES_LEGGINGS)
      .add(ModItems.KNOCKBACK_RESISTANCE_MODULE_1.get())
      .add(ModItems.KNOCKBACK_RESISTANCE_MODULE_2.get())
      .add(ModItems.KNOCKBACK_RESISTANCE_MODULE_3.get());
    tag(ModItemTags.SUITE_MODULES_BOOTS);
    tag(ModItemTags.SUITE_MODULES_UNIVERSAL)
      .add(ModItems.DURABILITY_MODULE_1.get())
      .add(ModItems.DURABILITY_MODULE_2.get())
      .add(ModItems.DURABILITY_MODULE_3.get());
    tag(ModItemTags.SUITE_MODULES)
      .addTag(ModItemTags.SUITE_MODULES_WEAPON_TOOL)
      .addTag(ModItemTags.SUITE_MODULES_ARMOR)
      .addTag(ModItemTags.SUITE_MODULES_HELMET)
      .addTag(ModItemTags.SUITE_MODULES_CHESTPLATE)
      .addTag(ModItemTags.SUITE_MODULES_LEGGINGS)
      .addTag(ModItemTags.SUITE_MODULES_BOOTS)
      .addTag(ModItemTags.SUITE_MODULES_UNIVERSAL);

    tag(ModItemTags.BUCKETS_DRAGON_BREATH).add(
      ModItems.DRAGON_BREATH_BUCKET.get()
    );
    tag(net.neoforged.neoforge.common.Tags.Items.BUCKETS).addTag(
      ModItemTags.BUCKETS_DRAGON_BREATH
    );

    // 原版盔甲纹饰可用材料标签（使锻造台接受核龙/腾龙/烬龙金属锭、龙息结晶与黄昏羽毛作为盔甲纹饰材料）
    tag(ItemTags.TRIM_MATERIALS)
      .add(ModItems.CORACONIC_METAL_INGOT.get())
      .add(ModItems.AVIRACONIC_METAL_INGOT.get())
      .add(ModItems.EMBERACONIC_METAL_INGOT.get())
      .add(ModItems.ASTRACONIC_METAL_INGOT.get())
      .add(ModItems.DRAGON_BREATH_CRYSTAL.get())
      .add(ModItems.PLUME_OF_DUSK.get());
  }
}
