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
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 中继子方块：居中小型科幻中继支柱，无内部缓存，连接范围 48 格。
 *
 * <p>Transfer Relay block: centered compact relay pylon with no buffer and a
 * 48-block connection range.
 */
public class TransferRelayBlock extends AbstractTransferNodeBlock {

  private static final VoxelShape SHAPE = Shapes.or(
    Block.box(5.0D, 0.0D, 5.0D, 11.0D, 2.0D, 11.0D),
    Block.box(6.0D, 2.0D, 6.0D, 10.0D, 9.0D, 10.0D),
    Block.box(5.0D, 9.0D, 5.0D, 11.0D, 14.0D, 11.0D)
  );

  public TransferRelayBlock(
    Properties properties,
    Supplier<BlockEntityType<?>> typeSupplier,
    TransferNodeProfile profile
  ) {
    super(properties, typeSupplier, profile);
  }

  @Override
  protected VoxelShape getShape(
    BlockState state,
    BlockGetter level,
    BlockPos pos,
    CollisionContext context
  ) {
    return SHAPE;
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
