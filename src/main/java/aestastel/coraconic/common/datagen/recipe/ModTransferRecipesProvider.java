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
import aestastel.coraconic.common.machine.MachineTier;
import aestastel.coraconic.common.recipe.InstrumentAssemblingIngredient;
import aestastel.coraconic.common.recipe.InstrumentAssemblingRecipe;
import aestastel.coraconic.common.tag.ModItemTags;
import aestastel.coraconic.common.transfer.TransferNodeRole;
import aestastel.coraconic.common.transfer.TransferProfiles;
import aestastel.coraconic.common.transfer.TransferType;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.Tags;

/**
 * 无线转运系统配方生成器：包含转运连接器、中间组件、12 个初始级节点（工作台）
 * 与 36 个强化/跃升/卓越阶节点（器械组装机逐级升阶）。
 *
 * <p>Transfer Relay System recipe provider covering the Transfer Linker,
 * intermediate components, 12 Primitive nodes (crafting table), and 36
 * Enhanced/Ascendant/Superior tiered upgrades (Instrument Assembling Machine).
 */
public class ModTransferRecipesProvider extends RecipeProvider {

  public ModTransferRecipesProvider(
    PackOutput output,
    CompletableFuture<HolderLookup.Provider> registries
  ) {
    super(output, registries);
  }

  @Override
  protected void buildRecipes(RecipeOutput recipeOutput) {
    // 1. 中间组件（工作台常规路线）
    ShapedRecipeBuilder.shaped(
      RecipeCategory.MISC,
      ModItems.WIRELESS_TRANSCEIVER.get(),
      2
    )
      .define('C', Items.COPPER_INGOT)
      .define('R', Items.REDSTONE)
      .define('S', ModItemTags.INGOTS_SILVER)
      .define('I', Items.IRON_INGOT)
      .define('G', Tags.Items.GLASS_BLOCKS)
      .pattern(" C ")
      .pattern("RSR")
      .pattern("IGI")
      .unlockedBy("has_silver_ingot", has(ModItemTags.INGOTS_SILVER))
      .save(recipeOutput);

    ShapedRecipeBuilder.shaped(
      RecipeCategory.MISC,
      ModItems.FREQUENCY_RESONATOR.get(),
      1
    )
      .define('A', Items.AMETHYST_SHARD)
      .define('P', ModItemTags.CIRCUITS_PRIMITIVE)
      .define('W', ModItems.WIRELESS_TRANSCEIVER.get())
      .define('C', ModItems.COMMONMETAL_CORE.get())
      .define('E', Items.ENDER_PEARL)
      .pattern("APA")
      .pattern("WCW")
      .pattern("EPE")
      .unlockedBy(
        "has_wireless_transceiver",
        has(ModItems.WIRELESS_TRANSCEIVER.get())
      )
      .save(recipeOutput);

    // 2. 转运连接器（工作台）
    ShapedRecipeBuilder.shaped(
      RecipeCategory.TOOLS,
      ModItems.TRANSFER_LINKER.get(),
      1
    )
      .define('W', ModItems.WIRELESS_TRANSCEIVER.get())
      .define('A', ModItemTags.INGOTS_AMBER_GOLD)
      .define('S', ModItemTags.INGOTS_STEEL)
      .pattern("  W")
      .pattern(" AS")
      .pattern("S  ")
      .unlockedBy(
        "has_wireless_transceiver",
        has(ModItems.WIRELESS_TRANSCEIVER.get())
      )
      .save(recipeOutput);

    // 3. 全部 3 类 × 4 角色 × 4 等级节点（12 条工作台 + 36 条器械组装）
    for (TransferType type : TransferType.values()) {
      TagKey<Item> alloyTag = typeAlloyTag(type);
      ItemLike primitiveFeature = typePrimitiveFeature(type);

      // 3.1 初始级（工作台，按角色批量产出：端子 ×4、中继 ×2、发信 ×2、转发 ×1）
      ShapedRecipeBuilder.shaped(
        RecipeCategory.MISC,
        ModBlocks.getTransferNode(
          type,
          TransferNodeRole.TERMINAL,
          MachineTier.PRIMITIVE
        ).get(),
        4
      )
        .define('M', alloyTag)
        .define('W', ModItems.WIRELESS_TRANSCEIVER.get())
        .define('S', ModItemTags.INGOTS_STEEL)
        .define('F', primitiveFeature)
        .define('I', Items.IRON_INGOT)
        .define('R', Items.REDSTONE)
        .pattern("MWM")
        .pattern("SFS")
        .pattern("IRI")
        .unlockedBy(
          "has_wireless_transceiver",
          has(ModItems.WIRELESS_TRANSCEIVER.get())
        )
        .save(recipeOutput);

      ShapedRecipeBuilder.shaped(
        RecipeCategory.MISC,
        ModBlocks.getTransferNode(
          type,
          TransferNodeRole.RELAY,
          MachineTier.PRIMITIVE
        ).get(),
        2
      )
        .define('W', ModItems.WIRELESS_TRANSCEIVER.get())
        .define('M', alloyTag)
        .define('F', primitiveFeature)
        .define('S', ModItemTags.INGOTS_STEEL)
        .define('C', ModItems.COMMONMETAL_CORE.get())
        .pattern(" W ")
        .pattern("MFM")
        .pattern("SCS")
        .unlockedBy(
          "has_wireless_transceiver",
          has(ModItems.WIRELESS_TRANSCEIVER.get())
        )
        .save(recipeOutput);

      ShapedRecipeBuilder.shaped(
        RecipeCategory.MISC,
        ModBlocks.getTransferNode(
          type,
          TransferNodeRole.EMITTER,
          MachineTier.PRIMITIVE
        ).get(),
        2
      )
        .define('W', ModItems.WIRELESS_TRANSCEIVER.get())
        .define('M', alloyTag)
        .define('E', Items.ENDER_PEARL)
        .define('F', primitiveFeature)
        .define('S', ModItemTags.INGOTS_STEEL)
        .define('C', ModItems.COMMONMETAL_CORE.get())
        .pattern("WMW")
        .pattern("EFE")
        .pattern("SCS")
        .unlockedBy(
          "has_wireless_transceiver",
          has(ModItems.WIRELESS_TRANSCEIVER.get())
        )
        .save(recipeOutput);

      ShapedRecipeBuilder.shaped(
        RecipeCategory.MISC,
        ModBlocks.getTransferNode(
          type,
          TransferNodeRole.FORWARDER,
          MachineTier.PRIMITIVE
        ).get(),
        1
      )
        .define('M', alloyTag)
        .define('Q', ModItems.FREQUENCY_RESONATOR.get())
        .define('F', primitiveFeature)
        .define('C', ModItems.COMMONMETAL_CORE.get())
        .define('S', ModItemTags.INGOTS_STEEL)
        .define('W', ModItems.WIRELESS_TRANSCEIVER.get())
        .pattern("MQM")
        .pattern("QFC")
        .pattern("SWS")
        .unlockedBy(
          "has_frequency_resonator",
          has(ModItems.FREQUENCY_RESONATOR.get())
        )
        .save(recipeOutput);

      // 3.2 强化 / 跃升 / 卓越阶（器械组装机，1 → 1 逐级升阶）
      registerTieredUpgrades(recipeOutput, type);
    }
  }

  private void registerTieredUpgrades(
    RecipeOutput recipeOutput,
    TransferType type
  ) {
    InstrumentAssemblingIngredient featEnh = typeUpgradeFeature(
      type,
      MachineTier.ENHANCED
    );
    InstrumentAssemblingIngredient featAsc = typeUpgradeFeature(
      type,
      MachineTier.ASCENDANT
    );
    InstrumentAssemblingIngredient featSup = typeUpgradeFeature(
      type,
      MachineTier.SUPERIOR
    );

    // A. 普通端子（轻量铺设，不消耗金属核心）
    registerNodeUpgrade(
      recipeOutput,
      type,
      TransferNodeRole.TERMINAL,
      MachineTier.PRIMITIVE,
      MachineTier.ENHANCED,
      ingredient(Ingredient.of(ModItemTags.INGOTS_CORACONIC), 2),
      ingredient(Ingredient.of(ModItemTags.CIRCUITS_ADVANCED), 1),
      ingredient(Ingredient.of(ModItems.WIRELESS_TRANSCEIVER.get()), 1),
      featEnh,
      2_560,
      60
    );
    registerNodeUpgrade(
      recipeOutput,
      type,
      TransferNodeRole.TERMINAL,
      MachineTier.ENHANCED,
      MachineTier.ASCENDANT,
      ingredient(Ingredient.of(ModItemTags.INGOTS_AVIRACONIC), 2),
      ingredient(Ingredient.of(ModItemTags.CIRCUITS_ELITE), 1),
      ingredient(Ingredient.of(ModItems.FREQUENCY_RESONATOR.get()), 1),
      featAsc,
      10_240,
      80
    );
    registerNodeUpgrade(
      recipeOutput,
      type,
      TransferNodeRole.TERMINAL,
      MachineTier.ASCENDANT,
      MachineTier.SUPERIOR,
      ingredient(Ingredient.of(ModItemTags.INGOTS_EMBERACONIC), 2),
      ingredient(Ingredient.of(ModItemTags.CIRCUITS_ULTIMATE), 1),
      ingredient(Ingredient.of(ModItems.FREQUENCY_RESONATOR.get()), 2),
      featSup,
      40_960,
      100
    );

    // B. 中继子（消耗阶梯核心）
    registerNodeUpgrade(
      recipeOutput,
      type,
      TransferNodeRole.RELAY,
      MachineTier.PRIMITIVE,
      MachineTier.ENHANCED,
      ingredient(Ingredient.of(ModItems.CORACONIC_CORE.get()), 1),
      ingredient(Ingredient.of(ModItemTags.CIRCUITS_ADVANCED), 2),
      ingredient(Ingredient.of(ModItems.WIRELESS_TRANSCEIVER.get()), 2),
      featEnh,
      2_560,
      60
    );
    registerNodeUpgrade(
      recipeOutput,
      type,
      TransferNodeRole.RELAY,
      MachineTier.ENHANCED,
      MachineTier.ASCENDANT,
      ingredient(Ingredient.of(ModItems.AVIRACONIC_CORE.get()), 1),
      ingredient(Ingredient.of(ModItemTags.CIRCUITS_ELITE), 2),
      ingredient(Ingredient.of(ModItems.FREQUENCY_RESONATOR.get()), 1),
      featAsc,
      10_240,
      80
    );
    registerNodeUpgrade(
      recipeOutput,
      type,
      TransferNodeRole.RELAY,
      MachineTier.ASCENDANT,
      MachineTier.SUPERIOR,
      ingredient(Ingredient.of(ModItems.EMBERACONIC_CORE.get()), 1),
      ingredient(Ingredient.of(ModItemTags.CIRCUITS_ULTIMATE), 2),
      ingredient(Ingredient.of(ModItems.FREQUENCY_RESONATOR.get()), 2),
      featSup,
      40_960,
      100
    );

    // C. 无线发信子（消耗阶梯核心 + 频段谐振件）
    registerNodeUpgrade(
      recipeOutput,
      type,
      TransferNodeRole.EMITTER,
      MachineTier.PRIMITIVE,
      MachineTier.ENHANCED,
      ingredient(Ingredient.of(ModItems.CORACONIC_CORE.get()), 1),
      ingredient(Ingredient.of(ModItemTags.CIRCUITS_ADVANCED), 2),
      ingredient(Ingredient.of(ModItems.FREQUENCY_RESONATOR.get()), 1),
      featEnh,
      2_560,
      60
    );
    registerNodeUpgrade(
      recipeOutput,
      type,
      TransferNodeRole.EMITTER,
      MachineTier.ENHANCED,
      MachineTier.ASCENDANT,
      ingredient(Ingredient.of(ModItems.AVIRACONIC_CORE.get()), 1),
      ingredient(Ingredient.of(ModItemTags.CIRCUITS_ELITE), 2),
      ingredient(Ingredient.of(ModItems.FREQUENCY_RESONATOR.get()), 2),
      featAsc,
      10_240,
      80
    );
    registerNodeUpgrade(
      recipeOutput,
      type,
      TransferNodeRole.EMITTER,
      MachineTier.ASCENDANT,
      MachineTier.SUPERIOR,
      ingredient(Ingredient.of(ModItems.EMBERACONIC_CORE.get()), 1),
      ingredient(Ingredient.of(ModItemTags.CIRCUITS_ULTIMATE), 2),
      ingredient(Ingredient.of(ModItems.FREQUENCY_RESONATOR.get()), 3),
      featSup,
      40_960,
      100
    );

    // D. 远程转发子（跨维度频道，高阶引入末影之眼与黄昏羽毛）
    registerNodeUpgrade(
      recipeOutput,
      type,
      TransferNodeRole.FORWARDER,
      MachineTier.PRIMITIVE,
      MachineTier.ENHANCED,
      ingredient(Ingredient.of(ModItems.CORACONIC_CORE.get()), 1),
      ingredient(Ingredient.of(ModItemTags.CIRCUITS_ADVANCED), 2),
      ingredient(Ingredient.of(ModItems.FREQUENCY_RESONATOR.get()), 2),
      featEnh,
      5_120,
      60
    );
    registerNodeUpgrade(
      recipeOutput,
      type,
      TransferNodeRole.FORWARDER,
      MachineTier.ENHANCED,
      MachineTier.ASCENDANT,
      ingredient(Ingredient.of(ModItems.AVIRACONIC_CORE.get()), 1),
      ingredient(Ingredient.of(ModItemTags.CIRCUITS_ELITE), 2),
      ingredient(Ingredient.of(ModItems.FREQUENCY_RESONATOR.get()), 3),
      ingredient(Ingredient.of(Items.ENDER_EYE), 2),
      20_480,
      80
    );
    registerNodeUpgrade(
      recipeOutput,
      type,
      TransferNodeRole.FORWARDER,
      MachineTier.ASCENDANT,
      MachineTier.SUPERIOR,
      ingredient(Ingredient.of(ModItems.EMBERACONIC_CORE.get()), 1),
      ingredient(Ingredient.of(ModItemTags.CIRCUITS_ULTIMATE), 2),
      ingredient(Ingredient.of(ModItems.FREQUENCY_RESONATOR.get()), 4),
      ingredient(Ingredient.of(ModItems.PLUME_OF_DUSK.get()), 2),
      81_920,
      100
    );
  }

  private void registerNodeUpgrade(
    RecipeOutput recipeOutput,
    TransferType type,
    TransferNodeRole role,
    MachineTier fromTier,
    MachineTier toTier,
    InstrumentAssemblingIngredient mat2,
    InstrumentAssemblingIngredient mat3,
    InstrumentAssemblingIngredient mat4,
    InstrumentAssemblingIngredient mat5,
    int energy,
    int time
  ) {
    ItemLike previousBlock = ModBlocks.getTransferNode(
      type,
      role,
      fromTier
    ).get();
    ItemLike resultBlock = ModBlocks.getTransferNode(type, role, toTier).get();
    String recipePath = TransferProfiles.get(type, role, toTier).registryPath();

    recipeOutput.accept(
      ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        "instrument_assembling/" + recipePath
      ),
      new InstrumentAssemblingRecipe(
        List.of(
          ingredient(Ingredient.of(previousBlock), 1),
          mat2,
          mat3,
          mat4,
          mat5
        ),
        new ItemStack(resultBlock, 1),
        energy,
        time
      ),
      null
    );
  }

  private static TagKey<Item> typeAlloyTag(TransferType type) {
    return switch (type) {
      case ENERGY -> ModItemTags.INGOTS_AMBER_GOLD;
      case FLUID -> ModItemTags.INGOTS_BRONZE;
      case ITEM -> ModItemTags.INGOTS_ROSE_GOLD;
    };
  }

  private static ItemLike typePrimitiveFeature(TransferType type) {
    return switch (type) {
      case ENERGY -> ModItems.ENERGY_CENTER_CHIP_PRIMITIVE.get();
      case FLUID -> Items.BUCKET;
      case ITEM -> Items.HOPPER;
    };
  }

  private static InstrumentAssemblingIngredient typeUpgradeFeature(
    TransferType type,
    MachineTier tier
  ) {
    return switch (type) {
      case ENERGY -> switch (tier) {
        case ENHANCED -> ingredient(
          Ingredient.of(ModItems.ENERGY_CENTER_CHIP_ENHANCED.get()),
          1
        );
        case ASCENDANT -> ingredient(
          Ingredient.of(ModItems.ENERGY_CENTER_CHIP_ASCENDANT.get()),
          1
        );
        case SUPERIOR -> ingredient(
          Ingredient.of(ModItems.ENERGY_CENTER_CHIP_SUPERIOR.get()),
          1
        );
        default -> throw new IllegalArgumentException(
          "Unsupported upgrade tier: " + tier
        );
      };
      case FLUID -> switch (tier) {
        case ENHANCED -> ingredient(Ingredient.of(ModItemTags.INGOTS_BRONZE), 4);
        case ASCENDANT -> ingredient(
          Ingredient.of(Items.PRISMARINE_CRYSTALS),
          4
        );
        case SUPERIOR -> ingredient(Ingredient.of(Blocks.CRYING_OBSIDIAN), 2);
        default -> throw new IllegalArgumentException(
          "Unsupported upgrade tier: " + tier
        );
      };
      case ITEM -> switch (tier) {
        case ENHANCED -> ingredient(
          Ingredient.of(ModItemTags.INGOTS_ROSE_GOLD),
          4
        );
        case ASCENDANT -> ingredient(Ingredient.of(Items.SHULKER_SHELL), 1);
        case SUPERIOR -> ingredient(Ingredient.of(Blocks.SCULK_CATALYST), 1);
        default -> throw new IllegalArgumentException(
          "Unsupported upgrade tier: " + tier
        );
      };
    };
  }

  private static InstrumentAssemblingIngredient ingredient(
    Ingredient ingredient,
    int count
  ) {
    return new InstrumentAssemblingIngredient(ingredient, count);
  }
}
