/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.suite;

/**
 * 增强系统安装校验结果。
 */
public enum SuiteValidationResult {
  OK("ok"),
  NOT_AUGMENT_ITEM("not_augment_item"),
  NO_SUITE_CORE("no_suite_core"),
  SLOT_LOCKED("slot_locked"),
  SLOT_OCCUPIED("slot_occupied"),
  CATEGORY_MISMATCH("category_mismatch"),
  TIER_TOO_LOW("tier_too_low"),
  DUPLICATE_LIMIT("duplicate_limit"),
  CONFLICT_GROUP("conflict_group"),
  INSTALLING_LOCKED("installing_locked");

  private final String key;

  SuiteValidationResult(String key) {
    this.key = key;
  }

  public boolean isOk() {
    return this == OK;
  }

  public String translationKey() {
    return "gui.coraconic.system_installer.error." + this.key;
  }
}
