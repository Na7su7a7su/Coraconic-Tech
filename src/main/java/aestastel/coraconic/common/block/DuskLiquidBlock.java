/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.block;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;

/**
 * 黄昏流体方块：
 * <ul>
 *   <li>所有进入的生物均获得发光（Glowing）；</li>
 *   <li>亡灵生物（{@link EntityTypeTags#UNDEAD}）每秒（20 tick）受到 1 点魔法伤害；</li>
 *   <li>非亡灵生物获得生命恢复 I（Regeneration I，在剩余时长降至 {@code <= 25 tick} 时续期至 {@code 75 tick}，避免重置 50 tick 回血周期）。</li>
 * </ul>
 */
public class DuskLiquidBlock extends LiquidBlock {

  public static final float UNDEAD_DAMAGE = 1.0F;
  public static final long UNDEAD_DAMAGE_INTERVAL_TICKS = 20L;

  private static final int GLOWING_DURATION_TICKS = 80;
  private static final int GLOWING_REFRESH_THRESHOLD = 40;
  private static final int REGEN_DURATION_TICKS = 75;
  private static final int REGEN_REFRESH_THRESHOLD = 25;

  private static final Map<LivingEntity, Long> LAST_UNDEAD_DAMAGE_TICK =
    Collections.synchronizedMap(new WeakHashMap<>());

  public DuskLiquidBlock(FlowingFluid fluid, Properties properties) {
    super(fluid, properties);
  }

  @Override
  protected void entityInside(
    BlockState state,
    Level level,
    BlockPos pos,
    Entity entity
  ) {
    super.entityInside(state, level, pos, entity);
    if (level.isClientSide || !(entity instanceof LivingEntity living)) {
      return;
    }
    if (!living.isAlive()) {
      return;
    }
    if (living instanceof Player player && player.isSpectator()) {
      return;
    }
    float fluidHeight = state.getFluidState().getHeight(level, pos);
    if (fluidHeight <= 0.0F || living.getY() >= pos.getY() + fluidHeight) {
      return;
    }
    applyDuskEffects(level, living);
  }

  public static void applyDuskEffects(Level level, Entity entity) {
    if (level.isClientSide || !(entity instanceof LivingEntity living)) {
      return;
    }
    if (!living.isAlive()) {
      return;
    }
    if (living instanceof Player player && player.isSpectator()) {
      return;
    }

    MobEffectInstance glowing = living.getEffect(MobEffects.GLOWING);
    if (glowing == null || glowing.getDuration() <= GLOWING_REFRESH_THRESHOLD) {
      living.addEffect(
        new MobEffectInstance(
          MobEffects.GLOWING,
          GLOWING_DURATION_TICKS,
          0,
          true,
          true
        )
      );
    }

    if (living.getType().is(EntityTypeTags.UNDEAD)) {
      long now = level.getGameTime();
      Long prev = LAST_UNDEAD_DAMAGE_TICK.get(living);
      if (
        prev == null ||
        now < prev ||
        (now - prev) >= UNDEAD_DAMAGE_INTERVAL_TICKS
      ) {
        if (living.hurt(level.damageSources().magic(), UNDEAD_DAMAGE)) {
          LAST_UNDEAD_DAMAGE_TICK.put(living, now);
        }
      }
      return;
    }

    MobEffectInstance regen = living.getEffect(MobEffects.REGENERATION);
    if (
      regen == null ||
      (regen.getAmplifier() == 0 &&
        regen.getDuration() <= REGEN_REFRESH_THRESHOLD)
    ) {
      living.addEffect(
        new MobEffectInstance(
          MobEffects.REGENERATION,
          REGEN_DURATION_TICKS,
          0,
          true,
          true
        )
      );
    }
  }
}
