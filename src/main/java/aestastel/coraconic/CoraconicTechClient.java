/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic;

import aestastel.coraconic.client.renderer.FluidStorageUnitItemRenderer;
import aestastel.coraconic.client.renderer.FluidStorageUnitRenderer;
import aestastel.coraconic.client.screen.generator.GeomagneticGeneratorScreen;
import aestastel.coraconic.client.screen.generator.HeatGeneratorScreen;
import aestastel.coraconic.client.screen.generator.SolarGeneratorScreen;
import aestastel.coraconic.client.screen.machine.AlloyingMachineAscendantScreen;
import aestastel.coraconic.client.screen.machine.AlloyingMachineEnhancedScreen;
import aestastel.coraconic.client.screen.machine.CircuitEtchingMachineScreen;
import aestastel.coraconic.client.screen.machine.CrushingMachineScreen;
import aestastel.coraconic.client.screen.machine.InstrumentAssemblingMachineScreen;
import aestastel.coraconic.client.screen.machine.MultiLineProcessingMachineScreen;
import aestastel.coraconic.client.screen.machine.ResonanceCrystallizingMachineScreen;
import aestastel.coraconic.client.screen.machine.SmeltingMetallurgyMachineScreen;
import aestastel.coraconic.client.screen.storage.EnergyStorageUnitScreen;
import aestastel.coraconic.client.screen.storage.FluidStorageUnitScreen;
import aestastel.coraconic.client.screen.storage.ItemStorageUnitScreen;
import aestastel.coraconic.client.screen.transfer.TransferForwarderScreen;
import aestastel.coraconic.client.screen.transfer.TransferTerminalScreen;
import aestastel.coraconic.common.block.ModBlocks;
import aestastel.coraconic.common.blockentity.ModBlockEntityType;
import aestastel.coraconic.common.item.ModItems;
import aestastel.coraconic.common.menu.ModMenuType;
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
   * 为所有流体存储单元物品注册自定义渲染扩展，使其在物品栏与手持状态下绘制内部流体。
   *
   * <p>Registers custom item rendering extensions for all fluid storage units
   * so stored fluids render inside the item model.
   */
  @SubscribeEvent
  static void registerClientExtensions(RegisterClientExtensionsEvent event) {
    IClientItemExtensions extensions = new IClientItemExtensions() {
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
      event.registerItem(extensions, itemSupplier.get());
    }
  }

  /**
   * 将所有流体存储单元的物品烘焙模型标记为使用自定义渲染器，同时保留原方块模型的显示变换。
   *
   * <p>Wraps fluid storage unit inventory models to route rendering through
   * {@link FluidStorageUnitItemRenderer} while preserving block transforms.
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
        models.put(
          invId,
          new BakedModelWrapper<>(original) {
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
          }
        );
      }
    }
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
      ModMenuType.CIRCUIT_ETCHING_MACHINE.get(),
      CircuitEtchingMachineScreen::new
    );
    event.register(
      ModMenuType.CRUSHING_MACHINE.get(),
      CrushingMachineScreen::new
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
  }
}
