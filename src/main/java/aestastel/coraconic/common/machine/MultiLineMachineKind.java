/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.machine;

import aestastel.coraconic.CoraconicTech;
import aestastel.coraconic.common.machine.upgrade.MachineBatchSupport;
import aestastel.coraconic.common.machine.upgrade.MachineUpgradeTable;
import aestastel.coraconic.common.recipe.CircuitEtchingRecipe;
import aestastel.coraconic.common.recipe.CrushingRecipe;
import aestastel.coraconic.common.recipe.ExtractionSeparationRecipe;
import aestastel.coraconic.common.recipe.InstrumentAssemblingRecipe;
import aestastel.coraconic.common.recipe.InstrumentAssemblingRecipeInput;
import aestastel.coraconic.common.recipe.ModRecipes;
import aestastel.coraconic.common.recipe.RecipeProcessState;
import aestastel.coraconic.common.recipe.ResonanceCrystallizingRecipe;
import aestastel.coraconic.common.recipe.ResonanceCrystallizingRecipeInput;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

/**
 * 多线程工作机器（强化 3 线 / 跃升 5 线 / 卓越 7 线）的机器种类配置与配方适配。
 *
 * <p>统一承载粉碎仪、熔炼冶金仪、共振晶化仪、电路蚀刻仪与器械组合仪的多产线
 * GUI 布局参数与配方推进逻辑；所有多线程产线均采用水平排列输入槽。
 */
public enum MultiLineMachineKind {
  CRUSHING(
    1,
    176,
    42,
    76,
    118,
    149,
    148,
    8,
    "textures/gui/crushing_machine_enhanced.png",
    "textures/gui/crushing_machine_ascendant.png",
    "textures/gui/crushing_machine_superior.png"
  ) {
    @Override
    public LineState createLineState() {
      return new TypedLineState<>(
        ModRecipes.CRUSHING_TYPE.get(),
        1,
        10,
        (reader, first) -> new SingleRecipeInput(reader.get(first)),
        CrushingRecipe::time,
        (recipe, profile, progress, maxProgress, speedNum, batchSize) ->
          recipe.energyPerTick() * batchSize,
        (recipe, input, reg) -> recipe.assemble(input, reg),
        (recipe, container, first) -> container.removeItem(first, 1)
      );
    }
  },
  EXTRACTION_SEPARATION(
    1,
    176,
    42,
    76,
    118,
    149,
    148,
    8,
    "textures/gui/extraction_separator_enhanced.png",
    "textures/gui/extraction_separator_ascendant.png",
    "textures/gui/extraction_separator_superior.png"
  ) {
    @Override
    public LineState createLineState() {
      return new TypedLineState<>(
        ModRecipes.EXTRACTION_SEPARATION_TYPE.get(),
        1,
        40,
        (reader, first) -> new SingleRecipeInput(reader.get(first)),
        ExtractionSeparationRecipe::time,
        (recipe, profile, progress, maxProgress, speedNum, batchSize) ->
          recipe.energyPerTick() * batchSize,
        (recipe, input, reg) -> recipe.assemble(input, reg),
        (recipe, container, first) -> container.removeItem(first, 1)
      );
    }
  },
  SMELTING_METALLURGY(
    1,
    176,
    42,
    76,
    118,
    149,
    148,
    8,
    "textures/gui/smelting_metallurgy_furnace_enhanced.png",
    "textures/gui/smelting_metallurgy_furnace_ascendant.png",
    "textures/gui/smelting_metallurgy_furnace_superior.png"
  ) {
    @Override
    public LineState createLineState() {
      return new TypedLineState<>(
        RecipeType.SMELTING,
        1,
        200,
        (reader, first) -> new SingleRecipeInput(reader.get(first)),
        SmeltingRecipe::getCookingTime,
        (recipe, profile, progress, maxProgress, speedNum, batchSize) ->
          (profile instanceof SmeltingMetallurgyMachineProfile smelt
            ? smelt.energyPerTick()
            : 2) * batchSize,
        (recipe, input, reg) -> recipe.assemble(input, reg),
        (recipe, container, first) -> container.removeItem(first, 1)
      );
    }
  },
  RESONANCE_CRYSTALLIZING(
    2,
    176,
    32,
    81,
    118,
    149,
    148,
    8,
    "textures/gui/resonance_crystallizing_machine_enhanced.png",
    "textures/gui/resonance_crystallizing_machine_ascendant.png",
    "textures/gui/resonance_crystallizing_machine_superior.png"
  ) {
    @Override
    public LineState createLineState() {
      return new TypedLineState<>(
        ModRecipes.RESONANCE_CRYSTALLIZING_TYPE.get(),
        2,
        0,
        (reader, first) ->
          new ResonanceCrystallizingRecipeInput(
            List.of(reader.get(first), reader.get(first + 1))
          ),
        ResonanceCrystallizingRecipe::time,
        (recipe, profile, progress, maxProgress, speedNum, batchSize) ->
          totalEnergyForTick(
            (long) recipe.energy() * batchSize,
            progress,
            maxProgress,
            speedNum
          ),
        (recipe, input, reg) -> recipe.assemble(input, reg),
        (recipe, container, first) -> recipe.consume(container, first)
      );
    }
  },
  CIRCUIT_ETCHING(
    5,
    216,
    18,
    123,
    155,
    189,
    188,
    28,
    "textures/gui/circuit_etching_machine_enhanced.png",
    "textures/gui/circuit_etching_machine_ascendant.png",
    "textures/gui/circuit_etching_machine_superior.png"
  ) {
    @Override
    public LineState createLineState() {
      return new TypedLineState<>(
        ModRecipes.CIRCUIT_ETCHING_TYPE.get(),
        5,
        0,
        (reader, first) -> createFiveInput(reader, first),
        CircuitEtchingRecipe::time,
        (recipe, profile, progress, maxProgress, speedNum, batchSize) ->
          totalEnergyForTick(
            (long) recipe.energy() * batchSize,
            progress,
            maxProgress,
            speedNum
          ),
        (recipe, input, reg) -> recipe.assemble(input, reg),
        (recipe, container, first) -> recipe.consume(container, first)
      );
    }
  },
  INSTRUMENT_ASSEMBLING(
    5,
    216,
    18,
    123,
    155,
    189,
    188,
    28,
    "textures/gui/instrument_assembling_machine_enhanced.png",
    "textures/gui/instrument_assembling_machine_ascendant.png",
    "textures/gui/instrument_assembling_machine_superior.png"
  ) {
    @Override
    public LineState createLineState() {
      return new TypedLineState<>(
        ModRecipes.INSTRUMENT_ASSEMBLING_TYPE.get(),
        5,
        0,
        (reader, first) -> createFiveInput(reader, first),
        InstrumentAssemblingRecipe::time,
        (recipe, profile, progress, maxProgress, speedNum, batchSize) ->
          totalEnergyForTick(
            (long) recipe.energy() * batchSize,
            progress,
            maxProgress,
            speedNum
          ),
        (recipe, input, reg) -> recipe.assemble(input, reg),
        (recipe, container, first) -> recipe.consume(container, first)
      );
    }
  };

  private final int inputsPerLine;
  private final int guiWidth;
  private final int inputStartX;
  private final int arrowX;
  private final int outputX;
  private final int energyBarX;
  private final int dischargeSlotX;
  private final int inventoryStartX;
  private final ResourceLocation enhancedTexture;
  private final ResourceLocation ascendantTexture;
  private final ResourceLocation superiorTexture;

  MultiLineMachineKind(
    int inputsPerLine,
    int guiWidth,
    int inputStartX,
    int arrowX,
    int outputX,
    int energyBarX,
    int dischargeSlotX,
    int inventoryStartX,
    String enhancedTexturePath,
    String ascendantTexturePath,
    String superiorTexturePath
  ) {
    this.inputsPerLine = inputsPerLine;
    this.guiWidth = guiWidth;
    this.inputStartX = inputStartX;
    this.arrowX = arrowX;
    this.outputX = outputX;
    this.energyBarX = energyBarX;
    this.dischargeSlotX = dischargeSlotX;
    this.inventoryStartX = inventoryStartX;
    this.enhancedTexture = ResourceLocation.fromNamespaceAndPath(
      CoraconicTech.MODID,
      enhancedTexturePath
    );
    this.ascendantTexture = ResourceLocation.fromNamespaceAndPath(
      CoraconicTech.MODID,
      ascendantTexturePath
    );
    this.superiorTexture = ResourceLocation.fromNamespaceAndPath(
      CoraconicTech.MODID,
      superiorTexturePath
    );
  }

  public abstract LineState createLineState();

  public int inputsPerLine() {
    return this.inputsPerLine;
  }

  public int guiWidth() {
    return this.guiWidth;
  }

  public int inputStartX() {
    return this.inputStartX;
  }

  public int arrowX() {
    return this.arrowX;
  }

  public int outputX() {
    return this.outputX;
  }

  public int energyBarX() {
    return this.energyBarX;
  }

  public int dischargeSlotX() {
    return this.dischargeSlotX;
  }

  public int inventoryStartX() {
    return this.inventoryStartX;
  }

  public ResourceLocation texture(int lineCount) {
    if (lineCount >= 7) {
      return this.superiorTexture;
    }
    if (lineCount >= 5) {
      return this.ascendantTexture;
    }
    return this.enhancedTexture;
  }

  private static InstrumentAssemblingRecipeInput createFiveInput(
    SlotReader reader,
    int first
  ) {
    List<ItemStack> stacks = new ArrayList<>(5);
    for (int i = 0; i < 5; i++) {
      stacks.add(reader.get(first + i));
    }
    return new InstrumentAssemblingRecipeInput(stacks);
  }

  private static int totalEnergyForTick(
    long totalEnergy,
    int progress,
    int maxProgress,
    int speedNumerator
  ) {
    int totalTicks = Math.max(
      1,
      (maxProgress + speedNumerator - 1) / speedNumerator
    );
    int tickIndex = Math.min(progress / speedNumerator, totalTicks - 1);
    long clampedEnergy = Math.max(0L, totalEnergy);
    long before = clampedEnergy * tickIndex / totalTicks;
    long after = clampedEnergy * (tickIndex + 1L) / totalTicks;
    return (int) Math.min(Integer.MAX_VALUE, Math.max(0L, after - before));
  }

  /** 单条产线的配方匹配与进度推进状态抽象。 */
  public interface LineState {
    boolean hasRecipe();

    boolean hasProgress();

    int getProgress();

    int getMaxProgress();

    @Nullable ResourceLocation getRecipeId();

    /**
     * 推进单条产线一个 tick：恢复/匹配配方、检查输出兼容、计算并返回所需能量，
     * 或者在输入失效/无匹配时清理进度。
     */
    boolean processTick(
      Level level,
      Container container,
      ItemStackHandler inventory,
      int firstInputSlot,
      int outputSlot,
      MachineProfile profile,
      int speedNumerator,
      int speedDenominator,
      int speedUpgradeCount,
      int energyUpgradeCount,
      int maxBatchSize,
      EnergyConsumer energyConsumer,
      Runnable onChanged
    );

    void saveTo(CompoundTag tag, String recipeKey, String progressKey, String batchKey);

    void loadFrom(CompoundTag tag, String recipeKey, String progressKey, String batchKey);
  }

  @FunctionalInterface
  public interface EnergyConsumer {
    boolean tryConsume(int amount);
  }

  @FunctionalInterface
  private interface SlotReader {
    ItemStack get(int slot);
  }

  @FunctionalInterface
  private interface InputFactory<I extends RecipeInput> {
    I create(SlotReader reader, int firstInputSlot);
  }

  @FunctionalInterface
  private interface BaseTimeProvider<R> {
    int getTime(R recipe);
  }

  @FunctionalInterface
  private interface TickEnergyProvider<R> {
    int getEnergyForTick(
      R recipe,
      MachineProfile profile,
      int progress,
      int maxProgress,
      int speedNumerator,
      int batchSize
    );
  }

  @FunctionalInterface
  private interface ResultAssembler<I extends RecipeInput, R extends Recipe<I>> {
    ItemStack assemble(R recipe, I input, HolderLookup.Provider registries);
  }

  @FunctionalInterface
  private interface IngredientConsumer<R> {
    void consume(R recipe, Container container, int firstInputSlot);
  }

  private static final class TypedLineState<
    I extends RecipeInput,
    R extends Recipe<I>
  > implements LineState {

    private final RecipeType<R> recipeType;
    private final int inputsPerLine;
    private final int defaultMaxProgress;
    private final InputFactory<I> inputFactory;
    private final BaseTimeProvider<R> timeProvider;
    private final TickEnergyProvider<R> energyProvider;
    private final ResultAssembler<I, R> assembler;
    private final IngredientConsumer<R> consumer;
    private final RecipeProcessState<I, R> state;
    private int batchSize = 1;

    private TypedLineState(
      RecipeType<R> recipeType,
      int inputsPerLine,
      int defaultMaxProgress,
      InputFactory<I> inputFactory,
      BaseTimeProvider<R> timeProvider,
      TickEnergyProvider<R> energyProvider,
      ResultAssembler<I, R> assembler,
      IngredientConsumer<R> consumer
    ) {
      this.recipeType = recipeType;
      this.inputsPerLine = inputsPerLine;
      this.defaultMaxProgress = defaultMaxProgress;
      this.inputFactory = inputFactory;
      this.timeProvider = timeProvider;
      this.energyProvider = energyProvider;
      this.assembler = assembler;
      this.consumer = consumer;
      this.state = new RecipeProcessState<>(defaultMaxProgress);
    }

    @Override
    public boolean hasRecipe() {
      return this.state.hasRecipe();
    }

    @Override
    public boolean hasProgress() {
      return this.state.hasProgress();
    }

    @Override
    public int getProgress() {
      return this.state.getProgress();
    }

    @Override
    public int getMaxProgress() {
      return this.state.getMaxProgress();
    }

    @Override
    public @Nullable ResourceLocation getRecipeId() {
      return this.state.getRecipeId();
    }

    @Override
    public boolean processTick(
      Level level,
      Container container,
      ItemStackHandler inventory,
      int firstInputSlot,
      int outputSlot,
      MachineProfile profile,
      int speedNumerator,
      int speedDenominator,
      int speedUpgradeCount,
      int energyUpgradeCount,
      int maxBatchSize,
      EnergyConsumer energyConsumer,
      Runnable onChanged
    ) {
      SlotReader liveReader = inventory::getStackInSlot;
      I input = this.inputFactory.create(liveReader, firstInputSlot);
      if (!this.state.hasRecipe() && this.state.getRecipeId() != null) {
        this.state.restore(
          level,
          this.recipeType,
          input,
          recipe ->
            MachineUpgradeTable.effectiveProcessTime(
              this.timeProvider.getTime(recipe),
              speedUpgradeCount
            ) *
            speedDenominator
        );
      }

      if (this.state.hasRecipe()) {
        R active = this.state.getRecipe();
        boolean valid = active.matches(input, level);
        if (valid && this.batchSize > 1) {
          int available = availableInputBatches(
            level,
            active,
            inventory,
            firstInputSlot,
            this.batchSize
          );
          valid = available >= this.batchSize;
        }
        if (!valid) {
          reset(onChanged);
        }
      }

      if (!this.state.hasRecipe()) {
        RecipeHolder<R> holder = level
          .getRecipeManager()
          .getRecipeFor(this.recipeType, input, level)
          .orElse(null);
        if (holder == null) {
          resetProgressOnly(onChanged);
          return false;
        }
        R matched = holder.value();
        ItemStack preview = this.assembler.assemble(
          matched,
          input,
          level.registryAccess()
        );
        int outCap = MachineBatchSupport.outputCapacityBatches(
          inventory.getStackInSlot(outputSlot),
          preview
        );
        if (outCap <= 0) {
          resetProgressOnly(onChanged);
          return false;
        }
        int inputBatches = maxBatchSize <= 1
          ? 1
          : availableInputBatches(
              level,
              matched,
              inventory,
              firstInputSlot,
              Math.min(maxBatchSize, outCap)
            );
        if (inputBatches <= 0) {
          resetProgressOnly(onChanged);
          return false;
        }
        this.batchSize = Math.max(
          1,
          Math.min(maxBatchSize, Math.min(inputBatches, outCap))
        );
        int baseTime = this.timeProvider.getTime(matched);
        this.state.select(
          holder,
          MachineUpgradeTable.effectiveProcessTime(
            baseTime,
            speedUpgradeCount
          ) *
          speedDenominator
        );
        onChanged.run();
      }

      R recipe = this.state.getRecipe();
      if (recipe == null) {
        reset(onChanged);
        return false;
      }

      ItemStack previewResult = this.assembler.assemble(
        recipe,
        input,
        level.registryAccess()
      );
      if (
        MachineBatchSupport.outputCapacityBatches(
          inventory.getStackInSlot(outputSlot),
          previewResult
        ) < this.batchSize
      ) {
        return false;
      }

      int energyPerTick = MachineUpgradeTable.effectiveEnergyPerTick(
        this.energyProvider.getEnergyForTick(
          recipe,
          profile,
          this.state.getProgress(),
          this.state.getMaxProgress(),
          speedNumerator,
          this.batchSize
        ),
        energyUpgradeCount
      );
      if (energyPerTick > 0 && !energyConsumer.tryConsume(energyPerTick)) {
        return false;
      }

      this.state.addProgress(speedNumerator);
      onChanged.run();

      if (this.state.getProgress() >= this.state.getMaxProgress()) {
        ItemStack result = this.assembler.assemble(
          recipe,
          input,
          level.registryAccess()
        );
        MachineBatchSupport.insertBatchOutput(
          inventory,
          outputSlot,
          result,
          this.batchSize
        );
        for (int i = 0; i < this.batchSize; i++) {
          this.consumer.consume(recipe, container, firstInputSlot);
        }
        reset(onChanged);
      }
      return true;
    }

    private int availableInputBatches(
      Level level,
      R recipe,
      ItemStackHandler inventory,
      int firstInputSlot,
      int limit
    ) {
      if (this.inputsPerLine == 1) {
        ItemStack stack = inventory.getStackInSlot(firstInputSlot);
        return stack.isEmpty() ? 0 : Math.min(limit, stack.getCount());
      }
      return MachineBatchSupport.countAvailableBatches(
        limit,
        this.inputsPerLine,
        slot -> inventory.getStackInSlot(firstInputSlot + slot),
        dryRun -> recipe.matches(this.inputFactory.create(dryRun::getItem, 0), level),
        dryRun -> this.consumer.consume(recipe, dryRun, 0)
      );
    }

    private void reset(Runnable onChanged) {
      if (
        this.state.hasRecipe() ||
        this.state.hasProgress() ||
        this.state.getMaxProgress() != this.defaultMaxProgress ||
        this.batchSize != 1
      ) {
        this.state.reset();
        this.batchSize = 1;
        onChanged.run();
      }
    }

    private void resetProgressOnly(Runnable onChanged) {
      if (
        this.state.hasProgress() ||
        this.state.getMaxProgress() != this.defaultMaxProgress ||
        this.batchSize != 1
      ) {
        this.state.resetProgressOnly();
        this.batchSize = 1;
        onChanged.run();
      }
    }

    @Override
    public void saveTo(
      CompoundTag tag,
      String recipeKey,
      String progressKey,
      String batchKey
    ) {
      this.state.saveTo(tag, recipeKey, progressKey);
      if (this.batchSize > 1) {
        tag.putInt(batchKey, this.batchSize);
      }
    }

    @Override
    public void loadFrom(
      CompoundTag tag,
      String recipeKey,
      String progressKey,
      String batchKey
    ) {
      this.state.loadFrom(tag, recipeKey, progressKey);
      this.batchSize = Math.max(1, tag.getInt(batchKey));
    }
  }
}
