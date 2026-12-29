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
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;

/**
 * 龙息流体方块：玩家（非创造/非旁观）进入龙息流体时，每 10 tick（0.5 秒）受到 6 点（3 颗心）魔法伤害
 * （{@link net.minecraft.world.damagesource.DamageSources#magic()}），对标原版末影龙吐息云。
 */
public class DragonBreathLiquidBlock extends LiquidBlock {

  public static final float MAGIC_DAMAGE = 6.0F;
  public static final long DAMAGE_INTERVAL_TICKS = 10L;

  private static final Map<Player, Long> LAST_DAMAGE_TICK =
    Collections.synchronizedMap(new WeakHashMap<>());

  public DragonBreathLiquidBlock(FlowingFluid fluid, Properties properties) {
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
    if (level.isClientSide || !(entity instanceof Player player)) {
      return;
    }
    if (player.isCreative() || player.isSpectator() || !player.isAlive()) {
      return;
    }
    float fluidHeight = state.getFluidState().getHeight(level, pos);
    if (fluidHeight <= 0.0F || player.getY() >= pos.getY() + fluidHeight) {
      return;
    }
    applyDragonBreathDamage(level, player);
  }

  public static void applyDragonBreathDamage(Level level, Entity entity) {
    if (level.isClientSide || !(entity instanceof Player player)) {
      return;
    }
    if (player.isCreative() || player.isSpectator() || !player.isAlive()) {
      return;
    }
    long now = level.getGameTime();
    Long prev = LAST_DAMAGE_TICK.get(player);
    if (prev != null && now >= prev && (now - prev) < DAMAGE_INTERVAL_TICKS) {
      return;
    }
    if (player.hurt(level.damageSources().magic(), MAGIC_DAMAGE)) {
      LAST_DAMAGE_TICK.put(player, now);
    }
  }
}
