/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.gametest;

import aestastel.coraconic.CoraconicTech;
import aestastel.coraconic.common.block.EnergyStorageUnitCreativeBlock;
import aestastel.coraconic.common.block.HeatGeneratorBlock;
import aestastel.coraconic.common.block.ModBlocks;
import aestastel.coraconic.common.blockentity.AlloyingMachineAscendantBlockEntity;
import aestastel.coraconic.common.blockentity.AlloyingMachineEnhancedBlockEntity;
import aestastel.coraconic.common.blockentity.CircuitEtchingMachineBlockEntity;
import aestastel.coraconic.common.blockentity.CrushingMachineBlockEntity;
import aestastel.coraconic.common.blockentity.EnergyStorageUnitBlockEntity;
import aestastel.coraconic.common.blockentity.EnergyStorageUnitCreativeBlockEntity;
import aestastel.coraconic.common.blockentity.FluidStorageUnitBlockEntity;
import aestastel.coraconic.common.blockentity.FluidStorageUnitCreativeBlockEntity;
import aestastel.coraconic.common.blockentity.HeatGeneratorBlockEntity;
import aestastel.coraconic.common.blockentity.InstrumentAssemblingMachineBlockEntity;
import aestastel.coraconic.common.blockentity.ModBlockEntity;
import aestastel.coraconic.common.blockentity.ResonanceCrystallizingMachineBlockEntity;
import aestastel.coraconic.common.blockentity.SolarGeneratorBlockEntity;
import aestastel.coraconic.common.energy.EnergyFaceMode;
import aestastel.coraconic.common.energy.EnergyRelativeFace;
import aestastel.coraconic.common.energy.FaceConfigCategory;
import aestastel.coraconic.common.item.FluidStorageUnitCreativeItem;
import aestastel.coraconic.common.item.ModItems;
import aestastel.coraconic.common.machine.MachineProfiles;
import aestastel.coraconic.common.machine.MachineTier;
import aestastel.coraconic.common.machine.TieredMachine;
import aestastel.coraconic.common.machine.upgrade.MachineUpgradeHolder;
import aestastel.coraconic.common.machine.upgrade.MachineUpgradeTable;
import aestastel.coraconic.common.machine.upgrade.MachineUpgradeType;
import aestastel.coraconic.common.menu.HeatGeneratorMenu;
import aestastel.coraconic.common.menu.ItemStorageUnitMenu;
import aestastel.coraconic.common.recipe.InstrumentAssemblingRecipe;
import aestastel.coraconic.common.recipe.InstrumentAssemblingRecipeInput;
import aestastel.coraconic.common.recipe.ModRecipes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * Tier 与机器规格的 GameTest。
 *
 * <p>验证等级顺序、profile 关联和机器方块声明，不依赖具体世界生成。
 *
 * <p>GameTests for tiers and machine profiles. They verify tier ordering,
 * profile association, and machine block declarations without depending on
 * world generation.
 */
@GameTestHolder(CoraconicTech.MODID)
@PrefixGameTestTemplate(false)
public final class MachineTierGameTests {

  private static final String TEMPLATE_NAMESPACE = CoraconicTech.MODID;
  private static final String TEMPLATE = "empty";

  @GameTest(
    templateNamespace = TEMPLATE_NAMESPACE,
    template = TEMPLATE,
    timeoutTicks = 40
  )
  public void tierOrder(GameTestHelper helper) {
    helper.assertTrue(
      MachineTier.PRIMITIVE.index() == 0,
      "Primitive must be tier index 0"
    );
    helper.assertTrue(
      MachineTier.ENHANCED.isAtLeast(MachineTier.PRIMITIVE),
      "Enhanced must be at least Primitive"
    );
    helper.assertTrue(
      MachineTier.SUPERIOR.isAtLeast(MachineTier.ASCENDANT),
      "Superior must be at least Ascendant"
    );
    helper.assertFalse(
      MachineTier.ENHANCED.isAtLeast(MachineTier.SUPERIOR),
      "Enhanced must not be at least Superior"
    );
    helper.succeed();
  }

  @GameTest(
    templateNamespace = TEMPLATE_NAMESPACE,
    template = TEMPLATE,
    timeoutTicks = 40
  )
  public void profilesMatchTiers(GameTestHelper helper) {
    helper.assertTrue(
      MachineProfiles.ALLOYING_PRIMITIVE.tier() == MachineTier.PRIMITIVE,
      "Alloying Machine Primitive profile must use PRIMITIVE"
    );
    helper.assertTrue(
      MachineProfiles.ALLOYING_ENHANCED.tier() == MachineTier.ENHANCED,
      "Alloying Machine Enhanced profile must use ENHANCED"
    );
    helper.assertTrue(
      MachineProfiles.RESONANCE_CRYSTALLIZING_PRIMITIVE.tier() ==
        MachineTier.PRIMITIVE,
      "Resonance Crystallizing Machine Primitive profile must use PRIMITIVE"
    );
    helper.assertTrue(
      MachineProfiles.SMELTING_METALLURGY_PRIMITIVE.tier() ==
        MachineTier.PRIMITIVE,
      "Smelting-Metallurgy Machine Primitive profile must use PRIMITIVE"
    );
    helper.assertTrue(
      MachineProfiles.INSTRUMENT_ASSEMBLING_PRIMITIVE.tier() ==
        MachineTier.PRIMITIVE,
      "Instrument Assembling Machine Primitive profile must use PRIMITIVE"
    );
    helper.assertTrue(
      MachineProfiles.CIRCUIT_ETCHING_PRIMITIVE.tier() == MachineTier.PRIMITIVE,
      "Circuit Etching Machine Primitive profile must use PRIMITIVE"
    );
    helper.assertTrue(
      MachineProfiles.CRUSHING_PRIMITIVE.tier() == MachineTier.PRIMITIVE,
      "Crushing Machine Primitive profile must use PRIMITIVE"
    );
    helper.assertTrue(
      MachineProfiles.ALLOYING_ASCENDANT.tier() == MachineTier.ASCENDANT,
      "Alloying Machine Ascendant profile must use ASCENDANT"
    );
    helper.assertTrue(
      MachineProfiles.ENERGY_STORAGE_ASCENDANT.tier() == MachineTier.ASCENDANT,
      "Energy Storage Unit Ascendant profile must use ASCENDANT"
    );
    helper.assertTrue(
      MachineProfiles.ENERGY_STORAGE_SUPERIOR.tier() == MachineTier.SUPERIOR,
      "Energy Storage Unit Superior profile must use SUPERIOR"
    );
    helper.assertTrue(
      MachineProfiles.FLUID_STORAGE_PRIMITIVE.tier() == MachineTier.PRIMITIVE,
      "Fluid Storage Unit Primitive profile must use PRIMITIVE"
    );
    helper.assertTrue(
      MachineProfiles.FLUID_STORAGE_ENHANCED.tier() == MachineTier.ENHANCED,
      "Fluid Storage Unit Enhanced profile must use ENHANCED"
    );
    helper.assertTrue(
      MachineProfiles.FLUID_STORAGE_ASCENDANT.tier() == MachineTier.ASCENDANT,
      "Fluid Storage Unit Ascendant profile must use ASCENDANT"
    );
    helper.assertTrue(
      MachineProfiles.FLUID_STORAGE_SUPERIOR.tier() == MachineTier.SUPERIOR,
      "Fluid Storage Unit Superior profile must use SUPERIOR"
    );
    helper.assertTrue(
      MachineProfiles.HEAT_GENERATOR_PRIMITIVE.tier() == MachineTier.PRIMITIVE,
      "Heat Generator Primitive profile must use PRIMITIVE"
    );
    helper.succeed();
  }

  @GameTest(
    templateNamespace = TEMPLATE_NAMESPACE,
    template = TEMPLATE,
    timeoutTicks = 40
  )
  public void machineBlocksExposeProfiles(GameTestHelper helper) {
    helper.assertTrue(
      ModBlocks.ALLOYING_MACHINE_PRIMITIVE.get() instanceof TieredMachine,
      "Alloying Machine Primitive must expose a profile"
    );
    helper.assertTrue(
      ModBlocks.ALLOYING_MACHINE_ENHANCED.get() instanceof TieredMachine,
      "Alloying Machine Enhanced must expose a profile"
    );
    helper.assertTrue(
      ModBlocks.RESONANCE_CRYSTALLIZING_MACHINE_PRIMITIVE.get() instanceof
        TieredMachine,
      "Resonance Crystallizing Machine Primitive must expose a profile"
    );
    helper.assertTrue(
      ModBlocks.SMELTING_METALLURGY_MACHINE_PRIMITIVE.get() instanceof
        TieredMachine,
      "Smelting-Metallurgy Machine Primitive must expose a profile"
    );
    helper.assertTrue(
      ModBlocks.INSTRUMENT_ASSEMBLING_MACHINE_PRIMITIVE.get() instanceof
        TieredMachine,
      "Instrument Assembling Machine Primitive must expose a profile"
    );
    helper.assertTrue(
      ModBlocks.CIRCUIT_ETCHING_MACHINE_PRIMITIVE.get() instanceof
        TieredMachine,
      "Circuit Etching Machine Primitive must expose a profile"
    );
    helper.assertTrue(
      ModBlocks.CRUSHING_MACHINE_PRIMITIVE.get() instanceof TieredMachine,
      "Crushing Machine Primitive must expose a profile"
    );
    helper.assertTrue(
      ModBlocks.CRUSHING_MACHINE_ENHANCED.get() instanceof TieredMachine &&
        ModBlocks.CRUSHING_MACHINE_ASCENDANT.get() instanceof TieredMachine &&
        ModBlocks.CRUSHING_MACHINE_SUPERIOR.get() instanceof TieredMachine &&
        ModBlocks.SMELTING_METALLURGY_MACHINE_ASCENDANT.get() instanceof
          TieredMachine &&
        ModBlocks.SMELTING_METALLURGY_MACHINE_SUPERIOR.get() instanceof
          TieredMachine &&
        ModBlocks.RESONANCE_CRYSTALLIZING_MACHINE_ASCENDANT.get() instanceof
          TieredMachine &&
        ModBlocks.RESONANCE_CRYSTALLIZING_MACHINE_SUPERIOR.get() instanceof
          TieredMachine &&
        ModBlocks.INSTRUMENT_ASSEMBLING_MACHINE_ASCENDANT.get() instanceof
          TieredMachine &&
        ModBlocks.INSTRUMENT_ASSEMBLING_MACHINE_SUPERIOR.get() instanceof
          TieredMachine &&
        ModBlocks.CIRCUIT_ETCHING_MACHINE_ASCENDANT.get() instanceof
          TieredMachine &&
        ModBlocks.CIRCUIT_ETCHING_MACHINE_SUPERIOR.get() instanceof
          TieredMachine,
      "All working machine tiers must implement TieredMachine"
    );
    helper.assertTrue(
      ModBlocks.ALLOYING_MACHINE_ASCENDANT.get() instanceof TieredMachine,
      "Alloying Machine Ascendant must expose a profile"
    );
    helper.assertTrue(
      ModBlocks.ALLOYING_MACHINE_SUPERIOR.get() instanceof TieredMachine,
      "Alloying Machine Superior must expose a profile"
    );
    helper.assertTrue(
      ModBlocks.ENERGY_STORAGE_UNIT_PRIMITIVE.get() instanceof TieredMachine,
      "Energy Storage Unit Primitive must expose a profile"
    );
    helper.assertTrue(
      ModBlocks.ENERGY_STORAGE_UNIT_SUPERIOR.get() instanceof TieredMachine,
      "Energy Storage Unit Superior must expose a profile"
    );
    helper.assertTrue(
      ModBlocks.FLUID_STORAGE_UNIT_PRIMITIVE.get() instanceof TieredMachine,
      "Fluid Storage Unit Primitive must expose a profile"
    );
    helper.assertTrue(
      ModBlocks.FLUID_STORAGE_UNIT_ENHANCED.get() instanceof TieredMachine,
      "Fluid Storage Unit Enhanced must expose a profile"
    );
    helper.assertTrue(
      ModBlocks.FLUID_STORAGE_UNIT_ASCENDANT.get() instanceof TieredMachine,
      "Fluid Storage Unit Ascendant must expose a profile"
    );
    helper.assertTrue(
      ModBlocks.FLUID_STORAGE_UNIT_SUPERIOR.get() instanceof TieredMachine,
      "Fluid Storage Unit Superior must expose a profile"
    );
    helper.assertTrue(
      ModBlocks.SOLAR_GENERATOR_PRIMITIVE.get() instanceof TieredMachine,
      "Solar Generator Primitive must expose a profile"
    );
    helper.assertTrue(
      ModBlocks.GEOMAGNETIC_GENERATOR_PRIMITIVE.get() instanceof TieredMachine,
      "Geomagnetic Generator Primitive must expose a profile"
    );
    helper.assertTrue(
      ModBlocks.HEAT_GENERATOR_PRIMITIVE.get() instanceof TieredMachine,
      "Heat Generator Primitive must expose a profile"
    );
    helper.succeed();
  }

  @GameTest(
    templateNamespace = TEMPLATE_NAMESPACE,
    template = TEMPLATE,
    timeoutTicks = 40
  )
  public void energyStoragePersistsWithoutTier(GameTestHelper helper) {
    BlockPos relativePos = new BlockPos(0, 0, 0);
    helper.setBlock(relativePos, ModBlocks.ENERGY_STORAGE_UNIT_PRIMITIVE.get());

    EnergyStorageUnitBlockEntity blockEntity = helper.getBlockEntity(
      relativePos
    );
    helper.assertTrue(
      blockEntity.getProfile().tier() == MachineTier.PRIMITIVE,
      "Energy Storage Unit Primitive must recover PRIMITIVE from its block"
    );

    blockEntity.setEnergyStored(123_456L);
    CompoundTag tag = new CompoundTag();
    blockEntity.saveAdditional(tag, helper.getLevel().registryAccess());
    long savedEnergy = 0L;
    for (long segment : tag.getLongArray("energy")) {
      savedEnergy += segment;
    }
    helper.assertTrue(
      savedEnergy == 123_456L,
      "Energy Storage Unit must persist its stored energy"
    );
    helper.assertFalse(
      tag.contains("tier") || tag.contains("machineTier"),
      "Tier must not be persisted as mutable NBT state"
    );

    blockEntity.setEnergyStored(0L);
    blockEntity.loadAdditional(tag, helper.getLevel().registryAccess());
    helper.assertTrue(
      blockEntity.getEnergyStoredLong() == 123_456L,
      "Energy Storage Unit must restore stored energy from NBT"
    );
    helper.assertTrue(
      blockEntity.getProfile().tier() == MachineTier.PRIMITIVE,
      "Tier must remain supplied by the registered block profile after load"
    );
    helper.succeed();
  }

  @GameTest(
    templateNamespace = TEMPLATE_NAMESPACE,
    template = TEMPLATE,
    timeoutTicks = 40
  )
  public void energyStorageCapability(GameTestHelper helper) {
    BlockPos relativePos = new BlockPos(0, 0, 0);
    helper.setBlock(relativePos, ModBlocks.ENERGY_STORAGE_UNIT_ASCENDANT.get());

    IEnergyStorage storage = helper
      .getLevel()
      .getCapability(
        Capabilities.EnergyStorage.BLOCK,
        helper.absolutePos(relativePos),
        null
      );
    helper.assertTrue(
      storage != null,
      "Energy Storage Unit Ascendant must expose an energy capability"
    );
    helper.assertTrue(
      storage.getMaxEnergyStored() > 0,
      "Energy capability must report a positive capacity"
    );

    BlockPos superiorPos = new BlockPos(1, 0, 0);
    helper.setBlock(superiorPos, ModBlocks.ENERGY_STORAGE_UNIT_SUPERIOR.get());
    IEnergyStorage superiorStorage = helper
      .getLevel()
      .getCapability(
        Capabilities.EnergyStorage.BLOCK,
        helper.absolutePos(superiorPos),
        null
      );
    helper.assertTrue(
      superiorStorage != null,
      "Energy Storage Unit Superior must expose an energy capability"
    );
    helper.assertTrue(
      superiorStorage.getMaxEnergyStored() > 0,
      "Superior energy capability must report a positive capacity"
    );
    helper.succeed();
  }

  @GameTest(
    templateNamespace = TEMPLATE_NAMESPACE,
    template = TEMPLATE,
    timeoutTicks = 40
  )
  public void alloyingLineLayout(GameTestHelper helper) {
    helper.assertTrue(
      AlloyingMachineEnhancedBlockEntity.INPUT_SLOT_COUNT == 3 &&
        AlloyingMachineAscendantBlockEntity.LINE_COUNT == 3,
      "Alloying machines must keep one enhanced line and three ascendant lines"
    );
    helper.assertTrue(
      AlloyingMachineAscendantBlockEntity.OUTPUT_SLOT_COUNT == 3,
      "Alloying Machine Ascendant must expose one output per line"
    );
    helper.succeed();
  }

  @GameTest(
    templateNamespace = TEMPLATE_NAMESPACE,
    template = TEMPLATE,
    timeoutTicks = 40
  )
  public void allMachinesHaveHorizontalFacing(GameTestHelper helper) {
    for (DeferredHolder<
      Block,
      ? extends Block
    > entry : ModBlocks.BLOCK.getEntries()) {
      Block block = entry.get();
      if (block instanceof TieredMachine) {
        helper.assertTrue(
          block
            .defaultBlockState()
            .hasProperty(HorizontalDirectionalBlock.FACING),
          "TieredMachine block " + entry.getId() + " must expose FACING"
        );
      }
    }
    helper.succeed();
  }

  @GameTest(
    templateNamespace = TEMPLATE_NAMESPACE,
    template = TEMPLATE,
    timeoutTicks = 40
  )
  public void relativeFaceMappingAndRotation(GameTestHelper helper) {
    helper.assertTrue(
      EnergyRelativeFace.FRONT.toWorldDirection(Direction.NORTH) ==
        Direction.NORTH,
      "NORTH facing FRONT must be NORTH"
    );
    helper.assertTrue(
      EnergyRelativeFace.LEFT.toWorldDirection(Direction.NORTH) ==
        Direction.EAST,
      "NORTH facing observer LEFT must be EAST"
    );
    helper.assertTrue(
      EnergyRelativeFace.RIGHT.toWorldDirection(Direction.NORTH) ==
        Direction.WEST,
      "NORTH facing observer RIGHT must be WEST"
    );

    BlockPos relativePos = new BlockPos(0, 0, 0);
    BlockState northState = ModBlocks.ALLOYING_MACHINE_PRIMITIVE.get()
      .defaultBlockState()
      .setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH);
    helper.setBlock(relativePos, northState);

    AlloyingMachineEnhancedBlockEntity machine = helper.getBlockEntity(
      relativePos
    );
    helper.assertTrue(
      machine.getRelativeFaceMode(EnergyRelativeFace.LEFT) ==
        EnergyFaceMode.INPUT,
      "Processing machine must default relative faces to INPUT"
    );

    EnergyFaceMode cycled = machine.cycleRelativeFaceMode(
      EnergyRelativeFace.LEFT,
      false
    );
    helper.assertTrue(
      cycled == EnergyFaceMode.BLOCKED,
      "Processing machine must cycle INPUT to BLOCKED"
    );
    helper.assertTrue(
      machine.cycleRelativeFaceMode(EnergyRelativeFace.LEFT, false) ==
        EnergyFaceMode.INPUT,
      "Processing machine must cycle BLOCKED back to INPUT"
    );
    machine.setRelativeFaceMode(
      EnergyRelativeFace.LEFT,
      EnergyFaceMode.BLOCKED
    );

    // Facing NORTH -> LEFT is EAST.
    IEnergyStorage eastNorth = helper
      .getLevel()
      .getCapability(
        Capabilities.EnergyStorage.BLOCK,
        helper.absolutePos(relativePos),
        Direction.EAST
      );
    IEnergyStorage southNorth = helper
      .getLevel()
      .getCapability(
        Capabilities.EnergyStorage.BLOCK,
        helper.absolutePos(relativePos),
        Direction.SOUTH
      );
    helper.assertTrue(
      eastNorth != null && !eastNorth.canReceive(),
      "Blocked relative LEFT (EAST when facing NORTH) must reject receive"
    );
    helper.assertTrue(
      southNorth != null && southNorth.canReceive(),
      "Unblocked relative BACK (SOUTH when facing NORTH) must accept receive"
    );

    // Rotate to EAST -> LEFT becomes SOUTH, BACK becomes WEST.
    helper
      .getLevel()
      .setBlockAndUpdate(
        helper.absolutePos(relativePos),
        northState.setValue(HorizontalDirectionalBlock.FACING, Direction.EAST)
      );
    IEnergyStorage eastAfter = helper
      .getLevel()
      .getCapability(
        Capabilities.EnergyStorage.BLOCK,
        helper.absolutePos(relativePos),
        Direction.EAST
      );
    IEnergyStorage southAfter = helper
      .getLevel()
      .getCapability(
        Capabilities.EnergyStorage.BLOCK,
        helper.absolutePos(relativePos),
        Direction.SOUTH
      );
    helper.assertTrue(
      southAfter != null && !southAfter.canReceive(),
      "After rotating EAST, relative LEFT (SOUTH) must reject receive"
    );
    helper.assertTrue(
      eastAfter != null && eastAfter.canReceive(),
      "After rotating EAST, relative FRONT (EAST) must accept receive"
    );
    helper.succeed();
  }

  @GameTest(
    templateNamespace = TEMPLATE_NAMESPACE,
    template = TEMPLATE,
    timeoutTicks = 40
  )
  public void heatGeneratorFaceModesAndCapability(GameTestHelper helper) {
    BlockPos relativePos = new BlockPos(0, 0, 0);
    helper.setBlock(
      relativePos,
      ModBlocks.HEAT_GENERATOR_PRIMITIVE.get()
        .defaultBlockState()
        .setValue(HorizontalDirectionalBlock.FACING, Direction.SOUTH)
    );

    HeatGeneratorBlockEntity generator = helper.getBlockEntity(relativePos);
    helper.assertTrue(
      generator.getDefaultFaceMode() == EnergyFaceMode.OUTPUT,
      "Heat generator must default to OUTPUT"
    );
    generator.setRelativeFaceMode(
      EnergyRelativeFace.FRONT,
      EnergyFaceMode.BLOCKED
    );

    IEnergyStorage frontStorage = helper
      .getLevel()
      .getCapability(
        Capabilities.EnergyStorage.BLOCK,
        helper.absolutePos(relativePos),
        Direction.SOUTH
      );
    IEnergyStorage backStorage = helper
      .getLevel()
      .getCapability(
        Capabilities.EnergyStorage.BLOCK,
        helper.absolutePos(relativePos),
        Direction.NORTH
      );
    helper.assertTrue(
      frontStorage != null &&
        !frontStorage.canExtract() &&
        !frontStorage.canReceive(),
      "Blocked FRONT face on heat generator must reject input and output"
    );
    helper.assertTrue(
      backStorage != null && backStorage.canExtract(),
      "Default OUTPUT BACK face on heat generator must allow extraction"
    );
    helper.succeed();
  }

  @GameTest(
    templateNamespace = TEMPLATE_NAMESPACE,
    template = TEMPLATE,
    timeoutTicks = 40
  )
  public void heatGeneratorTiersAndExtendedPassiveHeat(GameTestHelper helper) {
    helper.assertTrue(
      ((TieredMachine) ModBlocks.HEAT_GENERATOR_ENHANCED.get()).tier() ==
        MachineTier.ENHANCED &&
        ((TieredMachine) ModBlocks.HEAT_GENERATOR_ASCENDANT.get()).tier() ==
          MachineTier.ASCENDANT &&
        ((TieredMachine) ModBlocks.HEAT_GENERATOR_SUPERIOR.get()).tier() ==
          MachineTier.SUPERIOR,
      "Heat generator higher tiers must declare matching MachineTier"
    );

    BlockPos enhancedPos = new BlockPos(0, 0, 0);
    BlockPos ascendantPos = new BlockPos(2, 0, 0);
    helper.setBlock(enhancedPos, ModBlocks.HEAT_GENERATOR_ENHANCED.get());
    helper.setBlock(enhancedPos.above(), Blocks.MAGMA_BLOCK);
    helper.setBlock(ascendantPos, ModBlocks.HEAT_GENERATOR_ASCENDANT.get());
    helper.setBlock(ascendantPos.above(), Blocks.MAGMA_BLOCK);

    HeatGeneratorBlockEntity enhanced = helper.getBlockEntity(enhancedPos);
    HeatGeneratorBlockEntity ascendant = helper.getBlockEntity(ascendantPos);
    enhanced.tick();
    ascendant.tick();

    helper.assertTrue(
      enhanced.getCurrentGeneration() == 0 &&
        !helper.getBlockState(enhancedPos).getValue(HeatGeneratorBlock.LIT),
      "Enhanced heat generator must not generate passively from magma block"
    );
    helper.assertTrue(
      ascendant.getCurrentGeneration() ==
        MachineProfiles.HEAT_GENERATOR_ASCENDANT.passiveGenerationPerLava() /
          2 &&
        helper.getBlockState(ascendantPos).getValue(HeatGeneratorBlock.LIT),
      "Ascendant heat generator must generate passively from magma block and set LIT=true"
    );
    helper.succeed();
  }

  @GameTest(
    templateNamespace = TEMPLATE_NAMESPACE,
    template = TEMPLATE,
    timeoutTicks = 40
  )
  public void creativeEnergyUnitEmptyAndFullBehavior(GameTestHelper helper) {
    BlockPos emptyPos = new BlockPos(0, 0, 0);
    BlockPos fullPos = new BlockPos(2, 0, 0);
    helper.setBlock(
      emptyPos,
      ModBlocks.ENERGY_STORAGE_UNIT_CREATIVE.get()
        .defaultBlockState()
        .setValue(EnergyStorageUnitCreativeBlock.FULL, false)
    );
    helper.setBlock(
      fullPos,
      ModBlocks.ENERGY_STORAGE_UNIT_CREATIVE.get()
        .defaultBlockState()
        .setValue(EnergyStorageUnitCreativeBlock.FULL, true)
    );

    for (Direction side : Direction.values()) {
      IEnergyStorage emptyCap = helper
        .getLevel()
        .getCapability(
          Capabilities.EnergyStorage.BLOCK,
          helper.absolutePos(emptyPos),
          side
        );
      helper.assertTrue(
        emptyCap != null &&
          emptyCap.getEnergyStored() == 0 &&
          emptyCap.getMaxEnergyStored() == Integer.MAX_VALUE &&
          emptyCap.canReceive() &&
          !emptyCap.canExtract() &&
          emptyCap.receiveEnergy(1000, false) == 1000 &&
          emptyCap.getEnergyStored() == 0 &&
          emptyCap.extractEnergy(1000, false) == 0,
        "Empty creative energy unit must sink energy and stay at 0 on side " +
          side
      );

      IEnergyStorage fullCap = helper
        .getLevel()
        .getCapability(
          Capabilities.EnergyStorage.BLOCK,
          helper.absolutePos(fullPos),
          side
        );
      helper.assertTrue(
        fullCap != null &&
          fullCap.getEnergyStored() == Integer.MAX_VALUE &&
          fullCap.getMaxEnergyStored() == Integer.MAX_VALUE &&
          fullCap.canExtract() &&
          !fullCap.canReceive() &&
          fullCap.extractEnergy(1000, false) == 1000 &&
          fullCap.getEnergyStored() == Integer.MAX_VALUE &&
          fullCap.receiveEnergy(1000, false) == 0,
        "Full creative energy unit must source energy and stay at MAX_VALUE on side " +
          side
      );
    }

    helper.succeed();
  }

  @GameTest(
    templateNamespace = TEMPLATE_NAMESPACE,
    template = TEMPLATE,
    timeoutTicks = 40
  )
  public void creativeEnergyUnitFaceConfigAndActiveTransfer(
    GameTestHelper helper
  ) {
    BlockPos fullPos = new BlockPos(0, 0, 0);
    BlockPos targetPos = new BlockPos(1, 0, 0);
    helper.setBlock(
      fullPos,
      ModBlocks.ENERGY_STORAGE_UNIT_CREATIVE.get()
        .defaultBlockState()
        .setValue(EnergyStorageUnitCreativeBlock.FULL, true)
    );
    helper.setBlock(targetPos, ModBlocks.ENERGY_STORAGE_UNIT_PRIMITIVE.get());

    EnergyStorageUnitCreativeBlockEntity fullUnit = helper.getBlockEntity(
      fullPos
    );
    EnergyStorageUnitBlockEntity targetUnit = helper.getBlockEntity(targetPos);

    // 阻断 EAST 面后，能力拒绝从东面抽取且不会向东面相邻储能单元推送。
    fullUnit.setFaceMode(Direction.EAST, EnergyFaceMode.BLOCKED);
    IEnergyStorage blockedEast = helper
      .getLevel()
      .getCapability(
        Capabilities.EnergyStorage.BLOCK,
        helper.absolutePos(fullPos),
        Direction.EAST
      );
    helper.assertTrue(
      blockedEast != null &&
        !blockedEast.canExtract() &&
        blockedEast.extractEnergy(1000, false) == 0,
      "Blocked face on creative energy unit must reject extraction"
    );

    fullUnit.tick();
    helper.assertTrue(
      targetUnit.getEnergyStoredLong() == 0L,
      "Blocked east face must not push energy into adjacent storage unit"
    );

    // 恢复为 OUTPUT 后，主动向相邻储能单元推送能量，自身电量保持 MAX_VALUE。
    fullUnit.setFaceMode(Direction.EAST, EnergyFaceMode.OUTPUT);
    fullUnit.tick();
    helper.assertTrue(
      targetUnit.getEnergyStoredLong() > 0L &&
        fullUnit.getEnergyStoredLong() == Integer.MAX_VALUE,
      "Full creative energy unit must push energy into neighbour while keeping MAX_VALUE"
    );

    // 空状态相邻已充能的单元时，主动拉取并销毁能量，自身电量保持 0。
    BlockPos emptyPos = new BlockPos(3, 0, 0);
    BlockPos sourcePos = new BlockPos(4, 0, 0);
    helper.setBlock(
      emptyPos,
      ModBlocks.ENERGY_STORAGE_UNIT_CREATIVE.get()
        .defaultBlockState()
        .setValue(EnergyStorageUnitCreativeBlock.FULL, false)
    );
    helper.setBlock(sourcePos, ModBlocks.ENERGY_STORAGE_UNIT_PRIMITIVE.get());
    EnergyStorageUnitCreativeBlockEntity emptyUnit = helper.getBlockEntity(
      emptyPos
    );
    EnergyStorageUnitBlockEntity sourceUnit = helper.getBlockEntity(sourcePos);
    sourceUnit.setEnergyStored(500_000L);

    emptyUnit.tick();
    helper.assertTrue(
      sourceUnit.getEnergyStoredLong() < 500_000L &&
        emptyUnit.getEnergyStoredLong() == 0L,
      "Empty creative energy unit must drain neighbour while staying at 0"
    );
    helper.succeed();
  }

  @GameTest(
    templateNamespace = TEMPLATE_NAMESPACE,
    template = TEMPLATE,
    timeoutTicks = 40
  )
  public void creativeEnergyUnitItemAndNbtPersistence(GameTestHelper helper) {
    ItemStack emptyItem = new ItemStack(
      ModItems.ENERGY_STORAGE_UNIT_CREATIVE_EMPTY.get()
    );
    ItemStack fullItem = new ItemStack(
      ModItems.ENERGY_STORAGE_UNIT_CREATIVE_FULL.get()
    );

    helper.assertTrue(
      emptyItem.isBarVisible() &&
        emptyItem.getBarWidth() == 0 &&
        fullItem.isBarVisible() &&
        fullItem.getBarWidth() == 13 &&
        emptyItem.getBarColor() == 0x4FD784 &&
        fullItem.getBarColor() == 0x4FD784,
      "Creative energy unit items must display energy bars (0 for empty, 13 for full)"
    );

    IEnergyStorage emptyCap = emptyItem.getCapability(
      Capabilities.EnergyStorage.ITEM
    );
    IEnergyStorage fullCap = fullItem.getCapability(
      Capabilities.EnergyStorage.ITEM
    );
    helper.assertTrue(
      emptyCap != null &&
        emptyCap.getEnergyStored() == 0 &&
        emptyCap.receiveEnergy(1000, false) == 1000 &&
        emptyCap.getEnergyStored() == 0 &&
        emptyCap.extractEnergy(1000, false) == 0,
      "Empty creative energy unit item must sink energy without mutating charge"
    );
    helper.assertTrue(
      fullCap != null &&
        fullCap.getEnergyStored() == Integer.MAX_VALUE &&
        fullCap.extractEnergy(1000, false) == 1000 &&
        fullCap.getEnergyStored() == Integer.MAX_VALUE &&
        fullCap.receiveEnergy(1000, false) == 0,
      "Full creative energy unit item must source energy without mutating charge"
    );

    BlockPos emptyPos = new BlockPos(0, 0, 0);
    BlockPos fullPos = new BlockPos(2, 0, 0);
    helper.setBlock(
      emptyPos,
      ModBlocks.ENERGY_STORAGE_UNIT_CREATIVE.get()
        .defaultBlockState()
        .setValue(EnergyStorageUnitCreativeBlock.FULL, false)
    );
    helper.setBlock(
      fullPos,
      ModBlocks.ENERGY_STORAGE_UNIT_CREATIVE.get()
        .defaultBlockState()
        .setValue(EnergyStorageUnitCreativeBlock.FULL, true)
    );
    EnergyStorageUnitCreativeBlockEntity emptyEntity = helper.getBlockEntity(
      emptyPos
    );
    EnergyStorageUnitCreativeBlockEntity fullEntity = helper.getBlockEntity(
      fullPos
    );

    // 验证 loadAdditional 会忽略外部篡改的 energy NBT 并按状态钳制。
    CompoundTag tamperedEmpty = new CompoundTag();
    tamperedEmpty.putInt("energy", 123456);
    emptyEntity.loadAdditional(
      tamperedEmpty,
      helper.getLevel().registryAccess()
    );
    helper.assertTrue(
      emptyEntity.getEnergyStoredLong() == 0L,
      "Empty creative energy unit must clamp tampered NBT back to 0"
    );

    CompoundTag tamperedFull = new CompoundTag();
    tamperedFull.putInt("energy", 42);
    fullEntity.loadAdditional(tamperedFull, helper.getLevel().registryAccess());
    helper.assertTrue(
      fullEntity.getEnergyStoredLong() == Integer.MAX_VALUE,
      "Full creative energy unit must clamp tampered NBT back to MAX_VALUE"
    );

    // 验证 saveToItem 与中键选取保留对应状态物品与 energy NBT。
    BlockHitResult emptyHit = new BlockHitResult(
      Vec3.atCenterOf(helper.absolutePos(emptyPos)),
      Direction.UP,
      helper.absolutePos(emptyPos),
      false
    );
    BlockHitResult fullHit = new BlockHitResult(
      Vec3.atCenterOf(helper.absolutePos(fullPos)),
      Direction.UP,
      helper.absolutePos(fullPos),
      false
    );
    ItemStack pickedEmpty = helper
      .getBlockState(emptyPos)
      .getCloneItemStack(
        emptyHit,
        helper.getLevel(),
        helper.absolutePos(emptyPos),
        null
      );
    ItemStack pickedFull = helper
      .getBlockState(fullPos)
      .getCloneItemStack(
        fullHit,
        helper.getLevel(),
        helper.absolutePos(fullPos),
        null
      );
    CustomData emptyData = pickedEmpty.get(DataComponents.BLOCK_ENTITY_DATA);
    CustomData fullData = pickedFull.get(DataComponents.BLOCK_ENTITY_DATA);
    helper.assertTrue(
      pickedEmpty.is(ModItems.ENERGY_STORAGE_UNIT_CREATIVE_EMPTY.get()) &&
        emptyData != null &&
        emptyData.copyTag().getInt("energy") == 0,
      "Picked empty creative energy unit must keep empty item and energy=0 NBT"
    );
    helper.assertTrue(
      pickedFull.is(ModItems.ENERGY_STORAGE_UNIT_CREATIVE_FULL.get()) &&
        fullData != null &&
        fullData.copyTag().getInt("energy") == Integer.MAX_VALUE,
      "Picked full creative energy unit must keep full item and energy=MAX_VALUE NBT"
    );
    helper.succeed();
  }

  @GameTest(
    templateNamespace = TEMPLATE_NAMESPACE,
    template = TEMPLATE,
    timeoutTicks = 40
  )
  public void processingMachinesDischargeEnergySlotItems(
    GameTestHelper helper
  ) {
    BlockPos resonancePos = new BlockPos(0, 0, 0);
    BlockPos assemblingPos = new BlockPos(1, 0, 0);
    BlockPos etchingPos = new BlockPos(2, 0, 0);

    helper.setBlock(
      resonancePos,
      ModBlocks.RESONANCE_CRYSTALLIZING_MACHINE_PRIMITIVE.get()
    );
    helper.setBlock(
      assemblingPos,
      ModBlocks.INSTRUMENT_ASSEMBLING_MACHINE_PRIMITIVE.get()
    );
    helper.setBlock(
      etchingPos,
      ModBlocks.CIRCUIT_ETCHING_MACHINE_PRIMITIVE.get()
    );

    ResonanceCrystallizingMachineBlockEntity resonance = helper.getBlockEntity(
      resonancePos
    );
    InstrumentAssemblingMachineBlockEntity assembling = helper.getBlockEntity(
      assemblingPos
    );
    CircuitEtchingMachineBlockEntity etching = helper.getBlockEntity(
      etchingPos
    );

    ItemStack source = new ItemStack(
      ModItems.ENERGY_STORAGE_UNIT_CREATIVE_FULL.get()
    );
    resonance.setItem(
      ResonanceCrystallizingMachineBlockEntity.ENERGY_SLOT,
      source.copy()
    );
    assembling.setItem(
      InstrumentAssemblingMachineBlockEntity.CHARGE_SLOT,
      source.copy()
    );
    etching.setItem(
      CircuitEtchingMachineBlockEntity.CHARGE_SLOT,
      source.copy()
    );

    resonance.tick();
    assembling.tick();
    etching.tick();

    helper.assertTrue(
      resonance.getEnergyStoredLong() ==
        MachineProfiles.RESONANCE_CRYSTALLIZING_PRIMITIVE.maxEnergyInput(),
      "Resonance crystallizing machine must pull energy from energy slot item"
    );
    helper.assertTrue(
      assembling.getEnergyStoredLong() ==
        MachineProfiles.INSTRUMENT_ASSEMBLING_PRIMITIVE.maxEnergyInput(),
      "Instrument assembling machine must pull energy from energy slot item"
    );
    helper.assertTrue(
      etching.getEnergyStoredLong() ==
        MachineProfiles.CIRCUIT_ETCHING_PRIMITIVE.maxEnergyInput(),
      "Circuit etching machine must pull energy from energy slot item"
    );
    helper.succeed();
  }

  @GameTest(
    templateNamespace = TEMPLATE_NAMESPACE,
    template = TEMPLATE,
    timeoutTicks = 40
  )
  public void creativeFluidUnitBlockAndItemBehavior(GameTestHelper helper) {
    // 1. 空状态：销毁所有输入液体且自身保持空
    BlockPos emptyPos = new BlockPos(0, 0, 0);
    helper.setBlock(emptyPos, ModBlocks.FLUID_STORAGE_UNIT_CREATIVE.get());
    FluidStorageUnitCreativeBlockEntity emptyEntity = helper.getBlockEntity(
      emptyPos
    );
    helper.assertTrue(
      emptyEntity.getDefaultFaceMode() == EnergyFaceMode.INPUT &&
        emptyEntity.getCapacity() == Integer.MAX_VALUE &&
        emptyEntity.getFluidAmount() == 0,
      "Empty creative fluid unit must default to INPUT with 0 / MAX_VALUE capacity"
    );

    IFluidHandler emptyCap = helper
      .getLevel()
      .getCapability(
        Capabilities.FluidHandler.BLOCK,
        helper.absolutePos(emptyPos),
        Direction.NORTH
      );
    helper.assertTrue(
      emptyCap != null &&
        emptyCap.fill(
          new FluidStack(Fluids.WATER, 1000),
          IFluidHandler.FluidAction.EXECUTE
        ) ==
        1000 &&
        emptyCap.fill(
          new FluidStack(Fluids.LAVA, 500),
          IFluidHandler.FluidAction.EXECUTE
        ) ==
        500 &&
        emptyEntity.getFluidAmount() == 0 &&
        emptyCap.drain(1000, IFluidHandler.FluidAction.EXECUTE).isEmpty(),
      "Empty creative fluid unit must void all input fluids and stay empty"
    );

    // 2. 满状态（从满物品 NBT 载入）：无限输出、销毁同种输入、拒绝异种输入，并主动向邻接储罐推水
    BlockPos fullPos = new BlockPos(2, 0, 0);
    BlockPos targetPos = new BlockPos(3, 0, 0);
    helper.setBlock(fullPos, ModBlocks.FLUID_STORAGE_UNIT_CREATIVE.get());
    helper.setBlock(targetPos, ModBlocks.FLUID_STORAGE_UNIT_PRIMITIVE.get());

    FluidStorageUnitCreativeBlockEntity fullEntity = helper.getBlockEntity(
      fullPos
    );
    FluidStorageUnitBlockEntity targetEntity = helper.getBlockEntity(targetPos);

    ItemStack filledWaterItem = FluidStorageUnitCreativeItem.createFilledStack(
      Fluids.WATER,
      helper.getLevel().registryAccess()
    );
    CustomData waterData = filledWaterItem.get(
      DataComponents.BLOCK_ENTITY_DATA
    );
    helper.assertTrue(waterData != null, "Filled item must carry BLOCK_ENTITY_DATA");
    fullEntity.loadAdditional(
      waterData.copyTag(),
      helper.getLevel().registryAccess()
    );
    helper.assertTrue(
      fullEntity.isFull() &&
        fullEntity.getDefaultFaceMode() == EnergyFaceMode.OUTPUT &&
        fullEntity.getFluidAmount() == Integer.MAX_VALUE,
      "Loaded full creative fluid unit must default to OUTPUT at MAX_VALUE mB"
    );

    IFluidHandler fullCap = helper
      .getLevel()
      .getCapability(
        Capabilities.FluidHandler.BLOCK,
        helper.absolutePos(fullPos),
        Direction.NORTH
      );
    helper.assertTrue(
      fullCap != null &&
        fullCap
          .drain(1000, IFluidHandler.FluidAction.EXECUTE)
          .getAmount() ==
        1000 &&
        fullCap.fill(
          new FluidStack(Fluids.WATER, 500),
          IFluidHandler.FluidAction.EXECUTE
        ) ==
        0,
      "Default OUTPUT face on full creative fluid unit must allow drain and gate fill"
    );

    fullEntity.setFaceMode(Direction.NORTH, EnergyFaceMode.INPUT_OUTPUT);
    helper.assertTrue(
      fullCap.fill(
          new FluidStack(Fluids.WATER, 500),
          IFluidHandler.FluidAction.EXECUTE
        ) ==
        500 &&
        fullCap.fill(
          new FluidStack(Fluids.LAVA, 500),
          IFluidHandler.FluidAction.EXECUTE
        ) ==
        0 &&
        fullEntity.getFluidAmount() == Integer.MAX_VALUE,
      "INPUT_OUTPUT face on full creative fluid unit must void matching fluid, reject other fluid, and keep MAX_VALUE"
    );

    fullEntity.tick();
    helper.assertTrue(
      targetEntity.getFluidAmount() > 0 &&
        targetEntity.getFluid().is(Fluids.WATER) &&
        fullEntity.getFluidAmount() == Integer.MAX_VALUE,
      "Full creative fluid unit must push water to neighbour while keeping MAX_VALUE"
    );

    // 3. 物品形态能力、耐久条与全源流体构建检查
    ItemStack emptyItem = new ItemStack(ModItems.FLUID_STORAGE_UNIT_CREATIVE.get());
    IFluidHandlerItem emptyItemCap = emptyItem.getCapability(
      Capabilities.FluidHandler.ITEM
    );
    IFluidHandlerItem fullItemCap = filledWaterItem.getCapability(
      Capabilities.FluidHandler.ITEM
    );
    helper.assertTrue(
      emptyItem.isBarVisible() &&
        emptyItem.getBarWidth() == 0 &&
        filledWaterItem.isBarVisible() &&
        filledWaterItem.getBarWidth() == 13 &&
        emptyItemCap != null &&
        emptyItemCap.fill(
          new FluidStack(Fluids.LAVA, 250),
          IFluidHandler.FluidAction.EXECUTE
        ) ==
        250 &&
        emptyItemCap.getFluidInTank(0).isEmpty() &&
        fullItemCap != null &&
        fullItemCap
          .drain(1000, IFluidHandler.FluidAction.EXECUTE)
          .getAmount() ==
        1000 &&
        fullItemCap.getFluidInTank(0).getAmount() == Integer.MAX_VALUE,
      "Creative fluid unit item must expose bars and constant empty/full fluid behavior"
    );

    int sourceFluidCount = 0;
    for (Fluid fluid : BuiltInRegistries.FLUID) {
      if (fluid != Fluids.EMPTY && fluid.isSource(fluid.defaultFluidState())) {
        sourceFluidCount++;
        ItemStack stack = FluidStorageUnitCreativeItem.createFilledStack(
          fluid,
          helper.getLevel().registryAccess()
        );
        IFluidHandlerItem handler = stack.getCapability(
          Capabilities.FluidHandler.ITEM
        );
        helper.assertTrue(
          handler != null &&
            handler.getFluidInTank(0).getAmount() == Integer.MAX_VALUE,
          "Every registered source fluid must produce a full creative fluid unit stack"
        );
      }
    }
    helper.assertTrue(
      sourceFluidCount >= 2,
      "At least Water and Lava must be registered as source fluids"
    );
    helper.succeed();
  }

  /**
   * 物品存储单元 卓越：验证 486 格容量、两页翻页菜单映射与读写一致性。
   *
   * <p>Verifies 486-slot capacity and 2-page menu window switching on Item
   * Storage Unit Superior.
   */
  @GameTest(
    templateNamespace = TEMPLATE_NAMESPACE,
    template = TEMPLATE,
    timeoutTicks = 40
  )
  public void itemStorageUnitSuperiorPagination(GameTestHelper helper) {
    BlockPos unitPos = new BlockPos(0, 0, 0);
    helper.setBlock(unitPos, ModBlocks.ITEM_STORAGE_UNIT_SUPERIOR.get());

    ModBlockEntity unitEntity = (ModBlockEntity) helper.getBlockEntity(unitPos);
    helper.assertTrue(
      unitEntity.getContainerSize() == 486,
      "Superior item storage unit must hold 486 slots (2x Ascendant)"
    );

    unitEntity.setItem(0, new ItemStack(Items.IRON_INGOT, 5));
    unitEntity.setItem(243, new ItemStack(Items.DIAMOND, 3));

    Player player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
    ItemStorageUnitMenu menu = unitEntity.createMenu(
      1,
      player.getInventory(),
      player
    );
    helper.assertTrue(
      menu.isPaged() &&
        menu.getPageCount() == 2 &&
        menu.getCurrentPage() == 0 &&
        menu.getSlot(0).getItem().is(Items.IRON_INGOT),
      "Page 1 must map slot 0 to backing slot 0"
    );

    helper.assertTrue(
      menu.clickMenuButton(player, ItemStorageUnitMenu.BUTTON_NEXT_PAGE),
      "Clicking next page button on page 1 must succeed"
    );
    helper.assertTrue(
      menu.getCurrentPage() == 1 &&
        menu.getSlot(0).getItem().is(Items.DIAMOND),
      "Page 2 must map slot 0 to backing slot 243"
    );

    menu.getSlot(1).set(new ItemStack(Items.EMERALD, 2));
    helper.assertTrue(
      unitEntity.getItem(244).is(Items.EMERALD) &&
        unitEntity.getItem(244).getCount() == 2,
      "Writing slot 1 on page 2 must persist into backing slot 244"
    );

    helper.assertTrue(
      menu.clickMenuButton(player, ItemStorageUnitMenu.BUTTON_PREV_PAGE) &&
        menu.getCurrentPage() == 0 &&
        menu.getSlot(0).getItem().is(Items.IRON_INGOT),
      "Clicking previous page button on page 2 must return to page 1"
    );
    helper.succeed();
  }

  /**
   * 发电机升级配方与内部数据继承测试：验证在器械组合仪中消耗带电量、热量、槽位物品与相对面配置的
   * 初始级发电机后，升级产物保留全部数据并在重新放置后生效。
   *
   * <p>Verifies generator upgrade recipes preserve buffered energy, heat, fuel
   * slot items, and relative face modes across Instrument Assembling upgrades.
   */
  @GameTest(
    templateNamespace = TEMPLATE_NAMESPACE,
    template = TEMPLATE,
    timeoutTicks = 40
  )
  public void generatorUpgradeInheritsInternalData(GameTestHelper helper) {
    // 1. 为热力发电机 初始写入能量、热量、燃料槽物品与自定义面配置并保存为物品
    BlockPos heatPos = new BlockPos(0, 0, 0);
    helper.setBlock(heatPos, ModBlocks.HEAT_GENERATOR_PRIMITIVE.get());
    HeatGeneratorBlockEntity heatEntity = helper.getBlockEntity(heatPos);
    heatEntity.setFaceMode(Direction.NORTH, EnergyFaceMode.BLOCKED);
    heatEntity.getInventory().setStackInSlot(0, new ItemStack(Items.COAL, 4));
    CompoundTag heatSeed = new CompoundTag();
    heatEntity.saveAdditional(heatSeed, helper.getLevel().registryAccess());
    heatSeed.putLong("energy", 50_000L);
    heatSeed.putInt("heat", 12_000);
    heatEntity.loadAdditional(heatSeed, helper.getLevel().registryAccess());

    ItemStack heatItem = new ItemStack(ModBlocks.HEAT_GENERATOR_PRIMITIVE.get());
    heatEntity.saveToItem(heatItem, helper.getLevel().registryAccess());

    // 2. 通过器械组合仪配方组装热力发电机 强化
    BlockPos assemblerPos = new BlockPos(2, 0, 0);
    helper.setBlock(assemblerPos, ModBlocks.INSTRUMENT_ASSEMBLING_MACHINE_PRIMITIVE.get());
    InstrumentAssemblingMachineBlockEntity assembler = helper.getBlockEntity(assemblerPos);
    assembler.getInventory().setStackInSlot(0, heatItem);
    assembler.getInventory().setStackInSlot(1, new ItemStack(ModItems.CORACONIC_CORE.get(), 1));
    assembler.getInventory().setStackInSlot(2, new ItemStack(Items.BLAST_FURNACE, 1));
    assembler.getInventory().setStackInSlot(3, new ItemStack(ModItems.ENHANCED_COMPUTATION_CIRCUIT.get(), 2));
    assembler.getInventory().setStackInSlot(4, new ItemStack(ModItems.CORACONIC_METAL_INGOT.get(), 4));

    InstrumentAssemblingRecipeInput input = new InstrumentAssemblingRecipeInput(
      java.util.List.of(
        assembler.getInventory().getStackInSlot(0),
        assembler.getInventory().getStackInSlot(1),
        assembler.getInventory().getStackInSlot(2),
        assembler.getInventory().getStackInSlot(3),
        assembler.getInventory().getStackInSlot(4)
      )
    );
    var holder = helper
      .getLevel()
      .getRecipeManager()
      .getRecipeFor(ModRecipes.INSTRUMENT_ASSEMBLING_TYPE.get(), input, helper.getLevel())
      .orElse(null);
    helper.assertTrue(
      holder != null &&
        holder.value().result().is(ModBlocks.HEAT_GENERATOR_ENHANCED.asItem()),
      "Must match Heat Generator Enhanced assembling recipe"
    );

    ItemStack upgradedHeat = holder
      .value()
      .assemble(input, helper.getLevel().registryAccess());
    helper.assertTrue(
      upgradedHeat.is(ModBlocks.HEAT_GENERATOR_ENHANCED.asItem()) &&
        upgradedHeat.has(DataComponents.BLOCK_ENTITY_DATA),
      "Upgraded heat generator item must carry BLOCK_ENTITY_DATA"
    );

    BlockPos placedUpgradedHeatPos = new BlockPos(0, 0, 2);
    helper.setBlock(placedUpgradedHeatPos, ModBlocks.HEAT_GENERATOR_ENHANCED.get());
    HeatGeneratorBlockEntity upgradedHeatEntity = helper.getBlockEntity(placedUpgradedHeatPos);
    helper.assertTrue(
      upgradedHeat
        .get(DataComponents.BLOCK_ENTITY_DATA)
        .loadInto(upgradedHeatEntity, helper.getLevel().registryAccess()),
      "Upgraded heat generator BLOCK_ENTITY_DATA id must match target BlockEntityType"
    );
    helper.assertTrue(
      upgradedHeatEntity.getEnergyStoredLong() == 50_000L &&
        upgradedHeatEntity.getHeat() == 12_000 &&
        upgradedHeatEntity.getFaceMode(Direction.NORTH) == EnergyFaceMode.BLOCKED &&
        upgradedHeatEntity.getInventory().getStackInSlot(0).is(Items.COAL) &&
        upgradedHeatEntity.getInventory().getStackInSlot(0).getCount() == 4,
      "Upgraded heat generator must inherit energy, heat, fuel item, and face mode"
    );

    // 3. 验证太阳能发电机升级同样保留能量与相对面配置
    BlockPos solarPos = new BlockPos(1, 0, 0);
    helper.setBlock(solarPos, ModBlocks.SOLAR_GENERATOR_PRIMITIVE.get());
    SolarGeneratorBlockEntity solarEntity = helper.getBlockEntity(solarPos);
    solarEntity.setFaceMode(Direction.NORTH, EnergyFaceMode.INPUT_OUTPUT);
    CompoundTag solarSeed = new CompoundTag();
    solarEntity.saveAdditional(solarSeed, helper.getLevel().registryAccess());
    solarSeed.putInt("energy", 30_000);
    solarEntity.loadAdditional(solarSeed, helper.getLevel().registryAccess());

    ItemStack solarItem = new ItemStack(ModBlocks.SOLAR_GENERATOR_PRIMITIVE.get());
    solarEntity.saveToItem(solarItem, helper.getLevel().registryAccess());

    InstrumentAssemblingRecipeInput solarInput = new InstrumentAssemblingRecipeInput(
      java.util.List.of(
        solarItem,
        new ItemStack(ModItems.CORACONIC_CORE.get(), 1),
        new ItemStack(Items.DAYLIGHT_DETECTOR, 2),
        new ItemStack(ModItems.ENHANCED_COMPUTATION_CIRCUIT.get(), 2),
        new ItemStack(ModItems.CORACONIC_METAL_INGOT.get(), 4)
      )
    );
    var solarHolder = helper
      .getLevel()
      .getRecipeManager()
      .getRecipeFor(ModRecipes.INSTRUMENT_ASSEMBLING_TYPE.get(), solarInput, helper.getLevel())
      .orElse(null);
    helper.assertTrue(
      solarHolder != null &&
        solarHolder.value().result().is(ModBlocks.SOLAR_GENERATOR_ENHANCED.asItem()),
      "Must match Solar Generator Enhanced assembling recipe"
    );
    ItemStack upgradedSolar = solarHolder
      .value()
      .assemble(solarInput, helper.getLevel().registryAccess());
    BlockPos placedSolarPos = new BlockPos(1, 0, 2);
    helper.setBlock(placedSolarPos, ModBlocks.SOLAR_GENERATOR_ENHANCED.get());
    SolarGeneratorBlockEntity upgradedSolarEntity = helper.getBlockEntity(placedSolarPos);
    helper.assertTrue(
      upgradedSolar
        .get(DataComponents.BLOCK_ENTITY_DATA)
        .loadInto(upgradedSolarEntity, helper.getLevel().registryAccess()),
      "Upgraded solar generator BLOCK_ENTITY_DATA id must match target BlockEntityType"
    );
    helper.assertTrue(
      upgradedSolarEntity.getEnergyStored() == 30_000 &&
        upgradedSolarEntity.getFaceMode(Direction.NORTH) == EnergyFaceMode.INPUT_OUTPUT,
      "Upgraded solar generator must inherit energy and face mode"
    );

    helper.succeed();
  }

  @GameTest(
    templateNamespace = TEMPLATE_NAMESPACE,
    template = TEMPLATE,
    timeoutTicks = 40
  )
  public void energyStorageBidirectionalTierPriority(GameTestHelper helper) {
    // 1. 同等级相邻（均默认 INPUT_OUTPUT）：不再均分平衡，也不通过同级中转给更高级
    BlockPos primAPos = new BlockPos(0, 0, 0);
    BlockPos primBPos = new BlockPos(1, 0, 0);
    BlockPos enhCPos = new BlockPos(2, 0, 0);
    helper.setBlock(primAPos, ModBlocks.ENERGY_STORAGE_UNIT_PRIMITIVE.get());
    helper.setBlock(primBPos, ModBlocks.ENERGY_STORAGE_UNIT_PRIMITIVE.get());
    helper.setBlock(enhCPos, ModBlocks.ENERGY_STORAGE_UNIT_ENHANCED.get());

    EnergyStorageUnitBlockEntity primA = helper.getBlockEntity(primAPos);
    EnergyStorageUnitBlockEntity primB = helper.getBlockEntity(primBPos);
    EnergyStorageUnitBlockEntity enhC = helper.getBlockEntity(enhCPos);
    primA.setEnergyStored(10_000L);

    primA.tick();
    primB.tick();
    enhC.tick();
    helper.assertTrue(
      primA.getEnergyStoredLong() == 10_000L &&
        primB.getEnergyStoredLong() == 0L &&
        enhC.getEnergyStoredLong() == 0L,
      "Same-tier INPUT_OUTPUT storage units must neither equalize nor relay across same-tier gap"
    );

    // 2. 低级同时连接多个高级（即使先遍历到的邻接面是次高级）：优先填满最高级单元
    BlockPos centerPos = new BlockPos(1, 2, 1);
    BlockPos northEnhPos = new BlockPos(1, 2, 2);
    BlockPos eastAscPos = new BlockPos(2, 2, 1);
    helper.setBlock(centerPos, ModBlocks.ENERGY_STORAGE_UNIT_PRIMITIVE.get());
    helper.setBlock(northEnhPos, ModBlocks.ENERGY_STORAGE_UNIT_ENHANCED.get());
    helper.setBlock(eastAscPos, ModBlocks.ENERGY_STORAGE_UNIT_ASCENDANT.get());

    EnergyStorageUnitBlockEntity center = helper.getBlockEntity(centerPos);
    EnergyStorageUnitBlockEntity northEnh = helper.getBlockEntity(northEnhPos);
    EnergyStorageUnitBlockEntity eastAsc = helper.getBlockEntity(eastAscPos);
    center.setEnergyStored(2_000_000L);

    northEnh.tick();
    center.tick();
    eastAsc.tick();
    helper.assertTrue(
      eastAsc.getEnergyStoredLong() == 2_000_000L &&
        northEnh.getEnergyStoredLong() == 0L &&
        center.getEnergyStoredLong() == 0L,
      "Bidirectional lower-tier unit must prioritize highest available adjacent tier"
    );

    // 验证跨 bank 的跃升→卓越传输能突破单段 int 上限并把跃升能量转移到卓越
    BlockPos supPos = new BlockPos(3, 2, 1);
    helper.setBlock(supPos, ModBlocks.ENERGY_STORAGE_UNIT_SUPERIOR.get());
    EnergyStorageUnitBlockEntity superior = helper.getBlockEntity(supPos);
    eastAsc.setEnergyStored(2_500_000_000L);
    for (int i = 0; i < 40; i++) {
      eastAsc.tick();
      superior.tick();
    }
    helper.assertTrue(
      superior.getEnergyStoredLong() == 2_500_000_000L &&
        eastAsc.getEnergyStoredLong() == 0L,
      "Ascendant must drain full multi-bank energy into adjacent Superior unit"
    );

    // 3. 创造单元与常规单元互为双向面时不吸干常规单元；单向 INPUT 仍全速吸收
    BlockPos srcPos = new BlockPos(0, 4, 0);
    BlockPos creativePos = new BlockPos(0, 4, 1);
    helper.setBlock(srcPos, ModBlocks.ENERGY_STORAGE_UNIT_PRIMITIVE.get());
    helper.setBlock(
      creativePos,
      ModBlocks.ENERGY_STORAGE_UNIT_CREATIVE.get()
        .defaultBlockState()
        .setValue(EnergyStorageUnitCreativeBlock.FULL, false)
    );
    EnergyStorageUnitBlockEntity src = helper.getBlockEntity(srcPos);
    EnergyStorageUnitCreativeBlockEntity creativeEmpty = helper.getBlockEntity(creativePos);
    src.setEnergyStored(5_000L);
    creativeEmpty.setFaceMode(Direction.NORTH, EnergyFaceMode.INPUT_OUTPUT);

    src.tick();
    creativeEmpty.tick();
    helper.assertTrue(
      src.getEnergyStoredLong() == 5_000L,
      "Mutual INPUT_OUTPUT with creative energy unit must not drain regular unit"
    );

    creativeEmpty.setFaceMode(Direction.NORTH, EnergyFaceMode.INPUT);
    src.tick();
    creativeEmpty.tick();
    helper.assertTrue(
      src.getEnergyStoredLong() == 0L,
      "Explicit INPUT face on creative energy unit paired with INPUT_OUTPUT must drain regular unit"
    );

    // 4. 发电机设为 INPUT_OUTPUT 与常规存储单元互联时只向存储单元供能（不半数均分回流）
    BlockPos genPos = new BlockPos(0, 6, 0);
    BlockPos genTargetPos = new BlockPos(1, 6, 0);
    helper.setBlock(genPos, ModBlocks.HEAT_GENERATOR_PRIMITIVE.get());
    helper.setBlock(genTargetPos, ModBlocks.ENERGY_STORAGE_UNIT_PRIMITIVE.get());
    HeatGeneratorBlockEntity heatGen = helper.getBlockEntity(genPos);
    EnergyStorageUnitBlockEntity genTarget = helper.getBlockEntity(genTargetPos);
    heatGen.setEnergyStored(1_000L);
    heatGen.setFaceMode(Direction.EAST, EnergyFaceMode.INPUT_OUTPUT);

    heatGen.tick();
    genTarget.tick();
    helper.assertTrue(
      genTarget.getEnergyStoredLong() == 600L && heatGen.getEnergyStoredLong() == 400L,
      "Bidirectional generator must push at maxTransfer (600 FE/t) instead of halving"
    );

    heatGen.tick();
    genTarget.tick();
    helper.assertTrue(
      genTarget.getEnergyStoredLong() == 1_000L && heatGen.getEnergyStoredLong() == 0L,
      "Bidirectional generator must finish draining full energy into bidirectional storage unit"
    );

    helper.succeed();
  }

  @GameTest(
    templateNamespace = TEMPLATE_NAMESPACE,
    template = TEMPLATE,
    timeoutTicks = 40
  )
  public void fluidStorageBidirectionalTierPriority(GameTestHelper helper) {
    // 1. 同等级流体存储单元不再均分
    BlockPos primAPos = new BlockPos(0, 0, 0);
    BlockPos primBPos = new BlockPos(1, 0, 0);
    helper.setBlock(primAPos, ModBlocks.FLUID_STORAGE_UNIT_PRIMITIVE.get());
    helper.setBlock(primBPos, ModBlocks.FLUID_STORAGE_UNIT_PRIMITIVE.get());
    FluidStorageUnitBlockEntity primA = helper.getBlockEntity(primAPos);
    FluidStorageUnitBlockEntity primB = helper.getBlockEntity(primBPos);
    primA
      .getFluidHandlerForSide(Direction.UP)
      .fill(new FluidStack(Fluids.WATER, 4_000), IFluidHandler.FluidAction.EXECUTE);

    primA.tick();
    primB.tick();
    helper.assertTrue(
      primA.getFluidAmount() == 4_000 && primB.getFluidAmount() == 0,
      "Same-tier INPUT_OUTPUT fluid units must not equalize"
    );

    // 2. 低级同时连接强化与跃升时优先填满跃升；跃升被其他流体占满时回退填满强化
    BlockPos centerPos = new BlockPos(1, 0, 1);
    BlockPos enhPos = new BlockPos(1, 0, 2);
    BlockPos ascPos = new BlockPos(2, 0, 1);
    helper.setBlock(centerPos, ModBlocks.FLUID_STORAGE_UNIT_PRIMITIVE.get());
    helper.setBlock(enhPos, ModBlocks.FLUID_STORAGE_UNIT_ENHANCED.get());
    helper.setBlock(ascPos, ModBlocks.FLUID_STORAGE_UNIT_ASCENDANT.get());

    FluidStorageUnitBlockEntity center = helper.getBlockEntity(centerPos);
    FluidStorageUnitBlockEntity enh = helper.getBlockEntity(enhPos);
    FluidStorageUnitBlockEntity asc = helper.getBlockEntity(ascPos);

    center
      .getFluidHandlerForSide(Direction.UP)
      .fill(new FluidStack(Fluids.WATER, 512), IFluidHandler.FluidAction.EXECUTE);

    enh.tick();
    center.tick();
    asc.tick();
    helper.assertTrue(
      asc.getFluidAmount() == 512 &&
        asc.getFluid().is(Fluids.WATER) &&
        enh.getFluidAmount() == 0 &&
        center.getFluidAmount() == 0,
      "Lower-tier bidirectional fluid unit must prioritize filling highest available tier"
    );

    // 清空跃升并改为盛装岩浆后，中心初始单元中的水应跳过兼容冲突的跃升而优先填充强化单元
    asc
      .getFluidHandlerForSide(Direction.UP)
      .drain(512, IFluidHandler.FluidAction.EXECUTE);
    asc
      .getFluidHandlerForSide(Direction.UP)
      .fill(new FluidStack(Fluids.LAVA, 1_000), IFluidHandler.FluidAction.EXECUTE);
    center
      .getFluidHandlerForSide(Direction.UP)
      .fill(new FluidStack(Fluids.WATER, 512), IFluidHandler.FluidAction.EXECUTE);

    enh.tick();
    center.tick();
    asc.tick();
    helper.assertTrue(
      enh.getFluidAmount() == 512 &&
        enh.getFluid().is(Fluids.WATER) &&
        center.getFluidAmount() == 0 &&
        asc.getFluid().is(Fluids.LAVA),
      "Fluid priority must fall back to highest compatible tier when top tier holds another fluid"
    );

    helper.succeed();
  }

  @GameTest(
    templateNamespace = TEMPLATE_NAMESPACE,
    template = TEMPLATE,
    timeoutTicks = 40
  )
  public void machineItemFaceConfigAndTransfer(GameTestHelper helper) {
    // 1. 被动能力门控：输入/输出/双向/阻断隔离，且保护充电槽
    BlockPos crusherPos = new BlockPos(1, 0, 1);
    helper.setBlock(
      crusherPos,
      ModBlocks.CRUSHING_MACHINE_PRIMITIVE.get()
        .defaultBlockState()
        .setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH)
    );
    CrushingMachineBlockEntity crusher = helper.getBlockEntity(crusherPos);

    // 默认全面 INPUT_OUTPUT：可插原料、不可插充电槽、可抽成品、不可抽原料
    IItemHandler upCap = helper
      .getLevel()
      .getCapability(
        Capabilities.ItemHandler.BLOCK,
        helper.absolutePos(crusherPos),
        Direction.UP
      );
    helper.assertTrue(
      upCap != null &&
        upCap.insertItem(CrushingMachineBlockEntity.CHARGE_SLOT, new ItemStack(Items.COAL), false).getCount() == 1 &&
        upCap.insertItem(CrushingMachineBlockEntity.INPUT_SLOT, new ItemStack(Items.COBBLESTONE, 2), false).isEmpty() &&
        upCap.extractItem(CrushingMachineBlockEntity.INPUT_SLOT, 1, false).isEmpty(),
      "Default INPUT_OUTPUT item cap must allow input slot insert, protect charge slot, and reject input extract"
    );

    // 设置 UP 为 OUTPUT，DOWN 为 INPUT，EAST 为 BLOCKED
    crusher.setItemFaceMode(Direction.UP, EnergyFaceMode.OUTPUT);
    crusher.setItemFaceMode(Direction.DOWN, EnergyFaceMode.INPUT);
    crusher.setItemFaceMode(Direction.EAST, EnergyFaceMode.BLOCKED);
    crusher.setItem(CrushingMachineBlockEntity.OUTPUT_SLOT, new ItemStack(Items.GRAVEL, 3));

    IItemHandler blockedCap = helper
      .getLevel()
      .getCapability(
        Capabilities.ItemHandler.BLOCK,
        helper.absolutePos(crusherPos),
        Direction.EAST
      );
    IItemHandler downCap = helper
      .getLevel()
      .getCapability(
        Capabilities.ItemHandler.BLOCK,
        helper.absolutePos(crusherPos),
        Direction.DOWN
      );
    helper.assertTrue(
      upCap.insertItem(CrushingMachineBlockEntity.INPUT_SLOT, new ItemStack(Items.COBBLESTONE), false).getCount() == 1 &&
        upCap.extractItem(CrushingMachineBlockEntity.OUTPUT_SLOT, 1, false).getCount() == 1 &&
        downCap != null &&
        downCap.extractItem(CrushingMachineBlockEntity.OUTPUT_SLOT, 1, false).isEmpty() &&
        blockedCap != null &&
        blockedCap.insertItem(CrushingMachineBlockEntity.INPUT_SLOT, new ItemStack(Items.COBBLESTONE), false).getCount() == 1 &&
        blockedCap.extractItem(CrushingMachineBlockEntity.OUTPUT_SLOT, 1, false).isEmpty(),
      "Item face modes must gate capability insert/extract per side"
    );

    // 2. 主动推拉：西侧箱子（INPUT）自动抽入原料，北侧箱子（OUTPUT）自动推出成品
    BlockPos inputChestPos = new BlockPos(0, 0, 1);
    BlockPos outputChestPos = new BlockPos(1, 0, 0);
    helper.setBlock(inputChestPos, Blocks.CHEST);
    helper.setBlock(outputChestPos, Blocks.CHEST);
    IItemHandler inputChest = helper
      .getLevel()
      .getCapability(Capabilities.ItemHandler.BLOCK, helper.absolutePos(inputChestPos), Direction.EAST);
    IItemHandler outputChest = helper
      .getLevel()
      .getCapability(Capabilities.ItemHandler.BLOCK, helper.absolutePos(outputChestPos), Direction.SOUTH);
    helper.assertTrue(inputChest != null && outputChest != null, "Adjacent chests must expose item handlers");
    inputChest.insertItem(0, new ItemStack(Items.COBBLESTONE, 4), false);

    crusher.setItemFaceMode(Direction.WEST, EnergyFaceMode.INPUT);
    crusher.setItemFaceMode(Direction.NORTH, EnergyFaceMode.OUTPUT);
    crusher.tick();

    helper.assertTrue(
      crusher.getItem(CrushingMachineBlockEntity.INPUT_SLOT).getCount() == 6 &&
        inputChest.getStackInSlot(0).isEmpty() &&
        outputChest.getStackInSlot(0).is(Items.GRAVEL) &&
        outputChest.getStackInSlot(0).getCount() == 2 &&
        crusher.getItem(CrushingMachineBlockEntity.OUTPUT_SLOT).isEmpty(),
      "Working machine must actively pull inputs from INPUT face and push outputs to OUTPUT face"
    );

    // 3. 热力发电机燃料槽：主动抽入燃料、拒绝非燃料，并在双向/输出面推出残留空桶
    BlockPos heatPos = new BlockPos(1, 2, 1);
    BlockPos fuelChestPos = new BlockPos(0, 2, 1);
    helper.setBlock(heatPos, ModBlocks.HEAT_GENERATOR_PRIMITIVE.get());
    helper.setBlock(fuelChestPos, Blocks.CHEST);
    HeatGeneratorBlockEntity heatGen = helper.getBlockEntity(heatPos);
    IItemHandler fuelChest = helper
      .getLevel()
      .getCapability(Capabilities.ItemHandler.BLOCK, helper.absolutePos(fuelChestPos), Direction.EAST);
    helper.assertTrue(fuelChest != null, "Fuel chest must expose item handler");
    fuelChest.insertItem(0, new ItemStack(Items.COBBLESTONE, 2), false);
    fuelChest.insertItem(1, new ItemStack(Items.COAL, 3), false);

    heatGen.setItemFaceMode(Direction.WEST, EnergyFaceMode.INPUT);
    heatGen.tick();
    helper.assertTrue(
      heatGen.getItem(HeatGeneratorBlockEntity.FUEL_SLOT).is(Items.COAL) &&
        fuelChest.getStackInSlot(0).is(Items.COBBLESTONE),
      "Heat generator must pull valid fuel into FUEL_SLOT and ignore non-fuel items"
    );

    // 验证空桶输出
    heatGen.setItem(HeatGeneratorBlockEntity.FUEL_SLOT, new ItemStack(Items.BUCKET, 1));
    heatGen.setItemFaceMode(Direction.WEST, EnergyFaceMode.OUTPUT);
    heatGen.tick();
    helper.assertTrue(
      heatGen.getItem(HeatGeneratorBlockEntity.FUEL_SLOT).isEmpty() &&
        fuelChest.getStackInSlot(1).is(Items.BUCKET),
      "Heat generator must push empty bucket out of FUEL_SLOT on OUTPUT face"
    );

    // 4. 验证 NBT 序列化与菜单分栏切换
    CompoundTag saved = new CompoundTag();
    crusher.saveAdditional(saved, helper.getLevel().registryAccess());
    helper.setBlock(new BlockPos(2, 2, 1), ModBlocks.CRUSHING_MACHINE_PRIMITIVE.get());
    CrushingMachineBlockEntity restored = helper.getBlockEntity(new BlockPos(2, 2, 1));
    restored.loadAdditional(saved, helper.getLevel().registryAccess());
    helper.assertTrue(
      restored.getItemFaceMode(Direction.WEST) == EnergyFaceMode.INPUT &&
        restored.getItemFaceMode(Direction.EAST) == EnergyFaceMode.BLOCKED,
      "Item face modes must persist in NBT"
    );

    var crusherMenu = crusher.createMenu(1, helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL).getInventory(), helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL));
    helper.assertTrue(
      crusherMenu.getSupportedFaceCategories().contains(FaceConfigCategory.ENERGY) &&
        crusherMenu.getSupportedFaceCategories().contains(FaceConfigCategory.ITEM),
      "Working machine menu must expose ENERGY and ITEM face config categories"
    );

    helper.succeed();
  }

  @GameTest(
    templateNamespace = TEMPLATE_NAMESPACE,
    template = TEMPLATE,
    timeoutTicks = 40
  )
  public void machineUpgradePluginSystem(GameTestHelper helper) {
    BlockPos pos = new BlockPos(1, 0, 1);
    helper.setBlock(pos, ModBlocks.CRUSHING_MACHINE_PRIMITIVE.get());
    CrushingMachineBlockEntity crusher = helper.getBlockEntity(pos);
    MachineUpgradeHolder upgrades = crusher.getUpgradeHolder();

    // 1. 放入加装槽后自动消耗安装并增加计数
    upgrades
      .getSlots()
      .setStackInSlot(
        MachineUpgradeHolder.INSTALL_SLOT,
        new ItemStack(ModItems.SPEED_UPGRADE_PLUGIN.get(), 3)
      );
    helper.assertTrue(
      crusher.getUpgradeCount(MachineUpgradeType.SPEED) == 3 &&
        upgrades.getSlots().getStackInSlot(MachineUpgradeHolder.INSTALL_SLOT).isEmpty(),
      "Placing speed upgrade plugins into install slot must consume them and increment count"
    );

    // 2. 超过上限时只安装到上限，剩余保留在加装槽
    upgrades
      .getSlots()
      .setStackInSlot(
        MachineUpgradeHolder.INSTALL_SLOT,
        new ItemStack(ModItems.SPEED_UPGRADE_PLUGIN.get(), 8)
      );
    helper.assertTrue(
      crusher.getUpgradeCount(MachineUpgradeType.SPEED) ==
        MachineUpgradeTable.maxCount(MachineUpgradeType.SPEED) &&
        upgrades.getSlots().getStackInSlot(MachineUpgradeHolder.INSTALL_SLOT).getCount() == 3,
      "Install slot must cap at max upgrade count and keep overflow items"
    );

    // 3. 通过菜单按钮取出：减少计数并在取出槽生成对应插件物品
    Player player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
    player.setPos(helper.absolutePos(pos).getX() + 0.5D, helper.absolutePos(pos).getY() + 1.0D, helper.absolutePos(pos).getZ() + 0.5D);
    var menu = crusher.createMenu(1, player.getInventory(), player);
    boolean clicked = menu.clickMenuButton(
      player,
      menu.extractUpgradeButtonId(MachineUpgradeType.SPEED)
    );
    helper.assertTrue(
      clicked &&
        crusher.getUpgradeCount(MachineUpgradeType.SPEED) == 7 &&
        upgrades
          .getSlots()
          .getStackInSlot(MachineUpgradeHolder.EXTRACT_SLOT)
          .is(ModItems.SPEED_UPGRADE_PLUGIN.get()) &&
        upgrades
          .getSlots()
          .getStackInSlot(MachineUpgradeHolder.EXTRACT_SLOT)
          .getCount() ==
        1,
      "Extracting upgrade via menu must decrement count and spawn plugin item in extract slot"
    );

    // 4. 验证手持插件必须按住 Shift 对着机器右键才能批量安装（一次安装多个，最多安装 8 个并保留多余）
    ItemStack handPlugins = new ItemStack(
      ModItems.ENERGY_STORAGE_UPGRADE_PLUGIN.get(),
      5
    );
    player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, handPlugins);
    BlockHitResult machineHit = new BlockHitResult(
      Vec3.atCenterOf(helper.absolutePos(pos)),
      Direction.UP,
      helper.absolutePos(pos),
      false
    );
    player.setShiftKeyDown(false);
    var nonShiftUse = handPlugins.onItemUseFirst(
      new net.minecraft.world.item.context.UseOnContext(
        player,
        net.minecraft.world.InteractionHand.MAIN_HAND,
        machineHit
      )
    );
    helper.assertTrue(
      nonShiftUse == net.minecraft.world.InteractionResult.PASS &&
        crusher.getUpgradeCount(MachineUpgradeType.ENERGY_STORAGE) == 0 &&
        handPlugins.getCount() == 5,
      "Right-clicking machine without Shift must not install upgrade plugins"
    );

    player.setShiftKeyDown(true);
    var firstUse = handPlugins.onItemUseFirst(
      new net.minecraft.world.item.context.UseOnContext(
        player,
        net.minecraft.world.InteractionHand.MAIN_HAND,
        machineHit
      )
    );
    helper.assertTrue(
      firstUse.consumesAction() &&
        crusher.getUpgradeCount(MachineUpgradeType.ENERGY_STORAGE) == 5 &&
        handPlugins.isEmpty(),
      "Shift-right-clicking machine with 5 upgrade plugins must install all 5 at once"
    );

    ItemStack overflowHandPlugins = new ItemStack(
      ModItems.ENERGY_STORAGE_UPGRADE_PLUGIN.get(),
      6
    );
    player.setItemInHand(
      net.minecraft.world.InteractionHand.MAIN_HAND,
      overflowHandPlugins
    );
    var secondUse = overflowHandPlugins.onItemUseFirst(
      new net.minecraft.world.item.context.UseOnContext(
        player,
        net.minecraft.world.InteractionHand.MAIN_HAND,
        machineHit
      )
    );
    helper.assertTrue(
      secondUse.consumesAction() &&
        crusher.getUpgradeCount(MachineUpgradeType.ENERGY_STORAGE) == 8 &&
        overflowHandPlugins.getCount() == 3,
      "Shift-right-clicking machine with 6 more plugins must cap at 8 and leave 3 in hand"
    );
    player.setShiftKeyDown(false);

    // 5. 验证数值查表与机器容量倍率生效（8 级速度 24x、8 级容量 10x、8 级能耗 0.1x）
    helper.assertTrue(
      MachineUpgradeTable.effectiveProcessTime(240, 8) == 10 &&
        MachineUpgradeTable.effectiveEnergyCapacity(10_000L, 8) == 100_000L &&
        MachineUpgradeTable.effectiveEnergyPerTick(100, 8) == 10,
      "Max-level upgrade multipliers must apply 24x speed, 10x capacity, and 0.1x consumption"
    );

    // 6. 验证 NBT 持久化保留计数与槽位物品
    CompoundTag saved = new CompoundTag();
    crusher.saveAdditional(saved, helper.getLevel().registryAccess());
    BlockPos restoredPos = new BlockPos(2, 0, 1);
    helper.setBlock(restoredPos, ModBlocks.CRUSHING_MACHINE_PRIMITIVE.get());
    CrushingMachineBlockEntity restored = helper.getBlockEntity(restoredPos);
    restored.loadAdditional(saved, helper.getLevel().registryAccess());
    helper.assertTrue(
      restored.getUpgradeCount(MachineUpgradeType.SPEED) == 7 &&
        restored
          .getUpgradeHolder()
          .getSlots()
          .getStackInSlot(MachineUpgradeHolder.EXTRACT_SLOT)
          .is(ModItems.SPEED_UPGRADE_PLUGIN.get()),
      "Upgrade counts and extract slot must persist across NBT save/load"
    );

    helper.succeed();
  }

  @GameTest(
    templateNamespace = TEMPLATE_NAMESPACE,
    template = TEMPLATE,
    timeoutTicks = 40
  )
  public void superiorAlloyingMachineFiveLines(GameTestHelper helper) {
    BlockPos pos = new BlockPos(1, 0, 1);
    helper.setBlock(pos, ModBlocks.ALLOYING_MACHINE_SUPERIOR.get());
    AlloyingMachineAscendantBlockEntity machine = helper.getBlockEntity(pos);

    helper.assertTrue(
      machine.getLineCount() == 5 &&
        machine.getSlotCount() == 21 &&
        machine.getCapacity() == 4_000_000L &&
        machine.getProfile().processingSpeed() == 1.5D,
      "Superior alloying machine must expose 5 lines, 21 slots, 4M FE, and 1.5x speed"
    );

    Player player = helper.makeMockPlayer(
      net.minecraft.world.level.GameType.SURVIVAL
    );
    var menu = machine.createMenu(1, player.getInventory(), player);
    helper.assertTrue(
      menu.getLineCount() == 5 &&
        menu.slots.size() == 21 + 36 + 2 &&
        menu.getSupportedFaceCategories().contains(FaceConfigCategory.ENERGY) &&
        menu.getSupportedFaceCategories().contains(FaceConfigCategory.ITEM),
      "Superior alloying menu must expose 5 lines, popup upgrade slots, and ENERGY/ITEM face categories"
    );

    // 充能并在 5 条产线同时放入熔炼配方（金锭 * 2 + 下界合金碎片 * 4 -> 下界合金锭）
    machine.setEnergyStored(100_000L);
    for (int line = 0; line < 5; line++) {
      int base = line * AlloyingMachineAscendantBlockEntity.INPUTS_PER_LINE;
      machine.setItem(base, new ItemStack(Items.GOLD_INGOT, 2));
      machine.setItem(base + 1, new ItemStack(Items.NETHERITE_SCRAP, 4));
    }

    helper.runAfterDelay(10, () -> {
      for (int line = 0; line < 5; line++) {
        ItemStack out = machine.getItem(machine.getOutputSlotStart() + line);
        helper.assertTrue(
          out.is(Items.NETHERITE_INGOT) && out.getCount() == 1,
          "Line " + line + " of superior alloying machine must finish concurrently"
        );
      }
      helper.assertTrue(
        machine.getEnergyStoredLong() < 100_000L,
        "Superior alloying machine must consume energy across active lines"
      );
      helper.succeed();
    });
  }

  @GameTest(
    templateNamespace = TEMPLATE_NAMESPACE,
    template = TEMPLATE,
    timeoutTicks = 40
  )
  public void allWorkingMachineTiersMultiLineProcessing(GameTestHelper helper) {
    // 1. Crushing Enhanced（1 线 320k FE）与 Crushing Superior（5 线并发 1.5x），间隔摆放避免相邻面自动传输物品
    BlockPos enhancedPos = new BlockPos(0, 0, 0);
    helper.setBlock(enhancedPos, ModBlocks.CRUSHING_MACHINE_ENHANCED.get());
    CrushingMachineBlockEntity crushingEnhanced = helper.getBlockEntity(
      enhancedPos
    );
    helper.assertTrue(
      crushingEnhanced.getCapacity() == 320_000L &&
        crushingEnhanced.getProfile().maxEnergyInput() == 10_000L,
      "Crushing Enhanced must expose 320,000 FE capacity and 10,000 FE/t input"
    );

    // 2. Crushing Superior（5 线并发 1.5x）
    BlockPos crushSupPos = new BlockPos(2, 0, 0);
    helper.setBlock(crushSupPos, ModBlocks.CRUSHING_MACHINE_SUPERIOR.get());
    aestastel.coraconic.common.blockentity.MultiLineProcessingMachineBlockEntity
      crushSup = helper.getBlockEntity(crushSupPos);
    crushSup.setEnergyStored(100_000L);
    for (int line = 0; line < 5; line++) {
      crushSup.setItem(line, new ItemStack(Items.COBBLESTONE, 1));
    }

    // 3. Smelting Ascendant（3 线并发 1.2x）、Resonance Ascendant（3 线）、
    //    Circuit Etching Superior（5 线）和 Instrument Assembling Superior（5 线）菜单布局验证
    Player player = helper.makeMockPlayer(
      net.minecraft.world.level.GameType.SURVIVAL
    );

    BlockPos smeltAscPos = new BlockPos(0, 0, 2);
    helper.setBlock(
      smeltAscPos,
      ModBlocks.SMELTING_METALLURGY_MACHINE_ASCENDANT.get()
    );
    aestastel.coraconic.common.blockentity.MultiLineProcessingMachineBlockEntity
      smeltAsc = helper.getBlockEntity(smeltAscPos);
    smeltAsc.setEnergyStored(100_000L);
    for (int line = 0; line < 3; line++) {
      smeltAsc.setItem(line, new ItemStack(Items.COBBLESTONE, 1));
    }

    BlockPos resAscPos = new BlockPos(2, 0, 2);
    helper.setBlock(
      resAscPos,
      ModBlocks.RESONANCE_CRYSTALLIZING_MACHINE_ASCENDANT.get()
    );
    aestastel.coraconic.common.blockentity.MultiLineProcessingMachineBlockEntity
      resAsc = helper.getBlockEntity(resAscPos);
    var resMenu = resAsc.createMenu(2, player.getInventory(), player);
    helper.assertTrue(
      resAsc.getLineCount() == 3 &&
        resAsc.getSlotCount() == 10 &&
        resMenu.slots.size() == 10 + 36 + 2,
      "Resonance Crystallizing Ascendant must expose 3 lines (10 slots)"
    );

    BlockPos circuitSupPos = new BlockPos(1, 1, 1);
    helper.setBlock(
      circuitSupPos,
      ModBlocks.CIRCUIT_ETCHING_MACHINE_SUPERIOR.get()
    );
    aestastel.coraconic.common.blockentity.MultiLineProcessingMachineBlockEntity
      circuitSup = helper.getBlockEntity(circuitSupPos);
    var circuitMenu = circuitSup.createMenu(3, player.getInventory(), player);
    helper.assertTrue(
      circuitSup.getLineCount() == 5 &&
        circuitSup.getSlotCount() == 31 &&
        circuitSup.getCapacity() == 3_200_000_000L &&
        circuitMenu.slots.size() == 31 + 36 + 2,
      "Circuit Etching Superior must expose 5 lines (31 slots) and 3.2G FE capacity"
    );

    BlockPos instSupPos = new BlockPos(1, 2, 1);
    helper.setBlock(
      instSupPos,
      ModBlocks.INSTRUMENT_ASSEMBLING_MACHINE_SUPERIOR.get()
    );
    aestastel.coraconic.common.blockentity.MultiLineProcessingMachineBlockEntity
      instSup = helper.getBlockEntity(instSupPos);
    helper.assertTrue(
      instSup.getLineCount() == 5 &&
        instSup.getSlotCount() == 31 &&
        instSup.getProfile().processingSpeed() == 1.5D,
      "Instrument Assembling Superior must expose 5 lines and 1.5x speed"
    );

    helper.runAfterDelay(10, () -> {
      for (int line = 0; line < 5; line++) {
        ItemStack out = crushSup.getItem(crushSup.getOutputSlotStart() + line);
        helper.assertTrue(
          out.is(Items.GRAVEL) && out.getCount() == 1,
          "Line " + line + " of Crushing Superior must finish concurrently"
        );
      }
      for (int line = 0; line < 3; line++) {
        helper.assertTrue(
          smeltAsc.getProgress(line) > 0,
          "Line " + line + " of Smelting Ascendant must advance concurrently"
        );
      }
      helper.succeed();
    });
  }

  @GameTest(
    templateNamespace = TEMPLATE_NAMESPACE,
    template = TEMPLATE,
    timeoutTicks = 40
  )
  public void batchUpgradePluginProcessing(GameTestHelper helper) {
    // 1. 验证阶梯批处理数量表 0..8 -> {1, 2, 4, 8, 12, 16, 24, 32, 64}
    int[] expected = { 1, 2, 4, 8, 12, 16, 24, 32, 64 };
    for (int i = 0; i < expected.length; i++) {
      helper.assertTrue(
        MachineUpgradeTable.batchSize(i) == expected[i],
        "Batch size for " + i + " plugins must equal " + expected[i]
      );
    }

    // 2. 安装 8 个批处理插件后：64 个圆石在单次 10 tick 耗时内全部粉碎，且总耗能 = 64 * 20 = 1280 FE
    BlockPos crusherPos = new BlockPos(0, 0, 0);
    helper.setBlock(crusherPos, ModBlocks.CRUSHING_MACHINE_PRIMITIVE.get());
    CrushingMachineBlockEntity crusher = helper.getBlockEntity(crusherPos);
    crusher.getUpgradeHolder().tryInstall(MachineUpgradeType.BATCH, 8);
    helper.assertTrue(
      crusher.getUpgradeCount(MachineUpgradeType.BATCH) == 8,
      "Batch upgrade count must reach cap 8"
    );
    crusher.setEnergyStored(10_000L);
    crusher.setItem(CrushingMachineBlockEntity.INPUT_SLOT, new ItemStack(Items.COBBLESTONE, 64));

    // 3. 多线程机器（5 线卓越合金仪）部分输入动态批处理：第 0 线放 5 份配方，耗时仍为 1 倍但消耗 5 倍能量
    BlockPos alloyPos = new BlockPos(2, 0, 0);
    helper.setBlock(alloyPos, ModBlocks.ALLOYING_MACHINE_SUPERIOR.get());
    AlloyingMachineAscendantBlockEntity alloy = helper.getBlockEntity(alloyPos);
    alloy.getUpgradeHolder().tryInstall(MachineUpgradeType.BATCH, 8);
    alloy.setEnergyStored(10_000L);
    alloy.setItem(0, new ItemStack(Items.GOLD_INGOT, 10));
    alloy.setItem(1, new ItemStack(Items.NETHERITE_SCRAP, 20));

    helper.runAfterDelay(12, () -> {
      ItemStack gravelOut = crusher.getItem(CrushingMachineBlockEntity.OUTPUT_SLOT);
      helper.assertTrue(
        crusher.getItem(CrushingMachineBlockEntity.INPUT_SLOT).isEmpty() &&
          gravelOut.is(Items.GRAVEL) &&
          gravelOut.getCount() == 64 &&
          crusher.getEnergyStoredLong() == 10_000L - 64L * 20L,
        "8 batch plugins must crush 64 cobblestone in single recipe time using 64x energy"
      );

      ItemStack netheriteOut = alloy.getItem(alloy.getOutputSlotStart());
      helper.assertTrue(
        alloy.getItem(0).isEmpty() &&
          alloy.getItem(1).isEmpty() &&
          netheriteOut.is(Items.NETHERITE_INGOT) &&
          netheriteOut.getCount() == 5 &&
          alloy.getEnergyStoredLong() == 10_000L - 5L * 20L,
        "Superior alloying machine with batch plugins must dynamically process 5 available batches using 5x energy"
      );
      helper.succeed();
    });
  }

  @GameTest(
    templateNamespace = TEMPLATE_NAMESPACE,
    template = TEMPLATE,
    timeoutTicks = 40
  )
  public void heatGeneratorFluidFaceConfigAndConversion(GameTestHelper helper) {
    BlockPos genPos = new BlockPos(0, 0, 0);
    helper.setBlock(
      genPos,
      ModBlocks.HEAT_GENERATOR_PRIMITIVE
        .get()
        .defaultBlockState()
        .setValue(HeatGeneratorBlock.FACING, Direction.NORTH)
    );
    HeatGeneratorBlockEntity generator = helper.getBlockEntity(genPos);

    // 1. 验证菜单支持 ENERGY/ITEM/FLUID 分栏，且 FLUID 仅在 INPUT 与 BLOCKED 间切换
    Player player = helper.makeMockPlayer(
      net.minecraft.world.level.GameType.SURVIVAL
    );
    player.setPos(
      helper.absolutePos(genPos).getX() + 0.5D,
      helper.absolutePos(genPos).getY() + 1.0D,
      helper.absolutePos(genPos).getZ() + 0.5D
    );
    HeatGeneratorMenu menu = new HeatGeneratorMenu(
      1,
      player.getInventory(),
      generator
    );
    helper.assertTrue(
      menu.getSupportedFaceCategories().equals(
        java.util.List.of(
          FaceConfigCategory.ENERGY,
          FaceConfigCategory.ITEM,
          FaceConfigCategory.FLUID
        )
      ),
      "HeatGeneratorMenu must expose ENERGY, ITEM, FLUID tabs"
    );
    helper.assertTrue(
      menu.getFaceMode(FaceConfigCategory.FLUID, EnergyRelativeFace.FRONT) ==
        EnergyFaceMode.INPUT,
      "Default fluid face mode on HeatGenerator must be INPUT"
    );
    helper.assertTrue(
      menu.clickMenuButton(
        player,
        menu.faceModeButtonId(
          FaceConfigCategory.FLUID,
          EnergyRelativeFace.FRONT,
          false
        )
      ) &&
        generator.getRelativeFluidFaceMode(EnergyRelativeFace.FRONT) ==
          EnergyFaceMode.BLOCKED,
      "Cycling FLUID face once from INPUT must switch to BLOCKED"
    );
    helper.assertTrue(
      menu.clickMenuButton(
        player,
        menu.faceModeButtonId(
          FaceConfigCategory.FLUID,
          EnergyRelativeFace.FRONT,
          false
        )
      ) &&
        generator.getRelativeFluidFaceMode(EnergyRelativeFace.FRONT) ==
          EnergyFaceMode.INPUT,
      "Cycling FLUID face again from BLOCKED must return to INPUT"
    );

    // 将正面(NORTH)和顶面(UP)分别设为 BLOCKED 和 INPUT 进行能力门控验证
    generator.setRelativeFluidFaceMode(
      EnergyRelativeFace.FRONT,
      EnergyFaceMode.BLOCKED
    );

    IFluidHandler upFluid = helper.getLevel().getCapability(
      Capabilities.FluidHandler.BLOCK,
      helper.absolutePos(genPos),
      Direction.UP
    );
    IFluidHandler northFluid = helper.getLevel().getCapability(
      Capabilities.FluidHandler.BLOCK,
      helper.absolutePos(genPos),
      Direction.NORTH
    );
    helper.assertTrue(
      upFluid != null && northFluid != null,
      "HeatGenerator must expose FluidHandler capability on all faces"
    );

    FluidStack water = new FluidStack(Fluids.WATER, 1_000);
    FluidStack quarterLava = new FluidStack(Fluids.LAVA, 250);
    helper.assertTrue(
      !upFluid.isFluidValid(0, water) &&
        upFluid.fill(water, IFluidHandler.FluidAction.EXECUTE) == 0 &&
        generator.getHeat() == 0,
      "INPUT fluid face must reject non-combustible fluids like water"
    );
    helper.assertTrue(
      !northFluid.isFluidValid(0, quarterLava) &&
        northFluid.fill(quarterLava, IFluidHandler.FluidAction.EXECUTE) == 0,
      "BLOCKED fluid face must reject even combustible fluids"
    );
    helper.assertTrue(
      upFluid.isFluidValid(0, quarterLava) &&
        upFluid.fill(quarterLava, IFluidHandler.FluidAction.EXECUTE) == 250 &&
        generator.getHeat() == 5_000 &&
        upFluid.getFluidInTank(0).isEmpty(),
      "250 mB lava must instantly convert to 5000 heat with no internal fluid buffer"
    );

    // 验证 NBT 持久化保留流体面模式
    CompoundTag saved = new CompoundTag();
    generator.saveAdditional(saved, helper.getLevel().registryAccess());
    generator.setRelativeFluidFaceMode(
      EnergyRelativeFace.FRONT,
      EnergyFaceMode.INPUT
    );
    generator.loadAdditional(saved, helper.getLevel().registryAccess());
    helper.assertTrue(
      generator.getRelativeFluidFaceMode(EnergyRelativeFace.FRONT) ==
        EnergyFaceMode.BLOCKED,
      "HeatGenerator NBT must persist fluid face modes"
    );

    // 2. 验证从相邻流体存储单元主动抽取可燃流体并忽略不可燃流体
    BlockPos lavaTankPos = new BlockPos(1, 0, 0);
    helper.setBlock(lavaTankPos, ModBlocks.FLUID_STORAGE_UNIT_PRIMITIVE.get());
    FluidStorageUnitBlockEntity lavaTank = helper.getBlockEntity(lavaTankPos);
    lavaTank
      .getFluidHandlerForSide(Direction.UP)
      .fill(new FluidStack(Fluids.LAVA, 1_000), IFluidHandler.FluidAction.EXECUTE);

    BlockPos waterTankPos = new BlockPos(0, 0, 1);
    helper.setBlock(waterTankPos, ModBlocks.FLUID_STORAGE_UNIT_PRIMITIVE.get());
    FluidStorageUnitBlockEntity waterTank = helper.getBlockEntity(waterTankPos);
    waterTank
      .getFluidHandlerForSide(Direction.UP)
      .fill(new FluidStack(Fluids.WATER, 1_000), IFluidHandler.FluidAction.EXECUTE);

    // 清空热量并将能量填满，便于精确观测抽取转热后的增量
    generator.setHeat(0);
    generator.setEnergyStored(generator.getCapacity());

    helper.runAfterDelay(5, () -> {
      helper.assertTrue(
        lavaTank.getFluidAmount() == 0 &&
          generator.getHeat() == 20_000 &&
          waterTank.getFluidAmount() == 1_000,
        "HeatGenerator must actively pull combustible lava (20000 heat) while leaving water untouched"
      );
      helper.succeed();
    });
  }
}
