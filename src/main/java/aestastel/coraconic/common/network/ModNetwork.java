/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.network;

import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/**
 * 模组网络负载注册。
 *
 * <p>Registers the mod's network payload handlers.
 */
public final class ModNetwork {

  private ModNetwork() {}

  public static void register(RegisterPayloadHandlersEvent event) {
    var registrar = event.registrar("1");
    registrar.playToServer(
      ConfiguranceHandleModePayload.TYPE,
      ConfiguranceHandleModePayload.STREAM_CODEC,
      ConfiguranceHandleModePayload::handle
    );
    registrar.playToServer(
      TransferForwarderActionPayload.TYPE,
      TransferForwarderActionPayload.STREAM_CODEC,
      TransferForwarderActionPayload::handle
    );
    registrar.playToClient(
      TransferForwarderSyncPayload.TYPE,
      TransferForwarderSyncPayload.STREAM_CODEC,
      TransferForwarderSyncPayload::handle
    );
    registrar.playToServer(
      C2SActiveMinerConfigPayload.TYPE,
      C2SActiveMinerConfigPayload.STREAM_CODEC,
      C2SActiveMinerConfigPayload::handle
    );
    registrar.playToServer(
      C2SActiveMinerFilterPayload.TYPE,
      C2SActiveMinerFilterPayload.STREAM_CODEC,
      C2SActiveMinerFilterPayload::handle
    );
    registrar.playToClient(
      S2CActiveMinerSyncPayload.TYPE,
      S2CActiveMinerSyncPayload.STREAM_CODEC,
      S2CActiveMinerSyncPayload::handle
    );
    registrar.playToServer(
      C2SChunkDestroyerConfigPayload.TYPE,
      C2SChunkDestroyerConfigPayload.STREAM_CODEC,
      C2SChunkDestroyerConfigPayload::handle
    );
    registrar.playToClient(
      S2CChunkDestroyerSyncPayload.TYPE,
      S2CChunkDestroyerSyncPayload.STREAM_CODEC,
      S2CChunkDestroyerSyncPayload::handle
    );
    registrar.playToServer(
      C2SVoidExtractorActionPayload.TYPE,
      C2SVoidExtractorActionPayload.STREAM_CODEC,
      C2SVoidExtractorActionPayload::handle
    );
    registrar.playToServer(
      C2SVoidExtractorFilterPayload.TYPE,
      C2SVoidExtractorFilterPayload.STREAM_CODEC,
      C2SVoidExtractorFilterPayload::handle
    );
    registrar.playToClient(
      S2CVoidExtractorPoolSyncPayload.TYPE,
      S2CVoidExtractorPoolSyncPayload.STREAM_CODEC,
      S2CVoidExtractorPoolSyncPayload::handle
    );
    registrar.playToServer(
      C2SUninstallSuiteCorePayload.TYPE,
      C2SUninstallSuiteCorePayload.STREAM_CODEC,
      C2SUninstallSuiteCorePayload::handle
    );
    registrar.playToServer(
      C2SToggleSuiteAugmentPayload.TYPE,
      C2SToggleSuiteAugmentPayload.STREAM_CODEC,
      C2SToggleSuiteAugmentPayload::handle
    );
    registrar.playToServer(
      C2SSetSuiteNameColorPayload.TYPE,
      C2SSetSuiteNameColorPayload.STREAM_CODEC,
      C2SSetSuiteNameColorPayload::handle
    );
    registrar.playToServer(
      C2STimeConverterActionPayload.TYPE,
      C2STimeConverterActionPayload.STREAM_CODEC,
      C2STimeConverterActionPayload::handle
    );
    registrar.playToServer(
      C2SWeatherConverterActionPayload.TYPE,
      C2SWeatherConverterActionPayload.STREAM_CODEC,
      C2SWeatherConverterActionPayload::handle
    );
    registrar.playToServer(
      C2SCabinetActionPayload.TYPE,
      C2SCabinetActionPayload.STREAM_CODEC,
      C2SCabinetActionPayload::handle
    );
    registrar.playToServer(
      C2SResonanceReactorActionPayload.TYPE,
      C2SResonanceReactorActionPayload.STREAM_CODEC,
      C2SResonanceReactorActionPayload::handle
    );
    registrar.playToClient(
      S2CResonanceReactorSyncPayload.TYPE,
      S2CResonanceReactorSyncPayload.STREAM_CODEC,
      S2CResonanceReactorSyncPayload::handle
    );
    registrar.playToServer(
      C2SSingularityReactorActionPayload.TYPE,
      C2SSingularityReactorActionPayload.STREAM_CODEC,
      C2SSingularityReactorActionPayload::handle
    );
    registrar.playToClient(
      S2CSingularityReactorSyncPayload.TYPE,
      S2CSingularityReactorSyncPayload.STREAM_CODEC,
      S2CSingularityReactorSyncPayload::handle
    );
  }
}
