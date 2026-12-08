/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.item;

import aestastel.coraconic.common.energy.EnergyFaceMode;
import aestastel.coraconic.common.energy.EnergyRelativeFace;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.Nullable;

/**
 * 相对面物品模式与能力视图的共享状态持有器。
 *
 * <p>集中维护六个相对面的物品模式数组、NBT 读写以及按世界面索引的
 * {@link ItemFaceStorage} 包装器。
 *
 * <p>Shared state holder for per-relative-face item I/O modes, NBT
 * persistence, and {@link ItemFaceStorage} capability wrappers.
 */
public final class ItemFaceModeHolder {

  public static final String TAG_KEY = "item_face_modes";

  private final EnergyFaceMode[] modes =
    new EnergyFaceMode[EnergyRelativeFace.COUNT];
  private final IItemHandler[] sideHandlers = new IItemHandler[6];
  private final IItemHandler nullSideHandler;
  private final EnergyFaceMode defaultMode;
  private final Runnable markDirty;

  public ItemFaceModeHolder(
    ItemFaceConfigurable config,
    EnergyFaceMode defaultMode,
    IItemHandler backingInventory,
    int inputStart,
    int inputCount,
    int outputStart,
    int outputCount,
    Runnable markDirty
  ) {
    this(
      config,
      defaultMode,
      backingInventory,
      inputStart,
      inputCount,
      outputStart,
      outputCount,
      false,
      markDirty
    );
  }

  public ItemFaceModeHolder(
    ItemFaceConfigurable config,
    EnergyFaceMode defaultMode,
    IItemHandler backingInventory,
    int inputStart,
    int inputCount,
    int outputStart,
    int outputCount,
    boolean extractInvalidInputs,
    Runnable markDirty
  ) {
    this.defaultMode = defaultMode;
    this.markDirty = markDirty;
    for (EnergyRelativeFace face : EnergyRelativeFace.values()) {
      this.modes[face.ordinal()] = defaultMode;
    }
    for (Direction side : Direction.values()) {
      this.sideHandlers[side.get3DDataValue()] = new ItemFaceStorage(
        backingInventory,
        config,
        side,
        inputStart,
        inputCount,
        outputStart,
        outputCount,
        extractInvalidInputs
      );
    }
    this.nullSideHandler = new ItemFaceStorage(
      backingInventory,
      config,
      null,
      inputStart,
      inputCount,
      outputStart,
      outputCount,
      extractInvalidInputs
    );
  }

  public EnergyFaceMode get(EnergyRelativeFace face) {
    return this.modes[face.ordinal()];
  }

  public void set(EnergyRelativeFace face, EnergyFaceMode mode) {
    if (this.modes[face.ordinal()] == mode) {
      return;
    }
    this.modes[face.ordinal()] = mode;
    this.markDirty.run();
  }

  public EnergyFaceMode getDefaultMode() {
    return this.defaultMode;
  }

  public IItemHandler getHandlerForSide(@Nullable Direction side) {
    return side == null
      ? this.nullSideHandler
      : this.sideHandlers[side.get3DDataValue()];
  }

  public boolean hasNonDefaultModes() {
    for (EnergyFaceMode mode : this.modes) {
      if (mode != this.defaultMode) {
        return true;
      }
    }
    return false;
  }

  public void save(CompoundTag tag) {
    if (!hasNonDefaultModes()) {
      return;
    }
    int[] values = new int[EnergyRelativeFace.COUNT];
    for (int i = 0; i < EnergyRelativeFace.COUNT; i++) {
      values[i] = this.modes[i].ordinal();
    }
    tag.putIntArray(TAG_KEY, values);
  }

  public void load(CompoundTag tag) {
    for (EnergyRelativeFace face : EnergyRelativeFace.values()) {
      this.modes[face.ordinal()] = this.defaultMode;
    }
    if (!tag.contains(TAG_KEY, Tag.TAG_INT_ARRAY)) {
      return;
    }
    int[] values = tag.getIntArray(TAG_KEY);
    for (int i = 0; i < Math.min(values.length, EnergyRelativeFace.COUNT); i++) {
      this.modes[i] = EnergyFaceMode.byOrdinal(values[i]);
    }
  }
}
