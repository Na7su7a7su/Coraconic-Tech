/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.suite.augment;

import aestastel.coraconic.CoraconicTech;
import aestastel.coraconic.common.suite.InstalledAugmentEntry;
import aestastel.coraconic.common.suite.SuiteAugment;
import aestastel.coraconic.common.suite.SuiteMaterialTier;
import aestastel.coraconic.common.suite.SuiteTargetCategory;
import java.util.Set;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/**
 * 挖掘加速增强模块（一/二/三型）：
 * <ul>
 *   <li>一型（核龙）：单槽最多 8 个，指数上升至最高 2×（1.09× ~ 2×）；</li>
 *   <li>二型（腾龙）：单槽最多 8 个，指数上升至最高 4×（1.19× ~ 4×）；</li>
 *   <li>三型（烬龙）：单槽最多 8 个，指数上升至最高 8×（1.30× ~ 8×）。</li>
 * </ul>
 * 适用武器与工具；三型号之间互斥；通过 {@link PlayerEvent.BreakSpeed}（LOWEST 优先级）生效。
 */
public final class MiningSpeedAugment implements SuiteAugment {

  public static final int MAX_PER_SLOT = 8;
  public static final String CONFLICT_GROUP = "mining_speed";
  private static final Set<SuiteTargetCategory> CATEGORIES = Set.of(
    SuiteTargetCategory.WEAPON,
    SuiteTargetCategory.TOOL
  );

  public static final MiningSpeedAugment MK1 = new MiningSpeedAugment(
    1,
    2,
    new float[] {
      1.09F,
      1.19F,
      1.30F,
      1.41F,
      1.54F,
      1.68F,
      1.83F,
      2.0F,
    },
    new String[] { "1.09", "1.19", "1.30", "1.41", "1.54", "1.68", "1.83", "2" },
    SuiteMaterialTier.CORACONIC
  );
  public static final MiningSpeedAugment MK2 = new MiningSpeedAugment(
    2,
    4,
    new float[] {
      1.19F,
      1.41F,
      1.68F,
      2.0F,
      2.38F,
      2.83F,
      3.36F,
      4.0F,
    },
    new String[] { "1.19", "1.41", "1.68", "2", "2.38", "2.83", "3.36", "4" },
    SuiteMaterialTier.AVIRACONIC
  );
  public static final MiningSpeedAugment MK3 = new MiningSpeedAugment(
    3,
    8,
    new float[] {
      1.30F,
      1.68F,
      2.18F,
      2.83F,
      3.67F,
      4.76F,
      6.17F,
      8.0F,
    },
    new String[] { "1.30", "1.68", "2.18", "2.83", "3.67", "4.76", "6.17", "8" },
    SuiteMaterialTier.EMBERACONIC
  );

  private final int markIndex;
  private final int maxMultiplierInt;
  private final float[] multipliers;
  private final String[] multiplierLabels;
  private final SuiteMaterialTier minCoreTier;
  private final ResourceLocation id;

  private MiningSpeedAugment(
    int markIndex,
    int maxMultiplierInt,
    float[] multipliers,
    String[] multiplierLabels,
    SuiteMaterialTier minCoreTier
  ) {
    this.markIndex = markIndex;
    this.maxMultiplierInt = maxMultiplierInt;
    this.multipliers = multipliers;
    this.multiplierLabels = multiplierLabels;
    this.minCoreTier = minCoreTier;
    this.id = ResourceLocation.fromNamespaceAndPath(
      CoraconicTech.MODID,
      "mining_speed_module_" + markIndex
    );
  }

  private static int clampCount(int count) {
    if (count < 1) {
      return 1;
    }
    if (count > MAX_PER_SLOT) {
      return MAX_PER_SLOT;
    }
    return count;
  }

  public int markIndex() {
    return this.markIndex;
  }

  public int maxMultiplierInt() {
    return this.maxMultiplierInt;
  }

  /**
   * 预计算指数挖掘速度倍率查表（n ∈ [1, 8]）。
   */
  public float multiplierForCount(int count) {
    return this.multipliers[clampCount(count) - 1];
  }

  public String multiplierLabelForCount(int count) {
    return this.multiplierLabels[clampCount(count) - 1];
  }

  @Override
  public ResourceLocation id() {
    return this.id;
  }

  @Override
  public Set<SuiteTargetCategory> supportedCategories() {
    return CATEGORIES;
  }

  @Override
  public SuiteMaterialTier minCoreTier() {
    return this.minCoreTier;
  }

  @Override
  public int maxStackPerSlot() {
    return MAX_PER_SLOT;
  }

  @Override
  public int maxStackPerEquipment() {
    return 1;
  }

  @Override
  public String conflictGroup() {
    return CONFLICT_GROUP;
  }

  private static String formatScaledMultiplier(double value) {
    if (Math.abs(value - Math.rint(value)) < 1.0e-6D) {
      return Long.toString(Math.round(value));
    }
    String s = String.format(java.util.Locale.ROOT, "%.2f", value);
    while (s.endsWith("0")) {
      s = s.substring(0, s.length() - 1);
    }
    if (s.endsWith(".")) {
      s = s.substring(0, s.length() - 1);
    }
    return s;
  }

  @Override
  public Component formatInstalledEntry(InstalledAugmentEntry entry) {
    return formatInstalledEntry(entry, SuiteMaterialTier.CORACONIC);
  }

  @Override
  public Component formatInstalledEntry(
    InstalledAugmentEntry entry,
    SuiteMaterialTier coreTier
  ) {
    int count = clampCount(entry.count());
    int amp = coreTier == null ? 1 : coreTier.augmentAmplifier();
    String label = amp <= 1
      ? this.multiplierLabels[count - 1]
      : formatScaledMultiplier(multiplierForCount(count) * (double) amp);
    return Component.translatable(
      "tooltip.coraconic.suite.augment.mining_speed_entry",
      Component.translatable(
        "tooltip.coraconic.suite.augment.damage_boost.mark." + this.markIndex
      ),
      count,
      label
    );
  }

  @Override
  public void onBreakSpeed(
    PlayerEvent.BreakSpeed event,
    ItemStack tool,
    InstalledAugmentEntry entry
  ) {
    if (UniformMiningAugment.isActiveOn(tool)) {
      return;
    }
    float current = event.getNewSpeed();
    if (current > 0.0F) {
      int amp = SuiteMaterialTier.augmentAmplifierOf(tool);
      event.setNewSpeed(current * multiplierForCount(entry.count()) * amp);
    }
  }
}
