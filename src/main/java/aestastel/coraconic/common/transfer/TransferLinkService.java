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
import aestastel.coraconic.common.blockentity.transfer.TransferEmitterBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * 转运传递系统的连接校验、拓扑仲裁与目标面绑定服务。
 *
 * <p>集中执行同类型隔离、中心距判定（{@code min(rangeA, rangeB)}）、无线发信子仅可由
 * 中继子输入、单节点最大连接数及能力暴露检验，并同步维护双向邻接边与拓扑版本。
 *
 * <p>Central validation and mutation service for node-to-node wireless links and
 * emitter target-face bindings.
 */
public final class TransferLinkService {

  private TransferLinkService() {}

  /**
   * 计算两节点之间允许直连的有效半径（格）。
   *
   * <p>Returns the maximum allowed Euclidean center distance between two nodes.
   */
  public static int effectiveRange(
    AbstractTransferNodeBlockEntity a,
    AbstractTransferNodeBlockEntity b
  ) {
    return Math.min(a.getProfile().range(), b.getProfile().range());
  }

  /**
   * 在两个已加载节点之间切换连接状态（未连则建立，已连则断开）。
   *
   * <p>Validates and toggles a bidirectional wireless link between two nodes.
   */
  public static TransferLinkResult toggleNodeLink(
    AbstractTransferNodeBlockEntity source,
    AbstractTransferNodeBlockEntity target
  ) {
    Level sourceLevel = source.getLevel();
    Level targetLevel = target.getLevel();
    if (sourceLevel == null || targetLevel == null) {
      return TransferLinkResult.SOURCE_MISSING;
    }

    BlockPos sourcePos = source.getBlockPos();
    BlockPos targetPos = target.getBlockPos();
    if (sourceLevel.dimension() != targetLevel.dimension()) {
      return TransferLinkResult.DIMENSION_MISMATCH;
    }
    if (sourcePos.equals(targetPos)) {
      return TransferLinkResult.SELF_NODE;
    }
    if (source.getTransferType() != target.getTransferType()) {
      return TransferLinkResult.TYPE_MISMATCH;
    }

    // 已经相连时优先执行解绑，不受距离或数量上限变动阻塞
    source.pruneStaleLoadedLinks();
    target.pruneStaleLoadedLinks();
    if (source.isLinkedTo(targetPos) || target.isLinkedTo(sourcePos)) {
      source.removeLinkInternal(targetPos);
      target.removeLinkInternal(sourcePos);
      TransferNetworkManager.bumpTopologyVersion();
      return TransferLinkResult.UNLINKED;
    }

    // 无线发信子的输入侧仅允许连接中继子
    if (
      !isTopologyPairAllowed(source.getRole(), target.getRole())
    ) {
      return TransferLinkResult.EMITTER_REQUIRES_RELAY;
    }

    int range = effectiveRange(source, target);
    if (sourcePos.distSqr(targetPos) > (double) range * range) {
      return TransferLinkResult.OUT_OF_RANGE;
    }

    if (source.getLinkedNodeCount() >= source.getProfile().maxLinks()) {
      return TransferLinkResult.SOURCE_LINK_LIMIT;
    }
    if (target.getLinkedNodeCount() >= target.getProfile().maxLinks()) {
      return TransferLinkResult.TARGET_LINK_LIMIT;
    }

    source.addLinkInternal(targetPos);
    target.addLinkInternal(sourcePos);
    TransferNetworkManager.bumpTopologyVersion();
    return TransferLinkResult.LINKED;
  }

  /**
   * 检查两角色之间是否允许直接无线互连。
   *
   * <p>当任一端为 {@link TransferNodeRole#EMITTER} 时，另一端必须为
   * {@link TransferNodeRole#RELAY}。
   */
  public static boolean isTopologyPairAllowed(
    TransferNodeRole a,
    TransferNodeRole b
  ) {
    if (a == TransferNodeRole.EMITTER || b == TransferNodeRole.EMITTER) {
      return (
        (a == TransferNodeRole.EMITTER && b == TransferNodeRole.RELAY) ||
        (a == TransferNodeRole.RELAY && b == TransferNodeRole.EMITTER)
      );
    }
    return true;
  }

  /**
   * 为无线发信子切换外部方块目标面的绑定状态（未绑定则校验并绑定，已绑定则解绑）。
   *
   * <p>Toggles an external capability face binding on a {@link TransferEmitterBlockEntity}.
   */
  public static TransferLinkResult toggleEmitterTarget(
    TransferEmitterBlockEntity emitter,
    BlockPos targetPos,
    Direction clickedFace
  ) {
    Level level = emitter.getLevel();
    if (level == null || !level.isLoaded(targetPos)) {
      return TransferLinkResult.SOURCE_MISSING;
    }
    if (emitter.getBlockPos().equals(targetPos)) {
      return TransferLinkResult.SELF_NODE;
    }

    TransferTargetFace binding = new TransferTargetFace(targetPos, clickedFace);
    if (emitter.hasTargetFace(binding)) {
      emitter.removeTargetFaceInternal(binding);
      TransferNetworkManager.bumpTopologyVersion();
      return TransferLinkResult.TARGET_UNBOUND;
    }

    int range = emitter.getProfile().range();
    if (emitter.getBlockPos().distSqr(targetPos) > (double) range * range) {
      return TransferLinkResult.OUT_OF_RANGE;
    }

    if (
      !supportsReceivingCapability(
        level,
        targetPos,
        clickedFace,
        emitter.getTransferType()
      )
    ) {
      return TransferLinkResult.MISSING_CAPABILITY;
    }

    if (emitter.getTargetFaceCount() >= emitter.getProfile().maxTargetFaces()) {
      return TransferLinkResult.TARGET_LIMIT_REACHED;
    }

    emitter.addTargetFaceInternal(binding);
    TransferNetworkManager.bumpTopologyVersion();
    return TransferLinkResult.TARGET_BOUND;
  }

  /**
   * 检查目标方块指定面是否暴露了可接收对应传输类型的 NeoForge 能力。
   *
   * <p>Checks whether {@code targetPos} exposes a receiving capability of
   * {@code type} on {@code face}.
   */
  public static boolean supportsReceivingCapability(
    Level level,
    BlockPos targetPos,
    Direction face,
    TransferType type
  ) {
    if (!level.isLoaded(targetPos)) {
      return false;
    }
    return switch (type) {
      case ENERGY -> {
        IEnergyStorage energy = level.getCapability(
          Capabilities.EnergyStorage.BLOCK,
          targetPos,
          face
        );
        yield energy != null && energy.canReceive();
      }
      case FLUID -> {
        IFluidHandler fluid = level.getCapability(
          Capabilities.FluidHandler.BLOCK,
          targetPos,
          face
        );
        yield fluid != null && fluid.getTanks() > 0;
      }
      case ITEM -> {
        IItemHandler item = level.getCapability(
          Capabilities.ItemHandler.BLOCK,
          targetPos,
          face
        );
        yield item != null && item.getSlots() > 0;
      }
    };
  }
}
