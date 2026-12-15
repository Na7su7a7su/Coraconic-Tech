/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.client;

import aestastel.coraconic.common.menu.TransferForwarderMenu;
import aestastel.coraconic.common.network.TransferForwarderSyncPayload;
import net.minecraft.client.Minecraft;

/**
 * 客户端网络负载处理器：隔离对 {@link Minecraft} 等仅客户端类的引用。
 *
 * <p>Client-only payload handler isolating references to {@link Minecraft}.
 */
public final class TransferForwarderClientHandler {

  private TransferForwarderClientHandler() {}

  public static void handleSync(TransferForwarderSyncPayload payload) {
    Minecraft mc = Minecraft.getInstance();
    if (
      mc.player != null &&
      mc.player.containerMenu instanceof TransferForwarderMenu menu &&
      menu.containerId == payload.containerId()
    ) {
      menu.applySync(payload);
    }
  }
}
