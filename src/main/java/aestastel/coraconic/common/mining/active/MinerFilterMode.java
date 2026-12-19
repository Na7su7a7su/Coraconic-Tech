/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.mining.active;

/** 过滤匹配模式（白名单 / 黑名单）。 */
public enum MinerFilterMode {
  WHITELIST,
  BLACKLIST;

  public MinerFilterMode toggle() {
    return this == WHITELIST ? BLACKLIST : WHITELIST;
  }
}
