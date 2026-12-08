/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.item;

import aestastel.coraconic.common.machine.upgrade.MachineUpgradeType;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/**
 * 机器升级插件物品：放入工作机器悬浮插件窗口的加装槽后即可消耗并提升对应升级计数。
 *
 * <p>Machine upgrade plugin item. Placing it in a working machine's upgrade
 * install slot consumes it and increments the corresponding upgrade count.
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
  public void appendHoverText(
    ItemStack stack,
    TooltipContext context,
    List<Component> tooltipComponents,
    TooltipFlag tooltipFlag
  ) {
    tooltipComponents.add(
      Component.translatable(
        "tooltip.coraconic.upgrade_plugin.install_hint",
        Component.translatable(this.upgradeType.translationKey())
      ).withColor(0xFFFFFF)
    );
  }
}
