/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.fluid;

import aestastel.coraconic.common.energy.EnergyFaceMode;
import aestastel.coraconic.common.energy.EnergyRelativeFace;
import java.util.function.Predicate;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import org.jetbrains.annotations.Nullable;

/**
 * 相对面流体模式与能力视图的共享状态持有器。
 *
 * <p>集中维护六个相对面的流体模式数组、NBT 读写以及按世界面索引的
 * {@link FluidFaceStorage} 包装器。
 *
 * <p>Shared state holder for per-relative-face fluid I/O modes, NBT
 * persistence, and {@link FluidFaceStorage} capability wrappers.
 */
public final class FluidFaceModeHolder {

  public static final String TAG_KEY = "fluid_face_modes";

  private final EnergyFaceMode[] modes =
    new EnergyFaceMode[EnergyRelativeFace.COUNT];
  private final IFluidHandler[] sideHandlers = new IFluidHandler[6];
  private final IFluidHandler nullSideHandler;
  private final EnergyFaceMode defaultMode;
  private final Predicate<EnergyFaceMode> modeAllowed;
  private final Runnable markDirty;

  public FluidFaceModeHolder(
    FluidIOConfigurable config,
    EnergyFaceMode defaultMode,
    Predicate<EnergyFaceMode> modeAllowed,
    IFluidHandler backingHandler,
    Runnable markDirty
  ) {
    this.defaultMode = defaultMode;
    this.modeAllowed = modeAllowed;
    this.markDirty = markDirty;
    for (EnergyRelativeFace face : EnergyRelativeFace.values()) {
      this.modes[face.ordinal()] = defaultMode;
    }
    for (Direction side : Direction.values()) {
      this.sideHandlers[side.get3DDataValue()] = new FluidFaceStorage(
        backingHandler,
        config,
        side
      );
    }
    this.nullSideHandler = new FluidFaceStorage(backingHandler, config, null);
  }

  /**
   * 构造仅允许输入或阻断、默认输入的状态持有器。
   *
   * <p>Creates a holder that defaults to INPUT and only allows INPUT or BLOCKED.
   */
  public static FluidFaceModeHolder inputOnly(
    FluidIOConfigurable config,
    IFluidHandler backingHandler,
    Runnable markDirty
  ) {
    return new FluidFaceModeHolder(
      config,
      EnergyFaceMode.INPUT,
      mode -> mode == EnergyFaceMode.INPUT || mode == EnergyFaceMode.BLOCKED,
      backingHandler,
      markDirty
    );
  }

  /**
   * 构造仅允许输出或阻断、默认输出的状态持有器。
   *
   * <p>Creates a holder that defaults to OUTPUT and only allows OUTPUT or BLOCKED.
   */
  public static FluidFaceModeHolder outputOnly(
    FluidIOConfigurable config,
    IFluidHandler backingHandler,
    Runnable markDirty
  ) {
    return new FluidFaceModeHolder(
      config,
      EnergyFaceMode.OUTPUT,
      mode -> mode == EnergyFaceMode.OUTPUT || mode == EnergyFaceMode.BLOCKED,
      backingHandler,
      markDirty
    );
  }

  public EnergyFaceMode get(EnergyRelativeFace face) {
    EnergyFaceMode mode = this.modes[face.ordinal()];
    return this.modeAllowed.test(mode) ? mode : this.defaultMode;
  }

  public void set(EnergyRelativeFace face, EnergyFaceMode mode) {
    if (!this.modeAllowed.test(mode) || this.modes[face.ordinal()] == mode) {
      return;
    }
    this.modes[face.ordinal()] = mode;
    this.markDirty.run();
  }

  public EnergyFaceMode getDefaultMode() {
    return this.defaultMode;
  }

  public boolean allowsMode(EnergyFaceMode mode) {
    return this.modeAllowed.test(mode);
  }

  public IFluidHandler getHandlerForSide(@Nullable Direction side) {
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
      EnergyFaceMode loaded = EnergyFaceMode.byOrdinal(values[i]);
      this.modes[i] = this.modeAllowed.test(loaded) ? loaded : this.defaultMode;
    }
  }
}
