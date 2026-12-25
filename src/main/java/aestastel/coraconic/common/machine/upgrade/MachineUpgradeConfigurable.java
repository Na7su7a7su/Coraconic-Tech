/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.machine.upgrade;

import java.util.EnumSet;
import java.util.Set;

/**
 * 支持插件升级系统的工作机器方块实体接口。
 *
 * <p>Contract for working machine block entities supporting the upgrade plugin
 * system.
 */
public interface MachineUpgradeConfigurable {

  /** {@return 插件状态持有器} */
  MachineUpgradeHolder getUpgradeHolder();

  /** {@return 当前机器允许安装的全部升级插件类型（以 {@link #getUpgradeHolder()} 为唯一真源）} */
  default Set<MachineUpgradeType> getSupportedUpgrades() {
    return getUpgradeHolder().getSupportedTypes();
  }

  /** {@return 指定升级项是否受该机器支持} */
  default boolean supportsUpgrade(MachineUpgradeType type) {
    return getSupportedUpgrades().contains(type);
  }

  /** {@return 压缩为位掩码的支持插件集合} */
  default int getSupportedUpgradeMask() {
    return MachineUpgradeHolder.maskOf(getSupportedUpgrades());
  }

  /** {@return 指定升级项当前已安装数量} */
  default int getUpgradeCount(MachineUpgradeType type) {
    return getUpgradeHolder().getCount(type);
  }

  /** {@return 尝试取出 1 个指定类型的已安装插件到取出槽} */
  default boolean extractUpgrade(MachineUpgradeType type) {
    return getUpgradeHolder().tryExtractUpgrade(type);
  }
}
