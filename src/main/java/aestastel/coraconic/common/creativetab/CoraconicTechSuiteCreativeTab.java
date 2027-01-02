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
import aestastel.coraconic.common.item.ModItems;
import java.util.function.Supplier;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 核龙科技 升级系统创造物品栏。
 *
 * <p>集中展示系统安装器、各阶主系统以及全部装备增强模块。
 *
 * <p>Coraconic Tech Upgrade System creative tab displaying the System Installer,
 * core suite kits, and all equipment augment modules.
 */
public final class CoraconicTechSuiteCreativeTab {

  private static final String NAME = "coraconic_tech_suite";

  private CoraconicTechSuiteCreativeTab() {}

  public static Supplier<CreativeModeTab> register(
    DeferredRegister<CreativeModeTab> tabs
  ) {
    return tabs.register(NAME, () ->
      CreativeModeTab.builder()
        .icon(() -> new ItemStack(ModItems.CORACONIC_SUITE_KIT.get()))
        .title(Component.translatable("itemGroup.coraconic_tech_suite"))
        .displayItems((parameter, output) -> {
          output.accept(ModBlocks.SYSTEM_INSTALLER.get());
          output.accept(ModItems.SUITE_CHASSIS_FRAME.get());
          output.accept(ModItems.BLANK_SUITE_MODULE.get());
          output.accept(ModItems.RESONANCE_MODULE_COUPLER.get());
          output.accept(ModItems.CORACONIC_SUITE_KIT.get());
          output.accept(ModItems.AVIRACONIC_SUITE_KIT.get());
          output.accept(ModItems.EMBERACONIC_SUITE_KIT.get());
          output.accept(ModItems.ASTRACONIC_SUITE_KIT.get());

          output.accept(ModItems.DAMAGE_BOOST_MODULE_1.get());
          output.accept(ModItems.DAMAGE_BOOST_MODULE_2.get());
          output.accept(ModItems.DAMAGE_BOOST_MODULE_3.get());
          output.accept(ModItems.DAMAGE_BOOST_MODULE_4.get());

          output.accept(ModItems.DAMAGE_MULTIPLIER_MODULE_1.get());
          output.accept(ModItems.DAMAGE_MULTIPLIER_MODULE_2.get());
          output.accept(ModItems.DAMAGE_MULTIPLIER_MODULE_3.get());
          output.accept(ModItems.DAMAGE_MULTIPLIER_MODULE_4.get());

          output.accept(ModItems.MINING_SPEED_MODULE_1.get());
          output.accept(ModItems.MINING_SPEED_MODULE_2.get());
          output.accept(ModItems.MINING_SPEED_MODULE_3.get());
          output.accept(ModItems.UNIFORM_MINING_MODULE.get());

          output.accept(ModItems.ATTACK_SPEED_BOOST_MODULE_1.get());
          output.accept(ModItems.ATTACK_SPEED_BOOST_MODULE_2.get());
          output.accept(ModItems.ATTACK_SPEED_BOOST_MODULE_3.get());

          output.accept(ModItems.FORTUNE_LOOTING_MODULE_1.get());
          output.accept(ModItems.FORTUNE_LOOTING_MODULE_2.get());
          output.accept(ModItems.FORTUNE_LOOTING_MODULE_3.get());
          output.accept(ModItems.FORTUNE_LOOTING_MODULE_4.get());

          output.accept(ModItems.SILK_TOUCH_MODULE.get());
          output.accept(ModItems.ANTI_ADAPTATION_MODULE.get());

          output.accept(ModItems.REACH_EXTENSION_MODULE_1.get());
          output.accept(ModItems.REACH_EXTENSION_MODULE_2.get());
          output.accept(ModItems.REACH_EXTENSION_MODULE_3.get());
          output.accept(ModItems.REACH_EXTENSION_MODULE_4.get());

          output.accept(ModItems.DAMAGE_REFLECTION_MODULE_1.get());
          output.accept(ModItems.DAMAGE_REFLECTION_MODULE_2.get());
          output.accept(ModItems.DAMAGE_REFLECTION_MODULE_3.get());

          output.accept(ModItems.EFFECT_FILTER_MODULE_1.get());
          output.accept(ModItems.EFFECT_FILTER_MODULE_2.get());
          output.accept(ModItems.EFFECT_FILTER_MODULE_3.get());

          output.accept(ModItems.DURABILITY_MODULE_1.get());
          output.accept(ModItems.DURABILITY_MODULE_2.get());
          output.accept(ModItems.DURABILITY_MODULE_3.get());
          output.accept(ModItems.DURABILITY_MODULE_4.get());

          output.accept(ModItems.HEALTH_BOOST_MODULE_1.get());
          output.accept(ModItems.HEALTH_BOOST_MODULE_2.get());
          output.accept(ModItems.HEALTH_BOOST_MODULE_3.get());
          output.accept(ModItems.HEALTH_BOOST_MODULE_4.get());

          output.accept(ModItems.KNOCKBACK_RESISTANCE_MODULE_1.get());
          output.accept(ModItems.KNOCKBACK_RESISTANCE_MODULE_2.get());
          output.accept(ModItems.KNOCKBACK_RESISTANCE_MODULE_3.get());
          output.accept(ModItems.SWEEPING_BOOST_MODULE_1.get());
          output.accept(ModItems.SWEEPING_BOOST_MODULE_2.get());
          output.accept(ModItems.SWEEPING_BOOST_MODULE_3.get());
        })
        .build()
    );
  }
}
