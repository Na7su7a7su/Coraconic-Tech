/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.transfer;

/**
 * 转运连接器配对/绑定操作的结果状态枚举。
 *
 * <p>Result codes for node-to-node linking and emitter target-face binding.
 */
public enum TransferLinkResult {
  LINKED("linked", true),
  UNLINKED("unlinked", true),
  TARGET_BOUND("target_bound", true),
  TARGET_UNBOUND("target_unbound", true),
  SELF_NODE("self_node", false),
  DIMENSION_MISMATCH("dimension_mismatch", false),
  TYPE_MISMATCH("type_mismatch", false),
  OUT_OF_RANGE("out_of_range", false),
  EMITTER_REQUIRES_RELAY("emitter_requires_relay", false),
  SOURCE_LINK_LIMIT("source_link_limit", false),
  TARGET_LINK_LIMIT("target_link_limit", false),
  MISSING_CAPABILITY("missing_capability", false),
  TARGET_LIMIT_REACHED("target_limit_reached", false),
  SOURCE_MISSING("source_missing", false);

  private final String key;
  private final boolean success;

  TransferLinkResult(String key, boolean success) {
    this.key = key;
    this.success = success;
  }

  public boolean isSuccess() {
    return this.success;
  }

  public String messageKey() {
    return "message.coraconic.transfer_linker." + this.key;
  }
}
