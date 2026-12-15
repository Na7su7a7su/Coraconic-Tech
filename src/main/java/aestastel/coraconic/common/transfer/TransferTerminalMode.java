/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.transfer;

import net.minecraft.util.StringRepresentable;

/**
 * 普通端子的工作模式枚举：输入、输出、阻断。
 *
 * <p>Operating modes for a Transfer Terminal: INPUT (pull from attached face &
 * broadcast), OUTPUT (receive from network & push to attached face), BLOCKED.
 */
public enum TransferTerminalMode implements StringRepresentable {
  INPUT("input", true, false),
  OUTPUT("output", false, true),
  BLOCKED("blocked", false, false);

  private final String serializedName;
  private final boolean allowsInput;
  private final boolean allowsOutput;

  TransferTerminalMode(
    String serializedName,
    boolean allowsInput,
    boolean allowsOutput
  ) {
    this.serializedName = serializedName;
    this.allowsInput = allowsInput;
    this.allowsOutput = allowsOutput;
  }

  @Override
  public String getSerializedName() {
    return this.serializedName;
  }

  /** {@return 是否允许作为输入端接收外部内容并向网络发送} */
  public boolean allowsInput() {
    return this.allowsInput;
  }

  /** {@return 是否允许作为输出端接收网络内容并向相邻方块推送} */
  public boolean allowsOutput() {
    return this.allowsOutput;
  }

  /** {@return 切换到下一个模式（输入 → 输出 → 阻断 → 输入）} */
  public TransferTerminalMode next() {
    TransferTerminalMode[] all = values();
    return all[(ordinal() + 1) % all.length];
  }

  /** {@return 模式本地化翻译键} */
  public String translationKey() {
    return "transfer_mode.coraconic." + this.serializedName;
  }

  public static TransferTerminalMode byOrdinal(int ordinal) {
    TransferTerminalMode[] all = values();
    return ordinal >= 0 && ordinal < all.length ? all[ordinal] : INPUT;
  }
}
