/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.enchantment;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;

/**
 * 衰朽（Decayed）附魔诅咒耐久消耗结算器：
 * <ul>
 *   <li>I 级：20% 概率额外触发 1 倍耐久消耗（总消耗 2×）；</li>
 *   <li>II 级：30% 概率额外触发 1 倍耐久消耗（总消耗 2×）；</li>
 *   <li>III 级：50% 概率额外触发 2 倍耐久消耗（总消耗 3×）。</li>
 * </ul>
 */
public final class DecayedCurseHelper {

  private static final float[] EXTRA_CHANCES = { 0.20F, 0.30F, 0.50F };
  private static final int[] EXTRA_MULTIPLIERS = { 1, 1, 2 };

  private DecayedCurseHelper() {}

  public static float extraChanceForLevel(int level) {
    if (level <= 0) {
      return 0.0F;
    }
    int idx = level > EXTRA_CHANCES.length ? EXTRA_CHANCES.length - 1 : level - 1;
    return EXTRA_CHANCES[idx];
  }

  public static int extraMultiplierForLevel(int level) {
    if (level <= 0) {
      return 0;
    }
    int idx =
      level > EXTRA_MULTIPLIERS.length
        ? EXTRA_MULTIPLIERS.length - 1
        : level - 1;
    return EXTRA_MULTIPLIERS[idx];
  }

  /**
   * 给定附魔等级、原始耐久损耗与随机采样值 {@code roll ∈ [0, 1)}，计算结算后的耐久损耗。
   */
  public static int computeDurabilityLoss(int level, int baseDamage, float roll) {
    if (level <= 0 || baseDamage <= 0) {
      return baseDamage;
    }
    if (roll < extraChanceForLevel(level)) {
      return baseDamage + baseDamage * extraMultiplierForLevel(level);
    }
    return baseDamage;
  }

  /**
   * 在服务端耐久结算阶段检测物品上的衰朽附魔并施加额外耐久消耗。
   */
  public static int processDurabilityLoss(
    ServerLevel level,
    ItemStack stack,
    int damage
  ) {
    if (damage <= 0 || stack.isEmpty()) {
      return damage;
    }
    Holder<Enchantment> decayedHolder = level
      .registryAccess()
      .lookup(Registries.ENCHANTMENT)
      .flatMap(reg -> reg.get(ModEnchantments.DECAYED))
      .orElse(null);
    if (decayedHolder == null) {
      return damage;
    }
    int enchantLevel = stack.getEnchantmentLevel(decayedHolder);
    if (enchantLevel <= 0) {
      return damage;
    }
    return computeDurabilityLoss(
      enchantLevel,
      damage,
      level.getRandom().nextFloat()
    );
  }
}
