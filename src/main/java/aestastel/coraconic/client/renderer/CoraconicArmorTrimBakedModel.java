/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.client.renderer;

import aestastel.coraconic.common.trim.ModTrimMaterials;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BlockElement;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.BlockModelRotation;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.armortrim.ArmorTrim;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.geometry.UnbakedGeometryHelper;
import org.jetbrains.annotations.Nullable;

/**
 * 零冲突盔甲物品纹饰动态叠层模型包装器。
 *
 * <p>在不覆写任何原版盔甲物品模型 JSON 的前提下，拦截带有本模组自定义盔甲纹饰材料的
 * {@link ArmorItem}，将原版基础盔甲模型（保留染色皮革甲等原版层着色）与
 * {@code minecraft:trims/items/<slot>_trim_<assetName>} 置换纹理动态合成渲染；
 * 其他无纹饰、原版纹饰或第三方模组纹饰则完全原样委托给原始 {@link ItemOverrides}。
 */
public final class CoraconicArmorTrimBakedModel
  extends BakedModelWrapper<BakedModel>
{

  private final ArmorItem.Type armorType;
  private final Map<String, BakedModel> overlayModels =
    new ConcurrentHashMap<>();
  private final ItemOverrides overrides;

  public CoraconicArmorTrimBakedModel(
    BakedModel originalModel,
    ArmorItem.Type armorType
  ) {
    super(originalModel);
    this.armorType = armorType;
    this.overrides = new ItemOverrides() {
      @Override
      public @Nullable BakedModel resolve(
        BakedModel model,
        ItemStack stack,
        @Nullable ClientLevel level,
        @Nullable LivingEntity entity,
        int seed
      ) {
        ArmorTrim trim = stack.get(DataComponents.TRIM);
        if (trim != null && ModTrimMaterials.isModTrimMaterial(trim.material())) {
          String assetName = trim.material().value().assetName();
          BakedModel cached = overlayModels.computeIfAbsent(
            assetName,
            CoraconicArmorTrimBakedModel.this::buildOverlayModel
          );
          if (cached != null) {
            return cached;
          }
        }
        return originalModel
          .getOverrides()
          .resolve(originalModel, stack, level, entity, seed);
      }
    };
  }

  @Override
  public ItemOverrides getOverrides() {
    return this.overrides;
  }

  @Override
  public BakedModel applyTransform(
    ItemDisplayContext cameraTransformType,
    PoseStack poseStack,
    boolean applyLeftHandTransform
  ) {
    this.originalModel
      .getTransforms()
      .getTransform(cameraTransformType)
      .apply(applyLeftHandTransform, poseStack);
    return this;
  }

  private @Nullable BakedModel buildOverlayModel(String assetName) {
    String slotPrefix = slotTexturePrefix(this.armorType);
    if (slotPrefix == null) {
      return null;
    }
    ResourceLocation spriteId = ResourceLocation.withDefaultNamespace(
      "trims/items/" + slotPrefix + "_trim_" + assetName
    );
    TextureAtlasSprite sprite = Minecraft.getInstance()
      .getTextureAtlas(TextureAtlas.LOCATION_BLOCKS)
      .apply(spriteId);
    if (
      sprite == null ||
      MissingTextureAtlasSprite.getLocation().equals(sprite.contents().name())
    ) {
      return null;
    }

    // layerIndex = -1 确保纹饰叠层不被染色皮革甲等 ItemColor 误染色
    List<BlockElement> elements =
      UnbakedGeometryHelper.createUnbakedItemElements(-1, sprite);
    for (BlockElement element : elements) {
      // 沿 Z 轴微扩 0.02/16 格，消除 3D 手持与掉落物视角的层间 Z-fighting
      element.from.add(0.0F, 0.0F, -0.02F);
      element.to.add(0.0F, 0.0F, 0.02F);
    }
    List<BakedQuad> trimQuads = UnbakedGeometryHelper.bakeElements(
      elements,
      ignored -> sprite,
      BlockModelRotation.X0_Y0
    );
    if (trimQuads.isEmpty()) {
      return null;
    }
    return new TrimmedOverlayModel(this.originalModel, List.copyOf(trimQuads));
  }

  private static @Nullable String slotTexturePrefix(ArmorItem.Type type) {
    return switch (type) {
      case HELMET -> "helmet";
      case CHESTPLATE -> "chestplate";
      case LEGGINGS -> "leggings";
      case BOOTS -> "boots";
      case BODY -> null;
    };
  }

  private static final class TrimmedOverlayModel
    extends BakedModelWrapper<BakedModel>
  {

    private final List<BakedQuad> trimQuads;
    private final BakedModel trimPassModel;

    private TrimmedOverlayModel(
      BakedModel baseModel,
      List<BakedQuad> trimQuads
    ) {
      super(baseModel);
      this.trimQuads = trimQuads;
      this.trimPassModel = new TrimOnlyPassModel(baseModel, trimQuads);
    }

    @Override
    public List<BakedModel> getRenderPasses(
      ItemStack itemStack,
      boolean fabulous
    ) {
      // NeoForge ItemRenderer 通过 getRenderPasses 遍历模型通道；若不覆写，
      // BakedModelWrapper 默认返回 originalModel，会完全跳过本包装器的纹饰叠层。
      List<BakedModel> basePasses = this.originalModel.getRenderPasses(
          itemStack,
          fabulous
        );
      List<BakedModel> combined = new ArrayList<>(basePasses.size() + 1);
      combined.addAll(basePasses);
      combined.add(this.trimPassModel);
      return combined;
    }

    @Override
    @SuppressWarnings("deprecation")
    public List<BakedQuad> getQuads(
      @Nullable BlockState state,
      @Nullable Direction side,
      RandomSource rand
    ) {
      List<BakedQuad> base = this.originalModel.getQuads(state, side, rand);
      if (side != null) {
        return base;
      }
      List<BakedQuad> combined = new ArrayList<>(
        base.size() + this.trimQuads.size()
      );
      combined.addAll(base);
      combined.addAll(this.trimQuads);
      return combined;
    }

    @Override
    public List<BakedQuad> getQuads(
      @Nullable BlockState state,
      @Nullable Direction side,
      RandomSource rand,
      ModelData extraData,
      @Nullable RenderType renderType
    ) {
      List<BakedQuad> base = this.originalModel.getQuads(
          state,
          side,
          rand,
          extraData,
          renderType
        );
      if (side != null) {
        return base;
      }
      List<BakedQuad> combined = new ArrayList<>(
        base.size() + this.trimQuads.size()
      );
      combined.addAll(base);
      combined.addAll(this.trimQuads);
      return combined;
    }

    @Override
    public ItemOverrides getOverrides() {
      return ItemOverrides.EMPTY;
    }

    @Override
    public BakedModel applyTransform(
      ItemDisplayContext cameraTransformType,
      PoseStack poseStack,
      boolean applyLeftHandTransform
    ) {
      this.originalModel
        .getTransforms()
        .getTransform(cameraTransformType)
        .apply(applyLeftHandTransform, poseStack);
      return this;
    }
  }

  private static final class TrimOnlyPassModel
    extends BakedModelWrapper<BakedModel>
  {

    private final List<BakedQuad> trimQuads;

    private TrimOnlyPassModel(
      BakedModel baseModel,
      List<BakedQuad> trimQuads
    ) {
      super(baseModel);
      this.trimQuads = trimQuads;
    }

    @Override
    public List<BakedModel> getRenderPasses(
      ItemStack itemStack,
      boolean fabulous
    ) {
      return List.of(this);
    }

    @Override
    @SuppressWarnings("deprecation")
    public List<BakedQuad> getQuads(
      @Nullable BlockState state,
      @Nullable Direction side,
      RandomSource rand
    ) {
      return side == null ? this.trimQuads : List.of();
    }

    @Override
    public List<BakedQuad> getQuads(
      @Nullable BlockState state,
      @Nullable Direction side,
      RandomSource rand,
      ModelData extraData,
      @Nullable RenderType renderType
    ) {
      return side == null ? this.trimQuads : List.of();
    }

    @Override
    public ItemOverrides getOverrides() {
      return ItemOverrides.EMPTY;
    }
  }
}
