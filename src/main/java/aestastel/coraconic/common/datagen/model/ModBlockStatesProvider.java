/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.datagen.model;

import aestastel.coraconic.CoraconicTech;
import aestastel.coraconic.common.block.CabinetItemStorageUnitBlock;
import aestastel.coraconic.common.block.EnergyStorageUnitBlock;
import aestastel.coraconic.common.block.EnergyStorageUnitCreativeBlock;
import aestastel.coraconic.common.block.FluidExtractionPumpBlock;
import aestastel.coraconic.common.block.FluidStorageUnitBlock;
import aestastel.coraconic.common.block.FluidStorageUnitCreativeBlock;
import aestastel.coraconic.common.block.HeatGeneratorBlock;
import aestastel.coraconic.common.block.ModBlocks;
import aestastel.coraconic.common.block.ModLayeredCauldronBlock;
import aestastel.coraconic.common.block.SystemInstallerBlock;
import aestastel.coraconic.common.block.TimeConverterBlock;
import aestastel.coraconic.common.block.WeatherConverterBlock;
import aestastel.coraconic.common.block.mining.ActiveMinerBlock;
import aestastel.coraconic.common.block.mining.ActiveMinerPartBlock;
import aestastel.coraconic.common.block.mining.ChunkDestroyerBlock;
import aestastel.coraconic.common.block.mining.ChunkDestroyerPartBlock;
import aestastel.coraconic.common.block.mining.RangeBoundaryBlock;
import aestastel.coraconic.common.block.mining.VoidExtractorCoreBlock;
import aestastel.coraconic.common.block.reactor.ReactorFuelRodBlock;
import aestastel.coraconic.common.block.reactor.ResonanceReactorControllerBlock;
import aestastel.coraconic.common.block.reactor.ResonanceReactorGlassBlock;
import aestastel.coraconic.common.mining.active.ActiveMinerGeometry;
import aestastel.coraconic.common.mining.active.ActiveMinerGeometry.BoxDef;
import aestastel.coraconic.common.mining.active.ActiveMinerStructure;
import aestastel.coraconic.common.mining.active.ActiveMinerStructure.PartDefinition;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import aestastel.coraconic.common.block.transfer.AbstractFloatingTransferNodeBlock;
import aestastel.coraconic.common.block.transfer.AbstractTransferNodeBlock;
import aestastel.coraconic.common.block.transfer.TransferTerminalBlock;
import aestastel.coraconic.common.machine.MachineTier;
import aestastel.coraconic.common.machine.TieredMachine;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * 方块状态与方块模型生成器：为已注册方块生成方块状态与模型资源。
 *
 * <p>Block state and block model provider: generates block state and model resources
 * for registered blocks.
 */
public class ModBlockStatesProvider extends BlockStateProvider {

  public ModBlockStatesProvider(
    PackOutput output,
    ExistingFileHelper exFileHelper
  ) {
    super(output, CoraconicTech.MODID, exFileHelper);
  }

  /**
   * 遍历模组方块注册表并生成方块状态与模型。
   *
   * <p>Iterates the mod block registry and generates block states and models.
   */
  @Override
  protected void registerStatesAndModels() {
    for (DeferredHolder<
      Block,
      ? extends Block
    > block : ModBlocks.BLOCK.getEntries()) {
      // 三个物品存储单元使用手写模型，跳过自动生成以免覆盖。
      // All three item storage units use hand-authored models; skip datagen.
      Block blockObject = block.get();
      if (
        blockObject == ModBlocks.ITEM_STORAGE_UNIT_PRIMITIVE.get() ||
        blockObject == ModBlocks.ITEM_STORAGE_UNIT_ENHANCED.get() ||
        blockObject == ModBlocks.ITEM_STORAGE_UNIT_ASCENDANT.get() ||
        blockObject == ModBlocks.ITEM_STORAGE_UNIT_SUPERIOR.get()
      ) {
        continue;
      }

      String path = BuiltInRegistries.BLOCK.getKey(blockObject).getPath();

      if (blockObject instanceof LiquidBlock) {
        simpleBlock(
          blockObject,
          models().getBuilder(path).texture("particle", mcLoc("block/water_still"))
        );
        continue;
      }

      if (blockObject instanceof ModLayeredCauldronBlock) {
        ModelFile[] levelModels = new ModelFile[ModLayeredCauldronBlock.MAX_LEVEL];
        for (int lvl = ModLayeredCauldronBlock.MIN_LEVEL; lvl <= ModLayeredCauldronBlock.MAX_LEVEL; lvl++) {
          int contentY = 3 + 3 * lvl;
          levelModels[lvl - 1] = buildFluidCauldronModel(
            path + "_level" + lvl,
            contentY
          );
        }
        getVariantBuilder(blockObject).forAllStates(state ->
          ConfiguredModel.builder()
            .modelFile(levelModels[state.getValue(ModLayeredCauldronBlock.LEVEL) - 1])
            .build()
        );
        continue;
      }

      // 能量与流体存储单元使用与物品存储单元同构的凹槽立体框架手写模型，并支持水平朝向。
      // Energy and fluid storage units reference their hand-authored recessed-frame models with horizontal facing.
      if (
        blockObject instanceof EnergyStorageUnitBlock ||
        blockObject instanceof FluidStorageUnitBlock
      ) {
        horizontalBlock(
          blockObject,
          models().getExistingFile(modLoc("block/" + path))
        );
        continue;
      }

      // 物品箱柜式存储单元支持 6 向朝向（正面面向玩家放置，含朝上与朝下）。
      if (blockObject instanceof CabinetItemStorageUnitBlock) {
        ModelFile cabinetModel = models().getExistingFile(
          modLoc("block/" + path)
        );
        getVariantBuilder(blockObject).forAllStates(state -> {
          Direction facing = state.getValue(CabinetItemStorageUnitBlock.FACING);
          int xRot = switch (facing) {
            case UP -> 270;
            case DOWN -> 90;
            default -> 0;
          };
          int yRot = switch (facing) {
            case NORTH -> 0;
            case EAST -> 90;
            case SOUTH, UP, DOWN -> 180;
            case WEST -> 270;
          };
          return ConfiguredModel.builder()
            .modelFile(cabinetModel)
            .rotationX(xRot)
            .rotationY(yRot)
            .build();
        });
        continue;
      }

      if (blockObject instanceof FluidExtractionPumpBlock) {
        ModelFile baseModel = models().getExistingFile(
          modLoc("block/fluid_extraction_pump")
        );
        ModelFile strutModel = models().getExistingFile(
          modLoc("block/fluid_extraction_pump_strut")
        );
        var multipart = getMultipartBuilder(blockObject)
          .part()
          .modelFile(baseModel)
          .addModel()
          .end();
        for (Direction dir : Direction.Plane.HORIZONTAL) {
          int yRot = switch (dir) {
            case NORTH -> 0;
            case EAST -> 90;
            case SOUTH -> 180;
            case WEST -> 270;
            default -> 0;
          };
          multipart
            .part()
            .modelFile(strutModel)
            .rotationY(yRot)
            .addModel()
            .condition(FluidExtractionPumpBlock.HORIZONTAL_STRUTS.get(dir), true)
            .end();
        }
        continue;
      }

      if (blockObject instanceof FluidStorageUnitCreativeBlock) {
        simpleBlock(
          blockObject,
          models().getExistingFile(modLoc("block/fluid_storage_unit_creative"))
        );
        continue;
      }

      if (blockObject instanceof EnergyStorageUnitCreativeBlock) {
        ModelFile emptyModel = models().getExistingFile(
          modLoc("block/energy_storage_unit_creative_empty")
        );
        ModelFile fullModel = models().getExistingFile(
          modLoc("block/energy_storage_unit_creative_full")
        );
        getVariantBuilder(blockObject).forAllStates(state ->
          ConfiguredModel.builder()
            .modelFile(
              state.getValue(EnergyStorageUnitCreativeBlock.FULL)
                ? fullModel
                : emptyModel
            )
            .build()
        );
        continue;
      }

      if (blockObject instanceof AbstractTransferNodeBlock transferNode) {
        ModelFile nodeModel = models()
          .withExistingParent(
            path,
            modLoc("block/transfer_" + transferNode.role().id() + "_base")
          )
          .texture(
            "shell",
            modLoc("block/transfer_shell_" + transferNode.tier().id())
          )
          .texture(
            "core",
            modLoc("block/transfer_core_" + transferNode.transferType().id())
          )
          .texture(
            "trim",
            modLoc("block/transfer_trim_" + transferNode.role().id())
          )
          .texture(
            "particle",
            modLoc("block/transfer_core_" + transferNode.transferType().id())
          );
        if (blockObject instanceof TransferTerminalBlock) {
          getVariantBuilder(blockObject).forAllStates(state -> {
            Direction facing = state.getValue(TransferTerminalBlock.FACING);
            int xRot = switch (facing) {
              case UP -> 0;
              case DOWN -> 180;
              case NORTH, SOUTH, WEST, EAST -> 90;
            };
            int yRot = switch (facing) {
              case UP, DOWN, NORTH -> 0;
              case EAST -> 90;
              case SOUTH -> 180;
              case WEST -> 270;
            };
            return ConfiguredModel.builder()
              .modelFile(nodeModel)
              .rotationX(xRot)
              .rotationY(yRot)
              .build();
          });
          continue;
        }
        if (blockObject instanceof AbstractFloatingTransferNodeBlock) {
          ModelFile strutModel = models()
            .withExistingParent(
              path + "_strut",
              modLoc("block/transfer_node_strut_base")
            )
            .texture(
              "shell",
              modLoc("block/transfer_shell_" + transferNode.tier().id())
            )
            .texture(
              "trim",
              modLoc("block/transfer_trim_" + transferNode.role().id())
            )
            .texture(
              "particle",
              modLoc("block/transfer_core_" + transferNode.transferType().id())
            );
          var multipart = getMultipartBuilder(blockObject)
            .part()
            .modelFile(nodeModel)
            .addModel()
            .end();
          for (Direction dir : Direction.values()) {
            int xRot = switch (dir) {
              case DOWN -> 0;
              case UP -> 180;
              case NORTH, SOUTH, WEST, EAST -> 90;
            };
            int yRot = switch (dir) {
              case DOWN, UP, SOUTH -> 0;
              case WEST -> 90;
              case NORTH -> 180;
              case EAST -> 270;
            };
            multipart
              .part()
              .modelFile(strutModel)
              .rotationX(xRot)
              .rotationY(yRot)
              .addModel()
              .condition(
                AbstractFloatingTransferNodeBlock.STRUT_PROPERTIES.get(dir),
                true
              )
              .end();
          }
          continue;
        }
        simpleBlock(blockObject, nodeModel);
        continue;
      }

      // 加工机器与发电机支持水平朝向，全等级（primitive/enhanced/ascendant/superior）均使用专属等级贴图。
      // 加工机器共用等级五面 + 专属正面；发电机拥有各自专属立面（热力保留公共 bottom；太阳能差分 top；地磁差分 bottom）。
      // Processing machines and generators use horizontal facing with dedicated textures for all
      // four tiers. Processing machines share tier chassis faces + dedicated front; generators
      // use dedicated side faces plus solar top and geomagnetic bottom variants.
      if (blockObject instanceof TieredMachine tieredMachine) {
        String tierPrefix = resolveTierTexturePrefix(tieredMachine.tier());
        ResourceLocation top = resolveMachineTopTexture(path, tierPrefix);
        ResourceLocation bottom = resolveMachineBottomTexture(path, tierPrefix);
        ResourceLocation front = resolveMachineFrontTexture(path, tierPrefix);
        ResourceLocation back = resolveMachineSideTexture(
          path,
          tierPrefix,
          "back"
        );
        ResourceLocation left = resolveMachineSideTexture(
          path,
          tierPrefix,
          "left"
        );
        ResourceLocation right = resolveMachineSideTexture(
          path,
          tierPrefix,
          "right"
        );
        if (blockObject instanceof HeatGeneratorBlock) {
          ModelFile idleModel = models()
            .cube(path, bottom, top, front, back, left, right)
            .texture("particle", front);
          ResourceLocation topOn = modLoc(
            "block/" + tierPrefix + "_heat_generator_top_on"
          );
          ResourceLocation frontOn = modLoc(
            "block/" + tierPrefix + "_heat_generator_front_on"
          );
          ResourceLocation backOn = modLoc(
            "block/" + tierPrefix + "_heat_generator_back_on"
          );
          ResourceLocation leftOn = modLoc(
            "block/" + tierPrefix + "_heat_generator_left_on"
          );
          ResourceLocation rightOn = modLoc(
            "block/" + tierPrefix + "_heat_generator_right_on"
          );
          ModelFile litModel = models()
            .cube(path + "_on", bottom, topOn, frontOn, backOn, leftOn, rightOn)
            .texture("particle", frontOn);
          getVariantBuilder(blockObject).forAllStates(state -> {
            Direction facing = state.getValue(HeatGeneratorBlock.FACING);
            boolean lit = state.getValue(HeatGeneratorBlock.LIT);
            return ConfiguredModel.builder()
              .modelFile(lit ? litModel : idleModel)
              .rotationY(((int) facing.toYRot() + 180) % 360)
              .build();
          });
          continue;
        }
        horizontalBlock(
          blockObject,
          models()
            .cube(path, bottom, top, front, back, left, right)
            .texture("particle", front)
        );
        continue;
      }

      // 黄昏花使用交叉模型与 cutout 透明通道渲染；盆栽变体复用花朵贴图。
      // Dusk flower uses a cutout cross model; its potted variant reuses the flower texture.
      if (blockObject == ModBlocks.DUSK_FLOWER.get()) {
        simpleBlock(
          blockObject,
          models()
            .cross(path, modLoc("block/" + path))
            .renderType("cutout")
        );
        continue;
      }
      if (blockObject == ModBlocks.POTTED_DUSK_FLOWER.get()) {
        simpleBlock(
          blockObject,
          models()
            .flowerPotCross(path, modLoc("block/dusk_flower"))
            .renderType("cutout")
        );
        continue;
      }

      // 主动采矿机：18 格拼装静态模型（主核 + 17 个部位，内部接触面已精确剔除/裁切，外边界面启用 cullface）。
      // Active Miner: 18-part static multiblock models with internal contact face culling and outer cullfaces.
      if (blockObject instanceof ActiveMinerBlock) {
        horizontalBlock(
          blockObject,
          buildActiveMinerMasterModel(path, "multiblock/active_miner")
        );
        continue;
      }
      if (blockObject instanceof ActiveMinerPartBlock) {
        ModelFile[] partModels = new ModelFile[ActiveMinerStructure.PART_COUNT];
        for (PartDefinition def : ActiveMinerStructure.parts()) {
          partModels[def.index()] = buildActiveMinerPartModel(
            "active_miner_part_" + def.index(),
            "multiblock/active_miner",
            def
          );
        }
        getVariantBuilder(blockObject).forAllStates(state -> {
          Direction facing = state.getValue(ActiveMinerPartBlock.FACING);
          int partIdx = state.getValue(ActiveMinerPartBlock.PART_INDEX);
          return ConfiguredModel.builder()
            .modelFile(partModels[partIdx])
            .rotationY(((int) facing.toYRot() + 180) % 360)
            .build();
        });
        continue;
      }

      // 区块破坏器：18 格拼装重型工业静态模型（复用 3×2×3 骨架与专属重装贴图）
      if (blockObject instanceof ChunkDestroyerBlock) {
        horizontalBlock(
          blockObject,
          buildActiveMinerMasterModel(path, "multiblock/chunk_destroyer")
        );
        continue;
      }
      if (blockObject instanceof ChunkDestroyerPartBlock) {
        ModelFile[] partModels = new ModelFile[ActiveMinerStructure.PART_COUNT];
        for (PartDefinition def : ActiveMinerStructure.parts()) {
          partModels[def.index()] = buildActiveMinerPartModel(
            "chunk_destroyer_part_" + def.index(),
            "multiblock/chunk_destroyer",
            def
          );
        }
        getVariantBuilder(blockObject).forAllStates(state -> {
          Direction facing = state.getValue(ChunkDestroyerPartBlock.FACING);
          int partIdx = state.getValue(ChunkDestroyerPartBlock.PART_INDEX);
          return ConfiguredModel.builder()
            .modelFile(partModels[partIdx])
            .rotationY(((int) facing.toYRot() + 180) % 360)
            .build();
        });
        continue;
      }

      // 范围边界：四向连接栅栏模型 + 淡绿色半透明条纹贴图
      if (blockObject instanceof RangeBoundaryBlock) {
        ResourceLocation tex = modLoc("block/range_boundary");
        ModelFile post = models()
          .withExistingParent("range_boundary_post", mcLoc("block/fence_post"))
          .texture("texture", tex)
          .renderType("translucent");
        ModelFile side = models()
          .withExistingParent("range_boundary_side", mcLoc("block/fence_side"))
          .texture("texture", tex)
          .renderType("translucent");
        getMultipartBuilder(blockObject)
          .part()
          .modelFile(post)
          .addModel()
          .end()
          .part()
          .modelFile(side)
          .uvLock(true)
          .addModel()
          .condition(RangeBoundaryBlock.NORTH, true)
          .end()
          .part()
          .modelFile(side)
          .rotationY(90)
          .uvLock(true)
          .addModel()
          .condition(RangeBoundaryBlock.EAST, true)
          .end()
          .part()
          .modelFile(side)
          .rotationY(180)
          .uvLock(true)
          .addModel()
          .condition(RangeBoundaryBlock.SOUTH, true)
          .end()
          .part()
          .modelFile(side)
          .rotationY(270)
          .uvLock(true)
          .addModel()
          .condition(RangeBoundaryBlock.WEST, true)
          .end();
        continue;
      }

      if (blockObject instanceof VoidExtractorCoreBlock coreBlock) {
        String tierId = coreBlock.getProfile().id();
        String base = "block/void_extractor_core_" + tierId;
        ResourceLocation frontIdle = modLoc(base + "_front");
        ResourceLocation sideIdle = modLoc(base + "_side");
        ResourceLocation topIdle = modLoc(base + "_top");
        ResourceLocation bottomIdle = modLoc(base + "_bottom");
        ResourceLocation frontActive = modLoc(base + "_front_active");
        ResourceLocation sideActive = modLoc(base + "_side_active");
        ResourceLocation topActive = modLoc(base + "_top_active");
        ResourceLocation bottomActive = modLoc(base + "_bottom_active");
        // cube(name, down, up, north, south, east, west)：仅绕 Y 轴旋转，底面发射透镜始终朝向 Direction.DOWN
        ModelFile idleModel = models()
          .cube(path, bottomIdle, topIdle, frontIdle, sideIdle, sideIdle, sideIdle)
          .texture("particle", frontIdle);
        ModelFile activeModel = models()
          .cube(
            path + "_active",
            bottomActive,
            topActive,
            frontActive,
            sideActive,
            sideActive,
            sideActive
          )
          .texture("particle", frontActive);
        getVariantBuilder(blockObject).forAllStates(state -> {
          Direction facing = state.getValue(VoidExtractorCoreBlock.FACING);
          boolean active = state.getValue(VoidExtractorCoreBlock.ACTIVE);
          return ConfiguredModel.builder()
            .modelFile(active ? activeModel : idleModel)
            .rotationY(((int) facing.toYRot() + 180) % 360)
            .build();
        });
        continue;
      }

      if (blockObject instanceof SystemInstallerBlock) {
        ResourceLocation front = modLoc("block/system_installer_front");
        ResourceLocation side = modLoc("block/system_installer_side");
        ResourceLocation top = modLoc("block/system_installer_top");
        ResourceLocation bottom = modLoc("block/system_installer_bottom");
        ModelFile model = models()
          .cube(path, bottom, top, front, side, side, side)
          .texture("particle", front);
        getVariantBuilder(blockObject).forAllStates(state -> {
          Direction facing = state.getValue(SystemInstallerBlock.FACING);
          return ConfiguredModel.builder()
            .modelFile(model)
            .rotationY(((int) facing.toYRot() + 180) % 360)
            .build();
        });
        continue;
      }

      if (blockObject instanceof TimeConverterBlock) {
        ResourceLocation front = modLoc("block/time_converter_front");
        ResourceLocation side = modLoc("block/time_converter_side");
        ResourceLocation top = modLoc("block/time_converter_top");
        ResourceLocation bottom = modLoc("block/time_converter_bottom");
        ModelFile model = models()
          .cube(path, bottom, top, front, side, side, side)
          .texture("particle", front);
        getVariantBuilder(blockObject).forAllStates(state -> {
          Direction facing = state.getValue(TimeConverterBlock.FACING);
          return ConfiguredModel.builder()
            .modelFile(model)
            .rotationY(((int) facing.toYRot() + 180) % 360)
            .build();
        });
        continue;
      }

      if (blockObject instanceof WeatherConverterBlock) {
        ResourceLocation front = modLoc("block/weather_converter_front");
        ResourceLocation side = modLoc("block/weather_converter_side");
        ResourceLocation top = modLoc("block/weather_converter_top");
        ResourceLocation bottom = modLoc("block/weather_converter_bottom");
        ModelFile model = models()
          .cube(path, bottom, top, front, side, side, side)
          .texture("particle", front);
        getVariantBuilder(blockObject).forAllStates(state -> {
          Direction facing = state.getValue(WeatherConverterBlock.FACING);
          return ConfiguredModel.builder()
            .modelFile(model)
            .rotationY(((int) facing.toYRot() + 180) % 360)
            .build();
        });
        continue;
      }

      if (
        blockObject
          instanceof aestastel.coraconic.common.block.fusion.SingularityReactorControllerBlock
      ) {
        ResourceLocation sideTex = modLoc("block/magnetic_containment_ring");
        ResourceLocation frontTex = modLoc(
          "block/singularity_reactor_controller_front"
        );
        ModelFile ctrlModel = models()
          .cube(path, sideTex, sideTex, frontTex, sideTex, sideTex, sideTex)
          .texture("particle", frontTex);
        getVariantBuilder(blockObject).forAllStates(state -> {
          Direction facing = state.getValue(
            aestastel.coraconic.common.block.fusion.SingularityReactorControllerBlock.FACING
          );
          return ConfiguredModel.builder()
            .modelFile(ctrlModel)
            .rotationY(((int) facing.toYRot() + 180) % 360)
            .build();
        });
        continue;
      }

      if (blockObject instanceof ResonanceReactorControllerBlock controller) {
        String frontBase = controller.getTier().isAdvanced()
          ? "block/advanced_resonance_reactor_controller_front"
          : "block/resonance_reactor_controller_front";
        ResourceLocation casing = modLoc("block/resonance_reactor_casing");
        ResourceLocation frontIdle = modLoc(frontBase);
        ResourceLocation frontActive = modLoc(frontBase + "_active");
        ModelFile idleModel = models()
          .cube(path, casing, casing, frontIdle, casing, casing, casing)
          .texture("particle", frontIdle);
        ModelFile activeModel = models()
          .cube(
            path + "_active",
            casing,
            casing,
            frontActive,
            casing,
            casing,
            casing
          )
          .texture("particle", frontActive);
        getVariantBuilder(blockObject).forAllStates(state -> {
          Direction facing = state.getValue(
            ResonanceReactorControllerBlock.FACING
          );
          boolean active = state.getValue(
            ResonanceReactorControllerBlock.ACTIVE
          );
          return ConfiguredModel.builder()
            .modelFile(active ? activeModel : idleModel)
            .rotationY(((int) facing.toYRot() + 180) % 360)
            .build();
        });
        continue;
      }

      if (blockObject instanceof ResonanceReactorGlassBlock) {
        simpleBlock(
          blockObject,
          models()
            .cubeAll(path, modLoc("block/" + path))
            .renderType("translucent")
        );
        continue;
      }

      if (blockObject instanceof ReactorFuelRodBlock) {
        ResourceLocation cap = modLoc("block/reactor_control_rod");
        ModelFile unlit = models()
          .withExistingParent(path, mcLoc("block/block"))
          .texture("side", modLoc("block/reactor_fuel_rod"))
          .texture("cap", cap)
          .texture("particle", modLoc("block/reactor_fuel_rod"))
          .element()
          .from(3, 0, 3)
          .to(13, 16, 13)
          .allFaces((dir, builder) ->
            builder.texture(dir.getAxis().isVertical() ? "#cap" : "#side")
          )
          .end();
        ModelFile lit = models()
          .withExistingParent(path + "_lit", mcLoc("block/block"))
          .texture("side", modLoc("block/reactor_fuel_rod_lit"))
          .texture("cap", cap)
          .texture("particle", modLoc("block/reactor_fuel_rod_lit"))
          .element()
          .from(3, 0, 3)
          .to(13, 16, 13)
          .allFaces((dir, builder) ->
            builder.texture(dir.getAxis().isVertical() ? "#cap" : "#side")
          )
          .end();
        getVariantBuilder(blockObject).forAllStates(state ->
          ConfiguredModel.builder()
            .modelFile(state.getValue(ReactorFuelRodBlock.LIT) ? lit : unlit)
            .build()
        );
        continue;
      }

      simpleBlock(blockObject);
    }
  }

  /**
   * 解析机器或发电机等级对应的贴图前缀（{@code primitive/enhanced/ascendant/superior}）。
   *
   * <p>Resolves the texture tier prefix across all four tiers
   * ({@code primitive/enhanced/ascendant/superior}).
   */
  private String resolveTierTexturePrefix(MachineTier tier) {
    return switch (tier) {
      case PRIMITIVE -> "primitive";
      case ENHANCED -> "enhanced";
      case ASCENDANT -> "ascendant";
      case SUPERIOR -> "superior";
    };
  }

  /**
   * 解析顶面贴图：太阳能发电机使用专属光伏顶面，地磁发电机使用专属磁感应线圈顶面，
   * 其余机器与热力发电机共用等级顶面。
   *
   * <p>Resolves the top face texture: solar generators use a dedicated panel top,
   * geomagnetic generators use a dedicated coil top, and all others share the tier top.
   */
  private ResourceLocation resolveMachineTopTexture(
    String path,
    String tierPrefix
  ) {
    if (path.startsWith("heat_generator_")) {
      return modLoc("block/" + tierPrefix + "_heat_generator_top");
    }
    if (path.startsWith("solar_generator_")) {
      return modLoc("block/" + tierPrefix + "_solar_generator_top");
    }
    if (path.startsWith("geomagnetic_generator_")) {
      return modLoc("block/" + tierPrefix + "_geomagnetic_generator_top");
    }
    return modLoc("block/" + tierPrefix + "_machine_top");
  }

  /**
   * 解析底面贴图：地磁发电机使用专属磁感应底面，其余机器与发电机共用等级底面。
   *
   * <p>Resolves the bottom face texture: geomagnetic generators use a dedicated coil
   * bottom; all other machines and generators share the tier bottom texture.
   */
  private ResourceLocation resolveMachineBottomTexture(
    String path,
    String tierPrefix
  ) {
    if (path.startsWith("geomagnetic_generator_")) {
      return modLoc("block/" + tierPrefix + "_geomagnetic_generator_bottom");
    }
    return modLoc("block/" + tierPrefix + "_machine_bottom");
  }

  /**
   * 解析背面/左面/右面贴图：三类发电机使用各自专属立面，加工机器共用等级机箱侧面。
   *
   * <p>Resolves back/left/right textures: each generator family uses its dedicated
   * vertical faces, while processing machines share the tier chassis side faces.
   */
  private ResourceLocation resolveMachineSideTexture(
    String path,
    String tierPrefix,
    String face
  ) {
    if (path.startsWith("heat_generator_")) {
      return modLoc("block/" + tierPrefix + "_heat_generator_" + face);
    }
    if (path.startsWith("solar_generator_")) {
      return modLoc("block/" + tierPrefix + "_solar_generator_" + face);
    }
    if (path.startsWith("geomagnetic_generator_")) {
      return modLoc("block/" + tierPrefix + "_geomagnetic_generator_" + face);
    }
    return modLoc("block/" + tierPrefix + "_machine_" + face);
  }

  /**
   * 按机器或发电机系列与等级前缀解析专属正面贴图。
   *
   * <p>Resolves the dedicated front texture for a machine or generator family and tier.
   */
  private ResourceLocation resolveMachineFrontTexture(
    String path,
    String tierPrefix
  ) {
    if (path.startsWith("alloying_furnace_")) {
      return modLoc("block/" + tierPrefix + "_alloying_furnace_front");
    }
    if (path.startsWith("resonance_crystallizing_machine_")) {
      return modLoc(
        "block/" + tierPrefix + "_resonance_crystallizing_machine_front"
      );
    }
    if (path.startsWith("fluid_crystallizing_machine_")) {
      return modLoc(
        "block/" + tierPrefix + "_fluid_crystallizing_machine_front"
      );
    }
    if (path.startsWith("solid_liquefier_")) {
      return modLoc("block/" + tierPrefix + "_solid_liquefier_front");
    }
    if (path.startsWith("smelting_metallurgy_furnace_")) {
      return modLoc(
        "block/" + tierPrefix + "_smelting_metallurgy_furnace_front"
      );
    }
    if (path.startsWith("instrument_assembling_machine_")) {
      return modLoc(
        "block/" + tierPrefix + "_instrument_assembling_machine_front"
      );
    }
    if (path.startsWith("circuit_etching_machine_")) {
      return modLoc("block/" + tierPrefix + "_circuit_etching_machine_front");
    }
    if (path.startsWith("crushing_machine_")) {
      return modLoc("block/" + tierPrefix + "_crushing_machine_front");
    }
    if (path.startsWith("extraction_separator_")) {
      return modLoc("block/" + tierPrefix + "_extraction_separator_front");
    }
    if (path.startsWith("heat_generator_")) {
      return modLoc("block/" + tierPrefix + "_heat_generator_front");
    }
    if (path.startsWith("solar_generator_")) {
      return modLoc("block/" + tierPrefix + "_solar_generator_front");
    }
    if (path.startsWith("geomagnetic_generator_")) {
      return modLoc("block/" + tierPrefix + "_geomagnetic_generator_front");
    }
    if (path.equals("element_transmutation_machine")) {
      return modLoc("block/element_transmutation_machine_front");
    }
    if (path.equals("neutrino_capturer")) {
      return modLoc("block/neutrino_capturer_front");
    }
    return modLoc("block/" + tierPrefix + "_smelting_metallurgy_furnace_front");
  }

  private ModelFile buildFluidCauldronModel(String name, int contentY) {
    var b = models()
      .withExistingParent(name, mcLoc("block/block"))
      .renderType("translucent")
      .texture("particle", mcLoc("block/cauldron_side"))
      .texture("top", mcLoc("block/cauldron_top"))
      .texture("bottom", mcLoc("block/cauldron_bottom"))
      .texture("side", mcLoc("block/cauldron_side"))
      .texture("inside", mcLoc("block/cauldron_inner"))
      .texture("content", mcLoc("block/water_still"));

    // 底部内板
    b.element()
      .from(2, 3, 2)
      .to(14, 4, 14)
      .face(Direction.UP).texture("#inside").end()
      .face(Direction.DOWN).texture("#bottom").end()
      .end();

    // 四周锅壁（对齐原版 cauldron.json 几何）
    b.element()
      .from(0, 3, 0)
      .to(16, 16, 2)
      .face(Direction.NORTH).texture("#side").cullface(Direction.NORTH).end()
      .face(Direction.SOUTH).texture("#inside").end()
      .face(Direction.WEST).texture("#side").cullface(Direction.WEST).end()
      .face(Direction.EAST).texture("#side").cullface(Direction.EAST).end()
      .face(Direction.UP).texture("#top").cullface(Direction.UP).end()
      .face(Direction.DOWN).texture("#bottom").end()
      .end();
    b.element()
      .from(0, 3, 14)
      .to(16, 16, 16)
      .face(Direction.NORTH).texture("#inside").end()
      .face(Direction.SOUTH).texture("#side").cullface(Direction.SOUTH).end()
      .face(Direction.WEST).texture("#side").cullface(Direction.WEST).end()
      .face(Direction.EAST).texture("#side").cullface(Direction.EAST).end()
      .face(Direction.UP).texture("#top").cullface(Direction.UP).end()
      .face(Direction.DOWN).texture("#bottom").end()
      .end();
    b.element()
      .from(0, 3, 2)
      .to(2, 16, 14)
      .face(Direction.WEST).texture("#side").cullface(Direction.WEST).end()
      .face(Direction.EAST).texture("#inside").end()
      .face(Direction.UP).texture("#top").cullface(Direction.UP).end()
      .face(Direction.DOWN).texture("#bottom").end()
      .end();
    b.element()
      .from(14, 3, 2)
      .to(16, 16, 14)
      .face(Direction.WEST).texture("#inside").end()
      .face(Direction.EAST).texture("#side").cullface(Direction.EAST).end()
      .face(Direction.UP).texture("#top").cullface(Direction.UP).end()
      .face(Direction.DOWN).texture("#bottom").end()
      .end();

    // 四个锅脚
    int[][] feet = {
      { 0, 0, 0, 4, 3, 2 },
      { 0, 0, 2, 2, 3, 4 },
      { 12, 0, 0, 16, 3, 2 },
      { 14, 0, 2, 16, 3, 4 },
      { 0, 0, 14, 4, 3, 16 },
      { 0, 0, 12, 2, 3, 14 },
      { 12, 0, 14, 16, 3, 16 },
      { 14, 0, 12, 16, 3, 14 },
    };
    for (int[] f : feet) {
      b.element()
        .from(f[0], f[1], f[2])
        .to(f[3], f[4], f[5])
        .face(Direction.NORTH).texture("#side").end()
        .face(Direction.SOUTH).texture("#side").end()
        .face(Direction.WEST).texture("#side").end()
        .face(Direction.EAST).texture("#side").end()
        .face(Direction.DOWN).texture("#bottom").cullface(Direction.DOWN).end()
        .end();
    }

    // 内部液面（绑定 tintindex 0，由客户端按流体颜色着色）
    b.element()
      .from(2, contentY, 2)
      .to(14, contentY, 14)
      .face(Direction.UP).texture("#content").tintindex(0).end()
      .end();

    return b;
  }

  private record Rect2i(int u0, int v0, int u1, int v1) {}

  private ModelFile buildActiveMinerMasterModel(
    String name,
    String textureDir
  ) {
    var builder = models()
      .withExistingParent(name, mcLoc("block/block"))
      .texture("particle", modLoc("block/" + textureDir + "/master_front"))
      .texture("front", modLoc("block/" + textureDir + "/master_front"))
      .texture("dark", modLoc("block/" + textureDir + "/chassis_dark"))
      .texture("top", modLoc("block/" + textureDir + "/chassis_top"))
      .texture("bottom", modLoc("block/" + textureDir + "/chassis_bottom"));

    for (BoxDef box : ActiveMinerGeometry.masterBoxes()) {
      emitCulledMinerBox(builder, box, ActiveMinerGeometry.allBoxes());
    }
    return builder;
  }

  private ModelFile buildActiveMinerPartModel(
    String name,
    String textureDir,
    PartDefinition def
  ) {
    var builder = models()
      .withExistingParent(name, mcLoc("block/block"))
      .texture("particle", modLoc("block/" + textureDir + "/chassis_dark"))
      .texture("dark", modLoc("block/" + textureDir + "/chassis_dark"))
      .texture("top", modLoc("block/" + textureDir + "/chassis_top"))
      .texture("bottom", modLoc("block/" + textureDir + "/chassis_bottom"))
      .texture("energy", modLoc("block/" + textureDir + "/energy_port"))
      .texture("item", modLoc("block/" + textureDir + "/item_port"))
      .texture("coil", modLoc("block/" + textureDir + "/vent_coil"))
      .texture("radar", modLoc("block/" + textureDir + "/radar"));

    for (BoxDef box : ActiveMinerGeometry.partBoxes(def.index())) {
      emitCulledMinerBox(builder, box, ActiveMinerGeometry.allBoxes());
    }
    return builder;
  }

  /**
   * 按 18 格全局像素坐标对盒体 6 个面执行精确接触面剔除与 2D 布尔减法裁切：
   * <ul>
   *   <li>被同格兄弟盒或邻格盒完全覆盖的接触面直接省略；</li>
   *   <li>被部分覆盖的接触面拆分为暴露的零厚度面片并保持像素对齐 UV；</li>
   *   <li>位于方块外边界且朝向 {@code 3×2×3} 外部的面自动附加 {@code cullface}。</li>
   * </ul>
   */
  private void emitCulledMinerBox(
    net.neoforged.neoforge.client.model.generators.BlockModelBuilder builder,
    BoxDef box,
    List<BoxDef> allBoxes
  ) {
    Map<Direction, String> unclippedFaces = new EnumMap<>(Direction.class);
    Map<Direction, List<Rect2i>> clippedFaces = new EnumMap<>(Direction.class);

    for (Direction dir : Direction.values()) {
      Rect2i full = faceRectGlobal(box, dir);
      List<Rect2i> visible = new ArrayList<>();
      visible.add(full);

      for (BoxDef other : allBoxes) {
        if (other == box || !touchesOppositeFace(box, other, dir)) {
          continue;
        }
        Rect2i occ = faceRectGlobal(other, dir.getOpposite());
        List<Rect2i> next = new ArrayList<>(visible.size() + 2);
        for (Rect2i r : visible) {
          subtractRect(r, occ, next);
        }
        visible = next;
        if (visible.isEmpty()) {
          break;
        }
      }

      if (visible.isEmpty()) {
        continue;
      }
      if (visible.size() == 1 && visible.get(0).equals(full)) {
        unclippedFaces.put(dir, box.textureFor(dir));
      } else {
        clippedFaces.put(dir, visible);
      }
    }

    if (!unclippedFaces.isEmpty()) {
      var element = builder
        .element()
        .from(box.x0(), box.y0(), box.z0())
        .to(box.x1(), box.y1(), box.z1());
      for (Map.Entry<Direction, String> entry : unclippedFaces.entrySet()) {
        Direction dir = entry.getKey();
        var faceBuilder = element.face(dir).texture("#" + entry.getValue());
        if (shouldAddOuterCullface(box, dir)) {
          faceBuilder.cullface(dir);
        }
        faceBuilder.end();
      }
      element.end();
    }

    int ox = box.localX() * 16;
    int oy = box.localY() * 16;
    int oz = box.localZ() * 16;
    for (Map.Entry<Direction, List<Rect2i>> entry : clippedFaces.entrySet()) {
      Direction dir = entry.getKey();
      String tex = box.textureFor(dir);
      boolean addCull = shouldAddOuterCullface(box, dir);
      for (Rect2i r : entry.getValue()) {
        int fx0, fy0, fz0, fx1, fy1, fz1;
        switch (dir) {
          case NORTH -> {
            fx0 = r.u0() - ox;
            fx1 = r.u1() - ox;
            fy0 = r.v0() - oy;
            fy1 = r.v1() - oy;
            fz0 = box.z0();
            fz1 = box.z0();
          }
          case SOUTH -> {
            fx0 = r.u0() - ox;
            fx1 = r.u1() - ox;
            fy0 = r.v0() - oy;
            fy1 = r.v1() - oy;
            fz0 = box.z1();
            fz1 = box.z1();
          }
          case WEST -> {
            fx0 = box.x0();
            fx1 = box.x0();
            fz0 = r.u0() - oz;
            fz1 = r.u1() - oz;
            fy0 = r.v0() - oy;
            fy1 = r.v1() - oy;
          }
          case EAST -> {
            fx0 = box.x1();
            fx1 = box.x1();
            fz0 = r.u0() - oz;
            fz1 = r.u1() - oz;
            fy0 = r.v0() - oy;
            fy1 = r.v1() - oy;
          }
          case DOWN -> {
            fx0 = r.u0() - ox;
            fx1 = r.u1() - ox;
            fy0 = box.y0();
            fy1 = box.y0();
            fz0 = r.v0() - oz;
            fz1 = r.v1() - oz;
          }
          case UP -> {
            fx0 = r.u0() - ox;
            fx1 = r.u1() - ox;
            fy0 = box.y1();
            fy1 = box.y1();
            fz0 = r.v0() - oz;
            fz1 = r.v1() - oz;
          }
          default -> throw new IllegalStateException("Unexpected direction: " + dir);
        }
        var element = builder.element().from(fx0, fy0, fz0).to(fx1, fy1, fz1);
        var faceBuilder = element.face(dir).texture("#" + tex);
        if (addCull) {
          faceBuilder.cullface(dir);
        }
        faceBuilder.end();
        element.end();
      }
    }
  }

  private static Rect2i faceRectGlobal(BoxDef b, Direction dir) {
    return switch (dir) {
      case NORTH, SOUTH -> new Rect2i(b.gx0(), b.gy0(), b.gx1(), b.gy1());
      case WEST, EAST -> new Rect2i(b.gz0(), b.gy0(), b.gz1(), b.gy1());
      case DOWN, UP -> new Rect2i(b.gx0(), b.gz0(), b.gx1(), b.gz1());
    };
  }

  private static boolean touchesOppositeFace(
    BoxDef box,
    BoxDef other,
    Direction dir
  ) {
    return switch (dir) {
      case NORTH -> other.gz1() == box.gz0();
      case SOUTH -> other.gz0() == box.gz1();
      case WEST -> other.gx1() == box.gx0();
      case EAST -> other.gx0() == box.gx1();
      case DOWN -> other.gy1() == box.gy0();
      case UP -> other.gy0() == box.gy1();
    };
  }

  private static boolean shouldAddOuterCullface(BoxDef box, Direction dir) {
    boolean flush = switch (dir) {
      case NORTH -> box.z0() == 0;
      case SOUTH -> box.z1() == 16;
      case WEST -> box.x0() == 0;
      case EAST -> box.x1() == 16;
      case DOWN -> box.y0() == 0;
      case UP -> box.y1() == 16;
    };
    if (!flush) {
      return false;
    }
    return switch (dir) {
      case NORTH -> box.localZ() == 0;
      case SOUTH -> box.localZ() == 2;
      case WEST -> box.localX() == -1;
      case EAST -> box.localX() == 1;
      case DOWN -> box.localY() == 0;
      case UP -> box.localY() == 1;
    };
  }

  private static void subtractRect(
    Rect2i r,
    Rect2i occ,
    List<Rect2i> out
  ) {
    if (
      r.u1() <= occ.u0() ||
      r.u0() >= occ.u1() ||
      r.v1() <= occ.v0() ||
      r.v0() >= occ.v1()
    ) {
      out.add(r);
      return;
    }
    if (r.v0() < occ.v0()) {
      out.add(new Rect2i(r.u0(), r.v0(), r.u1(), occ.v0()));
    }
    if (occ.v1() < r.v1()) {
      out.add(new Rect2i(r.u0(), occ.v1(), r.u1(), r.v1()));
    }
    int cv0 = Math.max(r.v0(), occ.v0());
    int cv1 = Math.min(r.v1(), occ.v1());
    if (cv0 < cv1) {
      if (r.u0() < occ.u0()) {
        out.add(new Rect2i(r.u0(), cv0, occ.u0(), cv1));
      }
      if (occ.u1() < r.u1()) {
        out.add(new Rect2i(occ.u1(), cv0, r.u1(), cv1));
      }
    }
  }
}
