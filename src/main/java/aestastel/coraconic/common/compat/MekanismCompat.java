/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.compat;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.fml.ModList;
import org.jetbrains.annotations.Nullable;

/**
 * 通用机械（Mekanism）模组软适配：
 * <ul>
 *   <li>当检测到 {@code mekanism} 已加载且注册了过滤升级（{@code mekanism:upgrade_filter}）
 *       与重水（{@code mekanism:heavy_water}）时，允许流体提取泵在插件槽中安装过滤升级；</li>
 *   <li>安装过滤升级后，当流体提取泵正下方连通水源时，无限抽取并在内部缓存中输出重水
 *       （{@code mekanism:heavy_water}），同样不消耗水源方块。</li>
 * </ul>
 *
 * <p>零硬依赖：全部通过 {@link ModList} 与内置注册表按 {@link ResourceLocation} 动态解析。
 */
public final class MekanismCompat {

  public static final String MOD_ID = "mekanism";

  public static final ResourceLocation UPGRADE_FILTER_ID =
    ResourceLocation.fromNamespaceAndPath(MOD_ID, "upgrade_filter");
  public static final ResourceLocation HEAVY_WATER_ID =
    ResourceLocation.fromNamespaceAndPath(MOD_ID, "heavy_water");

  private MekanismCompat() {}

  /** {@return 通用机械（{@code mekanism}）是否已加载} */
  public static boolean isLoaded() {
    ModList modList = ModList.get();
    return modList != null && modList.isLoaded(MOD_ID);
  }

  /** {@return 注册 ID 是否为通用机械过滤升级} */
  public static boolean isFilterUpgradeId(@Nullable ResourceLocation id) {
    return UPGRADE_FILTER_ID.equals(id);
  }

  /** {@return 注册 ID 是否为通用机械重水} */
  public static boolean isHeavyWaterId(@Nullable ResourceLocation id) {
    return HEAVY_WATER_ID.equals(id);
  }

  /** {@return 当通用机械已加载时返回 {@code mekanism:upgrade_filter} 物品，否则返回 {@code null}} */
  public static @Nullable Item getFilterUpgradeItem() {
    if (!isLoaded()) {
      return null;
    }
    Item item = BuiltInRegistries.ITEM.getOptional(UPGRADE_FILTER_ID).orElse(
      null
    );
    return item == null || item == Items.AIR ? null : item;
  }

  /** {@return 当通用机械已加载时返回 {@code mekanism:heavy_water} 流体，否则返回 {@code null}} */
  public static @Nullable Fluid getHeavyWaterFluid() {
    if (!isLoaded()) {
      return null;
    }
    Fluid fluid = BuiltInRegistries.FLUID.getOptional(HEAVY_WATER_ID).orElse(
      null
    );
    return fluid == null || fluid == Fluids.EMPTY ? null : fluid;
  }

  /** {@return 通用机械已加载且过滤升级物品与重水流体均已注册} */
  public static boolean isFilterUpgradeAvailable() {
    return getFilterUpgradeItem() != null && getHeavyWaterFluid() != null;
  }

  /** {@return 物品堆是否为通用机械过滤升级（{@code mekanism:upgrade_filter}）} */
  public static boolean isFilterUpgradeItem(ItemStack stack) {
    if (stack.isEmpty() || !isLoaded()) {
      return false;
    }
    return isFilterUpgradeId(BuiltInRegistries.ITEM.getKey(stack.getItem()));
  }

  /**
   * 解析流体提取泵在抽取水源时的实际产出流体：
   * 若已安装过滤升级且通用机械重水可用，则产出 {@code mekanism:heavy_water}，否则保持原水源流体。
   */
  public static Fluid resolvePumpWaterOutput(
    Fluid waterFluid,
    boolean filterInstalled
  ) {
    if (!filterInstalled) {
      return waterFluid;
    }
    Fluid heavyWater = getHeavyWaterFluid();
    return heavyWater != null ? heavyWater : waterFluid;
  }
}
