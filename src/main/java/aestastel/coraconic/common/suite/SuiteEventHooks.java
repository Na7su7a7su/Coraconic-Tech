/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.suite;

import aestastel.coraconic.CoraconicTech;
import aestastel.coraconic.common.item.ModDataComponents;
import aestastel.coraconic.common.suite.augment.AntiAdaptationAugment;
import aestastel.coraconic.common.suite.augment.DurabilityAugment;
import aestastel.coraconic.common.suite.augment.EffectFilterAugment;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
import net.neoforged.neoforge.event.enchanting.GetEnchantmentLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * 套件增强系统集中事件分发器（当前各具体增强钩子为空实现占位，未知增强 ID 自动安全跳过）。
 */
@EventBusSubscriber(modid = CoraconicTech.MODID)
public final class SuiteEventHooks {

  private static final EquipmentSlot[] ARMOR_SLOTS = new EquipmentSlot[] {
    EquipmentSlot.HEAD,
    EquipmentSlot.CHEST,
    EquipmentSlot.LEGS,
    EquipmentSlot.FEET,
  };
  private static final ThreadLocal<Boolean> REFLECTING_GUARD =
    ThreadLocal.withInitial(() -> Boolean.FALSE);
  private static final ThreadLocal<Boolean> ANTI_ADAPTATION_GUARD =
    ThreadLocal.withInitial(() -> Boolean.FALSE);
  private static final ThreadLocal<Deque<PendingAdaptiveHit>> PENDING_HITS =
    ThreadLocal.withInitial(ArrayDeque::new);

  private static final class PendingAdaptiveHit {

    final int targetId;
    final float hpBefore;
    float intendedDamage;
    final boolean fromPlayerAttack;

    PendingAdaptiveHit(
      int targetId,
      float hpBefore,
      float intendedDamage,
      boolean fromPlayerAttack
    ) {
      this.targetId = targetId;
      this.hpBefore = hpBefore;
      this.intendedDamage = intendedDamage;
      this.fromPlayerAttack = fromPlayerAttack;
    }
  }

  public static void beginPlayerAntiAdaptation(
    int targetId,
    float hpBefore,
    float intendedDamage
  ) {
    PENDING_HITS.get().push(
      new PendingAdaptiveHit(targetId, hpBefore, intendedDamage, true)
    );
  }

  public static void finishPlayerAntiAdaptation(
    int targetId,
    @org.jetbrains.annotations.Nullable LivingEntity target,
    @org.jetbrains.annotations.Nullable
    net.minecraft.world.damagesource.DamageSource source
  ) {
    PendingAdaptiveHit matched = popPendingAdaptiveHit(targetId);
    if (
      matched == null ||
      target == null ||
      source == null ||
      !target.isAlive() ||
      target.isInvulnerable()
    ) {
      return;
    }
    if (Boolean.TRUE.equals(ANTI_ADAPTATION_GUARD.get())) {
      return;
    }
    ANTI_ADAPTATION_GUARD.set(Boolean.TRUE);
    try {
      AntiAdaptationAugment.applyPostDamageBackfill(
        target,
        source,
        matched.hpBefore,
        matched.intendedDamage
      );
    } finally {
      ANTI_ADAPTATION_GUARD.set(Boolean.FALSE);
    }
  }

  private static PendingAdaptiveHit peekPendingAdaptiveHit(int targetId) {
    Deque<PendingAdaptiveHit> stack = PENDING_HITS.get();
    for (PendingAdaptiveHit candidate : stack) {
      if (candidate.targetId == targetId) {
        return candidate;
      }
    }
    return null;
  }

  private SuiteEventHooks() {}

  @SubscribeEvent
  public static void onPlayerTick(PlayerTickEvent.Post event) {
    if (!(event.getEntity() instanceof ServerPlayer player)) {
      return;
    }
    for (EquipmentSlot slot : EquipmentSlot.values()) {
      ItemStack stack = player.getItemBySlot(slot);
      if (stack.isEmpty()) {
        continue;
      }
      EquipmentSuiteData data = stack.get(
        ModDataComponents.EQUIPMENT_SUITE.get()
      );
      if (data == null || !data.hasAnyAugment()) {
        continue;
      }
      for (InstalledAugmentEntry entry : data.installedEntries()) {
        if (!entry.enabled()) {
          continue;
        }
        SuiteAugmentRegistry
          .getById(entry.augmentId())
          .ifPresent(aug -> aug.onEquipTick(player, stack, slot, entry));
      }
    }
    EffectFilterAugment activeFilter = EffectFilterAugment.resolveHighestFilter(
      player
    );
    if (activeFilter != null) {
      activeFilter.purgeActiveEffects(player);
    }
    DurabilityAugment.tickEquippedEnergyEfficiency(player);
  }

  @SubscribeEvent(priority = EventPriority.LOWEST)
  public static void onMobEffectApplicable(MobEffectEvent.Applicable event) {
    LivingEntity entity = event.getEntity();
    if (entity.level().isClientSide()) {
      return;
    }
    EffectFilterAugment activeFilter = EffectFilterAugment.resolveHighestFilter(
      entity
    );
    if (
      activeFilter != null &&
      activeFilter.shouldFilter(event.getEffectInstance())
    ) {
      event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
    }
  }

  @SubscribeEvent
  public static void onLivingIncomingDamage(LivingIncomingDamageEvent event) {
    if (!(event.getSource().getEntity() instanceof LivingEntity attacker)) {
      return;
    }
    ItemStack weapon = attacker.getMainHandItem();
    if (weapon.isEmpty()) {
      return;
    }
    EquipmentSuiteData data = weapon.get(
      ModDataComponents.EQUIPMENT_SUITE.get()
    );
    if (data == null || !data.hasAnyAugment()) {
      return;
    }
    for (InstalledAugmentEntry entry : data.installedEntries()) {
      if (!entry.enabled()) {
        continue;
      }
      SuiteAugmentRegistry
        .getById(entry.augmentId())
        .ifPresent(aug -> aug.onAttackEntity(event, weapon, entry));
    }
  }

  @SubscribeEvent
  public static void onBlockBreak(BlockEvent.BreakEvent event) {
    if (event.getPlayer() == null) {
      return;
    }
    ItemStack tool = event.getPlayer().getMainHandItem();
    if (tool.isEmpty()) {
      return;
    }
    EquipmentSuiteData data = tool.get(ModDataComponents.EQUIPMENT_SUITE.get());
    if (data == null || !data.hasAnyAugment()) {
      return;
    }
    for (InstalledAugmentEntry entry : data.installedEntries()) {
      if (!entry.enabled()) {
        continue;
      }
      SuiteAugmentRegistry
        .getById(entry.augmentId())
        .ifPresent(aug -> aug.onBreakBlock(event, tool, entry));
    }
  }

  @SubscribeEvent(priority = EventPriority.LOWEST)
  public static void onBreakSpeed(PlayerEvent.BreakSpeed event) {
    ItemStack tool = event.getEntity().getMainHandItem();
    if (tool.isEmpty()) {
      return;
    }
    EquipmentSuiteData data = tool.get(ModDataComponents.EQUIPMENT_SUITE.get());
    if (data == null || !data.hasAnyAugment()) {
      return;
    }
    for (InstalledAugmentEntry entry : data.installedEntries()) {
      if (!entry.enabled()) {
        continue;
      }
      SuiteAugmentRegistry
        .getById(entry.augmentId())
        .ifPresent(aug -> aug.onBreakSpeed(event, tool, entry));
    }
  }

  @SubscribeEvent(priority = EventPriority.LOWEST)
  public static void onGetEnchantmentLevel(GetEnchantmentLevelEvent event) {
    ItemStack stack = event.getStack();
    if (stack.isEmpty()) {
      return;
    }
    EquipmentSuiteData data = stack.get(
      ModDataComponents.EQUIPMENT_SUITE.get()
    );
    if (data == null || !data.hasAnyAugment()) {
      return;
    }
    for (InstalledAugmentEntry entry : data.installedEntries()) {
      if (!entry.enabled()) {
        continue;
      }
      SuiteAugmentRegistry
        .getById(entry.augmentId())
        .ifPresent(aug -> aug.onGetEnchantmentLevel(event, stack, entry));
    }
  }

  @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true)
  public static void onArmorIncomingDamageReflection(
    LivingIncomingDamageEvent event
  ) {
    LivingEntity victim = event.getEntity();
    if (
      victim.level().isClientSide() ||
      Boolean.TRUE.equals(REFLECTING_GUARD.get()) ||
      event.getSource().is(DamageTypes.THORNS)
    ) {
      return;
    }
    if (
      !(event.getSource().getEntity() instanceof LivingEntity attacker) ||
      attacker == victim ||
      !attacker.isAlive()
    ) {
      return;
    }
    float originalAmount = event.getOriginalAmount();
    float currentAmount = event.getAmount();
    float reflectBase = currentAmount > originalAmount
      ? currentAmount
      : originalAmount;
    if (reflectBase <= 0.0F) {
      return;
    }

    float totalReflectRatio = 0.0F;
    for (EquipmentSlot slot : ARMOR_SLOTS) {
      ItemStack armorStack = victim.getItemBySlot(slot);
      if (armorStack.isEmpty()) {
        continue;
      }
      EquipmentSuiteData data = armorStack.get(
        ModDataComponents.EQUIPMENT_SUITE.get()
      );
      if (data == null || !data.hasAnyAugment()) {
        continue;
      }
      for (InstalledAugmentEntry entry : data.installedEntries()) {
        if (!entry.enabled()) {
          continue;
        }
        var augOpt = SuiteAugmentRegistry.getById(entry.augmentId());
        if (augOpt.isPresent()) {
          totalReflectRatio +=
            augOpt.get().damageReflectionRatio(armorStack, entry);
        }
      }
    }
    if (totalReflectRatio <= 0.0F) {
      return;
    }

    float reflectedDamage = reflectBase * totalReflectRatio;
    if (reflectedDamage <= 0.0F) {
      return;
    }
    REFLECTING_GUARD.set(Boolean.TRUE);
    try {
      attacker.hurt(victim.damageSources().thorns(victim), reflectedDamage);
    } finally {
      REFLECTING_GUARD.set(Boolean.FALSE);
    }
  }

  @SubscribeEvent(priority = EventPriority.HIGHEST)
  public static void onAntiAdaptationRecord(LivingIncomingDamageEvent event) {
    if (Boolean.TRUE.equals(ANTI_ADAPTATION_GUARD.get())) {
      return;
    }
    LivingEntity target = event.getEntity();
    if (
      target.level().isClientSide() ||
      !target.isAlive() ||
      target.isInvulnerable()
    ) {
      return;
    }
    float intended = Math.max(event.getOriginalAmount(), event.getAmount());
    // 若外层 Player#attack 已建帧，则仅上调真实预期伤害（包含暴击、附魔等加成），交由 attack TAIL 统一结算
    PendingAdaptiveHit existing = peekPendingAdaptiveHit(target.getId());
    if (existing != null && existing.fromPlayerAttack) {
      if (intended > existing.intendedDamage) {
        existing.intendedDamage = intended;
      }
      return;
    }
    if (!(event.getSource().getEntity() instanceof LivingEntity attacker)) {
      return;
    }
    ItemStack weapon = attacker.getMainHandItem();
    if (!AntiAdaptationAugment.isActiveOn(weapon)) {
      return;
    }
    if (intended <= 0.0F) {
      return;
    }
    PENDING_HITS.get().push(
      new PendingAdaptiveHit(target.getId(), target.getHealth(), intended, false)
    );
  }

  @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true)
  public static void onAntiAdaptationCanceledFallback(
    LivingIncomingDamageEvent event
  ) {
    if (!event.isCanceled() || Boolean.TRUE.equals(ANTI_ADAPTATION_GUARD.get())) {
      return;
    }
    LivingEntity target = event.getEntity();
    if (target.level().isClientSide() || !target.isAlive()) {
      return;
    }
    PendingAdaptiveHit existing = peekPendingAdaptiveHit(target.getId());
    if (existing == null || existing.fromPlayerAttack) {
      return;
    }
    PendingAdaptiveHit matched = popPendingAdaptiveHit(target.getId());
    if (matched == null || target.isInvulnerable()) {
      return;
    }
    ANTI_ADAPTATION_GUARD.set(Boolean.TRUE);
    try {
      AntiAdaptationAugment.applyPostDamageBackfill(
        target,
        event.getSource(),
        matched.hpBefore,
        matched.intendedDamage
      );
    } finally {
      ANTI_ADAPTATION_GUARD.set(Boolean.FALSE);
    }
  }

  private static PendingAdaptiveHit popPendingAdaptiveHit(int targetId) {
    Deque<PendingAdaptiveHit> stack = PENDING_HITS.get();
    if (stack.isEmpty()) {
      return null;
    }
    if (stack.peek().targetId == targetId) {
      return stack.pop();
    }
    var it = stack.iterator();
    while (it.hasNext()) {
      PendingAdaptiveHit candidate = it.next();
      if (candidate.targetId == targetId) {
        it.remove();
        return candidate;
      }
    }
    return null;
  }

  @SubscribeEvent(priority = EventPriority.LOWEST)
  public static void onLivingDamagePost(LivingDamageEvent.Post event) {
    LivingEntity victim = event.getEntity();
    if (victim.level().isClientSide()) {
      return;
    }
    // 后置差值补扣 + 强制保底真伤（若由 Player#attack 托管则留待 attack TAIL 统一结算，避免重复补扣）
    if (!Boolean.TRUE.equals(ANTI_ADAPTATION_GUARD.get())) {
      PendingAdaptiveHit existing = peekPendingAdaptiveHit(victim.getId());
      if (existing != null && !existing.fromPlayerAttack) {
        PendingAdaptiveHit matched = popPendingAdaptiveHit(victim.getId());
        if (matched != null) {
          ANTI_ADAPTATION_GUARD.set(Boolean.TRUE);
          try {
            AntiAdaptationAugment.applyPostDamageBackfill(
              victim,
              event.getSource(),
              matched.hpBefore,
              matched.intendedDamage
            );
          } finally {
            ANTI_ADAPTATION_GUARD.set(Boolean.FALSE);
          }
        }
      }
    }
    for (EquipmentSlot slot : ARMOR_SLOTS) {
      ItemStack armorStack = victim.getItemBySlot(slot);
      if (armorStack.isEmpty()) {
        continue;
      }
      EquipmentSuiteData data = armorStack.get(
        ModDataComponents.EQUIPMENT_SUITE.get()
      );
      if (data == null || !data.hasAnyAugment()) {
        continue;
      }
      for (InstalledAugmentEntry entry : data.installedEntries()) {
        if (!entry.enabled()) {
          continue;
        }
        SuiteAugmentRegistry
          .getById(entry.augmentId())
          .ifPresent(aug ->
            aug.onArmorDamaged(event, victim, armorStack, slot, entry)
          );
      }
    }
  }

  @SubscribeEvent(priority = EventPriority.LOWEST)
  public static void onItemAttributeModifiers(
    ItemAttributeModifierEvent event
  ) {
    ItemStack stack = event.getItemStack();
    if (stack.isEmpty()) {
      return;
    }
    EquipmentSuiteData data = stack.get(
      ModDataComponents.EQUIPMENT_SUITE.get()
    );
    if (data == null || !data.hasAnyAugment()) {
      return;
    }
    List<InstalledAugmentEntry> entries = data.installedEntries();
    if (entries.size() == 1) {
      InstalledAugmentEntry entry = entries.get(0);
      if (entry.enabled()) {
        SuiteAugmentRegistry
          .getById(entry.augmentId())
          .ifPresent(aug -> aug.collectAttributeModifiers(event, stack, entry));
      }
      return;
    }
    record OrderedAugment(SuiteAugment augment, InstalledAugmentEntry entry) {}
    List<OrderedAugment> ordered = new ArrayList<>(entries.size());
    for (InstalledAugmentEntry entry : entries) {
      if (!entry.enabled()) {
        continue;
      }
      SuiteAugmentRegistry
        .getById(entry.augmentId())
        .ifPresent(aug -> ordered.add(new OrderedAugment(aug, entry)));
    }
    ordered.sort(
      Comparator.comparingInt(o -> o.augment().attributeModifierOrder())
    );
    for (OrderedAugment item : ordered) {
      item.augment().collectAttributeModifiers(event, stack, item.entry());
    }
  }
}
