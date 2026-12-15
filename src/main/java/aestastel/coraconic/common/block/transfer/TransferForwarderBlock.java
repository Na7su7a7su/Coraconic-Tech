/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.block.transfer;

import aestastel.coraconic.common.blockentity.transfer.TransferForwarderBlockEntity;
import aestastel.coraconic.common.item.TransferLinkerItem;
import aestastel.coraconic.common.menu.TransferForwarderMenu;
import aestastel.coraconic.common.transfer.TransferNodeProfile;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 远程转发子方块：居中双环谐振塔，用于同纬度或跨纬度无上限频道中继。
 *
 * <p>Transfer Forwarder block: centered dual-ring dimensional pylon enabling
 * unlimited-range channel forwarding across loaded chunks.
 */
public class TransferForwarderBlock extends AbstractTransferNodeBlock {

  private static final VoxelShape SHAPE = Shapes.or(
    Block.box(3.0D, 0.0D, 3.0D, 13.0D, 3.0D, 13.0D),
    Block.box(6.0D, 3.0D, 6.0D, 10.0D, 14.0D, 10.0D),
    Block.box(4.0D, 5.0D, 4.0D, 12.0D, 7.0D, 12.0D),
    Block.box(4.0D, 10.0D, 4.0D, 12.0D, 12.0D, 12.0D)
  );

  public TransferForwarderBlock(
    Properties properties,
    Supplier<BlockEntityType<?>> typeSupplier,
    TransferNodeProfile profile
  ) {
    super(properties, typeSupplier, profile);
  }

  @Override
  protected VoxelShape getShape(
    BlockState state,
    BlockGetter level,
    BlockPos pos,
    CollisionContext context
  ) {
    return SHAPE;
  }

  @Override
  public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
    return new TransferForwarderBlockEntity(
      getBlockEntityType(),
      pos,
      state,
      transferProfile()
    );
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
    if (TransferLinkerItem.isHoldingLinker(player)) {
      return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
    }
    return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
  }

  @Override
  protected InteractionResult useWithoutItem(
    BlockState state,
    Level level,
    BlockPos pos,
    Player player,
    BlockHitResult hitResult
  ) {
    if (TransferLinkerItem.isHoldingLinker(player)) {
      return InteractionResult.PASS;
    }
    if (level.isClientSide) {
      return InteractionResult.SUCCESS;
    }
    if (
      player instanceof ServerPlayer serverPlayer &&
      level.getBlockEntity(pos) instanceof TransferForwarderBlockEntity forwarder
    ) {
      serverPlayer.openMenu(forwarder, buf ->
        TransferForwarderMenu.writeOpenData(buf, forwarder, serverPlayer)
      );
    }
    return InteractionResult.CONSUME;
  }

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
        "tooltip.coraconic.transfer_forwarder.note"
      ).withStyle(ChatFormatting.WHITE)
    );
  }
}
