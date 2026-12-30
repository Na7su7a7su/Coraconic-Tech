/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic;

import aestastel.coraconic.client.renderer.CabinetItemStorageUnitRenderer;
import aestastel.coraconic.client.renderer.CoraconicArmorTrimBakedModel;
import aestastel.coraconic.client.renderer.FluidStorageUnitItemRenderer;
import aestastel.coraconic.client.renderer.FluidStorageUnitRenderer;
import aestastel.coraconic.client.renderer.mining.ActiveMinerItemRenderer;
import aestastel.coraconic.client.renderer.mining.ChunkDestroyerItemRenderer;
import aestastel.coraconic.client.renderer.mining.VoidExtractorBeamRenderer;
import aestastel.coraconic.client.renderer.transfer.TransferTerminalBakedModel;
import aestastel.coraconic.client.screen.generator.GeomagneticGeneratorScreen;
import aestastel.coraconic.client.screen.generator.HeatGeneratorScreen;
import aestastel.coraconic.client.screen.generator.SolarGeneratorScreen;
import aestastel.coraconic.client.screen.machine.ActiveMinerScreen;
import aestastel.coraconic.client.screen.machine.ChunkDestroyerScreen;
import aestastel.coraconic.client.screen.mining.VoidExtractorCoreScreen;
import aestastel.coraconic.client.screen.reactor.ResonanceReactorScreen;
import aestastel.coraconic.client.screen.machine.AlloyingMachineAscendantScreen;
import aestastel.coraconic.client.screen.machine.AlloyingMachineEnhancedScreen;
import aestastel.coraconic.client.screen.machine.CircuitEtchingMachineScreen;
import aestastel.coraconic.client.screen.machine.CrushingMachineScreen;
import aestastel.coraconic.client.screen.machine.ElementTransmutationMachineScreen;
import aestastel.coraconic.client.screen.machine.ExtractionSeparatorScreen;
import aestastel.coraconic.client.screen.machine.FluidCrystallizingMachineScreen;
import aestastel.coraconic.client.screen.machine.FluidExtractionPumpScreen;
import aestastel.coraconic.client.screen.machine.InstrumentAssemblingMachineScreen;
import aestastel.coraconic.client.screen.machine.MultiLineProcessingMachineScreen;
import aestastel.coraconic.client.screen.machine.NeutrinoCapturerScreen;
import aestastel.coraconic.client.screen.machine.ResonanceCrystallizingMachineScreen;
import aestastel.coraconic.client.screen.machine.SmeltingMetallurgyMachineScreen;
import aestastel.coraconic.client.screen.machine.SolidLiquefierScreen;
import aestastel.coraconic.client.screen.machine.SystemInstallerScreen;
import aestastel.coraconic.client.screen.machine.TimeConverterScreen;
import aestastel.coraconic.client.screen.machine.WeatherConverterScreen;
import aestastel.coraconic.client.screen.storage.CabinetItemStorageUnitScreen;
import aestastel.coraconic.client.screen.storage.EnergyStorageUnitScreen;
import aestastel.coraconic.client.screen.storage.FluidStorageUnitScreen;
import aestastel.coraconic.client.screen.storage.ItemStorageUnitScreen;
import aestastel.coraconic.client.screen.transfer.TransferForwarderScreen;
import aestastel.coraconic.client.screen.transfer.TransferTerminalScreen;
import aestastel.coraconic.common.block.ModBlocks;
import aestastel.coraconic.common.block.transfer.TransferTerminalBlock;
import aestastel.coraconic.common.blockentity.ModBlockEntityType;
import aestastel.coraconic.common.fluid.ModFluids;
import aestastel.coraconic.common.item.ModItems;
import aestastel.coraconic.common.menu.ModMenuType;
import aestastel.coraconic.common.transfer.TransferNodeRole;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.model.BakedModelWrapper;

/**
 * 客户端专用入口：保留客户端事件总线与初始化钩子。
 *
 * <p>Client-only entry point: keeps the client event bus and setup hook.
 */
@Mod(value = CoraconicTech.MODID, dist = Dist.CLIENT)
@EventBusSubscriber(modid = CoraconicTech.MODID, value = Dist.CLIENT)
public class CoraconicTechClient {

  /**
   * 客户端初始化钩子。当前只输出初始化日志，后续可在此挂载渲染或界面逻辑。
   *
   * <p>Client setup hook. Currently only logs initialization; rendering or UI
   * logic can be attached here later.
   */
  @SubscribeEvent
  static void onClientSetup(FMLClientSetupEvent event) {
    CoraconicTech.LOGGER.info("Coraconic Tech client initialized");
  }

  @SubscribeEvent
  static void registerBlockEntityRenderers(
    EntityRenderersEvent.RegisterRenderers event
  ) {
    event.registerBlockEntityRenderer(
      ModBlockEntityType.FLUID_STORAGE_UNIT_PRIMITIVE_ENTITY.get(),
      FluidStorageUnitRenderer::new
    );
    event.registerBlockEntityRenderer(
      ModBlockEntityType.FLUID_STORAGE_UNIT_ENHANCED_ENTITY.get(),
      FluidStorageUnitRenderer::new
    );
    event.registerBlockEntityRenderer(
      ModBlockEntityType.FLUID_STORAGE_UNIT_ASCENDANT_ENTITY.get(),
      FluidStorageUnitRenderer::new
    );
    event.registerBlockEntityRenderer(
      ModBlockEntityType.FLUID_STORAGE_UNIT_SUPERIOR_ENTITY.get(),
      FluidStorageUnitRenderer::new
    );
    event.registerBlockEntityRenderer(
      ModBlockEntityType.FLUID_STORAGE_UNIT_CREATIVE_ENTITY.get(),
      FluidStorageUnitRenderer::new
    );
    event.registerBlockEntityRenderer(
      ModBlockEntityType.VOID_EXTRACTOR_CORE_ENTITY.get(),
      VoidExtractorBeamRenderer::new
    );
    event.registerBlockEntityRenderer(
      ModBlockEntityType.CABINET_ITEM_STORAGE_UNIT_PRIMITIVE_ENTITY.get(),
      CabinetItemStorageUnitRenderer::new
    );
    event.registerBlockEntityRenderer(
      ModBlockEntityType.CABINET_ITEM_STORAGE_UNIT_ENHANCED_ENTITY.get(),
      CabinetItemStorageUnitRenderer::new
    );
    event.registerBlockEntityRenderer(
      ModBlockEntityType.CABINET_ITEM_STORAGE_UNIT_ASCENDANT_ENTITY.get(),
      CabinetItemStorageUnitRenderer::new
    );
    event.registerBlockEntityRenderer(
      ModBlockEntityType.CABINET_ITEM_STORAGE_UNIT_SUPERIOR_ENTITY.get(),
      CabinetItemStorageUnitRenderer::new
    );
    event.registerBlockEntityRenderer(
      ModBlockEntityType.CABINET_ITEM_STORAGE_UNIT_CREATIVE_ENTITY.get(),
      CabinetItemStorageUnitRenderer::new
    );
    event.registerBlockEntityRenderer(
      ModBlockEntityType.SINGULARITY_REACTOR_ENTITY.get(),
      aestastel.coraconic.client.renderer.fusion.SingularityReactorRenderer::new
    );
  }

  private static List<Supplier<Item>> fluidStorageUnitItems() {
    return List.of(
      ModBlocks.FLUID_STORAGE_UNIT_PRIMITIVE::asItem,
      ModBlocks.FLUID_STORAGE_UNIT_ENHANCED::asItem,
      ModBlocks.FLUID_STORAGE_UNIT_ASCENDANT::asItem,
      ModBlocks.FLUID_STORAGE_UNIT_SUPERIOR::asItem,
      ModItems.FLUID_STORAGE_UNIT_CREATIVE::get
    );
  }

  /**
   * 为流体存储单元及主动采矿机注册自定义物品渲染扩展：前者绘制内部流体，
   * 后者在物品栏/手持/掉落物/展示框中渲染完整的 3×2×3 多方块模型。
   */
  @SubscribeEvent
  static void registerClientExtensions(RegisterClientExtensionsEvent event) {
    IClientItemExtensions fluidExtensions = new IClientItemExtensions() {
      private BlockEntityWithoutLevelRenderer renderer;

      @Override
      public BlockEntityWithoutLevelRenderer getCustomRenderer() {
        if (this.renderer == null) {
          this.renderer = new FluidStorageUnitItemRenderer();
        }
        return this.renderer;
      }
    };
    for (Supplier<Item> itemSupplier : fluidStorageUnitItems()) {
      event.registerItem(fluidExtensions, itemSupplier.get());
    }

    event.registerItem(
      new IClientItemExtensions() {
        private BlockEntityWithoutLevelRenderer renderer;

        @Override
        public BlockEntityWithoutLevelRenderer getCustomRenderer() {
          if (this.renderer == null) {
            this.renderer = new ActiveMinerItemRenderer();
          }
          return this.renderer;
        }
      },
      ModBlocks.ACTIVE_MINER.asItem()
    );

    event.registerItem(
      new IClientItemExtensions() {
        private ChunkDestroyerItemRenderer renderer;

        @Override
        public BlockEntityWithoutLevelRenderer getCustomRenderer() {
          if (this.renderer == null) {
            this.renderer = new ChunkDestroyerItemRenderer();
          }
          return this.renderer;
        }
      },
      ModBlocks.CHUNK_DESTROYER.asItem()
    );

    event.registerFluidType(
      new IClientFluidTypeExtensions() {
        private static final ResourceLocation STILL =
          ResourceLocation.withDefaultNamespace("block/water_still");
        private static final ResourceLocation FLOWING =
          ResourceLocation.withDefaultNamespace("block/water_flow");

        @Override
        public ResourceLocation getStillTexture() {
          return STILL;
        }

        @Override
        public ResourceLocation getFlowingTexture() {
          return FLOWING;
        }

        @Override
        public int getTintColor() {
          return 0xFFD93BFF;
        }
      },
      ModFluids.DRAGON_BREATH_TYPE.get()
    );

    event.registerFluidType(
      new IClientFluidTypeExtensions() {
        private static final ResourceLocation STILL =
          ResourceLocation.withDefaultNamespace("block/water_still");
        private static final ResourceLocation FLOWING =
          ResourceLocation.withDefaultNamespace("block/water_flow");

        @Override
        public ResourceLocation getStillTexture() {
          return STILL;
        }

        @Override
        public ResourceLocation getFlowingTexture() {
          return FLOWING;
        }

        @Override
        public int getTintColor() {
          return 0xFF28A4FF;
        }
      },
      ModFluids.DUSK_TYPE.get()
    );

    event.registerFluidType(
      new IClientFluidTypeExtensions() {
        private static final ResourceLocation STILL =
          ResourceLocation.withDefaultNamespace("block/water_still");
        private static final ResourceLocation FLOWING =
          ResourceLocation.withDefaultNamespace("block/water_flow");

        @Override
        public ResourceLocation getStillTexture() {
          return STILL;
        }

        @Override
        public ResourceLocation getFlowingTexture() {
          return FLOWING;
        }

        @Override
        public int getTintColor() {
          return 0xFF7EFFA8;
        }
      },
      ModFluids.NEUTRINO_TYPE.get()
    );

    event.registerFluidType(
      new IClientFluidTypeExtensions() {
        private static final ResourceLocation STILL =
          ResourceLocation.withDefaultNamespace("block/water_still");
        private static final ResourceLocation FLOWING =
          ResourceLocation.withDefaultNamespace("block/water_flow");

        @Override
        public ResourceLocation getStillTexture() {
          return STILL;
        }

        @Override
        public ResourceLocation getFlowingTexture() {
          return FLOWING;
        }

        @Override
        public int getTintColor() {
          return 0xFFA2FF28;
        }
      },
      ModFluids.HIGH_ENERGY_NEUTRINO_FUEL_TYPE.get()
    );
  }

  @SubscribeEvent
  static void registerBlockColors(
    net.neoforged.neoforge.client.event.RegisterColorHandlersEvent.Block event
  ) {
    event.register(
      (state, level, pos, tintIndex) -> tintIndex == 0 ? 0xFF28A4FF : -1,
      ModBlocks.DUSK_CAULDRON.get()
    );
    event.register(
      (state, level, pos, tintIndex) -> tintIndex == 0 ? 0xFFD93BFF : -1,
      ModBlocks.DRAGON_BREATH_CAULDRON.get()
    );
  }

  /**
   * 将自定义渲染物品的烘焙模型标记为使用自定义渲染器，同时保留原方块模型的显示变换。
   */
  @SubscribeEvent
  static void onModifyBakingResult(ModelEvent.ModifyBakingResult event) {
    Map<ModelResourceLocation, BakedModel> models = event.getModels();
    for (Supplier<Item> itemSupplier : fluidStorageUnitItems()) {
      Item item = itemSupplier.get();
      ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
      ModelResourceLocation invId = ModelResourceLocation.inventory(id);
      BakedModel original = models.get(invId);
      if (original != null) {
        FluidStorageUnitItemRenderer.registerUnwrappedModel(item, original);
        models.put(invId, wrapCustomRendererModel(original));
      }
    }

    Item activeMinerItem = ModBlocks.ACTIVE_MINER.asItem();
    ModelResourceLocation activeMinerInvId = ModelResourceLocation.inventory(
      BuiltInRegistries.ITEM.getKey(activeMinerItem)
    );
    BakedModel activeMinerOriginal = models.get(activeMinerInvId);
    if (activeMinerOriginal != null) {
      ActiveMinerItemRenderer.registerUnwrappedMasterModel(
        activeMinerOriginal
      );
      models.put(
        activeMinerInvId,
        wrapCustomRendererModel(activeMinerOriginal)
      );
    }

    Item chunkDestroyerItem = ModBlocks.CHUNK_DESTROYER.asItem();
    ModelResourceLocation chunkDestroyerInvId = ModelResourceLocation.inventory(
      BuiltInRegistries.ITEM.getKey(chunkDestroyerItem)
    );
    BakedModel chunkDestroyerOriginal = models.get(chunkDestroyerInvId);
    if (chunkDestroyerOriginal != null) {
      ChunkDestroyerItemRenderer.registerUnwrappedMasterModel(
        chunkDestroyerOriginal
      );
      models.put(
        chunkDestroyerInvId,
        wrapCustomRendererModel(chunkDestroyerOriginal)
      );
    }

    // 多面普通端子：缓存 12 种端子 × 6 朝向原始烘焙模型并包装为动态合批模型
    TransferTerminalBakedModel.clearPartModels();
    for (net.minecraft.world.level.block.Block terminalBlock : ModBlocks.getTransferNodeBlocksByRole(
      TransferNodeRole.TERMINAL
    )) {
      for (net.minecraft.world.level.block.state.BlockState state : terminalBlock
        .getStateDefinition()
        .getPossibleStates()) {
        ModelResourceLocation mrl =
          net.minecraft.client.renderer.block.BlockModelShaper.stateToModelLocation(
            state
          );
        BakedModel original = models.get(mrl);
        if (original != null) {
          if (state.hasProperty(TransferTerminalBlock.FACING)) {
            TransferTerminalBakedModel.registerPartModel(
              terminalBlock,
              state.getValue(TransferTerminalBlock.FACING),
              original
            );
          }
          models.put(mrl, new TransferTerminalBakedModel(original));
        }
      }
    }

    // 盔甲物品零冲突纹饰叠层：包装全部 ArmorItem 物品栏模型以渲染本模组自定义纹饰材料
    for (Item item : BuiltInRegistries.ITEM) {
      if (item instanceof net.minecraft.world.item.ArmorItem armorItem) {
        ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(item);
        ModelResourceLocation invId = ModelResourceLocation.inventory(itemId);
        BakedModel original = models.get(invId);
        if (original != null) {
          models.put(
            invId,
            new CoraconicArmorTrimBakedModel(original, armorItem.getType())
          );
        }
      }
    }
  }

  private static BakedModel wrapCustomRendererModel(BakedModel original) {
    return new BakedModelWrapper<>(original) {
      @Override
      public boolean isCustomRenderer() {
        return true;
      }

      @Override
      public BakedModel applyTransform(
        ItemDisplayContext cameraTransformType,
        PoseStack poseStack,
        boolean applyLeftHandTransform
      ) {
        super.applyTransform(
          cameraTransformType,
          poseStack,
          applyLeftHandTransform
        );
        return this;
      }
    };
  }

  /**
   * 把菜单类型与客户端界面绑定。
   *
   * <p>菜单类型在两端是同一个注册表条目，但只有客户端知道该用哪个
   * {@code Screen} 来渲染它，因此界面注册必须放在客户端事件中。
   *
   * <p>Binds the menu type to its client screen. Only the client knows how to
   * render a menu, so screen registration happens on the client event bus.
   */
  @SubscribeEvent
  static void registerScreens(RegisterMenuScreensEvent event) {
    event.register(ModMenuType.ITEM_STORAGE_UNIT.get(), ItemStorageUnitScreen::new);
    event.register(
      ModMenuType.CABINET_ITEM_STORAGE_UNIT.get(),
      CabinetItemStorageUnitScreen::new
    );
    event.register(
      ModMenuType.ENERGY_STORAGE_UNIT.get(),
      EnergyStorageUnitScreen::new
    );
    event.register(
      ModMenuType.FLUID_STORAGE_UNIT.get(),
      FluidStorageUnitScreen::new
    );
    event.register(
      ModMenuType.HEAT_GENERATOR.get(),
      HeatGeneratorScreen::new
    );
    event.register(
      ModMenuType.SOLAR_GENERATOR.get(),
      SolarGeneratorScreen::new
    );
    event.register(
      ModMenuType.GEOMAGNETIC_GENERATOR.get(),
      GeomagneticGeneratorScreen::new
    );
    event.register(
      ModMenuType.ALLOYING_MACHINE.get(),
      AlloyingMachineEnhancedScreen::new
    );
    event.register(
      ModMenuType.ALLOYING_MACHINE_ASCENDANT.get(),
      AlloyingMachineAscendantScreen::new
    );
    event.register(
      ModMenuType.ALLOYING_MACHINE_SUPERIOR.get(),
      AlloyingMachineAscendantScreen::new
    );
    event.register(
      ModMenuType.RESONANCE_CRYSTALLIZING_MACHINE.get(),
      ResonanceCrystallizingMachineScreen::new
    );
    event.register(
      ModMenuType.INSTRUMENT_ASSEMBLING_MACHINE.get(),
      InstrumentAssemblingMachineScreen::new
    );
    event.register(
      ModMenuType.ELEMENT_TRANSMUTATION_MACHINE.get(),
      ElementTransmutationMachineScreen::new
    );
    event.register(
      ModMenuType.FLUID_CRYSTALLIZING_MACHINE.get(),
      FluidCrystallizingMachineScreen::new
    );
    event.register(
      ModMenuType.SOLID_LIQUEFIER.get(),
      SolidLiquefierScreen::new
    );
    event.register(
      ModMenuType.NEUTRINO_CAPTURER.get(),
      NeutrinoCapturerScreen::new
    );
    event.register(
      ModMenuType.CIRCUIT_ETCHING_MACHINE.get(),
      CircuitEtchingMachineScreen::new
    );
    event.register(
      ModMenuType.CRUSHING_MACHINE.get(),
      CrushingMachineScreen::new
    );
    event.register(
      ModMenuType.EXTRACTION_SEPARATOR.get(),
      ExtractionSeparatorScreen::new
    );
    event.register(
      ModMenuType.SMELTING_METALLURGY_MACHINE.get(),
      SmeltingMetallurgyMachineScreen::new
    );
    event.register(
      ModMenuType.MULTI_LINE_PROCESSING_MACHINE.get(),
      MultiLineProcessingMachineScreen::new
    );
    event.register(
      ModMenuType.TRANSFER_FORWARDER.get(),
      TransferForwarderScreen::new
    );
    event.register(
      ModMenuType.TRANSFER_TERMINAL.get(),
      TransferTerminalScreen::new
    );
    event.register(ModMenuType.ACTIVE_MINER.get(), ActiveMinerScreen::new);
    event.register(ModMenuType.CHUNK_DESTROYER.get(), ChunkDestroyerScreen::new);
    event.register(
      ModMenuType.VOID_EXTRACTOR_CORE.get(),
      VoidExtractorCoreScreen::new
    );
    event.register(
      ModMenuType.SYSTEM_INSTALLER.get(),
      SystemInstallerScreen::new
    );
    event.register(
      ModMenuType.FLUID_EXTRACTION_PUMP.get(),
      FluidExtractionPumpScreen::new
    );
    event.register(
      ModMenuType.TIME_CONVERTER.get(),
      TimeConverterScreen::new
    );
    event.register(
      ModMenuType.WEATHER_CONVERTER.get(),
      WeatherConverterScreen::new
    );
    event.register(
      ModMenuType.RESONANCE_REACTOR.get(),
      ResonanceReactorScreen::new
    );
    event.register(
      ModMenuType.SINGULARITY_REACTOR.get(),
      aestastel.coraconic.client.screen.fusion.SingularityReactorScreen::new
    );
  }
}
