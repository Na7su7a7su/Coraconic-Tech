/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.fluid;

import aestastel.coraconic.common.energy.EnergyFaceMode;
import aestastel.coraconic.common.energy.EnergyRelativeFace;
import net.minecraft.core.Direction;
import org.jetbrains.annotations.Nullable;

/**
 * 支持独立于能量/物品之外按相对面配置流体输入/输出模式的方块实体接口。
 *
 * <p>适用于同时拥有多种面配置分栏（如能量 + 物品 + 流体）的机器。
 *
 * <p>Contract for block entities supporting per-relative-face fluid I/O
 * configuration independently of energy/item face modes.
 */
public interface FluidIOConfigurable {

  /** {@return 当前方块的水平朝向，默认朝北} */
  Direction getFacing();

  /** {@return 指定相对面的流体传输模式} */
  EnergyFaceMode getRelativeFluidFaceMode(EnergyRelativeFace face);

  /** 设置指定相对面的流体传输模式。 */
  void setRelativeFluidFaceMode(EnergyRelativeFace face, EnergyFaceMode mode);

  /** {@return 新方块或缺失 NBT 时使用的默认流体模式} */
  default EnergyFaceMode getDefaultFluidFaceMode() {
    return EnergyFaceMode.INPUT;
  }

  /** {@return 该机器的流体面是否允许切换到指定模式} */
  default boolean allowsFluidMode(EnergyFaceMode mode) {
    return true;
  }

  /** {@return 指定相对面的流体传输是否允许切换到指定模式} */
  default boolean allowsFluidMode(
    EnergyRelativeFace face,
    EnergyFaceMode mode
  ) {
    return allowsFluidMode(mode);
  }

  /** {@return 指定世界坐标方向的流体传输模式；{@code null} 表示不区分面} */
  default EnergyFaceMode getFluidFaceMode(@Nullable Direction side) {
    if (side == null) {
      return getDefaultFluidFaceMode();
    }
    return getRelativeFluidFaceMode(
      EnergyRelativeFace.fromWorldDirection(side, getFacing())
    );
  }

  /** 设置指定世界坐标方向的流体传输模式（自动映射为相对面）。 */
  default void setFluidFaceMode(Direction side, EnergyFaceMode mode) {
    setRelativeFluidFaceMode(
      EnergyRelativeFace.fromWorldDirection(side, getFacing()),
      mode
    );
  }

  /** 按允许的模式顺序切换指定相对面的流体模式，并返回新模式。 */
  default EnergyFaceMode cycleRelativeFluidFaceMode(
    EnergyRelativeFace face,
    boolean reverse
  ) {
    EnergyFaceMode candidate = getRelativeFluidFaceMode(face);
    for (int step = 0; step < EnergyFaceMode.values().length; step++) {
      candidate = reverse ? candidate.previous() : candidate.next();
      if (allowsFluidMode(face, candidate)) {
        setRelativeFluidFaceMode(face, candidate);
        return candidate;
      }
    }
    return getRelativeFluidFaceMode(face);
  }

  /** 按世界面切换流体模式并返回新模式。 */
  default EnergyFaceMode cycleFluidFaceMode(Direction side, boolean reverse) {
    return cycleRelativeFluidFaceMode(
      EnergyRelativeFace.fromWorldDirection(side, getFacing()),
      reverse
    );
  }
}
