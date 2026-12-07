/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.item;

import aestastel.coraconic.common.block.FluidStorageUnitBlock;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;

/**
 * 流体存储单元的方块物品：显示存储流体与液量，并作为可携带的单流体容器。
 *
 * <p>流体数据存放在 {@code minecraft:block_entity_data} 组件中，与方块实体共用 NBT，
 * 因此支持放置恢复、破坏/中键保留以及外部流体容器充放。
 *
 * <p>Block item for fluid storage units. Stores fluid in
 * {@code minecraft:block_entity_data}, acts as a portable single-fluid
 * {@link IFluidHandlerItem}, and preserves contents across placement and drops.
 */
public class FluidStorageUnitItem extends BlockItem {

  private static final int BAR_COLOR = 0x4EB6DF;

  private final FluidStorageUnitBlock fluidBlock;
  private final int capacity;

  public FluidStorageUnitItem(Block block, Item.Properties properties) {
    super(block, properties.stacksTo(1));
    if (!(block instanceof FluidStorageUnitBlock fluidBlock)) {
      throw new IllegalArgumentException(
        "FluidStorageUnitItem requires a FluidStorageUnitBlock"
      );
    }
    this.fluidBlock = fluidBlock;
    this.capacity = fluidBlock.getCapacity();
  }

  /** {@return 物品形式的流体能力} */
  public IFluidHandlerItem getFluidHandler(ItemStack stack) {
    return new ItemFluidHandler(stack);
  }

  @Override
  public boolean isBarVisible(ItemStack stack) {
    return !readFluid(stack).isEmpty();
  }

  @Override
  public int getBarWidth(ItemStack stack) {
    FluidStack fluid = readFluid(stack);
    if (fluid.isEmpty() || this.capacity <= 0) {
      return 0;
    }
    int width = (int) Math.round(
      13.0D * (double) fluid.getAmount() / (double) this.capacity
    );
    return Math.max(1, Math.min(13, width));
  }

  @Override
  public int getBarColor(ItemStack stack) {
    return BAR_COLOR;
  }

  @Override
  public void appendHoverText(
    ItemStack stack,
    Item.TooltipContext context,
    List<Component> tooltipComponents,
    TooltipFlag tooltipFlag
  ) {
    super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
    appendFluidTooltip(tooltipComponents, readFluid(stack), this.capacity);
  }

  /**
   * 向 tooltip 追加多行流体存储信息（流体 / 已存储 / 容量）。
   *
   * <p>Appends multi-line fluid storage tooltip lines (fluid, stored, and
   * capacity).
   */
  public static void appendFluidTooltip(
    List<Component> tooltipComponents,
    FluidStack fluid,
    int capacity
  ) {
    Component fluidName = fluid.isEmpty()
      ? Component.translatable("gui.coraconic.fluid_storage_unit.empty")
      : fluid.getHoverName();
    int stored = fluid.isEmpty() ? 0 : fluid.getAmount();

    StorageUnitTooltip.appendLine(
      tooltipComponents,
      "tooltip.coraconic.storage_unit.fluid",
      ChatFormatting.BLUE,
      fluidName
    );
    StorageUnitTooltip.appendLine(
      tooltipComponents,
      "tooltip.coraconic.storage_unit.stored",
      ChatFormatting.RED,
      Component.translatable("tooltip.coraconic.storage_unit.value.fluid", stored)
    );
    StorageUnitTooltip.appendLine(
      tooltipComponents,
      "tooltip.coraconic.storage_unit.capacity",
      ChatFormatting.GREEN,
      Component.translatable(
        "tooltip.coraconic.storage_unit.value.fluid",
        capacity
      )
    );
  }

  /**
   * 获取该储液单元物品对应的容量上限（mB）。
   *
   * <p>Gets the fluid capacity of this storage unit item in mB.
   */
  public int getCapacity() {
    return this.capacity;
  }

  /**
   * 获取储液单元物品中保存的流体数据。
   *
   * <p>Reads the stored fluid stack from the item's block entity data.
   */
  public FluidStack getStoredFluid(ItemStack stack) {
    return readFluid(stack);
  }

  private FluidStack readFluid(ItemStack stack) {
    CustomData data = stack.get(DataComponents.BLOCK_ENTITY_DATA);
    if (data == null) {
      return FluidStack.EMPTY;
    }
    CompoundTag tag = data.copyTag();
    if (!tag.contains("Fluid", Tag.TAG_COMPOUND)) {
      return FluidStack.EMPTY;
    }
    return FluidStack.parseOptional(
      net.minecraft.core.RegistryAccess.EMPTY,
      tag.getCompound("Fluid")
    );
  }

  private void writeFluid(ItemStack stack, FluidStack fluid) {
    CompoundTag tag = stack
      .getOrDefault(DataComponents.BLOCK_ENTITY_DATA, CustomData.EMPTY)
      .copyTag();
    if (fluid.isEmpty() && !hasStoredItems(tag)) {
      CompoundTag remaining = tag.copy();
      remaining.remove("Fluid");
      remaining.remove("inventory");
      remaining.remove("id");
      if (remaining.isEmpty()) {
        stack.remove(DataComponents.BLOCK_ENTITY_DATA);
        return;
      }
    }
    BlockEntity.addEntityType(tag, this.fluidBlock.getBlockEntityType());
    if (fluid.isEmpty()) {
      tag.remove("Fluid");
    } else {
      tag.put(
        "Fluid",
        fluid.save(net.minecraft.core.RegistryAccess.EMPTY)
      );
    }
    stack.set(DataComponents.BLOCK_ENTITY_DATA, CustomData.of(tag));
  }

  private static boolean hasStoredItems(CompoundTag tag) {
    CompoundTag inventory = tag.getCompound("inventory");
    return !inventory.getList("Items", Tag.TAG_COMPOUND).isEmpty();
  }

  private final class ItemFluidHandler implements IFluidHandlerItem {

    private final ItemStack container;

    private ItemFluidHandler(ItemStack container) {
      this.container = container;
    }

    @Override
    public ItemStack getContainer() {
      return this.container;
    }

    @Override
    public int getTanks() {
      return 1;
    }

    @Override
    public FluidStack getFluidInTank(int tank) {
      return tank == 0 ? readFluid(this.container) : FluidStack.EMPTY;
    }

    @Override
    public int getTankCapacity(int tank) {
      return tank == 0 ? capacity : 0;
    }

    @Override
    public boolean isFluidValid(int tank, FluidStack stack) {
      if (tank != 0 || stack.isEmpty()) {
        return false;
      }
      FluidStack current = readFluid(this.container);
      return (
        current.isEmpty() ||
        FluidStack.isSameFluidSameComponents(current, stack)
      );
    }

    @Override
    public int fill(FluidStack resource, FluidAction action) {
      if (resource.isEmpty() || this.container.getCount() != 1) {
        return 0;
      }
      FluidStack current = readFluid(this.container);
      if (
        !current.isEmpty() &&
        !FluidStack.isSameFluidSameComponents(current, resource)
      ) {
        return 0;
      }
      int space = capacity - current.getAmount();
      int accepted = Math.min(space, resource.getAmount());
      if (accepted <= 0) {
        return 0;
      }
      if (action.execute()) {
        FluidStack updated = current.isEmpty()
          ? resource.copyWithAmount(accepted)
          : current.copyWithAmount(current.getAmount() + accepted);
        writeFluid(this.container, updated);
      }
      return accepted;
    }

    @Override
    public FluidStack drain(FluidStack resource, FluidAction action) {
      if (resource.isEmpty() || this.container.getCount() != 1) {
        return FluidStack.EMPTY;
      }
      FluidStack current = readFluid(this.container);
      if (
        current.isEmpty() ||
        !FluidStack.isSameFluidSameComponents(current, resource)
      ) {
        return FluidStack.EMPTY;
      }
      return drain(resource.getAmount(), action);
    }

    @Override
    public FluidStack drain(int maxDrain, FluidAction action) {
      if (maxDrain <= 0 || this.container.getCount() != 1) {
        return FluidStack.EMPTY;
      }
      FluidStack current = readFluid(this.container);
      if (current.isEmpty()) {
        return FluidStack.EMPTY;
      }
      int drainedAmount = Math.min(maxDrain, current.getAmount());
      FluidStack drained = current.copyWithAmount(drainedAmount);
      if (action.execute()) {
        int remaining = current.getAmount() - drainedAmount;
        writeFluid(
          this.container,
          remaining <= 0 ? FluidStack.EMPTY : current.copyWithAmount(remaining)
        );
      }
      return drained;
    }
  }
}
