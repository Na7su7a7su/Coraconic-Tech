/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.machine;

/**
 * 已迁移机器的固定规格常量。
 *
 * <p>这些值是迁移前硬编码参数的唯一来源，机器方块与方块实体应从这里读取。
 *
 * <p>Fixed profiles for migrated machines. These values are the single source of
 * truth for the parameters that were previously hard-coded in machine blocks
 * and block entities.
 */
public final class MachineProfiles {

  public static final AlloyingMachineProfile ALLOYING_PRIMITIVE =
    new AlloyingMachineProfile(
      MachineTier.PRIMITIVE,
      160_000L,
      5_000L,
      1,
      1,
      1
    );

  public static final AlloyingMachineProfile ALLOYING_ENHANCED =
    new AlloyingMachineProfile(
      MachineTier.ENHANCED,
      320_000L,
      10_000L,
      3,
      1,
      1
    );

  public static final AlloyingMachineProfile ALLOYING_ASCENDANT =
    new AlloyingMachineProfile(
      MachineTier.ASCENDANT,
      1_040_000L,
      40_000L,
      5,
      6,
      5
    );

  public static final AlloyingMachineProfile ALLOYING_SUPERIOR =
    new AlloyingMachineProfile(
      MachineTier.SUPERIOR,
      4_000_000L,
      160_000L,
      7,
      3,
      2
    );

  public static final SimpleMachineProfile RESONANCE_CRYSTALLIZING_PRIMITIVE =
    new SimpleMachineProfile(
      MachineType.RESONANCE_CRYSTALLIZING,
      MachineTier.PRIMITIVE,
      320_000L,
      500L,
      0L,
      1.0D,
      1
    );

  public static final SimpleMachineProfile RESONANCE_CRYSTALLIZING_ENHANCED =
    new SimpleMachineProfile(
      MachineType.RESONANCE_CRYSTALLIZING,
      MachineTier.ENHANCED,
      640_000L,
      1_000L,
      0L,
      1.0D,
      3
    );

  public static final SimpleMachineProfile RESONANCE_CRYSTALLIZING_ASCENDANT =
    new SimpleMachineProfile(
      MachineType.RESONANCE_CRYSTALLIZING,
      MachineTier.ASCENDANT,
      2_080_000L,
      4_000L,
      0L,
      1.2D,
      5
    );

  public static final SimpleMachineProfile RESONANCE_CRYSTALLIZING_SUPERIOR =
    new SimpleMachineProfile(
      MachineType.RESONANCE_CRYSTALLIZING,
      MachineTier.SUPERIOR,
      8_000_000L,
      16_000L,
      0L,
      1.5D,
      7
    );

  public static final SimpleMachineProfile FLUID_CRYSTALLIZING_PRIMITIVE =
    new SimpleMachineProfile(
      MachineType.FLUID_CRYSTALLIZING,
      MachineTier.PRIMITIVE,
      320_000L,
      5_000L,
      0L,
      1.0D,
      1
    );

  public static final SimpleMachineProfile FLUID_CRYSTALLIZING_ENHANCED =
    new SimpleMachineProfile(
      MachineType.FLUID_CRYSTALLIZING,
      MachineTier.ENHANCED,
      640_000L,
      10_000L,
      0L,
      1.0D,
      3
    );

  public static final SimpleMachineProfile FLUID_CRYSTALLIZING_ASCENDANT =
    new SimpleMachineProfile(
      MachineType.FLUID_CRYSTALLIZING,
      MachineTier.ASCENDANT,
      2_080_000L,
      40_000L,
      0L,
      1.2D,
      5
    );

  public static final SimpleMachineProfile FLUID_CRYSTALLIZING_SUPERIOR =
    new SimpleMachineProfile(
      MachineType.FLUID_CRYSTALLIZING,
      MachineTier.SUPERIOR,
      8_000_000L,
      160_000L,
      0L,
      1.5D,
      7
    );

  public static final SimpleMachineProfile SOLID_LIQUEFYING_PRIMITIVE =
    new SimpleMachineProfile(
      MachineType.SOLID_LIQUEFYING,
      MachineTier.PRIMITIVE,
      320_000L,
      5_000L,
      0L,
      1.0D,
      1
    );

  public static final SimpleMachineProfile SOLID_LIQUEFYING_ENHANCED =
    new SimpleMachineProfile(
      MachineType.SOLID_LIQUEFYING,
      MachineTier.ENHANCED,
      640_000L,
      10_000L,
      0L,
      1.0D,
      3
    );

  public static final SimpleMachineProfile SOLID_LIQUEFYING_ASCENDANT =
    new SimpleMachineProfile(
      MachineType.SOLID_LIQUEFYING,
      MachineTier.ASCENDANT,
      2_080_000L,
      40_000L,
      0L,
      1.2D,
      5
    );

  public static final SimpleMachineProfile SOLID_LIQUEFYING_SUPERIOR =
    new SimpleMachineProfile(
      MachineType.SOLID_LIQUEFYING,
      MachineTier.SUPERIOR,
      8_000_000L,
      160_000L,
      0L,
      1.5D,
      7
    );

  public static final SmeltingMetallurgyMachineProfile
    SMELTING_METALLURGY_PRIMITIVE = new SmeltingMetallurgyMachineProfile(
      MachineTier.PRIMITIVE,
      160_000L,
      5_000L,
      2
    );

  public static final SmeltingMetallurgyMachineProfile
    SMELTING_METALLURGY_ENHANCED = new SmeltingMetallurgyMachineProfile(
      MachineTier.ENHANCED,
      320_000L,
      10_000L,
      2,
      3,
      1,
      1
    );

  public static final SmeltingMetallurgyMachineProfile
    SMELTING_METALLURGY_ASCENDANT = new SmeltingMetallurgyMachineProfile(
      MachineTier.ASCENDANT,
      1_040_000L,
      40_000L,
      2,
      5,
      6,
      5
    );

  public static final SmeltingMetallurgyMachineProfile
    SMELTING_METALLURGY_SUPERIOR = new SmeltingMetallurgyMachineProfile(
      MachineTier.SUPERIOR,
      4_000_000L,
      160_000L,
      2,
      7,
      3,
      2
    );

  public static final SimpleMachineProfile INSTRUMENT_ASSEMBLING_PRIMITIVE =
    new SimpleMachineProfile(
      MachineType.INSTRUMENT_ASSEMBLING,
      MachineTier.PRIMITIVE,
      128_000_000L,
      9_800L,
      0L,
      1.0D,
      1
    );

  public static final SimpleMachineProfile INSTRUMENT_ASSEMBLING_ENHANCED =
    new SimpleMachineProfile(
      MachineType.INSTRUMENT_ASSEMBLING,
      MachineTier.ENHANCED,
      256_000_000L,
      19_600L,
      0L,
      1.0D,
      3
    );

  public static final SimpleMachineProfile INSTRUMENT_ASSEMBLING_ASCENDANT =
    new SimpleMachineProfile(
      MachineType.INSTRUMENT_ASSEMBLING,
      MachineTier.ASCENDANT,
      832_000_000L,
      78_400L,
      0L,
      1.2D,
      5
    );

  public static final SimpleMachineProfile INSTRUMENT_ASSEMBLING_SUPERIOR =
    new SimpleMachineProfile(
      MachineType.INSTRUMENT_ASSEMBLING,
      MachineTier.SUPERIOR,
      3_200_000_000L,
      313_600L,
      0L,
      1.5D,
      7
    );

  public static final SimpleMachineProfile ELEMENT_TRANSMUTATION =
    new SimpleMachineProfile(
      MachineType.ELEMENT_TRANSMUTATION,
      MachineTier.SUPERIOR,
      3_200_000_000L,
      313_600L,
      0L,
      1.0D,
      1
    );

  public static final SimpleMachineProfile NEUTRINO_CAPTURER =
    new SimpleMachineProfile(
      MachineType.NEUTRINO_CAPTURING,
      MachineTier.SUPERIOR,
      8_000_000L,
      160_000L,
      0L,
      1.0D,
      1
    );

  public static final SimpleMachineProfile CIRCUIT_ETCHING_PRIMITIVE =
    new SimpleMachineProfile(
      MachineType.CIRCUIT_ETCHING,
      MachineTier.PRIMITIVE,
      128_000_000L,
      9_800L,
      0L,
      1.0D,
      1
    );

  public static final SimpleMachineProfile CIRCUIT_ETCHING_ENHANCED =
    new SimpleMachineProfile(
      MachineType.CIRCUIT_ETCHING,
      MachineTier.ENHANCED,
      256_000_000L,
      19_600L,
      0L,
      1.0D,
      3
    );

  public static final SimpleMachineProfile CIRCUIT_ETCHING_ASCENDANT =
    new SimpleMachineProfile(
      MachineType.CIRCUIT_ETCHING,
      MachineTier.ASCENDANT,
      832_000_000L,
      78_400L,
      0L,
      1.2D,
      5
    );

  public static final SimpleMachineProfile CIRCUIT_ETCHING_SUPERIOR =
    new SimpleMachineProfile(
      MachineType.CIRCUIT_ETCHING,
      MachineTier.SUPERIOR,
      3_200_000_000L,
      313_600L,
      0L,
      1.5D,
      7
    );

  public static final SimpleMachineProfile CRUSHING_PRIMITIVE =
    new SimpleMachineProfile(
      MachineType.CRUSHING,
      MachineTier.PRIMITIVE,
      160_000L,
      5_000L,
      0L,
      1.0D,
      1
    );

  public static final SimpleMachineProfile CRUSHING_ENHANCED =
    new SimpleMachineProfile(
      MachineType.CRUSHING,
      MachineTier.ENHANCED,
      320_000L,
      10_000L,
      0L,
      1.0D,
      3
    );

  public static final SimpleMachineProfile CRUSHING_ASCENDANT =
    new SimpleMachineProfile(
      MachineType.CRUSHING,
      MachineTier.ASCENDANT,
      1_040_000L,
      40_000L,
      0L,
      1.2D,
      5
    );

  public static final SimpleMachineProfile CRUSHING_SUPERIOR =
    new SimpleMachineProfile(
      MachineType.CRUSHING,
      MachineTier.SUPERIOR,
      4_000_000L,
      160_000L,
      0L,
      1.5D,
      7
    );

  public static final SimpleMachineProfile EXTRACTION_SEPARATION_PRIMITIVE =
    new SimpleMachineProfile(
      MachineType.EXTRACTION_SEPARATION,
      MachineTier.PRIMITIVE,
      160_000L,
      5_000L,
      0L,
      1.0D,
      1
    );

  public static final SimpleMachineProfile EXTRACTION_SEPARATION_ENHANCED =
    new SimpleMachineProfile(
      MachineType.EXTRACTION_SEPARATION,
      MachineTier.ENHANCED,
      320_000L,
      10_000L,
      0L,
      1.0D,
      3
    );

  public static final SimpleMachineProfile EXTRACTION_SEPARATION_ASCENDANT =
    new SimpleMachineProfile(
      MachineType.EXTRACTION_SEPARATION,
      MachineTier.ASCENDANT,
      1_040_000L,
      40_000L,
      0L,
      1.2D,
      5
    );

  public static final SimpleMachineProfile EXTRACTION_SEPARATION_SUPERIOR =
    new SimpleMachineProfile(
      MachineType.EXTRACTION_SEPARATION,
      MachineTier.SUPERIOR,
      4_000_000L,
      160_000L,
      0L,
      1.5D,
      7
    );

  public static final EnergyStorageUnitProfile ENERGY_STORAGE_PRIMITIVE =
    new EnergyStorageUnitProfile(
      MachineTier.PRIMITIVE,
      32_000_000L,
      4_000_000L
    );

  public static final EnergyStorageUnitProfile ENERGY_STORAGE_ENHANCED =
    new EnergyStorageUnitProfile(
      MachineTier.ENHANCED,
      320_000_000L,
      16_000_000L
    );

  public static final EnergyStorageUnitProfile ENERGY_STORAGE_ASCENDANT =
    new EnergyStorageUnitProfile(
      MachineTier.ASCENDANT,
      3_200_000_000L,
      64_000_000L
    );

  public static final EnergyStorageUnitProfile ENERGY_STORAGE_SUPERIOR =
    new EnergyStorageUnitProfile(
      MachineTier.SUPERIOR,
      32_000_000_000L,
      256_000_000L
    );

  public static final FluidStorageUnitProfile FLUID_STORAGE_PRIMITIVE =
    new FluidStorageUnitProfile(MachineTier.PRIMITIVE, 25_600, 512);

  public static final FluidStorageUnitProfile FLUID_STORAGE_ENHANCED =
    new FluidStorageUnitProfile(MachineTier.ENHANCED, 512_000, 1_024);

  public static final FluidStorageUnitProfile FLUID_STORAGE_ASCENDANT =
    new FluidStorageUnitProfile(MachineTier.ASCENDANT, 1_024_000, 20_480);

  public static final FluidStorageUnitProfile FLUID_STORAGE_SUPERIOR =
    new FluidStorageUnitProfile(MachineTier.SUPERIOR, 20_480_000, 40_960);

  public static final HeatGeneratorProfile HEAT_GENERATOR_PRIMITIVE =
    new HeatGeneratorProfile(
      MachineTier.PRIMITIVE,
      96_000L,
      600L,
      600,
      640_000,
      40,
      2,
      10,
      5,
      false
    );

  public static final HeatGeneratorProfile HEAT_GENERATOR_ENHANCED =
    new HeatGeneratorProfile(
      MachineTier.ENHANCED,
      192_000L,
      1_200L,
      1_200,
      1_280_000,
      80,
      3,
      25,
      15,
      false
    );

  public static final HeatGeneratorProfile HEAT_GENERATOR_ASCENDANT =
    new HeatGeneratorProfile(
      MachineTier.ASCENDANT,
      480_000L,
      2_400L,
      2_400,
      2_560_000,
      160,
      4,
      60,
      40,
      true
    );

  public static final HeatGeneratorProfile HEAT_GENERATOR_SUPERIOR =
    new HeatGeneratorProfile(
      MachineTier.SUPERIOR,
      1_920_000L,
      9_600L,
      9_600,
      5_120_000,
      320,
      6,
      160,
      120,
      true
    );

  private MachineProfiles() {}
}
