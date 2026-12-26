/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.network;

import aestastel.coraconic.CoraconicTech;
import aestastel.coraconic.common.blockentity.CabinetItemStorageUnitBlockEntity;
import aestastel.coraconic.common.menu.CabinetItemStorageUnitMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * 客户端发往服务端的物品箱柜式存储单元交互包：
 * <ul>
 *   <li>{@link #ACTION_TOGGLE_LOCK}：切换物品锁定</li>
 *   <li>{@link #ACTION_TOGGLE_VOID}：切换溢出销毁</li>
 *   <li>{@link #ACTION_DISPLAY_LEFT_CLICK}：左键中央大图标（手持存入整组 / 空手取出整组）</li>
 *   <li>{@link #ACTION_DISPLAY_RIGHT_CLICK}：右键中央大图标（手持存入 1 个 / 空手取出半组）</li>
 *   <li>{@link #ACTION_DISPLAY_SHIFT_CLICK}：Shift+点击中央大图标（空手直接取 1 组进背包 / 手持存入背包全部同类）</li>
 * </ul>
 */
public record C2SCabinetActionPayload(BlockPos pos, int action)
  implements CustomPacketPayload {

  public static final int ACTION_TOGGLE_LOCK = 0;
  public static final int ACTION_TOGGLE_VOID = 1;
  public static final int ACTION_DISPLAY_LEFT_CLICK = 2;
  public static final int ACTION_DISPLAY_RIGHT_CLICK = 3;
  public static final int ACTION_DISPLAY_SHIFT_CLICK = 4;
  public static final int ACTION_CLEAR_CREATIVE_MARK = 5;

  public static final Type<C2SCabinetActionPayload> TYPE = new Type<>(
    ResourceLocation.fromNamespaceAndPath(
      CoraconicTech.MODID,
      "cabinet_item_storage_action"
    )
  );

  public static final StreamCodec<
    RegistryFriendlyByteBuf,
    C2SCabinetActionPayload
  > STREAM_CODEC = StreamCodec.composite(
    BlockPos.STREAM_CODEC,
    C2SCabinetActionPayload::pos,
    ByteBufCodecs.VAR_INT,
    C2SCabinetActionPayload::action,
    C2SCabinetActionPayload::new
  );

  @Override
  public Type<? extends CustomPacketPayload> type() {
    return TYPE;
  }

  public static void handle(
    C2SCabinetActionPayload payload,
    IPayloadContext context
  ) {
    context.enqueueWork(() -> {
      if (!(context.player() instanceof ServerPlayer player)) {
        return;
      }
      if (
        !(player.containerMenu instanceof CabinetItemStorageUnitMenu menu) ||
        !menu.getBlockPos().equals(payload.pos()) ||
        !menu.stillValid(player)
      ) {
        return;
      }
      CabinetItemStorageUnitBlockEntity be = menu.getBlockEntity();
      if (be == null) {
        return;
      }
      switch (payload.action()) {
        case ACTION_TOGGLE_LOCK -> be.toggleLocked();
        case ACTION_TOGGLE_VOID -> be.toggleVoidOverflow();
        case ACTION_DISPLAY_LEFT_CLICK -> menu.handleDisplayClick(
          player,
          false,
          false
        );
        case ACTION_DISPLAY_RIGHT_CLICK -> menu.handleDisplayClick(
          player,
          true,
          false
        );
        case ACTION_DISPLAY_SHIFT_CLICK -> menu.handleDisplayClick(
          player,
          false,
          true
        );
        case ACTION_CLEAR_CREATIVE_MARK -> be.clearCreativeMark();
        default -> {}
      }
      menu.broadcastChanges();
    });
  }
}
