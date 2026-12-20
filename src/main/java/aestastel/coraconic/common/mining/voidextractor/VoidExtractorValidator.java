/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.mining.voidextractor;

import aestastel.coraconic.common.block.mining.VoidExtractorCoreBlock;
import aestastel.coraconic.common.block.mining.VoidExtractorFrameBlock;
import aestastel.coraconic.common.block.mining.VoidExtractorModuleBlock;
import aestastel.coraconic.common.block.multiblock.MultiblockBlankPortBlock;
import aestastel.coraconic.common.block.multiblock.MultiblockPortBlock;
import aestastel.coraconic.common.mining.voidextractor.VoidExtractorStructurePattern.PatternSlot;
import aestastel.coraconic.common.mining.voidextractor.VoidExtractorStructurePattern.SlotKind;
import aestastel.coraconic.common.multiblock.MultiblockPortType;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * 虚空提矿机多方块结构校验器：校验框架等级兼容性、端口最低数量、功能模块汇总，
 * 以及主核正下方直通基岩或虚空的 1×1 透光通道。
 */
public final class VoidExtractorValidator {

  public record ModuleSummary(
    int speed,
    int efficiency,
    int fortune,
    int precision,
    int buffer,
    int energyPorts,
    int itemPorts
  ) {
    public static final ModuleSummary EMPTY = new ModuleSummary(0, 0, 0, 0, 0, 0, 0);

    public boolean hasPrecisionFortuneConflict() {
      return this.precision > 0 && this.fortune > 0;
    }

    public int effectiveFortune() {
      return this.precision > 0 ? 0 : this.fortune;
    }

    public int countOf(VoidExtractorModuleType type) {
      return switch (type) {
        case SPEED -> this.speed;
        case EFFICIENCY -> this.efficiency;
        case FORTUNE -> this.fortune;
        case PRECISION -> this.precision;
        case BUFFER -> this.buffer;
        case ENERGY_PORT -> this.energyPorts;
        case ITEM_PORT -> this.itemPorts;
      };
    }
  }

  public record ValidationResult(
    boolean structureFormed,
    boolean beamClear,
    @Nullable BlockPos blockedBeamPos,
    @Nullable BlockPos firstInvalidPos,
    String failureReasonKey,
    ModuleSummary summary,
    List<BlockPos> energyPortPositions,
    List<BlockPos> itemPortPositions,
    int missingOrWrongCount
  ) {
    public boolean canOperate() {
      return this.structureFormed && this.beamClear;
    }
  }

  private VoidExtractorValidator() {}

  public static ValidationResult validate(
    Level level,
    BlockPos corePos,
    VoidExtractorProfile profile
  ) {
    Map<VoidExtractorModuleType, Integer> counts = new EnumMap<>(
      VoidExtractorModuleType.class
    );
    List<BlockPos> energyPorts = new ArrayList<>();
    List<BlockPos> itemPorts = new ArrayList<>();
    BlockPos firstInvalid = null;
    String failureKey = "";
    int invalidCount = 0;

    for (PatternSlot slot : VoidExtractorStructurePattern.slotsFor(profile)) {
      BlockPos worldPos = corePos.offset(slot.offset());
      if (!level.isLoaded(worldPos)) {
        invalidCount++;
        if (firstInvalid == null) {
          firstInvalid = worldPos;
          failureKey = "gui.coraconic.void_extractor.error.unloaded";
        }
        continue;
      }
      BlockState state = level.getBlockState(worldPos);
      switch (slot.kind()) {
        case CORE -> {
          if (
            !(state.getBlock() instanceof VoidExtractorCoreBlock coreBlock) ||
            coreBlock.getProfile() != profile
          ) {
            invalidCount++;
            if (firstInvalid == null) {
              firstInvalid = worldPos;
              failureKey = "gui.coraconic.void_extractor.error.missing_core";
            }
          }
        }
        case FOCUS_CHANNEL -> {
          // 底部聚焦通道阻挡统一由 findBlockedBeamPos 判定并进入 BLOCKED_BEAM 状态，不影响结构成型判定
        }
        case FRAME -> {
          if (!isCompatibleFrame(state, profile)) {
            invalidCount++;
            if (firstInvalid == null) {
              firstInvalid = worldPos;
              failureKey =
                state.getBlock() instanceof VoidExtractorFrameBlock
                  ? "gui.coraconic.void_extractor.error.low_tier_frame"
                  : "gui.coraconic.void_extractor.error.missing_frame";
            }
          }
        }
        case MODULE_SLOT -> {
          if (state.getBlock() instanceof VoidExtractorModuleBlock modBlock) {
            counts.merge(modBlock.getModuleType(), 1, Integer::sum);
          } else if (!isCompatibleFrame(state, profile)) {
            invalidCount++;
            if (firstInvalid == null) {
              firstInvalid = worldPos;
              failureKey =
                state.getBlock() instanceof VoidExtractorFrameBlock
                  ? "gui.coraconic.void_extractor.error.low_tier_frame"
                  : "gui.coraconic.void_extractor.error.missing_module_or_frame";
            }
          }
        }
        case PORT_SLOT -> {
          if (state.getBlock() instanceof MultiblockPortBlock portBlock) {
            MultiblockPortType portType = portBlock.getPortType();
            if (portType == MultiblockPortType.ENERGY_INPUT) {
              counts.merge(VoidExtractorModuleType.ENERGY_PORT, 1, Integer::sum);
              energyPorts.add(worldPos.immutable());
            } else if (portType == MultiblockPortType.ITEM_OUTPUT) {
              counts.merge(VoidExtractorModuleType.ITEM_PORT, 1, Integer::sum);
              itemPorts.add(worldPos.immutable());
            } else {
              invalidCount++;
              if (firstInvalid == null) {
                firstInvalid = worldPos;
                failureKey = "gui.coraconic.void_extractor.error.unsupported_port";
              }
            }
          } else if (
            !(state.getBlock() instanceof MultiblockBlankPortBlock) &&
            !isCompatibleFrame(state, profile)
          ) {
            invalidCount++;
            if (firstInvalid == null) {
              firstInvalid = worldPos;
              failureKey =
                state.getBlock() instanceof VoidExtractorFrameBlock
                  ? "gui.coraconic.void_extractor.error.low_tier_frame"
                  : "gui.coraconic.void_extractor.error.missing_port_or_frame";
            }
          }
        }
      }
    }

    int energyCount = counts.getOrDefault(VoidExtractorModuleType.ENERGY_PORT, 0);
    int itemCount = counts.getOrDefault(VoidExtractorModuleType.ITEM_PORT, 0);
    if (invalidCount == 0 && energyCount < 1) {
      invalidCount++;
      failureKey = "gui.coraconic.void_extractor.error.need_energy_port";
    } else if (invalidCount == 0 && itemCount < 1) {
      invalidCount++;
      failureKey = "gui.coraconic.void_extractor.error.need_item_port";
    }

    boolean formed = invalidCount == 0;
    BlockPos blockedBeamPos = findBlockedBeamPos(level, corePos);
    boolean beamClear = blockedBeamPos == null;

    ModuleSummary summary = new ModuleSummary(
      counts.getOrDefault(VoidExtractorModuleType.SPEED, 0),
      counts.getOrDefault(VoidExtractorModuleType.EFFICIENCY, 0),
      counts.getOrDefault(VoidExtractorModuleType.FORTUNE, 0),
      counts.getOrDefault(VoidExtractorModuleType.PRECISION, 0),
      counts.getOrDefault(VoidExtractorModuleType.BUFFER, 0),
      energyCount,
      itemCount
    );

    return new ValidationResult(
      formed,
      beamClear,
      blockedBeamPos,
      firstInvalid,
      failureKey,
      summary,
      Collections.unmodifiableList(energyPorts),
      Collections.unmodifiableList(itemPorts),
      invalidCount
    );
  }

  public static boolean isCompatibleFrame(
    BlockState state,
    VoidExtractorProfile coreProfile
  ) {
    return (
      state.getBlock() instanceof VoidExtractorFrameBlock frameBlock &&
      frameBlock.getProfile().tierLevel() >= coreProfile.tierLevel()
    );
  }

  public static @Nullable BlockPos findBlockedBeamPos(
    Level level,
    BlockPos corePos
  ) {
    int minY = level.getMinBuildHeight();
    BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos(
      corePos.getX(),
      corePos.getY() - 1,
      corePos.getZ()
    );
    while (cursor.getY() >= minY) {
      if (!level.isLoaded(cursor)) {
        return cursor.immutable();
      }
      BlockState state = level.getBlockState(cursor);
      // 抵达基岩即视为贯通至世界底界
      if (state.is(Blocks.BEDROCK)) {
        return null;
      }
      if (isBeamBlocker(level, cursor, state)) {
        return cursor.immutable();
      }
      cursor.move(0, -1, 0);
    }
    return null;
  }

  public static boolean isBeamBlocker(
    Level level,
    BlockPos pos,
    BlockState state
  ) {
    if (state.isAir() || state.is(Blocks.BEDROCK)) {
      return false;
    }
    return state.isSolidRender(level, pos);
  }
}
