/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.machine.upgrade;

import java.util.function.Consumer;
import java.util.function.IntFunction;
import java.util.function.Predicate;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * 机器批处理计算与扣料辅助工具。
 *
 * <p>在保持单个配方耗时不变的前提下，根据批处理插件数量、原料槽可凑齐的完整份数
 * 以及成品槽剩余可容纳空间，计算实际批处理数量，并支持干跑探测与整批输出合并。
 */
public final class MachineBatchSupport {

  private MachineBatchSupport() {}

  /**
   * {@return 成品槽当前还能容纳多少份完整配方产物（兼容且可叠加时 >= 0）}
   */
  public static int outputCapacityBatches(
    ItemStack currentOutput,
    ItemStack singleResult
  ) {
    if (singleResult.isEmpty() || singleResult.getCount() <= 0) {
      return 0;
    }
    int perBatchCount = singleResult.getCount();
    if (currentOutput.isEmpty()) {
      return Math.max(0, singleResult.getMaxStackSize() / perBatchCount);
    }
    if (!ItemStack.isSameItemSameComponents(currentOutput, singleResult)) {
      return 0;
    }
    int free = Math.max(0, currentOutput.getMaxStackSize() - currentOutput.getCount());
    return free / perBatchCount;
  }

  /**
   * 干跑探测一组输入槽位最多能连续满足多少份配方（不超过 {@code limit}）。
   */
  public static int countAvailableBatches(
    int limit,
    int inputSlotCount,
    IntFunction<ItemStack> slotGetter,
    Predicate<Container> matcher,
    Consumer<Container> oneConsumer
  ) {
    if (limit <= 0) {
      return 0;
    }
    SimpleContainer dryRun = new SimpleContainer(inputSlotCount);
    for (int i = 0; i < inputSlotCount; i++) {
      ItemStack s = slotGetter.apply(i);
      dryRun.setItem(i, s.isEmpty() ? ItemStack.EMPTY : s.copy());
    }
    int count = 0;
    while (count < limit && matcher.test(dryRun)) {
      oneConsumer.accept(dryRun);
      count++;
    }
    return count;
  }

  /**
   * 根据单槽输入与输出容量计算单槽型机器（粉碎/熔炼）的实际批次数。
   */
  public static int computeSingleSlotBatch(
    int maxBatch,
    ItemStack inputStack,
    ItemStack currentOutput,
    ItemStack singleResult
  ) {
    if (inputStack.isEmpty() || maxBatch <= 0) {
      return 0;
    }
    int outCap = outputCapacityBatches(currentOutput, singleResult);
    return Math.min(maxBatch, Math.min(inputStack.getCount(), outCap));
  }

  /**
   * 将 {@code batchSize} 份配方产物写入目标输出槽。
   */
  public static void insertBatchOutput(
    ItemStackHandler inventory,
    int outputSlot,
    ItemStack singleResult,
    int batchSize
  ) {
    if (singleResult.isEmpty() || batchSize <= 0) {
      return;
    }
    int totalCount = Math.min(
      singleResult.getMaxStackSize(),
      singleResult.getCount() * batchSize
    );
    ItemStack current = inventory.getStackInSlot(outputSlot);
    if (current.isEmpty()) {
      inventory.setStackInSlot(outputSlot, singleResult.copyWithCount(totalCount));
    } else {
      current.grow(totalCount);
      inventory.setStackInSlot(outputSlot, current);
    }
  }
}
