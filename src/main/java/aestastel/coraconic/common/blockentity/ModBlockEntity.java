/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.blockentity;

import aestastel.coraconic.common.menu.ItemStorageUnitMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * 物品存储单元方块实体：保存 81 / 162 / 243 格物品栏，并提供容器与菜单能力。
 *
 * <p>三个等级共用本类，容量由方块实体类型在创建实例时传入。本类同时扮演：
 * <ul>
 *   <li>{@link BlockEntity} —— 挂载在方块上，负责存档的保存与读取；</li>
 *   <li>{@link Container} —— 让原版菜单与槽位系统能够读写库存；</li>
 *   <li>{@link MenuProvider} —— 右键方块时向玩家打开 {@link ItemStorageUnitMenu}。</li>
 * </ul>
 *
 * <p>Item Storage Unit block entity shared by all tiers. The capacity is supplied by
 * the block entity type when an instance is created. It acts as a
 * {@link BlockEntity} for persistence, a {@link Container} for the vanilla slot
 * system, and a {@link MenuProvider} for opening the GUI.
 */
public class ModBlockEntity
  extends BlockEntity
  implements Container, MenuProvider
{

  /** 本实例的槽位总数，决定界面宽度与菜单布局。 */
  private final int slots;

  /**
   * 物品栏实现。NeoForge 的 {@link ItemStackHandler} 负责实际的槽位读写，
   * 内容变化时标记方块实体为已修改，确保退出世界前会写回存档。
   *
   * <p>Backing inventory. Changes mark the block entity dirty so the contents
   * are written back to the save file.
   */
  private final ItemStackHandler itemHandler;

  public ModBlockEntity(
    BlockEntityType<?> type,
    BlockPos pos,
    BlockState state,
    int slots
  ) {
    super(type, pos, state);
    this.slots = slots;
    this.itemHandler = new ItemStackHandler(slots) {
      @Override
      protected void onContentsChanged(int slot) {
        ModBlockEntity.this.setChanged();
      }
    };
  }

  /**
   * 暴露底层物品栏，供能力注册（漏斗、管道等）使用。
   *
   * <p>Exposes the backing inventory for capability registration (hoppers,
   * pipes, and other automation).
   *
   * @return 物品栏处理器 / the item handler
   */
  public ItemStackHandler getItemHandler() {
    return itemHandler;
  }

  // ---------------------------------------------------------------------------
  // 物品组件 / Item components（潜影盒式内容保存）
  // ---------------------------------------------------------------------------

  /**
   * 把当前内容写入 {@code minecraft:block_entity_data} 组件。
   *
   * <p>原版 {@code minecraft:container}（{@link ItemContainerContents}）硬编码了
   * 256 格上限，会导致 486 格卓越物品存储单元在 256 格后存放物品时直接崩溃；
   * 改为 {@code BLOCK_ENTITY_DATA} 统一保存全容量库存。
   *
   * <p>Writes the inventory into {@code minecraft:block_entity_data} instead of
   * {@code minecraft:container}, avoiding vanilla's 256-slot hard cap on
   * {@link ItemContainerContents}.
   */
  @Override
  protected void collectImplicitComponents(
    DataComponentMap.Builder components
  ) {
    super.collectImplicitComponents(components);
    // 空容器不写入组件，使空单元仍能与新合成单元正常堆叠。
    // Empty containers do not get the component, so empty units still stack
    // with freshly crafted ones.
    if (isEmpty() || this.level == null) {
      return;
    }
    CompoundTag tag = new CompoundTag();
    saveAdditional(tag, this.level.registryAccess());
    if (!tag.isEmpty()) {
      BlockEntity.addEntityType(tag, this.getType());
      components.set(
        DataComponents.BLOCK_ENTITY_DATA,
        CustomData.of(tag)
      );
    }
  }

  /**
   * 放置方块时兼容恢复旧存档的 {@code minecraft:container} 组件内容。
   *
   * <p>新版本内容通过 {@code BLOCK_ENTITY_DATA} 经由 {@link #loadAdditional} 恢复；
   * 仅当物品上显式带有旧版 {@code CONTAINER} 组件时才写入，避免覆盖已加载的库存。
   *
   * <p>Restores legacy {@code minecraft:container} components if present without
   * wiping inventories loaded via {@code minecraft:block_entity_data}.
   */
  @Override
  protected void applyImplicitComponents(
    BlockEntity.DataComponentInput componentInput
  ) {
    super.applyImplicitComponents(componentInput);
    ItemContainerContents legacyContainer = componentInput.get(
      DataComponents.CONTAINER
    );
    if (legacyContainer == null) {
      return;
    }
    NonNullList<ItemStack> items = NonNullList.withSize(
      slots,
      ItemStack.EMPTY
    );
    legacyContainer.copyInto(items);
    for (int slot = 0; slot < slots; slot++) {
      itemHandler.setStackInSlot(slot, items.get(slot));
    }
  }

  /**
   * 保存到物品时移除 NBT 中的 inventory。
   */
  @Deprecated
  @Override
  public void removeComponentsFromTag(CompoundTag tag) {
    tag.remove("inventory");
  }

  // ---------------------------------------------------------------------------
  // MenuProvider
  // ---------------------------------------------------------------------------

  /**
   * 界面标题：直接使用方块名称，三个等级会自动显示各自的翻译。
   *
   * <p>GUI title taken from the block name, so each tier shows its own
   * translation automatically.
   */
  @Override
  public Component getDisplayName() {
    return getBlockState().getBlock().getName();
  }

  /**
   * 由服务端创建菜单实例，客户端会收到同一窗口 ID 并自行构建对应菜单。
   *
   * <p>Creates the menu on the server; the client builds its own instance with
   * the same window id.
   */
  @Override
  public ItemStorageUnitMenu createMenu(
    int containerId,
    Inventory playerInventory,
    Player player
  ) {
    return new ItemStorageUnitMenu(containerId, playerInventory, this);
  }

  // ---------------------------------------------------------------------------
  // Container
  // ---------------------------------------------------------------------------

  @Override
  public int getContainerSize() {
    return slots;
  }

  @Override
  public boolean isEmpty() {
    for (int slot = 0; slot < slots; slot++) {
      if (!itemHandler.getStackInSlot(slot).isEmpty()) {
        return false;
      }
    }
    return true;
  }

  @Override
  public ItemStack getItem(int slot) {
    return itemHandler.getStackInSlot(slot);
  }

  @Override
  public ItemStack removeItem(int slot, int amount) {
    return itemHandler.extractItem(slot, amount, false);
  }

  @Override
  public ItemStack removeItemNoUpdate(int slot) {
    return itemHandler.extractItem(
      slot,
      itemHandler.getStackInSlot(slot).getCount(),
      false
    );
  }

  @Override
  public void setItem(int slot, ItemStack stack) {
    itemHandler.setStackInSlot(slot, stack);
  }

  /**
   * 玩家是否仍能使用该容器：方块实体与玩家距离不超过 4 格。
   *
   * <p>Whether the player can still use this container (within 4 blocks).
   */
  @Override
  public boolean stillValid(Player player) {
    return Container.stillValidBlockEntity(this, player);
  }

  @Override
  public void clearContent() {
    for (int slot = 0; slot < slots; slot++) {
      itemHandler.setStackInSlot(slot, ItemStack.EMPTY);
    }
  }

  // ---------------------------------------------------------------------------
  // 存档 / Persistence
  // ---------------------------------------------------------------------------

  @Override
  public void saveAdditional(
    CompoundTag tag,
    HolderLookup.Provider registries
  ) {
    super.saveAdditional(tag, registries);
    tag.put("inventory", itemHandler.serializeNBT(registries));
  }

  @Override
  public void loadAdditional(
    CompoundTag tag,
    HolderLookup.Provider registries
  ) {
    super.loadAdditional(tag, registries);
    if (tag.contains("inventory", Tag.TAG_COMPOUND)) {
      // 使用临时处理器反序列化后再按当前容量逐格复制，防止跨等级升级继承 NBT 时 Size 被缩小
      ItemStackHandler loaded = new ItemStackHandler();
      loaded.deserializeNBT(registries, tag.getCompound("inventory"));
      clearContent();
      int copyCount = Math.min(this.slots, loaded.getSlots());
      for (int slot = 0; slot < copyCount; slot++) {
        this.itemHandler.setStackInSlot(slot, loaded.getStackInSlot(slot));
      }
    }
  }
}
