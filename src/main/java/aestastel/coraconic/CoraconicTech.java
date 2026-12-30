/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic;

import aestastel.coraconic.common.blockentity.ModBlockEntityType;
import aestastel.coraconic.common.block.ModBlocks;
import aestastel.coraconic.common.config.CoraconicServerConfig;
import aestastel.coraconic.common.creativetab.ModCreativeModeTabs;
import aestastel.coraconic.common.fluid.ModFluids;
import aestastel.coraconic.common.item.ModDataComponents;
import aestastel.coraconic.common.item.ModItems;
import aestastel.coraconic.common.item.TierNameColoring;
import aestastel.coraconic.common.loot.ModLootConditions;
import aestastel.coraconic.common.loot.ModLootModifiers;
import aestastel.coraconic.common.menu.ModMenuType;
import aestastel.coraconic.common.mining.active.MiningChunkLoader;
import aestastel.coraconic.common.mining.voidextractor.VoidMiningPoolManager;
import aestastel.coraconic.common.network.ModNetwork;
import aestastel.coraconic.common.recipe.ModRecipes;
import com.mojang.logging.LogUtils;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.SuspiciousStewEffects;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import org.slf4j.Logger;

/**
 * 核龙科技主类：挂载注册器与模组生命周期事件。
 *
 * <p>物品、方块与创造栏的注册分别由 {@link ModItems}、{@link ModBlocks} 和
 * {@link ModCreativeModeTabs} 负责；本类只负责把它们的延迟注册器挂到模组事件
 * 总线，并保留公共初始化与服务端启动钩子。
 *
 * <p>Main mod class: attaches the deferred registers to the mod event bus and
 * keeps the common setup and server-starting hooks.
 */
@Mod(CoraconicTech.MODID)
public class CoraconicTech {

  /** 模组 ID，必须与 {@code neoforge.mods.toml} 中的 modId 一致。 */
  public static final String MODID = "coraconic";

  /** 模组共享日志器。 */
  public static final Logger LOGGER = LogUtils.getLogger();

  public CoraconicTech(IEventBus modEventBus, ModContainer modContainer) {
    modContainer.registerConfig(ModConfig.Type.SERVER, CoraconicServerConfig.SPEC);
    ModDataComponents.register(modEventBus);
    ModFluids.register(modEventBus);
    ModItems.register(modEventBus);
    ModBlocks.register(modEventBus);
    ModBlockEntityType.register(modEventBus);
    ModMenuType.register(modEventBus);
    ModRecipes.register(modEventBus);
    ModLootConditions.register(modEventBus);
    ModLootModifiers.register(modEventBus);
    ModCreativeModeTabs.register(modEventBus);

    modEventBus.addListener(ModNetwork::register);
    modEventBus.addListener(MiningChunkLoader::registerTicketControllers);
    modEventBus.addListener(TierNameColoring::onModifyDefaultComponents);
    modEventBus.addListener(this::commonSetup);
    NeoForge.EVENT_BUS.register(this);
  }

  /**
   * 公共初始化钩子。当前只输出初始化日志，后续可在此挂载通用逻辑。
   *
   * <p>Common setup hook. Currently only logs initialization; shared logic can
   * be attached here later.
   */
  private void commonSetup(FMLCommonSetupEvent event) {
    event.enqueueWork(() -> {
      ((FlowerPotBlock) Blocks.FLOWER_POT).addPlant(
        ModBlocks.DUSK_FLOWER.getId(),
        ModBlocks.POTTED_DUSK_FLOWER
      );
      aestastel.coraconic.common.fluid.ModCauldronInteractions.register();
    });
    LOGGER.info("Coraconic Tech common setup initialized");
  }

  /**
   * 迷之炖菜补强：原版 {@link SuspiciousStewEffects} 仅保存效果与时长（固定 I 级），
   * 当食用包含黄昏花 150s 伤害吸收的迷之炖菜时将其提升至 IV 级。
   *
   * <p>Upgrades Dusk Flower suspicious stew to Absorption IV (150s) on finish,
   * since vanilla {@link SuspiciousStewEffects.Entry} has no amplifier field.
   */
  @SubscribeEvent
  public void onAddReloadListeners(AddReloadListenerEvent event) {
    event.addListener(VoidMiningPoolManager.getInstance());
  }

  @SubscribeEvent
  public void onServerStarted(ServerStartedEvent event) {
    VoidMiningPoolManager.getInstance().warmServerLevels(event.getServer());
  }

  @SubscribeEvent
  public void onItemUseFinish(LivingEntityUseItemEvent.Finish event) {
    if (
      event.getEntity().level().isClientSide() ||
      !event.getItem().is(Items.SUSPICIOUS_STEW)
    ) {
      return;
    }
    SuspiciousStewEffects stewEffects = event
      .getItem()
      .getOrDefault(
        DataComponents.SUSPICIOUS_STEW_EFFECTS,
        SuspiciousStewEffects.EMPTY
      );
    boolean hasDuskFlowerAbsorption = stewEffects
      .effects()
      .stream()
      .anyMatch(
        entry ->
          entry.effect().is(MobEffects.ABSORPTION) && entry.duration() == 3000
      );
    if (hasDuskFlowerAbsorption) {
      event
        .getEntity()
        .addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 3000, 3));
    }
  }

  /**
   * 服务端启动钩子，保留用于后续服务端逻辑。
   *
   * <p>Server-starting hook, reserved for future server-side logic.
   */
  @SubscribeEvent
  public void onServerStarting(ServerStartingEvent event) {
    LOGGER.info("Coraconic Tech server starting");
  }
}
