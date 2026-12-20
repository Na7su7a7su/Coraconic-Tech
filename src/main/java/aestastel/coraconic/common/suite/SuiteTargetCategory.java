/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.suite;

/**
 * 套件系统可适配的装备分类：
 * 武器/工具（{@link #WEAPON} / {@link #TOOL}）、任意护甲（{@link #ARMOR}）
 * 及四个细分护甲部位（{@link #HELMET} / {@link #CHESTPLATE} / {@link #LEGGINGS} / {@link #BOOTS}）。
 */
public enum SuiteTargetCategory {
  WEAPON,
  TOOL,
  ARMOR,
  HELMET,
  CHESTPLATE,
  LEGGINGS,
  BOOTS
}
