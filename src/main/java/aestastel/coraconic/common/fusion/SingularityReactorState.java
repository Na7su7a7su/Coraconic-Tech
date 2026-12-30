/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.fusion;

/**
 * 高能中微子奇点聚变堆运行状态机。
 */
public enum SingularityReactorState {
  OFFLINE(0, "offline"),
  IGNITING(1, "igniting"),
  ACTIVE(2, "active"),
  OVERCLOCK(3, "overclock"),
  UNSTABLE(4, "unstable"),
  MELTDOWN_EVACUATION(5, "meltdown_evacuation"),
  QUENCH_COOLDOWN(6, "quench_cooldown");

  private final int id;
  private final String translationSuffix;

  SingularityReactorState(int id, String translationSuffix) {
    this.id = id;
    this.translationSuffix = translationSuffix;
  }

  public int id() {
    return this.id;
  }

  public String translationKey() {
    return "gui.coraconic.singularity_reactor.state." + this.translationSuffix;
  }

  public boolean isRunning() {
    return this == ACTIVE || this == OVERCLOCK || this == UNSTABLE;
  }

  public static SingularityReactorState byId(int id) {
    for (SingularityReactorState state : values()) {
      if (state.id == id) {
        return state;
      }
    }
    return OFFLINE;
  }
}
