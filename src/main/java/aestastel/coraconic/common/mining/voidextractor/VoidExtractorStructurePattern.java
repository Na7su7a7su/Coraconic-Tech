/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.mining.voidextractor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;

/**
 * 虚空提矿机四阶多方块结构蓝图定义。
 *
 * <p>以主核所在坐标为局部原点 {@code (0, 0, 0)}：
 * <ul>
 *   <li>初始（3×3×3）：{@code R=1, y∈[-1,1]}，4 个模块位、2 个端口位；</li>
 *   <li>强化（5×4×5）：{@code R=2, y∈[-1,2]}，8 个模块位、4 个端口位；</li>
 *   <li>跃升（7×5×7）：{@code R=3, y∈[-1,3]}，16 个模块位、6 个端口位；</li>
 *   <li>卓越（9×6×9）：{@code R=4, y∈[-1,4]}，24 个模块位、8 个端口位。</li>
 * </ul>
 */
public final class VoidExtractorStructurePattern {

  public enum SlotKind {
    CORE,
    FOCUS_CHANNEL,
    FRAME,
    MODULE_SLOT,
    PORT_SLOT
  }

  public record PatternSlot(BlockPos offset, SlotKind kind) {}

  private static final Map<VoidExtractorProfile, List<PatternSlot>> PATTERNS =
    new EnumMap<>(VoidExtractorProfile.class);

  static {
    for (VoidExtractorProfile profile : VoidExtractorProfile.values()) {
      PATTERNS.put(profile, buildPattern(profile));
    }
  }

  private VoidExtractorStructurePattern() {}

  public static List<PatternSlot> slotsFor(VoidExtractorProfile profile) {
    return PATTERNS.getOrDefault(profile, List.of());
  }

  private static List<PatternSlot> buildPattern(VoidExtractorProfile profile) {
    int r = profile.halfRadius();
    int topY = profile.topYOffset();
    Map<BlockPos, SlotKind> map = new LinkedHashMap<>();

    // 主核与正下方虚空聚焦通道
    map.put(BlockPos.ZERO, SlotKind.CORE);
    map.put(new BlockPos(0, -1, 0), SlotKind.FOCUS_CHANNEL);

    // 1. 底层外圈（y = -1）：基座框架
    for (int x = -r; x <= r; x++) {
      for (int z = -r; z <= r; z++) {
        if (Math.abs(x) == r || Math.abs(z) == r) {
          map.put(new BlockPos(x, -1, z), SlotKind.FRAME);
        }
      }
    }

    // 2. 四角立柱（y = 0 .. topY - 1）
    for (int y = 0; y < topY; y++) {
      map.put(new BlockPos(-r, y, -r), SlotKind.FRAME);
      map.put(new BlockPos(r, y, -r), SlotKind.FRAME);
      map.put(new BlockPos(-r, y, r), SlotKind.FRAME);
      map.put(new BlockPos(r, y, r), SlotKind.FRAME);
    }

    // 3. 顶层冠架（y = topY）：外圈 + 十字承重梁
    for (int x = -r; x <= r; x++) {
      for (int z = -r; z <= r; z++) {
        if (Math.abs(x) == r || Math.abs(z) == r || x == 0 || z == 0) {
          map.put(new BlockPos(x, topY, z), SlotKind.FRAME);
        }
      }
    }

    // 4. 对称端口槽位（覆盖底层或中层外框，未插端口时可用同级及以上框架填充）
    switch (profile) {
      case PRIMITIVE -> {
        map.put(new BlockPos(-1, -1, 0), SlotKind.PORT_SLOT);
        map.put(new BlockPos(1, -1, 0), SlotKind.PORT_SLOT);
      }
      case ENHANCED -> {
        map.put(new BlockPos(-2, -1, 0), SlotKind.PORT_SLOT);
        map.put(new BlockPos(2, -1, 0), SlotKind.PORT_SLOT);
        map.put(new BlockPos(0, -1, -2), SlotKind.PORT_SLOT);
        map.put(new BlockPos(0, -1, 2), SlotKind.PORT_SLOT);
      }
      case ASCENDANT -> {
        map.put(new BlockPos(-3, -1, 0), SlotKind.PORT_SLOT);
        map.put(new BlockPos(3, -1, 0), SlotKind.PORT_SLOT);
        map.put(new BlockPos(0, -1, -3), SlotKind.PORT_SLOT);
        map.put(new BlockPos(0, -1, 3), SlotKind.PORT_SLOT);
        map.put(new BlockPos(-3, 0, 0), SlotKind.PORT_SLOT);
        map.put(new BlockPos(3, 0, 0), SlotKind.PORT_SLOT);
      }
      case SUPERIOR -> {
        map.put(new BlockPos(-4, -1, 0), SlotKind.PORT_SLOT);
        map.put(new BlockPos(4, -1, 0), SlotKind.PORT_SLOT);
        map.put(new BlockPos(0, -1, -4), SlotKind.PORT_SLOT);
        map.put(new BlockPos(0, -1, 4), SlotKind.PORT_SLOT);
        map.put(new BlockPos(-4, 0, 0), SlotKind.PORT_SLOT);
        map.put(new BlockPos(4, 0, 0), SlotKind.PORT_SLOT);
        map.put(new BlockPos(0, 0, -4), SlotKind.PORT_SLOT);
        map.put(new BlockPos(0, 0, 4), SlotKind.PORT_SLOT);
      }
    }

    // 5. 对称通用模块槽位（四面外墙对称分布，保留主核正面入口通畅；未插模块时可用同级及以上框架填充）
    switch (profile) {
      case PRIMITIVE -> {
        for (int y = 0; y <= 1; y++) {
          map.put(new BlockPos(-1, y, 0), SlotKind.MODULE_SLOT);
          map.put(new BlockPos(1, y, 0), SlotKind.MODULE_SLOT);
        }
      }
      case ENHANCED -> {
        map.put(new BlockPos(-2, 0, -1), SlotKind.MODULE_SLOT);
        map.put(new BlockPos(-2, 0, 1), SlotKind.MODULE_SLOT);
        map.put(new BlockPos(2, 0, -1), SlotKind.MODULE_SLOT);
        map.put(new BlockPos(2, 0, 1), SlotKind.MODULE_SLOT);
        map.put(new BlockPos(-1, 0, -2), SlotKind.MODULE_SLOT);
        map.put(new BlockPos(1, 0, -2), SlotKind.MODULE_SLOT);
        map.put(new BlockPos(-1, 0, 2), SlotKind.MODULE_SLOT);
        map.put(new BlockPos(1, 0, 2), SlotKind.MODULE_SLOT);
      }
      case ASCENDANT -> {
        for (int y = 0; y <= 1; y++) {
          map.put(new BlockPos(-3, y, -1), SlotKind.MODULE_SLOT);
          map.put(new BlockPos(-3, y, 1), SlotKind.MODULE_SLOT);
          map.put(new BlockPos(3, y, -1), SlotKind.MODULE_SLOT);
          map.put(new BlockPos(3, y, 1), SlotKind.MODULE_SLOT);
          map.put(new BlockPos(-1, y, -3), SlotKind.MODULE_SLOT);
          map.put(new BlockPos(1, y, -3), SlotKind.MODULE_SLOT);
          map.put(new BlockPos(-1, y, 3), SlotKind.MODULE_SLOT);
          map.put(new BlockPos(1, y, 3), SlotKind.MODULE_SLOT);
        }
      }
      case SUPERIOR -> {
        for (int y = 0; y <= 2; y++) {
          map.put(new BlockPos(-4, y, -2), SlotKind.MODULE_SLOT);
          map.put(new BlockPos(-4, y, 2), SlotKind.MODULE_SLOT);
          map.put(new BlockPos(4, y, -2), SlotKind.MODULE_SLOT);
          map.put(new BlockPos(4, y, 2), SlotKind.MODULE_SLOT);
          map.put(new BlockPos(-2, y, -4), SlotKind.MODULE_SLOT);
          map.put(new BlockPos(2, y, -4), SlotKind.MODULE_SLOT);
          map.put(new BlockPos(-2, y, 4), SlotKind.MODULE_SLOT);
          map.put(new BlockPos(2, y, 4), SlotKind.MODULE_SLOT);
        }
      }
    }

    List<PatternSlot> slots = new ArrayList<>(map.size());
    for (Map.Entry<BlockPos, SlotKind> entry : map.entrySet()) {
      slots.add(new PatternSlot(entry.getKey(), entry.getValue()));
    }
    return Collections.unmodifiableList(slots);
  }
}
