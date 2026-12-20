/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.suite;

import aestastel.coraconic.common.item.ModItems;
import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import java.util.Locale;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.Item;

/**
 * 套件主系统材料阶梯：核龙（4 槽）→ 腾龙（8 槽）→ 烬龙（12 槽）。
 */
public enum SuiteMaterialTier implements StringRepresentable {
  CORACONIC("coraconic", 0, 4, 60, 12_000L, 200L, 0xECAA4D),
  AVIRACONIC("aviraconic", 1, 8, 100, 50_000L, 500L, 0x54D2CA),
  EMBERACONIC("emberaconic", 2, 12, 160, 160_000L, 1_000L, 0xE05C4F);

  public static final int MAX_AUGMENT_SLOTS = 12;

  public static final Codec<SuiteMaterialTier> CODEC =
    StringRepresentable.fromEnum(SuiteMaterialTier::values);

  public static final StreamCodec<ByteBuf, SuiteMaterialTier> STREAM_CODEC =
    ByteBufCodecs.idMapper(
      ByIdMap.continuous(
        SuiteMaterialTier::levelIndex,
        values(),
        ByIdMap.OutOfBoundsStrategy.ZERO
      ),
      SuiteMaterialTier::levelIndex
    );

  private final String id;
  private final int levelIndex;
  private final int slotCount;
  private final int installTicks;
  private final long installEnergyTotal;
  private final long energyPerTick;
  private final int colorRgb;

  SuiteMaterialTier(
    String id,
    int levelIndex,
    int slotCount,
    int installTicks,
    long installEnergyTotal,
    long energyPerTick,
    int colorRgb
  ) {
    this.id = id;
    this.levelIndex = levelIndex;
    this.slotCount = slotCount;
    this.installTicks = installTicks;
    this.installEnergyTotal = installEnergyTotal;
    this.energyPerTick = energyPerTick;
    this.colorRgb = colorRgb;
  }

  @Override
  public String getSerializedName() {
    return this.id;
  }

  public String id() {
    return this.id;
  }

  public int levelIndex() {
    return this.levelIndex;
  }

  public int slotCount() {
    return this.slotCount;
  }

  public int installTicks() {
    return this.installTicks;
  }

  public long installEnergyTotal() {
    return this.installEnergyTotal;
  }

  public long energyPerTick() {
    return this.energyPerTick;
  }

  public int colorRgb() {
    return this.colorRgb;
  }

  public boolean isHigherThan(SuiteMaterialTier other) {
    return this.levelIndex > other.levelIndex;
  }

  public boolean meetsRequirement(SuiteMaterialTier minRequired) {
    return this.levelIndex >= minRequired.levelIndex;
  }

  public String tooltipTitleKey() {
    return "tooltip.coraconic.suite.title." + this.id;
  }

  public Item kitItem() {
    return switch (this) {
      case CORACONIC -> ModItems.CORACONIC_SUITE_KIT.get();
      case AVIRACONIC -> ModItems.AVIRACONIC_SUITE_KIT.get();
      case EMBERACONIC -> ModItems.EMBERACONIC_SUITE_KIT.get();
    };
  }

  public static SuiteMaterialTier byId(String id) {
    if (id != null) {
      String lower = id.toLowerCase(Locale.ROOT);
      for (SuiteMaterialTier tier : values()) {
        if (tier.id.equals(lower)) {
          return tier;
        }
      }
    }
    return CORACONIC;
  }
}
