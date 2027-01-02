/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.item;

import aestastel.coraconic.CoraconicTech;
import aestastel.coraconic.common.compat.MekanismCompat;
import aestastel.coraconic.common.fluid.ModFluids;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Items;
import aestastel.coraconic.common.block.ModBlocks;
import aestastel.coraconic.common.item.suite.AntiAdaptationModuleItem;
import aestastel.coraconic.common.item.suite.UniformMiningModuleItem;
import aestastel.coraconic.common.item.suite.AttackSpeedBoostModuleItem;
import aestastel.coraconic.common.item.suite.DamageBoostModuleItem;
import aestastel.coraconic.common.item.suite.DamageMultiplierModuleItem;
import aestastel.coraconic.common.item.suite.DamageReflectionModuleItem;
import aestastel.coraconic.common.item.suite.DurabilityModuleItem;
import aestastel.coraconic.common.item.suite.EffectFilterModuleItem;
import aestastel.coraconic.common.item.suite.FortuneLootingModuleItem;
import aestastel.coraconic.common.item.suite.HealthBoostModuleItem;
import aestastel.coraconic.common.item.suite.KnockbackResistanceModuleItem;
import aestastel.coraconic.common.item.suite.SweepingBoostModuleItem;
import aestastel.coraconic.common.item.suite.MiningSpeedModuleItem;
import aestastel.coraconic.common.item.suite.ReachExtensionModuleItem;
import aestastel.coraconic.common.item.suite.SilkTouchModuleItem;
import aestastel.coraconic.common.item.suite.SuiteCoreKitItem;
import aestastel.coraconic.common.machine.MachineTier;
import aestastel.coraconic.common.machine.upgrade.MachineUpgradeType;
import aestastel.coraconic.common.suite.SuiteMaterialTier;
import aestastel.coraconic.common.suite.augment.AttackSpeedBoostAugment;
import aestastel.coraconic.common.suite.augment.DamageBoostAugment;
import aestastel.coraconic.common.suite.augment.DamageMultiplierAugment;
import aestastel.coraconic.common.suite.augment.DamageReflectionAugment;
import aestastel.coraconic.common.suite.augment.DurabilityAugment;
import aestastel.coraconic.common.suite.augment.EffectFilterAugment;
import aestastel.coraconic.common.suite.augment.FortuneLootingAugment;
import aestastel.coraconic.common.suite.augment.HealthBoostAugment;
import aestastel.coraconic.common.suite.augment.KnockbackResistanceAugment;
import aestastel.coraconic.common.suite.augment.SweepingBoostAugment;
import aestastel.coraconic.common.suite.augment.MiningSpeedAugment;
import aestastel.coraconic.common.suite.augment.ReachExtensionAugment;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.SwordItem;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 物品注册器：集中声明本模组的所有普通物品。
 *
 * <p>本类只负责“注册”，不负责配方、模型、标签或本地化；这些资源分别由
 * 数据生成器与语言文件维护。所有物品都通过 {@link #ITEMS} 延迟注册，
 * 从而避免在类加载阶段过早访问尚未初始化的游戏注册表。
 *
 * <p>Item registry: declares all regular items for this mod. This class only
 * handles registration; recipes, models, tags, and translations are maintained
 * by data generators and language files.
 */
public class ModItems {

  /**
   * 物品延迟注册器。
   *
   * <p>{@link DeferredRegister.Items} 是 NeoForge 为物品注册提供的专用包装：
   * 构造时只记录模组 ID，真正的注册动作要等到 {@link #register(IEventBus)}
   * 把该注册器挂到模组事件总线之后才发生。因此可以安全地在静态字段中声明
   * 物品，而不会触发注册表过早访问。
   *
   * <p>{@code DeferredRegister.createItems(CoraconicTech.MODID)} 会把所有条目的
   * 命名空间固定为 {@code coraconic}；后续调用
   * {@code ITEMS.register("name", ...)} 时只需提供路径，最终 ID 为
   * {@code coraconic:name}。
   *
   * <p>Deferred item register. It records entries immediately but performs the
   * real registration only after being attached to the mod event bus through
   * {@link #register(IEventBus)}. The namespace is fixed to {@code coraconic},
   * so each entry only needs its path.
   */
  public static final DeferredRegister.Items ITEMS =
    DeferredRegister.createItems(CoraconicTech.MODID);

  public static final DeferredItem<Item> HCV2 = ITEMS.register("hcv2", () ->
    new Item(new Item.Properties().food(ModFood.HCV2))
  );
  public static final DeferredItem<Item> TIN_INGOT = ITEMS.register(
    "tin_ingot",
    () -> new Item(new Item.Properties())
  );
  public static final DeferredItem<Item> LEAD_INGOT = ITEMS.register(
    "lead_ingot",
    () -> new Item(new Item.Properties())
  );
  public static final DeferredItem<Item> SILVER_INGOT = ITEMS.register(
    "silver_ingot",
    () -> new Item(new Item.Properties())
  );
  public static final DeferredItem<Item> STEEL_INGOT = ITEMS.register(
    "steel_ingot",
    () -> new Item(new Item.Properties())
  );
  public static final DeferredItem<Item> BRONZE_INGOT = ITEMS.register(
    "bronze_ingot",
    () -> new Item(new Item.Properties())
  );
  public static final DeferredItem<Item> COMMONMETAL_CORE = ITEMS.register(
    "commonmetal_core",
    () -> new Item(new Item.Properties())
  );
  public static final DeferredItem<Item> CORACONIC_METAL_INGOT = ITEMS.register(
    "coraconic_metal_ingot",
    () -> new Item(new Item.Properties())
  );
  public static final DeferredItem<Item> AVIRACONIC_METAL_INGOT =
    ITEMS.register("aviraconic_metal_ingot", () ->
      new Item(new Item.Properties())
    );
  public static final DeferredItem<Item> EMBERACONIC_METAL_INGOT =
    ITEMS.register("emberaconic_metal_ingot", () ->
      new Item(new Item.Properties().fireResistant())
    );
  public static final DeferredItem<Item> ASTRACONIC_METAL_INGOT =
    ITEMS.register("astraconic_metal_ingot", () ->
      new Item(new Item.Properties().fireResistant())
    );
  public static final DeferredItem<Item> ROSE_GOLD_INGOT = ITEMS.register(
    "rose_gold_ingot",
    () -> new Item(new Item.Properties())
  );
  public static final DeferredItem<Item> AMBER_GOLD_INGOT = ITEMS.register(
    "amber_gold_ingot",
    () -> new Item(new Item.Properties())
  );
  public static final DeferredItem<Item> TIN_NUGGET = ITEMS.register(
    "tin_nugget",
    () -> new Item(new Item.Properties())
  );
  public static final DeferredItem<Item> LEAD_NUGGET = ITEMS.register(
    "lead_nugget",
    () -> new Item(new Item.Properties())
  );
  public static final DeferredItem<Item> SILVER_NUGGET = ITEMS.register(
    "silver_nugget",
    () -> new Item(new Item.Properties())
  );
  public static final DeferredItem<Item> STEEL_NUGGET = ITEMS.register(
    "steel_nugget",
    () -> new Item(new Item.Properties())
  );
  public static final DeferredItem<Item> BRONZE_NUGGET = ITEMS.register(
    "bronze_nugget",
    () -> new Item(new Item.Properties())
  );
  public static final DeferredItem<Item> CORACONIC_NUGGET = ITEMS.register(
    "coraconic_nugget",
    () -> new Item(new Item.Properties())
  );
  public static final DeferredItem<Item> AVIRACONIC_NUGGET = ITEMS.register(
    "aviraconic_nugget",
    () -> new Item(new Item.Properties())
  );
  public static final DeferredItem<Item> EMBERACONIC_METAL_NUGGET =
    ITEMS.register("emberaconic_metal_nugget", () ->
      new Item(new Item.Properties().fireResistant())
    );
  public static final DeferredItem<Item> ASTRACONIC_METAL_NUGGET =
    ITEMS.register("astraconic_metal_nugget", () ->
      new Item(new Item.Properties().fireResistant())
    );
  public static final DeferredItem<Item> ROSE_GOLD_NUGGET = ITEMS.register(
    "rose_gold_nugget",
    () -> new Item(new Item.Properties())
  );
  public static final DeferredItem<Item> AMBER_GOLD_NUGGET = ITEMS.register(
    "amber_gold_nugget",
    () -> new Item(new Item.Properties())
  );
  public static final DeferredItem<Item> TIN_DUST = ITEMS.register(
    "tin_dust",
    () -> new Item(new Item.Properties())
  );
  public static final DeferredItem<Item> LEAD_DUST = ITEMS.register(
    "lead_dust",
    () -> new Item(new Item.Properties())
  );
  public static final DeferredItem<Item> SILVER_DUST = ITEMS.register(
    "silver_dust",
    () -> new Item(new Item.Properties())
  );
  public static final DeferredItem<Item> IRON_DUST = ITEMS.register(
    "iron_dust",
    () -> new Item(new Item.Properties())
  );
  public static final DeferredItem<Item> COPPER_DUST = ITEMS.register(
    "copper_dust",
    () -> new Item(new Item.Properties())
  );
  public static final DeferredItem<Item> GOLD_DUST = ITEMS.register(
    "gold_dust",
    () -> new Item(new Item.Properties())
  );
  public static final DeferredItem<Item> AMBER_GOLD_DUST = ITEMS.register(
    "amber_gold_dust",
    () -> new Item(new Item.Properties())
  );
  public static final DeferredItem<Item> ROSE_GOLD_DUST = ITEMS.register(
    "rose_gold_dust",
    () -> new Item(new Item.Properties())
  );
  public static final DeferredItem<Item> STEEL_DUST = ITEMS.register(
    "steel_dust",
    () -> new Item(new Item.Properties())
  );
  public static final DeferredItem<Item> BRONZE_DUST = ITEMS.register(
    "bronze_dust",
    () -> new Item(new Item.Properties())
  );
  public static final DeferredItem<Item> CORACONIC_METAL_DUST = ITEMS.register(
    "coraconic_metal_dust",
    () -> new Item(new Item.Properties())
  );
  public static final DeferredItem<Item> AVIRACONIC_METAL_DUST = ITEMS.register(
    "aviraconic_metal_dust",
    () -> new Item(new Item.Properties())
  );
  public static final DeferredItem<Item> EMBERACONIC_METAL_DUST =
    ITEMS.register("emberaconic_metal_dust", () ->
      new Item(new Item.Properties().fireResistant())
    );
  public static final DeferredItem<Item> QUARTZ_DUST = ITEMS.register(
    "quartz_dust",
    () -> new Item(new Item.Properties())
  );
  public static final DeferredItem<Item> ENRICHED_GOLD_ORE = ITEMS.register(
    "enriched_gold_ore",
    () -> new Item(new Item.Properties())
  );
  public static final DeferredItem<Item> ENRICHED_IRON_ORE = ITEMS.register(
    "enriched_iron_ore",
    () -> new Item(new Item.Properties())
  );
  public static final DeferredItem<Item> ENRICHED_COPPER_ORE = ITEMS.register(
    "enriched_copper_ore",
    () -> new Item(new Item.Properties())
  );
  public static final DeferredItem<Item> ENRICHED_TIN_ORE = ITEMS.register(
    "enriched_tin_ore",
    () -> new Item(new Item.Properties())
  );
  public static final DeferredItem<Item> ENRICHED_LEAD_ORE = ITEMS.register(
    "enriched_lead_ore",
    () -> new Item(new Item.Properties())
  );
  public static final DeferredItem<Item> ENRICHED_SILVER_ORE = ITEMS.register(
    "enriched_silver_ore",
    () -> new Item(new Item.Properties())
  );

  // 通用机械（Mekanism）软适配物品：仅在检测到 mekanism 已加载时注册至事件总线。
  public static final DeferredRegister.Items MEKANISM_ITEMS =
    DeferredRegister.createItems(CoraconicTech.MODID);
  public static final DeferredItem<Item> ENRICHED_OSMIUM_ORE =
    MEKANISM_ITEMS.register("enriched_osmium_ore", () ->
      new Item(new Item.Properties())
    );
  public static final DeferredItem<Item> ENRICHED_URANIUM_ORE =
    MEKANISM_ITEMS.register("enriched_uranium_ore", () ->
      new Item(new Item.Properties())
    );
  public static final DeferredItem<Item> CORACONIC_CORE = ITEMS.register(
    "coraconic_core",
    () -> new Item(new Item.Properties())
  );
  public static final DeferredItem<Item> AVIRACONIC_CORE = ITEMS.register(
    "aviraconic_core",
    () -> new Item(new Item.Properties())
  );
  public static final DeferredItem<Item> EMBERACONIC_CORE = ITEMS.register(
    "emberaconic_core",
    () -> new Item(new Item.Properties().fireResistant())
  );
  public static final DeferredItem<Item> ASTRACONIC_CORE = ITEMS.register(
    "astraconic_core",
    () -> new Item(new Item.Properties().fireResistant())
  );
  public static final DeferredItem<Item> RAW_TIN = ITEMS.register(
    "raw_tin",
    () -> new Item(new Item.Properties())
  );
  public static final DeferredItem<Item> RAW_LEAD = ITEMS.register(
    "raw_lead",
    () -> new Item(new Item.Properties())
  );
  public static final DeferredItem<Item> RAW_SILVER = ITEMS.register(
    "raw_silver",
    () -> new Item(new Item.Properties())
  );
  public static final DeferredItem<Item> CORACONIC_ELEMENT = ITEMS.register(
    "coraconic_element",
    () -> new Item(new Item.Properties())
  );
  public static final DeferredItem<Item> AVIRACONIC_ELEMENT = ITEMS.register(
    "aviraconic_element",
    () -> new Item(new Item.Properties())
  );
  public static final DeferredItem<Item> EMBERACONIC_ELEMENT = ITEMS.register(
    "emberaconic_element",
    () -> new Item(new Item.Properties().fireResistant())
  );
  public static final DeferredItem<Item> ASTRACONIC_ELEMENT = ITEMS.register(
    "astraconic_element",
    () -> new Item(new Item.Properties().fireResistant())
  );
  public static final DeferredItem<Item> CORACONIC_DIAMOND_STRUCTURED_CRYSTAL =
    ITEMS.register("coraconic_diamond-structured_crystal", () ->
      new Item(new Item.Properties())
    );
  public static final DeferredItem<Item> AVIRACONIC_DIAMOND_STRUCTURED_CRYSTAL =
    ITEMS.register("aviraconic_diamond-structured_crystal", () ->
      new Item(new Item.Properties())
    );
  public static final DeferredItem<Item> EMBERACONIC_DIAMOND_STRUCTURED_CRYSTAL =
    ITEMS.register("emberaconic_diamond-structured_crystal", () ->
      new Item(new Item.Properties().fireResistant())
    );
  public static final DeferredItem<Item> ASTRACONIC_DIAMOND_STRUCTURED_CRYSTAL =
    ITEMS.register("astraconic_diamond-structured_crystal", () ->
      new Item(new Item.Properties().fireResistant())
    );
  public static final DeferredItem<Item> TIN_SWORD = ITEMS.register(
    "tin_sword",
    () ->
      new SwordItem(
        ModToolTiers.TIN,
        new Item.Properties().attributes(
          SwordItem.createAttributes(ModToolTiers.TIN, 0.5F, 2.0F)
        )
      )
  );
  public static final DeferredItem<Item> TIN_PICKAXE = ITEMS.register(
    "tin_pickaxe",
    () ->
      new PickaxeItem(
        ModToolTiers.TIN,
        new Item.Properties().attributes(
          DiggerItem.createAttributes(ModToolTiers.TIN, 1.0F, 1.0F)
        )
      )
  );
  public static final DeferredItem<Item> TIN_AXE = ITEMS.register(
    "tin_axe",
    () ->
      new AxeItem(
        ModToolTiers.TIN,
        new Item.Properties().attributes(
          AxeItem.createAttributes(ModToolTiers.TIN, 1.0F, 1.0F)
        )
      )
  );
  public static final DeferredItem<Item> TIN_SHOVEL = ITEMS.register(
    "tin_shovel",
    () ->
      new ShovelItem(
        ModToolTiers.TIN,
        new Item.Properties().attributes(
          ShovelItem.createAttributes(ModToolTiers.TIN, 1.0F, 1.0F)
        )
      )
  );
  public static final DeferredItem<Item> TIN_HOE = ITEMS.register(
    "tin_hoe",
    () ->
      new HoeItem(
        ModToolTiers.TIN,
        new Item.Properties().attributes(
          HoeItem.createAttributes(ModToolTiers.TIN, 1.0F, 1.0F)
        )
      )
  );
  public static final DeferredItem<Item> LEAD_SWORD = ITEMS.register(
    "lead_sword",
    () ->
      new SwordItem(
        ModToolTiers.LEAD,
        new Item.Properties().attributes(
          SwordItem.createAttributes(ModToolTiers.LEAD, 1, 1.0F)
        )
      )
  );
  public static final DeferredItem<Item> LEAD_PICKAXE = ITEMS.register(
    "lead_pickaxe",
    () ->
      new PickaxeItem(
        ModToolTiers.LEAD,
        new Item.Properties().attributes(
          DiggerItem.createAttributes(ModToolTiers.LEAD, 1.0F, 1.0F)
        )
      )
  );
  public static final DeferredItem<Item> LEAD_AXE = ITEMS.register(
    "lead_axe",
    () ->
      new AxeItem(
        ModToolTiers.LEAD,
        new Item.Properties().attributes(
          AxeItem.createAttributes(ModToolTiers.LEAD, 1.0F, 1.0F)
        )
      )
  );
  public static final DeferredItem<Item> LEAD_SHOVEL = ITEMS.register(
    "lead_shovel",
    () ->
      new ShovelItem(
        ModToolTiers.LEAD,
        new Item.Properties().attributes(
          ShovelItem.createAttributes(ModToolTiers.LEAD, 1.0F, 1.0F)
        )
      )
  );
  public static final DeferredItem<Item> LEAD_HOE = ITEMS.register(
    "lead_hoe",
    () ->
      new HoeItem(
        ModToolTiers.LEAD,
        new Item.Properties().attributes(
          HoeItem.createAttributes(ModToolTiers.LEAD, 1.0F, 1.0F)
        )
      )
  );
  public static final DeferredItem<Item> CORACONIC_SWORD = ITEMS.register(
    "coraconic_sword",
    () ->
      new SwordItem(
        ModToolTiers.CORACONICBASIC,
        new Item.Properties().attributes(
          SwordItem.createAttributes(ModToolTiers.CORACONICBASIC, 3, -2.1F)
        )
      )
  );
  public static final DeferredItem<Item> CORACONIC_PICKAXE = ITEMS.register(
    "coraconic_pickaxe",
    () ->
      new PickaxeItem(
        ModToolTiers.CORACONICBASIC,
        new Item.Properties().attributes(
          DiggerItem.createAttributes(ModToolTiers.CORACONICBASIC, 1.0F, -2.5F)
        )
      )
  );
  public static final DeferredItem<Item> CORACONIC_AXE = ITEMS.register(
    "coraconic_axe",
    () ->
      new AxeItem(
        ModToolTiers.CORACONICBASIC,
        new Item.Properties().attributes(
          AxeItem.createAttributes(ModToolTiers.CORACONICBASIC, 4.5F, -2.9F)
        )
      )
  );
  public static final DeferredItem<Item> CORACONIC_SHOVEL = ITEMS.register(
    "coraconic_shovel",
    () ->
      new ShovelItem(
        ModToolTiers.CORACONICBASIC,
        new Item.Properties().attributes(
          ShovelItem.createAttributes(ModToolTiers.CORACONICBASIC, 1.5F, -2.7F)
        )
      )
  );
  public static final DeferredItem<Item> CORACONIC_HOE = ITEMS.register(
    "coraconic_hoe",
    () ->
      new HoeItem(
        ModToolTiers.CORACONICBASIC,
        new Item.Properties().attributes(
          HoeItem.createAttributes(ModToolTiers.CORACONICBASIC, 0.5F, -2.7F)
        )
      )
  );
  public static final DeferredItem<Item> AVIRACONIC_SWORD = ITEMS.register(
    "aviraconic_sword",
    () ->
      new SwordItem(
        ModToolTiers.AVIRACONICBASIC,
        new Item.Properties().attributes(
          SwordItem.createAttributes(ModToolTiers.AVIRACONICBASIC, 3, -2.0F)
        )
      )
  );
  public static final DeferredItem<Item> AVIRACONIC_PICKAXE = ITEMS.register(
    "aviraconic_pickaxe",
    () ->
      new PickaxeItem(
        ModToolTiers.AVIRACONICBASIC,
        new Item.Properties().attributes(
          DiggerItem.createAttributes(ModToolTiers.AVIRACONICBASIC, 1.0F, -2.4F)
        )
      )
  );
  public static final DeferredItem<Item> AVIRACONIC_AXE = ITEMS.register(
    "aviraconic_axe",
    () ->
      new AxeItem(
        ModToolTiers.AVIRACONICBASIC,
        new Item.Properties().attributes(
          AxeItem.createAttributes(ModToolTiers.AVIRACONICBASIC, 5.0F, -2.8F)
        )
      )
  );
  public static final DeferredItem<Item> AVIRACONIC_SHOVEL = ITEMS.register(
    "aviraconic_shovel",
    () ->
      new ShovelItem(
        ModToolTiers.AVIRACONICBASIC,
        new Item.Properties().attributes(
          ShovelItem.createAttributes(ModToolTiers.AVIRACONICBASIC, 1.5F, -2.6F)
        )
      )
  );
  public static final DeferredItem<Item> AVIRACONIC_HOE = ITEMS.register(
    "aviraconic_hoe",
    () ->
      new HoeItem(
        ModToolTiers.AVIRACONICBASIC,
        new Item.Properties().attributes(
          HoeItem.createAttributes(ModToolTiers.AVIRACONICBASIC, -0.5F, -1.6F)
        )
      )
  );

  public static final DeferredItem<Item> EFFECT_AMPLIFICATION_CORE =
    ITEMS.register("effect_amplification_core", () ->
      new Item(new Item.Properties())
    );
  public static final DeferredItem<Item> SPATIAL_SCALING_CORE = ITEMS.register(
    "spatial_scaling_core",
    () -> new Item(new Item.Properties())
  );
  public static final DeferredItem<Item> PHASE_SYNCHRONIZATION_CORE =
    ITEMS.register("phase_synchronization_core", () ->
      new Item(new Item.Properties())
    );
  public static final DeferredItem<Item> MASS_ENERGY_COMPENSATION_CORE =
    ITEMS.register("mass_energy_compensation_core", () ->
      new Item(new Item.Properties())
    );
  public static final DeferredItem<Item> CENTRAL_COMPUTATION_CORE =
    ITEMS.register("central_computation_core", () ->
      new Item(new Item.Properties())
    );
  public static final DeferredItem<Item> CONFIGURANCE_HANDLE = ITEMS.register(
    "configurance_handle",
    () -> new ConfiguranceHandleItem(new Item.Properties().stacksTo(1))
  );
  public static final DeferredItem<Item> TRANSFER_LINKER = ITEMS.register(
    "transfer_linker",
    () -> new TransferLinkerItem(new Item.Properties().stacksTo(1))
  );
  public static final DeferredItem<Item> WIRELESS_TRANSCEIVER = ITEMS.register(
    "wireless_transceiver",
    () -> new Item(new Item.Properties())
  );
  public static final DeferredItem<Item> FREQUENCY_RESONATOR = ITEMS.register(
    "frequency_resonator",
    () -> new Item(new Item.Properties())
  );

  public static final DeferredItem<Item> SILICON = ITEMS.register(
    "silicon",
    () -> new Item(new Item.Properties())
  );

  public static final DeferredItem<Item> WAFER = ITEMS.register("wafer", () ->
    new Item(new Item.Properties())
  );

  public static final DeferredItem<Item> CLEAR_WAFER = ITEMS.register(
    "clear_wafer",
    () -> new Item(new Item.Properties())
  );

  public static final DeferredItem<Item> ENERGY_CENTER_CHIP_PRIMITIVE =
    ITEMS.register("energy_center_chip_primitive", () ->
      new Item(new Item.Properties())
    );
  public static final DeferredItem<Item> ENERGY_CENTER_CHIP_ENHANCED =
    ITEMS.register("energy_center_chip_enhanced", () ->
      new Item(new Item.Properties())
    );
  public static final DeferredItem<Item> ENERGY_CENTER_CHIP_ASCENDANT =
    ITEMS.register("energy_center_chip_ascendant", () ->
      new Item(new Item.Properties())
    );
  public static final DeferredItem<Item> ENERGY_CENTER_CHIP_SUPERIOR =
    ITEMS.register("energy_center_chip_superior", () ->
      new Item(new Item.Properties())
    );
  public static final DeferredItem<Item> ENERGY_CENTER_CHIP_BEYOND =
    ITEMS.register("energy_center_chip_beyond", () ->
      new Item(new Item.Properties().fireResistant())
    );

  public static final DeferredItem<Item> PRIMITIVE_COMPUTATION_CIRCUIT =
    ITEMS.register("primitive_computation_circuit", () ->
      new Item(new Item.Properties())
    );
  public static final DeferredItem<Item> ENHANCED_COMPUTATION_CIRCUIT =
    ITEMS.register("enhanced_computation_circuit", () ->
      new Item(new Item.Properties())
    );
  public static final DeferredItem<Item> ASCENDANT_COMPUTATION_CIRCUIT =
    ITEMS.register("ascendant_computation_circuit", () ->
      new Item(new Item.Properties())
    );
  public static final DeferredItem<Item> SUPERIOR_COMPUTATION_CIRCUIT =
    ITEMS.register("superior_computation_circuit", () ->
      new Item(new Item.Properties())
    );
  public static final DeferredItem<Item> BEYOND_COMPUTATION_CIRCUIT =
    ITEMS.register("beyond_computation_circuit", () ->
      new Item(new Item.Properties().fireResistant())
    );
  public static final DeferredItem<Item> PLUME_OF_DUSK = ITEMS.register(
    "plume_of_dusk",
    () ->
      new Item(
        new Item.Properties()
          .fireResistant()
          .rarity(net.minecraft.world.item.Rarity.RARE)
      )
  );
  public static final DeferredItem<EnergyStorageUnitCreativeItem> ENERGY_STORAGE_UNIT_CREATIVE_EMPTY =
    ITEMS.register("energy_storage_unit_creative_empty", () ->
      new EnergyStorageUnitCreativeItem(
        ModBlocks.ENERGY_STORAGE_UNIT_CREATIVE.get(),
        new Item.Properties(),
        false
      )
    );
  public static final DeferredItem<EnergyStorageUnitCreativeItem> ENERGY_STORAGE_UNIT_CREATIVE_FULL =
    ITEMS.register("energy_storage_unit_creative_full", () ->
      new EnergyStorageUnitCreativeItem(
        ModBlocks.ENERGY_STORAGE_UNIT_CREATIVE.get(),
        new Item.Properties(),
        true
      )
    );
  public static final DeferredItem<FluidStorageUnitCreativeItem> FLUID_STORAGE_UNIT_CREATIVE =
    ITEMS.register("fluid_storage_unit_creative", () ->
      new FluidStorageUnitCreativeItem(
        ModBlocks.FLUID_STORAGE_UNIT_CREATIVE.get(),
        new Item.Properties()
      )
    );
  public static final DeferredItem<MachineUpgradeItem> SPEED_UPGRADE_PLUGIN =
    ITEMS.register("speed_upgrade_plugin", () ->
      new MachineUpgradeItem(
        MachineUpgradeType.SPEED,
        new Item.Properties().stacksTo(8)
      )
    );
  public static final DeferredItem<MachineUpgradeItem> ENERGY_STORAGE_UPGRADE_PLUGIN =
    ITEMS.register("energy_storage_upgrade_plugin", () ->
      new MachineUpgradeItem(
        MachineUpgradeType.ENERGY_STORAGE,
        new Item.Properties().stacksTo(8)
      )
    );
  public static final DeferredItem<MachineUpgradeItem> ENERGY_CONSUMPTION_UPGRADE_PLUGIN =
    ITEMS.register("energy_consumption_upgrade_plugin", () ->
      new MachineUpgradeItem(
        MachineUpgradeType.ENERGY_CONSUMPTION,
        new Item.Properties().stacksTo(8)
      )
    );
  public static final DeferredItem<MachineUpgradeItem> BATCH_UPGRADE_PLUGIN =
    ITEMS.register("batch_upgrade_plugin", () ->
      new MachineUpgradeItem(
        MachineUpgradeType.BATCH,
        new Item.Properties().stacksTo(8)
      )
    );
  public static final DeferredItem<MachineUpgradeItem> BACKFILL_UPGRADE_PLUGIN =
    ITEMS.register("backfill_upgrade_plugin", () ->
      new MachineUpgradeItem(
        MachineUpgradeType.BACKFILL,
        new Item.Properties().stacksTo(8)
      )
    );
  public static final DeferredItem<MachineUpgradeItem> SOLIDIFICATION_UPGRADE_PLUGIN =
    ITEMS.register("solidification_upgrade_plugin", () ->
      new MachineUpgradeItem(
        MachineUpgradeType.SOLIDIFICATION,
        new Item.Properties().stacksTo(8)
      )
    );
  public static final DeferredItem<MachineUpgradeItem> BOUNDARY_UPGRADE_PLUGIN =
    ITEMS.register("boundary_upgrade_plugin", () ->
      new MachineUpgradeItem(
        MachineUpgradeType.BOUNDARY,
        new Item.Properties().stacksTo(8)
      )
    );
  public static final DeferredItem<MachineUpgradeItem> DEWATERING_UPGRADE_PLUGIN =
    ITEMS.register("dewatering_upgrade_plugin", () ->
      new MachineUpgradeItem(
        MachineUpgradeType.DEWATERING,
        new Item.Properties().stacksTo(8)
      )
    );
  public static final DeferredItem<MachineUpgradeItem> CAPACITY_UPGRADE_PLUGIN =
    ITEMS.register("capacity_upgrade_plugin", () ->
      new MachineUpgradeItem(
        MachineUpgradeType.CAPACITY,
        new Item.Properties().stacksTo(8)
      )
    );
  public static final DeferredItem<Item> DRAGON_BREATH_BUCKET = ITEMS.register(
    "dragon_breath_bucket",
    () ->
      new BucketItem(
        ModFluids.DRAGON_BREATH.get(),
        new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)
      )
  );
  public static final DeferredItem<Item> DUSK_BUCKET = ITEMS.register(
    "dusk_bucket",
    () ->
      new BucketItem(
        ModFluids.DUSK.get(),
        new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)
      )
  );
  public static final DeferredItem<Item> NEUTRINO_BUCKET = ITEMS.register(
    "neutrino_bucket",
    () ->
      new BucketItem(
        ModFluids.NEUTRINO.get(),
        new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)
      )
  );
  public static final DeferredItem<Item> HIGH_ENERGY_NEUTRINO_FUEL_BUCKET =
    ITEMS.register("high_energy_neutrino_fuel_bucket", () ->
      new BucketItem(
        ModFluids.HIGH_ENERGY_NEUTRINO_FUEL.get(),
        new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)
      )
    );
  public static final DeferredItem<Item> DUSK_BOTTLE = ITEMS.register(
    "dusk_bottle",
    () ->
      new DuskBottleItem(
        new Item.Properties().craftRemainder(Items.GLASS_BOTTLE).stacksTo(16)
      )
  );
  public static final DeferredItem<Item> HIGH_ENERGY_MATTER_CLUSTER =
    ITEMS.register("high_energy_matter_cluster", () ->
      new Item(
        new Item.Properties()
          .fireResistant()
          .rarity(net.minecraft.world.item.Rarity.RARE)
      )
    );
  public static final DeferredItem<Item> NEUTRINO_AEROGEL = ITEMS.register(
    "neutrino_aerogel",
    () ->
      new Item(
        new Item.Properties()
          .fireResistant()
          .rarity(net.minecraft.world.item.Rarity.EPIC)
      )
  );
  public static final DeferredItem<Item> HIGH_ENERGY_NEUTRINO_CLUSTER =
    ITEMS.register("high_energy_neutrino_cluster", () ->
      new Item(
        new Item.Properties()
          .fireResistant()
          .rarity(net.minecraft.world.item.Rarity.EPIC)
      )
    );
  public static final DeferredItem<Item> DRAGON_BREATH_CRYSTAL = ITEMS.register(
    "dragon_breath_crystal",
    () -> new Item(new Item.Properties())
  );
  public static final DeferredItem<RevivalMintItem> REVIVAL_MINT =
    ITEMS.register("revival_mint", () ->
      new RevivalMintItem(
        new Item.Properties()
          .food(RevivalMintItem.FOOD_PROPERTIES)
          .rarity(net.minecraft.world.item.Rarity.EPIC)
      )
    );
  // 共振热核反应堆燃料棒（活跃 / 乏燃料棒：核龙 / 腾龙 / 烬龙三阶）
  public static final DeferredItem<ReactorFuelRodItem> CORACONIC_RESONANCE_FUEL_ROD =
    ITEMS.register("coraconic_resonance_fuel_rod", () ->
      new ReactorFuelRodItem(
        false,
        12_000L,
        24_000,
        12.0D,
        () -> ModItems.DEPLETED_CORACONIC_FUEL_ROD.get(),
        new Item.Properties()
      )
    );
  public static final DeferredItem<ReactorFuelRodItem> DEPLETED_CORACONIC_FUEL_ROD =
    ITEMS.register("depleted_coraconic_fuel_rod", () ->
      new ReactorFuelRodItem(
        true,
        0L,
        0,
        0.0D,
        new Item.Properties()
      )
    );
  public static final DeferredItem<ReactorFuelRodItem> AVIRACONIC_RESONANCE_FUEL_ROD =
    ITEMS.register("aviraconic_resonance_fuel_rod", () ->
      new ReactorFuelRodItem(
        false,
        35_000L,
        36_000,
        20.0D,
        () -> ModItems.DEPLETED_AVIRACONIC_FUEL_ROD.get(),
        new Item.Properties()
      )
    );
  public static final DeferredItem<ReactorFuelRodItem> DEPLETED_AVIRACONIC_FUEL_ROD =
    ITEMS.register("depleted_aviraconic_fuel_rod", () ->
      new ReactorFuelRodItem(
        true,
        0L,
        0,
        0.0D,
        new Item.Properties()
      )
    );
  public static final DeferredItem<ReactorFuelRodItem> EMBERACONIC_RESONANCE_FUEL_ROD =
    ITEMS.register("emberaconic_resonance_fuel_rod", () ->
      new ReactorFuelRodItem(
        false,
        80_000L,
        48_000,
        32.0D,
        () -> ModItems.DEPLETED_EMBERACONIC_FUEL_ROD.get(),
        new Item.Properties().fireResistant()
      )
    );
  public static final DeferredItem<ReactorFuelRodItem> DEPLETED_EMBERACONIC_FUEL_ROD =
    ITEMS.register("depleted_emberaconic_fuel_rod", () ->
      new ReactorFuelRodItem(
        true,
        0L,
        0,
        0.0D,
        new Item.Properties().fireResistant()
      )
    );
  // 主动采矿机配方链中间组件（共振钻探头 / 地质扫描阵列）
  public static final DeferredItem<Item> RESONANCE_DRILL_HEAD = ITEMS.register(
    "resonance_drill_head",
    () -> new Item(new Item.Properties())
  );
  public static final DeferredItem<Item> GEOLOGICAL_SCANNER_ARRAY =
    ITEMS.register("geological_scanner_array", () ->
      new Item(new Item.Properties())
    );
  public static final DeferredItem<InstallationRodItem> INSTALLATION_ROD =
    ITEMS.register("installation_rod", () ->
      new InstallationRodItem(new Item.Properties().stacksTo(1))
    );
  // 强化 / 跃升 / 卓越器械安装套件（Shift+右键原地升阶 7 类四阶加工机器）
  public static final DeferredItem<MachineInstallerKitItem> ENHANCED_MACHINE_INSTALLER_KIT =
    ITEMS.register("enhanced_machine_installer_kit", () ->
      new MachineInstallerKitItem(
        MachineTier.PRIMITIVE,
        MachineTier.ENHANCED,
        new Item.Properties()
      )
    );
  public static final DeferredItem<MachineInstallerKitItem> ASCENDANT_MACHINE_INSTALLER_KIT =
    ITEMS.register("ascendant_machine_installer_kit", () ->
      new MachineInstallerKitItem(
        MachineTier.ENHANCED,
        MachineTier.ASCENDANT,
        new Item.Properties()
      )
    );
  public static final DeferredItem<MachineInstallerKitItem> SUPERIOR_MACHINE_INSTALLER_KIT =
    ITEMS.register("superior_machine_installer_kit", () ->
      new MachineInstallerKitItem(
        MachineTier.ASCENDANT,
        MachineTier.SUPERIOR,
        new Item.Properties().fireResistant()
      )
    );

  // 套件系统中间组件（套件框架 / 空白增强基板 / 共振模块耦合器）
  public static final DeferredItem<Item> SUITE_CHASSIS_FRAME = ITEMS.register(
    "suite_chassis_frame",
    () -> new Item(new Item.Properties())
  );
  public static final DeferredItem<Item> BLANK_SUITE_MODULE = ITEMS.register(
    "blank_suite_module",
    () -> new Item(new Item.Properties())
  );
  public static final DeferredItem<Item> RESONANCE_MODULE_COUPLER =
    ITEMS.register("resonance_module_coupler", () ->
      new Item(new Item.Properties())
    );

  // 套件主系统安装套件（核龙 / 腾龙 / 烬龙）
  public static final DeferredItem<SuiteCoreKitItem> CORACONIC_SUITE_KIT =
    ITEMS.register("coraconic_suite_kit", () ->
      new SuiteCoreKitItem(SuiteMaterialTier.CORACONIC, new Item.Properties())
    );
  public static final DeferredItem<SuiteCoreKitItem> AVIRACONIC_SUITE_KIT =
    ITEMS.register("aviraconic_suite_kit", () ->
      new SuiteCoreKitItem(SuiteMaterialTier.AVIRACONIC, new Item.Properties())
    );
  public static final DeferredItem<SuiteCoreKitItem> EMBERACONIC_SUITE_KIT =
    ITEMS.register("emberaconic_suite_kit", () ->
      new SuiteCoreKitItem(
        SuiteMaterialTier.EMBERACONIC,
        new Item.Properties().fireResistant()
      )
    );
  public static final DeferredItem<SuiteCoreKitItem> ASTRACONIC_SUITE_KIT =
    ITEMS.register("astraconic_suite_kit", () ->
      new SuiteCoreKitItem(
        SuiteMaterialTier.ASTRACONIC,
        new Item.Properties().fireResistant()
      )
    );

  // 套件增强模块：伤害提升模块 一/二/三型
  public static final DeferredItem<DamageBoostModuleItem> DAMAGE_BOOST_MODULE_1 =
    ITEMS.register("damage_boost_module_1", () ->
      new DamageBoostModuleItem(DamageBoostAugment.MK1, new Item.Properties())
    );
  public static final DeferredItem<DamageBoostModuleItem> DAMAGE_BOOST_MODULE_2 =
    ITEMS.register("damage_boost_module_2", () ->
      new DamageBoostModuleItem(DamageBoostAugment.MK2, new Item.Properties())
    );
  public static final DeferredItem<DamageBoostModuleItem> DAMAGE_BOOST_MODULE_3 =
    ITEMS.register("damage_boost_module_3", () ->
      new DamageBoostModuleItem(
        DamageBoostAugment.MK3,
        new Item.Properties().fireResistant()
      )
    );
  public static final DeferredItem<DamageBoostModuleItem> DAMAGE_BOOST_MODULE_4 =
    ITEMS.register("damage_boost_module_4", () ->
      new DamageBoostModuleItem(
        DamageBoostAugment.MK4,
        new Item.Properties().fireResistant()
      )
    );

  // 套件增强模块：伤害倍增模块 一/二/三型
  public static final DeferredItem<DamageMultiplierModuleItem> DAMAGE_MULTIPLIER_MODULE_1 =
    ITEMS.register("damage_multiplier_module_1", () ->
      new DamageMultiplierModuleItem(
        DamageMultiplierAugment.MK1,
        new Item.Properties()
      )
    );
  public static final DeferredItem<DamageMultiplierModuleItem> DAMAGE_MULTIPLIER_MODULE_2 =
    ITEMS.register("damage_multiplier_module_2", () ->
      new DamageMultiplierModuleItem(
        DamageMultiplierAugment.MK2,
        new Item.Properties()
      )
    );
  public static final DeferredItem<DamageMultiplierModuleItem> DAMAGE_MULTIPLIER_MODULE_3 =
    ITEMS.register("damage_multiplier_module_3", () ->
      new DamageMultiplierModuleItem(
        DamageMultiplierAugment.MK3,
        new Item.Properties().fireResistant()
      )
    );
  public static final DeferredItem<DamageMultiplierModuleItem> DAMAGE_MULTIPLIER_MODULE_4 =
    ITEMS.register("damage_multiplier_module_4", () ->
      new DamageMultiplierModuleItem(
        DamageMultiplierAugment.MK4,
        new Item.Properties().fireResistant()
      )
    );

  // 套件增强模块：挖掘加速模块 一/二/三型
  public static final DeferredItem<MiningSpeedModuleItem> MINING_SPEED_MODULE_1 =
    ITEMS.register("mining_speed_module_1", () ->
      new MiningSpeedModuleItem(MiningSpeedAugment.MK1, new Item.Properties())
    );
  public static final DeferredItem<MiningSpeedModuleItem> MINING_SPEED_MODULE_2 =
    ITEMS.register("mining_speed_module_2", () ->
      new MiningSpeedModuleItem(MiningSpeedAugment.MK2, new Item.Properties())
    );
  public static final DeferredItem<MiningSpeedModuleItem> MINING_SPEED_MODULE_3 =
    ITEMS.register("mining_speed_module_3", () ->
      new MiningSpeedModuleItem(
        MiningSpeedAugment.MK3,
        new Item.Properties().fireResistant()
      )
    );

  // 套件增强模块：攻击速度提升模块 一/二/三型
  public static final DeferredItem<AttackSpeedBoostModuleItem> ATTACK_SPEED_BOOST_MODULE_1 =
    ITEMS.register("attack_speed_boost_module_1", () ->
      new AttackSpeedBoostModuleItem(
        AttackSpeedBoostAugment.MK1,
        new Item.Properties()
      )
    );
  public static final DeferredItem<AttackSpeedBoostModuleItem> ATTACK_SPEED_BOOST_MODULE_2 =
    ITEMS.register("attack_speed_boost_module_2", () ->
      new AttackSpeedBoostModuleItem(
        AttackSpeedBoostAugment.MK2,
        new Item.Properties()
      )
    );
  public static final DeferredItem<AttackSpeedBoostModuleItem> ATTACK_SPEED_BOOST_MODULE_3 =
    ITEMS.register("attack_speed_boost_module_3", () ->
      new AttackSpeedBoostModuleItem(
        AttackSpeedBoostAugment.MK3,
        new Item.Properties().fireResistant()
      )
    );

  // 套件增强模块：时运抢夺模块 一/二/三型
  public static final DeferredItem<FortuneLootingModuleItem> FORTUNE_LOOTING_MODULE_1 =
    ITEMS.register("fortune_looting_module_1", () ->
      new FortuneLootingModuleItem(
        FortuneLootingAugment.MK1,
        new Item.Properties()
      )
    );
  public static final DeferredItem<FortuneLootingModuleItem> FORTUNE_LOOTING_MODULE_2 =
    ITEMS.register("fortune_looting_module_2", () ->
      new FortuneLootingModuleItem(
        FortuneLootingAugment.MK2,
        new Item.Properties()
      )
    );
  public static final DeferredItem<FortuneLootingModuleItem> FORTUNE_LOOTING_MODULE_3 =
    ITEMS.register("fortune_looting_module_3", () ->
      new FortuneLootingModuleItem(
        FortuneLootingAugment.MK3,
        new Item.Properties().fireResistant()
      )
    );
  public static final DeferredItem<FortuneLootingModuleItem> FORTUNE_LOOTING_MODULE_4 =
    ITEMS.register("fortune_looting_module_4", () ->
      new FortuneLootingModuleItem(
        FortuneLootingAugment.MK4,
        new Item.Properties().fireResistant()
      )
    );

  // 套件增强模块：伤害反射模块 一/二/三型（护甲专属）
  public static final DeferredItem<DamageReflectionModuleItem> DAMAGE_REFLECTION_MODULE_1 =
    ITEMS.register("damage_reflection_module_1", () ->
      new DamageReflectionModuleItem(
        DamageReflectionAugment.MK1,
        new Item.Properties()
      )
    );
  public static final DeferredItem<DamageReflectionModuleItem> DAMAGE_REFLECTION_MODULE_2 =
    ITEMS.register("damage_reflection_module_2", () ->
      new DamageReflectionModuleItem(
        DamageReflectionAugment.MK2,
        new Item.Properties()
      )
    );
  public static final DeferredItem<DamageReflectionModuleItem> DAMAGE_REFLECTION_MODULE_3 =
    ITEMS.register("damage_reflection_module_3", () ->
      new DamageReflectionModuleItem(
        DamageReflectionAugment.MK3,
        new Item.Properties().fireResistant()
      )
    );

  // 套件增强模块：效果过滤模块 一/二/三型（护甲专属，单槽上限 1 个）
  public static final DeferredItem<EffectFilterModuleItem> EFFECT_FILTER_MODULE_1 =
    ITEMS.register("effect_filter_module_1", () ->
      new EffectFilterModuleItem(EffectFilterAugment.MK1, new Item.Properties())
    );
  public static final DeferredItem<EffectFilterModuleItem> EFFECT_FILTER_MODULE_2 =
    ITEMS.register("effect_filter_module_2", () ->
      new EffectFilterModuleItem(EffectFilterAugment.MK2, new Item.Properties())
    );
  public static final DeferredItem<EffectFilterModuleItem> EFFECT_FILTER_MODULE_3 =
    ITEMS.register("effect_filter_module_3", () ->
      new EffectFilterModuleItem(
        EffectFilterAugment.MK3,
        new Item.Properties().fireResistant()
      )
    );

  // 套件增强模块：耐久模块 一/二/三型（全装备通用，单槽上限 8 个）
  public static final DeferredItem<DurabilityModuleItem> DURABILITY_MODULE_1 =
    ITEMS.register("durability_module_1", () ->
      new DurabilityModuleItem(DurabilityAugment.MK1, new Item.Properties())
    );
  public static final DeferredItem<DurabilityModuleItem> DURABILITY_MODULE_2 =
    ITEMS.register("durability_module_2", () ->
      new DurabilityModuleItem(DurabilityAugment.MK2, new Item.Properties())
    );
  public static final DeferredItem<DurabilityModuleItem> DURABILITY_MODULE_3 =
    ITEMS.register("durability_module_3", () ->
      new DurabilityModuleItem(
        DurabilityAugment.MK3,
        new Item.Properties().fireResistant()
      )
    );
  public static final DeferredItem<DurabilityModuleItem> DURABILITY_MODULE_4 =
    ITEMS.register("durability_module_4", () ->
      new DurabilityModuleItem(
        DurabilityAugment.MK4,
        new Item.Properties().fireResistant()
      )
    );

  // 套件增强模块：生命提升模块 一/二/三型（护甲专属，单槽上限 10 个）
  public static final DeferredItem<HealthBoostModuleItem> HEALTH_BOOST_MODULE_1 =
    ITEMS.register("health_boost_module_1", () ->
      new HealthBoostModuleItem(HealthBoostAugment.MK1, new Item.Properties())
    );
  public static final DeferredItem<HealthBoostModuleItem> HEALTH_BOOST_MODULE_2 =
    ITEMS.register("health_boost_module_2", () ->
      new HealthBoostModuleItem(HealthBoostAugment.MK2, new Item.Properties())
    );
  public static final DeferredItem<HealthBoostModuleItem> HEALTH_BOOST_MODULE_3 =
    ITEMS.register("health_boost_module_3", () ->
      new HealthBoostModuleItem(
        HealthBoostAugment.MK3,
        new Item.Properties().fireResistant()
      )
    );
  public static final DeferredItem<HealthBoostModuleItem> HEALTH_BOOST_MODULE_4 =
    ITEMS.register("health_boost_module_4", () ->
      new HealthBoostModuleItem(
        HealthBoostAugment.MK4,
        new Item.Properties().fireResistant()
      )
    );

  // 套件增强模块：触及距离模块 一/二/三型（武器/工具专属，单槽上限 4 个）
  public static final DeferredItem<ReachExtensionModuleItem> REACH_EXTENSION_MODULE_1 =
    ITEMS.register("reach_extension_module_1", () ->
      new ReachExtensionModuleItem(
        ReachExtensionAugment.MK1,
        new Item.Properties()
      )
    );
  public static final DeferredItem<ReachExtensionModuleItem> REACH_EXTENSION_MODULE_2 =
    ITEMS.register("reach_extension_module_2", () ->
      new ReachExtensionModuleItem(
        ReachExtensionAugment.MK2,
        new Item.Properties()
      )
    );
  public static final DeferredItem<ReachExtensionModuleItem> REACH_EXTENSION_MODULE_3 =
    ITEMS.register("reach_extension_module_3", () ->
      new ReachExtensionModuleItem(
        ReachExtensionAugment.MK3,
        new Item.Properties().fireResistant()
      )
    );
  public static final DeferredItem<ReachExtensionModuleItem> REACH_EXTENSION_MODULE_4 =
    ITEMS.register("reach_extension_module_4", () ->
      new ReachExtensionModuleItem(
        ReachExtensionAugment.MK4,
        new Item.Properties().fireResistant()
      )
    );

  // 套件增强模块：击退抗性模块 一/二/三型（仅护腿，单槽上限 8 个）
  public static final DeferredItem<KnockbackResistanceModuleItem> KNOCKBACK_RESISTANCE_MODULE_1 =
    ITEMS.register("knockback_resistance_module_1", () ->
      new KnockbackResistanceModuleItem(
        KnockbackResistanceAugment.MK1,
        new Item.Properties()
      )
    );
  public static final DeferredItem<KnockbackResistanceModuleItem> KNOCKBACK_RESISTANCE_MODULE_2 =
    ITEMS.register("knockback_resistance_module_2", () ->
      new KnockbackResistanceModuleItem(
        KnockbackResistanceAugment.MK2,
        new Item.Properties()
      )
    );
  public static final DeferredItem<KnockbackResistanceModuleItem> KNOCKBACK_RESISTANCE_MODULE_3 =
    ITEMS.register("knockback_resistance_module_3", () ->
      new KnockbackResistanceModuleItem(
        KnockbackResistanceAugment.MK3,
        new Item.Properties().fireResistant()
      )
    );

  // 套件增强模块：横扫增强模块 一/二/三型（武器与工具通用，单槽上限 8 个）
  public static final DeferredItem<SweepingBoostModuleItem> SWEEPING_BOOST_MODULE_1 =
    ITEMS.register("sweeping_boost_module_1", () ->
      new SweepingBoostModuleItem(
        SweepingBoostAugment.MK1,
        new Item.Properties()
      )
    );
  public static final DeferredItem<SweepingBoostModuleItem> SWEEPING_BOOST_MODULE_2 =
    ITEMS.register("sweeping_boost_module_2", () ->
      new SweepingBoostModuleItem(
        SweepingBoostAugment.MK2,
        new Item.Properties()
      )
    );
  public static final DeferredItem<SweepingBoostModuleItem> SWEEPING_BOOST_MODULE_3 =
    ITEMS.register("sweeping_boost_module_3", () ->
      new SweepingBoostModuleItem(
        SweepingBoostAugment.MK3,
        new Item.Properties().fireResistant()
      )
    );

  // 套件增强模块：精准采集模块（单类别，武器/工具专属，单槽上限 1 个）
  public static final DeferredItem<SilkTouchModuleItem> SILK_TOUCH_MODULE =
    ITEMS.register("silk_touch_module", () ->
      new SilkTouchModuleItem(new Item.Properties())
    );

  // 套件增强模块：反适应模块（单类别，武器/工具专属，单槽上限 1 个，烬龙级核心）
  public static final DeferredItem<AntiAdaptationModuleItem> ANTI_ADAPTATION_MODULE =
    ITEMS.register("anti_adaptation_module", () ->
      new AntiAdaptationModuleItem(new Item.Properties().fireResistant())
    );

  // 套件增强模块：统速挖掘模块（单类别，武器/工具专属，单槽上限 8 个，烬龙级核心）
  public static final DeferredItem<UniformMiningModuleItem> UNIFORM_MINING_MODULE =
    ITEMS.register("uniform_mining_module", () ->
      new UniformMiningModuleItem(new Item.Properties().fireResistant())
    );

  /**
   * 将物品延迟注册器挂到模组事件总线。
   *
   * <p>必须在模组构造期间调用。{@link #ITEMS} 本身只保存待注册条目，调用
   * {@link DeferredRegister#register(IEventBus)} 后，注册器才会在对应的注册
   * 事件阶段把每个条目写入游戏注册表；若遗漏这一步，所有物品都不会存在，
   * 运行时会表现为物品缺失、模型或配方找不到。
   *
   * <p>Attaches the deferred item register to the mod event bus. Must be called
   * during mod construction; otherwise none of the deferred entries will be
   * written into the game registries.
   *
   * @param eventBus 模组专用事件总线，通常由主模组类传入
   */
  public static void register(IEventBus eventBus) {
    ITEMS.register(eventBus);
    if (MekanismCompat.isLoaded()) {
      MEKANISM_ITEMS.register(eventBus);
    }
  }
}
