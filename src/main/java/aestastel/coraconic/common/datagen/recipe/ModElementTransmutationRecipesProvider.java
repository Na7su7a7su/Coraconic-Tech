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
import aestastel.coraconic.common.item.ModItems;
import aestastel.coraconic.common.recipe.ElementTransmutationIngredient;
import aestastel.coraconic.common.recipe.ElementTransmutationRecipe;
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

/**
 * 元素嬗变仪配方生成器。
 *
 * <p>Element transmutation recipe provider.
 */
public class ModElementTransmutationRecipesProvider extends RecipeProvider {

  public ModElementTransmutationRecipesProvider(
    PackOutput output,
    CompletableFuture<HolderLookup.Provider> registries
  ) {
    super(output, registries);
  }

  @Override
  protected void buildRecipes(RecipeOutput recipeOutput) {
    // 1. 核龙元素 ×16（来自基础岩石与红石）
    register(
      recipeOutput,
      "coraconic_element",
      List.of(
        new ElementTransmutationIngredient(Ingredient.of(Items.STONE), 8),
        new ElementTransmutationIngredient(Ingredient.of(Items.REDSTONE), 1)
      ),
      new ItemStack(ModItems.CORACONIC_ELEMENT.get(), 16),
      160_000,
      60
    );

    // 2. 腾龙元素 ×16（16×核龙元素 + 3×龙息结晶 + 2×烈焰粉）
    register(
      recipeOutput,
      "aviraconic_element",
      List.of(
        new ElementTransmutationIngredient(
          Ingredient.of(ModItems.CORACONIC_ELEMENT.get()),
          16
        ),
        new ElementTransmutationIngredient(
          Ingredient.of(ModItems.DRAGON_BREATH_CRYSTAL.get()),
          3
        ),
        new ElementTransmutationIngredient(
          Ingredient.of(Items.BLAZE_POWDER),
          2
        )
      ),
      new ItemStack(ModItems.AVIRACONIC_ELEMENT.get(), 16),
      640_000,
      80
    );

    // 3. 黄昏之羽 ×1（烬龙元素的前置来源）
    register(
      recipeOutput,
      "plume_of_dusk",
      List.of(
        new ElementTransmutationIngredient(Ingredient.of(Items.FEATHER), 4),
        new ElementTransmutationIngredient(
          Ingredient.of(Items.PHANTOM_MEMBRANE),
          1
        ),
        new ElementTransmutationIngredient(Ingredient.of(Items.ENDER_PEARL), 1),
        new ElementTransmutationIngredient(
          Ingredient.of(Items.GLOWSTONE_DUST),
          2
        )
      ),
      new ItemStack(ModItems.PLUME_OF_DUSK.get(), 1),
      640_000,
      100
    );

    // 4. 烬龙元素 ×16（16×腾龙元素 + 3×黄昏之羽）
    register(
      recipeOutput,
      "emberaconic_element",
      List.of(
        new ElementTransmutationIngredient(
          Ingredient.of(ModItems.AVIRACONIC_ELEMENT.get()),
          16
        ),
        new ElementTransmutationIngredient(
          Ingredient.of(ModItems.PLUME_OF_DUSK.get()),
          3
        )
      ),
      new ItemStack(ModItems.EMBERACONIC_ELEMENT.get(), 16),
      1_280_000,
      100
    );

    // 4b. 穹龙元素 ×16（16×烬龙元素 + 4×高能中微子团簇 + 2×高能物质团）
    register(
      recipeOutput,
      "astraconic_element",
      List.of(
        new ElementTransmutationIngredient(
          Ingredient.of(ModItems.EMBERACONIC_ELEMENT.get()),
          16
        ),
        new ElementTransmutationIngredient(
          Ingredient.of(ModItems.HIGH_ENERGY_NEUTRINO_CLUSTER.get()),
          4
        ),
        new ElementTransmutationIngredient(
          Ingredient.of(ModItems.HIGH_ENERGY_MATTER_CLUSTER.get()),
          2
        )
      ),
      new ItemStack(ModItems.ASTRACONIC_ELEMENT.get(), 16),
      5_120_000,
      160
    );

    // 5. 烬龙钻石结构晶体 ×1
    register(
      recipeOutput,
      "emberaconic_diamond_structured_crystal",
      List.of(
        new ElementTransmutationIngredient(
          Ingredient.of(ModItems.AVIRACONIC_DIAMOND_STRUCTURED_CRYSTAL.get()),
          1
        ),
        new ElementTransmutationIngredient(
          Ingredient.of(ModItems.EMBERACONIC_ELEMENT.get()),
          2
        ),
        new ElementTransmutationIngredient(Ingredient.of(Items.DIAMOND), 1),
        new ElementTransmutationIngredient(
          Ingredient.of(Items.BLAZE_POWDER),
          2
        )
      ),
      new ItemStack(ModItems.EMBERACONIC_DIAMOND_STRUCTURED_CRYSTAL.get(), 1),
      2_560_000,
      140
    );

    // 6. 下界合金碎片 ×2
    register(
      recipeOutput,
      "netherite_scrap",
      List.of(
        new ElementTransmutationIngredient(Ingredient.of(Items.IRON_INGOT), 4),
        new ElementTransmutationIngredient(Ingredient.of(Items.GOLD_INGOT), 2),
        new ElementTransmutationIngredient(Ingredient.of(Items.OBSIDIAN), 2),
        new ElementTransmutationIngredient(
          Ingredient.of(Items.BLAZE_POWDER),
          2
        ),
        new ElementTransmutationIngredient(
          Ingredient.of(ModItems.CORACONIC_ELEMENT.get()),
          1
        )
      ),
      new ItemStack(Items.NETHERITE_SCRAP, 2),
      1_024_000,
      100
    );

    // 7. 回响碎片 ×2
    register(
      recipeOutput,
      "echo_shard",
      List.of(
        new ElementTransmutationIngredient(
          Ingredient.of(Items.AMETHYST_SHARD),
          4
        ),
        new ElementTransmutationIngredient(
          Ingredient.of(Items.LAPIS_LAZULI),
          2
        ),
        new ElementTransmutationIngredient(
          Ingredient.of(Items.SCULK_CATALYST),
          1
        ),
        new ElementTransmutationIngredient(
          Ingredient.of(ModItems.CORACONIC_ELEMENT.get()),
          2
        )
      ),
      new ItemStack(Items.ECHO_SHARD, 2),
      1_600_000,
      120
    );

    // 8. 潜影壳 ×2（保持不变）
    register(
      recipeOutput,
      "shulker_shell",
      List.of(
        new ElementTransmutationIngredient(
          Ingredient.of(Items.PURPUR_BLOCK),
          4
        ),
        new ElementTransmutationIngredient(Ingredient.of(Items.ENDER_PEARL), 4),
        new ElementTransmutationIngredient(
          Ingredient.of(Items.CHORUS_FRUIT),
          4
        ),
        new ElementTransmutationIngredient(
          Ingredient.of(ModItems.CORACONIC_ELEMENT.get()),
          2
        )
      ),
      new ItemStack(Items.SHULKER_SHELL, 2),
      3_200_000,
      160
    );

    // 9. 下界之星 ×1
    register(
      recipeOutput,
      "nether_star",
      List.of(
        new ElementTransmutationIngredient(Ingredient.of(Items.SOUL_SAND), 4),
        new ElementTransmutationIngredient(
          Ingredient.of(Items.WITHER_SKELETON_SKULL),
          3
        ),
        new ElementTransmutationIngredient(
          Ingredient.of(ModItems.CORACONIC_ELEMENT.get()),
          2
        )
      ),
      new ItemStack(Items.NETHER_STAR, 1),
      102_400,
      120
    );

    // 10. 海洋之心 ×1（保持不变）
    register(
      recipeOutput,
      "heart_of_the_sea",
      List.of(
        new ElementTransmutationIngredient(
          Ingredient.of(Items.NAUTILUS_SHELL),
          2
        ),
        new ElementTransmutationIngredient(
          Ingredient.of(Items.PRISMARINE_CRYSTALS),
          4
        ),
        new ElementTransmutationIngredient(Ingredient.of(Items.DIAMOND), 2),
        new ElementTransmutationIngredient(
          Ingredient.of(ModItems.CORACONIC_ELEMENT.get()),
          2
        )
      ),
      new ItemStack(Items.HEART_OF_THE_SEA, 1),
      2_560_000,
      140
    );

    // 11. 复活薄荷 ×1（1×黄昏羽毛 + 1×金苹果）
    register(
      recipeOutput,
      "revival_mint",
      List.of(
        new ElementTransmutationIngredient(
          Ingredient.of(ModItems.PLUME_OF_DUSK.get()),
          1
        ),
        new ElementTransmutationIngredient(Ingredient.of(Items.GOLDEN_APPLE), 1)
      ),
      new ItemStack(ModItems.REVIVAL_MINT.get(), 1),
      1_280_000,
      100
    );

    // 12. 高能中微子团簇 ×5（2×高能物质团 + 4×中微子气凝胶）
    register(
      recipeOutput,
      "high_energy_neutrino_cluster",
      List.of(
        new ElementTransmutationIngredient(
          Ingredient.of(ModItems.HIGH_ENERGY_MATTER_CLUSTER.get()),
          2
        ),
        new ElementTransmutationIngredient(
          Ingredient.of(ModItems.NEUTRINO_AEROGEL.get()),
          4
        )
      ),
      new ItemStack(ModItems.HIGH_ENERGY_NEUTRINO_CLUSTER.get(), 5),
      2_560_000,
      140
    );
  }

  private static void register(
    RecipeOutput recipeOutput,
    String name,
    List<ElementTransmutationIngredient> ingredients,
    ItemStack result,
    int energy,
    int time
  ) {
    recipeOutput.accept(
      ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        "element_transmutation/" + name
      ),
      new ElementTransmutationRecipe(ingredients, result, energy, time),
      null
    );
  }
}
