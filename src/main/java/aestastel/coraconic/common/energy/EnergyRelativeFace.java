/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.energy;

import net.minecraft.core.Direction;

/**
 * 相对于方块正面朝向的六个能量面方向：上、下、前、后、左、右。
 *
 * <p>左右按面向方块正面看过去时的视角定义：例如方块朝北放置、玩家站在北面
 * 朝南看正面时，左侧对应东面（{@code facing.getClockWise()}），右侧对应西面
 * （{@code facing.getCounterClockWise()}）。
 *
 * <p>Six relative block faces oriented around the block's horizontal facing:
 * up, down, front, back, left, and right. Left and right are defined from the
 * perspective of a player looking at the block's front face (e.g. when facing
 * north, left is east and right is west).
 */
public enum EnergyRelativeFace {
  UP("up"),
  DOWN("down"),
  FRONT("front"),
  BACK("back"),
  LEFT("left"),
  RIGHT("right");

  public static final int COUNT = values().length;

  private final String id;

  EnergyRelativeFace(String id) {
    this.id = id;
  }

  /** {@return 用于本地化键与序列化的稳定名称} */
  public String id() {
    return this.id;
  }

  /** {@return 全称翻译键，用于聊天提示与 tooltip} */
  public String translationKey() {
    return "direction.coraconic.relative." + this.id;
  }

  /** {@return 紧凑 UI 翻译键，用于窄版面配置面板} */
  public String shortTranslationKey() {
    return "gui.coraconic.face_config.face." + this.id;
  }

  /** {@return 根据下标安全获取枚举值，越界回退为 FRONT} */
  public static EnergyRelativeFace byOrdinal(int ordinal) {
    EnergyRelativeFace[] faces = values();
    if (ordinal < 0 || ordinal >= faces.length) {
      return FRONT;
    }
    return faces[ordinal];
  }

  /**
   * 将相对面按方块朝向转换为世界坐标方向（支持全部 6 个朝向，含朝上与朝下）。
   *
   * <p>Converts this relative face to a world {@link Direction} for a block
   * facing {@code blockFacing} (supports all 6 directions including UP/DOWN).
   */
  public Direction toWorldDirection(Direction blockFacing) {
    if (blockFacing == Direction.UP) {
      return switch (this) {
        case FRONT -> Direction.UP;
        case BACK -> Direction.DOWN;
        case UP -> Direction.NORTH;
        case DOWN -> Direction.SOUTH;
        case LEFT -> Direction.WEST;
        case RIGHT -> Direction.EAST;
      };
    }
    if (blockFacing == Direction.DOWN) {
      return switch (this) {
        case FRONT -> Direction.DOWN;
        case BACK -> Direction.UP;
        case UP -> Direction.SOUTH;
        case DOWN -> Direction.NORTH;
        case LEFT -> Direction.WEST;
        case RIGHT -> Direction.EAST;
      };
    }
    Direction facing = normalizeHorizontal(blockFacing);
    return switch (this) {
      case UP -> Direction.UP;
      case DOWN -> Direction.DOWN;
      case FRONT -> facing;
      case BACK -> facing.getOpposite();
      case LEFT -> facing.getClockWise();
      case RIGHT -> facing.getCounterClockWise();
    };
  }

  /**
   * 将世界坐标方向按方块朝向反算为相对面（支持全部 6 个朝向，含朝上与朝下）。
   *
   * <p>Converts a world {@link Direction} to the matching relative face for a
   * block facing {@code blockFacing} (supports all 6 directions including UP/DOWN).
   */
  public static EnergyRelativeFace fromWorldDirection(
    Direction worldSide,
    Direction blockFacing
  ) {
    if (blockFacing == Direction.UP) {
      return switch (worldSide) {
        case UP -> FRONT;
        case DOWN -> BACK;
        case NORTH -> UP;
        case SOUTH -> DOWN;
        case WEST -> LEFT;
        case EAST -> RIGHT;
      };
    }
    if (blockFacing == Direction.DOWN) {
      return switch (worldSide) {
        case DOWN -> FRONT;
        case UP -> BACK;
        case SOUTH -> UP;
        case NORTH -> DOWN;
        case WEST -> LEFT;
        case EAST -> RIGHT;
      };
    }
    if (worldSide == Direction.UP) {
      return UP;
    }
    if (worldSide == Direction.DOWN) {
      return DOWN;
    }
    Direction facing = normalizeHorizontal(blockFacing);
    if (worldSide == facing) {
      return FRONT;
    }
    if (worldSide == facing.getOpposite()) {
      return BACK;
    }
    if (worldSide == facing.getClockWise()) {
      return LEFT;
    }
    return RIGHT;
  }

  private static Direction normalizeHorizontal(Direction facing) {
    return facing == null || facing.getAxis().isVertical()
      ? Direction.NORTH
      : facing;
  }
}
