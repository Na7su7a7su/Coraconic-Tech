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
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 无线发信子方块：上下对称的悬空双环谐振发射体，仅由中继子接入，向 32 格内能力面无线发信；
 * 仅当周围存在完整方块时会在对应方向（共六向）生成固定支架。
 *
 * <p>Transfer Emitter block: vertically symmetric floating dual-dish emitter
 * with six-way dynamic mounting struts when adjacent to full blocks.
 */
public class TransferEmitterBlock extends AbstractFloatingTransferNodeBlock {

  private static final VoxelShape CORE_SHAPE = Shapes.or(
    Block.box(3.8D, 3.8D, 3.8D, 12.2D, 12.2D, 12.2D),
    Block.box(6.3D, 1.8D, 6.3D, 9.7D, 14.2D, 9.7D)
  );

  public TransferEmitterBlock(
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
    return new TransferEmitterBlockEntity(
      getBlockEntityType(),
      pos,
      state,
      transferProfile()
    );
  }
}
