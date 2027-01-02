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
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;

/**
 * 装备套件与增强模块器械组装配方生成器。
 *
 * <p>Instrument assembling recipe provider for the Equipment Suite System:
 * chassis frame, System Installer, tiered Suite Core Kits, and all augment
 * modules (following Mk.I -> Mk.II -> Mk.III progressive upgrades).
 */
public class ModSuiteRecipesProvider extends RecipeProvider {

  public ModSuiteRecipesProvider(
    PackOutput output,
    CompletableFuture<HolderLookup.Provider> registries
  ) {
    super(output, registries);
  }

  @Override
  protected void buildRecipes(RecipeOutput recipeOutput) {
    // 1. 套件框架（产出 ×2）
    acceptAssembling(
      recipeOutput,
      "suite_chassis_frame",
      List.of(
        ingredient(Ingredient.of(ModItemTags.INGOTS_STEEL), 4),
        ingredient(Ingredient.of(ModItemTags.INGOTS_ROSE_GOLD), 2),
        ingredient(Ingredient.of(ModItems.COMMONMETAL_CORE.get()), 1),
        ingredient(Ingredient.of(ModItemTags.CIRCUITS_PRIMITIVE), 2)
      ),
      new ItemStack(ModItems.SUITE_CHASSIS_FRAME.get(), 2),
      4_000,
      60
    );

    // 2. 系统安装器与三阶主系统套件（核龙 → 腾龙 → 烬龙逐级升阶）
    acceptAssembling(
      recipeOutput,
      "system_installer",
      List.of(
        ingredient(Ingredient.of(ModItems.SUITE_CHASSIS_FRAME.get()), 2),
        ingredient(Ingredient.of(ModItems.CORACONIC_CORE.get()), 1),
        ingredient(
          Ingredient.of(ModItems.ENERGY_CENTER_CHIP_ENHANCED.get()),
          2
        ),
        ingredient(Ingredient.of(ModItemTags.CIRCUITS_ADVANCED), 2),
        ingredient(Ingredient.of(Blocks.ANVIL), 1)
      ),
      new ItemStack(ModBlocks.SYSTEM_INSTALLER.get(), 1),
      16_000,
      80
    );

    acceptAssembling(
      recipeOutput,
      "coraconic_suite_kit",
      List.of(
        ingredient(Ingredient.of(ModItems.SUITE_CHASSIS_FRAME.get()), 1),
        ingredient(Ingredient.of(ModItems.CORACONIC_CORE.get()), 1),
        ingredient(Ingredient.of(ModItemTags.INGOTS_CORACONIC), 4),
        ingredient(Ingredient.of(ModItemTags.CIRCUITS_ADVANCED), 2),
        ingredient(
          Ingredient.of(ModItems.ENERGY_CENTER_CHIP_ENHANCED.get()),
          1
        )
      ),
      new ItemStack(ModItems.CORACONIC_SUITE_KIT.get(), 1),
      12_800,
      60
    );

    acceptAssembling(
      recipeOutput,
      "aviraconic_suite_kit",
      List.of(
        ingredient(Ingredient.of(ModItems.CORACONIC_SUITE_KIT.get()), 1),
        ingredient(Ingredient.of(ModItems.AVIRACONIC_CORE.get()), 1),
        ingredient(Ingredient.of(ModItemTags.INGOTS_AVIRACONIC), 4),
        ingredient(Ingredient.of(ModItemTags.CIRCUITS_ELITE), 2),
        ingredient(Ingredient.of(ModItems.RESONANCE_MODULE_COUPLER.get()), 2)
      ),
      new ItemStack(ModItems.AVIRACONIC_SUITE_KIT.get(), 1),
      51_200,
      100
    );

    acceptAssembling(
      recipeOutput,
      "emberaconic_suite_kit",
      List.of(
        ingredient(Ingredient.of(ModItems.AVIRACONIC_SUITE_KIT.get()), 1),
        ingredient(Ingredient.of(ModItems.EMBERACONIC_CORE.get()), 1),
        ingredient(Ingredient.of(ModItemTags.INGOTS_EMBERACONIC), 4),
        ingredient(Ingredient.of(ModItemTags.CIRCUITS_ULTIMATE), 2),
        ingredient(Ingredient.of(ModItems.PLUME_OF_DUSK.get()), 2)
      ),
      new ItemStack(ModItems.EMBERACONIC_SUITE_KIT.get(), 1),
      163_840,
      160
    );

    acceptAssembling(
      recipeOutput,
      "astraconic_suite_kit",
      List.of(
        ingredient(Ingredient.of(ModItems.EMBERACONIC_SUITE_KIT.get()), 1),
        ingredient(Ingredient.of(ModItems.ASTRACONIC_CORE.get()), 2),
        ingredient(Ingredient.of(ModItemTags.STORAGE_BLOCKS_ASTRACONIC), 2),
        ingredient(Ingredient.of(ModItemTags.CIRCUITS_BEYOND), 2),
        ingredient(
          Ingredient.of(ModItems.HIGH_ENERGY_NEUTRINO_CLUSTER.get()),
          4
        )
      ),
      new ItemStack(ModItems.ASTRACONIC_SUITE_KIT.get(), 1),
      655_360,
      200
    );

    // 3. 武器 / 工具专属模块（7 类 / 19 个）

    // ① 伤害提升模块 一/二/三/四型
    registerStandardThreeTierModule(
      recipeOutput,
      "damage_boost_module",
      ModItems.DAMAGE_BOOST_MODULE_1.get(),
      ModItems.DAMAGE_BOOST_MODULE_2.get(),
      ModItems.DAMAGE_BOOST_MODULE_3.get(),
      ingredient(Ingredient.of(Items.QUARTZ), 4),
      ingredient(Ingredient.of(Items.BLAZE_POWDER), 2),
      ingredient(Ingredient.of(Items.BLAZE_ROD), 2),
      ingredient(Ingredient.of(Items.NETHERITE_SCRAP), 2)
    );
    acceptAssembling(
      recipeOutput,
      "damage_boost_module_4",
      List.of(
        ingredient(Ingredient.of(ModItems.DAMAGE_BOOST_MODULE_3.get()), 1),
        ingredient(Ingredient.of(ModItems.RESONANCE_MODULE_COUPLER.get()), 2),
        ingredient(Ingredient.of(ModItemTags.INGOTS_ASTRACONIC), 2),
        ingredient(Ingredient.of(ModItemTags.CIRCUITS_BEYOND), 2),
        ingredient(
          Ingredient.of(ModItems.HIGH_ENERGY_NEUTRINO_CLUSTER.get()),
          2
        )
      ),
      new ItemStack(ModItems.DAMAGE_BOOST_MODULE_4.get(), 1),
      512_000,
      160
    );

    // ② 伤害倍增模块 一/二/三型（高强档）
    acceptAssembling(
      recipeOutput,
      "damage_multiplier_module_1",
      List.of(
        ingredient(Ingredient.of(ModItems.BLANK_SUITE_MODULE.get()), 1),
        ingredient(Ingredient.of(ModItems.CORACONIC_CORE.get()), 1),
        ingredient(Ingredient.of(ModItemTags.CIRCUITS_ADVANCED), 2),
        ingredient(Ingredient.of(ModItemTags.GEMS_CORACONIC_DS), 1),
        ingredient(Ingredient.of(Items.MAGMA_CREAM), 4)
      ),
      new ItemStack(ModItems.DAMAGE_MULTIPLIER_MODULE_1.get(), 1),
      16_000,
      80
    );
    acceptAssembling(
      recipeOutput,
      "damage_multiplier_module_2",
      List.of(
        ingredient(Ingredient.of(ModItems.DAMAGE_MULTIPLIER_MODULE_1.get()), 1),
        ingredient(Ingredient.of(ModItems.RESONANCE_MODULE_COUPLER.get()), 1),
        ingredient(Ingredient.of(ModItemTags.INGOTS_AVIRACONIC), 2),
        ingredient(Ingredient.of(ModItemTags.CIRCUITS_ELITE), 2),
        ingredient(Ingredient.of(ModItemTags.GEMS_AVIRACONIC_DS), 1)
      ),
      new ItemStack(ModItems.DAMAGE_MULTIPLIER_MODULE_2.get(), 1),
      64_000,
      100
    );
    acceptAssembling(
      recipeOutput,
      "damage_multiplier_module_3",
      List.of(
        ingredient(Ingredient.of(ModItems.DAMAGE_MULTIPLIER_MODULE_2.get()), 1),
        ingredient(Ingredient.of(ModItems.RESONANCE_MODULE_COUPLER.get()), 2),
        ingredient(Ingredient.of(ModItemTags.INGOTS_EMBERACONIC), 2),
        ingredient(Ingredient.of(ModItemTags.CIRCUITS_ULTIMATE), 2),
        ingredient(Ingredient.of(ModItems.PLUME_OF_DUSK.get()), 2)
      ),
      new ItemStack(ModItems.DAMAGE_MULTIPLIER_MODULE_3.get(), 1),
      256_000,
      160
    );
    acceptAssembling(
      recipeOutput,
      "damage_multiplier_module_4",
      List.of(
        ingredient(Ingredient.of(ModItems.DAMAGE_MULTIPLIER_MODULE_3.get()), 1),
        ingredient(Ingredient.of(ModItems.RESONANCE_MODULE_COUPLER.get()), 2),
        ingredient(Ingredient.of(ModItemTags.INGOTS_ASTRACONIC), 2),
        ingredient(Ingredient.of(ModItemTags.CIRCUITS_BEYOND), 2),
        ingredient(Ingredient.of(ModItemTags.GEMS_ASTRACONIC_DS), 2)
      ),
      new ItemStack(ModItems.DAMAGE_MULTIPLIER_MODULE_4.get(), 1),
      1_024_000,
      200
    );

    // ③ 挖掘加速模块 一/二/三型
    registerStandardThreeTierModule(
      recipeOutput,
      "mining_speed_module",
      ModItems.MINING_SPEED_MODULE_1.get(),
      ModItems.MINING_SPEED_MODULE_2.get(),
      ModItems.MINING_SPEED_MODULE_3.get(),
      ingredient(Ingredient.of(Blocks.REDSTONE_BLOCK), 1),
      ingredient(Ingredient.of(ModItemTags.INGOTS_STEEL), 2),
      ingredient(Ingredient.of(Items.DIAMOND), 2),
      ingredient(Ingredient.of(Items.NETHERITE_INGOT), 1)
    );

    // ④ 攻击速度提升模块 一/二/三型
    registerStandardThreeTierModule(
      recipeOutput,
      "attack_speed_boost_module",
      ModItems.ATTACK_SPEED_BOOST_MODULE_1.get(),
      ModItems.ATTACK_SPEED_BOOST_MODULE_2.get(),
      ModItems.ATTACK_SPEED_BOOST_MODULE_3.get(),
      ingredient(Ingredient.of(Items.SUGAR), 4),
      ingredient(Ingredient.of(Items.FEATHER), 4),
      ingredient(Ingredient.of(Items.BREEZE_ROD), 2),
      ingredient(Ingredient.of(ModItems.PLUME_OF_DUSK.get()), 1)
    );

    // ⑤ 时运抢夺模块 一/二/三/四型
    registerStandardThreeTierModule(
      recipeOutput,
      "fortune_looting_module",
      ModItems.FORTUNE_LOOTING_MODULE_1.get(),
      ModItems.FORTUNE_LOOTING_MODULE_2.get(),
      ModItems.FORTUNE_LOOTING_MODULE_3.get(),
      ingredient(Ingredient.of(Blocks.LAPIS_BLOCK), 2),
      ingredient(Ingredient.of(Items.EMERALD), 2),
      ingredient(Ingredient.of(Blocks.EMERALD_BLOCK), 1),
      ingredient(Ingredient.of(Items.ECHO_SHARD), 2)
    );
    acceptAssembling(
      recipeOutput,
      "fortune_looting_module_4",
      List.of(
        ingredient(Ingredient.of(ModItems.FORTUNE_LOOTING_MODULE_3.get()), 1),
        ingredient(Ingredient.of(ModItems.RESONANCE_MODULE_COUPLER.get()), 2),
        ingredient(Ingredient.of(ModItemTags.INGOTS_ASTRACONIC), 2),
        ingredient(Ingredient.of(ModItemTags.CIRCUITS_BEYOND), 2),
        ingredient(Ingredient.of(ModItemTags.GEMS_ASTRACONIC_DS), 2)
      ),
      new ItemStack(ModItems.FORTUNE_LOOTING_MODULE_4.get(), 1),
      512_000,
      160
    );

    // ⑥ 触及距离模块 一/二/三/四型
    registerStandardThreeTierModule(
      recipeOutput,
      "reach_extension_module",
      ModItems.REACH_EXTENSION_MODULE_1.get(),
      ModItems.REACH_EXTENSION_MODULE_2.get(),
      ModItems.REACH_EXTENSION_MODULE_3.get(),
      ingredient(Ingredient.of(Items.ENDER_PEARL), 2),
      ingredient(Ingredient.of(Blocks.PISTON), 2),
      ingredient(Ingredient.of(Items.ENDER_EYE), 2),
      ingredient(Ingredient.of(Items.SHULKER_SHELL), 2)
    );
    acceptAssembling(
      recipeOutput,
      "reach_extension_module_4",
      List.of(
        ingredient(Ingredient.of(ModItems.REACH_EXTENSION_MODULE_3.get()), 1),
        ingredient(Ingredient.of(ModItems.RESONANCE_MODULE_COUPLER.get()), 2),
        ingredient(Ingredient.of(ModItemTags.INGOTS_ASTRACONIC), 2),
        ingredient(Ingredient.of(ModItemTags.CIRCUITS_BEYOND), 2),
        ingredient(Ingredient.of(ModItems.SPATIAL_SCALING_CORE.get()), 1)
      ),
      new ItemStack(ModItems.REACH_EXTENSION_MODULE_4.get(), 1),
      512_000,
      160
    );

    // ⑦ 精准采集模块（单类别，高强档）
    acceptAssembling(
      recipeOutput,
      "silk_touch_module",
      List.of(
        ingredient(Ingredient.of(ModItems.BLANK_SUITE_MODULE.get()), 1),
        ingredient(Ingredient.of(ModItems.CORACONIC_CORE.get()), 1),
        ingredient(Ingredient.of(ModItemTags.CIRCUITS_ADVANCED), 2),
        ingredient(Ingredient.of(Blocks.AMETHYST_BLOCK), 2),
        ingredient(Ingredient.of(Items.SLIME_BALL), 4)
      ),
      new ItemStack(ModItems.SILK_TOUCH_MODULE.get(), 1),
      16_000,
      80
    );

    // ⑦-b 反适应模块（单槽上限 1，终极破限武器模块）
    acceptAssembling(
      recipeOutput,
      "anti_adaptation_module",
      List.of(
        ingredient(Ingredient.of(ModItems.BLANK_SUITE_MODULE.get()), 1),
        ingredient(Ingredient.of(ModItems.RESONANCE_MODULE_COUPLER.get()), 2),
        ingredient(Ingredient.of(ModItems.EMBERACONIC_CORE.get()), 1),
        ingredient(Ingredient.of(ModItemTags.CIRCUITS_ULTIMATE), 2),
        ingredient(Ingredient.of(Items.NETHER_STAR), 1)
      ),
      new ItemStack(ModItems.ANTI_ADAPTATION_MODULE.get(), 1),
      256_000,
      160
    );

    // ⑦-c 统速挖掘模块（单类别上限 8，高阶工具模块）
    acceptAssembling(
      recipeOutput,
      "uniform_mining_module",
      List.of(
        ingredient(Ingredient.of(ModItems.BLANK_SUITE_MODULE.get()), 1),
        ingredient(Ingredient.of(ModItems.RESONANCE_MODULE_COUPLER.get()), 1),
        ingredient(Ingredient.of(ModItemTags.INGOTS_AVIRACONIC), 2),
        ingredient(Ingredient.of(ModItemTags.CIRCUITS_ELITE), 2),
        ingredient(Ingredient.of(Items.ECHO_SHARD), 2)
      ),
      new ItemStack(ModItems.UNIFORM_MINING_MODULE.get(), 1),
      64_000,
      100
    );

    // 4. 护甲专属模块（4 类 / 12 个）

    // ⑧ 伤害反射模块 一/二/三型
    registerStandardThreeTierModule(
      recipeOutput,
      "damage_reflection_module",
      ModItems.DAMAGE_REFLECTION_MODULE_1.get(),
      ModItems.DAMAGE_REFLECTION_MODULE_2.get(),
      ModItems.DAMAGE_REFLECTION_MODULE_3.get(),
      ingredient(Ingredient.of(Blocks.CACTUS), 4),
      ingredient(Ingredient.of(Blocks.POINTED_DRIPSTONE), 4),
      ingredient(Ingredient.of(Items.PRISMARINE_CRYSTALS), 4),
      ingredient(Ingredient.of(Blocks.CRYING_OBSIDIAN), 4)
    );

    // ⑨ 效果过滤模块 一/二/三型（单槽上限 1，高强档）
    acceptAssembling(
      recipeOutput,
      "effect_filter_module_1",
      List.of(
        ingredient(Ingredient.of(ModItems.BLANK_SUITE_MODULE.get()), 1),
        ingredient(Ingredient.of(ModItems.CORACONIC_CORE.get()), 1),
        ingredient(Ingredient.of(ModItemTags.CIRCUITS_ADVANCED), 2),
        ingredient(Ingredient.of(Items.HONEYCOMB), 4),
        ingredient(Ingredient.of(Items.FERMENTED_SPIDER_EYE), 2)
      ),
      new ItemStack(ModItems.EFFECT_FILTER_MODULE_1.get(), 1),
      16_000,
      80
    );
    acceptAssembling(
      recipeOutput,
      "effect_filter_module_2",
      List.of(
        ingredient(Ingredient.of(ModItems.EFFECT_FILTER_MODULE_1.get()), 1),
        ingredient(Ingredient.of(ModItems.RESONANCE_MODULE_COUPLER.get()), 2),
        ingredient(Ingredient.of(ModItemTags.INGOTS_AVIRACONIC), 2),
        ingredient(Ingredient.of(ModItemTags.CIRCUITS_ELITE), 2),
        ingredient(Ingredient.of(Items.HEART_OF_THE_SEA), 1)
      ),
      new ItemStack(ModItems.EFFECT_FILTER_MODULE_2.get(), 1),
      64_000,
      100
    );
    acceptAssembling(
      recipeOutput,
      "effect_filter_module_3",
      List.of(
        ingredient(Ingredient.of(ModItems.EFFECT_FILTER_MODULE_2.get()), 1),
        ingredient(Ingredient.of(ModItems.RESONANCE_MODULE_COUPLER.get()), 2),
        ingredient(Ingredient.of(ModItemTags.INGOTS_EMBERACONIC), 2),
        ingredient(Ingredient.of(ModItemTags.CIRCUITS_ULTIMATE), 2),
        ingredient(Ingredient.of(Items.NETHER_STAR), 1)
      ),
      new ItemStack(ModItems.EFFECT_FILTER_MODULE_3.get(), 1),
      256_000,
      160
    );

    // ⑩ 生命提升模块 一/二/三/四型
    registerStandardThreeTierModule(
      recipeOutput,
      "health_boost_module",
      ModItems.HEALTH_BOOST_MODULE_1.get(),
      ModItems.HEALTH_BOOST_MODULE_2.get(),
      ModItems.HEALTH_BOOST_MODULE_3.get(),
      ingredient(Ingredient.of(Items.GLISTERING_MELON_SLICE), 4),
      ingredient(Ingredient.of(Items.REDSTONE), 4),
      ingredient(Ingredient.of(Items.GOLDEN_APPLE), 2),
      ingredient(Ingredient.of(Items.GHAST_TEAR), 4)
    );
    acceptAssembling(
      recipeOutput,
      "health_boost_module_4",
      List.of(
        ingredient(Ingredient.of(ModItems.HEALTH_BOOST_MODULE_3.get()), 1),
        ingredient(Ingredient.of(ModItems.RESONANCE_MODULE_COUPLER.get()), 2),
        ingredient(Ingredient.of(ModItemTags.INGOTS_ASTRACONIC), 2),
        ingredient(Ingredient.of(ModItemTags.CIRCUITS_BEYOND), 2),
        ingredient(Ingredient.of(ModItems.REVIVAL_MINT.get()), 2)
      ),
      new ItemStack(ModItems.HEALTH_BOOST_MODULE_4.get(), 1),
      512_000,
      160
    );

    // ⑪ 击退抗性模块 一/二/三型（仅护腿）
    registerStandardThreeTierModule(
      recipeOutput,
      "knockback_resistance_module",
      ModItems.KNOCKBACK_RESISTANCE_MODULE_1.get(),
      ModItems.KNOCKBACK_RESISTANCE_MODULE_2.get(),
      ModItems.KNOCKBACK_RESISTANCE_MODULE_3.get(),
      ingredient(Ingredient.of(Blocks.OBSIDIAN), 4),
      ingredient(Ingredient.of(ModItemTags.INGOTS_LEAD), 2),
      ingredient(Ingredient.of(Blocks.CRYING_OBSIDIAN), 2),
      ingredient(Ingredient.of(Items.NETHERITE_SCRAP), 2)
    );

    // ⑪b 横扫增强模块 一/二/三型（武器与工具通用）
    registerStandardThreeTierModule(
      recipeOutput,
      "sweeping_boost_module",
      ModItems.SWEEPING_BOOST_MODULE_1.get(),
      ModItems.SWEEPING_BOOST_MODULE_2.get(),
      ModItems.SWEEPING_BOOST_MODULE_3.get(),
      ingredient(Ingredient.of(Items.IRON_SWORD), 1),
      ingredient(Ingredient.of(Items.FEATHER), 4),
      ingredient(Ingredient.of(Items.DIAMOND_SWORD), 1),
      ingredient(Ingredient.of(Items.NETHERITE_SWORD), 1)
    );

    // 5. 全装备通用模块（1 类 / 3 个）

    // ⑫ 能效增长模块 一/二/三/四型
    registerStandardThreeTierModule(
      recipeOutput,
      "durability_module",
      ModItems.DURABILITY_MODULE_1.get(),
      ModItems.DURABILITY_MODULE_2.get(),
      ModItems.DURABILITY_MODULE_3.get(),
      ingredient(
        Ingredient.of(ModItems.ENERGY_CENTER_CHIP_ENHANCED.get()),
        1
      ),
      ingredient(Ingredient.of(ModItemTags.INGOTS_BRONZE), 2),
      ingredient(
        Ingredient.of(ModItems.ENERGY_CENTER_CHIP_ASCENDANT.get()),
        1
      ),
      ingredient(
        Ingredient.of(ModItems.ENERGY_CENTER_CHIP_SUPERIOR.get()),
        1
      )
    );
    acceptAssembling(
      recipeOutput,
      "durability_module_4",
      List.of(
        ingredient(Ingredient.of(ModItems.DURABILITY_MODULE_3.get()), 1),
        ingredient(Ingredient.of(ModItems.RESONANCE_MODULE_COUPLER.get()), 2),
        ingredient(Ingredient.of(ModItemTags.INGOTS_ASTRACONIC), 2),
        ingredient(Ingredient.of(ModItemTags.CIRCUITS_BEYOND), 2),
        ingredient(
          Ingredient.of(ModItems.ENERGY_CENTER_CHIP_BEYOND.get()),
          1
        )
      ),
      new ItemStack(ModItems.DURABILITY_MODULE_4.get(), 1),
      512_000,
      160
    );
  }

  private void registerStandardThreeTierModule(
    RecipeOutput recipeOutput,
    String baseName,
    ItemLike mk1,
    ItemLike mk2,
    ItemLike mk3,
    InstrumentAssemblingIngredient mk1FeatureA,
    InstrumentAssemblingIngredient mk1FeatureB,
    InstrumentAssemblingIngredient mk2Feature,
    InstrumentAssemblingIngredient mk3Feature
  ) {
    acceptAssembling(
      recipeOutput,
      baseName + "_1",
      List.of(
        ingredient(Ingredient.of(ModItems.BLANK_SUITE_MODULE.get()), 1),
        ingredient(Ingredient.of(ModItemTags.INGOTS_CORACONIC), 2),
        ingredient(Ingredient.of(ModItemTags.CIRCUITS_ADVANCED), 1),
        mk1FeatureA,
        mk1FeatureB
      ),
      new ItemStack(mk1, 1),
      8_000,
      60
    );

    acceptAssembling(
      recipeOutput,
      baseName + "_2",
      List.of(
        ingredient(Ingredient.of(mk1), 1),
        ingredient(Ingredient.of(ModItems.RESONANCE_MODULE_COUPLER.get()), 1),
        ingredient(Ingredient.of(ModItemTags.INGOTS_AVIRACONIC), 2),
        ingredient(Ingredient.of(ModItemTags.CIRCUITS_ELITE), 1),
        mk2Feature
      ),
      new ItemStack(mk2, 1),
      32_000,
      80
    );

    acceptAssembling(
      recipeOutput,
      baseName + "_3",
      List.of(
        ingredient(Ingredient.of(mk2), 1),
        ingredient(Ingredient.of(ModItems.RESONANCE_MODULE_COUPLER.get()), 2),
        ingredient(Ingredient.of(ModItemTags.INGOTS_EMBERACONIC), 2),
        ingredient(Ingredient.of(ModItemTags.CIRCUITS_ULTIMATE), 1),
        mk3Feature
      ),
      new ItemStack(mk3, 1),
      128_000,
      120
    );
  }

  private static InstrumentAssemblingIngredient ingredient(
    Ingredient ingredient,
    int count
  ) {
    return new InstrumentAssemblingIngredient(ingredient, count);
  }

  private static void acceptAssembling(
    RecipeOutput recipeOutput,
    String recipeName,
    List<InstrumentAssemblingIngredient> ingredients,
    ItemStack result,
    int energy,
    int time
  ) {
    recipeOutput.accept(
      ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        "instrument_assembling/" + recipeName
      ),
      new InstrumentAssemblingRecipe(ingredients, result, energy, time),
      null
    );
  }
}
