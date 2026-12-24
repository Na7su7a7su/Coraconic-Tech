/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.mixin;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * 访问 {@link LivingEntity#DATA_HEALTH_ID}，供反适应模块在目标重写 {@code setHealth}
 * 拦截扣血时回退写入同步生命值数据项。
 */
@Mixin(LivingEntity.class)
public interface LivingEntityHealthAccessor {
  @Accessor("DATA_HEALTH_ID")
  static EntityDataAccessor<Float> coraconic$getDataHealthId() {
    throw new AssertionError();
  }
}
