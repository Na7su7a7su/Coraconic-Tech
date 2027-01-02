/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.item;

import aestastel.coraconic.CoraconicTech;
import java.util.Map;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;
import org.jetbrains.annotations.Nullable;

/**
 * 为所有带机器等级（初始 / 强化 / 跃升 / 卓越 / 创造）的物品默认名称应用对应等级颜色。
 *
 * <p>通过 {@link ModifyDefaultComponentsEvent} 为带对应等级标识的本模组物品写入
 * 带颜色的 {@link DataComponents#ITEM_NAME}，使物品名在 tooltip、快捷栏切换提示、
 * JEI 等所有展示物品显示名的位置统一呈现对应 RGB 色彩。
 *
 * <p>Applies tier RGB colors to default {@link DataComponents#ITEM_NAME} for
 * all tiered Coraconic Tech items so their display names keep the tier color in
 * tooltips, hotbar selection highlights, JEI, and other UI surfaces.
 */
public final class TierNameColoring {

  private static final Map<String, Integer> TIER_COLORS = Map.of(
    "primitive", 0xFFFFFF,
    "enhanced", 0xECAA4D,
    "ascendant", 0x54D2CA,
    "superior", 0xE05C4F,
    "beyond", 0xA8F532,
    "astraconic", 0xA8F532,
    "creative", 0x4F8A4A
  );

  private static final Map<String, Integer> EXPLICIT_ITEM_COLORS = Map.of(
    "element_transmutation_machine", 0xE05C4F,
    "neutrino_capturer", 0xE05C4F,
    "singularity_reactor_controller", 0xE05C4F
  );

  private TierNameColoring() {}

  /**
   * 修改默认物品组件，为带等级词条的本模组物品注入着色后的 {@code ITEM_NAME}。
   *
   * <p>Injects colored {@link DataComponents#ITEM_NAME} default components on
   * all matching tiered items in this mod.
   */
  public static void onModifyDefaultComponents(
    ModifyDefaultComponentsEvent event
  ) {
    event
      .getAllItems()
      .forEach(item -> {
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
        if (!CoraconicTech.MODID.equals(id.getNamespace())) {
          return;
        }
        Integer color = resolveTierColor(id.getPath());
        if (color != null) {
          event.modify(item, builder ->
            builder.set(
              DataComponents.ITEM_NAME,
              Component.translatable(item.getDescriptionId()).withColor(color)
            )
          );
        }
      });
  }

  /**
   * 按注册路径分词解析物品对应的等级颜色。
   *
   * <p>Resolves the RGB color from tier tokens in an item's registry path.
   */
  @Nullable
  public static Integer resolveTierColor(String path) {
    Integer explicit = EXPLICIT_ITEM_COLORS.get(path);
    if (explicit != null) {
      return explicit;
    }
    for (String segment : path.split("_")) {
      Integer color = TIER_COLORS.get(segment);
      if (color != null) {
        return color;
      }
    }
    return null;
  }
}
