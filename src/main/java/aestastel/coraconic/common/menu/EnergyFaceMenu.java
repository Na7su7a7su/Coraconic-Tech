/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.menu;

import aestastel.coraconic.common.energy.EnergyFaceMode;
import aestastel.coraconic.common.energy.EnergyRelativeFace;
import aestastel.coraconic.common.energy.FaceConfigCategory;
import java.util.List;

/**
 * 提供相对面（上下左右前后）输入/输出模式读写的容器菜单。
 *
 * <p>能量存储单元、流体存储单元、发电机与加工机器的 GUI 共用该接口，以便共享
 * 同一个分栏式面配置弹窗。客户端从菜单数据槽读取模式，点击通过原版菜单按钮包
 * 提交到服务端。
 *
 * <p>Container-menu contract for tabbed relative face-mode UIs. Client screens
 * share the same configuration popup, reading modes from menu data slots and
 * submitting changes through the vanilla menu-button packet.
 */
public interface EnergyFaceMenu {

  int FACE_MODE_COUNT = EnergyRelativeFace.COUNT;
  int ITEM_BUTTON_OFFSET = FACE_MODE_COUNT * 2;
  /** 流体分栏按钮偏移：避开能量面（0..11）、物品面（12..23）及插件取出按钮（24..35）。 */
  int FLUID_BUTTON_OFFSET = 36;

  /** {@return 当前客户端同步到的指定相对面模式} */
  EnergyFaceMode getFaceMode(EnergyRelativeFace face);

  /**
   * {@return 该机器支持在面配置小窗中展示的类型分栏列表}
   *
   * <p>默认仅包含 {@link FaceConfigCategory#ENERGY}；流体单元或多类型机器可覆写
   * 返回自身支持的分栏集合。
   */
  default List<FaceConfigCategory> getSupportedFaceCategories() {
    return List.of(FaceConfigCategory.ENERGY);
  }

  /** {@return 指定类型分栏下相对面的当前配置模式} */
  default EnergyFaceMode getFaceMode(
    FaceConfigCategory category,
    EnergyRelativeFace face
  ) {
    return getFaceMode(face);
  }

  /** {@return 指定类型分栏下相对面是否允许在界面中切换配置} */
  default boolean isFaceConfigurable(
    FaceConfigCategory category,
    EnergyRelativeFace face
  ) {
    return true;
  }

  /**
   * 面模式按钮 ID：0..5 正向切换，6..11 反向切换。
   *
   * <p>Menu button id: 0..5 cycle forward, 6..11 cycle backward.
   */
  default int faceModeButtonId(EnergyRelativeFace face, boolean reverse) {
    return face.ordinal() + (reverse ? FACE_MODE_COUNT : 0);
  }

  /** {@return 指定类型分栏下相对面的菜单按钮 ID} */
  default int faceModeButtonId(
    FaceConfigCategory category,
    EnergyRelativeFace face,
    boolean reverse
  ) {
    if (category == FaceConfigCategory.ITEM) {
      return ITEM_BUTTON_OFFSET + face.ordinal() + (reverse ? FACE_MODE_COUNT : 0);
    }
    if (category == FaceConfigCategory.FLUID) {
      return FLUID_BUTTON_OFFSET + face.ordinal() + (reverse ? FACE_MODE_COUNT : 0);
    }
    return faceModeButtonId(face, reverse);
  }
}
