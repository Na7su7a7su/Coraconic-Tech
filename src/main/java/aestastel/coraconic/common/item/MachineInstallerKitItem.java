/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.item;

import aestastel.coraconic.common.block.ModBlocks;
import aestastel.coraconic.common.machine.MachineTier;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

/**
 * 强化 / 跃升 / 卓越器械安装套件：
 * 潜行（Shift）右键对应阶层的 7 类四阶加工机器时，将其原地升阶为下一阶机器，
 * 并完整保留朝向、能量、槽位物品（自动重映射多产线输出槽与放电槽）、
 * 进行中配方进度、流体槽、升级插件、自动均分开关及相对面 I/O 配置。
 */
public class MachineInstallerKitItem extends Item {

  private final MachineTier requiredSourceTier;
  private final MachineTier targetTier;

  private record UpgradeTarget(
    MachineTier sourceTier,
    MachineTier targetTier,
    Supplier<? extends Block> targetBlock,
    int oldLines,
    int newLines,
    int inputsPerLine
  ) {}

  private static volatile Map<Block, UpgradeTarget> upgradeMap;
  private static volatile Set<Block> maxTierMachines;

  public MachineInstallerKitItem(
    MachineTier requiredSourceTier,
    MachineTier targetTier,
    Properties properties
  ) {
    super(properties);
    this.requiredSourceTier = requiredSourceTier;
    this.targetTier = targetTier;
  }

  public MachineTier getRequiredSourceTier() {
    return this.requiredSourceTier;
  }

  public MachineTier getTargetTier() {
    return this.targetTier;
  }

  private static synchronized void ensureRegistryInitialized() {
    if (upgradeMap != null) {
      return;
    }
    Map<Block, UpgradeTarget> map = new HashMap<>();
    Set<Block> maxSet = new HashSet<>();

    registerChain(
      map,
      maxSet,
      ModBlocks.ALLOYING_MACHINE_PRIMITIVE,
      ModBlocks.ALLOYING_MACHINE_ENHANCED,
      ModBlocks.ALLOYING_MACHINE_ASCENDANT,
      ModBlocks.ALLOYING_MACHINE_SUPERIOR,
      3
    );
    registerChain(
      map,
      maxSet,
      ModBlocks.RESONANCE_CRYSTALLIZING_MACHINE_PRIMITIVE,
      ModBlocks.RESONANCE_CRYSTALLIZING_MACHINE_ENHANCED,
      ModBlocks.RESONANCE_CRYSTALLIZING_MACHINE_ASCENDANT,
      ModBlocks.RESONANCE_CRYSTALLIZING_MACHINE_SUPERIOR,
      2
    );
    registerChain(
      map,
      maxSet,
      ModBlocks.SMELTING_METALLURGY_MACHINE_PRIMITIVE,
      ModBlocks.SMELTING_METALLURGY_MACHINE_ENHANCED,
      ModBlocks.SMELTING_METALLURGY_MACHINE_ASCENDANT,
      ModBlocks.SMELTING_METALLURGY_MACHINE_SUPERIOR,
      1
    );
    registerChain(
      map,
      maxSet,
      ModBlocks.INSTRUMENT_ASSEMBLING_MACHINE_PRIMITIVE,
      ModBlocks.INSTRUMENT_ASSEMBLING_MACHINE_ENHANCED,
      ModBlocks.INSTRUMENT_ASSEMBLING_MACHINE_ASCENDANT,
      ModBlocks.INSTRUMENT_ASSEMBLING_MACHINE_SUPERIOR,
      5
    );
    registerChain(
      map,
      maxSet,
      ModBlocks.FLUID_CRYSTALLIZING_MACHINE_PRIMITIVE,
      ModBlocks.FLUID_CRYSTALLIZING_MACHINE_ENHANCED,
      ModBlocks.FLUID_CRYSTALLIZING_MACHINE_ASCENDANT,
      ModBlocks.FLUID_CRYSTALLIZING_MACHINE_SUPERIOR,
      1
    );
    registerChain(
      map,
      maxSet,
      ModBlocks.SOLID_LIQUEFIER_PRIMITIVE,
      ModBlocks.SOLID_LIQUEFIER_ENHANCED,
      ModBlocks.SOLID_LIQUEFIER_ASCENDANT,
      ModBlocks.SOLID_LIQUEFIER_SUPERIOR,
      1
    );
    registerChain(
      map,
      maxSet,
      ModBlocks.CIRCUIT_ETCHING_MACHINE_PRIMITIVE,
      ModBlocks.CIRCUIT_ETCHING_MACHINE_ENHANCED,
      ModBlocks.CIRCUIT_ETCHING_MACHINE_ASCENDANT,
      ModBlocks.CIRCUIT_ETCHING_MACHINE_SUPERIOR,
      5
    );
    registerChain(
      map,
      maxSet,
      ModBlocks.CRUSHING_MACHINE_PRIMITIVE,
      ModBlocks.CRUSHING_MACHINE_ENHANCED,
      ModBlocks.CRUSHING_MACHINE_ASCENDANT,
      ModBlocks.CRUSHING_MACHINE_SUPERIOR,
      1
    );
    registerChain(
      map,
      maxSet,
      ModBlocks.EXTRACTION_SEPARATOR_PRIMITIVE,
      ModBlocks.EXTRACTION_SEPARATOR_ENHANCED,
      ModBlocks.EXTRACTION_SEPARATOR_ASCENDANT,
      ModBlocks.EXTRACTION_SEPARATOR_SUPERIOR,
      1
    );

    upgradeMap = Map.copyOf(map);
    maxTierMachines = Set.copyOf(maxSet);
  }

  private static void registerChain(
    Map<Block, UpgradeTarget> map,
    Set<Block> maxSet,
    Supplier<? extends Block> primitive,
    Supplier<? extends Block> enhanced,
    Supplier<? extends Block> ascendant,
    Supplier<? extends Block> superior,
    int inputsPerLine
  ) {
    map.put(
      primitive.get(),
      new UpgradeTarget(
        MachineTier.PRIMITIVE,
        MachineTier.ENHANCED,
        enhanced,
        1,
        3,
        inputsPerLine
      )
    );
    map.put(
      enhanced.get(),
      new UpgradeTarget(
        MachineTier.ENHANCED,
        MachineTier.ASCENDANT,
        ascendant,
        3,
        5,
        inputsPerLine
      )
    );
    map.put(
      ascendant.get(),
      new UpgradeTarget(
        MachineTier.ASCENDANT,
        MachineTier.SUPERIOR,
        superior,
        5,
        7,
        inputsPerLine
      )
    );
    maxSet.add(superior.get());
  }

  @Override
  public InteractionResult onItemUseFirst(
    ItemStack stack,
    UseOnContext context
  ) {
    Player player = context.getPlayer();
    if (player == null || !player.isShiftKeyDown()) {
      return InteractionResult.PASS;
    }

    ensureRegistryInitialized();
    Level level = context.getLevel();
    BlockPos pos = context.getClickedPos();
    BlockState oldState = level.getBlockState(pos);
    Block oldBlock = oldState.getBlock();

    if (maxTierMachines.contains(oldBlock)) {
      if (!level.isClientSide) {
        player.displayClientMessage(
          Component.translatable(
            "message.coraconic.machine_installer_kit.already_max"
          ).withStyle(ChatFormatting.YELLOW),
          true
        );
      }
      return InteractionResult.CONSUME;
    }

    UpgradeTarget target = upgradeMap.get(oldBlock);
    if (target == null) {
      return InteractionResult.PASS;
    }

    if (target.targetTier() != this.targetTier) {
      if (!level.isClientSide) {
        player.displayClientMessage(
          Component.translatable(
            "message.coraconic.machine_installer_kit.wrong_tier",
            tierLabel(this.requiredSourceTier),
            tierLabel(this.targetTier)
          ).withStyle(ChatFormatting.RED),
          true
        );
      }
      return InteractionResult.CONSUME;
    }

    if (!level.isClientSide && level instanceof ServerLevel serverLevel) {
      upgradeMachineInPlace(serverLevel, pos, oldState, target, player, stack);
    }
    return InteractionResult.sidedSuccess(level.isClientSide);
  }

  private static void upgradeMachineInPlace(
    ServerLevel level,
    BlockPos pos,
    BlockState oldState,
    UpgradeTarget target,
    Player player,
    ItemStack kitStack
  ) {
    HolderLookup.Provider registries = level.registryAccess();
    BlockEntity oldBe = level.getBlockEntity(pos);
    CompoundTag savedTag = oldBe != null
      ? oldBe.saveWithoutMetadata(registries)
      : new CompoundTag();

    remapUpgradeTag(
      savedTag,
      target.oldLines(),
      target.newLines(),
      target.inputsPerLine()
    );

    // 清空旧容器，防止 setBlock 触发 onRemove 时将原机器内物品掉落造成复制
    if (oldBe instanceof Container oldContainer) {
      oldContainer.clearContent();
    }

    Block targetBlock = target.targetBlock().get();
    BlockState newState = copySharedProperties(
      oldState,
      targetBlock.defaultBlockState()
    );
    level.setBlock(pos, newState, Block.UPDATE_ALL);

    BlockEntity newBe = level.getBlockEntity(pos);
    if (newBe != null) {
      newBe.loadWithComponents(savedTag, registries);
      newBe.setChanged();
    }
    level.sendBlockUpdated(pos, newState, newState, Block.UPDATE_ALL);
    level.invalidateCapabilities(pos);

    if (!player.getAbilities().instabuild) {
      kitStack.shrink(1);
    }

    level.playSound(
      null,
      pos,
      SoundEvents.SMITHING_TABLE_USE,
      SoundSource.BLOCKS,
      0.85F,
      1.15F
    );
    player.displayClientMessage(
      Component.translatable(
        "message.coraconic.machine_installer_kit.upgraded",
        targetBlock.getName()
      ).withStyle(ChatFormatting.GREEN),
      true
    );
  }

  /**
   * 将低阶加工机器的库存槽位与单产线配方键重映射到高阶多产线机器的布局：
   * 输入槽 [0, oldL*K) 保持不变，输出槽 [oldL*K, oldL*K+oldL) 移至 [newL*K, newL*K+oldL)，
   * 能源放电槽 oldL*K+oldL 移至 newL*K+newL。
   */
  public static void remapUpgradeTag(
    CompoundTag tag,
    int oldLines,
    int newLines,
    int inputsPerLine
  ) {
    if (tag.contains("inventory", Tag.TAG_COMPOUND)) {
      CompoundTag invTag = tag.getCompound("inventory");
      int oldInputCount = oldLines * inputsPerLine;
      int oldOutputEnd = oldInputCount + oldLines;
      int oldDischargeSlot = oldOutputEnd;

      int newOutputStart = newLines * inputsPerLine;
      int newDischargeSlot = newOutputStart + newLines;

      if (invTag.contains("Items", Tag.TAG_LIST)) {
        ListTag items = invTag.getList("Items", Tag.TAG_COMPOUND);
        for (int i = 0; i < items.size(); i++) {
          CompoundTag entry = items.getCompound(i);
          int slot = entry.getInt("Slot");
          int remapped = slot;
          if (slot >= oldInputCount && slot < oldOutputEnd) {
            remapped = newOutputStart + (slot - oldInputCount);
          } else if (slot == oldDischargeSlot) {
            remapped = newDischargeSlot;
          }
          entry.putInt("Slot", remapped);
        }
      }
      invTag.putInt("Size", newDischargeSlot + 1);
    }

    // 单产线初始机器保存的 recipe/progress/batch 迁移至 0 号产线键
    if (oldLines == 1) {
      if (tag.contains("recipe") && !tag.contains("recipe0")) {
        tag.put("recipe0", tag.get("recipe").copy());
      }
      if (tag.contains("progress") && !tag.contains("progress0")) {
        tag.put("progress0", tag.get("progress").copy());
      }
      if (tag.contains("batch") && !tag.contains("batch0")) {
        tag.put("batch0", tag.get("batch").copy());
      }
    }
  }

  private static BlockState copySharedProperties(
    BlockState from,
    BlockState to
  ) {
    BlockState result = to;
    for (Property<?> property : from.getProperties()) {
      if (result.hasProperty(property)) {
        result = copyPropertyUnchecked(from, result, property);
      }
    }
    return result;
  }

  private static <T extends Comparable<T>> BlockState copyPropertyUnchecked(
    BlockState from,
    BlockState to,
    Property<T> property
  ) {
    return to.setValue(property, from.getValue(property));
  }

  private static Component tierLabel(MachineTier tier) {
    return Component.translatable(tier.translationKey());
  }

  @Override
  public void appendHoverText(
    ItemStack stack,
    TooltipContext context,
    List<Component> tooltipComponents,
    TooltipFlag tooltipFlag
  ) {
    super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
    tooltipComponents.add(
      Component.translatable(
        "tooltip.coraconic.machine_installer_kit.usage",
        tierLabel(this.requiredSourceTier),
        tierLabel(this.targetTier)
      ).withStyle(ChatFormatting.GRAY)
    );
    tooltipComponents.add(
      Component.translatable(
        "tooltip.coraconic.machine_installer_kit.preserve"
      ).withStyle(ChatFormatting.AQUA)
    );
  }
}
