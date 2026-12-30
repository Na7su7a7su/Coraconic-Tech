/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.blockentity;

import aestastel.coraconic.CoraconicTech;
import aestastel.coraconic.common.block.AlloyingMachineAscendantBlock;
import aestastel.coraconic.common.block.AlloyingMachineEnhancedBlock;
import aestastel.coraconic.common.block.CabinetItemStorageUnitBlock;
import aestastel.coraconic.common.block.CircuitEtchingMachineBlock;
import aestastel.coraconic.common.block.CrushingMachineBlock;
import aestastel.coraconic.common.block.ExtractionSeparatorBlock;
import aestastel.coraconic.common.block.ElementTransmutationMachineBlock;
import aestastel.coraconic.common.block.EnergyStorageUnitBlock;
import aestastel.coraconic.common.block.FluidCrystallizingMachineBlock;
import aestastel.coraconic.common.block.EnergyStorageUnitCreativeBlock;
import aestastel.coraconic.common.block.FluidStorageUnitBlock;
import aestastel.coraconic.common.block.FluidStorageUnitCreativeBlock;
import aestastel.coraconic.common.block.GeomagneticGeneratorBlock;
import aestastel.coraconic.common.block.HeatGeneratorBlock;
import aestastel.coraconic.common.block.InstrumentAssemblingMachineBlock;
import aestastel.coraconic.common.block.ItemStorageUnitBlock;
import aestastel.coraconic.common.block.ModBlocks;
import aestastel.coraconic.common.block.MultiLineProcessingMachineBlock;
import aestastel.coraconic.common.block.NeutrinoCapturerBlock;
import aestastel.coraconic.common.block.ResonanceCrystallizingMachineBlock;
import aestastel.coraconic.common.block.SmeltingMetallurgyMachineBlock;
import aestastel.coraconic.common.block.SolarGeneratorBlock;
import aestastel.coraconic.common.block.SolidLiquefierBlock;
import aestastel.coraconic.common.block.transfer.AbstractTransferNodeBlock;
import aestastel.coraconic.common.blockentity.mining.ActiveMinerBlockEntity;
import aestastel.coraconic.common.blockentity.mining.ChunkDestroyerBlockEntity;
import aestastel.coraconic.common.blockentity.mining.VoidExtractorCoreBlockEntity;
import aestastel.coraconic.common.blockentity.reactor.ResonanceReactorBlockEntity;
import aestastel.coraconic.common.blockentity.multiblock.MultiblockPortBlockEntity;
import aestastel.coraconic.common.blockentity.transfer.TransferEmitterBlockEntity;
import aestastel.coraconic.common.blockentity.transfer.TransferForwarderBlockEntity;
import aestastel.coraconic.common.blockentity.transfer.TransferRelayBlockEntity;
import aestastel.coraconic.common.blockentity.transfer.TransferTerminalBlockEntity;
import aestastel.coraconic.common.transfer.TransferNodeRole;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 方块实体类型注册器：声明物品存储单元与能量存储单元的 {@link BlockEntityType}。
 *
 * <p>物品存储三个等级共用 {@link ModBlockEntity}，能量存储三个等级共用
 * {@link EnergyStorageUnitBlockEntity}；工厂方法从方块状态读取所属方块，
 * 再取得该等级的类型、容量与速率，避免在字段初始化器里引用自身。
 *
 * <p>Block entity type registry for the item storage and energy storage units.
 * The factories read the owning block from the block state to obtain the tier's
 * type, capacity and transfer rate.
 */
public class ModBlockEntityType {

  /**
   * 方块实体类型延迟注册器。
   *
   * <p>Deferred block entity type register.
   */
  public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES =
    DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, CoraconicTech.MODID);

  /**
   * 物品存储单元 初始：81 格（9 行 × 9 列）。
   *
   * <p>Item Storage Unit Primitive: 81 slots (9 rows × 9 columns).
   */
  public static final DeferredHolder<
    BlockEntityType<?>,
    BlockEntityType<ModBlockEntity>
  > ITEM_STORAGE_UNIT_PRIMITIVE_ENTITY = BLOCK_ENTITY_TYPES.register(
    "item_storage_unit_primitive_entity",
    () ->
      BlockEntityType.Builder.of(
        ModBlockEntityType::createBlockEntity,
        ModBlocks.ITEM_STORAGE_UNIT_PRIMITIVE.get()
      ).build(null)
  );

  /**
   * 物品存储单元 强化：162 格（9 行 × 18 列）。
   *
   * <p>Item Storage Unit Enhanced: 162 slots (9 rows × 18 columns).
   */
  public static final DeferredHolder<
    BlockEntityType<?>,
    BlockEntityType<ModBlockEntity>
  > ITEM_STORAGE_UNIT_ENHANCED_ENTITY = BLOCK_ENTITY_TYPES.register(
    "item_storage_unit_enhanced_entity",
    () ->
      BlockEntityType.Builder.of(
        ModBlockEntityType::createBlockEntity,
        ModBlocks.ITEM_STORAGE_UNIT_ENHANCED.get()
      ).build(null)
  );

  /**
   * 物品存储单元 跃升：243 格（9 行 × 27 列）。
   *
   * <p>Item Storage Unit Ascendant: 243 slots (9 rows × 27 columns).
   */
  public static final DeferredHolder<
    BlockEntityType<?>,
    BlockEntityType<ModBlockEntity>
  > ITEM_STORAGE_UNIT_ASCENDANT_ENTITY = BLOCK_ENTITY_TYPES.register(
    "item_storage_unit_ascendant_entity",
    () ->
      BlockEntityType.Builder.of(
        ModBlockEntityType::createBlockEntity,
        ModBlocks.ITEM_STORAGE_UNIT_ASCENDANT.get()
      ).build(null)
  );

  /**
   * 物品存储单元 卓越：486 格（2 页 × 9 行 × 27 列）。
   *
   * <p>Item Storage Unit Superior: 486 slots (2 pages × 9 rows × 27 columns).
   */
  public static final DeferredHolder<
    BlockEntityType<?>,
    BlockEntityType<ModBlockEntity>
  > ITEM_STORAGE_UNIT_SUPERIOR_ENTITY = BLOCK_ENTITY_TYPES.register(
    "item_storage_unit_superior_entity",
    () ->
      BlockEntityType.Builder.of(
        ModBlockEntityType::createBlockEntity,
        ModBlocks.ITEM_STORAGE_UNIT_SUPERIOR.get()
      ).build(null)
  );

  /** 物品箱柜式存储单元 初始：基础容量 4,096。 */
  public static final DeferredHolder<
    BlockEntityType<?>,
    BlockEntityType<CabinetItemStorageUnitBlockEntity>
  > CABINET_ITEM_STORAGE_UNIT_PRIMITIVE_ENTITY = BLOCK_ENTITY_TYPES.register(
    "cabinet_item_storage_unit_primitive_entity",
    () ->
      BlockEntityType.Builder.of(
        ModBlockEntityType::createCabinetBlockEntity,
        ModBlocks.CABINET_ITEM_STORAGE_UNIT_PRIMITIVE.get()
      ).build(null)
  );

  /** 物品箱柜式存储单元 强化：基础容量 16,384。 */
  public static final DeferredHolder<
    BlockEntityType<?>,
    BlockEntityType<CabinetItemStorageUnitBlockEntity>
  > CABINET_ITEM_STORAGE_UNIT_ENHANCED_ENTITY = BLOCK_ENTITY_TYPES.register(
    "cabinet_item_storage_unit_enhanced_entity",
    () ->
      BlockEntityType.Builder.of(
        ModBlockEntityType::createCabinetBlockEntity,
        ModBlocks.CABINET_ITEM_STORAGE_UNIT_ENHANCED.get()
      ).build(null)
  );

  /** 物品箱柜式存储单元 跃升：基础容量 65,536。 */
  public static final DeferredHolder<
    BlockEntityType<?>,
    BlockEntityType<CabinetItemStorageUnitBlockEntity>
  > CABINET_ITEM_STORAGE_UNIT_ASCENDANT_ENTITY = BLOCK_ENTITY_TYPES.register(
    "cabinet_item_storage_unit_ascendant_entity",
    () ->
      BlockEntityType.Builder.of(
        ModBlockEntityType::createCabinetBlockEntity,
        ModBlocks.CABINET_ITEM_STORAGE_UNIT_ASCENDANT.get()
      ).build(null)
  );

  /** 物品箱柜式存储单元 卓越：基础容量 262,144。 */
  public static final DeferredHolder<
    BlockEntityType<?>,
    BlockEntityType<CabinetItemStorageUnitBlockEntity>
  > CABINET_ITEM_STORAGE_UNIT_SUPERIOR_ENTITY = BLOCK_ENTITY_TYPES.register(
    "cabinet_item_storage_unit_superior_entity",
    () ->
      BlockEntityType.Builder.of(
        ModBlockEntityType::createCabinetBlockEntity,
        ModBlocks.CABINET_ITEM_STORAGE_UNIT_SUPERIOR.get()
      ).build(null)
  );

  /** 物品箱柜式存储单元 创造：无限容量，空态销毁，GUI 标记后无限供给。 */
  public static final DeferredHolder<
    BlockEntityType<?>,
    BlockEntityType<CabinetItemStorageUnitBlockEntity>
  > CABINET_ITEM_STORAGE_UNIT_CREATIVE_ENTITY = BLOCK_ENTITY_TYPES.register(
    "cabinet_item_storage_unit_creative_entity",
    () ->
      BlockEntityType.Builder.of(
        ModBlockEntityType::createCabinetBlockEntity,
        ModBlocks.CABINET_ITEM_STORAGE_UNIT_CREATIVE.get()
      ).build(null)
  );

  /**
   * 能量存储单元 初始：32,000,000 FE，4,000,000 FE/t。
   *
   * <p>Energy Storage Unit Primitive: 32,000,000 FE, 4,000,000 FE/t.
   */
  public static final DeferredHolder<
    BlockEntityType<?>,
    BlockEntityType<EnergyStorageUnitBlockEntity>
  > ENERGY_STORAGE_UNIT_PRIMITIVE_ENTITY = BLOCK_ENTITY_TYPES.register(
    "energy_storage_unit_primitive_entity",
    () ->
      BlockEntityType.Builder.of(
        ModBlockEntityType::createEnergyBlockEntity,
        ModBlocks.ENERGY_STORAGE_UNIT_PRIMITIVE.get()
      ).build(null)
  );

  /**
   * 能量存储单元 强化：320,000,000 FE，16,000,000 FE/t。
   *
   * <p>Energy Storage Unit Enhanced: 320,000,000 FE, 16,000,000 FE/t.
   */
  public static final DeferredHolder<
    BlockEntityType<?>,
    BlockEntityType<EnergyStorageUnitBlockEntity>
  > ENERGY_STORAGE_UNIT_ENHANCED_ENTITY = BLOCK_ENTITY_TYPES.register(
    "energy_storage_unit_enhanced_entity",
    () ->
      BlockEntityType.Builder.of(
        ModBlockEntityType::createEnergyBlockEntity,
        ModBlocks.ENERGY_STORAGE_UNIT_ENHANCED.get()
      ).build(null)
  );

  /**
   * 能量存储单元 跃升：3,200,000,000 FE（3.2G），64,000,000 FE/t。
   *
   * <p>Energy Storage Unit Ascendant: 3,200,000,000 FE (3.2G), 64,000,000 FE/t.
   */
  public static final DeferredHolder<
    BlockEntityType<?>,
    BlockEntityType<EnergyStorageUnitBlockEntity>
  > ENERGY_STORAGE_UNIT_ASCENDANT_ENTITY = BLOCK_ENTITY_TYPES.register(
    "energy_storage_unit_ascendant_entity",
    () ->
      BlockEntityType.Builder.of(
        ModBlockEntityType::createEnergyBlockEntity,
        ModBlocks.ENERGY_STORAGE_UNIT_ASCENDANT.get()
      ).build(null)
  );

  /**
   * 能量存储单元 卓越：32,000,000,000 FE，256,000,000 FE/t。
   *
   * <p>Energy Storage Unit Superior: 32,000,000,000 FE, 256,000,000 FE/t.
   */
  public static final DeferredHolder<
    BlockEntityType<?>,
    BlockEntityType<EnergyStorageUnitBlockEntity>
  > ENERGY_STORAGE_UNIT_SUPERIOR_ENTITY = BLOCK_ENTITY_TYPES.register(
    "energy_storage_unit_superior_entity",
    () ->
      BlockEntityType.Builder.of(
        ModBlockEntityType::createEnergyBlockEntity,
        ModBlocks.ENERGY_STORAGE_UNIT_SUPERIOR.get()
      ).build(null)
  );

  /**
   * 能量存储单元 创造：空状态恒为 0 FE，满状态恒为 {@link Integer#MAX_VALUE}。
   *
   * <p>Energy Storage Unit Creative: 0 FE when empty, {@link Integer#MAX_VALUE} when full.
   */
  public static final DeferredHolder<
    BlockEntityType<?>,
    BlockEntityType<EnergyStorageUnitCreativeBlockEntity>
  > ENERGY_STORAGE_UNIT_CREATIVE_ENTITY = BLOCK_ENTITY_TYPES.register(
    "energy_storage_unit_creative_entity",
    () ->
      BlockEntityType.Builder.of(
        ModBlockEntityType::createCreativeEnergyBlockEntity,
        ModBlocks.ENERGY_STORAGE_UNIT_CREATIVE.get()
      ).build(null)
  );

  /**
   * 流体存储单元 初始：25,600 mB，512 mB/t。
   *
   * <p>Fluid Storage Unit Primitive: 25,600 mB, 512 mB/t.
   */
  public static final DeferredHolder<
    BlockEntityType<?>,
    BlockEntityType<FluidStorageUnitBlockEntity>
  > FLUID_STORAGE_UNIT_PRIMITIVE_ENTITY = BLOCK_ENTITY_TYPES.register(
    "fluid_storage_unit_primitive_entity",
    () ->
      BlockEntityType.Builder.of(
        ModBlockEntityType::createFluidBlockEntity,
        ModBlocks.FLUID_STORAGE_UNIT_PRIMITIVE.get()
      ).build(null)
  );

  /**
   * 流体存储单元 强化：512,000 mB，1,024 mB/t。
   *
   * <p>Fluid Storage Unit Enhanced: 512,000 mB, 1,024 mB/t.
   */
  public static final DeferredHolder<
    BlockEntityType<?>,
    BlockEntityType<FluidStorageUnitBlockEntity>
  > FLUID_STORAGE_UNIT_ENHANCED_ENTITY = BLOCK_ENTITY_TYPES.register(
    "fluid_storage_unit_enhanced_entity",
    () ->
      BlockEntityType.Builder.of(
        ModBlockEntityType::createFluidBlockEntity,
        ModBlocks.FLUID_STORAGE_UNIT_ENHANCED.get()
      ).build(null)
  );

  /**
   * 流体存储单元 跃升：1,024,000 mB，20,480 mB/t。
   *
   * <p>Fluid Storage Unit Ascendant: 1,024,000 mB, 20,480 mB/t.
   */
  public static final DeferredHolder<
    BlockEntityType<?>,
    BlockEntityType<FluidStorageUnitBlockEntity>
  > FLUID_STORAGE_UNIT_ASCENDANT_ENTITY = BLOCK_ENTITY_TYPES.register(
    "fluid_storage_unit_ascendant_entity",
    () ->
      BlockEntityType.Builder.of(
        ModBlockEntityType::createFluidBlockEntity,
        ModBlocks.FLUID_STORAGE_UNIT_ASCENDANT.get()
      ).build(null)
  );

  /**
   * 流体存储单元 卓越：20,480,000 mB，40,960 mB/t。
   *
   * <p>Fluid Storage Unit Superior: 20,480,000 mB, 40,960 mB/t.
   */
  public static final DeferredHolder<
    BlockEntityType<?>,
    BlockEntityType<FluidStorageUnitBlockEntity>
  > FLUID_STORAGE_UNIT_SUPERIOR_ENTITY = BLOCK_ENTITY_TYPES.register(
    "fluid_storage_unit_superior_entity",
    () ->
      BlockEntityType.Builder.of(
        ModBlockEntityType::createFluidBlockEntity,
        ModBlocks.FLUID_STORAGE_UNIT_SUPERIOR.get()
      ).build(null)
  );

  /**
   * 流体存储单元 创造：空态销毁流体，满态按 {@link Integer#MAX_VALUE} 无限输出。
   *
   * <p>Fluid Storage Unit Creative: voids fluids when empty; infinitely outputs
   * {@link Integer#MAX_VALUE} mB when full.
   */
  public static final DeferredHolder<
    BlockEntityType<?>,
    BlockEntityType<FluidStorageUnitCreativeBlockEntity>
  > FLUID_STORAGE_UNIT_CREATIVE_ENTITY = BLOCK_ENTITY_TYPES.register(
    "fluid_storage_unit_creative_entity",
    () ->
      BlockEntityType.Builder.of(
        ModBlockEntityType::createCreativeFluidBlockEntity,
        ModBlocks.FLUID_STORAGE_UNIT_CREATIVE.get()
      ).build(null)
  );

  /**
   * 合金仪（初始 1 线）。
   *
   * <p>Alloying Machine (Primitive 1-line).
   */
  public static final DeferredHolder<
    BlockEntityType<?>,
    BlockEntityType<AlloyingMachineEnhancedBlockEntity>
  > ALLOYING_MACHINE_ENHANCED_ENTITY = BLOCK_ENTITY_TYPES.register(
    "alloying_furnace_enhanced_entity",
    () ->
      BlockEntityType.Builder.of(
        ModBlockEntityType::createAlloyingMachineEnhancedBlockEntity,
        ModBlocks.ALLOYING_MACHINE_PRIMITIVE.get()
      ).build(null)
  );

  /**
   * 合金仪（强化 3 线 / 跃升 5 线）。
   *
   * <p>Alloying Machine (Enhanced 3-line / Ascendant 5-line).
   */
  public static final DeferredHolder<
    BlockEntityType<?>,
    BlockEntityType<AlloyingMachineAscendantBlockEntity>
  > ALLOYING_MACHINE_ASCENDANT_ENTITY = BLOCK_ENTITY_TYPES.register(
    "alloying_furnace_ascendant_entity",
    () ->
      BlockEntityType.Builder.of(
        ModBlockEntityType::createAlloyingMachineAscendantBlockEntity,
        ModBlocks.ALLOYING_MACHINE_ENHANCED.get(),
        ModBlocks.ALLOYING_MACHINE_ASCENDANT.get()
      ).build(null)
  );

  /**
   * 合金仪 卓越（7 线）。
   *
   * <p>Alloying Machine Superior (7-line).
   */
  public static final DeferredHolder<
    BlockEntityType<?>,
    BlockEntityType<AlloyingMachineAscendantBlockEntity>
  > ALLOYING_MACHINE_SUPERIOR_ENTITY = BLOCK_ENTITY_TYPES.register(
    "alloying_furnace_superior_entity",
    () ->
      BlockEntityType.Builder.of(
        ModBlockEntityType::createAlloyingMachineAscendantBlockEntity,
        ModBlocks.ALLOYING_MACHINE_SUPERIOR.get()
      ).build(null)
  );

  /**
   * 共振晶化仪（初始 1 线）。
   *
   * <p>Resonance Crystallizing Machine (Primitive 1-line).
   */
  public static final DeferredHolder<
    BlockEntityType<?>,
    BlockEntityType<ResonanceCrystallizingMachineBlockEntity>
  > RESONANCE_CRYSTALLIZING_MACHINE_ENTITY = BLOCK_ENTITY_TYPES.register(
    "resonance_crystallizing_machine_entity",
    () ->
      BlockEntityType.Builder.of(
        ModBlockEntityType::createResonanceCrystallizingMachineBlockEntity,
        ModBlocks.RESONANCE_CRYSTALLIZING_MACHINE_PRIMITIVE.get()
      ).build(null)
  );

  /**
   * 器械组合仪（初始 1 线）。
   *
   * <p>Instrument Assembling Machine (Primitive 1-line).
   */
  public static final DeferredHolder<
    BlockEntityType<?>,
    BlockEntityType<InstrumentAssemblingMachineBlockEntity>
  > INSTRUMENT_ASSEMBLING_MACHINE_ENTITY = BLOCK_ENTITY_TYPES.register(
    "instrument_assembling_machine_entity",
    () ->
      BlockEntityType.Builder.of(
        ModBlockEntityType::createInstrumentAssemblingMachineBlockEntity,
        ModBlocks.INSTRUMENT_ASSEMBLING_MACHINE_PRIMITIVE.get()
      ).build(null)
  );

  /**
   * 元素嬗变仪（单产线，卓越规格）。
   *
   * <p>Element Transmutation Machine (single-line, Superior specs).
   */
  public static final DeferredHolder<
    BlockEntityType<?>,
    BlockEntityType<ElementTransmutationMachineBlockEntity>
  > ELEMENT_TRANSMUTATION_MACHINE_ENTITY = BLOCK_ENTITY_TYPES.register(
    "element_transmutation_machine_entity",
    () ->
      BlockEntityType.Builder.of(
        ModBlockEntityType::createElementTransmutationMachineBlockEntity,
        ModBlocks.ELEMENT_TRANSMUTATION_MACHINE.get()
      ).build(null)
  );

  /**
   * 流体结晶器（四级共用）。
   *
   * <p>Fluid Crystallizer (shared across all 4 tiers).
   */
  public static final DeferredHolder<
    BlockEntityType<?>,
    BlockEntityType<FluidCrystallizingMachineBlockEntity>
  > FLUID_CRYSTALLIZING_MACHINE_ENTITY = BLOCK_ENTITY_TYPES.register(
    "fluid_crystallizing_machine_entity",
    () ->
      BlockEntityType.Builder.of(
        ModBlockEntityType::createFluidCrystallizingMachineBlockEntity,
        ModBlocks.FLUID_CRYSTALLIZING_MACHINE_PRIMITIVE.get(),
        ModBlocks.FLUID_CRYSTALLIZING_MACHINE_ENHANCED.get(),
        ModBlocks.FLUID_CRYSTALLIZING_MACHINE_ASCENDANT.get(),
        ModBlocks.FLUID_CRYSTALLIZING_MACHINE_SUPERIOR.get()
      ).build(null)
  );

  /**
   * 固体液化机（四阶共用）。
   *
   * <p>Solid Liquefier (shared across all 4 tiers).
   */
  public static final DeferredHolder<
    BlockEntityType<?>,
    BlockEntityType<SolidLiquefierBlockEntity>
  > SOLID_LIQUEFIER_ENTITY = BLOCK_ENTITY_TYPES.register(
    "solid_liquefier_entity",
    () ->
      BlockEntityType.Builder.of(
        ModBlockEntityType::createSolidLiquefierBlockEntity,
        ModBlocks.SOLID_LIQUEFIER_PRIMITIVE.get(),
        ModBlocks.SOLID_LIQUEFIER_ENHANCED.get(),
        ModBlocks.SOLID_LIQUEFIER_ASCENDANT.get(),
        ModBlocks.SOLID_LIQUEFIER_SUPERIOR.get()
      ).build(null)
  );

  /**
   * 中微子俘获仪（一阶）。
   *
   * <p>Neutrino Capturer (single tier).
   */
  public static final DeferredHolder<
    BlockEntityType<?>,
    BlockEntityType<NeutrinoCapturerBlockEntity>
  > NEUTRINO_CAPTURER_ENTITY = BLOCK_ENTITY_TYPES.register(
    "neutrino_capturer_entity",
    () ->
      BlockEntityType.Builder.of(
        ModBlockEntityType::createNeutrinoCapturerBlockEntity,
        ModBlocks.NEUTRINO_CAPTURER.get()
      ).build(null)
  );

  /**
   * 电路蚀刻仪（初始 1 线）。
   *
   * <p>Circuit Etching Machine (Primitive 1-line).
   */
  public static final DeferredHolder<
    BlockEntityType<?>,
    BlockEntityType<CircuitEtchingMachineBlockEntity>
  > CIRCUIT_ETCHING_MACHINE_ENTITY = BLOCK_ENTITY_TYPES.register(
    "circuit_etching_machine_entity",
    () ->
      BlockEntityType.Builder.of(
        ModBlockEntityType::createCircuitEtchingMachineBlockEntity,
        ModBlocks.CIRCUIT_ETCHING_MACHINE_PRIMITIVE.get()
      ).build(null)
  );

  /**
   * 粉碎仪（初始 1 线）。
   *
   * <p>Crushing Machine (Primitive 1-line).
   */
  public static final DeferredHolder<
    BlockEntityType<?>,
    BlockEntityType<CrushingMachineBlockEntity>
  > CRUSHING_MACHINE_ENTITY = BLOCK_ENTITY_TYPES.register(
    "crushing_machine_entity",
    () ->
      BlockEntityType.Builder.of(
        ModBlockEntityType::createCrushingMachineBlockEntity,
        ModBlocks.CRUSHING_MACHINE_PRIMITIVE.get()
      ).build(null)
  );

  /**
   * 萃取分离机（初始 1 线）。
   *
   * <p>Extraction Separator (Primitive 1-line).
   */
  public static final DeferredHolder<
    BlockEntityType<?>,
    BlockEntityType<ExtractionSeparatorBlockEntity>
  > EXTRACTION_SEPARATOR_ENTITY = BLOCK_ENTITY_TYPES.register(
    "extraction_separator_entity",
    () ->
      BlockEntityType.Builder.of(
        ModBlockEntityType::createExtractionSeparatorBlockEntity,
        ModBlocks.EXTRACTION_SEPARATOR_PRIMITIVE.get()
      ).build(null)
  );

  /**
   * 多线程工作机器（各家族强化 3 线 / 跃升 5 线 / 卓越 7 线）。
   *
   * <p>Generic multi-line processing machine block entity (Enhanced 3-line /
   * Ascendant 5-line / Superior 7-line).
   */
  public static final DeferredHolder<
    BlockEntityType<?>,
    BlockEntityType<MultiLineProcessingMachineBlockEntity>
  > MULTI_LINE_PROCESSING_MACHINE_ENTITY = BLOCK_ENTITY_TYPES.register(
    "multi_line_processing_machine_entity",
    () ->
      BlockEntityType.Builder.of(
        ModBlockEntityType::createMultiLineProcessingMachineBlockEntity,
        ModBlocks.RESONANCE_CRYSTALLIZING_MACHINE_ENHANCED.get(),
        ModBlocks.RESONANCE_CRYSTALLIZING_MACHINE_ASCENDANT.get(),
        ModBlocks.RESONANCE_CRYSTALLIZING_MACHINE_SUPERIOR.get(),
        ModBlocks.SMELTING_METALLURGY_MACHINE_ENHANCED.get(),
        ModBlocks.SMELTING_METALLURGY_MACHINE_ASCENDANT.get(),
        ModBlocks.SMELTING_METALLURGY_MACHINE_SUPERIOR.get(),
        ModBlocks.INSTRUMENT_ASSEMBLING_MACHINE_ENHANCED.get(),
        ModBlocks.INSTRUMENT_ASSEMBLING_MACHINE_ASCENDANT.get(),
        ModBlocks.INSTRUMENT_ASSEMBLING_MACHINE_SUPERIOR.get(),
        ModBlocks.CIRCUIT_ETCHING_MACHINE_ENHANCED.get(),
        ModBlocks.CIRCUIT_ETCHING_MACHINE_ASCENDANT.get(),
        ModBlocks.CIRCUIT_ETCHING_MACHINE_SUPERIOR.get(),
        ModBlocks.CRUSHING_MACHINE_ENHANCED.get(),
        ModBlocks.CRUSHING_MACHINE_ASCENDANT.get(),
        ModBlocks.CRUSHING_MACHINE_SUPERIOR.get(),
        ModBlocks.EXTRACTION_SEPARATOR_ENHANCED.get(),
        ModBlocks.EXTRACTION_SEPARATOR_ASCENDANT.get(),
        ModBlocks.EXTRACTION_SEPARATOR_SUPERIOR.get()
      ).build(null)
  );

  /**
   * 熔炼冶金仪（初始 1 线）。
   *
   * <p>Smelting-Metallurgy Machine (Primitive 1-line).
   */
  public static final DeferredHolder<
    BlockEntityType<?>,
    BlockEntityType<SmeltingMetallurgyMachineBlockEntity>
  > SMELTING_METALLURGY_MACHINE_ENHANCED_ENTITY = BLOCK_ENTITY_TYPES.register(
    "smelting_metallurgy_furnace_enhanced_entity",
    () ->
      BlockEntityType.Builder.of(
        ModBlockEntityType::createSmeltingMetallurgyMachineBlockEntity,
        ModBlocks.SMELTING_METALLURGY_MACHINE_PRIMITIVE.get()
      ).build(null)
  );

  /**
   * 热力发电机 初始。
   *
   * <p>Heat Generator Primitive.
   */
  public static final DeferredHolder<
    BlockEntityType<?>,
    BlockEntityType<HeatGeneratorBlockEntity>
  > HEAT_GENERATOR_PRIMITIVE_ENTITY = BLOCK_ENTITY_TYPES.register(
    "heat_generator_primitive_entity",
    () ->
      BlockEntityType.Builder.of(
        ModBlockEntityType::createHeatGeneratorBlockEntity,
        ModBlocks.HEAT_GENERATOR_PRIMITIVE.get()
      ).build(null)
  );

  /**
   * 热力发电机 强化。
   *
   * <p>Heat Generator Enhanced.
   */
  public static final DeferredHolder<
    BlockEntityType<?>,
    BlockEntityType<HeatGeneratorBlockEntity>
  > HEAT_GENERATOR_ENHANCED_ENTITY = BLOCK_ENTITY_TYPES.register(
    "heat_generator_enhanced_entity",
    () ->
      BlockEntityType.Builder.of(
        ModBlockEntityType::createHeatGeneratorBlockEntity,
        ModBlocks.HEAT_GENERATOR_ENHANCED.get()
      ).build(null)
  );

  /**
   * 热力发电机 跃升。
   *
   * <p>Heat Generator Ascendant.
   */
  public static final DeferredHolder<
    BlockEntityType<?>,
    BlockEntityType<HeatGeneratorBlockEntity>
  > HEAT_GENERATOR_ASCENDANT_ENTITY = BLOCK_ENTITY_TYPES.register(
    "heat_generator_ascendant_entity",
    () ->
      BlockEntityType.Builder.of(
        ModBlockEntityType::createHeatGeneratorBlockEntity,
        ModBlocks.HEAT_GENERATOR_ASCENDANT.get()
      ).build(null)
  );

  /**
   * 热力发电机 卓越。
   *
   * <p>Heat Generator Superior.
   */
  public static final DeferredHolder<
    BlockEntityType<?>,
    BlockEntityType<HeatGeneratorBlockEntity>
  > HEAT_GENERATOR_SUPERIOR_ENTITY = BLOCK_ENTITY_TYPES.register(
    "heat_generator_superior_entity",
    () ->
      BlockEntityType.Builder.of(
        ModBlockEntityType::createHeatGeneratorBlockEntity,
        ModBlocks.HEAT_GENERATOR_SUPERIOR.get()
      ).build(null)
  );

  /**
   * 太阳能发电机 初始至卓越：共用方块实体逻辑，等级由所属方块提供。
   *
   * <p>Solar Generators Primitive–Superior: shared block entity logic with the tier
   * supplied by the owning block.
   */
  public static final DeferredHolder<
    BlockEntityType<?>,
    BlockEntityType<SolarGeneratorBlockEntity>
  > SOLAR_GENERATOR_PRIMITIVE_ENTITY = BLOCK_ENTITY_TYPES.register(
    "solar_generator_primitive_entity",
    () ->
      BlockEntityType.Builder.of(
        ModBlockEntityType::createSolarGeneratorBlockEntity,
        ModBlocks.SOLAR_GENERATOR_PRIMITIVE.get()
      ).build(null)
  );

  /**
   * 地磁发电机 初始：复用太阳能方块实体逻辑，独立注册便于能力绑定。
   *
   * <p>Geomagnetic Generator Primitive: reuses the solar block entity logic and is
   * registered separately for capability binding.
   */
  public static final DeferredHolder<
    BlockEntityType<?>,
    BlockEntityType<GeomagneticGeneratorBlockEntity>
  > GEOMAGNETIC_GENERATOR_PRIMITIVE_ENTITY = BLOCK_ENTITY_TYPES.register(
    "geomagnetic_generator_primitive_entity",
    () ->
      BlockEntityType.Builder.of(
        ModBlockEntityType::createGeomagneticGeneratorBlockEntity,
        ModBlocks.GEOMAGNETIC_GENERATOR_PRIMITIVE.get()
      ).build(null)
  );

  public static final DeferredHolder<
    BlockEntityType<?>,
    BlockEntityType<GeomagneticGeneratorBlockEntity>
  > GEOMAGNETIC_GENERATOR_ENHANCED_ENTITY = BLOCK_ENTITY_TYPES.register(
    "geomagnetic_generator_enhanced_entity",
    () ->
      BlockEntityType.Builder.of(
        ModBlockEntityType::createGeomagneticGeneratorBlockEntity,
        ModBlocks.GEOMAGNETIC_GENERATOR_ENHANCED.get()
      ).build(null)
  );

  public static final DeferredHolder<
    BlockEntityType<?>,
    BlockEntityType<GeomagneticGeneratorBlockEntity>
  > GEOMAGNETIC_GENERATOR_ASCENDANT_ENTITY = BLOCK_ENTITY_TYPES.register(
    "geomagnetic_generator_ascendant_entity",
    () ->
      BlockEntityType.Builder.of(
        ModBlockEntityType::createGeomagneticGeneratorBlockEntity,
        ModBlocks.GEOMAGNETIC_GENERATOR_ASCENDANT.get()
      ).build(null)
  );

  public static final DeferredHolder<
    BlockEntityType<?>,
    BlockEntityType<GeomagneticGeneratorBlockEntity>
  > GEOMAGNETIC_GENERATOR_SUPERIOR_ENTITY = BLOCK_ENTITY_TYPES.register(
    "geomagnetic_generator_superior_entity",
    () ->
      BlockEntityType.Builder.of(
        ModBlockEntityType::createGeomagneticGeneratorBlockEntity,
        ModBlocks.GEOMAGNETIC_GENERATOR_SUPERIOR.get()
      ).build(null)
  );

  public static final DeferredHolder<
    BlockEntityType<?>,
    BlockEntityType<SolarGeneratorBlockEntity>
  > SOLAR_GENERATOR_ENHANCED_ENTITY = BLOCK_ENTITY_TYPES.register(
    "solar_generator_enhanced_entity",
    () ->
      BlockEntityType.Builder.of(
        ModBlockEntityType::createSolarGeneratorBlockEntity,
        ModBlocks.SOLAR_GENERATOR_ENHANCED.get()
      ).build(null)
  );

  public static final DeferredHolder<
    BlockEntityType<?>,
    BlockEntityType<SolarGeneratorBlockEntity>
  > SOLAR_GENERATOR_ASCENDANT_ENTITY = BLOCK_ENTITY_TYPES.register(
    "solar_generator_ascendant_entity",
    () ->
      BlockEntityType.Builder.of(
        ModBlockEntityType::createSolarGeneratorBlockEntity,
        ModBlocks.SOLAR_GENERATOR_ASCENDANT.get()
      ).build(null)
  );

  public static final DeferredHolder<
    BlockEntityType<?>,
    BlockEntityType<SolarGeneratorBlockEntity>
  > SOLAR_GENERATOR_SUPERIOR_ENTITY = BLOCK_ENTITY_TYPES.register(
    "solar_generator_superior_entity",
    () ->
      BlockEntityType.Builder.of(
        ModBlockEntityType::createSolarGeneratorBlockEntity,
        ModBlocks.SOLAR_GENERATOR_SUPERIOR.get()
      ).build(null)
  );

  public static final DeferredHolder<
    BlockEntityType<?>,
    BlockEntityType<TransferTerminalBlockEntity>
  > TRANSFER_TERMINAL_ENTITY = BLOCK_ENTITY_TYPES.register(
    "transfer_terminal_entity",
    () ->
      BlockEntityType.Builder.of(
        ModBlockEntityType::createTransferTerminalBlockEntity,
        ModBlocks.getTransferNodeBlocksByRole(TransferNodeRole.TERMINAL)
      ).build(null)
  );

  public static final DeferredHolder<
    BlockEntityType<?>,
    BlockEntityType<TransferRelayBlockEntity>
  > TRANSFER_RELAY_ENTITY = BLOCK_ENTITY_TYPES.register(
    "transfer_relay_entity",
    () ->
      BlockEntityType.Builder.of(
        ModBlockEntityType::createTransferRelayBlockEntity,
        ModBlocks.getTransferNodeBlocksByRole(TransferNodeRole.RELAY)
      ).build(null)
  );

  public static final DeferredHolder<
    BlockEntityType<?>,
    BlockEntityType<TransferEmitterBlockEntity>
  > TRANSFER_EMITTER_ENTITY = BLOCK_ENTITY_TYPES.register(
    "transfer_emitter_entity",
    () ->
      BlockEntityType.Builder.of(
        ModBlockEntityType::createTransferEmitterBlockEntity,
        ModBlocks.getTransferNodeBlocksByRole(TransferNodeRole.EMITTER)
      ).build(null)
  );

  public static final DeferredHolder<
    BlockEntityType<?>,
    BlockEntityType<TransferForwarderBlockEntity>
  > TRANSFER_FORWARDER_ENTITY = BLOCK_ENTITY_TYPES.register(
    "transfer_forwarder_entity",
    () ->
      BlockEntityType.Builder.of(
        ModBlockEntityType::createTransferForwarderBlockEntity,
        ModBlocks.getTransferNodeBlocksByRole(TransferNodeRole.FORWARDER)
      ).build(null)
  );

  public static final DeferredHolder<
    BlockEntityType<?>,
    BlockEntityType<ActiveMinerBlockEntity>
  > ACTIVE_MINER_ENTITY = BLOCK_ENTITY_TYPES.register(
    "active_miner_entity",
    () ->
      BlockEntityType.Builder.of(
        (pos, state) ->
          new ActiveMinerBlockEntity(
            ModBlockEntityType.ACTIVE_MINER_ENTITY.get(),
            pos,
            state
          ),
        ModBlocks.ACTIVE_MINER.get()
      ).build(null)
  );

  public static final DeferredHolder<
    BlockEntityType<?>,
    BlockEntityType<ChunkDestroyerBlockEntity>
  > CHUNK_DESTROYER_ENTITY = BLOCK_ENTITY_TYPES.register(
    "chunk_destroyer_entity",
    () ->
      BlockEntityType.Builder.of(
        (pos, state) ->
          new ChunkDestroyerBlockEntity(
            ModBlockEntityType.CHUNK_DESTROYER_ENTITY.get(),
            pos,
            state
          ),
        ModBlocks.CHUNK_DESTROYER.get()
      ).build(null)
  );

  public static final DeferredHolder<
    BlockEntityType<?>,
    BlockEntityType<VoidExtractorCoreBlockEntity>
  > VOID_EXTRACTOR_CORE_ENTITY = BLOCK_ENTITY_TYPES.register(
    "void_extractor_core_entity",
    () ->
      BlockEntityType.Builder.of(
        (pos, state) ->
          new VoidExtractorCoreBlockEntity(
            ModBlockEntityType.VOID_EXTRACTOR_CORE_ENTITY.get(),
            pos,
            state
          ),
        ModBlocks.VOID_EXTRACTOR_CORE_PRIMITIVE.get(),
        ModBlocks.VOID_EXTRACTOR_CORE_ENHANCED.get(),
        ModBlocks.VOID_EXTRACTOR_CORE_ASCENDANT.get(),
        ModBlocks.VOID_EXTRACTOR_CORE_SUPERIOR.get()
      ).build(null)
  );

  public static final DeferredHolder<
    BlockEntityType<?>,
    BlockEntityType<MultiblockPortBlockEntity>
  > MULTIBLOCK_PORT_ENTITY = BLOCK_ENTITY_TYPES.register(
    "multiblock_port_entity",
    () ->
      BlockEntityType.Builder.of(
        (pos, state) ->
          new MultiblockPortBlockEntity(
            ModBlockEntityType.MULTIBLOCK_PORT_ENTITY.get(),
            pos,
            state
          ),
        ModBlocks.MULTIBLOCK_ENERGY_INPUT_PORT.get(),
        ModBlocks.MULTIBLOCK_ENERGY_OUTPUT_PORT.get(),
        ModBlocks.MULTIBLOCK_ITEM_INPUT_PORT.get(),
        ModBlocks.MULTIBLOCK_ITEM_OUTPUT_PORT.get(),
        ModBlocks.MULTIBLOCK_FLUID_INPUT_PORT.get(),
        ModBlocks.MULTIBLOCK_FLUID_OUTPUT_PORT.get(),
        ModBlocks.MULTIBLOCK_HIGH_FLUX_ENERGY_PORT.get()
      ).build(null)
  );

  public static final DeferredHolder<
    BlockEntityType<?>,
    BlockEntityType<
      aestastel.coraconic.common.blockentity.fusion.SingularityReactorBlockEntity
    >
  > SINGULARITY_REACTOR_ENTITY = BLOCK_ENTITY_TYPES.register(
    "singularity_reactor_entity",
    () ->
      BlockEntityType.Builder.of(
        (pos, state) ->
          new aestastel.coraconic.common.blockentity.fusion.SingularityReactorBlockEntity(
            ModBlockEntityType.SINGULARITY_REACTOR_ENTITY.get(),
            pos,
            state
          ),
        ModBlocks.SINGULARITY_REACTOR_CONTROLLER.get()
      ).build(null)
  );

  public static final DeferredHolder<
    BlockEntityType<?>,
    BlockEntityType<ResonanceReactorBlockEntity>
  > RESONANCE_REACTOR_ENTITY = BLOCK_ENTITY_TYPES.register(
    "resonance_reactor_entity",
    () ->
      BlockEntityType.Builder.of(
        (pos, state) ->
          new ResonanceReactorBlockEntity(
            ModBlockEntityType.RESONANCE_REACTOR_ENTITY.get(),
            pos,
            state
          ),
        ModBlocks.RESONANCE_REACTOR_CONTROLLER.get(),
        ModBlocks.ADVANCED_RESONANCE_REACTOR_CONTROLLER.get()
      ).build(null)
  );

  public static final DeferredHolder<
    BlockEntityType<?>,
    BlockEntityType<SystemInstallerBlockEntity>
  > SYSTEM_INSTALLER_ENTITY = BLOCK_ENTITY_TYPES.register(
    "system_installer_entity",
    () ->
      BlockEntityType.Builder.of(
        (pos, state) ->
          new SystemInstallerBlockEntity(
            ModBlockEntityType.SYSTEM_INSTALLER_ENTITY.get(),
            pos,
            state
          ),
        ModBlocks.SYSTEM_INSTALLER.get()
      ).build(null)
  );

  public static final DeferredHolder<
    BlockEntityType<?>,
    BlockEntityType<FluidExtractionPumpBlockEntity>
  > FLUID_EXTRACTION_PUMP_ENTITY = BLOCK_ENTITY_TYPES.register(
    "fluid_extraction_pump_entity",
    () ->
      BlockEntityType.Builder.of(
        (pos, state) ->
          new FluidExtractionPumpBlockEntity(
            ModBlockEntityType.FLUID_EXTRACTION_PUMP_ENTITY.get(),
            pos,
            state
          ),
        ModBlocks.FLUID_EXTRACTION_PUMP.get()
      ).build(null)
  );

  public static final DeferredHolder<
    BlockEntityType<?>,
    BlockEntityType<TimeConverterBlockEntity>
  > TIME_CONVERTER_ENTITY = BLOCK_ENTITY_TYPES.register(
    "time_converter_entity",
    () ->
      BlockEntityType.Builder.of(
        (pos, state) ->
          new TimeConverterBlockEntity(
            ModBlockEntityType.TIME_CONVERTER_ENTITY.get(),
            pos,
            state
          ),
        ModBlocks.TIME_CONVERTER.get()
      ).build(null)
  );

  public static final DeferredHolder<
    BlockEntityType<?>,
    BlockEntityType<WeatherConverterBlockEntity>
  > WEATHER_CONVERTER_ENTITY = BLOCK_ENTITY_TYPES.register(
    "weather_converter_entity",
    () ->
      BlockEntityType.Builder.of(
        (pos, state) ->
          new WeatherConverterBlockEntity(
            ModBlockEntityType.WEATHER_CONVERTER_ENTITY.get(),
            pos,
            state
          ),
        ModBlocks.WEATHER_CONVERTER.get()
      ).build(null)
  );

  /**
   * 方块实体工厂：根据方块状态取得对应等级的类型与容量。
   *
   * <p>方块实体类型只会注册给它自己的方块，因此这里的类型转换是安全的。
   *
   * <p>Block entity factory: resolves the tier's type and capacity from the
   * block state. The cast is safe because each type only accepts its own block.
   */
  private static ModBlockEntity createBlockEntity(
    BlockPos pos,
    BlockState state
  ) {
    if (state.getBlock() instanceof ItemStorageUnitBlock storageBlock) {
      return new ModBlockEntity(
        storageBlock.getBlockEntityType(),
        pos,
        state,
        storageBlock.getSlots()
      );
    }
    throw new IllegalStateException(
      "Unexpected block for item storage unit block entity: " + state
    );
  }

  private static CabinetItemStorageUnitBlockEntity createCabinetBlockEntity(
    BlockPos pos,
    BlockState state
  ) {
    if (state.getBlock() instanceof CabinetItemStorageUnitBlock cabinetBlock) {
      return new CabinetItemStorageUnitBlockEntity(
        cabinetBlock.getBlockEntityType(),
        pos,
        state,
        cabinetBlock.getTier(),
        cabinetBlock.getBaseCapacity(),
        cabinetBlock.isCreative()
      );
    }
    throw new IllegalStateException(
      "Unexpected block for cabinet item storage unit block entity: " + state
    );
  }

  /**
   * 能量方块实体工厂：根据方块状态取得对应等级的容量与速率。
   *
   * <p>Energy block entity factory: resolves the tier's capacity and transfer
   * rate from the block state.
   */
  private static EnergyStorageUnitBlockEntity createEnergyBlockEntity(
    BlockPos pos,
    BlockState state
  ) {
    if (state.getBlock() instanceof EnergyStorageUnitBlock energyBlock) {
      return new EnergyStorageUnitBlockEntity(
        energyBlock.getBlockEntityType(),
        pos,
        state,
        energyBlock.machineProfile()
      );
    }
    throw new IllegalStateException(
      "Unexpected block for energy storage unit block entity: " + state
    );
  }

  private static EnergyStorageUnitCreativeBlockEntity createCreativeEnergyBlockEntity(
    BlockPos pos,
    BlockState state
  ) {
    if (state.getBlock() instanceof EnergyStorageUnitCreativeBlock) {
      return new EnergyStorageUnitCreativeBlockEntity(
        ModBlockEntityType.ENERGY_STORAGE_UNIT_CREATIVE_ENTITY.get(),
        pos,
        state
      );
    }
    throw new IllegalStateException(
      "Unexpected block for creative energy unit block entity: " + state
    );
  }

  /**
   * 流体方块实体工厂：根据方块状态取得对应等级的容量与速率。
   *
   * <p>Fluid block entity factory: resolves the tier's capacity and transfer
   * rate from the block state.
   */
  private static FluidStorageUnitBlockEntity createFluidBlockEntity(
    BlockPos pos,
    BlockState state
  ) {
    if (state.getBlock() instanceof FluidStorageUnitBlock fluidBlock) {
      return new FluidStorageUnitBlockEntity(
        fluidBlock.getBlockEntityType(),
        pos,
        state,
        fluidBlock.machineProfile()
      );
    }
    throw new IllegalStateException(
      "Unexpected block for fluid storage unit block entity: " + state
    );
  }

  private static FluidStorageUnitCreativeBlockEntity createCreativeFluidBlockEntity(
    BlockPos pos,
    BlockState state
  ) {
    if (state.getBlock() instanceof FluidStorageUnitCreativeBlock) {
      return new FluidStorageUnitCreativeBlockEntity(
        ModBlockEntityType.FLUID_STORAGE_UNIT_CREATIVE_ENTITY.get(),
        pos,
        state
      );
    }
    throw new IllegalStateException(
      "Unexpected block for creative fluid storage unit block entity: " + state
    );
  }

  /**
   * 合金仪方块实体工厂。
   *
   * <p>Alloying machine block entity factory.
   */
  private static AlloyingMachineEnhancedBlockEntity createAlloyingMachineEnhancedBlockEntity(
    BlockPos pos,
    BlockState state
  ) {
    if (state.getBlock() instanceof AlloyingMachineEnhancedBlock machineBlock) {
      return new AlloyingMachineEnhancedBlockEntity(
        machineBlock.getBlockEntityType(),
        pos,
        state,
        machineBlock.machineProfile()
      );
    }
    throw new IllegalStateException(
      "Unexpected block for alloying machine block entity: " + state
    );
  }

  /**
   * 合金仪 跃升方块实体工厂。
   *
   * <p>Ascendant alloying machine block entity factory.
   */
  private static AlloyingMachineAscendantBlockEntity createAlloyingMachineAscendantBlockEntity(
    BlockPos pos,
    BlockState state
  ) {
    if (
      state.getBlock() instanceof AlloyingMachineAscendantBlock machineBlock
    ) {
      return new AlloyingMachineAscendantBlockEntity(
        machineBlock.getBlockEntityType(),
        pos,
        state,
        machineBlock.machineProfile()
      );
    }
    throw new IllegalStateException(
      "Unexpected block for ascendant alloying machine block entity: " + state
    );
  }

  /**
   * 共振晶化仪方块实体工厂。
   *
   * <p>Resonance crystallizing machine block entity factory.
   */
  private static ResonanceCrystallizingMachineBlockEntity createResonanceCrystallizingMachineBlockEntity(
    BlockPos pos,
    BlockState state
  ) {
    if (
      state.getBlock() instanceof
        ResonanceCrystallizingMachineBlock machineBlock
    ) {
      return new ResonanceCrystallizingMachineBlockEntity(
        machineBlock.getBlockEntityType(),
        pos,
        state,
        machineBlock.machineProfile()
      );
    }
    throw new IllegalStateException(
      "Unexpected block for resonance crystallizing machine block entity: " +
        state
    );
  }

  /**
   * 器械组合仪方块实体工厂。
   *
   * <p>Instrument assembling machine block entity factory.
   */
  private static InstrumentAssemblingMachineBlockEntity createInstrumentAssemblingMachineBlockEntity(
    BlockPos pos,
    BlockState state
  ) {
    if (
      state.getBlock() instanceof InstrumentAssemblingMachineBlock machineBlock
    ) {
      return new InstrumentAssemblingMachineBlockEntity(
        machineBlock.getBlockEntityType(),
        pos,
        state,
        machineBlock.machineProfile()
      );
    }
    throw new IllegalStateException(
      "Unexpected block for instrument assembling machine block entity: " +
        state
    );
  }

  private static ElementTransmutationMachineBlockEntity createElementTransmutationMachineBlockEntity(
    BlockPos pos,
    BlockState state
  ) {
    if (
      state.getBlock() instanceof ElementTransmutationMachineBlock machineBlock
    ) {
      return new ElementTransmutationMachineBlockEntity(
        machineBlock.getBlockEntityType(),
        pos,
        state,
        machineBlock.machineProfile()
      );
    }
    throw new IllegalStateException(
      "Unexpected block for element transmutation machine block entity: " +
        state
    );
  }

  private static FluidCrystallizingMachineBlockEntity createFluidCrystallizingMachineBlockEntity(
    BlockPos pos,
    BlockState state
  ) {
    if (
      state.getBlock() instanceof FluidCrystallizingMachineBlock machineBlock
    ) {
      return new FluidCrystallizingMachineBlockEntity(
        machineBlock.getBlockEntityType(),
        pos,
        state,
        machineBlock.machineProfile(),
        machineBlock.getTankCapacity()
      );
    }
    throw new IllegalStateException(
      "Unexpected block for fluid crystallizing machine block entity: " +
        state
    );
  }

  private static SolidLiquefierBlockEntity createSolidLiquefierBlockEntity(
    BlockPos pos,
    BlockState state
  ) {
    if (state.getBlock() instanceof SolidLiquefierBlock machineBlock) {
      return new SolidLiquefierBlockEntity(
        machineBlock.getBlockEntityType(),
        pos,
        state,
        machineBlock.machineProfile(),
        machineBlock.getTankCapacity()
      );
    }
    throw new IllegalStateException(
      "Unexpected block for solid liquefier block entity: " + state
    );
  }

  private static NeutrinoCapturerBlockEntity createNeutrinoCapturerBlockEntity(
    BlockPos pos,
    BlockState state
  ) {
    if (state.getBlock() instanceof NeutrinoCapturerBlock machineBlock) {
      return new NeutrinoCapturerBlockEntity(
        machineBlock.getBlockEntityType(),
        pos,
        state,
        machineBlock.machineProfile()
      );
    }
    throw new IllegalStateException(
      "Unexpected block for neutrino capturer block entity: " + state
    );
  }

  /**
   * 电路蚀刻仪方块实体工厂。
   *
   * <p>Circuit etching machine block entity factory.
   */
  private static CircuitEtchingMachineBlockEntity createCircuitEtchingMachineBlockEntity(
    BlockPos pos,
    BlockState state
  ) {
    if (state.getBlock() instanceof CircuitEtchingMachineBlock machineBlock) {
      return new CircuitEtchingMachineBlockEntity(
        machineBlock.getBlockEntityType(),
        pos,
        state,
        machineBlock.machineProfile()
      );
    }
    throw new IllegalStateException(
      "Unexpected block for circuit etching machine block entity: " + state
    );
  }

  private static MultiLineProcessingMachineBlockEntity createMultiLineProcessingMachineBlockEntity(
    BlockPos pos,
    BlockState state
  ) {
    if (
      state.getBlock() instanceof MultiLineProcessingMachineBlock machineBlock
    ) {
      return new MultiLineProcessingMachineBlockEntity(
        machineBlock.getBlockEntityType(),
        pos,
        state,
        machineBlock.getKind(),
        machineBlock.machineProfile()
      );
    }
    throw new IllegalStateException(
      "Unexpected block for multi-line processing machine block entity: " +
        state
    );
  }

  /**
   * 粉碎仪方块实体工厂。
   *
   * <p>Crushing machine block entity factory.
   */
  private static CrushingMachineBlockEntity createCrushingMachineBlockEntity(
    BlockPos pos,
    BlockState state
  ) {
    if (state.getBlock() instanceof CrushingMachineBlock machineBlock) {
      return new CrushingMachineBlockEntity(
        machineBlock.getBlockEntityType(),
        pos,
        state,
        machineBlock.machineProfile()
      );
    }
    throw new IllegalStateException(
      "Unexpected block for crushing machine block entity: " + state
    );
  }

  /**
   * 萃取分离机方块实体工厂。
   *
   * <p>Extraction separator block entity factory.
   */
  private static ExtractionSeparatorBlockEntity createExtractionSeparatorBlockEntity(
    BlockPos pos,
    BlockState state
  ) {
    if (state.getBlock() instanceof ExtractionSeparatorBlock machineBlock) {
      return new ExtractionSeparatorBlockEntity(
        machineBlock.getBlockEntityType(),
        pos,
        state,
        machineBlock.machineProfile()
      );
    }
    throw new IllegalStateException(
      "Unexpected block for extraction separator block entity: " + state
    );
  }

  /**
   * 熔炼冶金炉方块实体工厂。
   *
   * <p>Smelting-metallurgy machine block entity factory.
   */
  private static SmeltingMetallurgyMachineBlockEntity createSmeltingMetallurgyMachineBlockEntity(
    BlockPos pos,
    BlockState state
  ) {
    if (
      state.getBlock() instanceof SmeltingMetallurgyMachineBlock machineBlock
    ) {
      return new SmeltingMetallurgyMachineBlockEntity(
        machineBlock.getBlockEntityType(),
        pos,
        state,
        machineBlock.machineProfile()
      );
    }
    throw new IllegalStateException(
      "Unexpected block for smelting-metallurgy machine block entity: " + state
    );
  }

  /**
   * 热力发电机方块实体工厂。
   *
   * <p>Heat generator block entity factory.
   */
  private static HeatGeneratorBlockEntity createHeatGeneratorBlockEntity(
    BlockPos pos,
    BlockState state
  ) {
    if (state.getBlock() instanceof HeatGeneratorBlock generatorBlock) {
      return new HeatGeneratorBlockEntity(
        generatorBlock.getBlockEntityType(),
        pos,
        state,
        generatorBlock.machineProfile()
      );
    }
    throw new IllegalStateException(
      "Unexpected block for heat generator block entity: " + state
    );
  }

  /**
   * 太阳能发电机方块实体工厂。
   *
   * <p>Solar generator block entity factory.
   */
  private static SolarGeneratorBlockEntity createSolarGeneratorBlockEntity(
    BlockPos pos,
    BlockState state
  ) {
    if (state.getBlock() instanceof SolarGeneratorBlock generatorBlock) {
      return new SolarGeneratorBlockEntity(
        generatorBlock.getBlockEntityType(),
        pos,
        state,
        generatorBlock.getTier()
      );
    }
    throw new IllegalStateException(
      "Unexpected block for solar generator block entity: " + state
    );
  }

  /**
   * 地磁发电机方块实体工厂。
   *
   * <p>Geomagnetic generator block entity factory.
   */
  private static GeomagneticGeneratorBlockEntity createGeomagneticGeneratorBlockEntity(
    BlockPos pos,
    BlockState state
  ) {
    if (state.getBlock() instanceof GeomagneticGeneratorBlock generatorBlock) {
      return new GeomagneticGeneratorBlockEntity(
        generatorBlock.getBlockEntityType(),
        pos,
        state,
        generatorBlock.getGeomagneticTier()
      );
    }
    throw new IllegalStateException(
      "Unexpected block for geomagnetic generator block entity: " + state
    );
  }

  private static TransferTerminalBlockEntity createTransferTerminalBlockEntity(
    BlockPos pos,
    BlockState state
  ) {
    if (state.getBlock() instanceof AbstractTransferNodeBlock nodeBlock) {
      return new TransferTerminalBlockEntity(
        nodeBlock.getBlockEntityType(),
        pos,
        state,
        nodeBlock.transferProfile()
      );
    }
    throw new IllegalStateException(
      "Unexpected block for transfer terminal block entity: " + state
    );
  }

  private static TransferRelayBlockEntity createTransferRelayBlockEntity(
    BlockPos pos,
    BlockState state
  ) {
    if (state.getBlock() instanceof AbstractTransferNodeBlock nodeBlock) {
      return new TransferRelayBlockEntity(
        nodeBlock.getBlockEntityType(),
        pos,
        state,
        nodeBlock.transferProfile()
      );
    }
    throw new IllegalStateException(
      "Unexpected block for transfer relay block entity: " + state
    );
  }

  private static TransferEmitterBlockEntity createTransferEmitterBlockEntity(
    BlockPos pos,
    BlockState state
  ) {
    if (state.getBlock() instanceof AbstractTransferNodeBlock nodeBlock) {
      return new TransferEmitterBlockEntity(
        nodeBlock.getBlockEntityType(),
        pos,
        state,
        nodeBlock.transferProfile()
      );
    }
    throw new IllegalStateException(
      "Unexpected block for transfer emitter block entity: " + state
    );
  }

  private static TransferForwarderBlockEntity createTransferForwarderBlockEntity(
    BlockPos pos,
    BlockState state
  ) {
    if (state.getBlock() instanceof AbstractTransferNodeBlock nodeBlock) {
      return new TransferForwarderBlockEntity(
        nodeBlock.getBlockEntityType(),
        pos,
        state,
        nodeBlock.transferProfile()
      );
    }
    throw new IllegalStateException(
      "Unexpected block for transfer forwarder block entity: " + state
    );
  }

  /**
   * 将方块实体类型延迟注册器挂到模组事件总线。
   *
   * <p>Attaches the deferred register to the mod event bus.
   *
   * @param eventBus 模组专用事件总线 / mod event bus
   */
  public static void register(IEventBus eventBus) {
    BLOCK_ENTITY_TYPES.register(eventBus);
  }
}
