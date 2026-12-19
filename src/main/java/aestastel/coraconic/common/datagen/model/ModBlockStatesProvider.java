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
import aestastel.coraconic.common.block.EnergyStorageUnitBlock;
import aestastel.coraconic.common.block.EnergyStorageUnitCreativeBlock;
import aestastel.coraconic.common.block.FluidStorageUnitBlock;
import aestastel.coraconic.common.block.FluidStorageUnitCreativeBlock;
import aestastel.coraconic.common.block.HeatGeneratorBlock;
import aestastel.coraconic.common.block.ModBlocks;
import aestastel.coraconic.common.block.mining.ActiveMinerBlock;
import aestastel.coraconic.common.block.mining.ActiveMinerPartBlock;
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

      // 主动采矿机（Phase 1-2 占位方块状态，将在 Phase 4 替换为 18 格拼装静态模型）。
      // Active Miner (Phase 1-2 placeholder blockstate; Phase 4 replaces with 18-part models).
      if (blockObject instanceof ActiveMinerBlock) {
        ResourceLocation front = modLoc("block/ascendant_crushing_machine_front");
        horizontalBlock(
          blockObject,
          models()
            .cube(
              path,
              modLoc("block/ascendant_machine_bottom"),
              modLoc("block/ascendant_machine_top"),
              front,
              modLoc("block/ascendant_machine_back"),
              modLoc("block/ascendant_machine_left"),
              modLoc("block/ascendant_machine_right")
            )
            .texture("particle", front)
        );
        continue;
      }
      if (blockObject instanceof ActiveMinerPartBlock) {
        ModelFile partModel = models()
          .getBuilder(path)
          .texture("particle", modLoc("block/ascendant_machine_back"));
        simpleBlock(blockObject, partModel);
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
    if (path.startsWith("heat_generator_")) {
      return modLoc("block/" + tierPrefix + "_heat_generator_front");
    }
    if (path.startsWith("solar_generator_")) {
      return modLoc("block/" + tierPrefix + "_solar_generator_front");
    }
    if (path.startsWith("geomagnetic_generator_")) {
      return modLoc("block/" + tierPrefix + "_geomagnetic_generator_front");
    }
    return modLoc("block/" + tierPrefix + "_smelting_metallurgy_furnace_front");
  }
}
