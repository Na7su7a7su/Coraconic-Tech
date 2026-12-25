/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.transfer;

import aestastel.coraconic.common.blockentity.transfer.AbstractTransferNodeBlockEntity;
import aestastel.coraconic.common.blockentity.transfer.TransferTerminalBlockEntity;
import java.util.Collection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/**
 * 统一封装单个无线转运节点的引用句柄：
 * 既可指向非端子方块实体（中继子 / 无线发信子 / 远程转发子），
 * 也可指向同一方块内某个具体朝向的 {@link TransferTerminalPart}。
 */
public final class TransferNodeRef {

  private final AbstractTransferNodeBlockEntity blockEntity;
  @Nullable
  private final TransferTerminalPart terminalPart;

  private TransferNodeRef(
    AbstractTransferNodeBlockEntity blockEntity,
    @Nullable TransferTerminalPart terminalPart
  ) {
    this.blockEntity = blockEntity;
    this.terminalPart = terminalPart;
  }

  public static @Nullable TransferNodeRef of(
    AbstractTransferNodeBlockEntity node
  ) {
    if (node instanceof TransferTerminalBlockEntity terminal) {
      TransferTerminalPart primary = terminal.getPrimaryTerminal();
      return primary != null ? new TransferNodeRef(terminal, primary) : null;
    }
    return new TransferNodeRef(node, null);
  }

  public static TransferNodeRef of(TransferTerminalPart part) {
    return new TransferNodeRef(part.getOwner(), part);
  }

  public static @Nullable TransferNodeRef resolve(
    Level level,
    TransferLinkEndpoint endpoint
  ) {
    if (level == null || !level.isLoaded(endpoint.pos())) {
      return null;
    }
    if (
      !(level.getBlockEntity(endpoint.pos()) instanceof
        AbstractTransferNodeBlockEntity node)
    ) {
      return null;
    }
    if (node instanceof TransferTerminalBlockEntity terminal) {
      TransferTerminalPart part = endpoint.face() != null
        ? terminal.getTerminal(endpoint.face())
        : terminal.getPrimaryTerminal();
      return part != null ? new TransferNodeRef(terminal, part) : null;
    }
    return new TransferNodeRef(node, null);
  }

  public AbstractTransferNodeBlockEntity blockEntity() {
    return this.blockEntity;
  }

  public @Nullable TransferTerminalPart terminalPart() {
    return this.terminalPart;
  }

  public @Nullable Level level() {
    return this.blockEntity.getLevel();
  }

  public BlockPos pos() {
    return this.blockEntity.getBlockPos();
  }

  public @Nullable Direction face() {
    return this.terminalPart != null ? this.terminalPart.getFacing() : null;
  }

  public TransferLinkEndpoint endpoint() {
    return TransferLinkEndpoint.of(pos(), face());
  }

  public TransferNodeProfile profile() {
    return this.terminalPart != null
      ? this.terminalPart.getProfile()
      : this.blockEntity.getProfile();
  }

  public TransferType transferType() {
    return profile().type();
  }

  public TransferNodeRole role() {
    return profile().role();
  }

  public Collection<TransferLinkEndpoint> getLinkedEndpoints() {
    return this.terminalPart != null
      ? this.terminalPart.getLinkedEndpoints()
      : this.blockEntity.getLinkedEndpoints();
  }

  public int getLinkedNodeCount() {
    return this.terminalPart != null
      ? this.terminalPart.getLinkedNodeCount()
      : this.blockEntity.getLinkedNodeCount();
  }

  public boolean isLinkedTo(TransferLinkEndpoint target) {
    if (this.terminalPart != null) {
      return this.terminalPart.isLinkedTo(target);
    }
    return this.blockEntity.isLinkedTo(target);
  }

  public void addLinkEndpointInternal(TransferLinkEndpoint target) {
    if (this.terminalPart != null) {
      this.terminalPart.addLinkEndpointInternal(target);
    } else {
      this.blockEntity.addLinkEndpointInternal(target);
    }
  }

  public void removeLinkEndpointInternal(TransferLinkEndpoint target) {
    if (this.terminalPart != null) {
      this.terminalPart.removeLinkEndpointInternal(target);
    } else {
      this.blockEntity.removeLinkEndpointInternal(target);
    }
  }

  public void pruneStaleLoadedLinks() {
    if (this.terminalPart != null) {
      this.terminalPart.pruneStaleLoadedLinks();
    } else {
      this.blockEntity.pruneStaleLoadedLinks();
    }
  }
}
