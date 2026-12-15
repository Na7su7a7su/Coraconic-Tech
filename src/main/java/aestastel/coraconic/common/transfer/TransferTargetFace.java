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
import net.minecraft.nbt.CompoundTag;

/**
 * 无线发信子绑定的外部目标方块面。
 *
 * <p>Represents a bound external capability target {@code (pos, face)} on a
 * {@code TransferEmitterBlockEntity}.
 */
public record TransferTargetFace(BlockPos pos, Direction face) {

  private static final String POS_KEY = "pos";
  private static final String FACE_KEY = "face";

  public CompoundTag save() {
    CompoundTag tag = new CompoundTag();
    tag.putLong(POS_KEY, this.pos.asLong());
    tag.putInt(FACE_KEY, this.face.get3DDataValue());
    return tag;
  }

  public static TransferTargetFace load(CompoundTag tag) {
    return new TransferTargetFace(
      BlockPos.of(tag.getLong(POS_KEY)),
      Direction.from3DDataValue(tag.getInt(FACE_KEY))
    );
  }
}
