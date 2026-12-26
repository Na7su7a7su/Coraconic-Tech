/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.menu;

import aestastel.coraconic.common.block.CabinetItemStorageUnitBlock;
import aestastel.coraconic.common.blockentity.CabinetItemStorageUnitBlockEntity;
import aestastel.coraconic.common.energy.EnergyFaceMode;
import aestastel.coraconic.common.energy.EnergyRelativeFace;
import aestastel.coraconic.common.energy.FaceConfigCategory;
import aestastel.coraconic.common.machine.upgrade.MachineUpgradeType;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * 物品箱柜式存储单元容器菜单：
 * <ul>
 *   <li>槽位 0：物品输入槽（蓝色标志槽），放入后立即吸收进抽屉深层缓存</li>
 *   <li>槽位 1：物品输出槽（金色标志槽），实时镜像最多 1 整组存货供拖取或 Shift 快速取出</li>
 *   <li>中央 48×48 大图标区：支持客户端点击直存/直取与 Shift 快捷操作</li>
 *   <li>附带 6 面物品 I/O 配置与独占「扩容升级」插件悬浮窗（支持开窗 Shift+左键直装）</li>
 * </ul>
 */
public class CabinetItemStorageUnitMenu
  extends AbstractContainerMenu
  implements EnergyFaceMenu, MachineUpgradeMenu
{

  public static final int INPUT_SLOT_INDEX = 0;
  public static final int OUTPUT_SLOT_INDEX = 1;
  public static final int MACHINE_SLOT_COUNT = 2;

  public static final int INPUT_SLOT_X = 24;
  public static final int INPUT_SLOT_Y = 44;
  public static final int OUTPUT_SLOT_X = 136;
  public static final int OUTPUT_SLOT_Y = 44;
  public static final int PLAYER_INV_X = 8;
  public static final int PLAYER_INV_Y = 122;

  private static final int DATA_COUNT_LO = 0;
  private static final int DATA_COUNT_HI = 1;
  private static final int DATA_CAP_LO = 2;
  private static final int DATA_CAP_HI = 3;
  private static final int DATA_FLAGS = 4;
  private static final int DATA_FACE_START = 5;
  private static final int DATA_UPGRADE_START =
    DATA_FACE_START + EnergyFaceMenu.FACE_MODE_COUNT;
  private static final int TOTAL_DATA_COUNT =
    DATA_UPGRADE_START + MachineUpgradeMenu.UPGRADE_DATA_COUNT;

  private static final int FLAG_LOCKED = 1;
  private static final int FLAG_VOID_OVERFLOW = 1 << 1;
  private static final int FLAG_CREATIVE = 1 << 2;

  private final @Nullable CabinetItemStorageUnitBlockEntity blockEntity;
  private final BlockPos pos;
  private final ContainerLevelAccess access;
  private final MachineUpgradeMenuHelper upgradeHelper;
  private final ContainerData data;
  private final int[] clientData = new int[TOTAL_DATA_COUNT];

  public static CabinetItemStorageUnitMenu fromNetwork(
    int containerId,
    Inventory playerInventory,
    FriendlyByteBuf buf
  ) {
    BlockPos pos = buf.readBlockPos();
    CabinetItemStorageUnitBlockEntity be =
      playerInventory.player.level().getBlockEntity(pos) instanceof
        CabinetItemStorageUnitBlockEntity entity
        ? entity
        : null;
    return new CabinetItemStorageUnitMenu(containerId, playerInventory, be, pos);
  }

  public CabinetItemStorageUnitMenu(
    int containerId,
    Inventory playerInventory,
    CabinetItemStorageUnitBlockEntity blockEntity
  ) {
    this(containerId, playerInventory, blockEntity, blockEntity.getBlockPos());
  }

  private CabinetItemStorageUnitMenu(
    int containerId,
    Inventory playerInventory,
    @Nullable CabinetItemStorageUnitBlockEntity blockEntity,
    BlockPos pos
  ) {
    super(ModMenuType.CABINET_ITEM_STORAGE_UNIT.get(), containerId);
    this.blockEntity = blockEntity;
    this.pos = pos;
    this.access =
      blockEntity != null && blockEntity.getLevel() != null
        ? ContainerLevelAccess.create(blockEntity.getLevel(), pos)
        : ContainerLevelAccess.NULL;
    this.upgradeHelper = new MachineUpgradeMenuHelper(blockEntity);

    // 默认同步标志初始化
    for (int i = 0; i < EnergyFaceMenu.FACE_MODE_COUNT; i++) {
      this.clientData[DATA_FACE_START + i] =
        EnergyFaceMode.INPUT_OUTPUT.ordinal();
    }

    this.data = new ContainerData() {
      @Override
      public int get(int index) {
        boolean client = playerInventory.player.level().isClientSide;
        if (!client && blockEntity != null) {
          if (index == DATA_COUNT_LO) {
            return blockEntity.getStoredCount() & 0xFFFF;
          }
          if (index == DATA_COUNT_HI) {
            return (blockEntity.getStoredCount() >>> 16) & 0xFFFF;
          }
          if (index == DATA_CAP_LO) {
            return blockEntity.getMaxCapacity() & 0xFFFF;
          }
          if (index == DATA_CAP_HI) {
            return (blockEntity.getMaxCapacity() >>> 16) & 0xFFFF;
          }
          if (index == DATA_FLAGS) {
            int flags = 0;
            if (blockEntity.isLocked()) {
              flags |= FLAG_LOCKED;
            }
            if (blockEntity.isVoidOverflow()) {
              flags |= FLAG_VOID_OVERFLOW;
            }
            if (blockEntity.isCreative()) {
              flags |= FLAG_CREATIVE;
            }
            return flags;
          }
          if (
            index >= DATA_FACE_START &&
            index < DATA_FACE_START + EnergyFaceMenu.FACE_MODE_COUNT
          ) {
            EnergyRelativeFace face = EnergyRelativeFace.byOrdinal(
              index - DATA_FACE_START
            );
            return blockEntity.getRelativeItemFaceMode(face).ordinal();
          }
          if (index >= DATA_UPGRADE_START && index < TOTAL_DATA_COUNT) {
            return upgradeHelper.getData(
              index - DATA_UPGRADE_START,
              false,
              blockEntity
            );
          }
        }
        if (index >= DATA_UPGRADE_START && index < TOTAL_DATA_COUNT) {
          return upgradeHelper.getData(
            index - DATA_UPGRADE_START,
            true,
            blockEntity
          );
        }
        return index >= 0 && index < clientData.length ? clientData[index] : 0;
      }

      @Override
      public void set(int index, int value) {
        if (index >= 0 && index < clientData.length) {
          clientData[index] = value;
        }
        if (index >= DATA_UPGRADE_START && index < TOTAL_DATA_COUNT) {
          upgradeHelper.setData(index - DATA_UPGRADE_START, value);
        }
      }

      @Override
      public int getCount() {
        return TOTAL_DATA_COUNT;
      }
    };
    addDataSlots(this.data);

    Container dummyContainer = new SimpleContainer(2);
    boolean isClientSide = playerInventory.player.level().isClientSide;

    // 槽位 0：蓝色物品输入槽（放入直接吸收进深层存储）
    addSlot(new InputAbsorbSlot(dummyContainer, 0, INPUT_SLOT_X, INPUT_SLOT_Y, isClientSide));

    // 槽位 1：金色物品输出槽（镜像最多 1 整组供拖取/Shift 取出）
    addSlot(new OutputMirrorSlot(dummyContainer, 1, OUTPUT_SLOT_X, OUTPUT_SLOT_Y, isClientSide));

    // 玩家背包 27 格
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
    // 玩家快捷栏 9 格
    for (int col = 0; col < 9; col++) {
      addSlot(
        new Slot(
          playerInventory,
          col,
          PLAYER_INV_X + col * 18,
          PLAYER_INV_Y + 58
        )
      );
    }

    // 末尾注册插件悬浮槽位
    this.upgradeHelper.addSlots(this::addSlot);
  }

  public BlockPos getBlockPos() {
    return this.pos;
  }

  public @Nullable CabinetItemStorageUnitBlockEntity getBlockEntity() {
    return this.blockEntity;
  }

  public ItemStack getDisplayItem() {
    return this.blockEntity != null
      ? this.blockEntity.getStoredItemTemplate()
      : ItemStack.EMPTY;
  }

  public int getStoredCount() {
    return (
      (this.data.get(DATA_COUNT_LO) & 0xFFFF) |
      ((this.data.get(DATA_COUNT_HI) & 0xFFFF) << 16)
    );
  }

  public int getMaxCapacity() {
    int cap =
      (this.data.get(DATA_CAP_LO) & 0xFFFF) |
      ((this.data.get(DATA_CAP_HI) & 0xFFFF) << 16);
    if (cap <= 0 && this.blockEntity != null) {
      return this.blockEntity.getMaxCapacity();
    }
    return Math.max(1, cap);
  }

  public boolean isLocked() {
    return (this.data.get(DATA_FLAGS) & FLAG_LOCKED) != 0;
  }

  public boolean isVoidOverflow() {
    return (this.data.get(DATA_FLAGS) & FLAG_VOID_OVERFLOW) != 0;
  }

  public boolean isCreative() {
    return (
      (this.data.get(DATA_FLAGS) & FLAG_CREATIVE) != 0 ||
      (this.blockEntity != null && this.blockEntity.isCreative())
    );
  }

  @Override
  public boolean isUpgradePanelAvailable() {
    return !isCreative();
  }

  /**
   * 服务端处理玩家点击 GUI 中央大图标展示区的直存/直取操作。
   */
  public void handleDisplayClick(
    ServerPlayer player,
    boolean rightClick,
    boolean shiftClick
  ) {
    if (this.blockEntity == null) {
      return;
    }
    ItemStack carried = getCarried();
    boolean changed = false;

    if (!carried.isEmpty()) {
      if (shiftClick) {
        // Shift+点击：先存光标手持，再存背包内全部同类物品
        if (this.blockEntity.matchesStored(carried)) {
          ItemStack rem = this.blockEntity.insertItems(carried, false);
          if (rem.getCount() != carried.getCount()) {
            setCarried(rem);
            changed = true;
          }
          Inventory inv = player.getInventory();
          for (int i = 0; i < 36; i++) {
            ItemStack s = inv.getItem(i);
            if (!s.isEmpty() && this.blockEntity.matchesStored(s)) {
              ItemStack r = this.blockEntity.insertItems(s, false);
              if (r.getCount() != s.getCount()) {
                inv.setItem(i, r);
                changed = true;
              }
            }
          }
        }
      } else if (rightClick) {
        // 右键：存入 1 个
        if (this.blockEntity.matchesStored(carried)) {
          ItemStack one = carried.copyWithCount(1);
          ItemStack rem = this.blockEntity.insertItems(one, false);
          if (rem.isEmpty()) {
            carried.shrink(1);
            setCarried(carried.isEmpty() ? ItemStack.EMPTY : carried);
            changed = true;
          }
        }
      } else {
        // 左键：存入光标整组
        if (this.blockEntity.matchesStored(carried)) {
          ItemStack rem = this.blockEntity.insertItems(carried, false);
          if (rem.getCount() != carried.getCount()) {
            setCarried(rem);
            changed = true;
          }
        }
      }
    } else if (this.blockEntity.getStoredCount() > 0) {
      ItemStack template = this.blockEntity.getStoredItemTemplate();
      int maxStack = Math.max(1, template.getMaxStackSize());
      if (shiftClick) {
        // 空手 Shift+点击：直接提取 1 整组到玩家背包
        ItemStack sim = this.blockEntity.extractItems(maxStack, true);
        if (!sim.isEmpty()) {
          int before = sim.getCount();
          ItemStack copy = sim.copy();
          if (
            moveItemStackTo(
              copy,
              MACHINE_SLOT_COUNT,
              MACHINE_SLOT_COUNT + 36,
              true
            )
          ) {
            int moved = before - copy.getCount();
            if (moved > 0) {
              this.blockEntity.extractItems(moved, false);
              changed = true;
            }
          }
        }
      } else {
        // 空手左键取整组，空手右键取半组（或 1 个）
        int want = rightClick
          ? Math.max(
            1,
            Math.min(maxStack, this.blockEntity.getStoredCount()) / 2
          )
          : maxStack;
        ItemStack extracted = this.blockEntity.extractItems(want, false);
        if (!extracted.isEmpty()) {
          setCarried(extracted);
          changed = true;
        }
      }
    }

    if (changed) {
      player
        .level()
        .playSound(
          null,
          this.pos,
          SoundEvents.ITEM_PICKUP,
          SoundSource.BLOCKS,
          0.35F,
          1.1F
        );
    }
  }

  @Override
  public ItemStack quickMoveStack(Player player, int index) {
    if (index < 0 || index >= this.slots.size()) {
      return ItemStack.EMPTY;
    }
    Slot slot = this.slots.get(index);
    if (!slot.hasItem()) {
      return ItemStack.EMPTY;
    }
    ItemStack stack = slot.getItem();
    ItemStack copy = stack.copy();
    int playerStart = MACHINE_SLOT_COUNT;
    int playerEnd = playerStart + 36;
    int upgradeStart = playerEnd;

    if (index == OUTPUT_SLOT_INDEX) {
      // 从输出槽 Shift 取出 1 整组进入玩家背包
      if (this.blockEntity == null) {
        return ItemStack.EMPTY;
      }
      int before = stack.getCount();
      ItemStack toMove = stack.copy();
      if (!moveItemStackTo(toMove, playerStart, playerEnd, true)) {
        return ItemStack.EMPTY;
      }
      int moved = before - toMove.getCount();
      if (moved <= 0) {
        return ItemStack.EMPTY;
      }
      this.blockEntity.extractItems(moved, false);
      broadcastChanges();
      return copy.copyWithCount(moved);
    } else if (index == INPUT_SLOT_INDEX || index >= upgradeStart) {
      if (!moveItemStackTo(stack, playerStart, playerEnd, true)) {
        return ItemStack.EMPTY;
      }
    } else {
      // 玩家背包 Shift+左键：优先检测打开插件面板时的兼容插件直装
      if (
        !isCreative() &&
        this.upgradeHelper.tryQuickInstallFromPlayer(
          player,
          stack,
          this.blockEntity,
          this::broadcastChanges
        )
      ) {
        if (stack.isEmpty()) {
          slot.setByPlayer(ItemStack.EMPTY);
        } else {
          slot.setChanged();
        }
        return copy;
      }
      // 创造模式：空态时 Shift+左键标记物品（不消耗玩家物品）；已标记同类时直接销毁
      if (this.blockEntity != null && this.blockEntity.isCreative()) {
        if (this.blockEntity.isEmptyStorage()) {
          if (!player.level().isClientSide) {
            this.blockEntity.setCreativeMark(stack);
            broadcastChanges();
          }
          return ItemStack.EMPTY;
        }
        if (this.blockEntity.matchesStored(stack)) {
          slot.setByPlayer(ItemStack.EMPTY);
          broadcastChanges();
          return copy;
        }
        return ItemStack.EMPTY;
      }
      // 否则直接存入箱柜深层缓存
      if (this.blockEntity != null && this.blockEntity.matchesStored(stack)) {
        ItemStack rem = this.blockEntity.insertItems(stack, false);
        if (rem.getCount() != stack.getCount()) {
          slot.setByPlayer(rem);
          broadcastChanges();
          return copy;
        }
      }
      return ItemStack.EMPTY;
    }

    if (stack.isEmpty()) {
      slot.setByPlayer(ItemStack.EMPTY);
    } else {
      slot.setChanged();
    }
    slot.onTake(player, stack);
    return copy;
  }

  @Override
  public boolean clickMenuButton(Player player, int id) {
    if (
      this.upgradeHelper.handleExtractButtonClick(
        player,
        id,
        this.blockEntity,
        this.pos,
        stillValid(player),
        this::broadcastChanges
      )
    ) {
      return true;
    }
    if (
      this.blockEntity == null ||
      !stillValid(player) ||
      id < EnergyFaceMenu.ITEM_BUTTON_OFFSET ||
      id >= EnergyFaceMenu.ITEM_BUTTON_OFFSET + EnergyFaceMenu.FACE_MODE_COUNT * 2
    ) {
      return false;
    }
    int rel = id - EnergyFaceMenu.ITEM_BUTTON_OFFSET;
    boolean reverse = rel >= EnergyFaceMenu.FACE_MODE_COUNT;
    EnergyRelativeFace face = EnergyRelativeFace.byOrdinal(
      reverse ? rel - EnergyFaceMenu.FACE_MODE_COUNT : rel
    );
    EnergyFaceMode current = this.blockEntity.getRelativeItemFaceMode(face);
    EnergyFaceMode next = reverse ? current.previous() : current.next();
    this.blockEntity.setRelativeItemFaceMode(face, next);
    broadcastChanges();
    return true;
  }

  @Override
  public boolean stillValid(Player player) {
    return (
      this.access.evaluate(
        (level, p) ->
          level.getBlockState(p).getBlock() instanceof
            CabinetItemStorageUnitBlock &&
          player.distanceToSqr(p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5) <=
          64.0,
        true
      )
    );
  }

  // ---- EnergyFaceMenu (ITEM-only relative face config) ----

  @Override
  public EnergyFaceMode getFaceMode(EnergyRelativeFace face) {
    return EnergyFaceMode.byOrdinal(
      this.data.get(DATA_FACE_START + face.ordinal())
    );
  }

  @Override
  public List<FaceConfigCategory> getSupportedFaceCategories() {
    return List.of(FaceConfigCategory.ITEM);
  }

  @Override
  public EnergyFaceMode getFaceMode(
    FaceConfigCategory category,
    EnergyRelativeFace face
  ) {
    return getFaceMode(face);
  }

  // ---- MachineUpgradeMenu ----

  @Override
  public int getUpgradeCount(MachineUpgradeType type) {
    return this.upgradeHelper.getUpgradeCount(
      this.data,
      DATA_UPGRADE_START,
      type
    );
  }

  @Override
  public boolean supportsUpgrade(MachineUpgradeType type) {
    return this.upgradeHelper.supportsUpgrade(
      this.data,
      DATA_UPGRADE_START,
      type
    );
  }

  @Override
  public void setUpgradePopupVisible(boolean visible) {
    this.upgradeHelper.setPopupVisible(visible);
  }

  @Override
  public void setUpgradePopupPosition(int panelRelX, int panelRelY) {
    this.upgradeHelper.setPopupPosition(this, panelRelX, panelRelY);
  }

  @Override
  public Slot getUpgradeInstallSlot() {
    return this.upgradeHelper.getInstallSlot();
  }

  @Override
  public Slot getUpgradeExtractSlot() {
    return this.upgradeHelper.getExtractSlot();
  }

  // ---- Input / Output GUI Custom Slots ----

  private final class InputAbsorbSlot extends Slot {

    private final boolean clientSide;

    private InputAbsorbSlot(
      Container container,
      int slot,
      int x,
      int y,
      boolean clientSide
    ) {
      super(container, slot, x, y);
      this.clientSide = clientSide;
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
      if (stack.isEmpty() || blockEntity == null) {
        return false;
      }
      if (blockEntity.isCreative()) {
        return true;
      }
      if (!blockEntity.matchesStored(stack)) {
        return false;
      }
      return (
        blockEntity.isVoidOverflow() ||
        blockEntity.getStoredCount() < blockEntity.getMaxCapacity()
      );
    }

    @Override
    public int getMaxStackSize(ItemStack stack) {
      if (blockEntity == null) {
        return 0;
      }
      if (blockEntity.isCreative() || blockEntity.isVoidOverflow()) {
        return stack.getMaxStackSize();
      }
      int space = Math.max(
        0,
        blockEntity.getMaxCapacity() - blockEntity.getStoredCount()
      );
      return Math.min(stack.getMaxStackSize(), space);
    }

    @Override
    public ItemStack getItem() {
      return ItemStack.EMPTY;
    }

    @Override
    public void set(ItemStack stack) {
      if (!stack.isEmpty() && blockEntity != null && !this.clientSide) {
        if (blockEntity.isCreative()) {
          blockEntity.setCreativeMark(stack);
        } else {
          blockEntity.insertItems(stack, false);
        }
      }
      setChanged();
    }

    @Override
    public ItemStack remove(int amount) {
      return ItemStack.EMPTY;
    }

    @Override
    public boolean mayPickup(Player player) {
      return false;
    }

    @Override
    public void setChanged() {
      if (blockEntity != null && !this.clientSide) {
        blockEntity.setChanged();
      }
    }
  }

  private final class OutputMirrorSlot extends Slot {

    private final boolean clientSide;

    private OutputMirrorSlot(
      Container container,
      int slot,
      int x,
      int y,
      boolean clientSide
    ) {
      super(container, slot, x, y);
      this.clientSide = clientSide;
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
      return false;
    }

    @Override
    public boolean mayPickup(Player player) {
      return blockEntity != null && blockEntity.getStoredCount() > 0;
    }

    @Override
    public ItemStack getItem() {
      if (blockEntity == null) {
        return ItemStack.EMPTY;
      }
      int count = blockEntity.getStoredCount();
      ItemStack template = blockEntity.getStoredItemTemplate();
      if (count <= 0 || template.isEmpty()) {
        return ItemStack.EMPTY;
      }
      return template.copyWithCount(
        Math.min(count, Math.max(1, template.getMaxStackSize()))
      );
    }

    @Override
    public void set(ItemStack stack) {
      // 输出镜像槽不允许写入；扣除逻辑已在 remove() 中直接操作深层缓存
      setChanged();
    }

    @Override
    public ItemStack remove(int amount) {
      if (blockEntity == null || amount <= 0) {
        return ItemStack.EMPTY;
      }
      return blockEntity.extractItems(amount, this.clientSide);
    }

    @Override
    public void setChanged() {
      if (blockEntity != null && !this.clientSide) {
        blockEntity.setChanged();
      }
    }
  }
}
