/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.item;

import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

/**
 * 黄昏瓶（250 mB 黄昏流体）：
 * <ul>
 *   <li>可直接饮用，赋予生命恢复 V（30s）、发光（60s）、夜视（3 分钟）、抗性提升 II（30s）并返还玻璃瓶；</li>
 *   <li>具备 250 mB 流体容器能力，可直接放入流体结晶器转化为黄昏羽毛或导入流体储罐，亦可与炼药锅交互。</li>
 * </ul>
 */
public class DuskBottleItem extends Item {

  private static final int DRINK_DURATION = 32;
  private static final int REGEN_TICKS = 30 * 20;
  private static final int GLOWING_TICKS = 60 * 20;
  private static final int NIGHT_VISION_TICKS = 3 * 60 * 20;
  private static final int RESISTANCE_TICKS = 30 * 20;

  public DuskBottleItem(Properties properties) {
    super(properties);
  }

  @Override
  public ItemStack finishUsingItem(
    ItemStack stack,
    Level level,
    LivingEntity entityLiving
  ) {
    super.finishUsingItem(stack, level, entityLiving);
    if (entityLiving instanceof ServerPlayer serverPlayer) {
      CriteriaTriggers.CONSUME_ITEM.trigger(serverPlayer, stack);
      serverPlayer.awardStat(Stats.ITEM_USED.get(this));
    }

    if (!level.isClientSide) {
      entityLiving.addEffect(
        new MobEffectInstance(MobEffects.REGENERATION, REGEN_TICKS, 4)
      );
      entityLiving.addEffect(
        new MobEffectInstance(MobEffects.GLOWING, GLOWING_TICKS, 0)
      );
      entityLiving.addEffect(
        new MobEffectInstance(MobEffects.NIGHT_VISION, NIGHT_VISION_TICKS, 0)
      );
      entityLiving.addEffect(
        new MobEffectInstance(
          MobEffects.DAMAGE_RESISTANCE,
          RESISTANCE_TICKS,
          1
        )
      );
    }

    if (stack.isEmpty()) {
      return new ItemStack(Items.GLASS_BOTTLE);
    }
    if (
      entityLiving instanceof Player player &&
      !player.getAbilities().instabuild
    ) {
      stack.shrink(1);
      ItemStack bottle = new ItemStack(Items.GLASS_BOTTLE);
      if (stack.isEmpty()) {
        return bottle;
      }
      if (!player.getInventory().add(bottle)) {
        player.drop(bottle, false);
      }
    }
    return stack;
  }

  @Override
  public int getUseDuration(ItemStack stack, LivingEntity entity) {
    return DRINK_DURATION;
  }

  @Override
  public UseAnim getUseAnimation(ItemStack stack) {
    return UseAnim.DRINK;
  }

  @Override
  public SoundEvent getDrinkingSound() {
    return SoundEvents.GENERIC_DRINK;
  }

  @Override
  public SoundEvent getEatingSound() {
    return SoundEvents.GENERIC_DRINK;
  }

  @Override
  public InteractionResultHolder<ItemStack> use(
    Level level,
    Player player,
    InteractionHand hand
  ) {
    return ItemUtils.startUsingInstantly(level, player, hand);
  }
}
