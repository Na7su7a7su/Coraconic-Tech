/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.mixin;

import aestastel.coraconic.common.suite.SuiteEventHooks;
import aestastel.coraconic.common.suite.augment.AntiAdaptationAugment;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 在 {@link Player#attack(Entity)} 的入口与出口包裹反适应结算，
 * 即使目标重写 {@code hurt()} 直接返回 {@code false}、提前截断伤害或跳过
 * {@code LivingIncomingDamageEvent} / {@code LivingDamageEvent}，仍能精确获取
 * 攻击前血量与真实预期伤害并执行保底差值补扣。
 */
@Mixin(Player.class)
public abstract class PlayerAntiAdaptationMixin {

  @Unique
  private boolean coraconic$antiAdaptActive;

  @Unique
  private int coraconic$antiAdaptTargetId;

  @Unique
  private float coraconic$antiAdaptHpBefore;

  @Unique
  private float coraconic$antiAdaptIntended;

  @Inject(method = "attack", at = @At("HEAD"))
  private void coraconic$onAttackHead(Entity target, CallbackInfo ci) {
    this.coraconic$antiAdaptActive = false;
    Player self = (Player) (Object) this;
    if (
      self.level().isClientSide() ||
      !(target instanceof LivingEntity living) ||
      !living.isAlive() ||
      living.isInvulnerable()
    ) {
      return;
    }
    ItemStack weapon = self.getMainHandItem();
    if (!AntiAdaptationAugment.isActiveOn(weapon)) {
      return;
    }

    float baseDamage = (float) self.getAttributeValue(
      Attributes.ATTACK_DAMAGE
    );
    float strengthScale = self.getAttackStrengthScale(0.5F);
    float intended = baseDamage * (0.2F + strengthScale * strengthScale * 0.8F);
    if (intended <= 0.0F) {
      return;
    }

    this.coraconic$antiAdaptActive = true;
    this.coraconic$antiAdaptTargetId = living.getId();
    this.coraconic$antiAdaptHpBefore = living.getHealth();
    this.coraconic$antiAdaptIntended = intended;
    SuiteEventHooks.beginPlayerAntiAdaptation(
      living.getId(),
      this.coraconic$antiAdaptHpBefore,
      intended
    );
  }

  @Inject(method = "attack", at = @At("TAIL"))
  private void coraconic$onAttackTail(Entity target, CallbackInfo ci) {
    if (!this.coraconic$antiAdaptActive) {
      return;
    }
    this.coraconic$antiAdaptActive = false;
    Player self = (Player) (Object) this;
    if (
      self.level().isClientSide() ||
      !(target instanceof LivingEntity living) ||
      living.getId() != this.coraconic$antiAdaptTargetId
    ) {
      SuiteEventHooks.finishPlayerAntiAdaptation(
        this.coraconic$antiAdaptTargetId,
        null,
        null
      );
      return;
    }
    DamageSource source = self.damageSources().playerAttack(self);
    SuiteEventHooks.finishPlayerAntiAdaptation(
      living.getId(),
      living,
      source
    );
  }
}
