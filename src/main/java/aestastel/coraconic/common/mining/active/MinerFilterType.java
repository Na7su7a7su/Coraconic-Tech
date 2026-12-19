/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.mining.active;

/** 主动采矿机过滤规则类型。 */
public enum MinerFilterType {
  TAG("tag"),
  ITEM_STACK("item_stack"),
  MOD_ID("mod_id");

  private final String id;

  MinerFilterType(String id) {
    this.id = id;
  }

  public String id() {
    return this.id;
  }

  public static MinerFilterType byName(String name) {
    for (MinerFilterType value : values()) {
      if (value.id.equalsIgnoreCase(name) || value.name().equalsIgnoreCase(name)) {
        return value;
      }
    }
    return TAG;
  }
}
