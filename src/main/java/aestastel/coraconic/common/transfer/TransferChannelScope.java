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
 * 远程转发子频道可见范围枚举：公共频道或玩家私有频道。
 *
 * <p>Visibility scope for remote transfer forwarder channels: {@link #PUBLIC}
 * shared server-wide per transfer type, or {@link #PRIVATE} isolated per
 * owner UUID.
 */
public enum TransferChannelScope {
  PUBLIC("public"),
  PRIVATE("private");

  private final String id;

  TransferChannelScope(String id) {
    this.id = id;
  }

  /** {@return 注册与序列化用 ID 片段} */
  public String id() {
    return this.id;
  }

  /** {@return 本地化翻译键} */
  public String translationKey() {
    return "transfer_channel_scope.coraconic." + this.id;
  }

  public TransferChannelScope toggle() {
    return this == PUBLIC ? PRIVATE : PUBLIC;
  }

  public static TransferChannelScope byId(String id) {
    for (TransferChannelScope value : values()) {
      if (value.id.equals(id)) {
        return value;
      }
    }
    return PUBLIC;
  }

  public static TransferChannelScope byOrdinal(int ordinal) {
    TransferChannelScope[] values = values();
    if (ordinal < 0 || ordinal >= values.length) {
      return PUBLIC;
    }
    return values[ordinal];
  }
}
