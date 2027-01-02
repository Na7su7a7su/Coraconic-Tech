/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.creativetab;

import aestastel.coraconic.common.block.ModBlocks;
import aestastel.coraconic.common.enchantment.ModEnchantments;
import aestastel.coraconic.common.item.ModItems;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 核龙科技主创造物品栏。
 *
 * <p>按现有顺序展示材料、核心、矿石与植物；加工机器与发电机位于
 * {@link CoraconicTechMachineCreativeTab}，存储单元位于
 * {@link CoraconicTechStorageUnitCreativeTab}。
 *
 * <p>Main Coraconic Tech creative tab. Displays materials, cores, ores, and
 * plants; processing machines and generators live in
 * {@link CoraconicTechMachineCreativeTab}, and storage units live in
 * {@link CoraconicTechStorageUnitCreativeTab}.
 */
public final class CoraconicTechCreativeTab {

  private static final String NAME = "coraconic_tech";

  private CoraconicTechCreativeTab() {}

  public static Supplier<CreativeModeTab> register(
    DeferredRegister<CreativeModeTab> tabs
  ) {
    return tabs.register(NAME, () ->
      CreativeModeTab.builder()
        .icon(() -> new ItemStack(ModItems.CORACONIC_METAL_INGOT.get()))
        .title(Component.translatable("itemGroup.coraconic_tech"))
        .displayItems((parameter, output) -> {
          output.accept(ModItems.TIN_INGOT);
          output.accept(ModItems.LEAD_INGOT);
          output.accept(ModItems.SILVER_INGOT);
          output.accept(ModItems.CORACONIC_METAL_INGOT);
          output.accept(ModItems.AVIRACONIC_METAL_INGOT);
          output.accept(ModItems.EMBERACONIC_METAL_INGOT);
          output.accept(ModItems.ASTRACONIC_METAL_INGOT);
          output.accept(ModItems.ROSE_GOLD_INGOT);
          output.accept(ModItems.AMBER_GOLD_INGOT);
          output.accept(ModItems.STEEL_INGOT);
          output.accept(ModItems.BRONZE_INGOT);
          output.accept(ModItems.TIN_NUGGET);
          output.accept(ModItems.LEAD_NUGGET);
          output.accept(ModItems.SILVER_NUGGET);
          output.accept(ModItems.STEEL_NUGGET);
          output.accept(ModItems.BRONZE_NUGGET);
          output.accept(ModItems.CORACONIC_NUGGET);
          output.accept(ModItems.AVIRACONIC_NUGGET);
          output.accept(ModItems.EMBERACONIC_METAL_NUGGET);
          output.accept(ModItems.ASTRACONIC_METAL_NUGGET);
          output.accept(ModItems.ROSE_GOLD_NUGGET);
          output.accept(ModItems.AMBER_GOLD_NUGGET);
          output.accept(ModItems.TIN_DUST);
          output.accept(ModItems.LEAD_DUST);
          output.accept(ModItems.SILVER_DUST);
          output.accept(ModItems.IRON_DUST);
          output.accept(ModItems.COPPER_DUST);
          output.accept(ModItems.GOLD_DUST);
          output.accept(ModItems.AMBER_GOLD_DUST);
          output.accept(ModItems.ROSE_GOLD_DUST);
          output.accept(ModItems.STEEL_DUST);
          output.accept(ModItems.BRONZE_DUST);
          output.accept(ModItems.CORACONIC_METAL_DUST);
          output.accept(ModItems.AVIRACONIC_METAL_DUST);
          output.accept(ModItems.EMBERACONIC_METAL_DUST);
          output.accept(ModItems.QUARTZ_DUST);
          output.accept(ModItems.ENRICHED_GOLD_ORE);
          output.accept(ModItems.ENRICHED_IRON_ORE);
          output.accept(ModItems.ENRICHED_COPPER_ORE);
          output.accept(ModItems.ENRICHED_TIN_ORE);
          output.accept(ModItems.ENRICHED_LEAD_ORE);
          output.accept(ModItems.ENRICHED_SILVER_ORE);
          if (aestastel.coraconic.common.compat.MekanismCompat.isLoaded()) {
            output.accept(ModItems.ENRICHED_OSMIUM_ORE);
            output.accept(ModItems.ENRICHED_URANIUM_ORE);
          }
          output.accept(ModItems.COMMONMETAL_CORE);
          output.accept(ModItems.CORACONIC_CORE);
          output.accept(ModItems.AVIRACONIC_CORE);
          output.accept(ModItems.EMBERACONIC_CORE);
          output.accept(ModItems.ASTRACONIC_CORE);
          output.accept(ModItems.EFFECT_AMPLIFICATION_CORE);
          output.accept(ModItems.SPATIAL_SCALING_CORE);
          output.accept(ModItems.PHASE_SYNCHRONIZATION_CORE);
          output.accept(ModItems.MASS_ENERGY_COMPENSATION_CORE);
          output.accept(ModItems.CENTRAL_COMPUTATION_CORE);
          output.accept(ModItems.ENERGY_CENTER_CHIP_PRIMITIVE);
          output.accept(ModItems.ENERGY_CENTER_CHIP_ENHANCED);
          output.accept(ModItems.ENERGY_CENTER_CHIP_ASCENDANT);
          output.accept(ModItems.ENERGY_CENTER_CHIP_SUPERIOR);
          output.accept(ModItems.ENERGY_CENTER_CHIP_BEYOND);
          output.accept(ModItems.PRIMITIVE_COMPUTATION_CIRCUIT);
          output.accept(ModItems.ENHANCED_COMPUTATION_CIRCUIT);
          output.accept(ModItems.ASCENDANT_COMPUTATION_CIRCUIT);
          output.accept(ModItems.SUPERIOR_COMPUTATION_CIRCUIT);
          output.accept(ModItems.BEYOND_COMPUTATION_CIRCUIT);
          output.accept(ModItems.RAW_LEAD);
          output.accept(ModItems.RAW_TIN);
          output.accept(ModItems.RAW_SILVER);
          output.accept(ModItems.CORACONIC_ELEMENT);
          output.accept(ModItems.AVIRACONIC_ELEMENT);
          output.accept(ModItems.EMBERACONIC_ELEMENT);
          output.accept(ModItems.ASTRACONIC_ELEMENT);
          output.accept(ModItems.SILICON);
          output.accept(ModItems.WAFER);
          output.accept(ModItems.CLEAR_WAFER);
          output.accept(ModItems.CORACONIC_DIAMOND_STRUCTURED_CRYSTAL);
          output.accept(ModItems.AVIRACONIC_DIAMOND_STRUCTURED_CRYSTAL);
          output.accept(ModItems.EMBERACONIC_DIAMOND_STRUCTURED_CRYSTAL);
          output.accept(ModItems.ASTRACONIC_DIAMOND_STRUCTURED_CRYSTAL);
          output.accept(ModItems.PLUME_OF_DUSK);
          output.accept(ModItems.DUSK_BOTTLE);
          output.accept(ModItems.DUSK_BUCKET);
          output.accept(ModItems.NEUTRINO_BUCKET);
          output.accept(ModItems.HIGH_ENERGY_NEUTRINO_FUEL_BUCKET);
          output.accept(ModItems.DRAGON_BREATH_BUCKET);
          output.accept(ModItems.DRAGON_BREATH_CRYSTAL);
          output.accept(ModItems.HIGH_ENERGY_MATTER_CLUSTER);
          output.accept(ModItems.NEUTRINO_AEROGEL);
          output.accept(ModItems.HIGH_ENERGY_NEUTRINO_CLUSTER);
          output.accept(ModItems.REVIVAL_MINT);
          output.accept(ModItems.RESONANCE_DRILL_HEAD);
          output.accept(ModItems.GEOLOGICAL_SCANNER_ARRAY);
          output.accept(ModBlocks.DUSK_FLOWER.get());
          output.accept(ModBlocks.TIN_BLOCK.get());
          output.accept(ModBlocks.LEAD_BLOCK.get());
          output.accept(ModBlocks.SILVER_BLOCK.get());
          output.accept(ModBlocks.STEEL_BLOCK.get());
          output.accept(ModBlocks.STEEL_CASING.get());
          output.accept(ModBlocks.BRONZE_BLOCK.get());
          output.accept(ModBlocks.CORACONIC_METAL_BLOCK.get());
          output.accept(ModBlocks.AVIRACONIC_METAL_BLOCK.get());
          output.accept(ModBlocks.EMBERACONIC_METAL_BLOCK.get());
          output.accept(ModBlocks.ASTRACONIC_METAL_BLOCK.get());
          output.accept(ModBlocks.ROSE_GOLD_BLOCK.get());
          output.accept(ModBlocks.AMBER_GOLD_BLOCK.get());
          output.accept(ModBlocks.RAW_TIN_BLOCK.get());
          output.accept(ModBlocks.RAW_LEAD_BLOCK.get());
          output.accept(ModBlocks.RAW_SILVER_BLOCK.get());
          output.accept(ModBlocks.TIN_ORE.get());
          output.accept(ModBlocks.LEAD_ORE.get());
          output.accept(ModBlocks.SILVER_ORE.get());
          output.accept(ModBlocks.DEEPSLAT_TIN_ORE.get());
          output.accept(ModBlocks.DEEPSLAT_LEAD_ORE.get());
          output.accept(ModBlocks.DEEPSLATE_SILVER_ORE.get());
          output.accept(ModBlocks.DUSK_ORE.get());
          output.accept(ModBlocks.DEEPSLATE_DUSK_ORE.get());
          output.accept(ModBlocks.NETHER_DUSK_ORE.get());
          output.accept(ModBlocks.END_DUSK_ORE.get());

          // 衰朽（Decayed）诅咒附魔书（最高级）
          parameter
            .holders()
            .lookup(Registries.ENCHANTMENT)
            .flatMap(reg -> reg.get(ModEnchantments.DECAYED))
            .ifPresent(decayed ->
              output.accept(
                EnchantedBookItem.createForEnchantment(
                  new EnchantmentInstance(
                    decayed,
                    decayed.value().getMaxLevel()
                  )
                )
              )
            );
        })
        .build()
    );
  }
}
