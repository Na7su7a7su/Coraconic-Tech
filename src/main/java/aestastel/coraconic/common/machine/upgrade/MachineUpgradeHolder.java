/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.machine.upgrade;

import aestastel.coraconic.common.item.MachineUpgradeItem;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * 机器插件状态持有器：维护各升级项已安装数量，以及悬浮窗的加装槽与取出槽。
 *
 * <p>插件放入 {@link #INSTALL_SLOT} 后立即安装并消耗对应数量；玩家在悬浮窗选中
 * 升级项并点击取出时，减少计数并在 {@link #EXTRACT_SLOT} 生成对应插件物品。
 *
 * <p>Holds installed upgrade counts plus the floating window's install and
 * extract slots. Items placed in {@link #INSTALL_SLOT} are immediately consumed
 * into counts; extracting decrements the count and spawns the item into
 * {@link #EXTRACT_SLOT}.
 */
public final class MachineUpgradeHolder {

  public static final String TAG_KEY = "machine_upgrades";
  private static final String COUNTS_KEY = "counts";
  private static final String SLOTS_KEY = "slots";

  /** 加装槽：放入插件物品后自动消耗并安装。 */
  public static final int INSTALL_SLOT = 0;
  /** 取出槽：点击取出已安装插件时在此生成物品。 */
  public static final int EXTRACT_SLOT = 1;
  public static final int SLOT_COUNT = 2;

  private final int[] counts = new int[MachineUpgradeType.COUNT];
  private final EnumSet<MachineUpgradeType> supportedTypes;
  private final Runnable onChanged;
  private boolean installing;

  private final ItemStackHandler slots = new ItemStackHandler(SLOT_COUNT) {
    @Override
    protected void onContentsChanged(int slot) {
      if (slot == INSTALL_SLOT && !installing) {
        tryInstallFromSlot();
      }
      onChanged.run();
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
      if (slot != INSTALL_SLOT) {
        return false;
      }
      MachineUpgradeType type = MachineUpgradeType.fromStack(stack);
      return type != null && supports(type);
    }
  };

  public MachineUpgradeHolder(Runnable onChanged) {
    this(MachineUpgradeType.STANDARD_MACHINE_UPGRADES, onChanged);
  }

  public MachineUpgradeHolder(
    Set<MachineUpgradeType> supportedTypes,
    Runnable onChanged
  ) {
    this.supportedTypes =
      supportedTypes == null || supportedTypes.isEmpty()
        ? EnumSet.noneOf(MachineUpgradeType.class)
        : EnumSet.copyOf(supportedTypes);
    this.onChanged = onChanged;
  }

  public static int maskOf(Set<MachineUpgradeType> types) {
    int mask = 0;
    for (MachineUpgradeType type : types) {
      mask |= 1 << type.ordinal();
    }
    return mask;
  }

  public boolean supports(MachineUpgradeType type) {
    return this.supportedTypes.contains(type);
  }

  public Set<MachineUpgradeType> getSupportedTypes() {
    return Collections.unmodifiableSet(this.supportedTypes);
  }

  public int getSupportedMask() {
    return maskOf(this.supportedTypes);
  }

  /** {@return 加装槽与取出槽的物品处理器} */
  public ItemStackHandler getSlots() {
    return this.slots;
  }

  /** {@return 指定升级项当前已安装数量} */
  public int getCount(MachineUpgradeType type) {
    return this.counts[type.ordinal()];
  }

  /** 直接设置指定升级项数量（用于测试或同步），自动钳制在 {@code [0, maxCount]}；不支持类型恒为 0。 */
  public void setCount(MachineUpgradeType type, int count) {
    int clamped = supports(type)
      ? Math.max(0, Math.min(count, MachineUpgradeTable.maxCount(type)))
      : 0;
    if (this.counts[type.ordinal()] == clamped) {
      return;
    }
    this.counts[type.ordinal()] = clamped;
    this.onChanged.run();
  }

  /**
   * 尝试直接加装指定数量的插件，返回实际安装的数量（不超过该升级项上限）。
   *
   * <p>Attempts to install up to {@code amount} plugins of the given type,
   * capped by {@link MachineUpgradeTable#maxCount(MachineUpgradeType)}.
   */
  public int tryInstall(MachineUpgradeType type, int amount) {
    if (amount <= 0 || !supports(type)) {
      return 0;
    }
    int max = MachineUpgradeTable.maxCount(type);
    int current = this.counts[type.ordinal()];
    int space = max - current;
    if (space <= 0) {
      return 0;
    }
    int installed = Math.min(space, amount);
    this.counts[type.ordinal()] = current + installed;
    this.onChanged.run();
    return installed;
  }

  /**
   * 尝试消耗 {@link #INSTALL_SLOT} 中的插件物品并累加对应升级项计数。
   *
   * <p>若当前升级项已达上限，多余物品保留在加装槽中不消耗。
   */
  public boolean tryInstallFromSlot() {
    if (this.installing) {
      return false;
    }
    ItemStack stack = this.slots.getStackInSlot(INSTALL_SLOT);
    MachineUpgradeType type = MachineUpgradeType.fromStack(stack);
    if (type == null || !supports(type)) {
      return false;
    }
    int max = MachineUpgradeTable.maxCount(type);
    int current = this.counts[type.ordinal()];
    int space = max - current;
    if (space <= 0) {
      return false;
    }

    int toInstall = Math.min(space, stack.getCount());
    this.installing = true;
    try {
      this.counts[type.ordinal()] = current + toInstall;
      ItemStack remaining = stack.copy();
      remaining.shrink(toInstall);
      this.slots.setStackInSlot(
        INSTALL_SLOT,
        remaining.isEmpty() ? ItemStack.EMPTY : remaining
      );
    } finally {
      this.installing = false;
    }
    this.onChanged.run();
    return true;
  }

  /**
   * 尝试从已安装的指定升级项中取出 1 个插件并生成到 {@link #EXTRACT_SLOT}。
   *
   * @return 取出成功返回 {@code true}；计数为 0 或取出槽无法容纳时返回 {@code false}
   */
  public boolean tryExtractUpgrade(MachineUpgradeType type) {
    int current = this.counts[type.ordinal()];
    if (current <= 0) {
      return false;
    }

    Item pluginItem = type.pluginItem();
    if (pluginItem == null || pluginItem == Items.AIR) {
      return false;
    }
    ItemStack existing = this.slots.getStackInSlot(EXTRACT_SLOT);
    if (!existing.isEmpty()) {
      if (
        !existing.is(pluginItem) ||
        existing.getCount() >= existing.getMaxStackSize()
      ) {
        return false;
      }
      ItemStack updated = existing.copy();
      updated.grow(1);
      this.counts[type.ordinal()] = current - 1;
      this.slots.setStackInSlot(EXTRACT_SLOT, updated);
    } else {
      this.counts[type.ordinal()] = current - 1;
      this.slots.setStackInSlot(EXTRACT_SLOT, new ItemStack(pluginItem, 1));
    }
    this.onChanged.run();
    return true;
  }

  /** {@return 是否存在已安装插件或槽位内残留物品} */
  public boolean hasNonDefaultState() {
    for (int count : this.counts) {
      if (count > 0) {
        return true;
      }
    }
    for (int slot = 0; slot < SLOT_COUNT; slot++) {
      if (!this.slots.getStackInSlot(slot).isEmpty()) {
        return true;
      }
    }
    return false;
  }

  public void save(CompoundTag tag, HolderLookup.Provider registries) {
    if (!hasNonDefaultState()) {
      return;
    }
    CompoundTag upgradeTag = new CompoundTag();
    upgradeTag.putIntArray(COUNTS_KEY, this.counts.clone());
    upgradeTag.put(SLOTS_KEY, this.slots.serializeNBT(registries));
    tag.put(TAG_KEY, upgradeTag);
  }

  public void load(CompoundTag tag, HolderLookup.Provider registries) {
    for (int i = 0; i < this.counts.length; i++) {
      this.counts[i] = 0;
    }
    for (int slot = 0; slot < SLOT_COUNT; slot++) {
      this.slots.setStackInSlot(slot, ItemStack.EMPTY);
    }
    if (!tag.contains(TAG_KEY, Tag.TAG_COMPOUND)) {
      return;
    }
    CompoundTag upgradeTag = tag.getCompound(TAG_KEY);
    if (upgradeTag.contains(COUNTS_KEY, Tag.TAG_INT_ARRAY)) {
      int[] loaded = upgradeTag.getIntArray(COUNTS_KEY);
      for (int i = 0; i < Math.min(loaded.length, this.counts.length); i++) {
        MachineUpgradeType type = MachineUpgradeType.byOrdinal(i);
        this.counts[i] = supports(type)
          ? Math.max(0, Math.min(loaded[i], MachineUpgradeTable.maxCount(type)))
          : 0;
      }
    }
    if (upgradeTag.contains(SLOTS_KEY, Tag.TAG_COMPOUND)) {
      this.installing = true;
      try {
        this.slots.deserializeNBT(registries, upgradeTag.getCompound(SLOTS_KEY));
      } finally {
        this.installing = false;
      }
    }
  }
}
