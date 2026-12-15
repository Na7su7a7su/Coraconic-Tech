/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.block.transfer;

import aestastel.coraconic.common.blockentity.transfer.TransferRelayBlockEntity;
import aestastel.coraconic.common.transfer.TransferNodeProfile;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 中继子方块：上下对称的悬空科幻晶核结构，无内部缓存，连接范围 48 格；
 * 仅当周围存在完整方块时会在对应方向（共六向）生成固定支架。
 *
 * <p>Transfer Relay block: vertically symmetric floating relay core with no
 * buffer, 48-block range, and six-way dynamic mounting struts.
 */
public class TransferRelayBlock extends AbstractFloatingTransferNodeBlock {

  private static final VoxelShape CORE_SHAPE = Shapes.or(
    Block.box(4.5D, 4.0D, 4.5D, 11.5D, 12.0D, 11.5D),
    Block.box(6.0D, 3.0D, 6.0D, 10.0D, 13.0D, 10.0D)
  );

  public TransferRelayBlock(
    Properties properties,
    Supplier<BlockEntityType<?>> typeSupplier,
    TransferNodeProfile profile
  ) {
    super(properties, typeSupplier, profile);
  }

  @Override
  protected VoxelShape coreShape() {
    return CORE_SHAPE;
  }

  @Override
  public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
    return new TransferRelayBlockEntity(
      getBlockEntityType(),
      pos,
      state,
      transferProfile()
    );
  }
}
