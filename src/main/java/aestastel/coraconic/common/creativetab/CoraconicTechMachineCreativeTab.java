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
import aestastel.coraconic.common.item.ModItems;
import java.util.function.Supplier;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 核龙科技机器创造物品栏。
 *
 * <p>按机器类型分组、各类型内按等级顺序展示全部加工机器与发电机。
 *
 * <p>Coraconic Tech machines creative tab. Groups all processing machines and
 * generators by machine family and orders each family by tier.
 */
public final class CoraconicTechMachineCreativeTab {

  private static final String NAME = "coraconic_tech_machine";

  private CoraconicTechMachineCreativeTab() {}

  public static Supplier<CreativeModeTab> register(
    DeferredRegister<CreativeModeTab> tabs
  ) {
    return tabs.register(NAME, () ->
      CreativeModeTab.builder()
        .icon(() -> new ItemStack(ModBlocks.SOLAR_GENERATOR_SUPERIOR.get()))
        .title(Component.translatable("itemGroup.coraconic_tech_machine"))
        .displayItems((parameter, output) -> {
          // 熔炼冶金仪 / Smelting-Metallurgy Machines
          output.accept(ModBlocks.SMELTING_METALLURGY_MACHINE_PRIMITIVE.get());
          output.accept(ModBlocks.SMELTING_METALLURGY_MACHINE_ENHANCED.get());
          output.accept(ModBlocks.SMELTING_METALLURGY_MACHINE_ASCENDANT.get());
          output.accept(ModBlocks.SMELTING_METALLURGY_MACHINE_SUPERIOR.get());

          // 合金仪 / Alloying Machines
          output.accept(ModBlocks.ALLOYING_MACHINE_PRIMITIVE.get());
          output.accept(ModBlocks.ALLOYING_MACHINE_ENHANCED.get());
          output.accept(ModBlocks.ALLOYING_MACHINE_ASCENDANT.get());
          output.accept(ModBlocks.ALLOYING_MACHINE_SUPERIOR.get());

          // 共振晶化仪 / Resonance Crystallizing Machines
          output.accept(
            ModBlocks.RESONANCE_CRYSTALLIZING_MACHINE_PRIMITIVE.get()
          );
          output.accept(
            ModBlocks.RESONANCE_CRYSTALLIZING_MACHINE_ENHANCED.get()
          );
          output.accept(
            ModBlocks.RESONANCE_CRYSTALLIZING_MACHINE_ASCENDANT.get()
          );
          output.accept(
            ModBlocks.RESONANCE_CRYSTALLIZING_MACHINE_SUPERIOR.get()
          );

          // 器械组合仪 / Instrument Assembling Machines
          output.accept(
            ModBlocks.INSTRUMENT_ASSEMBLING_MACHINE_PRIMITIVE.get()
          );
          output.accept(ModBlocks.INSTRUMENT_ASSEMBLING_MACHINE_ENHANCED.get());
          output.accept(
            ModBlocks.INSTRUMENT_ASSEMBLING_MACHINE_ASCENDANT.get()
          );
          output.accept(ModBlocks.INSTRUMENT_ASSEMBLING_MACHINE_SUPERIOR.get());

          // 元素嬗变仪 / Element Transmutation Machine
          output.accept(ModBlocks.ELEMENT_TRANSMUTATION_MACHINE.get());

          // 中微子俘获仪 / Neutrino Capturer
          output.accept(ModBlocks.NEUTRINO_CAPTURER.get());

          // 流体结晶器 / Fluid Crystallizers
          output.accept(ModBlocks.FLUID_CRYSTALLIZING_MACHINE_PRIMITIVE.get());
          output.accept(ModBlocks.FLUID_CRYSTALLIZING_MACHINE_ENHANCED.get());
          output.accept(ModBlocks.FLUID_CRYSTALLIZING_MACHINE_ASCENDANT.get());
          output.accept(ModBlocks.FLUID_CRYSTALLIZING_MACHINE_SUPERIOR.get());

          // 固体液化机 / Solid Liquefiers
          output.accept(ModBlocks.SOLID_LIQUEFIER_PRIMITIVE.get());
          output.accept(ModBlocks.SOLID_LIQUEFIER_ENHANCED.get());
          output.accept(ModBlocks.SOLID_LIQUEFIER_ASCENDANT.get());
          output.accept(ModBlocks.SOLID_LIQUEFIER_SUPERIOR.get());

          // 电路蚀刻仪 / Circuit Etching Machines
          output.accept(ModBlocks.CIRCUIT_ETCHING_MACHINE_PRIMITIVE.get());
          output.accept(ModBlocks.CIRCUIT_ETCHING_MACHINE_ENHANCED.get());
          output.accept(ModBlocks.CIRCUIT_ETCHING_MACHINE_ASCENDANT.get());
          output.accept(ModBlocks.CIRCUIT_ETCHING_MACHINE_SUPERIOR.get());

          // 粉碎仪 / Crushing Machines
          output.accept(ModBlocks.CRUSHING_MACHINE_PRIMITIVE.get());
          output.accept(ModBlocks.CRUSHING_MACHINE_ENHANCED.get());
          output.accept(ModBlocks.CRUSHING_MACHINE_ASCENDANT.get());
          output.accept(ModBlocks.CRUSHING_MACHINE_SUPERIOR.get());

          // 萃取分离机 / Extraction Separators
          output.accept(ModBlocks.EXTRACTION_SEPARATOR_PRIMITIVE.get());
          output.accept(ModBlocks.EXTRACTION_SEPARATOR_ENHANCED.get());
          output.accept(ModBlocks.EXTRACTION_SEPARATOR_ASCENDANT.get());
          output.accept(ModBlocks.EXTRACTION_SEPARATOR_SUPERIOR.get());

          // 主动采矿机、区块破坏器、流体提取泵、时间转换器与气象转换器
          output.accept(ModBlocks.ACTIVE_MINER.get());
          output.accept(ModBlocks.CHUNK_DESTROYER.get());
          output.accept(ModBlocks.FLUID_EXTRACTION_PUMP.get());
          output.accept(ModBlocks.TIME_CONVERTER.get());
          output.accept(ModBlocks.WEATHER_CONVERTER.get());

          // 虚空提矿机系统 / Void Ore Extractor
          output.accept(ModBlocks.VOID_EXTRACTOR_CORE_PRIMITIVE.get());
          output.accept(ModBlocks.VOID_EXTRACTOR_CORE_ENHANCED.get());
          output.accept(ModBlocks.VOID_EXTRACTOR_CORE_ASCENDANT.get());
          output.accept(ModBlocks.VOID_EXTRACTOR_CORE_SUPERIOR.get());
          output.accept(ModBlocks.VOID_EXTRACTOR_FRAME_PRIMITIVE.get());
          output.accept(ModBlocks.VOID_EXTRACTOR_FRAME_ENHANCED.get());
          output.accept(ModBlocks.VOID_EXTRACTOR_FRAME_ASCENDANT.get());
          output.accept(ModBlocks.VOID_EXTRACTOR_FRAME_SUPERIOR.get());
          output.accept(ModBlocks.MULTIBLOCK_ENERGY_INPUT_PORT.get());
          output.accept(ModBlocks.MULTIBLOCK_ENERGY_OUTPUT_PORT.get());
          output.accept(ModBlocks.MULTIBLOCK_ITEM_INPUT_PORT.get());
          output.accept(ModBlocks.MULTIBLOCK_ITEM_OUTPUT_PORT.get());
          output.accept(ModBlocks.MULTIBLOCK_FLUID_INPUT_PORT.get());
          output.accept(ModBlocks.MULTIBLOCK_FLUID_OUTPUT_PORT.get());
          output.accept(ModBlocks.MULTIBLOCK_HIGH_FLUX_ENERGY_PORT.get());
          output.accept(ModBlocks.MULTIBLOCK_BLANK_PORT.get());

          // 5×5×5 共振热核反应堆系统 / Resonance Thermonuclear Reactor
          output.accept(ModBlocks.RESONANCE_REACTOR_CONTROLLER.get());
          output.accept(ModBlocks.ADVANCED_RESONANCE_REACTOR_CONTROLLER.get());
          output.accept(ModBlocks.RESONANCE_REACTOR_CASING.get());
          output.accept(ModBlocks.RESONANCE_REACTOR_GLASS.get());
          output.accept(ModBlocks.REACTOR_FUEL_ROD.get());
          output.accept(ModBlocks.REACTOR_CONTROL_ROD.get());

          // 11×11×11 高能中微子奇点聚变堆 / Neutrino Singularity Fusion Reactor
          output.accept(ModBlocks.SINGULARITY_REACTOR_CONTROLLER.get());
          output.accept(ModBlocks.MAGNETIC_CONTAINMENT_RING.get());
          output.accept(ModBlocks.SUPERCONDUCTING_FUSION_COIL.get());
          output.accept(ModBlocks.FUSION_PHASE_INJECTOR.get());
          output.accept(ModBlocks.SINGULARITY_FOCAL_PEDESTAL.get());
          output.accept(ModItems.CORACONIC_RESONANCE_FUEL_ROD.get());
          output.accept(ModItems.DEPLETED_CORACONIC_FUEL_ROD.get());
          output.accept(ModItems.AVIRACONIC_RESONANCE_FUEL_ROD.get());
          output.accept(ModItems.DEPLETED_AVIRACONIC_FUEL_ROD.get());
          output.accept(ModItems.EMBERACONIC_RESONANCE_FUEL_ROD.get());
          output.accept(ModItems.DEPLETED_EMBERACONIC_FUEL_ROD.get());
          output.accept(ModBlocks.VOID_EXTRACTOR_SPEED_MODULE.get());
          output.accept(ModBlocks.VOID_EXTRACTOR_EFFICIENCY_MODULE.get());
          output.accept(ModBlocks.VOID_EXTRACTOR_FORTUNE_MODULE.get());
          output.accept(ModBlocks.VOID_EXTRACTOR_PRECISION_MODULE.get());
          output.accept(ModBlocks.VOID_EXTRACTOR_BUFFER_MODULE.get());

          // 套件系统安装器 / System Installer (also listed in Upgrade System tab)
          output.accept(ModBlocks.SYSTEM_INSTALLER.get());

          // 热力发电机 / Heat Generators
          output.accept(ModBlocks.HEAT_GENERATOR_PRIMITIVE.get());
          output.accept(ModBlocks.HEAT_GENERATOR_ENHANCED.get());
          output.accept(ModBlocks.HEAT_GENERATOR_ASCENDANT.get());
          output.accept(ModBlocks.HEAT_GENERATOR_SUPERIOR.get());

          // 太阳能发电机 / Solar Generators
          output.accept(ModBlocks.SOLAR_GENERATOR_PRIMITIVE.get());
          output.accept(ModBlocks.SOLAR_GENERATOR_ENHANCED.get());
          output.accept(ModBlocks.SOLAR_GENERATOR_ASCENDANT.get());
          output.accept(ModBlocks.SOLAR_GENERATOR_SUPERIOR.get());

          // 地磁发电机 / Geomagnetic Generators
          output.accept(ModBlocks.GEOMAGNETIC_GENERATOR_PRIMITIVE.get());
          output.accept(ModBlocks.GEOMAGNETIC_GENERATOR_ENHANCED.get());
          output.accept(ModBlocks.GEOMAGNETIC_GENERATOR_ASCENDANT.get());
          output.accept(ModBlocks.GEOMAGNETIC_GENERATOR_SUPERIOR.get());

          // 机器升级插件 / Machine Upgrade Plugins
          output.accept(ModItems.SPEED_UPGRADE_PLUGIN.get());
          output.accept(ModItems.ENERGY_STORAGE_UPGRADE_PLUGIN.get());
          output.accept(ModItems.ENERGY_CONSUMPTION_UPGRADE_PLUGIN.get());
          output.accept(ModItems.BATCH_UPGRADE_PLUGIN.get());
          output.accept(ModItems.BACKFILL_UPGRADE_PLUGIN.get());
          output.accept(ModItems.SOLIDIFICATION_UPGRADE_PLUGIN.get());
          output.accept(ModItems.BOUNDARY_UPGRADE_PLUGIN.get());
          output.accept(ModItems.DEWATERING_UPGRADE_PLUGIN.get());
          output.accept(ModItems.CAPACITY_UPGRADE_PLUGIN.get());

          // 转运传递系统 / Transfer Relay System
          output.accept(ModItems.WIRELESS_TRANSCEIVER.get());
          output.accept(ModItems.FREQUENCY_RESONATOR.get());
          ModBlocks.allTransferNodes().forEach(block -> output.accept(block.get()));
        })
        .build()
    );
  }
}
