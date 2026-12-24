/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.machine;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * 多线程机器输入槽「自动均分」工具。
 *
 * <p>按垂直列（同一输入位置的不同产线行）将相同物品均匀分配到同列槽位中：
 * <ul>
 *   <li>若同列仅存在一种物品（及空槽），则均分到该物品槽与空槽；</li>
 *   <li>若同列存在多种不同物品，则仅在同种物品各自的槽位之间均分，避免打乱配料。</li>
 * </ul>
 * 若已满足最大值与最小值之差不超过 1，则跳过写入以避免无效同步。
 */
public final class MachineAutoBalanceHelper {

  public static final String TAG_AUTO_BALANCE = "auto_balance";

  private MachineAutoBalanceHelper() {}

  /**
   * 对 {@code lineCount} 行 × {@code inputsPerLine} 列的输入槽执行逐列均分。
   *
   * @return 若实际调整了任意槽位数量则返回 {@code true}
   */
  public static boolean balanceColumns(
    ItemStackHandler inventory,
    int lineCount,
    int inputsPerLine
  ) {
    if (lineCount <= 1 || inputsPerLine <= 0) {
      return false;
    }

    boolean changed = false;
    for (int col = 0; col < inputsPerLine; col++) {
      List<Integer> emptySlots = new ArrayList<>();
      List<ItemGroup> groups = new ArrayList<>();

      for (int row = 0; row < lineCount; row++) {
        int slot = row * inputsPerLine + col;
        ItemStack stack = inventory.getStackInSlot(slot);
        if (stack.isEmpty()) {
          emptySlots.add(slot);
          continue;
        }
        ItemGroup matched = null;
        for (ItemGroup group : groups) {
          if (ItemStack.isSameItemSameComponents(group.prototype, stack)) {
            matched = group;
            break;
          }
        }
        if (matched == null) {
          matched = new ItemGroup(stack.copyWithCount(1));
          groups.add(matched);
        }
        matched.slots.add(slot);
        matched.counts.add(stack.getCount());
        matched.total += stack.getCount();
      }

      if (groups.isEmpty()) {
        continue;
      }

      // 单种物品：允许铺展到本列的空槽位
      if (groups.size() == 1) {
        ItemGroup single = groups.get(0);
        int maxStack = Math.max(1, single.prototype.getMaxStackSize());
        List<Integer> targetSlots = new ArrayList<>(
          single.slots.size() + emptySlots.size()
        );
        List<Integer> currentCounts = new ArrayList<>(
          single.slots.size() + emptySlots.size()
        );
        targetSlots.addAll(single.slots);
        currentCounts.addAll(single.counts);
        for (int emptySlot : emptySlots) {
          targetSlots.add(emptySlot);
          currentCounts.add(0);
        }
        if (
          distributeGroup(
            inventory,
            single.prototype,
            targetSlots,
            currentCounts,
            single.total,
            maxStack
          )
        ) {
          changed = true;
        }
      } else {
        // 多种物品：仅在同种物品各自的槽位内均分
        for (ItemGroup group : groups) {
          if (group.slots.size() <= 1) {
            continue;
          }
          int maxStack = Math.max(1, group.prototype.getMaxStackSize());
          if (
            distributeGroup(
              inventory,
              group.prototype,
              group.slots,
              group.counts,
              group.total,
              maxStack
            )
          ) {
            changed = true;
          }
        }
      }
    }
    return changed;
  }

  private static boolean distributeGroup(
    ItemStackHandler inventory,
    ItemStack prototype,
    List<Integer> slots,
    List<Integer> currentCounts,
    int total,
    int maxStack
  ) {
    int count = slots.size();
    if (count <= 1 || total <= 0) {
      return false;
    }

    int base = total / count;
    int remainder = total % count;
    if (base > maxStack) {
      return false;
    }
    if (base == maxStack && remainder > 0) {
      return false;
    }

    // 检查是否已处于均分状态（差值 <= 1 且无多余越界），避免无意义写入
    int min = Integer.MAX_VALUE;
    int max = Integer.MIN_VALUE;
    for (int cur : currentCounts) {
      if (cur < min) {
        min = cur;
      }
      if (cur > max) {
        max = cur;
      }
    }
    if (max - min <= 1) {
      return false;
    }

    boolean changed = false;
    for (int i = 0; i < count; i++) {
      int target = base + (i < remainder ? 1 : 0);
      if (currentCounts.get(i) != target) {
        int slot = slots.get(i);
        inventory.setStackInSlot(
          slot,
          target <= 0 ? ItemStack.EMPTY : prototype.copyWithCount(target)
        );
        changed = true;
      }
    }
    return changed;
  }

  private static final class ItemGroup {

    final ItemStack prototype;
    final List<Integer> slots = new ArrayList<>();
    final List<Integer> counts = new ArrayList<>();
    int total;

    ItemGroup(ItemStack prototype) {
      this.prototype = prototype;
    }
  }
}
