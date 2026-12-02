/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.menu;

import aestastel.coraconic.common.energy.EnergyFaceConfigurable;
import aestastel.coraconic.common.energy.EnergyFaceMode;
import aestastel.coraconic.common.energy.EnergyRelativeFace;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import org.jetbrains.annotations.Nullable;

/**
 * 菜单相对面配置同步与点击处理的共享辅助类。
 *
 * <p>Shared helper for synchronizing relative face modes through
 * {@link ContainerData} and handling face-mode button clicks in menus.
 */
public final class EnergyFaceMenuHelper {

  private final EnergyFaceMode[] syncedModes =
    new EnergyFaceMode[EnergyRelativeFace.COUNT];

  public EnergyFaceMenuHelper(
    @Nullable EnergyFaceConfigurable blockEntity,
    EnergyFaceMode defaultMode
  ) {
    for (EnergyRelativeFace face : EnergyRelativeFace.values()) {
      this.syncedModes[face.ordinal()] =
        blockEntity != null
          ? blockEntity.getRelativeFaceMode(face)
          : defaultMode;
    }
  }

  public int getData(
    int relativeIndex,
    boolean clientSide,
    @Nullable EnergyFaceConfigurable blockEntity
  ) {
    EnergyRelativeFace face = EnergyRelativeFace.byOrdinal(relativeIndex);
    if (!clientSide && blockEntity != null) {
      return blockEntity.getRelativeFaceMode(face).ordinal();
    }
    return this.syncedModes[face.ordinal()].ordinal();
  }

  public void setData(int relativeIndex, int value) {
    EnergyRelativeFace face = EnergyRelativeFace.byOrdinal(relativeIndex);
    this.syncedModes[face.ordinal()] = EnergyFaceMode.byOrdinal(value);
  }

  public EnergyFaceMode getFaceMode(
    ContainerData data,
    int dataStartIndex,
    EnergyRelativeFace face
  ) {
    return EnergyFaceMode.byOrdinal(data.get(dataStartIndex + face.ordinal()));
  }

  public boolean handleButtonClick(
    Player player,
    int id,
    @Nullable EnergyFaceConfigurable blockEntity,
    BlockPos pos,
    boolean stillValid,
    Runnable broadcastChanges
  ) {
    if (
      id < 0 ||
      id >= EnergyFaceMenu.FACE_MODE_COUNT * 2 ||
      blockEntity == null ||
      !stillValid
    ) {
      return false;
    }

    EnergyRelativeFace face = EnergyRelativeFace.byOrdinal(
      id % EnergyFaceMenu.FACE_MODE_COUNT
    );
    boolean reverse = id >= EnergyFaceMenu.FACE_MODE_COUNT;
    EnergyFaceMode mode = blockEntity.cycleRelativeFaceMode(face, reverse);
    this.syncedModes[face.ordinal()] = mode;

    player
      .level()
      .playSound(
        null,
        pos,
        SoundEvents.LEVER_CLICK,
        SoundSource.BLOCKS,
        0.4F,
        1.0F
      );
    broadcastChanges.run();
    return true;
  }
}
