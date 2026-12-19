/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.client;

import aestastel.coraconic.client.renderer.mining.ActiveMinerBoundsRenderer;
import aestastel.coraconic.common.menu.ActiveMinerMenu;
import aestastel.coraconic.common.network.S2CActiveMinerSyncPayload;
import net.minecraft.client.Minecraft;

/**
 * 主动采矿机客户端负载处理器：隔离对仅客户端类的引用。
 */
public final class ActiveMinerClientHandler {

  private ActiveMinerClientHandler() {}

  public static void handleSync(S2CActiveMinerSyncPayload payload) {
    Minecraft mc = Minecraft.getInstance();
    if (mc.level != null) {
      ActiveMinerBoundsRenderer.updateIfShown(
        mc.level.dimension(),
        payload.masterPos(),
        payload.facing(),
        payload.radius(),
        payload.minY(),
        payload.maxY()
      );
    }
    if (
      mc.player != null &&
      mc.player.containerMenu instanceof ActiveMinerMenu menu &&
      menu.containerId == payload.containerId()
    ) {
      menu.applySync(payload);
    }
  }
}
