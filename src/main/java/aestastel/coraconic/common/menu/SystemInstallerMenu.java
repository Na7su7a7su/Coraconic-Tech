/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.menu;

import aestastel.coraconic.common.blockentity.SystemInstallerBlockEntity;
import aestastel.coraconic.common.energy.EnergyFaceMode;
import aestastel.coraconic.common.energy.EnergyRelativeFace;
import aestastel.coraconic.common.item.MachineUpgradeItem;
import aestastel.coraconic.common.item.ModDataComponents;
import aestastel.coraconic.common.item.suite.SuiteCoreKitItem;
import aestastel.coraconic.common.machine.upgrade.MachineUpgradeTable;
import aestastel.coraconic.common.machine.upgrade.MachineUpgradeType;
import aestastel.coraconic.common.suite.EquipmentSuiteData;
import aestastel.coraconic.common.suite.InstalledAugmentEntry;
import aestastel.coraconic.common.suite.SuiteAugment;
import aestastel.coraconic.common.suite.SuiteAugmentRegistry;
import aestastel.coraconic.common.suite.SuiteCompatibility;
import aestastel.coraconic.common.suite.SuiteMaterialTier;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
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
import org.jetbrains.annotations.Nullable;

/**
 * 系统安装器容器菜单：管理 4 个持久化主系统槽位 + 6 个双向镜像增强槽位（零独立存储防刷物）。
 */
public class SystemInstallerMenu
  extends AbstractContainerMenu
  implements EnergyFaceMenu, MachineUpgradeMenu
{

  public static final int SLOT_EQUIPMENT_IDX = 0;
  public static final int SLOT_CORE_KIT_IDX = 1;
  public static final int SLOT_RETURN_IDX = 2;
  public static final int SLOT_DISCHARGE_IDX = 3;
  public static final int SLOT_AUGMENT_START = 4;
  public static final int SLOT_AUGMENT_END =
    SLOT_AUGMENT_START + SuiteMaterialTier.MAX_AUGMENT_SLOTS; // 16 (exclusive)
  public static final int MACHINE_SLOT_COUNT = SLOT_AUGMENT_END;

  public static final int EQUIP_X = 20;
  public static final int EQUIP_Y = 24;
  public static final int KIT_X = 52;
  public static final int KIT_Y = 24;
  public static final int RETURN_X = 106;
  public static final int RETURN_Y = 24;
  public static final int DISCHARGE_X = 148;
  public static final int DISCHARGE_Y = 78;
  public static final int AUGMENT_COLS = 6;
  public static final int AUGMENT_START_X = 12;
  public static final int AUGMENT_STEP_X = 22;
  public static final int AUGMENT_Y = 74;
  public static final int AUGMENT_STEP_Y = 22;
  public static final int PLAYER_INV_X = 8;
  public static final int PLAYER_INV_Y = 138;
  public static final int HOTBAR_Y = 196;

  private static final int DATA_ENERGY_LOW = 0;
  private static final int DATA_ENERGY_HIGH = 1;
  private static final int DATA_PROGRESS = 2;
  private static final int DATA_MAX_PROGRESS = 3;
  private static final int DATA_STATUS = 4;
  private static final int DATA_FACE_START = 5;
  private static final int DATA_UPGRADE_START =
    DATA_FACE_START + FACE_MODE_COUNT;
  private static final int DATA_COUNT =
    DATA_UPGRADE_START + MachineUpgradeMenu.UPGRADE_DATA_COUNT;

  private final @Nullable SystemInstallerBlockEntity blockEntity;
  private final BlockPos blockPos;
  private final boolean clientSide;
  private final Container container;
  private final ContainerData data;
  private final EnergyFaceMenuHelper faceMenuHelper;
  private final MachineUpgradeMenuHelper upgradeMenuHelper;

  private int syncedEnergyLow;
  private int syncedEnergyHigh;
  private int syncedProgress;
  private int syncedMaxProgress;
  private int syncedStatus;

  public static SystemInstallerMenu fromNetwork(
    int containerId,
    Inventory playerInventory,
    FriendlyByteBuf buf
  ) {
    BlockPos pos = buf.readBlockPos();
    SystemInstallerBlockEntity be =
      playerInventory.player.level().getBlockEntity(pos)
        instanceof SystemInstallerBlockEntity installer
        ? installer
        : null;
    return new SystemInstallerMenu(containerId, playerInventory, be, pos);
  }

  public SystemInstallerMenu(
    int containerId,
    Inventory playerInventory,
    SystemInstallerBlockEntity blockEntity
  ) {
    this(containerId, playerInventory, blockEntity, blockEntity.getBlockPos());
  }

  private SystemInstallerMenu(
    int containerId,
    Inventory playerInventory,
    @Nullable SystemInstallerBlockEntity blockEntity,
    BlockPos blockPos
  ) {
    super(ModMenuType.SYSTEM_INSTALLER.get(), containerId);
    this.blockEntity = blockEntity;
    this.blockPos = blockPos;
    this.clientSide = playerInventory.player.level().isClientSide;
    this.container =
      blockEntity != null
        ? blockEntity
        : new SimpleContainer(SystemInstallerBlockEntity.SLOT_COUNT);
    this.faceMenuHelper = new EnergyFaceMenuHelper(
      blockEntity,
      EnergyFaceMode.INPUT
    );
    this.upgradeMenuHelper = new MachineUpgradeMenuHelper(blockEntity);

    if (blockEntity != null) {
      long initialEnergy = blockEntity.getEnergyStoredLong();
      this.syncedEnergyLow = (int) (initialEnergy & 0xFFFFL);
      this.syncedEnergyHigh = (int) ((initialEnergy >>> 16) & 0xFFFFL);
      this.syncedProgress = blockEntity.getProgress();
      this.syncedMaxProgress = blockEntity.getMaxProgress();
      this.syncedStatus = blockEntity.getStatusCode();

      this.data = new ContainerData() {
        @Override
        public int get(int index) {
          if (index >= DATA_FACE_START && index < DATA_UPGRADE_START) {
            return faceMenuHelper.getData(
              index - DATA_FACE_START,
              clientSide,
              blockEntity
            );
          }
          if (index >= DATA_UPGRADE_START && index < DATA_COUNT) {
            return upgradeMenuHelper.getData(
              index - DATA_UPGRADE_START,
              clientSide,
              blockEntity
            );
          }
          return switch (index) {
            case DATA_ENERGY_LOW -> clientSide
              ? syncedEnergyLow
              : (int) (blockEntity.getEnergyStoredLong() & 0xFFFFL);
            case DATA_ENERGY_HIGH -> clientSide
              ? syncedEnergyHigh
              : (int) ((blockEntity.getEnergyStoredLong() >>> 16) & 0xFFFFL);
            case DATA_PROGRESS -> clientSide
              ? syncedProgress
              : blockEntity.getProgress();
            case DATA_MAX_PROGRESS -> clientSide
              ? syncedMaxProgress
              : blockEntity.getMaxProgress();
            case DATA_STATUS -> clientSide
              ? syncedStatus
              : blockEntity.getStatusCode();
            default -> 0;
          };
        }

        @Override
        public void set(int index, int value) {
          if (index >= DATA_FACE_START && index < DATA_UPGRADE_START) {
            faceMenuHelper.setData(index - DATA_FACE_START, value);
            return;
          }
          if (index >= DATA_UPGRADE_START && index < DATA_COUNT) {
            upgradeMenuHelper.setData(index - DATA_UPGRADE_START, value);
            return;
          }
          switch (index) {
            case DATA_ENERGY_LOW -> syncedEnergyLow = value & 0xFFFF;
            case DATA_ENERGY_HIGH -> syncedEnergyHigh = value & 0xFFFF;
            case DATA_PROGRESS -> syncedProgress = value;
            case DATA_MAX_PROGRESS -> syncedMaxProgress = value;
            case DATA_STATUS -> syncedStatus = value;
            default -> {}
          }
        }

        @Override
        public int getCount() {
          return DATA_COUNT;
        }
      };
    } else {
      this.data = new SimpleContainerData(DATA_COUNT);
    }
    addDataSlots(this.data);

    // 0: 装备槽（加工期间锁定不可取出/替换）
    addSlot(
      new Slot(
        this.container,
        SystemInstallerBlockEntity.SLOT_EQUIPMENT,
        EQUIP_X,
        EQUIP_Y
      ) {
        @Override
        public boolean mayPlace(ItemStack stack) {
          return !isInstalling() && SuiteCompatibility.isCompatible(stack);
        }

        @Override
        public boolean mayPickup(Player player) {
          return !isInstalling();
        }

        @Override
        public int getMaxStackSize() {
          return 1;
        }
      }
    );

    // 1: 主系统套件槽
    addSlot(
      new Slot(
        this.container,
        SystemInstallerBlockEntity.SLOT_CORE_KIT,
        KIT_X,
        KIT_Y
      ) {
        @Override
        public boolean mayPlace(ItemStack stack) {
          return stack.getItem() instanceof SuiteCoreKitItem;
        }
      }
    );

    // 2: 套件返还槽（仅取出）
    addSlot(
      new Slot(
        this.container,
        SystemInstallerBlockEntity.SLOT_RETURN,
        RETURN_X,
        RETURN_Y
      ) {
        @Override
        public boolean mayPlace(ItemStack stack) {
          return false;
        }
      }
    );

    // 3: 放电槽
    addSlot(
      new Slot(
        this.container,
        SystemInstallerBlockEntity.SLOT_DISCHARGE,
        DISCHARGE_X,
        DISCHARGE_Y
      ) {
        @Override
        public boolean mayPlace(ItemStack stack) {
          IEnergyStorage itemEnergy = stack.getCapability(
            Capabilities.EnergyStorage.ITEM
          );
          return itemEnergy != null && itemEnergy.canExtract();
        }
      }
    );

    // 4..15: 12 个增强系统双向镜像槽位（2 行 × 6 列，零独立存储，直接读写装备组件）
    for (int i = 0; i < SuiteMaterialTier.MAX_AUGMENT_SLOTS; i++) {
      int col = i % AUGMENT_COLS;
      int row = i / AUGMENT_COLS;
      addSlot(
        new AugmentMirrorSlot(
          this,
          i,
          AUGMENT_START_X + col * AUGMENT_STEP_X,
          AUGMENT_Y + row * AUGMENT_STEP_Y
        )
      );
    }

    // 玩家主背包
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

    // 玩家快捷栏
    for (int col = 0; col < 9; col++) {
      addSlot(
        new Slot(playerInventory, col, PLAYER_INV_X + col * 18, HOTBAR_Y)
      );
    }

    // 悬浮插件窗口槽位（末尾追加，不影响既有槽位下标）
    this.upgradeMenuHelper.addSlots(this::addSlot);
  }

  public BlockPos getBlockPos() {
    return this.blockPos;
  }

  public ItemStack getEquipmentStack() {
    return this.container.getItem(SystemInstallerBlockEntity.SLOT_EQUIPMENT);
  }

  public @Nullable EquipmentSuiteData getEquipmentSuiteData() {
    ItemStack eq = getEquipmentStack();
    return eq.isEmpty() ? null : eq.get(ModDataComponents.EQUIPMENT_SUITE.get());
  }

  public int getUnlockedAugmentSlots() {
    EquipmentSuiteData suite = getEquipmentSuiteData();
    return suite != null ? suite.maxSlots() : 0;
  }

  public boolean isInstalling() {
    return getProgress() > 0;
  }

  public long getEnergy() {
    long low = this.data.get(DATA_ENERGY_LOW) & 0xFFFFL;
    long high = this.data.get(DATA_ENERGY_HIGH) & 0xFFFFL;
    return (high << 16) | low;
  }

  public long getCapacity() {
    return MachineUpgradeTable.effectiveEnergyCapacity(
      SystemInstallerBlockEntity.ENERGY_CAPACITY,
      getUpgradeCount(MachineUpgradeType.ENERGY_STORAGE)
    );
  }

  public int getProgress() {
    return this.data.get(DATA_PROGRESS);
  }

  public int getMaxProgress() {
    return this.data.get(DATA_MAX_PROGRESS);
  }

  public int getStatusCode() {
    return this.data.get(DATA_STATUS);
  }

  public boolean canUninstallCore() {
    if (isInstalling()) {
      return false;
    }
    EquipmentSuiteData suite = getEquipmentSuiteData();
    if (suite == null || suite.hasAnyAugment()) {
      return false;
    }
    ItemStack ret = this.container.getItem(SystemInstallerBlockEntity.SLOT_RETURN);
    if (ret.isEmpty()) {
      return true;
    }
    return (
      ret.is(suite.coreTier().kitItem()) &&
      ret.getCount() < ret.getMaxStackSize()
    );
  }

  void notifyEquipmentMutated() {
    this.container.setChanged();
    if (this.blockEntity != null) {
      this.blockEntity.setChanged();
    }
    broadcastChanges();
  }

  @Override
  public EnergyFaceMode getFaceMode(EnergyRelativeFace face) {
    return this.faceMenuHelper.getFaceMode(this.data, DATA_FACE_START, face);
  }

  @Override
  public int getUpgradeCount(MachineUpgradeType type) {
    return this.upgradeMenuHelper.getUpgradeCount(
      this.data,
      DATA_UPGRADE_START,
      type
    );
  }

  @Override
  public boolean supportsUpgrade(MachineUpgradeType type) {
    return this.upgradeMenuHelper.supportsUpgrade(
      this.data,
      DATA_UPGRADE_START,
      type
    );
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
    if (
      this.faceMenuHelper.handleButtonClick(
        player,
        id,
        this.blockEntity,
        this.blockPos,
        player.level().isClientSide,
        this::broadcastChanges
      )
    ) {
      return true;
    }
    if (
      this.upgradeMenuHelper.handleExtractButtonClick(
        player,
        id,
        this.blockEntity,
        this.blockPos,
        stillValid(player),
        this::broadcastChanges
      )
    ) {
      return true;
    }
    return super.clickMenuButton(player, id);
  }

  @Override
  public boolean stillValid(Player player) {
    return this.container.stillValid(player);
  }

  @Override
  public ItemStack quickMoveStack(Player player, int index) {
    Slot slot = this.slots.get(index);
    if (!slot.hasItem()) {
      return ItemStack.EMPTY;
    }
    ItemStack stack = slot.getItem();
    ItemStack copy = stack.copy();

    int playerStart = MACHINE_SLOT_COUNT;
    int playerEnd = playerStart + 36;

    if (index >= playerEnd) {
      // 从插件悬浮槽移回玩家背包
      if (!moveItemStackTo(stack, playerStart, playerEnd, true)) {
        return ItemStack.EMPTY;
      }
      if (stack.isEmpty()) {
        slot.set(ItemStack.EMPTY);
      } else {
        slot.setChanged();
      }
      return copy;
    }

    if (index < MACHINE_SLOT_COUNT) {
      // 从机器或增强镜像槽移回玩家背包
      if (index == SLOT_EQUIPMENT_IDX && isInstalling()) {
        return ItemStack.EMPTY;
      }
      if (index >= SLOT_AUGMENT_START && index < SLOT_AUGMENT_END) {
        if (isInstalling()) {
          return ItemStack.EMPTY;
        }
        ItemStack extracted = slot.remove(stack.getCount());
        if (extracted.isEmpty()) {
          return ItemStack.EMPTY;
        }
        int originalCount = extracted.getCount();
        moveItemStackTo(extracted, playerStart, playerEnd, true);
        if (extracted.getCount() == originalCount) {
          // 背包已满，完整放回镜像槽
          slot.set(extracted);
          return ItemStack.EMPTY;
        }
        if (!extracted.isEmpty()) {
          // 仅移走部分堆叠，剩余放回镜像槽
          slot.set(extracted);
        }
        return copy;
      }
      if (!moveItemStackTo(stack, playerStart, playerEnd, true)) {
        return ItemStack.EMPTY;
      }
      if (stack.isEmpty()) {
        slot.set(ItemStack.EMPTY);
      } else {
        slot.setChanged();
      }
      return copy;
    }

    // 从玩家背包 Shift 点击：按物品类型精准路由
    if (
      stack.getItem() instanceof MachineUpgradeItem &&
      getUpgradeInstallSlot().isActive() &&
      getUpgradeInstallSlot().mayPlace(stack)
    ) {
      int installIdx = this.slots.indexOf(getUpgradeInstallSlot());
      if (
        installIdx < 0 ||
        !moveItemStackTo(stack, installIdx, installIdx + 1, false)
      ) {
        return ItemStack.EMPTY;
      }
    } else if (stack.getItem() instanceof SuiteCoreKitItem) {
      if (!moveItemStackTo(stack, SLOT_CORE_KIT_IDX, SLOT_CORE_KIT_IDX + 1, false)) {
        return ItemStack.EMPTY;
      }
    } else if (SuiteAugmentRegistry.getByStack(stack).isPresent()) {
      SuiteAugment aug = SuiteAugmentRegistry.getByStack(stack).orElseThrow();
      int slotCap = aug.maxStackPerSlot();
      boolean movedAny = false;
      // 1. 优先向已有同类增强的槽位继续堆叠至单槽上限
      for (int i = 0; i < SuiteMaterialTier.MAX_AUGMENT_SLOTS && !stack.isEmpty(); i++) {
        Slot mirrorSlot = this.slots.get(SLOT_AUGMENT_START + i);
        ItemStack existing = mirrorSlot.getItem();
        if (
          !existing.isEmpty() &&
          ItemStack.isSameItemSameComponents(existing, stack) &&
          existing.getCount() < slotCap &&
          mirrorSlot.mayPlace(stack)
        ) {
          int canAdd = Math.min(stack.getCount(), slotCap - existing.getCount());
          if (canAdd > 0) {
            ItemStack merged = existing.copy();
            merged.grow(canAdd);
            stack.shrink(canAdd);
            mirrorSlot.set(merged);
            movedAny = true;
          }
        }
      }
      // 2. 再尝试放入已解锁且通过四重校验的空镜像槽
      for (int i = 0; i < SuiteMaterialTier.MAX_AUGMENT_SLOTS && !stack.isEmpty(); i++) {
        Slot mirrorSlot = this.slots.get(SLOT_AUGMENT_START + i);
        if (!mirrorSlot.hasItem() && mirrorSlot.mayPlace(stack)) {
          int toMove = Math.min(stack.getCount(), slotCap);
          ItemStack moved = stack.split(toMove);
          mirrorSlot.set(moved);
          movedAny = true;
        }
      }
      if (!movedAny) {
        return ItemStack.EMPTY;
      }
    } else if (SuiteCompatibility.isCompatible(stack)) {
      if (
        isInstalling() ||
        !moveItemStackTo(stack, SLOT_EQUIPMENT_IDX, SLOT_EQUIPMENT_IDX + 1, false)
      ) {
        return ItemStack.EMPTY;
      }
    } else {
      IEnergyStorage itemEnergy = stack.getCapability(
        Capabilities.EnergyStorage.ITEM
      );
      if (itemEnergy != null && itemEnergy.canExtract()) {
        if (!moveItemStackTo(stack, SLOT_DISCHARGE_IDX, SLOT_DISCHARGE_IDX + 1, false)) {
          return ItemStack.EMPTY;
        }
      } else {
        return ItemStack.EMPTY;
      }
    }

    if (stack.isEmpty()) {
      slot.set(ItemStack.EMPTY);
    } else {
      slot.setChanged();
    }
    return copy;
  }

  /**
   * 增强系统双向镜像槽：不保存独立物品，所有读写直接同步到装备槽物品的
   * {@code coraconic:equipment_suite} 组件。
   */
  public static final class AugmentMirrorSlot extends Slot {

    private static final Container EMPTY_BACKING = new SimpleContainer(0);

    private final SystemInstallerMenu menu;
    private final int augmentSlotIndex;

    public AugmentMirrorSlot(
      SystemInstallerMenu menu,
      int augmentSlotIndex,
      int x,
      int y
    ) {
      super(EMPTY_BACKING, 0, x, y);
      this.menu = menu;
      this.augmentSlotIndex = augmentSlotIndex;
    }

    public int getAugmentSlotIndex() {
      return this.augmentSlotIndex;
    }

    public boolean isUnlocked() {
      return this.augmentSlotIndex < this.menu.getUnlockedAugmentSlots();
    }

    @Override
    public ItemStack getItem() {
      EquipmentSuiteData data = this.menu.getEquipmentSuiteData();
      if (data == null) {
        return ItemStack.EMPTY;
      }
      Optional<InstalledAugmentEntry> entry = data.getSlot(this.augmentSlotIndex);
      if (entry.isEmpty()) {
        return ItemStack.EMPTY;
      }
      return SuiteAugmentRegistry.createItemStack(
        entry.get().augmentId(),
        entry.get().count()
      );
    }

    @Override
    public boolean hasItem() {
      return !getItem().isEmpty();
    }

    @Override
    public void set(ItemStack stack) {
      ItemStack equipment = this.menu.getEquipmentStack();
      if (equipment.isEmpty() || this.menu.isInstalling()) {
        return;
      }
      EquipmentSuiteData data = equipment.get(
        ModDataComponents.EQUIPMENT_SUITE.get()
      );
      if (data == null || this.augmentSlotIndex >= data.maxSlots()) {
        return;
      }
      if (stack.isEmpty()) {
        equipment.set(
          ModDataComponents.EQUIPMENT_SUITE.get(),
          data.withSlot(this.augmentSlotIndex, null)
        );
        this.menu.notifyEquipmentMutated();
        return;
      }
      Optional<SuiteAugment> augOpt = SuiteAugmentRegistry.getByStack(stack);
      if (augOpt.isEmpty()) {
        return;
      }
      int clampedCount = Math.max(
        1,
        Math.min(stack.getCount(), augOpt.get().maxStackPerSlot())
      );
      equipment.set(
        ModDataComponents.EQUIPMENT_SUITE.get(),
        data.withSlot(
          this.augmentSlotIndex,
          new InstalledAugmentEntry(augOpt.get().id(), clampedCount, true)
        )
      );
      this.menu.notifyEquipmentMutated();
    }

    @Override
    public void setByPlayer(ItemStack newStack, ItemStack oldStack) {
      set(newStack);
    }

    @Override
    public ItemStack remove(int amount) {
      if (amount <= 0 || this.menu.isInstalling()) {
        return ItemStack.EMPTY;
      }
      ItemStack current = getItem();
      if (current.isEmpty()) {
        return ItemStack.EMPTY;
      }
      int taken = Math.min(amount, current.getCount());
      ItemStack result = current.copyWithCount(taken);
      int remaining = current.getCount() - taken;
      if (remaining <= 0) {
        set(ItemStack.EMPTY);
      } else {
        set(current.copyWithCount(remaining));
      }
      return result;
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
      return SuiteCompatibility.validateAugmentInstall(
        this.menu.getEquipmentStack(),
        this.augmentSlotIndex,
        stack,
        this.menu.isInstalling()
      ).isOk();
    }

    @Override
    public boolean mayPickup(Player player) {
      return !this.menu.isInstalling() && hasItem();
    }

    @Override
    public int getMaxStackSize() {
      return 64;
    }

    @Override
    public int getMaxStackSize(ItemStack stack) {
      return SuiteAugmentRegistry
        .getByStack(stack)
        .map(SuiteAugment::maxStackPerSlot)
        .orElse(1);
    }

    @Override
    public void setChanged() {
      this.menu.notifyEquipmentMutated();
    }
  }
}
