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
import org.jetbrains.annotations.Nullable;

/**
 * 无线转运节点端点标识：由方块坐标与可选的端子贴面方向组成。
 *
 * <p>普通单节点（中继子 / 无线发信子 / 远程转发子）的 {@code face} 为 {@code null}；
 * 多面普通端子内的具体端子部件使用其朝向（即 {@code TransferTerminalBlock.FACING}）区分同格不同面。
 */
public record TransferLinkEndpoint(BlockPos pos, @Nullable Direction face) {

  private static final String POS_TAG = "p";
  private static final String FACE_TAG = "f";

  public TransferLinkEndpoint(BlockPos pos, @Nullable Direction face) {
    this.pos = pos.immutable();
    this.face = face;
  }

  public static TransferLinkEndpoint of(BlockPos pos) {
    return new TransferLinkEndpoint(pos, null);
  }

  public static TransferLinkEndpoint of(
    BlockPos pos,
    @Nullable Direction face
  ) {
    return new TransferLinkEndpoint(pos, face);
  }

  public boolean matchesPos(BlockPos otherPos) {
    return this.pos.equals(otherPos);
  }

  public CompoundTag saveToTag() {
    CompoundTag tag = new CompoundTag();
    tag.putLong(POS_TAG, this.pos.asLong());
    if (this.face != null) {
      tag.putByte(FACE_TAG, (byte) this.face.get3DDataValue());
    }
    return tag;
  }

  public static TransferLinkEndpoint loadFromTag(CompoundTag tag) {
    BlockPos pos = BlockPos.of(tag.getLong(POS_TAG));
    Direction face = tag.contains(FACE_TAG)
      ? Direction.from3DDataValue(tag.getByte(FACE_TAG) & 0xFF)
      : null;
    return new TransferLinkEndpoint(pos, face);
  }
}
