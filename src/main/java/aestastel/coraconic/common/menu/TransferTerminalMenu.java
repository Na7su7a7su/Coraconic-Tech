/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.menu;

import aestastel.coraconic.common.blockentity.transfer.TransferTerminalBlockEntity;
import aestastel.coraconic.common.machine.MachineTier;
import aestastel.coraconic.common.transfer.TransferNodeProfile;
import aestastel.coraconic.common.transfer.TransferNodeRole;
import aestastel.coraconic.common.transfer.TransferProfiles;
import aestastel.coraconic.common.transfer.TransferTerminalMode;
import aestastel.coraconic.common.transfer.TransferTerminalPart;
import aestastel.coraconic.common.transfer.TransferType;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

/**
 * 普通传输端子菜单：支持能量/流体缓存同步、三态模式切换，以及物品端子每行 8 列分格/翻页操作。
 *
 * <p>Container menu shared by all Transfer Terminals (energy, fluid, item). Supports
 * mode switching (INPUT / OUTPUT / BLOCKED), live buffer synchronization, and
 * 8-column paginated inventory views (8 / 48 / 96 / 128 slots).
 */
public class TransferTerminalMenu extends AbstractContainerMenu {

  public static final int BUTTON_MODE_INPUT = 0;
  public static final int BUTTON_MODE_OUTPUT = 1;
  public static final int BUTTON_MODE_BLOCKED = 2;
  public static final int BUTTON_PREV_PAGE = 10;
  public static final int BUTTON_NEXT_PAGE = 11;

  public static final int ITEM_COLUMNS = 8;
  public static final int PAGE_CAPACITY = 48;
  public static final int SLOT_SIZE = 18;
  public static final int CONTAINER_X = 16;
  public static final int CONTAINER_Y = 50;
  public static final int PLAYER_INVENTORY_X = 8;
  public static final int HOTBAR_OFFSET = 58;

  public static final int IMAGE_WIDTH = 176;
  public static final int NON_ITEM_IMAGE_HEIGHT = 122;
  public static final int ITEM_1ROW_IMAGE_HEIGHT = 166;
  public static final int ITEM_6ROW_IMAGE_HEIGHT = 256;

  private static final int DATA_MODE = 0;
  private static final int DATA_ENERGY_LOW = 1;
  private static final int DATA_ENERGY_HIGH = 2;
  private static final int DATA_FLUID_AMOUNT = 3;
  private static final int DATA_CURRENT_PAGE = 4;
  private static final int DATA_COUNT = 5;

  private static final int MAX_QUICK_CRAFT_SLOTS = 48;

  private final Set<Slot> quickCraftSlots = Collections.newSetFromMap(
    new IdentityHashMap<>()
  );

  @Nullable
  private final TransferTerminalBlockEntity blockEntity;
  private final Direction terminalFacing;
  private final TransferNodeProfile profile;
  private final BlockPos blockPos;
  private final Direction attachedSide;
  private final boolean clientSide;
  private final ContainerData data;

  private final int totalSlots;
  private final int pageSlots;
  private final int itemRows;
  private final int pageCount;
  private final int playerInventoryY;
  private final int imageHeight;
  @Nullable
  private final PagedItemHandlerContainer itemView;

  private int modeOrdinal;
  private int energyLow;
  private int energyHigh;
  private int fluidAmount;
  private int currentPage;

  public TransferTerminalMenu(
    int containerId,
    Inventory playerInventory,
    TransferTerminalBlockEntity blockEntity
  ) {
    this(
      containerId,
      playerInventory,
      blockEntity,
      blockEntity.getPrimaryFacing()
    );
  }

  public TransferTerminalMenu(
    int containerId,
    Inventory playerInventory,
    TransferTerminalBlockEntity blockEntity,
    Direction terminalFacing
  ) {
    this(
      containerId,
      playerInventory,
      blockEntity,
      terminalFacing,
      resolvePartProfile(blockEntity, terminalFacing),
      blockEntity.getBlockPos(),
      terminalFacing.getOpposite()
    );
  }

  private static TransferNodeProfile resolvePartProfile(
    TransferTerminalBlockEntity blockEntity,
    Direction terminalFacing
  ) {
    TransferTerminalPart part = blockEntity.getTerminal(terminalFacing);
    return part != null ? part.getProfile() : blockEntity.getProfile();
  }

  private @Nullable TransferTerminalPart resolvePart() {
    if (this.blockEntity == null) {
      return null;
    }
    return this.blockEntity.getTerminal(this.terminalFacing);
  }

  public TransferTerminalMenu(
    int containerId,
    Inventory playerInventory,
    @Nullable TransferTerminalBlockEntity blockEntity,
    Direction terminalFacing,
    TransferNodeProfile profile,
    BlockPos blockPos,
    Direction attachedSide
  ) {
    super(ModMenuType.TRANSFER_TERMINAL.get(), containerId);
    this.blockEntity = blockEntity;
    this.terminalFacing = terminalFacing;
    this.profile = profile;
    this.blockPos = blockPos;
    this.attachedSide = attachedSide;
    this.clientSide = playerInventory.player.level().isClientSide;

    TransferTerminalPart initialPart = resolvePart();

    if (profile.type() == TransferType.ITEM) {
      this.totalSlots = profile.itemSlots();
      this.pageSlots = Math.min(this.totalSlots, PAGE_CAPACITY);
      this.itemRows = this.pageSlots <= ITEM_COLUMNS ? 1 : 6;
      this.pageCount = Math.max(
        1,
        (this.totalSlots + PAGE_CAPACITY - 1) / PAGE_CAPACITY
      );
      this.playerInventoryY = this.itemRows == 1 ? 82 : 172;
      this.imageHeight = this.itemRows == 1
        ? ITEM_1ROW_IMAGE_HEIGHT
        : ITEM_6ROW_IMAGE_HEIGHT;
      ItemStackHandler handler = this.clientSide
        ? new ItemStackHandler(this.pageSlots)
        : (initialPart != null && initialPart.getItemBuffer() != null
            ? initialPart.getItemBuffer()
            : new ItemStackHandler(this.totalSlots));
      this.itemView = new PagedItemHandlerContainer(
        this.clientSide ? null : blockEntity,
        handler,
        this.clientSide ? this.pageSlots : this.totalSlots,
        this.pageSlots,
        !this.clientSide
      );
    } else {
      this.totalSlots = 0;
      this.pageSlots = 0;
      this.itemRows = 0;
      this.pageCount = 1;
      this.playerInventoryY = 0;
      this.imageHeight = NON_ITEM_IMAGE_HEIGHT;
      this.itemView = null;
    }

    if (blockEntity != null) {
      TransferTerminalPart part = initialPart;
      this.modeOrdinal = part != null ? part.getMode().ordinal() : 0;
      long stored = part != null ? part.getEnergyStoredLong() : 0L;
      this.energyLow = (int) stored;
      this.energyHigh = (int) (stored >>> 32);
      this.fluidAmount = part != null ? part.getFluidAmount() : 0;
      this.currentPage = 0;
      this.data = new ContainerData() {
        @Override
        public int get(int index) {
          TransferTerminalPart live = resolvePart();
          return switch (index) {
            case DATA_MODE -> clientSide
              ? modeOrdinal
              : (live != null ? live.getMode().ordinal() : 0);
            case DATA_ENERGY_LOW -> clientSide
              ? energyLow
              : (int) (live != null ? live.getEnergyStoredLong() : 0L);
            case DATA_ENERGY_HIGH -> clientSide
              ? energyHigh
              : (int) ((live != null ? live.getEnergyStoredLong() : 0L) >>> 32);
            case DATA_FLUID_AMOUNT -> clientSide
              ? fluidAmount
              : (live != null ? live.getFluidAmount() : 0);
            case DATA_CURRENT_PAGE -> currentPage;
            default -> 0;
          };
        }

        @Override
        public void set(int index, int value) {
          switch (index) {
            case DATA_MODE -> modeOrdinal = Mth.clamp(
              value,
              0,
              TransferTerminalMode.values().length - 1
            );
            case DATA_ENERGY_LOW -> energyLow = value;
            case DATA_ENERGY_HIGH -> energyHigh = value;
            case DATA_FLUID_AMOUNT -> {
              fluidAmount = Math.max(0, value);
              TransferTerminalPart live = resolvePart();
              if (live != null) {
                live.setFluidAmountClient(fluidAmount);
              }
            }
            case DATA_CURRENT_PAGE -> currentPage = Mth.clamp(
              value,
              0,
              Math.max(0, pageCount - 1)
            );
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

    if (this.itemView != null) {
      for (int i = 0; i < this.pageSlots; i++) {
        int row = i / ITEM_COLUMNS;
        int col = i % ITEM_COLUMNS;
        addSlot(
          new PagedTerminalSlot(
            this.itemView,
            i,
            CONTAINER_X + col * SLOT_SIZE,
            CONTAINER_Y + row * SLOT_SIZE
          )
        );
      }

      for (int row = 0; row < 3; row++) {
        for (int col = 0; col < 9; col++) {
          addSlot(
            new Slot(
              playerInventory,
              col + row * 9 + 9,
              PLAYER_INVENTORY_X + col * SLOT_SIZE,
              this.playerInventoryY + row * SLOT_SIZE
            )
          );
        }
      }

      for (int col = 0; col < 9; col++) {
        addSlot(
          new Slot(
            playerInventory,
            col,
            PLAYER_INVENTORY_X + col * SLOT_SIZE,
            this.playerInventoryY + HOTBAR_OFFSET
          )
        );
      }
    }

    addDataSlots(this.data);
  }

  public static void writeOpenData(
    RegistryFriendlyByteBuf buffer,
    TransferTerminalBlockEntity terminal
  ) {
    writeOpenData(buffer, terminal, terminal.getPrimaryFacing());
  }

  public static void writeOpenData(
    RegistryFriendlyByteBuf buffer,
    TransferTerminalBlockEntity terminal,
    Direction terminalFacing
  ) {
    TransferTerminalPart part = terminal.getTerminal(terminalFacing);
    TransferNodeProfile partProfile = part != null
      ? part.getProfile()
      : terminal.getProfile();
    buffer.writeBlockPos(terminal.getBlockPos());
    buffer.writeVarInt(partProfile.type().ordinal());
    buffer.writeVarInt(partProfile.tier().ordinal());
    buffer.writeByte(terminalFacing.get3DDataValue());
  }

  public static TransferTerminalMenu fromNetwork(
    int containerId,
    Inventory playerInventory,
    RegistryFriendlyByteBuf buffer
  ) {
    BlockPos pos = buffer.readBlockPos();
    int typeIdx = buffer.readVarInt();
    int tierIdx = buffer.readVarInt();
    int facingOrdinal = buffer.readUnsignedByte();

    TransferType[] types = TransferType.values();
    MachineTier[] tiers = MachineTier.values();
    TransferType fallbackType = types[Mth.clamp(typeIdx, 0, types.length - 1)];
    MachineTier fallbackTier = tiers[Mth.clamp(tierIdx, 0, tiers.length - 1)];
    Direction terminalFacing = Direction.from3DDataValue(facingOrdinal);

    if (
      playerInventory.player.level().getBlockEntity(pos) instanceof
        TransferTerminalBlockEntity terminal
    ) {
      TransferTerminalPart part = terminal.getTerminal(terminalFacing);
      TransferNodeProfile resolvedProfile = part != null
        ? part.getProfile()
        : TransferProfiles.get(
            fallbackType,
            TransferNodeRole.TERMINAL,
            fallbackTier
          );
      return new TransferTerminalMenu(
        containerId,
        playerInventory,
        terminal,
        terminalFacing,
        resolvedProfile,
        pos,
        terminalFacing.getOpposite()
      );
    }

    TransferNodeProfile fallbackProfile = TransferProfiles.get(
      fallbackType,
      TransferNodeRole.TERMINAL,
      fallbackTier
    );
    return new TransferTerminalMenu(
      containerId,
      playerInventory,
      null,
      terminalFacing,
      fallbackProfile,
      pos,
      terminalFacing.getOpposite()
    );
  }

  public TransferNodeProfile getProfile() {
    return this.profile;
  }

  public TransferType getTransferType() {
    return this.profile.type();
  }

  public Direction getTerminalFacing() {
    return this.terminalFacing;
  }

  public Direction getAttachedSide() {
    return this.attachedSide;
  }

  public TransferTerminalMode getMode() {
    if (!this.clientSide) {
      TransferTerminalPart part = resolvePart();
      if (part != null) {
        return part.getMode();
      }
    }
    TransferTerminalMode[] modes = TransferTerminalMode.values();
    return modes[Mth.clamp(this.modeOrdinal, 0, modes.length - 1)];
  }

  public long getEnergy() {
    if (!this.clientSide) {
      TransferTerminalPart part = resolvePart();
      if (part != null) {
        return part.getEnergyStoredLong();
      }
    }
    return ((long) this.energyHigh << 32) | (this.energyLow & 0xFFFF_FFFFL);
  }

  public long getCapacity() {
    return this.profile.bufferCapacity();
  }

  public long getTransferRate() {
    return this.profile.transferRate();
  }

  public int getFluidAmount() {
    if (!this.clientSide) {
      TransferTerminalPart part = resolvePart();
      if (part != null) {
        return part.getFluidAmount();
      }
    }
    return this.fluidAmount;
  }

  public FluidStack getFluid() {
    TransferTerminalPart part = resolvePart();
    return part != null ? part.getFluid() : FluidStack.EMPTY;
  }

  public int getTotalSlots() {
    return this.totalSlots;
  }

  public int getPageSlots() {
    return this.pageSlots;
  }

  public int getItemRows() {
    return this.itemRows;
  }

  public int getCurrentPage() {
    return this.currentPage;
  }

  public int getPageCount() {
    return this.pageCount;
  }

  public boolean isPaged() {
    return this.pageCount > 1;
  }

  public int getImageHeight() {
    return this.imageHeight;
  }

  public int getPlayerInventoryY() {
    return this.playerInventoryY;
  }

  public int getActiveSlotsOnCurrentPage() {
    if (this.pageSlots <= 0) {
      return 0;
    }
    int start = this.currentPage * PAGE_CAPACITY;
    return Mth.clamp(this.totalSlots - start, 0, this.pageSlots);
  }

  public boolean isSlotIndexActive(int slotIndex) {
    if (slotIndex < 0 || slotIndex >= this.pageSlots) {
      return false;
    }
    return this.currentPage * PAGE_CAPACITY + slotIndex < this.totalSlots;
  }

  @Override
  public boolean clickMenuButton(Player player, int id) {
    switch (id) {
      case BUTTON_MODE_INPUT, BUTTON_MODE_OUTPUT, BUTTON_MODE_BLOCKED -> {
        TransferTerminalPart part = resolvePart();
        if (part != null && !player.level().isClientSide) {
          TransferTerminalMode next = TransferTerminalMode.values()[id];
          part.setMode(next);
          this.modeOrdinal = next.ordinal();
          this.broadcastChanges();
        }
        return true;
      }
      case BUTTON_PREV_PAGE, BUTTON_NEXT_PAGE -> {
        if (this.pageCount <= 1) {
          return false;
        }
        int targetPage = id == BUTTON_PREV_PAGE
          ? this.currentPage - 1
          : this.currentPage + 1;
        if (targetPage < 0 || targetPage >= this.pageCount) {
          return false;
        }
        this.currentPage = targetPage;
        this.quickCraftSlots.clear();
        this.broadcastFullState();
        return true;
      }
      default -> {
        return false;
      }
    }
  }

  @Override
  public void clicked(
    int slotId,
    int button,
    ClickType clickType,
    Player player
  ) {
    if (clickType == ClickType.QUICK_CRAFT) {
      int header = AbstractContainerMenu.getQuickcraftHeader(button);
      if (header == 0) {
        this.quickCraftSlots.clear();
      }
      super.clicked(slotId, button, clickType, player);
      if (header == 2) {
        this.quickCraftSlots.clear();
      }
      return;
    }
    this.quickCraftSlots.clear();
    super.clicked(slotId, button, clickType, player);
  }

  @Override
  public boolean canDragTo(Slot slot) {
    if (!super.canDragTo(slot) || !slot.isActive()) {
      return false;
    }
    if (this.quickCraftSlots.contains(slot)) {
      return true;
    }
    if (this.quickCraftSlots.size() >= MAX_QUICK_CRAFT_SLOTS) {
      return false;
    }
    this.quickCraftSlots.add(slot);
    return true;
  }

  @Override
  public ItemStack quickMoveStack(Player player, int index) {
    if (this.itemView == null || index < 0 || index >= this.slots.size()) {
      return ItemStack.EMPTY;
    }
    Slot slot = this.slots.get(index);
    if (!slot.hasItem() || !slot.isActive()) {
      return ItemStack.EMPTY;
    }
    ItemStack stack = slot.getItem();
    ItemStack copy = stack.copy();

    int playerStart = this.pageSlots;
    int playerEnd = this.slots.size();
    if (index < this.pageSlots) {
      if (!moveItemStackTo(stack, playerStart, playerEnd, true)) {
        return ItemStack.EMPTY;
      }
    } else {
      int activeCount = getActiveSlotsOnCurrentPage();
      if (activeCount <= 0 || !moveItemStackTo(stack, 0, activeCount, false)) {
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
    if (this.blockEntity == null) {
      return true;
    }
    if (
      this.blockEntity.isRemoved() ||
      !this.blockEntity.hasTerminal(this.terminalFacing)
    ) {
      return false;
    }
    return (
      player.distanceToSqr(
        this.blockPos.getX() + 0.5D,
        this.blockPos.getY() + 0.5D,
        this.blockPos.getZ() + 0.5D
      ) <=
      64.0D
    );
  }

  private final class PagedTerminalSlot extends Slot {

    private final int pageSlotIndex;

    private PagedTerminalSlot(
      Container container,
      int index,
      int x,
      int y
    ) {
      super(container, index, x, y);
      this.pageSlotIndex = index;
    }

    @Override
    public boolean isActive() {
      return isSlotIndexActive(this.pageSlotIndex);
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
      return isActive() && super.mayPlace(stack);
    }

    @Override
    public boolean mayPickup(Player player) {
      return isActive() && super.mayPickup(player);
    }
  }

  private final class PagedItemHandlerContainer extends SimpleContainer {

    @Nullable
    private final TransferTerminalBlockEntity owner;
    private final ItemStackHandler handler;
    private final int total;
    private final int pageSize;
    private final boolean applyPageOffset;

    private PagedItemHandlerContainer(
      @Nullable TransferTerminalBlockEntity owner,
      ItemStackHandler handler,
      int total,
      int pageSize,
      boolean applyPageOffset
    ) {
      super(pageSize);
      this.owner = owner;
      this.handler = handler;
      this.total = total;
      this.pageSize = pageSize;
      this.applyPageOffset = applyPageOffset;
    }

    private int mapIndex(int localIndex) {
      return this.applyPageOffset
        ? currentPage * PAGE_CAPACITY + localIndex
        : localIndex;
    }

    @Override
    public int getContainerSize() {
      return this.pageSize;
    }

    @Override
    public boolean isEmpty() {
      for (int i = 0; i < this.total; i++) {
        if (!this.handler.getStackInSlot(i).isEmpty()) {
          return false;
        }
      }
      return true;
    }

    @Override
    public ItemStack getItem(int index) {
      int mapped = mapIndex(index);
      if (mapped < 0 || mapped >= this.total || mapped >= this.handler.getSlots()) {
        return ItemStack.EMPTY;
      }
      return this.handler.getStackInSlot(mapped);
    }

    @Override
    public ItemStack removeItem(int index, int count) {
      int mapped = mapIndex(index);
      if (
        mapped < 0 ||
        mapped >= this.total ||
        mapped >= this.handler.getSlots() ||
        count <= 0
      ) {
        return ItemStack.EMPTY;
      }
      ItemStack current = this.handler.getStackInSlot(mapped);
      if (current.isEmpty()) {
        return ItemStack.EMPTY;
      }
      ItemStack split = current.split(count);
      this.handler.setStackInSlot(mapped, current);
      setChanged();
      return split;
    }

    @Override
    public ItemStack removeItemNoUpdate(int index) {
      int mapped = mapIndex(index);
      if (mapped < 0 || mapped >= this.total || mapped >= this.handler.getSlots()) {
        return ItemStack.EMPTY;
      }
      ItemStack current = this.handler.getStackInSlot(mapped);
      if (current.isEmpty()) {
        return ItemStack.EMPTY;
      }
      this.handler.setStackInSlot(mapped, ItemStack.EMPTY);
      return current;
    }

    @Override
    public void setItem(int index, ItemStack stack) {
      int mapped = mapIndex(index);
      if (mapped < 0 || mapped >= this.total || mapped >= this.handler.getSlots()) {
        return;
      }
      if (!stack.isEmpty() && stack.getCount() > getMaxStackSize()) {
        stack.setCount(getMaxStackSize());
      }
      this.handler.setStackInSlot(mapped, stack);
      setChanged();
    }

    @Override
    public void setChanged() {
      if (this.owner != null) {
        this.owner.setChanged();
      }
    }

    @Override
    public boolean stillValid(Player player) {
      return TransferTerminalMenu.this.stillValid(player);
    }
  }
}
