/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.reactor;

/**
 * 共振热核反应堆运行状态。
 */
public enum ResonanceReactorState {
  UNFORMED("gui.coraconic.resonance_reactor.state.unformed"),
  STANDBY("gui.coraconic.resonance_reactor.state.standby"),
  RUNNING("gui.coraconic.resonance_reactor.state.running"),
  NO_FUEL("gui.coraconic.resonance_reactor.state.no_fuel"),
  ENERGY_FULL("gui.coraconic.resonance_reactor.state.energy_full"),
  SCRAMMED("gui.coraconic.resonance_reactor.state.scrammed");

  private final String translationKey;

  ResonanceReactorState(String translationKey) {
    this.translationKey = translationKey;
  }

  public String translationKey() {
    return this.translationKey;
  }
}
