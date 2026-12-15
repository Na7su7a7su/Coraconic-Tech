/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.transfer;

/**
 * 转运传递系统的介质类型枚举：能量、流体、物品。
 *
 * <p>三类网络严格隔离，任意连接器配对或无线路由均不允许跨越不同介质类型。
 *
 * <p>Transfer medium types in the wireless transfer relay system (energy,
 * fluid, item). Networks are strictly isolated by type.
 */
public enum TransferType {
  ENERGY("energy", 0xFFEF5350),
  FLUID("fluid", 0xFFB200FF),
  ITEM("item", 0xFF0094FF);

  private final String id;
  private final int accentColor;

  TransferType(String id, int accentColor) {
    this.id = id;
    this.accentColor = accentColor;
  }

  /** {@return 注册 ID 片段} */
  public String id() {
    return this.id;
  }

  /** {@return 渲染与提示用的主题 RGB 颜色（含 Alpha）} */
  public int accentColor() {
    return this.accentColor;
  }

  /** {@return 介质类型的本地化翻译键} */
  public String translationKey() {
    return "transfer_type.coraconic." + this.id;
  }

  public static TransferType byId(String id) {
    for (TransferType value : values()) {
      if (value.id.equals(id)) {
        return value;
      }
    }
    return ENERGY;
  }
}
