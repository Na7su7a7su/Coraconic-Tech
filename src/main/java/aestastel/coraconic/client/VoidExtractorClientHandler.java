/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.client;

import aestastel.coraconic.client.renderer.mining.VoidExtractorHologramRenderer;
import aestastel.coraconic.common.menu.VoidExtractorCoreMenu;
import aestastel.coraconic.common.network.S2CVoidExtractorPoolSyncPayload;
import net.minecraft.client.Minecraft;

/**
 * 客户端处理虚空提矿机同步数据包的入口，隔离客户端类引用。
 */
public final class VoidExtractorClientHandler {

  private VoidExtractorClientHandler() {}

  public static void handleSync(S2CVoidExtractorPoolSyncPayload payload) {
    Minecraft mc = Minecraft.getInstance();
    if (mc.level != null) {
      VoidExtractorHologramRenderer.setPreviewState(
        mc.level.dimension(),
        payload.corePos(),
        payload.profile(),
        payload.hologramEnabled()
      );
    }
    if (
      mc.player != null &&
      mc.player.containerMenu instanceof VoidExtractorCoreMenu menu &&
      menu.containerId == payload.containerId()
    ) {
      menu.applySync(payload);
    }
  }
}
