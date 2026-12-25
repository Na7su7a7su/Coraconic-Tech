/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.transfer;

import aestastel.coraconic.common.blockentity.transfer.TransferTerminalBlockEntity;
import aestastel.coraconic.common.energy.ModEnergyStorage;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

/**
 * 转运传递系统的本地面推拉与无线轮询分发执行器。
 *
 * <p>严格遵循“先模拟、再扣除、后写入”原则，保障能量、流体与物品在单格、
 * 多路及跨节点速率限制下不会发生丢失或超发。
 *
 * <p>Atomic transfer helpers for attached-face pull/push and round-robin
 * distribution across resolved wireless endpoints.
 */
public final class TransferExecutors {

  private TransferExecutors() {}

  // ==================== 相邻贴附面抽取 / 推送 ====================

  public static void pullEnergyFromAttached(
    Level level,
    BlockPos targetPos,
    Direction targetFace,
    ModEnergyStorage buffer,
    long maxRate
  ) {
    if (!level.isLoaded(targetPos) || maxRate <= 0L) {
      return;
    }
    long space = buffer.getCapacityLong() - buffer.getEnergyStoredLong();
    if (space <= 0L) {
      return;
    }
    IEnergyStorage source = level.getCapability(
      Capabilities.EnergyStorage.BLOCK,
      targetPos,
      targetFace
    );
    if (source == null || !source.canExtract()) {
      return;
    }
    int request = (int) Math.min(Math.min(maxRate, space), Integer.MAX_VALUE);
    int canExtract = source.extractEnergy(request, true);
    if (canExtract <= 0) {
      return;
    }
    int extracted = source.extractEnergy(canExtract, false);
    if (extracted > 0) {
      buffer.setEnergyStored(buffer.getEnergyStoredLong() + extracted);
    }
  }

  public static void pushEnergyToAttached(
    Level level,
    BlockPos targetPos,
    Direction targetFace,
    ModEnergyStorage buffer,
    long maxRate
  ) {
    if (!level.isLoaded(targetPos) || maxRate <= 0L) {
      return;
    }
    long available = buffer.getEnergyStoredLong();
    if (available <= 0L) {
      return;
    }
    IEnergyStorage target = level.getCapability(
      Capabilities.EnergyStorage.BLOCK,
      targetPos,
      targetFace
    );
    if (target == null || !target.canReceive()) {
      return;
    }
    int send = (int) Math.min(Math.min(maxRate, available), Integer.MAX_VALUE);
    int accepted = target.receiveEnergy(send, true);
    if (accepted <= 0) {
      return;
    }
    long consumed = buffer.consumeEnergy(accepted);
    if (consumed <= 0L) {
      return;
    }
    int inserted = target.receiveEnergy((int) consumed, false);
    if (inserted < consumed) {
      buffer.setEnergyStored(buffer.getEnergyStoredLong() + (consumed - inserted));
    }
  }

  public static void pullFluidFromAttached(
    Level level,
    BlockPos targetPos,
    Direction targetFace,
    FluidTank buffer,
    int maxRate
  ) {
    if (!level.isLoaded(targetPos) || maxRate <= 0) {
      return;
    }
    int space = buffer.getSpace();
    if (space <= 0) {
      return;
    }
    IFluidHandler source = level.getCapability(
      Capabilities.FluidHandler.BLOCK,
      targetPos,
      targetFace
    );
    if (source == null) {
      return;
    }
    int limit = Math.min(maxRate, space);
    FluidStack simulated = source.drain(limit, IFluidHandler.FluidAction.SIMULATE);
    if (simulated.isEmpty()) {
      return;
    }
    int accepted = buffer.fill(simulated, IFluidHandler.FluidAction.SIMULATE);
    if (accepted <= 0) {
      return;
    }
    FluidStack drained = source.drain(
      simulated.copyWithAmount(accepted),
      IFluidHandler.FluidAction.EXECUTE
    );
    if (!drained.isEmpty()) {
      buffer.fill(drained, IFluidHandler.FluidAction.EXECUTE);
    }
  }

  public static void pushFluidToAttached(
    Level level,
    BlockPos targetPos,
    Direction targetFace,
    FluidTank buffer,
    int maxRate
  ) {
    if (!level.isLoaded(targetPos) || maxRate <= 0 || buffer.isEmpty()) {
      return;
    }
    IFluidHandler target = level.getCapability(
      Capabilities.FluidHandler.BLOCK,
      targetPos,
      targetFace
    );
    if (target == null) {
      return;
    }
    FluidStack simulated = buffer.drain(
      maxRate,
      IFluidHandler.FluidAction.SIMULATE
    );
    if (simulated.isEmpty()) {
      return;
    }
    int accepted = target.fill(simulated, IFluidHandler.FluidAction.SIMULATE);
    if (accepted <= 0) {
      return;
    }
    FluidStack drained = buffer.drain(
      simulated.copyWithAmount(accepted),
      IFluidHandler.FluidAction.EXECUTE
    );
    if (!drained.isEmpty()) {
      int filled = target.fill(drained, IFluidHandler.FluidAction.EXECUTE);
      if (filled < drained.getAmount()) {
        buffer.fill(
          drained.copyWithAmount(drained.getAmount() - filled),
          IFluidHandler.FluidAction.EXECUTE
        );
      }
    }
  }

  public static int pullItemsFromAttached(
    Level level,
    BlockPos targetPos,
    Direction targetFace,
    ItemStackHandler buffer,
    int maxCount
  ) {
    if (!level.isLoaded(targetPos) || maxCount <= 0) {
      return 0;
    }
    IItemHandler source = level.getCapability(
      Capabilities.ItemHandler.BLOCK,
      targetPos,
      targetFace
    );
    if (source == null || source.getSlots() <= 0) {
      return 0;
    }
    return moveItemsBetweenHandlers(source, buffer, maxCount);
  }

  public static int pushItemsToAttached(
    Level level,
    BlockPos targetPos,
    Direction targetFace,
    ItemStackHandler buffer,
    int maxCount
  ) {
    if (!level.isLoaded(targetPos) || maxCount <= 0) {
      return 0;
    }
    IItemHandler target = level.getCapability(
      Capabilities.ItemHandler.BLOCK,
      targetPos,
      targetFace
    );
    if (target == null || target.getSlots() <= 0) {
      return 0;
    }
    return moveItemsBetweenHandlers(buffer, target, maxCount);
  }

  // ==================== 无线网络轮询分发 ====================

  public static int distributeEnergy(
    ServerLevel sourceLevel,
    ModEnergyStorage sourceBuffer,
    long totalMaxRate,
    List<TransferRouteEndpoint> endpoints,
    int startCursor
  ) {
    int count = endpoints.size();
    if (count == 0 || totalMaxRate <= 0L || sourceBuffer.getEnergyStoredLong() <= 0L) {
      return startCursor;
    }
    MinecraftServer server = sourceLevel.getServer();
    long remainingBudget = Math.min(totalMaxRate, sourceBuffer.getEnergyStoredLong());
    int nextCursor = startCursor % count;

    for (int step = 0; step < count && remainingBudget > 0L; step++) {
      int idx = (startCursor + step) % count;
      TransferRouteEndpoint endpoint = endpoints.get(idx);
      long pathBudget = Math.min(remainingBudget, endpoint.bottleneckRate());
      if (pathBudget <= 0L) {
        continue;
      }

      ServerLevel targetLevel = server.getLevel(endpoint.dimension());
      if (targetLevel == null || !targetLevel.isLoaded(endpoint.targetPos())) {
        TransferNetworkManager.bumpTopologyVersion();
        continue;
      }

      long transferred = 0L;
      if (
        endpoint.kind() == TransferRouteEndpoint.EndpointKind.TERMINAL_OUTPUT
      ) {
        TransferTerminalPart targetPart = resolveOutputTerminalPart(
          targetLevel,
          endpoint,
          TransferType.ENERGY
        );
        if (targetPart != null) {
          transferred = targetPart.receiveNetworkEnergy(
            sourceBuffer,
            pathBudget
          );
        } else {
          TransferNetworkManager.bumpTopologyVersion();
        }
      } else if (endpoint.targetFace() != null) {
        IEnergyStorage target = targetLevel.getCapability(
          Capabilities.EnergyStorage.BLOCK,
          endpoint.targetPos(),
          endpoint.targetFace()
        );
        if (target != null && target.canReceive()) {
          int request = (int) Math.min(pathBudget, Integer.MAX_VALUE);
          int accepted = target.receiveEnergy(request, true);
          if (accepted > 0) {
            long consumed = sourceBuffer.consumeEnergy(accepted);
            if (consumed > 0L) {
              int inserted = target.receiveEnergy((int) consumed, false);
              if (inserted < consumed) {
                sourceBuffer.setEnergyStored(
                  sourceBuffer.getEnergyStoredLong() + (consumed - inserted)
                );
              }
              transferred = inserted;
            }
          }
        }
      }

      if (transferred > 0L) {
        remainingBudget -= transferred;
        nextCursor = (idx + 1) % count;
      }
    }
    return nextCursor;
  }

  public static int distributeFluid(
    ServerLevel sourceLevel,
    FluidTank sourceBuffer,
    long totalMaxRate,
    List<TransferRouteEndpoint> endpoints,
    int startCursor
  ) {
    int count = endpoints.size();
    if (count == 0 || totalMaxRate <= 0L || sourceBuffer.isEmpty()) {
      return startCursor;
    }
    MinecraftServer server = sourceLevel.getServer();
    long remainingBudget = Math.min(totalMaxRate, sourceBuffer.getFluidAmount());
    int nextCursor = startCursor % count;

    for (int step = 0; step < count && remainingBudget > 0L; step++) {
      int idx = (startCursor + step) % count;
      TransferRouteEndpoint endpoint = endpoints.get(idx);
      int pathBudget = (int) Math.min(
        Math.min(remainingBudget, endpoint.bottleneckRate()),
        Integer.MAX_VALUE
      );
      if (pathBudget <= 0) {
        continue;
      }

      ServerLevel targetLevel = server.getLevel(endpoint.dimension());
      if (targetLevel == null || !targetLevel.isLoaded(endpoint.targetPos())) {
        TransferNetworkManager.bumpTopologyVersion();
        continue;
      }

      IFluidHandler targetHandler = resolveFluidTarget(targetLevel, endpoint);
      if (targetHandler == null) {
        if (
          endpoint.kind() == TransferRouteEndpoint.EndpointKind.TERMINAL_OUTPUT
        ) {
          TransferNetworkManager.bumpTopologyVersion();
        }
        continue;
      }

      FluidStack simulated = sourceBuffer.drain(
        pathBudget,
        IFluidHandler.FluidAction.SIMULATE
      );
      if (simulated.isEmpty()) {
        continue;
      }
      int accepted = targetHandler.fill(
        simulated,
        IFluidHandler.FluidAction.SIMULATE
      );
      if (accepted <= 0) {
        continue;
      }
      FluidStack drained = sourceBuffer.drain(
        simulated.copyWithAmount(accepted),
        IFluidHandler.FluidAction.EXECUTE
      );
      if (!drained.isEmpty()) {
        int filled = targetHandler.fill(
          drained,
          IFluidHandler.FluidAction.EXECUTE
        );
        if (filled < drained.getAmount()) {
          sourceBuffer.fill(
            drained.copyWithAmount(drained.getAmount() - filled),
            IFluidHandler.FluidAction.EXECUTE
          );
        }
        if (filled > 0) {
          remainingBudget -= filled;
          nextCursor = (idx + 1) % count;
        }
      }
    }
    return nextCursor;
  }

  public record ItemDistributionResult(int nextCursor, int totalMoved) {}

  public static int distributeItems(
    ServerLevel sourceLevel,
    ItemStackHandler sourceBuffer,
    long totalMaxCount,
    List<TransferRouteEndpoint> endpoints,
    int startCursor
  ) {
    return distributeItemsWithBudgets(
      sourceLevel,
      sourceBuffer,
      totalMaxCount,
      endpoints,
      null,
      startCursor
    ).nextCursor();
  }

  /**
   * 按每 tick 平滑令牌桶预算向已解析的终点轮询分发物品。
   *
   * <p>若提供 {@code endpointCreditTwentieths}（单位 1/20 物品），则按每个终点对应路径的瓶颈速率
   * 精确限速并仅扣减实际搬运的物品数量，避免 5 tick 周期休眠掉速。
   */
  public static ItemDistributionResult distributeItemsWithBudgets(
    ServerLevel sourceLevel,
    ItemStackHandler sourceBuffer,
    long totalMaxCount,
    List<TransferRouteEndpoint> endpoints,
    @Nullable int[] endpointCreditTwentieths,
    int startCursor
  ) {
    int count = endpoints.size();
    if (count == 0 || totalMaxCount <= 0L) {
      return new ItemDistributionResult(startCursor, 0);
    }
    MinecraftServer server = sourceLevel.getServer();
    long remainingBudget = totalMaxCount;
    int nextCursor = Math.floorMod(startCursor, count);
    int totalMoved = 0;

    for (int step = 0; step < count && remainingBudget > 0L; step++) {
      int idx = Math.floorMod(startCursor + step, count);
      TransferRouteEndpoint endpoint = endpoints.get(idx);
      long endpointLimit =
        endpointCreditTwentieths != null && idx < endpointCreditTwentieths.length
          ? Math.max(0, endpointCreditTwentieths[idx] / 20)
          : endpoint.bottleneckRate();
      int pathBudget = (int) Math.min(
        Math.min(remainingBudget, endpointLimit),
        Integer.MAX_VALUE
      );
      if (pathBudget <= 0) {
        continue;
      }

      ServerLevel targetLevel = server.getLevel(endpoint.dimension());
      if (targetLevel == null || !targetLevel.isLoaded(endpoint.targetPos())) {
        TransferNetworkManager.bumpTopologyVersion();
        continue;
      }

      IItemHandler targetHandler = resolveItemTarget(targetLevel, endpoint);
      if (targetHandler == null) {
        if (
          endpoint.kind() == TransferRouteEndpoint.EndpointKind.TERMINAL_OUTPUT
        ) {
          TransferNetworkManager.bumpTopologyVersion();
        }
        continue;
      }

      int moved = moveItemsBetweenHandlers(
        sourceBuffer,
        targetHandler,
        pathBudget
      );
      if (moved > 0) {
        remainingBudget -= moved;
        totalMoved += moved;
        if (
          endpointCreditTwentieths != null &&
          idx < endpointCreditTwentieths.length
        ) {
          endpointCreditTwentieths[idx] = Math.max(
            0,
            endpointCreditTwentieths[idx] - moved * 20
          );
        }
        nextCursor = (idx + 1) % count;
      }
    }
    return new ItemDistributionResult(nextCursor, totalMoved);
  }

  @Nullable
  private static TransferTerminalPart resolveOutputTerminalPart(
    ServerLevel level,
    TransferRouteEndpoint endpoint,
    TransferType expectedType
  ) {
    if (
      !(level.getBlockEntity(endpoint.targetPos()) instanceof
        TransferTerminalBlockEntity targetTerminal)
    ) {
      return null;
    }
    TransferTerminalPart part = endpoint.targetFace() != null
      ? targetTerminal.getTerminal(endpoint.targetFace())
      : targetTerminal.getPrimaryTerminal();
    if (
      part != null &&
      part.getTransferType() == expectedType &&
      part.getMode() == TransferTerminalMode.OUTPUT
    ) {
      return part;
    }
    return null;
  }

  @Nullable
  private static IFluidHandler resolveFluidTarget(
    ServerLevel level,
    TransferRouteEndpoint endpoint
  ) {
    if (endpoint.kind() == TransferRouteEndpoint.EndpointKind.TERMINAL_OUTPUT) {
      TransferTerminalPart part = resolveOutputTerminalPart(
        level,
        endpoint,
        TransferType.FLUID
      );
      return part != null ? part.getNetworkFluidReceiver() : null;
    }
    if (endpoint.targetFace() == null) {
      return null;
    }
    return level.getCapability(
      Capabilities.FluidHandler.BLOCK,
      endpoint.targetPos(),
      endpoint.targetFace()
    );
  }

  @Nullable
  private static IItemHandler resolveItemTarget(
    ServerLevel level,
    TransferRouteEndpoint endpoint
  ) {
    if (endpoint.kind() == TransferRouteEndpoint.EndpointKind.TERMINAL_OUTPUT) {
      TransferTerminalPart part = resolveOutputTerminalPart(
        level,
        endpoint,
        TransferType.ITEM
      );
      return part != null ? part.getNetworkItemReceiver() : null;
    }
    if (endpoint.targetFace() == null) {
      return null;
    }
    return level.getCapability(
      Capabilities.ItemHandler.BLOCK,
      endpoint.targetPos(),
      endpoint.targetFace()
    );
  }

  public static int moveItemsBetweenHandlers(
    IItemHandler source,
    IItemHandler target,
    int maxItems
  ) {
    int remaining = maxItems;
    int movedTotal = 0;
    for (int slot = 0; slot < source.getSlots() && remaining > 0; slot++) {
      // 同一槽位允许在预算内连续提取，避免抽屉/大容量单格或 16/1 堆叠物品被单次 extractItem 上限截断
      while (remaining > 0) {
        ItemStack inSlot = source.getStackInSlot(slot);
        if (inSlot.isEmpty()) {
          break;
        }
        int attempt = Math.min(remaining, inSlot.getCount());
        ItemStack simulatedExtract = source.extractItem(slot, attempt, true);
        if (simulatedExtract.isEmpty()) {
          break;
        }
        ItemStack remainderAfterSim = ItemHandlerHelper.insertItemStacked(
          target,
          simulatedExtract,
          true
        );
        int fitCount =
          simulatedExtract.getCount() - remainderAfterSim.getCount();
        if (fitCount <= 0) {
          break;
        }
        ItemStack extracted = source.extractItem(slot, fitCount, false);
        if (extracted.isEmpty()) {
          break;
        }
        ItemStack leftover = ItemHandlerHelper.insertItemStacked(
          target,
          extracted,
          false
        );
        int moved = extracted.getCount() - leftover.getCount();
        if (!leftover.isEmpty()) {
          ItemStack unreturned = source.insertItem(slot, leftover, false);
          // Should never happen because we simulated; fallback-safe guard
          if (!unreturned.isEmpty()) {
            ItemHandlerHelper.insertItemStacked(source, unreturned, false);
          }
        }
        if (moved <= 0) {
          break;
        }
        remaining -= moved;
        movedTotal += moved;
      }
    }
    return movedTotal;
  }
}
