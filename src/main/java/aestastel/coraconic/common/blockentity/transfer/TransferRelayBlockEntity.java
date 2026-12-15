/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.blockentity.transfer;

import aestastel.coraconic.common.transfer.TransferNodeProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 中继子方块实体（Phase 1 骨架：无内部缓存）。
 *
 * <p>Transfer Relay block entity skeleton (bufferless).
 */
public class TransferRelayBlockEntity extends AbstractTransferNodeBlockEntity {

  public TransferRelayBlockEntity(
    BlockEntityType<?> type,
    BlockPos pos,
    BlockState state,
    TransferNodeProfile profile
  ) {
    super(type, pos, state, profile);
  }
}
