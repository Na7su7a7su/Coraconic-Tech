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

  private ModFluids() {}

  public static void register(IEventBus eventBus) {
    FLUID_TYPES.register(eventBus);
    FLUIDS.register(eventBus);
  }
}
