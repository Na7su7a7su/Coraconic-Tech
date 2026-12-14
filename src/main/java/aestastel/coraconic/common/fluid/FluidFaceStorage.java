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
import aestastel.coraconic.common.energy.EnergyFaceMode;
import java.util.function.Function;
import net.minecraft.core.Direction;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import org.jetbrains.annotations.Nullable;

/**
 * 带面模式门控的流体能力视图。
 *
 * <p>把实际流体储罐包装成某个世界面的 {@link IFluidHandler}：输入模式只允许
 * 注入，输出模式只允许抽取，输入/输出模式两者都允许，阻断模式全部拒绝。
 *
 * <p>An {@link IFluidHandler} view for one configured face. It delegates to the
 * backing tank only when the face's mode permits the requested operation.
 */
public final class FluidFaceStorage implements IFluidHandler {

  private final IFluidHandler delegate;
  private final Function<@Nullable Direction, EnergyFaceMode> modeLookup;
  @Nullable
  private final Direction side;

  public FluidFaceStorage(
    IFluidHandler delegate,
    EnergyFaceConfigurable config,
    @Nullable Direction side
  ) {
    this(delegate, config::getFaceMode, side);
  }

  public FluidFaceStorage(
    IFluidHandler delegate,
    FluidIOConfigurable config,
    @Nullable Direction side
  ) {
    this(delegate, config::getFluidFaceMode, side);
  }

  private FluidFaceStorage(
    IFluidHandler delegate,
    Function<@Nullable Direction, EnergyFaceMode> modeLookup,
    @Nullable Direction side
  ) {
    this.delegate = delegate;
    this.modeLookup = modeLookup;
    this.side = side;
  }

  private EnergyFaceMode mode() {
    return this.modeLookup.apply(this.side);
  }

  @Override
  public int getTanks() {
    return this.delegate.getTanks();
  }

  @Override
  public FluidStack getFluidInTank(int tank) {
    return this.delegate.getFluidInTank(tank);
  }

  @Override
  public int getTankCapacity(int tank) {
    return this.delegate.getTankCapacity(tank);
  }

  @Override
  public boolean isFluidValid(int tank, FluidStack stack) {
    return mode().allowsInput() && this.delegate.isFluidValid(tank, stack);
  }

  @Override
  public int fill(FluidStack resource, FluidAction action) {
    return mode().allowsInput()
      ? this.delegate.fill(resource, action)
      : 0;
  }

  @Override
  public FluidStack drain(FluidStack resource, FluidAction action) {
    return mode().allowsOutput()
      ? this.delegate.drain(resource, action)
      : FluidStack.EMPTY;
  }

  @Override
  public FluidStack drain(int maxDrain, FluidAction action) {
    return mode().allowsOutput()
      ? this.delegate.drain(maxDrain, action)
      : FluidStack.EMPTY;
  }
}
