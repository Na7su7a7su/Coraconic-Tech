/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.menu;

import aestastel.coraconic.common.blockentity.mining.VoidExtractorCoreBlockEntity;
import aestastel.coraconic.common.network.S2CVoidExtractorPoolSyncPayload;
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
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * 虚空提矿机主核菜单：提供 27 格输出缓冲预览/取出与完整矿池/结构状态同步。
 */
public class VoidExtractorCoreMenu extends AbstractContainerMenu {

  public static final int OUTPUT_SLOT_COUNT = VoidExtractorCoreBlockEntity.BASE_OUTPUT_SLOTS;
  public static final int OUTPUT_X = 8;
  public static final int OUTPUT_Y = 72;
  public static final int PLAYER_INV_X = 8;
  public static final int PLAYER_INV_Y = 136;
  public static final int HOTBAR_Y = 194;

  private final @Nullable VoidExtractorCoreBlockEntity blockEntity;
  private final BlockPos corePos;
  private final Player player;
  private final boolean clientSide;
  private boolean filterTabActive = false;
  private S2CVoidExtractorPoolSyncPayload syncedState;
  private @Nullable S2CVoidExtractorPoolSyncPayload lastBroadcast;
  private @Nullable Runnable syncListener;

  public VoidExtractorCoreMenu(
    int containerId,
    Inventory playerInventory,
    Container container,
    @Nullable VoidExtractorCoreBlockEntity blockEntity,
    S2CVoidExtractorPoolSyncPayload initialSync
  ) {
    super(ModMenuType.VOID_EXTRACTOR_CORE.get(), containerId);
    this.blockEntity = blockEntity;
    this.corePos = initialSync.corePos();
    this.player = playerInventory.player;
    this.clientSide = playerInventory.player.level().isClientSide;
    this.syncedState = initialSync;

    // 0..26: 主核前 27 格输出缓冲（仅允许取出）
    for (int row = 0; row < 3; row++) {
      for (int col = 0; col < 9; col++) {
        int slotIndex = row * 9 + col;
        addSlot(
          new Slot(
            container,
            slotIndex,
            OUTPUT_X + col * 18,
            OUTPUT_Y + row * 18
          ) {
            @Override
            public boolean mayPlace(ItemStack stack) {
              return false;
            }

            @Override
            public boolean isActive() {
              return !VoidExtractorCoreMenu.this.filterTabActive;
            }
          }
        );
      }
    }

    // 27..53: 玩家主背包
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

    // 54..62: 玩家快捷栏
    for (int col = 0; col < 9; col++) {
      addSlot(new Slot(playerInventory, col, PLAYER_INV_X + col * 18, HOTBAR_Y));
    }
  }

  public static S2CVoidExtractorPoolSyncPayload createInitialSync(
    int containerId,
    VoidExtractorCoreBlockEntity core
  ) {
    return S2CVoidExtractorPoolSyncPayload.fromServer(containerId, core);
  }

  public static void writeOpenData(
    RegistryFriendlyByteBuf buf,
    VoidExtractorCoreBlockEntity core
  ) {
    S2CVoidExtractorPoolSyncPayload.writeToBuf(
      buf,
      S2CVoidExtractorPoolSyncPayload.fromServer(0, core)
    );
  }

  public static VoidExtractorCoreMenu fromNetwork(
    int containerId,
    Inventory playerInventory,
    RegistryFriendlyByteBuf buf
  ) {
    S2CVoidExtractorPoolSyncPayload raw =
      S2CVoidExtractorPoolSyncPayload.readFromBuf(buf);
    S2CVoidExtractorPoolSyncPayload synced = new S2CVoidExtractorPoolSyncPayload(
      containerId,
      raw.corePos(),
      raw.profile(),
      raw.state(),
      raw.structureFormed(),
      raw.beamClear(),
      raw.blockedBeamPos(),
      raw.firstInvalidPos(),
      raw.failureReasonKey(),
      raw.missingOrWrongCount(),
      raw.running(),
      raw.hologramEnabled(),
      raw.redstoneMode(),
      raw.energyStored(),
      raw.energyCapacity(),
      raw.maxEnergyInput(),
      raw.energyPerTick(),
      raw.progress(),
      raw.periodTicks(),
      raw.activeOutputSlots(),
      raw.summary(),
      raw.filterMode(),
      raw.filteredItems(),
      raw.passRate(),
      raw.poolEntries()
    );
    VoidExtractorCoreBlockEntity be =
      playerInventory.player.level().getBlockEntity(synced.corePos())
        instanceof VoidExtractorCoreBlockEntity core
        ? core
        : null;
    Container container = be != null
      ? be
      : new SimpleContainer(VoidExtractorCoreBlockEntity.MAX_OUTPUT_SLOTS);
    return new VoidExtractorCoreMenu(
      containerId,
      playerInventory,
      container,
      be,
      synced
    );
  }

  public BlockPos getCorePos() {
    return this.corePos;
  }

  public void setFilterTabActive(boolean active) {
    this.filterTabActive = active;
  }

  public void setSyncListener(@Nullable Runnable listener) {
    this.syncListener = listener;
  }

  public void applySync(S2CVoidExtractorPoolSyncPayload payload) {
    this.syncedState = payload;
    if (this.syncListener != null) {
      this.syncListener.run();
    }
  }

  public S2CVoidExtractorPoolSyncPayload getSyncedState() {
    if (!this.clientSide && this.blockEntity != null) {
      return S2CVoidExtractorPoolSyncPayload.fromServer(
        this.containerId,
        this.blockEntity
      );
    }
    return this.syncedState;
  }

  @Override
  public void broadcastChanges() {
    super.broadcastChanges();
    if (
      this.player instanceof ServerPlayer serverPlayer &&
      this.blockEntity != null &&
      !this.blockEntity.isRemoved()
    ) {
      S2CVoidExtractorPoolSyncPayload latest =
        S2CVoidExtractorPoolSyncPayload.fromServer(
          this.containerId,
          this.blockEntity
        );
      if (!latest.equals(this.lastBroadcast)) {
        this.lastBroadcast = latest;
        this.syncedState = latest;
        PacketDistributor.sendToPlayer(serverPlayer, latest);
      }
    }
  }

  @Override
  public boolean stillValid(Player player) {
    return this.blockEntity != null && this.blockEntity.stillValid(player);
  }

  @Override
  public ItemStack quickMoveStack(Player player, int index) {
    Slot slot = this.slots.get(index);
    if (slot == null || !slot.hasItem()) {
      return ItemStack.EMPTY;
    }
    ItemStack stack = slot.getItem();
    ItemStack copy = stack.copy();
    int playerStart = OUTPUT_SLOT_COUNT;
    int playerEnd = playerStart + 36;
    if (index < playerStart) {
      if (!moveItemStackTo(stack, playerStart, playerEnd, true)) {
        return ItemStack.EMPTY;
      }
    } else {
      return ItemStack.EMPTY;
    }
    if (stack.isEmpty()) {
      slot.setByPlayer(ItemStack.EMPTY);
    } else {
      slot.setChanged();
    }
    return copy;
  }
}
