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
import java.util.EnumMap;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;

/**
 * 耐久增强模块（一/二/三/四型，全装备通用，单槽上限 8 个）：
 * <ul>
 *   <li>一型（核龙）：掉耐久概率指数下降至满级 20%（5× 等效耐久）；</li>
 *   <li>二型（腾龙）：掉耐久概率指数下降至满级 2%（50× 等效耐久）；</li>
 *   <li>三型（烬龙）：掉耐久概率指数下降至满级 0.2%（500× 等效耐久）；</li>
 *   <li>四型（穹龙，烬龙及以上套件均可安装）：掉耐久概率指数下降至满级 0.01%（10,000× 等效耐久）。</li>
 * </ul>
 * 仅在耐久扣除结算阶段生效，不向装备写入真实附魔。
 */
public final class DurabilityAugment implements SuiteAugment {

  public static final int MAX_PER_SLOT = 8;
  public static final String CONFLICT_GROUP = "durability";
  private static final Set<SuiteTargetCategory> CATEGORIES = Set.of(
    SuiteTargetCategory.WEAPON,
    SuiteTargetCategory.TOOL,
    SuiteTargetCategory.ARMOR
  );

  public static final DurabilityAugment MK1 = new DurabilityAugment(
    1,
    new float[] {
      0.818F,
      0.669F,
      0.547F,
      0.447F,
      0.366F,
      0.299F,
      0.245F,
      0.200F,
    },
    new String[] {
      "81.8%",
      "66.9%",
      "54.7%",
      "44.7%",
      "36.6%",
      "29.9%",
      "24.5%",
      "20%",
    },
    SuiteMaterialTier.CORACONIC,
    SuiteMaterialTier.CORACONIC.colorRgb()
  );
  public static final DurabilityAugment MK2 = new DurabilityAugment(
    2,
    new float[] {
      0.613F,
      0.376F,
      0.231F,
      0.141F,
      0.087F,
      0.053F,
      0.033F,
      0.020F,
    },
    new String[] {
      "61.3%",
      "37.6%",
      "23.1%",
      "14.1%",
      "8.7%",
      "5.3%",
      "3.3%",
      "2%",
    },
    SuiteMaterialTier.AVIRACONIC,
    SuiteMaterialTier.AVIRACONIC.colorRgb()
  );
  public static final DurabilityAugment MK3 = new DurabilityAugment(
    3,
    new float[] {
      0.460F,
      0.212F,
      0.097F,
      0.045F,
      0.021F,
      0.009F,
      0.004F,
      0.002F,
    },
    new String[] {
      "46.0%",
      "21.2%",
      "9.7%",
      "4.5%",
      "2.1%",
      "0.9%",
      "0.4%",
      "0.2%",
    },
    SuiteMaterialTier.EMBERACONIC,
    SuiteMaterialTier.EMBERACONIC.colorRgb()
  );
  public static final DurabilityAugment MK4 = new DurabilityAugment(
    4,
    new float[] {
      0.3162F,
      0.1000F,
      0.0316F,
      0.0100F,
      0.0032F,
      0.0010F,
      0.0003F,
      0.0001F,
    },
    new String[] {
      "31.6%",
      "10.0%",
      "3.16%",
      "1.00%",
      "0.32%",
      "0.10%",
      "0.03%",
      "0.01%",
    },
    SuiteMaterialTier.EMBERACONIC,
    SuiteMaterialTier.ASTRACONIC.colorRgb()
  );

  private final int markIndex;
  private final float[] wearChances;
  private final String[] wearLabels;
  private final SuiteMaterialTier minCoreTier;
  private final int displayColorRgb;
  private final ResourceLocation id;

  private DurabilityAugment(
    int markIndex,
    float[] wearChances,
    String[] wearLabels,
    SuiteMaterialTier minCoreTier,
    int displayColorRgb
  ) {
    this.markIndex = markIndex;
    this.wearChances = wearChances;
    this.wearLabels = wearLabels;
    this.minCoreTier = minCoreTier;
    this.displayColorRgb = displayColorRgb;
    this.id = ResourceLocation.fromNamespaceAndPath(
      CoraconicTech.MODID,
      "durability_module_" + markIndex
    );
  }

  public int displayColorRgb() {
    return this.displayColorRgb;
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

  public float wearChanceForCount(int count) {
    return this.wearChances[clampCount(count) - 1];
  }

  public String maxWearLabel() {
    return this.wearLabels[MAX_PER_SLOT - 1];
  }

  private static final class TrackedSlotEnergy {

    ItemStack lastStack;
    int lastEnergy;

    TrackedSlotEnergy(ItemStack lastStack, int lastEnergy) {
      this.lastStack = lastStack;
      this.lastEnergy = lastEnergy;
    }
  }

  private static final Map<
    ServerPlayer,
    EnumMap<EquipmentSlot, TrackedSlotEnergy>
  > TRACKED_PLAYER_ENERGY = new WeakHashMap<>();

  public static float resolveWearChance(ItemStack stack) {
    if (stack.isEmpty()) {
      return 1.0F;
    }
    EquipmentSuiteData data = stack.get(
      ModDataComponents.EQUIPMENT_SUITE.get()
    );
    if (data == null || !data.hasAnyAugment()) {
      return 1.0F;
    }
    float wearChance = 1.0F;
    for (InstalledAugmentEntry entry : data.installedEntries()) {
      if (!entry.enabled()) {
        continue;
      }
      var augOpt = SuiteAugmentRegistry.getById(entry.augmentId());
      if (
        augOpt.isPresent() && augOpt.get() instanceof DurabilityAugment dur
      ) {
        wearChance *= dur.wearChanceForCount(entry.count());
      }
    }
    return wearChance;
  }

  /**
   * 耐久结算钩子：在原版附魔结算之后按模块硬编码概率逐点判定是否扣除耐久。
   */
  public static int processDurabilityLoss(
    ServerLevel level,
    ItemStack stack,
    int remainingDamage
  ) {
    if (remainingDamage <= 0 || stack.isEmpty()) {
      return remainingDamage;
    }
    float wearChance = resolveWearChance(stack);
    if (wearChance >= 1.0F) {
      return remainingDamage;
    }
    if (wearChance <= 0.0F) {
      return 0;
    }
    RandomSource random = level.getRandom();
    int actualLoss = 0;
    for (int i = 0; i < remainingDamage; i++) {
      if (random.nextFloat() < wearChance) {
        actualLoss++;
      }
    }
    return actualLoss;
  }

  /**
   * 电动物品能效返还：在服务端 PlayerTick 中追踪玩家穿戴/手持 6 个装备槽位的能量差值，
   * 仅对同一 ItemStack 实例的能耗按 (1 - wearChance) 比例返还能量，
   * 通用兼容原版/Mekanism/AE2 等所有暴露 NeoForge EnergyStorage 的电动装备，且杜绝机器放电槽刷电。
   */
  public static void tickEquippedEnergyEfficiency(ServerPlayer player) {
    EnumMap<EquipmentSlot, TrackedSlotEnergy> slots =
      TRACKED_PLAYER_ENERGY.computeIfAbsent(player, p ->
        new EnumMap<>(EquipmentSlot.class)
      );
    for (EquipmentSlot slot : EquipmentSlot.values()) {
      ItemStack stack = player.getItemBySlot(slot);
      if (stack.isEmpty()) {
        slots.remove(slot);
        continue;
      }
      float wearChance = resolveWearChance(stack);
      if (wearChance >= 1.0F) {
        slots.remove(slot);
        continue;
      }
      IEnergyStorage energy = stack.getCapability(
        Capabilities.EnergyStorage.ITEM
      );
      if (energy == null || !energy.canReceive()) {
        slots.remove(slot);
        continue;
      }
      int currentEnergy = energy.getEnergyStored();
      TrackedSlotEnergy tracked = slots.get(slot);
      if (tracked == null || tracked.lastStack != stack) {
        slots.put(slot, new TrackedSlotEnergy(stack, currentEnergy));
        continue;
      }
      int consumed = tracked.lastEnergy - currentEnergy;
      if (consumed > 0) {
        double exactRefund = consumed * (1.0D - (double) wearChance);
        int refund = (int) exactRefund;
        double frac = exactRefund - refund;
        if (frac > 0.0D && player.getRandom().nextDouble() < frac) {
          refund++;
        }
        if (refund > 0) {
          energy.receiveEnergy(refund, false);
        }
        tracked.lastEnergy = energy.getEnergyStored();
      } else {
        tracked.lastEnergy = currentEnergy;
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
    int count = clampCount(entry.count());
    return Component.translatable(
      "tooltip.coraconic.suite.augment.durability_entry",
      Component.translatable(
        "tooltip.coraconic.suite.augment.damage_boost.mark." + this.markIndex
      ),
      count,
      this.wearLabels[count - 1]
    );
  }
}
