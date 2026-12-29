/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.tag;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.material.Fluid;

/**
 * 流体标签键：集中声明本模组使用的通用与模组流体标签。
 *
 * <p>Fluid tag keys: centralizes common and mod fluid tags used by this mod.
 */
public final class ModFluidTags {

  /** 通用龙息流体标签 {@code #c:dragon_breath}。 */
  public static final TagKey<Fluid> DRAGON_BREATH = commonTag("dragon_breath");

  /** 通用黄昏流体标签 {@code #c:dusk}。 */
  public static final TagKey<Fluid> DUSK = commonTag("dusk");

  /** 通用中微子流体标签 {@code #c:neutrino}。 */
  public static final TagKey<Fluid> NEUTRINO = commonTag("neutrino");

  /** 通用高能中微子燃料流体标签 {@code #c:high_energy_neutrino_fuel}。 */
  public static final TagKey<Fluid> HIGH_ENERGY_NEUTRINO_FUEL = commonTag(
    "high_energy_neutrino_fuel"
  );

  private ModFluidTags() {}

  private static TagKey<Fluid> commonTag(String path) {
    return TagKey.create(
      Registries.FLUID,
      ResourceLocation.fromNamespaceAndPath("c", path)
    );
  }
}
