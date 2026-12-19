/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.client.screen.widget;

import aestastel.coraconic.CoraconicTech;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import org.jetbrains.annotations.Nullable;

/**
 * 客户端 GUI 可拖动子窗口相对位置记忆与持久化管理器。
 *
 * <p>记录各子窗口相对主 GUI 左上角 {@code (leftPos, topPos)} 的偏移量并保存至
 * {@code config/coraconic-gui-layout.json}，同时提供屏幕边界钳制与默认位置复位。
 */
public final class GuiSubWindowLayout {

  public static final String FACE_CONFIG_KEY = "face_config";
  public static final String UPGRADE_KEY = "upgrade";

  public record Offset(int x, int y) {}

  private static final Gson GSON = new GsonBuilder()
    .setPrettyPrinting()
    .create();
  private static final String FILE_NAME = "coraconic-gui-layout.json";

  private static final Map<String, Offset> OFFSETS = new HashMap<>();
  private static boolean loaded;
  private static @Nullable Path testOverridePath;

  private GuiSubWindowLayout() {}

  public static void setConfigPathForTest(@Nullable Path path) {
    testOverridePath = path;
    OFFSETS.clear();
    loaded = false;
  }

  public static synchronized Offset getOffset(
    String key,
    int defaultDx,
    int defaultDy
  ) {
    ensureLoaded();
    return OFFSETS.getOrDefault(key, new Offset(defaultDx, defaultDy));
  }

  public static synchronized void setOffset(String key, int dx, int dy) {
    ensureLoaded();
    OFFSETS.put(key, new Offset(dx, dy));
  }

  public static synchronized Offset resetOffset(
    String key,
    int defaultDx,
    int defaultDy
  ) {
    ensureLoaded();
    OFFSETS.remove(key);
    save();
    return new Offset(defaultDx, defaultDy);
  }

  public static synchronized void save() {
    Path path = resolveConfigPath();
    if (path == null) {
      return;
    }
    JsonObject root = new JsonObject();
    for (Map.Entry<String, Offset> entry : OFFSETS.entrySet()) {
      JsonObject obj = new JsonObject();
      obj.addProperty("x", entry.getValue().x());
      obj.addProperty("y", entry.getValue().y());
      root.add(entry.getKey(), obj);
    }
    try {
      Path parent = path.getParent();
      if (parent != null) {
        Files.createDirectories(parent);
      }
      Files.writeString(path, GSON.toJson(root), StandardCharsets.UTF_8);
    } catch (IOException ex) {
      CoraconicTech.LOGGER.warn("Failed to save GUI sub-window layout: {}", ex.getMessage());
    }
  }

  public static int[] resolveClampedPosition(
    int leftPos,
    int topPos,
    int dx,
    int dy,
    int panelW,
    int panelH,
    int topPadding,
    int screenW,
    int screenH
  ) {
    int x = leftPos + dx;
    int y = topPos + dy;
    if (screenW > 0 && screenH > 0) {
      int minX = 4;
      int maxX = Math.max(minX, screenW - panelW - 4);
      int minY = topPadding + 4;
      int maxY = Math.max(minY, screenH - panelH - 4);
      x = Math.max(minX, Math.min(maxX, x));
      y = Math.max(minY, Math.min(maxY, y));
    }
    return new int[] { x, y };
  }

  private static void ensureLoaded() {
    if (loaded) {
      return;
    }
    loaded = true;
    Path path = resolveConfigPath();
    if (path == null || !Files.isRegularFile(path)) {
      return;
    }
    try {
      String raw = Files.readString(path, StandardCharsets.UTF_8);
      JsonElement parsed = JsonParser.parseString(raw);
      if (!parsed.isJsonObject()) {
        return;
      }
      JsonObject root = parsed.getAsJsonObject();
      for (String key : root.keySet()) {
        JsonElement el = root.get(key);
        if (el != null && el.isJsonObject()) {
          JsonObject obj = el.getAsJsonObject();
          if (obj.has("x") && obj.has("y")) {
            OFFSETS.put(
              key,
              new Offset(obj.get("x").getAsInt(), obj.get("y").getAsInt())
            );
          }
        }
      }
    } catch (Exception ex) {
      CoraconicTech.LOGGER.warn("Failed to load GUI sub-window layout: {}", ex.getMessage());
    }
  }

  private static @Nullable Path resolveConfigPath() {
    if (testOverridePath != null) {
      return testOverridePath;
    }
    try {
      Minecraft mc = Minecraft.getInstance();
      if (mc != null && mc.gameDirectory != null) {
        return mc.gameDirectory.toPath().resolve("config").resolve(FILE_NAME);
      }
    } catch (Throwable ignored) {
      // 无客户端实例环境（如纯服务端测试）直接跳过文件持久化
    }
    return null;
  }
}
