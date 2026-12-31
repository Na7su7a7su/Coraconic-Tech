/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.client.event;

import aestastel.coraconic.CoraconicTech;
import aestastel.coraconic.common.item.ModDataComponents;
import aestastel.coraconic.common.suite.EquipmentSuiteData;
import aestastel.coraconic.common.suite.InstalledAugmentEntry;
import aestastel.coraconic.common.suite.SuiteAugment;
import aestastel.coraconic.common.suite.SuiteAugmentRegistry;
import aestastel.coraconic.common.suite.SuiteNameColor;
import aestastel.coraconic.common.suite.SuiteNameColorFormatter;
import aestastel.coraconic.common.suite.augment.ReachExtensionAugment;
import java.util.List;
import java.util.Optional;
import net.minecraft.Util;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/**
 * 为任意附加了 {@code coraconic:equipment_suite} 组件的装备追加升级系统 Tooltip 信息。
 */
@EventBusSubscriber(modid = CoraconicTech.MODID, value = Dist.CLIENT)
public final class SuiteTooltipEvents {

  static {
    SuiteNameColorFormatter.setClientFormatter(
      SuiteTooltipEvents::formatSuiteNameColor
    );
  }

  private SuiteTooltipEvents() {}

  /**
   * 根据 {@link SuiteNameColor} 对物品名称组件应用纯色、整体循环彩色或逐字滚动彩色。
   */
  public static Component formatSuiteNameColor(
    Component baseName,
    SuiteNameColor color
  ) {
    if (baseName == null || color == null || color.isDefault()) {
      return baseName;
    }
    if (color.mode() == SuiteNameColor.Mode.SOLID) {
      return baseName
        .copy()
        .withStyle(style -> style.withColor(color.rgb() & 0xFFFFFF));
    }
    String text = baseName.getString();
    if (text.isEmpty()) {
      return baseName;
    }
    float baseHue = (Util.getMillis() % 2400L) / 2400.0F;
    if (color.mode() == SuiteNameColor.Mode.RAINBOW_WHOLE) {
      int rgb = Mth.hsvToRgb(baseHue, 0.85F, 1.0F) & 0xFFFFFF;
      return Component.literal(text).withStyle(style -> style.withColor(rgb));
    }
    // RAINBOW_WAVE: 逐字滚动彩虹波
    MutableComponent result = Component.empty();
    int idx = 0;
    for (int i = 0; i < text.length(); ) {
      int cp = text.codePointAt(i);
      String ch = new String(Character.toChars(cp));
      float hue = (baseHue + idx * 0.08F) % 1.0F;
      int rgb = Mth.hsvToRgb(hue, 0.85F, 1.0F) & 0xFFFFFF;
      result.append(
        Component.literal(ch).withStyle(style -> style.withColor(rgb))
      );
      i += Character.charCount(cp);
      idx++;
    }
    return result;
  }

  @SubscribeEvent
  public static void onItemTooltip(ItemTooltipEvent event) {
    ItemStack stack = event.getItemStack();
    if (stack.isEmpty()) {
      return;
    }
    EquipmentSuiteData data = stack.get(
      ModDataComponents.EQUIPMENT_SUITE.get()
    );
    if (data == null) {
      return;
    }

    List<Component> tooltip = event.getToolTip();
    if (ReachExtensionAugment.isActiveIn(data)) {
      indentReachAttributeLines(tooltip);
    }
    int colorRgb = data.coreTier().colorRgb();

    tooltip.add(
      Component.translatable(data.coreTier().tooltipTitleKey())
        .withStyle(style -> style.withColor(colorRgb))
    );

    List<InstalledAugmentEntry> installed = data.installedEntries();
    if (installed.isEmpty()) {
      tooltip.add(
        Component.translatable("tooltip.coraconic.suite.entry_empty")
          .withStyle(style -> style.withColor(colorRgb))
      );
      return;
    }

    for (InstalledAugmentEntry entry : installed) {
      Optional<SuiteAugment> augOpt = SuiteAugmentRegistry.getById(
        entry.augmentId()
      );
      Component name = augOpt.isPresent()
        ? augOpt.get().formatInstalledEntry(entry, data.coreTier())
        : Component.literal(entry.augmentId().toString());
      if (entry.enabled()) {
        Component styledName = augOpt.isPresent()
          ? applyMaxLevelRainbow(name, augOpt.get(), entry, colorRgb)
          : name;
        tooltip.add(
          Component.translatable("tooltip.coraconic.suite.entry", styledName)
            .withStyle(style -> style.withColor(colorRgb))
        );
      } else {
        tooltip.add(
          Component.translatable("tooltip.coraconic.suite.entry_disabled", name)
            .withStyle(style -> style.withColor(0x888888))
        );
      }
      augOpt.ifPresent(aug ->
        aug.appendAugmentTooltip(stack, tooltip, event.getFlags())
      );
    }
  }

  /**
   * 若增强模块已达单槽满级（{@code maxStackPerSlot() > 1 && count >= maxStackPerSlot()}），
   * 或属于单槽上限为 1 的 {@code Single} 模块，则将条目中的满级标记（如 {@code Lv.%d} / {@code %d級}
   * 或 {@code Single} / {@code 單槽}）片段整体着色为随时间平滑循环的统一彩色，
   * 其余部分保留 {@code baseColorRgb}。
   */
  public static Component applyMaxLevelRainbow(
    Component entryComponent,
    SuiteAugment augment,
    InstalledAugmentEntry entry,
    int baseColorRgb
  ) {
    String[] candidates;
    if (augment.maxStackPerSlot() == 1) {
      candidates = new String[] { "Single", "單槽", "单槽" };
    } else if (entry.count() >= augment.maxStackPerSlot()) {
      int level = entry.count();
      candidates = new String[] {
        "Lv." + level,
        level + "級",
        level + " 級",
        level + "级",
        level + " 级",
      };
    } else {
      return entryComponent;
    }

    String text = entryComponent.getString();
    String target = null;
    int idx = -1;
    for (String candidate : candidates) {
      int found = text.indexOf(candidate);
      if (found >= 0) {
        target = candidate;
        idx = found;
        break;
      }
    }
    if (idx < 0 || target == null) {
      return entryComponent;
    }

    MutableComponent result = Component.empty();
    String prefix = text.substring(0, idx);
    String suffix = text.substring(idx + target.length());
    if (!prefix.isEmpty()) {
      result.append(
        Component.literal(prefix).withStyle(style ->
          style.withColor(baseColorRgb)
        )
      );
    }

    float hue = (Util.getMillis() % 2400L) / 2400.0F;
    int rgb = Mth.hsvToRgb(hue, 0.85F, 1.0F) & 0xFFFFFF;
    result.append(
      Component.literal(target).withStyle(style -> style.withColor(rgb))
    );

    if (!suffix.isEmpty()) {
      result.append(
        Component.literal(suffix).withStyle(style ->
          style.withColor(baseColorRgb)
        )
      );
    }
    return result;
  }

  /**
   * 为装备的方块交互距离与实体交互距离属性提示行前置一个空格，使其与武器基础属性对齐。
   */
  private static void indentReachAttributeLines(List<Component> tooltip) {
    String blockReachKey = Attributes.BLOCK_INTERACTION_RANGE
      .value()
      .getDescriptionId();
    String entityReachKey = Attributes.ENTITY_INTERACTION_RANGE
      .value()
      .getDescriptionId();
    for (int i = 0; i < tooltip.size(); i++) {
      Component line = tooltip.get(i);
      if (line == null || line.getString().startsWith(" ")) {
        continue;
      }
      if (
        containsTranslationKey(line, blockReachKey) ||
        containsTranslationKey(line, entityReachKey)
      ) {
        tooltip.set(i, Component.literal(" ").append(line));
      }
    }
  }

  private static boolean containsTranslationKey(Component comp, String key) {
    if (comp.getContents() instanceof TranslatableContents tc) {
      if (key.equals(tc.getKey())) {
        return true;
      }
      for (Object arg : tc.getArgs()) {
        if (
          arg instanceof Component argComp &&
          containsTranslationKey(argComp, key)
        ) {
          return true;
        }
      }
    }
    for (Component sibling : comp.getSiblings()) {
      if (containsTranslationKey(sibling, key)) {
        return true;
      }
    }
    return false;
  }
}
