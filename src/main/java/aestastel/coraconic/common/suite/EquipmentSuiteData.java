/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.suite;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * 附加在任意适配装备上的套件系统数据组件（{@code coraconic:equipment_suite}）。
 *
 * <p>使用定长可空槽位列表 {@code slots}（长度恒等于 {@code coreTier.slotCount()}），
 * 保留玩家在系统安装器 6 格增强区中的摆放位置。
 */
public record EquipmentSuiteData(
  SuiteMaterialTier coreTier,
  List<Optional<InstalledAugmentEntry>> slots,
  SuiteNameColor nameColor
) {
  public static final Codec<EquipmentSuiteData> CODEC =
    RecordCodecBuilder.create(instance ->
      instance
        .group(
          SuiteMaterialTier.CODEC
            .fieldOf("core_tier")
            .forGetter(EquipmentSuiteData::coreTier),
          InstalledAugmentEntry.OPTIONAL_CODEC
            .listOf()
            .optionalFieldOf("slots", List.of())
            .forGetter(EquipmentSuiteData::slots),
          SuiteNameColor.CODEC
            .optionalFieldOf("name_color", SuiteNameColor.DEFAULT)
            .forGetter(EquipmentSuiteData::nameColor)
        )
        .apply(instance, EquipmentSuiteData::new)
    );

  public static final StreamCodec<ByteBuf, EquipmentSuiteData> STREAM_CODEC =
    StreamCodec.composite(
      SuiteMaterialTier.STREAM_CODEC,
      EquipmentSuiteData::coreTier,
      ByteBufCodecs.optional(InstalledAugmentEntry.STREAM_CODEC)
        .apply(ByteBufCodecs.list(SuiteMaterialTier.MAX_AUGMENT_SLOTS)),
      EquipmentSuiteData::slots,
      SuiteNameColor.STREAM_CODEC,
      EquipmentSuiteData::nameColor,
      EquipmentSuiteData::new
    );

  public EquipmentSuiteData(
    SuiteMaterialTier coreTier,
    List<Optional<InstalledAugmentEntry>> slots
  ) {
    this(coreTier, slots, SuiteNameColor.DEFAULT);
  }

  public EquipmentSuiteData {
    int cap = coreTier.slotCount();
    List<Optional<InstalledAugmentEntry>> normalized = new ArrayList<>(cap);
    if (slots != null) {
      int copyCount = Math.min(cap, slots.size());
      for (int i = 0; i < copyCount; i++) {
        Optional<InstalledAugmentEntry> item = slots.get(i);
        normalized.add(item != null ? item : Optional.empty());
      }
    }
    while (normalized.size() < cap) {
      normalized.add(Optional.empty());
    }
    slots = Collections.unmodifiableList(normalized);
    if (nameColor == null) {
      nameColor = SuiteNameColor.DEFAULT;
    }
  }

  public static EquipmentSuiteData empty(SuiteMaterialTier coreTier) {
    return new EquipmentSuiteData(coreTier, List.of());
  }

  public int maxSlots() {
    return this.coreTier.slotCount();
  }

  public Optional<InstalledAugmentEntry> getSlot(int index) {
    if (index < 0 || index >= this.slots.size()) {
      return Optional.empty();
    }
    return this.slots.get(index);
  }

  public EquipmentSuiteData withSlot(
    int index,
    @Nullable InstalledAugmentEntry entry
  ) {
    if (index < 0 || index >= this.slots.size()) {
      return this;
    }
    List<Optional<InstalledAugmentEntry>> copy = new ArrayList<>(this.slots);
    copy.set(index, Optional.ofNullable(entry));
    return new EquipmentSuiteData(this.coreTier, copy, this.nameColor);
  }

  public EquipmentSuiteData upgradedTo(SuiteMaterialTier newTier) {
    return new EquipmentSuiteData(newTier, this.slots, this.nameColor);
  }

  public EquipmentSuiteData withNameColor(SuiteNameColor color) {
    SuiteNameColor next = color == null ? SuiteNameColor.DEFAULT : color;
    return this.nameColor.equals(next)
      ? this
      : new EquipmentSuiteData(this.coreTier, this.slots, next);
  }

  public EquipmentSuiteData withSlotEnabled(int index, boolean enabled) {
    if (index < 0 || index >= this.slots.size()) {
      return this;
    }
    Optional<InstalledAugmentEntry> existing = this.slots.get(index);
    if (existing.isEmpty() || existing.get().enabled() == enabled) {
      return this;
    }
    List<Optional<InstalledAugmentEntry>> copy = new ArrayList<>(this.slots);
    copy.set(index, Optional.of(existing.get().withEnabled(enabled)));
    return new EquipmentSuiteData(this.coreTier, copy, this.nameColor);
  }

  public EquipmentSuiteData withAllEnabled(boolean enabled) {
    boolean changed = false;
    List<Optional<InstalledAugmentEntry>> copy = new ArrayList<>(
      this.slots.size()
    );
    for (Optional<InstalledAugmentEntry> opt : this.slots) {
      if (opt.isPresent() && opt.get().enabled() != enabled) {
        copy.add(Optional.of(opt.get().withEnabled(enabled)));
        changed = true;
      } else {
        copy.add(opt);
      }
    }
    return changed
      ? new EquipmentSuiteData(this.coreTier, copy, this.nameColor)
      : this;
  }

  public List<InstalledAugmentEntry> installedEntries() {
    List<InstalledAugmentEntry> result = new ArrayList<>();
    for (Optional<InstalledAugmentEntry> slot : this.slots) {
      slot.ifPresent(result::add);
    }
    return Collections.unmodifiableList(result);
  }

  public int installedCount() {
    int count = 0;
    for (Optional<InstalledAugmentEntry> slot : this.slots) {
      if (slot.isPresent()) {
        count++;
      }
    }
    return count;
  }

  public boolean hasAnyAugment() {
    return installedCount() > 0;
  }

  public int countById(ResourceLocation augmentId) {
    int count = 0;
    for (Optional<InstalledAugmentEntry> slot : this.slots) {
      if (slot.isPresent() && slot.get().augmentId().equals(augmentId)) {
        count++;
      }
    }
    return count;
  }
}
