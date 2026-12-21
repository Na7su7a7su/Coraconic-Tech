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
import java.util.Optional;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;

/**
 * 装备套件中单个已安装增强系统的持久化条目。
 */
public record InstalledAugmentEntry(
  ResourceLocation augmentId,
  int count,
  boolean enabled
) {
  public static final Codec<InstalledAugmentEntry> CODEC =
    RecordCodecBuilder.create(instance ->
      instance
        .group(
          ResourceLocation.CODEC
            .fieldOf("augment_id")
            .forGetter(InstalledAugmentEntry::augmentId),
          Codec.INT
            .optionalFieldOf("count", 1)
            .forGetter(InstalledAugmentEntry::count),
          Codec.BOOL
            .optionalFieldOf("enabled", true)
            .forGetter(InstalledAugmentEntry::enabled)
        )
        .apply(instance, InstalledAugmentEntry::new)
    );

  public static final Codec<Optional<InstalledAugmentEntry>> OPTIONAL_CODEC =
    CODEC.optionalFieldOf("entry").codec();

  public static final StreamCodec<ByteBuf, InstalledAugmentEntry> STREAM_CODEC =
    StreamCodec.composite(
      ResourceLocation.STREAM_CODEC,
      InstalledAugmentEntry::augmentId,
      ByteBufCodecs.VAR_INT,
      InstalledAugmentEntry::count,
      ByteBufCodecs.BOOL,
      InstalledAugmentEntry::enabled,
      InstalledAugmentEntry::new
    );

  public InstalledAugmentEntry {
    count = Math.max(1, count);
  }

  public InstalledAugmentEntry(ResourceLocation augmentId) {
    this(augmentId, 1, true);
  }

  public InstalledAugmentEntry(ResourceLocation augmentId, boolean enabled) {
    this(augmentId, 1, enabled);
  }

  public InstalledAugmentEntry withEnabled(boolean enabled) {
    return this.enabled == enabled
      ? this
      : new InstalledAugmentEntry(this.augmentId, this.count, enabled);
  }
}
