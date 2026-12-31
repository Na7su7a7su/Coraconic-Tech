/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.mixin;

import aestastel.coraconic.common.suite.augment.SweepingBoostAugment;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.ItemAbility;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 在 {@link Player#attack} 判定横扫能力时，为已安装并启用横扫增强模块的
 * 任意武器或工具（含原本不支持横扫的斧、镐、重锤与模组武器）授予
 * {@link ItemAbilities#SWORD_SWEEP} 能力。
 */
@Mixin(Player.class)
public abstract class PlayerSweepingMixin {

  @Redirect(
    method = "attack",
    at = @At(
      value = "INVOKE",
      target = "Lnet/minecraft/world/item/ItemStack;canPerformAction(Lnet/neoforged/neoforge/common/ItemAbility;)Z"
    )
  )
  private boolean coraconic$grantSweepAction(
    ItemStack stack,
    ItemAbility ability
  ) {
    if (stack.canPerformAction(ability)) {
      return true;
    }
    return (
      ability == ItemAbilities.SWORD_SWEEP &&
      SweepingBoostAugment.hasEnabledSweepingModule(stack)
    );
  }
}
