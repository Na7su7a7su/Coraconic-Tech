/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.mining.voidextractor;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

/**
 * 数据包驱动的虚空提矿维度矿池定义。
 */
public record VoidMiningPool(
  ResourceLocation dimension,
  List<Entry> entries
) {
  public record Entry(
    ResourceLocation oreBlock,
    ResourceLocation normalDrop,
    String minTierId,
    int weight,
    int minCount,
    int maxCount
  ) {
    public static final Codec<Entry> CODEC = RecordCodecBuilder.create(
      instance ->
        instance
          .group(
            ResourceLocation.CODEC.fieldOf("ore_block").forGetter(Entry::oreBlock),
            ResourceLocation.CODEC.fieldOf("normal_drop").forGetter(Entry::normalDrop),
            Codec.STRING
              .optionalFieldOf("min_tier", "primitive")
              .forGetter(Entry::minTierId),
            Codec.INT.fieldOf("weight").forGetter(Entry::weight),
            Codec.INT.optionalFieldOf("min_count", 1).forGetter(Entry::minCount),
            Codec.INT.optionalFieldOf("max_count", 1).forGetter(Entry::maxCount)
          )
          .apply(instance, Entry::new)
    );

    public VoidExtractorProfile minProfile() {
      return VoidExtractorProfile.byId(this.minTierId);
    }

    public boolean isUnlockedFor(VoidExtractorProfile profile) {
      return profile.tierLevel() >= minProfile().tierLevel();
    }

    public Item resolveNormalItem() {
      return BuiltInRegistries.ITEM.getOptional(this.normalDrop).orElse(Items.AIR);
    }

    public Item resolveOreBlockItem() {
      return BuiltInRegistries.ITEM.getOptional(this.oreBlock).orElse(Items.AIR);
    }

    public boolean isValidRuntimeEntry() {
      return (
        this.weight > 0 &&
        this.minCount > 0 &&
        this.maxCount >= this.minCount &&
        resolveNormalItem() != Items.AIR &&
        resolveOreBlockItem() != Items.AIR
      );
    }
  }

  public static final Codec<VoidMiningPool> CODEC = RecordCodecBuilder.create(
    instance ->
      instance
        .group(
          ResourceLocation.CODEC.fieldOf("dimension").forGetter(VoidMiningPool::dimension),
          Entry.CODEC.listOf().fieldOf("entries").forGetter(VoidMiningPool::entries)
        )
        .apply(instance, VoidMiningPool::new)
  );

  public static final VoidMiningPool EMPTY = new VoidMiningPool(
    ResourceLocation.withDefaultNamespace("overworld"),
    List.of()
  );

  /**
   * 过滤出对指定主核等级已解锁且注册表物品合法的矿池条目。
   */
  public List<Entry> unlockedEntries(VoidExtractorProfile profile) {
    List<Entry> result = new ArrayList<>();
    for (Entry entry : this.entries) {
      if (entry.isUnlockedFor(profile) && entry.isValidRuntimeEntry()) {
        result.add(entry);
      }
    }
    return Collections.unmodifiableList(result);
  }
}
