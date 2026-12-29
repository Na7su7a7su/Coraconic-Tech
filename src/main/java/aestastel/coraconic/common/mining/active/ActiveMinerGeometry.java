/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.mining.active;

import aestastel.coraconic.common.mining.active.ActiveMinerStructure.PartDefinition;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 主动采矿机与区块破坏器共享的 {@code 3×2×3} 精确盒体几何定义与预计算 {@link VoxelShape} 表。
 *
 * <p>模型生成器与占位方块共同以此类作为唯一几何数据源，确保：
 * <ul>
 *   <li>全部 18 格盒体无三维重叠，模型生成阶段可按全局坐标精确剔除/裁切内部接触面；</li>
 *   <li>各占位部位的选框、碰撞箱与逐面遮挡形状与静态模型像素级一致。</li>
 * </ul>
 */
public final class ActiveMinerGeometry {

  /**
   * 单个局部坐标轴对齐盒体（像素单位 {@code [0, 16]}，对应 {@code facing == NORTH} 未旋转姿态）。
   */
  public record BoxDef(
    int localX,
    int localY,
    int localZ,
    int x0,
    int y0,
    int z0,
    int x1,
    int y1,
    int z1,
    String north,
    String south,
    String west,
    String east,
    String up,
    String down
  ) {
    public int gx0() {
      return localX * 16 + x0;
    }

    public int gy0() {
      return localY * 16 + y0;
    }

    public int gz0() {
      return localZ * 16 + z0;
    }

    public int gx1() {
      return localX * 16 + x1;
    }

    public int gy1() {
      return localY * 16 + y1;
    }

    public int gz1() {
      return localZ * 16 + z1;
    }

    public String textureFor(Direction dir) {
      return switch (dir) {
        case NORTH -> north;
        case SOUTH -> south;
        case WEST -> west;
        case EAST -> east;
        case UP -> up;
        case DOWN -> down;
      };
    }
  }

  private static final List<BoxDef> MASTER_BOXES;
  private static final List<List<BoxDef>> PART_BOXES;
  private static final List<BoxDef> ALL_BOXES;
  private static final VoxelShape[][] PART_SHAPES =
    new VoxelShape[4][ActiveMinerStructure.PART_COUNT];

  static {
    MASTER_BOXES = List.of(
      new BoxDef(
        0,
        0,
        0,
        0,
        0,
        0,
        16,
        16,
        16,
        "front",
        "dark",
        "dark",
        "dark",
        "top",
        "bottom"
      )
    );

    List<List<BoxDef>> partLists = new ArrayList<>(ActiveMinerStructure.PART_COUNT);
    List<BoxDef> all = new ArrayList<>(MASTER_BOXES);

    for (PartDefinition def : ActiveMinerStructure.parts()) {
      List<BoxDef> boxes = Collections.unmodifiableList(
        buildPartBoxes(def.localX(), def.localY(), def.localZ())
      );
      partLists.add(boxes);
      all.addAll(boxes);
    }

    PART_BOXES = Collections.unmodifiableList(partLists);
    ALL_BOXES = Collections.unmodifiableList(all);

    for (Direction facing : Direction.Plane.HORIZONTAL) {
      int dirIdx = facing.get2DDataValue();
      for (int partIdx = 0; partIdx < ActiveMinerStructure.PART_COUNT; partIdx++) {
        VoxelShape combined = Shapes.empty();
        for (BoxDef box : PART_BOXES.get(partIdx)) {
          combined = Shapes.or(combined, rotateBoxShape(box, facing));
        }
        PART_SHAPES[dirIdx][partIdx] = combined.optimize();
      }
    }
  }

  private ActiveMinerGeometry() {}

  public static List<BoxDef> masterBoxes() {
    return MASTER_BOXES;
  }

  public static List<BoxDef> partBoxes(int partIndex) {
    return PART_BOXES.get(partIndex);
  }

  public static List<BoxDef> allBoxes() {
    return ALL_BOXES;
  }

  /**
   * 获取指定朝向与部位索引对应的精确 {@link VoxelShape}。
   */
  public static VoxelShape getPartShape(Direction facing, int partIndex) {
    Direction horizontal = facing.getAxis().isHorizontal()
      ? facing
      : Direction.NORTH;
    int safeIdx = Math.floorMod(partIndex, ActiveMinerStructure.PART_COUNT);
    return PART_SHAPES[horizontal.get2DDataValue()][safeIdx];
  }

  private static List<BoxDef> buildPartBoxes(int lx, int ly, int lz) {
    List<BoxDef> out = new ArrayList<>(4);
    if (ly == 0) {
      if (lz == 0) {
        String westTex = lx < 0 ? "coil" : "dark";
        String eastTex = lx > 0 ? "coil" : "dark";
        out.add(
          new BoxDef(
            lx,
            ly,
            lz,
            0,
            0,
            0,
            16,
            14,
            16,
            "dark",
            "dark",
            westTex,
            eastTex,
            "top",
            "bottom"
          )
        );
        out.add(
          new BoxDef(
            lx,
            ly,
            lz,
            1,
            14,
            1,
            15,
            16,
            16,
            "dark",
            "dark",
            westTex,
            eastTex,
            "top",
            "dark"
          )
        );
      } else if (lz == 1) {
        String westTex = lx < 0 ? "energy" : "dark";
        String eastTex = lx > 0 ? "energy" : "dark";
        out.add(
          new BoxDef(
            lx,
            ly,
            lz,
            0,
            0,
            0,
            16,
            16,
            16,
            "dark",
            "dark",
            westTex,
            eastTex,
            "top",
            "bottom"
          )
        );
      } else {
        if (lx == 0) {
          out.add(
            new BoxDef(
              lx,
              ly,
              lz,
              0,
              0,
              0,
              16,
              16,
              16,
              "dark",
              "item",
              "dark",
              "dark",
              "top",
              "bottom"
            )
          );
        } else {
          String westTex = lx < 0 ? "coil" : "dark";
          String eastTex = lx > 0 ? "coil" : "dark";
          out.add(
            new BoxDef(
              lx,
              ly,
              lz,
              0,
              0,
              0,
              16,
              15,
              16,
              "dark",
              "coil",
              westTex,
              eastTex,
              "top",
              "bottom"
            )
          );
        }
      }
      return out;
    }

    // 顶层 (ly == 1)：台阶式工业机架、电容器散热鳍、中央物品端口与雷达天线阵列
    if (lz == 0) {
      if (lx == 0) {
        out.add(
          new BoxDef(
            lx,
            ly,
            lz,
            0,
            0,
            0,
            16,
            12,
            16,
            "radar",
            "dark",
            "dark",
            "dark",
            "top",
            "dark"
          )
        );
        out.add(
          new BoxDef(
            lx,
            ly,
            lz,
            2,
            12,
            3,
            14,
            15,
            16,
            "coil",
            "dark",
            "coil",
            "coil",
            "top",
            "dark"
          )
        );
      } else if (lx < 0) {
        // 无重叠拆分：[1..12, 0..11] 侧肩 + [12..16, 0..14] 内侧立柱，消除原重叠区间 Z-fighting
        out.add(
          new BoxDef(
            lx,
            ly,
            lz,
            1,
            0,
            1,
            12,
            11,
            16,
            "coil",
            "dark",
            "dark",
            "dark",
            "top",
            "dark"
          )
        );
        out.add(
          new BoxDef(
            lx,
            ly,
            lz,
            12,
            0,
            1,
            16,
            14,
            16,
            "dark",
            "dark",
            "dark",
            "dark",
            "top",
            "dark"
          )
        );
      } else {
        out.add(
          new BoxDef(
            lx,
            ly,
            lz,
            0,
            0,
            1,
            4,
            14,
            16,
            "dark",
            "dark",
            "dark",
            "dark",
            "top",
            "dark"
          )
        );
        out.add(
          new BoxDef(
            lx,
            ly,
            lz,
            4,
            0,
            1,
            15,
            11,
            16,
            "coil",
            "dark",
            "dark",
            "dark",
            "top",
            "dark"
          )
        );
      }
    } else if (lz == 1) {
      if (lx == 0) {
        out.add(
          new BoxDef(
            lx,
            ly,
            lz,
            0,
            0,
            0,
            16,
            16,
            16,
            "dark",
            "dark",
            "dark",
            "dark",
            "item",
            "dark"
          )
        );
      } else {
        String outer = lx < 0 ? "coil" : "dark";
        String other = lx > 0 ? "coil" : "dark";
        out.add(
          new BoxDef(
            lx,
            ly,
            lz,
            1,
            0,
            0,
            15,
            9,
            16,
            "dark",
            "dark",
            outer,
            other,
            "top",
            "dark"
          )
        );
        out.add(
          new BoxDef(
            lx,
            ly,
            lz,
            3,
            9,
            2,
            7,
            13,
            14,
            "coil",
            "coil",
            "coil",
            "coil",
            "radar",
            "dark"
          )
        );
        out.add(
          new BoxDef(
            lx,
            ly,
            lz,
            9,
            9,
            2,
            13,
            13,
            14,
            "coil",
            "coil",
            "coil",
            "coil",
            "radar",
            "dark"
          )
        );
      }
    } else {
      if (lx == 0) {
        out.add(
          new BoxDef(
            lx,
            ly,
            lz,
            0,
            0,
            0,
            16,
            10,
            15,
            "dark",
            "dark",
            "dark",
            "dark",
            "top",
            "dark"
          )
        );
        out.add(
          new BoxDef(
            lx,
            ly,
            lz,
            4,
            10,
            4,
            12,
            13,
            12,
            "coil",
            "coil",
            "coil",
            "coil",
            "dark",
            "dark"
          )
        );
        out.add(
          new BoxDef(
            lx,
            ly,
            lz,
            1,
            13,
            2,
            15,
            15,
            14,
            "top",
            "top",
            "top",
            "top",
            "radar",
            "radar"
          )
        );
        out.add(
          new BoxDef(
            lx,
            ly,
            lz,
            7,
            15,
            7,
            9,
            16,
            9,
            "radar",
            "radar",
            "radar",
            "radar",
            "radar",
            "radar"
          )
        );
      } else {
        out.add(
          new BoxDef(
            lx,
            ly,
            lz,
            1,
            0,
            0,
            15,
            11,
            15,
            "dark",
            "coil",
            "dark",
            "dark",
            "top",
            "dark"
          )
        );
        out.add(
          new BoxDef(
            lx,
            ly,
            lz,
            4,
            11,
            4,
            12,
            14,
            12,
            "coil",
            "coil",
            "coil",
            "coil",
            "dark",
            "dark"
          )
        );
      }
    }
    return out;
  }

  private static VoxelShape rotateBoxShape(BoxDef b, Direction facing) {
    return switch (facing) {
      case NORTH -> Block.box(b.x0(), b.y0(), b.z0(), b.x1(), b.y1(), b.z1());
      case EAST -> Block.box(
        16 - b.z1(),
        b.y0(),
        b.x0(),
        16 - b.z0(),
        b.y1(),
        b.x1()
      );
      case SOUTH -> Block.box(
        16 - b.x1(),
        b.y0(),
        16 - b.z1(),
        16 - b.x0(),
        b.y1(),
        16 - b.z0()
      );
      case WEST -> Block.box(
        b.z0(),
        b.y0(),
        16 - b.x1(),
        b.z1(),
        b.y1(),
        16 - b.x0()
      );
      default -> Block.box(b.x0(), b.y0(), b.z0(), b.x1(), b.y1(), b.z1());
    };
  }
}
