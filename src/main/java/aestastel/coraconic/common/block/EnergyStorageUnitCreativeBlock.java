/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.block;

import aestastel.coraconic.common.blockentity.EnergyStorageUnitCreativeBlockEntity;
import aestastel.coraconic.common.blockentity.ModBlockEntityType;
import aestastel.coraconic.common.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import org.jetbrains.annotations.Nullable;

/**
 * 能量存储单元 创造方块：提供空（{@code full=false}）与满（{@code full=true}）两种状态。
 *
 * <p>空状态无限接收并销毁能量（自身电量恒为 0）；满状态无限输出能量（自身电量恒为
 * {@link Integer#MAX_VALUE}）。不设朝向属性，支持六相对面配置、主动推拉与充/放电槽位。
 *
 * <p>Energy Storage Unit Creative block with {@code full=false} (infinite sink)
 * and {@code full=true} (infinite source) states. Supports per-face
 * configuration, active transfer, and charge/discharge slots without facing.
 */
public class EnergyStorageUnitCreativeBlock
  extends Block
  implements EntityBlock
{

  public static final BooleanProperty FULL = BooleanProperty.create("full");

  public EnergyStorageUnitCreativeBlock(Properties properties) {
    super(properties);
    registerDefaultState(this.stateDefinition.any().setValue(FULL, false));
  }

  @Override
  protected void createBlockStateDefinition(
    StateDefinition.Builder<Block, BlockState> builder
  ) {
    builder.add(FULL);
  }

  @Nullable
  @Override
  public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
    return new EnergyStorageUnitCreativeBlockEntity(
      ModBlockEntityType.ENERGY_STORAGE_UNIT_CREATIVE_ENTITY.get(),
      pos,
      state
    );
  }

  @Nullable
  @Override
  public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
    Level level,
    BlockState state,
    BlockEntityType<T> type
  ) {
    if (level.isClientSide) {
      return null;
    }
    return (tickLevel, pos, tickState, blockEntity) -> {
      if (
        blockEntity instanceof EnergyStorageUnitCreativeBlockEntity creativeUnit
      ) {
        creativeUnit.tick();
      }
    };
  }

  @Override
  protected InteractionResult useWithoutItem(
    BlockState state,
    Level level,
    BlockPos pos,
    Player player,
    BlockHitResult hitResult
  ) {
    if (level.isClientSide) {
      return InteractionResult.SUCCESS;
    }
    if (
      level.getBlockEntity(pos) instanceof
        EnergyStorageUnitCreativeBlockEntity blockEntity
    ) {
      player.openMenu(blockEntity, buffer -> {
        buffer.writeBlockPos(pos);
        buffer.writeLong(blockEntity.getCapacityLong());
      });
    }
    return InteractionResult.CONSUME;
  }

  /**
   * 创造模式破坏时直接生成对应空/满状态的掉落物并写入 {@code energy} 等 NBT。
   *
   * <p>Spawns the matching empty/full item with {@code block_entity_data} when
   * broken in creative mode.
   */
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
        EnergyStorageUnitCreativeBlockEntity blockEntity
    ) {
      ItemStack stack = createStackForState(state);
      blockEntity.saveToItem(stack, level.registryAccess());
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
    ItemStack stack = createStackForState(state);
    if (
      level.getBlockEntity(pos) instanceof
        EnergyStorageUnitCreativeBlockEntity blockEntity
    ) {
      blockEntity.saveToItem(stack, level.registryAccess());
    }
    return stack;
  }

  private static ItemStack createStackForState(BlockState state) {
    return new ItemStack(
      state.getValue(FULL)
        ? ModItems.ENERGY_STORAGE_UNIT_CREATIVE_FULL.get()
        : ModItems.ENERGY_STORAGE_UNIT_CREATIVE_EMPTY.get()
    );
  }
}
