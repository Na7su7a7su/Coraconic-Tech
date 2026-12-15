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
import aestastel.coraconic.common.transfer.TransferTargetFace;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 无线发信子方块实体：维护绑定的外部能力目标面列表及持久化状态。
 *
 * <p>Transfer Emitter block entity (bufferless), persisting external bound
 * capability target faces in NBT and syncing them to clients.
 */
public class TransferEmitterBlockEntity
  extends AbstractTransferNodeBlockEntity
{

  private static final String TARGET_FACES_TAG = "target_faces";

  private final List<TransferTargetFace> targetFaces = new ArrayList<>();

  public TransferEmitterBlockEntity(
    BlockEntityType<?> type,
    BlockPos pos,
    BlockState state,
    TransferNodeProfile profile
  ) {
    super(type, pos, state, profile);
  }

  public List<TransferTargetFace> getTargetFaces() {
    return Collections.unmodifiableList(this.targetFaces);
  }

  public int getTargetFaceCount() {
    return this.targetFaces.size();
  }

  public boolean hasTargetFace(TransferTargetFace targetFace) {
    return this.targetFaces.contains(targetFace);
  }

  public void addTargetFaceInternal(TransferTargetFace targetFace) {
    if (!this.targetFaces.contains(targetFace)) {
      this.targetFaces.add(targetFace);
      markSynced();
    }
  }

  public void removeTargetFaceInternal(TransferTargetFace targetFace) {
    if (this.targetFaces.remove(targetFace)) {
      markSynced();
    }
  }

  @Override
  public void unlinkAllNodes() {
    this.targetFaces.clear();
    super.unlinkAllNodes();
  }

  @Override
  public void saveAdditional(
    CompoundTag tag,
    HolderLookup.Provider registries
  ) {
    super.saveAdditional(tag, registries);
    if (!this.targetFaces.isEmpty()) {
      ListTag list = new ListTag();
      for (TransferTargetFace target : this.targetFaces) {
        list.add(target.save());
      }
      tag.put(TARGET_FACES_TAG, list);
    }
  }

  @Override
  public void loadAdditional(
    CompoundTag tag,
    HolderLookup.Provider registries
  ) {
    super.loadAdditional(tag, registries);
    this.targetFaces.clear();
    if (tag.contains(TARGET_FACES_TAG, Tag.TAG_LIST)) {
      ListTag list = tag.getList(TARGET_FACES_TAG, Tag.TAG_COMPOUND);
      for (int i = 0; i < list.size(); i++) {
        this.targetFaces.add(TransferTargetFace.load(list.getCompound(i)));
      }
    }
  }
}
