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
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.Nullable;

/**
 * 带面模式门控与槽位隔离的物品能力视图。
 *
 * <p>仅允许在 {@code inputSlots} 范围内执行插入（当模式允许输入时），仅允许在
 * {@code outputSlots} 范围内执行抽取（当模式允许输出时），防止外部管道误操作
 * 机器的充电/能源槽。
 *
 * <p>Per-face gated {@link IItemHandler} wrapper isolating input and output
 * slot ranges from internal energy/charge slots.
 */
public final class ItemFaceStorage implements IItemHandler {

  private final IItemHandler delegate;
  private final ItemFaceConfigurable config;
  @Nullable
  private final Direction side;
  private final int inputStart;
  private final int inputCount;
  private final int outputStart;
  private final int outputCount;
  private final boolean extractInvalidInputs;

  public ItemFaceStorage(
    IItemHandler delegate,
    ItemFaceConfigurable config,
    @Nullable Direction side,
    int inputStart,
    int inputCount,
    int outputStart,
    int outputCount,
    boolean extractInvalidInputs
  ) {
    this.delegate = delegate;
    this.config = config;
    this.side = side;
    this.inputStart = inputStart;
    this.inputCount = inputCount;
    this.outputStart = outputStart;
    this.outputCount = outputCount;
    this.extractInvalidInputs = extractInvalidInputs;
  }

  private EnergyFaceMode mode() {
    return this.config.getItemFaceMode(this.side);
  }

  private boolean isInputSlot(int slot) {
    return (
      this.inputCount > 0 &&
      slot >= this.inputStart &&
      slot < this.inputStart + this.inputCount
    );
  }

  private boolean isOutputSlot(int slot) {
    return (
      this.outputCount > 0 &&
      slot >= this.outputStart &&
      slot < this.outputStart + this.outputCount
    );
  }

  @Override
  public int getSlots() {
    return this.delegate.getSlots();
  }

  @Override
  public ItemStack getStackInSlot(int slot) {
    return this.delegate.getStackInSlot(slot);
  }

  @Override
  public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
    if (
      stack.isEmpty() || !mode().allowsInput() || !isInputSlot(slot)
    ) {
      return stack;
    }
    return this.delegate.insertItem(slot, stack, simulate);
  }

  @Override
  public ItemStack extractItem(int slot, int amount, boolean simulate) {
    if (amount <= 0 || !mode().allowsOutput()) {
      return ItemStack.EMPTY;
    }
    if (isOutputSlot(slot)) {
      return this.delegate.extractItem(slot, amount, simulate);
    }
    if (this.extractInvalidInputs && isInputSlot(slot)) {
      ItemStack existing = this.delegate.getStackInSlot(slot);
      if (!existing.isEmpty() && !this.delegate.isItemValid(slot, existing)) {
        return this.delegate.extractItem(slot, amount, simulate);
      }
    }
    return ItemStack.EMPTY;
  }

  @Override
  public int getSlotLimit(int slot) {
    return this.delegate.getSlotLimit(slot);
  }

  @Override
  public boolean isItemValid(int slot, ItemStack stack) {
    return (
      mode().allowsInput() &&
      isInputSlot(slot) &&
      this.delegate.isItemValid(slot, stack)
    );
  }
}
