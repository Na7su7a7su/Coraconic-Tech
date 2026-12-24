/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.suite.augment;

import aestastel.coraconic.CoraconicTech;
import aestastel.coraconic.common.item.ModDataComponents;
import aestastel.coraconic.common.suite.EquipmentSuiteData;
import aestastel.coraconic.common.suite.InstalledAugmentEntry;
import aestastel.coraconic.common.suite.SuiteAugment;
import aestastel.coraconic.common.suite.SuiteMaterialTier;
import aestastel.coraconic.common.suite.SuiteTargetCategory;
import aestastel.coraconic.mixin.LivingEntityHealthAccessor;
import java.util.Set;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/**
 * 反适应增强模块（单类别，武器/工具专属，单槽上限 1 个）：
 * 采用「后置差值补扣 + 强制保底真伤」机制（零第三方依赖）：
 * <ul>
 *   <li>排除真无敌（{@link LivingEntity#isInvulnerable()}）；</li>
 *   <li>当实际扣血 {@code actual < intended * FLOOR_RATIO}（含叠满 100% 适应性导致 {@code actual == 0}）时，
 *       直接补扣差值 {@code missing = intended * FLOOR_RATIO - actual}；</li>
 *   <li>血量充足时调用 {@code setHealth}，若目标重写 {@code setHealth} 拦截则直写 {@code LivingEntity.DATA_HEALTH_ID}；</li>
 *   <li>足以致死时先压至 {@code 1.0F}、清零 {@code invulnerableTime}，再用携带
 *       {@code BYPASSES_INVULNERABILITY}（{@link DamageTypes#GENERIC_KILL}）且保留玩家归属的伤害源完成正常击杀、掉落与统计。</li>
 * </ul>
 */
public final class AntiAdaptationAugment implements SuiteAugment {

  public static final int ACCENT_COLOR_RGB = 0xBA76F9;
  /** 保底穿透系数（0.6F..1.0F，当前 1.0F 即 100% 保底穿透）。 */
  public static final float FLOOR_RATIO = 1.0F;
  public static final String CONFLICT_GROUP = "anti_adaptation";
  private static final Set<SuiteTargetCategory> CATEGORIES = Set.of(
    SuiteTargetCategory.WEAPON,
    SuiteTargetCategory.TOOL
  );

  public static final AntiAdaptationAugment INSTANCE =
    new AntiAdaptationAugment();

  private final ResourceLocation id = ResourceLocation.fromNamespaceAndPath(
    CoraconicTech.MODID,
    "anti_adaptation_module"
  );

  private AntiAdaptationAugment() {}

  /**
   * 判断指定装备上是否已安装且开启了反适应模块。
   */
  public static boolean isActiveOn(ItemStack stack) {
    if (stack.isEmpty()) {
      return false;
    }
    EquipmentSuiteData data = stack.get(
      ModDataComponents.EQUIPMENT_SUITE.get()
    );
    if (data == null || !data.hasAnyAugment()) {
      return false;
    }
    ResourceLocation targetId = INSTANCE.id();
    for (InstalledAugmentEntry entry : data.installedEntries()) {
      if (entry.enabled() && targetId.equals(entry.augmentId())) {
        return true;
      }
    }
    return false;
  }

  /**
   * 计算本次命中应当补扣的强制保底差值伤害（不依赖 {@code actual > 0}，
   * 以便同时反制 100% 适应性导致的 {@code actual == 0}）。
   */
  public static float computeBackfill(
    float hpBefore,
    float hpAfter,
    float intendedDamage
  ) {
    if (intendedDamage <= 0.0F) {
      return 0.0F;
    }
    float floorTarget = intendedDamage * FLOOR_RATIO;
    float actual = hpBefore - hpAfter;
    if (actual < 0.0F) {
      actual = 0.0F;
    }
    if (actual >= floorTarget) {
      return 0.0F;
    }
    return floorTarget - actual;
  }

  /**
   * 写入目标生命值；若目标重写 {@code setHealth} 拒绝或截断降低，则回退直写
   * {@code LivingEntity.DATA_HEALTH_ID}。
   */
  public static void forceSetHealth(LivingEntity target, float newHp) {
    float clamped = newHp < 0.0F ? 0.0F : Math.min(newHp, target.getMaxHealth());
    target.setHealth(clamped);
    if (target.getHealth() > clamped + 0.001F) {
      target
        .getEntityData()
        .set(LivingEntityHealthAccessor.coraconic$getDataHealthId(), clamped);
    }
  }

  /**
   * 构造带 {@code DamageTypeTags.BYPASSES_INVULNERABILITY} 且保留原攻击者/玩家归属的终结伤害源。
   */
  private static DamageSource createAttributedBypassSource(
    LivingEntity target,
    DamageSource original
  ) {
    var holder = target
      .level()
      .registryAccess()
      .lookupOrThrow(Registries.DAMAGE_TYPE)
      .getOrThrow(DamageTypes.GENERIC_KILL);
    return new DamageSource(
      holder,
      original.getDirectEntity(),
      original.getEntity()
    );
  }

  /**
   * 执行「后置差值补扣 + 强制保底真伤」结算：
   * 仅当目标存活且 {@code !target.isInvulnerable()} 时生效。
   *
   * @return 实际补扣的伤害值（未触发返回 {@code 0}）
   */
  public static float applyPostDamageBackfill(
    LivingEntity target,
    DamageSource source,
    float hpBefore,
    float intendedDamage
  ) {
    if (
      !target.isAlive() ||
      target.level().isClientSide() ||
      target.isInvulnerable()
    ) {
      return 0.0F;
    }
    float hpAfter = target.getHealth();
    float backfill = computeBackfill(hpBefore, hpAfter, intendedDamage);
    if (backfill <= 0.0F) {
      return 0.0F;
    }

    float remaining = hpAfter - backfill;
    if (remaining > 0.0F) {
      forceSetHealth(target, remaining);
      return backfill;
    }

    // 足以致死：压到 1.0F，清零无敌帧，补一发 BYPASSES_INVULNERABILITY 且归属玩家的伤害源
    forceSetHealth(target, 1.0F);
    target.invulnerableTime = 0;
    DamageSource killSource = createAttributedBypassSource(target, source);
    target.hurt(killSource, Float.MAX_VALUE);
    if (target.isAlive()) {
      forceSetHealth(target, 0.0F);
      target.die(killSource);
    }
    return hpAfter;
  }

  @Override
  public ResourceLocation id() {
    return this.id;
  }

  @Override
  public Set<SuiteTargetCategory> supportedCategories() {
    return CATEGORIES;
  }

  @Override
  public SuiteMaterialTier minCoreTier() {
    return SuiteMaterialTier.EMBERACONIC;
  }

  @Override
  public int maxStackPerSlot() {
    return 1;
  }

  @Override
  public int maxStackPerEquipment() {
    return 1;
  }

  @Override
  public String conflictGroup() {
    return CONFLICT_GROUP;
  }

  @Override
  public Component formatInstalledEntry(InstalledAugmentEntry entry) {
    return Component.translatable(
      "tooltip.coraconic.suite.augment.anti_adaptation_entry"
    );
  }
}
