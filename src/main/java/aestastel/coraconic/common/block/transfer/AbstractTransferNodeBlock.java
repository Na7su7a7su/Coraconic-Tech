/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.block.transfer;

import aestastel.coraconic.common.blockentity.transfer.AbstractTransferNodeBlockEntity;
import aestastel.coraconic.common.machine.MachineTier;
import aestastel.coraconic.common.transfer.TransferNetworkManager;
import aestastel.coraconic.common.transfer.TransferNodeProfile;
import aestastel.coraconic.common.transfer.TransferNodeRole;
import aestastel.coraconic.common.transfer.TransferType;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 转运传递系统四类非完整节点方块的公共基类。
 *
 * <p>持有 {@link TransferNodeProfile} 与对应的 {@link BlockEntityType} 提供器，
 * 统一提供精细化碰撞/轮廓箱及基础参数提示。
 *
 * <p>Shared base block for all four non-full transfer relay node blocks,
 * providing fixed {@link TransferNodeProfile}, block-entity binding, and
 * common tooltips.
 */
public abstract class AbstractTransferNodeBlock
  extends Block
  implements EntityBlock
{

  private final Supplier<BlockEntityType<?>> typeSupplier;
  private final TransferNodeProfile profile;

  protected AbstractTransferNodeBlock(
    Properties properties,
    Supplier<BlockEntityType<?>> typeSupplier,
    TransferNodeProfile profile
  ) {
    super(properties);
    this.typeSupplier = typeSupplier;
    this.profile = profile;
  }

  public BlockEntityType<?> getBlockEntityType() {
    return this.typeSupplier.get();
  }

  public TransferNodeProfile transferProfile() {
    return this.profile;
  }

  public TransferType transferType() {
    return this.profile.type();
  }

  public TransferNodeRole role() {
    return this.profile.role();
  }

  public MachineTier tier() {
    return this.profile.tier();
  }

  @Override
  protected void onRemove(
    BlockState state,
    Level level,
    BlockPos pos,
    BlockState newState,
    boolean movedByPiston
  ) {
    if (!state.is(newState.getBlock()) && !level.isClientSide) {
      if (
        level.getBlockEntity(pos) instanceof
          AbstractTransferNodeBlockEntity nodeEntity
      ) {
        nodeEntity.unlinkAllNodes();
        TransferNetworkManager.bumpTopologyVersion();
      }
    }
    super.onRemove(state, level, pos, newState, movedByPiston);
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
        AbstractTransferNodeBlockEntity nodeEntity &&
      nodeEntity.hasNonDefaultDropData()
    ) {
      nodeEntity.unlinkAllNodes();
      ItemStack stack = new ItemStack(this);
      nodeEntity.saveToItem(stack, level.registryAccess());
      ItemEntity entity = new ItemEntity(
        level,
        pos.getX() + 0.5D,
        pos.getY() + 0.5D,
        pos.getZ() + 0.5D,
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
      level.getBlockEntity(pos) instanceof
        AbstractTransferNodeBlockEntity nodeEntity &&
      nodeEntity.hasNonDefaultDropData()
    ) {
      nodeEntity.saveToItem(stack, level.registryAccess());
    }
    return stack;
  }

  @Override
  protected abstract VoxelShape getShape(
    BlockState state,
    BlockGetter level,
    BlockPos pos,
    CollisionContext context
  );

  @Override
  public void appendHoverText(
    ItemStack stack,
    Item.TooltipContext context,
    List<Component> tooltip,
    TooltipFlag flag
  ) {
    super.appendHoverText(stack, context, tooltip, flag);
    tooltip.add(
      Component.translatable(
        "tooltip.coraconic.transfer.range",
        this.profile.range()
      ).withStyle(ChatFormatting.WHITE)
    );
    tooltip.add(
      Component.translatable(
        "tooltip.coraconic.transfer.max_links",
        this.profile.maxLinks()
      ).withStyle(ChatFormatting.WHITE)
    );
    switch (this.profile.type()) {
      case ENERGY -> tooltip.add(
        Component.translatable(
          "tooltip.coraconic.transfer.rate.energy",
          this.profile.transferRate()
        ).withStyle(ChatFormatting.WHITE)
      );
      case FLUID -> tooltip.add(
        Component.translatable(
          "tooltip.coraconic.transfer.rate.fluid",
          this.profile.transferRate()
        ).withStyle(ChatFormatting.WHITE)
      );
      case ITEM -> tooltip.add(
        Component.translatable(
          "tooltip.coraconic.transfer.rate.item",
          this.profile.transferRate() * (20L / this.profile.tickInterval())
        ).withStyle(ChatFormatting.WHITE)
      );
    }
    if (this.profile.role() == TransferNodeRole.TERMINAL) {
      switch (this.profile.type()) {
        case ENERGY -> tooltip.add(
          Component.translatable(
            "tooltip.coraconic.transfer.capacity.energy",
            this.profile.bufferCapacity()
          ).withStyle(ChatFormatting.WHITE)
        );
        case FLUID -> tooltip.add(
          Component.translatable(
            "tooltip.coraconic.transfer.capacity.fluid",
            this.profile.bufferCapacity()
          ).withStyle(ChatFormatting.WHITE)
        );
        case ITEM -> tooltip.add(
          Component.translatable(
            "tooltip.coraconic.transfer.capacity.item",
            this.profile.itemSlots()
          ).withStyle(ChatFormatting.WHITE)
        );
      }
    }
  }
}
