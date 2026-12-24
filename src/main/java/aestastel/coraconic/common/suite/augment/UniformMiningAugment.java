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
import aestastel.coraconic.common.suite.SuiteMaterialTier;
import aestastel.coraconic.common.suite.SuiteTargetCategory;
import java.util.Optional;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/**
 * 统速挖掘增强模块（单类别，武器/工具专属，单槽上限 8 个，烬龙级核心）：
 * <ul>
 *   <li>开启时覆盖 {@link MiningSpeedAugment}（挖掘加速模块）；</li>
 *   <li>将所有带原版可挖掘标签（镐 / 斧 / 锹 / 锄）且正常可破坏（{@code hardness > 0}）的方块的挖掘耗时
 *       统一固定为 {@code 1.2s ~ 0.3s}（硬编码指数下降查表，零数学函数调用）；</li>
 *   <li>标志色为 {@code #BA76F9}。</li>
 * </ul>
 */
public final class UniformMiningAugment implements SuiteAugment {

  public static final int ACCENT_COLOR_RGB = 0xBA76F9;
  public static final int MAX_PER_SLOT = 8;
  public static final String CONFLICT_GROUP = "uniform_mining";
  private static final float TICKS_PER_SECOND = 20.0F;
  /** 补偿 IEEE-754 浮点逐 tick 累加误差，确保第 N tick 恰好完成破坏而不额外多出 1 tick。 */
  private static final float PROGRESS_EPSILON = 1.0005F;

  private static final Set<SuiteTargetCategory> CATEGORIES = Set.of(
    SuiteTargetCategory.WEAPON,
    SuiteTargetCategory.TOOL
  );

  /**
   * 预计算指数下降挖掘耗时查表：1.2 × 0.25^((n - 1) / 7)，n ∈ [1, 8]。
   */
  private static final float[] DURATION_SECONDS = {
    1.20F,
    0.98F,
    0.81F,
    0.66F,
    0.54F,
    0.45F,
    0.37F,
    0.30F,
  };

  private static final String[] DURATION_LABELS = {
    "1.2",
    "0.98",
    "0.81",
    "0.66",
    "0.54",
    "0.45",
    "0.37",
    "0.3",
  };

  public static final UniformMiningAugment INSTANCE =
    new UniformMiningAugment();

  private final ResourceLocation id = ResourceLocation.fromNamespaceAndPath(
    CoraconicTech.MODID,
    "uniform_mining_module"
  );

  private UniformMiningAugment() {}

  private static int clampCount(int count) {
    if (count < 1) {
      return 1;
    }
    if (count > MAX_PER_SLOT) {
      return MAX_PER_SLOT;
    }
    return count;
  }

  /**
   * 判断指定装备上是否已安装且开启了统速挖掘模块。
   */
  public static boolean isActiveOn(ItemStack stack) {
    if (stack.isEmpty()) {
      return false;
    }
    EquipmentSuiteData data = stack.get(
      ModDataComponents.EQUIPMENT_SUITE.get()
    );
    if (data == null || !data.hasAnyAugment()) {
      return false;
    }
    ResourceLocation targetId = INSTANCE.id();
    for (InstalledAugmentEntry entry : data.installedEntries()) {
      if (entry.enabled() && targetId.equals(entry.augmentId())) {
        return true;
      }
    }
    return false;
  }

  /**
   * 判断方块是否带有任一原版可挖掘标签（镐 / 斧 / 锹 / 锄）。
   */
  public static boolean isMineableTagged(BlockState state) {
    return (
      state.is(BlockTags.MINEABLE_WITH_PICKAXE) ||
      state.is(BlockTags.MINEABLE_WITH_AXE) ||
      state.is(BlockTags.MINEABLE_WITH_SHOVEL) ||
      state.is(BlockTags.MINEABLE_WITH_HOE)
    );
  }

  public static float durationSecondsForCount(int count) {
    return DURATION_SECONDS[clampCount(count) - 1];
  }

  public static String durationLabelForCount(int count) {
    return DURATION_LABELS[clampCount(count) - 1];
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
    return SuiteMaterialTier.EMBERACONIC;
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
      "tooltip.coraconic.suite.augment.uniform_mining_entry",
      count,
      DURATION_LABELS[count - 1]
    );
  }

  @Override
  public void onBreakSpeed(
    PlayerEvent.BreakSpeed event,
    ItemStack tool,
    InstalledAugmentEntry entry
  ) {
    if (event.isCanceled()) {
      return;
    }
    BlockState state = event.getState();
    if (!isMineableTagged(state)) {
      return;
    }
    Player player = event.getEntity();
    Optional<BlockPos> posOpt = event.getPosition();
    float hardness;
    float divisor;
    if (posOpt.isPresent()) {
      BlockPos pos = posOpt.get();
      hardness = state.getDestroySpeed(player.level(), pos);
      divisor = state.canHarvestBlock(player.level(), pos, player)
        ? 30.0F
        : 100.0F;
    } else {
      hardness = state.getBlock().defaultDestroyTime();
      divisor = player.hasCorrectToolForDrops(state) ? 30.0F : 100.0F;
    }
    if (hardness <= 0.0F) {
      return;
    }
    float targetSeconds = durationSecondsForCount(entry.count());
    float unifiedSpeed =
      (hardness * divisor * PROGRESS_EPSILON) /
      (TICKS_PER_SECOND * targetSeconds);
    event.setNewSpeed(unifiedSpeed);
  }
}
