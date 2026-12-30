/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic;

import aestastel.coraconic.common.block.ModBlocks;
import aestastel.coraconic.common.block.mining.ActiveMinerPartBlock;
import aestastel.coraconic.common.block.mining.ChunkDestroyerPartBlock;
import aestastel.coraconic.common.blockentity.ModBlockEntityType;
import aestastel.coraconic.common.blockentity.mining.ActiveMinerBlockEntity;
import aestastel.coraconic.common.blockentity.mining.ChunkDestroyerBlockEntity;
import aestastel.coraconic.common.mining.active.ActiveMinerPartRole;
import aestastel.coraconic.common.mining.active.ActiveMinerStructure;
import aestastel.coraconic.common.item.EnergyStorageUnitCreativeItem;
import aestastel.coraconic.common.item.EnergyStorageUnitItem;
import aestastel.coraconic.common.item.FluidStorageUnitCreativeItem;
import aestastel.coraconic.common.item.FluidStorageUnitItem;
import aestastel.coraconic.common.fluid.DragonBreathBottleFluidHandler;
import aestastel.coraconic.common.fluid.DuskBottleFluidHandler;
import aestastel.coraconic.common.item.ModItems;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * 能力注册器：暴露物品存储单元的物品栏与能量存储单元的 FE 存储。
 *
 * <p>NeoForge 的能力系统通过事件注册。物品存储单元注册
 * {@link Capabilities.ItemHandler#BLOCK}，能量存储单元方块注册
 * {@link Capabilities.EnergyStorage#BLOCK}，能量存储单元物品注册
 * {@link Capabilities.EnergyStorage#ITEM}，从而让漏斗、管道、线缆、机器
 * 以及其他能量单元直接访问对应数据。
 *
 * <p>Capability registration for item storage inventories, energy storage
 * blocks, and energy storage items. Hoppers, pipes, cables, machines, and other
 * energy units can access the corresponding data directly.
 */
@EventBusSubscriber(modid = CoraconicTech.MODID)
public final class ModCapabilities {

  private ModCapabilities() {}

  @SubscribeEvent
  public static void registerCapabilities(RegisterCapabilitiesEvent event) {
    event.registerBlockEntity(
      Capabilities.ItemHandler.BLOCK,
      ModBlockEntityType.ITEM_STORAGE_UNIT_PRIMITIVE_ENTITY.get(),
      (blockEntity, side) -> blockEntity.getItemHandler()
    );
    event.registerBlockEntity(
      Capabilities.ItemHandler.BLOCK,
      ModBlockEntityType.ITEM_STORAGE_UNIT_ENHANCED_ENTITY.get(),
      (blockEntity, side) -> blockEntity.getItemHandler()
    );
    event.registerBlockEntity(
      Capabilities.ItemHandler.BLOCK,
      ModBlockEntityType.ITEM_STORAGE_UNIT_ASCENDANT_ENTITY.get(),
      (blockEntity, side) -> blockEntity.getItemHandler()
    );
    event.registerBlockEntity(
      Capabilities.ItemHandler.BLOCK,
      ModBlockEntityType.ITEM_STORAGE_UNIT_SUPERIOR_ENTITY.get(),
      (blockEntity, side) -> blockEntity.getItemHandler()
    );
    event.registerBlockEntity(
      Capabilities.ItemHandler.BLOCK,
      ModBlockEntityType.CABINET_ITEM_STORAGE_UNIT_PRIMITIVE_ENTITY.get(),
      (blockEntity, side) -> blockEntity.getItemHandlerForSide(side)
    );
    event.registerBlockEntity(
      Capabilities.ItemHandler.BLOCK,
      ModBlockEntityType.CABINET_ITEM_STORAGE_UNIT_ENHANCED_ENTITY.get(),
      (blockEntity, side) -> blockEntity.getItemHandlerForSide(side)
    );
    event.registerBlockEntity(
      Capabilities.ItemHandler.BLOCK,
      ModBlockEntityType.CABINET_ITEM_STORAGE_UNIT_ASCENDANT_ENTITY.get(),
      (blockEntity, side) -> blockEntity.getItemHandlerForSide(side)
    );
    event.registerBlockEntity(
      Capabilities.ItemHandler.BLOCK,
      ModBlockEntityType.CABINET_ITEM_STORAGE_UNIT_SUPERIOR_ENTITY.get(),
      (blockEntity, side) -> blockEntity.getItemHandlerForSide(side)
    );
    event.registerBlockEntity(
      Capabilities.ItemHandler.BLOCK,
      ModBlockEntityType.CABINET_ITEM_STORAGE_UNIT_CREATIVE_ENTITY.get(),
      (blockEntity, side) -> blockEntity.getItemHandlerForSide(side)
    );

    // 工作机器与热力发电机：按面暴露带输入/输出/双向/阻断门控的物品能力。
    // Working machines & heat generators: expose face-mode-gated item handlers.
    event.registerBlockEntity(
      Capabilities.ItemHandler.BLOCK,
      ModBlockEntityType.ALLOYING_MACHINE_ENHANCED_ENTITY.get(),
      (blockEntity, side) -> blockEntity.getItemHandlerForSide(side)
    );
    event.registerBlockEntity(
      Capabilities.ItemHandler.BLOCK,
      ModBlockEntityType.ALLOYING_MACHINE_ASCENDANT_ENTITY.get(),
      (blockEntity, side) -> blockEntity.getItemHandlerForSide(side)
    );
    event.registerBlockEntity(
      Capabilities.ItemHandler.BLOCK,
      ModBlockEntityType.ALLOYING_MACHINE_SUPERIOR_ENTITY.get(),
      (blockEntity, side) -> blockEntity.getItemHandlerForSide(side)
    );
    event.registerBlockEntity(
      Capabilities.ItemHandler.BLOCK,
      ModBlockEntityType.RESONANCE_CRYSTALLIZING_MACHINE_ENTITY.get(),
      (blockEntity, side) -> blockEntity.getItemHandlerForSide(side)
    );
    event.registerBlockEntity(
      Capabilities.ItemHandler.BLOCK,
      ModBlockEntityType.INSTRUMENT_ASSEMBLING_MACHINE_ENTITY.get(),
      (blockEntity, side) -> blockEntity.getItemHandlerForSide(side)
    );
    event.registerBlockEntity(
      Capabilities.ItemHandler.BLOCK,
      ModBlockEntityType.ELEMENT_TRANSMUTATION_MACHINE_ENTITY.get(),
      (blockEntity, side) -> blockEntity.getItemHandlerForSide(side)
    );
    event.registerBlockEntity(
      Capabilities.ItemHandler.BLOCK,
      ModBlockEntityType.FLUID_CRYSTALLIZING_MACHINE_ENTITY.get(),
      (blockEntity, side) -> blockEntity.getItemHandlerForSide(side)
    );
    event.registerBlockEntity(
      Capabilities.ItemHandler.BLOCK,
      ModBlockEntityType.SOLID_LIQUEFIER_ENTITY.get(),
      (blockEntity, side) -> blockEntity.getItemHandlerForSide(side)
    );
    event.registerBlockEntity(
      Capabilities.ItemHandler.BLOCK,
      ModBlockEntityType.CIRCUIT_ETCHING_MACHINE_ENTITY.get(),
      (blockEntity, side) -> blockEntity.getItemHandlerForSide(side)
    );
    event.registerBlockEntity(
      Capabilities.ItemHandler.BLOCK,
      ModBlockEntityType.CRUSHING_MACHINE_ENTITY.get(),
      (blockEntity, side) -> blockEntity.getItemHandlerForSide(side)
    );
    event.registerBlockEntity(
      Capabilities.ItemHandler.BLOCK,
      ModBlockEntityType.EXTRACTION_SEPARATOR_ENTITY.get(),
      (blockEntity, side) -> blockEntity.getItemHandlerForSide(side)
    );
    event.registerBlockEntity(
      Capabilities.ItemHandler.BLOCK,
      ModBlockEntityType.SMELTING_METALLURGY_MACHINE_ENHANCED_ENTITY.get(),
      (blockEntity, side) -> blockEntity.getItemHandlerForSide(side)
    );
    event.registerBlockEntity(
      Capabilities.ItemHandler.BLOCK,
      ModBlockEntityType.MULTI_LINE_PROCESSING_MACHINE_ENTITY.get(),
      (blockEntity, side) -> blockEntity.getItemHandlerForSide(side)
    );
    event.registerBlockEntity(
      Capabilities.ItemHandler.BLOCK,
      ModBlockEntityType.HEAT_GENERATOR_PRIMITIVE_ENTITY.get(),
      (blockEntity, side) -> blockEntity.getItemHandlerForSide(side)
    );
    event.registerBlockEntity(
      Capabilities.ItemHandler.BLOCK,
      ModBlockEntityType.HEAT_GENERATOR_ENHANCED_ENTITY.get(),
      (blockEntity, side) -> blockEntity.getItemHandlerForSide(side)
    );
    event.registerBlockEntity(
      Capabilities.ItemHandler.BLOCK,
      ModBlockEntityType.HEAT_GENERATOR_ASCENDANT_ENTITY.get(),
      (blockEntity, side) -> blockEntity.getItemHandlerForSide(side)
    );
    event.registerBlockEntity(
      Capabilities.ItemHandler.BLOCK,
      ModBlockEntityType.HEAT_GENERATOR_SUPERIOR_ENTITY.get(),
      (blockEntity, side) -> blockEntity.getItemHandlerForSide(side)
    );

    // 能量存储单元：向所有面暴露 FE 能量存储。
    // Energy storage units: expose their FE storage on every side.
    event.registerBlockEntity(
      Capabilities.EnergyStorage.BLOCK,
      ModBlockEntityType.ENERGY_STORAGE_UNIT_PRIMITIVE_ENTITY.get(),
      (blockEntity, side) -> blockEntity.getEnergyStorageForSide(side)
    );
    event.registerBlockEntity(
      Capabilities.EnergyStorage.BLOCK,
      ModBlockEntityType.ENERGY_STORAGE_UNIT_ENHANCED_ENTITY.get(),
      (blockEntity, side) -> blockEntity.getEnergyStorageForSide(side)
    );
    event.registerBlockEntity(
      Capabilities.EnergyStorage.BLOCK,
      ModBlockEntityType.ENERGY_STORAGE_UNIT_ASCENDANT_ENTITY.get(),
      (blockEntity, side) -> blockEntity.getEnergyStorageForSide(side)
    );
    event.registerBlockEntity(
      Capabilities.EnergyStorage.BLOCK,
      ModBlockEntityType.ENERGY_STORAGE_UNIT_SUPERIOR_ENTITY.get(),
      (blockEntity, side) -> blockEntity.getEnergyStorageForSide(side)
    );
    event.registerBlockEntity(
      Capabilities.EnergyStorage.BLOCK,
      ModBlockEntityType.ENERGY_STORAGE_UNIT_CREATIVE_ENTITY.get(),
      (blockEntity, side) -> blockEntity.getEnergyStorageForSide(side)
    );

    // 太阳能发电机：每个面都可以按面模式访问缓存能量。
    // Solar generators: expose face-mode-gated buffer access on every side.
    event.registerBlockEntity(
      Capabilities.EnergyStorage.BLOCK,
      ModBlockEntityType.ALLOYING_MACHINE_ENHANCED_ENTITY.get(),
      (blockEntity, side) -> blockEntity.getEnergyStorageForSide(side)
    );
    event.registerBlockEntity(
      Capabilities.EnergyStorage.BLOCK,
      ModBlockEntityType.ALLOYING_MACHINE_ASCENDANT_ENTITY.get(),
      (blockEntity, side) -> blockEntity.getEnergyStorageForSide(side)
    );
    event.registerBlockEntity(
      Capabilities.EnergyStorage.BLOCK,
      ModBlockEntityType.ALLOYING_MACHINE_SUPERIOR_ENTITY.get(),
      (blockEntity, side) -> blockEntity.getEnergyStorageForSide(side)
    );
    event.registerBlockEntity(
      Capabilities.EnergyStorage.BLOCK,
      ModBlockEntityType.MULTI_LINE_PROCESSING_MACHINE_ENTITY.get(),
      (blockEntity, side) -> blockEntity.getEnergyStorageForSide(side)
    );
    event.registerBlockEntity(
      Capabilities.EnergyStorage.BLOCK,
      ModBlockEntityType.RESONANCE_CRYSTALLIZING_MACHINE_ENTITY.get(),
      (blockEntity, side) -> blockEntity.getEnergyStorageForSide(side)
    );
    event.registerBlockEntity(
      Capabilities.EnergyStorage.BLOCK,
      ModBlockEntityType.INSTRUMENT_ASSEMBLING_MACHINE_ENTITY.get(),
      (blockEntity, side) -> blockEntity.getEnergyStorageForSide(side)
    );
    event.registerBlockEntity(
      Capabilities.EnergyStorage.BLOCK,
      ModBlockEntityType.ELEMENT_TRANSMUTATION_MACHINE_ENTITY.get(),
      (blockEntity, side) -> blockEntity.getEnergyStorageForSide(side)
    );
    event.registerBlockEntity(
      Capabilities.EnergyStorage.BLOCK,
      ModBlockEntityType.FLUID_CRYSTALLIZING_MACHINE_ENTITY.get(),
      (blockEntity, side) -> blockEntity.getEnergyStorageForSide(side)
    );
    event.registerBlockEntity(
      Capabilities.EnergyStorage.BLOCK,
      ModBlockEntityType.SOLID_LIQUEFIER_ENTITY.get(),
      (blockEntity, side) -> blockEntity.getEnergyStorageForSide(side)
    );
    event.registerBlockEntity(
      Capabilities.EnergyStorage.BLOCK,
      ModBlockEntityType.NEUTRINO_CAPTURER_ENTITY.get(),
      (blockEntity, side) -> blockEntity.getEnergyStorageForSide(side)
    );
    event.registerBlockEntity(
      Capabilities.EnergyStorage.BLOCK,
      ModBlockEntityType.CIRCUIT_ETCHING_MACHINE_ENTITY.get(),
      (blockEntity, side) -> blockEntity.getEnergyStorageForSide(side)
    );
    event.registerBlockEntity(
      Capabilities.EnergyStorage.BLOCK,
      ModBlockEntityType.CRUSHING_MACHINE_ENTITY.get(),
      (blockEntity, side) -> blockEntity.getEnergyStorageForSide(side)
    );
    event.registerBlockEntity(
      Capabilities.EnergyStorage.BLOCK,
      ModBlockEntityType.EXTRACTION_SEPARATOR_ENTITY.get(),
      (blockEntity, side) -> blockEntity.getEnergyStorageForSide(side)
    );
    event.registerBlockEntity(
      Capabilities.EnergyStorage.BLOCK,
      ModBlockEntityType.SMELTING_METALLURGY_MACHINE_ENHANCED_ENTITY.get(),
      (blockEntity, side) -> blockEntity.getEnergyStorageForSide(side)
    );
    event.registerBlockEntity(
      Capabilities.EnergyStorage.BLOCK,
      ModBlockEntityType.HEAT_GENERATOR_PRIMITIVE_ENTITY.get(),
      (blockEntity, side) -> blockEntity.getEnergyStorageForSide(side)
    );
    event.registerBlockEntity(
      Capabilities.EnergyStorage.BLOCK,
      ModBlockEntityType.HEAT_GENERATOR_ENHANCED_ENTITY.get(),
      (blockEntity, side) -> blockEntity.getEnergyStorageForSide(side)
    );
    event.registerBlockEntity(
      Capabilities.EnergyStorage.BLOCK,
      ModBlockEntityType.HEAT_GENERATOR_ASCENDANT_ENTITY.get(),
      (blockEntity, side) -> blockEntity.getEnergyStorageForSide(side)
    );
    event.registerBlockEntity(
      Capabilities.EnergyStorage.BLOCK,
      ModBlockEntityType.HEAT_GENERATOR_SUPERIOR_ENTITY.get(),
      (blockEntity, side) -> blockEntity.getEnergyStorageForSide(side)
    );
    event.registerBlockEntity(
      Capabilities.EnergyStorage.BLOCK,
      ModBlockEntityType.SOLAR_GENERATOR_PRIMITIVE_ENTITY.get(),
      (blockEntity, side) -> blockEntity.getEnergyStorageForSide(side)
    );
    event.registerBlockEntity(
      Capabilities.EnergyStorage.BLOCK,
      ModBlockEntityType.GEOMAGNETIC_GENERATOR_PRIMITIVE_ENTITY.get(),
      (blockEntity, side) -> blockEntity.getEnergyStorageForSide(side)
    );
    event.registerBlockEntity(
      Capabilities.EnergyStorage.BLOCK,
      ModBlockEntityType.GEOMAGNETIC_GENERATOR_ENHANCED_ENTITY.get(),
      (blockEntity, side) -> blockEntity.getEnergyStorageForSide(side)
    );
    event.registerBlockEntity(
      Capabilities.EnergyStorage.BLOCK,
      ModBlockEntityType.GEOMAGNETIC_GENERATOR_ASCENDANT_ENTITY.get(),
      (blockEntity, side) -> blockEntity.getEnergyStorageForSide(side)
    );
    event.registerBlockEntity(
      Capabilities.EnergyStorage.BLOCK,
      ModBlockEntityType.GEOMAGNETIC_GENERATOR_SUPERIOR_ENTITY.get(),
      (blockEntity, side) -> blockEntity.getEnergyStorageForSide(side)
    );
    event.registerBlockEntity(
      Capabilities.EnergyStorage.BLOCK,
      ModBlockEntityType.SOLAR_GENERATOR_ENHANCED_ENTITY.get(),
      (blockEntity, side) -> blockEntity.getEnergyStorageForSide(side)
    );
    event.registerBlockEntity(
      Capabilities.EnergyStorage.BLOCK,
      ModBlockEntityType.SOLAR_GENERATOR_ASCENDANT_ENTITY.get(),
      (blockEntity, side) -> blockEntity.getEnergyStorageForSide(side)
    );
    event.registerBlockEntity(
      Capabilities.EnergyStorage.BLOCK,
      ModBlockEntityType.SOLAR_GENERATOR_SUPERIOR_ENTITY.get(),
      (blockEntity, side) -> blockEntity.getEnergyStorageForSide(side)
    );

    // 主动采矿机边界占位格：仅能量接入部与物品导出部的外露面代理主核能力，其余部位返回 null。
    // Active Miner boundary parts: only exterior faces of ENERGY_PORT / ITEM_PORT proxy capabilities.
    event.registerBlock(
      Capabilities.EnergyStorage.BLOCK,
      (level, pos, state, blockEntity, side) -> {
        if (
          ActiveMinerPartBlock.getRole(state) != ActiveMinerPartRole.ENERGY_PORT ||
          !ActiveMinerStructure.isExposedFace(
            state.getValue(ActiveMinerPartBlock.FACING),
            state.getValue(ActiveMinerPartBlock.PART_INDEX),
            side
          )
        ) {
          return null;
        }
        if (
          level.getBlockEntity(ActiveMinerPartBlock.resolveMasterPos(pos, state))
            instanceof ActiveMinerBlockEntity miner
        ) {
          return miner.getEnergyStorageForPort();
        }
        return null;
      },
      ModBlocks.ACTIVE_MINER_PART.get()
    );
    event.registerBlock(
      Capabilities.ItemHandler.BLOCK,
      (level, pos, state, blockEntity, side) -> {
        if (
          ActiveMinerPartBlock.getRole(state) != ActiveMinerPartRole.ITEM_PORT ||
          !ActiveMinerStructure.isExposedFace(
            state.getValue(ActiveMinerPartBlock.FACING),
            state.getValue(ActiveMinerPartBlock.PART_INDEX),
            side
          )
        ) {
          return null;
        }
        if (
          level.getBlockEntity(ActiveMinerPartBlock.resolveMasterPos(pos, state))
            instanceof ActiveMinerBlockEntity miner
        ) {
          return miner.getItemHandlerForPort();
        }
        return null;
      },
      ModBlocks.ACTIVE_MINER_PART.get()
    );

    // 区块破坏器占位端口能力转发（与主动采矿机同规格能源/物品接口）
    event.registerBlock(
      Capabilities.EnergyStorage.BLOCK,
      (level, pos, state, blockEntity, side) -> {
        if (
          ChunkDestroyerPartBlock.getRole(state) !=
            ActiveMinerPartRole.ENERGY_PORT ||
          !ActiveMinerStructure.isExposedFace(
            state.getValue(ChunkDestroyerPartBlock.FACING),
            state.getValue(ChunkDestroyerPartBlock.PART_INDEX),
            side
          )
        ) {
          return null;
        }
        if (
          level.getBlockEntity(
            ChunkDestroyerPartBlock.resolveMasterPos(pos, state)
          ) instanceof ChunkDestroyerBlockEntity destroyer
        ) {
          return destroyer.getEnergyStorageForPort();
        }
        return null;
      },
      ModBlocks.CHUNK_DESTROYER_PART.get()
    );
    event.registerBlock(
      Capabilities.ItemHandler.BLOCK,
      (level, pos, state, blockEntity, side) -> {
        if (
          ChunkDestroyerPartBlock.getRole(state) !=
            ActiveMinerPartRole.ITEM_PORT ||
          !ActiveMinerStructure.isExposedFace(
            state.getValue(ChunkDestroyerPartBlock.FACING),
            state.getValue(ChunkDestroyerPartBlock.PART_INDEX),
            side
          )
        ) {
          return null;
        }
        if (
          level.getBlockEntity(
            ChunkDestroyerPartBlock.resolveMasterPos(pos, state)
          ) instanceof ChunkDestroyerBlockEntity destroyer
        ) {
          return destroyer.getItemHandlerForPort();
        }
        return null;
      },
      ModBlocks.CHUNK_DESTROYER_PART.get()
    );

    // 通用多方块端口能力转发（仅成型后按端口类型对外暴露定向能量/物品/流体能力）
    event.registerBlockEntity(
      Capabilities.EnergyStorage.BLOCK,
      ModBlockEntityType.MULTIBLOCK_PORT_ENTITY.get(),
      (port, side) -> port.getForwardedEnergy()
    );
    event.registerBlockEntity(
      Capabilities.ItemHandler.BLOCK,
      ModBlockEntityType.MULTIBLOCK_PORT_ENTITY.get(),
      (port, side) -> port.getForwardedItems()
    );
    event.registerBlockEntity(
      Capabilities.FluidHandler.BLOCK,
      ModBlockEntityType.MULTIBLOCK_PORT_ENTITY.get(),
      (port, side) -> port.getForwardedFluids()
    );
    event.registerBlockEntity(
      aestastel.coraconic.common.energy.ILongEnergyStorage.BLOCK_CAPABILITY,
      ModBlockEntityType.MULTIBLOCK_PORT_ENTITY.get(),
      (port, side) -> port.getForwardedLongEnergy()
    );

    // 系统安装器相对面能量输入能力
    event.registerBlockEntity(
      Capabilities.EnergyStorage.BLOCK,
      ModBlockEntityType.SYSTEM_INSTALLER_ENTITY.get(),
      (installer, side) -> installer.getEnergyStorageForSide(side)
    );

    // 流体提取泵：四侧水平面能量输入 + 顶面流体输出能力
    event.registerBlockEntity(
      Capabilities.EnergyStorage.BLOCK,
      ModBlockEntityType.FLUID_EXTRACTION_PUMP_ENTITY.get(),
      (pump, side) -> pump.getEnergyStorageForSide(side)
    );
    event.registerBlockEntity(
      Capabilities.FluidHandler.BLOCK,
      ModBlockEntityType.FLUID_EXTRACTION_PUMP_ENTITY.get(),
      (pump, side) -> pump.getFluidHandlerForSide(side)
    );

    // 时间转换器：全部 6 面相对面能量输入能力
    event.registerBlockEntity(
      Capabilities.EnergyStorage.BLOCK,
      ModBlockEntityType.TIME_CONVERTER_ENTITY.get(),
      (converter, side) -> converter.getEnergyStorageForSide(side)
    );

    // 气象转换器：全部 6 面相对面能量输入能力
    event.registerBlockEntity(
      Capabilities.EnergyStorage.BLOCK,
      ModBlockEntityType.WEATHER_CONVERTER_ENTITY.get(),
      (converter, side) -> converter.getEnergyStorageForSide(side)
    );

    // 能量存储单元物品：让物品本身也能作为 FE 容器被充放电。
    // Energy storage unit items: expose their own FE storage for charging.
    registerEnergyItem(event, ModBlocks.ENERGY_STORAGE_UNIT_PRIMITIVE.get());
    registerEnergyItem(event, ModBlocks.ENERGY_STORAGE_UNIT_ENHANCED.get());
    registerEnergyItem(event, ModBlocks.ENERGY_STORAGE_UNIT_ASCENDANT.get());
    registerEnergyItem(event, ModBlocks.ENERGY_STORAGE_UNIT_SUPERIOR.get());
    event.registerItem(
      Capabilities.EnergyStorage.ITEM,
      (stack, context) ->
        stack.getItem() instanceof EnergyStorageUnitCreativeItem item
          ? item.getEnergyStorage(stack)
          : null,
      ModItems.ENERGY_STORAGE_UNIT_CREATIVE_EMPTY.get(),
      ModItems.ENERGY_STORAGE_UNIT_CREATIVE_FULL.get()
    );

    // 流体存储单元：向所有面暴露流体处理能力，并为物品形态注册便携流体能力。
    // Fluid storage units: expose face-gated fluid handlers and item capability.
    event.registerBlockEntity(
      Capabilities.FluidHandler.BLOCK,
      ModBlockEntityType.FLUID_CRYSTALLIZING_MACHINE_ENTITY.get(),
      (blockEntity, side) -> blockEntity.getFluidHandlerForSide(side)
    );
    event.registerBlockEntity(
      Capabilities.FluidHandler.BLOCK,
      ModBlockEntityType.SOLID_LIQUEFIER_ENTITY.get(),
      (blockEntity, side) -> blockEntity.getFluidHandlerForSide(side)
    );
    event.registerBlockEntity(
      Capabilities.FluidHandler.BLOCK,
      ModBlockEntityType.NEUTRINO_CAPTURER_ENTITY.get(),
      (blockEntity, side) -> blockEntity.getFluidHandlerForSide(side)
    );
    event.registerBlockEntity(
      Capabilities.FluidHandler.BLOCK,
      ModBlockEntityType.FLUID_STORAGE_UNIT_PRIMITIVE_ENTITY.get(),
      (blockEntity, side) -> blockEntity.getFluidHandlerForSide(side)
    );
    event.registerBlockEntity(
      Capabilities.FluidHandler.BLOCK,
      ModBlockEntityType.FLUID_STORAGE_UNIT_ENHANCED_ENTITY.get(),
      (blockEntity, side) -> blockEntity.getFluidHandlerForSide(side)
    );
    event.registerBlockEntity(
      Capabilities.FluidHandler.BLOCK,
      ModBlockEntityType.FLUID_STORAGE_UNIT_ASCENDANT_ENTITY.get(),
      (blockEntity, side) -> blockEntity.getFluidHandlerForSide(side)
    );
    event.registerBlockEntity(
      Capabilities.FluidHandler.BLOCK,
      ModBlockEntityType.FLUID_STORAGE_UNIT_SUPERIOR_ENTITY.get(),
      (blockEntity, side) -> blockEntity.getFluidHandlerForSide(side)
    );
    event.registerBlockEntity(
      Capabilities.FluidHandler.BLOCK,
      ModBlockEntityType.FLUID_STORAGE_UNIT_CREATIVE_ENTITY.get(),
      (blockEntity, side) -> blockEntity.getFluidHandlerForSide(side)
    );
    event.registerBlockEntity(
      Capabilities.FluidHandler.BLOCK,
      ModBlockEntityType.HEAT_GENERATOR_PRIMITIVE_ENTITY.get(),
      (blockEntity, side) -> blockEntity.getFluidHandlerForSide(side)
    );
    event.registerBlockEntity(
      Capabilities.FluidHandler.BLOCK,
      ModBlockEntityType.HEAT_GENERATOR_ENHANCED_ENTITY.get(),
      (blockEntity, side) -> blockEntity.getFluidHandlerForSide(side)
    );
    event.registerBlockEntity(
      Capabilities.FluidHandler.BLOCK,
      ModBlockEntityType.HEAT_GENERATOR_ASCENDANT_ENTITY.get(),
      (blockEntity, side) -> blockEntity.getFluidHandlerForSide(side)
    );
    event.registerBlockEntity(
      Capabilities.FluidHandler.BLOCK,
      ModBlockEntityType.HEAT_GENERATOR_SUPERIOR_ENTITY.get(),
      (blockEntity, side) -> blockEntity.getFluidHandlerForSide(side)
    );
    event.registerBlockEntity(
      Capabilities.EnergyStorage.BLOCK,
      ModBlockEntityType.TRANSFER_TERMINAL_ENTITY.get(),
      (blockEntity, side) -> blockEntity.getEnergyCapabilityForSide(side)
    );
    event.registerBlockEntity(
      Capabilities.FluidHandler.BLOCK,
      ModBlockEntityType.TRANSFER_TERMINAL_ENTITY.get(),
      (blockEntity, side) -> blockEntity.getFluidCapabilityForSide(side)
    );
    event.registerBlockEntity(
      Capabilities.ItemHandler.BLOCK,
      ModBlockEntityType.TRANSFER_TERMINAL_ENTITY.get(),
      (blockEntity, side) -> blockEntity.getItemCapabilityForSide(side)
    );
    registerFluidItem(event, ModBlocks.FLUID_STORAGE_UNIT_PRIMITIVE.get());
    registerFluidItem(event, ModBlocks.FLUID_STORAGE_UNIT_ENHANCED.get());
    registerFluidItem(event, ModBlocks.FLUID_STORAGE_UNIT_ASCENDANT.get());
    registerFluidItem(event, ModBlocks.FLUID_STORAGE_UNIT_SUPERIOR.get());
    event.registerItem(
      Capabilities.FluidHandler.ITEM,
      (stack, context) ->
        stack.getItem() instanceof FluidStorageUnitCreativeItem creativeFluid
          ? creativeFluid.getFluidHandler(stack)
          : null,
      ModItems.FLUID_STORAGE_UNIT_CREATIVE.get()
    );
    event.registerItem(
      Capabilities.FluidHandler.ITEM,
      (stack, context) -> new DragonBreathBottleFluidHandler(stack),
      Items.DRAGON_BREATH
    );
    event.registerItem(
      Capabilities.FluidHandler.ITEM,
      (stack, context) -> new DuskBottleFluidHandler(stack),
      ModItems.DUSK_BOTTLE.get()
    );
  }

  private static void registerFluidItem(
    RegisterCapabilitiesEvent event,
    Block block
  ) {
    event.registerItem(
      Capabilities.FluidHandler.ITEM,
      (stack, context) ->
        stack.getItem() instanceof FluidStorageUnitItem fluidItem
          ? fluidItem.getFluidHandler(stack)
          : null,
      block.asItem()
    );
  }

  private static void registerEnergyItem(
    RegisterCapabilitiesEvent event,
    Block block
  ) {
    if (!(block.asItem() instanceof EnergyStorageUnitItem item)) {
      throw new IllegalStateException(
        "Missing EnergyStorageUnitItem for " + block
      );
    }
    event.registerItem(
      Capabilities.EnergyStorage.ITEM,
      (stack, context) -> item.getEnergyStorage(stack),
      item
    );
  }
}
