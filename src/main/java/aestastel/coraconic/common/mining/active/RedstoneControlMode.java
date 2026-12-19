/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.mining.active;

/** 红石控制模式。 */
public enum RedstoneControlMode {
  IGNORE,
  HIGH,
  LOW;

  public RedstoneControlMode next() {
    RedstoneControlMode[] values = values();
    return values[(ordinal() + 1) % values.length];
  }
}
