/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.item;

import aestastel.coraconic.common.blockentity.FluidStorageUnitCreativeBlockEntity;
import aestastel.coraconic.common.blockentity.ModBlockEntityType;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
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
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;

/**
 * 流体存储单元 创造方块物品：空状态销毁所有注入流体，满状态按 2,147,483,647 mB
 * 无限输出对应流体且销毁同种输入流体，自身内容量不变。
 *
 * <p>Block item for the Fluid Storage Unit Creative: voids all filled fluids
 * when empty; when holding a fluid ({@link Integer#MAX_VALUE} mB), infinitely
 * outputs it and voids matching incoming fluids without mutating NBT.
 */
public class FluidStorageUnitCreativeItem extends BlockItem {

  private static final int BAR_COLOR = 0x4EB6DF;

  public FluidStorageUnitCreativeItem(Block block, Item.Properties properties) {
    super(block, properties.stacksTo(1));
  }

  /** 创建装满指定流体的流体存储单元 创造物品栈。 */
  public static ItemStack createFilledStack(
    Fluid fluid,
    HolderLookup.Provider registries
  ) {
    ItemStack stack = new ItemStack(ModItems.FLUID_STORAGE_UNIT_CREATIVE.get());
    FluidStack fluidStack = new FluidStack(
      fluid,
      FluidStorageUnitCreativeBlockEntity.CAPACITY
    );
    if (!fluidStack.isEmpty()) {
      CompoundTag tag = new CompoundTag();
      BlockEntity.addEntityType(
        tag,
        ModBlockEntityType.FLUID_STORAGE_UNIT_CREATIVE_ENTITY.get()
      );
      tag.put("Fluid", fluidStack.save(registries));
      stack.set(DataComponents.BLOCK_ENTITY_DATA, CustomData.of(tag));
    }
    return stack;
  }

  /** {@return 物品形式的流体能力} */
  public IFluidHandlerItem getFluidHandler(ItemStack stack) {
    return new CreativeItemFluidHandler(stack);
  }

  @Override
  public boolean isBarVisible(ItemStack stack) {
    return true;
  }

  @Override
  public int getBarWidth(ItemStack stack) {
    return readFluid(stack).isEmpty() ? 0 : 13;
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
    FluidStorageUnitItem.appendFluidTooltip(
      tooltipComponents,
      readFluid(stack),
      FluidStorageUnitCreativeBlockEntity.CAPACITY
    );
  }

  /**
   * 获取创造流体存储单元物品中保存的流体数据（非空时固定显示满容量）。
   *
   * <p>Reads the stored fluid stack from the creative item's block entity data.
   */
  public static FluidStack getStoredFluid(ItemStack stack) {
    return readFluid(stack);
  }

  private static FluidStack readFluid(ItemStack stack) {
    CustomData data = stack.get(DataComponents.BLOCK_ENTITY_DATA);
    if (data == null) {
      return FluidStack.EMPTY;
    }
    CompoundTag tag = data.copyTag();
    if (!tag.contains("Fluid", Tag.TAG_COMPOUND)) {
      return FluidStack.EMPTY;
    }
    FluidStack parsed = FluidStack.parseOptional(
      RegistryAccess.EMPTY,
      tag.getCompound("Fluid")
    );
    return parsed.isEmpty()
      ? FluidStack.EMPTY
      : parsed.copyWithAmount(FluidStorageUnitCreativeBlockEntity.CAPACITY);
  }

  private static final class CreativeItemFluidHandler
    implements IFluidHandlerItem
  {

    private final ItemStack container;

    private CreativeItemFluidHandler(ItemStack container) {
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
      return tank == 0 ? FluidStorageUnitCreativeBlockEntity.CAPACITY : 0;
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
      return resource.getAmount();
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
      return current.copyWithAmount(resource.getAmount());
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
      return current.copyWithAmount(maxDrain);
    }
  }
}
