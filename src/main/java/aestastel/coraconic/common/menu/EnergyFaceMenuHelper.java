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
import aestastel.coraconic.common.fluid.FluidIOConfigurable;
import aestastel.coraconic.common.item.ItemFaceConfigurable;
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
  private final EnergyFaceMode[] syncedItemModes =
    new EnergyFaceMode[EnergyRelativeFace.COUNT];
  private final EnergyFaceMode[] syncedFluidModes =
    new EnergyFaceMode[EnergyRelativeFace.COUNT];

  public EnergyFaceMenuHelper(
    @Nullable EnergyFaceConfigurable blockEntity,
    EnergyFaceMode defaultMode
  ) {
    this(
      blockEntity,
      defaultMode,
      null,
      EnergyFaceMode.INPUT_OUTPUT,
      null,
      EnergyFaceMode.INPUT
    );
  }

  public EnergyFaceMenuHelper(
    @Nullable EnergyFaceConfigurable blockEntity,
    EnergyFaceMode defaultMode,
    @Nullable ItemFaceConfigurable itemEntity,
    EnergyFaceMode defaultItemMode
  ) {
    this(
      blockEntity,
      defaultMode,
      itemEntity,
      defaultItemMode,
      null,
      EnergyFaceMode.INPUT
    );
  }

  public EnergyFaceMenuHelper(
    @Nullable EnergyFaceConfigurable blockEntity,
    EnergyFaceMode defaultMode,
    @Nullable ItemFaceConfigurable itemEntity,
    EnergyFaceMode defaultItemMode,
    @Nullable FluidIOConfigurable fluidEntity,
    EnergyFaceMode defaultFluidMode
  ) {
    for (EnergyRelativeFace face : EnergyRelativeFace.values()) {
      this.syncedModes[face.ordinal()] =
        blockEntity != null
          ? blockEntity.getRelativeFaceMode(face)
          : defaultMode;
      this.syncedItemModes[face.ordinal()] =
        itemEntity != null
          ? itemEntity.getRelativeItemFaceMode(face)
          : defaultItemMode;
      this.syncedFluidModes[face.ordinal()] =
        fluidEntity != null
          ? fluidEntity.getRelativeFluidFaceMode(face)
          : defaultFluidMode;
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

  public int getItemData(
    int relativeIndex,
    boolean clientSide,
    @Nullable ItemFaceConfigurable itemEntity
  ) {
    EnergyRelativeFace face = EnergyRelativeFace.byOrdinal(relativeIndex);
    if (!clientSide && itemEntity != null) {
      return itemEntity.getRelativeItemFaceMode(face).ordinal();
    }
    return this.syncedItemModes[face.ordinal()].ordinal();
  }

  public void setItemData(int relativeIndex, int value) {
    EnergyRelativeFace face = EnergyRelativeFace.byOrdinal(relativeIndex);
    this.syncedItemModes[face.ordinal()] = EnergyFaceMode.byOrdinal(value);
  }

  public EnergyFaceMode getItemFaceMode(
    ContainerData data,
    int itemDataStartIndex,
    EnergyRelativeFace face
  ) {
    return EnergyFaceMode.byOrdinal(
      data.get(itemDataStartIndex + face.ordinal())
    );
  }

  public int getFluidData(
    int relativeIndex,
    boolean clientSide,
    @Nullable FluidIOConfigurable fluidEntity
  ) {
    EnergyRelativeFace face = EnergyRelativeFace.byOrdinal(relativeIndex);
    if (!clientSide && fluidEntity != null) {
      return fluidEntity.getRelativeFluidFaceMode(face).ordinal();
    }
    return this.syncedFluidModes[face.ordinal()].ordinal();
  }

  public void setFluidData(int relativeIndex, int value) {
    EnergyRelativeFace face = EnergyRelativeFace.byOrdinal(relativeIndex);
    this.syncedFluidModes[face.ordinal()] = EnergyFaceMode.byOrdinal(value);
  }

  public EnergyFaceMode getFluidFaceMode(
    ContainerData data,
    int fluidDataStartIndex,
    EnergyRelativeFace face
  ) {
    return EnergyFaceMode.byOrdinal(
      data.get(fluidDataStartIndex + face.ordinal())
    );
  }

  public boolean handleButtonClick(
    Player player,
    int id,
    @Nullable EnergyFaceConfigurable blockEntity,
    BlockPos pos,
    boolean stillValid,
    Runnable broadcastChanges
  ) {
    return handleButtonClick(
      player,
      id,
      blockEntity,
      null,
      null,
      pos,
      stillValid,
      broadcastChanges
    );
  }

  public boolean handleButtonClick(
    Player player,
    int id,
    @Nullable EnergyFaceConfigurable blockEntity,
    @Nullable ItemFaceConfigurable itemEntity,
    BlockPos pos,
    boolean stillValid,
    Runnable broadcastChanges
  ) {
    return handleButtonClick(
      player,
      id,
      blockEntity,
      itemEntity,
      null,
      pos,
      stillValid,
      broadcastChanges
    );
  }

  public boolean handleButtonClick(
    Player player,
    int id,
    @Nullable EnergyFaceConfigurable blockEntity,
    @Nullable ItemFaceConfigurable itemEntity,
    @Nullable FluidIOConfigurable fluidEntity,
    BlockPos pos,
    boolean stillValid,
    Runnable broadcastChanges
  ) {
    if (id < 0 || !stillValid) {
      return false;
    }

    if (id < EnergyFaceMenu.ITEM_BUTTON_OFFSET) {
      if (blockEntity == null) {
        return false;
      }
      EnergyRelativeFace face = EnergyRelativeFace.byOrdinal(
        id % EnergyFaceMenu.FACE_MODE_COUNT
      );
      boolean reverse = id >= EnergyFaceMenu.FACE_MODE_COUNT;
      EnergyFaceMode mode = blockEntity.cycleRelativeFaceMode(face, reverse);
      this.syncedModes[face.ordinal()] = mode;
    } else if (id < EnergyFaceMenu.ITEM_BUTTON_OFFSET * 2) {
      if (itemEntity == null) {
        return false;
      }
      int localId = id - EnergyFaceMenu.ITEM_BUTTON_OFFSET;
      EnergyRelativeFace face = EnergyRelativeFace.byOrdinal(
        localId % EnergyFaceMenu.FACE_MODE_COUNT
      );
      boolean reverse = localId >= EnergyFaceMenu.FACE_MODE_COUNT;
      EnergyFaceMode mode = itemEntity.cycleRelativeItemFaceMode(face, reverse);
      this.syncedItemModes[face.ordinal()] = mode;
    } else if (
      id >= EnergyFaceMenu.FLUID_BUTTON_OFFSET &&
      id < EnergyFaceMenu.FLUID_BUTTON_OFFSET + EnergyFaceMenu.FACE_MODE_COUNT * 2
    ) {
      if (fluidEntity == null) {
        return false;
      }
      int localId = id - EnergyFaceMenu.FLUID_BUTTON_OFFSET;
      EnergyRelativeFace face = EnergyRelativeFace.byOrdinal(
        localId % EnergyFaceMenu.FACE_MODE_COUNT
      );
      boolean reverse = localId >= EnergyFaceMenu.FACE_MODE_COUNT;
      EnergyFaceMode mode = fluidEntity.cycleRelativeFluidFaceMode(face, reverse);
      this.syncedFluidModes[face.ordinal()] = mode;
    } else {
      return false;
    }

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
