/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.suite;

import aestastel.coraconic.common.item.ModDataComponents;
import aestastel.coraconic.common.item.ModItems;
import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import java.util.Locale;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * 套件主系统材料阶梯：核龙（4 槽）→ 腾龙（8 槽）→ 烬龙（12 槽）→ 穹龙（12 槽，部分数值模块 4× 增幅）。
 */
public enum SuiteMaterialTier implements StringRepresentable {
  CORACONIC("coraconic", 0, 4, 60, 12_000L, 200L, 0xECAA4D, 1),
  AVIRACONIC("aviraconic", 1, 8, 100, 50_000L, 500L, 0x54D2CA, 1),
  EMBERACONIC("emberaconic", 2, 12, 160, 160_000L, 1_000L, 0xE05C4F, 1),
  ASTRACONIC("astraconic", 3, 12, 200, 640_000L, 3_200L, 0xA8F532, 4);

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
  private final int augmentAmplifier;

  SuiteMaterialTier(
    String id,
    int levelIndex,
    int slotCount,
    int installTicks,
    long installEnergyTotal,
    long energyPerTick,
    int colorRgb,
    int augmentAmplifier
  ) {
    this.id = id;
    this.levelIndex = levelIndex;
    this.slotCount = slotCount;
    this.installTicks = installTicks;
    this.installEnergyTotal = installEnergyTotal;
    this.energyPerTick = energyPerTick;
    this.colorRgb = colorRgb;
    this.augmentAmplifier = augmentAmplifier;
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

  public int augmentAmplifier() {
    return this.augmentAmplifier;
  }

  public static int augmentAmplifierOf(@Nullable ItemStack stack) {
    if (stack == null || stack.isEmpty()) {
      return 1;
    }
    EquipmentSuiteData data = stack.get(ModDataComponents.EQUIPMENT_SUITE.get());
    return data == null ? 1 : data.coreTier().augmentAmplifier();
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
      case ASTRACONIC -> ModItems.ASTRACONIC_SUITE_KIT.get();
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
