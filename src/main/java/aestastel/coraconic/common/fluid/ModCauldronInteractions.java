/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.fluid;

import aestastel.coraconic.common.block.ModBlocks;
import aestastel.coraconic.common.block.ModLayeredCauldronBlock;
import aestastel.coraconic.common.item.ModItems;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;

/**
 * 黄昏炼药锅与龙息炼药锅的桶/瓶交互表注册（4 层守恒：1 桶 = 4 瓶 = 1000 mB）。
 */
public final class ModCauldronInteractions {

  public static final CauldronInteraction.InteractionMap DUSK =
    CauldronInteraction.newInteractionMap("coraconic_dusk");

  public static final CauldronInteraction.InteractionMap DRAGON_BREATH =
    CauldronInteraction.newInteractionMap("coraconic_dragon_breath");

  private ModCauldronInteractions() {}

  public static void register() {
    Map<Item, CauldronInteraction> emptyMap = CauldronInteraction.EMPTY.map();

    // 空炼药锅：桶直接灌满 4 层，瓶倒入 1 层
    emptyMap.put(
      ModItems.DUSK_BUCKET.get(),
      (state, level, pos, player, hand, stack) ->
        CauldronInteraction.emptyBucket(
          level,
          pos,
          player,
          hand,
          stack,
          ModBlocks.DUSK_CAULDRON.get()
            .defaultBlockState()
            .setValue(
              ModLayeredCauldronBlock.LEVEL,
              ModLayeredCauldronBlock.MAX_LEVEL
            ),
          SoundEvents.BUCKET_EMPTY
        )
    );
    emptyMap.put(
      ModItems.DRAGON_BREATH_BUCKET.get(),
      (state, level, pos, player, hand, stack) ->
        CauldronInteraction.emptyBucket(
          level,
          pos,
          player,
          hand,
          stack,
          ModBlocks.DRAGON_BREATH_CAULDRON.get()
            .defaultBlockState()
            .setValue(
              ModLayeredCauldronBlock.LEVEL,
              ModLayeredCauldronBlock.MAX_LEVEL
            ),
          SoundEvents.BUCKET_EMPTY
        )
    );
    emptyMap.put(
      ModItems.DUSK_BOTTLE.get(),
      pourBottleIntoEmpty(ModBlocks.DUSK_CAULDRON)
    );
    emptyMap.put(
      Items.DRAGON_BREATH,
      pourBottleIntoEmpty(ModBlocks.DRAGON_BREATH_CAULDRON)
    );

    // 黄昏炼药锅交互：满 4 层可用空桶舀出；任意层可用玻璃瓶舀出黄昏瓶；未满可用黄昏瓶倒入
    registerFluidCauldronMap(
      DUSK.map(),
      ModItems.DUSK_BUCKET,
      ModItems.DUSK_BOTTLE
    );

    // 龙息炼药锅交互：满 4 层可用空桶舀出；任意层可用玻璃瓶舀出龙息瓶；未满可用龙息瓶倒入
    registerFluidCauldronMap(
      DRAGON_BREATH.map(),
      ModItems.DRAGON_BREATH_BUCKET,
      () -> Items.DRAGON_BREATH
    );
  }

  private static void registerFluidCauldronMap(
    Map<Item, CauldronInteraction> map,
    Supplier<? extends Item> bucketItem,
    Supplier<? extends Item> bottleItem
  ) {
    map.put(
      Items.BUCKET,
      (state, level, pos, player, hand, stack) ->
        CauldronInteraction.fillBucket(
          state,
          level,
          pos,
          player,
          hand,
          stack,
          new ItemStack(bucketItem.get()),
          s ->
            s.getValue(ModLayeredCauldronBlock.LEVEL) ==
            ModLayeredCauldronBlock.MAX_LEVEL,
          SoundEvents.BUCKET_FILL
        )
    );

    map.put(
      Items.GLASS_BOTTLE,
      (state, level, pos, player, hand, stack) -> {
        if (!level.isClientSide) {
          Item used = stack.getItem();
          player.setItemInHand(
            hand,
            ItemUtils.createFilledResult(
              stack,
              player,
              new ItemStack(bottleItem.get())
            )
          );
          player.awardStat(Stats.USE_CAULDRON);
          player.awardStat(Stats.ITEM_USED.get(used));
          ModLayeredCauldronBlock.lowerFillLevel(state, level, pos);
          level.playSound(
            null,
            pos,
            SoundEvents.BOTTLE_FILL,
            SoundSource.BLOCKS,
            1.0F,
            1.0F
          );
          level.gameEvent(null, GameEvent.FLUID_PICKUP, pos);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
      }
    );

    map.put(
      bottleItem.get(),
      (state, level, pos, player, hand, stack) -> {
        int current = state.getValue(ModLayeredCauldronBlock.LEVEL);
        if (current >= ModLayeredCauldronBlock.MAX_LEVEL) {
          return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!level.isClientSide) {
          Item used = stack.getItem();
          player.setItemInHand(
            hand,
            ItemUtils.createFilledResult(
              stack,
              player,
              new ItemStack(Items.GLASS_BOTTLE)
            )
          );
          player.awardStat(Stats.USE_CAULDRON);
          player.awardStat(Stats.ITEM_USED.get(used));
          level.setBlockAndUpdate(
            pos,
            state.setValue(ModLayeredCauldronBlock.LEVEL, current + 1)
          );
          level.playSound(
            null,
            pos,
            SoundEvents.BOTTLE_EMPTY,
            SoundSource.BLOCKS,
            1.0F,
            1.0F
          );
          level.gameEvent(null, GameEvent.FLUID_PLACE, pos);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
      }
    );
  }

  private static CauldronInteraction pourBottleIntoEmpty(
    Supplier<? extends Block> cauldronBlock
  ) {
    return (state, level, pos, player, hand, stack) -> {
      if (!level.isClientSide) {
        Item used = stack.getItem();
        player.setItemInHand(
          hand,
          ItemUtils.createFilledResult(
            stack,
            player,
            new ItemStack(Items.GLASS_BOTTLE)
          )
        );
        player.awardStat(Stats.USE_CAULDRON);
        player.awardStat(Stats.ITEM_USED.get(used));
        BlockState filled = cauldronBlock
          .get()
          .defaultBlockState()
          .setValue(
            ModLayeredCauldronBlock.LEVEL,
            ModLayeredCauldronBlock.MIN_LEVEL
          );
        level.setBlockAndUpdate(pos, filled);
        level.playSound(
          null,
          pos,
          SoundEvents.BOTTLE_EMPTY,
          SoundSource.BLOCKS,
          1.0F,
          1.0F
        );
        level.gameEvent(null, GameEvent.FLUID_PLACE, pos);
      }
      return ItemInteractionResult.sidedSuccess(level.isClientSide);
    };
  }
}
