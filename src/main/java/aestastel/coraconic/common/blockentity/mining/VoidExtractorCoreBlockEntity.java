/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.blockentity.mining;

import aestastel.coraconic.common.block.mining.VoidExtractorCoreBlock;
import aestastel.coraconic.common.block.multiblock.MultiblockPortBlock;
import aestastel.coraconic.common.blockentity.multiblock.MultiblockPortBlockEntity;
import aestastel.coraconic.common.energy.ModEnergyStorage;
import aestastel.coraconic.common.menu.VoidExtractorCoreMenu;
import aestastel.coraconic.common.mining.active.MinerFilterMode;
import aestastel.coraconic.common.mining.active.RedstoneControlMode;
import aestastel.coraconic.common.mining.voidextractor.VoidExtractorProfile;
import aestastel.coraconic.common.mining.voidextractor.VoidExtractorState;
import aestastel.coraconic.common.mining.voidextractor.VoidExtractorValidator;
import aestastel.coraconic.common.mining.voidextractor.VoidExtractorValidator.ModuleSummary;
import aestastel.coraconic.common.mining.voidextractor.VoidExtractorValidator.ValidationResult;
import aestastel.coraconic.common.mining.voidextractor.VoidMiningPool;
import aestastel.coraconic.common.mining.voidextractor.VoidMiningPoolManager;
import aestastel.coraconic.common.multiblock.MultiblockPortHost;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

/**
 * 虚空提矿机唯一核心方块实体：负责多方块结构校验、端口绑定、能量缓存与功耗结算、
 * 维度数据包矿池抽取、黑/白名单过滤（含 30% 空载回能）及产物缓存/端口自动分发。
 */
public class VoidExtractorCoreBlockEntity
  extends BlockEntity
  implements Container, MenuProvider, MultiblockPortHost
{

  public static final int BASE_OUTPUT_SLOTS = 27;
  public static final int SLOTS_PER_BUFFER_MODULE = 9;
  public static final int MAX_BUFFER_MODULES = 24;
  public static final int MAX_OUTPUT_SLOTS =
    BASE_OUTPUT_SLOTS + MAX_BUFFER_MODULES * SLOTS_PER_BUFFER_MODULE;
  public static final int STRUCTURE_RECHECK_INTERVAL = 40;
  public static final int AUTO_EJECT_INTERVAL = 10;
  public static final double FILTERED_ENERGY_REFUND_RATIO = 0.30D;

  private final VoidExtractorProfile profile;
  private final ModEnergyStorage energyStorage;
  private final ItemStackHandler outputBuffer;
  private final IEnergyStorage portEnergyHandler;
  private final IItemHandler portItemHandler;

  // 结构校验缓存
  private boolean structureDirty = true;
  private int recheckCooldown = 0;
  private int ejectCooldown = 0;
  private boolean structureFormed = false;
  private boolean beamClear = false;
  private @Nullable BlockPos blockedBeamPos;
  private @Nullable BlockPos firstInvalidPos;
  private String failureReasonKey = "";
  private int missingOrWrongCount = 0;
  private ModuleSummary moduleSummary = ModuleSummary.EMPTY;
  private List<BlockPos> boundEnergyPorts = List.of();
  private List<BlockPos> boundItemPorts = List.of();

  // 运行状态与过滤配置
  private VoidExtractorState state = VoidExtractorState.UNFORMED;
  private boolean running = true;
  private boolean hologramEnabled = false;
  private RedstoneControlMode redstoneMode = RedstoneControlMode.IGNORE;
  private MinerFilterMode filterMode = MinerFilterMode.BLACKLIST;
  private final Set<ResourceLocation> filteredItems = new LinkedHashSet<>();

  private int progress = 0;
  private long cycleEnergySpent = 0L;
  private ItemStack pendingOutput = ItemStack.EMPTY;

  public VoidExtractorCoreBlockEntity(
    BlockEntityType<?> type,
    BlockPos pos,
    BlockState blockState
  ) {
    super(type, pos, blockState);
    this.profile = blockState.getBlock() instanceof VoidExtractorCoreBlock core
      ? core.getProfile()
      : VoidExtractorProfile.PRIMITIVE;
    this.energyStorage = new ModEnergyStorage(
      this.profile.baseEnergyCapacity(),
      this.profile.baseMaxEnergyInput(),
      0L,
      this::setChanged
    );
    this.outputBuffer = new ItemStackHandler(MAX_OUTPUT_SLOTS) {
      @Override
      protected void onContentsChanged(int slot) {
        VoidExtractorCoreBlockEntity.this.setChanged();
      }
    };
    this.portEnergyHandler = new ReceiveOnlyEnergyView(this.energyStorage);
    this.portItemHandler = new ExtractOnlyOutputView();
  }

  public VoidExtractorProfile getProfile() {
    return this.profile;
  }

  public void markStructureDirty() {
    this.structureDirty = true;
  }

  private static final int MAX_NOTIFY_RADIUS = maxHalfRadius();
  private static final int MAX_NOTIFY_TOP_Y = maxTopYOffset();

  private static int maxHalfRadius() {
    int max = 0;
    for (VoidExtractorProfile p : VoidExtractorProfile.values()) {
      max = Math.max(max, p.halfRadius());
    }
    return max;
  }

  private static int maxTopYOffset() {
    int max = 0;
    for (VoidExtractorProfile p : VoidExtractorProfile.values()) {
      max = Math.max(max, p.topYOffset());
    }
    return max;
  }

  /**
   * 当附近结构框架/模块/端口放置或破坏时通知可能覆盖该位置的虚空提矿机主核重检。
   */
  public static void notifyNearbyCores(Level level, BlockPos changedPos) {
    BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
    for (int dx = -MAX_NOTIFY_RADIUS; dx <= MAX_NOTIFY_RADIUS; dx++) {
      for (int dz = -MAX_NOTIFY_RADIUS; dz <= MAX_NOTIFY_RADIUS; dz++) {
        for (int dy = -MAX_NOTIFY_TOP_Y; dy <= 1; dy++) {
          cursor.set(
            changedPos.getX() + dx,
            changedPos.getY() + dy,
            changedPos.getZ() + dz
          );
          if (!level.isLoaded(cursor)) {
            continue;
          }
          if (
            level.getBlockEntity(cursor)
              instanceof VoidExtractorCoreBlockEntity core
          ) {
            core.markStructureDirty();
          }
        }
      }
    }
  }

  @Override
  public void onLoad() {
    super.onLoad();
    this.structureDirty = true;
  }

  public void tick() {
    if (!(this.level instanceof ServerLevel serverLevel)) {
      return;
    }

    if (
      this.structureDirty ||
      ++this.recheckCooldown >= STRUCTURE_RECHECK_INTERVAL
    ) {
      this.recheckCooldown = 0;
      this.structureDirty = false;
      revalidateStructure();
    }

    if (this.structureFormed && !this.boundItemPorts.isEmpty()) {
      if (++this.ejectCooldown >= AUTO_EJECT_INTERVAL) {
        this.ejectCooldown = 0;
        ejectOutputItems(serverLevel);
      }
    }

    if (!this.structureFormed) {
      this.progress = 0;
      this.cycleEnergySpent = 0L;
      setStateIfChanged(VoidExtractorState.UNFORMED);
      return;
    }

    if (!this.beamClear) {
      this.progress = 0;
      this.cycleEnergySpent = 0L;
      setStateIfChanged(VoidExtractorState.BLOCKED_BEAM);
      return;
    }

    if (!this.running || isRedstoneBlocked(serverLevel)) {
      setStateIfChanged(VoidExtractorState.IDLE);
      return;
    }

    // 若上周期因输出满而暂存产物，优先尝试写入输出缓冲
    if (!this.pendingOutput.isEmpty()) {
      if (tryInsertOutput(this.pendingOutput)) {
        this.pendingOutput = ItemStack.EMPTY;
        this.progress = 0;
        this.cycleEnergySpent = 0L;
        ejectOutputItems(serverLevel);
      } else {
        setStateIfChanged(VoidExtractorState.STALLED_OUTPUT);
        return;
      }
    }

    List<VoidMiningPool.Entry> unlocked = getUnlockedPoolEntries();
    if (unlocked.isEmpty()) {
      setStateIfChanged(VoidExtractorState.IDLE);
      return;
    }

    long energyPerTick = effectiveEnergyPerTick();
    if (this.energyStorage.getEnergyStoredLong() < energyPerTick) {
      setStateIfChanged(VoidExtractorState.STALLED_ENERGY);
      return;
    }

    this.energyStorage.consumeEnergy(energyPerTick);
    this.cycleEnergySpent += energyPerTick;
    this.progress++;
    setStateIfChanged(VoidExtractorState.RUNNING);

    int period = effectivePeriodTicks();
    if (this.progress >= period) {
      completeMiningCycle(serverLevel, unlocked);
    }
    setChanged();
  }

  public ValidationResult revalidateStructure() {
    if (this.level == null) {
      return new ValidationResult(
        false,
        false,
        null,
        null,
        "",
        ModuleSummary.EMPTY,
        List.of(),
        List.of(),
        1
      );
    }
    ValidationResult result = VoidExtractorValidator.validate(
      this.level,
      this.worldPosition,
      this.profile
    );

    boolean wasFormed = this.structureFormed;
    boolean wasBeamClear = this.beamClear;

    this.structureFormed = result.structureFormed();
    this.beamClear = result.beamClear();
    this.blockedBeamPos = result.blockedBeamPos();
    this.firstInvalidPos = result.firstInvalidPos();
    this.failureReasonKey = result.failureReasonKey();
    this.missingOrWrongCount = result.missingOrWrongCount();
    this.moduleSummary = result.summary();

    if (this.structureFormed) {
      updateBoundPorts(result.energyPortPositions(), result.itemPortPositions());
    } else {
      unbindAllPorts();
    }

    syncEnergyStorageParameters();

    if (!this.structureFormed) {
      setStateIfChanged(VoidExtractorState.UNFORMED);
    } else if (!this.beamClear) {
      setStateIfChanged(VoidExtractorState.BLOCKED_BEAM);
    } else if (
      this.state == VoidExtractorState.UNFORMED ||
      this.state == VoidExtractorState.BLOCKED_BEAM
    ) {
      setStateIfChanged(
        this.running ? VoidExtractorState.RUNNING : VoidExtractorState.IDLE
      );
    }

    if (wasFormed != this.structureFormed || wasBeamClear != this.beamClear) {
      syncClientBlockUpdate();
    }
    setChanged();
    return result;
  }

  private void updateBoundPorts(
    List<BlockPos> newEnergyPorts,
    List<BlockPos> newItemPorts
  ) {
    if (this.level == null) {
      return;
    }
    for (BlockPos oldPos : this.boundEnergyPorts) {
      if (!newEnergyPorts.contains(oldPos)) {
        unbindPortAt(oldPos);
      }
    }
    for (BlockPos oldPos : this.boundItemPorts) {
      if (!newItemPorts.contains(oldPos)) {
        unbindPortAt(oldPos);
      }
    }
    this.boundEnergyPorts = newEnergyPorts;
    this.boundItemPorts = newItemPorts;
    for (BlockPos pos : newEnergyPorts) {
      bindPortAt(pos);
    }
    for (BlockPos pos : newItemPorts) {
      bindPortAt(pos);
    }
  }

  public void unbindAllPorts() {
    if (this.level != null) {
      for (BlockPos pos : this.boundEnergyPorts) {
        unbindPortAt(pos);
      }
      for (BlockPos pos : this.boundItemPorts) {
        unbindPortAt(pos);
      }
    }
    this.boundEnergyPorts = List.of();
    this.boundItemPorts = List.of();
  }

  private void bindPortAt(BlockPos portPos) {
    if (
      this.level != null &&
      this.level.isLoaded(portPos) &&
      this.level.getBlockEntity(portPos)
        instanceof MultiblockPortBlockEntity port
    ) {
      port.setMasterPos(this.worldPosition);
    }
  }

  private void unbindPortAt(BlockPos portPos) {
    if (
      this.level != null &&
      this.level.isLoaded(portPos) &&
      this.level.getBlockEntity(portPos)
        instanceof MultiblockPortBlockEntity port &&
      this.worldPosition.equals(port.getMasterPos())
    ) {
      port.setMasterPos(null);
    }
  }

  private void syncEnergyStorageParameters() {
    long capacity = effectiveEnergyCapacity();
    long maxInput = effectiveMaxEnergyInput();
    this.energyStorage.setCapacity(capacity);
    this.energyStorage.setMaxReceive(maxInput);
  }

  // --- 模块倍率与能耗公式 ---

  public int getActiveOutputSlotCount() {
    int bufferCount = this.structureFormed ? this.moduleSummary.buffer() : 0;
    return Math.min(
      MAX_OUTPUT_SLOTS,
      BASE_OUTPUT_SLOTS + bufferCount * SLOTS_PER_BUFFER_MODULE
    );
  }

  public long effectiveEnergyCapacity() {
    int bufferCount = this.structureFormed ? this.moduleSummary.buffer() : 0;
    return Math.max(
      1L,
      Math.round(this.profile.baseEnergyCapacity() * (1.0D + 0.5D * bufferCount))
    );
  }

  public long effectiveMaxEnergyInput() {
    int energyPorts = this.structureFormed
      ? Math.max(1, this.moduleSummary.energyPorts())
      : 1;
    return this.profile.baseMaxEnergyInput() * energyPorts;
  }

  public int effectivePeriodTicks() {
    int speedCount = this.structureFormed ? this.moduleSummary.speed() : 0;
    double scaled = this.profile.basePeriodTicks() * Math.pow(0.85D, speedCount);
    return Math.max(
      this.profile.minPeriodTicks(),
      (int) Math.round(scaled)
    );
  }

  public long effectiveEnergyPerTick() {
    int speedCount = this.structureFormed ? this.moduleSummary.speed() : 0;
    int effCount = this.structureFormed ? this.moduleSummary.efficiency() : 0;
    boolean precision =
      this.structureFormed && this.moduleSummary.precision() > 0;
    double effMult = Math.max(0.20D, Math.pow(0.85D, effCount));
    double speedMult = Math.pow(1.25D, speedCount);
    double precisionMult = precision ? 1.5D : 1.0D;
    return Math.max(
      1L,
      Math.round(
        this.profile.baseEnergyPerTick() * effMult * speedMult * precisionMult
      )
    );
  }

  public double effectiveFortuneBonus() {
    if (!this.structureFormed || this.moduleSummary.precision() > 0) {
      return 0.0D;
    }
    return Math.min(3.0D, this.moduleSummary.fortune() * 0.25D);
  }

  public boolean isPrecisionActive() {
    return this.structureFormed && this.moduleSummary.precision() > 0;
  }

  // --- 矿池抽取与平衡过滤结算 ---

  public List<VoidMiningPool.Entry> getUnlockedPoolEntries() {
    if (this.level == null) {
      return List.of();
    }
    VoidMiningPool pool = this.level instanceof ServerLevel serverLevel
      ? VoidMiningPoolManager.getInstance().resolvePool(serverLevel)
      : VoidMiningPoolManager.getInstance().getPool(this.level.dimension());
    return pool.unlockedEntries(this.profile);
  }

  public boolean isEntryAllowed(VoidMiningPool.Entry entry) {
    boolean inSet = this.filteredItems.contains(entry.oreBlock());
    return this.filterMode == MinerFilterMode.BLACKLIST ? !inSet : inSet;
  }

  public double computePassRate() {
    List<VoidMiningPool.Entry> entries = getUnlockedPoolEntries();
    long totalWeight = 0L;
    long allowedWeight = 0L;
    for (VoidMiningPool.Entry entry : entries) {
      totalWeight += entry.weight();
      if (isEntryAllowed(entry)) {
        allowedWeight += entry.weight();
      }
    }
    return totalWeight <= 0L ? 0.0D : (double) allowedWeight / totalWeight;
  }

  private void completeMiningCycle(
    ServerLevel serverLevel,
    List<VoidMiningPool.Entry> unlocked
  ) {
    int totalWeight = 0;
    for (VoidMiningPool.Entry entry : unlocked) {
      totalWeight += entry.weight();
    }
    if (totalWeight <= 0) {
      this.progress = 0;
      this.cycleEnergySpent = 0L;
      return;
    }

    RandomSource random = serverLevel.getRandom();
    int roll = random.nextInt(totalWeight);
    VoidMiningPool.Entry picked = unlocked.getFirst();
    for (VoidMiningPool.Entry entry : unlocked) {
      roll -= entry.weight();
      if (roll < 0) {
        picked = entry;
        break;
      }
    }

    if (!isEntryAllowed(picked)) {
      // 被过滤屏蔽的矿物直接虚空湮灭，并返还本周期 30% 能量
      long refund = Math.round(
        this.cycleEnergySpent * FILTERED_ENERGY_REFUND_RATIO
      );
      if (refund > 0L) {
        this.energyStorage.setEnergyStored(
          Math.min(
            this.energyStorage.getCapacityLong(),
            this.energyStorage.getEnergyStoredLong() + refund
          )
        );
      }
      this.progress = 0;
      this.cycleEnergySpent = 0L;
      return;
    }

    ItemStack produced = rollProducedStack(picked, random);
    if (produced.isEmpty()) {
      this.progress = 0;
      this.cycleEnergySpent = 0L;
      return;
    }

    if (tryInsertOutput(produced)) {
      this.progress = 0;
      this.cycleEnergySpent = 0L;
      ejectOutputItems(serverLevel);
    } else {
      this.pendingOutput = produced;
      setStateIfChanged(VoidExtractorState.STALLED_OUTPUT);
    }
  }

  private ItemStack rollProducedStack(
    VoidMiningPool.Entry entry,
    RandomSource random
  ) {
    if (isPrecisionActive()) {
      Item oreItem = entry.resolveOreBlockItem();
      return oreItem == Items.AIR ? ItemStack.EMPTY : new ItemStack(oreItem, 1);
    }

    Item dropItem = entry.resolveNormalItem();
    if (dropItem == Items.AIR) {
      return ItemStack.EMPTY;
    }
    int baseCount = entry.minCount() == entry.maxCount()
      ? entry.minCount()
      : entry.minCount() + random.nextInt(entry.maxCount() - entry.minCount() + 1);

    double bonus = effectiveFortuneBonus();
    int extra = (int) Math.floor(bonus);
    double frac = bonus - extra;
    if (frac > 1.0E-6D && random.nextDouble() < frac) {
      extra++;
    }
    int finalCount = Math.min(dropItem.getDefaultMaxStackSize(), baseCount + extra);
    return new ItemStack(dropItem, Math.max(1, finalCount));
  }

  private boolean tryInsertOutput(ItemStack stack) {
    int activeSlots = getActiveOutputSlotCount();
    ItemStack remaining = stack.copy();
    for (int i = 0; i < activeSlots && !remaining.isEmpty(); i++) {
      remaining = this.outputBuffer.insertItem(i, remaining, true);
    }
    if (!remaining.isEmpty()) {
      return false;
    }
    remaining = stack.copy();
    for (int i = 0; i < activeSlots && !remaining.isEmpty(); i++) {
      remaining = this.outputBuffer.insertItem(i, remaining, false);
    }
    return true;
  }

  private void ejectOutputItems(ServerLevel level) {
    int activeSlots = getActiveOutputSlotCount();
    for (BlockPos portPos : this.boundItemPorts) {
      if (!level.isLoaded(portPos)) {
        continue;
      }
      for (Direction dir : Direction.values()) {
        BlockPos neighborPos = portPos.relative(dir);
        if (!level.isLoaded(neighborPos)) {
          continue;
        }
        Block neighborBlock = level.getBlockState(neighborPos).getBlock();
        if (
          neighborBlock instanceof VoidExtractorCoreBlock ||
          neighborBlock instanceof MultiblockPortBlock
        ) {
          continue;
        }
        IItemHandler target = level.getCapability(
          Capabilities.ItemHandler.BLOCK,
          neighborPos,
          dir.getOpposite()
        );
        if (target == null) {
          continue;
        }
        for (int slot = 0; slot < activeSlots; slot++) {
          ItemStack stack = this.outputBuffer.getStackInSlot(slot);
          if (stack.isEmpty()) {
            continue;
          }
          ItemStack rem = ItemHandlerHelper.insertItemStacked(
            target,
            stack.copy(),
            false
          );
          if (rem.getCount() != stack.getCount()) {
            this.outputBuffer.setStackInSlot(slot, rem);
            setChanged();
          }
        }
      }
    }
  }

  private boolean isRedstoneBlocked(ServerLevel level) {
    if (this.redstoneMode == RedstoneControlMode.IGNORE) {
      return false;
    }
    boolean powered = level.hasNeighborSignal(this.worldPosition);
    if (!powered) {
      for (BlockPos portPos : this.boundEnergyPorts) {
        if (level.isLoaded(portPos) && level.hasNeighborSignal(portPos)) {
          powered = true;
          break;
        }
      }
    }
    return this.redstoneMode == RedstoneControlMode.HIGH ? !powered : powered;
  }

  private void setStateIfChanged(VoidExtractorState next) {
    if (this.state == next) {
      return;
    }
    this.state = next;
    if (this.level != null && !this.level.isClientSide) {
      BlockState current = getBlockState();
      boolean shouldBeActive = next == VoidExtractorState.RUNNING;
      if (
        current.hasProperty(VoidExtractorCoreBlock.ACTIVE) &&
        current.getValue(VoidExtractorCoreBlock.ACTIVE) != shouldBeActive
      ) {
        this.level.setBlock(
          this.worldPosition,
          current.setValue(VoidExtractorCoreBlock.ACTIVE, shouldBeActive),
          Block.UPDATE_CLIENTS
        );
      }
      syncClientBlockUpdate();
    }
    setChanged();
  }

  private void syncClientBlockUpdate() {
    if (this.level != null && !this.level.isClientSide) {
      this.level.sendBlockUpdated(
        this.worldPosition,
        getBlockState(),
        getBlockState(),
        Block.UPDATE_CLIENTS
      );
    }
  }

  // --- 配置访问器 ---

  @Override
  public @Nullable IEnergyStorage getPortEnergyInput() {
    return this.portEnergyHandler;
  }

  @Override
  public @Nullable IItemHandler getPortItemOutput() {
    return this.portItemHandler;
  }

  public IEnergyStorage getEnergyStorageForPort() {
    return this.portEnergyHandler;
  }

  public IItemHandler getItemHandlerForPort() {
    return this.portItemHandler;
  }

  public long getEnergyStoredLong() {
    return this.energyStorage.getEnergyStoredLong();
  }

  public void setEnergyStored(long energy) {
    this.energyStorage.setEnergyStored(energy);
    setChanged();
  }

  public boolean isStructureFormed() {
    return this.structureFormed;
  }

  public boolean isBeamClear() {
    return this.beamClear;
  }

  public @Nullable BlockPos getBlockedBeamPos() {
    return this.blockedBeamPos;
  }

  public @Nullable BlockPos getFirstInvalidPos() {
    return this.firstInvalidPos;
  }

  public String getFailureReasonKey() {
    return this.failureReasonKey;
  }

  public int getMissingOrWrongCount() {
    return this.missingOrWrongCount;
  }

  public ModuleSummary getModuleSummary() {
    return this.moduleSummary;
  }

  public VoidExtractorState getExtractorState() {
    return this.state;
  }

  public boolean isRunning() {
    return this.running;
  }

  public void setRunning(boolean running) {
    if (this.running != running) {
      this.running = running;
      setChanged();
    }
  }

  public boolean isHologramEnabled() {
    return this.hologramEnabled;
  }

  public void setHologramEnabled(boolean hologramEnabled) {
    if (this.hologramEnabled != hologramEnabled) {
      this.hologramEnabled = hologramEnabled;
      syncClientBlockUpdate();
      setChanged();
    }
  }

  public RedstoneControlMode getRedstoneMode() {
    return this.redstoneMode;
  }

  public void setRedstoneMode(RedstoneControlMode mode) {
    if (mode != null && this.redstoneMode != mode) {
      this.redstoneMode = mode;
      setChanged();
    }
  }

  public MinerFilterMode getFilterMode() {
    return this.filterMode;
  }

  public void setFilterMode(MinerFilterMode mode) {
    if (mode != null && this.filterMode != mode) {
      this.filterMode = mode;
      setChanged();
    }
  }

  public Set<ResourceLocation> getFilteredItems() {
    return Collections.unmodifiableSet(this.filteredItems);
  }

  public void setFilteredItems(Set<ResourceLocation> items) {
    this.filteredItems.clear();
    if (items != null) {
      this.filteredItems.addAll(items);
    }
    setChanged();
  }

  public void toggleFilteredItem(ResourceLocation itemId) {
    if (itemId == null) {
      return;
    }
    if (!this.filteredItems.remove(itemId)) {
      this.filteredItems.add(itemId);
    }
    setChanged();
  }

  public int getProgress() {
    return this.progress;
  }

  // --- MenuProvider ---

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
    return new VoidExtractorCoreMenu(
      containerId,
      playerInventory,
      this,
      this,
      VoidExtractorCoreMenu.createInitialSync(containerId, this)
    );
  }

  // --- Client Sync & NBT ---

  @Override
  public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
    CompoundTag tag = new CompoundTag();
    tag.putString("State", this.state.name());
    tag.putBoolean("Formed", this.structureFormed);
    tag.putBoolean("BeamClear", this.beamClear);
    tag.putBoolean("Hologram", this.hologramEnabled);
    return tag;
  }

  @Override
  public void handleUpdateTag(
    CompoundTag tag,
    HolderLookup.Provider registries
  ) {
    if (tag.contains("State")) {
      try {
        this.state = VoidExtractorState.valueOf(tag.getString("State"));
      } catch (IllegalArgumentException ignored) {
        this.state = VoidExtractorState.UNFORMED;
      }
    }
    this.structureFormed = tag.getBoolean("Formed");
    this.beamClear = tag.getBoolean("BeamClear");
    this.hologramEnabled = tag.getBoolean("Hologram");
  }

  @Override
  public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
    return ClientboundBlockEntityDataPacket.create(this);
  }

  @Override
  protected void saveAdditional(
    CompoundTag tag,
    HolderLookup.Provider registries
  ) {
    super.saveAdditional(tag, registries);
    tag.putLong("Energy", this.energyStorage.getEnergyStoredLong());
    tag.put("OutputBuffer", this.outputBuffer.serializeNBT(registries));
    tag.putBoolean("Running", this.running);
    tag.putBoolean("Hologram", this.hologramEnabled);
    tag.putString("RedstoneMode", this.redstoneMode.name());
    tag.putString("FilterMode", this.filterMode.name());
    ListTag filterList = new ListTag();
    for (ResourceLocation id : this.filteredItems) {
      filterList.add(StringTag.valueOf(id.toString()));
    }
    tag.put("FilteredItems", filterList);
    tag.putInt("Progress", this.progress);
    tag.putLong("CycleEnergySpent", this.cycleEnergySpent);
    if (!this.pendingOutput.isEmpty()) {
      tag.put("PendingOutput", this.pendingOutput.save(registries));
    }
  }

  @Override
  protected void loadAdditional(
    CompoundTag tag,
    HolderLookup.Provider registries
  ) {
    super.loadAdditional(tag, registries);
    if (tag.contains("OutputBuffer", Tag.TAG_COMPOUND)) {
      this.outputBuffer.deserializeNBT(
        registries,
        tag.getCompound("OutputBuffer")
      );
      if (this.outputBuffer.getSlots() != MAX_OUTPUT_SLOTS) {
        ItemStackHandler resized = new ItemStackHandler(MAX_OUTPUT_SLOTS);
        int limit = Math.min(MAX_OUTPUT_SLOTS, this.outputBuffer.getSlots());
        for (int i = 0; i < limit; i++) {
          resized.setStackInSlot(i, this.outputBuffer.getStackInSlot(i));
        }
        this.outputBuffer.setSize(MAX_OUTPUT_SLOTS);
        for (int i = 0; i < MAX_OUTPUT_SLOTS; i++) {
          this.outputBuffer.setStackInSlot(i, resized.getStackInSlot(i));
        }
      }
    }
    // 加载阶段先按最大可能容量接住能量，成型复检后再按实际缓冲模块数收紧
    this.energyStorage.setCapacity(
      Math.round(
        this.profile.baseEnergyCapacity() * (1.0D + 0.5D * MAX_BUFFER_MODULES)
      )
    );
    this.energyStorage.setEnergyStored(tag.getLong("Energy"));
    this.running = !tag.contains("Running") || tag.getBoolean("Running");
    this.hologramEnabled = tag.getBoolean("Hologram");
    if (tag.contains("RedstoneMode")) {
      try {
        this.redstoneMode = RedstoneControlMode.valueOf(
          tag.getString("RedstoneMode")
        );
      } catch (IllegalArgumentException ignored) {
        this.redstoneMode = RedstoneControlMode.IGNORE;
      }
    }
    if (tag.contains("FilterMode")) {
      try {
        this.filterMode = MinerFilterMode.valueOf(tag.getString("FilterMode"));
      } catch (IllegalArgumentException ignored) {
        this.filterMode = MinerFilterMode.BLACKLIST;
      }
    }
    this.filteredItems.clear();
    if (tag.contains("FilteredItems", Tag.TAG_LIST)) {
      ListTag list = tag.getList("FilteredItems", Tag.TAG_STRING);
      for (int i = 0; i < list.size(); i++) {
        ResourceLocation parsed = ResourceLocation.tryParse(list.getString(i));
        if (parsed != null) {
          this.filteredItems.add(parsed);
        }
      }
    }
    this.progress = tag.getInt("Progress");
    this.cycleEnergySpent = tag.getLong("CycleEnergySpent");
    this.pendingOutput = tag.contains("PendingOutput", Tag.TAG_COMPOUND)
      ? ItemStack.parseOptional(registries, tag.getCompound("PendingOutput"))
      : ItemStack.EMPTY;
    this.structureDirty = true;
  }

  // --- Container 接口（用于 GUI 27 格输出槽查看与取出） ---

  @Override
  public int getContainerSize() {
    return MAX_OUTPUT_SLOTS;
  }

  @Override
  public boolean isEmpty() {
    for (int i = 0; i < MAX_OUTPUT_SLOTS; i++) {
      if (!this.outputBuffer.getStackInSlot(i).isEmpty()) {
        return false;
      }
    }
    return true;
  }

  @Override
  public ItemStack getItem(int slot) {
    return this.outputBuffer.getStackInSlot(slot);
  }

  @Override
  public ItemStack removeItem(int slot, int amount) {
    return this.outputBuffer.extractItem(slot, amount, false);
  }

  @Override
  public ItemStack removeItemNoUpdate(int slot) {
    ItemStack stack = this.outputBuffer.getStackInSlot(slot);
    if (stack.isEmpty()) {
      return ItemStack.EMPTY;
    }
    this.outputBuffer.setStackInSlot(slot, ItemStack.EMPTY);
    return stack;
  }

  @Override
  public void setItem(int slot, ItemStack stack) {
    this.outputBuffer.setStackInSlot(slot, stack);
  }

  @Override
  public boolean canPlaceItem(int slot, ItemStack stack) {
    return false;
  }

  @Override
  public boolean stillValid(Player player) {
    return Container.stillValidBlockEntity(this, player);
  }

  @Override
  public void clearContent() {
    for (int i = 0; i < MAX_OUTPUT_SLOTS; i++) {
      this.outputBuffer.setStackInSlot(i, ItemStack.EMPTY);
    }
  }

  private record ReceiveOnlyEnergyView(ModEnergyStorage delegate)
    implements IEnergyStorage
  {
    @Override
    public int receiveEnergy(int toReceive, boolean simulate) {
      return this.delegate.receiveEnergy(toReceive, simulate);
    }

    @Override
    public int extractEnergy(int toExtract, boolean simulate) {
      return 0;
    }

    @Override
    public int getEnergyStored() {
      return this.delegate.getEnergyStored();
    }

    @Override
    public int getMaxEnergyStored() {
      return this.delegate.getMaxEnergyStored();
    }

    @Override
    public boolean canExtract() {
      return false;
    }

    @Override
    public boolean canReceive() {
      return this.delegate.canReceive();
    }
  }

  private final class ExtractOnlyOutputView implements IItemHandler {

    @Override
    public int getSlots() {
      return VoidExtractorCoreBlockEntity.this.getActiveOutputSlotCount();
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
      if (slot < 0 || slot >= getSlots()) {
        return ItemStack.EMPTY;
      }
      return VoidExtractorCoreBlockEntity.this.outputBuffer.getStackInSlot(slot);
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
      return stack;
    }

    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
      if (slot < 0 || slot >= getSlots()) {
        return ItemStack.EMPTY;
      }
      return VoidExtractorCoreBlockEntity.this.outputBuffer.extractItem(
        slot,
        amount,
        simulate
      );
    }

    @Override
    public int getSlotLimit(int slot) {
      if (slot < 0 || slot >= getSlots()) {
        return 0;
      }
      return VoidExtractorCoreBlockEntity.this.outputBuffer.getSlotLimit(slot);
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
      return false;
    }
  }
}
