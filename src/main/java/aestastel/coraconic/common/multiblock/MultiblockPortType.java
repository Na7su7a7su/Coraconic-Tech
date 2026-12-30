/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.multiblock;

/**
 * 通用多方块结构端口（仓体）类型，供所有多方块机器复用。
 */
public enum MultiblockPortType {
  ENERGY_INPUT("energy_input", ResourceKind.ENERGY, DirectionKind.INPUT),
  ENERGY_OUTPUT("energy_output", ResourceKind.ENERGY, DirectionKind.OUTPUT),
  HIGH_FLUX_ENERGY(
    "high_flux_energy",
    ResourceKind.ENERGY,
    DirectionKind.BIDIRECTIONAL
  ),
  ITEM_INPUT("item_input", ResourceKind.ITEM, DirectionKind.INPUT),
  ITEM_OUTPUT("item_output", ResourceKind.ITEM, DirectionKind.OUTPUT),
  FLUID_INPUT("fluid_input", ResourceKind.FLUID, DirectionKind.INPUT),
  FLUID_OUTPUT("fluid_output", ResourceKind.FLUID, DirectionKind.OUTPUT);

  public enum ResourceKind {
    ENERGY,
    ITEM,
    FLUID
  }

  public enum DirectionKind {
    INPUT,
    OUTPUT,
    BIDIRECTIONAL
  }

  private final String id;
  private final ResourceKind resourceKind;
  private final DirectionKind directionKind;

  MultiblockPortType(
    String id,
    ResourceKind resourceKind,
    DirectionKind directionKind
  ) {
    this.id = id;
    this.resourceKind = resourceKind;
    this.directionKind = directionKind;
  }

  public String id() {
    return this.id;
  }

  public ResourceKind resourceKind() {
    return this.resourceKind;
  }

  public DirectionKind directionKind() {
    return this.directionKind;
  }

  public boolean isEnergy() {
    return this.resourceKind == ResourceKind.ENERGY;
  }

  public boolean isItem() {
    return this.resourceKind == ResourceKind.ITEM;
  }

  public boolean isFluid() {
    return this.resourceKind == ResourceKind.FLUID;
  }

  public boolean isInput() {
    return this.directionKind == DirectionKind.INPUT;
  }

  public boolean isOutput() {
    return this.directionKind == DirectionKind.OUTPUT;
  }

  public boolean isBidirectional() {
    return this.directionKind == DirectionKind.BIDIRECTIONAL;
  }

  public boolean isHighFluxEnergy() {
    return this == HIGH_FLUX_ENERGY;
  }
}
