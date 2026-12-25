/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.mixin;

import aestastel.coraconic.common.enchantment.DecayedCurseHelper;
import aestastel.coraconic.common.suite.augment.DurabilityAugment;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 在原版耐久消耗结算 {@link EnchantmentHelper#processDurabilityChange} 返回前
 * 接入套件系统耐久模块的概率减损逻辑（不写入真实附魔，通用兼容武器、工具与护甲）。
 */
@Mixin(EnchantmentHelper.class)
public abstract class EnchantmentHelperDurabilityMixin {

  @Inject(
    method = "processDurabilityChange",
    at = @At("RETURN"),
    cancellable = true
  )
  private static void coraconic$applySuiteDurabilityModule(
    ServerLevel level,
    ItemStack itemStack,
    int damage,
    CallbackInfoReturnable<Integer> cir
  ) {
    int remaining = cir.getReturnValueI();
    if (remaining <= 0) {
      return;
    }
    int afterCurse = DecayedCurseHelper.processDurabilityLoss(
      level,
      itemStack,
      remaining
    );
    int adjusted = DurabilityAugment.processDurabilityLoss(
      level,
      itemStack,
      afterCurse
    );
    if (adjusted != remaining) {
      cir.setReturnValue(adjusted);
    }
  }
}
