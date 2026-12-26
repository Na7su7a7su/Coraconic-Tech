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
import net.minecraft.world.inventory.Slot;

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

  int UPGRADE_DATA_COUNT = MachineUpgradeType.COUNT + 1;
  int SUPPORTED_MASK_INDEX = MachineUpgradeType.COUNT;
  /** 菜单按钮 ID 偏移：避开能量面（0..11）与物品面（12..23）。 */
  int EXTRACT_BUTTON_OFFSET = 24;
  /** 同步插件悬浮窗口打开/关闭状态的菜单按钮 ID（避开 0..48 已有按钮区间）。 */
  int POPUP_OPEN_BUTTON_ID = 50;
  int POPUP_CLOSE_BUTTON_ID = 51;

  /** {@return 当前客户端同步到的指定升级项已安装数量} */
  int getUpgradeCount(MachineUpgradeType type);

  /** {@return 当前机器是否支持该类型的升级插件} */
  boolean supportsUpgrade(MachineUpgradeType type);

  /** 切换悬浮插件窗口中加装槽与取出槽的激活可见状态。 */
  void setUpgradePopupVisible(boolean visible);

  /** 按当前悬浮窗相对主 GUI 原点的偏移更新加装槽与取出槽位置。 */
  void setUpgradePopupPosition(int panelRelX, int panelRelY);

  /** {@return 插件悬浮窗加装槽} */
  Slot getUpgradeInstallSlot();

  /** {@return 插件悬浮窗取出槽} */
  Slot getUpgradeExtractSlot();

  /** {@return 是否启用左侧插件按钮与悬浮窗（如创造级存储单元可返回 false 隐藏）} */
  default boolean isUpgradePanelAvailable() {
    return true;
  }

  /** {@return 取出指定升级项对应的菜单按钮 ID} */
  default int extractUpgradeButtonId(MachineUpgradeType type) {
    return EXTRACT_BUTTON_OFFSET + type.ordinal();
  }
}
