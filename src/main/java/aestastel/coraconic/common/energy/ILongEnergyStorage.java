/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.energy;

import aestastel.coraconic.CoraconicTech;
import java.math.BigInteger;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.capabilities.BlockCapability;
import org.jetbrains.annotations.Nullable;

/**
 * 突破 NeoForge 标准 32 位 {@code int}（{@code 2,147,483,647 FE/t}）上限的长整型高通量能量能力接口。
 *
 * <p>供高能中微子奇点聚变堆、多方块高通量能量仓与后续龙核蓄能穹顶/质能重构阵列之间直连传输。
 */
public interface ILongEnergyStorage {

  BlockCapability<ILongEnergyStorage, @Nullable Direction> BLOCK_CAPABILITY =
    BlockCapability.createSided(
      ResourceLocation.fromNamespaceAndPath(CoraconicTech.MODID, "long_energy"),
      ILongEnergyStorage.class
    );

  long receiveLong(long maxReceive, boolean simulate);

  long extractLong(long maxExtract, boolean simulate);

  long getLongEnergyStored();

  long getLongMaxEnergyStored();

  boolean canReceive();

  boolean canExtract();

  default BigInteger getBigEnergyStored() {
    return BigInteger.valueOf(Math.max(0L, getLongEnergyStored()));
  }

  default BigInteger getBigMaxEnergyStored() {
    return BigInteger.valueOf(Math.max(0L, getLongMaxEnergyStored()));
  }
}
