/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.menu;

/**
 * 支持多线程输入槽「自动均分」开关的容器菜单契约。
 */
public interface AutoBalanceMenu {

  /** 菜单按钮 ID（避开能量面 0..11、物品面 12..23、插件取出 24..35、流体面 36..47）。 */
  int AUTO_BALANCE_BUTTON_ID = 48;

  /** {@return 当前机器是否具备多产线（大于 1 线程）从而支持自动均分} */
  default boolean hasAutoBalanceSupport() {
    return true;
  }

  /** {@return 自动均分开关当前是否开启} */
  boolean isAutoBalanceEnabled();
}
