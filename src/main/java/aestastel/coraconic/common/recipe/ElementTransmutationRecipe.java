/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

/**
 * 元素嬗变仪配方：按数量无序匹配 1 至 5 组原料，并在加工完成后产出单个结果物品栈。
 *
 * <p>配方允许原料放在五个原料槽的任意位置。{@code energy} 为完整加工过程的总耗能，
 * {@code time} 为所需 tick 数。
 *
 * <p>Element transmutation recipe: matches 1 to 5 counted ingredient groups in
 * any input slot, then produces the result after processing. Energy is the
 * total cost of the process and time is the number of ticks.
 */
public record ElementTransmutationRecipe(
  List<ElementTransmutationIngredient> ingredients,
  ItemStack result,
  int energy,
  int time
) implements Recipe<ElementTransmutationRecipeInput> {

  public static final MapCodec<ElementTransmutationRecipe> CODEC =
    RecordCodecBuilder.mapCodec(instance ->
      instance
        .group(
          ElementTransmutationIngredient.CODEC
            .listOf()
            .fieldOf("ingredients")
            .forGetter(ElementTransmutationRecipe::ingredients),
          ItemStack.STRICT_CODEC
            .fieldOf("result")
            .forGetter(ElementTransmutationRecipe::result),
          Codec.INT
            .optionalFieldOf("energy", 512_000)
            .forGetter(ElementTransmutationRecipe::energy),
          Codec.intRange(1, 72_000)
            .optionalFieldOf("time", 120)
            .forGetter(ElementTransmutationRecipe::time)
        )
        .apply(instance, ElementTransmutationRecipe::new)
    );

  public static final StreamCodec<
    RegistryFriendlyByteBuf,
    ElementTransmutationRecipe
  > STREAM_CODEC = StreamCodec.of(
    ElementTransmutationRecipe::toNetwork,
    ElementTransmutationRecipe::fromNetwork
  );

  public ElementTransmutationRecipe {
    ingredients = List.copyOf(ingredients);
    if (ingredients.isEmpty() || ingredients.size() > 5) {
      throw new IllegalArgumentException(
        "Element transmutation recipes require 1 to 5 ingredient groups"
      );
    }
    if (energy < 0) {
      throw new IllegalArgumentException(
        "Element transmutation recipe energy must not be negative"
      );
    }
    if (time < 1) {
      throw new IllegalArgumentException(
        "Element transmutation recipe time must be positive"
      );
    }
  }

  @Override
  public boolean matches(
    ElementTransmutationRecipeInput input,
    Level level
  ) {
    return findAssignment(input.items()) != null;
  }

  /**
   * 为当前输入计算一个完整原料分配（二分图最大流）。
   *
   * <p>Computes a complete ingredient assignment using bipartite max flow.
   */
  private int[][] findAssignment(List<ItemStack> stacks) {
    int slotCount = stacks.size();
    int ingredientCount = this.ingredients.size();
    if (slotCount == 0 || ingredientCount == 0) {
      return null;
    }

    int source = 0;
    int slotBase = 1;
    int ingredientBase = slotBase + slotCount;
    int sink = ingredientBase + ingredientCount;
    int nodeCount = sink + 1;

    int[][] capacity = new int[nodeCount][nodeCount];
    int[][] edgeCapacity = new int[slotCount][ingredientCount];
    int demand = 0;

    for (int slot = 0; slot < slotCount; slot++) {
      ItemStack stack = stacks.get(slot);
      int count = stack.getCount();
      if (stack.isEmpty() || count <= 0) {
        continue;
      }

      capacity[source][slotBase + slot] = count;
      for (int index = 0; index < ingredientCount; index++) {
        ElementTransmutationIngredient required = this.ingredients.get(index);
        if (!required.test(stack)) {
          continue;
        }
        int edge = Math.min(count, required.count());
        capacity[slotBase + slot][ingredientBase + index] = edge;
        edgeCapacity[slot][index] = edge;
      }
    }

    for (int index = 0; index < ingredientCount; index++) {
      int count = this.ingredients.get(index).count();
      capacity[ingredientBase + index][sink] = count;
      demand += count;
    }

    int flow = 0;
    int[] parent = new int[nodeCount];
    while (true) {
      Arrays.fill(parent, -1);
      parent[source] = source;
      ArrayDeque<Integer> queue = new ArrayDeque<>();
      queue.addLast(source);

      while (!queue.isEmpty() && parent[sink] == -1) {
        int current = queue.removeFirst();
        for (int next = 0; next < nodeCount; next++) {
          if (parent[next] == -1 && capacity[current][next] > 0) {
            parent[next] = current;
            queue.addLast(next);
          }
        }
      }

      if (parent[sink] == -1) {
        break;
      }

      int added = Integer.MAX_VALUE;
      for (int node = sink; node != source; node = parent[node]) {
        added = Math.min(added, capacity[parent[node]][node]);
      }
      for (int node = sink; node != source; node = parent[node]) {
        capacity[parent[node]][node] -= added;
        capacity[node][parent[node]] += added;
      }
      flow += added;
    }

    if (flow != demand) {
      return null;
    }

    int[][] allocation = new int[slotCount][ingredientCount];
    for (int slot = 0; slot < slotCount; slot++) {
      for (int index = 0; index < ingredientCount; index++) {
        allocation[slot][index] =
          edgeCapacity[slot][index] -
          capacity[slotBase + slot][ingredientBase + index];
      }
    }
    return allocation;
  }

  public void consume(Container container) {
    consume(container, 0);
  }

  public void consume(Container container, int startSlot) {
    List<ItemStack> stacks = new ArrayList<>(5);
    for (int offset = 0; offset < 5; offset++) {
      int slot = startSlot + offset;
      stacks.add(
        slot < container.getContainerSize()
          ? container.getItem(slot)
          : ItemStack.EMPTY
      );
    }

    int[][] allocation = findAssignment(stacks);
    if (allocation == null) {
      return;
    }

    for (int offset = 0; offset < 5; offset++) {
      int amount = 0;
      for (int index = 0; index < this.ingredients.size(); index++) {
        amount += allocation[offset][index];
      }
      if (amount > 0) {
        container.removeItem(startSlot + offset, amount);
      }
    }
  }

  @Override
  public ItemStack assemble(
    ElementTransmutationRecipeInput input,
    HolderLookup.Provider registries
  ) {
    return this.result.copy();
  }

  @Override
  public boolean canCraftInDimensions(int width, int height) {
    return true;
  }

  @Override
  public ItemStack getResultItem(HolderLookup.Provider registries) {
    return this.result.copy();
  }

  @Override
  public NonNullList<Ingredient> getIngredients() {
    NonNullList<Ingredient> list = NonNullList.create();
    for (ElementTransmutationIngredient ingredient : this.ingredients) {
      list.add(ingredient.ingredient());
    }
    return list;
  }

  public int energyForTick(int progress) {
    if (this.energy <= 0) {
      return 0;
    }

    int clampedProgress = Math.max(0, Math.min(progress, this.time - 1));
    int perTick = Math.max(1, this.energy / this.time);
    long consumedBefore = (long) perTick * clampedProgress;
    long remaining = (long) this.energy - consumedBefore;
    if (remaining <= 0L) {
      return 0;
    }
    if (progress >= this.time - 1) {
      return (int) Math.min(remaining, Integer.MAX_VALUE);
    }
    return (int) Math.min((long) perTick, remaining);
  }

  @Override
  public RecipeSerializer<?> getSerializer() {
    return ModRecipes.ELEMENT_TRANSMUTATION_SERIALIZER.get();
  }

  @Override
  public RecipeType<?> getType() {
    return ModRecipes.ELEMENT_TRANSMUTATION_TYPE.get();
  }

  private static void toNetwork(
    RegistryFriendlyByteBuf buffer,
    ElementTransmutationRecipe recipe
  ) {
    buffer.writeVarInt(recipe.ingredients.size());
    for (ElementTransmutationIngredient ingredient : recipe.ingredients) {
      ElementTransmutationIngredient.STREAM_CODEC.encode(buffer, ingredient);
    }
    ItemStack.STREAM_CODEC.encode(buffer, recipe.result);
    buffer.writeVarInt(recipe.energy);
    buffer.writeVarInt(recipe.time);
  }

  private static ElementTransmutationRecipe fromNetwork(
    RegistryFriendlyByteBuf buffer
  ) {
    int size = buffer.readVarInt();
    List<ElementTransmutationIngredient> ingredients = new ArrayList<>(size);
    for (int index = 0; index < size; index++) {
      ingredients.add(
        ElementTransmutationIngredient.STREAM_CODEC.decode(buffer)
      );
    }
    ItemStack result = ItemStack.STREAM_CODEC.decode(buffer);
    int energy = buffer.readVarInt();
    int time = buffer.readVarInt();
    return new ElementTransmutationRecipe(ingredients, result, energy, time);
  }
}
