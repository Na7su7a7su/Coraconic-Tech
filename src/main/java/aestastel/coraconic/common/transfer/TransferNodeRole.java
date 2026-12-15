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
 * 转运传递系统中四类节点角色的定义。
 *
 * <p>Defines the four node roles in the wireless transfer relay system:
 * terminal (16m local endpoint), relay (48m extender), emitter (32m wireless
 * injector from relays to capability faces), and forwarder (local 48m linkable
 * + unlimited cross-dimension channel hub).
 */
public enum TransferNodeRole {
  /** 普通端子：贴面终端，有缓存，连接范围 16 格。 */
  TERMINAL("terminal", 16),
  /** 中继子：无缓存中继，连接范围 48 格。 */
  RELAY("relay", 48),
  /** 无线发信子：无缓存发射端，仅接收中继子接入，可向 32 格内能力面无线发信。 */
  EMITTER("emitter", 32),
  /** 远程转发子：无缓存跨区块/跨纬度频道枢纽；本地直连范围按 48 格匹配对端。 */
  FORWARDER("forwarder", 48);

  private final String id;
  private final int range;

  TransferNodeRole(String id, int range) {
    this.id = id;
    this.range = range;
  }

  /** {@return 注册 ID 片段} */
  public String id() {
    return this.id;
  }

  /** {@return 同维度无线直连半径（方块中心距离，单位格）} */
  public int range() {
    return this.range;
  }

  /** {@return 角色本地化翻译键} */
  public String translationKey() {
    return "transfer_role.coraconic." + this.id;
  }

  public static TransferNodeRole byId(String id) {
    for (TransferNodeRole value : values()) {
      if (value.id.equals(id)) {
        return value;
      }
    }
    return TERMINAL;
  }
}
