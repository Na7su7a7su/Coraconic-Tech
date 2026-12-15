/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.item;

import aestastel.coraconic.common.block.ItemStorageUnitBlock;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.Block;

/**
 * 物品存储单元的方块物品：在 tooltip 中以多行显示已占用槽位数与总容量，但不列出具体物品。
 *
 * <p>内容保存在 {@code minecraft:container} 组件中。tooltip 始终显示已占用格数
 * 与总格数容量；物品栏中还会按已占用槽位比例显示黄色空间条，具体物品名称、附魔
 * 等信息不会展示。
 *
 * <p>Block item for the item storage units. It summarises the occupied slots and
 * total slot capacity in the tooltip without listing individual items, and
 * shows a yellow occupied-slot bar in inventories.
 */
public class ItemStorageUnitItem extends BlockItem {

  /** 与物品存储界面的分级配色区分开的黄色空间条。 */
  private static final int BAR_COLOR = 0xCC9900;

  private final int totalSlots;

  public ItemStorageUnitItem(Block block, Properties properties) {
    super(block, properties);
    this.totalSlots =
      block instanceof ItemStorageUnitBlock storage ? storage.getSlots() : 0;
  }

  /**
   * 物品栏中的空间条：按照已占用槽位数量显示。
   *
   * <p>Inventory space bar: shown according to the number of occupied slots.
   */
  @Override
  public boolean isBarVisible(ItemStack stack) {
    return getOccupiedSlots(stack) > 0;
  }

  /**
   * 将已占用槽位数量映射到原版 13 像素耐久条宽度。
   *
   * <p>Maps the number of occupied slots to the vanilla 13-pixel bar width.
   */
  @Override
  public int getBarWidth(ItemStack stack) {
    int occupiedSlots = getOccupiedSlots(stack);
    if (occupiedSlots <= 0 || totalSlots <= 0) {
      return 0;
    }

    int width = (int) Math.round(
      (13.0D * (double) occupiedSlots) / (double) totalSlots
    );
    return Math.max(1, Math.min(13, width));
  }

  @Override
  public int getBarColor(ItemStack stack) {
    return BAR_COLOR;
  }

  /**
   * 统计已占用槽位（堆）数量：优先读取 {@code BLOCK_ENTITY_DATA} 中的库存，
   * 并向下兼容旧存档物品上的 {@code minecraft:container} 组件。
   *
   * <p>Counts occupied stacks from {@code BLOCK_ENTITY_DATA}, falling back to
   * legacy {@code minecraft:container} components.
   */
  private static int getOccupiedSlots(ItemStack stack) {
    CustomData entityData = stack.get(DataComponents.BLOCK_ENTITY_DATA);
    if (entityData != null) {
      CompoundTag root = entityData.copyTag();
      if (root.contains("inventory", Tag.TAG_COMPOUND)) {
        CompoundTag inv = root.getCompound("inventory");
        return inv.getList("Items", Tag.TAG_COMPOUND).size();
      }
    }

    ItemContainerContents contents = stack.getOrDefault(
      DataComponents.CONTAINER,
      ItemContainerContents.EMPTY
    );
    int occupiedSlots = 0;
    for (ItemStack ignored : contents.nonEmptyItems()) {
      occupiedSlots++;
    }
    return occupiedSlots;
  }

  /**
   * 追加多行容量汇总 tooltip（已占用格数 / 容量总格数）。
   *
   * <p>“已占用”统计的是非空槽位（堆）的数量，而不是物品总个数，因此最多
   * 显示为该等级的槽位上限（81 / 162 / 243 / 324）。
   *
   * <p>Appends the multi-line capacity tooltip (occupied slots and total slot
   * capacity).
   */
  @Override
  public void appendHoverText(
    ItemStack stack,
    Item.TooltipContext context,
    List<Component> tooltipComponents,
    TooltipFlag tooltipFlag
  ) {
    super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);

    int occupiedSlots = getOccupiedSlots(stack);
    StorageUnitTooltip.appendLine(
      tooltipComponents,
      "tooltip.coraconic.storage_unit.occupied",
      ChatFormatting.RED,
      Component.translatable(
        "tooltip.coraconic.storage_unit.value.slots",
        occupiedSlots
      )
    );
    StorageUnitTooltip.appendLine(
      tooltipComponents,
      "tooltip.coraconic.storage_unit.capacity",
      ChatFormatting.GREEN,
      Component.translatable(
        "tooltip.coraconic.storage_unit.value.slots",
        this.totalSlots
      )
    );
  }
}
