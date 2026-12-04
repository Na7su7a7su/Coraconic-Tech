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
import aestastel.coraconic.common.tag.ModItemTags;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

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

    // 热力发电机 强化：初始热力发电机升级，搭配钢锭、琥珀金与强化核心组件。
    // Heat Generator Enhanced: upgrades Heat Generator Primitive with steel,
    // amber gold, enhanced computation circuit, coraconic core, and enhanced chip.
    ShapedRecipeBuilder.shaped(
      RecipeCategory.MISC,
      ModBlocks.HEAT_GENERATOR_ENHANCED,
      1
    )
      .define('S', ModItemTags.INGOTS_STEEL)
      .define('A', ModItemTags.INGOTS_AMBER_GOLD)
      .define('H', ModBlocks.HEAT_GENERATOR_PRIMITIVE)
      .define('C', ModItems.ENHANCED_COMPUTATION_CIRCUIT.get())
      .define('O', ModItems.CORACONIC_CORE.get())
      .define('E', ModItems.ENERGY_CENTER_CHIP_ENHANCED.get())
      .pattern("ACA")
      .pattern("SHS")
      .pattern("OEO")
      .unlockedBy(
        "has_heat_generator_primitive",
        has(ModBlocks.HEAT_GENERATOR_PRIMITIVE)
      )
      .save(recipeOutput);

    // 热力发电机 跃升：强化热力发电机升级，搭配玫瑰金、核龙金属与跃升核心组件。
    // Heat Generator Ascendant: upgrades Heat Generator Enhanced with rose gold,
    // coraconic metal, ascendant circuit, aviraconic core, and ascendant chip.
    ShapedRecipeBuilder.shaped(
      RecipeCategory.MISC,
      ModBlocks.HEAT_GENERATOR_ASCENDANT,
      1
    )
      .define('R', ModItemTags.INGOTS_ROSE_GOLD)
      .define('M', ModItemTags.INGOTS_CORACONIC)
      .define('H', ModBlocks.HEAT_GENERATOR_ENHANCED)
      .define('C', ModItems.ASCENDANT_COMPUTATION_CIRCUIT.get())
      .define('O', ModItems.AVIRACONIC_CORE.get())
      .define('E', ModItems.ENERGY_CENTER_CHIP_ASCENDANT.get())
      .pattern("RCR")
      .pattern("MHM")
      .pattern("OEO")
      .unlockedBy(
        "has_heat_generator_enhanced",
        has(ModBlocks.HEAT_GENERATOR_ENHANCED)
      )
      .save(recipeOutput);

    // 热力发电机 卓越：跃升热力发电机升级，搭配腾龙金属、烬龙金属与卓越核心组件。
    // Heat Generator Superior: upgrades Heat Generator Ascendant with aviraconic
    // metal, emberaconic metal, superior circuit, emberaconic core, and superior chip.
    ShapedRecipeBuilder.shaped(
      RecipeCategory.MISC,
      ModBlocks.HEAT_GENERATOR_SUPERIOR,
      1
    )
      .define('V', ModItemTags.INGOTS_AVIRACONIC)
      .define('B', ModItemTags.INGOTS_EMBERACONIC)
      .define('H', ModBlocks.HEAT_GENERATOR_ASCENDANT)
      .define('C', ModItems.SUPERIOR_COMPUTATION_CIRCUIT.get())
      .define('O', ModItems.EMBERACONIC_CORE.get())
      .define('E', ModItems.ENERGY_CENTER_CHIP_SUPERIOR.get())
      .pattern("BCB")
      .pattern("VHV")
      .pattern("OEO")
      .unlockedBy(
        "has_heat_generator_ascendant",
        has(ModBlocks.HEAT_GENERATOR_ASCENDANT)
      )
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

    // 器械组合仪 初始：铜锭、锡锭、合成器、铁锭、钢锭、常金属核心与
    // 能量中心芯片 初始。
    // Instrument Assembling Machine Primitive: copper, tin, a crafter, iron,
    // steel, a common metal core, and a Primitive Energy Center Chip.
    ShapedRecipeBuilder.shaped(
      RecipeCategory.MISC,
      ModBlocks.INSTRUMENT_ASSEMBLING_MACHINE_PRIMITIVE
    )
      .define('C', Items.COPPER_INGOT)
      .define('T', ModItemTags.INGOTS_TIN)
      .define('F', Blocks.CRAFTER)
      .define('I', Items.IRON_INGOT)
      .define('S', ModItemTags.INGOTS_STEEL)
      .define('O', ModItems.COMMONMETAL_CORE.get())
      .define('E', ModItems.ENERGY_CENTER_CHIP_PRIMITIVE.get())
      .pattern("CSC")
      .pattern("IFI")
      .pattern("ETO")
      .unlockedBy("has_tin_ingot", has(ModItemTags.INGOTS_TIN))
      .save(recipeOutput);

    // 电路蚀刻仪 初始：铜锭、锡锭、切石机、金锭、钢锭、常金属核心与
    // 能量中心芯片 初始。
    // Circuit Etching Machine Primitive: copper, tin, a stonecutter, gold,
    // steel, a common metal core, and a Primitive Energy Center Chip.
    ShapedRecipeBuilder.shaped(
      RecipeCategory.MISC,
      ModBlocks.CIRCUIT_ETCHING_MACHINE_PRIMITIVE
    )
      .define('C', Items.COPPER_INGOT)
      .define('T', ModItemTags.INGOTS_TIN)
      .define('F', Blocks.STONECUTTER)
      .define('G', Items.GOLD_INGOT)
      .define('S', ModItemTags.INGOTS_STEEL)
      .define('O', ModItems.COMMONMETAL_CORE.get())
      .define('E', ModItems.ENERGY_CENTER_CHIP_PRIMITIVE.get())
      .pattern("CSC")
      .pattern("GFG")
      .pattern("ETO")
      .unlockedBy("has_tin_ingot", has(ModItemTags.INGOTS_TIN))
      .save(recipeOutput);

    ShapedRecipeBuilder.shaped(
      RecipeCategory.MISC,
      ModBlocks.CRUSHING_MACHINE_PRIMITIVE
    )
      .define('C', Items.COPPER_INGOT)
      .define('T', ModItemTags.INGOTS_TIN)
      .define('F', Blocks.GRINDSTONE)
      .define('G', Items.IRON_INGOT)
      .define('S', ModItemTags.INGOTS_STEEL)
      .define('O', ModItems.COMMONMETAL_CORE.get())
      .define('E', ModItems.ENERGY_CENTER_CHIP_PRIMITIVE.get())
      .pattern("CSC")
      .pattern("GFG")
      .pattern("ETO")
      .unlockedBy("has_tin_ingot", has(ModItemTags.INGOTS_TIN))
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
  }
}
