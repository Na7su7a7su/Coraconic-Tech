/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.energy;

import net.minecraft.core.Direction;
import org.jetbrains.annotations.Nullable;

/**
 * 支持按相对面（上下左右前后）配置能量输入/输出模式的方块实体。
 *
 * <p>模式按 {@link EnergyRelativeFace} 存储，并结合方块的水平朝向映射到世界方向。
 * 配置手柄与 GUI 弹窗通过本接口读取和切换模式；能力接口通过
 * {@link EnergyFaceStorage} 按世界面动态门控。
 *
 * <p>Implemented by energy-capable block entities supporting per-relative-face
 * I/O configuration (up, down, front, back, left, right).
 */
public interface EnergyFaceConfigurable {

  /** {@return 当前方块的水平朝向，默认朝北} */
  Direction getFacing();

  /** {@return 指定相对面的模式} */
  EnergyFaceMode getRelativeFaceMode(EnergyRelativeFace face);

  /** 设置指定相对面的模式。 */
  void setRelativeFaceMode(EnergyRelativeFace face, EnergyFaceMode mode);

  /** {@return 新方块或缺失 NBT 时使用的默认模式} */
  EnergyFaceMode getDefaultFaceMode();

  /** {@return 该机器是否允许切换到指定模式} */
  default boolean allowsMode(EnergyFaceMode mode) {
    return true;
  }

  /** {@return 指定相对面是否允许切换到指定模式} */
  default boolean allowsMode(EnergyRelativeFace face, EnergyFaceMode mode) {
    return allowsMode(mode);
  }

  /**
   * {@return 该方块实体是否会在 tick 中主动执行六面能量推拉}
   *
   * <p>发电机与能量存储单元返回 {@code true}，由 {@link EnergyFaceTransfer#ownsTransfer}
   * 进行双端仲裁；被动耗能的加工机器返回 {@code false}，以便相邻发电机或能量单元
   * 始终能主动向其任意方向供能。
   */
  default boolean performsActiveEnergyTransfer() {
    return false;
  }

  /** {@return 指定世界坐标方向的模式；{@code null} 表示不区分面} */
  default EnergyFaceMode getFaceMode(@Nullable Direction side) {
    if (side == null) {
      return getDefaultFaceMode();
    }
    return getRelativeFaceMode(
      EnergyRelativeFace.fromWorldDirection(side, getFacing())
    );
  }

  /** 设置指定世界坐标方向的模式（自动映射为相对面）。 */
  default void setFaceMode(Direction side, EnergyFaceMode mode) {
    setRelativeFaceMode(
      EnergyRelativeFace.fromWorldDirection(side, getFacing()),
      mode
    );
  }

  /** 按允许的模式顺序切换指定相对面，并返回新模式。 */
  default EnergyFaceMode cycleRelativeFaceMode(
    EnergyRelativeFace face,
    boolean reverse
  ) {
    EnergyFaceMode candidate = getRelativeFaceMode(face);
    for (int step = 0; step < EnergyFaceMode.values().length; step++) {
      candidate = reverse ? candidate.previous() : candidate.next();
      if (allowsMode(face, candidate)) {
        setRelativeFaceMode(face, candidate);
        return candidate;
      }
    }
    return getRelativeFaceMode(face);
  }

  /** 按配置顺序切换指定世界面的模式，并返回新模式。 */
  default EnergyFaceMode cycleFaceMode(Direction side) {
    return cycleFaceMode(side, false);
  }

  /**
   * 按配置顺序切换指定世界面的模式；{@code reverse} 为 true 时反向切换。
   *
   * <p>Cycles the face mode in either direction and returns the new mode.
   */
  default EnergyFaceMode cycleFaceMode(Direction side, boolean reverse) {
    return cycleRelativeFaceMode(
      EnergyRelativeFace.fromWorldDirection(side, getFacing()),
      reverse
    );
  }

  /** {@return 是否至少有一个相对面的模式不是默认值} */
  default boolean hasNonDefaultFaceModes() {
    EnergyFaceMode fallback = getDefaultFaceMode();
    for (EnergyRelativeFace face : EnergyRelativeFace.values()) {
      if (getRelativeFaceMode(face) != fallback) {
        return true;
      }
    }
    return false;
  }
}
