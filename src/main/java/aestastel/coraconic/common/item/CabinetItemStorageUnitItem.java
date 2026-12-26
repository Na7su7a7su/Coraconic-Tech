/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.item;

import aestastel.coraconic.common.block.CabinetItemStorageUnitBlock;
import aestastel.coraconic.common.blockentity.CabinetItemStorageUnitBlockEntity;
import aestastel.coraconic.common.machine.upgrade.MachineUpgradeHolder;
import aestastel.coraconic.common.machine.upgrade.MachineUpgradeTable;
import aestastel.coraconic.common.machine.upgrade.MachineUpgradeType;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.Block;

/**
 * 物品箱柜式存储单元物品形态：展示基础/实际容量、已存物品与数量、锁定/溢出状态与扩容插件数。
 */
public class CabinetItemStorageUnitItem extends BlockItem {

  public CabinetItemStorageUnitItem(Block block, Properties properties) {
    super(block, properties);
  }

  @Override
  public void appendHoverText(
    ItemStack stack,
    TooltipContext context,
    List<Component> tooltipComponents,
    TooltipFlag tooltipFlag
  ) {
    super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
    int baseCapacity =
      getBlock() instanceof CabinetItemStorageUnitBlock cabinet
        ? cabinet.getBaseCapacity()
        : CabinetItemStorageUnitBlock.CAPACITY_PRIMITIVE;

    int capacityUpgrades = 0;
    int storedCount = 0;
    boolean locked = false;
    boolean voidOverflow = false;
    ItemStack storedItem = ItemStack.EMPTY;

    CustomData beData = stack.get(DataComponents.BLOCK_ENTITY_DATA);
    if (beData != null) {
      CompoundTag tag = beData.copyTag();
      if (tag.contains(MachineUpgradeHolder.TAG_KEY, Tag.TAG_COMPOUND)) {
        CompoundTag upTag = tag.getCompound(MachineUpgradeHolder.TAG_KEY);
        if (upTag.contains("counts", Tag.TAG_INT_ARRAY)) {
          int[] counts = upTag.getIntArray("counts");
          int idx = MachineUpgradeType.CAPACITY.ordinal();
          if (idx < counts.length) {
            capacityUpgrades = Math.max(
              0,
              Math.min(
                counts[idx],
                MachineUpgradeTable.maxCount(MachineUpgradeType.CAPACITY)
              )
            );
          }
        }
      }
      storedCount = Math.max(
        0,
        tag.getInt(CabinetItemStorageUnitBlockEntity.TAG_STORED_COUNT)
      );
      locked = tag.getBoolean(CabinetItemStorageUnitBlockEntity.TAG_LOCKED);
      voidOverflow = tag.getBoolean(
        CabinetItemStorageUnitBlockEntity.TAG_VOID_OVERFLOW
      );
      if (
        context.registries() != null &&
        tag.contains(
          CabinetItemStorageUnitBlockEntity.TAG_STORED_ITEM,
          Tag.TAG_COMPOUND
        )
      ) {
        storedItem = ItemStack.parseOptional(
          context.registries(),
          tag.getCompound(CabinetItemStorageUnitBlockEntity.TAG_STORED_ITEM)
        );
      }
    }

    boolean creative =
      getBlock() instanceof CabinetItemStorageUnitBlock cab && cab.isCreative();
    if (creative) {
      if (!storedItem.isEmpty()) {
        tooltipComponents.add(
          Component.translatable(
            "tooltip.coraconic.cabinet_storage.creative_stored",
            storedItem.getHoverName()
          ).withStyle(ChatFormatting.GREEN)
        );
      } else {
        tooltipComponents.add(
          Component.translatable(
            "tooltip.coraconic.cabinet_storage.creative_empty"
          ).withStyle(ChatFormatting.GRAY)
        );
      }
      return;
    }

    int mult = MachineUpgradeTable.capacityMultiplier(capacityUpgrades);
    int maxCapacity = (int) Math.min(
      Integer.MAX_VALUE,
      (long) baseCapacity * (long) mult
    );
    NumberFormat fmt = NumberFormat.getIntegerInstance(Locale.US);

    if (!storedItem.isEmpty()) {
      tooltipComponents.add(
        Component.translatable(
          "tooltip.coraconic.cabinet_storage.stored",
          storedItem.getHoverName(),
          fmt.format(storedCount),
          fmt.format(maxCapacity)
        ).withStyle(ChatFormatting.AQUA)
      );
    } else {
      tooltipComponents.add(
        Component.translatable(
          "tooltip.coraconic.cabinet_storage.capacity",
          fmt.format(maxCapacity)
        ).withStyle(ChatFormatting.GRAY)
      );
    }

    if (capacityUpgrades > 0) {
      tooltipComponents.add(
        Component.translatable(
          "tooltip.coraconic.cabinet_storage.upgrades",
          capacityUpgrades,
          mult
        ).withStyle(ChatFormatting.GOLD)
      );
    }
    if (locked || voidOverflow) {
      tooltipComponents.add(
        Component.translatable(
          "tooltip.coraconic.cabinet_storage.flags",
          Component.translatable(
            locked
              ? "gui.coraconic.cabinet_storage.state_on"
              : "gui.coraconic.cabinet_storage.state_off"
          ),
          Component.translatable(
            voidOverflow
              ? "gui.coraconic.cabinet_storage.state_on"
              : "gui.coraconic.cabinet_storage.state_off"
          )
        ).withStyle(ChatFormatting.DARK_GRAY)
      );
    }
  }
}
