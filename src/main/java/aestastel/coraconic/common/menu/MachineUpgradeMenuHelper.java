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
import aestastel.coraconic.common.machine.upgrade.MachineUpgradeType;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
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

  /** 悬浮插件窗口加装槽相对主 GUI 原点的 X 坐标。 */
  public static final int INSTALL_SLOT_X = -83;
  /** 悬浮插件窗口取出槽相对主 GUI 原点的 X 坐标。 */
  public static final int EXTRACT_SLOT_X = -39;
  /** 悬浮插件窗口槽位相对主 GUI 原点的 Y 坐标。 */
  public static final int POPUP_SLOT_Y = 147;

  private final int[] syncedCounts = new int[MachineUpgradeType.COUNT];
  private final PopupSlot installSlot;
  private final PopupSlot extractSlot;

  public MachineUpgradeMenuHelper(
    @Nullable MachineUpgradeConfigurable blockEntity
  ) {
    IItemHandler upgradeSlots =
      blockEntity != null
        ? blockEntity.getUpgradeHolder().getSlots()
        : new ItemStackHandler(MachineUpgradeHolder.SLOT_COUNT);
    for (MachineUpgradeType type : MachineUpgradeType.values()) {
      this.syncedCounts[type.ordinal()] =
        blockEntity != null ? blockEntity.getUpgradeCount(type) : 0;
    }

    this.installSlot = new PopupSlot(
      upgradeSlots,
      MachineUpgradeHolder.INSTALL_SLOT,
      INSTALL_SLOT_X,
      POPUP_SLOT_Y,
      true
    );
    this.extractSlot = new PopupSlot(
      upgradeSlots,
      MachineUpgradeHolder.EXTRACT_SLOT,
      EXTRACT_SLOT_X,
      POPUP_SLOT_Y,
      false
    );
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

  public int getData(
    int relativeIndex,
    boolean clientSide,
    @Nullable MachineUpgradeConfigurable blockEntity
  ) {
    MachineUpgradeType type = MachineUpgradeType.byOrdinal(relativeIndex);
    if (!clientSide && blockEntity != null) {
      return blockEntity.getUpgradeCount(type);
    }
    return this.syncedCounts[type.ordinal()];
  }

  public void setData(int relativeIndex, int value) {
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

  public boolean handleExtractButtonClick(
    Player player,
    int id,
    @Nullable MachineUpgradeConfigurable blockEntity,
    BlockPos pos,
    boolean stillValid,
    Runnable broadcastChanges
  ) {
    if (
      id < MachineUpgradeMenu.EXTRACT_BUTTON_OFFSET ||
      id >=
        MachineUpgradeMenu.EXTRACT_BUTTON_OFFSET +
        MachineUpgradeMenu.UPGRADE_DATA_COUNT ||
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
    private boolean active;

    private PopupSlot(
      IItemHandler itemHandler,
      int index,
      int xPosition,
      int yPosition,
      boolean allowPlace
    ) {
      super(itemHandler, index, xPosition, yPosition);
      this.allowPlace = allowPlace;
    }

    private void setActive(boolean active) {
      this.active = active;
    }

    @Override
    public boolean isActive() {
      return this.active;
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
      return (
        this.allowPlace &&
        stack.getItem() instanceof MachineUpgradeItem
      );
    }
  }
}
