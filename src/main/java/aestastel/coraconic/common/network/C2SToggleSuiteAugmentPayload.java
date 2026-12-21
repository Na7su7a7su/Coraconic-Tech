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
 * C2S：切换玩家背包/身上指定装备的套件增强模块开关。
 *
 * <p>{@code inventorySlot} 对应 {@link net.minecraft.world.entity.player.Inventory#getItem(int)}
 * 索引（0..35 物品栏、36..39 护甲、40 副手）；{@code augmentSlot >= 0} 切换单个槽位，
 * {@code augmentSlot < 0} 批量开启/关闭该装备上的全部模块。
 */
public record C2SToggleSuiteAugmentPayload(
  int inventorySlot,
  int augmentSlot,
  boolean enabled
) implements CustomPacketPayload {

  public static final int ALL_AUGMENTS_SLOT = -1;

  public static final Type<C2SToggleSuiteAugmentPayload> TYPE = new Type<>(
    ResourceLocation.fromNamespaceAndPath(
      CoraconicTech.MODID,
      "toggle_suite_augment"
    )
  );

  public static final StreamCodec<
    RegistryFriendlyByteBuf,
    C2SToggleSuiteAugmentPayload
  > STREAM_CODEC = StreamCodec.composite(
    ByteBufCodecs.VAR_INT,
    C2SToggleSuiteAugmentPayload::inventorySlot,
    ByteBufCodecs.VAR_INT,
    C2SToggleSuiteAugmentPayload::augmentSlot,
    ByteBufCodecs.BOOL,
    C2SToggleSuiteAugmentPayload::enabled,
    C2SToggleSuiteAugmentPayload::new
  );

  @Override
  public Type<? extends CustomPacketPayload> type() {
    return TYPE;
  }

  public static void handle(
    C2SToggleSuiteAugmentPayload payload,
    IPayloadContext context
  ) {
    context.enqueueWork(() -> {
      if (!(context.player() instanceof ServerPlayer player)) {
        return;
      }
      applyToggle(
        player,
        payload.inventorySlot(),
        payload.augmentSlot(),
        payload.enabled()
      );
    });
  }

  public static boolean applyToggle(
    Player player,
    int inventorySlot,
    int augmentSlot,
    boolean enabled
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
    if (data == null || !data.hasAnyAugment()) {
      return false;
    }

    EquipmentSuiteData updated = augmentSlot < 0
      ? data.withAllEnabled(enabled)
      : data.withSlotEnabled(augmentSlot, enabled);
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
