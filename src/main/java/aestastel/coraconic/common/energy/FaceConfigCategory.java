/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.energy;

/**
 * 面配置小窗中支持的传输类型分栏（物品、流体、能量等）。
 *
 * <p>各机器菜单通过 {@link aestastel.coraconic.common.menu.EnergyFaceMenu#getSupportedFaceCategories()}
 * 声明自身支持的分栏列表，客户端小窗据此动态生成对应的原版风格标签页。
 *
 * <p>Transfer categories displayed as tabs in the face configuration popup
 * (items, fluids, energy, etc.).
 */
public enum FaceConfigCategory {
  ITEM("item", 0xFFD9A066),
  FLUID("fluid", 0xFF3FA9F5),
  ENERGY("energy", 0xFF4FD784);

  private final String id;
  private final int accentColor;

  FaceConfigCategory(String id, int accentColor) {
    this.id = id;
    this.accentColor = accentColor;
  }

  /** {@return 稳定的类型标识} */
  public String id() {
    return this.id;
  }

  /** {@return 类型名称翻译键} */
  public String translationKey() {
    return "gui.coraconic.face_config.category." + this.id;
  }

  /** {@return 强调色 ARGB} */
  public int accentColor() {
    return this.accentColor;
  }
}
