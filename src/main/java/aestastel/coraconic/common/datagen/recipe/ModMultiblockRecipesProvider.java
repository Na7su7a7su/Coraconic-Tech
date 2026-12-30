/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.datagen.recipe;

import aestastel.coraconic.CoraconicTech;
import aestastel.coraconic.common.block.ModBlocks;
import aestastel.coraconic.common.item.ModItems;
import aestastel.coraconic.common.recipe.InstrumentAssemblingIngredient;
import aestastel.coraconic.common.recipe.InstrumentAssemblingRecipe;
import aestastel.coraconic.common.tag.ModItemTags;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Blocks;

/**
 * 多方块结构方块配方生成器：覆盖通用多方块结构端口（5 个）及虚空提矿机四阶框架、四阶主核与五类通用功能模块（13 个）。
 *
 * <p>Multiblock structure recipe provider covering universal multiblock ports
 * and Void Extractor frames, cores, and functional modules.
 */
public class ModMultiblockRecipesProvider extends RecipeProvider {

  public ModMultiblockRecipesProvider(
    PackOutput output,
    CompletableFuture<HolderLookup.Provider> registries
  ) {
    super(output, registries);
  }

  @Override
  protected void buildRecipes(RecipeOutput recipeOutput) {
    buildPortRecipes(recipeOutput);
    buildVoidExtractorFrameRecipes(recipeOutput);
    buildVoidExtractorCoreRecipes(recipeOutput);
    buildVoidExtractorModuleRecipes(recipeOutput);
    buildResonanceReactorRecipes(recipeOutput);
  }

  private void buildPortRecipes(RecipeOutput recipeOutput) {
    ShapedRecipeBuilder.shaped(
      RecipeCategory.MISC,
      ModBlocks.MULTIBLOCK_BLANK_PORT.get(),
      2
    )
      .define('S', ModItemTags.INGOTS_STEEL)
      .define('I', Items.IRON_INGOT)
      .define('K', ModBlocks.STEEL_CASING.get())
      .define('C', ModItems.COMMONMETAL_CORE.get())
      .pattern("SIS")
      .pattern("IKI")
      .pattern("SCS")
      .unlockedBy("has_steel_casing", has(ModBlocks.STEEL_CASING.get()))
      .save(recipeOutput);

    ShapelessRecipeBuilder.shapeless(
      RecipeCategory.MISC,
      ModBlocks.MULTIBLOCK_ENERGY_INPUT_PORT.get()
    )
      .requires(ModBlocks.MULTIBLOCK_BLANK_PORT.get())
      .requires(ModItems.ENERGY_CENTER_CHIP_PRIMITIVE.get())
      .requires(Blocks.HOPPER)
      .requires(Items.REDSTONE)
      .unlockedBy("has_blank_port", has(ModBlocks.MULTIBLOCK_BLANK_PORT.get()))
      .save(recipeOutput);

    ShapelessRecipeBuilder.shapeless(
      RecipeCategory.MISC,
      ModBlocks.MULTIBLOCK_ENERGY_OUTPUT_PORT.get()
    )
      .requires(ModBlocks.MULTIBLOCK_BLANK_PORT.get())
      .requires(ModItems.ENERGY_CENTER_CHIP_PRIMITIVE.get())
      .requires(Blocks.DISPENSER)
      .requires(Items.REDSTONE)
      .unlockedBy("has_blank_port", has(ModBlocks.MULTIBLOCK_BLANK_PORT.get()))
      .save(recipeOutput);

    ShapelessRecipeBuilder.shapeless(
      RecipeCategory.MISC,
      ModBlocks.MULTIBLOCK_ITEM_INPUT_PORT.get()
    )
      .requires(ModBlocks.MULTIBLOCK_BLANK_PORT.get())
      .requires(Blocks.CHEST)
      .requires(Blocks.HOPPER)
      .unlockedBy("has_blank_port", has(ModBlocks.MULTIBLOCK_BLANK_PORT.get()))
      .save(recipeOutput);

    ShapelessRecipeBuilder.shapeless(
      RecipeCategory.MISC,
      ModBlocks.MULTIBLOCK_ITEM_OUTPUT_PORT.get()
    )
      .requires(ModBlocks.MULTIBLOCK_BLANK_PORT.get())
      .requires(Blocks.CHEST)
      .requires(Blocks.DROPPER)
      .unlockedBy("has_blank_port", has(ModBlocks.MULTIBLOCK_BLANK_PORT.get()))
      .save(recipeOutput);

    ShapelessRecipeBuilder.shapeless(
      RecipeCategory.MISC,
      ModBlocks.MULTIBLOCK_FLUID_INPUT_PORT.get()
    )
      .requires(ModBlocks.MULTIBLOCK_BLANK_PORT.get())
      .requires(Items.BUCKET)
      .requires(Blocks.GLASS_PANE)
      .unlockedBy("has_blank_port", has(ModBlocks.MULTIBLOCK_BLANK_PORT.get()))
      .save(recipeOutput);

    ShapelessRecipeBuilder.shapeless(
      RecipeCategory.MISC,
      ModBlocks.MULTIBLOCK_FLUID_OUTPUT_PORT.get()
    )
      .requires(ModBlocks.MULTIBLOCK_BLANK_PORT.get())
      .requires(Items.BUCKET)
      .requires(Blocks.DISPENSER)
      .unlockedBy("has_blank_port", has(ModBlocks.MULTIBLOCK_BLANK_PORT.get()))
      .save(recipeOutput);

    // 输入/输出仓无序互转
    ShapelessRecipeBuilder.shapeless(
      RecipeCategory.MISC,
      ModBlocks.MULTIBLOCK_ENERGY_INPUT_PORT.get()
    )
      .requires(ModBlocks.MULTIBLOCK_ENERGY_OUTPUT_PORT.get())
      .unlockedBy(
        "has_energy_output_port",
        has(ModBlocks.MULTIBLOCK_ENERGY_OUTPUT_PORT.get())
      )
      .save(
        recipeOutput,
        ResourceLocation.fromNamespaceAndPath(
          CoraconicTech.MODID,
          "multiblock_energy_input_port_from_output"
        )
      );

    ShapelessRecipeBuilder.shapeless(
      RecipeCategory.MISC,
      ModBlocks.MULTIBLOCK_ENERGY_OUTPUT_PORT.get()
    )
      .requires(ModBlocks.MULTIBLOCK_ENERGY_INPUT_PORT.get())
      .unlockedBy(
        "has_energy_input_port",
        has(ModBlocks.MULTIBLOCK_ENERGY_INPUT_PORT.get())
      )
      .save(
        recipeOutput,
        ResourceLocation.fromNamespaceAndPath(
          CoraconicTech.MODID,
          "multiblock_energy_output_port_from_input"
        )
      );

    ShapelessRecipeBuilder.shapeless(
      RecipeCategory.MISC,
      ModBlocks.MULTIBLOCK_ITEM_INPUT_PORT.get()
    )
      .requires(ModBlocks.MULTIBLOCK_ITEM_OUTPUT_PORT.get())
      .unlockedBy(
        "has_item_output_port",
        has(ModBlocks.MULTIBLOCK_ITEM_OUTPUT_PORT.get())
      )
      .save(
        recipeOutput,
        ResourceLocation.fromNamespaceAndPath(
          CoraconicTech.MODID,
          "multiblock_item_input_port_from_output"
        )
      );

    ShapelessRecipeBuilder.shapeless(
      RecipeCategory.MISC,
      ModBlocks.MULTIBLOCK_ITEM_OUTPUT_PORT.get()
    )
      .requires(ModBlocks.MULTIBLOCK_ITEM_INPUT_PORT.get())
      .unlockedBy(
        "has_item_input_port",
        has(ModBlocks.MULTIBLOCK_ITEM_INPUT_PORT.get())
      )
      .save(
        recipeOutput,
        ResourceLocation.fromNamespaceAndPath(
          CoraconicTech.MODID,
          "multiblock_item_output_port_from_input"
        )
      );

    ShapelessRecipeBuilder.shapeless(
      RecipeCategory.MISC,
      ModBlocks.MULTIBLOCK_FLUID_INPUT_PORT.get()
    )
      .requires(ModBlocks.MULTIBLOCK_FLUID_OUTPUT_PORT.get())
      .unlockedBy(
        "has_fluid_output_port",
        has(ModBlocks.MULTIBLOCK_FLUID_OUTPUT_PORT.get())
      )
      .save(
        recipeOutput,
        ResourceLocation.fromNamespaceAndPath(
          CoraconicTech.MODID,
          "multiblock_fluid_input_port_from_output"
        )
      );

    ShapelessRecipeBuilder.shapeless(
      RecipeCategory.MISC,
      ModBlocks.MULTIBLOCK_FLUID_OUTPUT_PORT.get()
    )
      .requires(ModBlocks.MULTIBLOCK_FLUID_INPUT_PORT.get())
      .unlockedBy(
        "has_fluid_input_port",
        has(ModBlocks.MULTIBLOCK_FLUID_INPUT_PORT.get())
      )
      .save(
        recipeOutput,
        ResourceLocation.fromNamespaceAndPath(
          CoraconicTech.MODID,
          "multiblock_fluid_output_port_from_input"
        )
      );
  }

  private void buildVoidExtractorFrameRecipes(RecipeOutput recipeOutput) {
    ShapedRecipeBuilder.shaped(
      RecipeCategory.MISC,
      ModBlocks.VOID_EXTRACTOR_FRAME_PRIMITIVE.get(),
      4
    )
      .define('S', ModItemTags.INGOTS_STEEL)
      .define('O', Blocks.OBSIDIAN)
      .define('K', ModBlocks.STEEL_CASING.get())
      .pattern("SOS")
      .pattern("OKO")
      .pattern("SOS")
      .unlockedBy("has_steel_casing", has(ModBlocks.STEEL_CASING.get()))
      .save(recipeOutput);

    registerAssembling(
      recipeOutput,
      "void_extractor_frame_enhanced",
      List.of(
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModBlocks.VOID_EXTRACTOR_FRAME_PRIMITIVE.get()),
          4
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItemTags.INGOTS_CORACONIC),
          4
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItems.CORACONIC_CORE.get()),
          1
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItemTags.CIRCUITS_ADVANCED),
          2
        ),
        new InstrumentAssemblingIngredient(Ingredient.of(Blocks.OBSIDIAN), 4)
      ),
      new ItemStack(ModBlocks.VOID_EXTRACTOR_FRAME_ENHANCED.get(), 4),
      2_560,
      60
    );

    registerAssembling(
      recipeOutput,
      "void_extractor_frame_ascendant",
      List.of(
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModBlocks.VOID_EXTRACTOR_FRAME_ENHANCED.get()),
          4
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItemTags.INGOTS_AVIRACONIC),
          4
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItems.AVIRACONIC_CORE.get()),
          1
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItemTags.CIRCUITS_ELITE),
          2
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(Blocks.PURPUR_BLOCK),
          4
        )
      ),
      new ItemStack(ModBlocks.VOID_EXTRACTOR_FRAME_ASCENDANT.get(), 4),
      10_240,
      80
    );

    registerAssembling(
      recipeOutput,
      "void_extractor_frame_superior",
      List.of(
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModBlocks.VOID_EXTRACTOR_FRAME_ASCENDANT.get()),
          4
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItemTags.INGOTS_EMBERACONIC),
          4
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItems.EMBERACONIC_CORE.get()),
          1
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItemTags.CIRCUITS_ULTIMATE),
          2
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(Blocks.CRYING_OBSIDIAN),
          4
        )
      ),
      new ItemStack(ModBlocks.VOID_EXTRACTOR_FRAME_SUPERIOR.get(), 4),
      40_960,
      100
    );
  }

  private void buildVoidExtractorCoreRecipes(RecipeOutput recipeOutput) {
    registerAssembling(
      recipeOutput,
      "void_extractor_core_primitive",
      List.of(
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItems.CORACONIC_CORE.get()),
          1
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModBlocks.VOID_EXTRACTOR_FRAME_PRIMITIVE.get()),
          4
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItems.GEOLOGICAL_SCANNER_ARRAY.get()),
          1
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItemTags.CIRCUITS_ADVANCED),
          2
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItemTags.GEMS_CORACONIC_DS),
          2
        )
      ),
      new ItemStack(ModBlocks.VOID_EXTRACTOR_CORE_PRIMITIVE.get(), 1),
      20_480,
      100
    );

    registerAssembling(
      recipeOutput,
      "void_extractor_core_enhanced",
      List.of(
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModBlocks.VOID_EXTRACTOR_CORE_PRIMITIVE.get()),
          1
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItems.AVIRACONIC_CORE.get()),
          1
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModBlocks.VOID_EXTRACTOR_FRAME_ENHANCED.get()),
          4
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItemTags.CIRCUITS_ELITE),
          2
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItemTags.GEMS_AVIRACONIC_DS),
          2
        )
      ),
      new ItemStack(ModBlocks.VOID_EXTRACTOR_CORE_ENHANCED.get(), 1),
      40_960,
      120
    );

    registerAssembling(
      recipeOutput,
      "void_extractor_core_ascendant",
      List.of(
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModBlocks.VOID_EXTRACTOR_CORE_ENHANCED.get()),
          1
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItems.EMBERACONIC_CORE.get()),
          1
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModBlocks.VOID_EXTRACTOR_FRAME_ASCENDANT.get()),
          4
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItemTags.CIRCUITS_ULTIMATE),
          2
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItemTags.GEMS_EMBERACONIC_DS),
          2
        )
      ),
      new ItemStack(ModBlocks.VOID_EXTRACTOR_CORE_ASCENDANT.get(), 1),
      163_840,
      160
    );

    registerAssembling(
      recipeOutput,
      "void_extractor_core_superior",
      List.of(
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModBlocks.VOID_EXTRACTOR_CORE_ASCENDANT.get()),
          1
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItems.EMBERACONIC_CORE.get()),
          2
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModBlocks.VOID_EXTRACTOR_FRAME_SUPERIOR.get()),
          4
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItemTags.CIRCUITS_ULTIMATE),
          4
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(Items.NETHER_STAR),
          1
        )
      ),
      new ItemStack(ModBlocks.VOID_EXTRACTOR_CORE_SUPERIOR.get(), 1),
      327_680,
      200
    );
  }

  private void buildVoidExtractorModuleRecipes(RecipeOutput recipeOutput) {
    registerAssembling(
      recipeOutput,
      "void_extractor_speed_module",
      List.of(
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModBlocks.VOID_EXTRACTOR_FRAME_PRIMITIVE.get()),
          1
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItemTags.CIRCUITS_ADVANCED),
          2
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItemTags.INGOTS_CORACONIC),
          4
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(Blocks.REDSTONE_BLOCK),
          4
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItems.FREQUENCY_RESONATOR.get()),
          2
        )
      ),
      new ItemStack(ModBlocks.VOID_EXTRACTOR_SPEED_MODULE.get(), 1),
      5_120,
      60
    );

    registerAssembling(
      recipeOutput,
      "void_extractor_efficiency_module",
      List.of(
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModBlocks.VOID_EXTRACTOR_FRAME_PRIMITIVE.get()),
          1
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItemTags.CIRCUITS_ADVANCED),
          2
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItemTags.INGOTS_CORACONIC),
          4
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItems.ENERGY_CENTER_CHIP_ENHANCED.get()),
          2
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItemTags.INGOTS_AMBER_GOLD),
          4
        )
      ),
      new ItemStack(ModBlocks.VOID_EXTRACTOR_EFFICIENCY_MODULE.get(), 1),
      5_120,
      60
    );

    registerAssembling(
      recipeOutput,
      "void_extractor_fortune_module",
      List.of(
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModBlocks.VOID_EXTRACTOR_FRAME_PRIMITIVE.get()),
          1
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItemTags.CIRCUITS_ADVANCED),
          2
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItemTags.INGOTS_CORACONIC),
          4
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItemTags.GEMS_CORACONIC_DS),
          2
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(Blocks.LAPIS_BLOCK),
          4
        )
      ),
      new ItemStack(ModBlocks.VOID_EXTRACTOR_FORTUNE_MODULE.get(), 1),
      10_240,
      80
    );

    registerAssembling(
      recipeOutput,
      "void_extractor_precision_module",
      List.of(
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModBlocks.VOID_EXTRACTOR_FRAME_PRIMITIVE.get()),
          1
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItemTags.CIRCUITS_ADVANCED),
          2
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItemTags.INGOTS_CORACONIC),
          4
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItems.GEOLOGICAL_SCANNER_ARRAY.get()),
          1
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(Items.AMETHYST_SHARD),
          4
        )
      ),
      new ItemStack(ModBlocks.VOID_EXTRACTOR_PRECISION_MODULE.get(), 1),
      10_240,
      80
    );

    registerAssembling(
      recipeOutput,
      "void_extractor_buffer_module",
      List.of(
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModBlocks.VOID_EXTRACTOR_FRAME_PRIMITIVE.get()),
          1
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItemTags.CIRCUITS_ADVANCED),
          2
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItemTags.INGOTS_CORACONIC),
          4
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModBlocks.ENERGY_STORAGE_UNIT_PRIMITIVE.get()),
          1
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModBlocks.ITEM_STORAGE_UNIT_PRIMITIVE.get()),
          1
        )
      ),
      new ItemStack(ModBlocks.VOID_EXTRACTOR_BUFFER_MODULE.get(), 1),
      5_120,
      60
    );
  }

  private void buildResonanceReactorRecipes(RecipeOutput recipeOutput) {
    // 反应堆辐射屏蔽壳 ×4
    ShapedRecipeBuilder.shaped(
      RecipeCategory.MISC,
      ModBlocks.RESONANCE_REACTOR_CASING.get(),
      4
    )
      .define('S', ModItemTags.INGOTS_STEEL)
      .define('C', ModItemTags.INGOTS_CORACONIC)
      .define('L', ModItemTags.INGOTS_LEAD)
      .define('K', ModBlocks.STEEL_CASING.get())
      .pattern("SLS")
      .pattern("CKC")
      .pattern("SLS")
      .unlockedBy("has_steel_casing", has(ModBlocks.STEEL_CASING.get()))
      .save(recipeOutput);

    // 反应堆辐射屏蔽玻璃 ×4
    ShapedRecipeBuilder.shaped(
      RecipeCategory.MISC,
      ModBlocks.RESONANCE_REACTOR_GLASS.get(),
      4
    )
      .define('C', ModBlocks.RESONANCE_REACTOR_CASING.get())
      .define('G', Blocks.GLASS)
      .define('W', ModItems.CLEAR_WAFER.get())
      .pattern("GCG")
      .pattern("CWC")
      .pattern("GCG")
      .unlockedBy(
        "has_reactor_casing",
        has(ModBlocks.RESONANCE_REACTOR_CASING.get())
      )
      .save(recipeOutput);

    // 反应堆燃料棒柱（结构方块）×2
    registerAssembling(
      recipeOutput,
      "reactor_fuel_rod",
      List.of(
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModBlocks.STEEL_CASING.get()),
          1
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItemTags.INGOTS_LEAD),
          2
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItemTags.INGOTS_CORACONIC),
          2
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItems.CORACONIC_ELEMENT.get()),
          2
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItems.CLEAR_WAFER.get()),
          1
        )
      ),
      new ItemStack(ModBlocks.REACTOR_FUEL_ROD.get(), 2),
      5_120,
      60
    );

    // 共振控制棒顶盖 ×1
    registerAssembling(
      recipeOutput,
      "reactor_control_rod",
      List.of(
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModBlocks.RESONANCE_REACTOR_CASING.get()),
          1
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItemTags.INGOTS_CORACONIC),
          2
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItemTags.CIRCUITS_ADVANCED),
          2
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(Blocks.REDSTONE_BLOCK),
          2
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItemTags.INGOTS_STEEL),
          1
        )
      ),
      new ItemStack(ModBlocks.REACTOR_CONTROL_ROD.get(), 1),
      5_120,
      60
    );

    // 共振热核反应堆主核 ×1
    registerAssembling(
      recipeOutput,
      "resonance_reactor_controller",
      List.of(
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItems.CORACONIC_CORE.get()),
          1
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModBlocks.RESONANCE_REACTOR_CASING.get()),
          4
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItemTags.CIRCUITS_ADVANCED),
          2
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItems.ENERGY_CENTER_CHIP_ENHANCED.get()),
          2
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItemTags.GEMS_CORACONIC_DS),
          2
        )
      ),
      new ItemStack(ModBlocks.RESONANCE_REACTOR_CONTROLLER.get(), 1),
      40_960,
      120
    );

    // 核龙共振燃料棒 ×1（铅锭×1 + 核龙金属×2 + 核龙金刚晶体×1 + 核龙元素×4）
    registerAssembling(
      recipeOutput,
      "coraconic_resonance_fuel_rod",
      List.of(
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItemTags.INGOTS_LEAD),
          1
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItemTags.INGOTS_CORACONIC),
          2
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItemTags.GEMS_CORACONIC_DS),
          1
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItems.CORACONIC_ELEMENT.get()),
          4
        )
      ),
      new ItemStack(ModItems.CORACONIC_RESONANCE_FUEL_ROD.get(), 1),
      10_240,
      80
    );

    // 腾龙共振燃料棒 ×1（钢锭×1 + 腾龙金属×2 + 腾龙金刚晶体×1 + 腾龙元素×4 + 黄昏羽毛×1）
    registerAssembling(
      recipeOutput,
      "aviraconic_resonance_fuel_rod",
      List.of(
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItemTags.INGOTS_STEEL),
          1
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItemTags.INGOTS_AVIRACONIC),
          2
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItemTags.GEMS_AVIRACONIC_DS),
          1
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItems.AVIRACONIC_ELEMENT.get()),
          4
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItems.PLUME_OF_DUSK.get()),
          1
        )
      ),
      new ItemStack(ModItems.AVIRACONIC_RESONANCE_FUEL_ROD.get(), 1),
      40_960,
      120
    );

    // 烬龙共振燃料棒 ×1（钢锭×1 + 烬龙金属×2 + 烬龙金刚晶体×1 + 烬龙元素×4 + 龙息结晶×1）
    registerAssembling(
      recipeOutput,
      "emberaconic_resonance_fuel_rod",
      List.of(
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItemTags.INGOTS_STEEL),
          1
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItemTags.INGOTS_EMBERACONIC),
          2
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItemTags.GEMS_EMBERACONIC_DS),
          1
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItems.EMBERACONIC_ELEMENT.get()),
          4
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItems.DRAGON_BREATH_CRYSTAL.get()),
          1
        )
      ),
      new ItemStack(ModItems.EMBERACONIC_RESONANCE_FUEL_ROD.get(), 1),
      163_840,
      160
    );

    // 高级共振热核反应堆主核 ×1（标准主核×1 + 腾龙核心×1 + 腾龙金属锭×4 + 卓越运算电路×2 + 卓越能量中心芯片×2）
    registerAssembling(
      recipeOutput,
      "advanced_resonance_reactor_controller",
      List.of(
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModBlocks.RESONANCE_REACTOR_CONTROLLER.get()),
          1
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItems.AVIRACONIC_CORE.get()),
          1
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItemTags.INGOTS_AVIRACONIC),
          4
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItemTags.CIRCUITS_ELITE),
          2
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItems.ENERGY_CENTER_CHIP_SUPERIOR.get()),
          2
        )
      ),
      new ItemStack(ModBlocks.ADVANCED_RESONANCE_REACTOR_CONTROLLER.get(), 1),
      327_680,
      200
    );

    // ---- 高阶功能核心配方树（支撑终盘聚变堆及后续终局多方块）----
    // 1. 效应放大核心 ×1
    registerAssembling(
      recipeOutput,
      "effect_amplification_core",
      List.of(
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItems.EMBERACONIC_CORE.get()),
          1
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItems.DRAGON_BREATH_CRYSTAL.get()),
          4
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItems.PLUME_OF_DUSK.get()),
          4
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(net.minecraft.world.item.Items.NETHER_STAR),
          1
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItemTags.CIRCUITS_ELITE),
          2
        )
      ),
      new ItemStack(ModItems.EFFECT_AMPLIFICATION_CORE.get(), 1),
      524_288,
      160
    );

    // 2. 空间放缩核心 ×1
    registerAssembling(
      recipeOutput,
      "spatial_scaling_core",
      List.of(
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItems.EMBERACONIC_CORE.get()),
          1
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(net.minecraft.world.item.Items.SHULKER_SHELL),
          4
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(net.minecraft.world.item.Items.ENDER_EYE),
          8
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItems.NEUTRINO_AEROGEL.get()),
          2
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItemTags.CIRCUITS_ELITE),
          2
        )
      ),
      new ItemStack(ModItems.SPATIAL_SCALING_CORE.get(), 1),
      524_288,
      160
    );

    // 3. 相位同步核心 ×1
    registerAssembling(
      recipeOutput,
      "phase_synchronization_core",
      List.of(
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItems.AVIRACONIC_CORE.get()),
          1
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItems.HIGH_ENERGY_MATTER_CLUSTER.get()),
          2
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItems.NEUTRINO_AEROGEL.get()),
          2
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(net.minecraft.world.item.Items.ECHO_SHARD),
          4
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItemTags.CIRCUITS_ELITE),
          2
        )
      ),
      new ItemStack(ModItems.PHASE_SYNCHRONIZATION_CORE.get(), 1),
      524_288,
      160
    );

    // 4. 质能补偿核心 ×1
    registerAssembling(
      recipeOutput,
      "mass_energy_compensation_core",
      List.of(
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItems.EMBERACONIC_CORE.get()),
          1
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItems.HIGH_ENERGY_MATTER_CLUSTER.get()),
          4
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItems.HIGH_ENERGY_NEUTRINO_CLUSTER.get()),
          2
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItems.ENERGY_CENTER_CHIP_SUPERIOR.get()),
          2
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItems.SUPERIOR_COMPUTATION_CIRCUIT.get()),
          1
        )
      ),
      new ItemStack(ModItems.MASS_ENERGY_COMPENSATION_CORE.get(), 1),
      1_048_576,
      200
    );

    // 5. 中枢计算核心 ×1（汇聚四大高阶功能核心 + 卓越运算电路）
    registerAssembling(
      recipeOutput,
      "central_computation_core",
      List.of(
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItems.EFFECT_AMPLIFICATION_CORE.get()),
          1
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItems.SPATIAL_SCALING_CORE.get()),
          1
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItems.PHASE_SYNCHRONIZATION_CORE.get()),
          1
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItems.MASS_ENERGY_COMPENSATION_CORE.get()),
          1
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItems.SUPERIOR_COMPUTATION_CIRCUIT.get()),
          4
        )
      ),
      new ItemStack(ModItems.CENTRAL_COMPUTATION_CORE.get(), 1),
      2_097_152,
      240
    );

    // 多方块高通量能量仓 ×1
    registerAssembling(
      recipeOutput,
      "multiblock_high_flux_energy_port",
      List.of(
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModBlocks.MULTIBLOCK_ENERGY_OUTPUT_PORT.get()),
          1
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItems.HIGH_ENERGY_MATTER_CLUSTER.get()),
          2
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItems.ENERGY_CENTER_CHIP_SUPERIOR.get()),
          1
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItemTags.INGOTS_EMBERACONIC),
          2
        )
      ),
      new ItemStack(ModBlocks.MULTIBLOCK_HIGH_FLUX_ENERGY_PORT.get(), 1),
      327_680,
      160
    );

    // 磁约束环体 ×4
    registerAssembling(
      recipeOutput,
      "magnetic_containment_ring",
      List.of(
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModBlocks.RESONANCE_REACTOR_CASING.get()),
          4
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItemTags.INGOTS_EMBERACONIC),
          2
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItems.HIGH_ENERGY_MATTER_CLUSTER.get()),
          1
        )
      ),
      new ItemStack(ModBlocks.MAGNETIC_CONTAINMENT_RING.get(), 4),
      262_144,
      140
    );

    // 超导聚变线圈 ×2
    registerAssembling(
      recipeOutput,
      "superconducting_fusion_coil",
      List.of(
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModBlocks.MAGNETIC_CONTAINMENT_RING.get()),
          2
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItems.NEUTRINO_AEROGEL.get()),
          2
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItemTags.INGOTS_AVIRACONIC),
          4
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItems.PHASE_SYNCHRONIZATION_CORE.get()),
          1
        )
      ),
      new ItemStack(ModBlocks.SUPERCONDUCTING_FUSION_COIL.get(), 2),
      524_288,
      180
    );

    // 相位注入炮 ×1
    registerAssembling(
      recipeOutput,
      "fusion_phase_injector",
      List.of(
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModBlocks.SUPERCONDUCTING_FUSION_COIL.get()),
          1
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItems.HIGH_ENERGY_NEUTRINO_CLUSTER.get()),
          2
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItems.PHASE_SYNCHRONIZATION_CORE.get()),
          1
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItems.SUPERIOR_COMPUTATION_CIRCUIT.get()),
          1
        )
      ),
      new ItemStack(ModBlocks.FUSION_PHASE_INJECTOR.get(), 1),
      1_048_576,
      200
    );

    // 奇点聚焦底座 ×1
    registerAssembling(
      recipeOutput,
      "singularity_focal_pedestal",
      List.of(
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModBlocks.MAGNETIC_CONTAINMENT_RING.get()),
          4
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItems.SPATIAL_SCALING_CORE.get()),
          1
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItems.MASS_ENERGY_COMPENSATION_CORE.get()),
          1
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItems.HIGH_ENERGY_NEUTRINO_CLUSTER.get()),
          4
        )
      ),
      new ItemStack(ModBlocks.SINGULARITY_FOCAL_PEDESTAL.get(), 1),
      1_048_576,
      200
    );

    // 高能中微子奇点聚变堆主控台 ×1
    registerAssembling(
      recipeOutput,
      "singularity_reactor_controller",
      List.of(
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModBlocks.ADVANCED_RESONANCE_REACTOR_CONTROLLER.get()),
          1
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItems.CENTRAL_COMPUTATION_CORE.get()),
          1
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItems.EMBERACONIC_CORE.get()),
          1
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItems.HIGH_ENERGY_NEUTRINO_CLUSTER.get()),
          4
        ),
        new InstrumentAssemblingIngredient(
          Ingredient.of(ModItems.SUPERIOR_COMPUTATION_CIRCUIT.get()),
          2
        )
      ),
      new ItemStack(ModBlocks.SINGULARITY_REACTOR_CONTROLLER.get(), 1),
      2_097_152,
      240
    );
  }

  private static void registerAssembling(
    RecipeOutput recipeOutput,
    String name,
    List<InstrumentAssemblingIngredient> ingredients,
    ItemStack result,
    int energy,
    int time
  ) {
    recipeOutput.accept(
      ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        "instrument_assembling/" + name
      ),
      new InstrumentAssemblingRecipe(ingredients, result, energy, time),
      null
    );
  }
}
