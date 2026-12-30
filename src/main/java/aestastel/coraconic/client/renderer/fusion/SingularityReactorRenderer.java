/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.client.renderer.fusion;

import aestastel.coraconic.CoraconicTech;
import aestastel.coraconic.common.blockentity.fusion.SingularityReactorBlockEntity;
import aestastel.coraconic.common.fusion.SingularityReactorState;
import aestastel.coraconic.common.fusion.SingularityReactorStructure;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import org.joml.Matrix4f;

/**
 * 11×11×11 高能中微子奇点聚变堆 3D 纹理体积光效渲染器：
 * <ul>
 *   <li>三层动态 UV 滚动等离子奇点球（{@code singularity_plasma.png} 双层反向湍流 + 六边形力场外晕 {@code emergency_shield.png}）；</li>
 *   <li>四重带分段脉冲纹理（{@code containment_ring.png}）的多轴反向陀螺光环与轨道节点；</li>
 *   <li>5 道双螺旋流动等离子光束（{@code plasma_beam.png} 沿光束轴向高速滚动 + 流动能量团 + 底座上行光环）；</li>
 *   <li>紧急护盾疏散期（{@code MELTDOWN_EVACUATION}）渲染赤红六边形晶格紧急护盾穹罩。</li>
 * </ul>
 */
public class SingularityReactorRenderer
  implements BlockEntityRenderer<SingularityReactorBlockEntity>
{

  private static final ResourceLocation TEX_PLASMA =
    ResourceLocation.fromNamespaceAndPath(
      CoraconicTech.MODID,
      "textures/vfx/fusion/singularity_plasma.png"
    );
  private static final ResourceLocation TEX_RING =
    ResourceLocation.fromNamespaceAndPath(
      CoraconicTech.MODID,
      "textures/vfx/fusion/containment_ring.png"
    );
  private static final ResourceLocation TEX_BEAM =
    ResourceLocation.fromNamespaceAndPath(
      CoraconicTech.MODID,
      "textures/vfx/fusion/plasma_beam.png"
    );
  private static final ResourceLocation TEX_CONE =
    ResourceLocation.fromNamespaceAndPath(
      CoraconicTech.MODID,
      "textures/vfx/fusion/pedestal_cone.png"
    );
  private static final ResourceLocation TEX_SHIELD =
    ResourceLocation.fromNamespaceAndPath(
      CoraconicTech.MODID,
      "textures/vfx/fusion/emergency_shield.png"
    );

  private static final int SPHERE_LAT = 12;
  private static final int SPHERE_LON = 20;
  private static final int RING_SEGMENTS = 32;

  public SingularityReactorRenderer(
    BlockEntityRendererProvider.Context context
  ) {}

  @Override
  public boolean shouldRenderOffScreen(SingularityReactorBlockEntity be) {
    return be.isStructureFormed();
  }

  @Override
  public int getViewDistance() {
    return 144;
  }

  @Override
  public AABB getRenderBoundingBox(SingularityReactorBlockEntity be) {
    BlockPos center = be.getCenterPos();
    return new AABB(center).inflate(11.0D);
  }

  @Override
  public void render(
    SingularityReactorBlockEntity be,
    float partialTick,
    PoseStack poseStack,
    MultiBufferSource bufferSource,
    int packedLight,
    int packedOverlay
  ) {
    if (!be.isStructureFormed() || be.getLevel() == null) {
      return;
    }

    SingularityReactorState st = be.getState();
    float time = be.getLevel().getGameTime() + partialTick;
    Direction facing = be.getFacing();
    BlockPos ctrlPos = be.getBlockPos();
    BlockPos center = SingularityReactorStructure.centerPos(ctrlPos, facing);

    double cx = (center.getX() - ctrlPos.getX()) + 0.5D;
    double cy = (center.getY() - ctrlPos.getY()) + 0.5D;
    double cz = (center.getZ() - ctrlPos.getZ()) + 0.5D;

    float rCol;
    float gCol;
    float bCol;
    float accentR;
    float accentG;
    float accentB;
    float radius;
    float spinSpeed;

    float tempHeat = (float) Mth.clamp(
      (be.getTemperature() - SingularityReactorBlockEntity.AMBIENT_TEMP) /
        (SingularityReactorBlockEntity.CRITICAL_TEMP -
          SingularityReactorBlockEntity.AMBIENT_TEMP),
      0.0D,
      1.0D
    );

    if (st == SingularityReactorState.MELTDOWN_EVACUATION) {
      float flash = 0.5F + 0.5F * Mth.sin(time * 0.72F);
      rCol = 1.0F;
      gCol = 0.14F + 0.50F * flash;
      bCol = 0.10F + 0.30F * flash;
      accentR = 1.0F;
      accentG = 0.42F;
      accentB = 0.12F;
      radius = 2.05F + 0.32F * flash;
      spinSpeed = 6.8F;
    } else if (st == SingularityReactorState.UNSTABLE) {
      float jitter = 0.5F + 0.5F * Mth.sin(time * 0.48F);
      rCol = 1.0F;
      gCol = 0.48F + 0.24F * jitter;
      bCol = 0.14F;
      accentR = 1.0F;
      accentG = 0.78F;
      accentB = 0.22F;
      radius = 1.78F + 0.18F * jitter;
      spinSpeed = 4.4F;
    } else if (st == SingularityReactorState.IGNITING) {
      float pulse = 0.5F + 0.5F * Mth.sin(time * 0.32F);
      rCol = 0.28F + 0.22F * pulse;
      gCol = 0.90F;
      bCol = 0.88F - 0.16F * pulse;
      accentR = 0.65F;
      accentG = 1.0F;
      accentB = 0.38F;
      radius = 1.22F + 0.16F * pulse;
      spinSpeed = 2.8F;
    } else if (st.isRunning()) {
      float tuneNorm = Mth.clamp(be.getTuningPercent() / 400.0F, 0.06F, 1.0F);
      float breathe = Mth.sin(time * 0.22F) * 0.09F;
      float baseR = be.getActiveCatalystTier() >= 1 ? 0.76F : 0.62F;
      float baseG = 1.0F;
      float baseB = be.getActiveCatalystTier() >= 1 ? 0.24F : 0.16F;
      rCol = Mth.lerp(tempHeat * 0.55F, baseR, 1.0F);
      gCol = Mth.lerp(tempHeat * 0.45F, baseG, 0.68F);
      bCol = Mth.lerp(tempHeat * 0.45F, baseB, 0.18F);
      accentR = 0.36F;
      accentG = 0.95F;
      accentB = 0.88F;
      radius = 1.38F + tuneNorm * 0.62F + breathe;
      spinSpeed = 2.2F + tuneNorm * 3.2F;
    } else {
      rCol = 0.95F;
      gCol = 0.68F;
      bCol = 0.28F;
      accentR = 0.35F;
      accentG = 0.82F;
      accentB = 0.82F;
      radius = 0.85F + 0.06F * Mth.sin(time * 0.12F);
      spinSpeed = 0.75F;
    }

    float ringScroll = time * 0.035F;

    // ---- 1. 相位注入炮脉冲直线光束 + 底部放射状锥形聚焦光束（位于中心圆球图层之下）----
    boolean activeBeams =
      st == SingularityReactorState.IGNITING ||
      st.isRunning() ||
      st == SingularityReactorState.MELTDOWN_EVACUATION;

    if (activeBeams) {
      // 1A. 4 座相位注入炮：笔直脉冲式激光束（周期脉冲宽度与亮度 + 高速沿轴向脉冲纹理滚动）
      VertexConsumer beamVc = bufferSource.getBuffer(
        RenderType.entityTranslucentEmissive(TEX_BEAM)
      );
      float beamScroll = -time * 0.095F;
      int[][] injectors = { { 3, 3 }, { -3, 3 }, { 3, -3 }, { -3, -3 } };
      float baseBeamW = st.isRunning() ? 0.34F : 0.22F;
      float stopDist = radius * 0.68F;

      for (int idx = 0; idx < injectors.length; idx++) {
        int[] inj = injectors[idx];
        BlockPos injWorld = SingularityReactorStructure.toWorld(
          ctrlPos,
          facing,
          inj[0],
          0,
          inj[1]
        );
        float sx = (injWorld.getX() - ctrlPos.getX()) + 0.5F;
        float sy = (injWorld.getY() - ctrlPos.getY()) + 0.5F;
        float sz = (injWorld.getZ() - ctrlPos.getZ()) + 0.5F;
        float vx = (float) cx - sx;
        float vy = (float) cy - sy;
        float vz = (float) cz - sz;
        float dist = (float) Math.sqrt(vx * vx + vy * vy + vz * vz);
        float frac = dist > stopDist ? (dist - stopDist) / dist : 0.1F;
        float ex = sx + vx * frac;
        float ey = sy + vy * frac;
        float ez = sz + vz * frac;

        // 同步高频脉冲调制：束宽与透明度周期搏动
        float pulseWave =
          0.5F + 0.5F * Mth.sin(time * 0.55F + idx * (float) (Math.PI * 0.5D));
        float pulsedW = baseBeamW * (0.72F + 0.48F * pulseWave);
        float pulsedAlpha = 0.72F + 0.26F * pulseWave;

        drawTexturedBeam(
          poseStack,
          beamVc,
          sx,
          sy,
          sz,
          ex,
          ey,
          ez,
          pulsedW,
          beamScroll + idx * 0.25F,
          rCol,
          gCol,
          bCol,
          pulsedAlpha
        );
      }

      // 1B. 底部奇点聚焦底座 (0, -5, 0) → 奇点球体：双层放射状锥形聚焦光束（底窄顶宽呈放射状托举球体）
      BlockPos pedWorld = SingularityReactorStructure.toWorld(
        ctrlPos,
        facing,
        0,
        -SingularityReactorStructure.RADIUS,
        0
      );
      float bx = (pedWorld.getX() - ctrlPos.getX()) + 0.5F;
      float by = (pedWorld.getY() - ctrlPos.getY()) + 0.96F;
      float bz = (pedWorld.getZ() - ctrlPos.getZ()) + 0.5F;
      float coneTopY = (float) cy - radius * 0.18F;
      VertexConsumer coneVc = bufferSource.getBuffer(
        RenderType.entityTranslucentEmissive(TEX_CONE)
      );
      // 外层半透明放射锥（底座 0.38 → 球体处 1.24*radius 呈放射状散射）
      drawTexturedCone(
        poseStack,
        coneVc,
        bx,
        by,
        bz,
        coneTopY,
        0.38F,
        radius * 1.24F,
        time * 0.015F,
        -time * 0.055F,
        accentR,
        accentG,
        accentB,
        0.58F
      );
      // 内层高亮聚焦核心锥（底座 0.22 → 球体处 0.66*radius）
      drawTexturedCone(
        poseStack,
        coneVc,
        bx,
        by,
        bz,
        coneTopY,
        0.22F,
        radius * 0.66F,
        -time * 0.022F,
        -time * 0.085F,
        rCol,
        gCol,
        bCol,
        0.78F
      );

      // 底座上行脉冲光环（TEX_RING，沿锥体半径由窄向宽同步扩张）
      VertexConsumer pedestalRingVc = bufferSource.getBuffer(
        RenderType.entityTranslucentEmissive(TEX_RING)
      );
      for (int p = 0; p < 3; p++) {
        float frac = ((time * 0.032F + p * 0.333F) % 1.0F);
        float ry = Mth.lerp(frac, by + 0.15F, coneTopY);
        float ringR = Mth.lerp(frac, 0.40F, radius * 1.18F);
        poseStack.pushPose();
        poseStack.translate(bx, ry, bz);
        drawTexturedRing(
          poseStack,
          pedestalRingVc,
          ringR,
          0.13F,
          ringScroll * 1.4F,
          rCol,
          gCol,
          bCol,
          0.76F * (1.0F - frac * 0.55F)
        );
        poseStack.popPose();
      }
    }

    // ---- 2. 四重分段纹理陀螺光环（TEX_RING，多轴 3D 陀螺仪实转 + 沿圆周 UV 滚动）----
    VertexConsumer ringVc = bufferSource.getBuffer(
      RenderType.entityTranslucentEmissive(TEX_RING)
    );
    poseStack.pushPose();
    poseStack.translate(cx, cy, cz);

    // 环 1：内层高速三轴陀螺等离子环
    poseStack.pushPose();
    poseStack.mulPose(Axis.YP.rotationDegrees(time * spinSpeed * 1.15F));
    poseStack.mulPose(Axis.XP.rotationDegrees(22.0F + time * spinSpeed * 0.95F));
    poseStack.mulPose(Axis.ZP.rotationDegrees(time * spinSpeed * 0.55F));
    drawTexturedRing(
      poseStack,
      ringVc,
      radius * 1.32F,
      0.26F,
      ringScroll,
      rCol,
      gCol,
      bCol,
      0.92F
    );
    poseStack.popPose();

    // 环 2：核龙琥珀反向三轴进动环
    poseStack.pushPose();
    poseStack.mulPose(Axis.YP.rotationDegrees(-time * spinSpeed * 0.85F));
    poseStack.mulPose(Axis.XP.rotationDegrees(42.0F - time * spinSpeed * 0.72F));
    poseStack.mulPose(Axis.ZP.rotationDegrees(18.0F + time * spinSpeed * 0.64F));
    drawTexturedRing(
      poseStack,
      ringVc,
      radius * 1.56F,
      0.23F,
      -ringScroll * 0.85F,
      0.96F,
      0.70F,
      0.28F,
      0.84F
    );
    poseStack.popPose();

    // 环 3：中微子青正交翻转陀螺环
    poseStack.pushPose();
    poseStack.mulPose(Axis.ZP.rotationDegrees(-24.0F + time * spinSpeed * 0.78F));
    poseStack.mulPose(Axis.XP.rotationDegrees(-46.0F + time * spinSpeed * 0.58F));
    poseStack.mulPose(Axis.YP.rotationDegrees(time * spinSpeed * 0.92F));
    drawTexturedRing(
      poseStack,
      ringVc,
      radius * 1.80F,
      0.20F,
      ringScroll * 0.70F,
      accentR,
      accentG,
      accentB,
      0.76F
    );
    poseStack.popPose();

    // 环 4：外层大光环连续进动公转
    if (st != SingularityReactorState.OFFLINE) {
      poseStack.pushPose();
      poseStack.mulPose(Axis.YP.rotationDegrees(-time * spinSpeed * 0.52F));
      poseStack.mulPose(Axis.ZP.rotationDegrees(68.0F - time * spinSpeed * 0.44F));
      poseStack.mulPose(Axis.XP.rotationDegrees(time * spinSpeed * 0.36F));
      drawTexturedRing(
        poseStack,
        ringVc,
        radius * 2.04F,
        0.18F,
        -ringScroll * 0.55F,
        rCol,
        gCol,
        bCol,
        0.60F
      );
      poseStack.popPose();
    }

    // ---- 3. 双层反向滚动等离子奇点球（最后绘制，确保中心圆球图层叠绘于所有激光之上）----
    VertexConsumer plasmaVc = bufferSource.getBuffer(
      RenderType.entityTranslucentEmissive(TEX_PLASMA)
    );
    // 内核：炽白高速滚动等离子核
    poseStack.pushPose();
    poseStack.mulPose(Axis.YP.rotationDegrees(time * spinSpeed * 1.1F));
    poseStack.mulPose(Axis.XP.rotationDegrees(time * spinSpeed * 0.45F));
    drawTexturedSphere(
      poseStack,
      plasmaVc,
      radius * 0.62F,
      time * 0.012F,
      time * 0.008F,
      1.0F,
      1.0F,
      0.92F,
      0.95F
    );
    poseStack.popPose();

    // 中层：反向沸腾中微子等离子幔
    poseStack.pushPose();
    poseStack.mulPose(Axis.YP.rotationDegrees(-time * spinSpeed * 0.75F));
    poseStack.mulPose(Axis.ZP.rotationDegrees(time * spinSpeed * 0.35F));
    drawTexturedSphere(
      poseStack,
      plasmaVc,
      radius * 0.96F,
      -time * 0.016F,
      time * 0.011F,
      rCol,
      gCol,
      bCol,
      0.86F
    );
    poseStack.popPose();

    // ---- 4. 外层六边形磁约束护盾晶格（TEX_SHIELD）----
    VertexConsumer shieldVc = bufferSource.getBuffer(
      RenderType.entityTranslucentEmissive(TEX_SHIELD)
    );
    poseStack.pushPose();
    poseStack.mulPose(Axis.YP.rotationDegrees(time * spinSpeed * 0.35F));
    drawTexturedSphere(
      poseStack,
      shieldVc,
      radius * (1.24F + 0.05F * Mth.sin(time * 0.30F)),
      time * 0.004F,
      -time * 0.003F,
      accentR,
      accentG,
      accentB,
      st.isRunning() ? 0.38F : 0.22F
    );
    poseStack.popPose();

    // 紧急疏散期：巨型赤红六边形晶格紧急护盾穹罩
    if (st == SingularityReactorState.MELTDOWN_EVACUATION) {
      float shieldFrac = Mth.clamp(
        be.getEvacuationTicksRemaining() /
          (float) SingularityReactorBlockEntity.EVACUATION_TICKS,
        0.0F,
        1.0F
      );
      float shieldPulse =
        0.5F +
        0.5F * Mth.sin(time * (0.45F + (1.0F - shieldFrac) * 1.2F));
      poseStack.pushPose();
      poseStack.mulPose(Axis.YP.rotationDegrees(-time * 1.6F));
      drawTexturedSphere(
        poseStack,
        shieldVc,
        4.15F + 0.16F * shieldPulse,
        time * 0.010F,
        time * 0.007F,
        1.0F,
        0.16F + 0.18F * shieldFrac,
        0.12F,
        0.42F + 0.32F * shieldPulse
      );
      poseStack.popPose();
    }

    // ---- 5. 间歇性向外放射的慢速小闪电（运行时低频间歇；失稳中频；紧急护盾疏散期高频狂暴放电）----
    if (
      st.isRunning() || st == SingularityReactorState.MELTDOWN_EVACUATION
    ) {
      VertexConsumer boltVc = bufferSource.getBuffer(
        RenderType.entityTranslucentEmissive(TEX_BEAM)
      );
      renderRadiatingLightning(
        poseStack,
        boltVc,
        time,
        st,
        radius,
        rCol,
        gCol,
        bCol
      );
    }

    poseStack.popPose();
  }

  private static void renderRadiatingLightning(
    PoseStack poseStack,
    VertexConsumer vc,
    float time,
    SingularityReactorState st,
    float sphereRadius,
    float rCol,
    float gCol,
    float bCol
  ) {
    boolean meltdown = st == SingularityReactorState.MELTDOWN_EVACUATION;
    boolean unstable = st == SingularityReactorState.UNSTABLE;

    // 紧急护盾期高频（14 槽位、高占空比）；失稳期中频（7 槽位）；正常运行期慢速间歇（4 槽位、低占空比）
    int slotCount = meltdown ? 14 : (unstable ? 7 : 4);
    float baseCycle = meltdown ? 18.0F : (unstable ? 32.0F : 56.0F);
    float activeTicks = meltdown ? 15.0F : (unstable ? 20.0F : 22.0F);
    float maxReach = meltdown
      ? Math.max(7.20F, sphereRadius * 3.60F)
      : (unstable
          ? Math.max(5.80F, sphereRadius * 3.10F)
          : Math.max(4.60F, sphereRadius * 2.65F));
    float boltWidth = meltdown ? 0.085F : 0.062F;

    float boltR = meltdown ? 1.0F : Mth.lerp(0.45F, rCol, 1.0F);
    float boltG = meltdown ? 0.28F : Mth.lerp(0.45F, gCol, 1.0F);
    float boltB = meltdown ? 0.18F : Mth.lerp(0.35F, bCol, 0.92F);

    for (int s = 0; s < slotCount; s++) {
      float cycleLen = baseCycle + (s % 4) * (meltdown ? 2.5F : 7.0F);
      float shifted = time + s * (cycleLen * 0.618034F);
      int epoch = (int) Math.floor(shifted / cycleLen);
      float localTick = shifted - epoch * cycleLen;
      if (localTick < 0.0F || localTick > activeTicks) {
        continue;
      }

      float life = localTick / activeTicks; // 0 -> 1 慢速生长并淡出
      // 慢速向外延展进度（前 72% 慢速伸长，后段保持并闪烁消散）
      float growFrac = Mth.clamp(life / 0.72F, 0.08F, 1.0F);
      float alphaFade = life < 0.12F
        ? (life / 0.12F)
        : (life > 0.68F ? (1.0F - (life - 0.68F) / 0.32F) : 1.0F);
      float flicker = 0.76F + 0.24F * Mth.sin(time * 2.4F + s * 3.1F);
      float alpha = Mth.clamp(alphaFade * flicker * (meltdown ? 0.95F : 0.88F), 0.0F, 1.0F);
      if (alpha <= 0.03F) {
        continue;
      }

      // 基于 (slot, epoch) 的确定性球面外放射方向
      int seed = epoch * 73856093 ^ (s + 1) * 19349663;
      float theta = hashUnit(seed) * (float) (Math.PI * 2.0D);
      float cosPhi = hashUnit(seed ^ 0x5A3C9) * 2.0F - 1.0F;
      float sinPhi = (float) Math.sqrt(Math.max(0.0F, 1.0F - cosPhi * cosPhi));
      float dx = sinPhi * Mth.cos(theta);
      float dy = cosPhi;
      float dz = sinPhi * Mth.sin(theta);

      // 正交偏移基向量 u, v
      float ux;
      float uy;
      float uz;
      if (Math.abs(dy) < 0.9F) {
        ux = -dz;
        uy = 0.0F;
        uz = dx;
      } else {
        ux = 1.0F;
        uy = 0.0F;
        uz = 0.0F;
      }
      float uLen = (float) Math.sqrt(ux * ux + uy * uy + uz * uz);
      ux /= uLen;
      uy /= uLen;
      uz /= uLen;
      float vx = dy * uz - dz * uy;
      float vy = dz * ux - dx * uz;
      float vz = dx * uy - dy * ux;

      float startR = sphereRadius * 0.94F;
      float totalLen = (maxReach * (0.76F + 0.34F * hashUnit(seed ^ 0x2F11))) * growFrac;
      int segs = 8;

      float prevX = dx * startR;
      float prevY = dy * startR;
      float prevZ = dz * startR;
      float branchOriginX = prevX;
      float branchOriginY = prevY;
      float branchOriginZ = prevZ;

      // 慢速微抖动相位（每 3 tick 轻微软切折角，保持电弧自然感）
      int jitterStep = (int) Math.floor(localTick * 0.35F);

      for (int k = 1; k <= segs; k++) {
        float frac = (float) k / segs;
        float dist = startR + totalLen * frac;
        float jitterAmp = (k == segs ? 0.22F : 0.36F) * (meltdown ? 1.25F : 1.0F);
        int kSeed = seed ^ (k * 83492791) ^ (jitterStep * 2654435);
        float ju = (hashUnit(kSeed) * 2.0F - 1.0F) * jitterAmp;
        float jv = (hashUnit(kSeed ^ 0x9E3779B9) * 2.0F - 1.0F) * jitterAmp;

        float nx = dx * dist + ux * ju + vx * jv;
        float ny = dy * dist + uy * ju + vy * jv;
        float nz = dz * dist + uz * ju + vz * jv;

        float segW = boltWidth * (1.15F - 0.55F * frac);
        drawTexturedBeam(
          poseStack,
          vc,
          prevX,
          prevY,
          prevZ,
          nx,
          ny,
          nz,
          segW,
          -time * 0.12F,
          boltR,
          boltG,
          boltB,
          alpha
        );

        if (k == 4) {
          branchOriginX = nx;
          branchOriginY = ny;
          branchOriginZ = nz;
        }
        prevX = nx;
        prevY = ny;
        prevZ = nz;
      }

      // 额外 1 条细小分叉电弧（中段分出）
      if (growFrac > 0.55F) {
        int bSeed = seed ^ 0x13579BDF ^ (jitterStep * 11939);
        float bu = (hashUnit(bSeed) * 2.0F - 1.0F);
        float bv = (hashUnit(bSeed ^ 0x4242) * 2.0F - 1.0F);
        float bLen = totalLen * 0.36F;
        float bx1 = branchOriginX + (dx * 0.65F + ux * bu * 0.65F + vx * bv * 0.65F) * bLen * 0.55F;
        float by1 = branchOriginY + (dy * 0.65F + uy * bu * 0.65F + vy * bv * 0.65F) * bLen * 0.55F;
        float bz1 = branchOriginZ + (dz * 0.65F + uz * bu * 0.65F + vz * bv * 0.65F) * bLen * 0.55F;
        float bx2 = branchOriginX + (dx * 0.55F + ux * bu * 0.95F + vx * bv * 0.95F) * bLen;
        float by2 = branchOriginY + (dy * 0.55F + uy * bu * 0.95F + vy * bv * 0.95F) * bLen;
        float bz2 = branchOriginZ + (dz * 0.55F + uz * bu * 0.95F + vz * bv * 0.95F) * bLen;

        drawTexturedBeam(
          poseStack,
          vc,
          branchOriginX,
          branchOriginY,
          branchOriginZ,
          bx1,
          by1,
          bz1,
          boltWidth * 0.62F,
          -time * 0.14F,
          boltR,
          boltG,
          boltB,
          alpha * 0.80F
        );
        drawTexturedBeam(
          poseStack,
          vc,
          bx1,
          by1,
          bz1,
          bx2,
          by2,
          bz2,
          boltWidth * 0.42F,
          -time * 0.14F,
          boltR,
          boltG,
          boltB,
          alpha * 0.65F
        );
      }
    }
  }

  private static float hashUnit(int x) {
    int h = x;
    h ^= (h >>> 16);
    h *= 0x7FEB352D;
    h ^= (h >>> 15);
    h *= 0x846CA68B;
    h ^= (h >>> 16);
    return (h & 0x00FFFFFF) / (float) 0x01000000;
  }

  private static void emitVertex(
    Matrix4f m,
    VertexConsumer vc,
    float x,
    float y,
    float z,
    float u,
    float v,
    float r,
    float g,
    float b,
    float a
  ) {
    vc
      .addVertex(m, x, y, z)
      .setColor(r, g, b, a)
      .setUv(u, v)
      .setOverlay(OverlayTexture.NO_OVERLAY)
      .setLight(LightTexture.FULL_BRIGHT)
      .setNormal(0.0F, 1.0F, 0.0F);
  }

  private static void drawTexturedSphere(
    PoseStack poseStack,
    VertexConsumer vc,
    float radius,
    float uOffset,
    float vOffset,
    float r,
    float g,
    float b,
    float a
  ) {
    Matrix4f m = poseStack.last().pose();
    for (int i = 0; i < SPHERE_LAT; i++) {
      float f0 = (float) i / SPHERE_LAT;
      float f1 = (float) (i + 1) / SPHERE_LAT;
      float lat0 = (float) (Math.PI * (-0.5D + f0));
      float lat1 = (float) (Math.PI * (-0.5D + f1));
      float y0 = Mth.sin(lat0) * radius;
      float r0 = Mth.cos(lat0) * radius;
      float y1 = Mth.sin(lat1) * radius;
      float r1 = Mth.cos(lat1) * radius;
      float v0 = f0 * 2.0F + vOffset;
      float v1 = f1 * 2.0F + vOffset;

      for (int j = 0; j < SPHERE_LON; j++) {
        float g0 = (float) j / SPHERE_LON;
        float g1 = (float) (j + 1) / SPHERE_LON;
        float lon0 = (float) (2.0D * Math.PI * g0);
        float lon1 = (float) (2.0D * Math.PI * g1);
        float c0 = Mth.cos(lon0);
        float s0 = Mth.sin(lon0);
        float c1 = Mth.cos(lon1);
        float s1 = Mth.sin(lon1);
        float u0 = g0 * 3.0F + uOffset;
        float u1 = g1 * 3.0F + uOffset;

        emitVertex(m, vc, c0 * r0, y0, s0 * r0, u0, v0, r, g, b, a);
        emitVertex(m, vc, c0 * r1, y1, s0 * r1, u0, v1, r, g, b, a);
        emitVertex(m, vc, c1 * r1, y1, s1 * r1, u1, v1, r, g, b, a);
        emitVertex(m, vc, c1 * r0, y0, s1 * r0, u1, v0, r, g, b, a);
      }
    }
  }

  private static void drawTexturedRing(
    PoseStack poseStack,
    VertexConsumer vc,
    float radius,
    float halfWidth,
    float uScroll,
    float r,
    float g,
    float b,
    float a
  ) {
    Matrix4f m = poseStack.last().pose();
    float inner = Math.max(0.02F, radius - halfWidth);
    float outer = radius + halfWidth;
    for (int i = 0; i < RING_SEGMENTS; i++) {
      float t0 = (float) i / RING_SEGMENTS;
      float t1 = (float) (i + 1) / RING_SEGMENTS;
      float a0 = (float) (2.0D * Math.PI * t0);
      float a1 = (float) (2.0D * Math.PI * t1);
      float c0 = Mth.cos(a0);
      float s0 = Mth.sin(a0);
      float c1 = Mth.cos(a1);
      float s1 = Mth.sin(a1);
      float u0 = t0 * 4.0F + uScroll;
      float u1 = t1 * 4.0F + uScroll;

      emitVertex(m, vc, c0 * inner, 0, s0 * inner, u0, 0.0F, r, g, b, a);
      emitVertex(m, vc, c0 * outer, 0, s0 * outer, u0, 1.0F, r, g, b, a);
      emitVertex(m, vc, c1 * outer, 0, s1 * outer, u1, 1.0F, r, g, b, a);
      emitVertex(m, vc, c1 * inner, 0, s1 * inner, u1, 0.0F, r, g, b, a);
      // 双面可见
      emitVertex(m, vc, c1 * inner, 0, s1 * inner, u1, 0.0F, r, g, b, a);
      emitVertex(m, vc, c1 * outer, 0, s1 * outer, u1, 1.0F, r, g, b, a);
      emitVertex(m, vc, c0 * outer, 0, s0 * outer, u0, 1.0F, r, g, b, a);
      emitVertex(m, vc, c0 * inner, 0, s0 * inner, u0, 0.0F, r, g, b, a);
    }
  }

  private static void drawTexturedCone(
    PoseStack poseStack,
    VertexConsumer vc,
    float cx,
    float yBottom,
    float cz,
    float yTop,
    float rBottom,
    float rTop,
    float uScroll,
    float vScroll,
    float r,
    float g,
    float b,
    float a
  ) {
    Matrix4f m = poseStack.last().pose();
    int segs = 24;
    float v0 = vScroll;
    float v1 = vScroll + 1.5F;
    float aTop = a * 0.32F; // 顶部自然羽化淡入奇点球外晕
    for (int i = 0; i < segs; i++) {
      float t0 = (float) i / segs;
      float t1 = (float) (i + 1) / segs;
      float ang0 = (float) (2.0D * Math.PI * t0);
      float ang1 = (float) (2.0D * Math.PI * t1);
      float c0 = Mth.cos(ang0);
      float s0 = Mth.sin(ang0);
      float c1 = Mth.cos(ang1);
      float s1 = Mth.sin(ang1);
      float u0 = t0 * 2.0F + uScroll;
      float u1 = t1 * 2.0F + uScroll;

      float bx0 = cx + c0 * rBottom;
      float bz0 = cz + s0 * rBottom;
      float bx1 = cx + c1 * rBottom;
      float bz1 = cz + s1 * rBottom;

      float tx0 = cx + c0 * rTop;
      float tz0 = cz + s0 * rTop;
      float tx1 = cx + c1 * rTop;
      float tz1 = cz + s1 * rTop;

      // 外侧面
      emitVertex(m, vc, bx0, yBottom, bz0, u0, v0, r, g, b, a);
      emitVertex(m, vc, tx0, yTop, tz0, u0, v1, r, g, b, aTop);
      emitVertex(m, vc, tx1, yTop, tz1, u1, v1, r, g, b, aTop);
      emitVertex(m, vc, bx1, yBottom, bz1, u1, v0, r, g, b, a);
      // 内侧面（双面可见）
      emitVertex(m, vc, bx1, yBottom, bz1, u1, v0, r, g, b, a);
      emitVertex(m, vc, tx1, yTop, tz1, u1, v1, r, g, b, aTop);
      emitVertex(m, vc, tx0, yTop, tz0, u0, v1, r, g, b, aTop);
      emitVertex(m, vc, bx0, yBottom, bz0, u0, v0, r, g, b, a);
    }
  }

  private static void drawTexturedBeam(
    PoseStack poseStack,
    VertexConsumer vc,
    float x0,
    float y0,
    float z0,
    float x1,
    float y1,
    float z1,
    float w,
    float vScroll,
    float r,
    float g,
    float b,
    float a
  ) {
    Matrix4f m = poseStack.last().pose();
    float dx = x1 - x0;
    float dy = y1 - y0;
    float dz = z1 - z0;
    float len = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
    if (len < 1e-4F) {
      return;
    }
    float nx = dx / len;
    float ny = dy / len;
    float nz = dz / len;

    float ux;
    float uy;
    float uz;
    if (Math.abs(ny) < 0.9F) {
      ux = -nz;
      uy = 0.0F;
      uz = nx;
    } else {
      ux = 1.0F;
      uy = 0.0F;
      uz = 0.0F;
    }
    float uLen = (float) Math.sqrt(ux * ux + uy * uy + uz * uz);
    ux /= uLen;
    uy /= uLen;
    uz /= uLen;

    float vx = ny * uz - nz * uy;
    float vy = nz * ux - nx * uz;
    float vz = nx * uy - ny * ux;

    float v0 = vScroll;
    float v1 = vScroll + len * 0.45F;

    float[] angles = {
      0.0F,
      (float) (Math.PI / 3.0D),
      (float) (2.0D * Math.PI / 3.0D),
    };
    for (float ang : angles) {
      float ca = Mth.cos(ang) * w;
      float sa = Mth.sin(ang) * w;
      float ox = ux * ca + vx * sa;
      float oy = uy * ca + vy * sa;
      float oz = uz * ca + vz * sa;

      emitVertex(m, vc, x0 - ox, y0 - oy, z0 - oz, 0.0F, v0, r, g, b, a);
      emitVertex(m, vc, x0 + ox, y0 + oy, z0 + oz, 1.0F, v0, r, g, b, a);
      emitVertex(m, vc, x1 + ox, y1 + oy, z1 + oz, 1.0F, v1, r, g, b, a);
      emitVertex(m, vc, x1 - ox, y1 - oy, z1 - oz, 0.0F, v1, r, g, b, a);
      // 双面可见
      emitVertex(m, vc, x1 - ox, y1 - oy, z1 - oz, 0.0F, v1, r, g, b, a);
      emitVertex(m, vc, x1 + ox, y1 + oy, z1 + oz, 1.0F, v1, r, g, b, a);
      emitVertex(m, vc, x0 + ox, y0 + oy, z0 + oz, 1.0F, v0, r, g, b, a);
      emitVertex(m, vc, x0 - ox, y0 - oy, z0 - oz, 0.0F, v0, r, g, b, a);
    }
  }
}
