/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.mining.active;

/** 主动采矿机运行状态机枚举。 */
public enum ActiveMinerState {
  IDLE("idle"),
  SCANNING("scanning"),
  MINING("mining"),
  FINISHED("finished"),
  STALLED_ENERGY("stalled_energy"),
  STALLED_OUTPUT("stalled_output"),
  STALLED_REPLACE("stalled_replace");

  private final String serializedName;

  ActiveMinerState(String serializedName) {
    this.serializedName = serializedName;
  }

  public String serializedName() {
    return this.serializedName;
  }

  public static ActiveMinerState byIndex(int index) {
    ActiveMinerState[] values = values();
    if (index < 0 || index >= values.length) {
      return IDLE;
    }
    return values[index];
  }
}
