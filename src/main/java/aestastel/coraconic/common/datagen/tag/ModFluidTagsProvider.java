/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.datagen.tag;

import aestastel.coraconic.CoraconicTech;
import aestastel.coraconic.common.fluid.ModFluids;
import aestastel.coraconic.common.tag.ModFluidTags;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.FluidTagsProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;

/**
 * 流体标签数据生成器：为模组流体绑定通用 {@code c:} 标签。
 *
 * <p>Fluid tag data provider: binds mod fluids to common {@code c:} tags.
 */
public class ModFluidTagsProvider extends FluidTagsProvider {

  public ModFluidTagsProvider(
    PackOutput output,
    CompletableFuture<HolderLookup.Provider> lookupProvider,
    @Nullable ExistingFileHelper existingFileHelper
  ) {
    super(output, lookupProvider, CoraconicTech.MODID, existingFileHelper);
  }

  @Override
  protected void addTags(HolderLookup.Provider provider) {
    tag(ModFluidTags.DRAGON_BREATH)
      .add(ModFluids.DRAGON_BREATH.get())
      .add(ModFluids.FLOWING_DRAGON_BREATH.get());
    tag(ModFluidTags.DUSK)
      .add(ModFluids.DUSK.get())
      .add(ModFluids.FLOWING_DUSK.get());
    tag(ModFluidTags.NEUTRINO)
      .add(ModFluids.NEUTRINO.get())
      .add(ModFluids.FLOWING_NEUTRINO.get());
    tag(ModFluidTags.HIGH_ENERGY_NEUTRINO_FUEL)
      .add(ModFluids.HIGH_ENERGY_NEUTRINO_FUEL.get())
      .add(ModFluids.FLOWING_HIGH_ENERGY_NEUTRINO_FUEL.get());
  }
}
