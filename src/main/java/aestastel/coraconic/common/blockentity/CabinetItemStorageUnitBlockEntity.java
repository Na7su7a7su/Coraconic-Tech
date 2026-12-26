/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.blockentity;

import aestastel.coraconic.common.block.CabinetItemStorageUnitBlock;
import aestastel.coraconic.common.energy.EnergyFaceMode;
import aestastel.coraconic.common.energy.EnergyRelativeFace;
import aestastel.coraconic.common.item.ItemFaceConfigurable;
import aestastel.coraconic.common.machine.MachineTier;
import aestastel.coraconic.common.machine.upgrade.MachineUpgradeConfigurable;
import aestastel.coraconic.common.machine.upgrade.MachineUpgradeHolder;
import aestastel.coraconic.common.machine.upgrade.MachineUpgradeTable;
import aestastel.coraconic.common.machine.upgrade.MachineUpgradeType;
import aestastel.coraconic.common.menu.CabinetItemStorageUnitMenu;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import org.jetbrains.annotations.Nullable;

/**
 * 物品箱柜式存储单元方块实体：
 * <ul>
 *   <li>仅存储单一物品类型（完整保留组件数据），四阶基础容量为 4,096 / 16,384 / 65,536 / 262,144</li>
 *   <li>支持独占「扩容升级」插件（最多 8 个，倍率 ×2/×3/×4/×5/×8/×10/×12/×16）；若拆插件会导致超容则拒绝取出</li>
 *   <li>支持 6 个相对面物品 I/O 配置（默认全双向；显式设为输入/输出时主动抽/推相邻容器）</li>
 *   <li>支持锁定物品类型、溢出销毁，以及正面抽屉式快速存取与客户端实时渲染同步</li>
 * </ul>
 */
public class CabinetItemStorageUnitBlockEntity
  extends BlockEntity
  implements MenuProvider, ItemFaceConfigurable, MachineUpgradeConfigurable
{

  public static final String TAG_STORED_ITEM = "stored_item";
  public static final String TAG_STORED_COUNT = "stored_count";
  public static final String TAG_LOCKED = "locked";
  public static final String TAG_VOID_OVERFLOW = "void_overflow";
  public static final String TAG_FACE_MODES = "item_face_modes";

  public static final EnumSet<MachineUpgradeType> SUPPORTED_UPGRADES =
    EnumSet.of(MachineUpgradeType.CAPACITY);

  private static final int ACTIVE_TRANSFER_INTERVAL = 4;
  private static final int ACTIVE_TRANSFER_MAX_ITEMS = 64;
  private static final long DOUBLE_CLICK_WINDOW_TICKS = 10L;
  private static final long LEFT_CLICK_COOLDOWN_TICKS = 4L;

  private final MachineTier tier;
  private final int baseCapacity;
  private final boolean creative;
  private final MachineUpgradeHolder upgrades;
  private final EnergyFaceMode[] faceModes =
    new EnergyFaceMode[EnergyRelativeFace.COUNT];
  private final IItemHandler[] sideHandlers = new IItemHandler[6];
  private final IItemHandler deepItemHandler = new DeepStorageItemHandler();

  private ItemStack storedItem = ItemStack.EMPTY;
  private int storedCount = 0;
  private boolean locked = false;
  private boolean voidOverflow = false;
  private int transferCooldown = 0;

  // 正面交互双击存入 / 左键取出防连点状态（仅服务端运行期，不入 NBT）
  private final Map<UUID, Long> lastDepositTickByPlayer = new HashMap<>();
  private final Map<UUID, Long> lastExtractTickByPlayer = new HashMap<>();

  public CabinetItemStorageUnitBlockEntity(
    BlockEntityType<?> type,
    BlockPos pos,
    BlockState state,
    MachineTier tier,
    int baseCapacity
  ) {
    this(type, pos, state, tier, baseCapacity, false);
  }

  public CabinetItemStorageUnitBlockEntity(
    BlockEntityType<?> type,
    BlockPos pos,
    BlockState state,
    MachineTier tier,
    int baseCapacity,
    boolean creative
  ) {
    super(type, pos, state);
    this.tier = tier;
    this.baseCapacity = baseCapacity;
    this.creative = creative;
    this.upgrades = new MachineUpgradeHolder(
      creative
        ? EnumSet.noneOf(MachineUpgradeType.class)
        : SUPPORTED_UPGRADES,
      this::onUpgradesChanged
    );
    for (EnergyRelativeFace face : EnergyRelativeFace.values()) {
      this.faceModes[face.ordinal()] = EnergyFaceMode.INPUT_OUTPUT;
    }
    for (Direction side : Direction.values()) {
      this.sideHandlers[side.get3DDataValue()] = new FaceGatedItemHandler(side);
    }
  }

  public boolean isCreative() {
    return this.creative;
  }

  public MachineTier getTier() {
    return this.tier;
  }

  public int getBaseCapacity() {
    return this.baseCapacity;
  }

  public int getCapacityForUpgradeCount(int capacityUpgrades) {
    if (this.creative) {
      return Integer.MAX_VALUE;
    }
    int mult = MachineUpgradeTable.capacityMultiplier(capacityUpgrades);
    long cap = (long) this.baseCapacity * (long) mult;
    return (int) Math.min(Integer.MAX_VALUE, cap);
  }

  public int getMaxCapacity() {
    if (this.creative) {
      return Integer.MAX_VALUE;
    }
    return getCapacityForUpgradeCount(
      this.upgrades.getCount(MachineUpgradeType.CAPACITY)
    );
  }

  /** {@return 已存物品模板（数量固定为 1，若为空且未锁定返回 EMPTY）} */
  public ItemStack getStoredItemTemplate() {
    return this.storedItem.isEmpty() ? ItemStack.EMPTY : this.storedItem.copy();
  }

  public int getStoredCount() {
    if (this.creative) {
      return this.storedItem.isEmpty() ? 0 : Integer.MAX_VALUE;
    }
    return this.storedCount;
  }

  public boolean isLocked() {
    return !this.creative && this.locked;
  }

  public boolean isVoidOverflow() {
    return this.creative || this.voidOverflow;
  }

  public boolean isEmptyStorage() {
    if (this.creative) {
      return this.storedItem.isEmpty();
    }
    return this.storedCount <= 0 || this.storedItem.isEmpty();
  }

  public boolean hasPersistentData() {
    if (this.creative) {
      return !this.storedItem.isEmpty() || hasNonDefaultFaceModes();
    }
    return (
      this.storedCount > 0 ||
      this.locked ||
      this.voidOverflow ||
      hasNonDefaultFaceModes() ||
      this.upgrades.getCount(MachineUpgradeType.CAPACITY) > 0 ||
      !this.upgrades
        .getSlots()
        .getStackInSlot(MachineUpgradeHolder.INSTALL_SLOT)
        .isEmpty() ||
      !this.upgrades
        .getSlots()
        .getStackInSlot(MachineUpgradeHolder.EXTRACT_SLOT)
        .isEmpty()
    );
  }

  /**
   * 创造模式专用：在 GUI 输入槽放置物品时标记该物品，随后本箱柜将无限提供该物品。
   */
  public void setCreativeMark(ItemStack stack) {
    if (!this.creative || stack.isEmpty()) {
      return;
    }
    ItemStack next = stack.copyWithCount(1);
    if (
      !this.storedItem.isEmpty() &&
      ItemStack.isSameItemSameComponents(this.storedItem, next)
    ) {
      return;
    }
    this.storedItem = next;
    this.storedCount = Integer.MAX_VALUE;
    markDirtyAndSync();
  }

  /**
   * 创造模式专用：清除当前标记物品，恢复为空态（接受所有外部输入并直接销毁）。
   */
  public void clearCreativeMark() {
    if (!this.creative || this.storedItem.isEmpty()) {
      return;
    }
    this.storedItem = ItemStack.EMPTY;
    this.storedCount = 0;
    markDirtyAndSync();
  }

  public boolean hasNonDefaultFaceModes() {
    for (EnergyFaceMode mode : this.faceModes) {
      if (mode != EnergyFaceMode.INPUT_OUTPUT) {
        return true;
      }
    }
    return false;
  }

  public void toggleLocked() {
    if (!this.locked) {
      if (this.storedItem.isEmpty()) {
        return;
      }
      this.locked = true;
    } else {
      this.locked = false;
      if (this.storedCount <= 0) {
        this.storedItem = ItemStack.EMPTY;
      }
    }
    markDirtyAndSync();
  }

  public void setLocked(boolean locked) {
    if (locked && this.storedItem.isEmpty()) {
      return;
    }
    this.locked = locked;
    if (!this.locked && this.storedCount <= 0) {
      this.storedItem = ItemStack.EMPTY;
    }
    markDirtyAndSync();
  }

  public void toggleVoidOverflow() {
    this.voidOverflow = !this.voidOverflow;
    markDirtyAndSync();
  }

  public void setVoidOverflow(boolean voidOverflow) {
    if (this.voidOverflow == voidOverflow) {
      return;
    }
    this.voidOverflow = voidOverflow;
    markDirtyAndSync();
  }

  public boolean matchesStored(ItemStack candidate) {
    if (candidate.isEmpty()) {
      return false;
    }
    if (this.creative) {
      return (
        this.storedItem.isEmpty() ||
        ItemStack.isSameItemSameComponents(this.storedItem, candidate)
      );
    }
    if (this.storedItem.isEmpty()) {
      return !this.locked;
    }
    return ItemStack.isSameItemSameComponents(this.storedItem, candidate);
  }

  /**
   * 尝试向箱柜存入物品，返回剩余未被吸收的物品堆。
   *
   * <p>创造模式下：空状态接受所有物品直接销毁且保持空态；已标记状态下接受同类物品直接销毁，拒绝异类物品。
   */
  public ItemStack insertItems(ItemStack stack, boolean simulate) {
    if (stack.isEmpty()) {
      return stack;
    }
    if (this.creative) {
      if (this.storedItem.isEmpty()) {
        return ItemStack.EMPTY;
      }
      return ItemStack.isSameItemSameComponents(this.storedItem, stack)
        ? ItemStack.EMPTY
        : stack;
    }
    if (!matchesStored(stack)) {
      return stack;
    }
    int maxCap = getMaxCapacity();
    int space = Math.max(0, maxCap - this.storedCount);
    int toStore = Math.min(space, stack.getCount());
    int accepted = this.voidOverflow ? stack.getCount() : toStore;
    if (accepted <= 0) {
      return stack;
    }
    if (!simulate) {
      if (this.storedItem.isEmpty()) {
        this.storedItem = stack.copyWithCount(1);
      }
      if (toStore > 0) {
        this.storedCount += toStore;
      }
      markDirtyAndSync();
    }
    int remainder = stack.getCount() - accepted;
    return remainder <= 0 ? ItemStack.EMPTY : stack.copyWithCount(remainder);
  }

  /**
   * 尝试从箱柜取出最多 {@code maxAmount} 个物品（受单次最大堆叠限制）。
   *
   * <p>创造模式下：空态不可取出；已标记态无限提供对应物品且永不消耗。
   */
  public ItemStack extractItems(int maxAmount, boolean simulate) {
    if (maxAmount <= 0 || this.storedItem.isEmpty()) {
      return ItemStack.EMPTY;
    }
    if (this.creative) {
      int stackCap = Math.max(1, this.storedItem.getMaxStackSize());
      int toExtract = Math.min(maxAmount, stackCap);
      return toExtract <= 0
        ? ItemStack.EMPTY
        : this.storedItem.copyWithCount(toExtract);
    }
    if (this.storedCount <= 0) {
      return ItemStack.EMPTY;
    }
    int stackCap = Math.max(1, this.storedItem.getMaxStackSize());
    int toExtract = Math.min(this.storedCount, Math.min(maxAmount, stackCap));
    if (toExtract <= 0) {
      return ItemStack.EMPTY;
    }
    ItemStack result = this.storedItem.copyWithCount(toExtract);
    if (!simulate) {
      this.storedCount -= toExtract;
      if (this.storedCount <= 0) {
        this.storedCount = 0;
        if (!this.locked) {
          this.storedItem = ItemStack.EMPTY;
        }
      }
      markDirtyAndSync();
    }
    return result;
  }

  /**
   * 正面右键抽屉式存入：单次存入当前手持堆，10 tick 内双击存入背包内全部同类物品。
   */
  public boolean interactFrontRightClick(
    ServerPlayer player,
    InteractionHand hand
  ) {
    if (this.level == null) {
      return false;
    }
    long now = this.level.getGameTime();
    UUID uuid = player.getUUID();
    Long prevTick = this.lastDepositTickByPlayer.get(uuid);
    boolean isDoubleClick =
      prevTick != null && (now - prevTick) <= DOUBLE_CLICK_WINDOW_TICKS;

    boolean changed = false;
    ItemStack held = player.getItemInHand(hand);
    if (!held.isEmpty() && matchesStored(held)) {
      ItemStack rem = insertItems(held, false);
      if (rem.getCount() != held.getCount()) {
        player.setItemInHand(hand, rem);
        changed = true;
      }
    }

    if (isDoubleClick && !this.storedItem.isEmpty()) {
      Inventory inv = player.getInventory();
      for (int i = 0; i < 36; i++) {
        ItemStack slotStack = inv.getItem(i);
        if (slotStack.isEmpty() || !matchesStored(slotStack)) {
          continue;
        }
        ItemStack rem = insertItems(slotStack, false);
        if (rem.getCount() != slotStack.getCount()) {
          inv.setItem(i, rem);
          changed = true;
        }
      }
      if (changed) {
        this.lastDepositTickByPlayer.remove(uuid);
      }
    } else if (changed || !this.storedItem.isEmpty()) {
      this.lastDepositTickByPlayer.put(uuid, now);
    }

    if (changed) {
      player.inventoryMenu.broadcastChanges();
      this.level.playSound(
        null,
        this.worldPosition,
        SoundEvents.ITEM_PICKUP,
        SoundSource.BLOCKS,
        0.35F,
        1.2F
      );
    }
    return changed;
  }

  /**
   * 正面左键抽屉式取出：普通取 1 整组，潜行取 1 个。
   */
  public boolean interactFrontLeftClick(ServerPlayer player) {
    if (this.level == null || this.storedCount <= 0 || this.storedItem.isEmpty()) {
      return false;
    }
    long now = this.level.getGameTime();
    UUID uuid = player.getUUID();
    Long prev = this.lastExtractTickByPlayer.get(uuid);
    if (prev != null && (now - prev) < LEFT_CLICK_COOLDOWN_TICKS) {
      return true;
    }
    this.lastExtractTickByPlayer.put(uuid, now);

    int amount = player.isShiftKeyDown()
      ? 1
      : Math.max(1, this.storedItem.getMaxStackSize());
    ItemStack extracted = extractItems(amount, false);
    if (extracted.isEmpty()) {
      return false;
    }
    ItemHandlerHelper.giveItemToPlayer(player, extracted);
    this.level.playSound(
      null,
      this.worldPosition,
      SoundEvents.ITEM_PICKUP,
      SoundSource.BLOCKS,
      0.35F,
      0.95F
    );
    return true;
  }

  /**
   * 服务端定时执行显式单向面（仅 INPUT / 仅 OUTPUT）的主动推拉传输；
   * 双向面（INPUT_OUTPUT）仅通过能力被动响应管道/端子/漏斗访问，避免相邻容器往复死循环。
   */
  public void tickServer() {
    if (this.level == null || this.level.isClientSide) {
      return;
    }
    if (++this.transferCooldown < ACTIVE_TRANSFER_INTERVAL) {
      return;
    }
    this.transferCooldown = 0;

    for (Direction side : Direction.values()) {
      EnergyFaceMode mode = getItemFaceMode(side);
      if (mode != EnergyFaceMode.INPUT && mode != EnergyFaceMode.OUTPUT) {
        continue;
      }
      BlockPos neighborPos = this.worldPosition.relative(side);
      IItemHandler neighbor = this.level.getCapability(
        Capabilities.ItemHandler.BLOCK,
        neighborPos,
        side.getOpposite()
      );
      if (neighbor == null) {
        continue;
      }
      if (mode == EnergyFaceMode.OUTPUT) {
        pushToNeighbor(neighbor);
      } else {
        pullFromNeighbor(neighbor);
      }
    }
  }

  private void pushToNeighbor(IItemHandler neighbor) {
    if (this.storedItem.isEmpty() || getStoredCount() <= 0) {
      return;
    }
    int toSend = Math.min(
      getStoredCount(),
      Math.min(ACTIVE_TRANSFER_MAX_ITEMS, Math.max(1, this.storedItem.getMaxStackSize()))
    );
    ItemStack simOut = extractItems(toSend, true);
    if (simOut.isEmpty()) {
      return;
    }
    ItemStack remainder = ItemHandlerHelper.insertItemStacked(
      neighbor,
      simOut,
      false
    );
    int moved = simOut.getCount() - remainder.getCount();
    if (moved > 0) {
      extractItems(moved, false);
    }
  }

  private void pullFromNeighbor(IItemHandler neighbor) {
    if (!this.creative && !this.voidOverflow && this.storedCount >= getMaxCapacity()) {
      return;
    }
    int budget = ACTIVE_TRANSFER_MAX_ITEMS;
    int slots = neighbor.getSlots();
    for (int slot = 0; slot < slots && budget > 0; slot++) {
      ItemStack inSlot = neighbor.getStackInSlot(slot);
      if (inSlot.isEmpty() || !matchesStored(inSlot)) {
        continue;
      }
      int req = Math.min(budget, inSlot.getCount());
      ItemStack simExt = neighbor.extractItem(slot, req, true);
      if (simExt.isEmpty()) {
        continue;
      }
      ItemStack simRem = insertItems(simExt, true);
      int canAccept = simExt.getCount() - simRem.getCount();
      if (canAccept <= 0) {
        continue;
      }
      ItemStack actualExt = neighbor.extractItem(slot, canAccept, false);
      if (!actualExt.isEmpty()) {
        insertItems(actualExt, false);
        budget -= actualExt.getCount();
      }
    }
  }

  public IItemHandler getItemHandlerForSide(@Nullable Direction side) {
    if (side == null) {
      return this.deepItemHandler;
    }
    return this.sideHandlers[side.get3DDataValue()];
  }

  // ---- ItemFaceConfigurable ----

  @Override
  public Direction getFacing() {
    BlockState state = getBlockState();
    if (state.hasProperty(CabinetItemStorageUnitBlock.FACING)) {
      return state.getValue(CabinetItemStorageUnitBlock.FACING);
    }
    return Direction.NORTH;
  }

  @Override
  public EnergyFaceMode getRelativeItemFaceMode(EnergyRelativeFace face) {
    return this.faceModes[face.ordinal()];
  }

  @Override
  public void setRelativeItemFaceMode(
    EnergyRelativeFace face,
    EnergyFaceMode mode
  ) {
    if (this.faceModes[face.ordinal()] == mode) {
      return;
    }
    this.faceModes[face.ordinal()] = mode;
    markDirtyAndSync();
  }

  // ---- MachineUpgradeConfigurable ----

  @Override
  public MachineUpgradeHolder getUpgradeHolder() {
    return this.upgrades;
  }

  /**
   * 安全防吞校验：仅当取出 1 个扩容升级后剩余容量仍能容纳当前全部存货时，才允许取下该插件。
   */
  public boolean canRemoveCapacityUpgrade() {
    int current = this.upgrades.getCount(MachineUpgradeType.CAPACITY);
    if (current <= 0) {
      return false;
    }
    return this.storedCount <= getCapacityForUpgradeCount(current - 1);
  }

  @Override
  public boolean extractUpgrade(MachineUpgradeType type) {
    if (type == MachineUpgradeType.CAPACITY && !canRemoveCapacityUpgrade()) {
      return false;
    }
    boolean ok = this.upgrades.tryExtractUpgrade(type);
    if (ok) {
      markDirtyAndSync();
    }
    return ok;
  }

  private void onUpgradesChanged() {
    markDirtyAndSync();
  }

  // ---- MenuProvider ----

  @Override
  public Component getDisplayName() {
    return getBlockState().getBlock().getName();
  }

  @Override
  public @Nullable AbstractContainerMenu createMenu(
    int containerId,
    Inventory playerInventory,
    Player player
  ) {
    return new CabinetItemStorageUnitMenu(containerId, playerInventory, this);
  }

  // ---- NBT & Client Sync ----

  public void markDirtyAndSync() {
    setChanged();
    if (this.level != null && !this.level.isClientSide) {
      BlockState state = getBlockState();
      this.level.sendBlockUpdated(
        this.worldPosition,
        state,
        state,
        Block.UPDATE_CLIENTS
      );
      this.level.updateNeighbourForOutputSignal(
        this.worldPosition,
        state.getBlock()
      );
    }
  }

  @Override
  protected void saveAdditional(
    CompoundTag tag,
    HolderLookup.Provider registries
  ) {
    super.saveAdditional(tag, registries);
    if (!this.storedItem.isEmpty()) {
      tag.put(TAG_STORED_ITEM, this.storedItem.saveOptional(registries));
    }
    if (!this.creative) {
      if (this.storedCount > 0) {
        tag.putInt(TAG_STORED_COUNT, this.storedCount);
      }
      if (this.locked) {
        tag.putBoolean(TAG_LOCKED, true);
      }
      if (this.voidOverflow) {
        tag.putBoolean(TAG_VOID_OVERFLOW, true);
      }
    }
    if (hasNonDefaultFaceModes()) {
      int[] arr = new int[EnergyRelativeFace.COUNT];
      for (int i = 0; i < EnergyRelativeFace.COUNT; i++) {
        arr[i] = this.faceModes[i].ordinal();
      }
      tag.putIntArray(TAG_FACE_MODES, arr);
    }
    if (!this.creative) {
      this.upgrades.save(tag, registries);
    }
  }

  @Override
  protected void loadAdditional(
    CompoundTag tag,
    HolderLookup.Provider registries
  ) {
    super.loadAdditional(tag, registries);
    if (!this.creative) {
      this.upgrades.load(tag, registries);
    }
    this.storedItem = tag.contains(TAG_STORED_ITEM, Tag.TAG_COMPOUND)
      ? ItemStack.parseOptional(registries, tag.getCompound(TAG_STORED_ITEM))
      : ItemStack.EMPTY;
    if (!this.storedItem.isEmpty()) {
      this.storedItem.setCount(1);
    }
    if (this.creative) {
      this.storedCount = this.storedItem.isEmpty() ? 0 : Integer.MAX_VALUE;
      this.locked = false;
      this.voidOverflow = false;
    } else {
      this.storedCount = Math.max(0, tag.getInt(TAG_STORED_COUNT));
      if (this.storedItem.isEmpty()) {
        this.storedCount = 0;
      }
      this.locked = tag.getBoolean(TAG_LOCKED) && !this.storedItem.isEmpty();
      this.voidOverflow = tag.getBoolean(TAG_VOID_OVERFLOW);
      if (this.storedCount <= 0 && !this.locked) {
        this.storedItem = ItemStack.EMPTY;
      }
    }
    for (EnergyRelativeFace face : EnergyRelativeFace.values()) {
      this.faceModes[face.ordinal()] = EnergyFaceMode.INPUT_OUTPUT;
    }
    if (tag.contains(TAG_FACE_MODES, Tag.TAG_INT_ARRAY)) {
      int[] arr = tag.getIntArray(TAG_FACE_MODES);
      for (
        int i = 0;
        i < Math.min(arr.length, EnergyRelativeFace.COUNT);
        i++
      ) {
        this.faceModes[i] = EnergyFaceMode.byOrdinal(arr[i]);
      }
    }
  }

  @Override
  protected void collectImplicitComponents(
    DataComponentMap.Builder components
  ) {
    super.collectImplicitComponents(components);
    if (!hasPersistentData() || this.level == null) {
      return;
    }
    CompoundTag tag = new CompoundTag();
    saveAdditional(tag, this.level.registryAccess());
    if (!tag.isEmpty()) {
      BlockEntity.addEntityType(tag, this.getType());
      components.set(DataComponents.BLOCK_ENTITY_DATA, CustomData.of(tag));
    }
  }

  @Override
  public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
    CompoundTag tag = new CompoundTag();
    saveAdditional(tag, registries);
    // 原版 ClientPacketListener 会跳过空 CompoundTag，同步包必须始终写入非空状态字段，
    // 确保清除创造标记或清空最后一格存货时客户端立即同步清空画面。
    tag.putInt(TAG_STORED_COUNT, getStoredCount());
    tag.putBoolean(TAG_LOCKED, this.locked);
    tag.putBoolean(TAG_VOID_OVERFLOW, this.voidOverflow);
    return tag;
  }

  @Override
  public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
    return ClientboundBlockEntityDataPacket.create(this);
  }

  // ---- Deep Storage IItemHandler ----

  private final class DeepStorageItemHandler implements IItemHandler {

    @Override
    public int getSlots() {
      return 1;
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
      int count = getStoredCount();
      if (slot != 0 || storedItem.isEmpty() || count <= 0) {
        return ItemStack.EMPTY;
      }
      return storedItem.copyWithCount(count);
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
      if (slot != 0) {
        return stack;
      }
      return insertItems(stack, simulate);
    }

    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
      if (slot != 0) {
        return ItemStack.EMPTY;
      }
      return extractItems(amount, simulate);
    }

    @Override
    public int getSlotLimit(int slot) {
      return slot == 0 ? getMaxCapacity() : 0;
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
      return slot == 0 && matchesStored(stack);
    }
  }

  private final class FaceGatedItemHandler implements IItemHandler {

    private final Direction side;

    private FaceGatedItemHandler(Direction side) {
      this.side = side;
    }

    @Override
    public int getSlots() {
      return getItemFaceMode(this.side) == EnergyFaceMode.BLOCKED ? 0 : 1;
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
      if (getItemFaceMode(this.side) == EnergyFaceMode.BLOCKED) {
        return ItemStack.EMPTY;
      }
      return deepItemHandler.getStackInSlot(slot);
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
      if (!getItemFaceMode(this.side).allowsInput()) {
        return stack;
      }
      return deepItemHandler.insertItem(slot, stack, simulate);
    }

    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
      if (!getItemFaceMode(this.side).allowsOutput()) {
        return ItemStack.EMPTY;
      }
      return deepItemHandler.extractItem(slot, amount, simulate);
    }

    @Override
    public int getSlotLimit(int slot) {
      return getItemFaceMode(this.side) == EnergyFaceMode.BLOCKED
        ? 0
        : deepItemHandler.getSlotLimit(slot);
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
      return (
        getItemFaceMode(this.side).allowsInput() &&
        deepItemHandler.isItemValid(slot, stack)
      );
    }
  }
}
