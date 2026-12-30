/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.datagen.loot;

import aestastel.coraconic.common.block.EnergyStorageUnitCreativeBlock;
import aestastel.coraconic.common.block.ModBlocks;
import aestastel.coraconic.common.item.ModItems;
import java.util.Set;
import net.minecraft.advancements.critereon.StatePropertiesPredicate;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.AlternativesEntry;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount;
import net.minecraft.world.level.storage.loot.functions.CopyComponentsFunction;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;

/**
 * 方块战利品表数据生成器，负责定义本模组金属块、锡矿与铅矿的掉落规则。
 *
 * <p>Block loot table data provider responsible for defining the drop rules of this mod's metal
 * blocks, tin ores, and lead ores.
 */
public class ModBlockLootTablesProvider extends BlockLootSubProvider {

  /**
   * 构造生成器：本模组没有爆炸抗性方块，因此传入空集合与原版特性标记集。
   *
   * <p>Constructs the provider: the mod has no explosion-resistant blocks, so an empty set and the
   * vanilla feature flag set are used.
   *
   * @param registries 注册表提供者，用于查询附魔等数据 / registry provider for enchantment lookups
   */
  public ModBlockLootTablesProvider(HolderLookup.Provider registries) {
    super(Set.of(), FeatureFlags.VANILLA_SET, registries);
  }

  /**
   * 生成本模组全部方块的战利品表。
   *
   * <p>Generates loot tables for every block in this mod.
   */
  @Override
  protected void generate() {
    // 金属块使用 dropSelf：正常破坏时掉落自身，并附带爆炸衰减保护。
    // Metal blocks use dropSelf: they drop themselves when mined normally, with explosion decay.
    dropSelf(ModBlocks.TIN_BLOCK.get());
    dropSelf(ModBlocks.LEAD_BLOCK.get());
    dropSelf(ModBlocks.SILVER_BLOCK.get());
    dropSelf(ModBlocks.STEEL_BLOCK.get());
    dropSelf(ModBlocks.STEEL_CASING.get());
    dropSelf(ModBlocks.BRONZE_BLOCK.get());
    dropSelf(ModBlocks.CORACONIC_METAL_BLOCK.get());
    dropSelf(ModBlocks.AVIRACONIC_METAL_BLOCK.get());
    dropSelf(ModBlocks.EMBERACONIC_METAL_BLOCK.get());
    dropSelf(ModBlocks.ASTRACONIC_METAL_BLOCK.get());
    dropSelf(ModBlocks.ROSE_GOLD_BLOCK.get());
    dropSelf(ModBlocks.AMBER_GOLD_BLOCK.get());
    dropSelf(ModBlocks.RAW_TIN_BLOCK.get());
    dropSelf(ModBlocks.RAW_LEAD_BLOCK.get());
    dropSelf(ModBlocks.RAW_SILVER_BLOCK.get());

    // 物品存储单元：掉落自身并复制方块实体数据，避免原版 CONTAINER 组件 256 格上限导致卓越级崩溃。
    // Item storage units drop themselves with BLOCK_ENTITY_DATA so capacities >256 (Superior 486) never crash.
    add(
      ModBlocks.ITEM_STORAGE_UNIT_PRIMITIVE.get(),
      createBlockEntityDataDrop(ModBlocks.ITEM_STORAGE_UNIT_PRIMITIVE.get())
    );
    add(
      ModBlocks.ITEM_STORAGE_UNIT_ENHANCED.get(),
      createBlockEntityDataDrop(ModBlocks.ITEM_STORAGE_UNIT_ENHANCED.get())
    );
    add(
      ModBlocks.ITEM_STORAGE_UNIT_ASCENDANT.get(),
      createBlockEntityDataDrop(ModBlocks.ITEM_STORAGE_UNIT_ASCENDANT.get())
    );
    add(
      ModBlocks.ITEM_STORAGE_UNIT_SUPERIOR.get(),
      createBlockEntityDataDrop(ModBlocks.ITEM_STORAGE_UNIT_SUPERIOR.get())
    );

    // 物品箱柜式存储单元：掉落自身并复制方块实体数据（存货、锁定、溢出销毁、面配置与扩容插件）。
    add(
      ModBlocks.CABINET_ITEM_STORAGE_UNIT_PRIMITIVE.get(),
      createBlockEntityDataDrop(
        ModBlocks.CABINET_ITEM_STORAGE_UNIT_PRIMITIVE.get()
      )
    );
    add(
      ModBlocks.CABINET_ITEM_STORAGE_UNIT_ENHANCED.get(),
      createBlockEntityDataDrop(
        ModBlocks.CABINET_ITEM_STORAGE_UNIT_ENHANCED.get()
      )
    );
    add(
      ModBlocks.CABINET_ITEM_STORAGE_UNIT_ASCENDANT.get(),
      createBlockEntityDataDrop(
        ModBlocks.CABINET_ITEM_STORAGE_UNIT_ASCENDANT.get()
      )
    );
    add(
      ModBlocks.CABINET_ITEM_STORAGE_UNIT_SUPERIOR.get(),
      createBlockEntityDataDrop(
        ModBlocks.CABINET_ITEM_STORAGE_UNIT_SUPERIOR.get()
      )
    );
    add(
      ModBlocks.CABINET_ITEM_STORAGE_UNIT_CREATIVE.get(),
      createBlockEntityDataDrop(
        ModBlocks.CABINET_ITEM_STORAGE_UNIT_CREATIVE.get()
      )
    );

    // 能量存储单元：掉落自身并复制方块实体数据（能量与两个机器槽位）。
    // Energy storage units drop themselves and copy the block entity data
    // (stored energy and both machine slots).
    add(
      ModBlocks.ENERGY_STORAGE_UNIT_PRIMITIVE.get(),
      createBlockEntityDataDrop(ModBlocks.ENERGY_STORAGE_UNIT_PRIMITIVE.get())
    );
    add(
      ModBlocks.ENERGY_STORAGE_UNIT_ENHANCED.get(),
      createBlockEntityDataDrop(ModBlocks.ENERGY_STORAGE_UNIT_ENHANCED.get())
    );
    add(
      ModBlocks.ENERGY_STORAGE_UNIT_ASCENDANT.get(),
      createBlockEntityDataDrop(ModBlocks.ENERGY_STORAGE_UNIT_ASCENDANT.get())
    );
    add(
      ModBlocks.ENERGY_STORAGE_UNIT_SUPERIOR.get(),
      createBlockEntityDataDrop(ModBlocks.ENERGY_STORAGE_UNIT_SUPERIOR.get())
    );
    add(
      ModBlocks.ENERGY_STORAGE_UNIT_CREATIVE.get(),
      createCreativeEnergyUnitDrop(ModBlocks.ENERGY_STORAGE_UNIT_CREATIVE.get())
    );

    // 流体存储单元：掉落自身并复制组件数据（流体与内部槽位）。
    // Fluid storage units: drop themselves with component data (fluid and slots).
    add(
      ModBlocks.FLUID_STORAGE_UNIT_PRIMITIVE.get(),
      createBlockEntityDataDrop(ModBlocks.FLUID_STORAGE_UNIT_PRIMITIVE.get())
    );
    add(
      ModBlocks.FLUID_STORAGE_UNIT_ENHANCED.get(),
      createBlockEntityDataDrop(ModBlocks.FLUID_STORAGE_UNIT_ENHANCED.get())
    );
    add(
      ModBlocks.FLUID_STORAGE_UNIT_ASCENDANT.get(),
      createBlockEntityDataDrop(ModBlocks.FLUID_STORAGE_UNIT_ASCENDANT.get())
    );
    add(
      ModBlocks.FLUID_STORAGE_UNIT_SUPERIOR.get(),
      createBlockEntityDataDrop(ModBlocks.FLUID_STORAGE_UNIT_SUPERIOR.get())
    );
    add(
      ModBlocks.FLUID_STORAGE_UNIT_CREATIVE.get(),
      createBlockEntityDataDrop(ModBlocks.FLUID_STORAGE_UNIT_CREATIVE.get())
    );

    // 合金仪：掉落自身并复制缓存能量与四个槽位。
    // Alloying machine: drops itself with buffered energy and all four slots.
    add(
      ModBlocks.ALLOYING_MACHINE_PRIMITIVE.get(),
      createBlockEntityDataDrop(ModBlocks.ALLOYING_MACHINE_PRIMITIVE.get())
    );
    add(
      ModBlocks.ALLOYING_MACHINE_ENHANCED.get(),
      createBlockEntityDataDrop(ModBlocks.ALLOYING_MACHINE_ENHANCED.get())
    );
    add(
      ModBlocks.ALLOYING_MACHINE_ASCENDANT.get(),
      createBlockEntityDataDrop(ModBlocks.ALLOYING_MACHINE_ASCENDANT.get())
    );
    add(
      ModBlocks.ALLOYING_MACHINE_SUPERIOR.get(),
      createBlockEntityDataDrop(ModBlocks.ALLOYING_MACHINE_SUPERIOR.get())
    );
    add(
      ModBlocks.RESONANCE_CRYSTALLIZING_MACHINE_PRIMITIVE.get(),
      createBlockEntityDataDrop(
        ModBlocks.RESONANCE_CRYSTALLIZING_MACHINE_PRIMITIVE.get()
      )
    );
    add(
      ModBlocks.RESONANCE_CRYSTALLIZING_MACHINE_ENHANCED.get(),
      createBlockEntityDataDrop(
        ModBlocks.RESONANCE_CRYSTALLIZING_MACHINE_ENHANCED.get()
      )
    );
    add(
      ModBlocks.RESONANCE_CRYSTALLIZING_MACHINE_ASCENDANT.get(),
      createBlockEntityDataDrop(
        ModBlocks.RESONANCE_CRYSTALLIZING_MACHINE_ASCENDANT.get()
      )
    );
    add(
      ModBlocks.RESONANCE_CRYSTALLIZING_MACHINE_SUPERIOR.get(),
      createBlockEntityDataDrop(
        ModBlocks.RESONANCE_CRYSTALLIZING_MACHINE_SUPERIOR.get()
      )
    );
    add(
      ModBlocks.SMELTING_METALLURGY_MACHINE_PRIMITIVE.get(),
      createBlockEntityDataDrop(
        ModBlocks.SMELTING_METALLURGY_MACHINE_PRIMITIVE.get()
      )
    );
    add(
      ModBlocks.SMELTING_METALLURGY_MACHINE_ENHANCED.get(),
      createBlockEntityDataDrop(
        ModBlocks.SMELTING_METALLURGY_MACHINE_ENHANCED.get()
      )
    );
    add(
      ModBlocks.SMELTING_METALLURGY_MACHINE_ASCENDANT.get(),
      createBlockEntityDataDrop(
        ModBlocks.SMELTING_METALLURGY_MACHINE_ASCENDANT.get()
      )
    );
    add(
      ModBlocks.SMELTING_METALLURGY_MACHINE_SUPERIOR.get(),
      createBlockEntityDataDrop(
        ModBlocks.SMELTING_METALLURGY_MACHINE_SUPERIOR.get()
      )
    );
    add(
      ModBlocks.INSTRUMENT_ASSEMBLING_MACHINE_PRIMITIVE.get(),
      createBlockEntityDataDrop(
        ModBlocks.INSTRUMENT_ASSEMBLING_MACHINE_PRIMITIVE.get()
      )
    );
    add(
      ModBlocks.INSTRUMENT_ASSEMBLING_MACHINE_ENHANCED.get(),
      createBlockEntityDataDrop(
        ModBlocks.INSTRUMENT_ASSEMBLING_MACHINE_ENHANCED.get()
      )
    );
    add(
      ModBlocks.INSTRUMENT_ASSEMBLING_MACHINE_ASCENDANT.get(),
      createBlockEntityDataDrop(
        ModBlocks.INSTRUMENT_ASSEMBLING_MACHINE_ASCENDANT.get()
      )
    );
    add(
      ModBlocks.INSTRUMENT_ASSEMBLING_MACHINE_SUPERIOR.get(),
      createBlockEntityDataDrop(
        ModBlocks.INSTRUMENT_ASSEMBLING_MACHINE_SUPERIOR.get()
      )
    );
    add(
      ModBlocks.ELEMENT_TRANSMUTATION_MACHINE.get(),
      createBlockEntityDataDrop(
        ModBlocks.ELEMENT_TRANSMUTATION_MACHINE.get()
      )
    );
    add(
      ModBlocks.FLUID_CRYSTALLIZING_MACHINE_PRIMITIVE.get(),
      createBlockEntityDataDrop(
        ModBlocks.FLUID_CRYSTALLIZING_MACHINE_PRIMITIVE.get()
      )
    );
    add(
      ModBlocks.FLUID_CRYSTALLIZING_MACHINE_ENHANCED.get(),
      createBlockEntityDataDrop(
        ModBlocks.FLUID_CRYSTALLIZING_MACHINE_ENHANCED.get()
      )
    );
    add(
      ModBlocks.FLUID_CRYSTALLIZING_MACHINE_ASCENDANT.get(),
      createBlockEntityDataDrop(
        ModBlocks.FLUID_CRYSTALLIZING_MACHINE_ASCENDANT.get()
      )
    );
    add(
      ModBlocks.FLUID_CRYSTALLIZING_MACHINE_SUPERIOR.get(),
      createBlockEntityDataDrop(
        ModBlocks.FLUID_CRYSTALLIZING_MACHINE_SUPERIOR.get()
      )
    );
    add(
      ModBlocks.SOLID_LIQUEFIER_PRIMITIVE.get(),
      createBlockEntityDataDrop(ModBlocks.SOLID_LIQUEFIER_PRIMITIVE.get())
    );
    add(
      ModBlocks.SOLID_LIQUEFIER_ENHANCED.get(),
      createBlockEntityDataDrop(ModBlocks.SOLID_LIQUEFIER_ENHANCED.get())
    );
    add(
      ModBlocks.SOLID_LIQUEFIER_ASCENDANT.get(),
      createBlockEntityDataDrop(ModBlocks.SOLID_LIQUEFIER_ASCENDANT.get())
    );
    add(
      ModBlocks.SOLID_LIQUEFIER_SUPERIOR.get(),
      createBlockEntityDataDrop(ModBlocks.SOLID_LIQUEFIER_SUPERIOR.get())
    );
    add(
      ModBlocks.NEUTRINO_CAPTURER.get(),
      createBlockEntityDataDrop(ModBlocks.NEUTRINO_CAPTURER.get())
    );
    add(
      ModBlocks.CIRCUIT_ETCHING_MACHINE_PRIMITIVE.get(),
      createBlockEntityDataDrop(
        ModBlocks.CIRCUIT_ETCHING_MACHINE_PRIMITIVE.get()
      )
    );
    add(
      ModBlocks.CIRCUIT_ETCHING_MACHINE_ENHANCED.get(),
      createBlockEntityDataDrop(
        ModBlocks.CIRCUIT_ETCHING_MACHINE_ENHANCED.get()
      )
    );
    add(
      ModBlocks.CIRCUIT_ETCHING_MACHINE_ASCENDANT.get(),
      createBlockEntityDataDrop(
        ModBlocks.CIRCUIT_ETCHING_MACHINE_ASCENDANT.get()
      )
    );
    add(
      ModBlocks.CIRCUIT_ETCHING_MACHINE_SUPERIOR.get(),
      createBlockEntityDataDrop(
        ModBlocks.CIRCUIT_ETCHING_MACHINE_SUPERIOR.get()
      )
    );
    add(
      ModBlocks.CRUSHING_MACHINE_PRIMITIVE.get(),
      createBlockEntityDataDrop(ModBlocks.CRUSHING_MACHINE_PRIMITIVE.get())
    );
    add(
      ModBlocks.CRUSHING_MACHINE_ENHANCED.get(),
      createBlockEntityDataDrop(ModBlocks.CRUSHING_MACHINE_ENHANCED.get())
    );
    add(
      ModBlocks.CRUSHING_MACHINE_ASCENDANT.get(),
      createBlockEntityDataDrop(ModBlocks.CRUSHING_MACHINE_ASCENDANT.get())
    );
    add(
      ModBlocks.CRUSHING_MACHINE_SUPERIOR.get(),
      createBlockEntityDataDrop(ModBlocks.CRUSHING_MACHINE_SUPERIOR.get())
    );
    add(
      ModBlocks.EXTRACTION_SEPARATOR_PRIMITIVE.get(),
      createBlockEntityDataDrop(ModBlocks.EXTRACTION_SEPARATOR_PRIMITIVE.get())
    );
    add(
      ModBlocks.EXTRACTION_SEPARATOR_ENHANCED.get(),
      createBlockEntityDataDrop(ModBlocks.EXTRACTION_SEPARATOR_ENHANCED.get())
    );
    add(
      ModBlocks.EXTRACTION_SEPARATOR_ASCENDANT.get(),
      createBlockEntityDataDrop(ModBlocks.EXTRACTION_SEPARATOR_ASCENDANT.get())
    );
    add(
      ModBlocks.EXTRACTION_SEPARATOR_SUPERIOR.get(),
      createBlockEntityDataDrop(ModBlocks.EXTRACTION_SEPARATOR_SUPERIOR.get())
    );
    add(
      ModBlocks.HEAT_GENERATOR_PRIMITIVE.get(),
      createBlockEntityDataDrop(ModBlocks.HEAT_GENERATOR_PRIMITIVE.get())
    );
    add(
      ModBlocks.HEAT_GENERATOR_ENHANCED.get(),
      createBlockEntityDataDrop(ModBlocks.HEAT_GENERATOR_ENHANCED.get())
    );
    add(
      ModBlocks.HEAT_GENERATOR_ASCENDANT.get(),
      createBlockEntityDataDrop(ModBlocks.HEAT_GENERATOR_ASCENDANT.get())
    );
    add(
      ModBlocks.HEAT_GENERATOR_SUPERIOR.get(),
      createBlockEntityDataDrop(ModBlocks.HEAT_GENERATOR_SUPERIOR.get())
    );

    // 太阳能发电机：掉落自身并复制缓存能量；输出槽内容在方块移除时单独掉落。
    // Solar generator: drops itself with buffered energy; output-slot contents
    // drop separately when the block is removed.
    add(
      ModBlocks.SOLAR_GENERATOR_PRIMITIVE.get(),
      createBlockEntityDataDrop(ModBlocks.SOLAR_GENERATOR_PRIMITIVE.get())
    );
    add(
      ModBlocks.GEOMAGNETIC_GENERATOR_PRIMITIVE.get(),
      createBlockEntityDataDrop(ModBlocks.GEOMAGNETIC_GENERATOR_PRIMITIVE.get())
    );
    add(
      ModBlocks.GEOMAGNETIC_GENERATOR_ENHANCED.get(),
      createBlockEntityDataDrop(ModBlocks.GEOMAGNETIC_GENERATOR_ENHANCED.get())
    );
    add(
      ModBlocks.GEOMAGNETIC_GENERATOR_ASCENDANT.get(),
      createBlockEntityDataDrop(ModBlocks.GEOMAGNETIC_GENERATOR_ASCENDANT.get())
    );
    add(
      ModBlocks.GEOMAGNETIC_GENERATOR_SUPERIOR.get(),
      createBlockEntityDataDrop(ModBlocks.GEOMAGNETIC_GENERATOR_SUPERIOR.get())
    );
    add(
      ModBlocks.SOLAR_GENERATOR_ENHANCED.get(),
      createBlockEntityDataDrop(ModBlocks.SOLAR_GENERATOR_ENHANCED.get())
    );
    add(
      ModBlocks.SOLAR_GENERATOR_ASCENDANT.get(),
      createBlockEntityDataDrop(ModBlocks.SOLAR_GENERATOR_ASCENDANT.get())
    );
    add(
      ModBlocks.SOLAR_GENERATOR_SUPERIOR.get(),
      createBlockEntityDataDrop(ModBlocks.SOLAR_GENERATOR_SUPERIOR.get())
    );

    // 转运传递系统节点：掉落自身并复制方块实体数据（端子模式、能量/流体/物品缓存、转发子频道等）
    ModBlocks.allTransferNodes().forEach(block ->
      add(block.get(), createBlockEntityDataDrop(block.get()))
    );

    // 主动采矿机：掉落自身主核并复制能量、过滤规则、范围参数、升级插件与缓存物品。
    add(
      ModBlocks.ACTIVE_MINER.get(),
      createBlockEntityDataDrop(ModBlocks.ACTIVE_MINER.get())
    );

    // 区块破坏器：掉落自身主核并复制能量、区块范围参数、升级插件与缓存物品。
    add(
      ModBlocks.CHUNK_DESTROYER.get(),
      createBlockEntityDataDrop(ModBlocks.CHUNK_DESTROYER.get())
    );

    // 虚空提矿机四阶主核、框架、端口与功能模块：掉落自身。
    dropSelf(ModBlocks.VOID_EXTRACTOR_CORE_PRIMITIVE.get());
    dropSelf(ModBlocks.VOID_EXTRACTOR_CORE_ENHANCED.get());
    dropSelf(ModBlocks.VOID_EXTRACTOR_CORE_ASCENDANT.get());
    dropSelf(ModBlocks.VOID_EXTRACTOR_CORE_SUPERIOR.get());
    dropSelf(ModBlocks.VOID_EXTRACTOR_FRAME_PRIMITIVE.get());
    dropSelf(ModBlocks.VOID_EXTRACTOR_FRAME_ENHANCED.get());
    dropSelf(ModBlocks.VOID_EXTRACTOR_FRAME_ASCENDANT.get());
    dropSelf(ModBlocks.VOID_EXTRACTOR_FRAME_SUPERIOR.get());
    dropSelf(ModBlocks.MULTIBLOCK_ENERGY_INPUT_PORT.get());
    dropSelf(ModBlocks.MULTIBLOCK_ENERGY_OUTPUT_PORT.get());
    dropSelf(ModBlocks.MULTIBLOCK_ITEM_INPUT_PORT.get());
    dropSelf(ModBlocks.MULTIBLOCK_ITEM_OUTPUT_PORT.get());
    dropSelf(ModBlocks.MULTIBLOCK_FLUID_INPUT_PORT.get());
    dropSelf(ModBlocks.MULTIBLOCK_FLUID_OUTPUT_PORT.get());
    dropSelf(ModBlocks.MULTIBLOCK_HIGH_FLUX_ENERGY_PORT.get());
    dropSelf(ModBlocks.SINGULARITY_REACTOR_CONTROLLER.get());
    dropSelf(ModBlocks.MAGNETIC_CONTAINMENT_RING.get());
    dropSelf(ModBlocks.SUPERCONDUCTING_FUSION_COIL.get());
    dropSelf(ModBlocks.FUSION_PHASE_INJECTOR.get());
    dropSelf(ModBlocks.SINGULARITY_FOCAL_PEDESTAL.get());
    dropSelf(ModBlocks.MULTIBLOCK_BLANK_PORT.get());
    dropSelf(ModBlocks.RESONANCE_REACTOR_CONTROLLER.get());
    dropSelf(ModBlocks.ADVANCED_RESONANCE_REACTOR_CONTROLLER.get());
    dropSelf(ModBlocks.RESONANCE_REACTOR_CASING.get());
    dropSelf(ModBlocks.RESONANCE_REACTOR_GLASS.get());
    dropSelf(ModBlocks.REACTOR_FUEL_ROD.get());
    dropSelf(ModBlocks.REACTOR_CONTROL_ROD.get());
    dropSelf(ModBlocks.VOID_EXTRACTOR_SPEED_MODULE.get());
    dropSelf(ModBlocks.VOID_EXTRACTOR_EFFICIENCY_MODULE.get());
    dropSelf(ModBlocks.VOID_EXTRACTOR_FORTUNE_MODULE.get());
    dropSelf(ModBlocks.VOID_EXTRACTOR_PRECISION_MODULE.get());
    dropSelf(ModBlocks.VOID_EXTRACTOR_BUFFER_MODULE.get());

    // 系统安装器：破坏保留能量、相对面 I/O 配置、槽位物品与进度
    add(
      ModBlocks.SYSTEM_INSTALLER.get(),
      createBlockEntityDataDrop(ModBlocks.SYSTEM_INSTALLER.get())
    );

    // 流体提取泵：破坏保留能量、流体缓存、升级插件、槽位物品与面配置
    add(
      ModBlocks.FLUID_EXTRACTION_PUMP.get(),
      createBlockEntityDataDrop(ModBlocks.FLUID_EXTRACTION_PUMP.get())
    );

    // 时间转换器：破坏保留能量、目标时间、红石配置、槽位物品与 6 面能量配置
    add(
      ModBlocks.TIME_CONVERTER.get(),
      createBlockEntityDataDrop(ModBlocks.TIME_CONVERTER.get())
    );

    // 气象转换器：破坏保留能量、目标天气、红石配置、升级插件、槽位物品与 6 面能量配置
    add(
      ModBlocks.WEATHER_CONVERTER.get(),
      createBlockEntityDataDrop(ModBlocks.WEATHER_CONVERTER.get())
    );

    // 锡矿石：精准采集掉落矿石本身，否则掉落 2-5 个粗锡；深层变种规则相同。
    // Tin ores: silk touch drops the ore itself; otherwise 2-5 raw tin. The deepslate variant
    // shares the same rule.
    add(ModBlocks.TIN_ORE.get(), this::createTinOreDrops);
    add(ModBlocks.DEEPSLAT_TIN_ORE.get(), this::createTinOreDrops);

    // 铅矿石：精准采集掉落矿石本身，否则掉落 1-2 个粗铅；深层变种规则相同。
    // Lead ores: silk touch drops the ore itself; otherwise 1-2 raw lead. The deepslate variant
    // shares the same rule.
    add(ModBlocks.LEAD_ORE.get(), this::createLeadOreDrops);
    add(ModBlocks.DEEPSLAT_LEAD_ORE.get(), this::createLeadOreDrops);

    // 银矿石：精准采集掉落矿石本身，否则掉落 1-2 个粗银；深层变种规则相同。
    // Silver ores: silk touch drops the ore itself; otherwise 1-2 raw silver. The deepslate
    // variant shares the same rule.
    add(ModBlocks.SILVER_ORE.get(), this::createSilverOreDrops);
    add(ModBlocks.DEEPSLATE_SILVER_ORE.get(), this::createSilverOreDrops);

    // 黄昏矿石：精准采集掉落矿石本身，否则掉落 1 个黄昏羽毛并应用时运加成。
    // Dusk ores: silk touch drops the ore itself; otherwise one Plume of Dusk
    // with fortune bonus applied. All four host-stone variants share the rule.
    add(ModBlocks.DUSK_ORE.get(), this::createDuskOreDrops);
    add(ModBlocks.DEEPSLATE_DUSK_ORE.get(), this::createDuskOreDrops);
    add(ModBlocks.NETHER_DUSK_ORE.get(), this::createDuskOreDrops);
    add(ModBlocks.END_DUSK_ORE.get(), this::createDuskOreDrops);

    // 黄昏花：精准采集或剪刀掉落黄昏花本体，否则掉落 1 个黄昏羽毛；盆栽掉落空花盆与黄昏花。
    // Dusk flower: silk touch or shears drops the flower itself; otherwise 1 Plume of Dusk.
    add(ModBlocks.DUSK_FLOWER.get(), block ->
      createSilkTouchOrShearsDispatchTable(
        block,
        (LootPoolEntryContainer.Builder<?>) applyExplosionCondition(
          block,
          LootItem.lootTableItem(ModItems.PLUME_OF_DUSK.get())
        )
      )
    );
    add(
      ModBlocks.POTTED_DUSK_FLOWER.get(),
      createPotFlowerItemTable(ModBlocks.DUSK_FLOWER.get())
    );
    dropOther(
      ModBlocks.DUSK_CAULDRON.get(),
      net.minecraft.world.level.block.Blocks.CAULDRON
    );
    dropOther(
      ModBlocks.DRAGON_BREATH_CAULDRON.get(),
      net.minecraft.world.level.block.Blocks.CAULDRON
    );
  }

  /**
   * 仅返回本模组注册的方块，防止数据生成器要求原版方块也提供战利品表。
   *
   * <p>Returns only blocks registered by this mod, preventing the provider from requiring loot
   * tables for vanilla blocks.
   */
  @Override
  protected Iterable<Block> getKnownBlocks() {
    return ModBlocks.BLOCK.getEntries()
      .stream()
      .<Block>map(holder -> holder.get())
      .toList();
  }

  private LootTable.Builder createCreativeEnergyUnitDrop(Block block) {
    CopyComponentsFunction.Builder copyComponents = CopyComponentsFunction.copyComponents(
      CopyComponentsFunction.Source.BLOCK_ENTITY
    )
      .include(DataComponents.CUSTOM_NAME)
      .include(DataComponents.BLOCK_ENTITY_DATA);
    return LootTable.lootTable()
      .withPool(
        this.applyExplosionCondition(
          block,
          LootPool.lootPool()
            .setRolls(ConstantValue.exactly(1.0F))
            .add(
              AlternativesEntry.alternatives(
                LootItem.lootTableItem(ModItems.ENERGY_STORAGE_UNIT_CREATIVE_FULL.get())
                  .when(
                    LootItemBlockStatePropertyCondition.hasBlockStateProperties(
                      block
                    ).setProperties(
                      StatePropertiesPredicate.Builder.properties().hasProperty(
                        EnergyStorageUnitCreativeBlock.FULL,
                        true
                      )
                    )
                  )
                  .apply(copyComponents),
                LootItem.lootTableItem(ModItems.ENERGY_STORAGE_UNIT_CREATIVE_EMPTY.get())
                  .apply(copyComponents)
              )
            )
        )
      );
  }

  /**
   * 构建方块实体数据掉落表：掉落自身并复制 block_entity_data 组件。
   *
   * <p>Builds a loot table that drops the block and copies its block entity data
   * component. Energy storage units include energy and slots; the solar
   * generator includes only buffered energy.
   */
  private LootTable.Builder createBlockEntityDataDrop(Block block) {
    return LootTable.lootTable().withPool(
      this.applyExplosionCondition(
        block,
        LootPool.lootPool()
          .setRolls(ConstantValue.exactly(1.0F))
          .add(
            LootItem.lootTableItem(block).apply(
              CopyComponentsFunction.copyComponents(
                CopyComponentsFunction.Source.BLOCK_ENTITY
              )
                .include(DataComponents.CUSTOM_NAME)
                .include(DataComponents.BLOCK_ENTITY_DATA)
            )
          )
      )
    );
  }

  /**
   * 构建锡矿掉落表：精准采集时掉落矿石本身，否则掉落 2-5 个粗锡，并应用时运加成与爆炸衰减。
   *
   * <p>Builds the tin ore loot table: silk touch drops the ore itself; otherwise 2-5 raw tin with
   * fortune bonus and explosion decay applied.
   */
  private LootTable.Builder createTinOreDrops(Block block) {
    HolderLookup.RegistryLookup<Enchantment> enchantments =
      this.registries.lookupOrThrow(Registries.ENCHANTMENT);
    return this.createSilkTouchDispatchTable(
      block,
      (LootPoolEntryContainer.Builder<?>) this.applyExplosionDecay(
        block,
        LootItem.lootTableItem(ModItems.RAW_TIN.get())
          .apply(
            SetItemCountFunction.setCount(UniformGenerator.between(2.0F, 5.0F))
          )
          .apply(
            ApplyBonusCount.addOreBonusCount(
              enchantments.getOrThrow(Enchantments.FORTUNE)
            )
          )
      )
    );
  }

  /**
   * 构建铅矿掉落表：精准采集时掉落矿石本身，否则掉落 1-2 个粗铅，并应用时运加成与爆炸衰减。
   *
   * <p>Builds the lead ore loot table: silk touch drops the ore itself; otherwise 1-2 raw lead with
   * fortune bonus and explosion decay applied.
   */
  private LootTable.Builder createLeadOreDrops(Block block) {
    HolderLookup.RegistryLookup<Enchantment> enchantments =
      this.registries.lookupOrThrow(Registries.ENCHANTMENT);
    return this.createSilkTouchDispatchTable(
      block,
      (LootPoolEntryContainer.Builder<?>) this.applyExplosionDecay(
        block,
        LootItem.lootTableItem(ModItems.RAW_LEAD.get())
          .apply(
            SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 2.0F))
          )
          .apply(
            ApplyBonusCount.addOreBonusCount(
              enchantments.getOrThrow(Enchantments.FORTUNE)
            )
          )
      )
    );
  }

  /**
   * 构建银矿掉落表：精准采集时掉落矿石本身，否则掉落 1-2 个粗银，并应用时运加成与爆炸衰减。
   *
   * <p>Builds the silver ore loot table: silk touch drops the ore itself; otherwise 1-2 raw silver
   * with fortune bonus and explosion decay applied.
   */
  private LootTable.Builder createSilverOreDrops(Block block) {
    HolderLookup.RegistryLookup<Enchantment> enchantments =
      this.registries.lookupOrThrow(Registries.ENCHANTMENT);
    return this.createSilkTouchDispatchTable(
      block,
      (LootPoolEntryContainer.Builder<?>) this.applyExplosionDecay(
        block,
        LootItem.lootTableItem(ModItems.RAW_SILVER.get())
          .apply(
            SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 2.0F))
          )
          .apply(
            ApplyBonusCount.addOreBonusCount(
              enchantments.getOrThrow(Enchantments.FORTUNE)
            )
          )
      )
    );
  }

  /**
   * 构建黄昏矿石掉落表：精准采集时掉落矿石本身，否则掉落 1 个黄昏羽毛，
   * 并应用时运加成与爆炸衰减。
   *
   * <p>Builds the dusk ore loot table: silk touch drops the ore itself;
   * otherwise one Plume of Dusk with fortune bonus and explosion decay applied.
   */
  private LootTable.Builder createDuskOreDrops(Block block) {
    HolderLookup.RegistryLookup<Enchantment> enchantments =
      this.registries.lookupOrThrow(Registries.ENCHANTMENT);
    return this.createSilkTouchDispatchTable(
      block,
      (LootPoolEntryContainer.Builder<?>) this.applyExplosionDecay(
        block,
        LootItem.lootTableItem(ModItems.PLUME_OF_DUSK.get()).apply(
          ApplyBonusCount.addOreBonusCount(
            enchantments.getOrThrow(Enchantments.FORTUNE)
          )
        )
      )
    );
  }
}
