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
import aestastel.coraconic.common.blockentity.SystemInstallerBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * C2S：请求在系统安装器中无损卸载当前装备槽物品的主系统并退还套件。
 */
public record C2SUninstallSuiteCorePayload(BlockPos pos)
  implements CustomPacketPayload {

  public static final Type<C2SUninstallSuiteCorePayload> TYPE = new Type<>(
    ResourceLocation.fromNamespaceAndPath(
      CoraconicTech.MODID,
      "uninstall_suite_core"
    )
  );

  public static final StreamCodec<
    RegistryFriendlyByteBuf,
    C2SUninstallSuiteCorePayload
  > STREAM_CODEC = StreamCodec.composite(
    BlockPos.STREAM_CODEC,
    C2SUninstallSuiteCorePayload::pos,
    C2SUninstallSuiteCorePayload::new
  );

  @Override
  public Type<? extends CustomPacketPayload> type() {
    return TYPE;
  }

  public static void handle(
    C2SUninstallSuiteCorePayload payload,
    IPayloadContext context
  ) {
    context.enqueueWork(() -> {
      if (!(context.player() instanceof ServerPlayer player)) {
        return;
      }
      if (player.distanceToSqr(payload.pos().getCenter()) > 64.0D) {
        return;
      }
      if (
        player.level().isLoaded(payload.pos()) &&
        player.level().getBlockEntity(payload.pos())
          instanceof SystemInstallerBlockEntity installer
      ) {
        installer.tryUninstallCore();
      }
    });
  }
}
