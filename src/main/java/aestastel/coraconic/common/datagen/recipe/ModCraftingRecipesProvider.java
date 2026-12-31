/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.datagen.recipe;

import aestastel.coraconic.common.block.ModBlocks;
import aestastel.coraconic.common.item.ModItems;
import aestastel.coraconic.common.tag.ModBlockTags;
import aestastel.coraconic.common.tag.ModItemTags;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.Tags;

/**
 * 独立合成配方生成器：负责直接编写的物品、方块与机器合成配方。
 *
 * <p>Standalone crafting recipe provider for directly authored item, block,
 * and machine recipes.
 */
public class ModCraftingRecipesProvider extends RecipeProvider {

  public ModCraftingRecipesProvider(
    PackOutput output,
    CompletableFuture<HolderLookup.Provider> registries
  ) {
    super(output, registries);
  }

  @Override
  protected void buildRecipes(RecipeOutput recipeOutput) {
    // HCV2：九个附魔金苹果合成的有序配方。
    // HCV2: shaped recipe using nine enchanted golden apples.
    ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.HCV2.get())
      .define('#', Items.ENCHANTED_GOLDEN_APPLE)
      .define('S', ModBlocks.AVIRACONIC_METAL_BLOCK)
      .pattern("###")
      .pattern("#S#")
      .pattern("###")
      .unlockedBy(
        "has_enchanted_golden_apple",
        has(Items.ENCHANTED_GOLDEN_APPLE)
      )
      .save(recipeOutput);

    // 核龙金属核心：核龙锭、金锭、黑曜石与钻石合成两个。
    // Coraconic core: two cores from coraconic ingots, gold, obsidian, and diamonds.
    ShapedRecipeBuilder.shaped(
      RecipeCategory.MISC,
      ModItems.CORACONIC_CORE.get(),
      2
    )
      .define('C', ModItems.CORACONIC_METAL_INGOT.get())
      .define('G', Items.GOLD_INGOT)
      .define('O', Items.OBSIDIAN)
      .define('#', Items.DIAMOND)
      .pattern("CGO")
      .pattern("G#G")
      .pattern("OGC")
      .unlockedBy(
        "has_coraconic_metal_ingot",
        has(ModItems.CORACONIC_METAL_INGOT.get())
      )
      .save(recipeOutput);

    // 腾龙金属核心：腾龙锭、钻石、荧石粉与绿宝石合成两个。
    // Aviraconic core: two cores from aviraconic ingots, diamonds, glowstone dust, and emeralds.
    ShapedRecipeBuilder.shaped(
      RecipeCategory.MISC,
      ModItems.AVIRACONIC_CORE.get(),
      2
    )
      .define('C', ModItems.AVIRACONIC_METAL_INGOT.get())
      .define('G', Items.DIAMOND)
      .define('O', Items.GLOWSTONE_DUST)
      .define('#', Items.EMERALD)
      .pattern("CGO")
      .pattern("G#G")
      .pattern("OGC")
      .unlockedBy(
        "has_aviraconic_metal_ingot",
        has(ModItems.AVIRACONIC_METAL_INGOT.get())
      )
      .save(recipeOutput);

    // 烬龙核心：烬龙锭、琥珀金锭、红石与回响碎片合成两个。
    // Emberaconic core: two cores from emberaconic ingots, amber gold,
    // redstone, and echo shards.
    ShapedRecipeBuilder.shaped(
      RecipeCategory.MISC,
      ModItems.EMBERACONIC_CORE.get(),
      2
    )
      .define('C', ModItems.EMBERACONIC_METAL_INGOT.get())
      .define('G', ModItemTags.INGOTS_AMBER_GOLD)
      .define('O', Items.REDSTONE)
      .define('#', Items.ECHO_SHARD)
      .pattern("CGO")
      .pattern("G#G")
      .pattern("OGC")
      .unlockedBy(
        "has_emberaconic_metal_ingot",
        has(ModItems.EMBERACONIC_METAL_INGOT.get())
      )
      .save(recipeOutput);

    // 穹龙金属核心：穹龙金属锭、穹龙金刚晶体、中微子气凝胶与下界之星合成两个。
    // Astraconic core: two cores from astraconic ingots, astraconic diamond-structured crystals,
    // neutrino aerogel, and a nether star.
    ShapedRecipeBuilder.shaped(
      RecipeCategory.MISC,
      ModItems.ASTRACONIC_CORE.get(),
      2
    )
      .define('C', ModItems.ASTRACONIC_METAL_INGOT.get())
      .define('G', ModItems.ASTRACONIC_DIAMOND_STRUCTURED_CRYSTAL.get())
      .define('O', ModItems.NEUTRINO_AEROGEL.get())
      .define('#', Items.NETHER_STAR)
      .pattern("CGO")
      .pattern("G#G")
      .pattern("OGC")
      .unlockedBy(
        "has_astraconic_metal_ingot",
        has(ModItems.ASTRACONIC_METAL_INGOT.get())
      )
      .save(recipeOutput);

    // 常金属核心：铅锭、铁锭、红石、金锭与锡锭合成两个。
    // Common metal core: two cores from lead, iron, redstone, gold, and tin.
    ShapedRecipeBuilder.shaped(
      RecipeCategory.MISC,
      ModItems.COMMONMETAL_CORE.get(),
      2
    )
      .define('D', ModItemTags.INGOTS_LEAD)
      .define('G', Items.IRON_INGOT)
      .define('O', Items.REDSTONE)
      .define('#', Items.GOLD_INGOT)
      .define('C', ModItemTags.INGOTS_TIN)
      .pattern("DGO")
      .pattern("G#G")
      .pattern("OGC")
      .unlockedBy("has_tin_ingot", has(ModItems.TIN_INGOT.get()))
      .save(recipeOutput);

    // 核龙金属锭：两个金锭、锡锭、铅锭与四个核龙元素无序合成。
    // Coraconic ingot: shapeless recipe from gold, tin, lead, and four coraconic elements.
    ShapelessRecipeBuilder.shapeless(
      RecipeCategory.MISC,
      ModItems.CORACONIC_METAL_INGOT.get()
    )
      .requires(Items.GOLD_INGOT, 2)
      .requires(ModItemTags.INGOTS_TIN)
      .requires(ModItemTags.INGOTS_LEAD)
      .requires(ModItems.CORACONIC_ELEMENT.get(), 4)
      .unlockedBy(
        "has_coraconic_element",
        has(ModItems.CORACONIC_ELEMENT.get())
      )
      .save(recipeOutput);

    // 配置手柄：银锭、金锭与铁锭按固定图案合成。
    // Configurance Handle: shaped from silver ingots, gold, and iron.
    ShapedRecipeBuilder.shaped(
      RecipeCategory.TOOLS,
      ModItems.CONFIGURANCE_HANDLE.get(),
      1
    )
      .define('A', ModItemTags.INGOTS_SILVER)
      .define('U', Items.GOLD_INGOT)
      .define('F', Items.IRON_INGOT)
      .pattern(" UF")
      .pattern(" AU")
      .pattern("A  ")
      .unlockedBy("has_silver_ingot", has(ModItemTags.INGOTS_SILVER))
      .save(recipeOutput);

    // 能量中心芯片 初始：红石、金锭与铜锭合成两个。
    // Energy Center Chip Primitive: two chips from redstone, gold, and copper.
    ShapedRecipeBuilder.shaped(
      RecipeCategory.TOOLS,
      ModItems.ENERGY_CENTER_CHIP_PRIMITIVE.get(),
      2
    )
      .define('R', Items.REDSTONE)
      .define('A', Items.GOLD_INGOT)
      .define('C', Items.COPPER_INGOT)
      .pattern("CR ")
      .pattern("ARA")
      .pattern(" RC")
      .unlockedBy("has_redstone", has(Items.REDSTONE))
      .save(recipeOutput);

    // 热力发电机 初始：铜锭、铁锭、熔炉、红石与铁桶合成。
    // Heat Generator Primitive: copper, iron, a furnace, redstone, and a
    // bucket.
    ShapedRecipeBuilder.shaped(
      RecipeCategory.MISC,
      ModBlocks.HEAT_GENERATOR_PRIMITIVE,
      1
    )
      .define('C', Items.COPPER_INGOT)
      .define('I', Items.IRON_INGOT)
      .define('F', Blocks.FURNACE)
      .define('R', Items.REDSTONE)
      .define('B', Items.BUCKET)
      .pattern("CIC")
      .pattern("IFI")
      .pattern("RBR")
      .unlockedBy("has_furnace", has(Blocks.FURNACE))
      .save(recipeOutput);

    // 合金仪 初始：铜锭、锡锭、熔炉、铁锭、常金属核心与能量中心芯片 初始。
    // Alloying Machine Primitive: copper, tin, a furnace, iron, a common
    // metal core, and a Primitive Energy Center Chip.
    ShapedRecipeBuilder.shaped(
      RecipeCategory.MISC,
      ModBlocks.ALLOYING_MACHINE_PRIMITIVE,
      1
    )
      .define('C', Items.COPPER_INGOT)
      .define('T', ModItemTags.INGOTS_TIN)
      .define('F', Blocks.FURNACE)
      .define('I', Items.IRON_INGOT)
      .define('O', ModItems.COMMONMETAL_CORE.get())
      .define('E', ModItems.ENERGY_CENTER_CHIP_PRIMITIVE.get())
      .pattern("CIC")
      .pattern("IFI")
      .pattern("ETO")
      .unlockedBy("has_tin_ingot", has(ModItemTags.INGOTS_TIN))
      .save(recipeOutput);

    // 器械组合仪 初始：以钢制机壳为中心骨架，搭配合成器、铜/铁/锡锭、常金属核心与初始能量中心芯片。
    ShapedRecipeBuilder.shaped(
      RecipeCategory.MISC,
      ModBlocks.INSTRUMENT_ASSEMBLING_MACHINE_PRIMITIVE
    )
      .define('C', Items.COPPER_INGOT)
      .define('T', ModItemTags.INGOTS_TIN)
      .define('F', Blocks.CRAFTER)
      .define('I', Items.IRON_INGOT)
      .define('K', ModBlocks.STEEL_CASING.get())
      .define('O', ModItems.COMMONMETAL_CORE.get())
      .define('E', ModItems.ENERGY_CENTER_CHIP_PRIMITIVE.get())
      .pattern("CFC")
      .pattern("IKI")
      .pattern("ETO")
      .unlockedBy("has_steel_casing", has(ModBlocks.STEEL_CASING.get()))
      .save(recipeOutput);

    // 电路蚀刻仪 初始：以钢制机壳为中心骨架，搭配切石机、金锭、铜/锡锭、常金属核心与初始能量中心芯片。
    ShapedRecipeBuilder.shaped(
      RecipeCategory.MISC,
      ModBlocks.CIRCUIT_ETCHING_MACHINE_PRIMITIVE
    )
      .define('C', Items.COPPER_INGOT)
      .define('T', ModItemTags.INGOTS_TIN)
      .define('F', Blocks.STONECUTTER)
      .define('G', Items.GOLD_INGOT)
      .define('K', ModBlocks.STEEL_CASING.get())
      .define('O', ModItems.COMMONMETAL_CORE.get())
      .define('E', ModItems.ENERGY_CENTER_CHIP_PRIMITIVE.get())
      .pattern("CFC")
      .pattern("GKG")
      .pattern("ETO")
      .unlockedBy("has_steel_casing", has(ModBlocks.STEEL_CASING.get()))
      .save(recipeOutput);

    // 粉碎机 初始：以钢制机壳为中心骨架，搭配砂轮与铁锭。
    ShapedRecipeBuilder.shaped(
      RecipeCategory.MISC,
      ModBlocks.CRUSHING_MACHINE_PRIMITIVE
    )
      .define('C', Items.COPPER_INGOT)
      .define('T', ModItemTags.INGOTS_TIN)
      .define('F', Blocks.GRINDSTONE)
      .define('I', Items.IRON_INGOT)
      .define('K', ModBlocks.STEEL_CASING.get())
      .define('O', ModItems.COMMONMETAL_CORE.get())
      .define('E', ModItems.ENERGY_CENTER_CHIP_PRIMITIVE.get())
      .pattern("CFC")
      .pattern("IKI")
      .pattern("ETO")
      .unlockedBy("has_steel_casing", has(ModBlocks.STEEL_CASING.get()))
      .save(recipeOutput);

    // 萃取分离机 初始：以钢制机壳为中心骨架，搭配炼药锅与漏斗。
    ShapedRecipeBuilder.shaped(
      RecipeCategory.MISC,
      ModBlocks.EXTRACTION_SEPARATOR_PRIMITIVE
    )
      .define('C', Items.COPPER_INGOT)
      .define('T', ModItemTags.INGOTS_TIN)
      .define('F', Blocks.CAULDRON)
      .define('H', Blocks.HOPPER)
      .define('K', ModBlocks.STEEL_CASING.get())
      .define('O', ModItems.COMMONMETAL_CORE.get())
      .define('E', ModItems.ENERGY_CENTER_CHIP_PRIMITIVE.get())
      .pattern("CFC")
      .pattern("HKH")
      .pattern("ETO")
      .unlockedBy("has_steel_casing", has(ModBlocks.STEEL_CASING.get()))
      .save(recipeOutput);

    // 熔炼冶金炉 初始：以钢制机壳为中心骨架，搭配高炉与铁锭。
    ShapedRecipeBuilder.shaped(
      RecipeCategory.MISC,
      ModBlocks.SMELTING_METALLURGY_MACHINE_PRIMITIVE
    )
      .define('C', Items.COPPER_INGOT)
      .define('T', ModItemTags.INGOTS_TIN)
      .define('F', Blocks.BLAST_FURNACE)
      .define('I', Items.IRON_INGOT)
      .define('K', ModBlocks.STEEL_CASING.get())
      .define('O', ModItems.COMMONMETAL_CORE.get())
      .define('E', ModItems.ENERGY_CENTER_CHIP_PRIMITIVE.get())
      .pattern("CFC")
      .pattern("IKI")
      .pattern("ETO")
      .unlockedBy("has_steel_casing", has(ModBlocks.STEEL_CASING.get()))
      .save(recipeOutput);

    // 共振晶化仪 初始：以钢制机壳为中心骨架，搭配紫水晶块与银锭。
    ShapedRecipeBuilder.shaped(
      RecipeCategory.MISC,
      ModBlocks.RESONANCE_CRYSTALLIZING_MACHINE_PRIMITIVE
    )
      .define('C', Items.COPPER_INGOT)
      .define('T', ModItemTags.INGOTS_TIN)
      .define('F', Blocks.AMETHYST_BLOCK)
      .define('A', ModItemTags.INGOTS_SILVER)
      .define('K', ModBlocks.STEEL_CASING.get())
      .define('O', ModItems.COMMONMETAL_CORE.get())
      .define('E', ModItems.ENERGY_CENTER_CHIP_PRIMITIVE.get())
      .pattern("CFC")
      .pattern("AKA")
      .pattern("ETO")
      .unlockedBy("has_steel_casing", has(ModBlocks.STEEL_CASING.get()))
      .save(recipeOutput);

    // 流体结晶器 初始：以钢制机壳为中心骨架，搭配铁桶与玻璃。
    ShapedRecipeBuilder.shaped(
      RecipeCategory.MISC,
      ModBlocks.FLUID_CRYSTALLIZING_MACHINE_PRIMITIVE
    )
      .define('C', Items.COPPER_INGOT)
      .define('T', ModItemTags.INGOTS_TIN)
      .define('B', Items.BUCKET)
      .define('G', Tags.Items.GLASS_BLOCKS)
      .define('K', ModBlocks.STEEL_CASING.get())
      .define('O', ModItems.COMMONMETAL_CORE.get())
      .define('E', ModItems.ENERGY_CENTER_CHIP_PRIMITIVE.get())
      .pattern("CBC")
      .pattern("GKG")
      .pattern("ETO")
      .unlockedBy("has_steel_casing", has(ModBlocks.STEEL_CASING.get()))
      .save(recipeOutput);

    // 固体液化机 初始：以钢制机壳为中心骨架，搭配熔炉与铁桶。
    ShapedRecipeBuilder.shaped(
      RecipeCategory.MISC,
      ModBlocks.SOLID_LIQUEFIER_PRIMITIVE
    )
      .define('C', Items.COPPER_INGOT)
      .define('T', ModItemTags.INGOTS_TIN)
      .define('B', Items.BUCKET)
      .define('F', Blocks.FURNACE)
      .define('K', ModBlocks.STEEL_CASING.get())
      .define('O', ModItems.COMMONMETAL_CORE.get())
      .define('E', ModItems.ENERGY_CENTER_CHIP_PRIMITIVE.get())
      .pattern("CBC")
      .pattern("FKF")
      .pattern("ETO")
      .unlockedBy("has_steel_casing", has(ModBlocks.STEEL_CASING.get()))
      .save(recipeOutput);

    // 中微子俘获仪：搭配高能物质团、腾龙金属锭、玻璃、铁桶与跃升能量芯片合成
    ShapedRecipeBuilder.shaped(
      RecipeCategory.MISC,
      ModBlocks.NEUTRINO_CAPTURER
    )
      .define('A', ModItemTags.INGOTS_AVIRACONIC)
      .define('H', ModItems.HIGH_ENERGY_MATTER_CLUSTER.get())
      .define('G', Tags.Items.GLASS_BLOCKS)
      .define('B', Items.BUCKET)
      .define('K', ModBlocks.STEEL_CASING.get())
      .define('E', ModItems.ENERGY_CENTER_CHIP_ASCENDANT.get())
      .pattern("AHA")
      .pattern("GKG")
      .pattern("EBH")
      .unlockedBy(
        "has_high_energy_matter_cluster",
        has(ModItems.HIGH_ENERGY_MATTER_CLUSTER.get())
      )
      .save(recipeOutput);

    // 三个初始存储单元：统一以钢制机壳居中替换原 2× 钢锭。
    ShapedRecipeBuilder.shaped(
      RecipeCategory.MISC,
      ModBlocks.ITEM_STORAGE_UNIT_PRIMITIVE
    )
      .define('R', ModItemTags.INGOTS_ROSE_GOLD)
      .define('F', Blocks.CHEST)
      .define('T', ModItemTags.STORAGE_BLOCKS_TIN)
      .define('I', Items.IRON_INGOT)
      .define('K', ModBlocks.STEEL_CASING.get())
      .define('O', ModItems.COMMONMETAL_CORE.get())
      .pattern("RIR")
      .pattern("FKO")
      .pattern("ITI")
      .unlockedBy("has_steel_casing", has(ModBlocks.STEEL_CASING.get()))
      .save(recipeOutput);

    // 物品箱柜式存储单元 初始：以木桶与玻璃板替代箱子，面向单品大容量抽屉式存储。
    ShapedRecipeBuilder.shaped(
      RecipeCategory.MISC,
      ModBlocks.CABINET_ITEM_STORAGE_UNIT_PRIMITIVE
    )
      .define('R', ModItemTags.INGOTS_ROSE_GOLD)
      .define('B', Blocks.BARREL)
      .define('G', Tags.Items.GLASS_PANES)
      .define('I', Items.IRON_INGOT)
      .define('K', ModBlocks.STEEL_CASING.get())
      .define('O', ModItems.COMMONMETAL_CORE.get())
      .pattern("RGR")
      .pattern("BKO")
      .pattern("IBI")
      .unlockedBy("has_steel_casing", has(ModBlocks.STEEL_CASING.get()))
      .save(recipeOutput);

    ShapedRecipeBuilder.shaped(
      RecipeCategory.MISC,
      ModBlocks.FLUID_STORAGE_UNIT_PRIMITIVE
    )
      .define('R', ModItemTags.INGOTS_BRONZE)
      .define('F', Items.BUCKET)
      .define('T', ModItemTags.STORAGE_BLOCKS_TIN)
      .define('I', Items.IRON_INGOT)
      .define('K', ModBlocks.STEEL_CASING.get())
      .define('O', ModItems.COMMONMETAL_CORE.get())
      .pattern("RIR")
      .pattern("FKO")
      .pattern("ITI")
      .unlockedBy("has_steel_casing", has(ModBlocks.STEEL_CASING.get()))
      .save(recipeOutput);

    ShapedRecipeBuilder.shaped(
      RecipeCategory.MISC,
      ModBlocks.ENERGY_STORAGE_UNIT_PRIMITIVE
    )
      .define('R', ModItemTags.INGOTS_AMBER_GOLD)
      .define('F', ModItems.ENERGY_CENTER_CHIP_PRIMITIVE.get())
      .define('T', ModItemTags.STORAGE_BLOCKS_TIN)
      .define('I', Items.IRON_INGOT)
      .define('K', ModBlocks.STEEL_CASING.get())
      .define('O', ModItems.COMMONMETAL_CORE.get())
      .pattern("RIR")
      .pattern("FKO")
      .pattern("ITI")
      .unlockedBy("has_steel_casing", has(ModBlocks.STEEL_CASING.get()))
      .save(recipeOutput);
    // 腾龙金属锭：两个钻石、绿宝石、核龙锭与四个腾龙元素无序合成。
    // Aviraconic ingot: shapeless recipe from diamonds, emerald, coraconic ingot, and four aviraconic elements.
    ShapelessRecipeBuilder.shapeless(
      RecipeCategory.MISC,
      ModItems.AVIRACONIC_METAL_INGOT.get()
    )
      .requires(Items.DIAMOND, 2)
      .requires(Items.EMERALD)
      .requires(ModItems.CORACONIC_METAL_INGOT.get())
      .requires(ModItems.AVIRACONIC_ELEMENT.get(), 4)
      .unlockedBy(
        "has_aviraconic_element",
        has(ModItems.AVIRACONIC_ELEMENT.get())
      )
      .save(recipeOutput);

    // 烬龙金属锭：腾龙金属锭、金锭、下界合金锭与四个烬龙元素无序合成。
    // Emberaconic ingot: shapeless from an aviraconic ingot, gold, netherite,
    // and four emberaconic elements.
    ShapelessRecipeBuilder.shapeless(
      RecipeCategory.MISC,
      ModItems.EMBERACONIC_METAL_INGOT.get()
    )
      .requires(ModItems.AVIRACONIC_METAL_INGOT.get(), 1)
      .requires(Items.GOLD_INGOT)
      .requires(Items.NETHERITE_INGOT)
      .requires(ModItems.EMBERACONIC_ELEMENT.get(), 4)
      .unlockedBy(
        "has_emberaconic_element",
        has(ModItems.EMBERACONIC_ELEMENT.get())
      )
      .save(recipeOutput);

    // 晶圆：两个硅无序合成四个。
    // Wafer: four wafers from two silicon.
    ShapelessRecipeBuilder.shapeless(
      RecipeCategory.MISC,
      ModItems.WAFER.get(),
      4
    )
      .requires(ModItemTags.SILICON)
      .requires(ModItemTags.SILICON)
      .unlockedBy("has_silicon", has(ModItemTags.SILICON))
      .save(recipeOutput);

    // 钢制机壳：5 个钢锭按 X 形交叉合成 1 个。
    // Steel casing: 5 steel ingots in an X-cross pattern yield 1 steel casing.
    ShapedRecipeBuilder.shaped(
      RecipeCategory.MISC,
      ModBlocks.STEEL_CASING.get(),
      1
    )
      .define('S', ModItemTags.INGOTS_STEEL)
      .pattern("S S")
      .pattern(" S ")
      .pattern("S S")
      .unlockedBy("has_steel_ingot", has(ModItemTags.INGOTS_STEEL))
      .save(recipeOutput);
  }
}
