/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.menu;

import aestastel.coraconic.common.blockentity.mining.ActiveMinerBlockEntity;
import aestastel.coraconic.common.blockentity.mining.ChunkDestroyerBlockEntity;
import aestastel.coraconic.common.machine.upgrade.MachineUpgradeType;
import aestastel.coraconic.common.network.S2CChunkDestroyerSyncPayload;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * 区块破坏器容器菜单：27 格输出 + 3 格替换供给 + 1 格放电槽 + 玩家背包 + 2 个升级插件悬浮槽。
 */
public class ChunkDestroyerMenu
  extends AbstractContainerMenu
  implements MachineUpgradeMenu
{

  public static final int OUTPUT_SLOT_X = 47;
  public static final int OUTPUT_SLOT_Y = 123;
  public static final int REPLACE_SLOT_X = 223;
  public static final int REPLACE_SLOT_Y = 123;
  public static final int DISCHARGE_SLOT_X = 8;
  public static final int DISCHARGE_SLOT_Y = 83;
  public static final int PLAYER_INV_X = 47;
  public static final int PLAYER_INV_Y = 188;
  public static final int HOTBAR_Y = 246;

  private final @Nullable ChunkDestroyerBlockEntity blockEntity;
  private final BlockPos masterPos;
  private final Player player;
  private final boolean clientSide;
  private final MachineUpgradeMenuHelper upgradeMenuHelper;
  private final ContainerData upgradeData;

  private S2CChunkDestroyerSyncPayload syncedState;
  private @Nullable S2CChunkDestroyerSyncPayload lastBroadcastSnapshot;

  public ChunkDestroyerMenu(
    int containerId,
    Inventory playerInventory,
    ChunkDestroyerBlockEntity blockEntity
  ) {
    this(
      containerId,
      playerInventory,
      blockEntity,
      blockEntity,
      S2CChunkDestroyerSyncPayload.fromServer(containerId, blockEntity)
    );
  }

  private ChunkDestroyerMenu(
    int containerId,
    Inventory playerInventory,
    Container container,
    @Nullable ChunkDestroyerBlockEntity blockEntity,
    S2CChunkDestroyerSyncPayload initialSnapshot
  ) {
    super(ModMenuType.CHUNK_DESTROYER.get(), containerId);
    checkContainerSize(container, ChunkDestroyerBlockEntity.SLOT_COUNT);
    this.player = playerInventory.player;
    this.clientSide = this.player.level().isClientSide;
    this.blockEntity = blockEntity;
    this.masterPos = initialSnapshot.masterPos();
    this.syncedState = initialSnapshot;
    this.upgradeMenuHelper = new MachineUpgradeMenuHelper(blockEntity);

    if (blockEntity != null) {
      this.upgradeData = new ContainerData() {
        @Override
        public int get(int index) {
          return upgradeMenuHelper.getData(index, clientSide, blockEntity);
        }

        @Override
        public void set(int index, int value) {
          upgradeMenuHelper.setData(index, value);
        }

        @Override
        public int getCount() {
          return UPGRADE_DATA_COUNT;
        }
      };
    } else {
      this.upgradeData = new SimpleContainerData(UPGRADE_DATA_COUNT);
    }

    // 0..26: 27 个输出槽（3x9）
    for (int row = 0; row < 3; row++) {
      for (int col = 0; col < 9; col++) {
        int slotIndex =
          ChunkDestroyerBlockEntity.OUTPUT_SLOT_START + row * 9 + col;
        addSlot(
          new Slot(
            container,
            slotIndex,
            OUTPUT_SLOT_X + col * 18,
            OUTPUT_SLOT_Y + row * 18
          ) {
            @Override
            public boolean mayPlace(ItemStack stack) {
              return false;
            }
          }
        );
      }
    }

    // 27..29: 3 个替换块供给槽
    for (int row = 0; row < ChunkDestroyerBlockEntity.REPLACE_SLOT_COUNT; row++) {
      int slotIndex = ChunkDestroyerBlockEntity.REPLACE_SLOT_START + row;
      addSlot(
        new Slot(
          container,
          slotIndex,
          REPLACE_SLOT_X,
          REPLACE_SLOT_Y + row * 18
        ) {
          @Override
          public boolean mayPlace(ItemStack stack) {
            return ActiveMinerBlockEntity.isValidReplacementItem(stack);
          }
        }
      );
    }

    // 30: 放电槽
    addSlot(
      new Slot(
        container,
        ChunkDestroyerBlockEntity.DISCHARGE_SLOT,
        DISCHARGE_SLOT_X,
        DISCHARGE_SLOT_Y
      ) {
        @Override
        public boolean mayPlace(ItemStack stack) {
          return canDischarge(stack);
        }
      }
    );

    // 31..57: 玩家主背包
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

    // 58..66: 快捷栏
    for (int col = 0; col < 9; col++) {
      addSlot(
        new Slot(playerInventory, col, PLAYER_INV_X + col * 18, HOTBAR_Y)
      );
    }

    // 67..68: 升级插件悬浮加装/取出槽
    this.upgradeMenuHelper.addSlots(this::addSlot);
    addDataSlots(this.upgradeData);
  }

  public static void writeOpenData(
    RegistryFriendlyByteBuf buf,
    ChunkDestroyerBlockEntity destroyer
  ) {
    S2CChunkDestroyerSyncPayload snapshot =
      S2CChunkDestroyerSyncPayload.fromServer(0, destroyer);
    S2CChunkDestroyerSyncPayload.writeToBuf(buf, snapshot);
  }

  public static ChunkDestroyerMenu fromNetwork(
    int containerId,
    Inventory playerInventory,
    RegistryFriendlyByteBuf buf
  ) {
    S2CChunkDestroyerSyncPayload raw =
      S2CChunkDestroyerSyncPayload.readFromBuf(buf);
    S2CChunkDestroyerSyncPayload snapshot = new S2CChunkDestroyerSyncPayload(
      containerId,
      raw.masterPos(),
      raw.facing(),
      raw.energyStored(),
      raw.energyCapacity(),
      raw.maxEnergyInput(),
      raw.blockEnergyBase(),
      raw.blockEnergyReplace(),
      raw.blocksPerTick(),
      raw.negX(),
      raw.posX(),
      raw.negZ(),
      raw.posZ(),
      raw.silkTouch(),
      raw.voidOutput(),
      raw.replaceBlocks(),
      raw.replacePolicy(),
      raw.autoEject(),
      raw.redstoneMode(),
      raw.particles(),
      raw.running(),
      raw.minerState(),
      raw.queuedTargets(),
      raw.scannedPositions(),
      raw.totalScanPositions(),
      raw.scanComplete()
    );
    ChunkDestroyerBlockEntity be =
      playerInventory.player.level().getBlockEntity(snapshot.masterPos()) instanceof
        ChunkDestroyerBlockEntity destroyer
        ? destroyer
        : null;
    Container container =
      be != null
        ? be
        : new SimpleContainer(ChunkDestroyerBlockEntity.SLOT_COUNT);
    return new ChunkDestroyerMenu(
      containerId,
      playerInventory,
      container,
      be,
      snapshot
    );
  }

  public void applySync(S2CChunkDestroyerSyncPayload payload) {
    this.syncedState = payload;
  }

  @Override
  public void broadcastChanges() {
    super.broadcastChanges();
    if (
      this.player instanceof ServerPlayer serverPlayer &&
      this.blockEntity != null &&
      !this.blockEntity.isRemoved()
    ) {
      S2CChunkDestroyerSyncPayload latest =
        S2CChunkDestroyerSyncPayload.fromServer(
          this.containerId,
          this.blockEntity
        );
      if (!latest.equals(this.lastBroadcastSnapshot)) {
        this.lastBroadcastSnapshot = latest;
        this.syncedState = latest;
        PacketDistributor.sendToPlayer(serverPlayer, latest);
      }
    }
  }

  public BlockPos getBlockPos() {
    return this.masterPos;
  }

  public Direction getFacing() {
    return this.syncedState.facing();
  }

  public S2CChunkDestroyerSyncPayload getSyncedState() {
    if (!this.clientSide && this.blockEntity != null) {
      return S2CChunkDestroyerSyncPayload.fromServer(
        this.containerId,
        this.blockEntity
      );
    }
    return this.syncedState;
  }

  public long getEnergy() {
    return getSyncedState().energyStored();
  }

  public long getCapacity() {
    return getSyncedState().energyCapacity();
  }

  @Override
  public int getUpgradeCount(MachineUpgradeType type) {
    return this.upgradeMenuHelper.getUpgradeCount(this.upgradeData, 0, type);
  }

  @Override
  public boolean supportsUpgrade(MachineUpgradeType type) {
    return this.upgradeMenuHelper.supportsUpgrade(this.upgradeData, 0, type);
  }

  @Override
  public void setUpgradePopupVisible(boolean visible) {
    this.upgradeMenuHelper.setPopupVisible(visible);
  }

  @Override
  public void setUpgradePopupPosition(int panelRelX, int panelRelY) {
    this.upgradeMenuHelper.setPopupPosition(this, panelRelX, panelRelY);
  }

  @Override
  public Slot getUpgradeInstallSlot() {
    return this.upgradeMenuHelper.getInstallSlot();
  }

  @Override
  public Slot getUpgradeExtractSlot() {
    return this.upgradeMenuHelper.getExtractSlot();
  }

  @Override
  public boolean clickMenuButton(Player player, int id) {
    return this.upgradeMenuHelper.handleExtractButtonClick(
      player,
      id,
      this.blockEntity,
      this.masterPos,
      stillValid(player),
      this::broadcastChanges
    );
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
    ItemStack moved = stack.copy();

    int machineSlots = ChunkDestroyerBlockEntity.SLOT_COUNT;
    int playerEnd = machineSlots + 36;

    if (index < machineSlots || index >= playerEnd) {
      if (!moveItemStackTo(stack, machineSlots, playerEnd, true)) {
        return ItemStack.EMPTY;
      }
    } else if (this.upgradeMenuHelper.isQuickInstallCandidate(stack)) {
      if (
        !this.upgradeMenuHelper.tryQuickInstallFromPlayer(
          player,
          stack,
          this.blockEntity,
          this::broadcastChanges
        )
      ) {
        return ItemStack.EMPTY;
      }
    } else {
      boolean movedToDischarge =
        canDischarge(stack) &&
        moveItemStackTo(
          stack,
          ChunkDestroyerBlockEntity.DISCHARGE_SLOT,
          ChunkDestroyerBlockEntity.DISCHARGE_SLOT + 1,
          false
        );
      boolean movedToReplace =
        !movedToDischarge &&
        ActiveMinerBlockEntity.isValidReplacementItem(stack) &&
        moveItemStackTo(
          stack,
          ChunkDestroyerBlockEntity.REPLACE_SLOT_START,
          ChunkDestroyerBlockEntity.REPLACE_SLOT_START +
            ChunkDestroyerBlockEntity.REPLACE_SLOT_COUNT,
          false
        );
      if (!movedToDischarge && !movedToReplace) {
        return ItemStack.EMPTY;
      }
    }

    if (stack.isEmpty()) {
      slot.setByPlayer(ItemStack.EMPTY);
    } else {
      slot.setChanged();
    }
    return moved;
  }

  private static boolean canDischarge(ItemStack stack) {
    IEnergyStorage storage = stack.getCapability(
      Capabilities.EnergyStorage.ITEM
    );
    return storage != null && storage.canExtract();
  }
}
