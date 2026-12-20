/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.item;

import aestastel.coraconic.CoraconicTech;
import aestastel.coraconic.common.suite.EquipmentSuiteData;
import aestastel.coraconic.common.transfer.TransferLinkerSelection;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 模组自定义物品数据组件注册器。
 *
 * <p>Registry for custom mod item {@link DataComponentType}s.
 */
public final class ModDataComponents {

  public static final DeferredRegister.DataComponents DATA_COMPONENT_TYPES =
    DeferredRegister.createDataComponents(
      Registries.DATA_COMPONENT_TYPE,
      CoraconicTech.MODID
    );

  public static final DeferredHolder<
    DataComponentType<?>,
    DataComponentType<TransferLinkerSelection>
  > TRANSFER_LINKER_SELECTION = DATA_COMPONENT_TYPES.registerComponentType(
    "transfer_linker_selection",
    builder ->
      builder
        .persistent(TransferLinkerSelection.CODEC)
        .networkSynchronized(TransferLinkerSelection.STREAM_CODEC)
  );

  public static final DeferredHolder<
    DataComponentType<?>,
    DataComponentType<EquipmentSuiteData>
  > EQUIPMENT_SUITE = DATA_COMPONENT_TYPES.registerComponentType(
    "equipment_suite",
    builder ->
      builder
        .persistent(EquipmentSuiteData.CODEC)
        .networkSynchronized(EquipmentSuiteData.STREAM_CODEC)
  );

  private ModDataComponents() {}

  public static void register(IEventBus eventBus) {
    DATA_COMPONENT_TYPES.register(eventBus);
  }
}
