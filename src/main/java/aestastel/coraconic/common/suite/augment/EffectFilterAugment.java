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
import aestastel.coraconic.common.item.ModDataComponents;
import aestastel.coraconic.common.suite.EquipmentSuiteData;
import aestastel.coraconic.common.suite.InstalledAugmentEntry;
import aestastel.coraconic.common.suite.SuiteAugment;
import aestastel.coraconic.common.suite.SuiteAugmentRegistry;
import aestastel.coraconic.common.suite.SuiteMaterialTier;
import aestastel.coraconic.common.suite.SuiteTargetCategory;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * 效果过滤增强模块（一/二/三型，护甲专属，单槽上限 1 个）：
 * <ul>
 *   <li>一型（核龙）：消除所有状态效果；</li>
 *   <li>二型（腾龙）：消除除信标/潮涌核心（{@code ambient = true}）外的状态效果；</li>
 *   <li>三型（烬龙）：仅消除负面状态效果（{@link MobEffectCategory#HARMFUL}）。</li>
 * </ul>
 * 若穿戴多件装有不同型号的护甲，自动以最高型号的过滤规则生效。
 */
public final class EffectFilterAugment implements SuiteAugment {

  public static final int MAX_PER_SLOT = 1;
  public static final String CONFLICT_GROUP = "effect_filter";
  private static final Set<SuiteTargetCategory> CATEGORIES = Set.of(
    SuiteTargetCategory.ARMOR
  );
  private static final EquipmentSlot[] ARMOR_SLOTS = new EquipmentSlot[] {
    EquipmentSlot.HEAD,
    EquipmentSlot.CHEST,
    EquipmentSlot.LEGS,
    EquipmentSlot.FEET,
  };

  public static final EffectFilterAugment MK1 = new EffectFilterAugment(
    1,
    SuiteMaterialTier.CORACONIC
  );
  public static final EffectFilterAugment MK2 = new EffectFilterAugment(
    2,
    SuiteMaterialTier.AVIRACONIC
  );
  public static final EffectFilterAugment MK3 = new EffectFilterAugment(
    3,
    SuiteMaterialTier.EMBERACONIC
  );

  private final int markIndex;
  private final SuiteMaterialTier minCoreTier;
  private final ResourceLocation id;

  private EffectFilterAugment(int markIndex, SuiteMaterialTier minCoreTier) {
    this.markIndex = markIndex;
    this.minCoreTier = minCoreTier;
    this.id = ResourceLocation.fromNamespaceAndPath(
      CoraconicTech.MODID,
      "effect_filter_module_" + markIndex
    );
  }

  public int markIndex() {
    return this.markIndex;
  }

  /**
   * 判断该状态效果是否应被当前型号过滤清除。
   */
  public boolean shouldFilter(MobEffectInstance effect) {
    return switch (this.markIndex) {
      case 1 -> true;
      case 2 -> !effect.isAmbient();
      case 3 -> effect.getEffect().value().getCategory() ==
      MobEffectCategory.HARMFUL;
      default -> false;
    };
  }

  /**
   * 扫描实体全部 4 个护甲槽位，返回穿戴中的最高型号效果过滤模块（未穿戴则返回 null）。
   */
  public static @Nullable EffectFilterAugment resolveHighestFilter(
    LivingEntity entity
  ) {
    EffectFilterAugment best = null;
    for (EquipmentSlot slot : ARMOR_SLOTS) {
      ItemStack armorStack = entity.getItemBySlot(slot);
      if (armorStack.isEmpty()) {
        continue;
      }
      EquipmentSuiteData data = armorStack.get(
        ModDataComponents.EQUIPMENT_SUITE.get()
      );
      if (data == null || !data.hasAnyAugment()) {
        continue;
      }
      for (InstalledAugmentEntry entry : data.installedEntries()) {
        if (!entry.enabled()) {
          continue;
        }
        var augOpt = SuiteAugmentRegistry.getById(entry.augmentId());
        if (
          augOpt.isPresent() &&
          augOpt.get() instanceof EffectFilterAugment filter
        ) {
          if (best == null || filter.markIndex > best.markIndex) {
            best = filter;
          }
        }
      }
    }
    return best;
  }

  /**
   * 清除实体身上已存在且命中当前过滤规则的状态效果。
   */
  public void purgeActiveEffects(LivingEntity entity) {
    if (entity.getActiveEffects().isEmpty()) {
      return;
    }
    List<Holder<MobEffect>> toRemove = null;
    for (MobEffectInstance inst : entity.getActiveEffects()) {
      if (shouldFilter(inst)) {
        if (toRemove == null) {
          toRemove = new ArrayList<>();
        }
        toRemove.add(inst.getEffect());
      }
    }
    if (toRemove != null) {
      for (Holder<MobEffect> holder : toRemove) {
        entity.removeEffect(holder);
      }
    }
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

  @Override
  public Component formatInstalledEntry(InstalledAugmentEntry entry) {
    return Component.translatable(
      "tooltip.coraconic.suite.augment.effect_filter_entry." + this.markIndex
    );
  }
}
