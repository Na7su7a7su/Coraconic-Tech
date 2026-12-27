/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.menu;

import aestastel.coraconic.common.blockentity.reactor.ResonanceReactorBlockEntity;
import aestastel.coraconic.common.item.ReactorFuelRodItem;
import aestastel.coraconic.common.network.S2CResonanceReactorSyncPayload;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * 5×5×5 共振热核反应堆容器菜单：
 * <ul>
 *   <li>槽 0..8：燃料棒输入槽（3×3，左侧）</li>
 *   <li>槽 9..17：乏燃料棒输出槽（3×3，右侧，仅允许取出）</li>
 *   <li>槽 18：冷却流体容器排液槽（紫框，用于桶/罐补液）</li>
 *   <li>槽 19..54：玩家背包与快捷栏</li>
 * </ul>
 */
public class ResonanceReactorMenu extends AbstractContainerMenu {

  public static final int INPUT_X = 61;
  public static final int INPUT_Y = 75;
  public static final int OUTPUT_X = 123;
  public static final int OUTPUT_Y = 75;
  public static final int BUCKET_X = 33;
  public static final int BUCKET_Y = 110;
  public static final int PLAYER_INV_X = 12;
  public static final int PLAYER_INV_Y = 142;
  public static final int HOTBAR_Y = 200;

  private final @Nullable ResonanceReactorBlockEntity blockEntity;
  private final BlockPos controllerPos;
  private final Player player;
  private final boolean clientSide;
  private S2CResonanceReactorSyncPayload syncedState;
  private @Nullable S2CResonanceReactorSyncPayload lastBroadcast;
  private @Nullable Runnable syncListener;

  public ResonanceReactorMenu(
    int containerId,
    Inventory playerInventory,
    Container container,
    @Nullable ResonanceReactorBlockEntity blockEntity,
    S2CResonanceReactorSyncPayload initialSync
  ) {
    super(ModMenuType.RESONANCE_REACTOR.get(), containerId);
    this.blockEntity = blockEntity;
    this.controllerPos = initialSync.controllerPos();
    this.player = playerInventory.player;
    this.clientSide = playerInventory.player.level().isClientSide;
    this.syncedState = initialSync;

    // 0..8: 燃料棒输入槽 (3×3)
    for (int row = 0; row < 3; row++) {
      for (int col = 0; col < 3; col++) {
        int slotIdx = row * 3 + col;
        addSlot(
          new Slot(container, slotIdx, INPUT_X + col * 18, INPUT_Y + row * 18) {
            @Override
            public boolean mayPlace(ItemStack stack) {
              return (
                stack.getItem() instanceof ReactorFuelRodItem rod &&
                !rod.isDepleted()
              );
            }
          }
        );
      }
    }

    // 9..17: 乏燃料棒输出槽 (3×3)
    for (int row = 0; row < 3; row++) {
      for (int col = 0; col < 3; col++) {
        int slotIdx =
          ResonanceReactorBlockEntity.INPUT_SLOTS + row * 3 + col;
        addSlot(
          new Slot(
            container,
            slotIdx,
            OUTPUT_X + col * 18,
            OUTPUT_Y + row * 18
          ) {
            @Override
            public boolean mayPlace(ItemStack stack) {
              return false;
            }
          }
        );
      }
    }

    // 18: 冷却流体输入槽
    addSlot(
      new Slot(
        container,
        ResonanceReactorBlockEntity.BUCKET_SLOT,
        BUCKET_X,
        BUCKET_Y
      ) {
        @Override
        public boolean mayPlace(ItemStack stack) {
          return FluidUtil.getFluidContained(stack).isPresent();
        }
      }
    );

    // 19..45: 玩家主背包
    for (int row = 0; row < 3; row++) {
      for (int col = 0; col < 9; col++) {
        addSlot(
          new Slot(
            playerInventory,
            col + row * 9 + 9,
            PLAYER_INV_X + col * 18,
            PLAYER_INV_Y + row * 18
          )
        );
      }
    }

    // 46..54: 玩家快捷栏
    for (int col = 0; col < 9; col++) {
      addSlot(new Slot(playerInventory, col, PLAYER_INV_X + col * 18, HOTBAR_Y));
    }
  }

  public static void writeOpenData(
    RegistryFriendlyByteBuf buf,
    ResonanceReactorBlockEntity reactor
  ) {
    S2CResonanceReactorSyncPayload.writeToBuf(
      buf,
      S2CResonanceReactorSyncPayload.fromServer(0, reactor)
    );
  }

  public static ResonanceReactorMenu fromNetwork(
    int containerId,
    Inventory playerInventory,
    RegistryFriendlyByteBuf buf
  ) {
    S2CResonanceReactorSyncPayload initial =
      S2CResonanceReactorSyncPayload.readFromBuf(buf);
    return new ResonanceReactorMenu(
      containerId,
      playerInventory,
      new SimpleContainer(ResonanceReactorBlockEntity.TOTAL_SLOTS),
      null,
      initial
    );
  }

  @Override
  public void broadcastChanges() {
    super.broadcastChanges();
    if (
      this.clientSide ||
      this.blockEntity == null ||
      !(this.player instanceof ServerPlayer serverPlayer)
    ) {
      return;
    }
    S2CResonanceReactorSyncPayload current =
      S2CResonanceReactorSyncPayload.fromServer(
        this.containerId,
        this.blockEntity
      );
    if (!current.equals(this.lastBroadcast)) {
      this.lastBroadcast = current;
      this.syncedState = current;
      PacketDistributor.sendToPlayer(serverPlayer, current);
    }
  }

  public void applyServerSync(S2CResonanceReactorSyncPayload payload) {
    this.syncedState = payload;
    if (this.syncListener != null) {
      this.syncListener.run();
    }
  }

  public void setSyncListener(@Nullable Runnable syncListener) {
    this.syncListener = syncListener;
  }

  public BlockPos getControllerPos() {
    return this.controllerPos;
  }

  public S2CResonanceReactorSyncPayload getSyncedState() {
    return this.syncedState;
  }

  @Override
  public ItemStack quickMoveStack(Player player, int index) {
    Slot slot = this.slots.get(index);
    if (!slot.hasItem()) {
      return ItemStack.EMPTY;
    }
    ItemStack stack = slot.getItem();
    ItemStack copy = stack.copy();

    int invStart = ResonanceReactorBlockEntity.TOTAL_SLOTS;
    int invEnd = invStart + 36;

    if (index < invStart) {
      if (!moveItemStackTo(stack, invStart, invEnd, true)) {
        return ItemStack.EMPTY;
      }
    } else {
      if (
        stack.getItem() instanceof ReactorFuelRodItem rod && !rod.isDepleted()
      ) {
        if (
          !moveItemStackTo(
            stack,
            0,
            ResonanceReactorBlockEntity.INPUT_SLOTS,
            false
          )
        ) {
          return ItemStack.EMPTY;
        }
      } else if (FluidUtil.getFluidContained(stack).isPresent()) {
        if (
          !moveItemStackTo(
            stack,
            ResonanceReactorBlockEntity.BUCKET_SLOT,
            ResonanceReactorBlockEntity.BUCKET_SLOT + 1,
            false
          )
        ) {
          return ItemStack.EMPTY;
        }
      } else if (index < invStart + 27) {
        if (!moveItemStackTo(stack, invStart + 27, invEnd, false)) {
          return ItemStack.EMPTY;
        }
      } else if (!moveItemStackTo(stack, invStart, invStart + 27, false)) {
        return ItemStack.EMPTY;
      }
    }

    if (stack.isEmpty()) {
      slot.setByPlayer(ItemStack.EMPTY);
    } else {
      slot.setChanged();
    }
    if (stack.getCount() == copy.getCount()) {
      return ItemStack.EMPTY;
    }
    slot.onTake(player, stack);
    return copy;
  }

  @Override
  public boolean stillValid(Player player) {
    return this.blockEntity == null || this.blockEntity.stillValid(player);
  }
}
