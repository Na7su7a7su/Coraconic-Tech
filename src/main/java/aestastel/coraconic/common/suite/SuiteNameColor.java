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
import java.util.Locale;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;

/**
 * 装备套件物品自定义名称色彩配置：
 * <ul>
 *   <li>{@link Mode#DEFAULT}：保留物品默认名称颜色；</li>
 *   <li>{@link Mode#SOLID}：固定自定义 RGB 纯色；</li>
 *   <li>{@link Mode#RAINBOW_WHOLE}：整体统一循环彩色；</li>
 *   <li>{@link Mode#RAINBOW_WAVE}：逐字滚动彩虹色。</li>
 * </ul>
 */
public record SuiteNameColor(Mode mode, int rgb) {

  public static final SuiteNameColor DEFAULT = new SuiteNameColor(
    Mode.DEFAULT,
    0xFFFFFF
  );

  public static final Codec<SuiteNameColor> CODEC =
    RecordCodecBuilder.create(instance ->
      instance
        .group(
          Mode.CODEC.optionalFieldOf("mode", Mode.DEFAULT).forGetter(
            SuiteNameColor::mode
          ),
          Codec.INT.optionalFieldOf("rgb", 0xFFFFFF).forGetter(
            SuiteNameColor::rgb
          )
        )
        .apply(instance, SuiteNameColor::new)
    );

  public static final StreamCodec<ByteBuf, SuiteNameColor> STREAM_CODEC =
    StreamCodec.composite(
      Mode.STREAM_CODEC,
      SuiteNameColor::mode,
      ByteBufCodecs.INT,
      SuiteNameColor::rgb,
      SuiteNameColor::new
    );

  public SuiteNameColor {
    if (mode == null) {
      mode = Mode.DEFAULT;
    }
    rgb &= 0xFFFFFF;
  }

  public boolean isDefault() {
    return this.mode == Mode.DEFAULT;
  }

  public String hexString() {
    return String.format(Locale.ROOT, "%06X", this.rgb & 0xFFFFFF);
  }

  public static SuiteNameColor solid(int rgb) {
    return new SuiteNameColor(Mode.SOLID, rgb & 0xFFFFFF);
  }

  public enum Mode implements StringRepresentable {
    DEFAULT("default", "gui.coraconic.suite_config.color_mode.default"),
    SOLID("solid", "gui.coraconic.suite_config.color_mode.solid"),
    RAINBOW_WHOLE(
      "rainbow_whole",
      "gui.coraconic.suite_config.color_mode.rainbow_whole"
    ),
    RAINBOW_WAVE(
      "rainbow_wave",
      "gui.coraconic.suite_config.color_mode.rainbow_wave"
    );

    public static final Codec<Mode> CODEC = StringRepresentable.fromEnum(
      Mode::values
    );
    public static final StreamCodec<ByteBuf, Mode> STREAM_CODEC =
      ByteBufCodecs.idMapper(
        id -> values()[Math.floorMod(id, values().length)],
        Mode::ordinal
      );

    private final String serializedName;
    private final String translationKey;

    Mode(String serializedName, String translationKey) {
      this.serializedName = serializedName;
      this.translationKey = translationKey;
    }

    @Override
    public String getSerializedName() {
      return this.serializedName;
    }

    public String translationKey() {
      return this.translationKey;
    }

    public Mode next() {
      Mode[] all = values();
      return all[(this.ordinal() + 1) % all.length];
    }
  }
}
