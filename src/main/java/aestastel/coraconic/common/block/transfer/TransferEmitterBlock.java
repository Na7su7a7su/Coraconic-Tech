/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.block.transfer;

import aestastel.coraconic.common.blockentity.transfer.TransferEmitterBlockEntity;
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
 * 无线发信子方块：居中聚焦发射节点，仅由中继子接入，向 32 格内能力面无线发信。
 *
 * <p>Transfer Emitter block: centered wireless injector receiving only from
 * relays and pushing to capability faces within 32 blocks.
 */
public class TransferEmitterBlock extends AbstractTransferNodeBlock {

  private static final VoxelShape SHAPE = Shapes.or(
    Block.box(4.0D, 0.0D, 4.0D, 12.0D, 3.0D, 12.0D),
    Block.box(6.0D, 3.0D, 6.0D, 10.0D, 8.0D, 10.0D),
    Block.box(4.0D, 8.0D, 4.0D, 12.0D, 11.0D, 12.0D),
    Block.box(7.0D, 11.0D, 7.0D, 9.0D, 15.0D, 9.0D)
  );

  public TransferEmitterBlock(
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
    return new TransferEmitterBlockEntity(
      getBlockEntityType(),
      pos,
      state,
      transferProfile()
    );
  }
}
