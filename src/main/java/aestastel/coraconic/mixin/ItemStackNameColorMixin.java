/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.mixin;

import aestastel.coraconic.common.item.ModDataComponents;
import aestastel.coraconic.common.suite.EquipmentSuiteData;
import aestastel.coraconic.common.suite.SuiteNameColor;
import aestastel.coraconic.common.suite.SuiteNameColorFormatter;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 为已安装升级套件且配置了自定义名称色彩的物品应用 {@link ItemStack#getHoverName()} 着色，
 * 使其在 Tooltip、快捷栏提示、展示框与物品栏悬停等位置同步生效。
 */
@Mixin(ItemStack.class)
public abstract class ItemStackNameColorMixin {

  @Inject(method = "getHoverName", at = @At("RETURN"), cancellable = true)
  private void coraconic$applySuiteNameColor(
    CallbackInfoReturnable<Component> cir
  ) {
    ItemStack self = (ItemStack) (Object) this;
    if (self.isEmpty()) {
      return;
    }
    EquipmentSuiteData data = self.get(
      ModDataComponents.EQUIPMENT_SUITE.get()
    );
    if (data == null) {
      return;
    }
    SuiteNameColor color = data.nameColor();
    if (color == null || color.isDefault()) {
      return;
    }
    Component original = cir.getReturnValue();
    if (original != null) {
      cir.setReturnValue(SuiteNameColorFormatter.format(original, color));
    }
  }
}
