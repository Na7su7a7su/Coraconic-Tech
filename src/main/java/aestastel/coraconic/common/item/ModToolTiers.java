/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.item;

import aestastel.coraconic.common.tag.ModBlockTags;
import aestastel.coraconic.common.tag.ModItemTags;
import java.util.function.Supplier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;

public enum ModToolTiers implements Tier {
  TIN(ModBlockTags.INCORRECT_FOR_TIN_TOOL, 132, 2.4F, 0.5F, 32, () ->
    Ingredient.of(ModItemTags.INGOTS_TIN)
  ),
  LEAD(ModBlockTags.INCORRECT_FOR_TIN_TOOL, 320, 2.4F, 1.5F, 7, () ->
    Ingredient.of(ModItemTags.INGOTS_LEAD)
  ),
  CORACONICBASIC(
    ModBlockTags.INCORRECT_FOR_CORACONICBASIC_TOOL,
    48,
    1.8F,
    -0.5F,
    24,
    () -> Ingredient.of(ModItemTags.ELEMENTS_CORACONIC)
  ),
  AVIRACONICBASIC(
    ModBlockTags.INCORRECT_FOR_AVIRACONICBASIC_TOOL,
    96,
    3.0F,
    0.5F,
    256,
    () -> Ingredient.of(ModItemTags.ELEMENTS_AVIRACONIC)
  );

  private final TagKey<Block> incorrectBlocksForDrops;
  private final int uses;
  private final float speed;
  private final float damage;
  private final int enchantmentValue;
  private final Supplier<Ingredient> repairIngredient;

  private ModToolTiers(
    TagKey<Block> incorrectBlocksForDrops,
    int uses,
    float speed,
    float damage,
    int enchantmentValue,
    Supplier<Ingredient> repairIngredient
  ) {
    this.incorrectBlocksForDrops = incorrectBlocksForDrops;
    this.uses = uses;
    this.speed = speed;
    this.damage = damage;
    this.enchantmentValue = enchantmentValue;
    this.repairIngredient = repairIngredient;
  }

  @Override
  public int getUses() {
    return this.uses;
  }

  @Override
  public float getSpeed() {
    return this.speed;
  }

  @Override
  public float getAttackDamageBonus() {
    return this.damage;
  }

  @Override
  public TagKey<Block> getIncorrectBlocksForDrops() {
    return this.incorrectBlocksForDrops;
  }

  @Override
  public int getEnchantmentValue() {
    return this.enchantmentValue;
  }

  @Override
  public Ingredient getRepairIngredient() {
    return this.repairIngredient.get();
  }
}
