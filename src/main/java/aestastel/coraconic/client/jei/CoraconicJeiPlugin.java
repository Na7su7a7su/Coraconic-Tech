/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.client.jei;

import aestastel.coraconic.CoraconicTech;
import aestastel.coraconic.common.block.ModBlocks;
import aestastel.coraconic.common.mining.voidextractor.VoidMiningPool;
import aestastel.coraconic.common.mining.voidextractor.VoidMiningPoolManager;
import aestastel.coraconic.common.recipe.AlloyingRecipe;
import aestastel.coraconic.common.recipe.CircuitEtchingRecipe;
import aestastel.coraconic.common.recipe.CrushingRecipe;
import aestastel.coraconic.common.recipe.ElementTransmutationRecipe;
import aestastel.coraconic.common.recipe.ExtractionSeparationRecipe;
import aestastel.coraconic.common.recipe.FluidCrystallizingRecipe;
import aestastel.coraconic.common.recipe.SolidLiquefyingRecipe;
import aestastel.coraconic.common.recipe.InstrumentAssemblingRecipe;
import aestastel.coraconic.common.recipe.ModRecipes;
import aestastel.coraconic.common.recipe.ResonanceCrystallizingRecipe;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.level.Level;

@JeiPlugin
public class CoraconicJeiPlugin implements IModPlugin {

  public static final RecipeType<
    RecipeHolder<AlloyingRecipe>
  > ALLOYING_RECIPE_TYPE = RecipeType.createRecipeHolderType(
    ResourceLocation.fromNamespaceAndPath(
      CoraconicTech.MODID,
      "alloying"
    )
  );

  public static final RecipeType<
    RecipeHolder<ResonanceCrystallizingRecipe>
  > RESONANCE_CRYSTALLIZING_RECIPE_TYPE = RecipeType.createRecipeHolderType(
    ResourceLocation.fromNamespaceAndPath(
      CoraconicTech.MODID,
      "resonance_crystallizing"
    )
  );

  public static final RecipeType<
    RecipeHolder<InstrumentAssemblingRecipe>
  > INSTRUMENT_ASSEMBLING_RECIPE_TYPE =
    RecipeType.createRecipeHolderType(
      ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        "instrument_assembling"
      )
    );

  public static final RecipeType<
    RecipeHolder<ElementTransmutationRecipe>
  > ELEMENT_TRANSMUTATION_RECIPE_TYPE =
    RecipeType.createRecipeHolderType(
      ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        "element_transmutation"
      )
    );

  public static final RecipeType<
    RecipeHolder<FluidCrystallizingRecipe>
  > FLUID_CRYSTALLIZING_RECIPE_TYPE = RecipeType.createRecipeHolderType(
    ResourceLocation.fromNamespaceAndPath(
      CoraconicTech.MODID,
      "fluid_crystallizing"
    )
  );

  public static final RecipeType<
    RecipeHolder<SolidLiquefyingRecipe>
  > SOLID_LIQUEFYING_RECIPE_TYPE = RecipeType.createRecipeHolderType(
    ResourceLocation.fromNamespaceAndPath(
      CoraconicTech.MODID,
      "solid_liquefying"
    )
  );

  public static final RecipeType<
    RecipeHolder<CircuitEtchingRecipe>
  > CIRCUIT_ETCHING_RECIPE_TYPE = RecipeType.createRecipeHolderType(
    ResourceLocation.fromNamespaceAndPath(
      CoraconicTech.MODID,
      "circuit_etching"
    )
  );

  public static final RecipeType<
    RecipeHolder<CrushingRecipe>
  > CRUSHING_RECIPE_TYPE = RecipeType.createRecipeHolderType(
    ResourceLocation.fromNamespaceAndPath(
      CoraconicTech.MODID,
      "crushing"
    )
  );

  public static final RecipeType<
    RecipeHolder<ExtractionSeparationRecipe>
  > EXTRACTION_SEPARATION_RECIPE_TYPE = RecipeType.createRecipeHolderType(
    ResourceLocation.fromNamespaceAndPath(
      CoraconicTech.MODID,
      "extraction_separation"
    )
  );

  public static final RecipeType<
    RecipeHolder<SmeltingRecipe>
  > SMELTING_METALLURGY_RECIPE_TYPE = RecipeType.createRecipeHolderType(
    ResourceLocation.fromNamespaceAndPath(
      CoraconicTech.MODID,
      "smelting_metallurgy"
    )
  );

  public static final RecipeType<
    VoidMiningJeiCategory.VoidMiningJeiEntry
  > VOID_MINING_RECIPE_TYPE = RecipeType.create(
    CoraconicTech.MODID,
    "void_mining",
    VoidMiningJeiCategory.VoidMiningJeiEntry.class
  );

  @Override
  public ResourceLocation getPluginUid() {
    return ResourceLocation.fromNamespaceAndPath(
      CoraconicTech.MODID,
      "jei_plugin"
    );
  }

  @Override
  public void registerCategories(
    IRecipeCategoryRegistration registration
  ) {
    registration.addRecipeCategories(
      new AlloyingRecipeCategory(
        registration.getJeiHelpers().getGuiHelper()
      ),
      new ResonanceCrystallizingRecipeCategory(
        registration.getJeiHelpers().getGuiHelper()
      ),
      new InstrumentAssemblingRecipeCategory(
        registration.getJeiHelpers().getGuiHelper()
      ),
      new ElementTransmutationRecipeCategory(
        registration.getJeiHelpers().getGuiHelper()
      ),
      new FluidCrystallizingRecipeCategory(
        registration.getJeiHelpers().getGuiHelper()
      ),
      new SolidLiquefyingRecipeCategory(
        registration.getJeiHelpers().getGuiHelper()
      ),
      new CircuitEtchingRecipeCategory(
        registration.getJeiHelpers().getGuiHelper()
      ),
      new CrushingRecipeCategory(
        registration.getJeiHelpers().getGuiHelper()
      ),
      new ExtractionSeparationRecipeCategory(
        registration.getJeiHelpers().getGuiHelper()
      ),
      new SmeltingMetallurgyRecipeCategory(
        registration.getJeiHelpers().getGuiHelper()
      ),
      new VoidMiningJeiCategory(registration.getJeiHelpers().getGuiHelper())
    );
  }

  @Override
  public void registerRecipes(IRecipeRegistration registration) {
    Level level = Minecraft.getInstance().level;
    if (level == null) {
      return;
    }

    List<RecipeHolder<AlloyingRecipe>> recipes = level
      .getRecipeManager()
      .getAllRecipesFor(ModRecipes.ALLOYING_TYPE.get());
    registration.addRecipes(ALLOYING_RECIPE_TYPE, recipes);

    List<RecipeHolder<ResonanceCrystallizingRecipe>> resonanceRecipes =
      level
        .getRecipeManager()
        .getAllRecipesFor(ModRecipes.RESONANCE_CRYSTALLIZING_TYPE.get());
    registration.addRecipes(
      RESONANCE_CRYSTALLIZING_RECIPE_TYPE,
      resonanceRecipes
    );

    List<RecipeHolder<InstrumentAssemblingRecipe>> instrumentRecipes =
      level
        .getRecipeManager()
        .getAllRecipesFor(
          ModRecipes.INSTRUMENT_ASSEMBLING_TYPE.get()
        );
    registration.addRecipes(
      INSTRUMENT_ASSEMBLING_RECIPE_TYPE,
      instrumentRecipes
    );

    List<RecipeHolder<ElementTransmutationRecipe>> transmutationRecipes =
      level
        .getRecipeManager()
        .getAllRecipesFor(
          ModRecipes.ELEMENT_TRANSMUTATION_TYPE.get()
        );
    registration.addRecipes(
      ELEMENT_TRANSMUTATION_RECIPE_TYPE,
      transmutationRecipes
    );

    List<RecipeHolder<FluidCrystallizingRecipe>> fluidCrystallizingRecipes = level
      .getRecipeManager()
      .getAllRecipesFor(ModRecipes.FLUID_CRYSTALLIZING_TYPE.get());
    registration.addRecipes(
      FLUID_CRYSTALLIZING_RECIPE_TYPE,
      fluidCrystallizingRecipes
    );

    List<RecipeHolder<SolidLiquefyingRecipe>> solidLiquefyingRecipes = level
      .getRecipeManager()
      .getAllRecipesFor(ModRecipes.SOLID_LIQUEFYING_TYPE.get());
    registration.addRecipes(
      SOLID_LIQUEFYING_RECIPE_TYPE,
      solidLiquefyingRecipes
    );

    List<RecipeHolder<CircuitEtchingRecipe>> etchingRecipes = level
      .getRecipeManager()
      .getAllRecipesFor(ModRecipes.CIRCUIT_ETCHING_TYPE.get());
    registration.addRecipes(CIRCUIT_ETCHING_RECIPE_TYPE, etchingRecipes);

    List<RecipeHolder<CrushingRecipe>> crushingRecipes = level
      .getRecipeManager()
      .getAllRecipesFor(ModRecipes.CRUSHING_TYPE.get());
    registration.addRecipes(CRUSHING_RECIPE_TYPE, crushingRecipes);

    List<RecipeHolder<ExtractionSeparationRecipe>> extractionRecipes = level
      .getRecipeManager()
      .getAllRecipesFor(ModRecipes.EXTRACTION_SEPARATION_TYPE.get());
    registration.addRecipes(
      EXTRACTION_SEPARATION_RECIPE_TYPE,
      extractionRecipes
    );

    List<RecipeHolder<SmeltingRecipe>> smeltingRecipes = level
      .getRecipeManager()
      .getAllRecipesFor(
        net.minecraft.world.item.crafting.RecipeType.SMELTING
      );
    registration.addRecipes(
      SMELTING_METALLURGY_RECIPE_TYPE,
      smeltingRecipes
    );

    List<VoidMiningJeiCategory.VoidMiningJeiEntry> voidEntries = new ArrayList<>();
    for (Map.Entry<ResourceLocation, VoidMiningPool> poolEntry : VoidMiningPoolManager
      .getInstance()
      .getAllPools()
      .entrySet()) {
      VoidMiningPool pool = poolEntry.getValue();
      long totalWeight = 0L;
      for (VoidMiningPool.Entry e : pool.entries()) {
        if (e.isValidRuntimeEntry()) {
          totalWeight += e.weight();
        }
      }
      if (totalWeight <= 0L) {
        continue;
      }
      for (VoidMiningPool.Entry e : pool.entries()) {
        if (!e.isValidRuntimeEntry()) {
          continue;
        }
        double pct = (e.weight() * 100.0D) / totalWeight;
        voidEntries.add(
          new VoidMiningJeiCategory.VoidMiningJeiEntry(
            pool.dimension(),
            new ItemStack(e.resolveNormalItem()),
            new ItemStack(e.resolveOreBlockItem()),
            e.minProfile(),
            e.weight(),
            pct,
            e.minCount(),
            e.maxCount()
          )
        );
      }
    }
    registration.addRecipes(VOID_MINING_RECIPE_TYPE, voidEntries);
  }

  @Override
  public void registerRecipeCatalysts(
    IRecipeCatalystRegistration registration
  ) {
    registration.addRecipeCatalyst(
      new ItemStack(ModBlocks.ALLOYING_MACHINE_PRIMITIVE.get()),
      ALLOYING_RECIPE_TYPE
    );
    registration.addRecipeCatalyst(
      new ItemStack(ModBlocks.ALLOYING_MACHINE_ENHANCED.get()),
      ALLOYING_RECIPE_TYPE
    );
    registration.addRecipeCatalyst(
      new ItemStack(ModBlocks.ALLOYING_MACHINE_ASCENDANT.get()),
      ALLOYING_RECIPE_TYPE
    );
    registration.addRecipeCatalyst(
      new ItemStack(ModBlocks.ALLOYING_MACHINE_SUPERIOR.get()),
      ALLOYING_RECIPE_TYPE
    );
    registration.addRecipeCatalyst(
      new ItemStack(
        ModBlocks.RESONANCE_CRYSTALLIZING_MACHINE_PRIMITIVE.get()
      ),
      RESONANCE_CRYSTALLIZING_RECIPE_TYPE
    );
    registration.addRecipeCatalyst(
      new ItemStack(ModBlocks.RESONANCE_CRYSTALLIZING_MACHINE_ENHANCED.get()),
      RESONANCE_CRYSTALLIZING_RECIPE_TYPE
    );
    registration.addRecipeCatalyst(
      new ItemStack(
        ModBlocks.RESONANCE_CRYSTALLIZING_MACHINE_ASCENDANT.get()
      ),
      RESONANCE_CRYSTALLIZING_RECIPE_TYPE
    );
    registration.addRecipeCatalyst(
      new ItemStack(ModBlocks.RESONANCE_CRYSTALLIZING_MACHINE_SUPERIOR.get()),
      RESONANCE_CRYSTALLIZING_RECIPE_TYPE
    );
    registration.addRecipeCatalyst(
      new ItemStack(ModBlocks.INSTRUMENT_ASSEMBLING_MACHINE_PRIMITIVE.get()),
      INSTRUMENT_ASSEMBLING_RECIPE_TYPE
    );
    registration.addRecipeCatalyst(
      new ItemStack(ModBlocks.INSTRUMENT_ASSEMBLING_MACHINE_ENHANCED.get()),
      INSTRUMENT_ASSEMBLING_RECIPE_TYPE
    );
    registration.addRecipeCatalyst(
      new ItemStack(ModBlocks.INSTRUMENT_ASSEMBLING_MACHINE_ASCENDANT.get()),
      INSTRUMENT_ASSEMBLING_RECIPE_TYPE
    );
    registration.addRecipeCatalyst(
      new ItemStack(ModBlocks.INSTRUMENT_ASSEMBLING_MACHINE_SUPERIOR.get()),
      INSTRUMENT_ASSEMBLING_RECIPE_TYPE
    );
    registration.addRecipeCatalyst(
      new ItemStack(ModBlocks.ELEMENT_TRANSMUTATION_MACHINE.get()),
      ELEMENT_TRANSMUTATION_RECIPE_TYPE
    );
    registration.addRecipeCatalyst(
      new ItemStack(ModBlocks.FLUID_CRYSTALLIZING_MACHINE_PRIMITIVE.get()),
      FLUID_CRYSTALLIZING_RECIPE_TYPE
    );
    registration.addRecipeCatalyst(
      new ItemStack(ModBlocks.FLUID_CRYSTALLIZING_MACHINE_ENHANCED.get()),
      FLUID_CRYSTALLIZING_RECIPE_TYPE
    );
    registration.addRecipeCatalyst(
      new ItemStack(ModBlocks.FLUID_CRYSTALLIZING_MACHINE_ASCENDANT.get()),
      FLUID_CRYSTALLIZING_RECIPE_TYPE
    );
    registration.addRecipeCatalyst(
      new ItemStack(ModBlocks.FLUID_CRYSTALLIZING_MACHINE_SUPERIOR.get()),
      FLUID_CRYSTALLIZING_RECIPE_TYPE
    );
    registration.addRecipeCatalyst(
      new ItemStack(ModBlocks.SOLID_LIQUEFIER_PRIMITIVE.get()),
      SOLID_LIQUEFYING_RECIPE_TYPE
    );
    registration.addRecipeCatalyst(
      new ItemStack(ModBlocks.SOLID_LIQUEFIER_ENHANCED.get()),
      SOLID_LIQUEFYING_RECIPE_TYPE
    );
    registration.addRecipeCatalyst(
      new ItemStack(ModBlocks.SOLID_LIQUEFIER_ASCENDANT.get()),
      SOLID_LIQUEFYING_RECIPE_TYPE
    );
    registration.addRecipeCatalyst(
      new ItemStack(ModBlocks.SOLID_LIQUEFIER_SUPERIOR.get()),
      SOLID_LIQUEFYING_RECIPE_TYPE
    );
    registration.addRecipeCatalyst(
      new ItemStack(ModBlocks.CIRCUIT_ETCHING_MACHINE_PRIMITIVE.get()),
      CIRCUIT_ETCHING_RECIPE_TYPE
    );
    registration.addRecipeCatalyst(
      new ItemStack(ModBlocks.CIRCUIT_ETCHING_MACHINE_ENHANCED.get()),
      CIRCUIT_ETCHING_RECIPE_TYPE
    );
    registration.addRecipeCatalyst(
      new ItemStack(ModBlocks.CIRCUIT_ETCHING_MACHINE_ASCENDANT.get()),
      CIRCUIT_ETCHING_RECIPE_TYPE
    );
    registration.addRecipeCatalyst(
      new ItemStack(ModBlocks.CIRCUIT_ETCHING_MACHINE_SUPERIOR.get()),
      CIRCUIT_ETCHING_RECIPE_TYPE
    );
    registration.addRecipeCatalyst(
      new ItemStack(ModBlocks.CRUSHING_MACHINE_PRIMITIVE.get()),
      CRUSHING_RECIPE_TYPE
    );
    registration.addRecipeCatalyst(
      new ItemStack(ModBlocks.CRUSHING_MACHINE_ENHANCED.get()),
      CRUSHING_RECIPE_TYPE
    );
    registration.addRecipeCatalyst(
      new ItemStack(ModBlocks.CRUSHING_MACHINE_ASCENDANT.get()),
      CRUSHING_RECIPE_TYPE
    );
    registration.addRecipeCatalyst(
      new ItemStack(ModBlocks.CRUSHING_MACHINE_SUPERIOR.get()),
      CRUSHING_RECIPE_TYPE
    );
    registration.addRecipeCatalyst(
      new ItemStack(ModBlocks.EXTRACTION_SEPARATOR_PRIMITIVE.get()),
      EXTRACTION_SEPARATION_RECIPE_TYPE
    );
    registration.addRecipeCatalyst(
      new ItemStack(ModBlocks.EXTRACTION_SEPARATOR_ENHANCED.get()),
      EXTRACTION_SEPARATION_RECIPE_TYPE
    );
    registration.addRecipeCatalyst(
      new ItemStack(ModBlocks.EXTRACTION_SEPARATOR_ASCENDANT.get()),
      EXTRACTION_SEPARATION_RECIPE_TYPE
    );
    registration.addRecipeCatalyst(
      new ItemStack(ModBlocks.EXTRACTION_SEPARATOR_SUPERIOR.get()),
      EXTRACTION_SEPARATION_RECIPE_TYPE
    );
    registration.addRecipeCatalyst(
      new ItemStack(ModBlocks.SMELTING_METALLURGY_MACHINE_PRIMITIVE.get()),
      RecipeTypes.SMELTING
    );
    registration.addRecipeCatalyst(
      new ItemStack(ModBlocks.SMELTING_METALLURGY_MACHINE_ENHANCED.get()),
      RecipeTypes.SMELTING
    );
    registration.addRecipeCatalyst(
      new ItemStack(ModBlocks.SMELTING_METALLURGY_MACHINE_ASCENDANT.get()),
      RecipeTypes.SMELTING
    );
    registration.addRecipeCatalyst(
      new ItemStack(ModBlocks.SMELTING_METALLURGY_MACHINE_SUPERIOR.get()),
      RecipeTypes.SMELTING
    );
    registration.addRecipeCatalyst(
      new ItemStack(ModBlocks.SMELTING_METALLURGY_MACHINE_PRIMITIVE.get()),
      SMELTING_METALLURGY_RECIPE_TYPE
    );
    registration.addRecipeCatalyst(
      new ItemStack(ModBlocks.SMELTING_METALLURGY_MACHINE_ENHANCED.get()),
      SMELTING_METALLURGY_RECIPE_TYPE
    );
    registration.addRecipeCatalyst(
      new ItemStack(ModBlocks.SMELTING_METALLURGY_MACHINE_ASCENDANT.get()),
      SMELTING_METALLURGY_RECIPE_TYPE
    );
    registration.addRecipeCatalyst(
      new ItemStack(ModBlocks.SMELTING_METALLURGY_MACHINE_SUPERIOR.get()),
      SMELTING_METALLURGY_RECIPE_TYPE
    );
    registration.addRecipeCatalyst(
      new ItemStack(ModBlocks.VOID_EXTRACTOR_CORE_PRIMITIVE.get()),
      VOID_MINING_RECIPE_TYPE
    );
    registration.addRecipeCatalyst(
      new ItemStack(ModBlocks.VOID_EXTRACTOR_CORE_ENHANCED.get()),
      VOID_MINING_RECIPE_TYPE
    );
    registration.addRecipeCatalyst(
      new ItemStack(ModBlocks.VOID_EXTRACTOR_CORE_ASCENDANT.get()),
      VOID_MINING_RECIPE_TYPE
    );
    registration.addRecipeCatalyst(
      new ItemStack(ModBlocks.VOID_EXTRACTOR_CORE_SUPERIOR.get()),
      VOID_MINING_RECIPE_TYPE
    );
  }
}
