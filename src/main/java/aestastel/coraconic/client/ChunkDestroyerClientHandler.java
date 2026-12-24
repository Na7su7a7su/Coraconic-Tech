/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.client;

import aestastel.coraconic.client.renderer.mining.ChunkDestroyerBoundsRenderer;
import aestastel.coraconic.common.menu.ChunkDestroyerMenu;
import aestastel.coraconic.common.network.S2CChunkDestroyerSyncPayload;
import net.minecraft.client.Minecraft;

/**
 * 区块破坏器客户端负载处理器：隔离对仅客户端类的引用。
 */
public final class ChunkDestroyerClientHandler {

  private ChunkDestroyerClientHandler() {}

  public static void handleSync(S2CChunkDestroyerSyncPayload payload) {
    Minecraft mc = Minecraft.getInstance();
    if (mc.level != null) {
      ChunkDestroyerBoundsRenderer.updateIfShown(
        mc.level.dimension(),
        payload.masterPos(),
        payload.facing(),
        payload.negX(),
        payload.posX(),
        payload.negZ(),
        payload.posZ()
      );
    }
    if (
      mc.player != null &&
      mc.player.containerMenu instanceof ChunkDestroyerMenu menu &&
      menu.containerId == payload.containerId()
    ) {
      menu.applySync(payload);
    }
  }
}
