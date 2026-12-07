/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.energy;

import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.neoforged.neoforge.energy.IEnergyStorage;
import org.jetbrains.annotations.Nullable;

/**
 * 相对面能量模式与能力视图的共享状态持有器。
 *
 * <p>集中维护六个相对面的模式数组、NBT 读写以及按世界面索引的
 * {@link EnergyFaceStorage} 包装器，避免每个方块实体重复编写相同代码。
 *
 * <p>Shared state holder for per-relative-face energy modes and capability
 * wrappers, eliminating duplicate mode arrays and NBT serialization across
 * block entities.
 */
public final class EnergyFaceModeHolder {

  public static final String TAG_KEY = "face_modes";

  private final EnergyFaceMode[] modes = new EnergyFaceMode[EnergyRelativeFace.COUNT];
  private final IEnergyStorage[] sideStorages = new IEnergyStorage[6];
  private final IEnergyStorage nullSideStorage;
  private final Supplier<EnergyFaceMode> defaultModeSupplier;
  private final Predicate<EnergyFaceMode> modeAllowed;
  private final Runnable markDirty;

  public EnergyFaceModeHolder(
    EnergyFaceConfigurable config,
    EnergyFaceMode defaultMode,
    Predicate<EnergyFaceMode> modeAllowed,
    Function<Direction, IEnergyStorage> delegateForSide,
    IEnergyStorage nullDelegate,
    Runnable markDirty
  ) {
    this(
      config,
      () -> defaultMode,
      modeAllowed,
      delegateForSide,
      nullDelegate,
      markDirty
    );
  }

  public EnergyFaceModeHolder(
    EnergyFaceConfigurable config,
    Supplier<EnergyFaceMode> defaultModeSupplier,
    Predicate<EnergyFaceMode> modeAllowed,
    Function<Direction, IEnergyStorage> delegateForSide,
    IEnergyStorage nullDelegate,
    Runnable markDirty
  ) {
    this.defaultModeSupplier = defaultModeSupplier;
    this.modeAllowed = modeAllowed;
    this.markDirty = markDirty;

    EnergyFaceMode initialDefault = defaultModeSupplier.get();
    for (EnergyRelativeFace face : EnergyRelativeFace.values()) {
      this.modes[face.ordinal()] = initialDefault;
    }
    for (Direction side : Direction.values()) {
      this.sideStorages[side.get3DDataValue()] = new EnergyFaceStorage(
        delegateForSide.apply(side),
        config,
        side
      );
    }
    this.nullSideStorage = new EnergyFaceStorage(nullDelegate, config, null);
  }

  /**
   * 构造内部共享单一 {@link IEnergyStorage} 的状态持有器（所有加工机器与热力发电机使用）。
   *
   * <p>Creates a holder backed by a single internal {@link IEnergyStorage} on all sides.
   */
  public EnergyFaceModeHolder(
    EnergyFaceConfigurable config,
    EnergyFaceMode defaultMode,
    Predicate<EnergyFaceMode> modeAllowed,
    IEnergyStorage backingStorage,
    Runnable markDirty
  ) {
    this(
      config,
      defaultMode,
      modeAllowed,
      side -> backingStorage,
      backingStorage,
      markDirty
    );
  }

  public EnergyFaceModeHolder(
    EnergyFaceConfigurable config,
    Supplier<EnergyFaceMode> defaultModeSupplier,
    Predicate<EnergyFaceMode> modeAllowed,
    IEnergyStorage backingStorage,
    Runnable markDirty
  ) {
    this(
      config,
      defaultModeSupplier,
      modeAllowed,
      side -> backingStorage,
      backingStorage,
      markDirty
    );
  }

  /**
   * 构造仅允许输入或阻断、默认输入的状态持有器（所有加工机器共用）。
   *
   * <p>Creates a holder for processing machines that defaults to INPUT and only
   * allows INPUT or BLOCKED.
   */
  public static EnergyFaceModeHolder inputOnly(
    EnergyFaceConfigurable config,
    IEnergyStorage backingStorage,
    Runnable markDirty
  ) {
    return new EnergyFaceModeHolder(
      config,
      EnergyFaceMode.INPUT,
      mode -> mode == EnergyFaceMode.INPUT || mode == EnergyFaceMode.BLOCKED,
      backingStorage,
      markDirty
    );
  }

  public EnergyFaceMode get(EnergyRelativeFace face) {
    EnergyFaceMode mode = this.modes[face.ordinal()];
    return mode == null || !this.modeAllowed.test(mode)
      ? getDefaultMode()
      : mode;
  }

  public void set(EnergyRelativeFace face, EnergyFaceMode mode) {
    EnergyFaceMode sanitized = this.modeAllowed.test(mode)
      ? mode
      : getDefaultMode();
    if (this.modes[face.ordinal()] != sanitized) {
      this.modes[face.ordinal()] = sanitized;
      this.markDirty.run();
    }
  }

  public EnergyFaceMode getDefaultMode() {
    return this.defaultModeSupplier.get();
  }

  public boolean allowsMode(EnergyFaceMode mode) {
    return this.modeAllowed.test(mode);
  }

  public IEnergyStorage getStorageForSide(@Nullable Direction side) {
    return side == null
      ? this.nullSideStorage
      : this.sideStorages[side.get3DDataValue()];
  }

  public boolean hasNonDefault() {
    EnergyFaceMode fallback = getDefaultMode();
    for (EnergyRelativeFace face : EnergyRelativeFace.values()) {
      if (get(face) != fallback) {
        return true;
      }
    }
    return false;
  }

  public void save(CompoundTag tag) {
    int[] raw = new int[EnergyRelativeFace.COUNT];
    for (EnergyRelativeFace face : EnergyRelativeFace.values()) {
      raw[face.ordinal()] = get(face).ordinal();
    }
    tag.putIntArray(TAG_KEY, raw);
  }

  public void load(CompoundTag tag) {
    if (!tag.contains(TAG_KEY)) {
      resetToDefault();
      return;
    }
    int[] raw = tag.getIntArray(TAG_KEY);
    if (raw.length != EnergyRelativeFace.COUNT) {
      resetToDefault();
      return;
    }
    EnergyFaceMode[] values = EnergyFaceMode.values();
    EnergyFaceMode fallback = getDefaultMode();
    for (EnergyRelativeFace face : EnergyRelativeFace.values()) {
      int ordinal = raw[face.ordinal()];
      EnergyFaceMode candidate =
        ordinal >= 0 && ordinal < values.length
          ? values[ordinal]
          : fallback;
      this.modes[face.ordinal()] = this.modeAllowed.test(candidate)
        ? candidate
        : fallback;
    }
  }

  private void resetToDefault() {
    EnergyFaceMode fallback = getDefaultMode();
    for (EnergyRelativeFace face : EnergyRelativeFace.values()) {
      this.modes[face.ordinal()] = fallback;
    }
  }
}
