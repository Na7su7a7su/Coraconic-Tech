/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.mining.active;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** 过滤规则编译与高效匹配器。 */
public final class MinerFilterMatcher {

  private final MinerFilterMode mode;
  private final List<CompiledRule> rules;

  private MinerFilterMatcher(MinerFilterMode mode, List<CompiledRule> rules) {
    this.mode = mode;
    this.rules = rules;
  }

  public static MinerFilterMatcher compile(
    MinerFilterMode mode,
    List<MinerFilterEntry> entries
  ) {
    List<CompiledRule> compiled = new ArrayList<>();
    for (MinerFilterEntry entry : entries) {
      if (!entry.enabled() || entry.value().isBlank()) {
        continue;
      }
      CompiledRule rule = compileEntry(entry);
      if (rule != null) {
        compiled.add(rule);
      }
    }
    return new MinerFilterMatcher(mode, compiled);
  }

  private static @Nullable CompiledRule compileEntry(MinerFilterEntry entry) {
    String raw = entry.value().trim();
    return switch (entry.type()) {
      case TAG -> {
        String clean = raw.startsWith("#") ? raw.substring(1).trim() : raw;
        if (clean.contains("*")) {
          Pattern pattern = globToRegex(clean);
          yield state ->
            state
              .getTags()
              .anyMatch(tag ->
                pattern.matcher(tag.location().toString()).matches()
              );
        }
        ResourceLocation id = ResourceLocation.tryParse(clean);
        if (id == null) {
          yield null;
        }
        TagKey<Block> key = TagKey.create(Registries.BLOCK, id);
        yield state -> state.is(key);
      }
      case ITEM_STACK -> {
        ResourceLocation id = ResourceLocation.tryParse(raw);
        if (id == null) {
          yield null;
        }
        Block block = BuiltInRegistries.BLOCK.getOptional(id).orElse(Blocks.AIR);
        if (block == Blocks.AIR) {
          yield null;
        }
        yield state -> state.is(block);
      }
      case MOD_ID -> {
        String targetNs = raw.toLowerCase(Locale.ROOT);
        yield state ->
          BuiltInRegistries.BLOCK
            .getKey(state.getBlock())
            .getNamespace()
            .equals(targetNs);
      }
    };
  }

  private static Pattern globToRegex(String glob) {
    StringBuilder sb = new StringBuilder("^");
    for (int i = 0; i < glob.length(); i++) {
      char c = glob.charAt(i);
      if (c == '*') {
        sb.append(".*");
      } else if ("\\.[]{}()+-^$|?".indexOf(c) >= 0) {
        sb.append('\\').append(c);
      } else {
        sb.append(c);
      }
    }
    sb.append('$');
    return Pattern.compile(sb.toString());
  }

  public boolean matches(BlockState state) {
    boolean matched = false;
    for (CompiledRule rule : this.rules) {
      if (rule.matches(state)) {
        matched = true;
        break;
      }
    }
    return this.mode == MinerFilterMode.WHITELIST ? matched : !matched;
  }

  @FunctionalInterface
  private interface CompiledRule {
    boolean matches(BlockState state);
  }
}
