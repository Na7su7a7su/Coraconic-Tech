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
import aestastel.coraconic.common.enchantment.ModEnchantments;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.EnchantmentTagsProvider;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.item.enchantment.Enchantments;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;

/**
 * 附魔标签生成器：配置衰朽诅咒的获取途径（战利品箱、村民交易、钓鱼）与互斥附魔集合。
 */
public class ModEnchantmentTagsProvider extends EnchantmentTagsProvider {

  public ModEnchantmentTagsProvider(
    PackOutput output,
    CompletableFuture<HolderLookup.Provider> lookupProvider,
    @Nullable ExistingFileHelper existingFileHelper
  ) {
    super(output, lookupProvider, CoraconicTech.MODID, existingFileHelper);
  }

  @Override
  protected void addTags(HolderLookup.Provider provider) {
    // 互斥集合：与耐久和经验修补冲突
    tag(ModEnchantments.DECAYED_EXCLUSIVE)
      .add(Enchantments.UNBREAKING)
      .add(Enchantments.MENDING);

    // 标准原版诅咒：加入 #minecraft:curse，并允许战利品箱附魔书、钓鱼宝藏与村民交易获取（不加入附魔台）
    tag(EnchantmentTags.CURSE).add(ModEnchantments.DECAYED);
    tag(EnchantmentTags.ON_RANDOM_LOOT).add(ModEnchantments.DECAYED);
    tag(EnchantmentTags.TREASURE).add(ModEnchantments.DECAYED);
    tag(EnchantmentTags.TRADEABLE).add(ModEnchantments.DECAYED);
  }
}
