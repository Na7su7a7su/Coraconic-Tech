/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.mining.voidextractor;

/**
 * 虚空提矿机主核运行状态机。
 */
public enum VoidExtractorState {
  UNFORMED("unformed"),
  BLOCKED_BEAM("blocked_beam"),
  IDLE("idle"),
  RUNNING("running"),
  STALLED_ENERGY("stalled_energy"),
  STALLED_OUTPUT("stalled_output");

  private final String id;

  VoidExtractorState(String id) {
    this.id = id;
  }

  public String id() {
    return this.id;
  }

  public String translationKey() {
    return "gui.coraconic.void_extractor.state." + this.id;
  }
}
