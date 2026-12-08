/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.datagen.recipe.ae2Compat;

import aestastel.coraconic.CoraconicTech;
import aestastel.coraconic.common.recipe.AlloyingIngredient;
import aestastel.coraconic.common.recipe.CircuitEtchingIngredient;
import aestastel.coraconic.common.recipe.CircuitEtchingRecipe;
import aestastel.coraconic.common.recipe.ItemStackReference;
import aestastel.coraconic.common.recipe.ResonanceCrystallizingRecipe;
import aestastel.coraconic.common.recipe.ResourceLocationIngredient;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.conditions.ModLoadedCondition;

/**
 * AE2 兼容配方生成器。
 *
 * <p>为电路蚀刻仪生成 AE2 处理器兼容配方：印刷处理器电路与印刷硅配合
 * 红石，蚀刻后得到对应的 AE2 处理器。所有 AE2 物品只用 ResourceLocation
 * 表示，数据生成不要求安装 AE2；运行时通过 mod_loaded 条件限制加载，且
 * 不依赖 AE2 编译类。
 *
 * <p>AE2 compatibility recipe provider. It generates circuit etching recipes
 * that combine a printed processor circuit and printed silicon with redstone
 * into the matching AE2 processor. AE2 items are referenced by
 * ResourceLocation only, so data generation works without AE2 installed and no
 * compile-time AE2 dependency is required; a runtime mod_loaded condition
 * guards recipe loading.
 */
public class AE2CompatRecipesProvider extends RecipeProvider {

  /**
   * 创建 AE2 兼容配方生成器。
   *
   * <p>Creates the AE2 compatibility recipe provider.
   *
   * @param output 数据包输出目录 / data pack output
   * @param registries 注册表查询提供者 / registry lookup provider
   */
  public AE2CompatRecipesProvider(
    PackOutput output,
    CompletableFuture<HolderLookup.Provider> registries
  ) {
    super(output, registries);
  }

  @Override
  protected void buildRecipes(RecipeOutput recipeOutput) {
    // 所有兼容配方统一附加 AE2 加载条件，未安装时运行期不加载。
    // All compatibility recipes share the AE2 mod_loaded condition, so they
    // are skipped at runtime when AE2 is absent.
    RecipeOutput compatOutput = recipeOutput.withConditions(
      new ModLoadedCondition("ae2")
    );

    // 三种处理器共用同一结构：印刷电路 + 红石 + 印刷硅。
    // All three processors share the same shape: printed circuit, redstone,
    // and printed silicon.
    compatOutput.accept(
      ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        "ae2_compat/logic_processor"
      ),
      new CircuitEtchingRecipe(
        List.of(
          new CircuitEtchingIngredient(
            ResourceLocationIngredient.of(
              ResourceLocation.fromNamespaceAndPath(
                "ae2",
                "printed_logic_processor"
              )
            ),
            1
          ),
          new CircuitEtchingIngredient(Ingredient.of(Items.REDSTONE), 1),
          new CircuitEtchingIngredient(
            ResourceLocationIngredient.of(
              ResourceLocation.fromNamespaceAndPath("ae2", "printed_silicon")
            ),
            1
          )
        ),
        new ItemStackReference(
          ResourceLocation.fromNamespaceAndPath("ae2", "logic_processor"),
          1
        ),
        6_400,
        50
      ),
      null
    );
    compatOutput.accept(
      ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        "ae2_compat/calculation_processor"
      ),
      new CircuitEtchingRecipe(
        List.of(
          new CircuitEtchingIngredient(
            ResourceLocationIngredient.of(
              ResourceLocation.fromNamespaceAndPath(
                "ae2",
                "printed_calculation_processor"
              )
            ),
            1
          ),
          new CircuitEtchingIngredient(Ingredient.of(Items.REDSTONE), 1),
          new CircuitEtchingIngredient(
            ResourceLocationIngredient.of(
              ResourceLocation.fromNamespaceAndPath("ae2", "printed_silicon")
            ),
            1
          )
        ),
        new ItemStackReference(
          ResourceLocation.fromNamespaceAndPath("ae2", "calculation_processor"),
          1
        ),
        6_400,
        50
      ),
      null
    );
    compatOutput.accept(
      ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        "ae2_compat/engineering_processor"
      ),
      new CircuitEtchingRecipe(
        List.of(
          new CircuitEtchingIngredient(
            ResourceLocationIngredient.of(
              ResourceLocation.fromNamespaceAndPath(
                "ae2",
                "printed_engineering_processor"
              )
            ),
            1
          ),
          new CircuitEtchingIngredient(Ingredient.of(Items.REDSTONE), 1),
          new CircuitEtchingIngredient(
            ResourceLocationIngredient.of(
              ResourceLocation.fromNamespaceAndPath("ae2", "printed_silicon")
            ),
            1
          )
        ),
        new ItemStackReference(
          ResourceLocation.fromNamespaceAndPath("ae2", "engineering_processor"),
          1
        ),
        6_400,
        50
      ),
      null
    );

    compatOutput.accept(
      ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        "ae2_compat/certus_crystal"
      ),
      new ResonanceCrystallizingRecipe(
        List.of(
          new AlloyingIngredient(
            ResourceLocationIngredient.of(
              ResourceLocation.fromNamespaceAndPath(
                "ae2",
                "certus_quartz_crystal"
              )
            ),
            1
          ),
          new AlloyingIngredient(
            ResourceLocationIngredient.of(
              ResourceLocation.fromNamespaceAndPath("ae2", "certus_quartz_dust")
            ),
            1
          )
        ),
        new ItemStackReference(
          ResourceLocation.fromNamespaceAndPath("ae2", "certus_quartz_crystal"),
          2
        ),
        1000,
        150
      ),
      null
    );

    compatOutput.accept(
      ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        "ae2_compat/certus_crystal_from_quartz"
      ),
      new ResonanceCrystallizingRecipe(
        List.of(
          new AlloyingIngredient(
            ResourceLocationIngredient.of(
              ResourceLocation.fromNamespaceAndPath(
                "ae2",
                "certus_quartz_crystal"
              )
            ),
            1
          ),
          new AlloyingIngredient(Ingredient.of(Items.QUARTZ), 1)
        ),
        new ItemStackReference(
          ResourceLocation.fromNamespaceAndPath("ae2", "certus_quartz_crystal"),
          2
        ),
        6400,
        150
      ),
      null
    );
    compatOutput.accept(
      ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        "ae2_compat/certus_crystal_block"
      ),
      new ResonanceCrystallizingRecipe(
        List.of(
          new AlloyingIngredient(
            ResourceLocationIngredient.of(
              ResourceLocation.fromNamespaceAndPath("ae2", "quartz_block")
            ),
            1
          ),
          new AlloyingIngredient(Ingredient.of(Blocks.QUARTZ_BLOCK), 1)
        ),
        new ItemStackReference(
          ResourceLocation.fromNamespaceAndPath("ae2", "quartz_block"),
          2
        ),
        51600,
        150
      ),
      null
    );
  }
}
