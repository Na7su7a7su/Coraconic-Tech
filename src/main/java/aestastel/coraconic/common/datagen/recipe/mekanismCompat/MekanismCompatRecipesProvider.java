/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.datagen.recipe.mekanismCompat;

import aestastel.coraconic.CoraconicTech;
import aestastel.coraconic.common.recipe.AlloyingIngredient;
import aestastel.coraconic.common.recipe.AlloyingRecipe;
import aestastel.coraconic.common.recipe.CircuitEtchingIngredient;
import aestastel.coraconic.common.recipe.CircuitEtchingRecipe;
import aestastel.coraconic.common.recipe.CrushingRecipe;
import aestastel.coraconic.common.recipe.ExtractionSeparationRecipe;
import aestastel.coraconic.common.recipe.FluidCrystallizingRecipe;
import aestastel.coraconic.common.recipe.ItemStackReference;
import aestastel.coraconic.common.recipe.ResourceLocationIngredient;
import aestastel.coraconic.common.tag.ModItemTags;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.conditions.ModLoadedCondition;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

/**
 * Mekanism 兼容配方生成器。
 *
 * <p>数据生成阶段无条件输出配方，跨模组物品只用 ResourceLocation 表示；
 * 运行时通过 mod_loaded 条件限制加载，不依赖 Mekanism 编译类。
 *
 * <p>Mekanism compatibility recipe provider. Recipes are always generated and
 * modded items are referenced by ResourceLocation only; a runtime mod_loaded
 * condition guards loading without a compile-time Mekanism dependency.
 */
public class MekanismCompatRecipesProvider extends RecipeProvider {

  public MekanismCompatRecipesProvider(
    PackOutput output,
    CompletableFuture<HolderLookup.Provider> registries
  ) {
    super(output, registries);
  }

  @Override
  protected void buildRecipes(RecipeOutput recipeOutput) {
    RecipeOutput compatOutput = recipeOutput.withConditions(
      new ModLoadedCondition("mekanism")
    );
    compatOutput.accept(
      ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        "mekanism_compat/alloy_infused"
      ),
      new AlloyingRecipe(
        List.of(
          new AlloyingIngredient(Ingredient.of(Items.COPPER_INGOT), 4),
          new AlloyingIngredient(Ingredient.of(Items.REDSTONE), 1)
        ),
        new ItemStackReference(
          ResourceLocation.fromNamespaceAndPath("mekanism", "alloy_infused"),
          4
        ),
        6_400,
        50
      ),
      null
    );
    compatOutput.accept(
      ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        "mekanism_compat/alloy_reinforced"
      ),
      new AlloyingRecipe(
        List.of(
          new AlloyingIngredient(
            ResourceLocationIngredient.of(
              ResourceLocation.fromNamespaceAndPath("mekanism", "alloy_infused")
            ),
            4
          ),
          new AlloyingIngredient(Ingredient.of(Items.DIAMOND), 1)
        ),
        new ItemStackReference(
          ResourceLocation.fromNamespaceAndPath("mekanism", "alloy_reinforced"),
          4
        ),
        6_400,
        60
      ),
      null
    );
    compatOutput.accept(
      ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        "mekanism_compat/alloy_atomic"
      ),
      new AlloyingRecipe(
        List.of(
          new AlloyingIngredient(
            ResourceLocationIngredient.of(
              ResourceLocation.fromNamespaceAndPath(
                "mekanism",
                "alloy_reinforced"
              )
            ),
            4
          ),
          new AlloyingIngredient(
            ResourceLocationIngredient.of(
              ResourceLocation.fromNamespaceAndPath(
                "mekanism",
                "dust_refined_obsidian"
              )
            ),
            1
          )
        ),
        new ItemStackReference(
          ResourceLocation.fromNamespaceAndPath("mekanism", "alloy_atomic"),
          4
        ),
        6_400,
        60
      ),
      null
    );
    compatOutput.accept(
      ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        "mekanism_compat/basic_control_circuit"
      ),
      new CircuitEtchingRecipe(
        List.of(
          new CircuitEtchingIngredient(
            ResourceLocationIngredient.of(
              ResourceLocation.fromNamespaceAndPath("mekanism", "ingot_osmium")
            ),
            8
          ),
          new CircuitEtchingIngredient(Ingredient.of(Items.REDSTONE), 1)
        ),
        new ItemStackReference(
          ResourceLocation.fromNamespaceAndPath(
            "mekanism",
            "basic_control_circuit"
          ),
          8
        ),
        51200,
        50
      ),
      null
    );
    compatOutput.accept(
      ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        "mekanism_compat/advanced_control_circuit"
      ),
      new CircuitEtchingRecipe(
        List.of(
          new CircuitEtchingIngredient(
            ResourceLocationIngredient.of(
              ResourceLocation.fromNamespaceAndPath(
                "mekanism",
                "basic_control_circuit"
              )
            ),
            8
          ),
          new CircuitEtchingIngredient(Ingredient.of(Items.REDSTONE), 1)
        ),
        new ItemStackReference(
          ResourceLocation.fromNamespaceAndPath(
            "mekanism",
            "advanced_control_circuit"
          ),
          8
        ),
        51200,
        50
      ),
      null
    );
    compatOutput.accept(
      ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        "mekanism_compat/elite_control_circuit"
      ),
      new CircuitEtchingRecipe(
        List.of(
          new CircuitEtchingIngredient(
            ResourceLocationIngredient.of(
              ResourceLocation.fromNamespaceAndPath(
                "mekanism",
                "advanced_control_circuit"
              )
            ),
            8
          ),
          new CircuitEtchingIngredient(Ingredient.of(Items.DIAMOND), 1)
        ),
        new ItemStackReference(
          ResourceLocation.fromNamespaceAndPath(
            "mekanism",
            "elite_control_circuit"
          ),
          8
        ),
        51200,
        50
      ),
      null
    );
    compatOutput.accept(
      ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        "mekanism_compat/ultimate_control_circuit"
      ),
      new CircuitEtchingRecipe(
        List.of(
          new CircuitEtchingIngredient(
            ResourceLocationIngredient.of(
              ResourceLocation.fromNamespaceAndPath(
                "mekanism",
                "elite_control_circuit"
              )
            ),
            8
          ),
          new CircuitEtchingIngredient(
            ResourceLocationIngredient.of(
              ResourceLocation.fromNamespaceAndPath(
                "mekanism",
                "dust_refined_obsidian"
              )
            ),
            1
          )
        ),
        new ItemStackReference(
          ResourceLocation.fromNamespaceAndPath(
            "mekanism",
            "ultimate_control_circuit"
          ),
          8
        ),
        51200,
        50
      ),
      null
    );
    compatOutput.accept(
      ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        "mekanism_compat/fluid_crystallizing_lithium"
      ),
      new FluidCrystallizingRecipe(
        sizedModFluid(
          ResourceLocation.fromNamespaceAndPath("mekanism", "lithium"),
          ResourceLocation.fromNamespaceAndPath("c", "lithium"),
          100
        ),
        new ItemStackReference(
          ResourceLocation.fromNamespaceAndPath("mekanism", "dust_lithium"),
          1
        ),
        12_800,
        60
      ),
      null
    );
    compatOutput.accept(
      ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        "mekanism_compat/fluid_crystallizing_brine"
      ),
      new FluidCrystallizingRecipe(
        sizedModFluid(
          ResourceLocation.fromNamespaceAndPath("mekanism", "brine"),
          ResourceLocation.fromNamespaceAndPath("c", "brine"),
          15
        ),
        new ItemStackReference(
          ResourceLocation.fromNamespaceAndPath("mekanism", "salt"),
          1
        ),
        3_200,
        40
      ),
      null
    );

    // 浓缩锇矿 / 浓缩铀矿：萃取分离（1 矿石 -> 3 浓缩矿，1 粗矿 -> 2 浓缩矿）与粉碎（1 浓缩矿 -> 1 对应金属粉）
    registerEnrichedMekOreChain(
      compatOutput,
      "osmium",
      ModItemTags.ENRICHED_ORES_OSMIUM
    );
    registerEnrichedMekOreChain(
      compatOutput,
      "uranium",
      ModItemTags.ENRICHED_ORES_URANIUM
    );
  }

  private static void registerEnrichedMekOreChain(
    RecipeOutput compatOutput,
    String material,
    net.minecraft.tags.TagKey<net.minecraft.world.item.Item> enrichedOreTag
  ) {
    net.minecraft.tags.TagKey<net.minecraft.world.item.Item> oreTag =
      net.minecraft.tags.ItemTags.create(
        ResourceLocation.fromNamespaceAndPath("c", "ores/" + material)
      );
    net.minecraft.tags.TagKey<net.minecraft.world.item.Item> rawTag =
      net.minecraft.tags.ItemTags.create(
        ResourceLocation.fromNamespaceAndPath("c", "raw_materials/" + material)
      );
    ResourceLocation enrichedId = ResourceLocation.fromNamespaceAndPath(
      CoraconicTech.MODID,
      "enriched_" + material + "_ore"
    );
    compatOutput.accept(
      ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        "mekanism_compat/extraction_separation_" + material + "_ore_to_enriched"
      ),
      new ExtractionSeparationRecipe(
        Ingredient.of(oreTag),
        new ItemStackReference(enrichedId, 3),
        800,
        40
      ),
      null
    );
    compatOutput.accept(
      ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        "mekanism_compat/extraction_separation_raw_" + material + "_to_enriched"
      ),
      new ExtractionSeparationRecipe(
        Ingredient.of(rawTag),
        new ItemStackReference(enrichedId, 2),
        800,
        40
      ),
      null
    );
    compatOutput.accept(
      ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        "mekanism_compat/crushing_enriched_" + material + "_ore_to_dust"
      ),
      new CrushingRecipe(
        Ingredient.of(enrichedOreTag),
        new ItemStackReference(
          ResourceLocation.fromNamespaceAndPath("mekanism", "dust_" + material),
          1
        ),
        200,
        20
      ),
      null
    );
  }

  private static SizedFluidIngredient sizedModFluid(
    ResourceLocation fluidId,
    ResourceLocation fallbackTagId,
    int amount
  ) {
    return BuiltInRegistries.FLUID.getOptional(fluidId)
      .map(fluid -> SizedFluidIngredient.of(fluid, amount))
      .orElseGet(() ->
        SizedFluidIngredient.of(FluidTags.create(fallbackTagId), amount)
      );
  }
}
