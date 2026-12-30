/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.config;

import net.neoforged.neoforge.common.ModConfigSpec;
import org.jetbrains.annotations.Nullable;

/**
 * 核龙科技服务端配置（{@code coraconic-server.toml}）。
 */
public final class CoraconicServerConfig {

  public static final ModConfigSpec SPEC;
  public static final ModConfigSpec.BooleanValue ALLOW_FUSION_MELTDOWN;
  public static final ModConfigSpec.DoubleValue FUSION_OUTPUT_MULTIPLIER;

  private static volatile @Nullable Boolean testMeltdownOverride = null;

  static {
    ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
    builder.push("coraconic");
    ALLOW_FUSION_MELTDOWN = builder
      .comment(
        "Whether stability reaching 0% in the Neutrino Singularity Fusion Reactor triggers an irreversible 2-minute emergency shield evacuation followed by a 48-block singularity shockwave (true), or a safe 60-second emergency quench shutdown (false)."
      )
      .define("allowFusionMeltdown", true);
    FUSION_OUTPUT_MULTIPLIER = builder
      .comment(
        "Global output multiplier for the Neutrino Singularity Fusion Reactor."
      )
      .defineInRange("fusionOutputMultiplier", 1.0D, 0.1D, 100.0D);
    builder.pop();
    SPEC = builder.build();
  }

  private CoraconicServerConfig() {}

  public static boolean allowFusionMeltdown() {
    Boolean override = testMeltdownOverride;
    if (override != null) {
      return override;
    }
    try {
      return ALLOW_FUSION_MELTDOWN.get();
    } catch (IllegalStateException ignored) {
      return true;
    }
  }

  public static double fusionOutputMultiplier() {
    try {
      return FUSION_OUTPUT_MULTIPLIER.get();
    } catch (IllegalStateException ignored) {
      return 1.0D;
    }
  }

  /**
   * 仅供 GameTest 确定性测试两种配置分支使用，测试结束必须传 {@code null} 复位。
   */
  public static void setTestMeltdownOverride(@Nullable Boolean value) {
    testMeltdownOverride = value;
  }
}
