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
import aestastel.coraconic.common.block.transfer.AbstractTransferNodeBlock;
import aestastel.coraconic.common.block.transfer.TransferTerminalBlock;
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
import aestastel.coraconic.common.blockentity.transfer.TransferEmitterBlockEntity;
import aestastel.coraconic.common.blockentity.transfer.TransferForwarderBlockEntity;
import aestastel.coraconic.common.blockentity.transfer.TransferRelayBlockEntity;
import aestastel.coraconic.common.blockentity.transfer.TransferTerminalBlockEntity;
import aestastel.coraconic.common.energy.EnergyFaceMode;
import aestastel.coraconic.common.energy.EnergyRelativeFace;
import aestastel.coraconic.common.energy.FaceConfigCategory;
import aestastel.coraconic.common.item.FluidStorageUnitCreativeItem;
import aestastel.coraconic.common.item.ModDataComponents;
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
import aestastel.coraconic.common.transfer.TransferChannelKey;
import aestastel.coraconic.common.transfer.TransferChannelScope;
import aestastel.coraconic.common.transfer.TransferLinkResult;
import aestastel.coraconic.common.transfer.TransferLinkService;
import aestastel.coraconic.common.menu.TransferTerminalMenu;
import aestastel.coraconic.common.transfer.TransferLinkerSelection;
import aestastel.coraconic.common.transfer.TransferNetworkManager;
import aestastel.coraconic.common.transfer.TransferNetworkSavedData;
import aestastel.coraconic.common.transfer.TransferNodeProfile;
import aestastel.coraconic.common.transfer.TransferNodeRole;
import aestastel.coraconic.common.transfer.TransferProfiles;
import aestastel.coraconic.common.transfer.TransferRouter;
import aestastel.coraconic.common.transfer.TransferTargetFace;
import aestastel.coraconic.common.transfer.TransferTerminalMode;
import aestastel.coraconic.common.transfer.TransferType;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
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
import net.minecraft.world.level.block.entity.ChestBlockEntity;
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
        MachineProfiles.ALLOYING_ENHANCED.processingCapacity() == 3 &&
        AlloyingMachineAscendantBlockEntity.LINE_COUNT == 5 &&
        MachineProfiles.ALLOYING_SUPERIOR.processingCapacity() == 7,
      "Alloying machines must use 1 (primitive), 3 (enhanced), 5 (ascendant), and 7 (superior) lines"
    );
    helper.assertTrue(
      AlloyingMachineAscendantBlockEntity.OUTPUT_SLOT_COUNT == 5,
      "Alloying Machine Ascendant default layout must expose 5 output slots"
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

    // 回归验证：模拟原版 ServerPlayer.sendInitialData 发包顺序（ClientboundContainerSetContentPacket 先于
    // ClientboundContainerSetDataPacket 到达客户端），确保翻到第 2 页时第 1~9 行全部正确渲染且不污染底层容器
    ItemStorageUnitMenu clientMenu = new ItemStorageUnitMenu(
      2,
      player.getInventory(),
      unitEntity,
      486,
      true
    );
    java.util.List<ItemStack> page2Payload = new java.util.ArrayList<>(
      clientMenu.slots.size()
    );
    for (int i = 0; i < ItemStorageUnitMenu.PAGE_SLOTS; i++) {
      page2Payload.add(unitEntity.getItem(ItemStorageUnitMenu.PAGE_SLOTS + i).copy());
    }
    for (int i = ItemStorageUnitMenu.PAGE_SLOTS; i < clientMenu.slots.size(); i++) {
      page2Payload.add(ItemStack.EMPTY);
    }
    // 1) 先收到全量槽位包（此时 clientMenu.currentPage 仍为 0）
    clientMenu.initializeContents(1, page2Payload, ItemStack.EMPTY);
    // 2) 后收到 DataSlot 包把 currentPage 切到 1
    clientMenu.setData(0, 1);
    helper.assertTrue(
      clientMenu.getCurrentPage() == 1 &&
        clientMenu.getSlot(0).getItem().is(Items.DIAMOND) &&
        clientMenu.getSlot(0).getItem().getCount() == 3 &&
        clientMenu.getSlot(1).getItem().is(Items.EMERALD) &&
        clientMenu.getSlot(1).getItem().getCount() == 2 &&
        unitEntity.getItem(0).is(Items.IRON_INGOT),
      "Client page 2 must render first rows immediately even when content packet precedes page DataSlot packet"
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
    assembler.getInventory().setStackInSlot(2, new ItemStack(ModBlocks.STEEL_CASING.get(), 1));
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
  public void superiorAlloyingMachineSevenLines(GameTestHelper helper) {
    BlockPos enhancedPos = new BlockPos(0, 0, 0);
    helper.setBlock(enhancedPos, ModBlocks.ALLOYING_MACHINE_ENHANCED.get());
    AlloyingMachineAscendantBlockEntity enhanced = helper.getBlockEntity(
      enhancedPos
    );
    helper.assertTrue(
      enhanced.getLineCount() == 3 &&
        enhanced.getSlotCount() == 13 &&
        enhanced.getCapacity() == 320_000L &&
        enhanced.getProfile().processingSpeed() == 1.0D,
      "Enhanced alloying machine must expose 3 lines, 13 slots, 320k FE, and 1.0x speed"
    );

    BlockPos pos = new BlockPos(2, 0, 1);
    helper.setBlock(pos, ModBlocks.ALLOYING_MACHINE_SUPERIOR.get());
    AlloyingMachineAscendantBlockEntity machine = helper.getBlockEntity(pos);

    helper.assertTrue(
      machine.getLineCount() == 7 &&
        machine.getSlotCount() == 29 &&
        machine.getCapacity() == 4_000_000L &&
        machine.getProfile().processingSpeed() == 1.5D,
      "Superior alloying machine must expose 7 lines, 29 slots, 4M FE, and 1.5x speed"
    );

    Player player = helper.makeMockPlayer(
      net.minecraft.world.level.GameType.SURVIVAL
    );
    var enhancedMenu = enhanced.createMenu(0, player.getInventory(), player);
    var menu = machine.createMenu(1, player.getInventory(), player);
    helper.assertTrue(
      enhancedMenu.getLineCount() == 3 &&
        enhancedMenu.slots.size() == 13 + 36 + 2 &&
        menu.getLineCount() == 7 &&
        menu.slots.size() == 29 + 36 + 2 &&
        menu.getSupportedFaceCategories().contains(FaceConfigCategory.ENERGY) &&
        menu.getSupportedFaceCategories().contains(FaceConfigCategory.ITEM),
      "Enhanced (3-line) and Superior (7-line) alloying menus must expose expected slot counts and face categories"
    );

    // 充能并在 7 条产线同时放入熔炼配方（金锭 * 2 + 下界合金碎片 * 4 -> 下界合金锭）
    machine.setEnergyStored(150_000L);
    for (int line = 0; line < 7; line++) {
      int base = line * AlloyingMachineAscendantBlockEntity.INPUTS_PER_LINE;
      machine.setItem(base, new ItemStack(Items.GOLD_INGOT, 2));
      machine.setItem(base + 1, new ItemStack(Items.NETHERITE_SCRAP, 4));
    }

    helper.runAfterDelay(10, () -> {
      for (int line = 0; line < 7; line++) {
        ItemStack out = machine.getItem(machine.getOutputSlotStart() + line);
        helper.assertTrue(
          out.is(Items.NETHERITE_INGOT) && out.getCount() == 1,
          "Line " + line + " of superior alloying machine must finish concurrently"
        );
      }
      helper.assertTrue(
        machine.getEnergyStoredLong() < 150_000L,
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
    // 1. Crushing Enhanced（3 线 320k FE 1.0x）与 Crushing Superior（7 线并发 1.5x），间隔摆放避免相邻面自动传输物品
    BlockPos enhancedPos = new BlockPos(0, 0, 0);
    helper.setBlock(enhancedPos, ModBlocks.CRUSHING_MACHINE_ENHANCED.get());
    aestastel.coraconic.common.blockentity.MultiLineProcessingMachineBlockEntity
      crushingEnhanced = helper.getBlockEntity(enhancedPos);
    helper.assertTrue(
      crushingEnhanced.getLineCount() == 3 &&
        crushingEnhanced.getSlotCount() == 7 &&
        crushingEnhanced.getCapacity() == 320_000L &&
        crushingEnhanced.getProfile().maxEnergyInput() == 10_000L &&
        crushingEnhanced.getProfile().processingSpeed() == 1.0D,
      "Crushing Enhanced must expose 3 lines (7 slots), 320,000 FE capacity, 10,000 FE/t input, and 1.0x speed"
    );

    // 2. Crushing Superior（7 线并发 1.5x）
    BlockPos crushSupPos = new BlockPos(2, 0, 0);
    helper.setBlock(crushSupPos, ModBlocks.CRUSHING_MACHINE_SUPERIOR.get());
    aestastel.coraconic.common.blockentity.MultiLineProcessingMachineBlockEntity
      crushSup = helper.getBlockEntity(crushSupPos);
    helper.assertTrue(
      crushSup.getLineCount() == 7 && crushSup.getSlotCount() == 15,
      "Crushing Superior must expose 7 lines (15 slots)"
    );
    crushSup.setEnergyStored(100_000L);
    for (int line = 0; line < 7; line++) {
      crushSup.setItem(line, new ItemStack(Items.COBBLESTONE, 1));
    }

    // 3. Smelting Ascendant（5 线并发 1.2x）、Resonance Ascendant（5 线）、
    //    Circuit Etching Superior（7 线）和 Instrument Assembling Superior（7 线）菜单布局验证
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
    helper.assertTrue(
      smeltAsc.getLineCount() == 5 && smeltAsc.getSlotCount() == 11,
      "Smelting Ascendant must expose 5 lines (11 slots)"
    );
    smeltAsc.setEnergyStored(100_000L);
    for (int line = 0; line < 5; line++) {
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
      resAsc.getLineCount() == 5 &&
        resAsc.getSlotCount() == 16 &&
        resMenu.slots.size() == 16 + 36 + 2,
      "Resonance Crystallizing Ascendant must expose 5 lines (16 slots)"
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
      circuitSup.getLineCount() == 7 &&
        circuitSup.getSlotCount() == 43 &&
        circuitSup.getCapacity() == 3_200_000_000L &&
        circuitMenu.slots.size() == 43 + 36 + 2,
      "Circuit Etching Superior must expose 7 lines (43 slots) and 3.2G FE capacity"
    );

    BlockPos instSupPos = new BlockPos(1, 2, 1);
    helper.setBlock(
      instSupPos,
      ModBlocks.INSTRUMENT_ASSEMBLING_MACHINE_SUPERIOR.get()
    );
    aestastel.coraconic.common.blockentity.MultiLineProcessingMachineBlockEntity
      instSup = helper.getBlockEntity(instSupPos);
    helper.assertTrue(
      instSup.getLineCount() == 7 &&
        instSup.getSlotCount() == 43 &&
        instSup.getProfile().processingSpeed() == 1.5D,
      "Instrument Assembling Superior must expose 7 lines (43 slots) and 1.5x speed"
    );

    helper.runAfterDelay(10, () -> {
      for (int line = 0; line < 7; line++) {
        ItemStack out = crushSup.getItem(crushSup.getOutputSlotStart() + line);
        helper.assertTrue(
          out.is(Items.GRAVEL) && out.getCount() == 1,
          "Line " + line + " of Crushing Superior must finish concurrently"
        );
      }
      for (int line = 0; line < 5; line++) {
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

    // 3. 多线程机器（7 线卓越合金仪）部分输入动态批处理：第 0 线放 5 份配方，耗时仍为 1 倍但消耗 5 倍能量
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

  @GameTest(
    templateNamespace = TEMPLATE_NAMESPACE,
    template = TEMPLATE,
    timeoutTicks = 20
  )
  public void transferRelayPhase1RegistrationAndProfiles(GameTestHelper helper) {
    helper.assertTrue(
      ModBlocks.allTransferNodes().size() == 48,
      "Transfer Relay System must register all 48 node blocks (3 types x 4 roles x 4 tiers)"
    );

    // 1. 验证全部 48 个节点规格、速率、缓存及物品栏对应 BlockItem
    long[] expectedEnergyRates = { 32_000L, 128_000L, 2_048_000L, 16_384_000L };
    long[] expectedEnergyCaps = { 128_000L, 720_000L, 16_000_000L, 96_000_000L };
    long[] expectedFluidRates = { 500L, 4_000L, 16_000L, 80_000L };
    long[] expectedFluidCaps = { 4_000L, 16_000L, 64_000L, 256_000L };
    long[] expectedItemPerCycle = { 4L, 16L, 36L, 128L };
    int[] expectedItemSlots = { 8, 48, 96, 128 };
    int[] expectedMaxLinks = { 4, 8, 16, 32 };

    for (MachineTier tier : MachineTier.values()) {
      int idx = tier.index();
      for (TransferNodeRole role : TransferNodeRole.values()) {
        TransferNodeProfile energy = TransferProfiles.get(TransferType.ENERGY, role, tier);
        helper.assertTrue(
          energy.transferRate() == expectedEnergyRates[idx] &&
            energy.maxLinks() == expectedMaxLinks[idx] &&
            energy.bufferCapacity() == (role == TransferNodeRole.TERMINAL ? expectedEnergyCaps[idx] : 0L),
          "Energy transfer profile mismatch for " + role + "/" + tier
        );
        TransferNodeProfile fluid = TransferProfiles.get(TransferType.FLUID, role, tier);
        helper.assertTrue(
          fluid.transferRate() == expectedFluidRates[idx] &&
            fluid.maxLinks() == expectedMaxLinks[idx] &&
            fluid.bufferCapacity() == (role == TransferNodeRole.TERMINAL ? expectedFluidCaps[idx] : 0L),
          "Fluid transfer profile mismatch for " + role + "/" + tier
        );
        TransferNodeProfile item = TransferProfiles.get(TransferType.ITEM, role, tier);
        helper.assertTrue(
          item.transferRate() == expectedItemPerCycle[idx] &&
            item.tickInterval() == 5 &&
            item.itemSlots() == (role == TransferNodeRole.TERMINAL ? expectedItemSlots[idx] : 0),
          "Item transfer profile mismatch for " + role + "/" + tier
        );

        for (TransferType type : TransferType.values()) {
          AbstractTransferNodeBlock block = ModBlocks.getTransferNode(type, role, tier).get();
          helper.assertTrue(
            block.asItem() != Items.AIR,
            "Every transfer node block must have a registered BlockItem: " + block
          );
        }
      }
    }

    // 2. 验证四类节点方块实体与贴面端子方向/模式持久化
    BlockPos terminalPos = new BlockPos(0, 0, 0);
    helper.setBlock(
      terminalPos,
      ModBlocks.getTransferNode(TransferType.ENERGY, TransferNodeRole.TERMINAL, MachineTier.ENHANCED)
        .get()
        .defaultBlockState()
        .setValue(TransferTerminalBlock.FACING, Direction.EAST)
    );
    TransferTerminalBlockEntity terminal = helper.getBlockEntity(terminalPos);
    helper.assertTrue(
      terminal.getAttachedBlockFace() == Direction.EAST &&
        terminal.getAttachedBlockPos().equals(helper.absolutePos(terminalPos).west()) &&
        terminal.getMode() == TransferTerminalMode.INPUT,
      "EAST-facing terminal must attach to WEST neighbor and default to INPUT mode"
    );
    terminal.setMode(TransferTerminalMode.OUTPUT);
    helper.assertTrue(
      helper.getBlockState(terminalPos).getValue(TransferTerminalBlock.MODE) == TransferTerminalMode.OUTPUT,
      "Terminal setMode must synchronize blockstate MODE property"
    );

    helper.setBlock(
      new BlockPos(1, 0, 0),
      ModBlocks.getTransferNode(TransferType.FLUID, TransferNodeRole.RELAY, MachineTier.ASCENDANT).get()
    );
    helper.setBlock(
      new BlockPos(2, 0, 0),
      ModBlocks.getTransferNode(TransferType.ITEM, TransferNodeRole.EMITTER, MachineTier.SUPERIOR).get()
    );
    helper.setBlock(
      new BlockPos(0, 0, 1),
      ModBlocks.getTransferNode(TransferType.ENERGY, TransferNodeRole.FORWARDER, MachineTier.PRIMITIVE).get()
    );
    helper.assertTrue(
      helper.getBlockEntity(new BlockPos(1, 0, 0)) instanceof TransferRelayBlockEntity &&
        helper.getBlockEntity(new BlockPos(2, 0, 0)) instanceof TransferEmitterBlockEntity &&
        helper.getBlockEntity(new BlockPos(0, 0, 1)) instanceof TransferForwarderBlockEntity,
      "Relay, Emitter, and Forwarder blocks must instantiate matching BlockEntity subclasses"
    );

    // 3. 验证转运连接器选中数据组件写入与 Shift+右键空气清除
    ItemStack linker = new ItemStack(ModItems.TRANSFER_LINKER.get());
    TransferLinkerSelection selection = new TransferLinkerSelection(
      GlobalPos.of(helper.getLevel().dimension(), helper.absolutePos(terminalPos)),
      TransferType.ENERGY,
      TransferNodeRole.TERMINAL
    );
    linker.set(ModDataComponents.TRANSFER_LINKER_SELECTION.get(), selection);
    TransferLinkerSelection readBack = linker.get(ModDataComponents.TRANSFER_LINKER_SELECTION.get());
    helper.assertTrue(
      selection.equals(readBack),
      "TransferLinkerSelection DataComponent must round-trip cleanly"
    );

    Player player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
    player.setShiftKeyDown(true);
    player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, linker);
    linker.use(helper.getLevel(), player, net.minecraft.world.InteractionHand.MAIN_HAND);
    helper.assertTrue(
      !linker.has(ModDataComponents.TRANSFER_LINKER_SELECTION.get()),
      "Shift + right-click air with TransferLinker must clear selection"
    );

    helper.succeed();
  }

  @GameTest(
    templateNamespace = TEMPLATE_NAMESPACE,
    template = TEMPLATE,
    timeoutTicks = 20
  )
  public void transferRelayPhase2LinkingAndTopologyRules(GameTestHelper helper) {
    // 1. 距离上限验证（中继子 48 格范围内可连接任意转运单位且不受对端距离限制；非中继子配对按双方较小值）
    BlockPos relayBasePos = new BlockPos(0, 0, 0);
    helper.setBlock(
      relayBasePos,
      ModBlocks.getTransferNode(TransferType.ENERGY, TransferNodeRole.RELAY, MachineTier.ENHANCED).get()
    );
    TransferRelayBlockEntity relayBase = helper.getBlockEntity(relayBasePos);

    BlockPos terminalBasePos = new BlockPos(1, 0, 1);
    BlockPos terminalDirect16Pos = new BlockPos(1, 16, 1);
    BlockPos terminalDirect17Pos = new BlockPos(1, 17, 1);
    helper.setBlock(
      terminalBasePos,
      ModBlocks.getTransferNode(TransferType.ENERGY, TransferNodeRole.TERMINAL, MachineTier.PRIMITIVE).get()
    );
    helper.setBlock(
      terminalDirect16Pos,
      ModBlocks.getTransferNode(TransferType.ENERGY, TransferNodeRole.TERMINAL, MachineTier.PRIMITIVE).get()
    );
    helper.setBlock(
      terminalDirect17Pos,
      ModBlocks.getTransferNode(TransferType.ENERGY, TransferNodeRole.TERMINAL, MachineTier.PRIMITIVE).get()
    );
    TransferTerminalBlockEntity terminalBase = helper.getBlockEntity(terminalBasePos);
    TransferTerminalBlockEntity terminalDirect16 = helper.getBlockEntity(terminalDirect16Pos);
    TransferTerminalBlockEntity terminalDirect17 = helper.getBlockEntity(terminalDirect17Pos);
    helper.assertTrue(
      TransferLinkService.toggleNodeLink(terminalBase, terminalDirect16) == TransferLinkResult.LINKED &&
        TransferLinkService.toggleNodeLink(terminalBase, terminalDirect17) == TransferLinkResult.OUT_OF_RANGE &&
        TransferLinkService.toggleNodeLink(terminalBase, terminalDirect16) == TransferLinkResult.UNLINKED,
      "Terminal <-> Terminal must still enforce 16-block limit (16 linked, 17 OUT_OF_RANGE)"
    );

    BlockPos terminal24Pos = new BlockPos(0, 24, 0);
    BlockPos terminal48Pos = new BlockPos(0, 48, 1);
    BlockPos terminal49Pos = new BlockPos(0, 49, 0);
    helper.setBlock(
      terminal24Pos,
      ModBlocks.getTransferNode(TransferType.ENERGY, TransferNodeRole.TERMINAL, MachineTier.PRIMITIVE).get()
    );
    helper.setBlock(
      terminal48Pos,
      ModBlocks.getTransferNode(TransferType.ENERGY, TransferNodeRole.TERMINAL, MachineTier.PRIMITIVE).get()
    );
    helper.setBlock(
      terminal49Pos,
      ModBlocks.getTransferNode(TransferType.ENERGY, TransferNodeRole.TERMINAL, MachineTier.PRIMITIVE).get()
    );
    TransferTerminalBlockEntity terminal24 = helper.getBlockEntity(terminal24Pos);
    TransferTerminalBlockEntity terminal48 = helper.getBlockEntity(terminal48Pos);
    TransferTerminalBlockEntity terminal49 = helper.getBlockEntity(terminal49Pos);

    helper.assertTrue(
      TransferLinkService.toggleNodeLink(relayBase, terminal24) == TransferLinkResult.LINKED &&
        terminal24.isLinkedTo(helper.absolutePos(relayBasePos)) &&
        relayBase.isLinkedTo(helper.absolutePos(terminal24Pos)),
      "Relay <-> Terminal at 24m must link bidirectionally regardless of Terminal's 16m cap"
    );
    helper.assertTrue(
      TransferLinkService.toggleNodeLink(terminal24, relayBase) == TransferLinkResult.UNLINKED &&
        !terminal24.isLinkedTo(helper.absolutePos(relayBasePos)) &&
        !relayBase.isLinkedTo(helper.absolutePos(terminal24Pos)),
      "Re-linking an already linked pair must toggle to UNLINKED"
    );
    // 反向选点（先端子后中继子）同样在 48 格内允许，49 格拒绝
    BlockPos terminalExact48Pos = new BlockPos(0, 48, 0);
    helper.setBlock(
      terminalExact48Pos,
      ModBlocks.getTransferNode(TransferType.ENERGY, TransferNodeRole.TERMINAL, MachineTier.PRIMITIVE).get()
    );
    TransferTerminalBlockEntity terminalExact48 = helper.getBlockEntity(terminalExact48Pos);
    helper.assertTrue(
      TransferLinkService.toggleNodeLink(terminalExact48, relayBase) == TransferLinkResult.LINKED &&
        TransferLinkService.toggleNodeLink(terminalExact48, relayBase) == TransferLinkResult.UNLINKED &&
        TransferLinkService.toggleNodeLink(terminal48, relayBase) == TransferLinkResult.OUT_OF_RANGE &&
        TransferLinkService.toggleNodeLink(terminal49, relayBase) == TransferLinkResult.OUT_OF_RANGE,
      "Relay <-> Terminal must allow exact 48m and reject >48m regardless of selection order"
    );

    BlockPos relay48Pos = new BlockPos(0, 48, 0);
    BlockPos relay49Pos = new BlockPos(0, 49, 0);
    helper.setBlock(
      relay48Pos,
      ModBlocks.getTransferNode(TransferType.ENERGY, TransferNodeRole.RELAY, MachineTier.PRIMITIVE).get()
    );
    helper.setBlock(
      relay49Pos,
      ModBlocks.getTransferNode(TransferType.ENERGY, TransferNodeRole.RELAY, MachineTier.PRIMITIVE).get()
    );
    TransferRelayBlockEntity relay48 = helper.getBlockEntity(relay48Pos);
    TransferRelayBlockEntity relay49 = helper.getBlockEntity(relay49Pos);
    helper.assertTrue(
      TransferLinkService.toggleNodeLink(relayBase, relay48) == TransferLinkResult.LINKED &&
        TransferLinkService.toggleNodeLink(relayBase, relay49) == TransferLinkResult.OUT_OF_RANGE,
      "Relay <-> Relay must allow 48 blocks and reject 49 blocks"
    );

    BlockPos emitter32Pos = new BlockPos(0, 32, 0);
    BlockPos emitter40Pos = new BlockPos(0, 40, 0);
    BlockPos emitter49Pos = new BlockPos(0, 49, 1);
    helper.setBlock(
      emitter32Pos,
      ModBlocks.getTransferNode(TransferType.ENERGY, TransferNodeRole.EMITTER, MachineTier.PRIMITIVE).get()
    );
    helper.setBlock(
      emitter40Pos,
      ModBlocks.getTransferNode(TransferType.ENERGY, TransferNodeRole.EMITTER, MachineTier.PRIMITIVE).get()
    );
    helper.setBlock(
      emitter49Pos,
      ModBlocks.getTransferNode(TransferType.ENERGY, TransferNodeRole.EMITTER, MachineTier.PRIMITIVE).get()
    );
    TransferEmitterBlockEntity emitter32 = helper.getBlockEntity(emitter32Pos);
    TransferEmitterBlockEntity emitter40 = helper.getBlockEntity(emitter40Pos);
    TransferEmitterBlockEntity emitter49 = helper.getBlockEntity(emitter49Pos);
    helper.assertTrue(
      TransferLinkService.toggleNodeLink(relayBase, emitter32) == TransferLinkResult.LINKED &&
        TransferLinkService.toggleNodeLink(relayBase, emitter40) == TransferLinkResult.LINKED &&
        TransferLinkService.toggleNodeLink(relayBase, emitter40) == TransferLinkResult.UNLINKED &&
        TransferLinkService.toggleNodeLink(relayBase, emitter49) == TransferLinkResult.OUT_OF_RANGE,
      "Relay <-> Emitter must allow up to 48 blocks regardless of Emitter's 32m cap and reject >48 blocks"
    );

    // 2. 拓扑隔离校验：发信子仅可接中继子，且禁止跨介质类型互连/自连
    BlockPos nearEmitterPos = new BlockPos(2, 0, 0);
    BlockPos forwarderPos = new BlockPos(3, 0, 0);
    BlockPos nearTerminalPos = new BlockPos(1, 0, 0);
    BlockPos fluidRelayPos = new BlockPos(4, 0, 0);
    helper.setBlock(
      nearEmitterPos,
      ModBlocks.getTransferNode(TransferType.ENERGY, TransferNodeRole.EMITTER, MachineTier.PRIMITIVE).get()
    );
    helper.setBlock(
      forwarderPos,
      ModBlocks.getTransferNode(TransferType.ENERGY, TransferNodeRole.FORWARDER, MachineTier.PRIMITIVE).get()
    );
    helper.setBlock(
      nearTerminalPos,
      ModBlocks.getTransferNode(TransferType.ENERGY, TransferNodeRole.TERMINAL, MachineTier.PRIMITIVE).get()
    );
    helper.setBlock(
      fluidRelayPos,
      ModBlocks.getTransferNode(TransferType.FLUID, TransferNodeRole.RELAY, MachineTier.PRIMITIVE).get()
    );
    TransferEmitterBlockEntity nearEmitter = helper.getBlockEntity(nearEmitterPos);
    TransferForwarderBlockEntity forwarder = helper.getBlockEntity(forwarderPos);
    TransferTerminalBlockEntity nearTerminal = helper.getBlockEntity(nearTerminalPos);
    TransferRelayBlockEntity fluidRelay = helper.getBlockEntity(fluidRelayPos);

    helper.assertTrue(
      TransferLinkService.toggleNodeLink(nearTerminal, nearEmitter) == TransferLinkResult.EMITTER_REQUIRES_RELAY &&
        TransferLinkService.toggleNodeLink(forwarder, nearEmitter) == TransferLinkResult.EMITTER_REQUIRES_RELAY &&
        TransferLinkService.toggleNodeLink(nearEmitter, emitter32) == TransferLinkResult.EMITTER_REQUIRES_RELAY,
      "Emitter must reject connections from terminals, forwarders, and other emitters"
    );
    helper.assertTrue(
      TransferLinkService.toggleNodeLink(relayBase, fluidRelay) == TransferLinkResult.TYPE_MISMATCH &&
        TransferLinkService.toggleNodeLink(relayBase, relayBase) == TransferLinkResult.SELF_NODE,
      "Transfer links must isolate types and reject self-linking"
    );

    // 3. 转运连接器 useOn 实机交互流（选点、Shift 切端子模式、配对成功、发信子绑定外部能力面）
    Player player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
    player.setPos(
      helper.absolutePos(relayBasePos).getX() + 0.5D,
      helper.absolutePos(relayBasePos).getY() + 1.0D,
      helper.absolutePos(relayBasePos).getZ() + 0.5D
    );
    ItemStack linker = new ItemStack(ModItems.TRANSFER_LINKER.get());
    player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, linker);

    // 选中 nearTerminal，并 Shift+右键切换其模式 INPUT -> OUTPUT
    linker.useOn(new net.minecraft.world.item.context.UseOnContext(
      player,
      net.minecraft.world.InteractionHand.MAIN_HAND,
      new BlockHitResult(Vec3.atCenterOf(helper.absolutePos(nearTerminalPos)), Direction.UP, helper.absolutePos(nearTerminalPos), false)
    ));
    helper.assertTrue(
      linker.has(ModDataComponents.TRANSFER_LINKER_SELECTION.get()),
      "First right-click on terminal must store selection on TransferLinker"
    );
    player.setShiftKeyDown(true);
    linker.useOn(new net.minecraft.world.item.context.UseOnContext(
      player,
      net.minecraft.world.InteractionHand.MAIN_HAND,
      new BlockHitResult(Vec3.atCenterOf(helper.absolutePos(nearTerminalPos)), Direction.UP, helper.absolutePos(nearTerminalPos), false)
    ));
    helper.assertTrue(
      nearTerminal.getMode() == TransferTerminalMode.OUTPUT,
      "Shift + right-click terminal with TransferLinker must cycle mode to OUTPUT"
    );
    player.setShiftKeyDown(false);

    // 右键 relayBase 完成绑定后仍保留第一点记忆，直到玩家手动 Shift+右键清除
    linker.useOn(new net.minecraft.world.item.context.UseOnContext(
      player,
      net.minecraft.world.InteractionHand.MAIN_HAND,
      new BlockHitResult(Vec3.atCenterOf(helper.absolutePos(relayBasePos)), Direction.UP, helper.absolutePos(relayBasePos), false)
    ));
    TransferLinkerSelection retainedSelection = linker.get(
      ModDataComponents.TRANSFER_LINKER_SELECTION.get()
    );
    helper.assertTrue(
      retainedSelection != null &&
        retainedSelection.pos().pos().equals(helper.absolutePos(nearTerminalPos)) &&
        nearTerminal.isLinkedTo(helper.absolutePos(relayBasePos)),
      "Second right-click on relay must establish link while keeping first selection"
    );

    // 手动 Shift+右键空气清除第一点记忆，之后才能选中新的起点 nearEmitter
    player.setShiftKeyDown(true);
    linker.use(helper.getLevel(), player, net.minecraft.world.InteractionHand.MAIN_HAND);
    player.setShiftKeyDown(false);
    helper.assertTrue(
      !linker.has(ModDataComponents.TRANSFER_LINKER_SELECTION.get()),
      "Shift + right-click must manually clear remembered first point"
    );

    // 4. 发信子绑定外部方块能力面（支持可接收能力面、拒绝阻断面与错误类型方块、超出上限拒绝）
    BlockPos energyUnitPos = new BlockPos(2, 1, 0);
    helper.setBlock(energyUnitPos, ModBlocks.ENERGY_STORAGE_UNIT_PRIMITIVE.get());
    EnergyStorageUnitBlockEntity energyUnit = helper.getBlockEntity(energyUnitPos);
    energyUnit.setRelativeFaceMode(EnergyRelativeFace.UP, EnergyFaceMode.INPUT);
    energyUnit.setRelativeFaceMode(EnergyRelativeFace.DOWN, EnergyFaceMode.BLOCKED);

    // 选定 nearEmitter，先点 BLOCKED 底面失败，再点 INPUT 顶面成功绑定后仍记忆 nearEmitter
    linker.useOn(new net.minecraft.world.item.context.UseOnContext(
      player,
      net.minecraft.world.InteractionHand.MAIN_HAND,
      new BlockHitResult(Vec3.atCenterOf(helper.absolutePos(nearEmitterPos)), Direction.UP, helper.absolutePos(nearEmitterPos), false)
    ));
    linker.useOn(new net.minecraft.world.item.context.UseOnContext(
      player,
      net.minecraft.world.InteractionHand.MAIN_HAND,
      new BlockHitResult(Vec3.atCenterOf(helper.absolutePos(energyUnitPos)), Direction.DOWN, helper.absolutePos(energyUnitPos), false)
    ));
    helper.assertTrue(
      nearEmitter.getTargetFaceCount() == 0 &&
        linker.has(ModDataComponents.TRANSFER_LINKER_SELECTION.get()),
      "Emitter must reject BLOCKED energy face and preserve selection"
    );
    linker.useOn(new net.minecraft.world.item.context.UseOnContext(
      player,
      net.minecraft.world.InteractionHand.MAIN_HAND,
      new BlockHitResult(Vec3.atCenterOf(helper.absolutePos(energyUnitPos)), Direction.UP, helper.absolutePos(energyUnitPos), false)
    ));
    helper.assertTrue(
      nearEmitter.getTargetFaceCount() == 1 &&
        nearEmitter.hasTargetFace(new TransferTargetFace(helper.absolutePos(energyUnitPos), Direction.UP)) &&
        linker.has(ModDataComponents.TRANSFER_LINKER_SELECTION.get()),
      "Emitter must bind INPUT energy face, store target in NBT, and retain emitter selection"
    );

    // 验证 Emitter 目标数上限（初始为 4）：再绑 3 个不同侧面后，第 5 个方向失败
    helper.assertTrue(
      TransferLinkService.toggleEmitterTarget(nearEmitter, helper.absolutePos(energyUnitPos), Direction.NORTH) == TransferLinkResult.TARGET_BOUND &&
        TransferLinkService.toggleEmitterTarget(nearEmitter, helper.absolutePos(energyUnitPos), Direction.SOUTH) == TransferLinkResult.TARGET_BOUND &&
        TransferLinkService.toggleEmitterTarget(nearEmitter, helper.absolutePos(energyUnitPos), Direction.EAST) == TransferLinkResult.TARGET_BOUND &&
        TransferLinkService.toggleEmitterTarget(nearEmitter, helper.absolutePos(energyUnitPos), Direction.WEST) == TransferLinkResult.TARGET_LIMIT_REACHED,
      "Primitive Emitter must enforce maxTargetFaces = 4"
    );

    // 5. 验证最大连接数上限（初始 relay48 maxLinks=4）与节点拆除自动断连 + 拓扑版本号递增
    BlockPos extraTerminalAPos = new BlockPos(1, 48, 0);
    BlockPos extraTerminalBPos = new BlockPos(2, 48, 0);
    BlockPos extraTerminalCPos = new BlockPos(3, 48, 0);
    BlockPos extraTerminalDPos = new BlockPos(4, 48, 0);
    helper.setBlock(extraTerminalAPos, ModBlocks.getTransferNode(TransferType.ENERGY, TransferNodeRole.TERMINAL, MachineTier.PRIMITIVE).get());
    helper.setBlock(extraTerminalBPos, ModBlocks.getTransferNode(TransferType.ENERGY, TransferNodeRole.TERMINAL, MachineTier.PRIMITIVE).get());
    helper.setBlock(extraTerminalCPos, ModBlocks.getTransferNode(TransferType.ENERGY, TransferNodeRole.TERMINAL, MachineTier.PRIMITIVE).get());
    helper.setBlock(extraTerminalDPos, ModBlocks.getTransferNode(TransferType.ENERGY, TransferNodeRole.TERMINAL, MachineTier.PRIMITIVE).get());
    // relay48 已连接 relayBase (1/4)，再连 A,B,C 达到 4/4，第 5 个 D 必须超限
    helper.assertTrue(
      TransferLinkService.toggleNodeLink(relay48, helper.getBlockEntity(extraTerminalAPos)) == TransferLinkResult.LINKED &&
        TransferLinkService.toggleNodeLink(relay48, helper.getBlockEntity(extraTerminalBPos)) == TransferLinkResult.LINKED &&
        TransferLinkService.toggleNodeLink(relay48, helper.getBlockEntity(extraTerminalCPos)) == TransferLinkResult.LINKED &&
        TransferLinkService.toggleNodeLink(relay48, helper.getBlockEntity(extraTerminalDPos)) == TransferLinkResult.SOURCE_LINK_LIMIT &&
        TransferLinkService.toggleNodeLink(helper.getBlockEntity(extraTerminalDPos), relay48) == TransferLinkResult.TARGET_LINK_LIMIT,
      "Primitive Relay must enforce maxLinks = 4"
    );

    // 拆除 relayBase 后，与其相连的 nearTerminal、relay48、emitter32 必须自动移除反向连接且递增拓扑版本
    long versionBeforeRemoval = TransferNetworkManager.getTopologyVersion();
    helper.getLevel().removeBlock(helper.absolutePos(relayBasePos), false);
    helper.assertTrue(
      TransferNetworkManager.getTopologyVersion() > versionBeforeRemoval &&
        !nearTerminal.isLinkedTo(helper.absolutePos(relayBasePos)) &&
        !relay48.isLinkedTo(helper.absolutePos(relayBasePos)) &&
        !emitter32.isLinkedTo(helper.absolutePos(relayBasePos)),
      "Breaking relay must clean up reciprocal links on peers and bump topology version"
    );

    // 6. NBT 持久化校验（target_faces 与 linked_nodes）
    CompoundTag savedEmitter = new CompoundTag();
    nearEmitter.saveAdditional(savedEmitter, helper.getLevel().registryAccess());
    nearEmitter.removeTargetFaceInternal(new TransferTargetFace(helper.absolutePos(energyUnitPos), Direction.UP));
    nearEmitter.loadAdditional(savedEmitter, helper.getLevel().registryAccess());
    helper.assertTrue(
      nearEmitter.getTargetFaceCount() == 4 &&
        nearEmitter.hasTargetFace(new TransferTargetFace(helper.absolutePos(energyUnitPos), Direction.UP)),
      "Emitter NBT must round-trip target_faces cleanly"
    );

    helper.succeed();
  }

  @GameTest(
    templateNamespace = TEMPLATE_NAMESPACE,
    template = TEMPLATE,
    timeoutTicks = 40
  )
  public void transferRelayPhase3EnergyRoutingAndBottleneck(GameTestHelper helper) {
    // 1. 源卓越能量单元 (500,000 FE) -> 卓越输入端子 -> [环路: 初始中继A (32k FE/t) <-> 卓越中继B] -> 卓越输出端子 -> 卓越接收单元1
    //    同时 卓越中继B -> 卓越发信子 -> 卓越接收单元2 (验证瓶颈限速、环路安全、终端输出与无线发信双模式)
    BlockPos sourcePos = new BlockPos(0, 0, 0);
    BlockPos dest1Pos = new BlockPos(4, 0, 0);
    BlockPos dest2Pos = new BlockPos(6, 0, 0);
    helper.setBlock(sourcePos, ModBlocks.ENERGY_STORAGE_UNIT_SUPERIOR.get());
    helper.setBlock(dest1Pos, ModBlocks.ENERGY_STORAGE_UNIT_SUPERIOR.get());
    helper.setBlock(dest2Pos, ModBlocks.ENERGY_STORAGE_UNIT_SUPERIOR.get());

    EnergyStorageUnitBlockEntity sourceUnit = helper.getBlockEntity(sourcePos);
    EnergyStorageUnitBlockEntity dest1Unit = helper.getBlockEntity(dest1Pos);
    EnergyStorageUnitBlockEntity dest2Unit = helper.getBlockEntity(dest2Pos);
    sourceUnit.setRelativeFaceMode(EnergyRelativeFace.UP, EnergyFaceMode.OUTPUT);
    dest1Unit.setRelativeFaceMode(EnergyRelativeFace.UP, EnergyFaceMode.INPUT);
    dest2Unit.setRelativeFaceMode(EnergyRelativeFace.UP, EnergyFaceMode.INPUT);
    sourceUnit.setEnergyStored(500_000L);

    BlockPos termInPos = new BlockPos(0, 1, 0);
    BlockPos termOutPos = new BlockPos(4, 1, 0);
    BlockPos relayAPos = new BlockPos(0, 5, 0);
    BlockPos relayBPos = new BlockPos(4, 5, 0);
    BlockPos emitterPos = new BlockPos(6, 5, 0);

    helper.setBlock(
      termInPos,
      ModBlocks.getTransferNode(TransferType.ENERGY, TransferNodeRole.TERMINAL, MachineTier.SUPERIOR)
        .get()
        .defaultBlockState()
        .setValue(TransferTerminalBlock.FACING, Direction.UP)
    );
    helper.setBlock(
      termOutPos,
      ModBlocks.getTransferNode(TransferType.ENERGY, TransferNodeRole.TERMINAL, MachineTier.SUPERIOR)
        .get()
        .defaultBlockState()
        .setValue(TransferTerminalBlock.FACING, Direction.UP)
    );
    helper.setBlock(
      relayAPos,
      ModBlocks.getTransferNode(TransferType.ENERGY, TransferNodeRole.RELAY, MachineTier.PRIMITIVE).get()
    );
    helper.setBlock(
      relayBPos,
      ModBlocks.getTransferNode(TransferType.ENERGY, TransferNodeRole.RELAY, MachineTier.SUPERIOR).get()
    );
    helper.setBlock(
      emitterPos,
      ModBlocks.getTransferNode(TransferType.ENERGY, TransferNodeRole.EMITTER, MachineTier.SUPERIOR).get()
    );

    TransferTerminalBlockEntity termIn = helper.getBlockEntity(termInPos);
    TransferTerminalBlockEntity termOut = helper.getBlockEntity(termOutPos);
    TransferRelayBlockEntity relayA = helper.getBlockEntity(relayAPos);
    TransferRelayBlockEntity relayB = helper.getBlockEntity(relayBPos);
    TransferEmitterBlockEntity emitter = helper.getBlockEntity(emitterPos);
    termOut.setMode(TransferTerminalMode.OUTPUT);

    // 故意构建环路 relayA <-> relayB，验证 BFS 不会死循环且保持正确瓶颈速率 32,000 FE/t
    helper.assertTrue(
      TransferLinkService.toggleNodeLink(termIn, relayA) == TransferLinkResult.LINKED &&
        TransferLinkService.toggleNodeLink(relayA, relayB) == TransferLinkResult.LINKED &&
        TransferLinkService.toggleNodeLink(relayB, termOut) == TransferLinkResult.LINKED &&
        TransferLinkService.toggleNodeLink(relayB, emitter) == TransferLinkResult.LINKED &&
        TransferLinkService.toggleEmitterTarget(emitter, helper.absolutePos(dest2Pos), Direction.UP) == TransferLinkResult.TARGET_BOUND,
      "Phase 3 energy topology setup must succeed"
    );

    helper.runAfterDelay(5, () -> {
      long dest1Energy = dest1Unit.getEnergyStoredLong() + termOut.getEnergyStoredLong();
      long dest2Energy = dest2Unit.getEnergyStoredLong();
      long totalStored = sourceUnit.getEnergyStoredLong() + termIn.getEnergyStoredLong() + dest1Energy + dest2Energy;
      helper.assertTrue(
        totalStored == 500_000L &&
          dest1Energy > 0L &&
          dest2Energy > 0L &&
          dest1Energy <= 5L * 32_000L &&
          dest2Energy <= 5L * 32_000L,
        "Energy must transfer safely across cycle, conserve total 500k FE, and respect 32k FE/t relay bottleneck"
      );

      // 切换为 BLOCKED 后能量停止继续流动
      termIn.setMode(TransferTerminalMode.BLOCKED);
      long dest2BeforeBlocked = dest2Unit.getEnergyStoredLong();
      helper.runAfterDelay(4, () -> {
        helper.assertTrue(
          dest2Unit.getEnergyStoredLong() == dest2BeforeBlocked,
          "BLOCKED terminal must stop wireless transmission"
        );
        helper.succeed();
      });
    });
  }

  @GameTest(
    templateNamespace = TEMPLATE_NAMESPACE,
    template = TEMPLATE,
    timeoutTicks = 40
  )
  public void transferRelayPhase3FluidAndItemTransfer(GameTestHelper helper) {
    // 1. 流体网络：源流体单元 (4,000 mB 水) -> 初始输入端子 (500 mB/t) -> 中继 -> 输出端子/发信子 -> 两个目标流体单元
    BlockPos fSourcePos = new BlockPos(0, 0, 0);
    BlockPos fDest1Pos = new BlockPos(3, 0, 0);
    BlockPos fDest2Pos = new BlockPos(5, 0, 0);
    helper.setBlock(fSourcePos, ModBlocks.FLUID_STORAGE_UNIT_PRIMITIVE.get());
    helper.setBlock(fDest1Pos, ModBlocks.FLUID_STORAGE_UNIT_PRIMITIVE.get());
    helper.setBlock(fDest2Pos, ModBlocks.FLUID_STORAGE_UNIT_PRIMITIVE.get());

    FluidStorageUnitBlockEntity fSource = helper.getBlockEntity(fSourcePos);
    FluidStorageUnitBlockEntity fDest1 = helper.getBlockEntity(fDest1Pos);
    FluidStorageUnitBlockEntity fDest2 = helper.getBlockEntity(fDest2Pos);
    fSource.getFluidHandlerForSide(Direction.UP).fill(new FluidStack(Fluids.WATER, 4_000), IFluidHandler.FluidAction.EXECUTE);
    fSource.setRelativeFaceMode(EnergyRelativeFace.UP, EnergyFaceMode.OUTPUT);
    fDest1.setRelativeFaceMode(EnergyRelativeFace.UP, EnergyFaceMode.INPUT);
    fDest2.setRelativeFaceMode(EnergyRelativeFace.UP, EnergyFaceMode.INPUT);

    BlockPos fTermInPos = new BlockPos(0, 1, 0);
    BlockPos fTermOutPos = new BlockPos(3, 1, 0);
    BlockPos fRelayPos = new BlockPos(2, 3, 0);
    BlockPos fEmitterPos = new BlockPos(5, 3, 0);
    helper.setBlock(
      fTermInPos,
      ModBlocks.getTransferNode(TransferType.FLUID, TransferNodeRole.TERMINAL, MachineTier.PRIMITIVE)
        .get()
        .defaultBlockState()
        .setValue(TransferTerminalBlock.FACING, Direction.UP)
    );
    helper.setBlock(
      fTermOutPos,
      ModBlocks.getTransferNode(TransferType.FLUID, TransferNodeRole.TERMINAL, MachineTier.PRIMITIVE)
        .get()
        .defaultBlockState()
        .setValue(TransferTerminalBlock.FACING, Direction.UP)
    );
    helper.setBlock(
      fRelayPos,
      ModBlocks.getTransferNode(TransferType.FLUID, TransferNodeRole.RELAY, MachineTier.PRIMITIVE).get()
    );
    helper.setBlock(
      fEmitterPos,
      ModBlocks.getTransferNode(TransferType.FLUID, TransferNodeRole.EMITTER, MachineTier.PRIMITIVE).get()
    );

    TransferTerminalBlockEntity fTermIn = helper.getBlockEntity(fTermInPos);
    TransferTerminalBlockEntity fTermOut = helper.getBlockEntity(fTermOutPos);
    TransferRelayBlockEntity fRelay = helper.getBlockEntity(fRelayPos);
    TransferEmitterBlockEntity fEmitter = helper.getBlockEntity(fEmitterPos);
    fTermOut.setMode(TransferTerminalMode.OUTPUT);

    helper.assertTrue(
      TransferLinkService.toggleNodeLink(fTermIn, fRelay) == TransferLinkResult.LINKED &&
        TransferLinkService.toggleNodeLink(fRelay, fTermOut) == TransferLinkResult.LINKED &&
        TransferLinkService.toggleNodeLink(fRelay, fEmitter) == TransferLinkResult.LINKED &&
        TransferLinkService.toggleEmitterTarget(fEmitter, helper.absolutePos(fDest2Pos), Direction.UP) == TransferLinkResult.TARGET_BOUND,
      "Phase 3 fluid topology setup must succeed"
    );

    // 2. 物品网络：源箱子 (64 个铁锭) -> 初始输入端子 (8/s = 2个/5t) -> 中继 -> 输出端子(箱1) + 发信子(箱2)
    BlockPos iSourcePos = new BlockPos(0, 0, 3);
    BlockPos iDest1Pos = new BlockPos(3, 0, 3);
    BlockPos iDest2Pos = new BlockPos(5, 0, 3);
    helper.setBlock(iSourcePos, Blocks.CHEST);
    helper.setBlock(iDest1Pos, Blocks.CHEST);
    helper.setBlock(iDest2Pos, Blocks.CHEST);

    ChestBlockEntity iSource = helper.getBlockEntity(iSourcePos);
    ChestBlockEntity iDest1 = helper.getBlockEntity(iDest1Pos);
    ChestBlockEntity iDest2 = helper.getBlockEntity(iDest2Pos);
    iSource.setItem(0, new ItemStack(Items.IRON_INGOT, 64));

    BlockPos iTermInPos = new BlockPos(0, 1, 3);
    BlockPos iTermOutPos = new BlockPos(3, 1, 3);
    BlockPos iRelayPos = new BlockPos(2, 3, 3);
    BlockPos iEmitterPos = new BlockPos(5, 3, 3);
    helper.setBlock(
      iTermInPos,
      ModBlocks.getTransferNode(TransferType.ITEM, TransferNodeRole.TERMINAL, MachineTier.PRIMITIVE)
        .get()
        .defaultBlockState()
        .setValue(TransferTerminalBlock.FACING, Direction.UP)
    );
    helper.setBlock(
      iTermOutPos,
      ModBlocks.getTransferNode(TransferType.ITEM, TransferNodeRole.TERMINAL, MachineTier.PRIMITIVE)
        .get()
        .defaultBlockState()
        .setValue(TransferTerminalBlock.FACING, Direction.UP)
    );
    helper.setBlock(
      iRelayPos,
      ModBlocks.getTransferNode(TransferType.ITEM, TransferNodeRole.RELAY, MachineTier.PRIMITIVE).get()
    );
    helper.setBlock(
      iEmitterPos,
      ModBlocks.getTransferNode(TransferType.ITEM, TransferNodeRole.EMITTER, MachineTier.PRIMITIVE).get()
    );

    TransferTerminalBlockEntity iTermIn = helper.getBlockEntity(iTermInPos);
    TransferTerminalBlockEntity iTermOut = helper.getBlockEntity(iTermOutPos);
    TransferRelayBlockEntity iRelay = helper.getBlockEntity(iRelayPos);
    TransferEmitterBlockEntity iEmitter = helper.getBlockEntity(iEmitterPos);
    iTermOut.setMode(TransferTerminalMode.OUTPUT);

    helper.assertTrue(
      TransferLinkService.toggleNodeLink(iTermIn, iRelay) == TransferLinkResult.LINKED &&
        TransferLinkService.toggleNodeLink(iRelay, iTermOut) == TransferLinkResult.LINKED &&
        TransferLinkService.toggleNodeLink(iRelay, iEmitter) == TransferLinkResult.LINKED &&
        TransferLinkService.toggleEmitterTarget(iEmitter, helper.absolutePos(iDest2Pos), Direction.UP) == TransferLinkResult.TARGET_BOUND,
      "Phase 3 item topology setup must succeed"
    );

    // 20 tick = 1 秒：初始物品端执行 4 次 5-tick 周期（总计搬运 8 个物品）；流体单元及发信子同样接收流体
    helper.runAfterDelay(21, () -> {
      int totalFluid =
        fSource.getFluidAmount() +
        fTermIn.getFluidAmount() +
        fTermOut.getFluidAmount() +
        fDest1.getFluidAmount() +
        fDest2.getFluidAmount();
      helper.assertTrue(
        totalFluid == 4_000 &&
          fDest1.getFluidAmount() > 0 &&
          fDest2.getFluidAmount() > 0,
        "Fluid network must conserve 4000 mB and distribute via both OUTPUT terminal and Emitter"
      );

      int inSource = iSource.getItem(0).getCount();
      int inDest1 = iDest1.getItem(0).getCount();
      int inDest2 = iDest2.getItem(0).getCount();
      int inBuffers =
        iTermIn.getItemBuffer().getStackInSlot(0).getCount() +
        iTermOut.getItemBuffer().getStackInSlot(0).getCount();
      int movedOut = inDest1 + inDest2;
      helper.assertTrue(
        inSource + inBuffers + movedOut == 64 &&
          movedOut > 0 &&
          inDest1 > 0 &&
          inDest2 > 0 &&
          64 - inSource == 16,
        "Item network must pump 16 items in 20 ticks (16 items/s), distribute round-robin to both chests, and conserve all 64 ingots"
      );
      helper.succeed();
    });
  }

  @GameTest(
    templateNamespace = TEMPLATE_NAMESPACE,
    template = TEMPLATE,
    timeoutTicks = 40
  )
  public void transferRelayPhase4ChannelIsolationAndDelete(
    GameTestHelper helper
  ) {
    ServerLevel level = helper.getLevel();
    MinecraftServer server = level.getServer();
    UUID playerA = UUID.fromString("00000000-0000-4000-8000-00000000000a");
    UUID playerB = UUID.fromString("00000000-0000-4000-8000-00000000000b");

    BlockPos fwd1Pos = new BlockPos(1, 1, 1);
    BlockPos fwd2Pos = new BlockPos(3, 1, 1);
    BlockPos itemFwdPos = new BlockPos(5, 1, 1);
    helper.setBlock(
      fwd1Pos,
      ModBlocks.getTransferNode(
        TransferType.ENERGY,
        TransferNodeRole.FORWARDER,
        MachineTier.PRIMITIVE
      ).get()
    );
    helper.setBlock(
      fwd2Pos,
      ModBlocks.getTransferNode(
        TransferType.ENERGY,
        TransferNodeRole.FORWARDER,
        MachineTier.PRIMITIVE
      ).get()
    );
    helper.setBlock(
      itemFwdPos,
      ModBlocks.getTransferNode(
        TransferType.ITEM,
        TransferNodeRole.FORWARDER,
        MachineTier.PRIMITIVE
      ).get()
    );

    TransferForwarderBlockEntity fwd1 = helper.getBlockEntity(fwd1Pos);
    TransferForwarderBlockEntity fwd2 = helper.getBlockEntity(fwd2Pos);
    TransferForwarderBlockEntity itemFwd = helper.getBlockEntity(itemFwdPos);

    TransferChannelKey pubEnergy = TransferNetworkManager.createAndBindChannel(
      fwd1,
      playerA,
      TransferChannelScope.PUBLIC,
      "shared_grid"
    );
    TransferChannelKey privEnergyA =
      TransferNetworkManager.createAndBindChannel(
        fwd1,
        playerA,
        TransferChannelScope.PRIVATE,
        "alpha_vault"
      );
    TransferChannelKey privEnergyB =
      TransferNetworkManager.createAndBindChannel(
        fwd2,
        playerB,
        TransferChannelScope.PRIVATE,
        "beta_vault"
      );

    helper.assertTrue(
      pubEnergy != null && privEnergyA != null && privEnergyB != null,
      "Creating valid public and private channels must succeed"
    );

    // 1. 列表可见性：玩家 A 仅可见公共 + 自己的私有；介质类型严格隔离
    var visibleForA = TransferNetworkManager.listVisibleChannels(
      server,
      TransferType.ENERGY,
      playerA
    );
    var visibleForB = TransferNetworkManager.listVisibleChannels(
      server,
      TransferType.ENERGY,
      playerB
    );
    var visibleItemForA = TransferNetworkManager.listVisibleChannels(
      server,
      TransferType.ITEM,
      playerA
    );
    helper.assertTrue(
      visibleForA.contains(pubEnergy) &&
        visibleForA.contains(privEnergyA) &&
        !visibleForA.contains(privEnergyB),
      "Player A must see public + own private channels, never player B's private channel"
    );
    helper.assertTrue(
      visibleForB.contains(pubEnergy) &&
        visibleForB.contains(privEnergyB) &&
        !visibleForB.contains(privEnergyA),
      "Player B must not see player A's private channel"
    );
    helper.assertTrue(
      visibleItemForA.isEmpty(),
      "Energy channels must not appear in Item forwarder channel list"
    );

    // 2. 跨玩家权限校验：B 无法删除或加入 A 的私有频道；但可用其它频道覆盖绑定
    helper.assertTrue(
      !TransferNetworkManager.selectAndBindExistingChannel(
        fwd2,
        playerB,
        TransferChannelScope.PRIVATE,
        "alpha_vault"
      ) &&
        !TransferNetworkManager.deleteChannel(
          server,
          playerB,
          TransferType.ENERGY,
          TransferChannelScope.PRIVATE,
          "alpha_vault"
        ),
      "Player B must not be able to join or delete Player A's private channel"
    );

    // 绑定 fwd2 到 A 的私有频道后（由 A 操作）再由 A 删除该频道，两台已加载转发子均立即解绑
    helper.assertTrue(
      TransferNetworkManager.selectAndBindExistingChannel(
        fwd2,
        playerA,
        TransferChannelScope.PRIVATE,
        "alpha_vault"
      ),
      "Owner A must be able to bind another forwarder to A's private channel"
    );
    helper.assertTrue(
      TransferNetworkManager.countLoadedPeers(server, privEnergyA) == 2,
      "Two loaded forwarders must be indexed under alpha_vault"
    );

    helper.assertTrue(
      TransferNetworkManager.deleteChannel(
        server,
        playerA,
        TransferType.ENERGY,
        TransferChannelScope.PRIVATE,
        "alpha_vault"
      ),
      "Owner A deleting alpha_vault must succeed"
    );
    helper.assertTrue(
      fwd1.getChannelKey() == null &&
        fwd2.getChannelKey() == null &&
        !TransferNetworkSavedData.get(server).contains(privEnergyA) &&
        itemFwd.getChannelKey() == null,
      "Deleting channel must remove it from SavedData and immediately unbind loaded forwarders"
    );

    // 清理共享测试频道
    TransferNetworkManager.deleteChannel(
      server,
      playerA,
      TransferType.ENERGY,
      TransferChannelScope.PUBLIC,
      "shared_grid"
    );
    TransferNetworkManager.deleteChannel(
      server,
      playerB,
      TransferType.ENERGY,
      TransferChannelScope.PRIVATE,
      "beta_vault"
    );
    helper.succeed();
  }

  @GameTest(
    templateNamespace = TEMPLATE_NAMESPACE,
    template = TEMPLATE,
    timeoutTicks = 100
  )
  public void transferRelayPhase4CrossDimensionAndManyToMany(
    GameTestHelper helper
  ) {
    ServerLevel overworld = helper.getLevel();
    MinecraftServer server = overworld.getServer();
    ServerLevel nether = server.getLevel(Level.NETHER);
    helper.assertTrue(
      nether != null,
      "Nether level must exist in GameTest server"
    );

    UUID owner = UUID.fromString("00000000-0000-4000-8000-00000000000c");

    // 预先开启下界目标区块（模拟下界有玩家加载该区块），绝不由转发子代码主动强制加载
    nether.setChunkForced(0, 0, true);
    BlockPos unloadedRemotePos = new BlockPos(50_000, 90, 50_000);
    helper.assertTrue(
      !nether.isLoaded(unloadedRemotePos),
      "Far Nether position must start unloaded"
    );

    // 1. 主世界（严格控制在本测试格 0..2 内，避免跨出 1x1x1 empty 模板安全间距）
    BlockPos srcUnitPos = new BlockPos(0, 0, 0);
    BlockPos owDestUnitPos = new BlockPos(2, 0, 0);
    helper.setBlock(srcUnitPos, ModBlocks.ENERGY_STORAGE_UNIT_PRIMITIVE.get());
    helper.setBlock(
      owDestUnitPos,
      ModBlocks.ENERGY_STORAGE_UNIT_PRIMITIVE.get()
    );
    EnergyStorageUnitBlockEntity srcUnit = helper.getBlockEntity(srcUnitPos);
    EnergyStorageUnitBlockEntity owDestUnit = helper.getBlockEntity(
      owDestUnitPos
    );
    srcUnit.setRelativeFaceMode(EnergyRelativeFace.UP, EnergyFaceMode.OUTPUT);
    srcUnit.setEnergyStored(100_000L);
    owDestUnit.setRelativeFaceMode(EnergyRelativeFace.UP, EnergyFaceMode.INPUT);

    BlockPos owTermInPos = new BlockPos(0, 1, 0);
    BlockPos owFwdAPos = new BlockPos(0, 3, 0);
    BlockPos owTermOutPos = new BlockPos(2, 1, 0);
    BlockPos owFwdBPos = new BlockPos(2, 3, 0);

    helper.setBlock(
      owTermInPos,
      ModBlocks.getTransferNode(
        TransferType.ENERGY,
        TransferNodeRole.TERMINAL,
        MachineTier.PRIMITIVE
      )
        .get()
        .defaultBlockState()
        .setValue(TransferTerminalBlock.FACING, Direction.UP)
    );
    helper.setBlock(
      owFwdAPos,
      ModBlocks.getTransferNode(
        TransferType.ENERGY,
        TransferNodeRole.FORWARDER,
        MachineTier.PRIMITIVE
      ).get()
    );
    helper.setBlock(
      owTermOutPos,
      ModBlocks.getTransferNode(
        TransferType.ENERGY,
        TransferNodeRole.TERMINAL,
        MachineTier.PRIMITIVE
      )
        .get()
        .defaultBlockState()
        .setValue(TransferTerminalBlock.FACING, Direction.UP)
    );
    helper.setBlock(
      owFwdBPos,
      ModBlocks.getTransferNode(
        TransferType.ENERGY,
        TransferNodeRole.FORWARDER,
        MachineTier.PRIMITIVE
      ).get()
    );

    TransferTerminalBlockEntity owTermIn = helper.getBlockEntity(owTermInPos);
    TransferTerminalBlockEntity owTermOut = helper.getBlockEntity(owTermOutPos);
    TransferForwarderBlockEntity owFwdA = helper.getBlockEntity(owFwdAPos);
    TransferForwarderBlockEntity owFwdB = helper.getBlockEntity(owFwdBPos);
    owTermIn.setMode(TransferTerminalMode.BLOCKED);
    owTermOut.setMode(TransferTerminalMode.OUTPUT);

    TransferLinkResult r1 = TransferLinkService.toggleNodeLink(owTermIn, owFwdA);
    TransferLinkResult r2 = TransferLinkService.toggleNodeLink(owFwdB, owTermOut);
    helper.assertTrue(
      r1 == TransferLinkResult.LINKED && r2 == TransferLinkResult.LINKED,
      "Overworld terminal-to-forwarder links must succeed: r1=" +
        r1 +
        ", r2=" +
        r2
    );

    BlockPos netherDestPos = new BlockPos(4, 90, 4);
    BlockPos netherTermOutPos = new BlockPos(4, 91, 4);
    BlockPos netherFwdPos = new BlockPos(4, 93, 4);
    long netherChunkKey = net.minecraft.world.level.ChunkPos.asLong(
      netherDestPos
    );
    java.util.concurrent.atomic.AtomicBoolean netherReady =
      new java.util.concurrent.atomic.AtomicBoolean(false);
    helper.onEachTick(() -> {
      // GameTestServer 主循环默认只驱动 Overworld，这里同步推进下界 tick 以模拟双维度同时运行的多人/单人服务端环境
      nether.tick(() -> true);
      if (
        !nether.shouldTickBlocksAt(netherDestPos) ||
        !nether.shouldTickBlocksAt(netherTermOutPos) ||
        !nether.areEntitiesLoaded(netherChunkKey) ||
        !nether
          .getChunkAt(netherDestPos)
          .getFullStatus()
          .isOrAfter(net.minecraft.server.level.FullChunkStatus.ENTITY_TICKING) ||
        !netherReady.compareAndSet(false, true)
      ) {
        return;
      }
      // 2. 下界：先清理可能残留的测试方块，再在确认可 tick 的区块上放置接收侧节点
      nether.removeBlock(netherFwdPos, false);
      nether.removeBlock(netherTermOutPos, false);
      nether.removeBlock(netherDestPos, false);

      nether.setBlockAndUpdate(
        netherDestPos,
        ModBlocks.ENERGY_STORAGE_UNIT_PRIMITIVE.get().defaultBlockState()
      );
      nether.setBlockAndUpdate(
        netherTermOutPos,
        ModBlocks.getTransferNode(
          TransferType.ENERGY,
          TransferNodeRole.TERMINAL,
          MachineTier.PRIMITIVE
        )
          .get()
          .defaultBlockState()
          .setValue(TransferTerminalBlock.FACING, Direction.UP)
      );
      nether.setBlockAndUpdate(
        netherFwdPos,
        ModBlocks.getTransferNode(
          TransferType.ENERGY,
          TransferNodeRole.FORWARDER,
          MachineTier.PRIMITIVE
        )
          .get()
          .defaultBlockState()
      );

      EnergyStorageUnitBlockEntity netherDest = (EnergyStorageUnitBlockEntity)
        nether.getBlockEntity(netherDestPos);
      TransferTerminalBlockEntity netherTermOut = (TransferTerminalBlockEntity)
        nether.getBlockEntity(netherTermOutPos);
      TransferForwarderBlockEntity netherFwd = (TransferForwarderBlockEntity)
        nether.getBlockEntity(netherFwdPos);
      helper.assertTrue(
        netherDest != null && netherTermOut != null && netherFwd != null,
        "Nether transfer blocks must initialize"
      );
      netherDest.setRelativeFaceMode(EnergyRelativeFace.UP, EnergyFaceMode.INPUT);
      netherTermOut.setMode(TransferTerminalMode.OUTPUT);

      TransferLinkResult r3 = TransferLinkService.toggleNodeLink(
        netherFwd,
        netherTermOut
      );
      helper.assertTrue(
        r3 == TransferLinkResult.LINKED,
        "Nether forwarder-to-terminal link must succeed: r3=" + r3
      );

      // 将主世界 A、主世界 B 与下界 C 同时绑定至同一公共频道，验证一对多跨维度路由
      String channelName = "cross_dim_power";
      TransferChannelKey crossChannel =
        TransferNetworkManager.createAndBindChannel(
          owFwdA,
          owner,
          TransferChannelScope.PUBLIC,
          channelName
        );
      helper.assertTrue(
        crossChannel != null &&
          TransferNetworkManager.selectAndBindExistingChannel(
            owFwdB,
            owner,
            TransferChannelScope.PUBLIC,
            channelName
          ) &&
          TransferNetworkManager.selectAndBindExistingChannel(
            netherFwd,
            owner,
            TransferChannelScope.PUBLIC,
            channelName
          ),
        "Binding all three forwarders to the same channel must succeed"
      );

      owTermIn.setMode(TransferTerminalMode.INPUT);
      var routes = TransferRouter.resolveEndpoints(owTermIn);
      helper.assertTrue(
        routes.size() == 2 && !nether.isLoaded(unloadedRemotePos),
        "Router must find both Overworld & Nether endpoints without force-loading far chunks"
      );

      helper.runAfterDelay(20, () -> {
        try {
          long owReceived = owDestUnit.getEnergyStoredLong();
          long netherReceived = netherDest.getEnergyStoredLong();
          long remaining =
            srcUnit.getEnergyStoredLong() +
            owTermIn.getEnergyStoredLong() +
            owTermOut.getEnergyStoredLong() +
            netherTermOut.getEnergyStoredLong();
          helper.assertTrue(
            owReceived > 0L &&
              netherReceived > 0L &&
              remaining + owReceived + netherReceived == 100_000L &&
              !nether.isLoaded(unloadedRemotePos),
            "Cross-dimension many-to-many failed: ow=" +
              owReceived +
              ", owBuf=" +
              owTermOut.getEnergyStoredLong() +
              ", n=" +
              netherReceived +
              ", nBuf=" +
              netherTermOut.getEnergyStoredLong() +
              ", entLoaded=" +
              nether.areEntitiesLoaded(netherChunkKey) +
              ", src=" +
              srcUnit.getEnergyStoredLong() +
              ", in=" +
              owTermIn.getEnergyStoredLong() +
              ", unloaded=" +
              !nether.isLoaded(unloadedRemotePos)
          );
        } finally {
          nether.removeBlock(netherFwdPos, false);
          nether.removeBlock(netherTermOutPos, false);
          nether.removeBlock(netherDestPos, false);
          nether.setChunkForced(0, 0, false);
          TransferNetworkManager.deleteChannel(
            server,
            owner,
            TransferType.ENERGY,
            TransferChannelScope.PUBLIC,
            channelName
          );
        }
        helper.succeed();
      });
    });
  }

  @GameTest(template = TEMPLATE, timeoutTicks = 40)
  public static void transferRelayPhase5TerminalMenuModeAndPagination(
    GameTestHelper helper
  ) {
    BlockPos itemTermPos = new BlockPos(0, 1, 0);
    BlockPos energyTermPos = new BlockPos(1, 1, 0);
    BlockPos fluidTermPos = new BlockPos(0, 1, 1);

    helper.setBlock(
      itemTermPos,
      ModBlocks.getTransferNode(
        TransferType.ITEM,
        TransferNodeRole.TERMINAL,
        MachineTier.SUPERIOR
      ).get()
    );
    helper.setBlock(
      energyTermPos,
      ModBlocks.getTransferNode(
        TransferType.ENERGY,
        TransferNodeRole.TERMINAL,
        MachineTier.ENHANCED
      ).get()
    );
    helper.setBlock(
      fluidTermPos,
      ModBlocks.getTransferNode(
        TransferType.FLUID,
        TransferNodeRole.TERMINAL,
        MachineTier.ASCENDANT
      ).get()
    );

    var player = helper.makeMockPlayer(
      net.minecraft.world.level.GameType.SURVIVAL
    );

    TransferTerminalBlockEntity itemTerm = helper.getBlockEntity(itemTermPos);
    TransferTerminalBlockEntity energyTerm = helper.getBlockEntity(
      energyTermPos
    );
    TransferTerminalBlockEntity fluidTerm = helper.getBlockEntity(fluidTermPos);

    TransferTerminalMenu itemMenu = new TransferTerminalMenu(
      1,
      player.getInventory(),
      itemTerm
    );
    helper.assertTrue(
      itemMenu.getPageCount() == 3 &&
        itemMenu.getPageSlots() == 48 &&
        itemMenu.getActiveSlotsOnCurrentPage() == 48,
      "Superior item terminal (128 slots) must expose 3 pages of 48 slots"
    );

    // Page 0 -> Page 2 (page #3 has 128 - 96 = 32 active slots)
    helper.assertTrue(
      itemMenu.clickMenuButton(player, TransferTerminalMenu.BUTTON_NEXT_PAGE) &&
        itemMenu.clickMenuButton(player, TransferTerminalMenu.BUTTON_NEXT_PAGE) &&
        itemMenu.getCurrentPage() == 2 &&
        itemMenu.getActiveSlotsOnCurrentPage() == 32 &&
        itemMenu.isSlotIndexActive(31) &&
        !itemMenu.isSlotIndexActive(32),
      "Page 3 of 128-slot terminal must expose exactly 32 active slots (indices 0..31)"
    );

    // Verify placing into slot index 31 on page 2 writes to global slot 127 (96 + 31)
    ItemStack diamond = new ItemStack(net.minecraft.world.item.Items.DIAMOND, 5);
    itemMenu.getSlot(31).set(diamond.copy());
    helper.assertTrue(
      itemTerm.getItemBuffer() != null &&
        itemTerm.getItemBuffer().getStackInSlot(127).getCount() == 5,
      "Page 3 local slot 31 must write into backing buffer slot 127"
    );

    // Mode switching buttons update BE & BlockState
    helper.assertTrue(
      itemMenu.clickMenuButton(player, TransferTerminalMenu.BUTTON_MODE_OUTPUT) &&
        itemTerm.getMode() == TransferTerminalMode.OUTPUT &&
        helper
          .getBlockState(itemTermPos)
          .getValue(TransferTerminalBlock.MODE) ==
          TransferTerminalMode.OUTPUT,
      "Menu OUTPUT button must update terminal mode and BlockState"
    );
    helper.assertTrue(
      itemMenu.clickMenuButton(player, TransferTerminalMenu.BUTTON_MODE_BLOCKED) &&
        itemTerm.getMode() == TransferTerminalMode.BLOCKED,
      "Menu BLOCKED button must update terminal mode to BLOCKED"
    );

    // Verify Energy & Fluid terminal menus mirror capacity, rate, and live buffer values
    var eCap = energyTerm.getEnergyCapability();
    helper.assertTrue(eCap != null, "Energy terminal must expose capability");
    eCap.receiveEnergy(12_345, false);
    TransferTerminalMenu energyMenu = new TransferTerminalMenu(
      2,
      player.getInventory(),
      energyTerm
    );
    helper.assertTrue(
      energyMenu.getEnergy() == 12_345L &&
        energyMenu.getCapacity() == 720_000L &&
        energyMenu.getTransferRate() == 128_000L,
      "Enhanced energy terminal menu must mirror 12,345 / 720,000 FE and 128k FE/t"
    );

    var fCap = fluidTerm.getFluidCapability();
    helper.assertTrue(fCap != null, "Fluid terminal must expose capability");
    fCap.fill(
      new net.neoforged.neoforge.fluids.FluidStack(
        net.minecraft.world.level.material.Fluids.WATER,
        4_500
      ),
      net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE
    );
    TransferTerminalMenu fluidMenu = new TransferTerminalMenu(
      3,
      player.getInventory(),
      fluidTerm
    );
    helper.assertTrue(
      fluidMenu.getFluidAmount() == 4_500 &&
        fluidMenu.getCapacity() == 64_000L &&
        fluidMenu.getTransferRate() == 16_000L,
      "Ascendant fluid terminal menu must mirror 4,500 / 64,000 mB and 16,000 mB/t"
    );

    helper.succeed();
  }

  @GameTest(template = TEMPLATE, timeoutTicks = 40)
  public static void transferRelayPhase6DataPreservationAndTags(
    GameTestHelper helper
  ) {
    ServerLevel level = helper.getLevel();
    var player = helper.makeMockPlayer(
      net.minecraft.world.level.GameType.SURVIVAL
    );

    // 1. Bare-hand harvest + pickaxe speedup tag verification across all 48 nodes
    BlockPos checkPos = new BlockPos(0, 1, 0);
    BlockPos absCheck = helper.absolutePos(checkPos);
    for (int fx = 0; fx <= 2; fx++) {
      for (int fz = 0; fz <= 1; fz++) {
        helper.setBlock(
          new BlockPos(fx, 0, fz),
          net.minecraft.world.level.block.Blocks.STONE
        );
      }
    }
    ModBlocks.allTransferNodes().forEach(holder -> {
      BlockState s = holder.get().defaultBlockState();
      helper.assertTrue(
        s.is(net.minecraft.tags.BlockTags.MINEABLE_WITH_PICKAXE) &&
          s.canHarvestBlock(level, absCheck, player),
        "All transfer nodes must be pickaxe-mineable yet harvestable bare-handed: " +
          holder.getId()
      );
    });

    // 2. Energy Terminal preserves mode & energy while clearing stale world links
    BlockPos ePos = new BlockPos(0, 1, 0);
    BlockPos relayPos = new BlockPos(1, 1, 0);
    helper.setBlock(
      ePos,
      ModBlocks.getTransferNode(
        TransferType.ENERGY,
        TransferNodeRole.TERMINAL,
        MachineTier.PRIMITIVE
      ).get()
    );
    helper.setBlock(
      relayPos,
      ModBlocks.getTransferNode(
        TransferType.ENERGY,
        TransferNodeRole.RELAY,
        MachineTier.PRIMITIVE
      ).get()
    );
    TransferTerminalBlockEntity eTerm = helper.getBlockEntity(ePos);
    TransferRelayBlockEntity eRelay = helper.getBlockEntity(relayPos);
    TransferLinkService.toggleNodeLink(eTerm, eRelay);
    eTerm.setMode(TransferTerminalMode.INPUT);
    eTerm.getEnergyCapability().receiveEnergy(12_345, false);
    eTerm.setMode(TransferTerminalMode.OUTPUT);

    BlockPos absE = helper.absolutePos(ePos);
    BlockState eStateBefore = level.getBlockState(absE);
    level.removeBlock(absE, false);
    var eDrops = net.minecraft.world.level.block.Block.getDrops(
      eStateBefore,
      level,
      absE,
      eTerm,
      player,
      ItemStack.EMPTY
    );
    helper.assertTrue(
      eDrops.size() == 1 && eRelay.getLinkedNodes().isEmpty(),
      "Breaking terminal bare-handed must yield 1 item and unlink neighbors"
    );

    // Re-place dropped terminal onto base floor (0, 0, 0) UP face
    BlockPos absFloor0 = helper.absolutePos(new BlockPos(0, 0, 0));
    eDrops.get(0).useOn(
      new net.minecraft.world.item.context.UseOnContext(
        level,
        player,
        net.minecraft.world.InteractionHand.MAIN_HAND,
        eDrops.get(0).copy(),
        new net.minecraft.world.phys.BlockHitResult(
          Vec3.atCenterOf(absFloor0).add(0, 0.5, 0),
          Direction.UP,
          absFloor0,
          false
        )
      )
    );
    TransferTerminalBlockEntity eRestored = helper.getBlockEntity(ePos);
    helper.assertTrue(
      eRestored.getMode() == TransferTerminalMode.OUTPUT &&
        helper
          .getBlockState(ePos)
          .getValue(TransferTerminalBlock.MODE) ==
          TransferTerminalMode.OUTPUT &&
        eRestored.getEnergyStoredLong() == 12_345L &&
        eRestored.getLinkedNodes().isEmpty(),
      "Re-placed energy terminal must keep OUTPUT mode and 12,345 FE with zero stale links"
    );

    // 3. Fluid & Item Terminals preserve fluid/item buffers (zero ground drops)
    BlockPos fPos = new BlockPos(0, 1, 1);
    BlockPos iPos = new BlockPos(1, 1, 1);
    helper.setBlock(
      fPos,
      ModBlocks.getTransferNode(
        TransferType.FLUID,
        TransferNodeRole.TERMINAL,
        MachineTier.PRIMITIVE
      ).get()
    );
    helper.setBlock(
      iPos,
      ModBlocks.getTransferNode(
        TransferType.ITEM,
        TransferNodeRole.TERMINAL,
        MachineTier.PRIMITIVE
      ).get()
    );
    TransferTerminalBlockEntity fTerm = helper.getBlockEntity(fPos);
    TransferTerminalBlockEntity iTerm = helper.getBlockEntity(iPos);
    fTerm
      .getFluidCapability()
      .fill(
        new net.neoforged.neoforge.fluids.FluidStack(
          net.minecraft.world.level.material.Fluids.WATER,
          3_500
        ),
        net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE
      );
    iTerm
      .getItemBuffer()
      .setStackInSlot(
        3,
        new ItemStack(net.minecraft.world.item.Items.DIAMOND, 7)
      );

    BlockPos absF = helper.absolutePos(fPos);
    BlockState fStateBefore = level.getBlockState(absF);
    level.removeBlock(absF, false);
    var fDrops = net.minecraft.world.level.block.Block.getDrops(
      fStateBefore,
      level,
      absF,
      fTerm,
      player,
      ItemStack.EMPTY
    );
    BlockPos absFloorF = helper.absolutePos(new BlockPos(0, 0, 1));
    fDrops.get(0).useOn(
      new net.minecraft.world.item.context.UseOnContext(
        level,
        player,
        net.minecraft.world.InteractionHand.MAIN_HAND,
        fDrops.get(0).copy(),
        new net.minecraft.world.phys.BlockHitResult(
          Vec3.atCenterOf(absFloorF).add(0, 0.5, 0),
          Direction.UP,
          absFloorF,
          false
        )
      )
    );
    TransferTerminalBlockEntity fRestored = helper.getBlockEntity(fPos);
    helper.assertTrue(
      fRestored.getFluidAmount() == 3_500 &&
        fRestored.getFluid().getFluid() ==
          net.minecraft.world.level.material.Fluids.WATER,
      "Re-placed fluid terminal must keep 3,500 mB Water"
    );

    BlockPos absI = helper.absolutePos(iPos);
    BlockState iStateBefore = level.getBlockState(absI);
    level.removeBlock(absI, false);
    var looseItems = level.getEntitiesOfClass(
      net.minecraft.world.entity.item.ItemEntity.class,
      new net.minecraft.world.phys.AABB(absI).inflate(2.0D)
    );
    helper.assertTrue(
      looseItems.isEmpty(),
      "Breaking item terminal must NOT scatter buffered items onto ground"
    );
    var iDrops = net.minecraft.world.level.block.Block.getDrops(
      iStateBefore,
      level,
      absI,
      iTerm,
      player,
      ItemStack.EMPTY
    );
    BlockPos absFloorI = helper.absolutePos(new BlockPos(1, 0, 1));
    iDrops.get(0).useOn(
      new net.minecraft.world.item.context.UseOnContext(
        level,
        player,
        net.minecraft.world.InteractionHand.MAIN_HAND,
        iDrops.get(0).copy(),
        new net.minecraft.world.phys.BlockHitResult(
          Vec3.atCenterOf(absFloorI).add(0, 0.5, 0),
          Direction.UP,
          absFloorI,
          false
        )
      )
    );
    TransferTerminalBlockEntity iRestored = helper.getBlockEntity(iPos);
    helper.assertTrue(
      iRestored.getItemBuffer() != null &&
        iRestored.getItemBuffer().getStackInSlot(3).is(net.minecraft.world.item.Items.DIAMOND) &&
        iRestored.getItemBuffer().getStackInSlot(3).getCount() == 7,
      "Re-placed item terminal must preserve 7 Diamonds in slot 3"
    );

    // 4. Forwarder preserves channel binding & re-registers in active peer table; Emitter clears targetFaces
    BlockPos fwdPos = new BlockPos(2, 1, 0);
    BlockPos emitPos = new BlockPos(2, 1, 1);
    helper.setBlock(
      fwdPos,
      ModBlocks.getTransferNode(
        TransferType.ENERGY,
        TransferNodeRole.FORWARDER,
        MachineTier.PRIMITIVE
      ).get()
    );
    helper.setBlock(
      emitPos,
      ModBlocks.getTransferNode(
        TransferType.ENERGY,
        TransferNodeRole.EMITTER,
        MachineTier.PRIMITIVE
      ).get()
    );
    TransferForwarderBlockEntity fwd = helper.getBlockEntity(fwdPos);
    TransferEmitterBlockEntity emitter = helper.getBlockEntity(emitPos);
    UUID owner = player.getUUID();
    String chName = "phase6_persist_" + System.nanoTime();
    try {
      TransferNetworkManager.createAndBindChannel(
        fwd,
        owner,
        TransferChannelScope.PUBLIC,
        chName
      );
      TransferLinkService.toggleEmitterTarget(
        emitter,
        helper.absolutePos(ePos),
        Direction.UP
      );

      BlockPos absFwd = helper.absolutePos(fwdPos);
      BlockState fwdStateBefore = level.getBlockState(absFwd);
      level.removeBlock(absFwd, false);
      helper.assertTrue(
        TransferNetworkManager.getLoadedChannelPeers(
          level.getServer(),
          null,
          fwd.getChannelKey()
        ).isEmpty(),
        "Broken forwarder must unregister from active peers"
      );
      var fwdDrops = net.minecraft.world.level.block.Block.getDrops(
        fwdStateBefore,
        level,
        absFwd,
        fwd,
        player,
        ItemStack.EMPTY
      );
      BlockPos absFloorFwd = helper.absolutePos(new BlockPos(2, 0, 0));
      fwdDrops.get(0).useOn(
        new net.minecraft.world.item.context.UseOnContext(
          level,
          player,
          net.minecraft.world.InteractionHand.MAIN_HAND,
          fwdDrops.get(0).copy(),
          new net.minecraft.world.phys.BlockHitResult(
            Vec3.atCenterOf(absFloorFwd).add(0, 0.5, 0),
            Direction.UP,
            absFloorFwd,
            false
          )
        )
      );
      TransferForwarderBlockEntity fwdRestored = helper.getBlockEntity(fwdPos);
      helper.assertTrue(
        fwdRestored.getChannelKey() != null &&
          fwdRestored.getChannelKey().name().equals(chName) &&
          TransferNetworkManager.getLoadedChannelPeers(
            level.getServer(),
            null,
            fwdRestored.getChannelKey()
          ).contains(
            net.minecraft.core.GlobalPos.of(level.dimension(), absFwd)
          ),
        "Re-placed forwarder must restore channelKey and rejoin active peers"
      );

      BlockPos absEmit = helper.absolutePos(emitPos);
      BlockState emitStateBefore = level.getBlockState(absEmit);
      level.removeBlock(absEmit, false);
      var emitDrops = net.minecraft.world.level.block.Block.getDrops(
        emitStateBefore,
        level,
        absEmit,
        emitter,
        player,
        ItemStack.EMPTY
      );
      BlockPos absFloorEmit = helper.absolutePos(new BlockPos(2, 0, 1));
      emitDrops.get(0).useOn(
        new net.minecraft.world.item.context.UseOnContext(
          level,
          player,
          net.minecraft.world.InteractionHand.MAIN_HAND,
          emitDrops.get(0).copy(),
          new net.minecraft.world.phys.BlockHitResult(
            Vec3.atCenterOf(absFloorEmit).add(0, 0.5, 0),
            Direction.UP,
            absFloorEmit,
            false
          )
        )
      );
      TransferEmitterBlockEntity emitRestored = helper.getBlockEntity(emitPos);
      helper.assertTrue(
        emitRestored.getTargetFaces().isEmpty() &&
          emitRestored.getLinkedNodes().isEmpty(),
        "Re-placed emitter must start with cleared targetFaces and linkedNodes"
      );

      // 5. Holding TransferLinker must suppress Terminal/Forwarder GUI and run onItemUseFirst directly
      ItemStack heldLinker = new ItemStack(ModItems.TRANSFER_LINKER.get());
      player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, heldLinker);
      var termHit = new net.minecraft.world.phys.BlockHitResult(
        Vec3.atCenterOf(absE),
        Direction.UP,
        absE,
        false
      );
      var fwdHit = new net.minecraft.world.phys.BlockHitResult(
        Vec3.atCenterOf(absFwd),
        Direction.UP,
        absFwd,
        false
      );
      helper.assertTrue(
        level.getBlockState(absE).useItemOn(
          heldLinker,
          level,
          player,
          net.minecraft.world.InteractionHand.MAIN_HAND,
          termHit
        ) ==
          net.minecraft.world.ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION &&
          level.getBlockState(absFwd).useItemOn(
            heldLinker,
            level,
            player,
            net.minecraft.world.InteractionHand.MAIN_HAND,
            fwdHit
          ) ==
          net.minecraft.world.ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION,
        "Terminal & Forwarder must skip GUI opening when player holds TransferLinker"
      );
      var firstSelect = heldLinker.onItemUseFirst(
        new net.minecraft.world.item.context.UseOnContext(
          level,
          player,
          net.minecraft.world.InteractionHand.MAIN_HAND,
          heldLinker,
          termHit
        )
      );
      var secondLink = heldLinker.onItemUseFirst(
        new net.minecraft.world.item.context.UseOnContext(
          level,
          player,
          net.minecraft.world.InteractionHand.MAIN_HAND,
          heldLinker,
          fwdHit
        )
      );
      helper.assertTrue(
        firstSelect.consumesAction() &&
          secondLink.consumesAction() &&
          eRestored.isLinkedTo(absFwd),
        "onItemUseFirst with TransferLinker must select Terminal and bind it to Forwarder cleanly"
      );
      player.setItemInHand(
        net.minecraft.world.InteractionHand.MAIN_HAND,
        ItemStack.EMPTY
      );
    } finally {
      TransferNetworkManager.deleteChannel(
        level.getServer(),
        owner,
        TransferType.ENERGY,
        TransferChannelScope.PUBLIC,
        chName
      );
    }

    helper.succeed();
  }

  @GameTest(template = TEMPLATE, timeoutTicks = 40)
  public static void transferRelayFloatingStrutsAllSixDirections(
    GameTestHelper helper
  ) {
    ServerLevel level = helper.getLevel();
    BlockPos center = new BlockPos(1, 2, 1);
    BlockPos absCenter = helper.absolutePos(center);

    // Clear 6 neighbor positions first
    for (Direction dir : Direction.values()) {
      level.removeBlock(absCenter.relative(dir), false);
    }

    var relayBlock = ModBlocks.getTransferNode(
      TransferType.ENERGY,
      TransferNodeRole.RELAY,
      MachineTier.PRIMITIVE
    ).get();
    var emitterBlock = ModBlocks.getTransferNode(
      TransferType.FLUID,
      TransferNodeRole.EMITTER,
      MachineTier.ENHANCED
    ).get();

    // 1. Floating in air: all 6 struts false and core VoxelShape elevated above y=0
    helper.setBlock(center, relayBlock.defaultBlockState());
    BlockState airRelay = level.getBlockState(absCenter);
    for (Direction dir : Direction.values()) {
      helper.assertTrue(
        !airRelay.getValue(
          aestastel.coraconic.common.block.transfer.AbstractFloatingTransferNodeBlock.STRUT_PROPERTIES.get(
            dir
          )
        ),
        "Floating relay in air must have no strut on " + dir
      );
    }
    var floatingShape = airRelay.getShape(level, absCenter);
    helper.assertTrue(
      floatingShape.min(Direction.Axis.Y) > 0.1D &&
        floatingShape.max(Direction.Axis.Y) < 0.9D,
      "Floating relay without struts must have suspended VoxelShape"
    );

    // 2. Non-full blocks (slab / pane) must NOT spawn struts
    helper.setBlock(
      center.relative(Direction.NORTH),
      net.minecraft.world.level.block.Blocks.OAK_SLAB.defaultBlockState()
    );
    helper.setBlock(
      center.relative(Direction.EAST),
      net.minecraft.world.level.block.Blocks.GLASS_PANE.defaultBlockState()
    );
    BlockState nearPartial = level.getBlockState(absCenter);
    helper.assertTrue(
      !nearPartial.getValue(
        aestastel.coraconic.common.block.transfer.AbstractFloatingTransferNodeBlock.NORTH
      ) &&
        !nearPartial.getValue(
          aestastel.coraconic.common.block.transfer.AbstractFloatingTransferNodeBlock.EAST
        ),
      "Non-full neighbors must NOT trigger relay struts"
    );

    // 3. Full collision blocks (including Glass) on all 6 faces spawn all 6 struts
    for (Direction dir : Direction.values()) {
      helper.setBlock(
        center.relative(dir),
        dir == Direction.UP
          ? net.minecraft.world.level.block.Blocks.GLASS.defaultBlockState()
          : net.minecraft.world.level.block.Blocks.STONE.defaultBlockState()
      );
    }
    BlockState allSix = level.getBlockState(absCenter);
    for (Direction dir : Direction.values()) {
      helper.assertTrue(
        allSix.getValue(
          aestastel.coraconic.common.block.transfer.AbstractFloatingTransferNodeBlock.STRUT_PROPERTIES.get(
            dir
          )
        ),
        "Full neighbor must trigger strut on " + dir
      );
    }
    var fullShape = allSix.getShape(level, absCenter);
    helper.assertTrue(
      fullShape.min(Direction.Axis.Y) == 0.0D &&
        fullShape.max(Direction.Axis.Y) == 1.0D &&
        fullShape.min(Direction.Axis.X) == 0.0D &&
        fullShape.max(Direction.Axis.X) == 1.0D &&
        fullShape.min(Direction.Axis.Z) == 0.0D &&
        fullShape.max(Direction.Axis.Z) == 1.0D,
      "All-6 strut relay must expand VoxelShape to touch all 6 full neighbors"
    );

    // 4. Breaking UP and WEST removes only UP and WEST struts
    level.removeBlock(absCenter.relative(Direction.UP), false);
    level.removeBlock(absCenter.relative(Direction.WEST), false);
    BlockState fourLeft = level.getBlockState(absCenter);
    helper.assertTrue(
      !fourLeft.getValue(
        aestastel.coraconic.common.block.transfer.AbstractFloatingTransferNodeBlock.UP
      ) &&
        !fourLeft.getValue(
          aestastel.coraconic.common.block.transfer.AbstractFloatingTransferNodeBlock.WEST
        ) &&
        fourLeft.getValue(
          aestastel.coraconic.common.block.transfer.AbstractFloatingTransferNodeBlock.DOWN
        ) &&
        fourLeft.getValue(
          aestastel.coraconic.common.block.transfer.AbstractFloatingTransferNodeBlock.NORTH
        ),
      "Breaking neighbors must retract only the retracted struts"
    );

    // 5. Emitter inherits identical dynamic 6-way strut placement & neighbor updates
    level.removeBlock(absCenter, false);
    for (Direction dir : Direction.values()) {
      level.removeBlock(absCenter.relative(dir), false);
    }
    helper.setBlock(
      center.relative(Direction.DOWN),
      net.minecraft.world.level.block.Blocks.STONE.defaultBlockState()
    );
    helper.setBlock(
      center.relative(Direction.SOUTH),
      net.minecraft.world.level.block.Blocks.IRON_BLOCK.defaultBlockState()
    );
    var ctx = new net.minecraft.world.item.context.BlockPlaceContext(
      level,
      helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL),
      net.minecraft.world.InteractionHand.MAIN_HAND,
      new ItemStack(emitterBlock),
      new net.minecraft.world.phys.BlockHitResult(
        Vec3.atCenterOf(absCenter),
        Direction.UP,
        absCenter.below(),
        false
      )
    );
    BlockState placedEmitter = emitterBlock.getStateForPlacement(ctx);
    helper.setBlock(center, placedEmitter);
    BlockState emitterState = level.getBlockState(absCenter);
    helper.assertTrue(
      emitterState.getValue(
        aestastel.coraconic.common.block.transfer.AbstractFloatingTransferNodeBlock.DOWN
      ) &&
        emitterState.getValue(
          aestastel.coraconic.common.block.transfer.AbstractFloatingTransferNodeBlock.SOUTH
        ) &&
        !emitterState.getValue(
          aestastel.coraconic.common.block.transfer.AbstractFloatingTransferNodeBlock.UP
        ),
      "Placed emitter must dynamically sprout DOWN and SOUTH struts only"
    );

    helper.succeed();
  }

  @GameTest(template = TEMPLATE, timeoutTicks = 40)
  public static void itemStorageUnitSuperiorExceeds256SlotsAndUpgrades(
    GameTestHelper helper
  ) {
    ServerLevel level = helper.getLevel();
    var player = helper.makeMockPlayer(
      net.minecraft.world.level.GameType.SURVIVAL
    );

    BlockPos floorPos = new BlockPos(0, 0, 0);
    BlockPos unitPos = new BlockPos(0, 1, 0);
    helper.setBlock(floorPos, net.minecraft.world.level.block.Blocks.STONE);
    helper.setBlock(unitPos, ModBlocks.ITEM_STORAGE_UNIT_SUPERIOR.get());

    ModBlockEntity unit = helper.getBlockEntity(unitPos);
    unit.setItem(0, new ItemStack(net.minecraft.world.item.Items.IRON_INGOT, 12));
    unit.setItem(255, new ItemStack(net.minecraft.world.item.Items.GOLD_INGOT, 8));
    unit.setItem(359, new ItemStack(net.minecraft.world.item.Items.DIAMOND, 16));
    unit.setItem(485, new ItemStack(net.minecraft.world.item.Items.EMERALD, 4));

    // 1. Pick-block / Jade getCloneItemStack must NOT crash when slot >= 256 is populated
    BlockPos absUnit = helper.absolutePos(unitPos);
    ItemStack picked = level
      .getBlockState(absUnit)
      .getCloneItemStack(
        new net.minecraft.world.phys.BlockHitResult(
          Vec3.atCenterOf(absUnit),
          Direction.NORTH,
          absUnit,
          false
        ),
        level,
        absUnit,
        player
      );
    helper.assertTrue(
      picked.has(DataComponents.BLOCK_ENTITY_DATA) &&
        !picked.has(DataComponents.CONTAINER) &&
        picked.isBarVisible(),
      "Picked 486-slot Superior item unit must use BLOCK_ENTITY_DATA and show occupied bar"
    );

    // 2. Survival loot table drop & re-placement must preserve slots past 256 cleanly
    BlockState beforeState = level.getBlockState(absUnit);
    level.removeBlock(absUnit, false);
    var drops = net.minecraft.world.level.block.Block.getDrops(
      beforeState,
      level,
      absUnit,
      unit,
      player,
      ItemStack.EMPTY
    );
    helper.assertTrue(
      drops.size() == 1 && drops.get(0).has(DataComponents.BLOCK_ENTITY_DATA),
      "Survival drop of Superior item unit must carry BLOCK_ENTITY_DATA"
    );
    BlockPos absFloor = helper.absolutePos(floorPos);
    drops.get(0).useOn(
      new net.minecraft.world.item.context.UseOnContext(
        level,
        player,
        net.minecraft.world.InteractionHand.MAIN_HAND,
        drops.get(0).copy(),
        new net.minecraft.world.phys.BlockHitResult(
          Vec3.atCenterOf(absFloor).add(0, 0.5, 0),
          Direction.UP,
          absFloor,
          false
        )
      )
    );
    ModBlockEntity restored = helper.getBlockEntity(unitPos);
    helper.assertTrue(
      restored.getContainerSize() == 486 &&
        restored.getItem(0).getCount() == 12 &&
        restored.getItem(255).getCount() == 8 &&
        restored.getItem(359).is(net.minecraft.world.item.Items.DIAMOND) &&
        restored.getItem(359).getCount() == 16 &&
        restored.getItem(485).is(net.minecraft.world.item.Items.EMERALD) &&
        restored.getItem(485).getCount() == 4,
      "Re-placed Superior item unit must restore slots 0, 255, 359, and 485"
    );

    // 3. Upgrade from Primitive (81 slots) NBT must NOT shrink Enhanced (162) capacity
    BlockPos primPos = new BlockPos(1, 1, 0);
    helper.setBlock(new BlockPos(1, 0, 0), net.minecraft.world.level.block.Blocks.STONE);
    helper.setBlock(primPos, ModBlocks.ITEM_STORAGE_UNIT_PRIMITIVE.get());
    ModBlockEntity primUnit = helper.getBlockEntity(primPos);
    primUnit.setItem(80, new ItemStack(net.minecraft.world.item.Items.REDSTONE, 32));
    ItemStack primPicked = level
      .getBlockState(helper.absolutePos(primPos))
      .getCloneItemStack(
        new net.minecraft.world.phys.BlockHitResult(
          Vec3.atCenterOf(helper.absolutePos(primPos)),
          Direction.NORTH,
          helper.absolutePos(primPos),
          false
        ),
        level,
        helper.absolutePos(primPos),
        player
      );
    ItemStack upgradedEnhanced = new ItemStack(
      ModBlocks.ITEM_STORAGE_UNIT_ENHANCED.get()
    );
    var oldData = primPicked.get(DataComponents.BLOCK_ENTITY_DATA);
    helper.assertTrue(oldData != null, "Primitive unit item must have BLOCK_ENTITY_DATA");
    var copiedTag = oldData.copyTag();
    net.minecraft.world.level.block.entity.BlockEntity.addEntityType(
      copiedTag,
      aestastel.coraconic.common.blockentity.ModBlockEntityType.ITEM_STORAGE_UNIT_ENHANCED_ENTITY.get()
    );
    upgradedEnhanced.set(
      DataComponents.BLOCK_ENTITY_DATA,
      net.minecraft.world.item.component.CustomData.of(copiedTag)
    );
    level.removeBlock(helper.absolutePos(primPos), false);
    BlockPos absFloor1 = helper.absolutePos(new BlockPos(1, 0, 0));
    upgradedEnhanced.useOn(
      new net.minecraft.world.item.context.UseOnContext(
        level,
        player,
        net.minecraft.world.InteractionHand.MAIN_HAND,
        upgradedEnhanced.copy(),
        new net.minecraft.world.phys.BlockHitResult(
          Vec3.atCenterOf(absFloor1).add(0, 0.5, 0),
          Direction.UP,
          absFloor1,
          false
        )
      )
    );
    ModBlockEntity upgradedBe = helper.getBlockEntity(primPos);
    helper.assertTrue(
      upgradedBe.getContainerSize() == 162 &&
        upgradedBe.getItemHandler().getSlots() == 162 &&
        upgradedBe.getItem(80).is(net.minecraft.world.item.Items.REDSTONE) &&
        upgradedBe.getItem(80).getCount() == 32,
      "Upgraded Enhanced unit must retain 162-slot capacity and keep slot 80 item"
    );

    // 4. Legacy DataComponents.CONTAINER item still loads & renders occupied bar cleanly
    ItemStack legacyItem = new ItemStack(ModBlocks.ITEM_STORAGE_UNIT_PRIMITIVE.get());
    legacyItem.set(
      DataComponents.CONTAINER,
      net.minecraft.world.item.component.ItemContainerContents.fromItems(
        java.util.List.of(new ItemStack(net.minecraft.world.item.Items.COAL, 10))
      )
    );
    helper.assertTrue(
      legacyItem.isBarVisible(),
      "Legacy CONTAINER item must still show occupied slot bar"
    );
    level.removeBlock(helper.absolutePos(primPos), false);
    legacyItem.useOn(
      new net.minecraft.world.item.context.UseOnContext(
        level,
        player,
        net.minecraft.world.InteractionHand.MAIN_HAND,
        legacyItem.copy(),
        new net.minecraft.world.phys.BlockHitResult(
          Vec3.atCenterOf(absFloor1).add(0, 0.5, 0),
          Direction.UP,
          absFloor1,
          false
        )
      )
    );
    ModBlockEntity legacyRestored = helper.getBlockEntity(primPos);
    helper.assertTrue(
      legacyRestored.getItem(0).is(net.minecraft.world.item.Items.COAL) &&
        legacyRestored.getItem(0).getCount() == 10,
      "Legacy CONTAINER item must still restore contents on place"
    );

    helper.succeed();
  }

  @GameTest(templateNamespace = TEMPLATE_NAMESPACE, template = TEMPLATE)
  public void dragonBasicToolStatsAndMiningTiers(GameTestHelper helper) {
    ItemStack coraSword = new ItemStack(ModItems.CORACONIC_SWORD.get());
    ItemStack coraPick = new ItemStack(ModItems.CORACONIC_PICKAXE.get());
    ItemStack aviSword = new ItemStack(ModItems.AVIRACONIC_SWORD.get());
    ItemStack aviPick = new ItemStack(ModItems.AVIRACONIC_PICKAXE.get());

    helper.assertTrue(
      coraSword.getMaxDamage() == 48 &&
        coraPick.getMaxDamage() == 48 &&
        aviSword.getMaxDamage() == 96 &&
        aviPick.getMaxDamage() == 96,
      "Coraconic/Aviraconic basic tools must have 48/96 durability"
    );
    helper.assertTrue(
      coraSword.getEnchantmentValue() == 24 &&
        aviSword.getEnchantmentValue() == 256,
      "Coraconic/Aviraconic tools must retain high enchantability (24/256)"
    );
    helper.assertTrue(
      coraSword.getItem().isValidRepairItem(
        coraSword,
        new ItemStack(ModItems.CORACONIC_ELEMENT.get())
      ) &&
        !coraSword.getItem().isValidRepairItem(
          coraSword,
          new ItemStack(ModItems.CORACONIC_METAL_INGOT.get())
        ) &&
        aviSword.getItem().isValidRepairItem(
          aviSword,
          new ItemStack(ModItems.AVIRACONIC_ELEMENT.get())
        ) &&
        !aviSword.getItem().isValidRepairItem(
          aviSword,
          new ItemStack(ModItems.AVIRACONIC_METAL_INGOT.get())
        ),
      "Dragon tools must repair with corresponding elements instead of metal ingots"
    );

    // Mining speed and incorrect-tier drops: wood-level for Coraconic, stone-level for Aviraconic
    net.minecraft.world.level.block.state.BlockState stoneState =
      net.minecraft.world.level.block.Blocks.STONE.defaultBlockState();
    net.minecraft.world.level.block.state.BlockState ironOreState =
      net.minecraft.world.level.block.Blocks.IRON_ORE.defaultBlockState();
    net.minecraft.world.level.block.state.BlockState diamondOreState =
      net.minecraft.world.level.block.Blocks.DIAMOND_ORE.defaultBlockState();

    helper.assertTrue(
      Math.abs(coraPick.getDestroySpeed(stoneState) - 1.8F) < 0.01F &&
        Math.abs(aviPick.getDestroySpeed(stoneState) - 3.0F) < 0.01F,
      "Coraconic/Aviraconic pickaxes must have 1.8F/3.0F mining speed"
    );
    helper.assertTrue(
      coraPick.isCorrectToolForDrops(stoneState) &&
        !coraPick.isCorrectToolForDrops(ironOreState),
      "Coraconic pickaxe must be wooden mining tier (stone ok, iron ore blocked)"
    );
    helper.assertTrue(
      aviPick.isCorrectToolForDrops(ironOreState) &&
        !aviPick.isCorrectToolForDrops(diamondOreState),
      "Aviraconic pickaxe must be stone mining tier (iron ore ok, diamond ore blocked)"
    );

    helper.succeed();
  }

  @GameTest(
    templateNamespace = TEMPLATE_NAMESPACE,
    template = TEMPLATE,
    timeoutTicks = 40
  )
  public void activeMinerPhase1MultiblockAndPorts(GameTestHelper helper) {
    ServerLevel level = helper.getLevel();
    BlockPos masterRel = new BlockPos(3, 2, 1);
    BlockPos absMaster = helper.absolutePos(masterRel);
    Direction facing = Direction.NORTH;

    // 1. 空间受阻时阻止放置（先铺实心底面以便右键 UP 时落点精确在 absMaster）
    level.setBlock(absMaster.below(), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 3);
    BlockPos obstaclePos = aestastel.coraconic.common.mining.active.ActiveMinerStructure
      .toWorldPos(absMaster, facing, 1, 1, 2);
    level.setBlock(obstaclePos, net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 3);
    Player placer = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
    placer.setYRot(0.0F); // facing SOUTH -> opposite = NORTH
    ItemStack minerStack = new ItemStack(ModBlocks.ACTIVE_MINER.get());
    var blockedCtx = new net.minecraft.world.item.context.BlockPlaceContext(
      level,
      placer,
      net.minecraft.world.InteractionHand.MAIN_HAND,
      minerStack,
      new net.minecraft.world.phys.BlockHitResult(
        Vec3.atCenterOf(absMaster),
        Direction.UP,
        absMaster.below(),
        false
      )
    );
    helper.assertTrue(
      ModBlocks.ACTIVE_MINER.get().getStateForPlacement(blockedCtx) == null,
      "Active Miner placement must be blocked when 3x2x3 volume is obstructed"
    );

    // 2. 清空障碍并正常放置，校验 1 主核 + 17 占位格生成
    level.removeBlock(obstaclePos, false);
    BlockState placedState = ModBlocks.ACTIVE_MINER.get().getStateForPlacement(blockedCtx);
    helper.assertTrue(
      placedState != null &&
        placedState.getValue(
          aestastel.coraconic.common.block.mining.ActiveMinerBlock.FACING
        ) == facing,
      "Active Miner placement must succeed facing NORTH when 3x2x3 volume is clear"
    );
    level.setBlock(absMaster, placedState, 3);
    ModBlocks.ACTIVE_MINER.get().setPlacedBy(level, absMaster, placedState, placer, minerStack);

    int partCount = 0;
    for (
      BlockPos p : aestastel.coraconic.common.mining.active.ActiveMinerStructure
        .allPositions(absMaster, facing)
    ) {
      if (p.equals(absMaster)) {
        helper.assertTrue(
          level.getBlockState(p).is(ModBlocks.ACTIVE_MINER.get()),
          "Master position must hold active_miner"
        );
      } else {
        partCount++;
        helper.assertTrue(
          level.getBlockState(p).is(ModBlocks.ACTIVE_MINER_PART.get()),
          "Part position " + p + " must hold active_miner_part"
        );
      }
    }
    helper.assertTrue(partCount == 17, "Must create exactly 17 boundary parts");

    // 3. 全 18 格交互转发 + 3x2x3 包围盒距离校验
    BlockPos backItemPort = aestastel.coraconic.common.mining.active.ActiveMinerStructure
      .toWorldPos(absMaster, facing, 0, 0, 2);
    placer.setPos(
      backItemPort.getX() + 0.5D,
      backItemPort.getY(),
      backItemPort.getZ() + 7.5D
    );
    var farReachOk = ((aestastel.coraconic.common.block.mining.ActiveMinerBlock) ModBlocks.ACTIVE_MINER.get())
      .interactWithMaster(level, absMaster, placer);
    helper.assertTrue(
      farReachOk.consumesAction(),
      "Player within 8 blocks of back port of 3x2x3 AABB must pass multiblock reach check"
    );
    placer.setPos(
      backItemPort.getX() + 0.5D,
      backItemPort.getY(),
      backItemPort.getZ() + 10.5D
    );
    var tooFar = ((aestastel.coraconic.common.block.mining.ActiveMinerBlock) ModBlocks.ACTIVE_MINER.get())
      .interactWithMaster(level, absMaster, placer);
    helper.assertTrue(
      tooFar == net.minecraft.world.InteractionResult.PASS,
      "Player beyond 8 blocks from 3x2x3 AABB must fail reach check"
    );

    // 4. 分部位能力代理隔离（主核/GENERIC 返回 null，ENERGY_PORT/ITEM_PORT 仅外露面返回有效能力）
    helper.assertTrue(
      level.getCapability(Capabilities.EnergyStorage.BLOCK, absMaster, Direction.NORTH) == null &&
        level.getCapability(Capabilities.ItemHandler.BLOCK, absMaster, Direction.NORTH) == null,
      "Master block must not expose side capabilities directly"
    );

    BlockPos genericPos = aestastel.coraconic.common.mining.active.ActiveMinerStructure
      .toWorldPos(absMaster, facing, 1, 1, 2);
    helper.assertTrue(
      level.getCapability(Capabilities.EnergyStorage.BLOCK, genericPos, Direction.SOUTH) == null &&
        level.getCapability(Capabilities.ItemHandler.BLOCK, genericPos, Direction.SOUTH) == null,
      "GENERIC frame part must expose null capabilities"
    );

    BlockPos leftEnergyPort = aestastel.coraconic.common.mining.active.ActiveMinerStructure
      .toWorldPos(absMaster, facing, -1, 0, 1);
    Direction leftOuterSide = facing.getCounterClockWise();
    Direction leftInnerSide = facing.getClockWise();
    var energyCap = level.getCapability(Capabilities.EnergyStorage.BLOCK, leftEnergyPort, leftOuterSide);
    helper.assertTrue(
      energyCap != null &&
        energyCap.canReceive() &&
        !energyCap.canExtract() &&
        level.getCapability(Capabilities.EnergyStorage.BLOCK, leftEnergyPort, leftInnerSide) == null &&
        level.getCapability(Capabilities.ItemHandler.BLOCK, leftEnergyPort, leftOuterSide) == null,
      "ENERGY_PORT exterior face must expose receive-only energy and reject interior/item access"
    );
    energyCap.receiveEnergy(12_345, false);

    var itemCap = level.getCapability(Capabilities.ItemHandler.BLOCK, backItemPort, facing.getOpposite());
    helper.assertTrue(
      itemCap != null &&
        level.getCapability(Capabilities.ItemHandler.BLOCK, backItemPort, facing) == null &&
        level.getCapability(Capabilities.EnergyStorage.BLOCK, backItemPort, facing.getOpposite()) == null,
      "ITEM_PORT exterior face must expose item handler and reject interior/energy access"
    );
    var minerBe = helper.getBlockEntity(masterRel);
    helper.assertTrue(
      itemCap.getSlots() ==
        aestastel.coraconic.common.blockentity.mining.ActiveMinerBlockEntity.OUTPUT_SLOT_COUNT &&
        itemCap.insertItem(0, new ItemStack(Items.COBBLESTONE, 4), false).getCount() == 4 &&
        itemCap.insertItem(27, new ItemStack(Items.COBBLESTONE, 4), false).getCount() == 4 &&
        !itemCap.isItemValid(27, new ItemStack(Items.COBBLESTONE, 1)) &&
        minerBe instanceof aestastel.coraconic.common.blockentity.mining.ActiveMinerBlockEntity miner &&
        !miner.canPlaceItem(27, new ItemStack(Items.COBBLESTONE, 1)) &&
        itemCap.extractItem(27, 1, false).isEmpty(),
      "ITEM_PORT and Container must reject inserting into replacement/output slots and only expose output extraction"
    );

    // 5. 破坏任意占位格联动拆除全部 18 格
    level.destroyBlock(genericPos, false);
    for (
      BlockPos p : aestastel.coraconic.common.mining.active.ActiveMinerStructure
        .allPositions(absMaster, facing)
    ) {
      helper.assertTrue(
        level.getBlockState(p).isAir(),
        "All 18 blocks of Active Miner must be cleared when a part is destroyed: " + p
      );
    }

    helper.succeed();
  }

  @GameTest(
    templateNamespace = TEMPLATE_NAMESPACE,
    template = TEMPLATE,
    timeoutTicks = 120
  )
  public void activeMinerPhase2FilterScanAndMining(GameTestHelper helper) {
    ServerLevel level = helper.getLevel();
    BlockPos masterRel = new BlockPos(3, 2, 1);
    BlockPos absMaster = helper.absolutePos(masterRel);
    Direction facing = Direction.NORTH;

    BlockState masterState = ModBlocks.ACTIVE_MINER.get()
      .defaultBlockState()
      .setValue(aestastel.coraconic.common.block.mining.ActiveMinerBlock.FACING, facing);
    level.setBlock(absMaster, masterState, 3);
    aestastel.coraconic.common.block.mining.ActiveMinerBlock.placeParts(level, absMaster, facing);

    aestastel.coraconic.common.blockentity.mining.ActiveMinerBlockEntity miner =
      helper.getBlockEntity(masterRel);
    miner.setEnergyStored(100_000L);
    miner.setAutoEject(false);
    miner.setParticlesEnabled(false);

    // 将扫描区限制在测试空腔内
    BlockPos scanCenter = miner.getScanCenter();
    miner.setBounds(2, scanCenter.getY(), scanCenter.getY() + 2);

    BlockPos ironOrePos = scanCenter.offset(0, 2, 1);
    BlockPos stonePos = scanCenter.offset(1, 2, 1);
    BlockPos bedrockPos = scanCenter.offset(-1, 2, 1);
    BlockPos chestPos = scanCenter.offset(2, 2, 1);
    level.setBlock(ironOrePos, net.minecraft.world.level.block.Blocks.IRON_ORE.defaultBlockState(), 3);
    level.setBlock(stonePos, net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 3);
    level.setBlock(bedrockPos, net.minecraft.world.level.block.Blocks.BEDROCK.defaultBlockState(), 3);
    level.setBlock(chestPos, net.minecraft.world.level.block.Blocks.CHEST.defaultBlockState(), 3);
    miner.rescan();

    // 阶段 1：默认 #c:ores 白名单只挖铁矿，跳过石头/基岩/带 BE 容器
    helper.runAfterDelay(25, () -> {
      helper.assertTrue(
        level.getBlockState(ironOrePos).isAir() &&
          level.getBlockState(stonePos).is(net.minecraft.world.level.block.Blocks.STONE) &&
          level.getBlockState(bedrockPos).is(net.minecraft.world.level.block.Blocks.BEDROCK) &&
          level.getBlockState(chestPos).is(net.minecraft.world.level.block.Blocks.CHEST),
        "Active Miner must mine #c:ores iron_ore while preserving stone, bedrock, and chests"
      );
      boolean hasRawIron = java.util.stream.IntStream.range(0, 27)
        .anyMatch(s -> miner.getItem(s).is(Items.RAW_IRON));
      helper.assertTrue(
        hasRawIron && miner.getEnergyStoredLong() == 99_000L,
        "Standard mining must yield raw_iron and consume 1,000 FE"
      );

      // 阶段 2：精准采集 + 原位替换块（消耗 4,200 FE，产出钻石矿石方块并替换为圆石）
      miner.setSilkTouch(true);
      miner.setReplaceBlocks(true);
      miner.setItem(
        aestastel.coraconic.common.blockentity.mining.ActiveMinerBlockEntity.REPLACE_SLOT_START,
        new ItemStack(Items.COBBLESTONE, 4)
      );
      level.setBlock(
        ironOrePos,
        net.minecraft.world.level.block.Blocks.DIAMOND_ORE.defaultBlockState(),
        3
      );
      miner.rescan();

      helper.runAfterDelay(25, () -> {
        boolean hasDiamondOre = java.util.stream.IntStream.range(0, 27)
          .anyMatch(s -> miner.getItem(s).is(Items.DIAMOND_ORE));
        helper.assertTrue(
          level.getBlockState(ironOrePos).is(net.minecraft.world.level.block.Blocks.COBBLESTONE) &&
            hasDiamondOre &&
            miner.getItem(aestastel.coraconic.common.blockentity.mining.ActiveMinerBlockEntity.REPLACE_SLOT_START).getCount() == 3 &&
            miner.getEnergyStoredLong() == 94_800L,
          "Silk touch + replace must drop diamond_ore, place cobblestone, and consume 4,200 FE"
        );

        // 阶段 3：输出槽全满时进入 STALLED_OUTPUT，不得破坏方块或吞物
        for (int s = 0; s < 27; s++) {
          miner.setItem(s, new ItemStack(Items.DIRT, 64));
        }
        level.setBlock(
          ironOrePos,
          net.minecraft.world.level.block.Blocks.COAL_ORE.defaultBlockState(),
          3
        );
        miner.rescan();

        helper.runAfterDelay(25, () -> {
          helper.assertTrue(
            level.getBlockState(ironOrePos).is(net.minecraft.world.level.block.Blocks.COAL_ORE) &&
              miner.getMinerState() ==
                aestastel.coraconic.common.mining.active.ActiveMinerState.STALLED_OUTPUT &&
              miner.getQueuedTargetCount() == 1,
            "Full output buffer must stall with STALLED_OUTPUT without breaking coal_ore"
          );
          helper.succeed();
        });
      });
    });
  }

  @GameTest(
    templateNamespace = TEMPLATE_NAMESPACE,
    template = TEMPLATE,
    timeoutTicks = 80
  )
  public void activeMinerPhase3MenuUpgradesNbtAndPayloads(
    GameTestHelper helper
  ) {
    ServerLevel level = helper.getLevel();
    BlockPos masterRel = new BlockPos(3, 2, 1);
    BlockPos absMaster = helper.absolutePos(masterRel);
    Direction facing = Direction.NORTH;

    BlockState masterState = ModBlocks.ACTIVE_MINER.get()
      .defaultBlockState()
      .setValue(aestastel.coraconic.common.block.mining.ActiveMinerBlock.FACING, facing);
    level.setBlock(absMaster, masterState, 3);
    aestastel.coraconic.common.block.mining.ActiveMinerBlock.placeParts(level, absMaster, facing);

    aestastel.coraconic.common.blockentity.mining.ActiveMinerBlockEntity miner =
      helper.getBlockEntity(masterRel);
    Player player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
    player.setPos(absMaster.getX() + 0.5D, absMaster.getY() + 1.0D, absMaster.getZ() + 2.5D);

    // 1. 菜单创建、69 槽位布局与多方块可达范围
    var menu = (aestastel.coraconic.common.menu.ActiveMinerMenu) miner.createMenu(
      1,
      player.getInventory(),
      player
    );
    helper.assertTrue(
      menu.slots.size() == 69 && menu.stillValid(player),
      "ActiveMinerMenu must expose 69 slots (31 machine + 36 player + 2 upgrade popup) and validate multiblock reach"
    );

    // 2. 四类升级插件倍率生效与界面按钮取出
    miner.getUpgradeHolder().tryInstall(MachineUpgradeType.ENERGY_STORAGE, 8);
    miner.getUpgradeHolder().tryInstall(MachineUpgradeType.SPEED, 8);
    miner.getUpgradeHolder().tryInstall(MachineUpgradeType.ENERGY_CONSUMPTION, 8);
    miner.getUpgradeHolder().tryInstall(MachineUpgradeType.BATCH, 8);
    miner.setEnergyStored(miner.getCapacity());

    long scaledCapacity = miner.getCapacity();
    long reducedCost = miner.effectiveBlockEnergy(false);
    int fastTicks = MachineUpgradeTable.effectiveProcessTime(
      aestastel.coraconic.common.blockentity.mining.ActiveMinerBlockEntity.BASE_TICKS_PER_BLOCK,
      8
    );
    helper.assertTrue(
      scaledCapacity >
        aestastel.coraconic.common.blockentity.mining.ActiveMinerBlockEntity.BASE_ENERGY_CAPACITY &&
        reducedCost <
          aestastel.coraconic.common.blockentity.mining.ActiveMinerBlockEntity.BASE_ENERGY_PER_BLOCK &&
        fastTicks == 1,
      "Upgrades must scale ActiveMiner energy capacity, reduce block cost, and accelerate mining time"
    );

    menu.clickMenuButton(player, menu.extractUpgradeButtonId(MachineUpgradeType.SPEED));
    helper.assertTrue(
      miner.getUpgradeCount(MachineUpgradeType.SPEED) == 7,
      "Clicking upgrade extract button on ActiveMinerMenu must extract one SPEED upgrade"
    );

    // 3. C2S Payload 操作、幽灵方块过滤与 S2C 编解码往返
    BlockPos scanCenter = miner.getScanCenter();
    aestastel.coraconic.common.network.C2SActiveMinerConfigPayload.applyToBlockEntity(
      miner,
      aestastel.coraconic.common.network.C2SActiveMinerConfigPayload.bounds(
        menu.containerId,
        absMaster,
        4,
        scanCenter.getY(),
        scanCenter.getY() + 3
      )
    );
    aestastel.coraconic.common.network.C2SActiveMinerConfigPayload.applyToBlockEntity(
      miner,
      aestastel.coraconic.common.network.C2SActiveMinerConfigPayload.toggleBool(
        menu.containerId,
        absMaster,
        aestastel.coraconic.common.network.C2SActiveMinerConfigPayload.Action.SET_SILK_TOUCH,
        true
      )
    );
    aestastel.coraconic.common.network.C2SActiveMinerConfigPayload.applyToBlockEntity(
      miner,
      aestastel.coraconic.common.network.C2SActiveMinerConfigPayload.toggleBool(
        menu.containerId,
        absMaster,
        aestastel.coraconic.common.network.C2SActiveMinerConfigPayload.Action.SET_PARTICLES,
        false
      )
    );

    var ghostRule = aestastel.coraconic.common.mining.active.MinerFilterEntry.fromGhostStack(
      new ItemStack(Items.DEEPSLATE)
    );
    helper.assertTrue(ghostRule != null, "BlockItem must yield valid MinerFilterEntry from ghost stack");
    aestastel.coraconic.common.network.C2SActiveMinerFilterPayload.applyToBlockEntity(
      miner,
      aestastel.coraconic.common.network.C2SActiveMinerFilterPayload.add(
        menu.containerId,
        absMaster,
        ghostRule
      )
    );
    aestastel.coraconic.common.network.C2SActiveMinerFilterPayload.applyToBlockEntity(
      miner,
      aestastel.coraconic.common.network.C2SActiveMinerFilterPayload.setMode(
        menu.containerId,
        absMaster,
        aestastel.coraconic.common.mining.active.MinerFilterMode.BLACKLIST
      )
    );

    var snapshot = aestastel.coraconic.common.network.S2CActiveMinerSyncPayload.fromServer(
      menu.containerId,
      miner
    );
    var buf = new net.minecraft.network.RegistryFriendlyByteBuf(
      io.netty.buffer.Unpooled.buffer(),
      level.registryAccess()
    );
    aestastel.coraconic.common.network.S2CActiveMinerSyncPayload.writeToBuf(buf, snapshot);
    var decoded = aestastel.coraconic.common.network.S2CActiveMinerSyncPayload.readFromBuf(buf);
    helper.assertTrue(
      decoded.radius() == 4 &&
        decoded.silkTouch() &&
        !decoded.particles() &&
        decoded.filterMode() ==
          aestastel.coraconic.common.mining.active.MinerFilterMode.BLACKLIST &&
        decoded.filters().size() == 2 &&
        decoded.energyCapacity() == scaledCapacity,
      "S2CActiveMinerSyncPayload must preserve bounds, flags, filter rules, and upgraded stats"
    );

    // 4. 拆除掉落组件与放置恢复（保留能量/升级/自定义过滤，清空旧游标）
    ItemStack savedDrop = new ItemStack(ModBlocks.ACTIVE_MINER.get());
    miner.saveToItem(savedDrop, level.registryAccess());
    var blockEntityData = savedDrop.get(net.minecraft.core.component.DataComponents.BLOCK_ENTITY_DATA);
    helper.assertTrue(
      blockEntityData != null && !blockEntityData.copyTag().getBoolean("ScanInitialized"),
      "Saved ActiveMiner item drop must carry BLOCK_ENTITY_DATA without stale world scan cursor"
    );

    // 恢复过滤为仅白名单 #c:ores 并验证 18/批处理可在 5 tick 内批量采掘多块矿石
    aestastel.coraconic.common.network.C2SActiveMinerFilterPayload.applyToBlockEntity(
      miner,
      aestastel.coraconic.common.network.C2SActiveMinerFilterPayload.setMode(
        menu.containerId,
        absMaster,
        aestastel.coraconic.common.mining.active.MinerFilterMode.WHITELIST
      )
    );
    aestastel.coraconic.common.network.C2SActiveMinerFilterPayload.applyToBlockEntity(
      miner,
      aestastel.coraconic.common.network.C2SActiveMinerFilterPayload.remove(menu.containerId, absMaster, 1)
    );
    miner.setAutoEject(false);
    BlockPos ore1 = scanCenter.offset(0, 2, 1);
    BlockPos ore2 = scanCenter.offset(1, 2, 1);
    BlockPos ore3 = scanCenter.offset(-1, 2, 1);
    level.setBlock(ore1, net.minecraft.world.level.block.Blocks.IRON_ORE.defaultBlockState(), 3);
    level.setBlock(ore2, net.minecraft.world.level.block.Blocks.IRON_ORE.defaultBlockState(), 3);
    level.setBlock(ore3, net.minecraft.world.level.block.Blocks.IRON_ORE.defaultBlockState(), 3);
    miner.rescan();

    helper.runAfterDelay(5, () -> {
      int totalIronOre = java.util.stream.IntStream.range(0, 27)
        .map(s -> miner.getItem(s).is(Items.IRON_ORE) ? miner.getItem(s).getCount() : 0)
        .sum();
      helper.assertTrue(
        level.getBlockState(ore1).isAir() &&
          level.getBlockState(ore2).isAir() &&
          level.getBlockState(ore3).isAir() &&
          totalIronOre == 3,
        "Batch=64 and Speed=7 upgrades must silk-touch mine 3 iron ores within 5 ticks (got " + totalIronOre + ")"
      );
      helper.succeed();
    });
  }

  @GameTest(
    templateNamespace = TEMPLATE_NAMESPACE,
    template = TEMPLATE,
    timeoutTicks = 40
  )
  public void upgradeSupportMaskAndPerMachineFiltering(GameTestHelper helper) {
    ServerLevel level = helper.getLevel();
    BlockPos posRel = new BlockPos(2, 2, 2);
    BlockPos absPos = helper.absolutePos(posRel);
    level.setBlock(absPos, ModBlocks.CRUSHING_MACHINE_PRIMITIVE.get().defaultBlockState(), 3);
    CrushingMachineBlockEntity crusher = helper.getBlockEntity(posRel);
    Player player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);

    var crusherMenu = (aestastel.coraconic.common.menu.CrushingMachineMenu) crusher.createMenu(
      1,
      player.getInventory(),
      player
    );
    for (MachineUpgradeType type : MachineUpgradeType.values()) {
      boolean expected = MachineUpgradeType.STANDARD_MACHINE_UPGRADES.contains(
        type
      );
      helper.assertTrue(
        crusherMenu.supportsUpgrade(type) == expected,
        "CrushingMachineMenu upgrade support mismatch for " + type.id()
      );
    }
    ItemStack rejectedBackfill = crusher
      .getUpgradeHolder()
      .getSlots()
      .insertItem(
        MachineUpgradeHolder.INSTALL_SLOT,
        new ItemStack(ModItems.BACKFILL_UPGRADE_PLUGIN.get(), 1),
        false
      );
    ItemStack rejectedSolidification = crusher
      .getUpgradeHolder()
      .getSlots()
      .insertItem(
        MachineUpgradeHolder.INSTALL_SLOT,
        new ItemStack(ModItems.SOLIDIFICATION_UPGRADE_PLUGIN.get(), 1),
        false
      );
    helper.assertTrue(
      rejectedBackfill.getCount() == 1 &&
        crusher.getUpgradeCount(MachineUpgradeType.BACKFILL) == 0 &&
        rejectedSolidification.getCount() == 1 &&
        crusher.getUpgradeCount(MachineUpgradeType.SOLIDIFICATION) == 0,
      "Working machines must reject BACKFILL and SOLIDIFICATION upgrade installation"
    );

    // 验证受限 MachineUpgradeHolder 的过滤与槽位拒绝逻辑
    var restricted = new MachineUpgradeHolder(
      java.util.EnumSet.of(
        MachineUpgradeType.SPEED,
        MachineUpgradeType.ENERGY_STORAGE
      ),
      () -> {}
    );
    helper.assertTrue(
      restricted.supports(MachineUpgradeType.SPEED) &&
        !restricted.supports(MachineUpgradeType.BATCH) &&
        restricted.getSupportedMask() ==
          MachineUpgradeHolder.maskOf(
            java.util.EnumSet.of(
              MachineUpgradeType.SPEED,
              MachineUpgradeType.ENERGY_STORAGE
            )
          ),
      "Restricted MachineUpgradeHolder must expose exact supported upgrade set and bitmask"
    );
    helper.assertTrue(
      restricted.tryInstall(MachineUpgradeType.SPEED, 2) == 2 &&
        restricted.tryInstall(MachineUpgradeType.BATCH, 2) == 0 &&
        restricted.getCount(MachineUpgradeType.BATCH) == 0,
      "Restricted MachineUpgradeHolder must reject unsupported upgrades in tryInstall"
    );
    ItemStack batchPlugin = new ItemStack(ModItems.BATCH_UPGRADE_PLUGIN.get(), 4);
    ItemStack leftover = restricted.getSlots().insertItem(MachineUpgradeHolder.INSTALL_SLOT, batchPlugin, false);
    helper.assertTrue(
      leftover.getCount() == 4 && restricted.getCount(MachineUpgradeType.BATCH) == 0,
      "Restricted MachineUpgradeHolder install slot must reject unsupported upgrade items"
    );

    helper.succeed();
  }

  @GameTest(
    templateNamespace = TEMPLATE_NAMESPACE,
    template = TEMPLATE,
    timeoutTicks = 40
  )
  public void subWindowPopupSlotRelocationAndClamping(GameTestHelper helper) {
    ServerLevel level = helper.getLevel();
    BlockPos posRel = new BlockPos(2, 2, 2);
    BlockPos absPos = helper.absolutePos(posRel);
    level.setBlock(absPos, ModBlocks.CRUSHING_MACHINE_PRIMITIVE.get().defaultBlockState(), 3);
    CrushingMachineBlockEntity crusher = helper.getBlockEntity(posRel);
    Player player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);

    var menu = (aestastel.coraconic.common.menu.CrushingMachineMenu) crusher.createMenu(
      1,
      player.getInventory(),
      player
    );
    int installIdx = menu.getUpgradeInstallSlot().index;
    int extractIdx = menu.getUpgradeExtractSlot().index;
    menu.setUpgradePopupVisible(true);
    menu.setUpgradePopupPosition(185, 16);

    var movedInstall = menu.getUpgradeInstallSlot();
    var movedExtract = menu.getUpgradeExtractSlot();
    helper.assertTrue(
      movedInstall.index == installIdx &&
        movedExtract.index == extractIdx &&
        movedInstall.isActive() &&
        movedExtract.isActive() &&
        movedInstall.x == 204 &&
        movedExtract.x == 248 &&
        movedInstall.y == 139 &&
        movedExtract.y == 139,
      "Relocating upgrade popup must preserve slot indices/active state and update slot coordinates"
    );
    helper.assertTrue(
      menu.slots.get(installIdx) == movedInstall &&
        menu.slots.get(extractIdx) == movedExtract &&
        movedInstall.mayPlace(new ItemStack(ModItems.SPEED_UPGRADE_PLUGIN.get())),
      "Relocated install slot must remain wired into menu.slots and accept upgrade items"
    );

    helper.succeed();
  }

  @GameTest(
    templateNamespace = TEMPLATE_NAMESPACE,
    template = TEMPLATE,
    timeoutTicks = 80
  )
  public void activeMinerBackfillUpgradeAndSmartMapping(
    GameTestHelper helper
  ) {
    ServerLevel level = helper.getLevel();
    BlockPos masterRel = new BlockPos(3, 2, 1);
    BlockPos absMaster = helper.absolutePos(masterRel);
    Direction facing = Direction.NORTH;

    BlockState masterState = ModBlocks.ACTIVE_MINER.get()
      .defaultBlockState()
      .setValue(aestastel.coraconic.common.block.mining.ActiveMinerBlock.FACING, facing);
    level.setBlock(absMaster, masterState, 3);
    aestastel.coraconic.common.block.mining.ActiveMinerBlock.placeParts(level, absMaster, facing);

    aestastel.coraconic.common.blockentity.mining.ActiveMinerBlockEntity miner =
      helper.getBlockEntity(masterRel);
    Player player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);

    var minerMenu = (aestastel.coraconic.common.menu.ActiveMinerMenu) miner.createMenu(
      1,
      player.getInventory(),
      player
    );
    helper.assertTrue(
      minerMenu.supportsUpgrade(MachineUpgradeType.BACKFILL),
      "ActiveMinerMenu must support BACKFILL upgrade"
    );

    // 最多安装 1 个回填升级
    int installed = miner.getUpgradeHolder().tryInstall(MachineUpgradeType.BACKFILL, 4);
    helper.assertTrue(
      installed == 1 &&
        miner.getUpgradeCount(MachineUpgradeType.BACKFILL) == 1 &&
        MachineUpgradeTable.maxCount(MachineUpgradeType.BACKFILL) == 1,
      "ActiveMiner must cap BACKFILL upgrade at exactly 1"
    );

    // 安装速度与批处理升级，验证无需手动供给槽即可自动智能回填不同围岩并扣除 +200 FE/块
    miner.getUpgradeHolder().tryInstall(MachineUpgradeType.SPEED, 8);
    miner.getUpgradeHolder().tryInstall(MachineUpgradeType.BATCH, 8);
    miner.setAutoEject(false);
    miner.setParticlesEnabled(false);
    miner.setEnergyStored(50_000L);

    BlockPos scanCenter = miner.getScanCenter();
    miner.setBounds(2, scanCenter.getY(), scanCenter.getY() + 2);
    BlockPos stoneOrePos = scanCenter.offset(-1, 2, 1);
    BlockPos deepslateOrePos = scanCenter.offset(0, 2, 1);
    BlockPos netherOrePos = scanCenter.offset(1, 2, 1);
    BlockPos endOrePos = scanCenter.offset(2, 2, 1);
    BlockPos nonOrePos = scanCenter.offset(2, 2, 0);
    level.setBlock(stoneOrePos, net.minecraft.world.level.block.Blocks.IRON_ORE.defaultBlockState(), 3);
    level.setBlock(deepslateOrePos, net.minecraft.world.level.block.Blocks.DEEPSLATE_IRON_ORE.defaultBlockState(), 3);
    level.setBlock(netherOrePos, net.minecraft.world.level.block.Blocks.NETHER_GOLD_ORE.defaultBlockState(), 3);
    level.setBlock(endOrePos, ModBlocks.END_DUSK_ORE.get().defaultBlockState(), 3);
    level.setBlock(nonOrePos, net.minecraft.world.level.block.Blocks.GRANITE.defaultBlockState(), 3);

    // 额外把非矿石方块 granite 加入白名单，验证回填升级仅回填 c:ores 矿石空缺（4 个矿石各 1,200 FE + 1 个非矿石 1,000 FE = 5,800 FE）
    var filters = new java.util.ArrayList<>(miner.getFilters());
    filters.add(aestastel.coraconic.common.mining.active.MinerFilterEntry.block(
      net.minecraft.world.level.block.Blocks.GRANITE
    ));
    miner.setFilters(filters);
    miner.rescan();

    // 同时验证主世界石头/深板岩/黑石映射以及末地、下界维度兜底（针对无特定母岩标签的方块）
    ServerLevel endLevel = level.getServer().getLevel(net.minecraft.world.level.Level.END);
    ServerLevel netherLevel = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER);
    helper.assertTrue(
      aestastel.coraconic.common.mining.active.ActiveMinerBackfillResolver
        .resolve(level, new BlockPos(0, -10, 0), net.minecraft.world.level.block.Blocks.COAL_ORE.defaultBlockState())
        .is(net.minecraft.world.level.block.Blocks.STONE) &&
        aestastel.coraconic.common.mining.active.ActiveMinerBackfillResolver
          .resolve(level, new BlockPos(0, 80, 0), net.minecraft.world.level.block.Blocks.DEEPSLATE_COAL_ORE.defaultBlockState())
          .is(net.minecraft.world.level.block.Blocks.DEEPSLATE) &&
        aestastel.coraconic.common.mining.active.ActiveMinerBackfillResolver
          .resolve(level, new BlockPos(0, 80, 0), net.minecraft.world.level.block.Blocks.GILDED_BLACKSTONE.defaultBlockState())
          .is(net.minecraft.world.level.block.Blocks.BLACKSTONE) &&
        aestastel.coraconic.common.mining.active.ActiveMinerBackfillResolver
          .resolve(level, new BlockPos(0, -10, 0), net.minecraft.world.level.block.Blocks.RAW_IRON_BLOCK.defaultBlockState())
          .is(net.minecraft.world.level.block.Blocks.DEEPSLATE) &&
        (netherLevel == null ||
          aestastel.coraconic.common.mining.active.ActiveMinerBackfillResolver
            .resolve(netherLevel, BlockPos.ZERO, net.minecraft.world.level.block.Blocks.RAW_IRON_BLOCK.defaultBlockState())
            .is(net.minecraft.world.level.block.Blocks.NETHERRACK)) &&
        (endLevel == null ||
          aestastel.coraconic.common.mining.active.ActiveMinerBackfillResolver
            .resolve(endLevel, BlockPos.ZERO, net.minecraft.world.level.block.Blocks.RAW_IRON_BLOCK.defaultBlockState())
            .is(net.minecraft.world.level.block.Blocks.END_STONE)),
      "Resolver must map stone, deepslate, blackstone, and dimension-fallback ores accurately"
    );

    helper.runAfterDelay(5, () -> {
      helper.assertTrue(
        level.getBlockState(stoneOrePos).is(net.minecraft.world.level.block.Blocks.STONE) &&
          level.getBlockState(deepslateOrePos).is(net.minecraft.world.level.block.Blocks.DEEPSLATE) &&
          level.getBlockState(netherOrePos).is(net.minecraft.world.level.block.Blocks.NETHERRACK) &&
          level.getBlockState(endOrePos).is(net.minecraft.world.level.block.Blocks.END_STONE) &&
          level.getBlockState(nonOrePos).isAir() &&
          miner.getEnergyStoredLong() == 50_000L - (4L * 1_200L + 1_000L),
        "Backfill upgrade must auto-fill c:ores gaps, leave non-ore blocks as air, and charge +200 FE only on ores"
      );
      helper.succeed();
    });
  }

  @GameTest(
    templateNamespace = TEMPLATE_NAMESPACE,
    template = TEMPLATE,
    timeoutTicks = 80
  )
  public void activeMinerSolidificationUpgradeFluidsAndEnergy(
    GameTestHelper helper
  ) {
    ServerLevel level = helper.getLevel();
    BlockPos masterRel = new BlockPos(3, 2, 1);
    BlockPos absMaster = helper.absolutePos(masterRel);
    Direction facing = Direction.NORTH;

    BlockState masterState = ModBlocks.ACTIVE_MINER.get()
      .defaultBlockState()
      .setValue(aestastel.coraconic.common.block.mining.ActiveMinerBlock.FACING, facing);
    level.setBlock(absMaster, masterState, 3);
    aestastel.coraconic.common.block.mining.ActiveMinerBlock.placeParts(level, absMaster, facing);

    aestastel.coraconic.common.blockentity.mining.ActiveMinerBlockEntity miner =
      helper.getBlockEntity(masterRel);
    Player player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);

    var minerMenu = (aestastel.coraconic.common.menu.ActiveMinerMenu) miner.createMenu(
      1,
      player.getInventory(),
      player
    );
    helper.assertTrue(
      minerMenu.supportsUpgrade(MachineUpgradeType.SOLIDIFICATION) &&
        MachineUpgradeTable.maxCount(MachineUpgradeType.SOLIDIFICATION) == 1,
      "ActiveMinerMenu must support SOLIDIFICATION upgrade with maxCount 1"
    );

    miner.getUpgradeHolder().tryInstall(MachineUpgradeType.SPEED, 8);
    miner.getUpgradeHolder().tryInstall(MachineUpgradeType.BATCH, 8);
    miner.setAutoEject(false);
    miner.setParticlesEnabled(false);
    miner.setEnergyStored(50_000L);

    BlockPos scanCenter = miner.getScanCenter();
    miner.setBounds(1, scanCenter.getY() + 2, scanCenter.getY() + 2);
    BlockPos waterSourcePos = scanCenter.offset(-1, 2, 1);
    BlockPos flowingWaterPos = scanCenter.offset(1, 2, 1);
    BlockPos lavaSourcePos = scanCenter.offset(-1, 2, -1);
    BlockPos flowingLavaPos = scanCenter.offset(1, 2, -1);
    BlockPos waterloggedSlabPos = scanCenter.offset(0, 2, 0);
    BlockPos orePos = scanCenter.offset(0, 2, -1);

    level.setBlock(orePos, net.minecraft.world.level.block.Blocks.IRON_ORE.defaultBlockState(), 3);
    level.setBlock(
      waterloggedSlabPos,
      net.minecraft.world.level.block.Blocks.OAK_SLAB.defaultBlockState()
        .setValue(net.minecraft.world.level.block.SlabBlock.WATERLOGGED, true),
      3
    );
    miner.rescan();

    // 阶段 1：未安装凝固升级时完成矿石扫描与采掘，随后放置纯水/熔岩源与流动流体，再补装凝固升级验证自动重扫与固化
    helper.runAfterDelay(2, () -> {
      helper.assertTrue(
        miner.isScanComplete() &&
          level.getBlockState(orePos).isAir() &&
          miner.getEnergyStoredLong() == 49_000L,
        "Pre-solidification pass must finish mining ore first"
      );

      level.setBlock(waterSourcePos, net.minecraft.world.level.block.Blocks.WATER.defaultBlockState(), 2);
      level.setBlock(
        flowingWaterPos,
        net.minecraft.world.level.block.Blocks.WATER.defaultBlockState()
          .setValue(net.minecraft.world.level.block.LiquidBlock.LEVEL, 2),
        2
      );
      level.setBlock(lavaSourcePos, net.minecraft.world.level.block.Blocks.LAVA.defaultBlockState(), 2);
      level.setBlock(
        flowingLavaPos,
        net.minecraft.world.level.block.Blocks.LAVA.defaultBlockState()
          .setValue(net.minecraft.world.level.block.LiquidBlock.LEVEL, 2),
        2
      );

      int installed = miner.getUpgradeHolder().tryInstall(MachineUpgradeType.SOLIDIFICATION, 4);
      helper.assertTrue(
        installed == 1 &&
          miner.getUpgradeCount(MachineUpgradeType.SOLIDIFICATION) == 1 &&
          !miner.isScanComplete(),
        "Installing SOLIDIFICATION on ActiveMiner must cap at 1 and trigger auto-rescan"
      );

      helper.runAfterDelay(3, () -> {
        BlockState slabAfter = level.getBlockState(waterloggedSlabPos);
        helper.assertTrue(
          level.getBlockState(waterSourcePos).is(net.minecraft.world.level.block.Blocks.PACKED_ICE) &&
            level.getBlockState(lavaSourcePos).is(net.minecraft.world.level.block.Blocks.OBSIDIAN) &&
            level.getBlockState(flowingWaterPos).isAir() &&
            level.getBlockState(flowingLavaPos).isAir() &&
            slabAfter.is(net.minecraft.world.level.block.Blocks.OAK_SLAB) &&
            slabAfter.getValue(net.minecraft.world.level.block.SlabBlock.WATERLOGGED) &&
            miner.getEnergyStoredLong() == 49_000L - 4L * 200L,
          "Solidification must freeze water->packed_ice, lava->obsidian, clear flowing fluids, preserve waterlogged blocks, and consume 200 FE/block"
        );
        helper.succeed();
      });
    });
  }

  private static Block voidExtractorCoreBlock(
    aestastel.coraconic.common.mining.voidextractor.VoidExtractorProfile profile
  ) {
    return switch (profile) {
      case PRIMITIVE -> ModBlocks.VOID_EXTRACTOR_CORE_PRIMITIVE.get();
      case ENHANCED -> ModBlocks.VOID_EXTRACTOR_CORE_ENHANCED.get();
      case ASCENDANT -> ModBlocks.VOID_EXTRACTOR_CORE_ASCENDANT.get();
      case SUPERIOR -> ModBlocks.VOID_EXTRACTOR_CORE_SUPERIOR.get();
    };
  }

  private static Block voidExtractorFrameBlock(
    aestastel.coraconic.common.mining.voidextractor.VoidExtractorProfile profile
  ) {
    return switch (profile) {
      case PRIMITIVE -> ModBlocks.VOID_EXTRACTOR_FRAME_PRIMITIVE.get();
      case ENHANCED -> ModBlocks.VOID_EXTRACTOR_FRAME_ENHANCED.get();
      case ASCENDANT -> ModBlocks.VOID_EXTRACTOR_FRAME_ASCENDANT.get();
      case SUPERIOR -> ModBlocks.VOID_EXTRACTOR_FRAME_SUPERIOR.get();
    };
  }

  private static void buildVoidExtractor(
    ServerLevel level,
    BlockPos corePos,
    aestastel.coraconic.common.mining.voidextractor.VoidExtractorProfile profile,
    Block frameBlock,
    java.util.List<Block> modules,
    int energyPortCount,
    int itemPortCount
  ) {
    // 清理下方直通基岩通道（确保无遮挡）
    for (int y = corePos.getY() - 1; y >= level.getMinBuildHeight(); y--) {
      BlockPos p = new BlockPos(corePos.getX(), y, corePos.getZ());
      if (level.getBlockState(p).is(net.minecraft.world.level.block.Blocks.BEDROCK)) {
        break;
      }
      if (level.getBlockState(p).isSolidRender(level, p)) {
        level.setBlock(p, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
      }
    }

    int placedModules = 0;
    int placedEnergy = 0;
    int placedItem = 0;
    for (
      var slot : aestastel.coraconic.common.mining.voidextractor.VoidExtractorStructurePattern
        .slotsFor(profile)
    ) {
      BlockPos pos = corePos.offset(slot.offset());
      switch (slot.kind()) {
        case CORE -> level.setBlock(pos, voidExtractorCoreBlock(profile).defaultBlockState(), 3);
        case FOCUS_CHANNEL -> level.setBlock(pos, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 3);
        case FRAME -> level.setBlock(pos, frameBlock.defaultBlockState(), 3);
        case MODULE_SLOT -> {
          Block chosen = placedModules < modules.size()
            ? modules.get(placedModules++)
            : frameBlock;
          level.setBlock(pos, chosen.defaultBlockState(), 3);
        }
        case PORT_SLOT -> {
          Block chosen;
          if (placedEnergy < energyPortCount) {
            chosen = ModBlocks.MULTIBLOCK_ENERGY_INPUT_PORT.get();
            placedEnergy++;
          } else if (placedItem < itemPortCount) {
            chosen = ModBlocks.MULTIBLOCK_ITEM_OUTPUT_PORT.get();
            placedItem++;
          } else {
            chosen = frameBlock;
          }
          level.setBlock(pos, chosen.defaultBlockState(), 3);
        }
      }
    }
  }

  @GameTest(
    templateNamespace = TEMPLATE_NAMESPACE,
    template = TEMPLATE,
    timeoutTicks = 80
  )
  public void voidExtractorPhase1MultiblockBeamAndPorts(GameTestHelper helper) {
    ServerLevel level = helper.getLevel();
    BlockPos corePos = helper.absolutePos(new BlockPos(4, 2, 4));

    // 1. 验证四阶结构蓝图成型与槽位数量
    for (
      var profile : aestastel.coraconic.common.mining.voidextractor.VoidExtractorProfile
        .values()
    ) {
      buildVoidExtractor(
        level,
        corePos,
        profile,
        voidExtractorFrameBlock(profile),
        java.util.List.of(),
        1,
        1
      );
      var patternSlots = aestastel.coraconic.common.mining.voidextractor.VoidExtractorStructurePattern
        .slotsFor(profile);
      long moduleSlotCount = patternSlots
        .stream()
        .filter(
          s ->
            s.kind() ==
            aestastel.coraconic.common.mining.voidextractor.VoidExtractorStructurePattern.SlotKind.MODULE_SLOT
        )
        .count();
      long portSlotCount = patternSlots
        .stream()
        .filter(
          s ->
            s.kind() ==
            aestastel.coraconic.common.mining.voidextractor.VoidExtractorStructurePattern.SlotKind.PORT_SLOT
        )
        .count();
      var res = aestastel.coraconic.common.mining.voidextractor.VoidExtractorValidator
        .validate(level, corePos, profile);
      helper.assertTrue(
        moduleSlotCount == profile.moduleSlots() &&
          portSlotCount == profile.portSlots() &&
          res.structureFormed() &&
          res.beamClear() &&
          res.summary().energyPorts() == 1 &&
          res.summary().itemPorts() == 1,
        "Void Extractor tier " + profile.id() + " must match slot counts and form cleanly"
      );
      // 清理结构以防残留到下一阶测试
      for (
        var slot : aestastel.coraconic.common.mining.voidextractor.VoidExtractorStructurePattern
          .slotsFor(profile)
      ) {
        level.setBlock(
          corePos.offset(slot.offset()),
          net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(),
          2
        );
      }
    }

    // 2. 验证框架等级兼容：高阶框架可用于低阶主核，低阶框架用于高阶主核必须拒绝
    buildVoidExtractor(
      level,
      corePos,
      aestastel.coraconic.common.mining.voidextractor.VoidExtractorProfile.PRIMITIVE,
      ModBlocks.VOID_EXTRACTOR_FRAME_ENHANCED.get(),
      java.util.List.of(),
      1,
      1
    );
    var highFrameOnLowCore = aestastel.coraconic.common.mining.voidextractor.VoidExtractorValidator
      .validate(
        level,
        corePos,
        aestastel.coraconic.common.mining.voidextractor.VoidExtractorProfile.PRIMITIVE
      );
    helper.assertTrue(
      highFrameOnLowCore.structureFormed(),
      "Higher tier frames must be valid for lower tier core"
    );

    buildVoidExtractor(
      level,
      corePos,
      aestastel.coraconic.common.mining.voidextractor.VoidExtractorProfile.ENHANCED,
      ModBlocks.VOID_EXTRACTOR_FRAME_PRIMITIVE.get(),
      java.util.List.of(),
      2,
      1
    );
    var lowFrameOnHighCore = aestastel.coraconic.common.mining.voidextractor.VoidExtractorValidator
      .validate(
        level,
        corePos,
        aestastel.coraconic.common.mining.voidextractor.VoidExtractorProfile.ENHANCED
      );
    helper.assertTrue(
      !lowFrameOnHighCore.structureFormed() &&
        "gui.coraconic.void_extractor.error.low_tier_frame".equals(
          lowFrameOnHighCore.failureReasonKey()
        ),
      "Lower tier frames must be rejected by higher tier core"
    );

    // 3. 验证底部通道受阻 BLOCKED_BEAM、玻璃透光通过、双能量仓叠加接收速率与拆块停机
    buildVoidExtractor(
      level,
      corePos,
      aestastel.coraconic.common.mining.voidextractor.VoidExtractorProfile.ENHANCED,
      ModBlocks.VOID_EXTRACTOR_FRAME_ENHANCED.get(),
      java.util.List.of(),
      2,
      1
    );
    var core = (aestastel.coraconic.common.blockentity.mining.VoidExtractorCoreBlockEntity) level
      .getBlockEntity(corePos);
    core.revalidateStructure();
    helper.assertTrue(
      core.isStructureFormed() &&
        core.isBeamClear() &&
        core.effectiveMaxEnergyInput() ==
          aestastel.coraconic.common.mining.voidextractor.VoidExtractorProfile.ENHANCED
            .baseMaxEnergyInput() * 2L,
      "2 energy ports must double max energy receive rate"
    );

    BlockPos energyPortPos = corePos.offset(-2, -1, 0);
    BlockPos itemPortPos = corePos.offset(0, -1, 2);
    var eCap = level.getCapability(Capabilities.EnergyStorage.BLOCK, energyPortPos, Direction.WEST);
    var iCap = level.getCapability(Capabilities.ItemHandler.BLOCK, itemPortPos, Direction.SOUTH);
    helper.assertTrue(
      eCap != null && eCap.canReceive() && !eCap.canExtract() && iCap != null,
      "Formed ports must forward receive-only energy and extract-only items"
    );

    BlockPos underCore = corePos.below();
    level.setBlock(underCore, net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 3);
    core.revalidateStructure();
    helper.assertTrue(
      core.isStructureFormed() &&
        !core.isBeamClear() &&
        underCore.equals(core.getBlockedBeamPos()) &&
        core.getExtractorState() ==
          aestastel.coraconic.common.mining.voidextractor.VoidExtractorState.BLOCKED_BEAM,
      "Solid block below core must trigger BLOCKED_BEAM"
    );

    level.setBlock(underCore, net.minecraft.world.level.block.Blocks.GLASS.defaultBlockState(), 3);
    core.revalidateStructure();
    helper.assertTrue(
      core.isBeamClear(),
      "Glass below core must allow void beam"
    );

    // 拆除一个角柱框架后自动解绑并停机
    level.setBlock(corePos.offset(2, 0, 2), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 3);
    core.revalidateStructure();
    helper.assertTrue(
      !core.isStructureFormed() &&
        core.getExtractorState() ==
          aestastel.coraconic.common.mining.voidextractor.VoidExtractorState.UNFORMED &&
        level.getCapability(Capabilities.EnergyStorage.BLOCK, energyPortPos, Direction.WEST) == null,
      "Breaking a structure frame must unform core and revoke port capability"
    );

    // 4. 验证通用多方块端口方向约束：虚空提矿机拒绝能量输出仓/物品输入仓，且未绑定端口不暴露能力
    BlockPos wrongPortPos = corePos.offset(-2, -1, 0);
    level.setBlock(
      wrongPortPos,
      ModBlocks.MULTIBLOCK_ENERGY_OUTPUT_PORT.get().defaultBlockState(),
      3
    );
    var wrongPortRes = aestastel.coraconic.common.mining.voidextractor.VoidExtractorValidator
      .validate(
        level,
        corePos,
        aestastel.coraconic.common.mining.voidextractor.VoidExtractorProfile.ENHANCED
      );
    helper.assertTrue(
      !wrongPortRes.structureFormed() &&
        "gui.coraconic.void_extractor.error.unsupported_port".equals(
          wrongPortRes.failureReasonKey()
        ) &&
        level.getCapability(Capabilities.EnergyStorage.BLOCK, wrongPortPos, Direction.WEST) == null,
      "Void Extractor must reject ENERGY_OUTPUT hatch and expose no capability while unbound"
    );

    // 验证无接口部件可合法填充多余端口空位且不暴露任何能力
    buildVoidExtractor(
      level,
      corePos,
      aestastel.coraconic.common.mining.voidextractor.VoidExtractorProfile.ENHANCED,
      ModBlocks.VOID_EXTRACTOR_FRAME_ENHANCED.get(),
      java.util.List.of(),
      1,
      1
    );
    BlockPos blankPortPos = corePos.offset(2, -1, 0);
    level.setBlock(
      blankPortPos,
      ModBlocks.MULTIBLOCK_BLANK_PORT.get().defaultBlockState(),
      3
    );
    var blankRes = aestastel.coraconic.common.mining.voidextractor.VoidExtractorValidator
      .validate(
        level,
        corePos,
        aestastel.coraconic.common.mining.voidextractor.VoidExtractorProfile.ENHANCED
      );
    helper.assertTrue(
      blankRes.structureFormed() &&
        level.getCapability(Capabilities.EnergyStorage.BLOCK, blankPortPos, Direction.EAST) == null &&
        level.getCapability(Capabilities.ItemHandler.BLOCK, blankPortPos, Direction.EAST) == null,
      "Blank port must fill unused PORT_SLOT cleanly without exposing capabilities"
    );

    // 5. 验证卓越拱顶顶点（y=5）变动也能触发主核结构重检（notifyNearbyCores 高度范围覆盖）
    buildVoidExtractor(
      level,
      corePos,
      aestastel.coraconic.common.mining.voidextractor.VoidExtractorProfile.SUPERIOR,
      ModBlocks.VOID_EXTRACTOR_FRAME_SUPERIOR.get(),
      java.util.List.of(),
      1,
      1
    );
    var supCore = (aestastel.coraconic.common.blockentity.mining.VoidExtractorCoreBlockEntity) level
      .getBlockEntity(corePos);
    supCore.revalidateStructure();
    helper.assertTrue(
      supCore.isStructureFormed(),
      "Superior vaulted dome must form cleanly"
    );
    level.setBlock(
      corePos.offset(0, 5, 0),
      net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(),
      3
    );
    supCore.tick();
    helper.assertTrue(
      !supCore.isStructureFormed(),
      "Breaking superior dome apex at y=5 must notify core and unform structure"
    );

    helper.succeed();
  }

  @GameTest(
    templateNamespace = TEMPLATE_NAMESPACE,
    template = TEMPLATE,
    timeoutTicks = 80
  )
  public void voidExtractorPhase2PoolsModulesAndExclusivity(
    GameTestHelper helper
  ) {
    ServerLevel level = helper.getLevel();
    var poolMgr = aestastel.coraconic.common.mining.voidextractor.VoidMiningPoolManager
      .getInstance();

    var overworldPool = poolMgr.resolvePool(level);
    var netherPool = poolMgr.getPool(net.minecraft.world.level.Level.NETHER);
    var endPool = poolMgr.getPool(net.minecraft.world.level.Level.END);
    helper.assertTrue(
      !overworldPool.entries().isEmpty() &&
        !netherPool.entries().isEmpty() &&
        !endPool.entries().isEmpty(),
      "Default overworld, nether, and end void mining pools must be loaded"
    );

    var primUnlocked = overworldPool.unlockedEntries(
      aestastel.coraconic.common.mining.voidextractor.VoidExtractorProfile.PRIMITIVE
    );
    var supUnlocked = overworldPool.unlockedEntries(
      aestastel.coraconic.common.mining.voidextractor.VoidExtractorProfile.SUPERIOR
    );
    helper.assertTrue(
      primUnlocked.size() >= 8 &&
        supUnlocked.size() >= 25 &&
        supUnlocked.stream().anyMatch(e -> e.oreBlock().getPath().equals("deepslate_iron_ore")) &&
        supUnlocked.stream().anyMatch(e -> e.oreBlock().getPath().equals("deepslate_tin_ore")) &&
        supUnlocked.stream().anyMatch(e -> e.oreBlock().getPath().equals("deepslate_lead_ore")) &&
        supUnlocked.stream().anyMatch(e -> e.oreBlock().getPath().equals("deepslate_silver_ore")) &&
        primUnlocked.stream().noneMatch(e -> e.normalDrop().getPath().equals("diamond")),
      "Overworld pool must include all stone & deepslate ores while Primitive excludes high-tier ores"
    );

    // 验证通用 JSON 扫描器可解析非 OreConfiguration 的模组自定义矿石特征（例如 mekanism:ore 结构）并跳过 target 字段
    var customOreJson = com.google.gson.JsonParser.parseString(
      "{\"type\":\"mekanism:ore\",\"config\":{\"targets\":[" +
        "{\"state\":{\"Name\":\"coraconic:tin_ore\"},\"target\":{\"predicate_type\":\"minecraft:block_match\",\"block\":\"minecraft:coal_ore\"}}," +
        "{\"state\":{\"Name\":\"coraconic:deepslate_silver_ore\"},\"target\":{\"predicate_type\":\"minecraft:tag_match\",\"tag\":\"minecraft:deepslate_ore_replaceables\"}}" +
        "]}}"
    );
    java.util.Set<Block> customOres = new java.util.LinkedHashSet<>();
    aestastel.coraconic.common.mining.voidextractor.VoidMiningPoolManager
      .collectOresFromJson(customOreJson, customOres);
    helper.assertTrue(
      customOres.contains(ModBlocks.TIN_ORE.get()) &&
        customOres.contains(ModBlocks.DEEPSLATE_SILVER_ORE.get()) &&
        !customOres.contains(net.minecraft.world.level.block.Blocks.COAL_ORE),
      "JSON feature scanner must collect custom modded ore outputs and skip target predicates"
    );

    // 搭建强化提矿机（4 模块位）：1 精准 + 1 增产 + 1 提速 + 1 缓冲
    BlockPos corePos = helper.absolutePos(new BlockPos(4, 2, 4));
    buildVoidExtractor(
      level,
      corePos,
      aestastel.coraconic.common.mining.voidextractor.VoidExtractorProfile.ENHANCED,
      ModBlocks.VOID_EXTRACTOR_FRAME_ENHANCED.get(),
      java.util.List.of(
        ModBlocks.VOID_EXTRACTOR_PRECISION_MODULE.get(),
        ModBlocks.VOID_EXTRACTOR_FORTUNE_MODULE.get(),
        ModBlocks.VOID_EXTRACTOR_SPEED_MODULE.get(),
        ModBlocks.VOID_EXTRACTOR_BUFFER_MODULE.get()
      ),
      1,
      1
    );
    var core = (aestastel.coraconic.common.blockentity.mining.VoidExtractorCoreBlockEntity) level
      .getBlockEntity(corePos);
    core.revalidateStructure();
    helper.assertTrue(
      core.isStructureFormed() &&
        core.isPrecisionActive() &&
        core.getModuleSummary().hasPrecisionFortuneConflict() &&
        core.effectiveFortuneBonus() == 0.0D &&
        core.getActiveOutputSlotCount() == 36 &&
        core.effectiveEnergyCapacity() == 12_000_000L &&
        core.effectivePeriodTicks() == 51,
      "Precision must disable Fortune, Buffer must expand energy & slots, Speed must shorten cycle"
    );

    // 充能并运行一个周期，验证精准模块输出原矿方块
    core.setEnergyStored(10_000_000L);
    for (int t = 0; t < 55; t++) {
      core.tick();
    }
    ItemStack out = core.getItem(0);
    helper.assertTrue(
      !out.isEmpty() && out.getItem() instanceof net.minecraft.world.item.BlockItem,
      "Precision module must produce ore block items instead of raw drops"
    );

    helper.succeed();
  }

  @GameTest(
    templateNamespace = TEMPLATE_NAMESPACE,
    template = TEMPLATE,
    timeoutTicks = 80
  )
  public void voidExtractorPhase3FilterRefundAndNbt(GameTestHelper helper) {
    ServerLevel level = helper.getLevel();
    BlockPos corePos = helper.absolutePos(new BlockPos(4, 2, 4));
    buildVoidExtractor(
      level,
      corePos,
      aestastel.coraconic.common.mining.voidextractor.VoidExtractorProfile.PRIMITIVE,
      ModBlocks.VOID_EXTRACTOR_FRAME_PRIMITIVE.get(),
      java.util.List.of(
        ModBlocks.VOID_EXTRACTOR_SPEED_MODULE.get(),
        ModBlocks.VOID_EXTRACTOR_SPEED_MODULE.get()
      ),
      1,
      1
    );
    var core = (aestastel.coraconic.common.blockentity.mining.VoidExtractorCoreBlockEntity) level
      .getBlockEntity(corePos);
    core.revalidateStructure();

    // 切换到白名单且列表为空：通过率 0%，周期结束虚空湮灭并返还 30% 周期能耗
    aestastel.coraconic.common.network.C2SVoidExtractorFilterPayload.applyToCore(
      core,
      new aestastel.coraconic.common.network.C2SVoidExtractorFilterPayload(
        corePos,
        aestastel.coraconic.common.network.C2SVoidExtractorFilterPayload.Action.TOGGLE_MODE,
        null
      )
    );
    helper.assertTrue(
      core.getFilterMode() == aestastel.coraconic.common.mining.active.MinerFilterMode.WHITELIST &&
        core.computePassRate() == 0.0D,
      "Empty whitelist must report 0% pass rate"
    );

    int period = core.effectivePeriodTicks();
    long perTick = core.effectiveEnergyPerTick();
    long cycleCost = perTick * period;
    long expectedRefund = Math.round(cycleCost * 0.30D);
    long startEnergy = 1_000_000L;
    core.setEnergyStored(startEnergy);
    for (int t = 0; t < period; t++) {
      core.tick();
    }
    helper.assertTrue(
      core.isEmpty() &&
        core.getEnergyStoredLong() == startEnergy - cycleCost + expectedRefund,
      "Filtered-out rolls must yield no items and refund 30% of cycle energy"
    );

    // 仅允许 minecraft:iron_ore 通过并验证 NBT 持久化
    net.minecraft.resources.ResourceLocation ironOre =
      net.minecraft.resources.ResourceLocation.withDefaultNamespace("iron_ore");
    aestastel.coraconic.common.network.C2SVoidExtractorFilterPayload.applyToCore(
      core,
      new aestastel.coraconic.common.network.C2SVoidExtractorFilterPayload(
        corePos,
        aestastel.coraconic.common.network.C2SVoidExtractorFilterPayload.Action.TOGGLE_ITEM,
        ironOre
      )
    );
    aestastel.coraconic.common.network.C2SVoidExtractorActionPayload.applyToCore(
      core,
      aestastel.coraconic.common.network.C2SVoidExtractorActionPayload.Action.TOGGLE_HOLOGRAM
    );
    var saved = core.saveWithoutMetadata(level.registryAccess());
    var restored = new aestastel.coraconic.common.blockentity.mining.VoidExtractorCoreBlockEntity(
      aestastel.coraconic.common.blockentity.ModBlockEntityType.VOID_EXTRACTOR_CORE_ENTITY.get(),
      corePos,
      ModBlocks.VOID_EXTRACTOR_CORE_PRIMITIVE.get().defaultBlockState()
    );
    restored.loadWithComponents(saved, level.registryAccess());
    helper.assertTrue(
      restored.getFilterMode() == aestastel.coraconic.common.mining.active.MinerFilterMode.WHITELIST &&
        restored.getFilteredItems().contains(ironOre) &&
        restored.isHologramEnabled(),
      "Filter mode, filtered item set, and hologram flag must persist through NBT"
    );

    helper.succeed();
  }

  @GameTest(
    templateNamespace = TEMPLATE_NAMESPACE,
    template = TEMPLATE,
    timeoutTicks = 80
  )
  public void installationRodBuildsVoidExtractorFramesLeavingSlotsOpen(
    GameTestHelper helper
  ) {
    ServerLevel level = helper.getLevel();
    BlockPos corePos = helper.absolutePos(new BlockPos(4, 2, 4));
    var profile =
      aestastel.coraconic.common.mining.voidextractor.VoidExtractorProfile.PRIMITIVE;
    level.setBlock(
      corePos,
      ModBlocks.VOID_EXTRACTOR_CORE_PRIMITIVE.get().defaultBlockState(),
      3
    );

    int expectedFrameCount = 0;
    for (
      var slot : aestastel.coraconic.common.mining.voidextractor.VoidExtractorStructurePattern
        .slotsFor(profile)
    ) {
      if (
        slot.kind() ==
        aestastel.coraconic.common.mining.voidextractor.VoidExtractorStructurePattern.SlotKind.FRAME
      ) {
        expectedFrameCount++;
      }
    }

    // 1. 生存模式：背包仅有 5 个初始框架（少于总框架数），应消耗 5 个并报告剩余缺少数量
    Player survival = helper.makeMockPlayer(
      net.minecraft.world.level.GameType.SURVIVAL
    );
    survival
      .getInventory()
      .add(new ItemStack(ModBlocks.VOID_EXTRACTOR_FRAME_PRIMITIVE.get(), 5));
    var partial = aestastel.coraconic.common.item.InstallationRodItem
      .installVoidExtractorFrames(level, corePos, profile, survival);
    helper.assertTrue(
      partial.placed() == 5 &&
        partial.missing() == expectedFrameCount - 5 &&
        survival.getInventory().countItem(
          ModBlocks.VOID_EXTRACTOR_FRAME_PRIMITIVE.asItem()
        ) == 0,
      "Survival mode must consume available frames and report remaining missing frames"
    );

    // 2. 创造模式：直接免消耗补齐剩余全部框架，且端口位/模块位等可替换槽位必须保持留空
    Player creative = helper.makeMockPlayer(
      net.minecraft.world.level.GameType.CREATIVE
    );
    var finished = aestastel.coraconic.common.item.InstallationRodItem
      .installVoidExtractorFrames(level, corePos, profile, creative);
    helper.assertTrue(
      finished.placed() == expectedFrameCount - 5 &&
        finished.missing() == 0 &&
        finished.blocked() == 0,
      "Creative mode must install all remaining frames without inventory cost"
    );

    for (
      var slot : aestastel.coraconic.common.mining.voidextractor.VoidExtractorStructurePattern
        .slotsFor(profile)
    ) {
      BlockPos p = corePos.offset(slot.offset());
      switch (slot.kind()) {
        case FRAME -> helper.assertTrue(
          aestastel.coraconic.common.mining.voidextractor.VoidExtractorValidator
            .isCompatibleFrame(level.getBlockState(p), profile),
          "All FRAME slots must be populated after installation: " + slot.offset()
        );
        case MODULE_SLOT, PORT_SLOT, FOCUS_CHANNEL -> helper.assertTrue(
          level.getBlockState(p).isAir(),
          "Replaceable MODULE/PORT slots and FOCUS_CHANNEL must remain empty: " +
            slot.offset()
        );
        case CORE -> {}
      }
    }

    helper.succeed();
  }

  @GameTest(
    templateNamespace = TEMPLATE_NAMESPACE,
    template = TEMPLATE,
    timeoutTicks = 80
  )
  public void suiteSystemPhase1CompatibilityAndComponentCodec(
    GameTestHelper helper
  ) {
    var swordCats = aestastel.coraconic.common.suite.SuiteCompatibility.getCategories(
      new ItemStack(net.minecraft.world.item.Items.DIAMOND_SWORD)
    );
    var pickCats = aestastel.coraconic.common.suite.SuiteCompatibility.getCategories(
      new ItemStack(net.minecraft.world.item.Items.DIAMOND_PICKAXE)
    );
    var axeCats = aestastel.coraconic.common.suite.SuiteCompatibility.getCategories(
      new ItemStack(net.minecraft.world.item.Items.DIAMOND_AXE)
    );
    var chestCats = aestastel.coraconic.common.suite.SuiteCompatibility.getCategories(
      new ItemStack(net.minecraft.world.item.Items.DIAMOND_CHESTPLATE)
    );
    var modSwordCats = aestastel.coraconic.common.suite.SuiteCompatibility.getCategories(
      new ItemStack(ModItems.CORACONIC_SWORD.get())
    );
    helper.assertTrue(
      swordCats.contains(aestastel.coraconic.common.suite.SuiteTargetCategory.WEAPON) &&
        pickCats.contains(aestastel.coraconic.common.suite.SuiteTargetCategory.TOOL) &&
        axeCats.contains(aestastel.coraconic.common.suite.SuiteTargetCategory.WEAPON) &&
        axeCats.contains(aestastel.coraconic.common.suite.SuiteTargetCategory.TOOL) &&
        chestCats.contains(aestastel.coraconic.common.suite.SuiteTargetCategory.ARMOR) &&
        modSwordCats.contains(aestastel.coraconic.common.suite.SuiteTargetCategory.WEAPON) &&
        !aestastel.coraconic.common.suite.SuiteCompatibility.isCompatible(
          new ItemStack(net.minecraft.world.item.Items.IRON_INGOT)
        ),
      "SuiteCompatibility must classify vanilla/mod weapons, tools, armor and reject stackables"
    );

    // 验证 EquipmentSuiteData 定长可空槽位 NBT 编解码往返与高阶升级保位
    var augId = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
      CoraconicTech.MODID,
      "test_codec_aug"
    );
    var original = aestastel.coraconic.common.suite.EquipmentSuiteData
      .empty(aestastel.coraconic.common.suite.SuiteMaterialTier.CORACONIC)
      .withSlot(
        1,
        new aestastel.coraconic.common.suite.InstalledAugmentEntry(augId, true)
      );
    var encoded = aestastel.coraconic.common.suite.EquipmentSuiteData.CODEC
      .encodeStart(net.minecraft.nbt.NbtOps.INSTANCE, original)
      .getOrThrow();
    var decoded = aestastel.coraconic.common.suite.EquipmentSuiteData.CODEC
      .parse(net.minecraft.nbt.NbtOps.INSTANCE, encoded)
      .getOrThrow();
    var upgraded = decoded.upgradedTo(
      aestastel.coraconic.common.suite.SuiteMaterialTier.EMBERACONIC
    );
    helper.assertTrue(
      decoded.maxSlots() == 4 &&
        decoded.getSlot(0).isEmpty() &&
        decoded.getSlot(1).isPresent() &&
        decoded.getSlot(1).get().augmentId().equals(augId) &&
        upgraded.maxSlots() == 12 &&
        upgraded.getSlot(1).isPresent() &&
        upgraded.getSlot(1).get().augmentId().equals(augId) &&
        upgraded.getSlot(11).isEmpty(),
      "EquipmentSuiteData must round-trip via NBT and preserve slot indices on upgrade"
    );

    helper.succeed();
  }

  @GameTest(
    templateNamespace = TEMPLATE_NAMESPACE,
    template = TEMPLATE,
    timeoutTicks = 80
  )
  public void suiteSystemPhase2InstallerCoreUpgradeAndUninstall(
    GameTestHelper helper
  ) {
    ServerLevel level = helper.getLevel();
    BlockPos pos = helper.absolutePos(new BlockPos(2, 2, 2));
    level.setBlock(pos, ModBlocks.SYSTEM_INSTALLER.get().defaultBlockState(), 3);
    var installer = (aestastel.coraconic.common.blockentity.SystemInstallerBlockEntity) level
      .getBlockEntity(pos);

    // 验证相对面能量输入与阻断切换
    var capIn = level.getCapability(Capabilities.EnergyStorage.BLOCK, pos, Direction.UP);
    helper.assertTrue(
      capIn != null && capIn.receiveEnergy(10000, false) == 10000,
      "SystemInstaller must accept FE on default INPUT face"
    );
    installer.setFaceMode(Direction.UP, EnergyFaceMode.BLOCKED);
    var capBlocked = level.getCapability(Capabilities.EnergyStorage.BLOCK, pos, Direction.UP);
    helper.assertTrue(
      capBlocked == null || !capBlocked.canReceive(),
      "BLOCKED face must reject FE"
    );

    // 1. 首次安装核龙主系统（60t, 12,000 FE）
    installer.setEnergyStored(200_000L);
    installer.setItem(
      aestastel.coraconic.common.blockentity.SystemInstallerBlockEntity.SLOT_EQUIPMENT,
      new ItemStack(net.minecraft.world.item.Items.DIAMOND_PICKAXE)
    );
    installer.setItem(
      aestastel.coraconic.common.blockentity.SystemInstallerBlockEntity.SLOT_CORE_KIT,
      new ItemStack(ModItems.CORACONIC_SUITE_KIT.get(), 2)
    );
    for (int t = 0; t < 60; t++) {
      installer.tick();
    }
    ItemStack eq = installer.getItem(
      aestastel.coraconic.common.blockentity.SystemInstallerBlockEntity.SLOT_EQUIPMENT
    );
    var suite1 = eq.get(
      aestastel.coraconic.common.item.ModDataComponents.EQUIPMENT_SUITE.get()
    );
    helper.assertTrue(
      suite1 != null &&
        suite1.coreTier() == aestastel.coraconic.common.suite.SuiteMaterialTier.CORACONIC &&
        installer.getEnergyStoredLong() == 188_000L &&
        installer.getItem(
          aestastel.coraconic.common.blockentity.SystemInstallerBlockEntity.SLOT_CORE_KIT
        ).getCount() == 1,
      "Coraconic core install must spend 12,000 FE over 60 ticks and consume 1 kit"
    );

    // 2. 同阶拦截
    installer.tick();
    helper.assertTrue(
      installer.getStatusCode() ==
        aestastel.coraconic.common.blockentity.SystemInstallerBlockEntity.STATUS_SAME_OR_LOWER_TIER &&
        installer.getProgress() == 0,
      "Same or lower core kit must be blocked without starting progress"
    );

    // 3. 在 1 号增强槽写入占位增强，测试高阶覆盖升级与返还槽满暂停
    var dummyAugId = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
      CoraconicTech.MODID,
      "test_upgrade_preserve_aug"
    );
    eq.set(
      aestastel.coraconic.common.item.ModDataComponents.EQUIPMENT_SUITE.get(),
      suite1.withSlot(
        1,
        new aestastel.coraconic.common.suite.InstalledAugmentEntry(dummyAugId, true)
      )
    );
    installer.setItem(
      aestastel.coraconic.common.blockentity.SystemInstallerBlockEntity.SLOT_CORE_KIT,
      new ItemStack(ModItems.AVIRACONIC_SUITE_KIT.get(), 1)
    );
    installer.setItem(
      aestastel.coraconic.common.blockentity.SystemInstallerBlockEntity.SLOT_RETURN,
      new ItemStack(ModItems.EMBERACONIC_SUITE_KIT.get(), 1)
    );
    installer.tick();
    helper.assertTrue(
      installer.getStatusCode() ==
        aestastel.coraconic.common.blockentity.SystemInstallerBlockEntity.STATUS_RETURN_FULL &&
        installer.getProgress() == 0,
      "Full incompatible return slot must pause upgrade without consuming kit"
    );

    // 清空返还槽后完成核龙 -> 腾龙升级（100t, 50,000 FE）
    installer.setItem(
      aestastel.coraconic.common.blockentity.SystemInstallerBlockEntity.SLOT_RETURN,
      ItemStack.EMPTY
    );
    for (int t = 0; t < 100; t++) {
      installer.tick();
    }
    var suite2 = eq.get(
      aestastel.coraconic.common.item.ModDataComponents.EQUIPMENT_SUITE.get()
    );
    ItemStack returned = installer.getItem(
      aestastel.coraconic.common.blockentity.SystemInstallerBlockEntity.SLOT_RETURN
    );
    helper.assertTrue(
      suite2 != null &&
        suite2.coreTier() == aestastel.coraconic.common.suite.SuiteMaterialTier.AVIRACONIC &&
        suite2.maxSlots() == 8 &&
        suite2.getSlot(1).isPresent() &&
        suite2.getSlot(1).get().augmentId().equals(dummyAugId) &&
        returned.is(ModItems.CORACONIC_SUITE_KIT.get()) &&
        returned.getCount() == 1,
      "Upgrade must preserve installed augments, expand to 4 slots, and return old Coraconic kit"
    );

    // 4. 仍有增强系统时禁止直接卸载主系统
    helper.assertTrue(
      !installer.tryUninstallCore() &&
        installer.getStatusCode() ==
          aestastel.coraconic.common.blockentity.SystemInstallerBlockEntity.STATUS_UNINSTALL_BLOCKED_AUGMENTS,
      "Uninstall must be blocked while augments are still installed"
    );

    // 5. 移除增强并清空返还槽后，成功无损卸载主系统并退还腾龙套件
    eq.set(
      aestastel.coraconic.common.item.ModDataComponents.EQUIPMENT_SUITE.get(),
      suite2.withSlot(1, null)
    );
    installer.setItem(
      aestastel.coraconic.common.blockentity.SystemInstallerBlockEntity.SLOT_RETURN,
      ItemStack.EMPTY
    );
    helper.assertTrue(
      installer.tryUninstallCore() &&
        eq.get(aestastel.coraconic.common.item.ModDataComponents.EQUIPMENT_SUITE.get()) == null &&
        installer.getItem(
          aestastel.coraconic.common.blockentity.SystemInstallerBlockEntity.SLOT_RETURN
        ).is(ModItems.AVIRACONIC_SUITE_KIT.get()),
      "Uninstall must remove EQUIPMENT_SUITE component and return Aviraconic kit"
    );

    helper.succeed();
  }

  @GameTest(
    templateNamespace = TEMPLATE_NAMESPACE,
    template = TEMPLATE,
    timeoutTicks = 80
  )
  public void suiteSystemPhase3MirrorSlotsValidationAndSafety(
    GameTestHelper helper
  ) {
    ServerLevel level = helper.getLevel();
    BlockPos pos = helper.absolutePos(new BlockPos(3, 2, 3));
    level.setBlock(pos, ModBlocks.SYSTEM_INSTALLER.get().defaultBlockState(), 3);
    var installer = (aestastel.coraconic.common.blockentity.SystemInstallerBlockEntity) level
      .getBlockEntity(pos);

    var augAId = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
      CoraconicTech.MODID,
      "test_mirror_aug_a"
    );
    var augBId = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
      CoraconicTech.MODID,
      "test_mirror_aug_b"
    );
    aestastel.coraconic.common.suite.SuiteAugment augA =
      new aestastel.coraconic.common.suite.SuiteAugment() {
        @Override
        public net.minecraft.resources.ResourceLocation id() {
          return augAId;
        }

        @Override
        public java.util.Set<aestastel.coraconic.common.suite.SuiteTargetCategory> supportedCategories() {
          return java.util.Set.of(
            aestastel.coraconic.common.suite.SuiteTargetCategory.TOOL
          );
        }

        @Override
        public aestastel.coraconic.common.suite.SuiteMaterialTier minCoreTier() {
          return aestastel.coraconic.common.suite.SuiteMaterialTier.CORACONIC;
        }

        @Override
        public String conflictGroup() {
          return "test_conflict";
        }
      };
    aestastel.coraconic.common.suite.SuiteAugment augB =
      new aestastel.coraconic.common.suite.SuiteAugment() {
        @Override
        public net.minecraft.resources.ResourceLocation id() {
          return augBId;
        }

        @Override
        public java.util.Set<aestastel.coraconic.common.suite.SuiteTargetCategory> supportedCategories() {
          return java.util.Set.of(
            aestastel.coraconic.common.suite.SuiteTargetCategory.TOOL
          );
        }

        @Override
        public aestastel.coraconic.common.suite.SuiteMaterialTier minCoreTier() {
          return aestastel.coraconic.common.suite.SuiteMaterialTier.AVIRACONIC;
        }

        @Override
        public String conflictGroup() {
          return "test_conflict";
        }
      };

    aestastel.coraconic.common.suite.SuiteAugmentRegistry.register(
      augA,
      net.minecraft.world.item.Items.AMETHYST_SHARD
    );
    aestastel.coraconic.common.suite.SuiteAugmentRegistry.register(
      augB,
      net.minecraft.world.item.Items.ECHO_SHARD
    );
    try {
      ItemStack pick = new ItemStack(net.minecraft.world.item.Items.DIAMOND_PICKAXE);
      pick.set(
        aestastel.coraconic.common.item.ModDataComponents.EQUIPMENT_SUITE.get(),
        aestastel.coraconic.common.suite.EquipmentSuiteData.empty(
          aestastel.coraconic.common.suite.SuiteMaterialTier.CORACONIC
        )
      );
      installer.setItem(
        aestastel.coraconic.common.blockentity.SystemInstallerBlockEntity.SLOT_EQUIPMENT,
        pick
      );

      Player player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
      var menu = new aestastel.coraconic.common.menu.SystemInstallerMenu(
        1,
        player.getInventory(),
        installer
      );

      var mirror0 = menu.slots.get(
        aestastel.coraconic.common.menu.SystemInstallerMenu.SLOT_AUGMENT_START
      );
      var mirror1 = menu.slots.get(
        aestastel.coraconic.common.menu.SystemInstallerMenu.SLOT_AUGMENT_START + 1
      );
      var mirrorLocked = menu.slots.get(
        aestastel.coraconic.common.menu.SystemInstallerMenu.SLOT_AUGMENT_START + 4
      );

      ItemStack stackA = new ItemStack(net.minecraft.world.item.Items.AMETHYST_SHARD);
      ItemStack stackB = new ItemStack(net.minecraft.world.item.Items.ECHO_SHARD);

      // 槽位 4 在核龙主系统（4 槽）下必须锁定；augB 需要腾龙等级必须被拒绝
      helper.assertTrue(
        mirror0.mayPlace(stackA) &&
          !mirrorLocked.mayPlace(stackA) &&
          !mirror0.mayPlace(stackB),
        "Mirror slots must enforce dynamic slot lock and minCoreTier"
      );

      // 写入镜像槽 0 后立即同步到装备组件，并拦截重复/互斥组
      mirror0.set(stackA.copy());
      helper.assertTrue(
        mirror0.getItem().is(net.minecraft.world.item.Items.AMETHYST_SHARD) &&
          !mirror1.mayPlace(stackA) &&
          aestastel.coraconic.common.suite.SuiteCompatibility.validateAugmentInstall(
            pick,
            1,
            stackA,
            false
          ) == aestastel.coraconic.common.suite.SuiteValidationResult.DUPLICATE_LIMIT,
        "Mirror slot placement must mutate equipment component immediately and enforce duplicate limit"
      );

      // 升级到腾龙后解锁槽位 2，但同互斥组的 augB 仍被拦截
      pick.set(
        aestastel.coraconic.common.item.ModDataComponents.EQUIPMENT_SUITE.get(),
        pick.get(aestastel.coraconic.common.item.ModDataComponents.EQUIPMENT_SUITE.get())
          .upgradedTo(aestastel.coraconic.common.suite.SuiteMaterialTier.AVIRACONIC)
      );
      helper.assertTrue(
        menu.getUnlockedAugmentSlots() == 8 &&
          aestastel.coraconic.common.suite.SuiteCompatibility.validateAugmentInstall(
            pick,
            4,
            stackB,
            false
          ) == aestastel.coraconic.common.suite.SuiteValidationResult.CONFLICT_GROUP,
        "Aviraconic upgrade must unlock 8 mirror slots while enforcing conflictGroup"
      );

      // 取走装备后镜像槽立刻归空（无独立副本防刷物），放回装备后恢复显示，随后可正常取出增强
      ItemStack removedPick = installer.removeItem(
        aestastel.coraconic.common.blockentity.SystemInstallerBlockEntity.SLOT_EQUIPMENT,
        1
      );
      helper.assertTrue(
        mirror0.getItem().isEmpty() && menu.getUnlockedAugmentSlots() == 0,
        "Removing equipment must immediately clear mirror slots with zero duplication"
      );
      installer.setItem(
        aestastel.coraconic.common.blockentity.SystemInstallerBlockEntity.SLOT_EQUIPMENT,
        removedPick
      );
      ItemStack extracted = mirror0.remove(1);
      helper.assertTrue(
        extracted.is(net.minecraft.world.item.Items.AMETHYST_SHARD) &&
          mirror0.getItem().isEmpty() &&
          !removedPick
            .get(aestastel.coraconic.common.item.ModDataComponents.EQUIPMENT_SUITE.get())
            .hasAnyAugment(),
        "Extracting from mirror slot must return augment item and remove entry from equipment"
      );
    } finally {
      aestastel.coraconic.common.suite.SuiteAugmentRegistry.unregister(augAId);
      aestastel.coraconic.common.suite.SuiteAugmentRegistry.unregister(augBId);
    }

    helper.succeed();
  }

  @GameTest(
    templateNamespace = TEMPLATE_NAMESPACE,
    template = TEMPLATE,
    timeoutTicks = 80
  )
  public void suiteSystemDamageBoostModuleStackingAndAttribute(
    GameTestHelper helper
  ) {
    ServerLevel level = helper.getLevel();
    BlockPos pos = helper.absolutePos(new BlockPos(4, 2, 4));
    level.setBlock(pos, ModBlocks.SYSTEM_INSTALLER.get().defaultBlockState(), 3);
    var installer = (aestastel.coraconic.common.blockentity.SystemInstallerBlockEntity) level
      .getBlockEntity(pos);

    ItemStack sword = new ItemStack(net.minecraft.world.item.Items.DIAMOND_SWORD);
    sword.set(
      aestastel.coraconic.common.item.ModDataComponents.EQUIPMENT_SUITE.get(),
      aestastel.coraconic.common.suite.EquipmentSuiteData.empty(
        aestastel.coraconic.common.suite.SuiteMaterialTier.CORACONIC
      )
    );
    ItemStack chest = new ItemStack(net.minecraft.world.item.Items.DIAMOND_CHESTPLATE);
    chest.set(
      aestastel.coraconic.common.item.ModDataComponents.EQUIPMENT_SUITE.get(),
      aestastel.coraconic.common.suite.EquipmentSuiteData.empty(
        aestastel.coraconic.common.suite.SuiteMaterialTier.EMBERACONIC
      )
    );

    ItemStack mk1 = new ItemStack(ModItems.DAMAGE_BOOST_MODULE_1.get(), 16);
    ItemStack mk2 = new ItemStack(ModItems.DAMAGE_BOOST_MODULE_2.get(), 16);
    ItemStack mk3 = new ItemStack(ModItems.DAMAGE_BOOST_MODULE_3.get(), 16);

    // 1. 等级与装备分类校验：核龙主系统仅能装一型；防具拒绝安装伤害提升模块
    helper.assertTrue(
      aestastel.coraconic.common.suite.SuiteCompatibility.validateAugmentInstall(
        sword,
        0,
        mk1,
        false
      ).isOk() &&
        aestastel.coraconic.common.suite.SuiteCompatibility.validateAugmentInstall(
          sword,
          0,
          mk2,
          false
        ) == aestastel.coraconic.common.suite.SuiteValidationResult.TIER_TOO_LOW &&
        aestastel.coraconic.common.suite.SuiteCompatibility.validateAugmentInstall(
          chest,
          0,
          mk3,
          false
        ) == aestastel.coraconic.common.suite.SuiteValidationResult.CATEGORY_MISMATCH,
      "Damage boost modules must enforce tier requirement and reject armor"
    );

    // 2. 升级到烬龙主系统后，通过镜像槽叠加安装 16 个三型模块，校验 +80 攻击伤害与互斥限制
    sword.set(
      aestastel.coraconic.common.item.ModDataComponents.EQUIPMENT_SUITE.get(),
      aestastel.coraconic.common.suite.EquipmentSuiteData.empty(
        aestastel.coraconic.common.suite.SuiteMaterialTier.EMBERACONIC
      )
    );
    installer.setItem(
      aestastel.coraconic.common.blockentity.SystemInstallerBlockEntity.SLOT_EQUIPMENT,
      sword
    );
    Player player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
    var menu = new aestastel.coraconic.common.menu.SystemInstallerMenu(
      2,
      player.getInventory(),
      installer
    );
    var mirror0 = menu.slots.get(
      aestastel.coraconic.common.menu.SystemInstallerMenu.SLOT_AUGMENT_START
    );
    var mirror1 = menu.slots.get(
      aestastel.coraconic.common.menu.SystemInstallerMenu.SLOT_AUGMENT_START + 1
    );

    mirror0.set(new ItemStack(ModItems.DAMAGE_BOOST_MODULE_3.get(), 16));
    helper.assertTrue(
      mirror0.getItem().is(ModItems.DAMAGE_BOOST_MODULE_3.get()) &&
        mirror0.getItem().getCount() == 16 &&
        !mirror0.mayPlace(new ItemStack(ModItems.DAMAGE_BOOST_MODULE_3.get(), 1)) &&
        !mirror1.mayPlace(new ItemStack(ModItems.DAMAGE_BOOST_MODULE_1.get(), 1)),
      "Mirror slot must cap at 16 and block installing another damage boost tier in another slot"
    );

    // 验证攻击伤害属性加成（16 × 5 = +80.0）
    double baseSwordDmg = 0.0D;
    double boostedSwordDmg = 0.0D;
    ItemStack plainSword = new ItemStack(net.minecraft.world.item.Items.DIAMOND_SWORD);
    for (var entry : plainSword.getAttributeModifiers().modifiers()) {
      if (entry.attribute().equals(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE)) {
        baseSwordDmg += entry.modifier().amount();
      }
    }
    int swordAttackModCount = 0;
    boolean usesBaseAttackId = false;
    for (var entry : sword.getAttributeModifiers().modifiers()) {
      if (entry.attribute().equals(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE)) {
        boostedSwordDmg += entry.modifier().amount();
        swordAttackModCount++;
        if (entry.modifier().is(net.minecraft.world.item.Item.BASE_ATTACK_DAMAGE_ID)) {
          usesBaseAttackId = true;
        }
      }
    }
    helper.assertTrue(
      swordAttackModCount == 1 &&
        usesBaseAttackId &&
        Math.abs((boostedSwordDmg - baseSwordDmg) - 80.0D) < 0.001D,
      "16x Damage Boost Mk.III must merge +80.0 into vanilla BASE_ATTACK_DAMAGE_ID (delta=" +
        (boostedSwordDmg - baseSwordDmg) +
        ")"
    );

    // 验证部分取出（取 6 个剩 10 个，对应 +50.0）
    ItemStack partial = mirror0.remove(6);
    double partialDmg = 0.0D;
    for (var entry : sword.getAttributeModifiers().modifiers()) {
      if (entry.attribute().equals(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE)) {
        partialDmg += entry.modifier().amount();
      }
    }
    helper.assertTrue(
      partial.getCount() == 6 &&
        mirror0.getItem().getCount() == 10 &&
        Math.abs((partialDmg - baseSwordDmg) - 50.0D) < 0.001D,
      "Removing 6 modules must leave 10 modules and +50.0 attack damage"
    );

    // 验证工具（钻石镐）同样支持安装一型模块（16 × 2 = +32.0）
    ItemStack pick = new ItemStack(net.minecraft.world.item.Items.DIAMOND_PICKAXE);
    pick.set(
      aestastel.coraconic.common.item.ModDataComponents.EQUIPMENT_SUITE.get(),
      aestastel.coraconic.common.suite.EquipmentSuiteData
        .empty(aestastel.coraconic.common.suite.SuiteMaterialTier.CORACONIC)
        .withSlot(
          0,
          new aestastel.coraconic.common.suite.InstalledAugmentEntry(
            aestastel.coraconic.common.suite.augment.DamageBoostAugment.MK1.id(),
            16,
            true
          )
        )
    );
    double plainPickDmg = 0.0D;
    double boostedPickDmg = 0.0D;
    for (var entry : new ItemStack(net.minecraft.world.item.Items.DIAMOND_PICKAXE)
      .getAttributeModifiers()
      .modifiers()) {
      if (entry.attribute().equals(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE)) {
        plainPickDmg += entry.modifier().amount();
      }
    }
    for (var entry : pick.getAttributeModifiers().modifiers()) {
      if (entry.attribute().equals(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE)) {
        boostedPickDmg += entry.modifier().amount();
      }
    }
    helper.assertTrue(
      Math.abs((boostedPickDmg - plainPickDmg) - 32.0D) < 0.001D,
      "16x Damage Boost Mk.I on pickaxe must add +32.0 attack damage"
    );

    // 验证动态替换 BASE_ATTACK_DAMAGE_ID 的模组武器（模拟 Mekanism 原子分解机在 NORMAL 优先级调用 replaceModifier）不会被覆盖
    java.util.function.Consumer<net.neoforged.neoforge.event.ItemAttributeModifierEvent> dynamicWeaponListener =
      ev -> {
        if (ev.getItemStack() == sword) {
          ev.replaceModifier(
            net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE,
            new net.minecraft.world.entity.ai.attributes.AttributeModifier(
              net.minecraft.world.item.Item.BASE_ATTACK_DAMAGE_ID,
              20.0D,
              net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE
            ),
            net.minecraft.world.entity.EquipmentSlotGroup.MAINHAND
          );
        }
      };
    net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(
      net.neoforged.bus.api.EventPriority.NORMAL,
      dynamicWeaponListener
    );
    double dynamicCombinedDmg = 0.0D;
    try {
      for (var entry : sword.getAttributeModifiers().modifiers()) {
        if (
          entry
            .attribute()
            .equals(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE) &&
          entry
            .modifier()
            .is(net.minecraft.world.item.Item.BASE_ATTACK_DAMAGE_ID)
        ) {
          dynamicCombinedDmg += entry.modifier().amount();
        }
      }
    } finally {
      net.neoforged.neoforge.common.NeoForge.EVENT_BUS.unregister(
        dynamicWeaponListener
      );
    }
    helper.assertTrue(
      Math.abs(dynamicCombinedDmg - 70.0D) < 0.001D,
      "LOWEST-priority suite augment must stack on top of NORMAL-priority dynamic replaceModifier (expected=70.0, actual=" +
        dynamicCombinedDmg +
        ")"
    );

    helper.succeed();
  }

  /**
   * 伤害倍增模块（一/二/三型）：验证指数曲线（上限 2×/4×/8×，最多 4 个）、
   * 与伤害提升模块共存且跨槽位顺序无关的“先加后乘”、绿色攻击力精确翻倍、互斥与动态武器兼容。
   */
  @GameTest(template = "empty")
  public static void suiteSystemDamageMultiplierModuleExponentialAndOrder(
    GameTestHelper helper
  ) {
    // 1. 验证硬编码指数查表数值
    helper.assertTrue(
      aestastel.coraconic.common.suite.augment.DamageMultiplierAugment.MK1.multiplierForCount(
        1
      ) ==
        1.19D &&
        aestastel.coraconic.common.suite.augment.DamageMultiplierAugment.MK1.multiplierForCount(
          4
        ) ==
          2.0D &&
        aestastel.coraconic.common.suite.augment.DamageMultiplierAugment.MK2.multiplierForCount(
          2
        ) ==
          2.0D &&
        aestastel.coraconic.common.suite.augment.DamageMultiplierAugment.MK2.multiplierForCount(
          4
        ) ==
          4.0D &&
        aestastel.coraconic.common.suite.augment.DamageMultiplierAugment.MK3.multiplierForCount(
          3
        ) ==
          4.76D &&
        aestastel.coraconic.common.suite.augment.DamageMultiplierAugment.MK3.multiplierForCount(
          4
        ) ==
          8.0D,
      "Damage Multiplier lookup table must match hardcoded exponential values for Mk.I/II/III"
    );

    // 2. 验证最大堆叠为 4、阶级门槛、盔甲拒绝与三型号互斥
    ItemStack mk1 = new ItemStack(ModItems.DAMAGE_MULTIPLIER_MODULE_1.get(), 4);
    ItemStack mk2 = new ItemStack(ModItems.DAMAGE_MULTIPLIER_MODULE_2.get(), 4);
    ItemStack mk3 = new ItemStack(ModItems.DAMAGE_MULTIPLIER_MODULE_3.get(), 4);
    helper.assertTrue(
      mk1.getMaxStackSize() == 4 &&
        mk2.getMaxStackSize() == 4 &&
        mk3.getMaxStackSize() == 4,
      "Damage Multiplier modules must cap stack size at 4"
    );

    ItemStack armor = new ItemStack(
      net.minecraft.world.item.Items.DIAMOND_CHESTPLATE
    );
    armor.set(
      aestastel.coraconic.common.item.ModDataComponents.EQUIPMENT_SUITE.get(),
      aestastel.coraconic.common.suite.EquipmentSuiteData.empty(
        aestastel.coraconic.common.suite.SuiteMaterialTier.EMBERACONIC
      )
    );
    helper.assertTrue(
      aestastel.coraconic.common.suite.SuiteCompatibility.validateAugmentInstall(
        armor,
        0,
        mk1,
        false
      ) ==
        aestastel.coraconic.common.suite.SuiteValidationResult.CATEGORY_MISMATCH,
      "Damage Multiplier module must be rejected on armor"
    );

    ItemStack coraconicSword = new ItemStack(
      net.minecraft.world.item.Items.DIAMOND_SWORD
    );
    coraconicSword.set(
      aestastel.coraconic.common.item.ModDataComponents.EQUIPMENT_SUITE.get(),
      aestastel.coraconic.common.suite.EquipmentSuiteData.empty(
        aestastel.coraconic.common.suite.SuiteMaterialTier.CORACONIC
      )
    );
    helper.assertTrue(
      aestastel.coraconic.common.suite.SuiteCompatibility.validateAugmentInstall(
        coraconicSword,
        0,
        mk2,
        false
      ) ==
        aestastel.coraconic.common.suite.SuiteValidationResult.TIER_TOO_LOW,
      "Damage Multiplier Mk.II must require Aviraconic core"
    );

    // 3. 验证钻石剑（面板 7 = 1 + 6）装满三型 4 个（×8）→ 面板精准翻倍至 56（BASE_ATTACK_DAMAGE_ID = 55.0）
    ItemStack sword = new ItemStack(
      net.minecraft.world.item.Items.DIAMOND_SWORD
    );
    var multEntry4 = new aestastel.coraconic.common.suite.InstalledAugmentEntry(
      aestastel.coraconic.common.suite.augment.DamageMultiplierAugment.MK3.id(),
      4,
      true
    );
    var boostEntry16 = new aestastel.coraconic.common.suite.InstalledAugmentEntry(
      aestastel.coraconic.common.suite.augment.DamageBoostAugment.MK3.id(),
      16,
      true
    );
    sword.set(
      aestastel.coraconic.common.item.ModDataComponents.EQUIPMENT_SUITE.get(),
      aestastel.coraconic.common.suite.EquipmentSuiteData
        .empty(aestastel.coraconic.common.suite.SuiteMaterialTier.EMBERACONIC)
        .withSlot(0, multEntry4)
    );

    // 同组互斥校验：已装三型时槽位 1 不允许再装一型倍增
    helper.assertTrue(
      aestastel.coraconic.common.suite.SuiteCompatibility.validateAugmentInstall(
        sword,
        1,
        mk1,
        false
      ) ==
        aestastel.coraconic.common.suite.SuiteValidationResult.CONFLICT_GROUP,
      "Damage Multiplier Mk.I/II/III must be mutually exclusive on the same weapon"
    );
    // 但允许与伤害提升模块共存
    helper.assertTrue(
      aestastel.coraconic.common.suite.SuiteCompatibility.validateAugmentInstall(
        sword,
        1,
        new ItemStack(ModItems.DAMAGE_BOOST_MODULE_3.get(), 16),
        false
      ) ==
        aestastel.coraconic.common.suite.SuiteValidationResult.OK,
      "Damage Multiplier must coexist with Damage Boost in a separate slot"
    );

    double onlyMultBase = 0.0D;
    int onlyMultCount = 0;
    for (var entry : sword.getAttributeModifiers().modifiers()) {
      if (
        entry
          .attribute()
          .equals(
            net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE
          )
      ) {
        onlyMultBase += entry.modifier().amount();
        onlyMultCount++;
      }
    }
    helper.assertTrue(
      onlyMultCount == 1 && Math.abs(onlyMultBase - 55.0D) < 0.001D,
      "Diamond sword (7) x 8 must yield BASE_ATTACK_DAMAGE_ID=55.0 (displayed 56), actual=" +
        onlyMultBase
    );

    // 4. 验证先加后乘且与槽位顺序无关：(7 + 80) × 8 = 696 → BASE_ATTACK_DAMAGE_ID = 695.0
    // 顺序 A：槽 0 固定提升，槽 1 倍增
    sword.set(
      aestastel.coraconic.common.item.ModDataComponents.EQUIPMENT_SUITE.get(),
      aestastel.coraconic.common.suite.EquipmentSuiteData
        .empty(aestastel.coraconic.common.suite.SuiteMaterialTier.EMBERACONIC)
        .withSlot(0, boostEntry16)
        .withSlot(1, multEntry4)
    );
    double orderABase = 0.0D;
    for (var entry : sword.getAttributeModifiers().modifiers()) {
      if (
        entry
          .attribute()
          .equals(
            net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE
          )
      ) {
        orderABase += entry.modifier().amount();
      }
    }

    // 顺序 B：槽 0 倍增，槽 1 固定提升
    sword.set(
      aestastel.coraconic.common.item.ModDataComponents.EQUIPMENT_SUITE.get(),
      aestastel.coraconic.common.suite.EquipmentSuiteData
        .empty(aestastel.coraconic.common.suite.SuiteMaterialTier.EMBERACONIC)
        .withSlot(0, multEntry4)
        .withSlot(1, boostEntry16)
    );
    double orderBBase = 0.0D;
    for (var entry : sword.getAttributeModifiers().modifiers()) {
      if (
        entry
          .attribute()
          .equals(
            net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE
          )
      ) {
        orderBBase += entry.modifier().amount();
      }
    }
    helper.assertTrue(
      Math.abs(orderABase - 695.0D) < 0.001D &&
        Math.abs(orderBBase - 695.0D) < 0.001D,
      "Add-then-multiply must produce 695.0 (displayed 696) regardless of slot order (A=" +
        orderABase +
        ", B=" +
        orderBBase +
        ")"
    );

    // 5. 验证动态武器（NORMAL 优先级 replaceModifier 20.0 → 面板 21，+80 → 101，×8 → 808 → BASE=807.0）
    java.util.function.Consumer<net.neoforged.neoforge.event.ItemAttributeModifierEvent> dynamicWeaponListener =
      ev -> {
        if (ev.getItemStack() == sword) {
          ev.replaceModifier(
            net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE,
            new net.minecraft.world.entity.ai.attributes.AttributeModifier(
              net.minecraft.world.item.Item.BASE_ATTACK_DAMAGE_ID,
              20.0D,
              net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE
            ),
            net.minecraft.world.entity.EquipmentSlotGroup.MAINHAND
          );
        }
      };
    net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(
      net.neoforged.bus.api.EventPriority.NORMAL,
      dynamicWeaponListener
    );
    double dynamicCombinedBase = 0.0D;
    try {
      for (var entry : sword.getAttributeModifiers().modifiers()) {
        if (
          entry
            .attribute()
            .equals(
              net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE
            ) &&
          entry
            .modifier()
            .is(net.minecraft.world.item.Item.BASE_ATTACK_DAMAGE_ID)
        ) {
          dynamicCombinedBase += entry.modifier().amount();
        }
      }
    } finally {
      net.neoforged.neoforge.common.NeoForge.EVENT_BUS.unregister(
        dynamicWeaponListener
      );
    }
    helper.assertTrue(
      Math.abs(dynamicCombinedBase - 807.0D) < 0.001D,
      "Dynamic weapon (21) + 80 then x8 must yield BASE_ATTACK_DAMAGE_ID=807.0 (actual=" +
        dynamicCombinedBase +
        ")"
    );

    helper.succeed();
  }

  /**
   * 挖掘加速模块（一/二/三型）：验证硬编码指数查表（上限 2×/4×/8×，最多 8 个）、
   * 工具与武器双适用、盔甲拒绝、三型号互斥以及 PlayerEvent.BreakSpeed（LOWEST 优先级）生效。
   */
  @GameTest(template = "empty")
  public static void suiteSystemMiningSpeedModuleExponentialAndBreakSpeed(
    GameTestHelper helper
  ) {
    // 1. 验证硬编码查表数值
    helper.assertTrue(
      aestastel.coraconic.common.suite.augment.MiningSpeedAugment.MK1.multiplierForCount(
        1
      ) ==
        1.09F &&
        aestastel.coraconic.common.suite.augment.MiningSpeedAugment.MK1.multiplierForCount(
          8
        ) ==
          2.0F &&
        aestastel.coraconic.common.suite.augment.MiningSpeedAugment.MK2.multiplierForCount(
          4
        ) ==
          2.0F &&
        aestastel.coraconic.common.suite.augment.MiningSpeedAugment.MK2.multiplierForCount(
          8
        ) ==
          4.0F &&
        aestastel.coraconic.common.suite.augment.MiningSpeedAugment.MK3.multiplierForCount(
          7
        ) ==
          6.17F &&
        aestastel.coraconic.common.suite.augment.MiningSpeedAugment.MK3.multiplierForCount(
          8
        ) ==
          8.0F,
      "Mining Speed lookup table must match hardcoded exponential values for Mk.I/II/III"
    );

    // 2. 验证最大堆叠为 8、阶级门槛、盔甲拒绝、工具与武器双适用
    ItemStack mk1 = new ItemStack(ModItems.MINING_SPEED_MODULE_1.get(), 8);
    ItemStack mk2 = new ItemStack(ModItems.MINING_SPEED_MODULE_2.get(), 8);
    ItemStack mk3 = new ItemStack(ModItems.MINING_SPEED_MODULE_3.get(), 8);
    helper.assertTrue(
      mk1.getMaxStackSize() == 8 &&
        mk2.getMaxStackSize() == 8 &&
        mk3.getMaxStackSize() == 8,
      "Mining Speed modules must cap stack size at 8"
    );

    ItemStack armor = new ItemStack(
      net.minecraft.world.item.Items.DIAMOND_CHESTPLATE
    );
    armor.set(
      aestastel.coraconic.common.item.ModDataComponents.EQUIPMENT_SUITE.get(),
      aestastel.coraconic.common.suite.EquipmentSuiteData.empty(
        aestastel.coraconic.common.suite.SuiteMaterialTier.EMBERACONIC
      )
    );
    helper.assertTrue(
      aestastel.coraconic.common.suite.SuiteCompatibility.validateAugmentInstall(
        armor,
        0,
        mk1,
        false
      ) ==
        aestastel.coraconic.common.suite.SuiteValidationResult.CATEGORY_MISMATCH,
      "Mining Speed module must be rejected on armor"
    );

    ItemStack coraconicPick = new ItemStack(
      net.minecraft.world.item.Items.DIAMOND_PICKAXE
    );
    coraconicPick.set(
      aestastel.coraconic.common.item.ModDataComponents.EQUIPMENT_SUITE.get(),
      aestastel.coraconic.common.suite.EquipmentSuiteData.empty(
        aestastel.coraconic.common.suite.SuiteMaterialTier.CORACONIC
      )
    );
    helper.assertTrue(
      aestastel.coraconic.common.suite.SuiteCompatibility.validateAugmentInstall(
        coraconicPick,
        0,
        mk2,
        false
      ) ==
        aestastel.coraconic.common.suite.SuiteValidationResult.TIER_TOO_LOW,
      "Mining Speed Mk.II must require Aviraconic core"
    );

    ItemStack sword = new ItemStack(
      net.minecraft.world.item.Items.DIAMOND_SWORD
    );
    sword.set(
      aestastel.coraconic.common.item.ModDataComponents.EQUIPMENT_SUITE.get(),
      aestastel.coraconic.common.suite.EquipmentSuiteData.empty(
        aestastel.coraconic.common.suite.SuiteMaterialTier.AVIRACONIC
      )
    );
    helper.assertTrue(
      aestastel.coraconic.common.suite.SuiteCompatibility.validateAugmentInstall(
        sword,
        0,
        mk2,
        false
      ) ==
        aestastel.coraconic.common.suite.SuiteValidationResult.OK,
      "Mining Speed module must be accepted on weapons"
    );

    // 3. 验证三型号互斥且可与伤害模块共存
    ItemStack pick = new ItemStack(
      net.minecraft.world.item.Items.DIAMOND_PICKAXE
    );
    pick.set(
      aestastel.coraconic.common.item.ModDataComponents.EQUIPMENT_SUITE.get(),
      aestastel.coraconic.common.suite.EquipmentSuiteData
        .empty(aestastel.coraconic.common.suite.SuiteMaterialTier.EMBERACONIC)
        .withSlot(
          0,
          new aestastel.coraconic.common.suite.InstalledAugmentEntry(
            aestastel.coraconic.common.suite.augment.MiningSpeedAugment.MK3.id(),
            8,
            true
          )
        )
    );
    helper.assertTrue(
      aestastel.coraconic.common.suite.SuiteCompatibility.validateAugmentInstall(
        pick,
        1,
        mk1,
        false
      ) ==
        aestastel.coraconic.common.suite.SuiteValidationResult.CONFLICT_GROUP,
      "Mining Speed Mk.I/II/III must be mutually exclusive"
    );
    helper.assertTrue(
      aestastel.coraconic.common.suite.SuiteCompatibility.validateAugmentInstall(
        pick,
        1,
        new ItemStack(ModItems.DAMAGE_BOOST_MODULE_3.get(), 1),
        false
      ) ==
        aestastel.coraconic.common.suite.SuiteValidationResult.OK,
      "Mining Speed must coexist with Damage Boost"
    );

    // 4. 验证 PlayerEvent.BreakSpeed 生效及 LOWEST 优先级叠加在 NORMAL 动态监听之后
    var player = helper.makeMockPlayer(
      net.minecraft.world.level.GameType.SURVIVAL
    );
    player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, pick);
    var breakEvent = new net.neoforged.neoforge.event.entity.player.PlayerEvent.BreakSpeed(
      player,
      net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(),
      8.0F,
      BlockPos.ZERO
    );
    net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(breakEvent);
    helper.assertTrue(
      Math.abs(breakEvent.getNewSpeed() - 64.0F) < 0.001F,
      "8x Mining Speed Mk.III must multiply break speed 8.0F -> 64.0F (actual=" +
        breakEvent.getNewSpeed() +
        ")"
    );

    java.util.function.Consumer<net.neoforged.neoforge.event.entity.player.PlayerEvent.BreakSpeed> dynamicSpeedListener =
      ev -> {
        if (ev.getEntity() == player) {
          ev.setNewSpeed(20.0F);
        }
      };
    net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(
      net.neoforged.bus.api.EventPriority.NORMAL,
      dynamicSpeedListener
    );
    float dynamicResult;
    try {
      var dynamicEvent = new net.neoforged.neoforge.event.entity.player.PlayerEvent.BreakSpeed(
        player,
        net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(),
        8.0F,
        BlockPos.ZERO
      );
      net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(dynamicEvent);
      dynamicResult = dynamicEvent.getNewSpeed();
    } finally {
      net.neoforged.neoforge.common.NeoForge.EVENT_BUS.unregister(
        dynamicSpeedListener
      );
    }
    helper.assertTrue(
      Math.abs(dynamicResult - 160.0F) < 0.001F,
      "LOWEST-priority Mining Speed must multiply after NORMAL-priority dynamic listener (20 * 8 = 160, actual=" +
        dynamicResult +
        ")"
    );

    helper.succeed();
  }

  /**
   * 攻击速度提升模块（一/二/三型）：验证单槽最多 16 个（+2/+3/+5，上限 +32/+48/+80）、
   * 合并写入原版 BASE_ATTACK_SPEED_ID、三型号互斥、与伤害/挖掘模块共存以及动态武器兼容。
   */
  @GameTest(template = "empty")
  public static void suiteSystemAttackSpeedBoostModuleStackingAndAttribute(
    GameTestHelper helper
  ) {
    ItemStack mk1 = new ItemStack(
      ModItems.ATTACK_SPEED_BOOST_MODULE_1.get(),
      16
    );
    ItemStack mk2 = new ItemStack(
      ModItems.ATTACK_SPEED_BOOST_MODULE_2.get(),
      16
    );
    ItemStack mk3 = new ItemStack(
      ModItems.ATTACK_SPEED_BOOST_MODULE_3.get(),
      16
    );
    helper.assertTrue(
      mk1.getMaxStackSize() == 16 &&
        mk2.getMaxStackSize() == 16 &&
        mk3.getMaxStackSize() == 16,
      "Attack Speed Boost modules must cap stack size at 16"
    );

    // 盔甲拒绝
    ItemStack armor = new ItemStack(
      net.minecraft.world.item.Items.DIAMOND_CHESTPLATE
    );
    armor.set(
      aestastel.coraconic.common.item.ModDataComponents.EQUIPMENT_SUITE.get(),
      aestastel.coraconic.common.suite.EquipmentSuiteData.empty(
        aestastel.coraconic.common.suite.SuiteMaterialTier.EMBERACONIC
      )
    );
    helper.assertTrue(
      aestastel.coraconic.common.suite.SuiteCompatibility.validateAugmentInstall(
        armor,
        0,
        mk1,
        false
      ) ==
        aestastel.coraconic.common.suite.SuiteValidationResult.CATEGORY_MISMATCH,
      "Attack Speed Boost module must be rejected on armor"
    );

    // 核龙主系统拒绝二型
    ItemStack coraconicSword = new ItemStack(
      net.minecraft.world.item.Items.DIAMOND_SWORD
    );
    coraconicSword.set(
      aestastel.coraconic.common.item.ModDataComponents.EQUIPMENT_SUITE.get(),
      aestastel.coraconic.common.suite.EquipmentSuiteData.empty(
        aestastel.coraconic.common.suite.SuiteMaterialTier.CORACONIC
      )
    );
    helper.assertTrue(
      aestastel.coraconic.common.suite.SuiteCompatibility.validateAugmentInstall(
        coraconicSword,
        0,
        mk2,
        false
      ) ==
        aestastel.coraconic.common.suite.SuiteValidationResult.TIER_TOO_LOW,
      "Attack Speed Boost Mk.II must require Aviraconic core"
    );

    // 钻石剑装 16× 三型 (+80.0) → 合并进单条 BASE_ATTACK_SPEED_ID
    ItemStack sword = new ItemStack(
      net.minecraft.world.item.Items.DIAMOND_SWORD
    );
    sword.set(
      aestastel.coraconic.common.item.ModDataComponents.EQUIPMENT_SUITE.get(),
      aestastel.coraconic.common.suite.EquipmentSuiteData
        .empty(aestastel.coraconic.common.suite.SuiteMaterialTier.EMBERACONIC)
        .withSlot(
          0,
          new aestastel.coraconic.common.suite.InstalledAugmentEntry(
            aestastel.coraconic.common.suite.augment.AttackSpeedBoostAugment.MK3.id(),
            16,
            true
          )
        )
    );

    // 三型号互斥，但与伤害提升共存
    helper.assertTrue(
      aestastel.coraconic.common.suite.SuiteCompatibility.validateAugmentInstall(
        sword,
        1,
        mk1,
        false
      ) ==
        aestastel.coraconic.common.suite.SuiteValidationResult.CONFLICT_GROUP,
      "Attack Speed Boost Mk.I/II/III must be mutually exclusive"
    );
    helper.assertTrue(
      aestastel.coraconic.common.suite.SuiteCompatibility.validateAugmentInstall(
        sword,
        1,
        new ItemStack(ModItems.DAMAGE_BOOST_MODULE_3.get(), 1),
        false
      ) ==
        aestastel.coraconic.common.suite.SuiteValidationResult.OK,
      "Attack Speed Boost must coexist with Damage Boost"
    );

    double plainSpeed = 0.0D;
    for (var entry : new ItemStack(net.minecraft.world.item.Items.DIAMOND_SWORD)
      .getAttributeModifiers()
      .modifiers()) {
      if (
        entry
          .attribute()
          .equals(
            net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_SPEED
          )
      ) {
        plainSpeed += entry.modifier().amount();
      }
    }
    double boostedSpeed = 0.0D;
    int speedModCount = 0;
    boolean usesBaseSpeedId = false;
    for (var entry : sword.getAttributeModifiers().modifiers()) {
      if (
        entry
          .attribute()
          .equals(
            net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_SPEED
          )
      ) {
        boostedSpeed += entry.modifier().amount();
        speedModCount++;
        if (
          entry
            .modifier()
            .is(net.minecraft.world.item.Item.BASE_ATTACK_SPEED_ID)
        ) {
          usesBaseSpeedId = true;
        }
      }
    }
    helper.assertTrue(
      speedModCount == 1 &&
        usesBaseSpeedId &&
        Math.abs((boostedSpeed - plainSpeed) - 80.0D) < 0.001D,
      "16x Attack Speed Boost Mk.III must merge +80.0 into vanilla BASE_ATTACK_SPEED_ID (delta=" +
        (boostedSpeed - plainSpeed) +
        ")"
    );

    // 验证动态武器（NORMAL 优先级 replaceModifier BASE_ATTACK_SPEED_ID = -2.0 → 叠加 +80.0 = 78.0）
    java.util.function.Consumer<net.neoforged.neoforge.event.ItemAttributeModifierEvent> dynamicSpeedListener =
      ev -> {
        if (ev.getItemStack() == sword) {
          ev.replaceModifier(
            net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_SPEED,
            new net.minecraft.world.entity.ai.attributes.AttributeModifier(
              net.minecraft.world.item.Item.BASE_ATTACK_SPEED_ID,
              -2.0D,
              net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE
            ),
            net.minecraft.world.entity.EquipmentSlotGroup.MAINHAND
          );
        }
      };
    net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(
      net.neoforged.bus.api.EventPriority.NORMAL,
      dynamicSpeedListener
    );
    double dynamicCombinedSpeed = 0.0D;
    try {
      for (var entry : sword.getAttributeModifiers().modifiers()) {
        if (
          entry
            .attribute()
            .equals(
              net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_SPEED
            ) &&
          entry
            .modifier()
            .is(net.minecraft.world.item.Item.BASE_ATTACK_SPEED_ID)
        ) {
          dynamicCombinedSpeed += entry.modifier().amount();
        }
      }
    } finally {
      net.neoforged.neoforge.common.NeoForge.EVENT_BUS.unregister(
        dynamicSpeedListener
      );
    }
    helper.assertTrue(
      Math.abs(dynamicCombinedSpeed - 78.0D) < 0.001D,
      "LOWEST-priority Attack Speed Boost must stack on top of NORMAL-priority dynamic replaceModifier (-2.0 + 80.0 = 78.0, actual=" +
        dynamicCombinedSpeed +
        ")"
    );

    helper.succeed();
  }

  /**
   * 时运抢夺模块（一/二/三型）：验证硬编码等级表（单槽上限 3/7/8，满级等效 3/9/18）、
   * 不向物品写入真实附魔、仅在结算查询时同时叠加时运与抢夺等级以及三型号互斥。
   */
  @GameTest(template = "empty")
  public static void suiteSystemFortuneLootingModuleLevelsAndNoRealEnchant(
    GameTestHelper helper
  ) {
    // 1. 验证硬编码查表与堆叠上限（3 / 7 / 8）
    helper.assertTrue(
      aestastel.coraconic.common.suite.augment.FortuneLootingAugment.MK1.bonusLevelForCount(
        1
      ) ==
        1 &&
        aestastel.coraconic.common.suite.augment.FortuneLootingAugment.MK1.bonusLevelForCount(
          3
        ) ==
          3 &&
        aestastel.coraconic.common.suite.augment.FortuneLootingAugment.MK2.bonusLevelForCount(
          6
        ) ==
          7 &&
        aestastel.coraconic.common.suite.augment.FortuneLootingAugment.MK2.bonusLevelForCount(
          7
        ) ==
          9 &&
        aestastel.coraconic.common.suite.augment.FortuneLootingAugment.MK3.bonusLevelForCount(
          7
        ) ==
          13 &&
        aestastel.coraconic.common.suite.augment.FortuneLootingAugment.MK3.bonusLevelForCount(
          8
        ) ==
          18,
      "Fortune & Looting lookup table must match hardcoded values for Mk.I/II/III"
    );

    ItemStack mk1 = new ItemStack(ModItems.FORTUNE_LOOTING_MODULE_1.get(), 3);
    ItemStack mk2 = new ItemStack(ModItems.FORTUNE_LOOTING_MODULE_2.get(), 7);
    ItemStack mk3 = new ItemStack(ModItems.FORTUNE_LOOTING_MODULE_3.get(), 8);
    helper.assertTrue(
      mk1.getMaxStackSize() == 3 &&
        mk2.getMaxStackSize() == 7 &&
        mk3.getMaxStackSize() == 8,
      "Fortune & Looting modules must cap stack sizes at 3 / 7 / 8"
    );

    // 2. 验证盔甲拒绝、阶级门槛与三型号互斥
    ItemStack armor = new ItemStack(
      net.minecraft.world.item.Items.DIAMOND_CHESTPLATE
    );
    armor.set(
      aestastel.coraconic.common.item.ModDataComponents.EQUIPMENT_SUITE.get(),
      aestastel.coraconic.common.suite.EquipmentSuiteData.empty(
        aestastel.coraconic.common.suite.SuiteMaterialTier.EMBERACONIC
      )
    );
    helper.assertTrue(
      aestastel.coraconic.common.suite.SuiteCompatibility.validateAugmentInstall(
        armor,
        0,
        mk1,
        false
      ) ==
        aestastel.coraconic.common.suite.SuiteValidationResult.CATEGORY_MISMATCH,
      "Fortune & Looting module must be rejected on armor"
    );

    ItemStack sword = new ItemStack(
      net.minecraft.world.item.Items.DIAMOND_SWORD
    );
    sword.set(
      aestastel.coraconic.common.item.ModDataComponents.EQUIPMENT_SUITE.get(),
      aestastel.coraconic.common.suite.EquipmentSuiteData
        .empty(aestastel.coraconic.common.suite.SuiteMaterialTier.EMBERACONIC)
        .withSlot(
          0,
          new aestastel.coraconic.common.suite.InstalledAugmentEntry(
            aestastel.coraconic.common.suite.augment.FortuneLootingAugment.MK3.id(),
            8,
            true
          )
        )
    );
    helper.assertTrue(
      aestastel.coraconic.common.suite.SuiteCompatibility.validateAugmentInstall(
        sword,
        1,
        mk1,
        false
      ) ==
        aestastel.coraconic.common.suite.SuiteValidationResult.CONFLICT_GROUP,
      "Fortune & Looting Mk.I/II/III must be mutually exclusive"
    );

    // 3. 验证不写入真实附魔，同时结算等级为 18（时运与抢夺均生效）
    var enchLookup = helper
      .getLevel()
      .registryAccess()
      .lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT);
    var fortuneHolder = enchLookup.getOrThrow(
      net.minecraft.world.item.enchantment.Enchantments.FORTUNE
    );
    var lootingHolder = enchLookup.getOrThrow(
      net.minecraft.world.item.enchantment.Enchantments.LOOTING
    );
    helper.assertTrue(
      !sword.isEnchanted() &&
        sword.getEnchantmentLevel(fortuneHolder) == 18 &&
        sword.getEnchantmentLevel(lootingHolder) == 18,
      "8x Fortune & Looting Mk.III must grant level 18 fortune & looting without adding real enchantments"
    );

    // 4. 验证与原版附魔叠加（真实附魔仍为 3 级，结算等级为 3 + 18 = 21 级）
    sword.enchant(fortuneHolder, 3);
    sword.enchant(lootingHolder, 3);
    var storedEnchants = sword.get(
      net.minecraft.core.component.DataComponents.ENCHANTMENTS
    );
    helper.assertTrue(
      storedEnchants != null &&
        storedEnchants.getLevel(fortuneHolder) == 3 &&
        storedEnchants.getLevel(lootingHolder) == 3 &&
        sword.getEnchantmentLevel(fortuneHolder) == 21 &&
        sword.getEnchantmentLevel(lootingHolder) == 21,
      "Fortune & Looting module must stack additively with vanilla enchantments (3 + 18 = 21) without mutating stored component"
    );

    helper.succeed();
  }

  /**
   * 伤害反射模块（一/二/三型，护甲专属）：验证硬编码指数查表（上限 40%/60%/100%，最多 8 个）、
   * 仅限护甲、三型号互斥、多件护甲叠加单次结算（不被无敌帧吞掉）以及双向反伤防死循环。
   */
  @GameTest(template = "empty")
  public static void suiteSystemDamageReflectionModuleArmorStackingAndLoopGuard(
    GameTestHelper helper
  ) {
    // 1. 验证硬编码查表与堆叠上限（8）
    helper.assertTrue(
      aestastel.coraconic.common.suite.augment.DamageReflectionAugment.MK1.reflectPercentForCount(
        1
      ) ==
        4 &&
        aestastel.coraconic.common.suite.augment.DamageReflectionAugment.MK1.reflectPercentForCount(
          8
        ) ==
          40 &&
        aestastel.coraconic.common.suite.augment.DamageReflectionAugment.MK2.reflectPercentForCount(
          5
        ) ==
          23 &&
        aestastel.coraconic.common.suite.augment.DamageReflectionAugment.MK2.reflectPercentForCount(
          8
        ) ==
          60 &&
        aestastel.coraconic.common.suite.augment.DamageReflectionAugment.MK3.reflectPercentForCount(
          7
        ) ==
          74 &&
        aestastel.coraconic.common.suite.augment.DamageReflectionAugment.MK3.reflectPercentForCount(
          8
        ) ==
          100,
      "Damage Reflection lookup table must match hardcoded exponential percentages"
    );

    ItemStack mk1 = new ItemStack(ModItems.DAMAGE_REFLECTION_MODULE_1.get(), 8);
    ItemStack mk2 = new ItemStack(ModItems.DAMAGE_REFLECTION_MODULE_2.get(), 8);
    ItemStack mk3 = new ItemStack(ModItems.DAMAGE_REFLECTION_MODULE_3.get(), 8);
    helper.assertTrue(
      mk1.getMaxStackSize() == 8 &&
        mk2.getMaxStackSize() == 8 &&
        mk3.getMaxStackSize() == 8,
      "Damage Reflection modules must cap stack size at 8"
    );

    // 2. 武器与工具必须被拒绝，护甲允许安装且三型号互斥
    ItemStack sword = new ItemStack(
      net.minecraft.world.item.Items.DIAMOND_SWORD
    );
    sword.set(
      aestastel.coraconic.common.item.ModDataComponents.EQUIPMENT_SUITE.get(),
      aestastel.coraconic.common.suite.EquipmentSuiteData.empty(
        aestastel.coraconic.common.suite.SuiteMaterialTier.EMBERACONIC
      )
    );
    helper.assertTrue(
      aestastel.coraconic.common.suite.SuiteCompatibility.validateAugmentInstall(
        sword,
        0,
        mk1,
        false
      ) ==
        aestastel.coraconic.common.suite.SuiteValidationResult.CATEGORY_MISMATCH,
      "Damage Reflection must be rejected on weapons"
    );

    ItemStack helmet = new ItemStack(
      net.minecraft.world.item.Items.LEATHER_HELMET
    );
    ItemStack chest = new ItemStack(
      net.minecraft.world.item.Items.LEATHER_CHESTPLATE
    );
    var reflectMk3Full = aestastel.coraconic.common.suite.EquipmentSuiteData
      .empty(aestastel.coraconic.common.suite.SuiteMaterialTier.EMBERACONIC)
      .withSlot(
        0,
        new aestastel.coraconic.common.suite.InstalledAugmentEntry(
          aestastel.coraconic.common.suite.augment.DamageReflectionAugment.MK3.id(),
          8,
          true
        )
      );
    helmet.set(
      aestastel.coraconic.common.item.ModDataComponents.EQUIPMENT_SUITE.get(),
      reflectMk3Full
    );
    chest.set(
      aestastel.coraconic.common.item.ModDataComponents.EQUIPMENT_SUITE.get(),
      reflectMk3Full
    );
    helper.assertTrue(
      aestastel.coraconic.common.suite.SuiteCompatibility.validateAugmentInstall(
        helmet,
        1,
        mk1,
        false
      ) ==
        aestastel.coraconic.common.suite.SuiteValidationResult.CONFLICT_GROUP,
      "Damage Reflection Mk.I/II/III must be mutually exclusive on the same armor piece"
    );

    // 3. 实战验证：头盔 + 胸甲各装 8× 三型（合计 200% 反伤），攻击者造成 5.0 原始伤害 → 攻击者受到 10.0 反伤（不被无敌帧吞掉），且穿戴者自身仍受原伤
    var victim = helper.spawnWithNoFreeWill(
      net.minecraft.world.entity.EntityType.HUSK,
      new BlockPos(2, 2, 2)
    );
    var attacker = helper.spawnWithNoFreeWill(
      net.minecraft.world.entity.EntityType.HUSK,
      new BlockPos(4, 2, 2)
    );
    victim.setItemSlot(
      net.minecraft.world.entity.EquipmentSlot.HEAD,
      helmet.copy()
    );
    victim.setItemSlot(
      net.minecraft.world.entity.EquipmentSlot.CHEST,
      chest.copy()
    );
    float victimBefore = victim.getHealth();
    float attackerBefore = attacker.getHealth();

    victim.hurt(
      helper.getLevel().damageSources().mobAttack(attacker),
      5.0F
    );
    float victimAfter = victim.getHealth();
    float attackerLost = attackerBefore - attacker.getHealth();
    helper.assertTrue(
      victimAfter < victimBefore && attackerLost > 7.5F,
      "200% stacked reflection must damage attacker by ~10 (Husk base 2 armor -> ~9.2, actualLost=" +
        attackerLost +
        ") while victim still takes original damage (before=" +
        victimBefore +
        ", after=" +
        victimAfter +
        ")"
    );

    // 4. 双向反伤防死循环：攻击者也穿上满级反伤护甲，互相触发时不得递归死循环或二次反伤穿戴者
    attacker.setHealth(attacker.getMaxHealth());
    victim.setHealth(victim.getMaxHealth());
    attacker.invulnerableTime = 0;
    victim.invulnerableTime = 0;
    attacker.setItemSlot(
      net.minecraft.world.entity.EquipmentSlot.CHEST,
      chest.copy()
    );
    float victimBeforeLoopTest = victim.getHealth();
    victim.hurt(
      helper.getLevel().damageSources().mobAttack(attacker),
      4.0F
    );
    // victim 仅应承受原始 4.0（经护甲减免后 <= 4.0），绝不应被 attacker 的反伤再次扣血
    float victimLostLoopTest = victimBeforeLoopTest - victim.getHealth();
    helper.assertTrue(
      victimLostLoopTest > 0.0F && victimLostLoopTest <= 4.01F,
      "Mutual damage reflection must not bounce thorns damage back to victim (victimLost=" +
        victimLostLoopTest +
        ")"
    );

    // 5. 模拟 MekaSuit 在 LivingIncomingDamageEvent (NORMAL) 吸收全部伤害并 cancel 事件：
    // 穿戴者应无伤（0 掉血），但攻击者仍必须受到 200% 反伤
    attacker.setHealth(attacker.getMaxHealth());
    victim.setHealth(victim.getMaxHealth());
    attacker.invulnerableTime = 0;
    victim.invulnerableTime = 0;
    attacker.setItemSlot(
      net.minecraft.world.entity.EquipmentSlot.CHEST,
      ItemStack.EMPTY
    );
    java.util.function.Consumer<net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent> mekaSuitAbsorbListener =
      ev -> {
        if (ev.getEntity() == victim) {
          ev.setAmount(0.0F);
          ev.setCanceled(true);
        }
      };
    net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(
      net.neoforged.bus.api.EventPriority.NORMAL,
      mekaSuitAbsorbListener
    );
    float victimHpBeforeAbsorb = victim.getHealth();
    float attackerHpBeforeAbsorb = attacker.getHealth();
    try {
      victim.hurt(
        helper.getLevel().damageSources().mobAttack(attacker),
        5.0F
      );
    } finally {
      net.neoforged.neoforge.common.NeoForge.EVENT_BUS.unregister(
        mekaSuitAbsorbListener
      );
    }
    float attackerLostWhenAbsorbed =
      attackerHpBeforeAbsorb - attacker.getHealth();
    helper.assertTrue(
      victim.getHealth() == victimHpBeforeAbsorb &&
        attackerLostWhenAbsorbed > 7.5F,
      "Reflection must still trigger when LivingIncomingDamageEvent is canceled/absorbed by MekaSuit-style armor (victimHp=" +
        victim.getHealth() +
        ", attackerLost=" +
        attackerLostWhenAbsorbed +
        ")"
    );

    helper.succeed();
  }

  /**
   * 效果过滤模块（一/二/三型，护甲专属，单槽上限 1 个）：验证
   * 一型全清、二型保留信标/潮涌环境效果、三型仅清负面效果、多件混穿取最高型号以及已有效果清理。
   */
  @GameTest(template = "empty")
  public static void suiteSystemEffectFilterModuleThreeTiersAndHighestPrecedence(
    GameTestHelper helper
  ) {
    ItemStack mk1 = new ItemStack(ModItems.EFFECT_FILTER_MODULE_1.get(), 1);
    ItemStack mk2 = new ItemStack(ModItems.EFFECT_FILTER_MODULE_2.get(), 1);
    ItemStack mk3 = new ItemStack(ModItems.EFFECT_FILTER_MODULE_3.get(), 1);
    helper.assertTrue(
      mk1.getMaxStackSize() == 1 &&
        mk2.getMaxStackSize() == 1 &&
        mk3.getMaxStackSize() == 1,
      "Effect Filter modules must cap stack size at 1"
    );

    // 武器必须被拒绝
    ItemStack sword = new ItemStack(
      net.minecraft.world.item.Items.DIAMOND_SWORD
    );
    sword.set(
      aestastel.coraconic.common.item.ModDataComponents.EQUIPMENT_SUITE.get(),
      aestastel.coraconic.common.suite.EquipmentSuiteData.empty(
        aestastel.coraconic.common.suite.SuiteMaterialTier.EMBERACONIC
      )
    );
    helper.assertTrue(
      aestastel.coraconic.common.suite.SuiteCompatibility.validateAugmentInstall(
        sword,
        0,
        mk1,
        false
      ) ==
        aestastel.coraconic.common.suite.SuiteValidationResult.CATEGORY_MISMATCH,
      "Effect Filter must be rejected on weapons"
    );

    ItemStack helmetMk1 = new ItemStack(
      net.minecraft.world.item.Items.DIAMOND_HELMET
    );
    helmetMk1.set(
      aestastel.coraconic.common.item.ModDataComponents.EQUIPMENT_SUITE.get(),
      aestastel.coraconic.common.suite.EquipmentSuiteData
        .empty(aestastel.coraconic.common.suite.SuiteMaterialTier.CORACONIC)
        .withSlot(
          0,
          new aestastel.coraconic.common.suite.InstalledAugmentEntry(
            aestastel.coraconic.common.suite.augment.EffectFilterAugment.MK1.id(),
            1,
            true
          )
        )
    );
    ItemStack chestMk2 = new ItemStack(
      net.minecraft.world.item.Items.DIAMOND_CHESTPLATE
    );
    chestMk2.set(
      aestastel.coraconic.common.item.ModDataComponents.EQUIPMENT_SUITE.get(),
      aestastel.coraconic.common.suite.EquipmentSuiteData
        .empty(aestastel.coraconic.common.suite.SuiteMaterialTier.AVIRACONIC)
        .withSlot(
          0,
          new aestastel.coraconic.common.suite.InstalledAugmentEntry(
            aestastel.coraconic.common.suite.augment.EffectFilterAugment.MK2.id(),
            1,
            true
          )
        )
    );
    ItemStack chestMk3 = new ItemStack(
      net.minecraft.world.item.Items.DIAMOND_CHESTPLATE
    );
    chestMk3.set(
      aestastel.coraconic.common.item.ModDataComponents.EQUIPMENT_SUITE.get(),
      aestastel.coraconic.common.suite.EquipmentSuiteData
        .empty(aestastel.coraconic.common.suite.SuiteMaterialTier.EMBERACONIC)
        .withSlot(
          0,
          new aestastel.coraconic.common.suite.InstalledAugmentEntry(
            aestastel.coraconic.common.suite.augment.EffectFilterAugment.MK3.id(),
            1,
            true
          )
        )
    );

    // 同件护甲三型号互斥
    helper.assertTrue(
      aestastel.coraconic.common.suite.SuiteCompatibility.validateAugmentInstall(
        chestMk3,
        1,
        mk1,
        false
      ) ==
        aestastel.coraconic.common.suite.SuiteValidationResult.CONFLICT_GROUP,
      "Effect Filter Mk.I/II/III must be mutually exclusive on the same armor piece"
    );

    var mob = helper.spawnWithNoFreeWill(
      net.minecraft.world.entity.EntityType.HUSK,
      new BlockPos(2, 2, 2)
    );

    // 1. 一型：拦截全部状态效果（包含信标 ambient、普通正面与负面）
    mob.setItemSlot(
      net.minecraft.world.entity.EquipmentSlot.HEAD,
      helmetMk1.copy()
    );
    mob.addEffect(
      new net.minecraft.world.effect.MobEffectInstance(
        net.minecraft.world.effect.MobEffects.MOVEMENT_SPEED,
        200,
        0,
        true,
        true
      )
    );
    mob.addEffect(
      new net.minecraft.world.effect.MobEffectInstance(
        net.minecraft.world.effect.MobEffects.DIG_SPEED,
        200,
        0,
        false,
        true
      )
    );
    mob.addEffect(
      new net.minecraft.world.effect.MobEffectInstance(
        net.minecraft.world.effect.MobEffects.WEAKNESS,
        200,
        0,
        false,
        true
      )
    );
    helper.assertTrue(
      mob.getActiveEffects().isEmpty(),
      "Effect Filter Mk.I must block all effects (ambient, beneficial, harmful)"
    );

    // 2. 二型：保留信标/潮涌环境效果（ambient=true），拦截非环境正面与负面
    mob.setItemSlot(
      net.minecraft.world.entity.EquipmentSlot.HEAD,
      ItemStack.EMPTY
    );
    mob.setItemSlot(
      net.minecraft.world.entity.EquipmentSlot.CHEST,
      chestMk2.copy()
    );
    mob.addEffect(
      new net.minecraft.world.effect.MobEffectInstance(
        net.minecraft.world.effect.MobEffects.CONDUIT_POWER,
        200,
        0,
        true,
        true
      )
    );
    mob.addEffect(
      new net.minecraft.world.effect.MobEffectInstance(
        net.minecraft.world.effect.MobEffects.DIG_SPEED,
        200,
        0,
        false,
        true
      )
    );
    mob.addEffect(
      new net.minecraft.world.effect.MobEffectInstance(
        net.minecraft.world.effect.MobEffects.WEAKNESS,
        200,
        0,
        false,
        true
      )
    );
    helper.assertTrue(
      mob.hasEffect(net.minecraft.world.effect.MobEffects.CONDUIT_POWER) &&
        !mob.hasEffect(net.minecraft.world.effect.MobEffects.DIG_SPEED) &&
        !mob.hasEffect(net.minecraft.world.effect.MobEffects.WEAKNESS),
      "Effect Filter Mk.II must preserve ambient beacon/conduit effects while blocking non-ambient effects"
    );

    // 3. 三型 + 混穿一型：最高型号三型生效 → 保留正面与环境效果，仅拦截负面效果
    mob.removeAllEffects();
    mob.setItemSlot(
      net.minecraft.world.entity.EquipmentSlot.HEAD,
      helmetMk1.copy()
    );
    mob.setItemSlot(
      net.minecraft.world.entity.EquipmentSlot.CHEST,
      chestMk3.copy()
    );
    mob.addEffect(
      new net.minecraft.world.effect.MobEffectInstance(
        net.minecraft.world.effect.MobEffects.DIG_SPEED,
        200,
        0,
        false,
        true
      )
    );
    mob.addEffect(
      new net.minecraft.world.effect.MobEffectInstance(
        net.minecraft.world.effect.MobEffects.WEAKNESS,
        200,
        0,
        false,
        true
      )
    );
    helper.assertTrue(
      mob.hasEffect(net.minecraft.world.effect.MobEffects.DIG_SPEED) &&
        !mob.hasEffect(net.minecraft.world.effect.MobEffects.WEAKNESS),
      "Wearing Mk.I + Mk.III must use highest-tier Mk.III (keep beneficial, block harmful)"
    );

    // 4. 穿戴前已存在的负面效果在 purgeActiveEffects 中被清除
    mob.setItemSlot(
      net.minecraft.world.entity.EquipmentSlot.HEAD,
      ItemStack.EMPTY
    );
    mob.setItemSlot(
      net.minecraft.world.entity.EquipmentSlot.CHEST,
      ItemStack.EMPTY
    );
    mob.addEffect(
      new net.minecraft.world.effect.MobEffectInstance(
        net.minecraft.world.effect.MobEffects.WEAKNESS,
        200,
        0,
        false,
        true
      )
    );
    helper.assertTrue(
      mob.hasEffect(net.minecraft.world.effect.MobEffects.WEAKNESS),
      "Precondition: mob must have Weakness before equipping filter"
    );
    mob.setItemSlot(
      net.minecraft.world.entity.EquipmentSlot.CHEST,
      chestMk3.copy()
    );
    aestastel.coraconic.common.suite.augment.EffectFilterAugment.MK3.purgeActiveEffects(
      mob
    );
    helper.assertTrue(
      mob.hasEffect(net.minecraft.world.effect.MobEffects.DIG_SPEED) &&
        !mob.hasEffect(net.minecraft.world.effect.MobEffects.WEAKNESS),
      "Effect Filter Mk.III purgeActiveEffects must clear pre-existing harmful effects while keeping buffs"
    );

    helper.succeed();
  }

  /**
   * 耐久模块（一/二/三型，全装备通用，单槽上限 8 个）：验证硬编码指数概率表（满级 20%/2%/0.2%）、
   * 武器/工具/护甲全适用、不写入真实附魔以及实际 hurtAndBreak 结算概率生效。
   */
  @GameTest(template = "empty")
  public static void suiteSystemDurabilityModuleProbabilisticWearAndUniversalCategories(
    GameTestHelper helper
  ) {
    // 1. 验证硬编码概率表与堆叠上限（8）
    helper.assertTrue(
      aestastel.coraconic.common.suite.augment.DurabilityAugment.MK1.wearChanceForCount(
        1
      ) ==
        0.818F &&
        aestastel.coraconic.common.suite.augment.DurabilityAugment.MK1.wearChanceForCount(
          8
        ) ==
          0.200F &&
        aestastel.coraconic.common.suite.augment.DurabilityAugment.MK2.wearChanceForCount(
          8
        ) ==
          0.020F &&
        aestastel.coraconic.common.suite.augment.DurabilityAugment.MK3.wearChanceForCount(
          1
        ) ==
          0.460F &&
        aestastel.coraconic.common.suite.augment.DurabilityAugment.MK3.wearChanceForCount(
          8
        ) ==
          0.002F,
      "Durability lookup table must match hardcoded exponential wear chances"
    );

    ItemStack mk1 = new ItemStack(ModItems.DURABILITY_MODULE_1.get(), 8);
    ItemStack mk2 = new ItemStack(ModItems.DURABILITY_MODULE_2.get(), 8);
    ItemStack mk3 = new ItemStack(ModItems.DURABILITY_MODULE_3.get(), 8);
    helper.assertTrue(
      mk1.getMaxStackSize() == 8 &&
        mk2.getMaxStackSize() == 8 &&
        mk3.getMaxStackSize() == 8,
      "Durability modules must cap stack size at 8"
    );

    // 2. 验证武器、工具、护甲三类全适用，且三型号互斥
    ItemStack sword = new ItemStack(
      net.minecraft.world.item.Items.DIAMOND_SWORD
    );
    ItemStack pick = new ItemStack(
      net.minecraft.world.item.Items.DIAMOND_PICKAXE
    );
    ItemStack chest = new ItemStack(
      net.minecraft.world.item.Items.DIAMOND_CHESTPLATE
    );
    var emptyEmber = aestastel.coraconic.common.suite.EquipmentSuiteData.empty(
      aestastel.coraconic.common.suite.SuiteMaterialTier.EMBERACONIC
    );
    sword.set(
      aestastel.coraconic.common.item.ModDataComponents.EQUIPMENT_SUITE.get(),
      emptyEmber
    );
    pick.set(
      aestastel.coraconic.common.item.ModDataComponents.EQUIPMENT_SUITE.get(),
      emptyEmber
    );
    chest.set(
      aestastel.coraconic.common.item.ModDataComponents.EQUIPMENT_SUITE.get(),
      emptyEmber
    );
    helper.assertTrue(
      aestastel.coraconic.common.suite.SuiteCompatibility.validateAugmentInstall(
        sword,
        0,
        mk3,
        false
      ) ==
        aestastel.coraconic.common.suite.SuiteValidationResult.OK &&
        aestastel.coraconic.common.suite.SuiteCompatibility.validateAugmentInstall(
          pick,
          0,
          mk3,
          false
        ) ==
          aestastel.coraconic.common.suite.SuiteValidationResult.OK &&
        aestastel.coraconic.common.suite.SuiteCompatibility.validateAugmentInstall(
          chest,
          0,
          mk1,
          false
        ) ==
          aestastel.coraconic.common.suite.SuiteValidationResult.OK,
      "Durability module must be accepted on weapons, tools, and armor"
    );

    // 3. 实战验证：钻石镐装 8× 三型（0.2% 掉耐久）执行 1000 次 hurtAndBreak(1) → 损耗 < 25 且无真实附魔
    pick.set(
      aestastel.coraconic.common.item.ModDataComponents.EQUIPMENT_SUITE.get(),
      emptyEmber.withSlot(
        0,
        new aestastel.coraconic.common.suite.InstalledAugmentEntry(
          aestastel.coraconic.common.suite.augment.DurabilityAugment.MK3.id(),
          8,
          true
        )
      )
    );
    helper.assertTrue(
      aestastel.coraconic.common.suite.SuiteCompatibility.validateAugmentInstall(
        pick,
        1,
        mk1,
        false
      ) ==
        aestastel.coraconic.common.suite.SuiteValidationResult.CONFLICT_GROUP,
      "Durability Mk.I/II/III must be mutually exclusive"
    );
    for (int i = 0; i < 1000; i++) {
      pick.hurtAndBreak(1, helper.getLevel(), null, item -> {});
    }
    helper.assertTrue(
      !pick.isEnchanted() && pick.getDamageValue() < 25,
      "8x Durability Mk.III (0.2% wear) over 1000 hits must lose <25 durability without adding enchantments (actual=" +
        pick.getDamageValue() +
        ")"
    );

    // 4. 护甲实战验证：钻石胸甲装 8× 一型（20% 掉耐久）执行 1000 次 hurtAndBreak(1) → 损耗在 [120, 280]（不受原版护甲 60% 下限限制）
    chest.set(
      aestastel.coraconic.common.item.ModDataComponents.EQUIPMENT_SUITE.get(),
      emptyEmber.withSlot(
        0,
        new aestastel.coraconic.common.suite.InstalledAugmentEntry(
          aestastel.coraconic.common.suite.augment.DurabilityAugment.MK1.id(),
          8,
          true
        )
      )
    );
    for (int i = 0; i < 1000; i++) {
      chest.hurtAndBreak(1, helper.getLevel(), null, item -> {});
    }
    int chestLost = chest.getDamageValue();
    helper.assertTrue(
      !chest.isEnchanted() && chestLost >= 120 && chestLost <= 280,
      "8x Durability Mk.I (20% wear) on armor over 1000 hits must lose ~200 durability (actual=" +
        chestLost +
        ")"
    );

    helper.succeed();
  }

  /**
   * 生命提升模块（一/二/三型，护甲专属，单槽上限 10 个）：验证每个 +0.5/+1/+2 最大生命值、
   * 仅限护甲、三型号互斥、四件护甲修饰符 ID 不冲突可叠加且不添加状态效果。
   */
  @GameTest(template = "empty")
  public static void suiteSystemHealthBoostModuleArmorStackingAndAttribute(
    GameTestHelper helper
  ) {
    // 1. 验证数值与格式化、堆叠上限（10）
    helper.assertTrue(
      aestastel.coraconic.common.suite.augment.HealthBoostAugment.MK1.healthBonusForCount(
        1
      ) ==
        0.5D &&
        aestastel.coraconic.common.suite.augment.HealthBoostAugment.MK1
          .formatBonusForCount(1)
          .equals("0.5") &&
        aestastel.coraconic.common.suite.augment.HealthBoostAugment.MK1.healthBonusForCount(
          10
        ) ==
          5.0D &&
        aestastel.coraconic.common.suite.augment.HealthBoostAugment.MK1
          .formatBonusForCount(10)
          .equals("5") &&
        aestastel.coraconic.common.suite.augment.HealthBoostAugment.MK2.healthBonusForCount(
          10
        ) ==
          10.0D &&
        aestastel.coraconic.common.suite.augment.HealthBoostAugment.MK3.healthBonusForCount(
          10
        ) ==
          20.0D,
      "Health Boost bonus values and labels must match 0.5/1/2 per module up to 10"
    );

    ItemStack mk1 = new ItemStack(ModItems.HEALTH_BOOST_MODULE_1.get(), 10);
    ItemStack mk2 = new ItemStack(ModItems.HEALTH_BOOST_MODULE_2.get(), 10);
    ItemStack mk3 = new ItemStack(ModItems.HEALTH_BOOST_MODULE_3.get(), 10);
    helper.assertTrue(
      mk1.getMaxStackSize() == 10 &&
        mk2.getMaxStackSize() == 10 &&
        mk3.getMaxStackSize() == 10,
      "Health Boost modules must cap stack size at 10"
    );

    // 2. 武器必须被拒绝，护甲允许安装且三型号互斥
    ItemStack sword = new ItemStack(
      net.minecraft.world.item.Items.DIAMOND_SWORD
    );
    sword.set(
      aestastel.coraconic.common.item.ModDataComponents.EQUIPMENT_SUITE.get(),
      aestastel.coraconic.common.suite.EquipmentSuiteData.empty(
        aestastel.coraconic.common.suite.SuiteMaterialTier.EMBERACONIC
      )
    );
    helper.assertTrue(
      aestastel.coraconic.common.suite.SuiteCompatibility.validateAugmentInstall(
        sword,
        0,
        mk1,
        false
      ) ==
        aestastel.coraconic.common.suite.SuiteValidationResult.CATEGORY_MISMATCH,
      "Health Boost must be rejected on weapons"
    );

    ItemStack helmet = new ItemStack(
      net.minecraft.world.item.Items.DIAMOND_HELMET
    );
    ItemStack chest = new ItemStack(
      net.minecraft.world.item.Items.DIAMOND_CHESTPLATE
    );
    var healthMk3Full = aestastel.coraconic.common.suite.EquipmentSuiteData
      .empty(aestastel.coraconic.common.suite.SuiteMaterialTier.EMBERACONIC)
      .withSlot(
        0,
        new aestastel.coraconic.common.suite.InstalledAugmentEntry(
          aestastel.coraconic.common.suite.augment.HealthBoostAugment.MK3.id(),
          10,
          true
        )
      );
    helmet.set(
      aestastel.coraconic.common.item.ModDataComponents.EQUIPMENT_SUITE.get(),
      healthMk3Full
    );
    chest.set(
      aestastel.coraconic.common.item.ModDataComponents.EQUIPMENT_SUITE.get(),
      healthMk3Full
    );
    helper.assertTrue(
      aestastel.coraconic.common.suite.SuiteCompatibility.validateAugmentInstall(
        helmet,
        1,
        mk1,
        false
      ) ==
        aestastel.coraconic.common.suite.SuiteValidationResult.CONFLICT_GROUP,
      "Health Boost Mk.I/II/III must be mutually exclusive on the same armor piece"
    );

    // 3. 实战验证：头盔 (+20) + 胸甲 (+20) 穿戴在实体上叠加至 +40 最大生命值（20 -> 60），且无任何状态效果
    var mob = helper.spawnWithNoFreeWill(
      net.minecraft.world.entity.EntityType.HUSK,
      new BlockPos(2, 2, 2)
    );
    double baseMaxHp = mob.getMaxHealth();
    mob.setItemSlot(
      net.minecraft.world.entity.EquipmentSlot.HEAD,
      helmet.copy()
    );
    mob.setItemSlot(
      net.minecraft.world.entity.EquipmentSlot.CHEST,
      chest.copy()
    );
    // 触发装备属性刷新
    mob.tick();
    double boostedMaxHp = mob.getMaxHealth();
    helper.assertTrue(
      mob.getActiveEffects().isEmpty() &&
        Math.abs((boostedMaxHp - baseMaxHp) - 40.0D) < 0.001D,
      "Helmet + Chestplate with 10x Health Boost Mk.III must stack +40.0 max health with no status effects (delta=" +
        (boostedMaxHp - baseMaxHp) +
        ")"
    );

    helper.succeed();
  }

  /**
   * 系统安装器机器升级插件测试：验证支持运行速度、能量存储与能量消耗三类插件，拒绝批处理/回填/凝固插件，
   * 并验证 8× 储能将容量扩至 6.4M FE，8× 速度 + 8× 能耗将核龙主系统安装缩短至 3 tick / 1,200 FE。
   */
  @GameTest(template = "empty")
  public static void suiteSystemInstallerUpgradesSpeedStorageAndEfficiency(
    GameTestHelper helper
  ) {
    ServerLevel level = helper.getLevel();
    BlockPos pos = helper.absolutePos(new BlockPos(2, 2, 2));
    level.setBlock(
      pos,
      ModBlocks.SYSTEM_INSTALLER.get().defaultBlockState(),
      3
    );
    var be = level.getBlockEntity(pos);
    helper.assertTrue(
      be instanceof aestastel.coraconic.common.blockentity.SystemInstallerBlockEntity,
      "SystemInstallerBlockEntity must exist"
    );
    var installer =
      (aestastel.coraconic.common.blockentity.SystemInstallerBlockEntity) be;

    // 1. 支持性校验
    helper.assertTrue(
      installer.supportsUpgrade(
        aestastel.coraconic.common.machine.upgrade.MachineUpgradeType.SPEED
      ) &&
        installer.supportsUpgrade(
          aestastel.coraconic.common.machine.upgrade.MachineUpgradeType.ENERGY_STORAGE
        ) &&
        installer.supportsUpgrade(
          aestastel.coraconic.common.machine.upgrade.MachineUpgradeType.ENERGY_CONSUMPTION
        ) &&
        !installer.supportsUpgrade(
          aestastel.coraconic.common.machine.upgrade.MachineUpgradeType.BATCH
        ) &&
        !installer.supportsUpgrade(
          aestastel.coraconic.common.machine.upgrade.MachineUpgradeType.BACKFILL
        ) &&
        !installer.supportsUpgrade(
          aestastel.coraconic.common.machine.upgrade.MachineUpgradeType.SOLIDIFICATION
        ),
      "System Installer must support SPEED, ENERGY_STORAGE, ENERGY_CONSUMPTION only"
    );

    // 2. 8× 储能插件：640k -> 6.4M FE
    installer
      .getUpgradeHolder()
      .setCount(
        aestastel.coraconic.common.machine.upgrade.MachineUpgradeType.ENERGY_STORAGE,
        8
      );
    helper.assertTrue(
      installer.getCapacity() == 6_400_000L,
      "8x ENERGY_STORAGE must expand System Installer capacity to 6,400,000 FE (actual=" +
        installer.getCapacity() +
        ")"
    );

    // 3. 8× 速度 + 8× 能耗：核龙主系统（基础 60t / 12,000 FE）→ 3t / 1,200 FE
    installer
      .getUpgradeHolder()
      .setCount(
        aestastel.coraconic.common.machine.upgrade.MachineUpgradeType.SPEED,
        8
      );
    installer
      .getUpgradeHolder()
      .setCount(
        aestastel.coraconic.common.machine.upgrade.MachineUpgradeType.ENERGY_CONSUMPTION,
        8
      );
    installer.setEnergyStored(10_000L);
    ItemStack sword = new ItemStack(
      net.minecraft.world.item.Items.DIAMOND_SWORD
    );
    installer.setItem(
      aestastel.coraconic.common.blockentity.SystemInstallerBlockEntity.SLOT_EQUIPMENT,
      sword
    );
    installer.setItem(
      aestastel.coraconic.common.blockentity.SystemInstallerBlockEntity.SLOT_CORE_KIT,
      new ItemStack(ModItems.CORACONIC_SUITE_KIT.get(), 1)
    );
    for (int t = 0; t < 3; t++) {
      installer.tick();
    }
    long spent = 10_000L - installer.getEnergyStoredLong();
    var installedSuite = installer
      .getItem(
        aestastel.coraconic.common.blockentity.SystemInstallerBlockEntity.SLOT_EQUIPMENT
      )
      .get(aestastel.coraconic.common.item.ModDataComponents.EQUIPMENT_SUITE.get());
    helper.assertTrue(
      installedSuite != null &&
        installedSuite.coreTier() ==
          aestastel.coraconic.common.suite.SuiteMaterialTier.CORACONIC &&
        spent == 1_200L,
      "8x SPEED + 8x ENERGY_CONSUMPTION must complete Coraconic install in 3 ticks using 1,200 FE (spent=" +
        spent +
        ")"
    );

    helper.succeed();
  }

  /**
   * 触及距离模块（一/二/三型，武器/工具专属，单槽上限 4 个）：验证每个 +0.5/+0.75/+1.5 格、
   * 仅限武器/工具、三型号互斥以及 BLOCK_INTERACTION_RANGE 与 ENTITY_INTERACTION_RANGE 双属性生效。
   */
  @GameTest(template = "empty")
  public static void suiteSystemReachExtensionModuleStackingAndAttributes(
    GameTestHelper helper
  ) {
    // 1. 验证数值与格式化、堆叠上限（4）
    helper.assertTrue(
      aestastel.coraconic.common.suite.augment.ReachExtensionAugment.MK1.reachBonusForCount(
        1
      ) ==
        0.5D &&
        aestastel.coraconic.common.suite.augment.ReachExtensionAugment.MK1
          .formatBonusForCount(4)
          .equals("2") &&
        aestastel.coraconic.common.suite.augment.ReachExtensionAugment.MK2.reachBonusForCount(
          1
        ) ==
          0.75D &&
        aestastel.coraconic.common.suite.augment.ReachExtensionAugment.MK2
          .formatBonusForCount(3)
          .equals("2.25") &&
        aestastel.coraconic.common.suite.augment.ReachExtensionAugment.MK2.reachBonusForCount(
          4
        ) ==
          3.0D &&
        aestastel.coraconic.common.suite.augment.ReachExtensionAugment.MK3.reachBonusForCount(
          1
        ) ==
          1.5D &&
        aestastel.coraconic.common.suite.augment.ReachExtensionAugment.MK3.reachBonusForCount(
          4
        ) ==
          6.0D,
      "Reach Extension values and labels must match +0.5/+0.75/+1.5 per module up to 4"
    );

    ItemStack mk1 = new ItemStack(ModItems.REACH_EXTENSION_MODULE_1.get(), 4);
    ItemStack mk2 = new ItemStack(ModItems.REACH_EXTENSION_MODULE_2.get(), 4);
    ItemStack mk3 = new ItemStack(ModItems.REACH_EXTENSION_MODULE_3.get(), 4);
    helper.assertTrue(
      mk1.getMaxStackSize() == 4 &&
        mk2.getMaxStackSize() == 4 &&
        mk3.getMaxStackSize() == 4,
      "Reach Extension modules must cap stack size at 4"
    );

    // 2. 护甲必须被拒绝
    ItemStack armor = new ItemStack(
      net.minecraft.world.item.Items.DIAMOND_CHESTPLATE
    );
    armor.set(
      aestastel.coraconic.common.item.ModDataComponents.EQUIPMENT_SUITE.get(),
      aestastel.coraconic.common.suite.EquipmentSuiteData.empty(
        aestastel.coraconic.common.suite.SuiteMaterialTier.EMBERACONIC
      )
    );
    helper.assertTrue(
      aestastel.coraconic.common.suite.SuiteCompatibility.validateAugmentInstall(
        armor,
        0,
        mk1,
        false
      ) ==
        aestastel.coraconic.common.suite.SuiteValidationResult.CATEGORY_MISMATCH,
      "Reach Extension must be rejected on armor"
    );

    // 3. 钻石镐装 4× 三型 (+6.0) → 同时加成 BLOCK_INTERACTION_RANGE 与 ENTITY_INTERACTION_RANGE
    ItemStack pick = new ItemStack(
      net.minecraft.world.item.Items.DIAMOND_PICKAXE
    );
    pick.set(
      aestastel.coraconic.common.item.ModDataComponents.EQUIPMENT_SUITE.get(),
      aestastel.coraconic.common.suite.EquipmentSuiteData
        .empty(aestastel.coraconic.common.suite.SuiteMaterialTier.EMBERACONIC)
        .withSlot(
          0,
          new aestastel.coraconic.common.suite.InstalledAugmentEntry(
            aestastel.coraconic.common.suite.augment.ReachExtensionAugment.MK3.id(),
            4,
            true
          )
        )
    );
    helper.assertTrue(
      aestastel.coraconic.common.suite.SuiteCompatibility.validateAugmentInstall(
        pick,
        1,
        mk1,
        false
      ) ==
        aestastel.coraconic.common.suite.SuiteValidationResult.CONFLICT_GROUP,
      "Reach Extension Mk.I/II/III must be mutually exclusive"
    );

    double blockReach = 0.0D;
    double entityReach = 0.0D;
    for (var entry : pick.getAttributeModifiers().modifiers()) {
      if (
        entry
          .attribute()
          .equals(
            net.minecraft.world.entity.ai.attributes.Attributes.BLOCK_INTERACTION_RANGE
          )
      ) {
        blockReach += entry.modifier().amount();
      } else if (
        entry
          .attribute()
          .equals(
            net.minecraft.world.entity.ai.attributes.Attributes.ENTITY_INTERACTION_RANGE
          )
      ) {
        entityReach += entry.modifier().amount();
      }
    }
    helper.assertTrue(
      Math.abs(blockReach - 6.0D) < 0.001D &&
        Math.abs(entityReach - 6.0D) < 0.001D,
      "4x Reach Extension Mk.III must add +6.0 to both block and entity interaction range (block=" +
        blockReach +
        ", entity=" +
        entityReach +
        ")"
    );

    helper.succeed();
  }

  /**
   * 击退抗性模块（一/二/三型，仅护腿，单槽上限 8 个）：验证硬编码指数查找表（最高 -60%/-80%/-100%）、
   * 仅限护腿安装（拒绝胸甲/头盔/靴子/武器）、三型号互斥以及 KNOCKBACK_RESISTANCE 属性生效。
   */
  @GameTest(template = "empty")
  public static void suiteSystemKnockbackResistanceModuleStackingAndAttributes(
    GameTestHelper helper
  ) {
    // 1. 验证指数表端点、单调递增与堆叠上限（8）
    var mk1Aug =
      aestastel.coraconic.common.suite.augment.KnockbackResistanceAugment.MK1;
    var mk2Aug =
      aestastel.coraconic.common.suite.augment.KnockbackResistanceAugment.MK2;
    var mk3Aug =
      aestastel.coraconic.common.suite.augment.KnockbackResistanceAugment.MK3;
    helper.assertTrue(
      mk1Aug.resistancePercentForCount(1) == 6 &&
        mk1Aug.resistancePercentForCount(8) == 60 &&
        mk2Aug.resistancePercentForCount(1) == 8 &&
        mk2Aug.resistancePercentForCount(8) == 80 &&
        mk3Aug.resistancePercentForCount(1) == 10 &&
        mk3Aug.resistancePercentForCount(8) == 100,
      "Knockback Resistance endpoints must match 6..60%, 8..80%, 10..100%"
    );
    for (int i = 1; i < 8; i++) {
      helper.assertTrue(
        mk1Aug.resistanceRatioForCount(i) <
          mk1Aug.resistanceRatioForCount(i + 1) &&
          mk2Aug.resistanceRatioForCount(i) <
            mk2Aug.resistanceRatioForCount(i + 1) &&
          mk3Aug.resistanceRatioForCount(i) <
            mk3Aug.resistanceRatioForCount(i + 1),
        "Knockback Resistance tables must be strictly increasing"
      );
    }

    ItemStack mk1 = new ItemStack(
      ModItems.KNOCKBACK_RESISTANCE_MODULE_1.get(),
      8
    );
    ItemStack mk2 = new ItemStack(
      ModItems.KNOCKBACK_RESISTANCE_MODULE_2.get(),
      8
    );
    ItemStack mk3 = new ItemStack(
      ModItems.KNOCKBACK_RESISTANCE_MODULE_3.get(),
      8
    );
    helper.assertTrue(
      mk1.getMaxStackSize() == 8 &&
        mk2.getMaxStackSize() == 8 &&
        mk3.getMaxStackSize() == 8,
      "Knockback Resistance modules must cap stack size at 8"
    );

    // 2. 非护腿装备（胸甲、靴子、剑）必须被拒绝
    var suiteData =
      aestastel.coraconic.common.suite.EquipmentSuiteData.empty(
        aestastel.coraconic.common.suite.SuiteMaterialTier.EMBERACONIC
      );
    for (var item : new net.minecraft.world.item.Item[] {
      net.minecraft.world.item.Items.DIAMOND_HELMET,
      net.minecraft.world.item.Items.DIAMOND_CHESTPLATE,
      net.minecraft.world.item.Items.DIAMOND_BOOTS,
      net.minecraft.world.item.Items.DIAMOND_SWORD,
    }) {
      ItemStack nonLeggings = new ItemStack(item);
      nonLeggings.set(
        aestastel.coraconic.common.item.ModDataComponents.EQUIPMENT_SUITE.get(),
        suiteData
      );
      helper.assertTrue(
        aestastel.coraconic.common.suite.SuiteCompatibility.validateAugmentInstall(
          nonLeggings,
          0,
          mk1,
          false
        ) ==
          aestastel.coraconic.common.suite.SuiteValidationResult.CATEGORY_MISMATCH,
        "Knockback Resistance must be rejected on non-leggings item: " + item
      );
    }

    // 3. 钻石护腿允许安装，且三型号互斥；8× 三型提供 +1.0 KNOCKBACK_RESISTANCE
    ItemStack leggings = new ItemStack(
      net.minecraft.world.item.Items.DIAMOND_LEGGINGS
    );
    leggings.set(
      aestastel.coraconic.common.item.ModDataComponents.EQUIPMENT_SUITE.get(),
      suiteData
    );
    helper.assertTrue(
      aestastel.coraconic.common.suite.SuiteCompatibility.validateAugmentInstall(
        leggings,
        0,
        mk3,
        false
      ) ==
        aestastel.coraconic.common.suite.SuiteValidationResult.OK,
      "Knockback Resistance Mk.III must be accepted on leggings with Emberaconic core"
    );

    leggings.set(
      aestastel.coraconic.common.item.ModDataComponents.EQUIPMENT_SUITE.get(),
      suiteData.withSlot(
        0,
        new aestastel.coraconic.common.suite.InstalledAugmentEntry(
          mk3Aug.id(),
          8,
          true
        )
      )
    );
    helper.assertTrue(
      aestastel.coraconic.common.suite.SuiteCompatibility.validateAugmentInstall(
        leggings,
        1,
        mk1,
        false
      ) ==
        aestastel.coraconic.common.suite.SuiteValidationResult.CONFLICT_GROUP,
      "Knockback Resistance Mk.I/II/III must be mutually exclusive"
    );

    double kbRes = 0.0D;
    for (var entry : leggings.getAttributeModifiers().modifiers()) {
      if (
        entry
          .attribute()
          .equals(
            net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE
          )
      ) {
        kbRes += entry.modifier().amount();
      }
    }
    helper.assertTrue(
      Math.abs(kbRes - 1.0D) < 0.001D,
      "8x Knockback Resistance Mk.III must add +1.0 KNOCKBACK_RESISTANCE (got=" +
        kbRes +
        ")"
    );

    helper.succeed();
  }

  /**
   * 升级套件配置开关：验证 C2SToggleSuiteAugmentPayload 单模块切换与批量全开/全关，
   * 以及关闭模块后对应属性加成立即失效、重新开启后恢复。
   */
  @GameTest(template = "empty")
  public static void suiteSystemToggleAugmentEnabledDisablesAndRestoresAttributes(
    GameTestHelper helper
  ) {
    net.minecraft.world.entity.player.Player player = helper.makeMockPlayer(
      net.minecraft.world.level.GameType.SURVIVAL
    );
    var suiteData =
      aestastel.coraconic.common.suite.EquipmentSuiteData
        .empty(aestastel.coraconic.common.suite.SuiteMaterialTier.EMBERACONIC)
        .withSlot(
          0,
          new aestastel.coraconic.common.suite.InstalledAugmentEntry(
            aestastel.coraconic.common.suite.augment.KnockbackResistanceAugment.MK3.id(),
            8,
            true
          )
        )
        .withSlot(
          1,
          new aestastel.coraconic.common.suite.InstalledAugmentEntry(
            aestastel.coraconic.common.suite.augment.HealthBoostAugment.MK3.id(),
            5,
            true
          )
        );
    ItemStack leggings = new ItemStack(
      net.minecraft.world.item.Items.DIAMOND_LEGGINGS
    );
    leggings.set(
      aestastel.coraconic.common.item.ModDataComponents.EQUIPMENT_SUITE.get(),
      suiteData
    );
    // 槽位 37 = 护腿（Inventory.armor[1]）
    player.getInventory().setItem(37, leggings);

    // 1. 单独关闭槽位 0（击退抗性），槽位 1（生命提升）仍保持开启
    boolean changed =
      aestastel.coraconic.common.network.C2SToggleSuiteAugmentPayload.applyToggle(
        player,
        37,
        0,
        false
      );
    helper.assertTrue(changed, "Toggling slot 0 off must report changed");

    ItemStack afterToggle = player.getInventory().getItem(37);
    double kbOff = 0.0D;
    double hpOn = 0.0D;
    for (var entry : afterToggle.getAttributeModifiers().modifiers()) {
      if (
        entry
          .attribute()
          .equals(
            net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE
          )
      ) {
        kbOff += entry.modifier().amount();
      } else if (
        entry
          .attribute()
          .equals(
            net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH
          )
      ) {
        hpOn += entry.modifier().amount();
      }
    }
    helper.assertTrue(
      Math.abs(kbOff) < 0.001D && Math.abs(hpOn - 10.0D) < 0.001D,
      "Disabling slot 0 must remove knockback resistance while keeping health boost (+10), got kb=" +
        kbOff +
        ", hp=" +
        hpOn
    );

    // 2. 批量关闭全部模块（slot = -1）
    boolean allOff =
      aestastel.coraconic.common.network.C2SToggleSuiteAugmentPayload.applyToggle(
        player,
        37,
        aestastel.coraconic.common.network.C2SToggleSuiteAugmentPayload.ALL_AUGMENTS_SLOT,
        false
      );
    helper.assertTrue(allOff, "Disabling all modules must report changed");
    var dataAfterAllOff = afterToggle.get(
      aestastel.coraconic.common.item.ModDataComponents.EQUIPMENT_SUITE.get()
    );
    helper.assertTrue(
      dataAfterAllOff != null &&
        !dataAfterAllOff.getSlot(0).orElseThrow().enabled() &&
        !dataAfterAllOff.getSlot(1).orElseThrow().enabled(),
      "All modules must be disabled after batch off"
    );

    // 3. 批量开启全部模块并验证击退抗性恢复为 +1.0
    boolean allOn =
      aestastel.coraconic.common.network.C2SToggleSuiteAugmentPayload.applyToggle(
        player,
        37,
        aestastel.coraconic.common.network.C2SToggleSuiteAugmentPayload.ALL_AUGMENTS_SLOT,
        true
      );
    helper.assertTrue(allOn, "Enabling all modules must report changed");
    double kbRestored = 0.0D;
    for (var entry : afterToggle.getAttributeModifiers().modifiers()) {
      if (
        entry
          .attribute()
          .equals(
            net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE
          )
      ) {
        kbRestored += entry.modifier().amount();
      }
    }
    helper.assertTrue(
      Math.abs(kbRestored - 1.0D) < 0.001D,
      "Re-enabling all modules must restore +1.0 KNOCKBACK_RESISTANCE (got=" +
        kbRestored +
        ")"
    );

    helper.succeed();
  }

  /**
   * 精准采集模块（单类别，武器/工具专属，单槽上限 1 个）：
   * 验证与时运抢夺共存、两者皆开启时优先生效精准采集（压制时运）、
   * 关闭精准采集后时运恢复，且不向物品写入真实附魔。
   */
  @GameTest(template = "empty")
  public static void suiteSystemSilkTouchCoexistsAndOverridesFortuneWhenBothEnabled(
    GameTestHelper helper
  ) {
    ItemStack silkModule = new ItemStack(ModItems.SILK_TOUCH_MODULE.get(), 1);
    helper.assertTrue(
      silkModule.getMaxStackSize() == 1,
      "Silk Touch module must cap stack size at 1"
    );

    // 1. 护甲拒绝安装，镐子允许与时运抢夺共存
    var suiteData =
      aestastel.coraconic.common.suite.EquipmentSuiteData.empty(
        aestastel.coraconic.common.suite.SuiteMaterialTier.EMBERACONIC
      );
    ItemStack chest = new ItemStack(
      net.minecraft.world.item.Items.DIAMOND_CHESTPLATE
    );
    chest.set(
      aestastel.coraconic.common.item.ModDataComponents.EQUIPMENT_SUITE.get(),
      suiteData
    );
    helper.assertTrue(
      aestastel.coraconic.common.suite.SuiteCompatibility.validateAugmentInstall(
        chest,
        0,
        silkModule,
        false
      ) ==
        aestastel.coraconic.common.suite.SuiteValidationResult.CATEGORY_MISMATCH,
      "Silk Touch must be rejected on armor"
    );

    ItemStack pick = new ItemStack(
      net.minecraft.world.item.Items.DIAMOND_PICKAXE
    );
    var withFortune = suiteData.withSlot(
      0,
      new aestastel.coraconic.common.suite.InstalledAugmentEntry(
        aestastel.coraconic.common.suite.augment.FortuneLootingAugment.MK3.id(),
        8,
        true
      )
    );
    pick.set(
      aestastel.coraconic.common.item.ModDataComponents.EQUIPMENT_SUITE.get(),
      withFortune
    );
    helper.assertTrue(
      aestastel.coraconic.common.suite.SuiteCompatibility.validateAugmentInstall(
        pick,
        1,
        silkModule,
        false
      ) ==
        aestastel.coraconic.common.suite.SuiteValidationResult.OK,
      "Silk Touch must coexist with Fortune & Looting"
    );

    // 2. 同时安装并开启精准采集与时运抢夺 → 精准采集 = 1，时运 = 0，抢夺 = 18，且无真实附魔
    var bothOn = withFortune.withSlot(
      1,
      new aestastel.coraconic.common.suite.InstalledAugmentEntry(
        aestastel.coraconic.common.suite.augment.SilkTouchAugment.INSTANCE.id(),
        1,
        true
      )
    );
    pick.set(
      aestastel.coraconic.common.item.ModDataComponents.EQUIPMENT_SUITE.get(),
      bothOn
    );

    var registryAccess = helper.getLevel().registryAccess();
    var enchRegistry = registryAccess.lookupOrThrow(
      net.minecraft.core.registries.Registries.ENCHANTMENT
    );
    var silkHolder = enchRegistry.getOrThrow(
      net.minecraft.world.item.enchantment.Enchantments.SILK_TOUCH
    );
    var fortuneHolder = enchRegistry.getOrThrow(
      net.minecraft.world.item.enchantment.Enchantments.FORTUNE
    );
    var lootingHolder = enchRegistry.getOrThrow(
      net.minecraft.world.item.enchantment.Enchantments.LOOTING
    );

    int silkWhenBothOn = pick.getEnchantmentLevel(silkHolder);
    int fortuneWhenBothOn = pick.getEnchantmentLevel(fortuneHolder);
    int lootingWhenBothOn = pick.getEnchantmentLevel(lootingHolder);
    helper.assertTrue(
      silkWhenBothOn == 1 &&
        fortuneWhenBothOn == 0 &&
        lootingWhenBothOn == 18 &&
        !pick.isEnchanted(),
      "When both Silk Touch and Fortune & Looting are ON, Silk Touch must win (silk=" +
        silkWhenBothOn +
        ", fortune=" +
        fortuneWhenBothOn +
        ", looting=" +
        lootingWhenBothOn +
        ")"
    );

    // 3. 关闭精准采集开关 → 精准采集 = 0，时运恢复为 18
    pick.set(
      aestastel.coraconic.common.item.ModDataComponents.EQUIPMENT_SUITE.get(),
      bothOn.withSlotEnabled(1, false)
    );
    int silkWhenOff = pick.getEnchantmentLevel(silkHolder);
    int fortuneWhenSilkOff = pick.getEnchantmentLevel(fortuneHolder);
    helper.assertTrue(
      silkWhenOff == 0 && fortuneWhenSilkOff == 18,
      "When Silk Touch is toggled OFF, Fortune must resume (silk=" +
        silkWhenOff +
        ", fortune=" +
        fortuneWhenSilkOff +
        ")"
    );

    helper.succeed();
  }

  /**
   * 多线程机器自动均分：验证单种物品跨空槽均分、多列独立、混合不同物品不串料，
   * 以及已均分后再次执行返回 false（无多余写入）。
   */
  @GameTest(template = TEMPLATE)
  public static void multiLineAutoBalanceDistributesVertically(
    GameTestHelper helper
  ) {
    // 5 行 × 2 列测试库存
    var inv = new net.neoforged.neoforge.items.ItemStackHandler(10);
    // 第 0 列：仅第 0 行放 64 个铜锭 → 应均分为 13, 13, 13, 13, 12
    inv.setStackInSlot(
      0,
      new ItemStack(net.minecraft.world.item.Items.COPPER_INGOT, 64)
    );
    // 第 1 列：混放铁锭（第 0、2 行）与金锭（第 1 行）→ 铁锭只在其自身槽位内均分，金锭不动
    inv.setStackInSlot(
      1,
      new ItemStack(net.minecraft.world.item.Items.IRON_INGOT, 10)
    );
    inv.setStackInSlot(
      3,
      new ItemStack(net.minecraft.world.item.Items.GOLD_INGOT, 5)
    );
    inv.setStackInSlot(
      5,
      new ItemStack(net.minecraft.world.item.Items.IRON_INGOT, 1)
    );

    boolean changed =
      aestastel.coraconic.common.machine.MachineAutoBalanceHelper.balanceColumns(
        inv,
        5,
        2
      );
    helper.assertTrue(changed, "First balance pass must redistribute items");

    int[] expectedCol0 = { 13, 13, 13, 13, 12 };
    for (int r = 0; r < 5; r++) {
      ItemStack s = inv.getStackInSlot(r * 2);
      helper.assertTrue(
        s.is(net.minecraft.world.item.Items.COPPER_INGOT) &&
          s.getCount() == expectedCol0[r],
        "Row " +
          r +
          " col 0 expected " +
          expectedCol0[r] +
          " copper, got " +
          s.getCount()
      );
    }

    helper.assertTrue(
      inv.getStackInSlot(1).is(net.minecraft.world.item.Items.IRON_INGOT) &&
        inv.getStackInSlot(1).getCount() == 6 &&
        inv.getStackInSlot(5).is(net.minecraft.world.item.Items.IRON_INGOT) &&
        inv.getStackInSlot(5).getCount() == 5 &&
        inv.getStackInSlot(3).is(net.minecraft.world.item.Items.GOLD_INGOT) &&
        inv.getStackInSlot(3).getCount() == 5 &&
        inv.getStackInSlot(7).isEmpty() &&
        inv.getStackInSlot(9).isEmpty(),
      "Mixed column must balance same-item slots only without contaminating empty or other-item slots"
    );

    boolean secondPass =
      aestastel.coraconic.common.machine.MachineAutoBalanceHelper.balanceColumns(
        inv,
        5,
        2
      );
    helper.assertTrue(
      !secondPass,
      "Already-balanced inventory must report no change on second pass"
    );

    helper.succeed();
  }

  /**
   * 反适应模块（单类别，武器/工具专属，单槽上限 1 个）：
   * 验证仅允许武器/工具安装、无敌期（actual == 0）不触发补扣、
   * 被限伤（0 < actual < intended）时精确补齐差值。
   */
  @GameTest(template = TEMPLATE)
  public static void suiteSystemAntiAdaptationBackfillsCappedDamage(
    GameTestHelper helper
  ) {
    ItemStack module = new ItemStack(ModItems.ANTI_ADAPTATION_MODULE.get(), 1);
    helper.assertTrue(
      module.getMaxStackSize() == 1,
      "Anti-Adaptation module must cap stack size at 1"
    );

    // 1. 护甲拒绝，烬龙级武器允许安装，低级核心拒绝
    ItemStack chest = new ItemStack(
      net.minecraft.world.item.Items.DIAMOND_CHESTPLATE
    );
    chest.set(
      aestastel.coraconic.common.item.ModDataComponents.EQUIPMENT_SUITE.get(),
      aestastel.coraconic.common.suite.EquipmentSuiteData.empty(
        aestastel.coraconic.common.suite.SuiteMaterialTier.EMBERACONIC
      )
    );
    helper.assertTrue(
      aestastel.coraconic.common.suite.SuiteCompatibility.validateAugmentInstall(
        chest,
        0,
        module,
        false
      ) ==
        aestastel.coraconic.common.suite.SuiteValidationResult.CATEGORY_MISMATCH,
      "Anti-Adaptation must be rejected on armor"
    );

    ItemStack swordLow = new ItemStack(
      net.minecraft.world.item.Items.DIAMOND_SWORD
    );
    swordLow.set(
      aestastel.coraconic.common.item.ModDataComponents.EQUIPMENT_SUITE.get(),
      aestastel.coraconic.common.suite.EquipmentSuiteData.empty(
        aestastel.coraconic.common.suite.SuiteMaterialTier.AVIRACONIC
      )
    );
    helper.assertTrue(
      aestastel.coraconic.common.suite.SuiteCompatibility.validateAugmentInstall(
        swordLow,
        0,
        module,
        false
      ) ==
        aestastel.coraconic.common.suite.SuiteValidationResult.TIER_TOO_LOW,
      "Anti-Adaptation must require Emberaconic core tier"
    );

    // 2. 差值计算：100% 适应性（actual == 0）也全额保底补扣 100；被限伤（actual=12, intended=100）补扣 88
    float fullBackfill =
      aestastel.coraconic.common.suite.augment.AntiAdaptationAugment.computeBackfill(
        100.0F,
        100.0F,
        100.0F
      );
    helper.assertTrue(
      Math.abs(fullBackfill - 100.0F) < 0.001F,
      "100% adapted hit (actual == 0) must still backfill full floor damage, got " +
        fullBackfill
    );
    float backfill =
      aestastel.coraconic.common.suite.augment.AntiAdaptationAugment.computeBackfill(
        100.0F,
        88.0F,
        100.0F
      );
    helper.assertTrue(
      Math.abs(backfill - 88.0F) < 0.001F,
      "Capped hit (actual=12, intended=100) must backfill 88, got " + backfill
    );

    // 3. 真无敌（isInvulnerable == true）必须被排除，不触发补扣
    net.minecraft.world.entity.monster.Zombie zombie =
      helper.spawnWithNoFreeWill(
        net.minecraft.world.entity.EntityType.ZOMBIE,
        new net.minecraft.core.BlockPos(1, 2, 1)
      );
    zombie
      .getAttribute(
        net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH
      )
      .setBaseValue(200.0D);
    zombie.setHealth(200.0F);
    zombie.setInvulnerable(true);
    float skipped =
      aestastel.coraconic.common.suite.augment.AntiAdaptationAugment.applyPostDamageBackfill(
        zombie,
        helper.getLevel().damageSources().generic(),
        200.0F,
        50.0F
      );
    helper.assertTrue(
      skipped == 0.0F && Math.abs(zombie.getHealth() - 200.0F) < 0.001F,
      "True invulnerable entity must not be backfilled"
    );

    // 4. 非无敌实体：模拟 100% 适应性（hpAfter=200）→ 强制补扣 50 降至 150
    zombie.setInvulnerable(false);
    float applied =
      aestastel.coraconic.common.suite.augment.AntiAdaptationAugment.applyPostDamageBackfill(
        zombie,
        helper.getLevel().damageSources().generic(),
        200.0F,
        50.0F
      );
    helper.assertTrue(
      Math.abs(applied - 50.0F) < 0.001F &&
        Math.abs(zombie.getHealth() - 150.0F) < 0.001F,
      "Expected floor backfill=50 and remaining hp=150, got applied=" +
        applied +
        ", hp=" +
        zombie.getHealth()
    );

    // 5. 足以致死：压至 1.0F 清零无敌帧并补发 BYPASSES_INVULNERABILITY 击杀伤害
    aestastel.coraconic.common.suite.augment.AntiAdaptationAugment.applyPostDamageBackfill(
      zombie,
      helper.getLevel().damageSources().generic(),
      150.0F,
      200.0F
    );
    helper.assertTrue(
      !zombie.isAlive() || zombie.getHealth() <= 0.0F,
      "Lethal floor backfill must kill the target"
    );

    helper.succeed();
  }

  /**
   * 套件自定义名称色彩：验证纯色 / 整体循环 / 逐字滚动模式写入与 getHoverName() 着色。
   */
  @GameTest(template = TEMPLATE)
  public static void suiteSystemCustomNameColorAppliesAndPersists(
    GameTestHelper helper
  ) {
    net.minecraft.world.entity.player.Player player = helper.makeMockPlayer(
      net.minecraft.world.level.GameType.SURVIVAL
    );
    ItemStack sword = new ItemStack(
      net.minecraft.world.item.Items.DIAMOND_SWORD
    );
    sword.set(
      aestastel.coraconic.common.item.ModDataComponents.EQUIPMENT_SUITE.get(),
      aestastel.coraconic.common.suite.EquipmentSuiteData.empty(
        aestastel.coraconic.common.suite.SuiteMaterialTier.CORACONIC
      )
    );
    player.getInventory().setItem(0, sword);

    boolean changed =
      aestastel.coraconic.common.network.C2SSetSuiteNameColorPayload.applyNameColor(
        player,
        0,
        aestastel.coraconic.common.suite.SuiteNameColor.solid(0xBA76F9)
      );
    helper.assertTrue(changed, "Setting custom name color must report changed");

    var hoverColor = player
      .getInventory()
      .getItem(0)
      .getHoverName()
      .getStyle()
      .getColor();
    helper.assertTrue(
      hoverColor != null && hoverColor.getValue() == 0xBA76F9,
      "Solid custom name color must apply to getHoverName(), got " + hoverColor
    );

    helper.succeed();
  }

  /**
   * 统速挖掘模块（单类别，武器/工具专属，单槽上限 8 个，烬龙级核心）：
   * 验证与挖掘加速模块共存、开启时覆盖挖掘加速并将任意带可挖掘标签方块的破坏耗时统一为 1.2~0.3s，
   * 关闭后恢复挖掘加速模块效果，且不影响不可破坏或无挖掘标签方块。
   */
  @GameTest(template = TEMPLATE)
  public static void suiteSystemUniformMiningUnifiesSpeedAndOverridesMiningSpeed(
    GameTestHelper helper
  ) {
    ItemStack uniformModule = new ItemStack(
      ModItems.UNIFORM_MINING_MODULE.get(),
      8
    );
    helper.assertTrue(
      uniformModule.getMaxStackSize() == 8,
      "Uniform Mining module must cap stack size at 8"
    );

    // 1. 护甲拒绝，低阶主系统拒绝
    ItemStack chest = new ItemStack(
      net.minecraft.world.item.Items.DIAMOND_CHESTPLATE
    );
    chest.set(
      aestastel.coraconic.common.item.ModDataComponents.EQUIPMENT_SUITE.get(),
      aestastel.coraconic.common.suite.EquipmentSuiteData.empty(
        aestastel.coraconic.common.suite.SuiteMaterialTier.EMBERACONIC
      )
    );
    helper.assertTrue(
      aestastel.coraconic.common.suite.SuiteCompatibility.validateAugmentInstall(
        chest,
        0,
        uniformModule,
        false
      ) ==
        aestastel.coraconic.common.suite.SuiteValidationResult.CATEGORY_MISMATCH,
      "Uniform Mining must be rejected on armor"
    );

    ItemStack shovelLow = new ItemStack(
      net.minecraft.world.item.Items.IRON_SHOVEL
    );
    shovelLow.set(
      aestastel.coraconic.common.item.ModDataComponents.EQUIPMENT_SUITE.get(),
      aestastel.coraconic.common.suite.EquipmentSuiteData.empty(
        aestastel.coraconic.common.suite.SuiteMaterialTier.AVIRACONIC
      )
    );
    helper.assertTrue(
      aestastel.coraconic.common.suite.SuiteCompatibility.validateAugmentInstall(
        shovelLow,
        0,
        uniformModule,
        false
      ) ==
        aestastel.coraconic.common.suite.SuiteValidationResult.TIER_TOO_LOW,
      "Uniform Mining must require Emberaconic core tier"
    );

    // 2. 在同一把铁锹上同时安装统速挖掘 Lv.8 (0.3s = 6 ticks) 与挖掘加速 三型 Lv.8 (8x)
    net.minecraft.world.entity.player.Player player = helper.makeMockPlayer(
      net.minecraft.world.level.GameType.SURVIVAL
    );
    player.setOnGround(true);

    ItemStack shovel = new ItemStack(
      net.minecraft.world.item.Items.IRON_SHOVEL
    );
    var suiteWithBoth = aestastel.coraconic.common.suite.EquipmentSuiteData
      .empty(aestastel.coraconic.common.suite.SuiteMaterialTier.EMBERACONIC)
      .withSlot(
        0,
        new aestastel.coraconic.common.suite.InstalledAugmentEntry(
          aestastel.coraconic.common.suite.augment.UniformMiningAugment.INSTANCE.id(),
          8,
          true
        )
      )
      .withSlot(
        1,
        new aestastel.coraconic.common.suite.InstalledAugmentEntry(
          aestastel.coraconic.common.suite.augment.MiningSpeedAugment.MK3.id(),
          8,
          true
        )
      );
    shovel.set(
      aestastel.coraconic.common.item.ModDataComponents.EQUIPMENT_SUITE.get(),
      suiteWithBoth
    );
    player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, shovel);

    net.minecraft.core.BlockPos obsidianPos = helper.absolutePos(
      new net.minecraft.core.BlockPos(1, 2, 1)
    );
    net.minecraft.core.BlockPos dirtPos = helper.absolutePos(
      new net.minecraft.core.BlockPos(2, 2, 1)
    );
    net.minecraft.core.BlockPos glassPos = helper.absolutePos(
      new net.minecraft.core.BlockPos(3, 2, 1)
    );
    net.minecraft.core.BlockPos bedrockPos = helper.absolutePos(
      new net.minecraft.core.BlockPos(1, 2, 2)
    );
    var level = helper.getLevel();
    level.setBlockAndUpdate(
      obsidianPos,
      net.minecraft.world.level.block.Blocks.OBSIDIAN.defaultBlockState()
    );
    level.setBlockAndUpdate(
      dirtPos,
      net.minecraft.world.level.block.Blocks.DIRT.defaultBlockState()
    );
    level.setBlockAndUpdate(
      glassPos,
      net.minecraft.world.level.block.Blocks.GLASS.defaultBlockState()
    );
    level.setBlockAndUpdate(
      bedrockPos,
      net.minecraft.world.level.block.Blocks.BEDROCK.defaultBlockState()
    );

    // 3. 开启统速挖掘 Lv.8 时：铁锹挖黑曜石（镐标签）与泥土（锹标签）的单 tick 进度均固定为 ~1/6 (0.3s)
    float expectedProgressLv8 = 1.0005F / 6.0F;
    float obsidianProgress = level
      .getBlockState(obsidianPos)
      .getDestroyProgress(player, level, obsidianPos);
    float dirtProgress = level
      .getBlockState(dirtPos)
      .getDestroyProgress(player, level, dirtPos);
    helper.assertTrue(
      Math.abs(obsidianProgress - expectedProgressLv8) < 0.002F,
      "Uniform Mining Lv.8 on shovel must break Obsidian in 0.3s (6 ticks), got progress=" +
        obsidianProgress
    );
    helper.assertTrue(
      Math.abs(dirtProgress - expectedProgressLv8) < 0.002F,
      "Uniform Mining Lv.8 on shovel must unify Dirt break time to 0.3s (6 ticks) and override Mining Speed 8x, got progress=" +
        dirtProgress
    );

    // 4. 基岩仍不可破坏（progress == 0），无挖掘标签的玻璃不受统速挖掘改写
    float bedrockProgress = level
      .getBlockState(bedrockPos)
      .getDestroyProgress(player, level, bedrockPos);
    float glassProgress = level
      .getBlockState(glassPos)
      .getDestroyProgress(player, level, glassPos);
    helper.assertTrue(
      bedrockProgress == 0.0F,
      "Bedrock must remain unbreakable with Uniform Mining, got " +
        bedrockProgress
    );
    float vanillaGlassProgress = 1.0F / 0.3F / 30.0F;
    helper.assertTrue(
      Math.abs(glassProgress - vanillaGlassProgress) < 0.002F,
      "Non-mineable Glass must keep vanilla speed while Mining Speed is suppressed by active Uniform Mining, got " +
        glassProgress
    );

    // 5. 关闭统速挖掘后，挖掘加速 三型 Lv.8 (8x) 立即恢复生效
    var suiteUniformOff = suiteWithBoth.withSlotEnabled(0, false);
    shovel.set(
      aestastel.coraconic.common.item.ModDataComponents.EQUIPMENT_SUITE.get(),
      suiteUniformOff
    );
    float dirtProgressMiningSpeed = level
      .getBlockState(dirtPos)
      .getDestroyProgress(player, level, dirtPos);
    // 铁锹基础速度 6.0 * 8.0 = 48.0 -> 48.0 / 0.5 / 30.0 = 3.2
    helper.assertTrue(
      dirtProgressMiningSpeed > 3.0F,
      "Disabling Uniform Mining must restore Mining Speed Mk.III 8x on Dirt, got progress=" +
        dirtProgressMiningSpeed
    );

    helper.succeed();
  }

  /**
   * 龙之进化适配：验证三阶一体化胸甲 ID 识别、全部四种护甲部位标记与护甲槽位组解析。
   */
  @GameTest(template = TEMPLATE)
  public static void suiteSystemDraconicEvolutionChestpieceCompat(
    GameTestHelper helper
  ) {
    for (String path : new String[] {
      "wyvern_chestpiece",
      "draconic_chestpiece",
      "chaotic_chestpiece",
    }) {
      var id = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
        aestastel.coraconic.common.compat.DraconicEvolutionCompat.MOD_ID,
        path
      );
      helper.assertTrue(
        aestastel.coraconic.common.compat.DraconicEvolutionCompat.isAllArmorChestpieceId(
          id
        ),
        "Expected DE chestpiece ID to match: " + id
      );
      var cats = java.util.EnumSet.noneOf(
        aestastel.coraconic.common.suite.SuiteTargetCategory.class
      );
      aestastel.coraconic.common.compat.DraconicEvolutionCompat.appendSuiteCategoriesForId(
        id,
        cats
      );
      helper.assertTrue(
        cats.contains(
          aestastel.coraconic.common.suite.SuiteTargetCategory.ARMOR
        ) &&
          cats.contains(
            aestastel.coraconic.common.suite.SuiteTargetCategory.HELMET
          ) &&
          cats.contains(
            aestastel.coraconic.common.suite.SuiteTargetCategory.CHESTPLATE
          ) &&
          cats.contains(
            aestastel.coraconic.common.suite.SuiteTargetCategory.LEGGINGS
          ) &&
          cats.contains(
            aestastel.coraconic.common.suite.SuiteTargetCategory.BOOTS
          ) &&
          !cats.contains(
            aestastel.coraconic.common.suite.SuiteTargetCategory.WEAPON
          ) &&
          !cats.contains(
            aestastel.coraconic.common.suite.SuiteTargetCategory.TOOL
          ),
        "DE chestpiece must expose all 4 armor slots + ARMOR only, got " + cats
      );
    }

    helper.assertTrue(
      !aestastel.coraconic.common.compat.DraconicEvolutionCompat.isAllArmorChestpieceId(
        net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
          "draconicevolution",
          "wyvern_sword"
        )
      ),
      "Non-chestpiece DE item must not match all-armor chestpiece list"
    );

    helper.assertTrue(
      aestastel.coraconic.common.suite.SuiteCompatibility.resolveArmorSlotGroup(
        new ItemStack(net.minecraft.world.item.Items.DIAMOND_CHESTPLATE),
        net.minecraft.world.entity.EquipmentSlotGroup.LEGS
      ) ==
        net.minecraft.world.entity.EquipmentSlotGroup.CHEST,
      "Chestplate must resolve to CHEST slot group"
    );
    helper.assertTrue(
      aestastel.coraconic.common.suite.SuiteCompatibility.resolveArmorSlotGroup(
        new ItemStack(net.minecraft.world.item.Items.DIAMOND_LEGGINGS),
        net.minecraft.world.entity.EquipmentSlotGroup.CHEST
      ) ==
        net.minecraft.world.entity.EquipmentSlotGroup.LEGS,
      "Leggings must resolve to LEGS slot group"
    );

    helper.succeed();
  }

  /**
   * 区块破坏器（单实体 3×2×3 多方块）：
   * 验证区块矩形偏移计算、基础 1 tick/格极速挖掘、跳过带方块实体的方块（箱子/熔炉）、
   * 接受与主动采矿机相同的全套升级插件、销毁产出模式与联动拆除。
   */
  @GameTest(template = TEMPLATE)
  public static void chunkDestroyerMinesChunkSkipsBlockEntitiesAndVoidsOutput(
    GameTestHelper helper
  ) {
    var level = helper.getLevel();
    net.minecraft.core.BlockPos absMaster = helper.absolutePos(
      new net.minecraft.core.BlockPos(2, 2, 1)
    );
    net.minecraft.core.Direction facing = net.minecraft.core.Direction.NORTH;

    // 1. 验证以机器所在区块为中心、向 -X/+X/-Z/+Z 扩展的全高度区块边界计算
    var bounds = aestastel.coraconic.common.mining.chunk.ChunkDestroyerBounds.compute(
      new net.minecraft.core.BlockPos(16, 64, 32),
      1,
      2,
      2,
      1,
      level.getMinBuildHeight(),
      level.getMaxBuildHeight() - 1
    );
    helper.assertTrue(
      bounds.minChunkX() == 0 &&
        bounds.maxChunkX() == 3 &&
        bounds.minChunkZ() == 0 &&
        bounds.maxChunkZ() == 3 &&
        bounds.minY() == level.getMinBuildHeight() &&
        bounds.maxY() == level.getMaxBuildHeight() - 1 &&
        bounds.totalChunks() == 16,
      "Unexpected X/Z chunk bounds: " + bounds
    );

    // 2. 放置 3×2×3 区块破坏器主核与 17 个占位格
    BlockState masterState = ModBlocks.CHUNK_DESTROYER
      .get()
      .defaultBlockState()
      .setValue(
        aestastel.coraconic.common.block.mining.ChunkDestroyerBlock.FACING,
        facing
      );
    level.setBlockAndUpdate(absMaster, masterState);
    aestastel.coraconic.common.block.mining.ChunkDestroyerBlock.placeParts(
      level,
      absMaster,
      facing
    );

    var be = level.getBlockEntity(absMaster);
    helper.assertTrue(
      be instanceof
        aestastel.coraconic.common.blockentity.mining.ChunkDestroyerBlockEntity,
      "Master pos must host ChunkDestroyerBlockEntity"
    );
    var destroyer =
      (aestastel.coraconic.common.blockentity.mining.ChunkDestroyerBlockEntity) be;

    // 验证支持与主动采矿机完全一致的 6 类升级插件与基础 1 格/tick 速度
    helper.assertTrue(
      destroyer
        .getSupportedUpgrades()
        .containsAll(
          java.util.EnumSet.allOf(
            aestastel.coraconic.common.machine.upgrade.MachineUpgradeType.class
          )
        ),
      "ChunkDestroyer must support all MachineUpgradeType upgrades"
    );
    helper.assertTrue(
      destroyer.effectiveBlocksPerTick() == 32,
      "Base ChunkDestroyer speed must be 32 blocks/tick, got " +
        destroyer.effectiveBlocksPerTick()
    );

    // 3. 在机器当前区块（0,0,0,0 -> 1×1 整区块全高度）的高层放置普通方块与箱子（带方块实体）
    // 扫描从世界最高层向下进行，放置于最高可建层便于少量 tick 即扫描并测试
    int targetY = level.getMaxBuildHeight() - 1;
    int chunkMinX = (absMaster.getX() >> 4) << 4;
    int chunkMinZ = (absMaster.getZ() >> 4) << 4;
    net.minecraft.core.BlockPos stonePos = new net.minecraft.core.BlockPos(
      chunkMinX + 1,
      targetY,
      chunkMinZ + 1
    );
    net.minecraft.core.BlockPos chestPos = new net.minecraft.core.BlockPos(
      chunkMinX + 2,
      targetY,
      chunkMinZ + 1
    );
    net.minecraft.core.BlockPos voidStonePos = new net.minecraft.core.BlockPos(
      chunkMinX + 3,
      targetY,
      chunkMinZ + 1
    );
    level.setBlockAndUpdate(
      stonePos,
      net.minecraft.world.level.block.Blocks.STONE.defaultBlockState()
    );
    level.setBlockAndUpdate(
      chestPos,
      net.minecraft.world.level.block.Blocks.CHEST.defaultBlockState()
    );

    destroyer.setEnergyStored(10_000_000L);
    destroyer.setAutoEject(false);
    destroyer.setVoidOutput(false);
    destroyer.setChunkExtents(0, 0, 0, 0);

    for (int t = 0; t < 20; t++) {
      destroyer.tick();
    }

    helper.assertTrue(
      level.getBlockState(stonePos).isAir(),
      "ChunkDestroyer must mine normal stone in target chunk"
    );
    helper.assertTrue(
      level.getBlockState(chestPos).is(net.minecraft.world.level.block.Blocks.CHEST),
      "ChunkDestroyer must skip blocks with BlockEntities (Chest)"
    );
    boolean gotCobble = false;
    for (int i = 0; i < 27; i++) {
      if (destroyer.getItem(i).is(net.minecraft.world.item.Items.COBBLESTONE)) {
        gotCobble = true;
        break;
      }
    }
    helper.assertTrue(
      gotCobble,
      "Normal mode must store mined drops in output buffer"
    );

    // 3.5 验证开启自动弹出后，单 tick 内立即弹出全部输出缓冲至邻接物品端口的容器（无需等待多 tick 冷却）
    var itemPorts =
      aestastel.coraconic.common.mining.active.ActiveMinerStructure.itemPortPositions(
        absMaster,
        facing
      );
    net.minecraft.core.BlockPos ejectChestPos = itemPorts.get(0).above();
    level.setBlockAndUpdate(
      ejectChestPos,
      net.minecraft.world.level.block.Blocks.CHEST.defaultBlockState()
    );
    destroyer.setAutoEject(true);
    destroyer.tick();
    var ejectChestBe = level.getBlockEntity(ejectChestPos);
    helper.assertTrue(
      ejectChestBe instanceof net.minecraft.world.level.block.entity.ChestBlockEntity,
      "Expected ChestBlockEntity above ChunkDestroyer item port"
    );
    var ejectChest =
      (net.minecraft.world.level.block.entity.ChestBlockEntity) ejectChestBe;
    boolean chestReceivedCobble = false;
    for (int i = 0; i < ejectChest.getContainerSize(); i++) {
      if (ejectChest.getItem(i).is(net.minecraft.world.item.Items.COBBLESTONE)) {
        chestReceivedCobble = true;
        break;
      }
    }
    helper.assertTrue(
      chestReceivedCobble,
      "ChunkDestroyer must auto-eject output items to adjacent container within 1 tick"
    );
    boolean bufferEmptyAfterEject = true;
    for (int i = 0; i < 27; i++) {
      if (!destroyer.getItem(i).isEmpty()) {
        bufferEmptyAfterEject = false;
        break;
      }
    }
    helper.assertTrue(
      bufferEmptyAfterEject,
      "ChunkDestroyer output buffer should be empty right after 1-tick auto-eject"
    );
    level.removeBlock(ejectChestPos, false);
    destroyer.setAutoEject(false);

    // 4. 开启「销毁产出」模式：清空输出栏，放置新石头并重扫，挖掘后石头消失且输出栏保持为空
    destroyer.clearContent();
    destroyer.setEnergyStored(10_000_000L);
    level.setBlockAndUpdate(
      voidStonePos,
      net.minecraft.world.level.block.Blocks.STONE.defaultBlockState()
    );
    destroyer.setVoidOutput(true);
    destroyer.rescan();
    for (int t = 0; t < 20; t++) {
      destroyer.tick();
    }
    helper.assertTrue(
      level.getBlockState(voidStonePos).isAir(),
      "Void Output mode must still mine normal blocks"
    );
    helper.assertTrue(
      destroyer.isEmpty(),
      "Void Output mode must destroy drops instead of storing them"
    );
    helper.assertTrue(
      level.getBlockState(chestPos).is(net.minecraft.world.level.block.Blocks.CHEST),
      "Chest must remain untouched in Void Output mode too"
    );

    // 5. 验证挖掘时强制加载范围内全部区块（2×2 区块 -> 4 个区块），暂停与拆除时释放所有强加载票据
    destroyer.setChunkExtents(0, 1, 0, 1);
    destroyer.tick();
    helper.assertTrue(
      destroyer.getForcedChunkCount() == 4,
      "ChunkDestroyer must force-load all 4 chunks in 2x2 range while mining, got " +
        destroyer.getForcedChunkCount()
    );
    destroyer.setRunning(false);
    helper.assertTrue(
      destroyer.getForcedChunkCount() == 0,
      "Pausing ChunkDestroyer must release all forced chunk tickets"
    );

    // 6. 拆除主核联动清理全部 17 个占位格
    level.removeBlock(absMaster, false);
    for (var def : aestastel.coraconic.common.mining.active.ActiveMinerStructure.parts()) {
      var p = aestastel.coraconic.common.mining.active.ActiveMinerStructure.partWorldPos(
        absMaster,
        facing,
        def.index()
      );
      helper.assertTrue(
        !level.getBlockState(p).is(ModBlocks.CHUNK_DESTROYER_PART.get()),
        "Removing master must dismantle all ChunkDestroyer parts at " + p
      );
    }

    helper.succeed();
  }

  /**
   * 衰朽（Decayed）附魔诅咒：
   * 验证 3 级上限、红色诅咒样式、获取途径标签、与耐久/经验修补互斥、可被砂轮洗掉，
   * 以及 20%/30%/50% 概率额外触发 1/1/2 倍耐久消耗。
   */
  @GameTest(template = TEMPLATE)
  public static void decayedCurseMetadataConflictsGrindstoneAndDurabilityEffect(
    GameTestHelper helper
  ) {
    var level = helper.getLevel();
    var enchRegistry = level
      .registryAccess()
      .lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT);
    var decayed = enchRegistry.getOrThrow(
      aestastel.coraconic.common.enchantment.ModEnchantments.DECAYED
    );
    var unbreaking = enchRegistry.getOrThrow(
      net.minecraft.world.item.enchantment.Enchantments.UNBREAKING
    );
    var mending = enchRegistry.getOrThrow(
      net.minecraft.world.item.enchantment.Enchantments.MENDING
    );
    var efficiency = enchRegistry.getOrThrow(
      net.minecraft.world.item.enchantment.Enchantments.EFFICIENCY
    );

    // 1. 等级上限与红色样式
    helper.assertTrue(
      decayed.value().getMaxLevel() == 3,
      "Decayed must have max level 3"
    );
    var fullNameColor = net.minecraft.world.item.enchantment.Enchantment
      .getFullname(decayed, 3)
      .getStyle()
      .getColor();
    helper.assertTrue(
      fullNameColor != null &&
        fullNameColor.getValue() ==
        net.minecraft.ChatFormatting.RED.getColor(),
      "Decayed tooltip name must render in RED, got " + fullNameColor
    );

    // 2. 获取标签与原版 #minecraft:curse 诅咒标签（不在附魔台；在随机战利品/宝藏/交易与诅咒中）
    helper.assertTrue(
      decayed.is(net.minecraft.tags.EnchantmentTags.CURSE) &&
        decayed.is(net.minecraft.tags.EnchantmentTags.ON_RANDOM_LOOT) &&
        decayed.is(net.minecraft.tags.EnchantmentTags.TREASURE) &&
        decayed.is(net.minecraft.tags.EnchantmentTags.TRADEABLE),
      "Decayed must be in CURSE, ON_RANDOM_LOOT, TREASURE, and TRADEABLE tags"
    );
    helper.assertTrue(
      !decayed.is(net.minecraft.tags.EnchantmentTags.IN_ENCHANTING_TABLE),
      "Decayed must not appear in enchanting table"
    );

    // 3. 与耐久和经验修补双向互斥，与效率兼容
    helper.assertTrue(
      !net.minecraft.world.item.enchantment.Enchantment.areCompatible(
        decayed,
        unbreaking
      ) &&
        !net.minecraft.world.item.enchantment.Enchantment.areCompatible(
          unbreaking,
          decayed
        ),
      "Decayed must conflict with Unbreaking"
    );
    helper.assertTrue(
      !net.minecraft.world.item.enchantment.Enchantment.areCompatible(
        decayed,
        mending
      ) &&
        !net.minecraft.world.item.enchantment.Enchantment.areCompatible(
          mending,
          decayed
        ),
      "Decayed must conflict with Mending"
    );
    helper.assertTrue(
      net.minecraft.world.item.enchantment.Enchantment.areCompatible(
        decayed,
        efficiency
      ),
      "Decayed should remain compatible with Efficiency"
    );

    // 4. 砂轮不可洗去验证（遵循原版 #minecraft:curse 行为：保留诅咒，仅清除普通附魔）
    var player = helper.makeMockPlayer(
      net.minecraft.world.level.GameType.SURVIVAL
    );
    var grindstone = new net.minecraft.world.inventory.GrindstoneMenu(
      1,
      player.getInventory()
    );
    ItemStack cursedPick = new ItemStack(
      net.minecraft.world.item.Items.DIAMOND_PICKAXE
    );
    cursedPick.enchant(decayed, 3);
    cursedPick.enchant(efficiency, 2);
    grindstone.getSlot(0).set(cursedPick);
    ItemStack grindstoneOut = grindstone.getSlot(2).getItem();
    helper.assertTrue(
      !grindstoneOut.isEmpty() &&
        grindstoneOut.getEnchantmentLevel(decayed) == 3 &&
        grindstoneOut.getEnchantmentLevel(efficiency) == 0,
      "Grindstone must retain Decayed curse while stripping non-curse enchantments"
    );

    // 5. 耐久额外消耗公式精确校验：20%/30%/50% -> +1/+1/+2 倍
    helper.assertTrue(
      aestastel.coraconic.common.enchantment.DecayedCurseHelper.computeDurabilityLoss(
        1,
        2,
        0.19F
      ) ==
        4 &&
        aestastel.coraconic.common.enchantment.DecayedCurseHelper.computeDurabilityLoss(
          1,
          2,
          0.20F
        ) ==
          2,
      "Decayed I must have 20% chance for +1x durability loss"
    );
    helper.assertTrue(
      aestastel.coraconic.common.enchantment.DecayedCurseHelper.computeDurabilityLoss(
        2,
        2,
        0.29F
      ) ==
        4 &&
        aestastel.coraconic.common.enchantment.DecayedCurseHelper.computeDurabilityLoss(
          2,
          2,
          0.30F
        ) ==
          2,
      "Decayed II must have 30% chance for +1x durability loss"
    );
    helper.assertTrue(
      aestastel.coraconic.common.enchantment.DecayedCurseHelper.computeDurabilityLoss(
        3,
        2,
        0.49F
      ) ==
        6 &&
        aestastel.coraconic.common.enchantment.DecayedCurseHelper.computeDurabilityLoss(
          3,
          2,
          0.50F
        ) ==
          2,
      "Decayed III must have 50% chance for +2x durability loss"
    );

    // 6. 实测 EnchantmentHelper.processDurabilityChange 触发额外损耗
    int triggered = 0;
    for (int i = 0; i < 200; i++) {
      int loss =
        net.minecraft.world.item.enchantment.EnchantmentHelper.processDurabilityChange(
          level,
          cursedPick,
          1
        );
      helper.assertTrue(
        loss == 1 || loss == 3,
        "Decayed III base=1 must yield 1 or 3, got " + loss
      );
      if (loss == 3) {
        triggered++;
      }
    }
    helper.assertTrue(
      triggered > 40 && triggered < 160,
      "Expected ~50% trigger rate over 200 rolls for Decayed III, got " +
        triggered
    );

    helper.succeed();
  }

  /**
   * 边界升级与「范围边界」方块：
   * 验证仅主动采矿机与区块破坏器可安装（上限 1），普通机器拒绝；
   * 范围边界方块不含水、硬度为 0（玩家秒破）、爆炸抗性等于黑曜石（1200）、无掉落；
   * 范围外 1 格存在水/熔岩/模组流体（龙息）时自动在该流体处生成范围边界，不替换实体方块。
   */
  @GameTest(template = TEMPLATE)
  public static void boundaryUpgradeSealsOutsideFluidsWithRangeBoundary(
    GameTestHelper helper
  ) {
    var level = helper.getLevel();
    var boundaryBlock = ModBlocks.RANGE_BOUNDARY.get();
    BlockState boundaryDefault = boundaryBlock.defaultBlockState();

    // 1. 验证范围边界属性：不含水、秒破（destroyTime == 0）、黑曜石爆炸抗性（1200）、无掉落表
    helper.assertTrue(
      !(boundaryBlock instanceof net.minecraft.world.level.block.SimpleWaterloggedBlock) &&
        !boundaryDefault.hasProperty(
          net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED
        ),
      "RangeBoundaryBlock must not be waterloggable"
    );
    helper.assertTrue(
      boundaryDefault.getDestroySpeed(level, BlockPos.ZERO) == 0.0F,
      "RangeBoundaryBlock must be instabreak (destroySpeed == 0)"
    );
    helper.assertTrue(
      boundaryBlock.getExplosionResistance() ==
        net.minecraft.world.level.block.Blocks.OBSIDIAN.getExplosionResistance(),
      "RangeBoundaryBlock explosion resistance must equal Obsidian (1200), got " +
        boundaryBlock.getExplosionResistance()
    );

    // 2. 普通工作机器拒绝边界升级
    helper.assertTrue(
      !aestastel.coraconic.common.machine.upgrade.MachineUpgradeType.STANDARD_MACHINE_UPGRADES.contains(
        aestastel.coraconic.common.machine.upgrade.MachineUpgradeType.BOUNDARY
      ),
      "Standard machines must not accept BOUNDARY upgrade"
    );

    // 3. 验证 MiningBoundarySealer 在范围外 1m 处封堵水、熔岩与模组流体（龙息），不触碰固体方块
    net.minecraft.core.BlockPos innerPos = helper.absolutePos(
      new net.minecraft.core.BlockPos(2, 2, 2)
    );
    net.minecraft.core.BlockPos westWater = innerPos.west();
    net.minecraft.core.BlockPos eastLava = innerPos.east();
    net.minecraft.core.BlockPos northDragon = innerPos.north();
    net.minecraft.core.BlockPos southStone = innerPos.south();
    net.minecraft.core.BlockPos aboveWaterloggedChest = innerPos.above();
    net.minecraft.core.BlockPos belowKelp = innerPos.below();

    level.setBlockAndUpdate(
      westWater,
      net.minecraft.world.level.block.Blocks.WATER.defaultBlockState()
    );
    level.setBlockAndUpdate(
      eastLava,
      net.minecraft.world.level.block.Blocks.LAVA.defaultBlockState()
    );
    level.setBlockAndUpdate(
      northDragon,
      ModBlocks.DRAGON_BREATH_BLOCK.get().defaultBlockState()
    );
    level.setBlockAndUpdate(
      southStone,
      net.minecraft.world.level.block.Blocks.STONE.defaultBlockState()
    );
    level.setBlockAndUpdate(
      belowKelp,
      net.minecraft.world.level.block.Blocks.KELP_PLANT.defaultBlockState()
    );
    level.setBlockAndUpdate(
      aboveWaterloggedChest,
      net.minecraft.world.level.block.Blocks.CHEST
        .defaultBlockState()
        .setValue(
          net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED,
          true
        )
    );
    if (
      level.getBlockEntity(aboveWaterloggedChest) instanceof
        net.minecraft.world.level.block.entity.ChestBlockEntity chestBe
    ) {
      chestBe.setItem(
        0,
        new ItemStack(net.minecraft.world.item.Items.DIAMOND, 3)
      );
    }

    aestastel.coraconic.common.mining.active.MiningBoundarySealer.sealOutsideFluidsAdjacentTo(
      level,
      innerPos,
      innerPos.getX(),
      innerPos.getX(),
      innerPos.getY(),
      innerPos.getY(),
      innerPos.getZ(),
      innerPos.getZ()
    );

    helper.assertTrue(
      level.getBlockState(westWater).is(boundaryBlock) &&
        level.getBlockState(eastLava).is(boundaryBlock) &&
        level.getBlockState(northDragon).is(boundaryBlock) &&
        level.getBlockState(belowKelp).is(boundaryBlock),
      "Boundary sealer must replace water, lava, modded fluids, and submerged kelp 1m outside range with RangeBoundary"
    );
    helper.assertTrue(
      level.getBlockState(southStone).is(net.minecraft.world.level.block.Blocks.STONE),
      "Boundary sealer must not overwrite solid blocks"
    );
    BlockState chestAfter = level.getBlockState(aboveWaterloggedChest);
    helper.assertTrue(
      chestAfter.is(net.minecraft.world.level.block.Blocks.CHEST) &&
        chestAfter.getFluidState().isEmpty() &&
        !chestAfter.getValue(
          net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED
        ),
      "Boundary sealer must drain fluid from fluid-logged Chest without replacing the block"
    );
    helper.assertTrue(
      level.getBlockEntity(aboveWaterloggedChest) instanceof
        net.minecraft.world.level.block.entity.ChestBlockEntity chestAfterBe &&
        chestAfterBe.getItem(0).is(net.minecraft.world.item.Items.DIAMOND) &&
        chestAfterBe.getItem(0).getCount() == 3,
      "Drained fluid-logged Chest must preserve all BlockEntity inventory data"
    );
    helper.assertTrue(
      !aestastel.coraconic.common.blockentity.mining.ChunkDestroyerBlockEntity.isProtectedBlock(
        level,
        westWater,
        boundaryDefault
      ),
      "ChunkDestroyer must be allowed to break RangeBoundary blocks inside its range"
    );

    helper.succeed();
  }

  /**
   * 除水升级（主动采矿机与区块破坏器专用）：
   * 验证清除范围内纯水、与凝固升级共存时水被清除而熔岩仍固化为黑曜石、
   * 含水箱子只除水并完整保留物品数据、海带与海草先采集入槽后除水。
   */
  @GameTest(template = TEMPLATE)
  public static void dewateringUpgradeDrainsWaterPreservesChestHarvestsPlantsAndOverridesSolidification(
    GameTestHelper helper
  ) {
    var level = helper.getLevel();
    helper.assertTrue(
      !aestastel.coraconic.common.machine.upgrade.MachineUpgradeType.STANDARD_MACHINE_UPGRADES.contains(
        aestastel.coraconic.common.machine.upgrade.MachineUpgradeType.DEWATERING
      ),
      "Standard machines must not accept DEWATERING upgrade"
    );

    net.minecraft.core.BlockPos absMaster = helper.absolutePos(
      new net.minecraft.core.BlockPos(2, 2, 1)
    );
    net.minecraft.core.Direction facing = net.minecraft.core.Direction.NORTH;
    BlockState masterState = ModBlocks.ACTIVE_MINER
      .get()
      .defaultBlockState()
      .setValue(
        aestastel.coraconic.common.block.mining.ActiveMinerBlock.FACING,
        facing
      );
    level.setBlockAndUpdate(absMaster, masterState);
    aestastel.coraconic.common.block.mining.ActiveMinerBlock.placeParts(
      level,
      absMaster,
      facing
    );
    var miner =
      (aestastel.coraconic.common.blockentity.mining.ActiveMinerBlockEntity) level.getBlockEntity(
        absMaster
      );
    helper.assertTrue(miner != null, "ActiveMinerBlockEntity must exist");

    // 同时安装除水升级 + 凝固升级 + 满速/满批处理
    miner
      .getUpgradeHolder()
      .tryInstall(
        aestastel.coraconic.common.machine.upgrade.MachineUpgradeType.DEWATERING,
        1
      );
    miner
      .getUpgradeHolder()
      .tryInstall(
        aestastel.coraconic.common.machine.upgrade.MachineUpgradeType.SOLIDIFICATION,
        1
      );
    miner
      .getUpgradeHolder()
      .tryInstall(
        aestastel.coraconic.common.machine.upgrade.MachineUpgradeType.SPEED,
        8
      );
    miner
      .getUpgradeHolder()
      .tryInstall(
        aestastel.coraconic.common.machine.upgrade.MachineUpgradeType.BATCH,
        4
      );
    miner.setEnergyStored(1_000_000L);
    miner.setAutoEject(false);

    int targetY = absMaster.getY() + 3;
    net.minecraft.core.BlockPos center = miner.getScanCenter();
    net.minecraft.core.BlockPos waterPos = new net.minecraft.core.BlockPos(
      center.getX() - 1,
      targetY,
      center.getZ()
    );
    net.minecraft.core.BlockPos lavaPos = new net.minecraft.core.BlockPos(
      center.getX() + 1,
      targetY,
      center.getZ()
    );
    net.minecraft.core.BlockPos chestPos = new net.minecraft.core.BlockPos(
      center.getX(),
      targetY,
      center.getZ() - 1
    );
    net.minecraft.core.BlockPos kelpPos = new net.minecraft.core.BlockPos(
      center.getX(),
      targetY,
      center.getZ() + 1
    );
    net.minecraft.core.BlockPos seagrassPos = new net.minecraft.core.BlockPos(
      center.getX(),
      targetY,
      center.getZ()
    );

    // 底部支撑石头以便海带/海草稳定放置
    level.setBlockAndUpdate(
      kelpPos.below(),
      net.minecraft.world.level.block.Blocks.STONE.defaultBlockState()
    );
    level.setBlockAndUpdate(
      seagrassPos.below(),
      net.minecraft.world.level.block.Blocks.STONE.defaultBlockState()
    );
    level.setBlockAndUpdate(
      waterPos,
      net.minecraft.world.level.block.Blocks.WATER.defaultBlockState()
    );
    level.setBlockAndUpdate(
      lavaPos,
      net.minecraft.world.level.block.Blocks.LAVA.defaultBlockState()
    );
    level.setBlockAndUpdate(
      chestPos,
      net.minecraft.world.level.block.Blocks.CHEST
        .defaultBlockState()
        .setValue(
          net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED,
          true
        )
    );
    if (
      level.getBlockEntity(chestPos) instanceof
        net.minecraft.world.level.block.entity.ChestBlockEntity chestBe
    ) {
      chestBe.setItem(
        0,
        new ItemStack(net.minecraft.world.item.Items.EMERALD, 5)
      );
    }
    level.setBlockAndUpdate(
      kelpPos,
      net.minecraft.world.level.block.Blocks.KELP.defaultBlockState()
    );
    level.setBlockAndUpdate(
      seagrassPos,
      net.minecraft.world.level.block.Blocks.SEAGRASS.defaultBlockState()
    );

    miner.setBounds(2, targetY, targetY);
    for (int t = 0; t < 30; t++) {
      miner.tick();
    }

    // 1. 水被直接清除为空气（凝固升级不再把水变成浮冰），而熔岩仍被凝固升级固化为黑曜石
    helper.assertTrue(
      level.getBlockState(waterPos).isAir(),
      "Dewatering must clear water to AIR even when Solidification is installed, got " +
        level.getBlockState(waterPos)
    );
    helper.assertTrue(
      level.getBlockState(lavaPos).is(net.minecraft.world.level.block.Blocks.OBSIDIAN),
      "Solidification must still turn lava into Obsidian when co-installed with Dewatering, got " +
        level.getBlockState(lavaPos)
    );

    // 2. 含水箱子仅除水，保留箱子方块与内部 5 个绿宝石
    BlockState chestAfter = level.getBlockState(chestPos);
    helper.assertTrue(
      chestAfter.is(net.minecraft.world.level.block.Blocks.CHEST) &&
        chestAfter.getFluidState().isEmpty() &&
        !chestAfter.getValue(
          net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED
        ),
      "Dewatering must drain waterlogged Chest without breaking it"
    );
    helper.assertTrue(
      level.getBlockEntity(chestPos) instanceof
        net.minecraft.world.level.block.entity.ChestBlockEntity afterChestBe &&
        afterChestBe.getItem(0).is(net.minecraft.world.item.Items.EMERALD) &&
        afterChestBe.getItem(0).getCount() == 5,
      "Drained Chest must retain all BlockEntity inventory data"
    );

    // 3. 海带与海草被清除且采集到输出栏
    helper.assertTrue(
      level.getBlockState(kelpPos).isAir() &&
        level.getBlockState(seagrassPos).isAir(),
      "Dewatering must clear Kelp and Seagrass to AIR"
    );
    boolean hasKelp = false;
    boolean hasSeagrass = false;
    for (int i = 0; i < 27; i++) {
      ItemStack out = miner.getItem(i);
      if (out.is(net.minecraft.world.item.Items.KELP)) {
        hasKelp = true;
      }
      if (out.is(net.minecraft.world.item.Items.SEAGRASS)) {
        hasSeagrass = true;
      }
    }
    helper.assertTrue(
      hasKelp && hasSeagrass,
      "Dewatering must harvest both Kelp and Seagrass into output slots (kelp=" +
        hasKelp +
        ", seagrass=" +
        hasSeagrass +
        ")"
    );

    level.removeBlock(absMaster, false);
    helper.succeed();
  }

  /**
   * 高速空子区块快跳扫描算法验证：
   * 在整区块上方存在大量全空子区块（例如 y=319 降至低空）时，
   * 单 tick 即可跳过数万格天空空气并直接命中目标方块，且开启边界升级时仍不漏封外围流体。
   */
  @GameTest(template = TEMPLATE)
  public static void fastScannerSkipsEmptyAirSectionsInSingleTick(
    GameTestHelper helper
  ) {
    var level = helper.getLevel();
    net.minecraft.core.BlockPos absMaster = helper.absolutePos(
      new net.minecraft.core.BlockPos(2, 2, 1)
    );
    int chunkMinX = (absMaster.getX() >> 4) << 4;
    int chunkMaxX = chunkMinX + 15;
    int chunkMinZ = (absMaster.getZ() >> 4) << 4;
    int chunkMaxZ = chunkMinZ + 15;
    int maxY = level.getMaxBuildHeight() - 1;
    // 从 maxY 向下跨越 64 格高（16,384 格空气）在低层放置 1 块目标石头
    int lowY = maxY - 64;
    net.minecraft.core.BlockPos targetPos = new net.minecraft.core.BlockPos(
      chunkMinX + 4,
      lowY,
      chunkMinZ + 4
    );
    level.setBlockAndUpdate(
      targetPos,
      net.minecraft.world.level.block.Blocks.GOLD_ORE.defaultBlockState()
    );

    var cursor =
      new aestastel.coraconic.common.mining.active.MiningFastScanner.CursorState(
        chunkMinX,
        maxY,
        chunkMinZ,
        0L,
        false
      );
    java.util.List<Long> found = new java.util.ArrayList<>();
    aestastel.coraconic.common.mining.active.MiningFastScanner.advance(
      level,
      cursor,
      chunkMinX,
      chunkMaxX,
      lowY,
      maxY,
      chunkMinZ,
      chunkMaxZ,
      512,
      false,
      () -> found.size() < 64,
      (pos, state) -> state.is(net.minecraft.world.level.block.Blocks.GOLD_ORE),
      found::add
    );

    long expectedPositions = 16L * 16L * (maxY - lowY + 1L);
    helper.assertTrue(
      cursor.complete &&
        cursor.scannedPositions == expectedPositions &&
        found.size() == 1 &&
        found.getFirst() == targetPos.asLong(),
      "Fast scanner must skip 16,000+ empty air blocks and find deep target in a single tick (complete=" +
        cursor.complete +
        ", scanned=" +
        cursor.scannedPositions +
        "/" +
        expectedPositions +
        ", found=" +
        found.size() +
        ")"
    );

    // 清理测试方块
    level.setBlockAndUpdate(
      targetPos,
      net.minecraft.world.level.block.Blocks.AIR.defaultBlockState()
    );
    helper.succeed();
  }

  /**
   * 大面积水域防无限水回填验证（方案 A + B）：
   * 在 5×5 封闭水池中逐格除水时（无批处理，1 格/t），所有 25 格水源均被彻底清除且不会再生回填，
   * 且运行期间 CreateFluidSourceEvent 对范围内水体返回 canConvert == false。
   */
  @GameTest(template = TEMPLATE)
  public static void dewateringLargeWaterPoolDoesNotRefill(
    GameTestHelper helper
  ) {
    var level = helper.getLevel();
    net.minecraft.core.BlockPos absMaster = helper.absolutePos(
      new net.minecraft.core.BlockPos(2, 2, 1)
    );
    net.minecraft.core.Direction facing = net.minecraft.core.Direction.NORTH;
    BlockState masterState = ModBlocks.ACTIVE_MINER
      .get()
      .defaultBlockState()
      .setValue(
        aestastel.coraconic.common.block.mining.ActiveMinerBlock.FACING,
        facing
      );
    level.setBlockAndUpdate(absMaster, masterState);
    aestastel.coraconic.common.block.mining.ActiveMinerBlock.placeParts(
      level,
      absMaster,
      facing
    );
    var miner =
      (aestastel.coraconic.common.blockentity.mining.ActiveMinerBlockEntity) level.getBlockEntity(
        absMaster
      );
    helper.assertTrue(miner != null, "ActiveMinerBlockEntity must exist");

    miner
      .getUpgradeHolder()
      .tryInstall(
        aestastel.coraconic.common.machine.upgrade.MachineUpgradeType.DEWATERING,
        1
      );
    miner
      .getUpgradeHolder()
      .tryInstall(
        aestastel.coraconic.common.machine.upgrade.MachineUpgradeType.SPEED,
        8
      );
    miner.setEnergyStored(1_000_000L);
    miner.setAutoEject(false);

    int poolY = absMaster.getY() + 3;
    net.minecraft.core.BlockPos center = miner.getScanCenter();
    // 铺设 5×5 连续水源池与底板，制造最容易触发无限水回填的场景
    for (int dx = -2; dx <= 2; dx++) {
      for (int dz = -2; dz <= 2; dz++) {
        net.minecraft.core.BlockPos p = new net.minecraft.core.BlockPos(
          center.getX() + dx,
          poolY,
          center.getZ() + dz
        );
        level.setBlockAndUpdate(
          p.below(),
          net.minecraft.world.level.block.Blocks.STONE.defaultBlockState()
        );
        level.setBlockAndUpdate(
          p,
          net.minecraft.world.level.block.Blocks.WATER.defaultBlockState()
        );
      }
    }

    miner.setBounds(2, poolY, poolY);
    miner.tick();

    // 验证运行期 CreateFluidSourceEvent 在范围内禁止水源再生
    net.minecraft.core.BlockPos midPool = new net.minecraft.core.BlockPos(
      center.getX(),
      poolY,
      center.getZ()
    );
    var sourceEvent =
      new net.neoforged.neoforge.event.level.block.CreateFluidSourceEvent(
        level,
        midPool,
        net.minecraft.world.level.block.Blocks.WATER.defaultBlockState()
      );
    net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(sourceEvent);
    helper.assertTrue(
      !sourceEvent.canConvert(),
      "Active dewatering zone must deny CreateFluidSourceEvent for water"
    );

    // 逐格运行 40 tick 清理 25 格大面积水域
    for (int t = 0; t < 40; t++) {
      miner.tick();
    }

    for (int dx = -2; dx <= 2; dx++) {
      for (int dz = -2; dz <= 2; dz++) {
        net.minecraft.core.BlockPos p = new net.minecraft.core.BlockPos(
          center.getX() + dx,
          poolY,
          center.getZ() + dz
        );
        helper.assertTrue(
          level.getBlockState(p).isAir(),
          "Large 5x5 water pool must not refill after dewatering at " +
            p +
            ", got " +
            level.getBlockState(p)
        );
      }
    }

    // 完成后自动注销活跃除水区域
    helper.assertTrue(
      !aestastel.coraconic.common.mining.active.MiningDewaterer.isInActiveDewateringZone(
        level,
        midPool
      ),
      "Finished miner must unregister its active dewatering zone"
    );

    level.removeBlock(absMaster, false);
    helper.succeed();
  }

  @GameTest(template = TEMPLATE)
  public static void suiteRecipesLoadedAndValid(GameTestHelper helper) {
    var recipeManager = helper.getLevel().getRecipeManager();

    String[] etchingRecipes = {
      "circuit_etching/blank_suite_module",
      "circuit_etching/blank_suite_module_from_clear_wafer",
      "circuit_etching/resonance_module_coupler",
    };
    for (String path : etchingRecipes) {
      var id = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        path
      );
      var holder = recipeManager.byKey(id).orElse(null);
      helper.assertTrue(
        holder != null &&
          holder.value() instanceof
            aestastel.coraconic.common.recipe.CircuitEtchingRecipe recipe &&
          recipe.ingredients().size() >= 1 &&
          recipe.ingredients().size() <= 5 &&
          recipe.energy() > 0 &&
          recipe.time() > 0,
        "Missing or invalid suite circuit etching recipe: " + id
      );
    }

    String[] assemblingRecipes = {
      "instrument_assembling/suite_chassis_frame",
      "instrument_assembling/system_installer",
      "instrument_assembling/coraconic_suite_kit",
      "instrument_assembling/aviraconic_suite_kit",
      "instrument_assembling/emberaconic_suite_kit",
      "instrument_assembling/damage_boost_module_1",
      "instrument_assembling/damage_boost_module_2",
      "instrument_assembling/damage_boost_module_3",
      "instrument_assembling/damage_multiplier_module_1",
      "instrument_assembling/damage_multiplier_module_2",
      "instrument_assembling/damage_multiplier_module_3",
      "instrument_assembling/mining_speed_module_1",
      "instrument_assembling/mining_speed_module_2",
      "instrument_assembling/mining_speed_module_3",
      "instrument_assembling/attack_speed_boost_module_1",
      "instrument_assembling/attack_speed_boost_module_2",
      "instrument_assembling/attack_speed_boost_module_3",
      "instrument_assembling/fortune_looting_module_1",
      "instrument_assembling/fortune_looting_module_2",
      "instrument_assembling/fortune_looting_module_3",
      "instrument_assembling/reach_extension_module_1",
      "instrument_assembling/reach_extension_module_2",
      "instrument_assembling/reach_extension_module_3",
      "instrument_assembling/silk_touch_module",
      "instrument_assembling/damage_reflection_module_1",
      "instrument_assembling/damage_reflection_module_2",
      "instrument_assembling/damage_reflection_module_3",
      "instrument_assembling/effect_filter_module_1",
      "instrument_assembling/effect_filter_module_2",
      "instrument_assembling/effect_filter_module_3",
      "instrument_assembling/health_boost_module_1",
      "instrument_assembling/health_boost_module_2",
      "instrument_assembling/health_boost_module_3",
      "instrument_assembling/knockback_resistance_module_1",
      "instrument_assembling/knockback_resistance_module_2",
      "instrument_assembling/knockback_resistance_module_3",
      "instrument_assembling/durability_module_1",
      "instrument_assembling/durability_module_2",
      "instrument_assembling/durability_module_3",
    };
    for (String path : assemblingRecipes) {
      var id = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        path
      );
      var holder = recipeManager.byKey(id).orElse(null);
      helper.assertTrue(
        holder != null &&
          holder.value() instanceof
            aestastel.coraconic.common.recipe.InstrumentAssemblingRecipe recipe &&
          recipe.ingredients().size() >= 1 &&
          recipe.ingredients().size() <= 5 &&
          recipe.energy() > 0 &&
          recipe.time() > 0,
        "Missing or invalid suite instrument assembling recipe: " + id
      );
    }

    helper.succeed();
  }

  @GameTest(template = TEMPLATE)
  public static void transferRecipesLoadedAndValid(GameTestHelper helper) {
    var recipeManager = helper.getLevel().getRecipeManager();

    String[] craftingRecipes = {
      "wireless_transceiver",
      "frequency_resonator",
      "transfer_linker",
      "energy_terminal_primitive",
      "energy_relay_primitive",
      "energy_emitter_primitive",
      "energy_forwarder_primitive",
      "fluid_terminal_primitive",
      "fluid_relay_primitive",
      "fluid_emitter_primitive",
      "fluid_forwarder_primitive",
      "item_terminal_primitive",
      "item_relay_primitive",
      "item_emitter_primitive",
      "item_forwarder_primitive",
    };
    for (String path : craftingRecipes) {
      var id = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        path
      );
      helper.assertTrue(
        recipeManager.byKey(id).isPresent(),
        "Missing transfer crafting recipe: " + id
      );
    }

    for (String path : new String[] {
      "circuit_etching/wireless_transceiver",
      "circuit_etching/frequency_resonator",
    }) {
      var id = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        path
      );
      var holder = recipeManager.byKey(id).orElse(null);
      helper.assertTrue(
        holder != null &&
          holder.value() instanceof
            aestastel.coraconic.common.recipe.CircuitEtchingRecipe recipe &&
          recipe.ingredients().size() >= 1 &&
          recipe.ingredients().size() <= 5,
        "Missing or invalid transfer circuit etching recipe: " + id
      );
    }

    for (var type : aestastel.coraconic.common.transfer.TransferType.values()) {
      for (var role : aestastel.coraconic.common.transfer.TransferNodeRole.values()) {
        for (var tier : new aestastel.coraconic.common.machine.MachineTier[] {
          aestastel.coraconic.common.machine.MachineTier.ENHANCED,
          aestastel.coraconic.common.machine.MachineTier.ASCENDANT,
          aestastel.coraconic.common.machine.MachineTier.SUPERIOR,
        }) {
          String path =
            "instrument_assembling/" +
            aestastel.coraconic.common.transfer.TransferProfiles.get(
              type,
              role,
              tier
            ).registryPath();
          var id = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
            CoraconicTech.MODID,
            path
          );
          var holder = recipeManager.byKey(id).orElse(null);
          helper.assertTrue(
            holder != null &&
              holder.value() instanceof
                aestastel.coraconic.common.recipe.InstrumentAssemblingRecipe recipe &&
              recipe.ingredients().size() == 5 &&
              recipe.energy() > 0 &&
              recipe.time() > 0,
            "Missing or invalid transfer upgrade recipe: " + id
          );
        }
      }
    }

    helper.succeed();
  }

  @GameTest(template = TEMPLATE)
  public static void elementTransmutationMachineEndToEnd(
    GameTestHelper helper
  ) {
    var profile = aestastel.coraconic.common.machine.MachineProfiles.ELEMENT_TRANSMUTATION;
    helper.assertTrue(
      profile.tier() == aestastel.coraconic.common.machine.MachineTier.SUPERIOR &&
        profile.energyCapacity() == 3_200_000_000L &&
        profile.maxEnergyInput() == 313_600L &&
        profile.maxEnergyOutput() == 0L &&
        profile.processingCapacity() == 1,
      "Unexpected Element Transmutation Machine profile: " + profile
    );

    Integer color =
      aestastel.coraconic.common.item.TierNameColoring.resolveTierColor(
        "element_transmutation_machine"
      );
    helper.assertTrue(
      Integer.valueOf(0xE05C4F).equals(color),
      "Expected Superior RGB 0xE05C4F for element_transmutation_machine, got: " +
        color
    );

    var recipeManager = helper.getLevel().getRecipeManager();
    var machineRecipeId = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
      CoraconicTech.MODID,
      "instrument_assembling/element_transmutation_machine"
    );
    helper.assertTrue(
      recipeManager.byKey(machineRecipeId).isPresent(),
      "Missing machine crafting recipe: " + machineRecipeId
    );

    String[] transmutationRecipes = {
      "coraconic_element",
      "aviraconic_element",
      "emberaconic_element",
      "emberaconic_diamond_structured_crystal",
      "plume_of_dusk",
      "netherite_scrap",
      "echo_shard",
      "shulker_shell",
      "nether_star",
      "heart_of_the_sea",
    };
    for (String name : transmutationRecipes) {
      var id = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        "element_transmutation/" + name
      );
      var holder = recipeManager.byKey(id).orElse(null);
      helper.assertTrue(
        holder != null &&
          holder.value() instanceof
            aestastel.coraconic.common.recipe.ElementTransmutationRecipe recipe &&
          recipe.ingredients().size() >= 1 &&
          recipe.ingredients().size() <= 5 &&
          recipe.energy() > 0 &&
          recipe.time() > 0,
        "Missing or invalid element transmutation recipe: " + id
      );
    }

    var pos = new net.minecraft.core.BlockPos(1, 2, 1);
    helper.setBlock(pos, ModBlocks.ELEMENT_TRANSMUTATION_MACHINE.get());
    var be = helper.getBlockEntity(pos);
    helper.assertTrue(
      be instanceof
        aestastel.coraconic.common.blockentity.ElementTransmutationMachineBlockEntity,
      "Expected ElementTransmutationMachineBlockEntity at " + pos
    );
    var machine =
      (aestastel.coraconic.common.blockentity.ElementTransmutationMachineBlockEntity) be;

    // Verify 4 standard upgrades are supported
    var upgrades = machine.getUpgradeHolder();
    for (var type : aestastel.coraconic.common.machine.upgrade.MachineUpgradeType.STANDARD_MACHINE_UPGRADES) {
      helper.assertTrue(
        upgrades.supports(type),
        "Element transmutation machine should support upgrade: " + type
      );
    }

    // Place unordered inputs for coraconic_element (stone x8, redstone x1)
    machine.setEnergyStored(500_000L);
    machine.setItem(
      3,
      new net.minecraft.world.item.ItemStack(
        net.minecraft.world.item.Items.STONE,
        8
      )
    );
    machine.setItem(
      1,
      new net.minecraft.world.item.ItemStack(
        net.minecraft.world.item.Items.REDSTONE,
        1
      )
    );

    for (int t = 0; t < 65; t++) {
      machine.tick();
    }

    var out = machine.getItem(
      aestastel.coraconic.common.blockentity.ElementTransmutationMachineBlockEntity.OUTPUT_SLOT
    );
    helper.assertTrue(
      !out.isEmpty() &&
        out.is(aestastel.coraconic.common.item.ModItems.CORACONIC_ELEMENT.get()) &&
        out.getCount() == 16,
      "Expected 16x coraconic_element output, got: " + out
    );
    helper.assertTrue(
      machine.getEnergyStoredLong() == 340_000L,
      "Expected 340,000 FE remaining after 160,000 FE recipe, got: " +
        machine.getEnergyStoredLong()
    );

    helper.succeed();
  }

  @GameTest(template = TEMPLATE)
  public static void fluidCrystallizingMachineEndToEnd(GameTestHelper helper) {
    var primitive = aestastel.coraconic.common.machine.MachineProfiles.FLUID_CRYSTALLIZING_PRIMITIVE;
    var enhanced = aestastel.coraconic.common.machine.MachineProfiles.FLUID_CRYSTALLIZING_ENHANCED;
    var ascendant = aestastel.coraconic.common.machine.MachineProfiles.FLUID_CRYSTALLIZING_ASCENDANT;
    var superior = aestastel.coraconic.common.machine.MachineProfiles.FLUID_CRYSTALLIZING_SUPERIOR;
    helper.assertTrue(
      primitive.processingCapacity() == 1 &&
        enhanced.processingCapacity() == 3 &&
        ascendant.processingCapacity() == 5 &&
        superior.processingCapacity() == 7 &&
        primitive.energyCapacity() == 320_000L &&
        enhanced.energyCapacity() == 640_000L &&
        ascendant.energyCapacity() == 2_080_000L &&
        superior.energyCapacity() == 8_000_000L,
      "Unexpected Fluid Crystallizer tier profiles"
    );

    var recipeManager = helper.getLevel().getRecipeManager();
    String[] recipes = { "water_to_ice", "lava_to_obsidian" };
    for (String name : recipes) {
      var id = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        "fluid_crystallizing/" + name
      );
      var holder = recipeManager.byKey(id).orElse(null);
      helper.assertTrue(
        holder != null &&
          holder.value() instanceof
            aestastel.coraconic.common.recipe.FluidCrystallizingRecipe recipe &&
          recipe.energy() > 0 &&
          recipe.time() > 0,
        "Missing or invalid fluid crystallizing recipe: " + id
      );
    }

    var pos = new net.minecraft.core.BlockPos(1, 2, 1);
    helper.setBlock(pos, ModBlocks.FLUID_CRYSTALLIZING_MACHINE_ENHANCED.get());
    var be = helper.getBlockEntity(pos);
    helper.assertTrue(
      be instanceof
        aestastel.coraconic.common.blockentity.FluidCrystallizingMachineBlockEntity,
      "Expected FluidCrystallizingMachineBlockEntity at " + pos
    );
    var machine =
      (aestastel.coraconic.common.blockentity.FluidCrystallizingMachineBlockEntity) be;

    helper.assertTrue(
      machine.getThreadCount() == 3 &&
        machine.getTankCapacity() == 16_000 &&
        machine.getEnergySlotIndex() == 6,
      "Unexpected Enhanced Fluid Crystallizer slot/tank layout"
    );

    var upgrades = machine.getUpgradeHolder();
    for (var type : aestastel.coraconic.common.machine.upgrade.MachineUpgradeType.STANDARD_MACHINE_UPGRADES) {
      helper.assertTrue(
        upgrades.supports(type),
        "Fluid crystallizer should support upgrade: " + type
      );
    }

    // Put a water bucket in thread 0's container input slot (slot 0) and 50,000 FE
    machine.setEnergyStored(50_000L);
    machine.setItem(
      0,
      new net.minecraft.world.item.ItemStack(
        net.minecraft.world.item.Items.WATER_BUCKET,
        1
      )
    );

    for (int t = 0; t < 65; t++) {
      machine.tick();
    }

    var drainedContainer = machine.getItem(0);
    helper.assertTrue(
      drainedContainer.is(net.minecraft.world.item.Items.BUCKET) &&
        drainedContainer.getCount() == 1,
      "Expected empty bucket in thread 0 input slot, got: " + drainedContainer
    );

    var out = machine.getItem(3); // threadCount (3) + line 0
    helper.assertTrue(
      !out.isEmpty() &&
        out.is(net.minecraft.world.item.Items.ICE) &&
        out.getCount() == 1,
      "Expected 1x minecraft:ice output, got: " + out
    );
    helper.assertTrue(
      machine.getFluidInLine(0).isEmpty(),
      "Expected thread 0 fluid tank to be empty after crystallization, got: " +
        machine.getFluidInLine(0)
    );
    helper.assertTrue(
      machine.getEnergyStoredLong() == 40_000L,
      "Expected 40,000 FE remaining after 10,000 FE recipe, got: " +
        machine.getEnergyStoredLong()
    );

    helper.succeed();
  }

  @GameTest(template = TEMPLATE)
  public static void dragonBreathFluidEndToEnd(GameTestHelper helper) {
    var still = aestastel.coraconic.common.fluid.ModFluids.DRAGON_BREATH.get();
    var flowing =
      aestastel.coraconic.common.fluid.ModFluids.FLOWING_DRAGON_BREATH.get();
    helper.assertTrue(
      still.builtInRegistryHolder().is(
        aestastel.coraconic.common.tag.ModFluidTags.DRAGON_BREATH
      ) &&
        flowing.builtInRegistryHolder().is(
          aestastel.coraconic.common.tag.ModFluidTags.DRAGON_BREATH
        ),
      "Dragon's breath fluid should carry common tag #c:dragon_breath"
    );

    var bucket = ModItems.DRAGON_BREATH_BUCKET.get();
    helper.assertTrue(
      bucket.builtInRegistryHolder().is(
        aestastel.coraconic.common.tag.ModItemTags.BUCKETS_DRAGON_BREATH
      ),
      "Dragon's breath bucket should carry common tag #c:buckets/dragon_breath"
    );

    var bottle = new net.minecraft.world.item.ItemStack(
      net.minecraft.world.item.Items.DRAGON_BREATH,
      1
    );
    var cap = bottle.getCapability(
      net.neoforged.neoforge.capabilities.Capabilities.FluidHandler.ITEM
    );
    helper.assertTrue(
      cap != null &&
        cap.getFluidInTank(0).getFluid().isSame(still) &&
        cap.getFluidInTank(0).getAmount() == 250,
      "Expected vanilla dragon_breath bottle to provide 250 mB dragon_breath fluid"
    );

    var pos = new net.minecraft.core.BlockPos(1, 2, 1);
    helper.setBlock(pos, ModBlocks.FLUID_CRYSTALLIZING_MACHINE_PRIMITIVE.get());
    var machine =
      (aestastel.coraconic.common.blockentity.FluidCrystallizingMachineBlockEntity) helper.getBlockEntity(
        pos
      );
    machine.setEnergyStored(30_000L);
    machine.setItem(0, bottle);
    machine.tick();

    helper.assertTrue(
      machine.getItem(0).is(net.minecraft.world.item.Items.GLASS_BOTTLE) &&
        machine.getItem(0).getCount() == 1,
      "Expected drained dragon_breath bottle to become glass_bottle, got: " +
        machine.getItem(0)
    );
    helper.assertTrue(
      machine.getFluidInLine(0).getFluid().isSame(still) &&
        machine.getFluidInLine(0).getAmount() == 250,
      "Expected 250 mB dragon_breath in line 0 tank, got: " +
        machine.getFluidInLine(0)
    );

    for (int t = 0; t < 85; t++) {
      machine.tick();
    }

    var crystalOut = machine.getItem(1); // primitive has 1 thread: output slot = 1
    helper.assertTrue(
      crystalOut.is(ModItems.DRAGON_BREATH_CRYSTAL.get()) &&
        crystalOut.getCount() == 1,
      "Expected 1x dragon_breath_crystal from 250 mB dragon_breath, got: " +
        crystalOut
    );
    helper.assertTrue(
      machine.getFluidInLine(0).isEmpty(),
      "Expected line 0 tank empty after crystallizing dragon_breath"
    );
    helper.assertTrue(
      machine.getEnergyStoredLong() == 10_000L,
      "Expected 10,000 FE remaining after 20,000 FE recipe, got: " +
        machine.getEnergyStoredLong()
    );

    helper.succeed();
  }

  @GameTest(template = TEMPLATE)
  public static void activeMinerRecipeChainLoaded(GameTestHelper helper) {
    var recipeManager = helper.getLevel().getRecipeManager();
    String[] requiredRecipes = {
      "steel_casing",
      "circuit_etching/geological_scanner_array",
      "instrument_assembling/resonance_drill_head",
      "instrument_assembling/active_miner",
      "instrument_assembling/backfill_upgrade_plugin",
      "instrument_assembling/solidification_upgrade_plugin",
    };
    for (String path : requiredRecipes) {
      var id = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        path
      );
      helper.assertTrue(
        recipeManager.byKey(id).isPresent(),
        "Missing active miner recipe chain entry: " + id
      );
    }
    helper.succeed();
  }

  @GameTest(template = TEMPLATE)
  public static void primitiveSteelCasingRecipesLoaded(GameTestHelper helper) {
    var recipeManager = helper.getLevel().getRecipeManager();
    String[] requiredRecipes = {
      "instrument_assembling_machine_primitive",
      "circuit_etching_machine_primitive",
      "crushing_machine_primitive",
      "smelting_metallurgy_furnace_primitive",
      "resonance_crystallizing_machine_primitive",
      "fluid_crystallizing_machine_primitive",
      "item_storage_unit_primitive",
      "fluid_storage_unit_primitive",
      "energy_storage_unit_primitive",
      "instrument_assembling/solar_generator_primitive",
      "instrument_assembling/geomagnetic_generator_primitive",
      "instrument_assembling/heat_generator_enhanced",
      "instrument_assembling/alloying_furnace_enhanced",
    };
    for (String path : requiredRecipes) {
      var id = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        path
      );
      helper.assertTrue(
        recipeManager.byKey(id).isPresent(),
        "Missing primitive/enhanced steel casing recipe: " + id
      );
    }
    helper.succeed();
  }

  @GameTest(template = TEMPLATE)
  public static void multiblockRecipesLoaded(GameTestHelper helper) {
    var recipeManager = helper.getLevel().getRecipeManager();
    String[] requiredRecipes = {
      "multiblock_blank_port",
      "multiblock_energy_input_port",
      "multiblock_energy_output_port",
      "multiblock_item_input_port",
      "multiblock_item_output_port",
      "multiblock_energy_input_port_from_output",
      "multiblock_energy_output_port_from_input",
      "multiblock_item_input_port_from_output",
      "multiblock_item_output_port_from_input",
      "void_extractor_frame_primitive",
      "instrument_assembling/void_extractor_frame_enhanced",
      "instrument_assembling/void_extractor_frame_ascendant",
      "instrument_assembling/void_extractor_frame_superior",
      "instrument_assembling/void_extractor_core_primitive",
      "instrument_assembling/void_extractor_core_enhanced",
      "instrument_assembling/void_extractor_core_ascendant",
      "instrument_assembling/void_extractor_core_superior",
      "instrument_assembling/void_extractor_speed_module",
      "instrument_assembling/void_extractor_efficiency_module",
      "instrument_assembling/void_extractor_fortune_module",
      "instrument_assembling/void_extractor_precision_module",
      "instrument_assembling/void_extractor_buffer_module",
    };
    for (String path : requiredRecipes) {
      var id = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        path
      );
      helper.assertTrue(
        recipeManager.byKey(id).isPresent(),
        "Missing multiblock structure recipe: " + id
      );
    }
    helper.succeed();
  }

  /**
   * 流体提取泵端到端测试：
   * 验证 12×12×16 碰撞箱、四面能量输入 + 顶面流体输出面限制、3 类插件升级支持、
   * 96 B 缓存、抽水不消耗水源、连通非水流体（熔岩）由外及内抽取并忽略不连通源、
   * 流体输出物品槽装桶、顶面主动推液及合成配方加载。
   */
  @GameTest(template = TEMPLATE)
  public static void fluidExtractionPumpEndToEnd(GameTestHelper helper) {
    var level = helper.getLevel();
    var shape =
      aestastel.coraconic.common.block.FluidExtractionPumpBlock.SHAPE.bounds();
    helper.assertTrue(
      Math.abs(shape.minX - 2.0 / 16.0) < 1e-6 &&
        Math.abs(shape.maxX - 14.0 / 16.0) < 1e-6 &&
        Math.abs(shape.minY - 0.0) < 1e-6 &&
        Math.abs(shape.maxY - 1.0) < 1e-6 &&
        Math.abs(shape.minZ - 2.0 / 16.0) < 1e-6 &&
        Math.abs(shape.maxZ - 14.0 / 16.0) < 1e-6,
      "Fluid Extraction Pump shape must be 12x12x16 pixels"
    );

    var pumpRelPos = new net.minecraft.core.BlockPos(2, 4, 2);
    helper.setBlock(pumpRelPos, ModBlocks.FLUID_EXTRACTION_PUMP.get());
    var be = helper.getBlockEntity(pumpRelPos);
    helper.assertTrue(
      be instanceof aestastel.coraconic.common.blockentity.FluidExtractionPumpBlockEntity,
      "Expected FluidExtractionPumpBlockEntity"
    );
    var pump =
      (aestastel.coraconic.common.blockentity.FluidExtractionPumpBlockEntity) be;
    var absPump = helper.absolutePos(pumpRelPos);

    // 0.5 四面支架联动校验：水平相邻实心方块时对应方向伸出支架，上下方方块不触发支架
    level.setBlockAndUpdate(
      absPump.east(),
      net.minecraft.world.level.block.Blocks.STONE.defaultBlockState()
    );
    level.setBlockAndUpdate(
      absPump.above(),
      net.minecraft.world.level.block.Blocks.STONE.defaultBlockState()
    );
    var pumpStateWithEast = level.getBlockState(absPump);
    helper.assertTrue(
      pumpStateWithEast.getValue(
        aestastel.coraconic.common.block.FluidExtractionPumpBlock.EAST
      ) &&
        !pumpStateWithEast.getValue(
          aestastel.coraconic.common.block.FluidExtractionPumpBlock.WEST
        ) &&
        !pumpStateWithEast.getValue(
          aestastel.coraconic.common.block.FluidExtractionPumpBlock.NORTH
        ) &&
        !pumpStateWithEast.getValue(
          aestastel.coraconic.common.block.FluidExtractionPumpBlock.SOUTH
        ),
      "Pump must attach horizontal strut on EAST only (not UP/DOWN)"
    );
    level.removeBlock(absPump.east(), false);
    level.removeBlock(absPump.above(), false);
    helper.assertTrue(
      !level
        .getBlockState(absPump)
        .getValue(
          aestastel.coraconic.common.block.FluidExtractionPumpBlock.EAST
        ),
      "Removing EAST neighbor must retract pump strut"
    );

    helper.assertTrue(
      pump.getFluidCapacity() == 96_000 &&
        pump.getEnergyCapacityLong() == 640_000L,
      "Pump must default to 96B fluid tank and 640,000 FE energy buffer"
    );

    // 1. 面配置能力验证：四面能量输入（顶/底无能量能力），顶面流体输出（其余五面无流体能力）
    helper.assertTrue(
      level.getCapability(
        net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage.BLOCK,
        absPump,
        net.minecraft.core.Direction.UP
      ) ==
      null &&
        level.getCapability(
          net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage.BLOCK,
          absPump,
          net.minecraft.core.Direction.DOWN
        ) ==
        null &&
        level.getCapability(
          net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage.BLOCK,
          absPump,
          net.minecraft.core.Direction.NORTH
        ) !=
        null,
      "Pump energy capability must only expose on the 4 horizontal sides"
    );
    helper.assertTrue(
      level.getCapability(
        net.neoforged.neoforge.capabilities.Capabilities.FluidHandler.BLOCK,
        absPump,
        net.minecraft.core.Direction.UP
      ) !=
      null &&
        level.getCapability(
          net.neoforged.neoforge.capabilities.Capabilities.FluidHandler.BLOCK,
          absPump,
          net.minecraft.core.Direction.DOWN
        ) ==
        null &&
        level.getCapability(
          net.neoforged.neoforge.capabilities.Capabilities.FluidHandler.BLOCK,
          absPump,
          net.minecraft.core.Direction.EAST
        ) ==
        null,
      "Pump fluid capability must only expose on the UP face"
    );
    helper.assertTrue(
      pump.cycleRelativeFaceMode(
        aestastel.coraconic.common.energy.EnergyRelativeFace.UP,
        false
      ) ==
      aestastel.coraconic.common.energy.EnergyFaceMode.BLOCKED &&
        pump.cycleRelativeFluidFaceMode(
          aestastel.coraconic.common.energy.EnergyRelativeFace.FRONT,
          false
        ) ==
        aestastel.coraconic.common.energy.EnergyFaceMode.BLOCKED,
      "Unsupported pump faces must stay locked to BLOCKED when cycled"
    );

    // 2. 插件升级验证：支持 速度 / 储能 / 能耗，拒绝批处理与采矿专用插件
    var upgrades = pump.getUpgradeHolder();
    helper.assertTrue(
      upgrades.supports(
        aestastel.coraconic.common.machine.upgrade.MachineUpgradeType.SPEED
      ) &&
        upgrades.supports(
          aestastel.coraconic.common.machine.upgrade.MachineUpgradeType.ENERGY_STORAGE
        ) &&
        upgrades.supports(
          aestastel.coraconic.common.machine.upgrade.MachineUpgradeType.ENERGY_CONSUMPTION
        ) &&
        !upgrades.supports(
          aestastel.coraconic.common.machine.upgrade.MachineUpgradeType.BATCH
        ),
      "Pump must support SPEED/ENERGY_STORAGE/ENERGY_CONSUMPTION only (no BATCH)"
    );

    // 3. 抽水验证：正下方 1 格水源，每 tick 固定增加 50 mB 且水源方块不被消耗
    var waterPos = absPump.below();
    level.setBlockAndUpdate(
      waterPos,
      net.minecraft.world.level.block.Blocks.WATER.defaultBlockState()
    );
    pump.setEnergyStored(100_000L);
    pump.tick();
    helper.assertTrue(
      pump.getFluidAmount() == 50 &&
        pump.getFluid().getFluid().isSame(
          net.minecraft.world.level.material.Fluids.WATER
        ),
      "Pump must add fixed 50 mB water on the very first tick, got " +
        pump.getFluidAmount()
    );
    for (int t = 0; t < 39; t++) {
      pump.tick();
    }
    helper.assertTrue(
      pump.getFluidAmount() == 2_000 &&
        pump.getFluid().getFluid().isSame(
          net.minecraft.world.level.material.Fluids.WATER
        ),
      "Pump should extract 2,000 mB water in 40 ticks (50 mB/t), got " +
        pump.getFluidAmount()
    );
    helper.assertTrue(
      level.getFluidState(waterPos).isSource() &&
        level.getFluidState(waterPos).getType().isSame(
          net.minecraft.world.level.material.Fluids.WATER
        ),
      "Pumping water must NOT consume the water source block"
    );

    // 4. 流体输出物品槽验证：先移走下方水源，放入空桶自动灌装水桶
    level.setBlockAndUpdate(
      waterPos,
      net.minecraft.world.level.block.Blocks.AIR.defaultBlockState()
    );
    pump.setItem(
      aestastel.coraconic.common.blockentity.FluidExtractionPumpBlockEntity.SLOT_FLUID_OUTPUT,
      new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.BUCKET)
    );
    pump.tick();
    helper.assertTrue(
      pump.getItem(
        aestastel.coraconic.common.blockentity.FluidExtractionPumpBlockEntity.SLOT_FLUID_OUTPUT
      ).is(net.minecraft.world.item.Items.WATER_BUCKET) &&
        pump.getFluidAmount() == 1_000,
      "Fluid output slot must fill empty bucket from internal 96B tank"
    );

    // 5. 顶面主动推液至上方流体存储单元
    var tankPos = pumpRelPos.above();
    helper.setBlock(tankPos, ModBlocks.FLUID_STORAGE_UNIT_PRIMITIVE.get());
    pump.tick();
    var topTank =
      (aestastel.coraconic.common.blockentity.FluidStorageUnitBlockEntity) helper.getBlockEntity(
        tankPos
      );
    helper.assertTrue(
      topTank.getFluidAmount() == 1_000 && pump.getFluidAmount() == 0,
      "Pump UP face must actively push fluid into adjacent container above"
    );
    level.removeBlock(helper.absolutePos(tankPos), false);

    // 6. 连通熔岩池抽取验证：消耗连通熔岩源（由外向内），忽略隔墙不连通的熔岩源
    var lavaNear = absPump.below();
    var lavaFar = absPump.below().east();
    var lavaDisconnected = absPump.below().west(2);
    level.setBlockAndUpdate(
      lavaNear,
      net.minecraft.world.level.block.Blocks.LAVA.defaultBlockState()
    );
    level.setBlockAndUpdate(
      lavaFar,
      net.minecraft.world.level.block.Blocks.LAVA.defaultBlockState()
    );
    level.setBlockAndUpdate(
      absPump.below().west(),
      net.minecraft.world.level.block.Blocks.STONE.defaultBlockState()
    );
    level.setBlockAndUpdate(
      lavaDisconnected,
      net.minecraft.world.level.block.Blocks.LAVA.defaultBlockState()
    );

    for (int t = 0; t < 20; t++) {
      pump.tick();
    }
    helper.assertTrue(
      level.getBlockState(lavaFar).isAir() &&
        level.getFluidState(lavaNear).isSource(),
      "First connected lava extraction must drain outer source first to preserve pool connectivity"
    );
    for (int t = 0; t < 40; t++) {
      pump.tick();
    }
    helper.assertTrue(
      level.getBlockState(lavaNear).isAir() &&
        level.getFluidState(lavaDisconnected).isSource() &&
        pump.getFluidAmount() == 2_000 &&
        pump.getFluid().getFluid().isSame(
          net.minecraft.world.level.material.Fluids.LAVA
        ),
      "Pump must drain connected lava sources only and leave disconnected lava untouched"
    );

    // 7. 配方存在性校验
    var recipeId = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
      CoraconicTech.MODID,
      "instrument_assembling/fluid_extraction_pump"
    );
    helper.assertTrue(
      level.getRecipeManager().byKey(recipeId).isPresent(),
      "Missing recipe: " + recipeId
    );

    // 8. 插件悬浮窗打开时 Shift+左键直接安装（关闭时不安装，超限余量留在背包，不支持类型不安装）
    var mockPlayer = helper.makeMockPlayer(
      net.minecraft.world.level.GameType.SURVIVAL
    );
    mockPlayer.setPos(
      absPump.getX() + 0.5,
      absPump.getY() + 0.5,
      absPump.getZ() + 0.5
    );
    mockPlayer.getInventory().setItem(
      0,
      new net.minecraft.world.item.ItemStack(
        ModItems.SPEED_UPGRADE_PLUGIN.get(),
        10
      )
    );
    mockPlayer.getInventory().setItem(
      1,
      new net.minecraft.world.item.ItemStack(
        ModItems.BATCH_UPGRADE_PLUGIN.get(),
        2
      )
    );
    var menu = new aestastel.coraconic.common.menu.FluidExtractionPumpMenu(
      1,
      mockPlayer.getInventory(),
      pump
    );
    int hotbar0Index =
      aestastel.coraconic.common.menu.FluidExtractionPumpMenu.MACHINE_SLOT_COUNT +
      27;
    int hotbar1Index = hotbar0Index + 1;

    // 8a. 窗口关闭时 Shift+左键不安装插件
    menu.quickMoveStack(mockPlayer, hotbar0Index);
    helper.assertTrue(
      pump.getUpgradeCount(
        aestastel.coraconic.common.machine.upgrade.MachineUpgradeType.SPEED
      ) ==
      0 &&
        mockPlayer.getInventory().getItem(0).getCount() == 10,
      "Shift-click must NOT install upgrades while upgrade popup is closed"
    );

    // 8b. 打开插件窗口后（服务端同步 POPUP_OPEN_BUTTON_ID），Shift+左键直接安装至上限 8，余量 2 留在背包且加装槽为空
    helper.assertTrue(
      menu.clickMenuButton(
        mockPlayer,
        aestastel.coraconic.common.menu.MachineUpgradeMenu.POPUP_OPEN_BUTTON_ID
      ),
      "Opening upgrade popup button must be handled on server"
    );
    menu.quickMoveStack(mockPlayer, hotbar0Index);
    helper.assertTrue(
      pump.getUpgradeCount(
        aestastel.coraconic.common.machine.upgrade.MachineUpgradeType.SPEED
      ) ==
      8 &&
        mockPlayer.getInventory().getItem(0).getCount() == 2 &&
        menu.getUpgradeInstallSlot().getItem().isEmpty(),
      "Shift-click with open popup must directly install up to cap (8), leave 2 in player inventory, and keep install slot empty"
    );

    // 8c. 不支持的批处理插件不会安装
    menu.quickMoveStack(mockPlayer, hotbar1Index);
    helper.assertTrue(
      pump.getUpgradeCount(
        aestastel.coraconic.common.machine.upgrade.MachineUpgradeType.BATCH
      ) ==
      0 &&
        mockPlayer.getInventory().getItem(1).getCount() == 2,
      "Shift-click must NOT install unsupported BATCH upgrade into Fluid Extraction Pump"
    );

    // 8d. 关闭插件窗口后再次禁止 Shift+左键安装
    menu.clickMenuButton(
      mockPlayer,
      aestastel.coraconic.common.menu.MachineUpgradeMenu.POPUP_CLOSE_BUTTON_ID
    );
    pump.getUpgradeHolder().setCount(
      aestastel.coraconic.common.machine.upgrade.MachineUpgradeType.SPEED,
      0
    );
    menu.quickMoveStack(mockPlayer, hotbar0Index);
    helper.assertTrue(
      pump.getUpgradeCount(
        aestastel.coraconic.common.machine.upgrade.MachineUpgradeType.SPEED
      ) ==
      0 &&
        mockPlayer.getInventory().getItem(0).getCount() == 2,
      "Closing upgrade popup must disable Shift-click direct upgrade install again"
    );

    helper.succeed();
  }

  /**
   * 通用机械（Mekanism）适配测试：
   * 校验 {@code mekanism:upgrade_filter} 与 {@code mekanism:heavy_water} 映射；
   * 若运行环境加载了通用机械，实测流体提取泵安装过滤升级（含 Shift+左键与取出）并在抽水时输出重水且不消耗水源；
   * 若未加载通用机械，验证无硬依赖崩溃且泵不暴露过滤升级。
   */
  @GameTest(template = TEMPLATE)
  public static void mekanismCompatFilterUpgradeHeavyWater(
    GameTestHelper helper
  ) {
    helper.assertTrue(
      aestastel.coraconic.common.compat.MekanismCompat.isFilterUpgradeId(
        net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
          "mekanism",
          "upgrade_filter"
        )
      ) &&
        aestastel.coraconic.common.compat.MekanismCompat.isHeavyWaterId(
          net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
            "mekanism",
            "heavy_water"
          )
        ),
      "MekanismCompat must match mekanism:upgrade_filter and mekanism:heavy_water IDs"
    );
    helper.assertTrue(
      aestastel.coraconic.common.machine.upgrade.MachineUpgradeTable.maxCount(
        aestastel.coraconic.common.machine.upgrade.MachineUpgradeType.FILTER
      ) ==
      1,
      "FILTER upgrade max count must be 1"
    );

    var level = helper.getLevel();
    var pumpRelPos = new net.minecraft.core.BlockPos(2, 4, 2);
    helper.setBlock(pumpRelPos, ModBlocks.FLUID_EXTRACTION_PUMP.get());
    var pump =
      (aestastel.coraconic.common.blockentity.FluidExtractionPumpBlockEntity) helper.getBlockEntity(
        pumpRelPos
      );
    var absPump = helper.absolutePos(pumpRelPos);

    if (aestastel.coraconic.common.compat.MekanismCompat.isLoaded()) {
      var filterItem =
        aestastel.coraconic.common.compat.MekanismCompat.getFilterUpgradeItem();
      var heavyWater =
        aestastel.coraconic.common.compat.MekanismCompat.getHeavyWaterFluid();
      helper.assertTrue(
        filterItem != null,
        "Mekanism is loaded but mekanism:upgrade_filter item did NOT resolve! Available mekanism upgrade items: " +
          net.minecraft.core.registries.BuiltInRegistries.ITEM
            .keySet()
            .stream()
            .filter(id -> id.getNamespace().equals("mekanism") && id.getPath().contains("upgrade"))
            .toList()
      );
      helper.assertTrue(
        heavyWater != null,
        "Mekanism is loaded but mekanism:heavy_water fluid did NOT resolve! Available mekanism fluids: " +
          net.minecraft.core.registries.BuiltInRegistries.FLUID
            .keySet()
            .stream()
            .filter(id -> id.getNamespace().equals("mekanism") && id.getPath().contains("water"))
            .toList()
      );
      helper.assertTrue(
        aestastel.coraconic.common.compat.MekanismCompat.isFilterUpgradeAvailable(),
        "isFilterUpgradeAvailable() must be true when Mekanism is loaded"
      );
      helper.assertTrue(
        pump.getUpgradeHolder().supports(
          aestastel.coraconic.common.machine.upgrade.MachineUpgradeType.FILTER
        ),
        "FluidExtractionPump must support FILTER upgrade when Mekanism is loaded"
      );

      // 测试 GUI 菜单：支持列表包含 FILTER、加装槽 mayPlace 通过、打开窗口后 Shift+左键直接安装
      var mockPlayer = helper.makeMockPlayer(
        net.minecraft.world.level.GameType.SURVIVAL
      );
      mockPlayer.setPos(
        absPump.getX() + 0.5,
        absPump.getY() + 0.5,
        absPump.getZ() + 0.5
      );
      var filterStack = new net.minecraft.world.item.ItemStack(filterItem, 2);
      mockPlayer.getInventory().setItem(0, filterStack);
      var pumpMenu =
        new aestastel.coraconic.common.menu.FluidExtractionPumpMenu(
          2,
          mockPlayer.getInventory(),
          pump
        );
      helper.assertTrue(
        pumpMenu.supportsUpgrade(
          aestastel.coraconic.common.machine.upgrade.MachineUpgradeType.FILTER
        ),
        "FluidExtractionPumpMenu.supportsUpgrade(FILTER) must be true"
      );
      helper.assertTrue(
        pumpMenu.getUpgradeInstallSlot().mayPlace(filterStack),
        "Upgrade install slot must accept mekanism:upgrade_filter"
      );
      helper.assertTrue(
        pumpMenu.clickMenuButton(
          mockPlayer,
          aestastel.coraconic.common.menu.MachineUpgradeMenu.POPUP_OPEN_BUTTON_ID
        ),
        "Opening upgrade popup must succeed"
      );
      int hotbar0Index =
        aestastel.coraconic.common.menu.FluidExtractionPumpMenu.MACHINE_SLOT_COUNT +
        27;
      pumpMenu.quickMoveStack(mockPlayer, hotbar0Index);
      helper.assertTrue(
        pump.getUpgradeCount(
          aestastel.coraconic.common.machine.upgrade.MachineUpgradeType.FILTER
        ) ==
        1 &&
          mockPlayer.getInventory().getItem(0).getCount() == 1 &&
          pumpMenu.getUpgradeInstallSlot().getItem().isEmpty(),
        "Shift-click with open popup must install 1 mekanism:upgrade_filter and leave 1 in inventory, got count=" +
          pump.getUpgradeCount(
            aestastel.coraconic.common.machine.upgrade.MachineUpgradeType.FILTER
          ) +
          ", inv=" +
          mockPlayer.getInventory().getItem(0).getCount()
      );

      // 抽水应输出重水且不消耗水源方块
      var waterPos = absPump.below();
      level.setBlockAndUpdate(
        waterPos,
        net.minecraft.world.level.block.Blocks.WATER.defaultBlockState()
      );
      pump.setEnergyStored(100_000L);
      for (int t = 0; t < 20; t++) {
        pump.tick();
      }
      helper.assertTrue(
        pump.getFluidAmount() == 1_000 &&
          pump.getFluid().getFluid().isSame(heavyWater),
        "Pump with Mekanism Filter Upgrade must output 1,000 mB heavy_water from water source, got " +
          pump.getFluid()
      );
      helper.assertTrue(
        level.getFluidState(waterPos).isSource() &&
          level.getFluidState(waterPos).getType().isSame(
            net.minecraft.world.level.material.Fluids.WATER
          ),
        "Pumping heavy water with Filter Upgrade must NOT consume water source block"
      );

      // 取出应归还 mekanism:upgrade_filter 物品
      helper.assertTrue(
        pump.extractUpgrade(
          aestastel.coraconic.common.machine.upgrade.MachineUpgradeType.FILTER
        ),
        "Extracting FILTER upgrade must succeed"
      );
      var extracted = pump
        .getUpgradeHolder()
        .getSlots()
        .getStackInSlot(
          aestastel.coraconic.common.machine.upgrade.MachineUpgradeHolder.EXTRACT_SLOT
        );
      helper.assertTrue(
        extracted.is(filterItem) && extracted.getCount() == 1,
        "Extracting FILTER upgrade must return mekanism:upgrade_filter item"
      );
    } else {
      helper.assertTrue(
        !pump.getUpgradeHolder().supports(
          aestastel.coraconic.common.machine.upgrade.MachineUpgradeType.FILTER
        ),
        "FluidExtractionPump must hide FILTER upgrade when Mekanism is absent"
      );
      helper.assertTrue(
        aestastel.coraconic.common.compat.MekanismCompat.resolvePumpWaterOutput(
          net.minecraft.world.level.material.Fluids.WATER,
          true
        ).isSame(net.minecraft.world.level.material.Fluids.WATER),
        "Without Mekanism loaded, resolvePumpWaterOutput must fall back to water safely"
      );
    }

    helper.succeed();
  }

  @GameTest(
    templateNamespace = TEMPLATE_NAMESPACE,
    template = TEMPLATE,
    timeoutTicks = 40
  )
  public void timeConverterEndToEnd(GameTestHelper helper) {
    ServerLevel level = helper.getLevel();
    long originalDayTime = level.getDayTime();

    try {
      // 1. 配方存在性校验（器械组合仪：time_converter）
      var recipeId = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        "instrument_assembling/time_converter"
      );
      helper.assertTrue(
        level.getRecipeManager().byKey(recipeId).isPresent(),
        "Missing recipe: " + recipeId
      );

      // 2. 放置时间转换器并校验 6 面能量输入配置
      BlockPos relPos = new BlockPos(2, 2, 2);
      BlockPos absPos = helper.absolutePos(relPos);
      helper.setBlock(
        relPos,
        ModBlocks.TIME_CONVERTER.get()
          .defaultBlockState()
          .setValue(
            aestastel.coraconic.common.block.TimeConverterBlock.FACING,
            Direction.NORTH
          )
      );
      aestastel.coraconic.common.blockentity.TimeConverterBlockEntity converter =
        helper.getBlockEntity(relPos);
      helper.assertTrue(
        converter != null &&
          converter.getEnergyCapacityLong() == 1_000_000L,
        "TimeConverter must initialize with 1,000,000 FE energy capacity"
      );
      for (Direction side : Direction.values()) {
        var cap = level.getCapability(
          net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage.BLOCK,
          absPos,
          side
        );
        helper.assertTrue(
          cap != null && cap.canReceive() && !cap.canExtract(),
          "All 6 faces must default to energy INPUT: " + side
        );
      }
      converter.setRelativeFaceMode(EnergyRelativeFace.UP, EnergyFaceMode.BLOCKED);
      var blockedTop = level.getCapability(
        net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage.BLOCK,
        absPos,
        Direction.UP
      );
      helper.assertTrue(
        blockedTop == null || !blockedTop.canReceive(),
        "BLOCKED face must reject energy input"
      );

      // 3. 能源物品槽放电充电校验
      ItemStack creativeBattery = new ItemStack(
        ModBlocks.ENERGY_STORAGE_UNIT_CREATIVE.get()
      );
      converter.setItem(
        aestastel.coraconic.common.blockentity.TimeConverterBlockEntity.SLOT_DISCHARGE,
        creativeBattery
      );
      converter.tick();
      helper.assertTrue(
        converter.getEnergyStoredLong() ==
          aestastel.coraconic.common.blockentity.TimeConverterBlockEntity.MAX_ENERGY_INPUT,
        "Discharge slot must charge buffer by 20,000 FE in 1 tick, got " +
          converter.getEnergyStoredLong()
      );
      converter.setItem(
        aestastel.coraconic.common.blockentity.TimeConverterBlockEntity.SLOT_DISCHARGE,
        ItemStack.EMPTY
      );

      // 4. 仅向前推进（不倒退天数）与 10 FE/tick 按跨度耗能校验
      level.setDayTime(25_000L); // Day 1, tick 1000 (day)
      converter.setEnergyStored(1_000_000L);

      // 切到正午 6000：跨度 +5000 ticks，耗能 50,000 FE -> dayTime = 30,000
      aestastel.coraconic.common.network.C2STimeConverterActionPayload.applyToBlockEntity(
        converter,
        aestastel.coraconic.common.network.C2STimeConverterActionPayload.executeTargetTime(
          0,
          absPos,
          aestastel.coraconic.common.blockentity.TimeConverterBlockEntity.PRESET_NOON
        )
      );
      helper.assertTrue(
        level.getDayTime() == 30_000L &&
          converter.getEnergyStoredLong() == 950_000L,
        "Shifting 1000->6000 must advance +5000 ticks and cost 50,000 FE, got dayTime=" +
          level.getDayTime() +
          ", energy=" +
          converter.getEnergyStoredLong()
      );

      // 已处于 6000 再切 6000：不消耗能量，状态为 STATUS_SAME_TIME
      boolean repeated = converter.executeConvertToTargetTime();
      helper.assertTrue(
        !repeated &&
          level.getDayTime() == 30_000L &&
          converter.getEnergyStoredLong() == 950_000L &&
          converter.getStatusCode() ==
            aestastel.coraconic.common.blockentity.TimeConverterBlockEntity.STATUS_SAME_TIME,
        "Shifting to current exact tick must be a zero-cost no-op"
      );

      // 跨天向前推进：从 Day 1 6000 切到 Day 2 1000 (day)：跨度 +19000 ticks，耗能 190,000 FE -> 49,000
      converter.setTargetTime(
        aestastel.coraconic.common.blockentity.TimeConverterBlockEntity.PRESET_DAY
      );
      helper.assertTrue(
        converter.executeConvertToTargetTime() &&
          level.getDayTime() == 49_000L &&
          converter.getEnergyStoredLong() == 760_000L,
        "Shifting 6000->1000 must advance forward into next day (+19000 ticks, 190k FE)"
      );

      // 切到自定义边界 24000：从 49000 (tick 1000) 推进 +23000 ticks 至 72000 (Day 3, tick 0)
      converter.setTargetTime(24_000);
      helper.assertTrue(
        converter.executeConvertToTargetTime() &&
          level.getDayTime() == 72_000L &&
          converter.getEnergyStoredLong() == 530_000L,
        "Shifting to 24000 from tick 1000 must advance +23000 ticks to next dawn 72000"
      );

      // 跳过一天：+24000 ticks，耗能 240,000 FE -> 96,000
      aestastel.coraconic.common.network.C2STimeConverterActionPayload.applyToBlockEntity(
        converter,
        aestastel.coraconic.common.network.C2STimeConverterActionPayload.executeSkipDay(
          0,
          absPos
        )
      );
      helper.assertTrue(
        level.getDayTime() == 96_000L &&
          converter.getEnergyStoredLong() == 290_000L,
        "Skip Day must advance +24,000 ticks and cost 240,000 FE"
      );

      // 能量不足校验
      converter.setEnergyStored(100_000L);
      helper.assertTrue(
        !converter.executeSkipDay() &&
          level.getDayTime() == 96_000L &&
          converter.getEnergyStoredLong() == 100_000L &&
          converter.getStatusCode() ==
            aestastel.coraconic.common.blockentity.TimeConverterBlockEntity.STATUS_NO_ENERGY,
        "Skip Day with insufficient energy must fail without altering time or energy"
      );

      // 5. 红石脉冲边沿控制校验（HIGH 上升沿触发一次，保持高电平不重复触发；LOW 下降沿触发一次）
      converter.setEnergyStored(1_000_000L);
      converter.setTargetTime(
        aestastel.coraconic.common.blockentity.TimeConverterBlockEntity.PRESET_MIDNIGHT
      );
      converter.setRedstoneAction(
        aestastel.coraconic.common.blockentity.TimeConverterBlockEntity.RedstoneAction.TARGET_TIME
      );
      converter.setRedstoneMode(
        aestastel.coraconic.common.mining.active.RedstoneControlMode.HIGH
      );

      BlockPos rsPos = relPos.east();
      helper.setBlock(rsPos, Blocks.REDSTONE_BLOCK);
      converter.tick(); // 上升沿：从 96,000 (tick 0) 推进到 114,000 (midnight 18,000)，耗能 180,000 FE
      helper.assertTrue(
        level.getDayTime() == 114_000L &&
          converter.getEnergyStoredLong() == 820_000L,
        "Redstone HIGH rising edge must trigger target shift once"
      );
      converter.tick(); // 持续高电平不应重复触发
      helper.assertTrue(
        level.getDayTime() == 114_000L &&
          converter.getEnergyStoredLong() == 820_000L,
        "Sustained HIGH signal must not re-trigger"
      );

      // 切换为 LOW 模式 + SKIP_DAY 动作，撤掉红石块（下降沿）应触发一次跳过一天 (+24,000)
      converter.setRedstoneAction(
        aestastel.coraconic.common.blockentity.TimeConverterBlockEntity.RedstoneAction.SKIP_DAY
      );
      converter.setRedstoneMode(
        aestastel.coraconic.common.mining.active.RedstoneControlMode.LOW
      );
      helper.setBlock(rsPos, Blocks.AIR);
      converter.tick();
      helper.assertTrue(
        level.getDayTime() == 138_000L &&
          converter.getEnergyStoredLong() == 580_000L,
        "Redstone LOW falling edge with SKIP_DAY must advance +24,000 ticks once"
      );

      // 6. 两种能量升级（储能升级 + 能耗升级）校验与 Shift+左键直装
      helper.assertTrue(
        converter.supportsUpgrade(MachineUpgradeType.ENERGY_STORAGE) &&
          converter.supportsUpgrade(MachineUpgradeType.ENERGY_CONSUMPTION) &&
          !converter.supportsUpgrade(MachineUpgradeType.SPEED) &&
          !converter.supportsUpgrade(MachineUpgradeType.BATCH),
        "TimeConverter must support ONLY ENERGY_STORAGE and ENERGY_CONSUMPTION upgrades"
      );

      Player mockPlayer = helper.makeMockPlayer(
        net.minecraft.world.level.GameType.SURVIVAL
      );
      mockPlayer.setPos(absPos.getX() + 0.5, absPos.getY() + 1.0, absPos.getZ() + 0.5);
      mockPlayer.getInventory().setItem(
        0,
        new ItemStack(ModItems.ENERGY_STORAGE_UPGRADE_PLUGIN.get(), 10)
      );
      mockPlayer.getInventory().setItem(
        1,
        new ItemStack(ModItems.ENERGY_CONSUMPTION_UPGRADE_PLUGIN.get(), 8)
      );
      var tcMenu = new aestastel.coraconic.common.menu.TimeConverterMenu(
        1,
        mockPlayer.getInventory(),
        converter
      );
      helper.assertTrue(
        tcMenu.clickMenuButton(
          mockPlayer,
          aestastel.coraconic.common.menu.MachineUpgradeMenu.POPUP_OPEN_BUTTON_ID
        ),
        "Opening TimeConverter upgrade popup must succeed"
      );
      int tcHotbar0 =
        aestastel.coraconic.common.menu.TimeConverterMenu.MACHINE_SLOT_COUNT + 27;
      tcMenu.quickMoveStack(mockPlayer, tcHotbar0);
      tcMenu.quickMoveStack(mockPlayer, tcHotbar0 + 1);
      helper.assertTrue(
        converter.getUpgradeCount(MachineUpgradeType.ENERGY_STORAGE) == 8 &&
          converter.getUpgradeCount(MachineUpgradeType.ENERGY_CONSUMPTION) == 8 &&
          mockPlayer.getInventory().getItem(0).getCount() == 2 &&
          mockPlayer.getInventory().getItem(1).isEmpty() &&
          converter.getEnergyCapacityLong() == 10_000_000L,
        "Installing 8x ENERGY_STORAGE and 8x ENERGY_CONSUMPTION must scale capacity to 10M FE and leave excess in inventory"
      );

      // 8 个能耗升级 (0.10x) 下，跳过一天仅消耗 24,000 FE；且支持 >1M FE 储能
      converter.setEnergyStored(5_000_000L);
      helper.assertTrue(
        converter.executeSkipDay() &&
          level.getDayTime() == 162_000L &&
          converter.getEnergyStoredLong() == 4_976_000L,
        "With 8x ENERGY_CONSUMPTION, Skip Day must cost 24,000 FE (0.10x), got energy=" +
          converter.getEnergyStoredLong()
      );

      // 7. NBT 持久化回环校验（含升级插件与超过基础容量的能量值）
      CompoundTag saved = converter.saveWithoutMetadata(level.registryAccess());
      converter.setTargetTime(100);
      converter.setRedstoneMode(
        aestastel.coraconic.common.mining.active.RedstoneControlMode.IGNORE
      );
      converter.setRedstoneAction(
        aestastel.coraconic.common.blockentity.TimeConverterBlockEntity.RedstoneAction.TARGET_TIME
      );
      converter.loadWithComponents(saved, level.registryAccess());
      helper.assertTrue(
        converter.getTargetTime() ==
          aestastel.coraconic.common.blockentity.TimeConverterBlockEntity.PRESET_MIDNIGHT &&
          converter.getRedstoneMode() ==
            aestastel.coraconic.common.mining.active.RedstoneControlMode.LOW &&
          converter.getRedstoneAction() ==
            aestastel.coraconic.common.blockentity.TimeConverterBlockEntity.RedstoneAction.SKIP_DAY &&
          converter.getUpgradeCount(MachineUpgradeType.ENERGY_STORAGE) == 8 &&
          converter.getUpgradeCount(MachineUpgradeType.ENERGY_CONSUMPTION) == 8 &&
          converter.getEnergyCapacityLong() == 10_000_000L &&
          converter.getEnergyStoredLong() == 4_976_000L,
        "TimeConverter NBT must preserve targetTime, redstoneMode, redstoneAction, upgrades, and >1M energy"
      );
    } finally {
      if (level.getServer() != null) {
        for (ServerLevel lvl : level.getServer().getAllLevels()) {
          lvl.setDayTime(originalDayTime);
        }
      } else {
        level.setDayTime(originalDayTime);
      }
    }

    helper.succeed();
  }

  @GameTest(
    templateNamespace = TEMPLATE_NAMESPACE,
    template = TEMPLATE,
    timeoutTicks = 40
  )
  public void weatherConverterEndToEnd(GameTestHelper helper) {
    ServerLevel level = helper.getLevel();
    ServerLevel overworld = level.getServer() != null &&
      level.getServer().overworld() != null
      ? level.getServer().overworld()
      : level;
    boolean wasRaining = overworld.getLevelData().isRaining();
    boolean wasThundering = overworld.getLevelData().isThundering();

    try {
      // 1. 配方存在性校验（器械组合仪：weather_converter）
      var recipeId = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        "instrument_assembling/weather_converter"
      );
      helper.assertTrue(
        level.getRecipeManager().byKey(recipeId).isPresent(),
        "Missing recipe: " + recipeId
      );

      // 2. 放置气象转换器并校验 6 面能量输入配置与默认容量
      BlockPos relPos = new BlockPos(2, 2, 2);
      BlockPos absPos = helper.absolutePos(relPos);
      helper.setBlock(
        relPos,
        ModBlocks.WEATHER_CONVERTER.get()
          .defaultBlockState()
          .setValue(
            aestastel.coraconic.common.block.WeatherConverterBlock.FACING,
            Direction.NORTH
          )
      );
      aestastel.coraconic.common.blockentity.WeatherConverterBlockEntity converter =
        helper.getBlockEntity(relPos);
      helper.assertTrue(
        converter != null &&
          converter.getEnergyCapacityLong() == 1_000_000L,
        "WeatherConverter must initialize with 1,000,000 FE capacity"
      );
      for (Direction side : Direction.values()) {
        var cap = level.getCapability(
          net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage.BLOCK,
          absPos,
          side
        );
        helper.assertTrue(
          cap != null && cap.canReceive() && !cap.canExtract(),
          "All 6 faces must default to energy INPUT: " + side
        );
      }
      converter.setRelativeFaceMode(EnergyRelativeFace.UP, EnergyFaceMode.BLOCKED);
      var blockedUp = level.getCapability(
        net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage.BLOCK,
        absPos,
        Direction.UP
      );
      helper.assertTrue(
        blockedUp == null || !blockedUp.canReceive(),
        "BLOCKED face must reject energy input"
      );

      // 3. 能源物品槽放电充电校验
      converter.setItem(
        aestastel.coraconic.common.blockentity.WeatherConverterBlockEntity.SLOT_DISCHARGE,
        new ItemStack(ModBlocks.ENERGY_STORAGE_UNIT_CREATIVE.get())
      );
      converter.tick();
      helper.assertTrue(
        converter.getEnergyStoredLong() == 20_000L,
        "Discharge slot must charge buffer by 20,000 FE in 1 tick, got " +
          converter.getEnergyStoredLong()
      );
      converter.setItem(
        aestastel.coraconic.common.blockentity.WeatherConverterBlockEntity.SLOT_DISCHARGE,
        ItemStack.EMPTY
      );

      // 4. 天气切换（晴天 -> 降雨 -> 雷暴 -> 晴天），统一耗能 100,000 FE，同天气不重复扣电
      overworld.setWeatherParameters(6000, 0, false, false);
      converter.setEnergyStored(1_000_000L);

      // 已是晴天时切晴天：不扣电、状态为 STATUS_SAME_WEATHER
      converter.setTargetWeather(
        aestastel.coraconic.common.blockentity.WeatherConverterBlockEntity.WeatherTarget.CLEAR
      );
      helper.assertTrue(
        !converter.executeConvertWeather() &&
          converter.getEnergyStoredLong() == 1_000_000L &&
          converter.getStatusCode() ==
            aestastel.coraconic.common.blockentity.WeatherConverterBlockEntity.STATUS_SAME_WEATHER,
        "Switching to already-active weather must be a zero-cost no-op"
      );

      // 晴天 -> 降雨（耗能 100,000 FE）
      aestastel.coraconic.common.network.C2SWeatherConverterActionPayload.applyToBlockEntity(
        converter,
        aestastel.coraconic.common.network.C2SWeatherConverterActionPayload.executeConvert(
          0,
          absPos,
          aestastel.coraconic.common.blockentity.WeatherConverterBlockEntity.WeatherTarget.RAIN
        )
      );
      helper.assertTrue(
        overworld.getLevelData().isRaining() &&
          !overworld.getLevelData().isThundering() &&
          converter.getCurrentWorldWeather() ==
            aestastel.coraconic.common.blockentity.WeatherConverterBlockEntity.WeatherTarget.RAIN &&
          converter.getEnergyStoredLong() == 900_000L,
        "Converting CLEAR->RAIN must enable rain and consume 100,000 FE"
      );

      // 降雨 -> 雷暴（耗能 100,000 FE）
      converter.setTargetWeather(
        aestastel.coraconic.common.blockentity.WeatherConverterBlockEntity.WeatherTarget.THUNDER
      );
      helper.assertTrue(
        converter.executeConvertWeather() &&
          overworld.getLevelData().isRaining() &&
          overworld.getLevelData().isThundering() &&
          converter.getEnergyStoredLong() == 800_000L,
        "Converting RAIN->THUNDER must enable thunder and consume 100,000 FE"
      );

      // 能量不足校验
      converter.setEnergyStored(50_000L);
      converter.setTargetWeather(
        aestastel.coraconic.common.blockentity.WeatherConverterBlockEntity.WeatherTarget.CLEAR
      );
      helper.assertTrue(
        !converter.executeConvertWeather() &&
          overworld.getLevelData().isThundering() &&
          converter.getEnergyStoredLong() == 50_000L &&
          converter.getStatusCode() ==
            aestastel.coraconic.common.blockentity.WeatherConverterBlockEntity.STATUS_NO_ENERGY,
        "Converting with insufficient energy must fail without changing weather"
      );

      // 5. 红石脉冲边沿控制（HIGH 上升沿触发一次、持续不重触发；LOW 下降沿触发一次）
      converter.setEnergyStored(1_000_000L);
      converter.setTargetWeather(
        aestastel.coraconic.common.blockentity.WeatherConverterBlockEntity.WeatherTarget.CLEAR
      );
      converter.setRedstoneMode(
        aestastel.coraconic.common.mining.active.RedstoneControlMode.HIGH
      );

      BlockPos rsPos = relPos.east();
      helper.setBlock(rsPos, Blocks.REDSTONE_BLOCK);
      converter.tick(); // 上升沿：雷暴 -> 晴天，耗能 100,000 FE
      helper.assertTrue(
        !overworld.getLevelData().isRaining() &&
          !overworld.getLevelData().isThundering() &&
          converter.getEnergyStoredLong() == 900_000L,
        "Redstone HIGH rising edge must switch weather to CLEAR once"
      );
      // 持续高电平：即使改目标也不应重触发
      converter.setTargetWeather(
        aestastel.coraconic.common.blockentity.WeatherConverterBlockEntity.WeatherTarget.RAIN
      );
      converter.tick();
      helper.assertTrue(
        !overworld.getLevelData().isRaining() &&
          converter.getEnergyStoredLong() == 900_000L,
        "Sustained HIGH signal must not re-trigger"
      );

      // 切到 LOW 模式并移除红石块（下降沿）：晴天 -> 降雨
      converter.setRedstoneMode(
        aestastel.coraconic.common.mining.active.RedstoneControlMode.LOW
      );
      helper.setBlock(rsPos, Blocks.AIR);
      converter.tick();
      helper.assertTrue(
        overworld.getLevelData().isRaining() &&
          !overworld.getLevelData().isThundering() &&
          converter.getEnergyStoredLong() == 800_000L,
        "Redstone LOW falling edge must switch weather to RAIN once"
      );

      // 6. 两种能量升级（储能 + 能耗）与 Shift+左键直装校验
      helper.assertTrue(
        converter.supportsUpgrade(MachineUpgradeType.ENERGY_STORAGE) &&
          converter.supportsUpgrade(MachineUpgradeType.ENERGY_CONSUMPTION) &&
          !converter.supportsUpgrade(MachineUpgradeType.SPEED) &&
          !converter.supportsUpgrade(MachineUpgradeType.BATCH),
        "WeatherConverter must support ONLY ENERGY_STORAGE and ENERGY_CONSUMPTION"
      );
      Player mockPlayer = helper.makeMockPlayer(
        net.minecraft.world.level.GameType.SURVIVAL
      );
      mockPlayer.setPos(absPos.getX() + 0.5, absPos.getY() + 1.0, absPos.getZ() + 0.5);
      mockPlayer.getInventory().setItem(
        0,
        new ItemStack(ModItems.ENERGY_STORAGE_UPGRADE_PLUGIN.get(), 8)
      );
      mockPlayer.getInventory().setItem(
        1,
        new ItemStack(ModItems.ENERGY_CONSUMPTION_UPGRADE_PLUGIN.get(), 8)
      );
      var wcMenu = new aestastel.coraconic.common.menu.WeatherConverterMenu(
        1,
        mockPlayer.getInventory(),
        converter
      );
      wcMenu.clickMenuButton(
        mockPlayer,
        aestastel.coraconic.common.menu.MachineUpgradeMenu.POPUP_OPEN_BUTTON_ID
      );
      int wcHotbar0 =
        aestastel.coraconic.common.menu.WeatherConverterMenu.MACHINE_SLOT_COUNT +
        27;
      wcMenu.quickMoveStack(mockPlayer, wcHotbar0);
      wcMenu.quickMoveStack(mockPlayer, wcHotbar0 + 1);
      helper.assertTrue(
        converter.getUpgradeCount(MachineUpgradeType.ENERGY_STORAGE) == 8 &&
          converter.getUpgradeCount(MachineUpgradeType.ENERGY_CONSUMPTION) == 8 &&
          converter.getEnergyCapacityLong() == 10_000_000L,
        "8x ENERGY_STORAGE + 8x ENERGY_CONSUMPTION must scale capacity to 10M FE"
      );

      // 8x 能耗升级 (0.10x)：单次切换仅耗 10,000 FE
      converter.setEnergyStored(5_000_000L);
      converter.setTargetWeather(
        aestastel.coraconic.common.blockentity.WeatherConverterBlockEntity.WeatherTarget.THUNDER
      );
      helper.assertTrue(
        converter.executeConvertWeather() &&
          overworld.getLevelData().isThundering() &&
          converter.getEnergyStoredLong() == 4_990_000L,
        "With 8x ENERGY_CONSUMPTION, weather switch must cost 10,000 FE (0.10x)"
      );

      // 7. NBT 持久化回环校验
      CompoundTag saved = converter.saveWithoutMetadata(level.registryAccess());
      converter.setTargetWeather(
        aestastel.coraconic.common.blockentity.WeatherConverterBlockEntity.WeatherTarget.CLEAR
      );
      converter.setRedstoneMode(
        aestastel.coraconic.common.mining.active.RedstoneControlMode.IGNORE
      );
      converter.loadWithComponents(saved, level.registryAccess());
      helper.assertTrue(
        converter.getTargetWeather() ==
          aestastel.coraconic.common.blockentity.WeatherConverterBlockEntity.WeatherTarget.THUNDER &&
          converter.getRedstoneMode() ==
            aestastel.coraconic.common.mining.active.RedstoneControlMode.LOW &&
          converter.getUpgradeCount(MachineUpgradeType.ENERGY_STORAGE) == 8 &&
          converter.getUpgradeCount(MachineUpgradeType.ENERGY_CONSUMPTION) == 8 &&
          converter.getEnergyStoredLong() == 4_990_000L,
        "WeatherConverter NBT must preserve targetWeather, redstoneMode, upgrades, and >1M energy"
      );
    } finally {
      overworld.setWeatherParameters(
        wasRaining ? 0 : 6000,
        wasRaining ? 6000 : 0,
        wasRaining,
        wasThundering
      );
    }

    helper.succeed();
  }

  @GameTest(
    templateNamespace = TEMPLATE_NAMESPACE,
    template = TEMPLATE,
    timeoutTicks = 60
  )
  public void transferMultiFaceTerminalsEndToEnd(GameTestHelper helper) {
    ServerLevel level = helper.getLevel();
    Player player = helper.makeMockPlayer(
      net.minecraft.world.level.GameType.SURVIVAL
    );

    // 1. 准备中心共用格 (2, 2, 2) 周围的三个不同类型源方块：
    //    下方 (2, 1, 2) 能量存储单元 | 东侧 (3, 2, 2) 物品箱子 | 北侧 (2, 2, 1) 流体存储单元
    BlockPos cellPos = new BlockPos(2, 2, 2);
    BlockPos energySrcPos = cellPos.below();
    BlockPos itemSrcPos = cellPos.east();
    BlockPos fluidSrcPos = cellPos.north();

    helper.setBlock(energySrcPos, ModBlocks.ENERGY_STORAGE_UNIT_SUPERIOR.get());
    helper.setBlock(itemSrcPos, Blocks.CHEST);
    helper.setBlock(fluidSrcPos, ModBlocks.FLUID_STORAGE_UNIT_ENHANCED.get());

    EnergyStorageUnitBlockEntity energySrc = helper.getBlockEntity(energySrcPos);
    energySrc.setRelativeFaceMode(EnergyRelativeFace.UP, EnergyFaceMode.OUTPUT);
    energySrc.setEnergyStored(100_000L);

    ChestBlockEntity itemSrc = helper.getBlockEntity(itemSrcPos);
    itemSrc.setItem(0, new ItemStack(Items.IRON_INGOT, 32));

    FluidStorageUnitBlockEntity fluidSrc = helper.getBlockEntity(fluidSrcPos);
    fluidSrc.setRelativeFaceMode(EnergyRelativeFace.BACK, EnergyFaceMode.OUTPUT);
    fluidSrc
      .getFluidHandlerForSide(Direction.UP)
      .fill(
        new FluidStack(Fluids.WATER, 4_000),
        IFluidHandler.FluidAction.EXECUTE
      );

    // 2. 通过 TransferTerminalBlockItem.useOn 在同一格 (2,2,2) 混放三种不同类型、不同等级的端子
    ItemStack energyTermItem = new ItemStack(
      ModBlocks.getTransferNode(
        TransferType.ENERGY,
        TransferNodeRole.TERMINAL,
        MachineTier.PRIMITIVE
      ).get(),
      2
    );
    ItemStack itemTermItem = new ItemStack(
      ModBlocks.getTransferNode(
        TransferType.ITEM,
        TransferNodeRole.TERMINAL,
        MachineTier.SUPERIOR
      ).get(),
      1
    );
    ItemStack fluidTermItem = new ItemStack(
      ModBlocks.getTransferNode(
        TransferType.FLUID,
        TransferNodeRole.TERMINAL,
        MachineTier.ENHANCED
      ).get(),
      1
    );

    BlockPos absEnergySrc = helper.absolutePos(energySrcPos);
    BlockPos absItemSrc = helper.absolutePos(itemSrcPos);
    BlockPos absFluidSrc = helper.absolutePos(fluidSrcPos);
    BlockPos absCell = helper.absolutePos(cellPos);

    // 第 1 个：贴在下方能量单元顶面 -> cellPos, facing=UP
    player.setItemInHand(
      net.minecraft.world.InteractionHand.MAIN_HAND,
      energyTermItem
    );
    var place1 = energyTermItem.useOn(
      new net.minecraft.world.item.context.UseOnContext(
        level,
        player,
        net.minecraft.world.InteractionHand.MAIN_HAND,
        energyTermItem,
        new BlockHitResult(
          Vec3.atCenterOf(absEnergySrc).add(0, 0.5, 0),
          Direction.UP,
          absEnergySrc,
          false
        )
      )
    );
    // 第 2 个：贴在东侧箱子西面 -> cellPos, facing=WEST (合并入同一格!)
    player.setItemInHand(
      net.minecraft.world.InteractionHand.MAIN_HAND,
      itemTermItem
    );
    var place2 = itemTermItem.useOn(
      new net.minecraft.world.item.context.UseOnContext(
        level,
        player,
        net.minecraft.world.InteractionHand.MAIN_HAND,
        itemTermItem,
        new BlockHitResult(
          Vec3.atCenterOf(absItemSrc).add(-0.5, 0, 0),
          Direction.WEST,
          absItemSrc,
          false
        )
      )
    );
    // 第 3 个：贴在北侧流体单元南面 -> cellPos, facing=SOUTH (合并入同一格!)
    player.setItemInHand(
      net.minecraft.world.InteractionHand.MAIN_HAND,
      fluidTermItem
    );
    var place3 = fluidTermItem.useOn(
      new net.minecraft.world.item.context.UseOnContext(
        level,
        player,
        net.minecraft.world.InteractionHand.MAIN_HAND,
        fluidTermItem,
        new BlockHitResult(
          Vec3.atCenterOf(absFluidSrc).add(0, 0, 0.5),
          Direction.SOUTH,
          absFluidSrc,
          false
        )
      )
    );
    // 尝试在已占用的 UP 面重复放置 -> 应被拒绝
    var placeDup = energyTermItem.useOn(
      new net.minecraft.world.item.context.UseOnContext(
        level,
        player,
        net.minecraft.world.InteractionHand.MAIN_HAND,
        energyTermItem,
        new BlockHitResult(
          Vec3.atCenterOf(absEnergySrc).add(0, 0.5, 0),
          Direction.UP,
          absEnergySrc,
          false
        )
      )
    );

    TransferTerminalBlockEntity host = helper.getBlockEntity(cellPos);
    helper.assertTrue(
      place1.consumesAction() &&
        place2.consumesAction() &&
        place3.consumesAction() &&
        placeDup == net.minecraft.world.InteractionResult.FAIL &&
        host != null &&
        host.getTerminalCount() == 3 &&
        host.hasTerminal(Direction.UP) &&
        host.hasTerminal(Direction.WEST) &&
        host.hasTerminal(Direction.SOUTH) &&
        host.getTerminal(Direction.UP).getTransferType() == TransferType.ENERGY &&
        host.getTerminal(Direction.WEST).getTransferType() == TransferType.ITEM &&
        host.getTerminal(Direction.WEST).getTier() == MachineTier.SUPERIOR &&
        host.getTerminal(Direction.SOUTH).getTransferType() == TransferType.FLUID &&
        host.getTerminal(Direction.SOUTH).getTier() == MachineTier.ENHANCED,
      "Must merge 3 distinct mixed-type/tier terminals into one block and reject duplicate face"
    );

    // 3. 分面能力隔离校验（DOWN->能量、EAST->物品、NORTH->流体）
    helper.assertTrue(
      level.getCapability(
          net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage.BLOCK,
          absCell,
          Direction.DOWN
        ) !=
        null &&
        level.getCapability(
          net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage.BLOCK,
          absCell,
          Direction.EAST
        ) ==
        null &&
        level.getCapability(
          net.neoforged.neoforge.capabilities.Capabilities.ItemHandler.BLOCK,
          absCell,
          Direction.EAST
        ) !=
        null &&
        level.getCapability(
          net.neoforged.neoforge.capabilities.Capabilities.FluidHandler.BLOCK,
          absCell,
          Direction.NORTH
        ) !=
        null,
      "Multi-face terminal capabilities must isolate per attached side"
    );

    // 4. 独立 GUI 菜单校验（WEST=卓越物品 128 格分页，UP=初始能量）
    var westMenu = new TransferTerminalMenu(
      1,
      player.getInventory(),
      host,
      Direction.WEST
    );
    var upMenu = new TransferTerminalMenu(
      2,
      player.getInventory(),
      host,
      Direction.UP
    );
    helper.assertTrue(
      westMenu.getTransferType() == TransferType.ITEM &&
        westMenu.getTotalSlots() == 128 &&
        westMenu.isPaged() &&
        upMenu.getTransferType() == TransferType.ENERGY &&
        upMenu.getTotalSlots() == 0,
      "Each face must open its own independent menu and profile"
    );

    // 5. 三个独立无线网络接收端：能量/物品/流体各自独立配对并同步传输
    BlockPos energyDstUnitPos = new BlockPos(0, 1, 4);
    BlockPos energyDstTermPos = new BlockPos(0, 2, 4);
    BlockPos itemDstChestPos = new BlockPos(2, 1, 4);
    BlockPos itemDstTermPos = new BlockPos(2, 2, 4);
    BlockPos fluidDstUnitPos = new BlockPos(4, 1, 4);
    BlockPos fluidDstTermPos = new BlockPos(4, 2, 4);

    helper.setBlock(energyDstUnitPos, ModBlocks.ENERGY_STORAGE_UNIT_SUPERIOR.get());
    helper.setBlock(
      energyDstTermPos,
      ModBlocks.getTransferNode(
        TransferType.ENERGY,
        TransferNodeRole.TERMINAL,
        MachineTier.PRIMITIVE
      ).get()
    );
    helper.setBlock(itemDstChestPos, Blocks.CHEST);
    helper.setBlock(
      itemDstTermPos,
      ModBlocks.getTransferNode(
        TransferType.ITEM,
        TransferNodeRole.TERMINAL,
        MachineTier.SUPERIOR
      ).get()
    );
    helper.setBlock(fluidDstUnitPos, ModBlocks.FLUID_STORAGE_UNIT_ENHANCED.get());
    helper.setBlock(
      fluidDstTermPos,
      ModBlocks.getTransferNode(
        TransferType.FLUID,
        TransferNodeRole.TERMINAL,
        MachineTier.ENHANCED
      ).get()
    );

    EnergyStorageUnitBlockEntity energyDst = helper.getBlockEntity(energyDstUnitPos);
    ChestBlockEntity itemDst = helper.getBlockEntity(itemDstChestPos);
    FluidStorageUnitBlockEntity fluidDst = helper.getBlockEntity(fluidDstUnitPos);
    energyDst.setRelativeFaceMode(EnergyRelativeFace.UP, EnergyFaceMode.INPUT);
    fluidDst.setRelativeFaceMode(EnergyRelativeFace.UP, EnergyFaceMode.INPUT);

    TransferTerminalBlockEntity energyDstTerm = helper.getBlockEntity(energyDstTermPos);
    TransferTerminalBlockEntity itemDstTerm = helper.getBlockEntity(itemDstTermPos);
    TransferTerminalBlockEntity fluidDstTerm = helper.getBlockEntity(fluidDstTermPos);
    energyDstTerm.setMode(TransferTerminalMode.OUTPUT);
    itemDstTerm.setMode(TransferTerminalMode.OUTPUT);
    fluidDstTerm.setMode(TransferTerminalMode.OUTPUT);

    // 校验连接器按命中点 Shift+右键仅切换 SOUTH 流体端子模式，不影响 UP/WEST
    ItemStack linker = new ItemStack(ModItems.TRANSFER_LINKER.get());
    player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, linker);
    player.setShiftKeyDown(true);
    linker.useOn(
      new net.minecraft.world.item.context.UseOnContext(
        level,
        player,
        net.minecraft.world.InteractionHand.MAIN_HAND,
        linker,
        new BlockHitResult(
          Vec3.atLowerCornerOf(absCell).add(0.5, 0.5, 0.1), // SOUTH 部件区域 (z: 0..0.25)
          Direction.SOUTH,
          absCell,
          false
        )
      )
    );
    player.setShiftKeyDown(false);
    helper.assertTrue(
      host.getTerminal(Direction.SOUTH).getMode() == TransferTerminalMode.OUTPUT &&
        host.getTerminal(Direction.UP).getMode() == TransferTerminalMode.INPUT &&
        host.getTerminal(Direction.WEST).getMode() == TransferTerminalMode.INPUT,
      "Shift+right-click with linker must toggle ONLY the aimed face's mode"
    );
    host.getTerminal(Direction.SOUTH).setMode(TransferTerminalMode.INPUT);

    // 独立建立 3 条无线连接
    helper.assertTrue(
      TransferLinkService.toggleNodeLink(
          aestastel.coraconic.common.transfer.TransferNodeRef.of(
            host.getTerminal(Direction.UP)
          ),
          aestastel.coraconic.common.transfer.TransferNodeRef.of(energyDstTerm)
        ) ==
        TransferLinkResult.LINKED &&
        TransferLinkService.toggleNodeLink(
          aestastel.coraconic.common.transfer.TransferNodeRef.of(
            host.getTerminal(Direction.WEST)
          ),
          aestastel.coraconic.common.transfer.TransferNodeRef.of(itemDstTerm)
        ) ==
        TransferLinkResult.LINKED &&
        TransferLinkService.toggleNodeLink(
          aestastel.coraconic.common.transfer.TransferNodeRef.of(
            host.getTerminal(Direction.SOUTH)
          ),
          aestastel.coraconic.common.transfer.TransferNodeRef.of(fluidDstTerm)
        ) ==
        TransferLinkResult.LINKED,
      "All 3 faces inside the same block must link independently to their own networks"
    );

    helper.runAfterDelay(10, () -> {
      helper.assertTrue(
        energyDst.getEnergyStoredLong() > 0L &&
          !itemDst.getItem(0).isEmpty() &&
          fluidDst.getFluidAmount() > 0,
        "Energy, items, and fluid must all transfer simultaneously from the 3 co-located faces"
      );

      // 6. 精准单面拆除：移除 SOUTH 流体端子 -> 仅断开流体连接，UP/WEST 仍在且连线保留
      var removedSouth = host.removeTerminal(Direction.SOUTH);
      helper.assertTrue(
        removedSouth != null &&
          host.getTerminalCount() == 2 &&
          !host.hasTerminal(Direction.SOUTH) &&
          host.hasTerminal(Direction.UP) &&
          host.hasTerminal(Direction.WEST) &&
          fluidDstTerm.getLinkedNodes().isEmpty() &&
          !energyDstTerm.getLinkedNodes().isEmpty() &&
          !itemDstTerm.getLinkedNodes().isEmpty(),
        "Removing SOUTH part must unlink only fluid peer and preserve UP & WEST parts"
      );

      // 校验 Block.getDrops 在 2 面共存时精确返回 2 种对应的终端物品
      var twoDrops = net.minecraft.world.level.block.Block.getDrops(
        level.getBlockState(absCell),
        level,
        absCell,
        host,
        player,
        ItemStack.EMPTY
      );
      helper.assertTrue(
        twoDrops.size() == 2,
        "getDrops on 2-face terminal block must return 2 terminal stacks, got " +
          twoDrops.size()
      );

      // 移除原本最先放置的 UP 能量端子，仅剩 WEST 卓越物品端子 -> 拆除最后 1 面必须掉落卓越物品端子并移除方块
      host.removeTerminal(Direction.UP);
      helper.assertTrue(
        host.getTerminalCount() == 1 && host.hasTerminal(Direction.WEST),
        "Only WEST item terminal should remain"
      );
      var lastDropList = net.minecraft.world.level.block.Block.getDrops(
        level.getBlockState(absCell),
        level,
        absCell,
        host,
        player,
        ItemStack.EMPTY
      );
      helper.assertTrue(
        lastDropList.size() == 1 &&
          lastDropList.get(0).is(
            ModBlocks.getTransferNode(
              TransferType.ITEM,
              TransferNodeRole.TERMINAL,
              MachineTier.SUPERIOR
            ).get().asItem()
          ),
        "Remaining WEST part must drop as SUPERIOR ITEM terminal, not original host block"
      );

      // 模拟玩家破坏最后 1 面 -> 方块被移除且物品连接断开
      level
        .getBlockState(absCell)
        .onDestroyedByPlayer(
          level,
          absCell,
          player,
          true,
          level.getFluidState(absCell)
        );
      helper.assertTrue(
        level.getBlockState(absCell).isAir() &&
          itemDstTerm.getLinkedNodes().isEmpty(),
        "Destroying last terminal part must remove block and clean up remaining links"
      );

      helper.succeed();
    });
  }

  @GameTest(
    templateNamespace = TEMPLATE_NAMESPACE,
    template = TEMPLATE,
    timeoutTicks = 40
  )
  public void transferItemTerminalSmoothThroughputAndDeepSlot(
    GameTestHelper helper
  ) {
    // 1. 验证四档 OUTPUT 物品端子向附着容器（箱子）推送 20 ticks 精确达成 8 / 32 / 72 / 256 物品/秒，且每 tick 平滑输出
    MachineTier[] tiers = {
      MachineTier.PRIMITIVE,
      MachineTier.ENHANCED,
      MachineTier.ASCENDANT,
      MachineTier.SUPERIOR,
    };
    int[] expectedPerSecond = { 16, 64, 144, 512 };

    for (int i = 0; i < tiers.length; i++) {
      BlockPos chestPos = new BlockPos(i * 2, 1, 0);
      BlockPos termPos = new BlockPos(i * 2, 2, 0);
      helper.setBlock(chestPos, Blocks.CHEST);
      helper.setBlock(
        termPos,
        ModBlocks.getTransferNode(
          TransferType.ITEM,
          TransferNodeRole.TERMINAL,
          tiers[i]
        )
          .get()
          .defaultBlockState()
          .setValue(TransferTerminalBlock.FACING, Direction.UP)
      );
      ChestBlockEntity chest = helper.getBlockEntity(chestPos);
      TransferTerminalBlockEntity term = helper.getBlockEntity(termPos);
      term.setMode(TransferTerminalMode.OUTPUT);
      int stockSlots = Math.min(term.getItemBuffer().getSlots(), 9);
      for (int s = 0; s < stockSlots; s++) {
        term.getItemBuffer().setStackInSlot(s, new ItemStack(Items.COBBLESTONE, 64));
      }

      int pushedAfterTick1 = 0;
      for (int t = 1; t <= 20; t++) {
        term.tick();
        if (t == 1 && tiers[i] == MachineTier.SUPERIOR) {
          pushedAfterTick1 = countChestItems(chest);
        }
      }
      int totalPushed = countChestItems(chest);
      helper.assertTrue(
        totalPushed == expectedPerSecond[i],
        "Tier " +
          tiers[i] +
          " OUTPUT item terminal must push exact " +
          expectedPerSecond[i] +
          " items/s into chest, got " +
          totalPushed
      );
      if (tiers[i] == MachineTier.SUPERIOR) {
        helper.assertTrue(
          pushedAfterTick1 == 25,
          "SUPERIOR OUTPUT terminal must push smoothly on tick 1 (25 items), got " +
            pushedAfterTick1
        );
      }
    }

    // 2. 验证深槽/低堆叠上限物品（单格 200 颗末影珍珠，每次 extractItem 上限 16）在 64 预算内完整搬运 64 颗
    var deepPearlSource = new net.neoforged.neoforge.items.ItemStackHandler(1) {
      @Override
      public int getSlotLimit(int slot) {
        return 1000;
      }

      @Override
      protected int getStackLimit(int slot, ItemStack stack) {
        return 1000;
      }
    };
    deepPearlSource.setStackInSlot(0, new ItemStack(Items.ENDER_PEARL, 200));
    var pearlTarget = new net.neoforged.neoforge.items.ItemStackHandler(8);
    int movedPearls =
      aestastel.coraconic.common.transfer.TransferExecutors.moveItemsBetweenHandlers(
        deepPearlSource,
        pearlTarget,
        64
      );
    helper.assertTrue(
      movedPearls == 64 && deepPearlSource.getStackInSlot(0).getCount() == 136,
      "Deep single-slot 16-stack pearls must move full 64 budget (not truncated to 16), got " +
        movedPearls
    );

    // 3. 验证低等级中继子瓶颈仍严格限速为 8 物品/秒（SUPERIOR INPUT -> PRIMITIVE RELAY -> SUPERIOR OUTPUT）
    BlockPos srcChestPos = new BlockPos(0, 1, 4);
    BlockPos inTermPos = new BlockPos(0, 2, 4);
    BlockPos relayPos = new BlockPos(2, 2, 4);
    BlockPos outTermPos = new BlockPos(4, 2, 4);
    BlockPos dstChestPos = new BlockPos(4, 1, 4);
    helper.setBlock(srcChestPos, Blocks.CHEST);
    helper.setBlock(dstChestPos, Blocks.CHEST);
    helper.setBlock(
      inTermPos,
      ModBlocks.getTransferNode(
        TransferType.ITEM,
        TransferNodeRole.TERMINAL,
        MachineTier.SUPERIOR
      )
        .get()
        .defaultBlockState()
        .setValue(TransferTerminalBlock.FACING, Direction.UP)
    );
    helper.setBlock(
      relayPos,
      ModBlocks.getTransferNode(
        TransferType.ITEM,
        TransferNodeRole.RELAY,
        MachineTier.PRIMITIVE
      ).get()
    );
    helper.setBlock(
      outTermPos,
      ModBlocks.getTransferNode(
        TransferType.ITEM,
        TransferNodeRole.TERMINAL,
        MachineTier.SUPERIOR
      )
        .get()
        .defaultBlockState()
        .setValue(TransferTerminalBlock.FACING, Direction.UP)
    );

    ChestBlockEntity srcChest = helper.getBlockEntity(srcChestPos);
    ChestBlockEntity dstChest = helper.getBlockEntity(dstChestPos);
    srcChest.setItem(0, new ItemStack(Items.IRON_INGOT, 64));

    TransferTerminalBlockEntity inTerm = helper.getBlockEntity(inTermPos);
    TransferRelayBlockEntity primRelay = helper.getBlockEntity(relayPos);
    TransferTerminalBlockEntity outTerm = helper.getBlockEntity(outTermPos);
    outTerm.setMode(TransferTerminalMode.OUTPUT);

    helper.assertTrue(
      TransferLinkService.toggleNodeLink(inTerm, primRelay) ==
        TransferLinkResult.LINKED &&
        TransferLinkService.toggleNodeLink(primRelay, outTerm) ==
        TransferLinkResult.LINKED,
      "Bottleneck test topology must link cleanly"
    );

    for (int t = 0; t < 20; t++) {
      inTerm.tick();
      outTerm.tick();
    }
    int receivedThroughBottleneck = countChestItems(dstChest);
    helper.assertTrue(
      receivedThroughBottleneck == 16,
      "SUPERIOR->PRIMITIVE RELAY->SUPERIOR must strictly cap at 16 items/s, got " +
        receivedThroughBottleneck
    );

    helper.succeed();
  }

  private static int countChestItems(ChestBlockEntity chest) {
    int total = 0;
    for (int i = 0; i < chest.getContainerSize(); i++) {
      total += chest.getItem(i).getCount();
    }
    return total;
  }

  @GameTest(
    templateNamespace = TEMPLATE_NAMESPACE,
    template = TEMPLATE,
    timeoutTicks = 20
  )
  public void newItemRecipesPresentAndValid(GameTestHelper helper) {
    var rm = helper.getLevel().getRecipeManager();
    String[] requiredRecipes = {
      "instrument_assembling/chunk_destroyer",
      "instrument_assembling/anti_adaptation_module",
      "instrument_assembling/uniform_mining_module",
      "instrument_assembling/boundary_upgrade_plugin",
      "instrument_assembling/dewatering_upgrade_plugin",
      "instrument_assembling/speed_upgrade_plugin",
      "instrument_assembling/energy_storage_upgrade_plugin",
      "instrument_assembling/energy_consumption_upgrade_plugin",
      "instrument_assembling/batch_upgrade_plugin",
      "instrument_assembling/installation_rod",
      "crushing/quartz_to_dust",
      "crushing/quartz_block_to_dust",
      "silicon_from_smelting_quartz_dust",
      "silicon_from_blasting_quartz_dust",
    };
    helper.assertTrue(
      ModItems.QUARTZ_DUST.get().builtInRegistryHolder().is(aestastel.coraconic.common.tag.ModItemTags.DUSTS_QUARTZ) &&
        ModItems.QUARTZ_DUST.get().builtInRegistryHolder().is(net.neoforged.neoforge.common.Tags.Items.DUSTS),
      "Quartz Dust must carry c:dusts/quartz and c:dusts tags"
    );
    for (String path : requiredRecipes) {
      var id = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        path
      );
      helper.assertTrue(rm.byKey(id).isPresent(), "Missing recipe: " + id);
    }
    helper.succeed();
  }

  /**
   * 核龙金属原版盔甲纹饰材料端到端验证：
   * 1. 注册表存在 coraconic:coraconic，asset_name=coraconic，材料为核龙金属锭，颜色为 #ECAA4D；
   * 2. 核龙金属锭位于 #minecraft:trim_materials 标签内；
   * 3. 原版锻造台纹饰配方可将哨兵锻造模板 + 钻石胸甲 + 核龙金属锭合成为带核龙金属纹饰的胸甲。
   */
  @GameTest(
    templateNamespace = TEMPLATE_NAMESPACE,
    template = TEMPLATE,
    timeoutTicks = 20
  )
  public void coraconicArmorTrimMaterialAndSmithingEndToEnd(
    GameTestHelper helper
  ) {
    ServerLevel level = helper.getLevel();
    assertDragonTrimMaterial(
      helper,
      level,
      aestastel.coraconic.common.trim.ModTrimMaterials.CORACONIC,
      aestastel.coraconic.common.trim.ModTrimMaterials.ASSET_CORACONIC,
      aestastel.coraconic.common.trim.ModTrimMaterials.COLOR_CORACONIC,
      ModItems.CORACONIC_METAL_INGOT.get()
    );
    assertDragonTrimMaterial(
      helper,
      level,
      aestastel.coraconic.common.trim.ModTrimMaterials.AVIRACONIC,
      aestastel.coraconic.common.trim.ModTrimMaterials.ASSET_AVIRACONIC,
      aestastel.coraconic.common.trim.ModTrimMaterials.COLOR_AVIRACONIC,
      ModItems.AVIRACONIC_METAL_INGOT.get()
    );
    assertDragonTrimMaterial(
      helper,
      level,
      aestastel.coraconic.common.trim.ModTrimMaterials.EMBERACONIC,
      aestastel.coraconic.common.trim.ModTrimMaterials.ASSET_EMBERACONIC,
      aestastel.coraconic.common.trim.ModTrimMaterials.COLOR_EMBERACONIC,
      ModItems.EMBERACONIC_METAL_INGOT.get()
    );
    assertDragonTrimMaterial(
      helper,
      level,
      aestastel.coraconic.common.trim.ModTrimMaterials.ASTRACONIC,
      aestastel.coraconic.common.trim.ModTrimMaterials.ASSET_ASTRACONIC,
      aestastel.coraconic.common.trim.ModTrimMaterials.COLOR_ASTRACONIC,
      ModItems.ASTRACONIC_METAL_INGOT.get()
    );
    assertDragonTrimMaterial(
      helper,
      level,
      aestastel.coraconic.common.trim.ModTrimMaterials.DRAGON_BREATH_CRYSTAL,
      aestastel.coraconic.common.trim.ModTrimMaterials.ASSET_DRAGON_BREATH_CRYSTAL,
      aestastel.coraconic.common.trim.ModTrimMaterials.COLOR_DRAGON_BREATH_CRYSTAL,
      ModItems.DRAGON_BREATH_CRYSTAL.get()
    );
    assertDragonTrimMaterial(
      helper,
      level,
      aestastel.coraconic.common.trim.ModTrimMaterials.PLUME_OF_DUSK,
      aestastel.coraconic.common.trim.ModTrimMaterials.ASSET_PLUME_OF_DUSK,
      aestastel.coraconic.common.trim.ModTrimMaterials.COLOR_PLUME_OF_DUSK,
      ModItems.PLUME_OF_DUSK.get()
    );
    helper.succeed();
  }

  private static void assertDragonTrimMaterial(
    GameTestHelper helper,
    ServerLevel level,
    net.minecraft.resources.ResourceKey<
      net.minecraft.world.item.armortrim.TrimMaterial
    > key,
    String expectedAssetName,
    int expectedColor,
    net.minecraft.world.item.Item expectedIngredient
  ) {
    var trimRegistry = level
      .registryAccess()
      .registryOrThrow(net.minecraft.core.registries.Registries.TRIM_MATERIAL);
    var holderOpt = trimRegistry.getHolder(key);
    helper.assertTrue(
      holderOpt.isPresent(),
      key.location() + " trim material must be present in TRIM_MATERIAL registry"
    );
    var trimMat = holderOpt.orElseThrow().value();
    helper.assertTrue(
      expectedAssetName.equals(trimMat.assetName()),
      "Trim material assetName must be '" +
        expectedAssetName +
        "', got: " +
        trimMat.assetName()
    );
    helper.assertTrue(
      trimMat.ingredient().value() == expectedIngredient,
      "Trim material ingredient mismatch for " + key.location()
    );
    helper.assertTrue(
      trimMat.description().getStyle().getColor() != null &&
        trimMat.description().getStyle().getColor().getValue() == expectedColor,
      "Trim material tooltip color mismatch for " + key.location()
    );

    ItemStack ingot = new ItemStack(expectedIngredient);
    helper.assertTrue(
      ingot.is(net.minecraft.tags.ItemTags.TRIM_MATERIALS),
      expectedIngredient + " must be in #minecraft:trim_materials tag"
    );

    var smithingInput = new net.minecraft.world.item.crafting.SmithingRecipeInput(
      new ItemStack(
        net.minecraft.world.item.Items.SENTRY_ARMOR_TRIM_SMITHING_TEMPLATE
      ),
      new ItemStack(net.minecraft.world.item.Items.DIAMOND_CHESTPLATE),
      ingot
    );
    var matchOpt = level
      .getRecipeManager()
      .getRecipeFor(
        net.minecraft.world.item.crafting.RecipeType.SMITHING,
        smithingInput,
        level
      );
    helper.assertTrue(
      matchOpt.isPresent(),
      "Vanilla SmithingTrimRecipe must match for " + key.location()
    );
    ItemStack assembled = matchOpt
      .orElseThrow()
      .value()
      .assemble(smithingInput, level.registryAccess());
    var appliedTrim = assembled.get(
      net.minecraft.core.component.DataComponents.TRIM
    );
    helper.assertTrue(
      appliedTrim != null &&
        aestastel.coraconic.common.trim.ModTrimMaterials.isModTrimMaterial(
          appliedTrim.material()
        ) &&
        appliedTrim.material().is(key),
      "Assembled chestplate must carry " + key.location() + " ArmorTrim component"
    );
  }

  /**
   * 物品箱柜式存储单元与独占扩容升级端到端验证：
   * 1. 四阶基础容量 4096 / 16384 / 65536 / 262144 与镐加速挖掘标签；
   * 2. 独占扩容升级倍率表（×2/×3/×4/×5/×8/×10/×12/×16，卓越满装 4,194,304）且拒绝非扩容插件；
   * 3. 单品种限制、锁定与溢出销毁；
   * 4. 扩容插件安全防吞校验（超容禁止取出，回落后允许取出）；
   * 5. 相对面物品 I/O 门控与显式输入/输出主动推拉；
   * 6. 破坏掉落与重放持久化，以及全部 5 个新配方与器械组合仪升阶数据继承。
   */
  @GameTest(
    templateNamespace = TEMPLATE_NAMESPACE,
    template = TEMPLATE,
    timeoutTicks = 60
  )
  public static void cabinetItemStorageUnitEndToEnd(GameTestHelper helper) {
    ServerLevel level = helper.getLevel();
    var player = helper.makeMockPlayer(
      net.minecraft.world.level.GameType.SURVIVAL
    );

    // 1. 四阶基础容量与标签校验
    BlockPos[] tierPositions = {
      new BlockPos(0, 1, 0),
      new BlockPos(1, 1, 0),
      new BlockPos(2, 1, 0),
      new BlockPos(3, 1, 0),
    };
    net.minecraft.world.level.block.Block[] tierBlocks = {
      ModBlocks.CABINET_ITEM_STORAGE_UNIT_PRIMITIVE.get(),
      ModBlocks.CABINET_ITEM_STORAGE_UNIT_ENHANCED.get(),
      ModBlocks.CABINET_ITEM_STORAGE_UNIT_ASCENDANT.get(),
      ModBlocks.CABINET_ITEM_STORAGE_UNIT_SUPERIOR.get(),
    };
    int[] expectedCaps = { 4_096, 16_384, 65_536, 262_144 };
    for (int i = 0; i < 4; i++) {
      helper.setBlock(
        tierPositions[i].below(),
        net.minecraft.world.level.block.Blocks.STONE
      );
      helper.setBlock(
        tierPositions[i],
        tierBlocks[i].defaultBlockState().setValue(
          aestastel.coraconic.common.block.CabinetItemStorageUnitBlock.FACING,
          Direction.NORTH
        )
      );
      helper.assertTrue(
        tierBlocks[i].defaultBlockState().is(
          net.minecraft.tags.BlockTags.MINEABLE_WITH_PICKAXE
        ),
        "Cabinet tier " + i + " must be mineable with pickaxe"
      );
      var be =
        (aestastel.coraconic.common.blockentity.CabinetItemStorageUnitBlockEntity) helper.getBlockEntity(
          tierPositions[i]
        );
      helper.assertTrue(
        be.getBaseCapacity() == expectedCaps[i] &&
          be.getMaxCapacity() == expectedCaps[i],
        "Cabinet tier " + i + " base capacity must be " + expectedCaps[i]
      );
    }

    // 2. 独占扩容升级倍率表校验与非扩容插件拒绝
    var superiorBe =
      (aestastel.coraconic.common.blockentity.CabinetItemStorageUnitBlockEntity) helper.getBlockEntity(
        tierPositions[3]
      );
    helper.assertTrue(
      superiorBe
        .getUpgradeHolder()
        .tryInstall(
          aestastel.coraconic.common.machine.upgrade.MachineUpgradeType.SPEED,
          1
        ) ==
        0 &&
        superiorBe
          .getUpgradeHolder()
          .tryInstall(
            aestastel.coraconic.common.machine.upgrade.MachineUpgradeType.BATCH,
            1
          ) ==
        0,
      "Cabinet must reject non-CAPACITY upgrades"
    );
    int[] expectedMults = { 1, 2, 3, 4, 5, 8, 10, 12, 16 };
    for (int count = 0; count <= 8; count++) {
      helper.assertTrue(
        aestastel.coraconic.common.machine.upgrade.MachineUpgradeTable.capacityMultiplier(
          count
        ) ==
          expectedMults[count] &&
          superiorBe.getMaxCapacity() == 262_144 * expectedMults[count],
        "Capacity multiplier mismatch at count " + count
      );
      if (count < 8) {
        helper.assertTrue(
          superiorBe
            .getUpgradeHolder()
            .tryInstall(
              aestastel.coraconic.common.machine.upgrade.MachineUpgradeType.CAPACITY,
              1
            ) ==
            1,
          "Must install capacity upgrade #" + (count + 1)
        );
      }
    }
    helper.assertTrue(
      superiorBe.getMaxCapacity() == 4_194_304 &&
        superiorBe
          .getUpgradeHolder()
          .tryInstall(
            aestastel.coraconic.common.machine.upgrade.MachineUpgradeType.CAPACITY,
            1
          ) ==
        0,
      "Superior cabinet with 8 capacity upgrades must cap at 4,194,304 and reject 9th plugin"
    );

    // 3. 单品种限制、锁定与溢出销毁
    var primBe =
      (aestastel.coraconic.common.blockentity.CabinetItemStorageUnitBlockEntity) helper.getBlockEntity(
        tierPositions[0]
      );
    ItemStack rem1 = primBe.insertItems(
      new ItemStack(net.minecraft.world.item.Items.DIAMOND, 64),
      false
    );
    ItemStack remWrong = primBe.insertItems(
      new ItemStack(net.minecraft.world.item.Items.IRON_INGOT, 16),
      false
    );
    helper.assertTrue(
      rem1.isEmpty() &&
        remWrong.getCount() == 16 &&
        primBe.getStoredCount() == 64,
      "Cabinet must accept Diamonds and reject Iron Ingots while holding Diamonds"
    );
    primBe.setLocked(true);
    ItemStack extAll = primBe.extractItems(64, false);
    helper.assertTrue(
      extAll.getCount() == 64 &&
        primBe.getStoredCount() == 0 &&
        primBe.isLocked() &&
        primBe.getStoredItemTemplate().is(net.minecraft.world.item.Items.DIAMOND) &&
        primBe
          .insertItems(
            new ItemStack(net.minecraft.world.item.Items.IRON_INGOT, 1),
            false
          )
          .getCount() ==
          1,
      "Locked empty cabinet must retain Diamond filter and reject Iron Ingots"
    );
    primBe.setLocked(false);
    helper.assertTrue(
      primBe.getStoredItemTemplate().isEmpty(),
      "Unlocking an empty cabinet must clear its stored item filter"
    );

    // 4. 溢出销毁与安全防吞扩容插件校验
    for (int i = 0; i < 64; i++) {
      primBe.insertItems(
        new ItemStack(net.minecraft.world.item.Items.DIAMOND, 64),
        false
      );
    }
    helper.assertTrue(
      primBe.getStoredCount() == 4_096 &&
        primBe
          .insertItems(
            new ItemStack(net.minecraft.world.item.Items.DIAMOND, 10),
            false
          )
          .getCount() ==
          10,
      "Full cabinet without void overflow must reject excess Diamonds"
    );
    primBe.setVoidOverflow(true);
    helper.assertTrue(
      primBe
        .insertItems(
          new ItemStack(net.minecraft.world.item.Items.DIAMOND, 10),
          false
        )
        .isEmpty() &&
        primBe.getStoredCount() == 4_096,
      "Full cabinet with void overflow must consume excess while keeping count at 4,096"
    );
    primBe.setVoidOverflow(false);

    // 加装 1 个扩容升级（4096 -> 8192）并填至 5000，验证超容时禁止取出插件
    helper.assertTrue(
      primBe
        .getUpgradeHolder()
        .tryInstall(
          aestastel.coraconic.common.machine.upgrade.MachineUpgradeType.CAPACITY,
          1
        ) ==
        1 &&
        primBe.getMaxCapacity() == 8_192,
      "Primitive cabinet + 1 capacity upgrade must hold 8,192"
    );
    for (int i = 0; i < 15; i++) {
      primBe.insertItems(
        new ItemStack(net.minecraft.world.item.Items.DIAMOND, 60),
        false
      );
    }
    helper.assertTrue(
      primBe.getStoredCount() == 4_996 &&
        !primBe.canRemoveCapacityUpgrade() &&
        !primBe.extractUpgrade(
          aestastel.coraconic.common.machine.upgrade.MachineUpgradeType.CAPACITY
        ),
      "Removing capacity upgrade must be blocked when storedCount > reduced capacity"
    );
    // 取出 1000 个（降到 3996 <= 4096），验证允许安全取出插件
    for (int i = 0; i < 20; i++) {
      primBe.extractItems(50, false);
    }
    helper.assertTrue(
      primBe.getStoredCount() == 3_996 &&
        primBe.canRemoveCapacityUpgrade() &&
        primBe.extractUpgrade(
          aestastel.coraconic.common.machine.upgrade.MachineUpgradeType.CAPACITY
        ) &&
        primBe.getMaxCapacity() == 4_096 &&
        primBe
          .getUpgradeHolder()
          .getSlots()
          .getStackInSlot(
            aestastel.coraconic.common.machine.upgrade.MachineUpgradeHolder.EXTRACT_SLOT
          )
          .is(ModItems.CAPACITY_UPGRADE_PLUGIN.get()),
      "Removing capacity upgrade must succeed once storedCount <= reduced capacity"
    );
    // 清空取出槽后再装回 1 个插件用于后续持久化与升阶验证
    primBe
      .getUpgradeHolder()
      .getSlots()
      .setStackInSlot(
        aestastel.coraconic.common.machine.upgrade.MachineUpgradeHolder.EXTRACT_SLOT,
        ItemStack.EMPTY
      );
    primBe
      .getUpgradeHolder()
      .tryInstall(
        aestastel.coraconic.common.machine.upgrade.MachineUpgradeType.CAPACITY,
        1
      );

    // 5. 相对面 I/O 门控与主动推/拉验证（FACING = NORTH => FRONT=NORTH, LEFT=EAST, RIGHT=WEST）
    primBe.setRelativeItemFaceMode(EnergyRelativeFace.FRONT, EnergyFaceMode.BLOCKED);
    primBe.setRelativeItemFaceMode(EnergyRelativeFace.LEFT, EnergyFaceMode.INPUT);
    primBe.setRelativeItemFaceMode(EnergyRelativeFace.RIGHT, EnergyFaceMode.OUTPUT);
    var frontCap = level.getCapability(
      Capabilities.ItemHandler.BLOCK,
      helper.absolutePos(tierPositions[0]),
      Direction.NORTH
    );
    var leftCap = level.getCapability(
      Capabilities.ItemHandler.BLOCK,
      helper.absolutePos(tierPositions[0]),
      Direction.EAST
    );
    var rightCap = level.getCapability(
      Capabilities.ItemHandler.BLOCK,
      helper.absolutePos(tierPositions[0]),
      Direction.WEST
    );
    helper.assertTrue(
      frontCap != null &&
        frontCap.getSlots() == 0 &&
        leftCap != null &&
        leftCap.extractItem(0, 1, false).isEmpty() &&
        rightCap != null &&
        rightCap
          .insertItem(
            0,
            new ItemStack(net.minecraft.world.item.Items.DIAMOND, 1),
            false
          )
          .getCount() ==
          1,
      "Relative face gating must enforce BLOCKED/INPUT/OUTPUT correctly"
    );

    // 显式 OUTPUT 主动推送至相邻箱子（使用增强型箱柜，独立位置）
    BlockPos pushCabPos = new BlockPos(1, 1, 2);
    BlockPos pushChestPos = new BlockPos(0, 1, 2);
    BlockPos pullChestPos = new BlockPos(2, 1, 2);
    helper.setBlock(pushCabPos.below(), net.minecraft.world.level.block.Blocks.STONE);
    helper.setBlock(pushChestPos.below(), net.minecraft.world.level.block.Blocks.STONE);
    helper.setBlock(pullChestPos.below(), net.minecraft.world.level.block.Blocks.STONE);
    helper.setBlock(
      pushCabPos,
      ModBlocks.CABINET_ITEM_STORAGE_UNIT_ENHANCED.get()
        .defaultBlockState()
        .setValue(
          aestastel.coraconic.common.block.CabinetItemStorageUnitBlock.FACING,
          Direction.NORTH
        )
    );
    helper.setBlock(pushChestPos, net.minecraft.world.level.block.Blocks.CHEST);
    helper.setBlock(pullChestPos, net.minecraft.world.level.block.Blocks.CHEST);
    var ioCab =
      (aestastel.coraconic.common.blockentity.CabinetItemStorageUnitBlockEntity) helper.getBlockEntity(
        pushCabPos
      );
    var pullChest =
      (net.minecraft.world.level.block.entity.ChestBlockEntity) helper.getBlockEntity(
        pullChestPos
      );
    var pushChest =
      (net.minecraft.world.level.block.entity.ChestBlockEntity) helper.getBlockEntity(
        pushChestPos
      );
    // NORTH 朝向：WEST 是 RIGHT（输出至 pushChest），EAST 是 LEFT（从 pullChest 输入）
    ioCab.setRelativeItemFaceMode(EnergyRelativeFace.LEFT, EnergyFaceMode.INPUT);
    ioCab.setRelativeItemFaceMode(EnergyRelativeFace.RIGHT, EnergyFaceMode.OUTPUT);
    pullChest.setItem(0, new ItemStack(net.minecraft.world.item.Items.EMERALD, 32));
    for (int t = 0; t < 8; t++) {
      ioCab.tickServer();
    }
    helper.assertTrue(
      pullChest.getItem(0).isEmpty() &&
        pushChest.getItem(0).is(net.minecraft.world.item.Items.EMERALD) &&
        pushChest.getItem(0).getCount() == 32,
      "Cabinet active INPUT/OUTPUT ticks must pull 32 Emeralds from EAST chest and push to WEST chest"
    );

    // 6. 破坏掉落与重放持久化 + 5 个配方存在与升阶数据继承校验
    primBe.setLocked(true);
    primBe.setVoidOverflow(true);
    BlockPos absPrim = helper.absolutePos(tierPositions[0]);
    BlockState primState = level.getBlockState(absPrim);
    level.removeBlock(absPrim, false);
    var drops = net.minecraft.world.level.block.Block.getDrops(
      primState,
      level,
      absPrim,
      primBe,
      player,
      ItemStack.EMPTY
    );
    helper.assertTrue(
      drops.size() == 1 && drops.get(0).has(DataComponents.BLOCK_ENTITY_DATA),
      "Broken cabinet must drop itself with BLOCK_ENTITY_DATA"
    );

    // 校验全部 5 个新配方存在，并验证器械组合仪升阶继承存货与扩容插件
    var rm = level.getRecipeManager();
    String[] cabinetRecipes = {
      "cabinet_item_storage_unit_primitive",
      "instrument_assembling/cabinet_item_storage_unit_enhanced",
      "instrument_assembling/cabinet_item_storage_unit_ascendant",
      "instrument_assembling/cabinet_item_storage_unit_superior",
      "instrument_assembling/capacity_upgrade_plugin",
    };
    for (String path : cabinetRecipes) {
      var id = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        path
      );
      helper.assertTrue(rm.byKey(id).isPresent(), "Missing cabinet recipe: " + id);
    }

    var upRecipeHolder = rm
      .byKey(
        net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
          CoraconicTech.MODID,
          "instrument_assembling/cabinet_item_storage_unit_enhanced"
        )
      )
      .orElseThrow();
    var upRecipe =
      (aestastel.coraconic.common.recipe.InstrumentAssemblingRecipe) upRecipeHolder.value();
    var upInput =
      new aestastel.coraconic.common.recipe.InstrumentAssemblingRecipeInput(
        java.util.List.of(
          drops.get(0).copy(),
          new ItemStack(ModItems.CORACONIC_CORE.get(), 1),
          new ItemStack(net.minecraft.world.item.Items.BARREL, 4),
          new ItemStack(ModItems.ENHANCED_COMPUTATION_CIRCUIT.get(), 2),
          new ItemStack(ModItems.CORACONIC_METAL_INGOT.get(), 4)
        )
      );
    ItemStack upgradedStack = upRecipe.assemble(upInput, level.registryAccess());
    BlockPos absFloor = helper.absolutePos(tierPositions[0].below());
    upgradedStack.useOn(
      new net.minecraft.world.item.context.UseOnContext(
        level,
        player,
        net.minecraft.world.InteractionHand.MAIN_HAND,
        upgradedStack.copy(),
        new net.minecraft.world.phys.BlockHitResult(
          Vec3.atCenterOf(absFloor).add(0, 0.5, 0),
          Direction.UP,
          absFloor,
          false
        )
      )
    );
    var upgradedBe =
      (aestastel.coraconic.common.blockentity.CabinetItemStorageUnitBlockEntity) helper.getBlockEntity(
        tierPositions[0]
      );
    helper.assertTrue(
      upgradedBe.getBaseCapacity() == 16_384 &&
        upgradedBe.getMaxCapacity() == 32_768 &&
        upgradedBe.getStoredCount() == 3_996 &&
        upgradedBe.getStoredItemTemplate().is(net.minecraft.world.item.Items.DIAMOND) &&
        upgradedBe.isLocked() &&
        upgradedBe.isVoidOverflow() &&
        upgradedBe.getRelativeItemFaceMode(EnergyRelativeFace.FRONT) ==
          EnergyFaceMode.BLOCKED,
      "Upgraded Enhanced cabinet must preserve 3,996 Diamonds, 1 Capacity Upgrade (cap 32,768), lock, void, and face modes"
    );

    // 7. 6 向朝向（含朝上 UP 与朝下 DOWN）正面放置与相对面映射验证
    BlockPos upCabPos = new BlockPos(3, 1, 2);
    helper.setBlock(upCabPos.below(), net.minecraft.world.level.block.Blocks.STONE);
    helper.setBlock(
      upCabPos,
      ModBlocks.CABINET_ITEM_STORAGE_UNIT_PRIMITIVE.get()
        .defaultBlockState()
        .setValue(
          aestastel.coraconic.common.block.CabinetItemStorageUnitBlock.FACING,
          Direction.UP
        )
    );
    var upCab =
      (aestastel.coraconic.common.blockentity.CabinetItemStorageUnitBlockEntity) helper.getBlockEntity(
        upCabPos
      );
    upCab.setRelativeItemFaceMode(EnergyRelativeFace.FRONT, EnergyFaceMode.BLOCKED);
    upCab.setRelativeItemFaceMode(EnergyRelativeFace.BACK, EnergyFaceMode.OUTPUT);
    helper.assertTrue(
      upCab.getFacing() == Direction.UP &&
        upCab.getItemFaceMode(Direction.UP) == EnergyFaceMode.BLOCKED &&
        upCab.getItemFaceMode(Direction.DOWN) == EnergyFaceMode.OUTPUT &&
        level.getCapability(
          Capabilities.ItemHandler.BLOCK,
          helper.absolutePos(upCabPos),
          Direction.UP
        ).getSlots() ==
          0,
      "Cabinet facing UP must map FRONT->UP and BACK->DOWN for face config and capabilities"
    );

    helper.setBlock(
      upCabPos,
      ModBlocks.CABINET_ITEM_STORAGE_UNIT_PRIMITIVE.get()
        .defaultBlockState()
        .setValue(
          aestastel.coraconic.common.block.CabinetItemStorageUnitBlock.FACING,
          Direction.DOWN
        )
    );
    var downCab =
      (aestastel.coraconic.common.blockentity.CabinetItemStorageUnitBlockEntity) helper.getBlockEntity(
        upCabPos
      );
    downCab.setRelativeItemFaceMode(EnergyRelativeFace.FRONT, EnergyFaceMode.BLOCKED);
    downCab.setRelativeItemFaceMode(EnergyRelativeFace.BACK, EnergyFaceMode.INPUT);
    helper.assertTrue(
      downCab.getFacing() == Direction.DOWN &&
        downCab.getItemFaceMode(Direction.DOWN) == EnergyFaceMode.BLOCKED &&
        downCab.getItemFaceMode(Direction.UP) == EnergyFaceMode.INPUT &&
        level.getCapability(
          Capabilities.ItemHandler.BLOCK,
          helper.absolutePos(upCabPos),
          Direction.DOWN
        ).getSlots() ==
          0,
      "Cabinet facing DOWN must map FRONT->DOWN and BACK->UP for face config and capabilities"
    );

    helper.succeed();
  }

  /**
   * 创造级物品箱柜式存储单元端到端验证：
   * 1. 无限容量，不接受扩容插件，隐藏插件面板；
   * 2. 空态下外部 IItemHandler / 正面直存 / 主动 INPUT 均接受任意物品直接销毁且保持空态；
   * 3. 打开 GUI 向输入槽放入物品标记后，输出槽、外部抽取与主动 OUTPUT 无限提供对应物品（保留组件）；
   * 4. 清除标记恢复空态销毁模式；破坏掉落保留已标记物品与面配置。
   */
  @GameTest(
    templateNamespace = TEMPLATE_NAMESPACE,
    template = TEMPLATE,
    timeoutTicks = 60
  )
  public static void cabinetItemStorageUnitCreativeEndToEnd(
    GameTestHelper helper
  ) {
    ServerLevel level = helper.getLevel();
    var player = helper.makeMockPlayer(
      net.minecraft.world.level.GameType.SURVIVAL
    );

    BlockPos cabPos = new BlockPos(1, 1, 1);
    BlockPos inputChestPos = new BlockPos(2, 1, 1);
    BlockPos outputChestPos = new BlockPos(0, 1, 1);
    helper.setBlock(cabPos.below(), net.minecraft.world.level.block.Blocks.STONE);
    helper.setBlock(inputChestPos.below(), net.minecraft.world.level.block.Blocks.STONE);
    helper.setBlock(outputChestPos.below(), net.minecraft.world.level.block.Blocks.STONE);

    helper.setBlock(
      cabPos,
      ModBlocks.CABINET_ITEM_STORAGE_UNIT_CREATIVE.get()
        .defaultBlockState()
        .setValue(
          aestastel.coraconic.common.block.CabinetItemStorageUnitBlock.FACING,
          Direction.NORTH
        )
    );
    helper.setBlock(inputChestPos, net.minecraft.world.level.block.Blocks.CHEST);
    helper.setBlock(outputChestPos, net.minecraft.world.level.block.Blocks.CHEST);

    var creativeBe =
      (aestastel.coraconic.common.blockentity.CabinetItemStorageUnitBlockEntity) helper.getBlockEntity(
        cabPos
      );
    var inChest =
      (net.minecraft.world.level.block.entity.ChestBlockEntity) helper.getBlockEntity(
        inputChestPos
      );
    var outChest =
      (net.minecraft.world.level.block.entity.ChestBlockEntity) helper.getBlockEntity(
        outputChestPos
      );

    // 1. 无限容量、无插件支持、隐藏插件窗
    helper.assertTrue(
      creativeBe.isCreative() &&
        creativeBe.getMaxCapacity() == Integer.MAX_VALUE &&
        creativeBe.isEmptyStorage() &&
        creativeBe
          .getUpgradeHolder()
          .tryInstall(
            aestastel.coraconic.common.machine.upgrade.MachineUpgradeType.CAPACITY,
            1
          ) ==
          0,
      "Creative cabinet must have infinite capacity, start empty, and reject upgrades"
    );

    var menu = new aestastel.coraconic.common.menu.CabinetItemStorageUnitMenu(
      1,
      player.getInventory(),
      creativeBe
    );
    helper.assertTrue(
      menu.isCreative() && !menu.isUpgradePanelAvailable(),
      "Creative cabinet menu must report isCreative=true and hide upgrade panel"
    );

    // 2. 空态下外部能力输入与主动 INPUT 均接受所有物品直接销毁且保持空态
    var cap = level.getCapability(
      Capabilities.ItemHandler.BLOCK,
      helper.absolutePos(cabPos),
      Direction.UP
    );
    helper.assertTrue(
      cap != null &&
        cap.insertItem(0, new ItemStack(net.minecraft.world.item.Items.DIAMOND, 64), false).isEmpty() &&
        cap.insertItem(0, new ItemStack(net.minecraft.world.item.Items.COBBLESTONE, 64), false).isEmpty() &&
        creativeBe.isEmptyStorage() &&
        creativeBe.getStoredItemTemplate().isEmpty() &&
        cap.extractItem(0, 64, false).isEmpty(),
      "Empty creative cabinet must void any external item without marking itself"
    );
    // NORTH 朝向：EAST=LEFT 设为 INPUT，从 inputChest 拉取并直接销毁多种物品
    creativeBe.setRelativeItemFaceMode(EnergyRelativeFace.LEFT, EnergyFaceMode.INPUT);
    creativeBe.setRelativeItemFaceMode(EnergyRelativeFace.RIGHT, EnergyFaceMode.OUTPUT);
    inChest.setItem(0, new ItemStack(net.minecraft.world.item.Items.IRON_INGOT, 16));
    inChest.setItem(1, new ItemStack(net.minecraft.world.item.Items.GOLD_INGOT, 16));
    for (int t = 0; t < 8; t++) {
      creativeBe.tickServer();
    }
    helper.assertTrue(
      inChest.getItem(0).isEmpty() &&
        inChest.getItem(1).isEmpty() &&
        creativeBe.isEmptyStorage(),
      "Empty creative cabinet active INPUT must pull and void mixed items while staying empty"
    );

    // 3. 通过 GUI 输入槽标记带自定义名称的物品 -> 无限提供该物品
    ItemStack markedDiamond = new ItemStack(net.minecraft.world.item.Items.DIAMOND, 1);
    markedDiamond.set(
      DataComponents.CUSTOM_NAME,
      net.minecraft.network.chat.Component.literal("Infinite Gem")
    );
    menu.slots.get(
      aestastel.coraconic.common.menu.CabinetItemStorageUnitMenu.INPUT_SLOT_INDEX
    ).set(markedDiamond.copy());
    helper.assertTrue(
      !creativeBe.isEmptyStorage() &&
        creativeBe.getStoredCount() == Integer.MAX_VALUE &&
        ItemStack.isSameItemSameComponents(
          creativeBe.getStoredItemTemplate(),
          markedDiamond
        ),
      "Placing item in GUI input slot must mark creative cabinet with full components"
    );

    // 连续抽取多组均永不耗尽，外部输入同类销毁、异类拒绝
    ItemStack extA = cap.extractItem(0, 64, false);
    ItemStack extB = cap.extractItem(0, 64, false);
    helper.assertTrue(
      extA.getCount() == 64 &&
        extB.getCount() == 64 &&
        ItemStack.isSameItemSameComponents(extA, markedDiamond) &&
        creativeBe.getStoredCount() == Integer.MAX_VALUE &&
        cap.insertItem(0, markedDiamond.copyWithCount(32), false).isEmpty() &&
        cap.insertItem(0, new ItemStack(net.minecraft.world.item.Items.DIRT, 8), false).getCount() == 8,
      "Marked creative cabinet must infinitely dispense copies, void matching input, and reject mismatched input"
    );

    // 主动 OUTPUT 推入相邻箱子多次均满组无限产出
    for (int t = 0; t < 8; t++) {
      creativeBe.tickServer();
    }
    helper.assertTrue(
      outChest.getItem(0).getCount() == 64 &&
        outChest.getItem(1).getCount() == 64 &&
        ItemStack.isSameItemSameComponents(outChest.getItem(0), markedDiamond),
      "Marked creative cabinet active OUTPUT must continuously fill adjacent chest"
    );

    // 4. 破坏掉落与重放保留已标记物品与面配置，清除标记后恢复空态销毁
    BlockPos absCab = helper.absolutePos(cabPos);
    BlockState beforeState = level.getBlockState(absCab);
    level.removeBlock(absCab, false);
    var drops = net.minecraft.world.level.block.Block.getDrops(
      beforeState,
      level,
      absCab,
      creativeBe,
      player,
      ItemStack.EMPTY
    );
    helper.assertTrue(
      drops.size() == 1 && drops.get(0).has(DataComponents.BLOCK_ENTITY_DATA),
      "Broken marked creative cabinet must drop itself with BLOCK_ENTITY_DATA"
    );
    BlockPos absFloor = helper.absolutePos(cabPos.below());
    drops.get(0).useOn(
      new net.minecraft.world.item.context.UseOnContext(
        level,
        player,
        net.minecraft.world.InteractionHand.MAIN_HAND,
        drops.get(0).copy(),
        new net.minecraft.world.phys.BlockHitResult(
          Vec3.atCenterOf(absFloor).add(0, 0.5, 0),
          Direction.UP,
          absFloor,
          false
        )
      )
    );
    var restored =
      (aestastel.coraconic.common.blockentity.CabinetItemStorageUnitBlockEntity) helper.getBlockEntity(
        cabPos
      );
    helper.assertTrue(
      restored.isCreative() &&
        ItemStack.isSameItemSameComponents(
          restored.getStoredItemTemplate(),
          markedDiamond
        ) &&
        restored.getRelativeItemFaceMode(EnergyRelativeFace.LEFT) ==
          EnergyFaceMode.INPUT,
      "Re-placed creative cabinet must preserve marked item and face config"
    );
    restored.clearCreativeMark();
    var clearedUpdateTag = restored.getUpdateTag(level.registryAccess());
    helper.assertTrue(
      !clearedUpdateTag.isEmpty() &&
        !clearedUpdateTag.contains(
          aestastel.coraconic.common.blockentity.CabinetItemStorageUnitBlockEntity.TAG_STORED_ITEM
        ) &&
        restored.isEmptyStorage() &&
        restored
          .insertItems(
            new ItemStack(net.minecraft.world.item.Items.DIRT, 16),
            false
          )
          .isEmpty() &&
        restored.isEmptyStorage(),
      "Clearing creative mark must emit a non-empty sync tag and restore empty void-all behavior"
    );

    helper.succeed();
  }

  /**
   * 龙息流体魔法伤害端到端验证：
   * 1. 生存玩家进入龙息流体时立即受到 6 点（3 颗心）魔法伤害；
   * 2. 间隔不足 10 tick 重复触发不重复扣血，满 10 tick 后再次受到 6 点魔法伤害；
   * 3. 创造玩家、旁观玩家与非玩家生物进入龙息流体不受伤害。
   */
  @GameTest(
    templateNamespace = TEMPLATE_NAMESPACE,
    template = TEMPLATE,
    timeoutTicks = 40
  )
  public static void dragonBreathFluidMagicDamageToPlayers(
    GameTestHelper helper
  ) {
    ServerLevel level = helper.getLevel();
    BlockPos fluidPos = new BlockPos(1, 1, 1);
    BlockPos absFluid = helper.absolutePos(fluidPos);
    helper.setBlock(fluidPos.below(), net.minecraft.world.level.block.Blocks.STONE);
    helper.setBlock(fluidPos, ModBlocks.DRAGON_BREATH_BLOCK.get());
    BlockState fluidState = level.getBlockState(absFluid);

    var survival = helper.makeMockPlayer(
      net.minecraft.world.level.GameType.SURVIVAL
    );
    survival.setPos(absFluid.getX() + 0.5D, absFluid.getY(), absFluid.getZ() + 0.5D);
    float initialHp = survival.getHealth();
    fluidState.entityInside(level, absFluid, survival);
    float afterFirst = survival.getHealth();
    helper.assertTrue(
      Math.abs((initialHp - afterFirst) - 6.0F) < 0.01F &&
        survival.getLastDamageSource() != null &&
        survival
          .getLastDamageSource()
          .is(net.minecraft.world.damagesource.DamageTypes.MAGIC),
      "Survival player entering Dragon Breath fluid must take 6.0 magic damage immediately"
    );

    // 同一 tick 再次触发不应重复扣血
    fluidState.entityInside(level, absFluid, survival);
    helper.assertTrue(
      Math.abs(survival.getHealth() - afterFirst) < 0.01F,
      "Dragon Breath fluid must not double-damage within 10 ticks"
    );

    // 创造玩家、旁观玩家与普通生物不受伤害
    var creative = helper.makeMockPlayer(
      net.minecraft.world.level.GameType.CREATIVE
    );
    creative.setPos(absFluid.getX() + 0.5D, absFluid.getY(), absFluid.getZ() + 0.5D);
    fluidState.entityInside(level, absFluid, creative);
    helper.assertTrue(
      creative.getHealth() == creative.getMaxHealth(),
      "Creative player must not take Dragon Breath fluid damage"
    );

    var spectator = helper.makeMockPlayer(
      net.minecraft.world.level.GameType.SPECTATOR
    );
    spectator.setPos(absFluid.getX() + 0.5D, absFluid.getY(), absFluid.getZ() + 0.5D);
    fluidState.entityInside(level, absFluid, spectator);
    helper.assertTrue(
      spectator.getHealth() == spectator.getMaxHealth(),
      "Spectator player must not take Dragon Breath fluid damage"
    );

    var pig = net.minecraft.world.entity.EntityType.PIG.create(level);
    helper.assertTrue(pig != null, "Pig entity must be created");
    pig.setPos(absFluid.getX() + 0.5D, absFluid.getY(), absFluid.getZ() + 0.5D);
    float pigHp = pig.getHealth();
    fluidState.entityInside(level, absFluid, pig);
    helper.assertTrue(
      pig.getHealth() == pigHp,
      "Non-player mobs must not take Dragon Breath fluid damage"
    );

    // 10 tick 后再次受到 6 点魔法伤害
    helper.runAfterDelay(10, () -> {
      survival.invulnerableTime = 0;
      fluidState.entityInside(level, absFluid, survival);
      helper.assertTrue(
        Math.abs((afterFirst - survival.getHealth()) - 6.0F) < 0.01F,
        "Survival player must take another 6.0 magic damage after 10 ticks"
      );
      helper.succeed();
    });
  }

  /**
   * 复活薄荷（Revival Mint）端到端验证：
   * 1. 食用速度与干海带完全一致（16 ticks / 0.8s），且满饱食度可食用；
   * 2. 食用后赋予 20s 生命恢复 V、瞬间治疗 XII（满血恢复）、120s 伤害吸收 X、120s 抗火、120s 抗性提升 III；
   * 3. 食用后施加 5s（100 ticks）冷却，冷却期间禁止再次使用；
   * 4. 元素嬗变机可通过 1× 黄昏羽毛 + 1× 金苹果 合成 1× 复活薄荷。
   */
  @GameTest(
    templateNamespace = TEMPLATE_NAMESPACE,
    template = TEMPLATE,
    timeoutTicks = 40
  )
  public static void revivalMintFoodEffectsCooldownAndTransmutation(
    GameTestHelper helper
  ) {
    ServerLevel level = helper.getLevel();
    var player = helper.makeMockPlayer(
      net.minecraft.world.level.GameType.SURVIVAL
    );

    ItemStack mintStack = new ItemStack(ModItems.REVIVAL_MINT.get(), 2);
    ItemStack kelpStack = new ItemStack(net.minecraft.world.item.Items.DRIED_KELP, 1);

    // 1. 食用速度与干海带一致（16 ticks）且满饱食度允许开始食用
    int mintDuration = mintStack.getUseDuration(player);
    int kelpDuration = kelpStack.getUseDuration(player);
    helper.assertTrue(
      mintDuration == kelpDuration && mintDuration == 16,
      "Revival Mint use duration must equal Dried Kelp (16 ticks), got mint=" +
        mintDuration +
        ", kelp=" +
        kelpDuration
    );

    player.getFoodData().setFoodLevel(20);
    player.setHealth(1.0F);
    player.setItemInHand(
      net.minecraft.world.InteractionHand.MAIN_HAND,
      mintStack
    );

    var useBefore = mintStack.use(
      level,
      player,
      net.minecraft.world.InteractionHand.MAIN_HAND
    );
    helper.assertTrue(
      useBefore.getResult().consumesAction(),
      "Revival Mint must be edible even at full hunger"
    );

    // 2. 完成食用：检查全部 5 个效果及瞬间回血
    ItemStack afterEat = mintStack.finishUsingItem(level, player);
    player.setItemInHand(
      net.minecraft.world.InteractionHand.MAIN_HAND,
      afterEat
    );

    helper.assertTrue(
      afterEat.getCount() == 1,
      "Eating 1 Revival Mint must consume 1 item"
    );
    helper.assertTrue(
      player.getHealth() >= player.getMaxHealth() - 0.01F,
      "Instant Health XII must fully restore player health, got " +
        player.getHealth()
    );

    var regen = player.getEffect(net.minecraft.world.effect.MobEffects.REGENERATION);
    var absorb = player.getEffect(net.minecraft.world.effect.MobEffects.ABSORPTION);
    var fireRes = player.getEffect(net.minecraft.world.effect.MobEffects.FIRE_RESISTANCE);
    var resist = player.getEffect(net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE);
    helper.assertTrue(
      regen != null && regen.getAmplifier() == 4 && regen.getDuration() == 400,
      "Expected Regeneration V (amp 4) for 20s (400t), got " + regen
    );
    helper.assertTrue(
      absorb != null && absorb.getAmplifier() == 9 && absorb.getDuration() == 2400,
      "Expected Absorption X (amp 9) for 120s (2400t), got " + absorb
    );
    helper.assertTrue(
      fireRes != null && fireRes.getAmplifier() == 0 && fireRes.getDuration() == 2400,
      "Expected Fire Resistance I (amp 0) for 120s (2400t), got " + fireRes
    );
    helper.assertTrue(
      resist != null && resist.getAmplifier() == 2 && resist.getDuration() == 2400,
      "Expected Resistance III (amp 2) for 120s (2400t), got " + resist
    );

    // 3. 验证 5s 冷却及冷却期间拒绝再次使用
    helper.assertTrue(
      player.getCooldowns().isOnCooldown(ModItems.REVIVAL_MINT.get()) &&
        player
          .getCooldowns()
          .getCooldownPercent(ModItems.REVIVAL_MINT.get(), 0.0F) >
          0.95F,
      "Eating Revival Mint must apply 5s (100t) item cooldown"
    );
    var useDuringCooldown = afterEat.use(
      level,
      player,
      net.minecraft.world.InteractionHand.MAIN_HAND
    );
    helper.assertTrue(
      useDuringCooldown.getResult() ==
        net.minecraft.world.InteractionResult.FAIL,
      "Revival Mint use must fail while on 5s cooldown"
    );

    // 4. 验证元素嬗变机配方：1× 黄昏羽毛 + 1× 金苹果 -> 1× 复活薄荷
    var transInput = new aestastel.coraconic.common.recipe.ElementTransmutationRecipeInput(
      java.util.List.of(
        new ItemStack(ModItems.PLUME_OF_DUSK.get(), 1),
        new ItemStack(net.minecraft.world.item.Items.GOLDEN_APPLE, 1),
        ItemStack.EMPTY,
        ItemStack.EMPTY,
        ItemStack.EMPTY
      )
    );
    var recipeHolder = level
      .getRecipeManager()
      .getRecipeFor(
        aestastel.coraconic.common.recipe.ModRecipes.ELEMENT_TRANSMUTATION_TYPE.get(),
        transInput,
        level
      );
    helper.assertTrue(
      recipeHolder.isPresent() &&
        recipeHolder
          .get()
          .value()
          .getResultItem(level.registryAccess())
          .is(ModItems.REVIVAL_MINT.get()) &&
        recipeHolder.get().value().energy() == 1_280_000 &&
        recipeHolder.get().value().time() == 100,
      "Element Transmutation must match Plume of Dusk + Golden Apple -> Revival Mint (1,280,000 FE, 100t)"
    );

    helper.succeed();
  }

  /**
   * 5×5×5 共振热核反应堆与核龙共振燃料棒端到端验证：
   * 1. 验证 1× 铅锭 + 2× 核龙金属 + 1× 核龙金刚晶体 + 4× 核龙元素 在器械组装仪合成核龙共振燃料棒；
   * 2. 安装杆补齐 5×5×5 外壳棱边/底面后，放入燃料棒柱+控制棒、冷却端口与能量输出仓成型；
   * 3. 棋盘格 5 燃料棒柱 + 腾龙金属慢化 + 流体仓注水稳定发电并向相邻能量存储单元输出 FE；
   * 4. 无冷却 9 燃料柱满负荷运行突破 1800 K 时触发 Auto-SCRAM 安全停机，无爆炸破坏且冷却前拒绝重启。
   */
  @GameTest(
    templateNamespace = TEMPLATE_NAMESPACE,
    template = TEMPLATE,
    timeoutTicks = 120
  )
  public static void resonanceReactor5x5x5EndToEnd(GameTestHelper helper) {
    ServerLevel level = helper.getLevel();
    var player = helper.makeMockPlayer(
      net.minecraft.world.level.GameType.CREATIVE
    );

    // 1. 器械组装仪配方校验：1× 铅锭 + 2× 核龙金属 + 1× 核龙金刚晶体 + 4× 核龙元素 -> 1× 核龙共振燃料棒
    var asmInput = new aestastel.coraconic.common.recipe.InstrumentAssemblingRecipeInput(
      java.util.List.of(
        new ItemStack(ModItems.LEAD_INGOT.get(), 1),
        new ItemStack(ModItems.CORACONIC_METAL_INGOT.get(), 2),
        new ItemStack(ModItems.CORACONIC_DIAMOND_STRUCTURED_CRYSTAL.get(), 1),
        new ItemStack(ModItems.CORACONIC_ELEMENT.get(), 4),
        ItemStack.EMPTY
      )
    );
    var rodRecipe = level
      .getRecipeManager()
      .getRecipeFor(
        aestastel.coraconic.common.recipe.ModRecipes.INSTRUMENT_ASSEMBLING_TYPE.get(),
        asmInput,
        level
      );
    helper.assertTrue(
      rodRecipe.isPresent() &&
        rodRecipe
          .get()
          .value()
          .getResultItem(level.registryAccess())
          .is(ModItems.CORACONIC_RESONANCE_FUEL_ROD.get()),
      "Instrument Assembling must craft Coraconic Resonance Fuel Rod from 1 Lead + 2 Coraconic Metal + 1 DS Crystal + 4 Element"
    );

    // 2. 清空测试区 7×7×7 空间，放置主核并使用安装杆自动搭建 5×5×5 框架棱边与底面
    for (int x = 1; x <= 7; x++) {
      for (int y = 1; y <= 6; y++) {
        for (int z = 1; z <= 8; z++) {
          helper.setBlock(
            new BlockPos(x, y, z),
            net.minecraft.world.level.block.Blocks.AIR
          );
        }
      }
    }
    BlockPos ctrlPos = new BlockPos(4, 3, 2);
    helper.setBlock(
      ctrlPos,
      ModBlocks.RESONANCE_REACTOR_CONTROLLER.get()
        .defaultBlockState()
        .setValue(
          aestastel.coraconic.common.block.reactor.ResonanceReactorControllerBlock.FACING,
          Direction.NORTH
        )
    );
    var rodInstall = aestastel.coraconic.common.item.InstallationRodItem.installReactorCasings(
      level,
      helper.absolutePos(ctrlPos),
      Direction.NORTH,
      player
    );
    helper.assertTrue(
      rodInstall.placed() > 0 && rodInstall.blocked() == 0,
      "Installation Rod must place 5x5x5 reactor edges and floor cleanly, got placed=" +
        rodInstall.placed() +
        ", missing=" +
        rodInstall.missing() +
        ", blocked=" +
        rodInstall.blocked()
    );

    // 用屏蔽壳/玻璃封齐四壁、在背面中心设能量输出仓与流体输入仓，内腔放入棋盘 5 根燃料棒柱 + 金属慢化 + 顶面控制棒
    for (var slot : aestastel.coraconic.common.reactor.ResonanceReactorStructure.slotsFor(
      Direction.NORTH
    )) {
      BlockPos wp = ctrlPos.offset(slot.offset());
      if (slot.kind() == aestastel.coraconic.common.reactor.ResonanceReactorStructure.SlotKind.WALL_INTERIOR) {
        if (slot.dx() == 0 && slot.dy() == 0 && slot.dz() == 4) {
          helper.setBlock(wp, ModBlocks.MULTIBLOCK_ENERGY_OUTPUT_PORT.get());
        } else if (slot.dx() == -1 && slot.dy() == 0 && slot.dz() == 4) {
          helper.setBlock(wp, ModBlocks.MULTIBLOCK_FLUID_INPUT_PORT.get());
        } else if (slot.dy() != -2) {
          helper.setBlock(wp, ModBlocks.RESONANCE_REACTOR_GLASS.get());
        }
      }
    }

    for (int ix = -1; ix <= 1; ix++) {
      for (int iz = -1; iz <= 1; iz++) {
        boolean fuelCol = ((Math.abs(ix) + Math.abs(iz)) % 2 == 0);
        BlockPos topCap = aestastel.coraconic.common.reactor.ResonanceReactorStructure.interiorPos(
          ctrlPos,
          Direction.NORTH,
          ix,
          2,
          iz
        );
        if (fuelCol) {
          for (int dy = -1; dy <= 1; dy++) {
            helper.setBlock(
              aestastel.coraconic.common.reactor.ResonanceReactorStructure.interiorPos(
                ctrlPos,
                Direction.NORTH,
                ix,
                dy,
                iz
              ),
              ModBlocks.REACTOR_FUEL_ROD.get()
            );
          }
          helper.setBlock(topCap, ModBlocks.REACTOR_CONTROL_ROD.get());
        } else {
          for (int dy = -1; dy <= 1; dy++) {
            helper.setBlock(
              aestastel.coraconic.common.reactor.ResonanceReactorStructure.interiorPos(
                ctrlPos,
                Direction.NORTH,
                ix,
                dy,
                iz
              ),
              ModBlocks.AVIRACONIC_METAL_BLOCK.get()
            );
          }
          helper.setBlock(topCap, ModBlocks.RESONANCE_REACTOR_CASING.get());
        }
      }
    }

    var reactor =
      (aestastel.coraconic.common.blockentity.reactor.ResonanceReactorBlockEntity) helper.getBlockEntity(
        ctrlPos
      );
    reactor.revalidateStructure();
    helper.assertTrue(
      reactor.isStructureFormed() &&
        reactor.getSummary().fuelColumns() == 5 &&
        Math.abs(reactor.getSummary().moderatorPowerMultiplier() - 2.1D) < 0.01D,
      "5x5x5 Resonance Reactor must form with 5 fuel columns and 2.1x Aviraconic moderator"
    );

    // 在能量输出仓外接一个原始能量存储单元，向物品输入仓投放燃料棒，向流体输入仓注水并启动
    BlockPos energySinkPos = ctrlPos.south(5);
    helper.setBlock(energySinkPos, ModBlocks.ENERGY_STORAGE_UNIT_PRIMITIVE.get());
    var sinkBe =
      (aestastel.coraconic.common.blockentity.EnergyStorageUnitBlockEntity) helper.getBlockEntity(
        energySinkPos
      );

    BlockPos itemInPort = ctrlPos.offset(1, 0, 4);
    helper.setBlock(itemInPort, ModBlocks.MULTIBLOCK_ITEM_INPUT_PORT.get());
    reactor.revalidateStructure();

    var itemInCap = level.getCapability(
      Capabilities.ItemHandler.BLOCK,
      helper.absolutePos(itemInPort),
      Direction.SOUTH
    );
    var fluidInCap = level.getCapability(
      Capabilities.FluidHandler.BLOCK,
      helper.absolutePos(ctrlPos.offset(-1, 0, 4)),
      Direction.SOUTH
    );
    helper.assertTrue(
      itemInCap != null && fluidInCap != null,
      "Formed reactor must expose item input and fluid input capabilities on ports"
    );

    itemInCap.insertItem(
      0,
      new ItemStack(ModItems.CORACONIC_RESONANCE_FUEL_ROD.get(), 5),
      false
    );
    fluidInCap.fill(
      new net.neoforged.neoforge.fluids.FluidStack(
        net.minecraft.world.level.material.Fluids.WATER,
        16_000
      ),
      net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE
    );

    reactor.setRunning(true);
    for (int t = 0; t < 20; t++) {
      reactor.tick();
    }

    helper.assertTrue(
      reactor.getState() ==
        aestastel.coraconic.common.reactor.ResonanceReactorState.RUNNING &&
        reactor.getCurrentPowerPerTick() >= 60_000L &&
        sinkBe.getEnergyStoredLong() > 500_000L,
      "Running reactor must generate high power (>=60K FE/t) and transfer energy to adjacent unit, got power=" +
        reactor.getCurrentPowerPerTick() +
        ", sink=" +
        sinkBe.getEnergyStoredLong()
    );

    // 3. 拆除慢化并装满 9 根燃料柱、排空冷却液 -> 验证升温至 1800K 触发 Auto-SCRAM 安全停机且拒绝重启
    reactor.getCoolantTank().drain(64_000, net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE);
    for (int ix = -1; ix <= 1; ix++) {
      for (int iz = -1; iz <= 1; iz++) {
        BlockPos topCap = aestastel.coraconic.common.reactor.ResonanceReactorStructure.interiorPos(
          ctrlPos,
          Direction.NORTH,
          ix,
          2,
          iz
        );
        for (int dy = -1; dy <= 1; dy++) {
          helper.setBlock(
            aestastel.coraconic.common.reactor.ResonanceReactorStructure.interiorPos(
              ctrlPos,
              Direction.NORTH,
              ix,
              dy,
              iz
            ),
            ModBlocks.REACTOR_FUEL_ROD.get()
          );
        }
        helper.setBlock(topCap, ModBlocks.REACTOR_CONTROL_ROD.get());
      }
    }
    reactor.revalidateStructure();
    itemInCap.insertItem(
      0,
      new ItemStack(ModItems.CORACONIC_RESONANCE_FUEL_ROD.get(), 4),
      false
    );
    for (int t = 0; t < 500 && !reactor.isScrammed(); t++) {
      reactor.tick();
    }
    helper.assertTrue(
      reactor.isScrammed() &&
        !reactor.isRunning() &&
        reactor.getState() ==
          aestastel.coraconic.common.reactor.ResonanceReactorState.SCRAMMED &&
        reactor.isStructureFormed(),
      "Uncooled 9-column reactor must trigger Auto-SCRAM at >=1800K without destroying the structure"
    );
    reactor.setRunning(true);
    helper.assertTrue(
      !reactor.isRunning(),
      "Scrammed reactor above 800K must refuse manual restart until cooled down"
    );

    helper.succeed();
  }

  /**
   * 区块破坏器回填升级端到端验证：
   * 1. 主世界（非末地）安装回填升级后，在 [minBuildHeight, minBuildHeight + 4] 范围内挖掘可挖掘方块（如深板岩/矿石）或扫描到空气时均以平滑石（SMOOTH_STONE）回填；
   * 2. 超出世界底层+4（如 minBuildHeight + 5）即便是矿石也彻底抛弃矿石回填逻辑，直接挖成空气；
   * 3. 范围外层已有平滑石与基岩不会被重复挖掘；
   * 4. 在末地（Level.END）维度安装回填升级时不生效，底层范围内挖除后保持空气。
   */
  @GameTest(
    templateNamespace = TEMPLATE_NAMESPACE,
    template = TEMPLATE,
    timeoutTicks = 120
  )
  public static void chunkDestroyerBottomSmoothStoneBackfillAndEndExclusion(
    GameTestHelper helper
  ) {
    ServerLevel overworld = helper.getLevel();
    int owMinY = overworld.getMinBuildHeight();

    // 在主世界测试区块角落选定一处 3×1×3 主机基座（Y = minY + 12 避免干扰底层测量）并安装回填升级
    BlockPos masterRel = new BlockPos(4, 12, 4);
    BlockPos absMaster = helper.absolutePos(masterRel);
    helper.setBlock(
      masterRel,
      ModBlocks.CHUNK_DESTROYER.get()
        .defaultBlockState()
        .setValue(
          aestastel.coraconic.common.block.mining.ChunkDestroyerBlock.FACING,
          Direction.NORTH
        )
    );
    var destroyer =
      (aestastel.coraconic.common.blockentity.mining.ChunkDestroyerBlockEntity) helper.getBlockEntity(
        masterRel
      );
    destroyer.setChunkExtents(0, 0, 0, 0);
    destroyer.setVoidOutput(true);
    destroyer
      .getUpgradeHolder()
      .setCount(
        aestastel.coraconic.common.machine.upgrade.MachineUpgradeType.BACKFILL,
        1
      );
    destroyer
      .getInternalEnergyStorage()
      .setEnergyStored(10_000_000L);

    // 选一个在本区块内且不与主机结构重叠的 XZ 柱子
    int testX = absMaster.getX() + 3;
    int testZ = absMaster.getZ() + 3;
    // 确保选定点还在当前单区块范围内
    var bounds = destroyer.computeChunkBounds();
    if (testX > bounds.maxBlockX()) testX = bounds.minBlockX();
    if (testZ > bounds.maxBlockZ()) testZ = bounds.minBlockZ();

    // 清空当前测试单区块底层 [minY, minY + 7] 全截面杂物（避免超平坦泥土数量导致队列耗时），仅精确摆放测试目标方块
    for (int bx = bounds.minBlockX(); bx <= bounds.maxBlockX(); bx++) {
      for (int bz = bounds.minBlockZ(); bz <= bounds.maxBlockZ(); bz++) {
        for (int by = owMinY; by <= owMinY + 7; by++) {
          overworld.setBlock(
            new BlockPos(bx, by, bz),
            net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(),
            3
          );
        }
      }
    }

    // 在 [minY, minY + 4] 摆放普通石头、空气、已存在的平滑石、矿石；在 minY + 5 与 minY + 6 摆放深板岩铁矿与空气
    BlockPos pMin0 = new BlockPos(testX, owMinY, testZ); // 可挖石头 -> 应回填为平滑石
    BlockPos pAirInRange = new BlockPos(testX, owMinY + 1, testZ); // 区域内空气 -> 同样应回填为平滑石
    BlockPos pMin3 = new BlockPos(testX, owMinY + 3, testZ); // 矿石 -> 应回填为平滑石
    BlockPos pMin4 = new BlockPos(testX, owMinY + 4, testZ); // 边界上界(+4) -> 应回填为平滑石
    BlockPos pAbove5 = new BlockPos(testX, owMinY + 5, testZ); // 超过底层+4 -> 抛弃矿石回填，应挖成空气
    BlockPos pAirAbove5 = new BlockPos(testX, owMinY + 6, testZ); // 超过底层+4 的空气 -> 应保持空气
    BlockPos pExistingSmooth = new BlockPos(testX, owMinY + 2, testZ); // 已有平滑石 -> 应跳过

    overworld.setBlock(pMin0, net.minecraft.world.level.block.Blocks.DEEPSLATE.defaultBlockState(), 3);
    overworld.setBlock(pExistingSmooth, net.minecraft.world.level.block.Blocks.SMOOTH_STONE.defaultBlockState(), 3);
    overworld.setBlock(pMin3, net.minecraft.world.level.block.Blocks.DEEPSLATE_IRON_ORE.defaultBlockState(), 3);
    overworld.setBlock(pMin4, net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 3);
    overworld.setBlock(pAbove5, net.minecraft.world.level.block.Blocks.DEEPSLATE_IRON_ORE.defaultBlockState(), 3);

    // 令主世界区块破坏器从 Y = minY + 7 向下扫描，避免从 y=319 浪费大量扫描步数
    destroyer.setRunning(true);
    destroyer.tick();
    // 直接验证静态判定与实际挖掘结算（逐格从 minY+6 到 minY 执行）
    helper.assertTrue(
      aestastel.coraconic.common.blockentity.mining.ChunkDestroyerBlockEntity.appliesBottomBackfill(
        overworld,
        pMin0,
        true
      ) &&
        aestastel.coraconic.common.blockentity.mining.ChunkDestroyerBlockEntity.appliesBottomBackfill(
          overworld,
          pMin4,
          true
        ) &&
        !aestastel.coraconic.common.blockentity.mining.ChunkDestroyerBlockEntity.appliesBottomBackfill(
          overworld,
          pAbove5,
          true
        ),
      "ChunkDestroyer appliesBottomBackfill must cover [minBuildHeight, minBuildHeight + 4] only"
    );

    // 推进若干 tick 让区块破坏器完成整层 [minY, minY+7] 扫描并回填（含 16x16x5 = 1280 格空气与实体方块）
    destroyer.rescan();
    // 将扫描游标移近底层以提高单测运行速度
    try {
      var fScanY = aestastel.coraconic.common.blockentity.mining.ChunkDestroyerBlockEntity.class.getDeclaredField("scanY");
      fScanY.setAccessible(true);
      fScanY.setInt(destroyer, owMinY + 7);
    } catch (ReflectiveOperationException e) {
      throw new RuntimeException(e);
    }

    for (int t = 0; t < 64; t++) {
      destroyer.tick();
    }

    helper.assertTrue(
      overworld.getBlockState(pMin0).is(net.minecraft.world.level.block.Blocks.SMOOTH_STONE) &&
        overworld.getBlockState(pAirInRange).is(net.minecraft.world.level.block.Blocks.SMOOTH_STONE) &&
        overworld.getBlockState(pMin3).is(net.minecraft.world.level.block.Blocks.SMOOTH_STONE) &&
        overworld.getBlockState(pMin4).is(net.minecraft.world.level.block.Blocks.SMOOTH_STONE) &&
        overworld.getBlockState(pExistingSmooth).is(net.minecraft.world.level.block.Blocks.SMOOTH_STONE) &&
        overworld.getBlockState(pAbove5).isAir() &&
        overworld.getBlockState(pAirAbove5).isAir(),
      "ChunkDestroyer with BACKFILL must replace mined blocks AND scanned air in [minY, minY+4] with SMOOTH_STONE, leaving minY+5+ as AIR, got min0=" +
        overworld.getBlockState(pMin0) +
        ", airInRange=" +
        overworld.getBlockState(pAirInRange) +
        ", min4=" +
        overworld.getBlockState(pMin4) +
        ", above5=" +
        overworld.getBlockState(pAbove5)
    );

    // 再次 tick 确保已回填的 SMOOTH_STONE 不会被重新挖掘循环吞掉或破坏
    for (int t = 0; t < 10; t++) {
      destroyer.tick();
    }
    helper.assertTrue(
      overworld.getBlockState(pMin3).is(net.minecraft.world.level.block.Blocks.SMOOTH_STONE),
      "Already-backfilled SMOOTH_STONE inside [minY, minY+4] must remain untouched"
    );

    // 2. 验证末地维度不适用底层回填（保留为空气）
    ServerLevel endLevel = overworld
      .getServer()
      .getLevel(net.minecraft.world.level.Level.END);
    if (endLevel != null) {
      int endMinY = endLevel.getMinBuildHeight();
      BlockPos endTarget = new BlockPos(16, endMinY + 2, 16);
      BlockPos endMaster = new BlockPos(16, endMinY + 12, 16);
      endLevel.setBlock(
        endMaster,
        ModBlocks.CHUNK_DESTROYER.get()
          .defaultBlockState()
          .setValue(
            aestastel.coraconic.common.block.mining.ChunkDestroyerBlock.FACING,
            Direction.NORTH
          ),
        3
      );
      var endDestroyer =
        (aestastel.coraconic.common.blockentity.mining.ChunkDestroyerBlockEntity) endLevel.getBlockEntity(
          endMaster
        );
      endDestroyer.setChunkExtents(0, 0, 0, 0);
      endDestroyer.setVoidOutput(true);
      var endBounds = endDestroyer.computeChunkBounds();
      for (int bx = endBounds.minBlockX(); bx <= endBounds.maxBlockX(); bx++) {
        for (int bz = endBounds.minBlockZ(); bz <= endBounds.maxBlockZ(); bz++) {
          for (int by = endMinY; by <= endMinY + 5; by++) {
            endLevel.setBlock(
              new BlockPos(bx, by, bz),
              net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(),
              3
            );
          }
        }
      }
      endLevel.setBlock(
        endTarget,
        net.minecraft.world.level.block.Blocks.END_STONE.defaultBlockState(),
        3
      );
      endDestroyer
        .getUpgradeHolder()
        .setCount(
          aestastel.coraconic.common.machine.upgrade.MachineUpgradeType.BACKFILL,
          1
        );
      endDestroyer.getInternalEnergyStorage().setEnergyStored(1_000_000L);
      endDestroyer.setRunning(true);
      endDestroyer.rescan();
      try {
        var fScanY = aestastel.coraconic.common.blockentity.mining.ChunkDestroyerBlockEntity.class.getDeclaredField("scanY");
        fScanY.setAccessible(true);
        fScanY.setInt(endDestroyer, endMinY + 4);
      } catch (ReflectiveOperationException e) {
        throw new RuntimeException(e);
      }
      for (int t = 0; t < 20; t++) {
        endDestroyer.tick();
      }
      helper.assertTrue(
        !aestastel.coraconic.common.blockentity.mining.ChunkDestroyerBlockEntity.appliesBottomBackfill(
          endLevel,
          endTarget,
          true
        ) &&
          endLevel.getBlockState(endTarget).isAir(),
        "ChunkDestroyer BACKFILL must NOT apply in The End (should mine to AIR), got " +
          endLevel.getBlockState(endTarget)
      );
    }

    helper.succeed();
  }

  /**
   * 通用流体输出仓实现与配方验证：
   * 1. 注册属性为 FLUID + OUTPUT；
   * 2. 未绑定或主控未成型时 FluidHandler 能力返回 null；
   * 3. 绑定已成型主控后精确转发 getPortFluidOutput()（与 getPortFluidInput 隔离）；
   * 4. 无序合成配方及流体输入/输出仓双向互转配方均已生成。
   */
  @GameTest(
    templateNamespace = TEMPLATE_NAMESPACE,
    template = TEMPLATE,
    timeoutTicks = 40
  )
  public static void multiblockFluidOutputPortForwardingAndRecipes(
    GameTestHelper helper
  ) {
    ServerLevel level = helper.getLevel();
    var fluidOutBlock =
      (aestastel.coraconic.common.block.multiblock.MultiblockPortBlock) ModBlocks.MULTIBLOCK_FLUID_OUTPUT_PORT.get();
    helper.assertTrue(
      fluidOutBlock.getPortType() ==
        aestastel.coraconic.common.multiblock.MultiblockPortType.FLUID_OUTPUT &&
        fluidOutBlock.getPortType().isFluid() &&
        fluidOutBlock.getPortType().isOutput() &&
        !fluidOutBlock.getPortType().isInput(),
      "MULTIBLOCK_FLUID_OUTPUT_PORT must use FLUID_OUTPUT type"
    );

    BlockPos relPort = new BlockPos(3, 2, 3);
    BlockPos absPort = helper.absolutePos(relPort);
    helper.setBlock(relPort, fluidOutBlock);
    helper.assertTrue(
      level.getCapability(
        Capabilities.FluidHandler.BLOCK,
        absPort,
        Direction.NORTH
      ) ==
      null,
      "Unbound MULTIBLOCK_FLUID_OUTPUT_PORT must expose null FluidHandler"
    );

    var fluidOutTank =
      new net.neoforged.neoforge.fluids.capability.templates.FluidTank(8_000);
    fluidOutTank.fill(
      new net.neoforged.neoforge.fluids.FluidStack(
        net.minecraft.world.level.material.Fluids.WATER,
        3_000
      ),
      net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE
    );
    var fluidInTank =
      new net.neoforged.neoforge.fluids.capability.templates.FluidTank(8_000);
    final boolean[] formed = { false };
    aestastel.coraconic.common.multiblock.MultiblockPortHost host =
      new aestastel.coraconic.common.multiblock.MultiblockPortHost() {
        @Override
        public boolean isStructureFormed() {
          return formed[0];
        }

        @Override
        public void markStructureDirty() {}

        @Override
        public net.neoforged.neoforge.fluids.capability.IFluidHandler getPortFluidInput() {
          return fluidInTank;
        }

        @Override
        public net.neoforged.neoforge.fluids.capability.IFluidHandler getPortFluidOutput() {
          return fluidOutTank;
        }
      };

    var proxyPort =
      new aestastel.coraconic.common.blockentity.multiblock.MultiblockPortBlockEntity(
        aestastel.coraconic.common.blockentity.ModBlockEntityType.MULTIBLOCK_PORT_ENTITY.get(),
        absPort,
        fluidOutBlock.defaultBlockState()
      ) {
        @Override
        public aestastel.coraconic.common.multiblock.MultiblockPortHost getMasterHost() {
          return host.isStructureFormed() ? host : null;
        }
      };
    level.setBlockEntity(proxyPort);
    level.invalidateCapabilities(absPort);

    helper.assertTrue(
      level.getCapability(
        Capabilities.FluidHandler.BLOCK,
        absPort,
        Direction.NORTH
      ) ==
      null,
      "MULTIBLOCK_FLUID_OUTPUT_PORT must return null when host is unformed"
    );

    formed[0] = true;
    level.invalidateCapabilities(absPort);
    var exposed = level.getCapability(
      Capabilities.FluidHandler.BLOCK,
      absPort,
      Direction.NORTH
    );
    helper.assertTrue(
      exposed == fluidOutTank && exposed.getFluidInTank(0).getAmount() == 3_000,
      "Formed MULTIBLOCK_FLUID_OUTPUT_PORT must forward host.getPortFluidOutput()"
    );
    var drained = exposed.drain(
      1_500,
      net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE
    );
    helper.assertTrue(
      drained.getAmount() == 1_500 &&
        fluidOutTank.getFluidAmount() == 1_500 &&
        fluidInTank.getFluidAmount() == 0,
      "Draining from MULTIBLOCK_FLUID_OUTPUT_PORT must drain getPortFluidOutput() only"
    );

    var rm = level.getRecipeManager();
    var craftOut = rm.getRecipeFor(
      net.minecraft.world.item.crafting.RecipeType.CRAFTING,
      net.minecraft.world.item.crafting.CraftingInput.of(
        2,
        2,
        java.util.List.of(
          new ItemStack(ModBlocks.MULTIBLOCK_BLANK_PORT.get()),
          new ItemStack(net.minecraft.world.item.Items.BUCKET),
          new ItemStack(net.minecraft.world.level.block.Blocks.DISPENSER),
          ItemStack.EMPTY
        )
      ),
      level
    );
    var swapOut = rm.getRecipeFor(
      net.minecraft.world.item.crafting.RecipeType.CRAFTING,
      net.minecraft.world.item.crafting.CraftingInput.of(
        1,
        1,
        java.util.List.of(
          new ItemStack(ModBlocks.MULTIBLOCK_FLUID_INPUT_PORT.get())
        )
      ),
      level
    );
    var swapIn = rm.getRecipeFor(
      net.minecraft.world.item.crafting.RecipeType.CRAFTING,
      net.minecraft.world.item.crafting.CraftingInput.of(
        1,
        1,
        java.util.List.of(
          new ItemStack(ModBlocks.MULTIBLOCK_FLUID_OUTPUT_PORT.get())
        )
      ),
      level
    );
    helper.assertTrue(
      craftOut.isPresent() &&
        craftOut
          .get()
          .value()
          .getResultItem(level.registryAccess())
          .is(ModBlocks.MULTIBLOCK_FLUID_OUTPUT_PORT.get().asItem()) &&
        swapOut.isPresent() &&
        swapOut
          .get()
          .value()
          .getResultItem(level.registryAccess())
          .is(ModBlocks.MULTIBLOCK_FLUID_OUTPUT_PORT.get().asItem()) &&
        swapIn.isPresent() &&
        swapIn
          .get()
          .value()
          .getResultItem(level.registryAccess())
          .is(ModBlocks.MULTIBLOCK_FLUID_INPUT_PORT.get().asItem()),
      "Fluid output port crafting and bidirectional fluid_input<->fluid_output conversion must exist"
    );

    helper.succeed();
  }

  /**
   * 腾龙与烬龙共振燃料棒端到端验证：
   * 1. 验证两款燃料棒及乏燃料棒基础数值、耐火属性与对应乏燃料映射；
   * 2. 在 5×5×5 共振反应堆中先后装填腾龙（35,000 FE/t）与烬龙（80,000 FE/t）燃料棒验证发电与精确产出对应的乏燃料棒；
   * 3. 验证精密装配机配方与粉碎回收（腾龙粉/烬龙粉）配方全部正确生成。
   */
  @GameTest(
    templateNamespace = TEMPLATE_NAMESPACE,
    template = TEMPLATE,
    timeoutTicks = 120
  )
  public static void aviraconicAndEmberaconicFuelRodsPowerDepletionAndRecipes(
    GameTestHelper helper
  ) {
    ServerLevel level = helper.getLevel();
    var aviRod = ModItems.AVIRACONIC_RESONANCE_FUEL_ROD.get();
    var embRod = ModItems.EMBERACONIC_RESONANCE_FUEL_ROD.get();
    helper.assertTrue(
      aviRod.getBasePowerPerTick() == 35_000L &&
        aviRod.getBurnTicks() == 36_000 &&
        aviRod.getDepletedRodItem() ==
          ModItems.DEPLETED_AVIRACONIC_FUEL_ROD.get() &&
        embRod.getBasePowerPerTick() == 80_000L &&
        embRod.getBurnTicks() == 48_000 &&
        embRod.getDepletedRodItem() ==
          ModItems.DEPLETED_EMBERACONIC_FUEL_ROD.get() &&
        new ItemStack(embRod).has(net.minecraft.core.component.DataComponents.FIRE_RESISTANT),
      "Aviraconic & Emberaconic fuel rods must expose planned specs, depleted mapping, and fire-resistance for Emberaconic"
    );

    // 验证装配机配方与乏燃料粉碎配方
    var rm = level.getRecipeManager();
    var aviAssemble = rm.getRecipeFor(
      aestastel.coraconic.common.recipe.ModRecipes.INSTRUMENT_ASSEMBLING_TYPE.get(),
      new aestastel.coraconic.common.recipe.InstrumentAssemblingRecipeInput(
        java.util.List.of(
          new ItemStack(ModItems.STEEL_INGOT.get(), 1),
          new ItemStack(ModItems.AVIRACONIC_METAL_INGOT.get(), 2),
          new ItemStack(ModItems.AVIRACONIC_DIAMOND_STRUCTURED_CRYSTAL.get(), 1),
          new ItemStack(ModItems.AVIRACONIC_ELEMENT.get(), 4),
          new ItemStack(ModItems.PLUME_OF_DUSK.get(), 1)
        )
      ),
      level
    );
    var embAssemble = rm.getRecipeFor(
      aestastel.coraconic.common.recipe.ModRecipes.INSTRUMENT_ASSEMBLING_TYPE.get(),
      new aestastel.coraconic.common.recipe.InstrumentAssemblingRecipeInput(
        java.util.List.of(
          new ItemStack(ModItems.STEEL_INGOT.get(), 1),
          new ItemStack(ModItems.EMBERACONIC_METAL_INGOT.get(), 2),
          new ItemStack(ModItems.EMBERACONIC_DIAMOND_STRUCTURED_CRYSTAL.get(), 1),
          new ItemStack(ModItems.EMBERACONIC_ELEMENT.get(), 4),
          new ItemStack(ModItems.DRAGON_BREATH_CRYSTAL.get(), 1)
        )
      ),
      level
    );
    var corCrush = rm.getRecipeFor(
      aestastel.coraconic.common.recipe.ModRecipes.CRUSHING_TYPE.get(),
      new net.minecraft.world.item.crafting.SingleRecipeInput(
        new ItemStack(ModItems.DEPLETED_CORACONIC_FUEL_ROD.get())
      ),
      level
    );
    var aviCrush = rm.getRecipeFor(
      aestastel.coraconic.common.recipe.ModRecipes.CRUSHING_TYPE.get(),
      new net.minecraft.world.item.crafting.SingleRecipeInput(
        new ItemStack(ModItems.DEPLETED_AVIRACONIC_FUEL_ROD.get())
      ),
      level
    );
    var embCrush = rm.getRecipeFor(
      aestastel.coraconic.common.recipe.ModRecipes.CRUSHING_TYPE.get(),
      new net.minecraft.world.item.crafting.SingleRecipeInput(
        new ItemStack(ModItems.DEPLETED_EMBERACONIC_FUEL_ROD.get())
      ),
      level
    );
    helper.assertTrue(
      aviAssemble.isPresent() &&
        aviAssemble.get().value().result().is(aviRod) &&
        embAssemble.isPresent() &&
        embAssemble.get().value().result().is(embRod) &&
        corCrush.isPresent() &&
        ItemStack.isSameItemSameComponents(
          corCrush.get().value().getResultItem(level.registryAccess()),
          new ItemStack(net.minecraft.world.item.Items.REDSTONE, 8)
        ) &&
        corCrush.get().value().getResultItem(level.registryAccess()).getCount() == 8 &&
        aviCrush.isPresent() &&
        aviCrush
          .get()
          .value()
          .getResultItem(level.registryAccess())
          .is(ModItems.DRAGON_BREATH_CRYSTAL.get()) &&
        aviCrush.get().value().getResultItem(level.registryAccess()).getCount() == 8 &&
        embCrush.isPresent() &&
        embCrush
          .get()
          .value()
          .getResultItem(level.registryAccess())
          .is(ModItems.PLUME_OF_DUSK.get()) &&
        embCrush.get().value().getResultItem(level.registryAccess()).getCount() == 8,
      "Instrument Assembling and Crushing recipes for Coraconic/Aviraconic/Emberaconic fuel rods must exist"
    );

    // 搭建最小 1 燃料棒柱 5×5×5 共振反应堆，验证腾龙/烬龙实际发电与各自对应乏燃料产出
    BlockPos ctrlPos = helper.absolutePos(new BlockPos(4, 3, 2));
    level.setBlock(
      ctrlPos,
      ModBlocks.RESONANCE_REACTOR_CONTROLLER.get()
        .defaultBlockState()
        .setValue(
          aestastel.coraconic.common.block.reactor.ResonanceReactorControllerBlock.FACING,
          Direction.NORTH
        ),
      3
    );
    for (var slot : aestastel.coraconic.common.reactor.ResonanceReactorStructure.slotsFor(
      Direction.NORTH
    )) {
      BlockPos wp = ctrlPos.offset(slot.offset());
      if (slot.kind() == aestastel.coraconic.common.reactor.ResonanceReactorStructure.SlotKind.EDGE_CASING) {
        level.setBlock(wp, ModBlocks.RESONANCE_REACTOR_CASING.get().defaultBlockState(), 3);
      } else if (slot.kind() == aestastel.coraconic.common.reactor.ResonanceReactorStructure.SlotKind.WALL_INTERIOR) {
        if (slot.dx() == 0 && slot.dy() == 0 && slot.dz() == 4) {
          level.setBlock(wp, ModBlocks.MULTIBLOCK_ENERGY_OUTPUT_PORT.get().defaultBlockState(), 3);
        } else {
          level.setBlock(wp, ModBlocks.RESONANCE_REACTOR_CASING.get().defaultBlockState(), 3);
        }
      }
    }
    for (int ix = -1; ix <= 1; ix++) {
      for (int iz = -1; iz <= 1; iz++) {
        BlockPos topCap = aestastel.coraconic.common.reactor.ResonanceReactorStructure.interiorPos(
          ctrlPos,
          Direction.NORTH,
          ix,
          2,
          iz
        );
        if (ix == 0 && iz == 0) {
          for (int dy = -1; dy <= 1; dy++) {
            level.setBlock(
              aestastel.coraconic.common.reactor.ResonanceReactorStructure.interiorPos(
                ctrlPos,
                Direction.NORTH,
                0,
                dy,
                0
              ),
              ModBlocks.REACTOR_FUEL_ROD.get().defaultBlockState(),
              3
            );
          }
          level.setBlock(topCap, ModBlocks.REACTOR_CONTROL_ROD.get().defaultBlockState(), 3);
        } else {
          for (int dy = -1; dy <= 1; dy++) {
            level.setBlock(
              aestastel.coraconic.common.reactor.ResonanceReactorStructure.interiorPos(
                ctrlPos,
                Direction.NORTH,
                ix,
                dy,
                iz
              ),
              net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(),
              3
            );
          }
          level.setBlock(topCap, ModBlocks.RESONANCE_REACTOR_CASING.get().defaultBlockState(), 3);
        }
      }
    }

    var reactor =
      (aestastel.coraconic.common.blockentity.reactor.ResonanceReactorBlockEntity) level.getBlockEntity(
        ctrlPos
      );
    reactor.revalidateStructure();
    reactor.setRunning(true);
    helper.assertTrue(
      reactor.isStructureFormed(),
      "1-column test reactor must form, failure=" + reactor.getFailureReasonKey()
    );

    // 1) 装填 1 根腾龙燃料棒并推进 1 tick 验证发电功率（> 20,000 FE/t），随后令其燃尽验证产出乏腾龙燃料棒
    reactor.setItem(0, new ItemStack(aviRod, 1));
    reactor.tick();
    long aviOutput = reactor.getCurrentPowerPerTick();
    helper.assertTrue(
      aviOutput > 20_000L && reactor.getEnergyStorage().getEnergyStoredLong() > 20_000L,
      "Aviraconic fuel rod must power reactor (>20k FE/t), got " + aviOutput
    );
    try {
      var fRem = aestastel.coraconic.common.blockentity.reactor.ResonanceReactorBlockEntity.class.getDeclaredField("columnRemainingTicks");
      fRem.setAccessible(true);
      ((double[]) fRem.get(reactor))[0] = 0.5D;
    } catch (ReflectiveOperationException e) {
      throw new RuntimeException(e);
    }
    reactor.tick();
    helper.assertTrue(
      reactor.getItem(9).is(ModItems.DEPLETED_AVIRACONIC_FUEL_ROD.get()),
      "Exhausting Aviraconic fuel rod must output DEPLETED_AVIRACONIC_FUEL_ROD, got " +
        reactor.getItem(9)
    );

    // 2) 装填 1 根烬龙燃料棒验证显著更高发电功率，随后令其燃尽验证产出乏烬龙燃料棒
    reactor.setItem(0, new ItemStack(embRod, 1));
    reactor.tick();
    long embOutput = reactor.getCurrentPowerPerTick();
    helper.assertTrue(
      embOutput > aviOutput * 2L,
      "Emberaconic fuel rod output (" +
        embOutput +
        ") must exceed 2x Aviraconic output (" +
        aviOutput +
        ")"
    );
    try {
      var fRem = aestastel.coraconic.common.blockentity.reactor.ResonanceReactorBlockEntity.class.getDeclaredField("columnRemainingTicks");
      fRem.setAccessible(true);
      ((double[]) fRem.get(reactor))[0] = 0.5D;
    } catch (ReflectiveOperationException e) {
      throw new RuntimeException(e);
    }
    reactor.tick();
    helper.assertTrue(
      reactor.getItem(10).is(ModItems.DEPLETED_EMBERACONIC_FUEL_ROD.get()),
      "Exhausting Emberaconic fuel rod must output DEPLETED_EMBERACONIC_FUEL_ROD, got " +
        reactor.getItem(10)
    );

    helper.succeed();
  }

  /**
   * 高级共振热核反应堆端到端验证：
   * 1. 验证非对称动态内腔（5×6×7 内腔 = 7×8×9 外框）且主核偏心摆放时成功探测成型；
   * 2. 验证按高度（6/3 = 2.0x）与内腔体积缩放发电出力，且高容缓存（2 GFE）与 512B 冷却罐正常生效；
   * 3. 验证最大边界 13×13×13 内腔（15×15×15 外框）合法成型且超出/不足边界（如 4×5×5）被精确拦截；
   * 4. 验证安装杆一键补齐最小高级外框与精密装配机主核配方。
   */
  @GameTest(
    templateNamespace = TEMPLATE_NAMESPACE,
    template = TEMPLATE,
    timeoutTicks = 120
  )
  public static void advancedResonanceReactorDynamicCavityScalingAndBounds(
    GameTestHelper helper
  ) {
    ServerLevel level = helper.getLevel();
    Player player = helper.makeMockPlayer(net.minecraft.world.level.GameType.CREATIVE);
    BlockPos baseOrigin = helper.absolutePos(new BlockPos(2, 24, 2));

    // 清空 17×17×17 工作区确保无任何残留方块干扰
    for (int x = -1; x <= 15; x++) {
      for (int y = -1; y <= 15; y++) {
        for (int z = -1; z <= 15; z++) {
          level.setBlock(
            baseOrigin.offset(x, y, z),
            net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(),
            3
          );
        }
      }
    }

    // 1. 对高级主核使用安装杆时：不自动放置任何方块，而是开启全息并展示基本接口与搭建需求
    BlockPos rodCtrlPos = baseOrigin.offset(3, 3, 0);
    level.setBlock(
      rodCtrlPos,
      ModBlocks.ADVANCED_RESONANCE_REACTOR_CONTROLLER.get()
        .defaultBlockState()
        .setValue(
          aestastel.coraconic.common.block.reactor.ResonanceReactorControllerBlock.FACING,
          Direction.NORTH
        ),
      3
    );
    var rodUseResult = ModItems.INSTALLATION_ROD.get().onItemUseFirst(
      new ItemStack(ModItems.INSTALLATION_ROD.get()),
      new net.minecraft.world.item.context.UseOnContext(
        level,
        player,
        net.minecraft.world.InteractionHand.MAIN_HAND,
        new ItemStack(ModItems.INSTALLATION_ROD.get()),
        new net.minecraft.world.phys.BlockHitResult(
          net.minecraft.world.phys.Vec3.atCenterOf(rodCtrlPos),
          Direction.NORTH,
          rodCtrlPos,
          false
        )
      )
    );
    var rodRes = aestastel.coraconic.common.item.InstallationRodItem.installReactorCasings(
      level,
      rodCtrlPos,
      Direction.NORTH,
      aestastel.coraconic.common.reactor.ResonanceReactorTier.ADVANCED,
      player
    );
    var rodReactor =
      (aestastel.coraconic.common.blockentity.reactor.ResonanceReactorBlockEntity) level.getBlockEntity(
        rodCtrlPos
      );
    helper.assertTrue(
      rodUseResult == net.minecraft.world.InteractionResult.CONSUME &&
        rodRes.placed() == 0 &&
        level.getBlockState(baseOrigin.offset(0, 0, 0)).isAir() &&
        rodReactor.isHologramEnabled(),
      "InstallationRod on advanced reactor controller must NOT auto-place blocks, only show requirements & enable hologram"
    );

    // 清空并搭建 5×6×7 非对称内腔（外框 7×8×9：x=0..6, y=0..7, z=0..8），主核偏心置于前墙 (dx=1, dy=4, dz=0)
    for (int x = 0; x <= 6; x++) {
      for (int y = 0; y <= 7; y++) {
        for (int z = 0; z <= 8; z++) {
          level.setBlock(
            baseOrigin.offset(x, y, z),
            net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(),
            3
          );
        }
      }
    }
    BlockPos asymCtrl = baseOrigin.offset(1, 4, 0);
    aestastel.coraconic.common.reactor.ResonanceReactorStructure.ReactorBounds asymBounds =
      new aestastel.coraconic.common.reactor.ResonanceReactorStructure.ReactorBounds(
        -1,
        5,
        -4,
        3,
        0,
        8
      );
    for (var slot : aestastel.coraconic.common.reactor.ResonanceReactorStructure.slotsFor(
      Direction.NORTH,
      asymBounds
    )) {
      BlockPos wp = asymCtrl.offset(slot.offset());
      switch (slot.kind()) {
        case CONTROLLER -> level.setBlock(
          wp,
          ModBlocks.ADVANCED_RESONANCE_REACTOR_CONTROLLER.get()
            .defaultBlockState()
            .setValue(
              aestastel.coraconic.common.block.reactor.ResonanceReactorControllerBlock.FACING,
              Direction.NORTH
            ),
          3
        );
        case EDGE_CASING -> level.setBlock(
          wp,
          ModBlocks.RESONANCE_REACTOR_CASING.get().defaultBlockState(),
          3
        );
        case WALL_INTERIOR -> {
          if (slot.dx() == 4 && slot.dy() == -3 && slot.dz() == 8) {
            level.setBlock(
              wp,
              ModBlocks.MULTIBLOCK_ENERGY_OUTPUT_PORT.get().defaultBlockState(),
              3
            );
          } else {
            level.setBlock(
              wp,
              ModBlocks.RESONANCE_REACTOR_GLASS.get().defaultBlockState(),
              3
            );
          }
        }
        case TOP_CAP -> level.setBlock(
          wp,
          ModBlocks.RESONANCE_REACTOR_CASING.get().defaultBlockState(),
          3
        );
        default -> {}
      }
    }
    // 在非对称内腔 (x=3, z=4) 放 1 根 6 格高燃料棒柱与顶盖控制棒
    for (int y = 1; y <= 6; y++) {
      level.setBlock(
        baseOrigin.offset(3, y, 4),
        ModBlocks.REACTOR_FUEL_ROD.get().defaultBlockState(),
        3
      );
    }
    level.setBlock(
      baseOrigin.offset(3, 7, 4),
      ModBlocks.REACTOR_CONTROL_ROD.get().defaultBlockState(),
      3
    );

    var asymReactor =
      (aestastel.coraconic.common.blockentity.reactor.ResonanceReactorBlockEntity) level.getBlockEntity(
        asymCtrl
      );
    asymReactor.revalidateStructure();
    helper.assertTrue(
      asymReactor.isStructureFormed() &&
        asymReactor.getSummary().innerW() == 5 &&
        asymReactor.getSummary().innerH() == 6 &&
        asymReactor.getSummary().innerD() == 7 &&
        asymReactor.getEnergyStorage().getCapacityLong() == 2_000_000_000L &&
        asymReactor.getCoolantTank().getCapacity() == 512_000,
      "Asymmetric 5x6x7 cavity with off-center controller must form cleanly, failure=" +
        asymReactor.getFailureReasonKey()
    );

    // 运行 1 tick：核龙基础 12,000 * heightScale(6/3=2.0) * volBonus(>1.0) * efficiency(0.65) > 15,000 FE/t
    asymReactor.setItem(0, new ItemStack(ModItems.CORACONIC_RESONANCE_FUEL_ROD.get(), 1));
    asymReactor.setRunning(true);
    asymReactor.tick();
    helper.assertTrue(
      asymReactor.getCurrentPowerPerTick() > 15_500L &&
        level
          .getBlockState(baseOrigin.offset(3, 6, 4))
          .getValue(aestastel.coraconic.common.block.reactor.ReactorFuelRodBlock.LIT),
      "6-tall fuel rod column must scale power by height*volume and light rods dynamically, got " +
        asymReactor.getCurrentPowerPerTick()
    );

    // 2. 在主核内侧探测平面（z=1, y=4）第 4 格处挡住壳体，使探测内腔窄至 4 格 -> 必须因内腔不足 5 拒绝成型
    level.setBlock(
      baseOrigin.offset(5, 4, 1),
      ModBlocks.RESONANCE_REACTOR_CASING.get().defaultBlockState(),
      3
    );
    var tooSmallRes = aestastel.coraconic.common.reactor.ResonanceReactorValidator.validate(
      level,
      asymCtrl,
      Direction.NORTH,
      aestastel.coraconic.common.reactor.ResonanceReactorTier.ADVANCED
    );
    helper.assertTrue(
      !tooSmallRes.structureFormed() &&
        "gui.coraconic.resonance_reactor.error.invalid_advanced_bounds".equals(
          tooSmallRes.failureReasonKey()
        ),
      "Cavity smaller than 5 in any axis must be rejected, got " +
        tooSmallRes.failureReasonKey()
    );

    // 3. 验证最大边界 13×13×13 内腔（15×15×15 外框：0..14）合法探测与成型
    for (int x = 0; x <= 14; x++) {
      for (int y = 0; y <= 14; y++) {
        for (int z = 0; z <= 14; z++) {
          boolean onX = (x == 0 || x == 14);
          boolean onY = (y == 0 || y == 14);
          boolean onZ = (z == 0 || z == 14);
          int bCount = (onX ? 1 : 0) + (onY ? 1 : 0) + (onZ ? 1 : 0);
          if (bCount >= 2) {
            level.setBlock(
              baseOrigin.offset(x, y, z),
              ModBlocks.RESONANCE_REACTOR_CASING.get().defaultBlockState(),
              3
            );
          } else if (bCount == 1) {
            level.setBlock(
              baseOrigin.offset(x, y, z),
              ModBlocks.RESONANCE_REACTOR_CASING.get().defaultBlockState(),
              3
            );
          } else {
            level.setBlock(
              baseOrigin.offset(x, y, z),
              net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(),
              3
            );
          }
        }
      }
    }
    BlockPos maxCtrl = baseOrigin.offset(7, 7, 0);
    level.setBlock(
      maxCtrl,
      ModBlocks.ADVANCED_RESONANCE_REACTOR_CONTROLLER.get()
        .defaultBlockState()
        .setValue(
          aestastel.coraconic.common.block.reactor.ResonanceReactorControllerBlock.FACING,
          Direction.NORTH
        ),
      3
    );
    level.setBlock(
      baseOrigin.offset(7, 7, 14),
      ModBlocks.MULTIBLOCK_ENERGY_OUTPUT_PORT.get().defaultBlockState(),
      3
    );
    for (int y = 1; y <= 13; y++) {
      level.setBlock(
        baseOrigin.offset(7, y, 7),
        ModBlocks.REACTOR_FUEL_ROD.get().defaultBlockState(),
        3
      );
    }
    level.setBlock(
      baseOrigin.offset(7, 14, 7),
      ModBlocks.REACTOR_CONTROL_ROD.get().defaultBlockState(),
      3
    );
    var maxReactor =
      (aestastel.coraconic.common.blockentity.reactor.ResonanceReactorBlockEntity) level.getBlockEntity(
        maxCtrl
      );
    maxReactor.revalidateStructure();
    helper.assertTrue(
      maxReactor.isStructureFormed() &&
        maxReactor.getSummary().innerW() == 13 &&
        maxReactor.getSummary().innerH() == 13 &&
        maxReactor.getSummary().innerD() == 13,
      "Max 13x13x13 cavity (15x15x15 outer) must form cleanly, failure=" +
        maxReactor.getFailureReasonKey()
    );

    // 验证高级主核装配机配方
    var ctrlRecipe = level
      .getRecipeManager()
      .byKey(
        net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
          aestastel.coraconic.CoraconicTech.MODID,
          "instrument_assembling/advanced_resonance_reactor_controller"
        )
      );
    helper.assertTrue(
      ctrlRecipe.isPresent(),
      "Instrument Assembling recipe for advanced_resonance_reactor_controller must exist"
    );

    helper.succeed();
  }

  @GameTest(template = TEMPLATE, timeoutTicks = 120)
  public static void machineInstallerKitsUpgradeInPlacePreservingAllData(
    GameTestHelper helper
  ) {
    ServerLevel level = helper.getLevel();
    var rm = level.getRecipeManager();

    // 1. 校验三种器械安装套件的器械组装机配方（含木板占位）
    for (String recipeId : java.util.List.of(
      "instrument_assembling/enhanced_machine_installer_kit",
      "instrument_assembling/ascendant_machine_installer_kit",
      "instrument_assembling/superior_machine_installer_kit"
    )) {
      helper.assertTrue(
        rm
          .byKey(
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
              aestastel.coraconic.CoraconicTech.MODID,
              recipeId
            )
          )
          .isPresent(),
        "Missing installer kit recipe: " + recipeId
      );
    }

    // 2. 放置初始合金炉（朝向 EAST），写入能量、输入/输出/放电槽物品、升级插件与面配置
    BlockPos alloyPos = helper.absolutePos(new BlockPos(3, 2, 3));
    level.setBlock(
      alloyPos,
      ModBlocks.ALLOYING_MACHINE_PRIMITIVE.get()
        .defaultBlockState()
        .setValue(
          net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING,
          Direction.EAST
        ),
      3
    );
    var primBe =
      (aestastel.coraconic.common.blockentity.AlloyingMachineEnhancedBlockEntity) level.getBlockEntity(
        alloyPos
      );
    helper.assertTrue(primBe != null, "Primitive Alloying BE must exist");
    primBe.setItem(0, new ItemStack(Items.IRON_INGOT, 4));
    primBe.setItem(3, new ItemStack(ModItems.STEEL_INGOT.get(), 2));
    ItemStack battery = new ItemStack(
      ModBlocks.ENERGY_STORAGE_UNIT_PRIMITIVE.asItem(),
      1
    );
    primBe.setItem(4, battery.copy());
    primBe
      .getUpgradeHolder()
      .setCount(
        aestastel.coraconic.common.machine.upgrade.MachineUpgradeType.SPEED,
        2
      );
    primBe.setRelativeFaceMode(
      aestastel.coraconic.common.energy.EnergyRelativeFace.LEFT,
      aestastel.coraconic.common.energy.EnergyFaceMode.BLOCKED
    );
    // 直接注入能量
    var primEnergy = level.getCapability(
      net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage.BLOCK,
      alloyPos,
      Direction.UP
    );
    helper.assertTrue(primEnergy != null, "Primitive Alloying energy cap must exist");
    long expectedEnergy = primEnergy.receiveEnergy(12_345, false);
    helper.assertTrue(expectedEnergy > 0L, "Primitive Alloying must accept energy");

    Player player = helper.makeMockPlayer(
      net.minecraft.world.level.GameType.SURVIVAL
    );
    player.setShiftKeyDown(true);

    // 3. 阶层不匹配拦截：跃升套件不能升级初始机器，且不消耗套件
    ItemStack ascKit = new ItemStack(
      ModItems.ASCENDANT_MACHINE_INSTALLER_KIT.get(),
      2
    );
    player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, ascKit);
    var wrongHit = new net.minecraft.world.phys.BlockHitResult(
      net.minecraft.world.phys.Vec3.atCenterOf(alloyPos),
      Direction.UP,
      alloyPos,
      false
    );
    var wrongRes = ModItems.ASCENDANT_MACHINE_INSTALLER_KIT.get()
      .onItemUseFirst(
        ascKit,
        new net.minecraft.world.item.context.UseOnContext(
          level,
          player,
          net.minecraft.world.InteractionHand.MAIN_HAND,
          ascKit,
          wrongHit
        )
      );
    helper.assertTrue(
      wrongRes == net.minecraft.world.InteractionResult.CONSUME &&
        level
          .getBlockState(alloyPos)
          .is(ModBlocks.ALLOYING_MACHINE_PRIMITIVE.get()) &&
        ascKit.getCount() == 2,
      "Ascendant kit must reject Primitive machine without consuming kit"
    );

    // 4. 初始 -> 强化（3 产线：输入 0..8，输出 9..11，放电 12）
    ItemStack enhKit = new ItemStack(
      ModItems.ENHANCED_MACHINE_INSTALLER_KIT.get(),
      1
    );
    player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, enhKit);
    var enhRes = ModItems.ENHANCED_MACHINE_INSTALLER_KIT.get()
      .onItemUseFirst(
        enhKit,
        new net.minecraft.world.item.context.UseOnContext(
          level,
          player,
          net.minecraft.world.InteractionHand.MAIN_HAND,
          enhKit,
          wrongHit
        )
      );
    helper.assertTrue(
      enhRes.consumesAction() &&
        enhKit.isEmpty() &&
        level
          .getBlockState(alloyPos)
          .is(ModBlocks.ALLOYING_MACHINE_ENHANCED.get()) &&
        level
          .getBlockState(alloyPos)
          .getValue(
            net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING
          ) ==
          Direction.EAST,
      "Enhanced kit must upgrade Primitive -> Enhanced preserving facing and consuming kit"
    );
    var enhBe =
      (aestastel.coraconic.common.blockentity.AlloyingMachineAscendantBlockEntity) level.getBlockEntity(
        alloyPos
      );
    helper.assertTrue(
      enhBe != null &&
        enhBe.getItem(0).is(Items.IRON_INGOT) &&
        enhBe.getItem(0).getCount() == 4 &&
        enhBe.getItem(9).is(ModItems.STEEL_INGOT.get()) &&
        enhBe.getItem(9).getCount() == 2 &&
        enhBe.getItem(12).is(ModBlocks.ENERGY_STORAGE_UNIT_PRIMITIVE.asItem()) &&
        enhBe
          .getUpgradeHolder()
          .getCount(
            aestastel.coraconic.common.machine.upgrade.MachineUpgradeType.SPEED
          ) ==
          2 &&
        enhBe.getRelativeFaceMode(
          aestastel.coraconic.common.energy.EnergyRelativeFace.LEFT
        ) ==
          aestastel.coraconic.common.energy.EnergyFaceMode.BLOCKED &&
        enhBe.getEnergyStoredLong() == expectedEnergy,
      "Enhanced Alloying must preserve energy=" +
        expectedEnergy +
        " (got " +
        (enhBe != null ? enhBe.getEnergyStoredLong() : -1) +
        "), remapped slots [0=" +
        (enhBe != null ? enhBe.getItem(0) : "null") +
        ", 9=" +
        (enhBe != null ? enhBe.getItem(9) : "null") +
        ", 12=" +
        (enhBe != null ? enhBe.getItem(12) : "null") +
        "], upgrades=" +
        (enhBe != null ? enhBe.getUpgradeHolder().getSlots().getStackInSlot(0) : "null") +
        ", face=" +
        (enhBe != null
          ? enhBe.getRelativeFaceMode(
              aestastel.coraconic.common.energy.EnergyRelativeFace.LEFT
            )
          : "null")
    );
    // 校验地面零掉落物（无物品复制）
    var dropped = level.getEntitiesOfClass(
      net.minecraft.world.entity.item.ItemEntity.class,
      new net.minecraft.world.phys.AABB(alloyPos).inflate(2.0D)
    );
    helper.assertTrue(
      dropped.isEmpty(),
      "In-place upgrade must not drop old machine contents on ground"
    );

    // 5. 强化 -> 跃升（5 产线：输入 0..14，输出 15..19，放电 20）
    player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, ascKit);
    ModItems.ASCENDANT_MACHINE_INSTALLER_KIT.get()
      .onItemUseFirst(
        ascKit,
        new net.minecraft.world.item.context.UseOnContext(
          level,
          player,
          net.minecraft.world.InteractionHand.MAIN_HAND,
          ascKit,
          wrongHit
        )
      );
    var ascBe =
      (aestastel.coraconic.common.blockentity.AlloyingMachineAscendantBlockEntity) level.getBlockEntity(
        alloyPos
      );
    helper.assertTrue(
      level
        .getBlockState(alloyPos)
        .is(ModBlocks.ALLOYING_MACHINE_ASCENDANT.get()) &&
        ascBe != null &&
        ascBe.getItem(0).is(Items.IRON_INGOT) &&
        ascBe.getItem(15).is(ModItems.STEEL_INGOT.get()) &&
        ascBe.getItem(20).is(ModBlocks.ENERGY_STORAGE_UNIT_PRIMITIVE.asItem()) &&
        ascBe.getEnergyStoredLong() == expectedEnergy,
      "Ascendant kit must upgrade Enhanced -> Ascendant preserving remapped slots and energy"
    );

    // 6. 跃升 -> 卓越（7 产线：输入 0..20，输出 21..27，放电 28）
    ItemStack supKit = new ItemStack(
      ModItems.SUPERIOR_MACHINE_INSTALLER_KIT.get(),
      2
    );
    player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, supKit);
    ModItems.SUPERIOR_MACHINE_INSTALLER_KIT.get()
      .onItemUseFirst(
        supKit,
        new net.minecraft.world.item.context.UseOnContext(
          level,
          player,
          net.minecraft.world.InteractionHand.MAIN_HAND,
          supKit,
          wrongHit
        )
      );
    var supBe =
      (aestastel.coraconic.common.blockentity.AlloyingMachineAscendantBlockEntity) level.getBlockEntity(
        alloyPos
      );
    helper.assertTrue(
      level
        .getBlockState(alloyPos)
        .is(ModBlocks.ALLOYING_MACHINE_SUPERIOR.get()) &&
        supBe != null &&
        supBe.getItem(0).is(Items.IRON_INGOT) &&
        supBe.getItem(21).is(ModItems.STEEL_INGOT.get()) &&
        supBe.getItem(28).is(ModBlocks.ENERGY_STORAGE_UNIT_PRIMITIVE.asItem()) &&
        supBe.getEnergyStoredLong() == expectedEnergy &&
        supKit.getCount() == 1,
      "Superior kit must upgrade Ascendant -> Superior preserving remapped slots and energy"
    );

    // 7. 满级卓越机器不可再次升级，且不消耗套件
    ModItems.SUPERIOR_MACHINE_INSTALLER_KIT.get()
      .onItemUseFirst(
        supKit,
        new net.minecraft.world.item.context.UseOnContext(
          level,
          player,
          net.minecraft.world.InteractionHand.MAIN_HAND,
          supKit,
          wrongHit
        )
      );
    helper.assertTrue(
      supKit.getCount() == 1,
      "Superior machine must not consume installer kit when already max tier"
    );

    // 8. 流体结晶器 初始 -> 强化 原地升级保留流体槽
    BlockPos fcPos = helper.absolutePos(new BlockPos(6, 2, 3));
    level.setBlock(
      fcPos,
      ModBlocks.FLUID_CRYSTALLIZING_MACHINE_PRIMITIVE.get().defaultBlockState(),
      3
    );
    var fcFluid = level.getCapability(
      net.neoforged.neoforge.capabilities.Capabilities.FluidHandler.BLOCK,
      fcPos,
      Direction.UP
    );
    helper.assertTrue(fcFluid != null, "Primitive Fluid Crystallizer fluid cap must exist");
    fcFluid.fill(
      new net.neoforged.neoforge.fluids.FluidStack(
        net.minecraft.world.level.material.Fluids.WATER,
        2_500
      ),
      net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE
    );
    ItemStack enhKit2 = new ItemStack(
      ModItems.ENHANCED_MACHINE_INSTALLER_KIT.get(),
      1
    );
    player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, enhKit2);
    ModItems.ENHANCED_MACHINE_INSTALLER_KIT.get()
      .onItemUseFirst(
        enhKit2,
        new net.minecraft.world.item.context.UseOnContext(
          level,
          player,
          net.minecraft.world.InteractionHand.MAIN_HAND,
          enhKit2,
          new net.minecraft.world.phys.BlockHitResult(
            net.minecraft.world.phys.Vec3.atCenterOf(fcPos),
            Direction.UP,
            fcPos,
            false
          )
        )
      );
    var fcEnhFluid = level.getCapability(
      net.neoforged.neoforge.capabilities.Capabilities.FluidHandler.BLOCK,
      fcPos,
      Direction.UP
    );
    helper.assertTrue(
      level
        .getBlockState(fcPos)
        .is(ModBlocks.FLUID_CRYSTALLIZING_MACHINE_ENHANCED.get()) &&
        fcEnhFluid != null &&
        fcEnhFluid.getFluidInTank(0).getAmount() == 2_500,
      "Fluid Crystallizer in-place upgrade must preserve fluid tank contents"
    );

    helper.succeed();
  }

  @GameTest(template = TEMPLATE, timeoutTicks = 120)
  public void extractionSeparatorProcessesRedstoneOreAcrossTiers(
    GameTestHelper helper
  ) {
    var level = helper.getLevel();
    var rm = level.getRecipeManager();
    String[] required = {
      "extraction_separation/redstone_ore_to_redstone",
      "extraction_separation/diamond_ore_to_diamond",
      "extraction_separation/emerald_ore_to_emerald",
      "extraction_separation/lapis_ore_to_lapis_lazuli",
      "extraction_separation/nether_quartz_ore_to_quartz",
      "extraction_separation/quartz_block_to_quartz",
      "extraction_separation/glowstone_to_glowstone_dust",
      "extraction_separation/prismarine_to_prismarine_shard",
      "extraction_separation/coal_ore_to_coal",
      "extraction_separation/amethyst_block_to_amethyst_shard",
      "extraction_separation/nether_gold_ore_to_gold_nugget",
      "extraction_separation/dusk_ore_to_plume_of_dusk",
      "extraction_separation/gold_ore_to_enriched_gold_ore",
      "extraction_separation/raw_gold_to_enriched_gold_ore",
      "crushing/enriched_gold_ore_to_gold_dust",
      "extraction_separator_primitive",
      "instrument_assembling/extraction_separator_enhanced",
      "instrument_assembling/extraction_separator_ascendant",
      "instrument_assembling/extraction_separator_superior",
    };
    helper.assertTrue(
      ModItems.ENRICHED_GOLD_ORE.get().builtInRegistryHolder().is(
        aestastel.coraconic.common.tag.ModItemTags.ENRICHED_ORES_GOLD
      ) &&
        ModItems.ENRICHED_GOLD_ORE.get().builtInRegistryHolder().is(
          aestastel.coraconic.common.tag.ModItemTags.ENRICHED_ORES
        ),
      "Enriched Gold Ore must carry c:enriched_ores/gold and c:enriched_ores tags"
    );
    for (String path : required) {
      var id = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        path
      );
      helper.assertTrue(rm.byKey(id).isPresent(), "Missing recipe: " + id);
    }

    // 1. 初始萃取分离机：1× 红石矿石 -> 16× 红石（40 tick，总耗能 800 FE）
    BlockPos primRel = new BlockPos(1, 0, 1);
    helper.setBlock(primRel, ModBlocks.EXTRACTION_SEPARATOR_PRIMITIVE.get());
    var primBe =
      (aestastel.coraconic.common.blockentity.ExtractionSeparatorBlockEntity) helper.getBlockEntity(
        primRel
      );
    primBe.setEnergyStored(10_000L);
    primBe.setItem(0, new ItemStack(Items.REDSTONE_ORE, 1));

    // 2. 强化萃取分离机（3 线并行）：3 路同时处理红石矿石与深层红石矿石（c:ores/redstone）
    BlockPos enhRel = new BlockPos(3, 0, 1);
    helper.setBlock(enhRel, ModBlocks.EXTRACTION_SEPARATOR_ENHANCED.get());
    var enhBe =
      (aestastel.coraconic.common.blockentity.MultiLineProcessingMachineBlockEntity) helper.getBlockEntity(
        enhRel
      );
    enhBe.setEnergyStored(20_000L);
    enhBe.setItem(0, new ItemStack(Items.REDSTONE_ORE, 1));
    enhBe.setItem(1, new ItemStack(Items.DEEPSLATE_REDSTONE_ORE, 1));
    enhBe.setItem(2, new ItemStack(Items.REDSTONE_ORE, 1));

    helper.runAfterDelay(45, () -> {
      helper.assertTrue(
        primBe.getItem(0).isEmpty() &&
          primBe.getItem(1).is(Items.REDSTONE) &&
          primBe.getItem(1).getCount() == 12 &&
          primBe.getEnergyStoredLong() == 9_200L,
        "Primitive Extraction Separator must extract 1 redstone ore into 12 redstone consuming 800 FE"
      );
      helper.assertTrue(
        enhBe.getItem(0).isEmpty() &&
          enhBe.getItem(1).isEmpty() &&
          enhBe.getItem(2).isEmpty() &&
          enhBe.getItem(3).is(Items.REDSTONE) &&
          enhBe.getItem(3).getCount() == 12 &&
          enhBe.getItem(4).is(Items.REDSTONE) &&
          enhBe.getItem(4).getCount() == 12 &&
          enhBe.getItem(5).is(Items.REDSTONE) &&
          enhBe.getItem(5).getCount() == 12,
        "Enhanced Extraction Separator must process 3 parallel redstone/deepslate redstone ore lines into 12 redstone each"
      );
      helper.succeed();
    });
  }

  @GameTest(
    templateNamespace = TEMPLATE_NAMESPACE,
    template = TEMPLATE,
    timeoutTicks = 220
  )
  public void solidLiquefierProcessesAllRecipesAndFillsContainersAcrossTiers(
    GameTestHelper helper
  ) {
    var level = helper.getLevel();
    var rm = level.getRecipeManager();
    String[] required = {
      "solid_liquefying/ice_to_water",
      "solid_liquefying/packed_ice_to_water",
      "solid_liquefying/blue_ice_to_water",
      "solid_liquefying/dragon_breath_crystal_to_dragon_breath",
      "solid_liquefying/obsidian_to_lava",
      "solid_liquefier_primitive",
      "instrument_assembling/solid_liquefier_enhanced",
      "instrument_assembling/solid_liquefier_ascendant",
      "instrument_assembling/solid_liquefier_superior",
    };
    for (String path : required) {
      var id = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        path
      );
      helper.assertTrue(rm.byKey(id).isPresent(), "Missing recipe: " + id);
    }

    // 1. 初始固体液化机（1 线，100B 缓存）：蓝冰 -> 81B 水，并用流体输出容器槽灌装 1 桶水
    BlockPos primRel = new BlockPos(1, 0, 1);
    helper.setBlock(primRel, ModBlocks.SOLID_LIQUEFIER_PRIMITIVE.get());
    var primBe =
      (aestastel.coraconic.common.blockentity.SolidLiquefierBlockEntity) helper.getBlockEntity(
        primRel
      );
    helper.assertTrue(
      primBe.getThreadCount() == 1 && primBe.getTankCapacity() == 100_000,
      "Primitive Solid Liquefier must have 1 thread and 100B (100,000 mB) tank capacity"
    );
    primBe.setEnergyStored(300_000L);
    primBe.setItem(0, new ItemStack(Items.BLUE_ICE, 1));
    primBe.setItem(1, new ItemStack(Items.BUCKET, 1));

    // 2. 跃升固体液化机（5 线，400B 缓存）：并行运行全部 5 条配方，且 4 号线灌装熔岩桶
    BlockPos ascRel = new BlockPos(3, 0, 1);
    helper.setBlock(ascRel, ModBlocks.SOLID_LIQUEFIER_ASCENDANT.get());
    var ascBe =
      (aestastel.coraconic.common.blockentity.SolidLiquefierBlockEntity) helper.getBlockEntity(
        ascRel
      );
    helper.assertTrue(
      ascBe.getThreadCount() == 5 && ascBe.getTankCapacity() == 400_000,
      "Ascendant Solid Liquefier must have 5 threads and 400B (400,000 mB) tank capacity"
    );
    ascBe.setEnergyStored(1_000_000L);
    ascBe.setItem(0, new ItemStack(Items.ICE, 1));
    ascBe.setItem(1, new ItemStack(Items.PACKED_ICE, 1));
    ascBe.setItem(2, new ItemStack(Items.BLUE_ICE, 1));
    ascBe.setItem(3, new ItemStack(ModItems.DRAGON_BREATH_CRYSTAL.get(), 1));
    ascBe.setItem(4, new ItemStack(Items.OBSIDIAN, 1));
    ascBe.setItem(9, new ItemStack(Items.BUCKET, 1));

    helper.runAfterDelay(170, () -> {
      helper.assertTrue(
        primBe.getItem(0).isEmpty() &&
          primBe.getItem(1).is(Items.WATER_BUCKET) &&
          primBe.getFluidInLine(0).getFluid() ==
            net.minecraft.world.level.material.Fluids.WATER &&
          primBe.getFluidInLine(0).getAmount() == 80_000 &&
          primBe.getEnergyStoredLong() == 140_000L,
        "Primitive Solid Liquefier must liquefy 1 blue ice into 81B water (160k FE), fill 1 water bucket, leaving 80B"
      );
      helper.assertTrue(
        ascBe.getFluidInLine(0).getFluid() ==
            net.minecraft.world.level.material.Fluids.WATER &&
          ascBe.getFluidInLine(0).getAmount() == 1_000 &&
          ascBe.getFluidInLine(1).getFluid() ==
            net.minecraft.world.level.material.Fluids.WATER &&
          ascBe.getFluidInLine(1).getAmount() == 9_000 &&
          ascBe.getFluidInLine(2).getFluid() ==
            net.minecraft.world.level.material.Fluids.WATER &&
          ascBe.getFluidInLine(2).getAmount() == 81_000 &&
          ascBe.getFluidInLine(3).getFluid() ==
            aestastel.coraconic.common.fluid.ModFluids.DRAGON_BREATH.get() &&
          ascBe.getFluidInLine(3).getAmount() == 250 &&
          ascBe.getFluidInLine(4).isEmpty() &&
          ascBe.getItem(9).is(Items.LAVA_BUCKET),
        "Ascendant Solid Liquefier must liquefy all 5 test recipes in parallel and fill lava bucket on line 4"
      );
      helper.succeed();
    });
  }

  @GameTest(
    templateNamespace = TEMPLATE_NAMESPACE,
    template = TEMPLATE,
    timeoutTicks = 120
  )
  public void duskFluidEffectsAndPlumeRoundTrip(GameTestHelper helper) {
    var level = helper.getLevel();
    var rm = level.getRecipeManager();
    String[] required = {
      "solid_liquefying/plume_of_dusk_to_dusk",
      "fluid_crystallizing/dusk_to_plume_of_dusk",
    };
    for (String path : required) {
      var id = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        path
      );
      helper.assertTrue(rm.byKey(id).isPresent(), "Missing recipe: " + id);
    }

    // 1. 校验黄昏流体标签、桶注册与流动参数（8 格蔓延 + 2 倍水速）
    var duskFluid = aestastel.coraconic.common.fluid.ModFluids.DUSK.get();
    helper.assertTrue(
      duskFluid
        .builtInRegistryHolder()
        .is(aestastel.coraconic.common.tag.ModFluidTags.DUSK) &&
        duskFluid.getBucket() == ModItems.DUSK_BUCKET.get() &&
        duskFluid.getTickDelay(level) == 2 &&
        duskFluid.getFluidType().getViscosity() == 500,
      "Dusk fluid must carry c:dusk tag, bind to dusk_bucket, flow at 2-tick delay, and have viscosity 500"
    );

    // 2. 校验黄昏流体方块施加发光与生命恢复 I
    BlockPos fluidRel = new BlockPos(2, 1, 2);
    helper.setBlock(fluidRel, ModBlocks.DUSK_BLOCK.get());
    var fluidAbs = helper.absolutePos(fluidRel);
    var mob = helper.spawn(
      net.minecraft.world.entity.EntityType.VILLAGER,
      fluidRel
    );
    mob.setPos(
      fluidAbs.getX() + 0.5D,
      fluidAbs.getY() + 0.1D,
      fluidAbs.getZ() + 0.5D
    );
    ModBlocks.DUSK_BLOCK.get()
      .defaultBlockState()
      .entityInside(level, fluidAbs, mob);
    var glowing = mob.getEffect(net.minecraft.world.effect.MobEffects.GLOWING);
    var regen = mob.getEffect(
      net.minecraft.world.effect.MobEffects.REGENERATION
    );
    helper.assertTrue(
      glowing != null &&
        regen != null &&
        regen.getAmplifier() == 0,
      "Entity inside Dusk fluid block must receive Glowing and Regeneration I"
    );

    // 2b. 校验亡灵生物进入黄昏流体受到 1 点魔法伤害且不获得生命恢复
    var zombie = helper.spawn(
      net.minecraft.world.entity.EntityType.ZOMBIE,
      fluidRel
    );
    zombie.setPos(
      fluidAbs.getX() + 0.5D,
      fluidAbs.getY() + 0.1D,
      fluidAbs.getZ() + 0.5D
    );
    float zombieHpBefore = zombie.getHealth();
    ModBlocks.DUSK_BLOCK.get()
      .defaultBlockState()
      .entityInside(level, fluidAbs, zombie);
    helper.assertTrue(
      zombie.getHealth() == zombieHpBefore - 1.0F &&
        zombie.getEffect(net.minecraft.world.effect.MobEffects.GLOWING) != null &&
        zombie.getEffect(net.minecraft.world.effect.MobEffects.REGENERATION) ==
          null,
      "Undead entity inside Dusk fluid block must take 1 magic damage per second and receive Glowing without Regeneration"
    );

    // 3. 校验双向转化：1× 黄昏羽毛 -> 250mB 黄昏（固体液化机），250mB 黄昏 -> 1× 黄昏羽毛（流体结晶器）
    BlockPos liqRel = new BlockPos(1, 0, 1);
    helper.setBlock(liqRel, ModBlocks.SOLID_LIQUEFIER_PRIMITIVE.get());
    var liqBe =
      (aestastel.coraconic.common.blockentity.SolidLiquefierBlockEntity) helper.getBlockEntity(
        liqRel
      );
    liqBe.setEnergyStored(100_000L);
    liqBe.setItem(0, new ItemStack(ModItems.PLUME_OF_DUSK.get(), 1));

    BlockPos crysRel = new BlockPos(3, 0, 1);
    helper.setBlock(
      crysRel,
      ModBlocks.FLUID_CRYSTALLIZING_MACHINE_PRIMITIVE.get()
    );
    var crysBe =
      (aestastel.coraconic.common.blockentity.FluidCrystallizingMachineBlockEntity) helper.getBlockEntity(
        crysRel
      );
    crysBe.setEnergyStored(100_000L);
    crysBe
      .getTank(0)
      .fill(
        new net.neoforged.neoforge.fluids.FluidStack(
          aestastel.coraconic.common.fluid.ModFluids.DUSK.get(),
          250
        ),
        net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE
      );

    helper.runAfterDelay(85, () -> {
      helper.assertTrue(
        liqBe.getItem(0).isEmpty() &&
          liqBe.getFluidInLine(0).getFluid() ==
            aestastel.coraconic.common.fluid.ModFluids.DUSK.get() &&
          liqBe.getFluidInLine(0).getAmount() == 250 &&
          liqBe.getEnergyStoredLong() == 80_000L,
        "Solid Liquefier must liquefy 1 plume_of_dusk into 250mB dusk consuming 20,000 FE"
      );
      helper.assertTrue(
        crysBe.getFluidInLine(0).isEmpty() &&
          crysBe.getItem(1).is(ModItems.PLUME_OF_DUSK.get()) &&
          crysBe.getItem(1).getCount() == 1 &&
          crysBe.getEnergyStoredLong() == 80_000L,
        "Fluid Crystallizer must crystallize 250mB dusk into 1 plume_of_dusk consuming 20,000 FE"
      );
      helper.succeed();
    });
  }

  @GameTest(
    templateNamespace = TEMPLATE_NAMESPACE,
    template = TEMPLATE,
    timeoutTicks = 120
  )
  public void duskBottleAndFluidCauldronsEndToEnd(GameTestHelper helper) {
    var level = helper.getLevel();
    var player = helper.makeMockPlayer(
      net.minecraft.world.level.GameType.SURVIVAL
    );

    // 1. 饮用黄昏瓶：赋予生命恢复 V (30s)、发光 (60s)、夜视 (3m)、抗性提升 II (30s) 并返还玻璃瓶
    ItemStack bottleStack = new ItemStack(ModItems.DUSK_BOTTLE.get(), 1);
    ItemStack afterDrink = bottleStack.finishUsingItem(level, player);
    var regen = player.getEffect(
      net.minecraft.world.effect.MobEffects.REGENERATION
    );
    var glow = player.getEffect(net.minecraft.world.effect.MobEffects.GLOWING);
    var nv = player.getEffect(
      net.minecraft.world.effect.MobEffects.NIGHT_VISION
    );
    var res = player.getEffect(
      net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE
    );
    helper.assertTrue(
      afterDrink.is(Items.GLASS_BOTTLE) &&
        regen != null &&
        regen.getAmplifier() == 4 &&
        regen.getDuration() == 600 &&
        glow != null &&
        glow.getDuration() == 1200 &&
        nv != null &&
        nv.getDuration() == 3600 &&
        res != null &&
        res.getAmplifier() == 1 &&
        res.getDuration() == 600,
      "Drinking Dusk Bottle must grant Regen V 30s, Glowing 60s, Night Vision 3m, Resistance II 30s and return Glass Bottle"
    );

    // 2. 黄昏炼药锅：桶倒满 4 层 -> 玻璃瓶连续舀出 4 瓶黄昏瓶归空 -> 黄昏瓶倒回 4 层 -> 空桶舀回黄昏桶
    BlockPos duskCaulRel = new BlockPos(1, 0, 2);
    BlockPos duskCaulAbs = helper.absolutePos(duskCaulRel);
    helper.setBlock(duskCaulRel, net.minecraft.world.level.block.Blocks.CAULDRON);
    var hitDusk = new net.minecraft.world.phys.BlockHitResult(
      net.minecraft.world.phys.Vec3.atCenterOf(duskCaulAbs),
      Direction.UP,
      duskCaulAbs,
      false
    );

    player.setItemInHand(
      net.minecraft.world.InteractionHand.MAIN_HAND,
      new ItemStack(ModItems.DUSK_BUCKET.get(), 1)
    );
    level
      .getBlockState(duskCaulAbs)
      .useItemOn(
        player.getMainHandItem(),
        level,
        player,
        net.minecraft.world.InteractionHand.MAIN_HAND,
        hitDusk
      );
    helper.assertTrue(
      level.getBlockState(duskCaulAbs).is(ModBlocks.DUSK_CAULDRON.get()) &&
        level
          .getBlockState(duskCaulAbs)
          .getValue(
            aestastel.coraconic.common.block.ModLayeredCauldronBlock.LEVEL
          ) ==
          4 &&
        player.getMainHandItem().is(Items.BUCKET),
      "Pouring Dusk Bucket into empty cauldron must fill Dusk Cauldron to level 4"
    );

    for (int i = 0; i < 4; i++) {
      player.setItemInHand(
        net.minecraft.world.InteractionHand.MAIN_HAND,
        new ItemStack(Items.GLASS_BOTTLE, 1)
      );
      level
        .getBlockState(duskCaulAbs)
        .useItemOn(
          player.getMainHandItem(),
          level,
          player,
          net.minecraft.world.InteractionHand.MAIN_HAND,
          hitDusk
        );
      helper.assertTrue(
        player.getMainHandItem().is(ModItems.DUSK_BOTTLE.get()),
        "Right-clicking Dusk Cauldron with Glass Bottle must fill Dusk Bottle (step " +
          i +
          ")"
      );
    }
    helper.assertTrue(
      level
        .getBlockState(duskCaulAbs)
        .is(net.minecraft.world.level.block.Blocks.CAULDRON),
      "Draining 4 Dusk Bottles must empty Dusk Cauldron back to vanilla Cauldron"
    );

    for (int i = 1; i <= 4; i++) {
      player.setItemInHand(
        net.minecraft.world.InteractionHand.MAIN_HAND,
        new ItemStack(ModItems.DUSK_BOTTLE.get(), 1)
      );
      level
        .getBlockState(duskCaulAbs)
        .useItemOn(
          player.getMainHandItem(),
          level,
          player,
          net.minecraft.world.InteractionHand.MAIN_HAND,
          hitDusk
        );
      helper.assertTrue(
        player.getMainHandItem().is(Items.GLASS_BOTTLE) &&
          level.getBlockState(duskCaulAbs).is(ModBlocks.DUSK_CAULDRON.get()) &&
          level
            .getBlockState(duskCaulAbs)
            .getValue(
              aestastel.coraconic.common.block.ModLayeredCauldronBlock.LEVEL
            ) ==
            i,
        "Pouring Dusk Bottle into cauldron must increment level to " + i
      );
    }
    player.setItemInHand(
      net.minecraft.world.InteractionHand.MAIN_HAND,
      new ItemStack(Items.BUCKET, 1)
    );
    level
      .getBlockState(duskCaulAbs)
      .useItemOn(
        player.getMainHandItem(),
        level,
        player,
        net.minecraft.world.InteractionHand.MAIN_HAND,
        hitDusk
      );
    helper.assertTrue(
      player.getMainHandItem().is(ModItems.DUSK_BUCKET.get()) &&
        level
          .getBlockState(duskCaulAbs)
          .is(net.minecraft.world.level.block.Blocks.CAULDRON),
      "Scooping level-4 Dusk Cauldron with Bucket must yield Dusk Bucket"
    );

    // 3. 龙息炼药锅：龙息桶倒满 4 层 -> 玻璃瓶舀出原版龙息瓶（剩余 3 层）
    BlockPos dbCaulRel = new BlockPos(3, 0, 2);
    BlockPos dbCaulAbs = helper.absolutePos(dbCaulRel);
    helper.setBlock(dbCaulRel, net.minecraft.world.level.block.Blocks.CAULDRON);
    var hitDb = new net.minecraft.world.phys.BlockHitResult(
      net.minecraft.world.phys.Vec3.atCenterOf(dbCaulAbs),
      Direction.UP,
      dbCaulAbs,
      false
    );
    player.setItemInHand(
      net.minecraft.world.InteractionHand.MAIN_HAND,
      new ItemStack(ModItems.DRAGON_BREATH_BUCKET.get(), 1)
    );
    level
      .getBlockState(dbCaulAbs)
      .useItemOn(
        player.getMainHandItem(),
        level,
        player,
        net.minecraft.world.InteractionHand.MAIN_HAND,
        hitDb
      );
    player.setItemInHand(
      net.minecraft.world.InteractionHand.MAIN_HAND,
      new ItemStack(Items.GLASS_BOTTLE, 1)
    );
    level
      .getBlockState(dbCaulAbs)
      .useItemOn(
        player.getMainHandItem(),
        level,
        player,
        net.minecraft.world.InteractionHand.MAIN_HAND,
        hitDb
      );
    helper.assertTrue(
      player.getMainHandItem().is(Items.DRAGON_BREATH) &&
        level
          .getBlockState(dbCaulAbs)
          .is(ModBlocks.DRAGON_BREATH_CAULDRON.get()) &&
        level
          .getBlockState(dbCaulAbs)
          .getValue(
            aestastel.coraconic.common.block.ModLayeredCauldronBlock.LEVEL
          ) ==
          3,
      "Dragon's Breath Cauldron must fill with bucket (level 4) and scoop into vanilla Dragon's Breath bottle (level 3)"
    );

    // 4. 黄昏瓶放入流体结晶器输入槽 -> 自动排入 250 mB 黄昏并结晶为 1× 黄昏羽毛，输入槽返还玻璃瓶
    BlockPos crysRel = new BlockPos(2, 0, 1);
    helper.setBlock(
      crysRel,
      ModBlocks.FLUID_CRYSTALLIZING_MACHINE_PRIMITIVE.get()
    );
    var crysBe =
      (aestastel.coraconic.common.blockentity.FluidCrystallizingMachineBlockEntity) helper.getBlockEntity(
        crysRel
      );
    crysBe.setEnergyStored(100_000L);
    crysBe.setItem(0, new ItemStack(ModItems.DUSK_BOTTLE.get(), 1));

    helper.runAfterDelay(85, () -> {
      helper.assertTrue(
        crysBe.getItem(0).is(Items.GLASS_BOTTLE) &&
          crysBe.getFluidInLine(0).isEmpty() &&
          crysBe.getItem(1).is(ModItems.PLUME_OF_DUSK.get()) &&
          crysBe.getItem(1).getCount() == 1 &&
          crysBe.getEnergyStoredLong() == 80_000L,
        "Dusk Bottle placed in Fluid Crystallizer must drain 250mB dusk (returning Glass Bottle) and crystallize into 1 Plume of Dusk"
      );
      helper.succeed();
    });
  }

  @GameTest(
    templateNamespace = TEMPLATE_NAMESPACE,
    template = TEMPLATE,
    timeoutTicks = 130
  )
  public void highEnergyMatterClusterAlloyingRecipes(GameTestHelper helper) {
    var level = helper.getLevel();
    var rm = level.getRecipeManager();
    String[] required = {
      "alloying/high_energy_matter_cluster_coraconic",
      "alloying/high_energy_matter_cluster_aviraconic",
      "alloying/high_energy_matter_cluster_emberaconic",
    };
    for (String path : required) {
      var id = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        path
      );
      helper.assertTrue(rm.byKey(id).isPresent(), "Missing recipe: " + id);
    }

    // 分别用三台隔开 1 格的强化合金炉验证 2:1:3 -> 1/3/9 高能物质团与递增能耗（烬龙 80k < 腾龙 160k < 核龙 320k）
    BlockPos corPos = new BlockPos(0, 0, 1);
    BlockPos aviPos = new BlockPos(2, 0, 1);
    BlockPos embPos = new BlockPos(4, 0, 1);
    helper.setBlock(corPos, ModBlocks.ALLOYING_MACHINE_ENHANCED.get());
    helper.setBlock(aviPos, ModBlocks.ALLOYING_MACHINE_ENHANCED.get());
    helper.setBlock(embPos, ModBlocks.ALLOYING_MACHINE_ENHANCED.get());

    var corBe =
      (aestastel.coraconic.common.blockentity.AlloyingMachineAscendantBlockEntity) helper.getBlockEntity(
        corPos
      );
    var aviBe =
      (aestastel.coraconic.common.blockentity.AlloyingMachineAscendantBlockEntity) helper.getBlockEntity(
        aviPos
      );
    var embBe =
      (aestastel.coraconic.common.blockentity.AlloyingMachineAscendantBlockEntity) helper.getBlockEntity(
        embPos
      );

    corBe.setEnergyStored(320_000L);
    corBe.setItem(0, new ItemStack(ModItems.DEPLETED_CORACONIC_FUEL_ROD.get(), 2));
    corBe.setItem(1, new ItemStack(Items.REDSTONE, 1));
    corBe.setItem(2, new ItemStack(ModItems.CORACONIC_ELEMENT.get(), 3));

    aviBe.setEnergyStored(320_000L);
    aviBe.setItem(0, new ItemStack(ModItems.DEPLETED_AVIRACONIC_FUEL_ROD.get(), 2));
    aviBe.setItem(1, new ItemStack(ModItems.DRAGON_BREATH_CRYSTAL.get(), 1));
    aviBe.setItem(2, new ItemStack(ModItems.AVIRACONIC_ELEMENT.get(), 3));

    embBe.setEnergyStored(320_000L);
    embBe.setItem(0, new ItemStack(ModItems.DEPLETED_EMBERACONIC_FUEL_ROD.get(), 2));
    embBe.setItem(1, new ItemStack(ModItems.PLUME_OF_DUSK.get(), 1));
    embBe.setItem(2, new ItemStack(ModItems.EMBERACONIC_ELEMENT.get(), 3));

    int outSlot = corBe.getLineCount() * 3;
    helper.runAfterDelay(105, () -> {
      helper.assertTrue(
        corBe.getItem(outSlot).is(ModItems.HIGH_ENERGY_MATTER_CLUSTER.get()) &&
          corBe.getItem(outSlot).getCount() == 1 &&
          corBe.getEnergyStoredLong() == 0L,
        "Coraconic alloying recipe must yield 1 High-Energy Matter Cluster consuming 320,000 FE"
      );
      helper.assertTrue(
        aviBe.getItem(outSlot).is(ModItems.HIGH_ENERGY_MATTER_CLUSTER.get()) &&
          aviBe.getItem(outSlot).getCount() == 3 &&
          aviBe.getEnergyStoredLong() == 160_000L,
        "Aviraconic alloying recipe must yield 3 High-Energy Matter Clusters consuming 160,000 FE"
      );
      helper.assertTrue(
        embBe.getItem(outSlot).is(ModItems.HIGH_ENERGY_MATTER_CLUSTER.get()) &&
          embBe.getItem(outSlot).getCount() == 9 &&
          embBe.getEnergyStoredLong() == 240_000L,
        "Emberaconic alloying recipe must yield 9 High-Energy Matter Clusters consuming 80,000 FE"
      );
      helper.succeed();
    });
  }

  @GameTest(
    templateNamespace = TEMPLATE_NAMESPACE,
    template = TEMPLATE,
    timeoutTicks = 80
  )
  public void neutrinoCapturerDetectsRadiationSolarsAndStacksOutput(
    GameTestHelper helper
  ) {
    var level = helper.getLevel();
    var rm = level.getRecipeManager();
    var craftId = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
      CoraconicTech.MODID,
      "neutrino_capturer"
    );
    helper.assertTrue(rm.byKey(craftId).isPresent(), "Missing recipe: " + craftId);
    var capturerStack = new ItemStack(ModBlocks.NEUTRINO_CAPTURER.get());
    var capturerColor = capturerStack.getHoverName().getStyle().getColor();
    helper.assertTrue(
      Integer.valueOf(0xE05C4F).equals(
        aestastel.coraconic.common.item.TierNameColoring.resolveTierColor(
          "neutrino_capturer"
        )
      ) &&
        capturerColor != null &&
        capturerColor.getValue() == 0xE05C4F,
      "Neutrino Capturer item name must use Superior tier color 0xE05C4F"
    );
    helper.assertTrue(
      aestastel.coraconic.common.fluid.ModFluids.NEUTRINO.get()
        .builtInRegistryHolder()
        .is(aestastel.coraconic.common.tag.ModFluidTags.NEUTRINO) &&
        aestastel.coraconic.common.fluid.ModFluids.NEUTRINO.get().getBucket() ==
          ModItems.NEUTRINO_BUCKET.get(),
      "Neutrino fluid must carry c:neutrino tag and bind to neutrino_bucket"
    );

    // 1. 低海拔（非 Radiation 模式）不产出中微子
    BlockPos lowCap = new BlockPos(1, 0, 1);
    helper.setBlock(lowCap, ModBlocks.NEUTRINO_CAPTURER.get());
    helper.setBlock(lowCap.above(), ModBlocks.SOLAR_GENERATOR_SUPERIOR.get());
    var lowBe =
      (aestastel.coraconic.common.blockentity.NeutrinoCapturerBlockEntity) helper.getBlockEntity(
        lowCap
      );
    lowBe.setEnergyStored(100_000L);
    helper.assertTrue(
      lowBe.countAdjacentRadiationSolars() == 0,
      "Superior solar below Y=315 in Overworld must not be in Radiation mode"
    );

    // 2. 高海拔 Y=316：上/北各放 1 台卓越太阳能（均处于 Radiation 模式），下方 Y=315 再放 1 台（底面应被排除）
    BlockPos baseAbs = helper.absolutePos(new BlockPos(2, 0, 2));
    BlockPos highPos = new BlockPos(baseAbs.getX(), 316, baseAbs.getZ());
    BlockPos upPos = highPos.above();
    BlockPos northPos = highPos.north();
    BlockPos downPos = highPos.below();

    level.setBlock(highPos, ModBlocks.NEUTRINO_CAPTURER.get().defaultBlockState(), 3);
    level.setBlock(upPos, ModBlocks.SOLAR_GENERATOR_SUPERIOR.get().defaultBlockState(), 3);
    level.setBlock(northPos, ModBlocks.SOLAR_GENERATOR_SUPERIOR.get().defaultBlockState(), 3);
    level.setBlock(downPos, ModBlocks.SOLAR_GENERATOR_SUPERIOR.get().defaultBlockState(), 3);

    var highBe =
      (aestastel.coraconic.common.blockentity.NeutrinoCapturerBlockEntity) level.getBlockEntity(
        highPos
      );
    for (var face : aestastel.coraconic.common.energy.EnergyRelativeFace.values()) {
      highBe.setRelativeFaceMode(
        face,
        aestastel.coraconic.common.energy.EnergyFaceMode.BLOCKED
      );
    }
    highBe.setEnergyStored(5_000_000L);
    highBe.setItem(
      aestastel.coraconic.common.blockentity.NeutrinoCapturerBlockEntity.SLOT_FLUID_OUTPUT,
      new ItemStack(Items.BUCKET, 1)
    );

    helper.assertTrue(
      highBe.countAdjacentRadiationSolars() == 2 &&
        highBe.getCapacity() == 8_000_000L &&
        highBe.getProfile().maxEnergyInput() == 160_000L,
      "Neutrino Capturer must count UP and NORTH Radiation solars (2) while ignoring DOWN and have Superior energy profile (8M FE / 160k FE/t)"
    );

    // 手动精确步进 250 tick：2 台 × 2 mB/t × 250t = 1,000 mB（正好灌满 1 桶中微子），耗能固定 8,000 FE/t × 250t = 2,000,000 FE
    for (int t = 0; t < 250; t++) {
      highBe.tick();
    }

    ItemStack bucketResult = highBe.getItem(
      aestastel.coraconic.common.blockentity.NeutrinoCapturerBlockEntity.SLOT_FLUID_OUTPUT
    );
    long energyAfter = highBe.getEnergyStoredLong();
    boolean tankEmpty = highBe.getFluid().isEmpty();

    // 清理高空测试方块
    level.setBlock(upPos, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 3);
    level.setBlock(northPos, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 3);
    level.setBlock(downPos, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 3);
    level.setBlock(highPos, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 3);

    helper.assertTrue(
      bucketResult.is(ModItems.NEUTRINO_BUCKET.get()) &&
        tankEmpty &&
        energyAfter == 3_000_000L,
      "2 adjacent Radiation solars over 250 ticks must produce 1,000 mB neutrino (filling neutrino_bucket) while consuming fixed 2,000,000 FE (remaining=" +
        energyAfter +
        ")"
    );
    helper.succeed();
  }

  @GameTest(
    templateNamespace = TEMPLATE_NAMESPACE,
    template = TEMPLATE,
    timeoutTicks = 130
  )
  public void neutrinoAerogelRoundTripAndRarities(GameTestHelper helper) {
    var level = helper.getLevel();
    var rm = level.getRecipeManager();
    String[] required = {
      "fluid_crystallizing/neutrino_to_aerogel",
      "solid_liquefying/neutrino_aerogel_to_neutrino",
    };
    for (String path : required) {
      var id = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        path
      );
      helper.assertTrue(rm.byKey(id).isPresent(), "Missing recipe: " + id);
    }

    helper.assertTrue(
      new ItemStack(ModItems.NEUTRINO_AEROGEL.get()).getRarity() ==
        net.minecraft.world.item.Rarity.EPIC &&
        new ItemStack(ModItems.PLUME_OF_DUSK.get()).getRarity() ==
          net.minecraft.world.item.Rarity.RARE,
      "neutrino_aerogel must be EPIC and plume_of_dusk must be RARE"
    );

    BlockPos liqRel = new BlockPos(1, 0, 1);
    helper.setBlock(liqRel, ModBlocks.SOLID_LIQUEFIER_PRIMITIVE.get());
    var liqBe =
      (aestastel.coraconic.common.blockentity.SolidLiquefierBlockEntity) helper.getBlockEntity(
        liqRel
      );
    liqBe.setEnergyStored(100_000L);
    liqBe.setItem(0, new ItemStack(ModItems.NEUTRINO_AEROGEL.get(), 1));

    BlockPos crysRel = new BlockPos(3, 0, 1);
    helper.setBlock(
      crysRel,
      ModBlocks.FLUID_CRYSTALLIZING_MACHINE_PRIMITIVE.get()
    );
    var crysBe =
      (aestastel.coraconic.common.blockentity.FluidCrystallizingMachineBlockEntity) helper.getBlockEntity(
        crysRel
      );
    crysBe.setEnergyStored(100_000L);
    crysBe
      .getTank(0)
      .fill(
        new net.neoforged.neoforge.fluids.FluidStack(
          aestastel.coraconic.common.fluid.ModFluids.NEUTRINO.get(),
          250
        ),
        net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE
      );

    helper.runAfterDelay(105, () -> {
      helper.assertTrue(
        liqBe.getItem(0).isEmpty() &&
          liqBe.getFluidInLine(0).getFluid() ==
            aestastel.coraconic.common.fluid.ModFluids.NEUTRINO.get() &&
          liqBe.getFluidInLine(0).getAmount() == 250 &&
          liqBe.getEnergyStoredLong() == 60_000L,
        "Solid Liquefier must liquefy 1 neutrino_aerogel into 250mB neutrino consuming 40,000 FE"
      );
      helper.assertTrue(
        crysBe.getFluidInLine(0).isEmpty() &&
          crysBe.getItem(1).is(ModItems.NEUTRINO_AEROGEL.get()) &&
          crysBe.getItem(1).getCount() == 1 &&
          crysBe.getEnergyStoredLong() == 60_000L,
        "Fluid Crystallizer must crystallize 250mB neutrino into 1 neutrino_aerogel consuming 40,000 FE"
      );
      helper.succeed();
    });
  }

  @GameTest(
    templateNamespace = TEMPLATE_NAMESPACE,
    template = TEMPLATE,
    timeoutTicks = 130
  )
  public void highEnergyNeutrinoChainEndToEnd(GameTestHelper helper) {
    var level = helper.getLevel();
    var rm = level.getRecipeManager();
    String[] required = {
      "element_transmutation/high_energy_neutrino_cluster",
      "solid_liquefying/high_energy_neutrino_cluster_to_fuel",
      "fluid_crystallizing/high_energy_neutrino_fuel_to_cluster",
    };
    for (String path : required) {
      var id = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        path
      );
      helper.assertTrue(rm.byKey(id).isPresent(), "Missing recipe: " + id);
    }

    var fuelFluid =
      aestastel.coraconic.common.fluid.ModFluids.HIGH_ENERGY_NEUTRINO_FUEL.get();
    helper.assertTrue(
      fuelFluid
        .builtInRegistryHolder()
        .is(aestastel.coraconic.common.tag.ModFluidTags.HIGH_ENERGY_NEUTRINO_FUEL) &&
        fuelFluid.getBucket() ==
          ModItems.HIGH_ENERGY_NEUTRINO_FUEL_BUCKET.get() &&
        fuelFluid.getFluidType().getLightLevel() == 12 &&
        new ItemStack(ModItems.HIGH_ENERGY_NEUTRINO_CLUSTER.get()).getRarity() ==
          net.minecraft.world.item.Rarity.EPIC,
      "High-energy neutrino fuel must carry tag, bucket, light 12, and cluster must be EPIC"
    );

    // 1. 元素嬗变仪：2× 高能物质团 + 4× 中微子气凝胶 -> 5× 高能中微子团簇（2,560,000 FE / 140t）
    BlockPos transPos = new BlockPos(1, 0, 3);
    helper.setBlock(transPos, ModBlocks.ELEMENT_TRANSMUTATION_MACHINE.get());
    var transBe =
      (aestastel.coraconic.common.blockentity.ElementTransmutationMachineBlockEntity) helper.getBlockEntity(
        transPos
      );
    transBe.setEnergyStored(3_000_000L);
    transBe.setItem(0, new ItemStack(ModItems.HIGH_ENERGY_MATTER_CLUSTER.get(), 2));
    transBe.setItem(1, new ItemStack(ModItems.NEUTRINO_AEROGEL.get(), 4));
    for (int t = 0; t < 145; t++) {
      transBe.tick();
    }
    ItemStack transOut = transBe.getItem(
      aestastel.coraconic.common.blockentity.ElementTransmutationMachineBlockEntity.OUTPUT_SLOT
    );
    helper.assertTrue(
      transOut.is(ModItems.HIGH_ENERGY_NEUTRINO_CLUSTER.get()) &&
        transOut.getCount() == 5 &&
        transBe.getEnergyStoredLong() == 440_000L,
      "Element Transmuter must produce 5 high_energy_neutrino_cluster consuming 2,560,000 FE (out=" +
        transOut +
        ", rem=" +
        transBe.getEnergyStoredLong() +
        ")"
    );

    // 2. 双向液化/结晶：1× 高能中微子团簇 <-> 200 mB 高能中微子燃料（80,000 FE / 100t）
    BlockPos liqRel = new BlockPos(1, 0, 1);
    helper.setBlock(liqRel, ModBlocks.SOLID_LIQUEFIER_PRIMITIVE.get());
    var liqBe =
      (aestastel.coraconic.common.blockentity.SolidLiquefierBlockEntity) helper.getBlockEntity(
        liqRel
      );
    liqBe.setEnergyStored(100_000L);
    liqBe.setItem(0, new ItemStack(ModItems.HIGH_ENERGY_NEUTRINO_CLUSTER.get(), 1));

    BlockPos crysRel = new BlockPos(3, 0, 1);
    helper.setBlock(
      crysRel,
      ModBlocks.FLUID_CRYSTALLIZING_MACHINE_PRIMITIVE.get()
    );
    var crysBe =
      (aestastel.coraconic.common.blockentity.FluidCrystallizingMachineBlockEntity) helper.getBlockEntity(
        crysRel
      );
    crysBe.setEnergyStored(100_000L);
    crysBe
      .getTank(0)
      .fill(
        new net.neoforged.neoforge.fluids.FluidStack(fuelFluid, 200),
        net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE
      );

    helper.runAfterDelay(105, () -> {
      helper.assertTrue(
        liqBe.getItem(0).isEmpty() &&
          liqBe.getFluidInLine(0).getFluid() == fuelFluid &&
          liqBe.getFluidInLine(0).getAmount() == 200 &&
          liqBe.getEnergyStoredLong() == 20_000L,
        "Solid Liquefier must liquefy 1 high_energy_neutrino_cluster into 200mB fuel consuming 80,000 FE"
      );
      helper.assertTrue(
        crysBe.getFluidInLine(0).isEmpty() &&
          crysBe.getItem(1).is(ModItems.HIGH_ENERGY_NEUTRINO_CLUSTER.get()) &&
          crysBe.getItem(1).getCount() == 1 &&
          crysBe.getEnergyStoredLong() == 20_000L,
        "Fluid Crystallizer must crystallize 200mB fuel into 1 high_energy_neutrino_cluster consuming 80,000 FE"
      );
      helper.succeed();
    });
  }

  @GameTest(
    templateNamespace = TEMPLATE_NAMESPACE,
    template = TEMPLATE,
    timeoutTicks = 100
  )
  public void singularityFusionReactorFullLifecycleAndSafetyBranches(
    GameTestHelper helper
  ) {
    var level = helper.getLevel();
    var rm = level.getRecipeManager();
    String[] requiredRecipes = {
      "instrument_assembling/effect_amplification_core",
      "instrument_assembling/spatial_scaling_core",
      "instrument_assembling/phase_synchronization_core",
      "instrument_assembling/mass_energy_compensation_core",
      "instrument_assembling/central_computation_core",
      "instrument_assembling/multiblock_high_flux_energy_port",
      "instrument_assembling/magnetic_containment_ring",
      "instrument_assembling/superconducting_fusion_coil",
      "instrument_assembling/fusion_phase_injector",
      "instrument_assembling/singularity_focal_pedestal",
      "instrument_assembling/singularity_reactor_controller",
    };
    for (String path : requiredRecipes) {
      var id = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
        CoraconicTech.MODID,
        path
      );
      helper.assertTrue(rm.byKey(id).isPresent(), "Missing recipe: " + id);
    }

    var ctrlStack = new ItemStack(ModBlocks.SINGULARITY_REACTOR_CONTROLLER.get());
    var ctrlColor = ctrlStack.getHoverName().getStyle().getColor();
    helper.assertTrue(
      ctrlColor != null && ctrlColor.getValue() == 0xE05C4F,
      "Singularity Reactor Controller must use Superior tier color 0xE05C4F"
    );

    BlockPos baseAbs = helper.absolutePos(new BlockPos(2, 0, 2));
    BlockPos ctrlPos = new BlockPos(baseAbs.getX(), 200, baseAbs.getZ());
    Direction facing = Direction.NORTH;
    java.util.List<BlockPos> placedPositions = new java.util.ArrayList<>();

    try {
      BlockPos highFluxPos = null;
      BlockPos fluidPortPos = null;
      BlockPos itemPortPos = null;

      for (var slot : aestastel.coraconic.common.fusion.SingularityReactorStructure.slots()) {
        BlockPos wp = slot.toWorld(ctrlPos, facing);
        placedPositions.add(wp);
        net.minecraft.world.level.block.state.BlockState st;
        if (
          slot.kind() ==
          aestastel.coraconic.common.fusion.SingularityReactorStructure.SlotKind.CONTROLLER
        ) {
          st = ModBlocks.SINGULARITY_REACTOR_CONTROLLER.get()
            .defaultBlockState()
            .setValue(
              aestastel.coraconic.common.block.fusion.SingularityReactorControllerBlock.FACING,
              facing
            );
        } else if (
          slot.kind() ==
            aestastel.coraconic.common.fusion.SingularityReactorStructure.SlotKind.RING_OR_PORT &&
          highFluxPos == null
        ) {
          highFluxPos = wp;
          st = ModBlocks.MULTIBLOCK_HIGH_FLUX_ENERGY_PORT.get()
            .defaultBlockState();
        } else if (
          slot.kind() ==
            aestastel.coraconic.common.fusion.SingularityReactorStructure.SlotKind.RING_OR_PORT &&
          fluidPortPos == null
        ) {
          fluidPortPos = wp;
          st = ModBlocks.MULTIBLOCK_FLUID_INPUT_PORT.get().defaultBlockState();
        } else if (
          slot.kind() ==
            aestastel.coraconic.common.fusion.SingularityReactorStructure.SlotKind.RING_OR_PORT &&
          itemPortPos == null
        ) {
          itemPortPos = wp;
          st = ModBlocks.MULTIBLOCK_ITEM_INPUT_PORT.get().defaultBlockState();
        } else {
          st = aestastel.coraconic.common.fusion.SingularityReactorStructure.defaultBlockFor(
            slot.kind()
          ).defaultBlockState();
        }
        level.setBlock(wp, st, 3);
      }

      var be =
        (aestastel.coraconic.common.blockentity.fusion.SingularityReactorBlockEntity) level.getBlockEntity(
          ctrlPos
        );
      helper.assertTrue(be != null, "Missing SingularityReactorBlockEntity");
      be.revalidateStructure();
      helper.assertTrue(
        be.isStructureFormed() && be.getHighFluxPortCount() == 1,
        "11x11x11 Singularity Fusion Reactor must form cleanly with bound ports (err=" +
          be.getValidationErrorKey() +
          ")"
      );

      // 1. 校验 ILongEnergyStorage 突破 Integer.MAX_VALUE：单次注入 10 GFE 点火能量
      var longCap = level.getCapability(
        aestastel.coraconic.common.energy.ILongEnergyStorage.BLOCK_CAPABILITY,
        highFluxPos,
        Direction.UP
      );
      helper.assertTrue(
        longCap != null,
        "High-Flux Energy Port must expose ILongEnergyStorage capability"
      );
      long injected = longCap.receiveLong(10_000_000_000L, false);
      helper.assertTrue(
        injected == 10_000_000_000L &&
          be.getEnergyStoredLong() == 10_000_000_000L,
        "High-Flux Energy Port must accept 10 GFE (> Integer.MAX_VALUE) in one call"
      );

      // 2. 通过流体输入仓注入高能中微子燃料与黄昏冷却液（1.25x）
      var fluidCap = level.getCapability(
        net.neoforged.neoforge.capabilities.Capabilities.FluidHandler.BLOCK,
        fluidPortPos,
        Direction.UP
      );
      helper.assertTrue(fluidCap != null, "Fluid input port capability missing");
      fluidCap.fill(
        new net.neoforged.neoforge.fluids.FluidStack(
          aestastel.coraconic.common.fluid.ModFluids.HIGH_ENERGY_NEUTRINO_FUEL.get(),
          10_000
        ),
        net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE
      );
      fluidCap.fill(
        new net.neoforged.neoforge.fluids.FluidStack(
          aestastel.coraconic.common.fluid.ModFluids.DUSK.get(),
          10_000
        ),
        net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE
      );

      // 3. 点火 → 1 tick 吸收 10 GFE 完成点火进入 ACTIVE，下 1 tick 校验纯流体标准态净输出（200M * 1.25 - 20M = 230M FE/t）
      be.requestIgnition();
      be.tick();
      helper.assertTrue(
        be.getState() ==
          aestastel.coraconic.common.fusion.SingularityReactorState.ACTIVE,
        "Reactor must enter ACTIVE once 10 GFE ignition energy is absorbed"
      );
      be.tick();
      helper.assertTrue(
        be.getLastNetOutput() == 230_000_000L,
        "Standard mode with Dusk coolant (1.25x) at R=1.0 must net 230M FE/t, got " +
          be.getLastNetOutput()
      );

      // 4. 通过物品输入仓注入高能中微子团簇 → 团簇共振态净输出（600M * 1.25 - 20M = 730M FE/t）
      var itemCap = level.getCapability(
        net.neoforged.neoforge.capabilities.Capabilities.ItemHandler.BLOCK,
        itemPortPos,
        Direction.UP
      );
      helper.assertTrue(itemCap != null, "Item input port capability missing");
      itemCap.insertItem(
        0,
        new ItemStack(ModItems.HIGH_ENERGY_NEUTRINO_CLUSTER.get(), 2),
        false
      );
      be.tick();
      helper.assertTrue(
        be.getLastNetOutput() == 730_000_000L &&
          be.getTemperature() ==
            aestastel.coraconic.common.blockentity.fusion.SingularityReactorBlockEntity.AMBIENT_TEMP,
        "Cluster Resonance mode with Dusk coolant (1.25x) at R=1.0 must net 730M FE/t and keep temperature cool, got net=" +
          be.getLastNetOutput() +
          ", temp=" +
          be.getTemperature()
      );

      // 4b. 校验无冷却液运行：温度迅速飙升超过 10,000 K 并侵蚀护盾稳定度进入 UNSTABLE
      be.getCoolantTank().setFluid(net.neoforged.neoforge.fluids.FluidStack.EMPTY);
      be.setTemperatureForTest(9_990.0D);
      double stabBeforeHeat = be.getStability();
      be.tick();
      helper.assertTrue(
        be.getTemperature() >
          aestastel.coraconic.common.blockentity.fusion.SingularityReactorBlockEntity.SAFE_TEMP_MAX &&
          be.getStability() < stabBeforeHeat &&
          be.getState() ==
            aestastel.coraconic.common.fusion.SingularityReactorState.UNSTABLE,
        "Running without coolant must overheat past SAFE_TEMP_MAX and erode shield stability (temp=" +
          be.getTemperature() +
          ", stab=" +
          be.getStability() +
          ")"
      );

      // 5. 校验默认配置（coraconic.allowFusionMeltdown = true）：稳定性归零进入 2 分钟不可逆紧急护盾疏散期，且无法停机中止
      aestastel.coraconic.common.config.CoraconicServerConfig.setTestMeltdownOverride(
        Boolean.TRUE
      );
      be.getFuelTank().setFluid(net.neoforged.neoforge.fluids.FluidStack.EMPTY);
      be.setStabilityForTest(0.1D);
      be.tick();
      helper.assertTrue(
        be.getState() ==
          aestastel.coraconic.common.fusion.SingularityReactorState.MELTDOWN_EVACUATION &&
          be.getEvacuationTicksRemaining() ==
            aestastel.coraconic.common.blockentity.fusion.SingularityReactorBlockEntity.EVACUATION_TICKS,
        "Zero stability with allowFusionMeltdown=true must enter irreversible 2-min MELTDOWN_EVACUATION"
      );
      be.requestShutdown();
      helper.assertTrue(
        be.getState() ==
          aestastel.coraconic.common.fusion.SingularityReactorState.MELTDOWN_EVACUATION,
        "requestShutdown() must NOT abort irreversible MELTDOWN_EVACUATION"
      );

      // 6. 校验安全开关（coraconic.allowFusionMeltdown = false）：稳定性归零触发 60s 安全磁泄能冷却
      aestastel.coraconic.common.config.CoraconicServerConfig.setTestMeltdownOverride(
        Boolean.FALSE
      );
      be.unbindAllPorts();
      level.setBlock(
        ctrlPos,
        net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(),
        3
      );
      level.setBlock(
        ctrlPos,
        ModBlocks.SINGULARITY_REACTOR_CONTROLLER.get()
          .defaultBlockState()
          .setValue(
            aestastel.coraconic.common.block.fusion.SingularityReactorControllerBlock.FACING,
            facing
          ),
        3
      );
      var safeBe =
        (aestastel.coraconic.common.blockentity.fusion.SingularityReactorBlockEntity) level.getBlockEntity(
          ctrlPos
        );
      safeBe.revalidateStructure();
      safeBe.setEnergyStoredLong(10_000_000_000L);
      safeBe
        .getFuelTank()
        .fill(
          new net.neoforged.neoforge.fluids.FluidStack(
            aestastel.coraconic.common.fluid.ModFluids.HIGH_ENERGY_NEUTRINO_FUEL.get(),
            100
          ),
          net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE
        );
      safeBe.requestIgnition();
      safeBe.tick();
      safeBe.getFuelTank().setFluid(net.neoforged.neoforge.fluids.FluidStack.EMPTY);
      safeBe.setStabilityForTest(0.1D);
      safeBe.tick();
      helper.assertTrue(
        safeBe.getState() ==
          aestastel.coraconic.common.fusion.SingularityReactorState.QUENCH_COOLDOWN &&
          safeBe.getQuenchTicksRemaining() ==
            aestastel.coraconic.common.blockentity.fusion.SingularityReactorBlockEntity.QUENCH_COOLDOWN_TICKS,
        "Zero stability with allowFusionMeltdown=false must trigger safe 60s QUENCH_COOLDOWN"
      );
    } finally {
      aestastel.coraconic.common.config.CoraconicServerConfig.setTestMeltdownOverride(
        null
      );
      for (BlockPos wp : placedPositions) {
        level.setBlock(
          wp,
          net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(),
          3
        );
      }
    }
    helper.succeed();
  }

  /**
   * 校验横扫增强模块一/二/三型的指数曲线（80%/90%/100%，单槽最多 8 个）、
   * 对非横扫武器（钻石斧）的横扫能力授予、属性修饰符生效以及三型仪器装配配方存在性。
   */
  @GameTest(template = "empty", timeoutTicks = 40)
  public static void sweepingBoostModuleCurveSweepGrantAndRecipes(
    GameTestHelper helper
  ) {
    aestastel.coraconic.common.suite.augment.SweepingBoostAugment mk1 =
      aestastel.coraconic.common.suite.augment.SweepingBoostAugment.MK1;
    aestastel.coraconic.common.suite.augment.SweepingBoostAugment mk2 =
      aestastel.coraconic.common.suite.augment.SweepingBoostAugment.MK2;
    aestastel.coraconic.common.suite.augment.SweepingBoostAugment mk3 =
      aestastel.coraconic.common.suite.augment.SweepingBoostAugment.MK3;

    // 1. 校验三型指数曲线与上限
    helper.assertTrue(
      mk1.sweepingPercentForCount(1) == 8 &&
        mk1.sweepingPercentForCount(8) == 80 &&
        mk2.sweepingPercentForCount(1) == 9 &&
        mk2.sweepingPercentForCount(8) == 90 &&
        mk3.sweepingPercentForCount(1) == 10 &&
        mk3.sweepingPercentForCount(8) == 100,
      "Sweeping Boost Mk.I/II/III must scale exponentially to 80%/90%/100% at count 8"
    );
    for (int i = 2; i <= 8; i++) {
      helper.assertTrue(
        mk1.sweepingPercentForCount(i) > mk1.sweepingPercentForCount(i - 1) &&
          mk2.sweepingPercentForCount(i) > mk2.sweepingPercentForCount(i - 1) &&
          mk3.sweepingPercentForCount(i) > mk3.sweepingPercentForCount(i - 1),
        "Sweeping Boost curves must be strictly increasing"
      );
    }

    // 2. 校验对原本不支持横扫的武器（钻石斧）安装并启用后授予横扫标记与 100% SWEEPING_DAMAGE_RATIO 属性
    ItemStack axe = new ItemStack(Items.DIAMOND_AXE);
    helper.assertTrue(
      !aestastel.coraconic.common.suite.augment.SweepingBoostAugment.hasEnabledSweepingModule(
        axe
      ),
      "Unmodified diamond axe must not report enabled sweeping module"
    );
    aestastel.coraconic.common.suite.EquipmentSuiteData suiteData =
      aestastel.coraconic.common.suite.EquipmentSuiteData
        .empty(aestastel.coraconic.common.suite.SuiteMaterialTier.EMBERACONIC)
        .withSlot(
          0,
          new aestastel.coraconic.common.suite.InstalledAugmentEntry(
            mk3.id(),
            8,
            true
          )
        );
    axe.set(
      aestastel.coraconic.common.item.ModDataComponents.EQUIPMENT_SUITE.get(),
      suiteData
    );
    helper.assertTrue(
      aestastel.coraconic.common.suite.augment.SweepingBoostAugment.hasEnabledSweepingModule(
        axe
      ),
      "Diamond axe with enabled Sweeping Boost Mk.III must report enabled sweeping module"
    );

    final double[] sweepSum = { 0.0D };
    axe.forEachModifier(
      net.minecraft.world.entity.EquipmentSlot.MAINHAND,
      (attr, mod) -> {
        if (
          attr.equals(
            net.minecraft.world.entity.ai.attributes.Attributes.SWEEPING_DAMAGE_RATIO
          )
        ) {
          sweepSum[0] += mod.amount();
        }
      }
    );
    helper.assertTrue(
      Math.abs(sweepSum[0] - 1.0D) < 1.0e-6D,
      "Sweeping Boost Mk.III x8 must grant 1.0 SWEEPING_DAMAGE_RATIO, got " +
      sweepSum[0]
    );

    // 关闭模块后不再启用横扫能力
    axe.set(
      aestastel.coraconic.common.item.ModDataComponents.EQUIPMENT_SUITE.get(),
      suiteData.withSlot(
        0,
        new aestastel.coraconic.common.suite.InstalledAugmentEntry(
          mk3.id(),
          8,
          false
        )
      )
    );
    helper.assertTrue(
      !aestastel.coraconic.common.suite.augment.SweepingBoostAugment.hasEnabledSweepingModule(
        axe
      ),
      "Disabled sweeping module must not grant sweep capability"
    );

    // 3. 校验三型仪器装配配方存在
    net.minecraft.world.item.crafting.RecipeManager rm = helper
      .getLevel()
      .getRecipeManager();
    for (int m = 1; m <= 3; m++) {
      net.minecraft.resources.ResourceLocation id =
        net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
          aestastel.coraconic.CoraconicTech.MODID,
          "instrument_assembling/sweeping_boost_module_" + m
        );
      helper.assertTrue(
        rm.byKey(id).isPresent(),
        "Missing sweeping boost recipe: " + id
      );
    }
    helper.succeed();
  }

  /**
   * 校验穹龙系统套件（12 槽位、部分数值模块 4× 增幅、封顶类模块不增幅以及仪器装配配方存在性）。
   */
  @GameTest(template = "empty", timeoutTicks = 40)
  public static void astraconicSuiteKitTwelveSlotsAndFourXAmplification(
    GameTestHelper helper
  ) {
    aestastel.coraconic.common.suite.SuiteMaterialTier astra =
      aestastel.coraconic.common.suite.SuiteMaterialTier.ASTRACONIC;
    helper.assertTrue(
      astra.slotCount() == 12 &&
        astra.augmentAmplifier() == 4 &&
        astra.isHigherThan(
          aestastel.coraconic.common.suite.SuiteMaterialTier.EMBERACONIC
        ) &&
        astra.kitItem() == ModItems.ASTRACONIC_SUITE_KIT.get(),
      "ASTRACONIC tier must have 12 slots, 4x amplifier, rank above EMBERACONIC, and map to ASTRACONIC_SUITE_KIT"
    );

    // 1. 武器：伤害提升 + 触及距离放大至 4 倍，横扫增强（封顶类）保持原值
    ItemStack sword = new ItemStack(Items.DIAMOND_SWORD);
    double[] baseDmg = { 0.0D };
    sword.forEachModifier(
      net.minecraft.world.entity.EquipmentSlot.MAINHAND,
      (attr, mod) -> {
        if (
          attr.equals(
            net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE
          )
        ) {
          baseDmg[0] += mod.amount();
        }
      }
    );

    aestastel.coraconic.common.suite.EquipmentSuiteData weaponData =
      aestastel.coraconic.common.suite.EquipmentSuiteData
        .empty(astra)
        .withSlot(
          0,
          new aestastel.coraconic.common.suite.InstalledAugmentEntry(
            aestastel.coraconic.common.suite.augment.DamageBoostAugment.MK1.id(),
            1,
            true
          )
        )
        .withSlot(
          1,
          new aestastel.coraconic.common.suite.InstalledAugmentEntry(
            aestastel.coraconic.common.suite.augment.ReachExtensionAugment.MK1.id(),
            1,
            true
          )
        )
        .withSlot(
          2,
          new aestastel.coraconic.common.suite.InstalledAugmentEntry(
            aestastel.coraconic.common.suite.augment.SweepingBoostAugment.MK1.id(),
            1,
            true
          )
        );
    sword.set(
      aestastel.coraconic.common.item.ModDataComponents.EQUIPMENT_SUITE.get(),
      weaponData
    );

    double[] astraDmg = { 0.0D };
    double[] astraReach = { 0.0D };
    double[] astraSweep = { 0.0D };
    sword.forEachModifier(
      net.minecraft.world.entity.EquipmentSlot.MAINHAND,
      (attr, mod) -> {
        if (
          attr.equals(
            net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE
          )
        ) {
          astraDmg[0] += mod.amount();
        } else if (
          attr.equals(
            net.minecraft.world.entity.ai.attributes.Attributes.BLOCK_INTERACTION_RANGE
          )
        ) {
          astraReach[0] += mod.amount();
        } else if (
          attr.equals(
            net.minecraft.world.entity.ai.attributes.Attributes.SWEEPING_DAMAGE_RATIO
          )
        ) {
          astraSweep[0] += mod.amount();
        }
      }
    );
    double expectedDmgDelta =
      aestastel.coraconic.common.suite.augment.DamageBoostAugment.MK1.damagePerModule() *
      4.0D;
    double expectedReach =
      aestastel.coraconic.common.suite.augment.ReachExtensionAugment.MK1.reachBonusForCount(
        1
      ) *
      4.0D;
    helper.assertTrue(
      Math.abs((astraDmg[0] - baseDmg[0]) - expectedDmgDelta) < 1.0e-5D,
      "DamageBoost on ASTRACONIC must be amplified 4x, expected +" +
      expectedDmgDelta +
      ", got +" +
      (astraDmg[0] - baseDmg[0])
    );
    helper.assertTrue(
      Math.abs(astraReach[0] - expectedReach) < 1.0e-5D,
      "ReachExtension on ASTRACONIC must be amplified 4x, expected " +
      expectedReach +
      ", got " +
      astraReach[0]
    );
    helper.assertTrue(
      Math.abs(astraSweep[0] - 0.08D) < 1.0e-5D,
      "SweepingBoost (capped module) must NOT be amplified on ASTRACONIC, got " +
      astraSweep[0]
    );

    // 2. 护甲：伤害反射与生命提升放大至 4 倍
    ItemStack chest = new ItemStack(Items.DIAMOND_CHESTPLATE);
    aestastel.coraconic.common.suite.InstalledAugmentEntry reflectEntry =
      new aestastel.coraconic.common.suite.InstalledAugmentEntry(
        aestastel.coraconic.common.suite.augment.DamageReflectionAugment.MK1.id(),
        1,
        true
      );
    aestastel.coraconic.common.suite.InstalledAugmentEntry healthEntry =
      new aestastel.coraconic.common.suite.InstalledAugmentEntry(
        aestastel.coraconic.common.suite.augment.HealthBoostAugment.MK1.id(),
        1,
        true
      );
    chest.set(
      aestastel.coraconic.common.item.ModDataComponents.EQUIPMENT_SUITE.get(),
      aestastel.coraconic.common.suite.EquipmentSuiteData
        .empty(astra)
        .withSlot(0, reflectEntry)
        .withSlot(1, healthEntry)
    );
    float reflectRatio =
      aestastel.coraconic.common.suite.augment.DamageReflectionAugment.MK1.damageReflectionRatio(
        chest,
        reflectEntry
      );
    float expectedReflect =
      aestastel.coraconic.common.suite.augment.DamageReflectionAugment.MK1.reflectRatioForCount(
        1
      ) *
      4.0F;
    helper.assertTrue(
      Math.abs(reflectRatio - expectedReflect) < 1.0e-5F,
      "DamageReflection on ASTRACONIC must be amplified 4x"
    );

    // 3. 配方存在性 + 伤害提升四型（+7）与伤害倍增四型（最高 12×），烬龙套件均可安装
    aestastel.coraconic.common.suite.augment.DamageBoostAugment dmgMk4 =
      aestastel.coraconic.common.suite.augment.DamageBoostAugment.MK4;
    aestastel.coraconic.common.suite.augment.DamageMultiplierAugment mulMk4 =
      aestastel.coraconic.common.suite.augment.DamageMultiplierAugment.MK4;
    helper.assertTrue(
      dmgMk4.damagePerModule() == 7 &&
        dmgMk4.minCoreTier() ==
          aestastel.coraconic.common.suite.SuiteMaterialTier.EMBERACONIC &&
        dmgMk4.displayColorRgb() == astra.colorRgb() &&
        mulMk4.maxMultiplierInt() == 12 &&
        Math.abs(mulMk4.multiplierForCount(4) - 12.0D) < 1.0e-6D &&
        mulMk4.minCoreTier() ==
          aestastel.coraconic.common.suite.SuiteMaterialTier.EMBERACONIC &&
        mulMk4.displayColorRgb() == astra.colorRgb() &&
        aestastel.coraconic.common.suite.SuiteMaterialTier.EMBERACONIC.meetsRequirement(
          mulMk4.minCoreTier()
        ),
      "DamageBoost MK4 (+7) and DamageMultiplier MK4 (12x) must be accepted by EMBERACONIC and display ASTRACONIC color"
    );
    net.minecraft.resources.ResourceLocation recipeId =
      net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
        aestastel.coraconic.CoraconicTech.MODID,
        "instrument_assembling/astraconic_suite_kit"
      );
    net.minecraft.resources.ResourceLocation mk4RecipeId =
      net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
        aestastel.coraconic.CoraconicTech.MODID,
        "instrument_assembling/damage_boost_module_4"
      );
    net.minecraft.resources.ResourceLocation mulMk4RecipeId =
      net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
        aestastel.coraconic.CoraconicTech.MODID,
        "instrument_assembling/damage_multiplier_module_4"
      );
    helper.assertTrue(
      helper.getLevel().getRecipeManager().byKey(recipeId).isPresent() &&
        helper.getLevel().getRecipeManager().byKey(mk4RecipeId).isPresent() &&
        helper.getLevel().getRecipeManager().byKey(mulMk4RecipeId).isPresent(),
      "Missing astraconic_suite_kit, damage_boost_module_4, or damage_multiplier_module_4 recipe"
    );
    helper.succeed();
  }
}
