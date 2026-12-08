/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.menu;

import aestastel.coraconic.common.machine.upgrade.MachineUpgradeType;

/**
 * 支持机器插件悬浮窗口的容器菜单接口。
 *
 * <p>工作机器菜单实现该接口后，{@link aestastel.coraconic.client.screen.widget.EnergyConfigurableScreen}
 * 会自动在 GUI 左侧 {@code I/O} 按钮下方渲染插件按钮与悬浮加装/取出窗口。
 *
 * <p>Container-menu contract for working machines supporting the floating
 * upgrade plugin popup.
 */
public interface MachineUpgradeMenu {

  int UPGRADE_DATA_COUNT = MachineUpgradeType.COUNT;
  /** 菜单按钮 ID 偏移：避开能量面（0..11）与物品面（12..23）。 */
  int EXTRACT_BUTTON_OFFSET = 24;

  /** {@return 当前客户端同步到的指定升级项已安装数量} */
  int getUpgradeCount(MachineUpgradeType type);

  /** 切换悬浮插件窗口中加装槽与取出槽的激活可见状态。 */
  void setUpgradePopupVisible(boolean visible);

  /** {@return 取出指定升级项对应的菜单按钮 ID} */
  default int extractUpgradeButtonId(MachineUpgradeType type) {
    return EXTRACT_BUTTON_OFFSET + type.ordinal();
  }
}
