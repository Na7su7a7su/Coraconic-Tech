/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.mining.active;

/** 主动采矿机多方块部件功能角色。 */
public enum ActiveMinerPartRole {
  /** 结构外壳占位格：仅转发交互与拆除，不暴露能量或物品能力。 */
  GENERIC,
  /** 能量接入端口：外露面暴露只充能量接口。 */
  ENERGY_PORT,
  /** 物品导出与替换补料端口：外露面暴露物品提取与替换块插入接口。 */
  ITEM_PORT,
}
