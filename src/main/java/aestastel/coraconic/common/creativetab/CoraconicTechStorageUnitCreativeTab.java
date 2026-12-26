/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.creativetab;

import aestastel.coraconic.common.block.ModBlocks;
import aestastel.coraconic.common.item.FluidStorageUnitCreativeItem;
import aestastel.coraconic.common.item.ModItems;
import java.util.function.Supplier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 核龙科技存储单元创造物品栏。
 *
 * <p>按物品存储单元、能量存储单元（含创造）与流体存储单元的等级顺序展示全部存储单元。
 *
 * <p>Coraconic Tech storage units creative tab. Displays all item, energy
 * (including creative), and fluid storage units in tier order.
 */
public final class CoraconicTechStorageUnitCreativeTab {

  private static final String NAME = "coraconic_tech_storage_unit";

  private CoraconicTechStorageUnitCreativeTab() {}

  public static Supplier<CreativeModeTab> register(
    DeferredRegister<CreativeModeTab> tabs
  ) {
    return tabs.register(NAME, () ->
      CreativeModeTab.builder()
        .icon(() -> new ItemStack(ModBlocks.ENERGY_STORAGE_UNIT_SUPERIOR.get()))
        .title(Component.translatable("itemGroup.coraconic_tech_storage_unit"))
        .displayItems((parameter, output) -> {
          // 物品存储单元 / Item Storage Units
          output.accept(ModBlocks.ITEM_STORAGE_UNIT_PRIMITIVE.get());
          output.accept(ModBlocks.ITEM_STORAGE_UNIT_ENHANCED.get());
          output.accept(ModBlocks.ITEM_STORAGE_UNIT_ASCENDANT.get());
          output.accept(ModBlocks.ITEM_STORAGE_UNIT_SUPERIOR.get());

          // 物品箱柜式存储单元 / Cabinet Item Storage Units
          output.accept(ModBlocks.CABINET_ITEM_STORAGE_UNIT_PRIMITIVE.get());
          output.accept(ModBlocks.CABINET_ITEM_STORAGE_UNIT_ENHANCED.get());
          output.accept(ModBlocks.CABINET_ITEM_STORAGE_UNIT_ASCENDANT.get());
          output.accept(ModBlocks.CABINET_ITEM_STORAGE_UNIT_SUPERIOR.get());
          output.accept(ModBlocks.CABINET_ITEM_STORAGE_UNIT_CREATIVE.get());

          // 能量存储单元 / Energy Storage Units
          output.accept(ModBlocks.ENERGY_STORAGE_UNIT_PRIMITIVE.get());
          output.accept(ModBlocks.ENERGY_STORAGE_UNIT_ENHANCED.get());
          output.accept(ModBlocks.ENERGY_STORAGE_UNIT_ASCENDANT.get());
          output.accept(ModBlocks.ENERGY_STORAGE_UNIT_SUPERIOR.get());
          output.accept(ModItems.ENERGY_STORAGE_UNIT_CREATIVE_EMPTY.get());
          output.accept(ModItems.ENERGY_STORAGE_UNIT_CREATIVE_FULL.get());

          // 流体存储单元 / Fluid Storage Units
          output.accept(ModBlocks.FLUID_STORAGE_UNIT_PRIMITIVE.get());
          output.accept(ModBlocks.FLUID_STORAGE_UNIT_ENHANCED.get());
          output.accept(ModBlocks.FLUID_STORAGE_UNIT_ASCENDANT.get());
          output.accept(ModBlocks.FLUID_STORAGE_UNIT_SUPERIOR.get());
          output.accept(ModItems.FLUID_STORAGE_UNIT_CREATIVE.get());
          for (Fluid fluid : BuiltInRegistries.FLUID) {
            if (
              fluid == Fluids.EMPTY ||
              !fluid.isSource(fluid.defaultFluidState())
            ) {
              continue;
            }
            output.accept(
              FluidStorageUnitCreativeItem.createFilledStack(
                fluid,
                parameter.holders()
              )
            );
          }
        })
        .build()
    );
  }
}
