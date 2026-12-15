/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.transfer;

import aestastel.coraconic.common.machine.MachineTier;
import java.util.Objects;

/**
 * 单个转运传递节点（类型 × 角色 × 等级）的固定规格参数。
 *
 * <p>Fixed specification for a transfer node variant (type, role, tier).
 *
 * @param type 介质类型（能量/流体/物品）
 * @param role 节点角色（端子/中继子/无线发信子/远程转发子）
 * @param tier 机器等级（初始/强化/跃升/卓越）
 * @param range 同维度无线连接范围（中心欧氏距离，单位格）
 * @param transferRate 单次传输周期吞吐上限：能量为 FE/t，流体为 mB/t，物品为每次搬运数量
 * @param bufferCapacity 端子缓存上限（能量为 FE，流体为 mB；物品及非端子节点为 0）
 * @param itemSlots 物品端子缓存槽位数（仅物品端子大于 0）
 * @param tickInterval 传输周期（能量/流体为 1 tick，物品为 5 tick）
 * @param maxLinks 单节点允许建立的最大无线节点连接数
 * @param maxTargetFaces 无线发信子允许绑定的最大外部目标方块面数量（非发信子为 0）
 */
public record TransferNodeProfile(
  TransferType type,
  TransferNodeRole role,
  MachineTier tier,
  int range,
  long transferRate,
  long bufferCapacity,
  int itemSlots,
  int tickInterval,
  int maxLinks,
  int maxTargetFaces
) {
  public TransferNodeProfile {
    Objects.requireNonNull(type, "type");
    Objects.requireNonNull(role, "role");
    Objects.requireNonNull(tier, "tier");
    if (range <= 0) {
      throw new IllegalArgumentException("range must be positive");
    }
    if (transferRate <= 0L) {
      throw new IllegalArgumentException("transferRate must be positive");
    }
    if (bufferCapacity < 0L) {
      throw new IllegalArgumentException("bufferCapacity must not be negative");
    }
    if (itemSlots < 0) {
      throw new IllegalArgumentException("itemSlots must not be negative");
    }
    if (tickInterval <= 0) {
      throw new IllegalArgumentException("tickInterval must be positive");
    }
    if (maxLinks <= 0) {
      throw new IllegalArgumentException("maxLinks must be positive");
    }
    if (maxTargetFaces < 0) {
      throw new IllegalArgumentException("maxTargetFaces must not be negative");
    }
  }

  /** {@return 方块与物品注册 ID 路径，如 {@code energy_terminal_primitive}} */
  public String registryPath() {
    return (
      this.type.id() + "_" + this.role.id() + "_" + this.tier.id()
    );
  }
}
