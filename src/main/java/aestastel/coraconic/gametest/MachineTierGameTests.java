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
import aestastel.coraconic.common.block.HeatGeneratorBlock;
import aestastel.coraconic.common.block.ModBlocks;
import aestastel.coraconic.common.blockentity.AlloyingMachineAscendantBlockEntity;
import aestastel.coraconic.common.blockentity.AlloyingMachineEnhancedBlockEntity;
import aestastel.coraconic.common.blockentity.EnergyStorageUnitBlockEntity;
import aestastel.coraconic.common.blockentity.HeatGeneratorBlockEntity;
import aestastel.coraconic.common.energy.EnergyFaceMode;
import aestastel.coraconic.common.energy.EnergyRelativeFace;
import aestastel.coraconic.common.machine.MachineProfiles;
import aestastel.coraconic.common.machine.MachineTier;
import aestastel.coraconic.common.machine.TieredMachine;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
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
      MachineProfiles.CIRCUIT_ETCHING_PRIMITIVE.tier() ==
        MachineTier.PRIMITIVE,
      "Circuit Etching Machine Primitive profile must use PRIMITIVE"
    );
    helper.assertTrue(
      MachineProfiles.CRUSHING_PRIMITIVE.tier() ==
        MachineTier.PRIMITIVE,
      "Crushing Machine Primitive profile must use PRIMITIVE"
    );
    helper.assertTrue(
      MachineProfiles.ALLOYING_ASCENDANT.tier() == MachineTier.ASCENDANT,
      "Alloying Machine Ascendant profile must use ASCENDANT"
    );
    helper.assertTrue(
      MachineProfiles.ENERGY_STORAGE_ASCENDANT.tier() ==
        MachineTier.ASCENDANT,
      "Energy Storage Unit Ascendant profile must use ASCENDANT"
    );
    helper.assertTrue(
      MachineProfiles.ENERGY_STORAGE_SUPERIOR.tier() ==
        MachineTier.SUPERIOR,
      "Energy Storage Unit Superior profile must use SUPERIOR"
    );
    helper.assertTrue(
      MachineProfiles.FLUID_STORAGE_PRIMITIVE.tier() ==
        MachineTier.PRIMITIVE,
      "Fluid Storage Unit Primitive profile must use PRIMITIVE"
    );
    helper.assertTrue(
      MachineProfiles.FLUID_STORAGE_ENHANCED.tier() ==
        MachineTier.ENHANCED,
      "Fluid Storage Unit Enhanced profile must use ENHANCED"
    );
    helper.assertTrue(
      MachineProfiles.FLUID_STORAGE_ASCENDANT.tier() ==
        MachineTier.ASCENDANT,
      "Fluid Storage Unit Ascendant profile must use ASCENDANT"
    );
    helper.assertTrue(
      MachineProfiles.FLUID_STORAGE_SUPERIOR.tier() ==
        MachineTier.SUPERIOR,
      "Fluid Storage Unit Superior profile must use SUPERIOR"
    );
    helper.assertTrue(
      MachineProfiles.HEAT_GENERATOR_PRIMITIVE.tier() ==
        MachineTier.PRIMITIVE,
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
      ModBlocks.ALLOYING_MACHINE_ASCENDANT.get() instanceof TieredMachine,
      "Alloying Machine Ascendant must expose a profile"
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
      ModBlocks.GEOMAGNETIC_GENERATOR_PRIMITIVE.get() instanceof
        TieredMachine,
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
    helper.setBlock(
      relativePos,
      ModBlocks.ENERGY_STORAGE_UNIT_ASCENDANT.get()
    );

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
    helper.setBlock(
      superiorPos,
      ModBlocks.ENERGY_STORAGE_UNIT_SUPERIOR.get()
    );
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
    for (DeferredHolder<Block, ? extends Block> entry : ModBlocks.BLOCK.getEntries()) {
      Block block = entry.get();
      if (block instanceof TieredMachine) {
        helper.assertTrue(
          block.defaultBlockState().hasProperty(HorizontalDirectionalBlock.FACING),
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
}
