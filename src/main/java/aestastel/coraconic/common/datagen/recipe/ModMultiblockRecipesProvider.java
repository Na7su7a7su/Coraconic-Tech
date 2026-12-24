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
