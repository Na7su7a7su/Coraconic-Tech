/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.menu;

import aestastel.coraconic.CoraconicTech;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 菜单类型注册器：把 {@link ItemStorageUnitMenu} 绑定到游戏注册表。
 *
 * <p>三个存储等级共用同一个菜单类型，容量由打开界面时发送的附加数据决定。
 * 使用 {@link IMenuTypeExtension#create} 创建带附加数据的菜单类型，使服务端
 * 可以把方块坐标与总槽位数发送给客户端。
 *
 * <p>Menu type registry. All storage tiers share one menu type; the capacity is
 * sent as extra data when the GUI opens.
 */
public class ModMenuType {

  public static final DeferredRegister<MenuType<?>> MENU_TYPES =
    DeferredRegister.create(Registries.MENU, CoraconicTech.MODID);

  public static final DeferredHolder<
    MenuType<?>,
    MenuType<ItemStorageUnitMenu>
  > ITEM_STORAGE_UNIT = MENU_TYPES.register(
    "item_storage_unit",
    () -> IMenuTypeExtension.create(ItemStorageUnitMenu::fromNetwork)
  );

  public static final DeferredHolder<
    MenuType<?>,
    MenuType<CabinetItemStorageUnitMenu>
  > CABINET_ITEM_STORAGE_UNIT = MENU_TYPES.register(
    "cabinet_item_storage_unit",
    () -> IMenuTypeExtension.create(CabinetItemStorageUnitMenu::fromNetwork)
  );

  public static final DeferredHolder<
    MenuType<?>,
    MenuType<EnergyStorageUnitMenu>
  > ENERGY_STORAGE_UNIT = MENU_TYPES.register(
    "energy_storage_unit",
    () -> IMenuTypeExtension.create(EnergyStorageUnitMenu::fromNetwork)
  );

  public static final DeferredHolder<
    MenuType<?>,
    MenuType<FluidStorageUnitMenu>
  > FLUID_STORAGE_UNIT = MENU_TYPES.register(
    "fluid_storage_unit",
    () -> IMenuTypeExtension.create(FluidStorageUnitMenu::fromNetwork)
  );

  public static final DeferredHolder<
    MenuType<?>,
    MenuType<SolarGeneratorMenu>
  > SOLAR_GENERATOR = MENU_TYPES.register(
    "solar_generator",
    () -> IMenuTypeExtension.create(SolarGeneratorMenu::fromNetwork)
  );

  public static final DeferredHolder<
    MenuType<?>,
    MenuType<GeomagneticGeneratorMenu>
  > GEOMAGNETIC_GENERATOR = MENU_TYPES.register(
    "geomagnetic_generator",
    () ->
      IMenuTypeExtension.create(GeomagneticGeneratorMenu::fromNetwork)
  );

  public static final DeferredHolder<
    MenuType<?>,
    MenuType<AlloyingMachineEnhancedMenu>
  > ALLOYING_MACHINE = MENU_TYPES.register(
    "alloying_furnace",
    () -> IMenuTypeExtension.create(AlloyingMachineEnhancedMenu::fromNetwork)
  );

  public static final DeferredHolder<
    MenuType<?>,
    MenuType<AlloyingMachineAscendantMenu>
  > ALLOYING_MACHINE_ASCENDANT = MENU_TYPES.register(
    "alloying_furnace_ascendant",
    () -> IMenuTypeExtension.create(AlloyingMachineAscendantMenu::fromNetwork)
  );

  public static final DeferredHolder<
    MenuType<?>,
    MenuType<AlloyingMachineAscendantMenu>
  > ALLOYING_MACHINE_SUPERIOR = MENU_TYPES.register(
    "alloying_furnace_superior",
    () ->
      IMenuTypeExtension.create(
        AlloyingMachineAscendantMenu::fromNetworkSuperior
      )
  );

  public static final DeferredHolder<
    MenuType<?>,
    MenuType<HeatGeneratorMenu>
  > HEAT_GENERATOR = MENU_TYPES.register(
    "heat_generator",
    () -> IMenuTypeExtension.create(HeatGeneratorMenu::fromNetwork)
  );

  public static final DeferredHolder<
    MenuType<?>,
    MenuType<SmeltingMetallurgyMachineMenu>
  > SMELTING_METALLURGY_MACHINE = MENU_TYPES.register(
    "smelting_metallurgy_furnace",
    () ->
      IMenuTypeExtension.create(
        SmeltingMetallurgyMachineMenu::fromNetwork
      )
  );

  public static final DeferredHolder<
    MenuType<?>,
    MenuType<ResonanceCrystallizingMachineMenu>
  > RESONANCE_CRYSTALLIZING_MACHINE = MENU_TYPES.register(
    "resonance_crystallizing_machine",
    () ->
      IMenuTypeExtension.create(
        ResonanceCrystallizingMachineMenu::fromNetwork
      )
  );

  public static final DeferredHolder<
    MenuType<?>,
    MenuType<InstrumentAssemblingMachineMenu>
  > INSTRUMENT_ASSEMBLING_MACHINE = MENU_TYPES.register(
    "instrument_assembling_machine",
    () ->
      IMenuTypeExtension.create(
        InstrumentAssemblingMachineMenu::fromNetwork
      )
  );

  public static final DeferredHolder<
    MenuType<?>,
    MenuType<ElementTransmutationMachineMenu>
  > ELEMENT_TRANSMUTATION_MACHINE = MENU_TYPES.register(
    "element_transmutation_machine",
    () ->
      IMenuTypeExtension.create(
        ElementTransmutationMachineMenu::fromNetwork
      )
  );

  public static final DeferredHolder<
    MenuType<?>,
    MenuType<FluidCrystallizingMachineMenu>
  > FLUID_CRYSTALLIZING_MACHINE = MENU_TYPES.register(
    "fluid_crystallizing_machine",
    () ->
      IMenuTypeExtension.create(
        FluidCrystallizingMachineMenu::fromNetwork
      )
  );

  public static final DeferredHolder<
    MenuType<?>,
    MenuType<SolidLiquefierMenu>
  > SOLID_LIQUEFIER = MENU_TYPES.register(
    "solid_liquefier",
    () -> IMenuTypeExtension.create(SolidLiquefierMenu::fromNetwork)
  );

  public static final DeferredHolder<
    MenuType<?>,
    MenuType<NeutrinoCapturerMenu>
  > NEUTRINO_CAPTURER = MENU_TYPES.register(
    "neutrino_capturer",
    () -> IMenuTypeExtension.create(NeutrinoCapturerMenu::fromNetwork)
  );

  public static final DeferredHolder<
    MenuType<?>,
    MenuType<CircuitEtchingMachineMenu>
  > CIRCUIT_ETCHING_MACHINE = MENU_TYPES.register(
    "circuit_etching_machine",
    () ->
      IMenuTypeExtension.create(
        CircuitEtchingMachineMenu::fromNetwork
      )
  );

  public static final DeferredHolder<
    MenuType<?>,
    MenuType<CrushingMachineMenu>
  > CRUSHING_MACHINE = MENU_TYPES.register(
    "crushing_machine",
    () ->
      IMenuTypeExtension.create(
        CrushingMachineMenu::fromNetwork
      )
  );

  public static final DeferredHolder<
    MenuType<?>,
    MenuType<ExtractionSeparatorMenu>
  > EXTRACTION_SEPARATOR = MENU_TYPES.register(
    "extraction_separator",
    () ->
      IMenuTypeExtension.create(
        ExtractionSeparatorMenu::fromNetwork
      )
  );

  public static final DeferredHolder<
    MenuType<?>,
    MenuType<MultiLineProcessingMachineMenu>
  > MULTI_LINE_PROCESSING_MACHINE = MENU_TYPES.register(
    "multi_line_processing_machine",
    () ->
      IMenuTypeExtension.create(
        MultiLineProcessingMachineMenu::fromNetwork
      )
  );

  public static final DeferredHolder<
    MenuType<?>,
    MenuType<TransferForwarderMenu>
  > TRANSFER_FORWARDER = MENU_TYPES.register(
    "transfer_forwarder",
    () -> IMenuTypeExtension.create(TransferForwarderMenu::fromNetwork)
  );

  public static final DeferredHolder<
    MenuType<?>,
    MenuType<TransferTerminalMenu>
  > TRANSFER_TERMINAL = MENU_TYPES.register(
    "transfer_terminal",
    () -> IMenuTypeExtension.create(TransferTerminalMenu::fromNetwork)
  );

  public static final DeferredHolder<
    MenuType<?>,
    MenuType<ActiveMinerMenu>
  > ACTIVE_MINER = MENU_TYPES.register(
    "active_miner",
    () -> IMenuTypeExtension.create(ActiveMinerMenu::fromNetwork)
  );

  public static final DeferredHolder<
    MenuType<?>,
    MenuType<ChunkDestroyerMenu>
  > CHUNK_DESTROYER = MENU_TYPES.register(
    "chunk_destroyer",
    () -> IMenuTypeExtension.create(ChunkDestroyerMenu::fromNetwork)
  );

  public static final DeferredHolder<
    MenuType<?>,
    MenuType<VoidExtractorCoreMenu>
  > VOID_EXTRACTOR_CORE = MENU_TYPES.register(
    "void_extractor_core",
    () -> IMenuTypeExtension.create(VoidExtractorCoreMenu::fromNetwork)
  );

  public static final DeferredHolder<
    MenuType<?>,
    MenuType<SystemInstallerMenu>
  > SYSTEM_INSTALLER = MENU_TYPES.register(
    "system_installer",
    () -> IMenuTypeExtension.create(SystemInstallerMenu::fromNetwork)
  );

  public static final DeferredHolder<
    MenuType<?>,
    MenuType<FluidExtractionPumpMenu>
  > FLUID_EXTRACTION_PUMP = MENU_TYPES.register(
    "fluid_extraction_pump",
    () -> IMenuTypeExtension.create(FluidExtractionPumpMenu::fromNetwork)
  );

  public static final DeferredHolder<
    MenuType<?>,
    MenuType<TimeConverterMenu>
  > TIME_CONVERTER = MENU_TYPES.register(
    "time_converter",
    () -> IMenuTypeExtension.create(TimeConverterMenu::fromNetwork)
  );

  public static final DeferredHolder<
    MenuType<?>,
    MenuType<WeatherConverterMenu>
  > WEATHER_CONVERTER = MENU_TYPES.register(
    "weather_converter",
    () -> IMenuTypeExtension.create(WeatherConverterMenu::fromNetwork)
  );

  public static final DeferredHolder<
    MenuType<?>,
    MenuType<ResonanceReactorMenu>
  > RESONANCE_REACTOR = MENU_TYPES.register(
    "resonance_reactor",
    () -> IMenuTypeExtension.create(ResonanceReactorMenu::fromNetwork)
  );

  public static final DeferredHolder<
    MenuType<?>,
    MenuType<SingularityReactorMenu>
  > SINGULARITY_REACTOR = MENU_TYPES.register(
    "singularity_reactor",
    () -> IMenuTypeExtension.create(SingularityReactorMenu::new)
  );

  /**
   * 将菜单类型注册器挂到模组事件总线。
   *
   * <p>Attaches the menu type register to the mod event bus.
   *
   * @param eventBus 模组专用事件总线 / mod event bus
   */
  public static void register(IEventBus eventBus) {
    MENU_TYPES.register(eventBus);
  }
}
