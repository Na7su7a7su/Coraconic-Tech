/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.fluid;

import aestastel.coraconic.common.energy.EnergyFaceConfigurable;

/**
 * 支持按相对面配置流体输入/输出模式的标记接口。
 *
 * <p>复用 {@link EnergyFaceConfigurable} 的六面相对方向与模式切换机制，并用于
 * {@link FluidFaceTransfer} 的双端主动传输仲裁。
 *
 * <p>Marker interface for fluid-capable block entities supporting per-relative-face
 * I/O configuration, reusing {@link EnergyFaceConfigurable} and participating in
 * {@link FluidFaceTransfer} arbitration.
 */
public interface FluidFaceConfigurable extends EnergyFaceConfigurable {}
