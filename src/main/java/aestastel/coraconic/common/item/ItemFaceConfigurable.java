/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.item;

import aestastel.coraconic.common.energy.EnergyFaceMode;
import aestastel.coraconic.common.energy.EnergyRelativeFace;
import net.minecraft.core.Direction;
import org.jetbrains.annotations.Nullable;

/**
 * 支持按相对面（上下左右前后）配置物品输入/输出模式的方块实体接口。
 *
 * <p>复用 {@link EnergyFaceMode}（输入/输出/双向/阻断）与 {@link EnergyRelativeFace}
 * 映射规则，使工作机器的 GUI 物品分栏与 {@link net.neoforged.neoforge.capabilities.Capabilities.ItemHandler#BLOCK}
 * 共用同一套面模式状态。
 *
 * <p>Contract for block entities supporting per-relative-face item I/O
 * configuration (input, output, input/output, blocked).
 */
public interface ItemFaceConfigurable {

  /** {@return 当前方块的水平朝向，默认朝北} */
  Direction getFacing();

  /** {@return 指定相对面的物品传输模式} */
  EnergyFaceMode getRelativeItemFaceMode(EnergyRelativeFace face);

  /** 设置指定相对面的物品传输模式。 */
  void setRelativeItemFaceMode(EnergyRelativeFace face, EnergyFaceMode mode);

  /** {@return 新方块或缺失 NBT 时使用的默认物品模式} */
  default EnergyFaceMode getDefaultItemFaceMode() {
    return EnergyFaceMode.INPUT_OUTPUT;
  }

  /** {@return 指定世界坐标方向的物品传输模式；{@code null} 表示不区分面} */
  default EnergyFaceMode getItemFaceMode(@Nullable Direction side) {
    if (side == null) {
      return getDefaultItemFaceMode();
    }
    return getRelativeItemFaceMode(
      EnergyRelativeFace.fromWorldDirection(side, getFacing())
    );
  }

  /** 设置指定世界坐标方向的物品传输模式（自动映射为相对面）。 */
  default void setItemFaceMode(Direction side, EnergyFaceMode mode) {
    setRelativeItemFaceMode(
      EnergyRelativeFace.fromWorldDirection(side, getFacing()),
      mode
    );
  }

  /** 按顺序切换指定相对面的物品模式并返回新模式。 */
  default EnergyFaceMode cycleRelativeItemFaceMode(
    EnergyRelativeFace face,
    boolean reverse
  ) {
    EnergyFaceMode current = getRelativeItemFaceMode(face);
    EnergyFaceMode next = reverse ? current.previous() : current.next();
    setRelativeItemFaceMode(face, next);
    return next;
  }

  /** 按世界面切换物品模式并返回新模式。 */
  default EnergyFaceMode cycleItemFaceMode(Direction side, boolean reverse) {
    return cycleRelativeItemFaceMode(
      EnergyRelativeFace.fromWorldDirection(side, getFacing()),
      reverse
    );
  }
}
