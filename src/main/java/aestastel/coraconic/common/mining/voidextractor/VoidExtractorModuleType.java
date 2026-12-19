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
 * 虚空提矿机通用模块与端口类型（不分级，四阶通用）。
 */
public enum VoidExtractorModuleType {
  SPEED("speed", false),
  EFFICIENCY("efficiency", false),
  FORTUNE("fortune", false),
  PRECISION("precision", false),
  BUFFER("buffer", false),
  ENERGY_PORT("energy_port", true),
  ITEM_PORT("item_port", true);

  private final String id;
  private final boolean port;

  VoidExtractorModuleType(String id, boolean port) {
    this.id = id;
    this.port = port;
  }

  public String id() {
    return this.id;
  }

  public boolean isPort() {
    return this.port;
  }

  public boolean isFunctionalModule() {
    return !this.port;
  }
}
