/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.suite;

import java.util.function.BiFunction;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

/**
 * 双端安全的套件物品名称着色分发器。
 * 客户端注册实时彩虹色实现；纯服务端环境下对纯色模式直接着色，动态模式保留原文。
 */
public final class SuiteNameColorFormatter {

  @Nullable
  private static BiFunction<Component, SuiteNameColor, Component> clientFormatter;

  private SuiteNameColorFormatter() {}

  public static void setClientFormatter(
    BiFunction<Component, SuiteNameColor, Component> formatter
  ) {
    clientFormatter = formatter;
  }

  public static Component format(Component baseName, SuiteNameColor color) {
    if (baseName == null || color == null || color.isDefault()) {
      return baseName;
    }
    if (color.mode() == SuiteNameColor.Mode.SOLID) {
      return baseName
        .copy()
        .withStyle(style -> style.withColor(color.rgb() & 0xFFFFFF));
    }
    BiFunction<Component, SuiteNameColor, Component> formatter = clientFormatter;
    if (formatter != null) {
      return formatter.apply(baseName, color);
    }
    return baseName;
  }
}
