/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.tag;

import aestastel.coraconic.CoraconicTech;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

/**
 * 物品标签键：集中声明本模组使用的物品标签。
 *
 * <p>Item tag keys: centralizes the item tags used by this mod.
 */
public class ModItemTags {

  public static final TagKey<Item> INGOTS_TIN = commonTag("ingots/tin");
  public static final TagKey<Item> INGOTS_LEAD = commonTag("ingots/lead");
  public static final TagKey<Item> INGOTS_SILVER = commonTag("ingots/silver");
  public static final TagKey<Item> INGOTS_STEEL = commonTag("ingots/steel");
  public static final TagKey<Item> INGOTS_BRONZE = commonTag("ingots/bronze");
  public static final TagKey<Item> INGOTS_ZINC = commonTag("ingots/zinc");
  public static final TagKey<Item> INGOTS_BRASS = commonTag("ingots/brass");
  public static final TagKey<Item> INGOTS_CORACONIC = commonTag(
    "ingots/coraconic"
  );
  public static final TagKey<Item> INGOTS_AVIRACONIC = commonTag(
    "ingots/aviraconic"
  );
  public static final TagKey<Item> INGOTS_EMBERACONIC = commonTag(
    "ingots/emberaconic"
  );
  public static final TagKey<Item> INGOTS_ASTRACONIC = commonTag(
    "ingots/astraconic"
  );
  public static final TagKey<Item> INGOTS_ROSE_GOLD = commonTag(
    "ingots/rose_gold"
  );
  public static final TagKey<Item> INGOTS_AMBER_GOLD = commonTag(
    "ingots/amber_gold"
  );

  public static final TagKey<Item> NUGGETS_TIN = commonTag("nuggets/tin");
  public static final TagKey<Item> NUGGETS_LEAD = commonTag("nuggets/lead");
  public static final TagKey<Item> NUGGETS_SILVER = commonTag("nuggets/silver");
  public static final TagKey<Item> NUGGETS_STEEL = commonTag("nuggets/steel");
  public static final TagKey<Item> NUGGETS_BRONZE = commonTag("nuggets/bronze");
  public static final TagKey<Item> NUGGETS_CORACONIC = commonTag(
    "nuggets/coraconic"
  );
  public static final TagKey<Item> NUGGETS_AVIRACONIC = commonTag(
    "nuggets/aviraconic"
  );
  public static final TagKey<Item> NUGGETS_EMBERACONIC = commonTag(
    "nuggets/emberaconic"
  );
  public static final TagKey<Item> NUGGETS_ASTRACONIC = commonTag(
    "nuggets/astraconic"
  );
  public static final TagKey<Item> NUGGETS_ROSE_GOLD = commonTag(
    "nuggets/rose_gold"
  );
  public static final TagKey<Item> NUGGETS_AMBER_GOLD = commonTag(
    "nuggets/amber_gold"
  );

  public static final TagKey<Item> DUSTS_TIN = commonTag("dusts/tin");
  public static final TagKey<Item> DUSTS_LEAD = commonTag("dusts/lead");
  public static final TagKey<Item> DUSTS_SILVER = commonTag("dusts/silver");
  public static final TagKey<Item> DUSTS_IRON = commonTag("dusts/iron");
  public static final TagKey<Item> DUSTS_COPPER = commonTag("dusts/copper");
  public static final TagKey<Item> DUSTS_GOLD = commonTag("dusts/gold");
  public static final TagKey<Item> DUSTS_AMBER_GOLD = commonTag(
    "dusts/amber_gold"
  );
  public static final TagKey<Item> DUSTS_ROSE_GOLD = commonTag(
    "dusts/rose_gold"
  );
  public static final TagKey<Item> DUSTS_STEEL = commonTag("dusts/steel");
  public static final TagKey<Item> DUSTS_BRONZE = commonTag("dusts/bronze");
  public static final TagKey<Item> DUSTS_CORACONIC = commonTag(
    "dusts/coraconic"
  );
  public static final TagKey<Item> DUSTS_AVIRACONIC = commonTag(
    "dusts/aviraconic"
  );
  public static final TagKey<Item> DUSTS_EMBERACONIC = commonTag(
    "dusts/emberaconic"
  );
  public static final TagKey<Item> DUSTS_QUARTZ = commonTag("dusts/quartz");
  public static final TagKey<Item> ENRICHED_ORES = commonTag("enriched_ores");
  public static final TagKey<Item> ENRICHED_ORES_GOLD = commonTag(
    "enriched_ores/gold"
  );
  public static final TagKey<Item> ENRICHED_ORES_IRON = commonTag(
    "enriched_ores/iron"
  );
  public static final TagKey<Item> ENRICHED_ORES_COPPER = commonTag(
    "enriched_ores/copper"
  );
  public static final TagKey<Item> ENRICHED_ORES_TIN = commonTag(
    "enriched_ores/tin"
  );
  public static final TagKey<Item> ENRICHED_ORES_LEAD = commonTag(
    "enriched_ores/lead"
  );
  public static final TagKey<Item> ENRICHED_ORES_SILVER = commonTag(
    "enriched_ores/silver"
  );
  public static final TagKey<Item> ENRICHED_ORES_OSMIUM = commonTag(
    "enriched_ores/osmium"
  );
  public static final TagKey<Item> ENRICHED_ORES_URANIUM = commonTag(
    "enriched_ores/uranium"
  );

  public static final TagKey<Item> RAW_MATERIALS_TIN = commonTag(
    "raw_materials/tin"
  );
  public static final TagKey<Item> RAW_MATERIALS_LEAD = commonTag(
    "raw_materials/lead"
  );
  public static final TagKey<Item> RAW_MATERIALS_SILVER = commonTag(
    "raw_materials/silver"
  );

  public static final TagKey<Item> ORES_TIN = commonTag("ores/tin");
  public static final TagKey<Item> ORES_LEAD = commonTag("ores/lead");
  public static final TagKey<Item> ORES_SILVER = commonTag("ores/silver");
  public static final TagKey<Item> ORES_DUSK = commonTag("ores/dusk");

  public static final TagKey<Item> STORAGE_BLOCKS_TIN = commonTag(
    "storage_blocks/tin"
  );
  public static final TagKey<Item> STORAGE_BLOCKS_LEAD = commonTag(
    "storage_blocks/lead"
  );
  public static final TagKey<Item> STORAGE_BLOCKS_SILVER = commonTag(
    "storage_blocks/silver"
  );
  public static final TagKey<Item> STORAGE_BLOCKS_STEEL = commonTag(
    "storage_blocks/steel"
  );
  public static final TagKey<Item> STORAGE_BLOCKS_BRONZE = commonTag(
    "storage_blocks/bronze"
  );
  public static final TagKey<Item> STORAGE_BLOCKS_CORACONIC = commonTag(
    "storage_blocks/coraconic"
  );
  public static final TagKey<Item> STORAGE_BLOCKS_AVIRACONIC = commonTag(
    "storage_blocks/aviraconic"
  );
  public static final TagKey<Item> STORAGE_BLOCKS_EMBERACONIC = commonTag(
    "storage_blocks/emberaconic"
  );
  public static final TagKey<Item> STORAGE_BLOCKS_ASTRACONIC = commonTag(
    "storage_blocks/astraconic"
  );
  public static final TagKey<Item> STORAGE_BLOCKS_ROSE_GOLD = commonTag(
    "storage_blocks/rose_gold"
  );
  public static final TagKey<Item> STORAGE_BLOCKS_AMBER_GOLD = commonTag(
    "storage_blocks/amber_gold"
  );
  public static final TagKey<Item> STORAGE_BLOCKS_RAW_TIN = commonTag(
    "storage_blocks/raw_tin"
  );
  public static final TagKey<Item> STORAGE_BLOCKS_RAW_LEAD = commonTag(
    "storage_blocks/raw_lead"
  );
  public static final TagKey<Item> STORAGE_BLOCKS_RAW_SILVER = commonTag(
    "storage_blocks/raw_silver"
  );
  public static final TagKey<Item> SILICON = commonTag("silicon");
  public static final TagKey<Item> WAFER = commonTag("wafer");
  public static final TagKey<Item> WAFERS = commonTag("wafers");
  public static final TagKey<Item> WAFER_BASIC = commonTag("wafer/basic");
  public static final TagKey<Item> WAFER_CLEAR = commonTag("wafer/clear");

  public static final TagKey<Item> ELEMENTS_CORACONIC = commonTag(
    "elements/coraconic"
  );
  public static final TagKey<Item> ELEMENTS_AVIRACONIC = commonTag(
    "elements/aviraconic"
  );
  public static final TagKey<Item> ELEMENTS_EMBERACONIC = commonTag(
    "elements/emberaconic"
  );
  public static final TagKey<Item> ELEMENTS_ASTRACONIC = commonTag(
    "elements/astraconic"
  );

  public static final TagKey<Item> GEMS_CORACONIC_DS = commonTag(
    "gems/coraconic-diamond-structured"
  );
  public static final TagKey<Item> GEMS_AVIRACONIC_DS = commonTag(
    "gems/aviraconic-diamond-structured"
  );
  public static final TagKey<Item> GEMS_EMBERACONIC_DS = commonTag(
    "gems/emberaconic-diamond-structured"
  );
  public static final TagKey<Item> GEMS_ASTRACONIC_DS = commonTag(
    "gems/astraconic-diamond-structured"
  );

  public static final TagKey<Item> CIRCUITS = commonTag("circuits");
  public static final TagKey<Item> CIRCUITS_BASIC = commonTag(
    "circuits/basic"
  );
  public static final TagKey<Item> CIRCUITS_PRIMITIVE = commonTag(
    "circuits/primitive"
  );
  public static final TagKey<Item> CIRCUITS_ADVANCED = commonTag(
    "circuits/advanced"
  );
  public static final TagKey<Item> CIRCUITS_ENHANCED = commonTag(
    "circuits/enhanced"
  );
  public static final TagKey<Item> CIRCUITS_ELITE = commonTag(
    "circuits/elite"
  );
  public static final TagKey<Item> CIRCUITS_ASCENDANT = commonTag(
    "circuits/ascendant"
  );
  public static final TagKey<Item> CIRCUITS_ULTIMATE = commonTag(
    "circuits/ultimate"
  );
  public static final TagKey<Item> CIRCUITS_SUPERIOR = commonTag(
    "circuits/superior"
  );
  public static final TagKey<Item> CIRCUITS_BEYOND = commonTag(
    "circuits/beyond"
  );

  // 套件系统装备分类与兼容黑名单标签
  public static final TagKey<Item> SUITE_WEAPONS = create("suite_weapons");
  public static final TagKey<Item> SUITE_TOOLS = create("suite_tools");
  public static final TagKey<Item> SUITE_ARMORS = create("suite_armors");
  public static final TagKey<Item> SUITE_INCOMPATIBLE = create(
    "suite_incompatible"
  );

  // 套件增强模块分类标签
  public static final TagKey<Item> SUITE_MODULES = create("suite_modules");
  public static final TagKey<Item> SUITE_MODULES_WEAPON_TOOL = create(
    "suite_modules/weapon_tool"
  );
  public static final TagKey<Item> SUITE_MODULES_ARMOR = create(
    "suite_modules/armor"
  );
  public static final TagKey<Item> SUITE_MODULES_HELMET = create(
    "suite_modules/helmet"
  );
  public static final TagKey<Item> SUITE_MODULES_CHESTPLATE = create(
    "suite_modules/chestplate"
  );
  public static final TagKey<Item> SUITE_MODULES_LEGGINGS = create(
    "suite_modules/leggings"
  );
  public static final TagKey<Item> SUITE_MODULES_BOOTS = create(
    "suite_modules/boots"
  );
  public static final TagKey<Item> SUITE_MODULES_UNIVERSAL = create(
    "suite_modules/universal"
  );

  public static final TagKey<Item> BUCKETS_DRAGON_BREATH = commonTag(
    "buckets/dragon_breath"
  );

  private ModItemTags() {}

  private static TagKey<Item> commonTag(String path) {
    return ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", path));
  }

  public static TagKey<Item> create(String name) {
    return TagKey.create(
      Registries.ITEM,
      ResourceLocation.fromNamespaceAndPath(CoraconicTech.MODID, name)
    );
  }

  public static TagKey<Item> create(ResourceLocation name) {
    return TagKey.create(Registries.ITEM, name);
  }
}
