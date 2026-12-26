/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.item;

import aestastel.coraconic.common.machine.upgrade.MachineUpgradeConfigurable;
import aestastel.coraconic.common.machine.upgrade.MachineUpgradeTable;
import aestastel.coraconic.common.machine.upgrade.MachineUpgradeType;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/**
 * 机器升级插件物品：可放入工作机器悬浮插件窗口的加装槽，也可手持并按住 Shift
 * 对着工作机器右键批量安装（单次消耗手中整组，最多安装至该升级项上限 8 个）。
 *
 * <p>Machine upgrade plugin item. Can be placed into a working machine's
 * install slot or Shift-right-clicked onto a working machine to install
 * multiple plugins at once, up to the upgrade cap (8).
 */
public class MachineUpgradeItem extends Item {

  private final MachineUpgradeType upgradeType;

  public MachineUpgradeItem(
    MachineUpgradeType upgradeType,
    Properties properties
  ) {
    super(properties);
    this.upgradeType = upgradeType;
  }

  /** {@return 该插件对应的升级项目枚举} */
  public MachineUpgradeType getUpgradeType() {
    return this.upgradeType;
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

    Level level = context.getLevel();
    BlockPos pos = context.getClickedPos();
    if (
      !(level.getBlockEntity(pos) instanceof MachineUpgradeConfigurable machine)
    ) {
      return InteractionResult.PASS;
    }

    if (!level.mayInteract(player, pos)) {
      return InteractionResult.PASS;
    }
    if (level.isClientSide) {
      return InteractionResult.SUCCESS;
    }

    Component blockName = level.getBlockState(pos).getBlock().getName();
    Component upgradeName = Component.translatable(
      this.upgradeType.translationKey()
    );
    if (!machine.supportsUpgrade(this.upgradeType)) {
      player.displayClientMessage(
        Component.translatable(
          "message.coraconic.upgrade.unsupported",
          blockName,
          upgradeName
        ).withStyle(ChatFormatting.RED),
        true
      );
      return InteractionResult.CONSUME;
    }
    int max = MachineUpgradeTable.maxCount(this.upgradeType);
    int installed = machine
      .getUpgradeHolder()
      .tryInstall(this.upgradeType, stack.getCount());
    int now = machine.getUpgradeCount(this.upgradeType);

    if (installed <= 0) {
      if (player != null) {
        player.displayClientMessage(
          Component.translatable(
            "message.coraconic.upgrade.already_max",
            blockName,
            upgradeName,
            now,
            max
          ).withStyle(ChatFormatting.GRAY),
          true
        );
      }
      return InteractionResult.CONSUME;
    }

    if (player == null || !player.hasInfiniteMaterials()) {
      stack.shrink(installed);
    }

    level.playSound(
      null,
      pos,
      SoundEvents.ITEM_PICKUP,
      SoundSource.BLOCKS,
      0.5F,
      1.1F
    );
    if (player != null) {
      player.displayClientMessage(
        Component.translatable(
          "message.coraconic.upgrade.installed",
          blockName,
          installed,
          upgradeName,
          now,
          max
        ).withStyle(ChatFormatting.GREEN),
        true
      );
    }
    return InteractionResult.CONSUME;
  }

  @Override
  public void appendHoverText(
    ItemStack stack,
    TooltipContext context,
    List<Component> tooltipComponents,
    TooltipFlag tooltipFlag
  ) {
    tooltipComponents.add(
      (switch (this.upgradeType) {
        case BACKFILL -> Component.translatable(
          "tooltip.coraconic.upgrade_plugin.backfill_hint"
        );
        case SOLIDIFICATION -> Component.translatable(
          "tooltip.coraconic.upgrade_plugin.solidification_hint"
        );
        case BOUNDARY -> Component.translatable(
          "tooltip.coraconic.upgrade_plugin.boundary_hint"
        );
        case DEWATERING -> Component.translatable(
          "tooltip.coraconic.upgrade_plugin.dewatering_hint"
        );
        case CAPACITY -> Component.translatable(
          "tooltip.coraconic.upgrade_plugin.capacity_hint"
        );
        default -> Component.translatable(
          "tooltip.coraconic.upgrade_plugin.install_hint",
          Component.translatable(this.upgradeType.translationKey())
        );
      }).withColor(0xFFFFFF)
    );
  }
}
