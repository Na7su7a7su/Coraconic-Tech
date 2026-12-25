/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.item;

import aestastel.coraconic.common.block.transfer.TransferTerminalBlock;
import aestastel.coraconic.common.blockentity.transfer.AbstractTransferNodeBlockEntity;
import aestastel.coraconic.common.blockentity.transfer.TransferEmitterBlockEntity;
import aestastel.coraconic.common.blockentity.transfer.TransferForwarderBlockEntity;
import aestastel.coraconic.common.blockentity.transfer.TransferTerminalBlockEntity;
import aestastel.coraconic.common.transfer.TransferChannelKey;
import aestastel.coraconic.common.transfer.TransferLinkResult;
import aestastel.coraconic.common.transfer.TransferLinkService;
import aestastel.coraconic.common.transfer.TransferLinkerSelection;
import aestastel.coraconic.common.transfer.TransferNodeRef;
import aestastel.coraconic.common.transfer.TransferNodeRole;
import aestastel.coraconic.common.transfer.TransferTerminalMode;
import aestastel.coraconic.common.transfer.TransferTerminalPart;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * 转运连接器：用于转运传递系统节点之间的无线配对、解绑与发信子目标面绑定。
 *
 * <p>Transfer Linker tool for pairing, unlinking, inspecting transfer nodes,
 * and binding wireless emitter target capability faces.
 */
public class TransferLinkerItem extends Item {

  public TransferLinkerItem(Properties properties) {
    super(properties);
  }

  public static boolean isHoldingLinker(Player player) {
    return (
      player.getMainHandItem().getItem() instanceof TransferLinkerItem ||
      player.getOffhandItem().getItem() instanceof TransferLinkerItem
    );
  }

  @Override
  public InteractionResult onItemUseFirst(
    ItemStack stack,
    UseOnContext context
  ) {
    return interactWithBlock(context);
  }

  @Override
  public InteractionResult useOn(UseOnContext context) {
    return interactWithBlock(context);
  }

  private InteractionResult interactWithBlock(UseOnContext context) {
    Player player = context.getPlayer();
    if (player == null) {
      return InteractionResult.PASS;
    }

    Level level = context.getLevel();
    BlockPos pos = context.getClickedPos();
    ItemStack stack = context.getItemInHand();
    BlockEntity blockEntity = level.getBlockEntity(pos);

    if (blockEntity instanceof AbstractTransferNodeBlockEntity clickedNode) {
      if (level.isClientSide) {
        return InteractionResult.SUCCESS;
      }
      TransferNodeRef clickedRef = resolveClickedRef(
        clickedNode,
        pos,
        context.getClickLocation()
      );
      if (clickedRef == null) {
        return InteractionResult.PASS;
      }
      if (player.isShiftKeyDown()) {
        return handleShiftInspectNode(player, level, pos, clickedRef);
      }
      return handleNodeSelectionOrLink(player, level, pos, stack, clickedRef);
    }

    TransferLinkerSelection selection = stack.get(
      ModDataComponents.TRANSFER_LINKER_SELECTION.get()
    );
    if (player.isShiftKeyDown() && selection != null) {
      if (!level.isClientSide) {
        stack.remove(ModDataComponents.TRANSFER_LINKER_SELECTION.get());
        player.displayClientMessage(
          Component.translatable(
            "message.coraconic.transfer_linker.cleared"
          ).withStyle(ChatFormatting.YELLOW),
          true
        );
      }
      return InteractionResult.sidedSuccess(level.isClientSide);
    }
    if (
      selection == null ||
      selection.role() != TransferNodeRole.EMITTER ||
      player.isShiftKeyDown()
    ) {
      return InteractionResult.PASS;
    }

    if (level.isClientSide) {
      return InteractionResult.SUCCESS;
    }

    if (selection.pos().dimension() != level.dimension()) {
      sendActionFeedback(
        player,
        Component.translatable(
          TransferLinkResult.DIMENSION_MISMATCH.messageKey()
        ).withStyle(ChatFormatting.RED),
        level,
        pos,
        false
      );
      return InteractionResult.CONSUME;
    }

    BlockPos emitterPos = selection.pos().pos();
    if (
      !level.isLoaded(emitterPos) ||
      !(level.getBlockEntity(emitterPos) instanceof
        TransferEmitterBlockEntity emitter)
    ) {
      stack.remove(ModDataComponents.TRANSFER_LINKER_SELECTION.get());
      sendActionFeedback(
        player,
        Component.translatable(
          TransferLinkResult.SOURCE_MISSING.messageKey()
        ).withStyle(ChatFormatting.RED),
        level,
        pos,
        false
      );
      return InteractionResult.CONSUME;
    }

    TransferLinkResult result = TransferLinkService.toggleEmitterTarget(
      emitter,
      pos,
      context.getClickedFace()
    );
    if (result.isSuccess()) {
      sendActionFeedback(
        player,
        Component.translatable(result.messageKey()).withStyle(
          ChatFormatting.GREEN
        ),
        level,
        pos,
        true
      );
    } else {
      sendActionFeedback(
        player,
        Component.translatable(result.messageKey()).withStyle(
          ChatFormatting.RED
        ),
        level,
        pos,
        false
      );
    }
    return InteractionResult.CONSUME;
  }

  private static TransferNodeRef resolveClickedRef(
    AbstractTransferNodeBlockEntity node,
    BlockPos pos,
    net.minecraft.world.phys.Vec3 clickLocation
  ) {
    if (node instanceof TransferTerminalBlockEntity terminal) {
      Direction hitFace = TransferTerminalBlock.resolveHitFace(
        terminal,
        pos,
        clickLocation
      );
      TransferTerminalPart part = terminal.getTerminal(hitFace);
      if (part == null) {
        part = terminal.getPrimaryTerminal();
      }
      return part != null ? TransferNodeRef.of(part) : null;
    }
    return TransferNodeRef.of(node);
  }

  private InteractionResult handleShiftInspectNode(
    Player player,
    Level level,
    BlockPos pos,
    TransferNodeRef ref
  ) {
    ref.pruneStaleLoadedLinks();
    TransferTerminalPart part = ref.terminalPart();
    AbstractTransferNodeBlockEntity node = ref.blockEntity();
    if (part != null) {
      TransferTerminalMode next = part.getMode().next();
      part.setMode(next);
      player.displayClientMessage(
        Component.translatable(
          "message.coraconic.transfer_linker.terminal_mode",
          Component.translatable(next.translationKey())
        ).withStyle(ChatFormatting.AQUA),
        true
      );
    } else if (node instanceof TransferEmitterBlockEntity emitter) {
      player.displayClientMessage(
        Component.translatable(
          "message.coraconic.transfer_linker.emitter_status",
          emitter.getLinkedNodeCount(),
          emitter.getProfile().maxLinks(),
          emitter.getTargetFaceCount(),
          emitter.getProfile().maxTargetFaces()
        ).withStyle(ChatFormatting.AQUA),
        true
      );
    } else if (node instanceof TransferForwarderBlockEntity forwarder) {
      TransferChannelKey channel = forwarder.getChannelKey();
      Component channelText;
      if (channel == null) {
        channelText = Component.translatable(
          "gui.coraconic.transfer_forwarder.unbound"
        );
      } else if (!channel.isVisibleTo(player.getUUID())) {
        channelText = Component.translatable(
          "gui.coraconic.transfer_forwarder.other_private"
        );
      } else {
        channelText = Component.literal(channel.name()).append(" [").append(
          Component.translatable(channel.scope().translationKey())
        ).append("]");
      }
      player.displayClientMessage(
        Component.translatable(
          "message.coraconic.transfer_linker.forwarder_status",
          forwarder.getLinkedNodeCount(),
          forwarder.getProfile().maxLinks(),
          channelText
        ).withStyle(ChatFormatting.AQUA),
        true
      );
    } else {
      player.displayClientMessage(
        Component.translatable(
          "message.coraconic.transfer_linker.node_status",
          node.getLinkedNodeCount(),
          node.getProfile().maxLinks()
        ).withStyle(ChatFormatting.AQUA),
        true
      );
    }
    level.playSound(
      null,
      pos,
      SoundEvents.LEVER_CLICK,
      SoundSource.BLOCKS,
      0.4F,
      1.0F
    );
    return InteractionResult.CONSUME;
  }

  private InteractionResult handleNodeSelectionOrLink(
    Player player,
    Level level,
    BlockPos pos,
    ItemStack stack,
    TransferNodeRef clickedRef
  ) {
    TransferLinkerSelection selection = stack.get(
      ModDataComponents.TRANSFER_LINKER_SELECTION.get()
    );
    if (selection == null) {
      selectNode(player, level, pos, stack, clickedRef);
      return InteractionResult.CONSUME;
    }

    if (selection.pos().dimension() != level.dimension()) {
      sendActionFeedback(
        player,
        Component.translatable(
          TransferLinkResult.DIMENSION_MISMATCH.messageKey()
        ).withStyle(ChatFormatting.RED),
        level,
        pos,
        false
      );
      return InteractionResult.CONSUME;
    }

    ServerLevel serverLevel = level instanceof ServerLevel sl ? sl : null;
    TransferNodeRef sourceRef = serverLevel != null
      ? TransferNodeRef.resolve(serverLevel, selection.endpoint())
      : null;
    if (sourceRef == null) {
      stack.remove(ModDataComponents.TRANSFER_LINKER_SELECTION.get());
      sendActionFeedback(
        player,
        Component.translatable(
          TransferLinkResult.SOURCE_MISSING.messageKey()
        ).withStyle(ChatFormatting.RED),
        level,
        pos,
        false
      );
      return InteractionResult.CONSUME;
    }

    TransferLinkResult result = TransferLinkService.toggleNodeLink(
      sourceRef,
      clickedRef
    );
    if (result.isSuccess()) {
      sendActionFeedback(
        player,
        Component.translatable(result.messageKey()).withStyle(
          result == TransferLinkResult.UNLINKED
            ? ChatFormatting.YELLOW
            : ChatFormatting.GREEN
        ),
        level,
        pos,
        true
      );
    } else {
      sendActionFeedback(
        player,
        Component.translatable(result.messageKey()).withStyle(
          ChatFormatting.RED
        ),
        level,
        pos,
        false
      );
    }
    return InteractionResult.CONSUME;
  }

  private static void selectNode(
    Player player,
    Level level,
    BlockPos pos,
    ItemStack stack,
    TransferNodeRef ref
  ) {
    stack.set(
      ModDataComponents.TRANSFER_LINKER_SELECTION.get(),
      new TransferLinkerSelection(
        GlobalPos.of(level.dimension(), pos.immutable()),
        ref.transferType(),
        ref.role(),
        ref.face()
      )
    );
    player.displayClientMessage(
      Component.translatable(
        "message.coraconic.transfer_linker.selected",
        Component.translatable(ref.transferType().translationKey()),
        Component.translatable(ref.role().translationKey()),
        pos.getX(),
        pos.getY(),
        pos.getZ()
      ).withStyle(ChatFormatting.AQUA),
      true
    );
    level.playSound(
      null,
      pos,
      SoundEvents.EXPERIENCE_ORB_PICKUP,
      SoundSource.BLOCKS,
      0.35F,
      1.25F
    );
  }

  private static void sendActionFeedback(
    Player player,
    Component message,
    Level level,
    BlockPos pos,
    boolean success
  ) {
    player.displayClientMessage(message, true);
    level.playSound(
      null,
      pos,
      success ? SoundEvents.AMETHYST_BLOCK_CHIME : SoundEvents.VILLAGER_NO,
      SoundSource.BLOCKS,
      0.5F,
      success ? 1.2F : 1.0F
    );
  }

  @Override
  public InteractionResultHolder<ItemStack> use(
    Level level,
    Player player,
    InteractionHand hand
  ) {
    ItemStack stack = player.getItemInHand(hand);
    if (player.isShiftKeyDown()) {
      TransferLinkerSelection current = stack.get(
        ModDataComponents.TRANSFER_LINKER_SELECTION.get()
      );
      if (current != null) {
        if (!level.isClientSide) {
          stack.remove(ModDataComponents.TRANSFER_LINKER_SELECTION.get());
          player.displayClientMessage(
            Component.translatable(
              "message.coraconic.transfer_linker.cleared"
            ).withStyle(ChatFormatting.YELLOW),
            true
          );
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
      }
    }
    return InteractionResultHolder.pass(stack);
  }

  @Override
  public void appendHoverText(
    ItemStack stack,
    TooltipContext context,
    List<Component> tooltip,
    TooltipFlag flag
  ) {
    super.appendHoverText(stack, context, tooltip, flag);
    tooltip.add(
      Component.translatable(
        "tooltip.coraconic.transfer_linker.usage"
      ).withStyle(ChatFormatting.WHITE)
    );
    TransferLinkerSelection selection = stack.get(
      ModDataComponents.TRANSFER_LINKER_SELECTION.get()
    );
    if (selection != null) {
      tooltip.add(
        Component.translatable(
          "tooltip.coraconic.transfer_linker.selected",
          Component.translatable(selection.type().translationKey()),
          Component.translatable(selection.role().translationKey()),
          selection.pos().pos().getX(),
          selection.pos().pos().getY(),
          selection.pos().pos().getZ()
        ).withStyle(ChatFormatting.WHITE)
      );
    }
  }
}
