/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.mining.active;

/** 替换占位方块耗尽时的处理策略。 */
public enum ReplaceDepletedPolicy {
  WAIT,
  SKIP;

  public ReplaceDepletedPolicy toggle() {
    return this == WAIT ? SKIP : WAIT;
  }
}
