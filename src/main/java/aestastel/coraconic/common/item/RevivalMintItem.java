/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.item;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/**
 * 复活薄荷（Revival Mint）：
 * 薄荷绿色透明小片晶体食物，食用速度与干海带一致（16 ticks / 0.8s），
 * 满饱食度亦可食用，食用后施加 5 秒物品冷却。
 */
public class RevivalMintItem extends Item {

  /** 食用后的物品冷却时间：5 秒（100 ticks）。 */
  public static final int COOLDOWN_TICKS = 5 * 20;

  /** 瞬间治疗 XII 的等级索引（amplifier = level - 1 = 11）。 */
  public static final int INSTANT_HEALTH_AMPLIFIER = 11;

  /**
   * 复活薄荷食物属性：
   * - 营养值 4，饱和度倍率 1.2F（与原版金苹果一致），满饱食度可食用
   * - fast()：0.8 秒（16 ticks），与干海带（Foods.DRIED_KELP）完全一致
   * - 持续效果（瞬间治疗 XII 在 {@link #finishUsingItem} 中即时触发，确保当 tick 生效）：
   *   - 20s 生命恢复 V（400 ticks, amplifier 4）
   *   - 120s 伤害吸收 X（2400 ticks, amplifier 9）
   *   - 120s 抗火 I（2400 ticks, amplifier 0）
   *   - 120s 抗性提升 III（2400 ticks, amplifier 2）
   */
  public static final FoodProperties FOOD_PROPERTIES =
    new FoodProperties.Builder()
      .nutrition(4)
      .saturationModifier(1.2F)
      .alwaysEdible()
      .fast()
      .effect(
        () -> new MobEffectInstance(MobEffects.REGENERATION, 20 * 20, 4),
        1.0F
      )
      .effect(
        () -> new MobEffectInstance(MobEffects.ABSORPTION, 120 * 20, 9),
        1.0F
      )
      .effect(
        () -> new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 120 * 20, 0),
        1.0F
      )
      .effect(
        () -> new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 120 * 20, 2),
        1.0F
      )
      .build();

  public RevivalMintItem(Properties properties) {
    super(properties);
  }

  @Override
  public InteractionResultHolder<ItemStack> use(
    Level level,
    Player player,
    InteractionHand usedHand
  ) {
    ItemStack stack = player.getItemInHand(usedHand);
    if (player.getCooldowns().isOnCooldown(this)) {
      return InteractionResultHolder.fail(stack);
    }
    return super.use(level, player, usedHand);
  }

  @Override
  public ItemStack finishUsingItem(
    ItemStack stack,
    Level level,
    LivingEntity livingEntity
  ) {
    ItemStack result = super.finishUsingItem(stack, level, livingEntity);
    if (!level.isClientSide) {
      MobEffects.HEAL
        .value()
        .applyInstantenousEffect(
          livingEntity,
          livingEntity,
          livingEntity,
          INSTANT_HEALTH_AMPLIFIER,
          1.0D
        );
    }
    if (livingEntity instanceof Player player) {
      player.getCooldowns().addCooldown(this, COOLDOWN_TICKS);
    }
    return result;
  }

  @Override
  public void appendHoverText(
    ItemStack stack,
    TooltipContext context,
    List<Component> tooltipComponents,
    TooltipFlag tooltipFlag
  ) {
    super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
    tooltipComponents.add(
      Component.translatable("tooltip.coraconic.revival_mint.cooldown")
        .withStyle(ChatFormatting.AQUA)
    );
  }
}
