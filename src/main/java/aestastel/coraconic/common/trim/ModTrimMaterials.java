/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.trim;

import aestastel.coraconic.CoraconicTech;
import aestastel.coraconic.common.item.ModItems;
import java.util.Map;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.armortrim.TrimMaterial;
import org.jetbrains.annotations.Nullable;

/**
 * 核龙科技自定义原版盔甲纹饰材料注册中心（数据包动态注册表 {@link Registries#TRIM_MATERIAL}）。
 *
 * <p>后续扩展腾龙金属、烬龙金属或常规合金纹饰材料时，只需在此补充 {@link ResourceKey} 与
 * {@link #bootstrap} 条目，并在客户端色板与图集置换 JSON 中登记对应色带即可。
 */
public final class ModTrimMaterials {

  public static final String ASSET_CORACONIC = "coraconic";
  public static final int COLOR_CORACONIC = 0xECAA4D;

  public static final String ASSET_AVIRACONIC = "aviraconic";
  public static final int COLOR_AVIRACONIC = 0x54D2CA;

  public static final String ASSET_EMBERACONIC = "emberaconic";
  public static final int COLOR_EMBERACONIC = 0xE05C4F;

  public static final String ASSET_ASTRACONIC = "astraconic";
  public static final int COLOR_ASTRACONIC = 0xA8F532;

  public static final String ASSET_DRAGON_BREATH_CRYSTAL =
    "dragon_breath_crystal";
  public static final int COLOR_DRAGON_BREATH_CRYSTAL = 0xD44CF0;

  public static final String ASSET_PLUME_OF_DUSK = "plume_of_dusk";
  public static final int COLOR_PLUME_OF_DUSK = 0x0094FF;

  public static final ResourceKey<TrimMaterial> CORACONIC = registryKey(
    ASSET_CORACONIC
  );
  public static final ResourceKey<TrimMaterial> AVIRACONIC = registryKey(
    ASSET_AVIRACONIC
  );
  public static final ResourceKey<TrimMaterial> EMBERACONIC = registryKey(
    ASSET_EMBERACONIC
  );
  public static final ResourceKey<TrimMaterial> ASTRACONIC = registryKey(
    ASSET_ASTRACONIC
  );
  public static final ResourceKey<TrimMaterial> DRAGON_BREATH_CRYSTAL =
    registryKey(ASSET_DRAGON_BREATH_CRYSTAL);
  public static final ResourceKey<TrimMaterial> PLUME_OF_DUSK = registryKey(
    ASSET_PLUME_OF_DUSK
  );

  private ModTrimMaterials() {}

  public static void bootstrap(BootstrapContext<TrimMaterial> context) {
    register(
      context,
      CORACONIC,
      ModItems.CORACONIC_METAL_INGOT.get(),
      Style.EMPTY.withColor(COLOR_CORACONIC),
      0.5F
    );
    register(
      context,
      AVIRACONIC,
      ModItems.AVIRACONIC_METAL_INGOT.get(),
      Style.EMPTY.withColor(COLOR_AVIRACONIC),
      0.8F
    );
    register(
      context,
      EMBERACONIC,
      ModItems.EMBERACONIC_METAL_INGOT.get(),
      Style.EMPTY.withColor(COLOR_EMBERACONIC),
      0.4F
    );
    register(
      context,
      ASTRACONIC,
      ModItems.ASTRACONIC_METAL_INGOT.get(),
      Style.EMPTY.withColor(COLOR_ASTRACONIC),
      0.7F
    );
    register(
      context,
      DRAGON_BREATH_CRYSTAL,
      ModItems.DRAGON_BREATH_CRYSTAL.get(),
      Style.EMPTY.withColor(COLOR_DRAGON_BREATH_CRYSTAL),
      1.0F
    );
    register(
      context,
      PLUME_OF_DUSK,
      ModItems.PLUME_OF_DUSK.get(),
      Style.EMPTY.withColor(COLOR_PLUME_OF_DUSK),
      0.9F
    );
  }

  /**
   * 判断指定纹饰材料是否属于本模组命名空间（用于客户端零冲突动态物品图标叠层渲染）。
   */
  public static boolean isModTrimMaterial(
    @Nullable Holder<TrimMaterial> material
  ) {
    if (material == null) {
      return false;
    }
    return material
      .unwrapKey()
      .map(key -> CoraconicTech.MODID.equals(key.location().getNamespace()))
      .orElse(false);
  }

  private static void register(
    BootstrapContext<TrimMaterial> context,
    ResourceKey<TrimMaterial> key,
    Item ingredient,
    Style descriptionStyle,
    float itemModelIndex
  ) {
    register(
      context,
      key,
      ingredient,
      descriptionStyle,
      itemModelIndex,
      Map.of()
    );
  }

  private static void register(
    BootstrapContext<TrimMaterial> context,
    ResourceKey<TrimMaterial> key,
    Item ingredient,
    Style descriptionStyle,
    float itemModelIndex,
    Map<Holder<ArmorMaterial>, String> overrideArmorMaterials
  ) {
    TrimMaterial trimMaterial = TrimMaterial.create(
      key.location().getPath(),
      ingredient,
      itemModelIndex,
      Component.translatable(
        Util.makeDescriptionId("trim_material", key.location())
      ).withStyle(descriptionStyle),
      overrideArmorMaterials
    );
    context.register(key, trimMaterial);
  }

  private static ResourceKey<TrimMaterial> registryKey(String path) {
    return ResourceKey.create(
      Registries.TRIM_MATERIAL,
      ResourceLocation.fromNamespaceAndPath(CoraconicTech.MODID, path)
    );
  }
}
