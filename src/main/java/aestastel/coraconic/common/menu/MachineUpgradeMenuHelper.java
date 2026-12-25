/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.menu;

import aestastel.coraconic.common.item.MachineUpgradeItem;
import aestastel.coraconic.common.machine.upgrade.MachineUpgradeConfigurable;
import aestastel.coraconic.common.machine.upgrade.MachineUpgradeHolder;
import aestastel.coraconic.common.machine.upgrade.MachineUpgradeTable;
import aestastel.coraconic.common.machine.upgrade.MachineUpgradeType;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.SlotItemHandler;
import org.jetbrains.annotations.Nullable;

/**
 * 工作机器菜单的插件同步、悬浮槽位与取出按钮处理辅助类。
 *
 * <p>Shared menu helper for synchronizing upgrade counts, managing toggleable
 * install/extract popup slots, and handling upgrade extraction clicks.
 */
public final class MachineUpgradeMenuHelper {

  /** 悬浮插件窗口加装槽相对主 GUI 原点的默认 X 坐标。 */
  public static final int INSTALL_SLOT_X = -83;
  /** 悬浮插件窗口取出槽相对主 GUI 原点的默认 X 坐标。 */
  public static final int EXTRACT_SLOT_X = -39;
  /** 悬浮插件窗口槽位相对主 GUI 原点的默认 Y 坐标。 */
  public static final int POPUP_SLOT_Y = 147;
  private static final int INSTALL_WELL_REL_X = 19;
  private static final int EXTRACT_WELL_REL_X = 63;
  private static final int SLOT_WELL_REL_Y = 123;

  private static final int ALL_SUPPORTED_MASK =
    MachineUpgradeHolder.maskOf(MachineUpgradeType.STANDARD_MACHINE_UPGRADES);

  private final int[] syncedCounts = new int[MachineUpgradeType.COUNT];
  private int supportedMask;
  private PopupSlot installSlot;
  private PopupSlot extractSlot;

  public MachineUpgradeMenuHelper(
    @Nullable MachineUpgradeConfigurable blockEntity
  ) {
    IItemHandler upgradeSlots =
      blockEntity != null
        ? blockEntity.getUpgradeHolder().getSlots()
        : new ItemStackHandler(MachineUpgradeHolder.SLOT_COUNT);
    this.supportedMask =
      blockEntity != null
        ? blockEntity.getSupportedUpgradeMask()
        : ALL_SUPPORTED_MASK;
    for (MachineUpgradeType type : MachineUpgradeType.values()) {
      this.syncedCounts[type.ordinal()] =
        blockEntity != null ? blockEntity.getUpgradeCount(type) : 0;
    }

    this.installSlot = new PopupSlot(
      upgradeSlots,
      MachineUpgradeHolder.INSTALL_SLOT,
      INSTALL_SLOT_X,
      POPUP_SLOT_Y,
      true,
      type -> supportsMaskBit(this.supportedMask, type)
    );
    this.extractSlot = new PopupSlot(
      upgradeSlots,
      MachineUpgradeHolder.EXTRACT_SLOT,
      EXTRACT_SLOT_X,
      POPUP_SLOT_Y,
      false,
      type -> false
    );
  }

  private static boolean supportsMaskBit(int mask, MachineUpgradeType type) {
    return (mask & (1 << type.ordinal())) != 0;
  }

  /** 将加装槽与取出槽注册到容器菜单末尾（不改变原有机器与背包槽位下标）。 */
  public void addSlots(Consumer<Slot> slotAdder) {
    slotAdder.accept(this.installSlot);
    slotAdder.accept(this.extractSlot);
  }

  /** 控制两个悬浮槽位是否激活渲染与响应交互。 */
  public void setPopupVisible(boolean visible) {
    this.installSlot.setActive(visible);
    this.extractSlot.setActive(visible);
  }

  /** {@return 插件悬浮窗当前是否处于打开状态（两端同步）} */
  public boolean isPopupVisible() {
    return this.installSlot.isActive();
  }

  /**
   * {@return 当前悬浮窗已打开且物品为本机支持的升级插件}
   */
  public boolean isQuickInstallCandidate(ItemStack stack) {
    if (!isPopupVisible()) {
      return false;
    }
    MachineUpgradeType type = MachineUpgradeType.fromStack(stack);
    return type != null && supportsMaskBit(this.supportedMask, type);
  }

  /**
   * 在插件悬浮窗打开时，将玩家背包中 Shift+左键的受支持插件直接安装进机器；
   * 超出单类上限的余量保留在玩家原背包槽位，不残留在加装槽内。
   *
   * @return 实际安装了至少 1 个插件返回 {@code true}；已满或不满足条件返回 {@code false}
   */
  public boolean tryQuickInstallFromPlayer(
    Player player,
    ItemStack stack,
    @Nullable MachineUpgradeConfigurable blockEntity,
    Runnable broadcastChanges
  ) {
    if (!isQuickInstallCandidate(stack)) {
      return false;
    }
    MachineUpgradeType type = MachineUpgradeType.fromStack(stack);
    if (type == null) {
      return false;
    }
    if (!player.level().isClientSide && blockEntity != null) {
      int installed = blockEntity
        .getUpgradeHolder()
        .tryInstall(type, stack.getCount());
      if (installed <= 0) {
        return false;
      }
      stack.shrink(installed);
      this.syncedCounts[type.ordinal()] = blockEntity.getUpgradeCount(type);
      player
        .level()
        .playSound(
          null,
          player.blockPosition(),
          SoundEvents.ITEM_PICKUP,
          SoundSource.BLOCKS,
          0.4F,
          1.15F
        );
      broadcastChanges.run();
      return true;
    }
    int max = MachineUpgradeTable.maxCount(type);
    int space = Math.max(0, max - this.syncedCounts[type.ordinal()]);
    int installed = Math.min(space, stack.getCount());
    if (installed <= 0) {
      return false;
    }
    stack.shrink(installed);
    this.syncedCounts[type.ordinal()] += installed;
    return true;
  }

  /** 根据悬浮窗相对主 GUI 原点的位置动态重定位加装槽与取出槽。 */
  public void setPopupPosition(
    AbstractContainerMenu menu,
    int panelRelX,
    int panelRelY
  ) {
    int nextInstallX = panelRelX + INSTALL_WELL_REL_X;
    int nextExtractX = panelRelX + EXTRACT_WELL_REL_X;
    int nextY = panelRelY + SLOT_WELL_REL_Y;
    if (
      this.installSlot.x == nextInstallX &&
      this.extractSlot.x == nextExtractX &&
      this.installSlot.y == nextY
    ) {
      return;
    }
    this.installSlot = replaceSlot(menu, this.installSlot, nextInstallX, nextY);
    this.extractSlot = replaceSlot(menu, this.extractSlot, nextExtractX, nextY);
  }

  public Slot getInstallSlot() {
    return this.installSlot;
  }

  public Slot getExtractSlot() {
    return this.extractSlot;
  }

  private static PopupSlot replaceSlot(
    AbstractContainerMenu menu,
    PopupSlot existing,
    int nextX,
    int nextY
  ) {
    PopupSlot replacement = new PopupSlot(
      existing.getItemHandler(),
      existing.getSlotIndex(),
      nextX,
      nextY,
      existing.allowPlace,
      existing.supportPredicate
    );
    int menuIndex = existing.menuSlotIndex();
    replacement.setMenuSlotIndex(menuIndex);
    replacement.setActive(existing.isActive());
    if (menuIndex >= 0 && menuIndex < menu.slots.size()) {
      menu.slots.set(menuIndex, replacement);
    }
    return replacement;
  }

  public int getData(
    int relativeIndex,
    boolean clientSide,
    @Nullable MachineUpgradeConfigurable blockEntity
  ) {
    if (relativeIndex == MachineUpgradeMenu.SUPPORTED_MASK_INDEX) {
      if (!clientSide && blockEntity != null) {
        return blockEntity.getSupportedUpgradeMask();
      }
      return this.supportedMask;
    }
    MachineUpgradeType type = MachineUpgradeType.byOrdinal(relativeIndex);
    if (!clientSide && blockEntity != null) {
      return blockEntity.getUpgradeCount(type);
    }
    return this.syncedCounts[type.ordinal()];
  }

  public void setData(int relativeIndex, int value) {
    if (relativeIndex == MachineUpgradeMenu.SUPPORTED_MASK_INDEX) {
      this.supportedMask = value;
      return;
    }
    MachineUpgradeType type = MachineUpgradeType.byOrdinal(relativeIndex);
    this.syncedCounts[type.ordinal()] = Math.max(0, value);
  }

  public int getUpgradeCount(
    ContainerData data,
    int upgradeDataStart,
    MachineUpgradeType type
  ) {
    return data.get(upgradeDataStart + type.ordinal());
  }

  public boolean supportsUpgrade(
    ContainerData data,
    int upgradeDataStart,
    MachineUpgradeType type
  ) {
    int mask = data.get(
      upgradeDataStart + MachineUpgradeMenu.SUPPORTED_MASK_INDEX
    );
    return supportsMaskBit(mask, type);
  }

  public boolean handleExtractButtonClick(
    Player player,
    int id,
    @Nullable MachineUpgradeConfigurable blockEntity,
    BlockPos pos,
    boolean stillValid,
    Runnable broadcastChanges
  ) {
    if (
      id == MachineUpgradeMenu.POPUP_OPEN_BUTTON_ID ||
      id == MachineUpgradeMenu.POPUP_CLOSE_BUTTON_ID
    ) {
      if (!stillValid) {
        return false;
      }
      setPopupVisible(id == MachineUpgradeMenu.POPUP_OPEN_BUTTON_ID);
      return true;
    }
    if (
      id < MachineUpgradeMenu.EXTRACT_BUTTON_OFFSET ||
      id >=
        MachineUpgradeMenu.EXTRACT_BUTTON_OFFSET + MachineUpgradeType.COUNT ||
      blockEntity == null ||
      !stillValid
    ) {
      return false;
    }

    MachineUpgradeType type = MachineUpgradeType.byOrdinal(
      id - MachineUpgradeMenu.EXTRACT_BUTTON_OFFSET
    );
    if (blockEntity.extractUpgrade(type)) {
      this.syncedCounts[type.ordinal()] = blockEntity.getUpgradeCount(type);
      player
        .level()
        .playSound(
          null,
          pos,
          SoundEvents.ITEM_PICKUP,
          SoundSource.BLOCKS,
          0.4F,
          1.1F
        );
      broadcastChanges.run();
    }
    return true;
  }

  private static final class PopupSlot extends SlotItemHandler {

    private final boolean allowPlace;
    private final java.util.function.Predicate<MachineUpgradeType> supportPredicate;
    private boolean active;

    private PopupSlot(
      IItemHandler itemHandler,
      int index,
      int xPosition,
      int yPosition,
      boolean allowPlace,
      java.util.function.Predicate<MachineUpgradeType> supportPredicate
    ) {
      super(itemHandler, index, xPosition, yPosition);
      this.allowPlace = allowPlace;
      this.supportPredicate = supportPredicate;
    }

    private void setActive(boolean active) {
      this.active = active;
    }

    private int menuSlotIndex() {
      return ((Slot) this).index;
    }

    private void setMenuSlotIndex(int menuSlotIndex) {
      ((Slot) this).index = menuSlotIndex;
    }

    @Override
    public boolean isActive() {
      return this.active;
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
      if (!this.allowPlace) {
        return false;
      }
      MachineUpgradeType type = MachineUpgradeType.fromStack(stack);
      return type != null && this.supportPredicate.test(type);
    }
  }
}
