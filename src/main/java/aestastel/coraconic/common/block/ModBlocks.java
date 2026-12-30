/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.block;

import aestastel.coraconic.CoraconicTech;
import aestastel.coraconic.common.fluid.ModFluids;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import aestastel.coraconic.common.block.mining.ActiveMinerBlock;
import aestastel.coraconic.common.block.mining.ActiveMinerPartBlock;
import aestastel.coraconic.common.block.mining.ChunkDestroyerBlock;
import aestastel.coraconic.common.block.mining.ChunkDestroyerPartBlock;
import aestastel.coraconic.common.block.mining.RangeBoundaryBlock;
import aestastel.coraconic.common.block.mining.VoidExtractorCoreBlock;
import aestastel.coraconic.common.block.mining.VoidExtractorFrameBlock;
import aestastel.coraconic.common.block.mining.VoidExtractorModuleBlock;
import aestastel.coraconic.common.block.multiblock.MultiblockBlankPortBlock;
import aestastel.coraconic.common.block.multiblock.MultiblockPortBlock;
import aestastel.coraconic.common.block.reactor.ReactorControlRodBlock;
import aestastel.coraconic.common.block.reactor.ReactorFuelRodBlock;
import aestastel.coraconic.common.block.reactor.ResonanceReactorCasingBlock;
import aestastel.coraconic.common.block.reactor.ResonanceReactorControllerBlock;
import aestastel.coraconic.common.block.reactor.ResonanceReactorGlassBlock;
import aestastel.coraconic.common.mining.voidextractor.VoidExtractorModuleType;
import aestastel.coraconic.common.mining.voidextractor.VoidExtractorProfile;
import aestastel.coraconic.common.multiblock.MultiblockPortType;
import aestastel.coraconic.common.block.transfer.AbstractTransferNodeBlock;
import aestastel.coraconic.common.block.transfer.TransferEmitterBlock;
import aestastel.coraconic.common.block.transfer.TransferForwarderBlock;
import aestastel.coraconic.common.block.transfer.TransferRelayBlock;
import aestastel.coraconic.common.block.transfer.TransferTerminalBlock;
import aestastel.coraconic.common.blockentity.ModBlockEntityType;
import aestastel.coraconic.common.item.CabinetItemStorageUnitItem;
import aestastel.coraconic.common.item.EnergyStorageUnitItem;
import aestastel.coraconic.common.item.FluidStorageUnitItem;
import aestastel.coraconic.common.item.ItemStorageUnitItem;
import aestastel.coraconic.common.item.ModItems;
import aestastel.coraconic.common.item.TransferTerminalBlockItem;
import aestastel.coraconic.common.machine.MachineProfiles;
import aestastel.coraconic.common.reactor.ResonanceReactorTier;
import aestastel.coraconic.common.machine.MachineTier;
import aestastel.coraconic.common.machine.MultiLineMachineKind;
import aestastel.coraconic.common.transfer.TransferNodeProfile;
import aestastel.coraconic.common.transfer.TransferNodeRole;
import aestastel.coraconic.common.transfer.TransferProfiles;
import aestastel.coraconic.common.transfer.TransferType;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Supplier;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FlowerBlock;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 方块注册器：集中声明本模组的金属块与矿石方块。
 *
 * <p>本类除了注册方块本体，还通过 {@link #registerBlocks} 自动为每个方块
 * 创建同名的 {@link BlockItem}，使方块能够作为物品被玩家拾取、存放和放入
 * 创造模式物品栏。方块状态、模型、战利品表等资源仍由数据生成器统一维护，
 * 不在此处生成。
 *
 * <p>Block registry: declares the metal blocks and ore blocks of this mod.
 * Each block also receives a matching {@link BlockItem} via
 * {@link #registerBlocks}; block states, models, and loot tables are still
 * produced by the data generators.
 */
public class ModBlocks {

  /**
   * 方块延迟注册器。
   *
   * <p>{@link DeferredRegister.Blocks} 是 NeoForge 为方块注册提供的专用包装。
   * 它与物品注册器一样采用延迟注册：声明条目时不会立即触碰游戏注册表，
   * 只有在 {@link #register(IEventBus)} 把注册器挂到模组事件总线后，方块
   * 才会在注册事件阶段真正写入。
   *
   * <p>{@code DeferredRegister.createBlocks(CoraconicTech.MODID)} 将所有方块的
   * 命名空间固定为 {@code coraconic}，因此后续注册只需提供路径，最终 ID 为
   * {@code coraconic:<name>}。
   *
   * <p>Deferred block register. Entries are recorded immediately but written to
   * the game registry only after the register is attached to the mod event bus
   * through {@link #register(IEventBus)}. The namespace is fixed to
   * {@code coraconic}.
   */
  public static final DeferredRegister.Blocks BLOCK =
    DeferredRegister.createBlocks(CoraconicTech.MODID);

  public static final DeferredBlock<Block> TIN_BLOCK = registerBlocks(
    "tin_block",
    () ->
      new Block(
        BlockBehaviour.Properties.of()
          .strength(1.3F, 6.0F)
          .requiresCorrectToolForDrops()
      )
  );
  public static final DeferredBlock<Block> LEAD_BLOCK = registerBlocks(
    "lead_block",
    () ->
      new Block(
        BlockBehaviour.Properties.of()
          .strength(1.5F, 6.0F)
          .requiresCorrectToolForDrops()
      )
  );
  public static final DeferredBlock<Block> SILVER_BLOCK = registerBlocks(
    "silver_block",
    () ->
      new Block(
        BlockBehaviour.Properties.of()
          .strength(3.0F, 6.0F)
          .sound(SoundType.METAL)
          .requiresCorrectToolForDrops()
      )
  );
  public static final DeferredBlock<Block> STEEL_BLOCK = registerBlocks(
    "steel_block",
    () ->
      new Block(
        BlockBehaviour.Properties.of()
          .strength(5.0F, 6.0F)
          .sound(SoundType.METAL)
          .requiresCorrectToolForDrops()
      )
  );
  public static final DeferredBlock<Block> STEEL_CASING = registerBlocks(
    "steel_casing",
    () ->
      new Block(
        BlockBehaviour.Properties.of()
          .strength(4.5F, 8.0F)
          .sound(SoundType.METAL)
          .requiresCorrectToolForDrops()
      )
  );
  public static final DeferredBlock<Block> BRONZE_BLOCK = registerBlocks(
    "bronze_block",
    () ->
      new Block(
        BlockBehaviour.Properties.of()
          .strength(3.0F, 6.0F)
          .sound(SoundType.METAL)
          .requiresCorrectToolForDrops()
      )
  );
  public static final DeferredBlock<Block> CORACONIC_METAL_BLOCK =
    registerBlocks("coraconic_metal_block", () ->
      new Block(
        BlockBehaviour.Properties.of()
          .strength(1.5F, 6.0F)
          .requiresCorrectToolForDrops()
      )
    );
  public static final DeferredBlock<Block> AVIRACONIC_METAL_BLOCK =
    registerBlocks("aviraconic_metal_block", () ->
      new Block(
        BlockBehaviour.Properties.of()
          .strength(1.5F, 6.0F)
          .requiresCorrectToolForDrops()
      )
    );
  public static final DeferredBlock<Block> EMBERACONIC_METAL_BLOCK =
    registerBlocks(
      "emberaconic_metal_block",
      () ->
        new Block(
          BlockBehaviour.Properties.of()
            .strength(1.5F, 6.0F)
            .requiresCorrectToolForDrops()
        ),
      (block, properties) -> new BlockItem(block, properties.fireResistant())
    );
  public static final DeferredBlock<Block> ASTRACONIC_METAL_BLOCK =
    registerBlocks(
      "astraconic_metal_block",
      () ->
        new Block(
          BlockBehaviour.Properties.of()
            .strength(1.5F, 6.0F)
            .requiresCorrectToolForDrops()
        ),
      (block, properties) -> new BlockItem(block, properties.fireResistant())
    );
  public static final DeferredBlock<Block> ROSE_GOLD_BLOCK = registerBlocks(
    "rose_gold_block",
    () ->
      new Block(
        BlockBehaviour.Properties.of()
          .strength(3.0F, 6.0F)
          .sound(SoundType.METAL)
          .requiresCorrectToolForDrops()
      )
  );
  public static final DeferredBlock<Block> AMBER_GOLD_BLOCK = registerBlocks(
    "amber_gold_block",
    () ->
      new Block(
        BlockBehaviour.Properties.of()
          .strength(3.0F, 6.0F)
          .sound(SoundType.METAL)
          .requiresCorrectToolForDrops()
      )
  );
  public static final DeferredBlock<Block> RAW_TIN_BLOCK = registerBlocks(
    "raw_tin_block",
    () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.RAW_IRON_BLOCK))
  );
  public static final DeferredBlock<Block> RAW_LEAD_BLOCK = registerBlocks(
    "raw_lead_block",
    () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.RAW_IRON_BLOCK))
  );
  public static final DeferredBlock<Block> RAW_SILVER_BLOCK = registerBlocks(
    "raw_silver_block",
    () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.RAW_GOLD_BLOCK))
  );
  public static final DeferredBlock<Block> TIN_ORE = registerBlocks(
    "tin_ore",
    () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_ORE))
  );
  public static final DeferredBlock<Block> DEEPSLAT_TIN_ORE = registerBlocks(
    "deepslate_tin_ore",
    () ->
      new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE_IRON_ORE))
  );
  public static final DeferredBlock<Block> DEEPSLAT_LEAD_ORE = registerBlocks(
    "deepslate_lead_ore",
    () ->
      new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE_IRON_ORE))
  );
  public static final DeferredBlock<Block> LEAD_ORE = registerBlocks(
    "lead_ore",
    () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_ORE))
  );
  public static final DeferredBlock<Block> SILVER_ORE = registerBlocks(
    "silver_ore",
    () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_ORE))
  );
  public static final DeferredBlock<Block> DEEPSLATE_SILVER_ORE =
    registerBlocks("deepslate_silver_ore", () ->
      new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE_IRON_ORE))
    );
  public static final DeferredBlock<Block> DUSK_ORE = registerBlocks(
    "dusk_ore",
    () ->
      new Block(
        BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_ORE).lightLevel(
          state -> 14
        )
      )
  );
  public static final DeferredBlock<Block> DEEPSLATE_DUSK_ORE = registerBlocks(
    "deepslate_dusk_ore",
    () ->
      new Block(
        BlockBehaviour.Properties.ofFullCopy(
          Blocks.DEEPSLATE_IRON_ORE
        ).lightLevel(state -> 14)
      )
  );
  public static final DeferredBlock<Block> NETHER_DUSK_ORE = registerBlocks(
    "nether_dusk_ore",
    () ->
      new Block(
        BlockBehaviour.Properties.ofFullCopy(
          Blocks.NETHER_QUARTZ_ORE
        ).lightLevel(state -> 14)
      )
  );
  public static final DeferredBlock<Block> END_DUSK_ORE = registerBlocks(
    "end_dusk_ore",
    () ->
      new Block(
        BlockBehaviour.Properties.ofFullCopy(Blocks.END_STONE)
          .requiresCorrectToolForDrops()
          .lightLevel(state -> 14)
      )
  );
  /** 黄昏花：13 级光照；迷之炖菜记录 150s 伤害吸收（IV 级在食用完成事件中提升）。 */
  public static final DeferredBlock<Block> DUSK_FLOWER = registerBlocks(
    "dusk_flower",
    () ->
      new FlowerBlock(
        MobEffects.ABSORPTION,
        150.0F,
        BlockBehaviour.Properties.ofFullCopy(Blocks.POPPY).lightLevel(
          state -> 13
        )
      )
  );
  /** 黄昏花盆栽变体：同步保留 13 级光照，不单独生成方块物品。 */
  public static final DeferredBlock<Block> POTTED_DUSK_FLOWER = BLOCK.register(
    "potted_dusk_flower",
    () ->
      new FlowerPotBlock(
        () -> (FlowerPotBlock) Blocks.FLOWER_POT,
        ModBlocks.DUSK_FLOWER,
        BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_POPPY).lightLevel(
          state -> 13
        )
      )
  );
  public static final DeferredBlock<Block> ITEM_STORAGE_UNIT_PRIMITIVE =
    registerBlocks(
      "item_storage_unit_primitive",
      () ->
        new ItemStorageUnitBlock(
          BlockBehaviour.Properties.of()
            .strength(2.5F, 6.0F)
            .sound(SoundType.STONE),
          () -> ModBlockEntityType.ITEM_STORAGE_UNIT_PRIMITIVE_ENTITY.get(),
          ItemStorageUnitBlock.SLOTS_PRIMITIVE
        ),
      ItemStorageUnitItem::new
    );
  public static final DeferredBlock<Block> ITEM_STORAGE_UNIT_ENHANCED =
    registerBlocks(
      "item_storage_unit_enhanced",
      () ->
        new ItemStorageUnitBlock(
          BlockBehaviour.Properties.of()
            .strength(3.0F, 6.0F)
            .sound(SoundType.STONE),
          () -> ModBlockEntityType.ITEM_STORAGE_UNIT_ENHANCED_ENTITY.get(),
          ItemStorageUnitBlock.SLOTS_ENHANCED
        ),
      ItemStorageUnitItem::new
    );
  public static final DeferredBlock<Block> ITEM_STORAGE_UNIT_ASCENDANT =
    registerBlocks(
      "item_storage_unit_ascendant",
      () ->
        new ItemStorageUnitBlock(
          BlockBehaviour.Properties.of()
            .strength(3.5F, 6.0F)
            .sound(SoundType.STONE),
          () -> ModBlockEntityType.ITEM_STORAGE_UNIT_ASCENDANT_ENTITY.get(),
          ItemStorageUnitBlock.SLOTS_ASCENDANT
        ),
      ItemStorageUnitItem::new
    );
  public static final DeferredBlock<Block> ITEM_STORAGE_UNIT_SUPERIOR =
    registerBlocks(
      "item_storage_unit_superior",
      () ->
        new ItemStorageUnitBlock(
          BlockBehaviour.Properties.of()
            .strength(4.0F, 6.0F)
            .sound(SoundType.STONE),
          () -> ModBlockEntityType.ITEM_STORAGE_UNIT_SUPERIOR_ENTITY.get(),
          ItemStorageUnitBlock.SLOTS_SUPERIOR
        ),
      ItemStorageUnitItem::new
    );
  public static final DeferredBlock<Block> CABINET_ITEM_STORAGE_UNIT_PRIMITIVE =
    registerBlocks(
      "cabinet_item_storage_unit_primitive",
      () ->
        new CabinetItemStorageUnitBlock(
          BlockBehaviour.Properties.of()
            .strength(2.5F, 6.0F)
            .sound(SoundType.STONE),
          () ->
            ModBlockEntityType.CABINET_ITEM_STORAGE_UNIT_PRIMITIVE_ENTITY.get(),
          MachineTier.PRIMITIVE,
          CabinetItemStorageUnitBlock.CAPACITY_PRIMITIVE
        ),
      CabinetItemStorageUnitItem::new
    );
  public static final DeferredBlock<Block> CABINET_ITEM_STORAGE_UNIT_ENHANCED =
    registerBlocks(
      "cabinet_item_storage_unit_enhanced",
      () ->
        new CabinetItemStorageUnitBlock(
          BlockBehaviour.Properties.of()
            .strength(3.0F, 6.0F)
            .sound(SoundType.STONE),
          () ->
            ModBlockEntityType.CABINET_ITEM_STORAGE_UNIT_ENHANCED_ENTITY.get(),
          MachineTier.ENHANCED,
          CabinetItemStorageUnitBlock.CAPACITY_ENHANCED
        ),
      CabinetItemStorageUnitItem::new
    );
  public static final DeferredBlock<Block> CABINET_ITEM_STORAGE_UNIT_ASCENDANT =
    registerBlocks(
      "cabinet_item_storage_unit_ascendant",
      () ->
        new CabinetItemStorageUnitBlock(
          BlockBehaviour.Properties.of()
            .strength(3.5F, 6.0F)
            .sound(SoundType.STONE),
          () ->
            ModBlockEntityType.CABINET_ITEM_STORAGE_UNIT_ASCENDANT_ENTITY.get(),
          MachineTier.ASCENDANT,
          CabinetItemStorageUnitBlock.CAPACITY_ASCENDANT
        ),
      CabinetItemStorageUnitItem::new
    );
  public static final DeferredBlock<Block> CABINET_ITEM_STORAGE_UNIT_SUPERIOR =
    registerBlocks(
      "cabinet_item_storage_unit_superior",
      () ->
        new CabinetItemStorageUnitBlock(
          BlockBehaviour.Properties.of()
            .strength(4.0F, 6.0F)
            .sound(SoundType.STONE),
          () ->
            ModBlockEntityType.CABINET_ITEM_STORAGE_UNIT_SUPERIOR_ENTITY.get(),
          MachineTier.SUPERIOR,
          CabinetItemStorageUnitBlock.CAPACITY_SUPERIOR
        ),
      CabinetItemStorageUnitItem::new
    );
  /** 物品箱柜式存储单元 创造：无限容量，空态不打开 GUI 直接销毁输入物品，GUI 输入槽可标记无限供给物品。 */
  public static final DeferredBlock<Block> CABINET_ITEM_STORAGE_UNIT_CREATIVE =
    registerBlocks(
      "cabinet_item_storage_unit_creative",
      () ->
        new CabinetItemStorageUnitBlock(
          BlockBehaviour.Properties.of()
            .strength(5.0F, 6.0F)
            .sound(SoundType.METAL),
          () ->
            ModBlockEntityType.CABINET_ITEM_STORAGE_UNIT_CREATIVE_ENTITY.get(),
          MachineTier.SUPERIOR,
          CabinetItemStorageUnitBlock.CAPACITY_CREATIVE,
          true
        ),
      CabinetItemStorageUnitItem::new
    );
  public static final DeferredBlock<Block> ENERGY_STORAGE_UNIT_PRIMITIVE =
    registerBlocks(
      "energy_storage_unit_primitive",
      () ->
        new EnergyStorageUnitBlock(
          BlockBehaviour.Properties.of()
            .strength(2.5F, 6.0F)
            .sound(SoundType.METAL),
          () -> ModBlockEntityType.ENERGY_STORAGE_UNIT_PRIMITIVE_ENTITY.get(),
          MachineProfiles.ENERGY_STORAGE_PRIMITIVE
        ),
      EnergyStorageUnitItem::new
    );
  public static final DeferredBlock<Block> ENERGY_STORAGE_UNIT_ENHANCED =
    registerBlocks(
      "energy_storage_unit_enhanced",
      () ->
        new EnergyStorageUnitBlock(
          BlockBehaviour.Properties.of()
            .strength(3.0F, 6.0F)
            .sound(SoundType.METAL),
          () -> ModBlockEntityType.ENERGY_STORAGE_UNIT_ENHANCED_ENTITY.get(),
          MachineProfiles.ENERGY_STORAGE_ENHANCED
        ),
      EnergyStorageUnitItem::new
    );
  public static final DeferredBlock<Block> ENERGY_STORAGE_UNIT_ASCENDANT =
    registerBlocks(
      "energy_storage_unit_ascendant",
      () ->
        new EnergyStorageUnitBlock(
          BlockBehaviour.Properties.of()
            .strength(3.5F, 6.0F)
            .sound(SoundType.METAL),
          () -> ModBlockEntityType.ENERGY_STORAGE_UNIT_ASCENDANT_ENTITY.get(),
          MachineProfiles.ENERGY_STORAGE_ASCENDANT
        ),
      EnergyStorageUnitItem::new
    );
  public static final DeferredBlock<Block> ENERGY_STORAGE_UNIT_SUPERIOR =
    registerBlocks(
      "energy_storage_unit_superior",
      () ->
        new EnergyStorageUnitBlock(
          BlockBehaviour.Properties.of()
            .strength(4.0F, 6.0F)
            .sound(SoundType.METAL),
          () -> ModBlockEntityType.ENERGY_STORAGE_UNIT_SUPERIOR_ENTITY.get(),
          MachineProfiles.ENERGY_STORAGE_SUPERIOR
        ),
      EnergyStorageUnitItem::new
    );
  /** 能量存储单元 创造：单一块共享空/满两种状态，由两个独立 EnergyStorageUnitCreativeItem 分别放置。 */
  public static final DeferredBlock<Block> ENERGY_STORAGE_UNIT_CREATIVE =
    BLOCK.register("energy_storage_unit_creative", () ->
      new EnergyStorageUnitCreativeBlock(
        BlockBehaviour.Properties.of()
          .strength(5.0F, 6.0F)
          .sound(SoundType.METAL)
      )
    );
  public static final DeferredBlock<Block> FLUID_STORAGE_UNIT_PRIMITIVE =
    registerBlocks(
      "fluid_storage_unit_primitive",
      () ->
        new FluidStorageUnitBlock(
          BlockBehaviour.Properties.of()
            .strength(2.5F, 6.0F)
            .sound(SoundType.METAL)
            .noOcclusion(),
          () -> ModBlockEntityType.FLUID_STORAGE_UNIT_PRIMITIVE_ENTITY.get(),
          MachineProfiles.FLUID_STORAGE_PRIMITIVE
        ),
      FluidStorageUnitItem::new
    );
  public static final DeferredBlock<Block> FLUID_STORAGE_UNIT_ENHANCED =
    registerBlocks(
      "fluid_storage_unit_enhanced",
      () ->
        new FluidStorageUnitBlock(
          BlockBehaviour.Properties.of()
            .strength(3.0F, 6.0F)
            .sound(SoundType.METAL)
            .noOcclusion(),
          () -> ModBlockEntityType.FLUID_STORAGE_UNIT_ENHANCED_ENTITY.get(),
          MachineProfiles.FLUID_STORAGE_ENHANCED
        ),
      FluidStorageUnitItem::new
    );
  public static final DeferredBlock<Block> FLUID_STORAGE_UNIT_ASCENDANT =
    registerBlocks(
      "fluid_storage_unit_ascendant",
      () ->
        new FluidStorageUnitBlock(
          BlockBehaviour.Properties.of()
            .strength(3.5F, 6.0F)
            .sound(SoundType.METAL)
            .noOcclusion(),
          () -> ModBlockEntityType.FLUID_STORAGE_UNIT_ASCENDANT_ENTITY.get(),
          MachineProfiles.FLUID_STORAGE_ASCENDANT
        ),
      FluidStorageUnitItem::new
    );
  public static final DeferredBlock<Block> FLUID_STORAGE_UNIT_SUPERIOR =
    registerBlocks(
      "fluid_storage_unit_superior",
      () ->
        new FluidStorageUnitBlock(
          BlockBehaviour.Properties.of()
            .strength(4.0F, 6.0F)
            .sound(SoundType.METAL)
            .noOcclusion(),
          () -> ModBlockEntityType.FLUID_STORAGE_UNIT_SUPERIOR_ENTITY.get(),
          MachineProfiles.FLUID_STORAGE_SUPERIOR
        ),
      FluidStorageUnitItem::new
    );
  /** 流体存储单元 创造：空态销毁流体，满态无限输出流体。 */
  public static final DeferredBlock<Block> FLUID_STORAGE_UNIT_CREATIVE =
    BLOCK.register("fluid_storage_unit_creative", () ->
      new FluidStorageUnitCreativeBlock(
        BlockBehaviour.Properties.of()
          .strength(5.0F, 6.0F)
          .sound(SoundType.METAL)
          .noOcclusion()
      )
    );
  public static final DeferredBlock<Block> ALLOYING_MACHINE_PRIMITIVE =
    registerBlocks("alloying_furnace_primitive", () ->
      new AlloyingMachineEnhancedBlock(
        BlockBehaviour.Properties.of()
          .strength(3.5F, 6.0F)
          .sound(SoundType.METAL),
        () -> ModBlockEntityType.ALLOYING_MACHINE_ENHANCED_ENTITY.get(),
        MachineProfiles.ALLOYING_PRIMITIVE
      )
    );
  public static final DeferredBlock<Block> ALLOYING_MACHINE_ENHANCED =
    registerBlocks("alloying_furnace_enhanced", () ->
      new AlloyingMachineAscendantBlock(
        BlockBehaviour.Properties.of()
          .strength(3.5F, 6.0F)
          .sound(SoundType.METAL),
        () -> ModBlockEntityType.ALLOYING_MACHINE_ASCENDANT_ENTITY.get(),
        MachineProfiles.ALLOYING_ENHANCED
      )
    );
  public static final DeferredBlock<Block> ALLOYING_MACHINE_ASCENDANT =
    registerBlocks("alloying_furnace_ascendant", () ->
      new AlloyingMachineAscendantBlock(
        BlockBehaviour.Properties.of()
          .strength(3.5F, 6.0F)
          .sound(SoundType.METAL),
        () -> ModBlockEntityType.ALLOYING_MACHINE_ASCENDANT_ENTITY.get(),
        MachineProfiles.ALLOYING_ASCENDANT
      )
    );
  public static final DeferredBlock<Block> ALLOYING_MACHINE_SUPERIOR =
    registerBlocks("alloying_furnace_superior", () ->
      new AlloyingMachineAscendantBlock(
        BlockBehaviour.Properties.of()
          .strength(3.5F, 6.0F)
          .sound(SoundType.METAL),
        () -> ModBlockEntityType.ALLOYING_MACHINE_SUPERIOR_ENTITY.get(),
        MachineProfiles.ALLOYING_SUPERIOR
      )
    );
  public static final DeferredBlock<Block> RESONANCE_CRYSTALLIZING_MACHINE_PRIMITIVE =
    registerBlocks("resonance_crystallizing_machine_primitive", () ->
      new ResonanceCrystallizingMachineBlock(
        BlockBehaviour.Properties.of()
          .strength(3.5F, 6.0F)
          .sound(SoundType.METAL),
        () -> ModBlockEntityType.RESONANCE_CRYSTALLIZING_MACHINE_ENTITY.get(),
        MachineProfiles.RESONANCE_CRYSTALLIZING_PRIMITIVE
      )
    );
  public static final DeferredBlock<Block> RESONANCE_CRYSTALLIZING_MACHINE_ENHANCED =
    registerBlocks("resonance_crystallizing_machine_enhanced", () ->
      new MultiLineProcessingMachineBlock(
        BlockBehaviour.Properties.of()
          .strength(3.5F, 6.0F)
          .sound(SoundType.METAL),
        () -> ModBlockEntityType.MULTI_LINE_PROCESSING_MACHINE_ENTITY.get(),
        MultiLineMachineKind.RESONANCE_CRYSTALLIZING,
        MachineProfiles.RESONANCE_CRYSTALLIZING_ENHANCED
      )
    );
  public static final DeferredBlock<Block> RESONANCE_CRYSTALLIZING_MACHINE_ASCENDANT =
    registerBlocks("resonance_crystallizing_machine_ascendant", () ->
      new MultiLineProcessingMachineBlock(
        BlockBehaviour.Properties.of()
          .strength(3.5F, 6.0F)
          .sound(SoundType.METAL),
        () -> ModBlockEntityType.MULTI_LINE_PROCESSING_MACHINE_ENTITY.get(),
        MultiLineMachineKind.RESONANCE_CRYSTALLIZING,
        MachineProfiles.RESONANCE_CRYSTALLIZING_ASCENDANT
      )
    );
  public static final DeferredBlock<Block> RESONANCE_CRYSTALLIZING_MACHINE_SUPERIOR =
    registerBlocks("resonance_crystallizing_machine_superior", () ->
      new MultiLineProcessingMachineBlock(
        BlockBehaviour.Properties.of()
          .strength(3.5F, 6.0F)
          .sound(SoundType.METAL),
        () -> ModBlockEntityType.MULTI_LINE_PROCESSING_MACHINE_ENTITY.get(),
        MultiLineMachineKind.RESONANCE_CRYSTALLIZING,
        MachineProfiles.RESONANCE_CRYSTALLIZING_SUPERIOR
      )
    );
  public static final DeferredBlock<Block> SMELTING_METALLURGY_MACHINE_PRIMITIVE =
    registerBlocks("smelting_metallurgy_furnace_primitive", () ->
      new SmeltingMetallurgyMachineBlock(
        BlockBehaviour.Properties.of()
          .strength(3.5F, 6.0F)
          .sound(SoundType.METAL),
        () ->
          ModBlockEntityType.SMELTING_METALLURGY_MACHINE_ENHANCED_ENTITY.get(),
        MachineProfiles.SMELTING_METALLURGY_PRIMITIVE
      )
    );
  public static final DeferredBlock<Block> SMELTING_METALLURGY_MACHINE_ENHANCED =
    registerBlocks("smelting_metallurgy_furnace_enhanced", () ->
      new MultiLineProcessingMachineBlock(
        BlockBehaviour.Properties.of()
          .strength(3.5F, 6.0F)
          .sound(SoundType.METAL),
        () -> ModBlockEntityType.MULTI_LINE_PROCESSING_MACHINE_ENTITY.get(),
        MultiLineMachineKind.SMELTING_METALLURGY,
        MachineProfiles.SMELTING_METALLURGY_ENHANCED
      )
    );
  public static final DeferredBlock<Block> SMELTING_METALLURGY_MACHINE_ASCENDANT =
    registerBlocks("smelting_metallurgy_furnace_ascendant", () ->
      new MultiLineProcessingMachineBlock(
        BlockBehaviour.Properties.of()
          .strength(3.5F, 6.0F)
          .sound(SoundType.METAL),
        () -> ModBlockEntityType.MULTI_LINE_PROCESSING_MACHINE_ENTITY.get(),
        MultiLineMachineKind.SMELTING_METALLURGY,
        MachineProfiles.SMELTING_METALLURGY_ASCENDANT
      )
    );
  public static final DeferredBlock<Block> SMELTING_METALLURGY_MACHINE_SUPERIOR =
    registerBlocks("smelting_metallurgy_furnace_superior", () ->
      new MultiLineProcessingMachineBlock(
        BlockBehaviour.Properties.of()
          .strength(3.5F, 6.0F)
          .sound(SoundType.METAL),
        () -> ModBlockEntityType.MULTI_LINE_PROCESSING_MACHINE_ENTITY.get(),
        MultiLineMachineKind.SMELTING_METALLURGY,
        MachineProfiles.SMELTING_METALLURGY_SUPERIOR
      )
    );
  public static final DeferredBlock<Block> INSTRUMENT_ASSEMBLING_MACHINE_PRIMITIVE =
    registerBlocks("instrument_assembling_machine_primitive", () ->
      new InstrumentAssemblingMachineBlock(
        BlockBehaviour.Properties.of()
          .strength(3.5F, 6.0F)
          .sound(SoundType.METAL),
        () -> ModBlockEntityType.INSTRUMENT_ASSEMBLING_MACHINE_ENTITY.get(),
        MachineProfiles.INSTRUMENT_ASSEMBLING_PRIMITIVE
      )
    );
  public static final DeferredBlock<Block> INSTRUMENT_ASSEMBLING_MACHINE_ENHANCED =
    registerBlocks("instrument_assembling_machine_enhanced", () ->
      new MultiLineProcessingMachineBlock(
        BlockBehaviour.Properties.of()
          .strength(3.5F, 6.0F)
          .sound(SoundType.METAL),
        () -> ModBlockEntityType.MULTI_LINE_PROCESSING_MACHINE_ENTITY.get(),
        MultiLineMachineKind.INSTRUMENT_ASSEMBLING,
        MachineProfiles.INSTRUMENT_ASSEMBLING_ENHANCED
      )
    );
  public static final DeferredBlock<Block> INSTRUMENT_ASSEMBLING_MACHINE_ASCENDANT =
    registerBlocks("instrument_assembling_machine_ascendant", () ->
      new MultiLineProcessingMachineBlock(
        BlockBehaviour.Properties.of()
          .strength(3.5F, 6.0F)
          .sound(SoundType.METAL),
        () -> ModBlockEntityType.MULTI_LINE_PROCESSING_MACHINE_ENTITY.get(),
        MultiLineMachineKind.INSTRUMENT_ASSEMBLING,
        MachineProfiles.INSTRUMENT_ASSEMBLING_ASCENDANT
      )
    );
  public static final DeferredBlock<Block> INSTRUMENT_ASSEMBLING_MACHINE_SUPERIOR =
    registerBlocks("instrument_assembling_machine_superior", () ->
      new MultiLineProcessingMachineBlock(
        BlockBehaviour.Properties.of()
          .strength(3.5F, 6.0F)
          .sound(SoundType.METAL),
        () -> ModBlockEntityType.MULTI_LINE_PROCESSING_MACHINE_ENTITY.get(),
        MultiLineMachineKind.INSTRUMENT_ASSEMBLING,
        MachineProfiles.INSTRUMENT_ASSEMBLING_SUPERIOR
      )
    );
  public static final DeferredBlock<Block> ELEMENT_TRANSMUTATION_MACHINE =
    registerBlocks("element_transmutation_machine", () ->
      new ElementTransmutationMachineBlock(
        BlockBehaviour.Properties.of()
          .strength(3.5F, 6.0F)
          .sound(SoundType.METAL),
        () -> ModBlockEntityType.ELEMENT_TRANSMUTATION_MACHINE_ENTITY.get(),
        MachineProfiles.ELEMENT_TRANSMUTATION
      )
    );
  public static final DeferredBlock<Block> NEUTRINO_CAPTURER =
    registerBlocks("neutrino_capturer", () ->
      new NeutrinoCapturerBlock(
        BlockBehaviour.Properties.of()
          .strength(3.5F, 6.0F)
          .sound(SoundType.METAL),
        () -> ModBlockEntityType.NEUTRINO_CAPTURER_ENTITY.get(),
        MachineProfiles.NEUTRINO_CAPTURER
      )
    );
  public static final DeferredBlock<Block> FLUID_CRYSTALLIZING_MACHINE_PRIMITIVE =
    registerBlocks("fluid_crystallizing_machine_primitive", () ->
      new FluidCrystallizingMachineBlock(
        BlockBehaviour.Properties.of()
          .strength(3.5F, 6.0F)
          .sound(SoundType.METAL),
        () -> ModBlockEntityType.FLUID_CRYSTALLIZING_MACHINE_ENTITY.get(),
        MachineProfiles.FLUID_CRYSTALLIZING_PRIMITIVE,
        8_000
      )
    );
  public static final DeferredBlock<Block> FLUID_CRYSTALLIZING_MACHINE_ENHANCED =
    registerBlocks("fluid_crystallizing_machine_enhanced", () ->
      new FluidCrystallizingMachineBlock(
        BlockBehaviour.Properties.of()
          .strength(3.5F, 6.0F)
          .sound(SoundType.METAL),
        () -> ModBlockEntityType.FLUID_CRYSTALLIZING_MACHINE_ENTITY.get(),
        MachineProfiles.FLUID_CRYSTALLIZING_ENHANCED,
        16_000
      )
    );
  public static final DeferredBlock<Block> FLUID_CRYSTALLIZING_MACHINE_ASCENDANT =
    registerBlocks("fluid_crystallizing_machine_ascendant", () ->
      new FluidCrystallizingMachineBlock(
        BlockBehaviour.Properties.of()
          .strength(3.5F, 6.0F)
          .sound(SoundType.METAL),
        () -> ModBlockEntityType.FLUID_CRYSTALLIZING_MACHINE_ENTITY.get(),
        MachineProfiles.FLUID_CRYSTALLIZING_ASCENDANT,
        32_000
      )
    );
  public static final DeferredBlock<Block> FLUID_CRYSTALLIZING_MACHINE_SUPERIOR =
    registerBlocks("fluid_crystallizing_machine_superior", () ->
      new FluidCrystallizingMachineBlock(
        BlockBehaviour.Properties.of()
          .strength(3.5F, 6.0F)
          .sound(SoundType.METAL),
        () -> ModBlockEntityType.FLUID_CRYSTALLIZING_MACHINE_ENTITY.get(),
        MachineProfiles.FLUID_CRYSTALLIZING_SUPERIOR,
        64_000
      )
    );
  public static final DeferredBlock<Block> SOLID_LIQUEFIER_PRIMITIVE =
    registerBlocks("solid_liquefier_primitive", () ->
      new SolidLiquefierBlock(
        BlockBehaviour.Properties.of()
          .strength(3.5F, 6.0F)
          .sound(SoundType.METAL),
        () -> ModBlockEntityType.SOLID_LIQUEFIER_ENTITY.get(),
        MachineProfiles.SOLID_LIQUEFYING_PRIMITIVE,
        100_000
      )
    );
  public static final DeferredBlock<Block> SOLID_LIQUEFIER_ENHANCED =
    registerBlocks("solid_liquefier_enhanced", () ->
      new SolidLiquefierBlock(
        BlockBehaviour.Properties.of()
          .strength(3.5F, 6.0F)
          .sound(SoundType.METAL),
        () -> ModBlockEntityType.SOLID_LIQUEFIER_ENTITY.get(),
        MachineProfiles.SOLID_LIQUEFYING_ENHANCED,
        200_000
      )
    );
  public static final DeferredBlock<Block> SOLID_LIQUEFIER_ASCENDANT =
    registerBlocks("solid_liquefier_ascendant", () ->
      new SolidLiquefierBlock(
        BlockBehaviour.Properties.of()
          .strength(3.5F, 6.0F)
          .sound(SoundType.METAL),
        () -> ModBlockEntityType.SOLID_LIQUEFIER_ENTITY.get(),
        MachineProfiles.SOLID_LIQUEFYING_ASCENDANT,
        400_000
      )
    );
  public static final DeferredBlock<Block> SOLID_LIQUEFIER_SUPERIOR =
    registerBlocks("solid_liquefier_superior", () ->
      new SolidLiquefierBlock(
        BlockBehaviour.Properties.of()
          .strength(3.5F, 6.0F)
          .sound(SoundType.METAL),
        () -> ModBlockEntityType.SOLID_LIQUEFIER_ENTITY.get(),
        MachineProfiles.SOLID_LIQUEFYING_SUPERIOR,
        800_000
      )
    );
  public static final DeferredBlock<Block> CIRCUIT_ETCHING_MACHINE_PRIMITIVE =
    registerBlocks("circuit_etching_machine_primitive", () ->
      new CircuitEtchingMachineBlock(
        BlockBehaviour.Properties.of()
          .strength(3.5F, 6.0F)
          .sound(SoundType.METAL),
        () -> ModBlockEntityType.CIRCUIT_ETCHING_MACHINE_ENTITY.get(),
        MachineProfiles.CIRCUIT_ETCHING_PRIMITIVE
      )
    );
  public static final DeferredBlock<Block> CIRCUIT_ETCHING_MACHINE_ENHANCED =
    registerBlocks("circuit_etching_machine_enhanced", () ->
      new MultiLineProcessingMachineBlock(
        BlockBehaviour.Properties.of()
          .strength(3.5F, 6.0F)
          .sound(SoundType.METAL),
        () -> ModBlockEntityType.MULTI_LINE_PROCESSING_MACHINE_ENTITY.get(),
        MultiLineMachineKind.CIRCUIT_ETCHING,
        MachineProfiles.CIRCUIT_ETCHING_ENHANCED
      )
    );
  public static final DeferredBlock<Block> CIRCUIT_ETCHING_MACHINE_ASCENDANT =
    registerBlocks("circuit_etching_machine_ascendant", () ->
      new MultiLineProcessingMachineBlock(
        BlockBehaviour.Properties.of()
          .strength(3.5F, 6.0F)
          .sound(SoundType.METAL),
        () -> ModBlockEntityType.MULTI_LINE_PROCESSING_MACHINE_ENTITY.get(),
        MultiLineMachineKind.CIRCUIT_ETCHING,
        MachineProfiles.CIRCUIT_ETCHING_ASCENDANT
      )
    );
  public static final DeferredBlock<Block> CIRCUIT_ETCHING_MACHINE_SUPERIOR =
    registerBlocks("circuit_etching_machine_superior", () ->
      new MultiLineProcessingMachineBlock(
        BlockBehaviour.Properties.of()
          .strength(3.5F, 6.0F)
          .sound(SoundType.METAL),
        () -> ModBlockEntityType.MULTI_LINE_PROCESSING_MACHINE_ENTITY.get(),
        MultiLineMachineKind.CIRCUIT_ETCHING,
        MachineProfiles.CIRCUIT_ETCHING_SUPERIOR
      )
    );
  public static final DeferredBlock<Block> CRUSHING_MACHINE_PRIMITIVE =
    registerBlocks("crushing_machine_primitive", () ->
      new CrushingMachineBlock(
        BlockBehaviour.Properties.of()
          .strength(3.5F, 6.0F)
          .sound(SoundType.METAL),
        () -> ModBlockEntityType.CRUSHING_MACHINE_ENTITY.get(),
        MachineProfiles.CRUSHING_PRIMITIVE
      )
    );
  public static final DeferredBlock<Block> CRUSHING_MACHINE_ENHANCED =
    registerBlocks("crushing_machine_enhanced", () ->
      new MultiLineProcessingMachineBlock(
        BlockBehaviour.Properties.of()
          .strength(3.5F, 6.0F)
          .sound(SoundType.METAL),
        () -> ModBlockEntityType.MULTI_LINE_PROCESSING_MACHINE_ENTITY.get(),
        MultiLineMachineKind.CRUSHING,
        MachineProfiles.CRUSHING_ENHANCED
      )
    );
  public static final DeferredBlock<Block> CRUSHING_MACHINE_ASCENDANT =
    registerBlocks("crushing_machine_ascendant", () ->
      new MultiLineProcessingMachineBlock(
        BlockBehaviour.Properties.of()
          .strength(3.5F, 6.0F)
          .sound(SoundType.METAL),
        () -> ModBlockEntityType.MULTI_LINE_PROCESSING_MACHINE_ENTITY.get(),
        MultiLineMachineKind.CRUSHING,
        MachineProfiles.CRUSHING_ASCENDANT
      )
    );
  public static final DeferredBlock<Block> CRUSHING_MACHINE_SUPERIOR =
    registerBlocks("crushing_machine_superior", () ->
      new MultiLineProcessingMachineBlock(
        BlockBehaviour.Properties.of()
          .strength(3.5F, 6.0F)
          .sound(SoundType.METAL),
        () -> ModBlockEntityType.MULTI_LINE_PROCESSING_MACHINE_ENTITY.get(),
        MultiLineMachineKind.CRUSHING,
        MachineProfiles.CRUSHING_SUPERIOR
      )
    );
  public static final DeferredBlock<Block> EXTRACTION_SEPARATOR_PRIMITIVE =
    registerBlocks("extraction_separator_primitive", () ->
      new ExtractionSeparatorBlock(
        BlockBehaviour.Properties.of()
          .strength(3.5F, 6.0F)
          .sound(SoundType.METAL),
        () -> ModBlockEntityType.EXTRACTION_SEPARATOR_ENTITY.get(),
        MachineProfiles.EXTRACTION_SEPARATION_PRIMITIVE
      )
    );
  public static final DeferredBlock<Block> EXTRACTION_SEPARATOR_ENHANCED =
    registerBlocks("extraction_separator_enhanced", () ->
      new MultiLineProcessingMachineBlock(
        BlockBehaviour.Properties.of()
          .strength(3.5F, 6.0F)
          .sound(SoundType.METAL),
        () -> ModBlockEntityType.MULTI_LINE_PROCESSING_MACHINE_ENTITY.get(),
        MultiLineMachineKind.EXTRACTION_SEPARATION,
        MachineProfiles.EXTRACTION_SEPARATION_ENHANCED
      )
    );
  public static final DeferredBlock<Block> EXTRACTION_SEPARATOR_ASCENDANT =
    registerBlocks("extraction_separator_ascendant", () ->
      new MultiLineProcessingMachineBlock(
        BlockBehaviour.Properties.of()
          .strength(3.5F, 6.0F)
          .sound(SoundType.METAL),
        () -> ModBlockEntityType.MULTI_LINE_PROCESSING_MACHINE_ENTITY.get(),
        MultiLineMachineKind.EXTRACTION_SEPARATION,
        MachineProfiles.EXTRACTION_SEPARATION_ASCENDANT
      )
    );
  public static final DeferredBlock<Block> EXTRACTION_SEPARATOR_SUPERIOR =
    registerBlocks("extraction_separator_superior", () ->
      new MultiLineProcessingMachineBlock(
        BlockBehaviour.Properties.of()
          .strength(3.5F, 6.0F)
          .sound(SoundType.METAL),
        () -> ModBlockEntityType.MULTI_LINE_PROCESSING_MACHINE_ENTITY.get(),
        MultiLineMachineKind.EXTRACTION_SEPARATION,
        MachineProfiles.EXTRACTION_SEPARATION_SUPERIOR
      )
    );
  public static final DeferredBlock<Block> HEAT_GENERATOR_PRIMITIVE =
    registerBlocks("heat_generator_primitive", () ->
      new HeatGeneratorBlock(
        BlockBehaviour.Properties.of()
          .strength(3.0F, 6.0F)
          .sound(SoundType.METAL)
          .lightLevel(state -> state.getValue(HeatGeneratorBlock.LIT) ? 13 : 0),
        () -> ModBlockEntityType.HEAT_GENERATOR_PRIMITIVE_ENTITY.get(),
        MachineProfiles.HEAT_GENERATOR_PRIMITIVE
      )
    );
  public static final DeferredBlock<Block> HEAT_GENERATOR_ENHANCED =
    registerBlocks("heat_generator_enhanced", () ->
      new HeatGeneratorBlock(
        BlockBehaviour.Properties.of()
          .strength(3.0F, 6.0F)
          .sound(SoundType.METAL)
          .lightLevel(state -> state.getValue(HeatGeneratorBlock.LIT) ? 13 : 0),
        () -> ModBlockEntityType.HEAT_GENERATOR_ENHANCED_ENTITY.get(),
        MachineProfiles.HEAT_GENERATOR_ENHANCED
      )
    );
  public static final DeferredBlock<Block> HEAT_GENERATOR_ASCENDANT =
    registerBlocks("heat_generator_ascendant", () ->
      new HeatGeneratorBlock(
        BlockBehaviour.Properties.of()
          .strength(3.0F, 6.0F)
          .sound(SoundType.METAL)
          .lightLevel(state -> state.getValue(HeatGeneratorBlock.LIT) ? 13 : 0),
        () -> ModBlockEntityType.HEAT_GENERATOR_ASCENDANT_ENTITY.get(),
        MachineProfiles.HEAT_GENERATOR_ASCENDANT
      )
    );
  public static final DeferredBlock<Block> HEAT_GENERATOR_SUPERIOR =
    registerBlocks("heat_generator_superior", () ->
      new HeatGeneratorBlock(
        BlockBehaviour.Properties.of()
          .strength(3.0F, 6.0F)
          .sound(SoundType.METAL)
          .lightLevel(state -> state.getValue(HeatGeneratorBlock.LIT) ? 13 : 0),
        () -> ModBlockEntityType.HEAT_GENERATOR_SUPERIOR_ENTITY.get(),
        MachineProfiles.HEAT_GENERATOR_SUPERIOR
      )
    );
  public static final DeferredBlock<Block> SOLAR_GENERATOR_PRIMITIVE =
    registerBlocks("solar_generator_primitive", () ->
      new SolarGeneratorBlock(
        BlockBehaviour.Properties.of()
          .strength(2.5F, 6.0F)
          .sound(SoundType.METAL),
        () -> ModBlockEntityType.SOLAR_GENERATOR_PRIMITIVE_ENTITY.get(),
        SolarGeneratorTier.PRIMITIVE
      )
    );
  public static final DeferredBlock<Block> GEOMAGNETIC_GENERATOR_PRIMITIVE =
    registerBlocks("geomagnetic_generator_primitive", () ->
      new GeomagneticGeneratorBlock(
        BlockBehaviour.Properties.of()
          .strength(2.5F, 6.0F)
          .sound(SoundType.METAL),
        () -> ModBlockEntityType.GEOMAGNETIC_GENERATOR_PRIMITIVE_ENTITY.get(),
        GeomagneticGeneratorTier.PRIMITIVE
      )
    );
  public static final DeferredBlock<Block> GEOMAGNETIC_GENERATOR_ENHANCED =
    registerBlocks("geomagnetic_generator_enhanced", () ->
      new GeomagneticGeneratorBlock(
        BlockBehaviour.Properties.of()
          .strength(3.0F, 6.0F)
          .sound(SoundType.METAL),
        () -> ModBlockEntityType.GEOMAGNETIC_GENERATOR_ENHANCED_ENTITY.get(),
        GeomagneticGeneratorTier.ENHANCED
      )
    );
  public static final DeferredBlock<Block> GEOMAGNETIC_GENERATOR_ASCENDANT =
    registerBlocks("geomagnetic_generator_ascendant", () ->
      new GeomagneticGeneratorBlock(
        BlockBehaviour.Properties.of()
          .strength(3.5F, 6.0F)
          .sound(SoundType.METAL),
        () -> ModBlockEntityType.GEOMAGNETIC_GENERATOR_ASCENDANT_ENTITY.get(),
        GeomagneticGeneratorTier.ASCENDANT
      )
    );
  public static final DeferredBlock<Block> GEOMAGNETIC_GENERATOR_SUPERIOR =
    registerBlocks("geomagnetic_generator_superior", () ->
      new GeomagneticGeneratorBlock(
        BlockBehaviour.Properties.of()
          .strength(4.0F, 6.0F)
          .sound(SoundType.METAL),
        () -> ModBlockEntityType.GEOMAGNETIC_GENERATOR_SUPERIOR_ENTITY.get(),
        GeomagneticGeneratorTier.SUPERIOR
      )
    );
  public static final DeferredBlock<Block> SOLAR_GENERATOR_ENHANCED =
    registerBlocks("solar_generator_enhanced", () ->
      new SolarGeneratorBlock(
        BlockBehaviour.Properties.of()
          .strength(3.0F, 6.0F)
          .sound(SoundType.METAL),
        () -> ModBlockEntityType.SOLAR_GENERATOR_ENHANCED_ENTITY.get(),
        SolarGeneratorTier.ENHANCED
      )
    );
  public static final DeferredBlock<Block> SOLAR_GENERATOR_ASCENDANT =
    registerBlocks("solar_generator_ascendant", () ->
      new SolarGeneratorBlock(
        BlockBehaviour.Properties.of()
          .strength(3.5F, 6.0F)
          .sound(SoundType.METAL),
        () -> ModBlockEntityType.SOLAR_GENERATOR_ASCENDANT_ENTITY.get(),
        SolarGeneratorTier.ASCENDANT
      )
    );
  public static final DeferredBlock<Block> SOLAR_GENERATOR_SUPERIOR =
    registerBlocks("solar_generator_superior", () ->
      new SolarGeneratorBlock(
        BlockBehaviour.Properties.of()
          .strength(4.0F, 6.0F)
          .sound(SoundType.METAL),
        () -> ModBlockEntityType.SOLAR_GENERATOR_SUPERIOR_ENTITY.get(),
        SolarGeneratorTier.SUPERIOR
      )
    );

  // 转运传递系统 48 个节点方块（3 类型 × 4 角色 × 4 等级）
  private static final Map<
    TransferType,
    Map<TransferNodeRole, Map<MachineTier, DeferredBlock<AbstractTransferNodeBlock>>>
  > TRANSFER_NODES = new EnumMap<>(TransferType.class);
  private static final List<DeferredBlock<AbstractTransferNodeBlock>> ALL_TRANSFER_NODES =
    new ArrayList<>(48);

  static {
    for (TransferType type : TransferType.values()) {
      Map<TransferNodeRole, Map<MachineTier, DeferredBlock<AbstractTransferNodeBlock>>> roleMap =
        new EnumMap<>(TransferNodeRole.class);
      for (TransferNodeRole role : TransferNodeRole.values()) {
        Map<MachineTier, DeferredBlock<AbstractTransferNodeBlock>> tierMap =
          new EnumMap<>(MachineTier.class);
        for (MachineTier tier : MachineTier.values()) {
          TransferNodeProfile profile = TransferProfiles.get(type, role, tier);
          DeferredBlock<AbstractTransferNodeBlock> block =
            role == TransferNodeRole.TERMINAL
              ? registerBlocks(
                  profile.registryPath(),
                  () -> createTransferNodeBlock(profile),
                  (blk, props) ->
                    new TransferTerminalBlockItem(
                      (TransferTerminalBlock) blk,
                      props
                    )
                )
              : registerBlocks(
                  profile.registryPath(),
                  () -> createTransferNodeBlock(profile)
                );
          tierMap.put(tier, block);
          ALL_TRANSFER_NODES.add(block);
        }
        roleMap.put(role, Collections.unmodifiableMap(tierMap));
      }
      TRANSFER_NODES.put(type, Collections.unmodifiableMap(roleMap));
    }
  }

  private static AbstractTransferNodeBlock createTransferNodeBlock(
    TransferNodeProfile profile
  ) {
    BlockBehaviour.Properties props = BlockBehaviour.Properties.of()
      .strength(2.5F, 6.0F)
      .sound(SoundType.METAL)
      .noOcclusion();
    return switch (profile.role()) {
      case TERMINAL -> new TransferTerminalBlock(
        props,
        () -> ModBlockEntityType.TRANSFER_TERMINAL_ENTITY.get(),
        profile
      );
      case RELAY -> new TransferRelayBlock(
        props,
        () -> ModBlockEntityType.TRANSFER_RELAY_ENTITY.get(),
        profile
      );
      case EMITTER -> new TransferEmitterBlock(
        props,
        () -> ModBlockEntityType.TRANSFER_EMITTER_ENTITY.get(),
        profile
      );
      case FORWARDER -> new TransferForwarderBlock(
        props,
        () -> ModBlockEntityType.TRANSFER_FORWARDER_ENTITY.get(),
        profile
      );
    };
  }

  public static final DeferredBlock<Block> ACTIVE_MINER = registerBlocks(
    "active_miner",
    () ->
      new ActiveMinerBlock(
        BlockBehaviour.Properties.of()
          .strength(4.0F, 8.0F)
          .sound(SoundType.METAL)
      )
  );

  public static final DeferredBlock<LiquidBlock> DRAGON_BREATH_BLOCK =
    BLOCK.register("dragon_breath", () ->
      new DragonBreathLiquidBlock(
        ModFluids.DRAGON_BREATH.get(),
        BlockBehaviour.Properties.ofFullCopy(Blocks.WATER)
          .noLootTable()
          .lightLevel(state -> 7)
      )
    );

  public static final DeferredBlock<LiquidBlock> DUSK_BLOCK = BLOCK.register(
    "dusk",
    () ->
      new DuskLiquidBlock(
        ModFluids.DUSK.get(),
        BlockBehaviour.Properties.ofFullCopy(Blocks.WATER)
          .noLootTable()
          .lightLevel(state -> 7)
      )
  );

  public static final DeferredBlock<LiquidBlock> NEUTRINO_BLOCK =
    BLOCK.register("neutrino", () ->
      new LiquidBlock(
        ModFluids.NEUTRINO.get(),
        BlockBehaviour.Properties.ofFullCopy(Blocks.WATER)
          .noLootTable()
          .lightLevel(state -> 7)
      )
    );

  public static final DeferredBlock<LiquidBlock> HIGH_ENERGY_NEUTRINO_FUEL_BLOCK =
    BLOCK.register("high_energy_neutrino_fuel", () ->
      new LiquidBlock(
        ModFluids.HIGH_ENERGY_NEUTRINO_FUEL.get(),
        BlockBehaviour.Properties.ofFullCopy(Blocks.WATER)
          .noLootTable()
          .lightLevel(state -> 12)
      )
    );

  public static final DeferredBlock<ModLayeredCauldronBlock> DUSK_CAULDRON =
    BLOCK.register("dusk_cauldron", () ->
      new ModLayeredCauldronBlock(
        BlockBehaviour.Properties.ofFullCopy(Blocks.CAULDRON).lightLevel(
          state -> 7
        ),
        aestastel.coraconic.common.fluid.ModCauldronInteractions.DUSK,
        DuskLiquidBlock::applyDuskEffects
      )
    );

  public static final DeferredBlock<
    ModLayeredCauldronBlock
  > DRAGON_BREATH_CAULDRON = BLOCK.register("dragon_breath_cauldron", () ->
    new ModLayeredCauldronBlock(
      BlockBehaviour.Properties.ofFullCopy(Blocks.CAULDRON).lightLevel(
        state -> 7
      ),
      aestastel.coraconic.common.fluid.ModCauldronInteractions.DRAGON_BREATH,
      DragonBreathLiquidBlock::applyDragonBreathDamage
    )
  );

  public static final DeferredBlock<Block> ACTIVE_MINER_PART = BLOCK.register(
    "active_miner_part",
    () ->
      new ActiveMinerPartBlock(
        BlockBehaviour.Properties.of()
          .strength(4.0F, 8.0F)
          .sound(SoundType.METAL)
          .noLootTable()
      )
  );

  public static final DeferredBlock<Block> CHUNK_DESTROYER = registerBlocks(
    "chunk_destroyer",
    () ->
      new ChunkDestroyerBlock(
        BlockBehaviour.Properties.of()
          .strength(5.0F, 12.0F)
          .sound(SoundType.METAL)
      )
  );

  public static final DeferredBlock<Block> CHUNK_DESTROYER_PART = BLOCK.register(
    "chunk_destroyer_part",
    () ->
      new ChunkDestroyerPartBlock(
        BlockBehaviour.Properties.of()
          .strength(5.0F, 12.0F)
          .sound(SoundType.METAL)
          .noLootTable()
      )
  );

  // 流体提取泵（12×12×16 立柱式抽液机：抽取正下方 16×16×16 连通流体，水不消耗源方块）
  public static final DeferredBlock<Block> FLUID_EXTRACTION_PUMP =
    registerBlocks("fluid_extraction_pump", () ->
      new FluidExtractionPumpBlock(
        BlockBehaviour.Properties.of()
          .strength(3.5F, 6.0F)
          .sound(SoundType.METAL)
          .noOcclusion()
      )
    );

  // 时间转换器（消耗 FE 向前推进世界时间至任意 0~24000 时刻或跳过一天，支持 6 面能量输入与红石脉冲控制）
  public static final DeferredBlock<Block> TIME_CONVERTER =
    registerBlocks("time_converter", () ->
      new TimeConverterBlock(
        BlockBehaviour.Properties.of()
          .strength(3.5F, 6.0F)
          .sound(SoundType.METAL)
      )
    );

  // 气象转换器（消耗 FE 切换世界天气为晴天/降雨/雷暴，支持储能/能耗升级、6 面能量输入与红石脉冲控制）
  public static final DeferredBlock<Block> WEATHER_CONVERTER =
    registerBlocks("weather_converter", () ->
      new WeatherConverterBlock(
        BlockBehaviour.Properties.of()
          .strength(3.5F, 6.0F)
          .sound(SoundType.METAL)
      )
    );

  // 范围边界方块（由边界升级自动生成：栅栏模型、不含水、玩家秒破、无掉落、黑曜石级防爆）
  public static final DeferredBlock<Block> RANGE_BOUNDARY = BLOCK.register(
    "range_boundary",
    () ->
      new RangeBoundaryBlock(
        BlockBehaviour.Properties.of()
          .strength(0.0F, 1200.0F)
          .sound(SoundType.GLASS)
          .noOcclusion()
          .noLootTable()
      )
  );

  // 虚空提矿机四阶主核（4 个）
  public static final DeferredBlock<Block> VOID_EXTRACTOR_CORE_PRIMITIVE =
    registerBlocks("void_extractor_core_primitive", () ->
      new VoidExtractorCoreBlock(
        VoidExtractorProfile.PRIMITIVE,
        BlockBehaviour.Properties.of().strength(5.0F, 10.0F).sound(SoundType.METAL)
      )
    );
  public static final DeferredBlock<Block> VOID_EXTRACTOR_CORE_ENHANCED =
    registerBlocks("void_extractor_core_enhanced", () ->
      new VoidExtractorCoreBlock(
        VoidExtractorProfile.ENHANCED,
        BlockBehaviour.Properties.of().strength(5.5F, 12.0F).sound(SoundType.METAL)
      )
    );
  public static final DeferredBlock<Block> VOID_EXTRACTOR_CORE_ASCENDANT =
    registerBlocks("void_extractor_core_ascendant", () ->
      new VoidExtractorCoreBlock(
        VoidExtractorProfile.ASCENDANT,
        BlockBehaviour.Properties.of().strength(6.0F, 14.0F).sound(SoundType.METAL)
      )
    );
  public static final DeferredBlock<Block> VOID_EXTRACTOR_CORE_SUPERIOR =
    registerBlocks("void_extractor_core_superior", () ->
      new VoidExtractorCoreBlock(
        VoidExtractorProfile.SUPERIOR,
        BlockBehaviour.Properties.of().strength(7.0F, 16.0F).sound(SoundType.METAL)
      )
    );

  // 虚空提矿机四阶结构框架（4 个）
  public static final DeferredBlock<Block> VOID_EXTRACTOR_FRAME_PRIMITIVE =
    registerBlocks("void_extractor_frame_primitive", () ->
      new VoidExtractorFrameBlock(
        VoidExtractorProfile.PRIMITIVE,
        BlockBehaviour.Properties.of().strength(4.0F, 8.0F).sound(SoundType.METAL)
      )
    );
  public static final DeferredBlock<Block> VOID_EXTRACTOR_FRAME_ENHANCED =
    registerBlocks("void_extractor_frame_enhanced", () ->
      new VoidExtractorFrameBlock(
        VoidExtractorProfile.ENHANCED,
        BlockBehaviour.Properties.of().strength(4.5F, 10.0F).sound(SoundType.METAL)
      )
    );
  public static final DeferredBlock<Block> VOID_EXTRACTOR_FRAME_ASCENDANT =
    registerBlocks("void_extractor_frame_ascendant", () ->
      new VoidExtractorFrameBlock(
        VoidExtractorProfile.ASCENDANT,
        BlockBehaviour.Properties.of().strength(5.0F, 12.0F).sound(SoundType.METAL)
      )
    );
  public static final DeferredBlock<Block> VOID_EXTRACTOR_FRAME_SUPERIOR =
    registerBlocks("void_extractor_frame_superior", () ->
      new VoidExtractorFrameBlock(
        VoidExtractorProfile.SUPERIOR,
        BlockBehaviour.Properties.of().strength(6.0F, 14.0F).sound(SoundType.METAL)
      )
    );

  // 通用多方块结构端口（仓体，供所有多方块机器共用）
  public static final DeferredBlock<Block> MULTIBLOCK_ENERGY_INPUT_PORT =
    registerBlocks("multiblock_energy_input_port", () ->
      new MultiblockPortBlock(
        MultiblockPortType.ENERGY_INPUT,
        BlockBehaviour.Properties.of().strength(4.5F, 10.0F).sound(SoundType.METAL)
      )
    );
  public static final DeferredBlock<Block> MULTIBLOCK_ENERGY_OUTPUT_PORT =
    registerBlocks("multiblock_energy_output_port", () ->
      new MultiblockPortBlock(
        MultiblockPortType.ENERGY_OUTPUT,
        BlockBehaviour.Properties.of().strength(4.5F, 10.0F).sound(SoundType.METAL)
      )
    );
  public static final DeferredBlock<Block> MULTIBLOCK_ITEM_INPUT_PORT =
    registerBlocks("multiblock_item_input_port", () ->
      new MultiblockPortBlock(
        MultiblockPortType.ITEM_INPUT,
        BlockBehaviour.Properties.of().strength(4.5F, 10.0F).sound(SoundType.METAL)
      )
    );
  public static final DeferredBlock<Block> MULTIBLOCK_ITEM_OUTPUT_PORT =
    registerBlocks("multiblock_item_output_port", () ->
      new MultiblockPortBlock(
        MultiblockPortType.ITEM_OUTPUT,
        BlockBehaviour.Properties.of().strength(4.5F, 10.0F).sound(SoundType.METAL)
      )
    );
  public static final DeferredBlock<Block> MULTIBLOCK_FLUID_INPUT_PORT =
    registerBlocks("multiblock_fluid_input_port", () ->
      new MultiblockPortBlock(
        MultiblockPortType.FLUID_INPUT,
        BlockBehaviour.Properties.of().strength(4.5F, 10.0F).sound(SoundType.METAL)
      )
    );
  public static final DeferredBlock<Block> MULTIBLOCK_FLUID_OUTPUT_PORT =
    registerBlocks("multiblock_fluid_output_port", () ->
      new MultiblockPortBlock(
        MultiblockPortType.FLUID_OUTPUT,
        BlockBehaviour.Properties.of().strength(4.5F, 10.0F).sound(SoundType.METAL)
      )
    );
  public static final DeferredBlock<Block> MULTIBLOCK_HIGH_FLUX_ENERGY_PORT =
    registerBlocks("multiblock_high_flux_energy_port", () ->
      new MultiblockPortBlock(
        MultiblockPortType.HIGH_FLUX_ENERGY,
        BlockBehaviour.Properties.of().strength(5.0F, 14.0F).sound(SoundType.METAL)
      )
    );
  public static final DeferredBlock<Block> SINGULARITY_REACTOR_CONTROLLER =
    registerBlocks("singularity_reactor_controller", () ->
      new aestastel.coraconic.common.block.fusion.SingularityReactorControllerBlock(
        BlockBehaviour.Properties.of().strength(6.0F, 18.0F).sound(SoundType.METAL)
      )
    );
  public static final DeferredBlock<Block> MAGNETIC_CONTAINMENT_RING =
    registerBlocks("magnetic_containment_ring", () ->
      new aestastel.coraconic.common.block.fusion.SingularityReactorPartBlock(
        BlockBehaviour.Properties.of().strength(5.5F, 16.0F).sound(SoundType.METAL)
      )
    );
  public static final DeferredBlock<Block> SUPERCONDUCTING_FUSION_COIL =
    registerBlocks("superconducting_fusion_coil", () ->
      new aestastel.coraconic.common.block.fusion.SingularityReactorPartBlock(
        BlockBehaviour.Properties.of().strength(5.5F, 16.0F).sound(SoundType.METAL)
      )
    );
  public static final DeferredBlock<Block> FUSION_PHASE_INJECTOR =
    registerBlocks("fusion_phase_injector", () ->
      new aestastel.coraconic.common.block.fusion.SingularityReactorPartBlock(
        BlockBehaviour.Properties.of().strength(5.5F, 16.0F).sound(SoundType.METAL)
      )
    );
  public static final DeferredBlock<Block> SINGULARITY_FOCAL_PEDESTAL =
    registerBlocks("singularity_focal_pedestal", () ->
      new aestastel.coraconic.common.block.fusion.SingularityReactorPartBlock(
        BlockBehaviour.Properties.of().strength(6.0F, 18.0F).sound(SoundType.METAL)
      )
    );
  public static final DeferredBlock<Block> MULTIBLOCK_BLANK_PORT =
    registerBlocks("multiblock_blank_port", () ->
      new MultiblockBlankPortBlock(
        BlockBehaviour.Properties.of().strength(4.5F, 10.0F).sound(SoundType.METAL)
      )
    );

  // 5×5×5 标准共振热核反应堆 & 高级（5~13³内腔）共振热核反应堆
  public static final DeferredBlock<Block> RESONANCE_REACTOR_CONTROLLER =
    registerBlocks("resonance_reactor_controller", () ->
      new ResonanceReactorControllerBlock(
        ResonanceReactorTier.STANDARD,
        BlockBehaviour.Properties.of()
          .strength(5.5F, 12.0F)
          .sound(SoundType.METAL)
          .requiresCorrectToolForDrops()
          .lightLevel(state ->
            state.getValue(ResonanceReactorControllerBlock.ACTIVE) ? 9 : 0
          )
      )
    );
  public static final DeferredBlock<Block> ADVANCED_RESONANCE_REACTOR_CONTROLLER =
    registerBlocks("advanced_resonance_reactor_controller", () ->
      new ResonanceReactorControllerBlock(
        ResonanceReactorTier.ADVANCED,
        BlockBehaviour.Properties.of()
          .strength(6.5F, 16.0F)
          .sound(SoundType.METAL)
          .requiresCorrectToolForDrops()
          .lightLevel(state ->
            state.getValue(ResonanceReactorControllerBlock.ACTIVE) ? 12 : 0
          )
      )
    );
  public static final DeferredBlock<Block> RESONANCE_REACTOR_CASING =
    registerBlocks("resonance_reactor_casing", () ->
      new ResonanceReactorCasingBlock(
        BlockBehaviour.Properties.of()
          .strength(4.5F, 10.0F)
          .sound(SoundType.METAL)
          .requiresCorrectToolForDrops()
      )
    );
  public static final DeferredBlock<Block> RESONANCE_REACTOR_GLASS =
    registerBlocks("resonance_reactor_glass", () ->
      new ResonanceReactorGlassBlock(
        BlockBehaviour.Properties.of()
          .strength(4.0F, 8.0F)
          .sound(SoundType.GLASS)
          .requiresCorrectToolForDrops()
          .noOcclusion()
          .isViewBlocking((state, getter, pos) -> false)
          .isSuffocating((state, getter, pos) -> false)
      )
    );
  public static final DeferredBlock<Block> REACTOR_FUEL_ROD =
    registerBlocks("reactor_fuel_rod", () ->
      new ReactorFuelRodBlock(
        BlockBehaviour.Properties.of()
          .strength(4.0F, 8.0F)
          .sound(SoundType.METAL)
          .requiresCorrectToolForDrops()
          .noOcclusion()
          .lightLevel(state ->
            state.getValue(ReactorFuelRodBlock.LIT) ? 12 : 0
          )
      )
    );
  public static final DeferredBlock<Block> REACTOR_CONTROL_ROD =
    registerBlocks("reactor_control_rod", () ->
      new ReactorControlRodBlock(
        BlockBehaviour.Properties.of()
          .strength(4.5F, 10.0F)
          .sound(SoundType.METAL)
          .requiresCorrectToolForDrops()
      )
    );

  // 套件系统安装器（单一等级）
  public static final DeferredBlock<Block> SYSTEM_INSTALLER = registerBlocks(
    "system_installer",
    () ->
      new SystemInstallerBlock(
        BlockBehaviour.Properties.of()
          .strength(4.0F, 9.0F)
          .sound(SoundType.METAL)
          .requiresCorrectToolForDrops()
      )
  );

  // 虚空提矿机通用功能模块（5 个，不分级）
  public static final DeferredBlock<Block> VOID_EXTRACTOR_SPEED_MODULE =
    registerBlocks("void_extractor_speed_module", () ->
      new VoidExtractorModuleBlock(
        VoidExtractorModuleType.SPEED,
        BlockBehaviour.Properties.of().strength(4.5F, 10.0F).sound(SoundType.METAL)
      )
    );
  public static final DeferredBlock<Block> VOID_EXTRACTOR_EFFICIENCY_MODULE =
    registerBlocks("void_extractor_efficiency_module", () ->
      new VoidExtractorModuleBlock(
        VoidExtractorModuleType.EFFICIENCY,
        BlockBehaviour.Properties.of().strength(4.5F, 10.0F).sound(SoundType.METAL)
      )
    );
  public static final DeferredBlock<Block> VOID_EXTRACTOR_FORTUNE_MODULE =
    registerBlocks("void_extractor_fortune_module", () ->
      new VoidExtractorModuleBlock(
        VoidExtractorModuleType.FORTUNE,
        BlockBehaviour.Properties.of().strength(4.5F, 10.0F).sound(SoundType.METAL)
      )
    );
  public static final DeferredBlock<Block> VOID_EXTRACTOR_PRECISION_MODULE =
    registerBlocks("void_extractor_precision_module", () ->
      new VoidExtractorModuleBlock(
        VoidExtractorModuleType.PRECISION,
        BlockBehaviour.Properties.of().strength(4.5F, 10.0F).sound(SoundType.METAL)
      )
    );
  public static final DeferredBlock<Block> VOID_EXTRACTOR_BUFFER_MODULE =
    registerBlocks("void_extractor_buffer_module", () ->
      new VoidExtractorModuleBlock(
        VoidExtractorModuleType.BUFFER,
        BlockBehaviour.Properties.of().strength(4.5F, 10.0F).sound(SoundType.METAL)
      )
    );

  /** {@return 指定类型、角色与等级的转运传递节点方块} */
  public static DeferredBlock<AbstractTransferNodeBlock> getTransferNode(
    TransferType type,
    TransferNodeRole role,
    MachineTier tier
  ) {
    return TRANSFER_NODES.get(type).get(role).get(tier);
  }

  /** {@return 全部 48 个转运传递节点方块} */
  public static Collection<DeferredBlock<AbstractTransferNodeBlock>> allTransferNodes() {
    return Collections.unmodifiableList(ALL_TRANSFER_NODES);
  }

  /** {@return 指定角色的所有 12 个转运传递节点方块} */
  public static Block[] getTransferNodeBlocksByRole(TransferNodeRole role) {
    return ALL_TRANSFER_NODES.stream()
      .map(DeferredBlock::get)
      .filter(block -> block.role() == role)
      .toArray(Block[]::new);
  }

  /**
   * 将方块延迟注册器挂到模组事件总线。
   *
   * <p>必须在模组构造期间调用。{@link #BLOCK} 在声明阶段只记录待注册方块，
   * 调用 {@link DeferredRegister#register(IEventBus)} 之后才会在方块注册事件
   * 阶段把每个条目写入游戏注册表；遗漏此调用会导致所有方块及其 BlockItem
   * 都不存在。
   *
   * <p>Attaches the deferred block register to the mod event bus. Must be called
   * during mod construction; otherwise no block entry will be registered.
   *
   * @param eventBus 模组专用事件总线，通常由主模组类传入
   */
  public static void register(IEventBus eventBus) {
    BLOCK.register(eventBus);
  }

  /**
   * 为指定方块创建并注册同名的 {@link BlockItem}。
   *
   * <p>Minecraft 中方块本体与“方块物品”是两个独立概念：方块负责世界中的
   * 放置状态、碰撞和渲染，{@link BlockItem} 负责背包中的物品形态、右键放置
   * 行为以及创造模式物品栏展示。如果只注册方块而不注册 BlockItem，方块虽然
   * 能通过命令或世界生成出现，却无法被正常拾取、合成或放入物品栏。
   *
   * <p>本方法刻意复用方块自身的注册名作为物品注册名，使方块 ID 与物品 ID
   * 完全一致（例如 {@code coraconic:tin_block}）。这样做有三个好处：
   * <ul>
   *   <li>数据生成器可以用同一个名称同时定位方块模型与物品模型；</li>
   *   <li>配方、标签和战利品表无需维护两套命名映射；</li>
   *   <li>玩家与调试命令看到的方块 ID、物品 ID 保持一致，降低理解成本。</li>
   * </ul>
   *
   * <p>注意：本方法只负责注册物品形态，不会把方块加入创造模式物品栏。
   * 创造栏内容由 {@code ModCreativeModeTabs} 统一控制，避免注册逻辑与展示
   * 逻辑相互耦合。
   *
   * <p>Creates and registers the matching {@link BlockItem} for the given block.
   * The item intentionally reuses the block's registration name so both IDs stay
   * identical, which keeps models, recipes, tags, and loot tables predictable.
   * This method does not add the item to any creative tab.
   *
   * @param name 方块与物品共用的注册路径，不包含命名空间
   * @param block 已经注册的方块延迟持有者；物品通过它延迟取得方块实例
   * @param <T> 具体的方块类型，允许为未来的自定义方块保留类型信息
   */
  public static <T extends Block> void registerBlockItems(
    String name,
    DeferredBlock<T> block
  ) {
    ModItems.ITEMS.register(name, () ->
      new BlockItem(block.get(), new Item.Properties())
    );
  }

  /**
   * 注册一个方块，并同步注册它的 BlockItem，最后返回方块的延迟持有者。
   *
   * <p>这是本类所有方块条目的统一入口。调用方只需提供注册名和一个
   * {@link Supplier}，无需重复编写“注册方块”和“注册方块物品”两步操作，
   * 从而避免漏注册 BlockItem 之类的低级错误。
   *
   * <p>参数 {@code block} 使用 {@link Supplier} 而不是直接传入 {@link Block}
   * 实例，是为了配合延迟注册：方块对象要等到注册阶段才由工厂创建，确保
   * 创建时游戏注册表和资源系统已经处于可用状态。{@link #registerBlockItems}
   * 也会延迟调用 {@code block.get()}，因此不会在声明阶段提前实例化方块。
   *
   * <p>执行顺序很重要：先调用 {@link DeferredRegister#register} 取得
   * {@link DeferredBlock}，再把该持有者交给 {@link #registerBlockItems}。
   * 这样 BlockItem 拿到的是同一个延迟持有者，双方最终指向同一个方块实例。
   *
   * <p>Registers a block, registers its matching BlockItem, and returns the
   * deferred block holder. The supplier keeps block construction deferred until
   * the registration phase, and the BlockItem is created from the same deferred
   * holder to guarantee both entries refer to the same block instance.
   *
   * @param name 方块与 BlockItem 共用的注册路径，不包含命名空间
   * @param block 方块工厂；仅在注册阶段被调用一次
   * @param <T> 具体的方块类型
   * @return 可用于后续引用、数据生成或物品栏注册的方块延迟持有者
   */
  private static <T extends Block> DeferredBlock<T> registerBlocks(
    String name,
    Supplier<T> block
  ) {
    DeferredBlock<T> blocks = BLOCK.register(name, block);
    registerBlockItems(name, blocks);
    return blocks;
  }

  /**
   * 注册方块并使用自定义物品工厂创建对应的 {@link BlockItem}。
   *
   * <p>普通方块使用默认的 {@link BlockItem}；需要额外行为（例如 tooltip）
   * 的方块可以通过本重载传入自定义物品类。
   *
   * <p>Registers a block and creates its {@link BlockItem} through a custom item
   * factory, allowing specialised items such as tooltip-aware block items.
   *
   * @param name 方块与物品共用的注册路径 / shared registration path
   * @param block 方块工厂 / block factory
   * @param itemFactory 物品工厂，接收方块与物品属性 / block item factory
   * @param <T> 具体的方块类型 / concrete block type
   * @return 方块延迟持有者 / deferred block holder
   */
  private static <T extends Block> DeferredBlock<T> registerBlocks(
    String name,
    Supplier<T> block,
    BiFunction<T, Item.Properties, ? extends BlockItem> itemFactory
  ) {
    DeferredBlock<T> blocks = BLOCK.register(name, block);
    ModItems.ITEMS.register(name, () ->
      itemFactory.apply(blocks.get(), new Item.Properties())
    );
    return blocks;
  }
}
