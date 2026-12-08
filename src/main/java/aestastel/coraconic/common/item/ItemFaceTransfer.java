/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.item;

import aestastel.coraconic.common.energy.EnergyFaceMode;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import org.jetbrains.annotations.Nullable;

/**
 * 工作机器六面物品主动推拉逻辑。
 *
 * <p>每个 tick 根据六个世界面的 {@link EnergyFaceMode}，从允许输入的面邻接容器
 * 抽取物品填入原料槽，并将成品槽物品推送到允许输出的面邻接容器。
 *
 * <p>Active per-face item push/pull helper for working machines.
 */
public final class ItemFaceTransfer {

  private ItemFaceTransfer() {}

  public static void transferFaces(
    @Nullable Level level,
    BlockPos pos,
    ItemFaceConfigurable config,
    IItemHandler inventory,
    int inputStart,
    int inputCount,
    int outputStart,
    int outputCount
  ) {
    transferFaces(
      level,
      pos,
      config,
      inventory,
      inputStart,
      inputCount,
      outputStart,
      outputCount,
      false
    );
  }

  public static void transferFaces(
    @Nullable Level level,
    BlockPos pos,
    ItemFaceConfigurable config,
    IItemHandler inventory,
    int inputStart,
    int inputCount,
    int outputStart,
    int outputCount,
    boolean extractInvalidInputs
  ) {
    if (level == null || level.isClientSide) {
      return;
    }

    boolean canPullAny =
      inputCount > 0 && hasInputSpace(inventory, inputStart, inputCount);
    boolean canPushAny =
      (outputCount > 0 && hasAnyItem(inventory, outputStart, outputCount)) ||
      (extractInvalidInputs &&
        inputCount > 0 &&
        hasAnyInvalidInput(inventory, inputStart, inputCount));
    if (!canPullAny && !canPushAny) {
      return;
    }

    for (Direction side : Direction.values()) {
      EnergyFaceMode mode = config.getItemFaceMode(side);
      if (mode == EnergyFaceMode.BLOCKED) {
        continue;
      }

      IItemHandler neighbour = level.getCapability(
        Capabilities.ItemHandler.BLOCK,
        pos.relative(side),
        side.getOpposite()
      );
      if (neighbour == null) {
        continue;
      }

      if (mode.allowsOutput() && canPushAny) {
        if (outputCount > 0) {
          pushFromRange(inventory, outputStart, outputCount, neighbour);
        }
        if (extractInvalidInputs && inputCount > 0) {
          pushInvalidInputs(inventory, inputStart, inputCount, neighbour);
        }
      }

      if (mode.allowsInput() && canPullAny) {
        pullIntoRange(neighbour, inventory, inputStart, inputCount);
      }
    }
  }

  private static void pushFromRange(
    IItemHandler self,
    int start,
    int count,
    IItemHandler neighbour
  ) {
    for (int slot = start; slot < start + count; slot++) {
      ItemStack inSlot = self.getStackInSlot(slot);
      if (inSlot.isEmpty()) {
        continue;
      }
      ItemStack simulated = self.extractItem(slot, inSlot.getCount(), true);
      if (simulated.isEmpty()) {
        continue;
      }
      ItemStack remainder = ItemHandlerHelper.insertItemStacked(
        neighbour,
        simulated,
        true
      );
      int accepted = simulated.getCount() - remainder.getCount();
      if (accepted <= 0) {
        continue;
      }
      ItemStack extracted = self.extractItem(slot, accepted, false);
      if (!extracted.isEmpty()) {
        ItemStack leftover = ItemHandlerHelper.insertItemStacked(
          neighbour,
          extracted,
          false
        );
        if (!leftover.isEmpty()) {
          self.insertItem(slot, leftover, false);
        }
        return;
      }
    }
  }

  private static void pushInvalidInputs(
    IItemHandler self,
    int start,
    int count,
    IItemHandler neighbour
  ) {
    for (int slot = start; slot < start + count; slot++) {
      ItemStack inSlot = self.getStackInSlot(slot);
      if (inSlot.isEmpty() || self.isItemValid(slot, inSlot)) {
        continue;
      }
      ItemStack simulated = self.extractItem(slot, inSlot.getCount(), true);
      if (simulated.isEmpty()) {
        continue;
      }
      ItemStack remainder = ItemHandlerHelper.insertItemStacked(
        neighbour,
        simulated,
        true
      );
      int accepted = simulated.getCount() - remainder.getCount();
      if (accepted <= 0) {
        continue;
      }
      ItemStack extracted = self.extractItem(slot, accepted, false);
      if (!extracted.isEmpty()) {
        ItemStack leftover = ItemHandlerHelper.insertItemStacked(
          neighbour,
          extracted,
          false
        );
        if (!leftover.isEmpty()) {
          self.insertItem(slot, leftover, false);
        }
        return;
      }
    }
  }

  private static void pullIntoRange(
    IItemHandler neighbour,
    IItemHandler self,
    int start,
    int count
  ) {
    for (int srcSlot = 0; srcSlot < neighbour.getSlots(); srcSlot++) {
      ItemStack stack = neighbour.getStackInSlot(srcSlot);
      if (stack.isEmpty()) {
        continue;
      }
      ItemStack simulated = neighbour.extractItem(
        srcSlot,
        stack.getMaxStackSize(),
        true
      );
      if (simulated.isEmpty()) {
        continue;
      }
      ItemStack remainder = insertIntoRange(
        self,
        start,
        count,
        simulated,
        true
      );
      int accepted = simulated.getCount() - remainder.getCount();
      if (accepted <= 0) {
        continue;
      }
      ItemStack extracted = neighbour.extractItem(srcSlot, accepted, false);
      if (!extracted.isEmpty()) {
        ItemStack leftover = insertIntoRange(
          self,
          start,
          count,
          extracted,
          false
        );
        if (!leftover.isEmpty()) {
          neighbour.insertItem(srcSlot, leftover, false);
        }
        return;
      }
    }
  }

  private static ItemStack insertIntoRange(
    IItemHandler handler,
    int start,
    int count,
    ItemStack stack,
    boolean simulate
  ) {
    ItemStack remaining = stack;
    // 先合并已有相同物品槽位，再填入空槽位
    for (int slot = start; slot < start + count && !remaining.isEmpty(); slot++) {
      if (!handler.getStackInSlot(slot).isEmpty()) {
        remaining = handler.insertItem(slot, remaining, simulate);
      }
    }
    for (int slot = start; slot < start + count && !remaining.isEmpty(); slot++) {
      if (handler.getStackInSlot(slot).isEmpty()) {
        remaining = handler.insertItem(slot, remaining, simulate);
      }
    }
    return remaining;
  }

  private static boolean hasInputSpace(
    IItemHandler inventory,
    int start,
    int count
  ) {
    for (int slot = start; slot < start + count; slot++) {
      ItemStack stack = inventory.getStackInSlot(slot);
      if (
        stack.isEmpty() ||
        stack.getCount() <
          Math.min(stack.getMaxStackSize(), inventory.getSlotLimit(slot))
      ) {
        return true;
      }
    }
    return false;
  }

  private static boolean hasAnyItem(
    IItemHandler inventory,
    int start,
    int count
  ) {
    for (int slot = start; slot < start + count; slot++) {
      if (!inventory.getStackInSlot(slot).isEmpty()) {
        return true;
      }
    }
    return false;
  }

  private static boolean hasAnyInvalidInput(
    IItemHandler inventory,
    int start,
    int count
  ) {
    for (int slot = start; slot < start + count; slot++) {
      ItemStack stack = inventory.getStackInSlot(slot);
      if (!stack.isEmpty() && !inventory.isItemValid(slot, stack)) {
        return true;
      }
    }
    return false;
  }
}
