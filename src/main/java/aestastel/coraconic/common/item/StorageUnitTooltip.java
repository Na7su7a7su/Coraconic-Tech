/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.item;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

/**
 * 存储单元物品 tooltip 公共拼装工具：统一为标签词与数值施加规定配色。
 *
 * <p>Shared tooltip builder for storage unit items so label keywords and values
 * use consistent formatting.
 */
final class StorageUnitTooltip {

  private static final int DETAIL_TEXT_COLOR = 0xFFFFFF;

  private StorageUnitTooltip() {}

  static void appendLine(
    List<Component> tooltipComponents,
    String labelKey,
    ChatFormatting labelColor,
    Component value
  ) {
    Component label = Component.translatable(labelKey).withStyle(labelColor);
    tooltipComponents.add(
      Component.translatable(
        "tooltip.coraconic.storage_unit.entry",
        label,
        value
      ).withColor(DETAIL_TEXT_COLOR)
    );
  }
}
