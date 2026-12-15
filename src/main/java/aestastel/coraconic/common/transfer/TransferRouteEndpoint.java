/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.transfer;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/**
 * 路由解析后的无线接收终点描述。
 *
 * <p>Resolved destination endpoint reachable from an INPUT terminal, carrying
 * its dimension, target block coordinate, optional target face (for emitters),
 * and the bottleneck transfer rate along the best discovered path.
 */
public record TransferRouteEndpoint(
  EndpointKind kind,
  ResourceKey<Level> dimension,
  BlockPos targetPos,
  @Nullable Direction targetFace,
  long bottleneckRate
) {
  public enum EndpointKind {
    TERMINAL_OUTPUT,
    EMITTER_TARGET,
  }
}
