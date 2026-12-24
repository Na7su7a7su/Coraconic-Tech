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
import aestastel.coraconic.common.item.ModDataComponents;
import aestastel.coraconic.common.suite.EquipmentSuiteData;
import aestastel.coraconic.common.suite.SuiteNameColor;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * C2S：设置玩家背包/身上指定已安装升级套件装备的自定义名称色彩。
 */
public record C2SSetSuiteNameColorPayload(
  int inventorySlot,
  SuiteNameColor nameColor
) implements CustomPacketPayload {

  public static final Type<C2SSetSuiteNameColorPayload> TYPE = new Type<>(
    ResourceLocation.fromNamespaceAndPath(
      CoraconicTech.MODID,
      "set_suite_name_color"
    )
  );

  public static final StreamCodec<
    RegistryFriendlyByteBuf,
    C2SSetSuiteNameColorPayload
  > STREAM_CODEC = StreamCodec.composite(
    ByteBufCodecs.VAR_INT,
    C2SSetSuiteNameColorPayload::inventorySlot,
    SuiteNameColor.STREAM_CODEC,
    C2SSetSuiteNameColorPayload::nameColor,
    C2SSetSuiteNameColorPayload::new
  );

  @Override
  public Type<? extends CustomPacketPayload> type() {
    return TYPE;
  }

  public static void handle(
    C2SSetSuiteNameColorPayload payload,
    IPayloadContext context
  ) {
    context.enqueueWork(() -> {
      if (!(context.player() instanceof ServerPlayer player)) {
        return;
      }
      applyNameColor(player, payload.inventorySlot(), payload.nameColor());
    });
  }

  public static boolean applyNameColor(
    Player player,
    int inventorySlot,
    SuiteNameColor nameColor
  ) {
    if (
      inventorySlot < 0 ||
      inventorySlot >= player.getInventory().getContainerSize()
    ) {
      return false;
    }
    ItemStack stack = player.getInventory().getItem(inventorySlot);
    if (stack.isEmpty()) {
      return false;
    }
    EquipmentSuiteData data = stack.get(
      ModDataComponents.EQUIPMENT_SUITE.get()
    );
    if (data == null) {
      return false;
    }
    EquipmentSuiteData updated = data.withNameColor(nameColor);
    if (updated.equals(data)) {
      return false;
    }
    stack.set(ModDataComponents.EQUIPMENT_SUITE.get(), updated);
    player.getInventory().setChanged();
    if (player instanceof ServerPlayer serverPlayer) {
      serverPlayer.inventoryMenu.broadcastChanges();
    }
    return true;
  }
}
