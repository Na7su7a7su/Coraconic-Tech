/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.block;

import aestastel.coraconic.CoraconicTech;
import aestastel.coraconic.common.blockentity.CabinetItemStorageUnitBlockEntity;
import aestastel.coraconic.common.item.ConfiguranceHandleItem;
import aestastel.coraconic.common.machine.MachineTier;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import org.jetbrains.annotations.Nullable;

/**
 * 物品箱柜式存储单元方块：
 * <ul>
 *   <li>四阶基础容量：4,096 / 16,384 / 65,536 / 262,144</li>
 *   <li>带水平正面朝向（{@link #FACING}），正面由渲染器显示所存物品与数量</li>
 *   <li>正面抽屉式快速存取：非潜行右键存入当前手持（10 tick 内双击存入背包全部同类），左键正面取出一组（潜行取 1 个）</li>
 *   <li>潜行右键正面或右键其余五面直接打开 GUI</li>
 *   <li>破坏、创造模式破坏与中键选取完整保留存货、锁定、溢出销毁、相对面配置与扩容插件</li>
 * </ul>
 */
@EventBusSubscriber(modid = CoraconicTech.MODID)
public class CabinetItemStorageUnitBlock extends Block implements EntityBlock {

  public static final int CAPACITY_PRIMITIVE = 4_096;
  public static final int CAPACITY_ENHANCED = 16_384;
  public static final int CAPACITY_ASCENDANT = 65_536;
  public static final int CAPACITY_SUPERIOR = 262_144;
  public static final int CAPACITY_CREATIVE = Integer.MAX_VALUE;

  public static final DirectionProperty FACING = BlockStateProperties.FACING;

  private final Supplier<BlockEntityType<CabinetItemStorageUnitBlockEntity>>
    blockEntityType;
  private final MachineTier tier;
  private final int baseCapacity;
  private final boolean creative;

  public CabinetItemStorageUnitBlock(
    Properties properties,
    Supplier<BlockEntityType<CabinetItemStorageUnitBlockEntity>> blockEntityType,
    MachineTier tier,
    int baseCapacity
  ) {
    this(properties, blockEntityType, tier, baseCapacity, false);
  }

  public CabinetItemStorageUnitBlock(
    Properties properties,
    Supplier<BlockEntityType<CabinetItemStorageUnitBlockEntity>> blockEntityType,
    MachineTier tier,
    int baseCapacity,
    boolean creative
  ) {
    super(properties);
    this.blockEntityType = blockEntityType;
    this.tier = tier;
    this.baseCapacity = baseCapacity;
    this.creative = creative;
    this.registerDefaultState(
      this.stateDefinition.any().setValue(FACING, Direction.NORTH)
    );
  }

  public MachineTier getTier() {
    return this.tier;
  }

  public int getBaseCapacity() {
    return this.baseCapacity;
  }

  public boolean isCreative() {
    return this.creative;
  }

  public BlockEntityType<CabinetItemStorageUnitBlockEntity> getBlockEntityType() {
    return this.blockEntityType.get();
  }

  @Override
  protected void createBlockStateDefinition(
    StateDefinition.Builder<Block, BlockState> builder
  ) {
    builder.add(FACING);
  }

  @Override
  public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
    return defaultBlockState().setValue(
      FACING,
      context.getNearestLookingDirection().getOpposite()
    );
  }

  @Override
  protected BlockState rotate(BlockState state, Rotation rotation) {
    return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
  }

  @Override
  protected BlockState mirror(BlockState state, Mirror mirror) {
    return state.rotate(mirror.getRotation(state.getValue(FACING)));
  }

  @Override
  public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
    return new CabinetItemStorageUnitBlockEntity(
      this.blockEntityType.get(),
      pos,
      state,
      this.tier,
      this.baseCapacity,
      this.creative
    );
  }

  @Override
  @SuppressWarnings("unchecked")
  public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(
    Level level,
    BlockState state,
    BlockEntityType<T> type
  ) {
    if (level.isClientSide || type != this.blockEntityType.get()) {
      return null;
    }
    return (lvl, pos, st, be) ->
      ((CabinetItemStorageUnitBlockEntity) be).tickServer();
  }

  @Override
  protected ItemInteractionResult useItemOn(
    ItemStack stack,
    BlockState state,
    Level level,
    BlockPos pos,
    Player player,
    InteractionHand hand,
    BlockHitResult hitResult
  ) {
    if (stack.getItem() instanceof ConfiguranceHandleItem) {
      return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }
    boolean onFront = hitResult.getDirection() == state.getValue(FACING);
    if (onFront && !player.isShiftKeyDown()) {
      if (level.isClientSide) {
        return ItemInteractionResult.SUCCESS;
      }
      if (
        player instanceof ServerPlayer serverPlayer &&
        level.getBlockEntity(pos) instanceof
          CabinetItemStorageUnitBlockEntity be
      ) {
        be.interactFrontRightClick(serverPlayer, hand);
      }
      return ItemInteractionResult.CONSUME;
    }
    return openCabinetGui(level, pos, player)
      ? ItemInteractionResult.sidedSuccess(level.isClientSide)
      : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
  }

  @Override
  protected InteractionResult useWithoutItem(
    BlockState state,
    Level level,
    BlockPos pos,
    Player player,
    BlockHitResult hitResult
  ) {
    boolean onFront = hitResult.getDirection() == state.getValue(FACING);
    if (onFront && !player.isShiftKeyDown()) {
      if (level.isClientSide) {
        return InteractionResult.SUCCESS;
      }
      if (
        player instanceof ServerPlayer serverPlayer &&
        level.getBlockEntity(pos) instanceof
          CabinetItemStorageUnitBlockEntity be
      ) {
        // 空手双击正面可存入背包全部同类物品
        be.interactFrontRightClick(serverPlayer, InteractionHand.MAIN_HAND);
      }
      return InteractionResult.CONSUME;
    }
    return openCabinetGui(level, pos, player)
      ? InteractionResult.sidedSuccess(level.isClientSide)
      : InteractionResult.PASS;
  }

  private static boolean openCabinetGui(
    Level level,
    BlockPos pos,
    Player player
  ) {
    if (level.isClientSide) {
      return true;
    }
    if (
      level.getBlockEntity(pos) instanceof CabinetItemStorageUnitBlockEntity be
    ) {
      player.openMenu(be, buf -> buf.writeBlockPos(pos));
      return true;
    }
    return false;
  }

  /**
   * 拦截左键点击箱柜正面的破坏动作：若箱柜非空且未手持配置手柄，则改为抽屉式快速取出
   * （普通取 1 整组 / 潜行取 1 个）而不破坏方块；空柜或挖掘其余五面时正常破坏。
   */
  @SubscribeEvent
  public static void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
    if (event.getAction() != PlayerInteractEvent.LeftClickBlock.Action.START) {
      return;
    }
    Level level = event.getLevel();
    BlockPos pos = event.getPos();
    BlockState state = level.getBlockState(pos);
    if (!(state.getBlock() instanceof CabinetItemStorageUnitBlock)) {
      return;
    }
    Direction face = event.getFace();
    if (face == null || face != state.getValue(FACING)) {
      return;
    }
    Player player = event.getEntity();
    if (player.getMainHandItem().getItem() instanceof ConfiguranceHandleItem) {
      return;
    }
    if (
      !(level.getBlockEntity(pos) instanceof
          CabinetItemStorageUnitBlockEntity be) ||
      be.getStoredCount() <= 0
    ) {
      return;
    }
    event.setCanceled(true);
    if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
      be.interactFrontLeftClick(serverPlayer);
    }
  }

  @Override
  public BlockState playerWillDestroy(
    Level level,
    BlockPos pos,
    BlockState state,
    Player player
  ) {
    if (
      !level.isClientSide &&
      player.isCreative() &&
      level.getBlockEntity(pos) instanceof
        CabinetItemStorageUnitBlockEntity be &&
      be.hasPersistentData()
    ) {
      ItemStack stack = new ItemStack(this);
      be.saveToItem(stack, level.registryAccess());
      ItemEntity entity = new ItemEntity(
        level,
        pos.getX() + 0.5,
        pos.getY() + 0.5,
        pos.getZ() + 0.5,
        stack
      );
      entity.setDefaultPickUpDelay();
      level.addFreshEntity(entity);
    }
    return super.playerWillDestroy(level, pos, state, player);
  }

  @Override
  public ItemStack getCloneItemStack(
    BlockState state,
    HitResult target,
    LevelReader level,
    BlockPos pos,
    Player player
  ) {
    ItemStack stack = new ItemStack(this);
    if (
      level.getBlockEntity(pos) instanceof CabinetItemStorageUnitBlockEntity be
    ) {
      be.saveToItem(stack, level.registryAccess());
    }
    return stack;
  }

  @Override
  protected boolean hasAnalogOutputSignal(BlockState state) {
    return true;
  }

  @Override
  protected int getAnalogOutputSignal(
    BlockState state,
    Level level,
    BlockPos pos
  ) {
    if (
      !(level.getBlockEntity(pos) instanceof
          CabinetItemStorageUnitBlockEntity be)
    ) {
      return 0;
    }
    if (be.isCreative()) {
      return be.isEmptyStorage() ? 0 : 15;
    }
    int count = be.getStoredCount();
    int max = be.getMaxCapacity();
    if (count <= 0 || max <= 0) {
      return 0;
    }
    return 1 + (int) (((long) count * 14L) / max);
  }

  @Override
  protected int getLightBlock(
    BlockState state,
    BlockGetter level,
    BlockPos pos
  ) {
    return 0;
  }

  @Override
  protected boolean propagatesSkylightDown(
    BlockState state,
    BlockGetter level,
    BlockPos pos
  ) {
    return true;
  }

  @Override
  protected float getShadeBrightness(
    BlockState state,
    BlockGetter level,
    BlockPos pos
  ) {
    return 1.0F;
  }
}
