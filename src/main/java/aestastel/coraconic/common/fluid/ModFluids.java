/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.fluid;

import aestastel.coraconic.CoraconicTech;
import aestastel.coraconic.common.block.ModBlocks;
import aestastel.coraconic.common.item.ModItems;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.SoundActions;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * 模组流体注册表：集中声明流体类型与流体实例（源流体/流动流体）。
 *
 * <p>Mod fluid registry: centralizes {@link FluidType} and {@link Fluid}
 * (source/flowing) registrations.
 */
public final class ModFluids {

  /** 每瓶原版龙息（{@code minecraft:dragon_breath}）对应的流体量（mB）。 */
  public static final int DRAGON_BREATH_BOTTLE_AMOUNT = 250;

  /** 每瓶黄昏瓶（{@code coraconic:dusk_bottle}）对应的流体量（mB）。 */
  public static final int DUSK_BOTTLE_AMOUNT = 250;

  public static final DeferredRegister<FluidType> FLUID_TYPES =
    DeferredRegister.create(
      NeoForgeRegistries.Keys.FLUID_TYPES,
      CoraconicTech.MODID
    );

  public static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(
    Registries.FLUID,
    CoraconicTech.MODID
  );

  public static final DeferredHolder<FluidType, FluidType> DRAGON_BREATH_TYPE =
    FLUID_TYPES.register("dragon_breath", () ->
      new FluidType(
        FluidType.Properties.create()
          .descriptionId("fluid.coraconic.dragon_breath")
          .lightLevel(7)
          .density(1000)
          .viscosity(1000)
          .temperature(300)
          .canConvertToSource(false)
          .supportsBoating(false)
          .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL)
          .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY)
      )
    );

  public static final DeferredHolder<Fluid, FlowingFluid> DRAGON_BREATH =
    FLUIDS.register("dragon_breath", () ->
      new BaseFlowingFluid.Source(dragonBreathProperties())
    );

  public static final DeferredHolder<
    Fluid,
    FlowingFluid
  > FLOWING_DRAGON_BREATH = FLUIDS.register("flowing_dragon_breath", () ->
    new BaseFlowingFluid.Flowing(dragonBreathProperties())
  );

  private static BaseFlowingFluid.Properties dragonBreathProperties() {
    return new BaseFlowingFluid.Properties(
      DRAGON_BREATH_TYPE,
      DRAGON_BREATH,
      FLOWING_DRAGON_BREATH
    )
      .bucket(ModItems.DRAGON_BREATH_BUCKET)
      .block(ModBlocks.DRAGON_BREATH_BLOCK)
      .slopeFindDistance(2)
      .levelDecreasePerBlock(2);
  }

  public static final DeferredHolder<FluidType, FluidType> DUSK_TYPE =
    FLUID_TYPES.register("dusk", () ->
      new FluidType(
        FluidType.Properties.create()
          .descriptionId("fluid.coraconic.dusk")
          .lightLevel(7)
          .density(1000)
          .viscosity(500)
          .temperature(300)
          .canConvertToSource(false)
          .supportsBoating(false)
          .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL)
          .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY)
      )
    );

  public static final DeferredHolder<Fluid, FlowingFluid> DUSK =
    FLUIDS.register("dusk", () -> new BaseFlowingFluid.Source(duskProperties()));

  public static final DeferredHolder<Fluid, FlowingFluid> FLOWING_DUSK =
    FLUIDS.register("flowing_dusk", () ->
      new BaseFlowingFluid.Flowing(duskProperties())
    );

  private static BaseFlowingFluid.Properties duskProperties() {
    return new BaseFlowingFluid.Properties(DUSK_TYPE, DUSK, FLOWING_DUSK)
      .bucket(ModItems.DUSK_BUCKET)
      .block(ModBlocks.DUSK_BLOCK)
      .slopeFindDistance(4)
      .levelDecreasePerBlock(1)
      .tickRate(2);
  }

  public static final DeferredHolder<FluidType, FluidType> NEUTRINO_TYPE =
    FLUID_TYPES.register("neutrino", () ->
      new FluidType(
        FluidType.Properties.create()
          .descriptionId("fluid.coraconic.neutrino")
          .lightLevel(7)
          .density(1000)
          .viscosity(1000)
          .temperature(300)
          .canConvertToSource(false)
          .supportsBoating(false)
          .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL)
          .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY)
      )
    );

  public static final DeferredHolder<Fluid, FlowingFluid> NEUTRINO =
    FLUIDS.register("neutrino", () ->
      new BaseFlowingFluid.Source(neutrinoProperties())
    );

  public static final DeferredHolder<Fluid, FlowingFluid> FLOWING_NEUTRINO =
    FLUIDS.register("flowing_neutrino", () ->
      new BaseFlowingFluid.Flowing(neutrinoProperties())
    );

  private static BaseFlowingFluid.Properties neutrinoProperties() {
    return new BaseFlowingFluid.Properties(
      NEUTRINO_TYPE,
      NEUTRINO,
      FLOWING_NEUTRINO
    )
      .bucket(ModItems.NEUTRINO_BUCKET)
      .block(ModBlocks.NEUTRINO_BLOCK)
      .slopeFindDistance(3)
      .levelDecreasePerBlock(1);
  }

  public static final DeferredHolder<
    FluidType,
    FluidType
  > HIGH_ENERGY_NEUTRINO_FUEL_TYPE = FLUID_TYPES.register(
    "high_energy_neutrino_fuel",
    () ->
      new FluidType(
        FluidType.Properties.create()
          .descriptionId("fluid.coraconic.high_energy_neutrino_fuel")
          .lightLevel(12)
          .density(1000)
          .viscosity(1000)
          .temperature(400)
          .canConvertToSource(false)
          .supportsBoating(false)
          .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL)
          .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY)
      )
  );

  public static final DeferredHolder<
    Fluid,
    FlowingFluid
  > HIGH_ENERGY_NEUTRINO_FUEL = FLUIDS.register(
    "high_energy_neutrino_fuel",
    () ->
      new BaseFlowingFluid.Source(highEnergyNeutrinoFuelProperties())
  );

  public static final DeferredHolder<
    Fluid,
    FlowingFluid
  > FLOWING_HIGH_ENERGY_NEUTRINO_FUEL = FLUIDS.register(
    "flowing_high_energy_neutrino_fuel",
    () ->
      new BaseFlowingFluid.Flowing(highEnergyNeutrinoFuelProperties())
  );

  private static BaseFlowingFluid.Properties highEnergyNeutrinoFuelProperties() {
    return new BaseFlowingFluid.Properties(
      HIGH_ENERGY_NEUTRINO_FUEL_TYPE,
      HIGH_ENERGY_NEUTRINO_FUEL,
      FLOWING_HIGH_ENERGY_NEUTRINO_FUEL
    )
      .bucket(ModItems.HIGH_ENERGY_NEUTRINO_FUEL_BUCKET)
      .block(ModBlocks.HIGH_ENERGY_NEUTRINO_FUEL_BLOCK)
      .slopeFindDistance(3)
      .levelDecreasePerBlock(1);
  }

  private ModFluids() {}

  public static void register(IEventBus eventBus) {
    FLUID_TYPES.register(eventBus);
    FLUIDS.register(eventBus);
  }
}
