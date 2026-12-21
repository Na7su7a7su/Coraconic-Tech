/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.client.event;

import aestastel.coraconic.CoraconicTech;
import aestastel.coraconic.client.screen.suite.SuiteConfigScreen;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import org.lwjgl.glfw.GLFW;

/**
 * 升级套件配置界面热键注册与客户端按键监听（默认 L 键）。
 */
@EventBusSubscriber(modid = CoraconicTech.MODID, value = Dist.CLIENT)
public final class SuiteConfigKeyHandler {

  public static final KeyMapping OPEN_SUITE_CONFIG = new KeyMapping(
    "key.coraconic.suite_config",
    KeyConflictContext.IN_GAME,
    InputConstants.Type.KEYSYM,
    GLFW.GLFW_KEY_L,
    "key.categories.coraconic"
  );

  private SuiteConfigKeyHandler() {}

  @SubscribeEvent
  static void registerKeyMappings(RegisterKeyMappingsEvent event) {
    event.register(OPEN_SUITE_CONFIG);
  }

  @SubscribeEvent
  static void onClientTick(ClientTickEvent.Post event) {
    Minecraft minecraft = Minecraft.getInstance();
    if (minecraft.player == null || minecraft.screen != null) {
      return;
    }
    while (OPEN_SUITE_CONFIG.consumeClick()) {
      minecraft.setScreen(new SuiteConfigScreen());
    }
  }
}
