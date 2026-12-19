/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.mining.active;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import org.jetbrains.annotations.Nullable;

/** 单条采矿过滤规则。 */
public record MinerFilterEntry(
  MinerFilterType type,
  String value,
  boolean enabled
) {
  public static final Codec<MinerFilterEntry> CODEC = RecordCodecBuilder.create(
    instance ->
      instance
        .group(
          Codec.STRING
            .xmap(MinerFilterType::byName, MinerFilterType::id)
            .fieldOf("type")
            .forGetter(MinerFilterEntry::type),
          Codec.STRING.fieldOf("value").forGetter(MinerFilterEntry::value),
          Codec.BOOL
            .optionalFieldOf("enabled", true)
            .forGetter(MinerFilterEntry::enabled)
        )
        .apply(instance, MinerFilterEntry::new)
  );

  public static final StreamCodec<RegistryFriendlyByteBuf, MinerFilterEntry>
    STREAM_CODEC = StreamCodec.composite(
      ByteBufCodecs.VAR_INT.map(
        idx -> MinerFilterType.values()[Math.floorMod(idx, MinerFilterType.values().length)],
        Enum::ordinal
      ),
      MinerFilterEntry::type,
      ByteBufCodecs.STRING_UTF8,
      MinerFilterEntry::value,
      ByteBufCodecs.BOOL,
      MinerFilterEntry::enabled,
      MinerFilterEntry::new
    );

  public MinerFilterEntry {
    type = type == null ? MinerFilterType.TAG : type;
    value = value == null ? "" : value.trim();
  }

  public static MinerFilterEntry tag(String tagId) {
    String clean = tagId == null ? "" : tagId.trim();
    if (clean.startsWith("#")) {
      clean = clean.substring(1).trim();
    }
    return new MinerFilterEntry(MinerFilterType.TAG, clean, true);
  }

  public static MinerFilterEntry block(Block block) {
    ResourceLocation key = BuiltInRegistries.BLOCK.getKey(block);
    return new MinerFilterEntry(MinerFilterType.ITEM_STACK, key.toString(), true);
  }

  public static @Nullable MinerFilterEntry fromGhostStack(ItemStack stack) {
    if (stack.isEmpty()) {
      return null;
    }
    if (stack.getItem() instanceof BlockItem blockItem) {
      Block block = blockItem.getBlock();
      if (block != Blocks.AIR) {
        return block(block);
      }
    }
    return null;
  }

  public static MinerFilterEntry modId(String namespace) {
    return new MinerFilterEntry(
      MinerFilterType.MOD_ID,
      namespace == null ? "" : namespace.trim().toLowerCase(java.util.Locale.ROOT),
      true
    );
  }

  public MinerFilterEntry withEnabled(boolean nextEnabled) {
    return new MinerFilterEntry(this.type, this.value, nextEnabled);
  }

  public CompoundTag saveToTag() {
    CompoundTag tag = new CompoundTag();
    tag.putString("Type", this.type.id());
    tag.putString("Value", this.value);
    tag.putBoolean("Enabled", this.enabled);
    return tag;
  }

  public static MinerFilterEntry loadFromTag(CompoundTag tag) {
    return new MinerFilterEntry(
      MinerFilterType.byName(tag.getString("Type")),
      tag.getString("Value"),
      !tag.contains("Enabled") || tag.getBoolean("Enabled")
    );
  }
}
