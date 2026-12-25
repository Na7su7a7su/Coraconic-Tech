/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.client.renderer.transfer;

import aestastel.coraconic.CoraconicTech;
import aestastel.coraconic.common.block.transfer.TransferTerminalBlock;
import aestastel.coraconic.common.blockentity.transfer.AbstractTransferNodeBlockEntity;
import aestastel.coraconic.common.blockentity.transfer.TransferEmitterBlockEntity;
import aestastel.coraconic.common.blockentity.transfer.TransferForwarderBlockEntity;
import aestastel.coraconic.common.blockentity.transfer.TransferTerminalBlockEntity;
import aestastel.coraconic.common.item.ModDataComponents;
import aestastel.coraconic.common.item.TransferLinkerItem;
import aestastel.coraconic.common.transfer.TransferChannelKey;
import aestastel.coraconic.common.transfer.TransferLinkEndpoint;
import aestastel.coraconic.common.transfer.TransferLinkService;
import aestastel.coraconic.common.transfer.TransferLinkerSelection;
import aestastel.coraconic.common.transfer.TransferNodeProfile;
import aestastel.coraconic.common.transfer.TransferNodeRef;
import aestastel.coraconic.common.transfer.TransferNodeRole;
import aestastel.coraconic.common.transfer.TransferTargetFace;
import aestastel.coraconic.common.transfer.TransferTerminalMode;
import aestastel.coraconic.common.transfer.TransferTerminalPart;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

/**
 * 转运连接器手持 3D 连线渲染与 HUD 准星距离提示。
 *
 * <p>仅当本地玩家主手或副手持有 {@link TransferLinkerItem} 时生效：
 * <ul>
 *   <li>绘制周围 64 格（4 区块半径）内已连接节点间的半透明立体光束与方向脉冲；</li>
 *   <li>绘制无线发信子到目标方块接收面的光束与贴面高亮框；</li>
 *   <li>若工具已选中起点节点，高亮起点方框并绘制准星预览光束（合法绿/已连蓝/非法红）；</li>
 *   <li>在准星下方提供简洁的距离、模式或频道状态提示。</li>
 * </ul>
 *
 * <p>Client renderer for Transfer Linker: renders 3D volumetric beams, animated flow
 * pulses, target face highlights, aim preview lines, and crosshair HUD hints only
 * while holding a {@code TransferLinkerItem}.
 */
@EventBusSubscriber(
  modid = CoraconicTech.MODID,
  value = Dist.CLIENT
)
public final class TransferLinkWorldRenderer {

  private static final int CHUNK_SCAN_RADIUS = 4;
  private static final float BEAM_RADIUS = 0.015F;
  private static final float CORE_RADIUS_SCALE = 0.45F;
  private static final float HALO_RADIUS_SCALE = 2.25F;
  private static final float PULSE_RADIUS = 0.028F;
  private static final float PULSE_SPACING = 2.4F;
  private static final float PULSE_SPEED = 2.6F;
  private static final float PULSE_HALF_LEN = 0.075F;
  private static final int CYLINDER_SEGMENTS = 12;
  private static final float[] CYLINDER_COS = new float[CYLINDER_SEGMENTS + 1];
  private static final float[] CYLINDER_SIN = new float[CYLINDER_SEGMENTS + 1];

  static {
    for (int i = 0; i <= CYLINDER_SEGMENTS; i++) {
      double angle = (Math.PI * 2.0D * i) / CYLINDER_SEGMENTS;
      CYLINDER_COS[i] = (float) Math.cos(angle);
      CYLINDER_SIN[i] = (float) Math.sin(angle);
    }
  }

  private static final class LaserRenderTypes extends RenderStateShard {

    static final RenderType LASER_ADDITIVE = RenderType.create(
      CoraconicTech.MODID + ":transfer_laser_additive",
      DefaultVertexFormat.POSITION_COLOR,
      VertexFormat.Mode.QUADS,
      1536,
      false,
      true,
      RenderType.CompositeState.builder()
        .setShaderState(POSITION_COLOR_SHADER)
        .setTransparencyState(ADDITIVE_TRANSPARENCY)
        .setCullState(NO_CULL)
        .setWriteMaskState(COLOR_WRITE)
        .createCompositeState(false)
    );

    private LaserRenderTypes() {
      super("transfer_laser_types", () -> {}, () -> {});
    }
  }

  private TransferLinkWorldRenderer() {}

  @SubscribeEvent
  static void onRenderLevelStage(RenderLevelStageEvent event) {
    if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) {
      return;
    }

    Minecraft mc = Minecraft.getInstance();
    LocalPlayer player = mc.player;
    Level level = mc.level;
    if (player == null || level == null) {
      return;
    }

    ItemStack linker = findHeldLinker(player);
    if (linker.isEmpty()) {
      return;
    }

    TransferLinkerSelection selection = linker.get(
      ModDataComponents.TRANSFER_LINKER_SELECTION.get()
    );

    Vec3 camPos = event.getCamera().getPosition();
    float partialTick = event.getPartialTick().getGameTimeDeltaPartialTick(
      true
    );
    float animTime = (level.getGameTime() + partialTick) * 0.05F;

    Map<BlockPos, AbstractTransferNodeBlockEntity> nodes =
      collectNearbyNodes(level, camPos, selection);

    if (nodes.isEmpty() && selection == null) {
      return;
    }

    PoseStack poseStack = event.getPoseStack();
    poseStack.pushPose();
    poseStack.translate(-camPos.x, -camPos.y, -camPos.z);
    Matrix4f pose = poseStack.last().pose();

    MultiBufferSource.BufferSource bufferSource =
      mc.renderBuffers().bufferSource();
    VertexConsumer quadConsumer = bufferSource.getBuffer(
      LaserRenderTypes.LASER_ADDITIVE
    );

    Set<EndpointPair> drawnPairs = new HashSet<>();
    for (AbstractTransferNodeBlockEntity node : nodes.values()) {
      if (node instanceof TransferTerminalBlockEntity terminal) {
        for (TransferTerminalPart part : terminal.getTerminals()) {
          renderLinksForRef(
            level,
            nodes,
            TransferNodeRef.of(part),
            pose,
            quadConsumer,
            drawnPairs,
            animTime
          );
        }
      } else {
        TransferNodeRef ref = TransferNodeRef.of(node);
        if (ref != null) {
          renderLinksForRef(
            level,
            nodes,
            ref,
            pose,
            quadConsumer,
            drawnPairs,
            animTime
          );
        }
      }

      if (node instanceof TransferEmitterBlockEntity emitter) {
        Vec3 anchorA = Vec3.atCenterOf(node.getBlockPos());
        int rgb = node.getTransferType().accentColor();
        float r = ((rgb >> 16) & 0xFF) / 255.0F;
        float g = ((rgb >> 8) & 0xFF) / 255.0F;
        float b = (rgb & 0xFF) / 255.0F;
        for (TransferTargetFace targetFace : emitter.getTargetFaces()) {
          Vec3 targetVec = faceCenter(targetFace.pos(), targetFace.face());
          drawBeamWithPulses(
            pose,
            quadConsumer,
            anchorA,
            targetVec,
            r,
            g,
            b,
            0.52F,
            1,
            animTime
          );
          drawTargetFaceHighlight(
            pose,
            quadConsumer,
            targetFace.pos(),
            targetFace.face(),
            r,
            g,
            b,
            0.48F
          );
        }
      }
    }

    if (
      selection != null &&
      selection.pos().dimension().equals(level.dimension())
    ) {
      TransferNodeRef srcRef = resolveRef(level, nodes, selection.endpoint());

      if (srcRef != null && mc.hitResult instanceof BlockHitResult hit) {
        if (hit.getType() == HitResult.Type.BLOCK) {
          PreviewTarget preview = evaluatePreviewTarget(
            level,
            srcRef,
            hit.getBlockPos(),
            hit.getDirection(),
            hit.getLocation()
          );
          if (preview != null) {
            drawDashedPreviewBeam(
              pose,
              quadConsumer,
              nodeAnchor(srcRef),
              preview.endPos,
              preview.r,
              preview.g,
              preview.b,
              0.72F,
              animTime
            );
          }
        }
      }
    }

    bufferSource.endBatch(LaserRenderTypes.LASER_ADDITIVE);

    if (
      selection != null &&
      selection.pos().dimension().equals(level.dimension())
    ) {
      BlockPos srcPos = selection.pos().pos();
      VertexConsumer lineConsumer = bufferSource.getBuffer(RenderType.lines());
      int selRgb = selection.type().accentColor();
      float sr = ((selRgb >> 16) & 0xFF) / 255.0F;
      float sg = ((selRgb >> 8) & 0xFF) / 255.0F;
      float sb = (selRgb & 0xFF) / 255.0F;
      Direction selFace = selection.faceOrNull();
      AABB box = selFace != null
        ? TransferTerminalBlock.shapeForFace(selFace)
            .bounds()
            .move(srcPos)
            .inflate(0.015D)
        : new AABB(srcPos).inflate(0.015D);
      LevelRenderer.renderLineBox(
        poseStack,
        lineConsumer,
        box,
        sr,
        sg,
        sb,
        0.95F
      );
      bufferSource.endBatch(RenderType.lines());
    }

    poseStack.popPose();
  }

  @SubscribeEvent
  static void onRenderGui(RenderGuiEvent.Post event) {
    Minecraft mc = Minecraft.getInstance();
    if (mc.screen != null) {
      return;
    }
    LocalPlayer player = mc.player;
    Level level = mc.level;
    if (player == null || level == null) {
      return;
    }

    ItemStack linker = findHeldLinker(player);
    if (linker.isEmpty()) {
      return;
    }

    GuiGraphics graphics = event.getGuiGraphics();
    Font font = mc.font;
    int cx = graphics.guiWidth() / 2;
    int cy = graphics.guiHeight() / 2 + 16;

    TransferLinkerSelection selection = linker.get(
      ModDataComponents.TRANSFER_LINKER_SELECTION.get()
    );
    BlockHitResult hit =
      mc.hitResult instanceof BlockHitResult bhr &&
        bhr.getType() == HitResult.Type.BLOCK
        ? bhr
        : null;

    if (
      selection != null &&
      selection.pos().dimension().equals(level.dimension())
    ) {
      TransferNodeRef srcRef = TransferNodeRef.resolve(
        level,
        selection.endpoint()
      );

      if (srcRef != null && hit != null) {
        PreviewTarget preview = evaluatePreviewTarget(
          level,
          srcRef,
          hit.getBlockPos(),
          hit.getDirection(),
          hit.getLocation()
        );
        if (preview != null) {
          String distText = String.format(
            Locale.ROOT,
            "%.1f / %d m",
            preview.distance,
            preview.maxRange
          );
          Component text = Component.translatable(
            preview.hudKey,
            distText
          );
          int color = rgbToArgb(preview.r, preview.g, preview.b);
          graphics.drawCenteredString(font, text, cx, cy, color);
          return;
        }
      }

      if (srcRef != null) {
        Component selectedText = Component.translatable(
          "hud.coraconic.transfer_linker.selected",
          Component.translatable(srcRef.role().translationKey()),
          srcRef.profile().range()
        );
        graphics.drawCenteredString(font, selectedText, cx, cy, 0xFF7BE8FF);
        return;
      }
    }

    if (
      hit != null &&
      level.getBlockEntity(hit.getBlockPos()) instanceof
        AbstractTransferNodeBlockEntity aimed
    ) {
      TransferNodeRef aimedRef = aimed instanceof TransferTerminalBlockEntity terminal
        ? resolveTerminalRefFromHit(terminal, hit.getBlockPos(), hit.getLocation())
        : TransferNodeRef.of(aimed);
      if (aimedRef == null) {
        return;
      }
      Component roleName = Component.translatable(aimedRef.role().translationKey());
      Component typeName = Component.translatable(
        aimedRef.transferType().translationKey()
      );
      String links =
        aimedRef.getLinkedNodeCount() + "/" + aimedRef.profile().maxLinks();
      Component hint;
      TransferTerminalPart aimedPart = aimedRef.terminalPart();
      if (aimedPart != null) {
        hint = Component.translatable(
          "hud.coraconic.transfer_linker.inspect_terminal",
          typeName,
          roleName,
          Component.translatable(aimedPart.getMode().translationKey()),
          links
        );
      } else if (aimed instanceof TransferEmitterBlockEntity emitter) {
        String targets =
          emitter.getTargetFaceCount() + "/" + emitter.getProfile().maxTargetFaces();
        hint = Component.translatable(
          "hud.coraconic.transfer_linker.inspect_emitter",
          typeName,
          roleName,
          links,
          targets
        );
      } else if (aimed instanceof TransferForwarderBlockEntity forwarder) {
        TransferChannelKey ch = forwarder.getChannelKey();
        Component chComp = ch == null
          ? Component.translatable("gui.coraconic.transfer_forwarder.unbound")
          : ch.isVisibleTo(player.getUUID())
          ? Component.literal(ch.name())
          : Component.translatable("gui.coraconic.transfer_forwarder.private_masked");
        hint = Component.translatable(
          "hud.coraconic.transfer_linker.inspect_forwarder",
          typeName,
          roleName,
          chComp,
          links
        );
      } else {
        hint = Component.translatable(
          "hud.coraconic.transfer_linker.inspect_relay",
          typeName,
          roleName,
          links
        );
      }
      graphics.drawCenteredString(
        font,
        hint,
        cx,
        cy,
        0xFF000000 | aimedRef.transferType().accentColor()
      );
    }
  }

  private static ItemStack findHeldLinker(Player player) {
    ItemStack main = player.getMainHandItem();
    if (main.getItem() instanceof TransferLinkerItem) {
      return main;
    }
    ItemStack off = player.getOffhandItem();
    if (off.getItem() instanceof TransferLinkerItem) {
      return off;
    }
    return ItemStack.EMPTY;
  }

  private static Map<BlockPos, AbstractTransferNodeBlockEntity> collectNearbyNodes(
    Level level,
    Vec3 camPos,
    @Nullable TransferLinkerSelection selection
  ) {
    Map<BlockPos, AbstractTransferNodeBlockEntity> result = new HashMap<>();
    int centerCx = Mth.floor(camPos.x) >> 4;
    int centerCz = Mth.floor(camPos.z) >> 4;
    for (int dcx = -CHUNK_SCAN_RADIUS; dcx <= CHUNK_SCAN_RADIUS; dcx++) {
      for (int dcz = -CHUNK_SCAN_RADIUS; dcz <= CHUNK_SCAN_RADIUS; dcz++) {
        LevelChunk chunk = level.getChunkSource().getChunkNow(
          centerCx + dcx,
          centerCz + dcz
        );
        if (chunk == null) {
          continue;
        }
        for (BlockEntity be : chunk.getBlockEntities().values()) {
          if (be instanceof AbstractTransferNodeBlockEntity node) {
            result.put(be.getBlockPos(), node);
          }
        }
      }
    }
    if (
      selection != null &&
      selection.pos().dimension().equals(level.dimension())
    ) {
      BlockPos selPos = selection.pos().pos();
      if (
        !result.containsKey(selPos) &&
        level.isLoaded(selPos) &&
        level.getBlockEntity(selPos) instanceof
          AbstractTransferNodeBlockEntity node
      ) {
        result.put(selPos, node);
      }
    }
    return result;
  }

  private static void renderLinksForRef(
    Level level,
    Map<BlockPos, AbstractTransferNodeBlockEntity> nodes,
    TransferNodeRef refA,
    Matrix4f pose,
    VertexConsumer quadConsumer,
    Set<EndpointPair> drawnPairs,
    float animTime
  ) {
    TransferLinkEndpoint epA = refA.endpoint();
    Vec3 anchorA = nodeAnchor(refA);
    int rgb = refA.transferType().accentColor();
    float r = ((rgb >> 16) & 0xFF) / 255.0F;
    float g = ((rgb >> 8) & 0xFF) / 255.0F;
    float b = (rgb & 0xFF) / 255.0F;

    for (TransferLinkEndpoint epB : refA.getLinkedEndpoints()) {
      TransferNodeRef refB = resolveRef(level, nodes, epB);
      if (refB == null) {
        continue;
      }
      EndpointPair key = EndpointPair.ordered(epA, refB.endpoint());
      if (!drawnPairs.add(key)) {
        continue;
      }
      Vec3 anchorB = nodeAnchor(refB);
      int flowDir = resolveFlowDirection(refA, refB);
      drawBeamWithPulses(
        pose,
        quadConsumer,
        anchorA,
        anchorB,
        r,
        g,
        b,
        0.42F,
        flowDir,
        animTime
      );
    }
  }

  private static @Nullable TransferNodeRef resolveRef(
    Level level,
    Map<BlockPos, AbstractTransferNodeBlockEntity> nodes,
    TransferLinkEndpoint endpoint
  ) {
    AbstractTransferNodeBlockEntity be = nodes.get(endpoint.pos());
    if (
      be == null &&
      level.isLoaded(endpoint.pos()) &&
      level.getBlockEntity(endpoint.pos()) instanceof
        AbstractTransferNodeBlockEntity loaded
    ) {
      be = loaded;
    }
    if (be == null) {
      return null;
    }
    if (be instanceof TransferTerminalBlockEntity terminal) {
      TransferTerminalPart part = endpoint.face() != null
        ? terminal.getTerminal(endpoint.face())
        : terminal.getPrimaryTerminal();
      return part != null ? TransferNodeRef.of(part) : null;
    }
    return TransferNodeRef.of(be);
  }

  private static @Nullable TransferNodeRef resolveTerminalRefFromHit(
    TransferTerminalBlockEntity terminal,
    BlockPos pos,
    Vec3 hitLocation
  ) {
    Direction face = TransferTerminalBlock.resolveHitFace(
      terminal,
      pos,
      hitLocation
    );
    TransferTerminalPart part = terminal.getTerminal(face);
    if (part == null) {
      part = terminal.getPrimaryTerminal();
    }
    return part != null ? TransferNodeRef.of(part) : null;
  }

  private static Vec3 nodeAnchor(TransferNodeRef ref) {
    BlockPos pos = ref.pos();
    Direction facing = ref.face();
    if (facing != null) {
      return new Vec3(
        pos.getX() + 0.5D - facing.getStepX() * 0.30D,
        pos.getY() + 0.5D - facing.getStepY() * 0.30D,
        pos.getZ() + 0.5D - facing.getStepZ() * 0.30D
      );
    }
    return Vec3.atCenterOf(pos);
  }

  private static Vec3 faceCenter(BlockPos pos, Direction face) {
    return new Vec3(
      pos.getX() + 0.5D + face.getStepX() * 0.505D,
      pos.getY() + 0.5D + face.getStepY() * 0.505D,
      pos.getZ() + 0.5D + face.getStepZ() * 0.505D
    );
  }

  /**
   * 返回脉冲沿 {@code refA -> refB} 的流动方向：{@code 1} 正向，{@code -1} 反向，{@code 0} 双向/中继。
   */
  private static int resolveFlowDirection(
    TransferNodeRef refA,
    TransferNodeRef refB
  ) {
    TransferTerminalPart termA = refA.terminalPart();
    if (termA != null) {
      if (termA.getMode() == TransferTerminalMode.INPUT) {
        return 1;
      }
      if (termA.getMode() == TransferTerminalMode.OUTPUT) {
        return -1;
      }
      return 0;
    }
    TransferTerminalPart termB = refB.terminalPart();
    if (termB != null) {
      if (termB.getMode() == TransferTerminalMode.OUTPUT) {
        return 1;
      }
      if (termB.getMode() == TransferTerminalMode.INPUT) {
        return -1;
      }
      return 0;
    }
    if (refB.blockEntity() instanceof TransferEmitterBlockEntity) {
      return 1;
    }
    if (refA.blockEntity() instanceof TransferEmitterBlockEntity) {
      return -1;
    }
    return 0;
  }

  private static @Nullable PreviewTarget evaluatePreviewTarget(
    Level level,
    TransferNodeRef source,
    BlockPos targetPos,
    Direction targetFace,
    Vec3 hitLocation
  ) {
    BlockEntity targetBe = level.getBlockEntity(targetPos);
    if (targetBe instanceof AbstractTransferNodeBlockEntity targetNode) {
      TransferNodeRef targetRef = targetNode instanceof TransferTerminalBlockEntity terminal
        ? resolveTerminalRefFromHit(terminal, targetPos, hitLocation)
        : TransferNodeRef.of(targetNode);
      if (targetRef == null || targetRef.endpoint().equals(source.endpoint())) {
        return null;
      }
      double dist = Math.sqrt(source.pos().distSqr(targetPos));
      int maxRange = TransferLinkService.effectiveRange(source, targetRef);
      boolean alreadyLinked = source.isLinkedTo(targetRef.endpoint());
      if (alreadyLinked) {
        return new PreviewTarget(
          nodeAnchor(targetRef),
          0.22F,
          0.82F,
          1.00F,
          dist,
          maxRange,
          "hud.coraconic.transfer_linker.preview_unlink"
        );
      }
      boolean valid =
        source.transferType() == targetRef.transferType() &&
        TransferLinkService.isTopologyPairAllowed(
          source.role(),
          targetRef.role()
        ) &&
        dist <= maxRange + 1.0E-6D &&
        source.getLinkedNodeCount() < source.profile().maxLinks() &&
        targetRef.getLinkedNodeCount() < targetRef.profile().maxLinks();
      return valid
        ? new PreviewTarget(
          nodeAnchor(targetRef),
          0.24F,
          0.92F,
          0.44F,
          dist,
          maxRange,
          "hud.coraconic.transfer_linker.preview_link"
        )
        : new PreviewTarget(
          nodeAnchor(targetRef),
          1.00F,
          0.28F,
          0.28F,
          dist,
          maxRange,
          "hud.coraconic.transfer_linker.preview_invalid"
        );
    }

    if (
      !targetPos.equals(source.pos()) &&
      source.blockEntity() instanceof TransferEmitterBlockEntity emitter &&
      TransferLinkService.supportsReceivingCapability(
        level,
        targetPos,
        targetFace,
        source.transferType()
      )
    ) {
      double dist = Math.sqrt(source.pos().distSqr(targetPos));
      TransferNodeProfile profile = emitter.getProfile();
      int maxRange = profile.range();
      TransferTargetFace candidate = new TransferTargetFace(targetPos, targetFace);
      if (emitter.hasTargetFace(candidate)) {
        return new PreviewTarget(
          faceCenter(targetPos, targetFace),
          0.22F,
          0.82F,
          1.00F,
          dist,
          maxRange,
          "hud.coraconic.transfer_linker.preview_unlink"
        );
      }
      boolean valid =
        dist <= maxRange + 1.0E-6D &&
        emitter.getTargetFaceCount() < profile.maxTargetFaces();
      return valid
        ? new PreviewTarget(
          faceCenter(targetPos, targetFace),
          0.24F,
          0.92F,
          0.44F,
          dist,
          maxRange,
          "hud.coraconic.transfer_linker.preview_link"
        )
        : new PreviewTarget(
          faceCenter(targetPos, targetFace),
          1.00F,
          0.28F,
          0.28F,
          dist,
          maxRange,
          "hud.coraconic.transfer_linker.preview_invalid"
        );
    }

    return null;
  }

  private static void drawBeamWithPulses(
    Matrix4f pose,
    VertexConsumer consumer,
    Vec3 start,
    Vec3 end,
    float r,
    float g,
    float b,
    float alpha,
    int flowDir,
    float animTime
  ) {
    Vec3 delta = end.subtract(start);
    double length = delta.length();
    if (length < 1.0E-4D) {
      return;
    }
    Vec3 dir = delta.scale(1.0D / length);
    // Subtle breathing intensity for an energetic laser feel
    float shimmer = 0.90F + 0.10F * Mth.sin(animTime * 4.5F);
    drawLaserCylinder(
      pose,
      consumer,
      start,
      end,
      dir,
      BEAM_RADIUS,
      r,
      g,
      b,
      Math.min(1.0F, alpha * shimmer + 0.18F),
      false
    );

    if (flowDir != 0) {
      float phase = Mth.positiveModulo(
        (animTime * PULSE_SPEED * (flowDir > 0 ? 1.0F : -1.0F)),
        PULSE_SPACING
      );
      float pulseR = Math.min(1.0F, r + 0.35F);
      float pulseG = Math.min(1.0F, g + 0.35F);
      float pulseB = Math.min(1.0F, b + 0.35F);
      for (float d = phase; d < (float) length; d += PULSE_SPACING) {
        double segStart = Math.max(0.0D, d - PULSE_HALF_LEN);
        double segEnd = Math.min(length, d + PULSE_HALF_LEN);
        if (segEnd - segStart < 0.04D) {
          continue;
        }
        drawLaserCylinder(
          pose,
          consumer,
          start.add(dir.scale(segStart)),
          start.add(dir.scale(segEnd)),
          dir,
          PULSE_RADIUS,
          pulseR,
          pulseG,
          pulseB,
          0.95F,
          true
        );
      }
    }
  }

  private static void drawDashedPreviewBeam(
    Matrix4f pose,
    VertexConsumer consumer,
    Vec3 start,
    Vec3 end,
    float r,
    float g,
    float b,
    float alpha,
    float animTime
  ) {
    Vec3 delta = end.subtract(start);
    double length = delta.length();
    if (length < 1.0E-4D) {
      return;
    }
    Vec3 dir = delta.scale(1.0D / length);
    float stride = 0.60F;
    float dashLen = 0.34F;
    float offset = Mth.positiveModulo(animTime * 1.4F, stride);
    for (float d = offset - stride; d < (float) length; d += stride) {
      double segStart = Math.max(0.0D, d);
      double segEnd = Math.min(length, d + dashLen);
      if (segEnd - segStart < 0.05D) {
        continue;
      }
      drawLaserCylinder(
        pose,
        consumer,
        start.add(dir.scale(segStart)),
        start.add(dir.scale(segEnd)),
        dir,
        BEAM_RADIUS * 1.10F,
        r,
        g,
        b,
        alpha,
        true
      );
    }
  }

  /**
   * 绘制三层同轴叠加发光激光圆柱：
   * 白热内芯 + 饱和主光束 + 柔和外发光晕（配合加法混合）。
   */
  private static void drawLaserCylinder(
    Matrix4f pose,
    VertexConsumer consumer,
    Vec3 start,
    Vec3 end,
    Vec3 dir,
    float radius,
    float r,
    float g,
    float b,
    float a,
    boolean capEnds
  ) {
    // 1. Outer soft additive glow halo
    drawCylinderBeam(
      pose,
      consumer,
      start,
      end,
      dir,
      radius * HALO_RADIUS_SCALE,
      r,
      g,
      b,
      a * 0.24F,
      false
    );
    // 2. Main colored laser body
    drawCylinderBeam(
      pose,
      consumer,
      start,
      end,
      dir,
      radius,
      r,
      g,
      b,
      a * 0.68F,
      capEnds
    );
    // 3. Bright white-hot inner laser core
    float coreR = r + (1.0F - r) * 0.78F;
    float coreG = g + (1.0F - g) * 0.78F;
    float coreB = b + (1.0F - b) * 0.78F;
    drawCylinderBeam(
      pose,
      consumer,
      start,
      end,
      dir,
      radius * CORE_RADIUS_SCALE,
      coreR,
      coreG,
      coreB,
      Math.min(1.0F, a * 0.98F),
      capEnds
    );
  }

  private static void drawCylinderBeam(
    Matrix4f pose,
    VertexConsumer consumer,
    Vec3 start,
    Vec3 end,
    Vec3 dir,
    float radius,
    float r,
    float g,
    float b,
    float a,
    boolean capEnds
  ) {
    Vec3 up = Math.abs(dir.y) > 0.9D
      ? new Vec3(1.0D, 0.0D, 0.0D)
      : new Vec3(0.0D, 1.0D, 0.0D);
    Vec3 axisU = dir.cross(up).normalize();
    Vec3 axisV = dir.cross(axisU).normalize();

    float ux = (float) axisU.x * radius;
    float uy = (float) axisU.y * radius;
    float uz = (float) axisU.z * radius;
    float vx = (float) axisV.x * radius;
    float vy = (float) axisV.y * radius;
    float vz = (float) axisV.z * radius;

    float sx = (float) start.x;
    float sy = (float) start.y;
    float sz = (float) start.z;
    float ex = (float) end.x;
    float ey = (float) end.y;
    float ez = (float) end.z;

    for (int i = 0; i < CYLINDER_SEGMENTS; i++) {
      float c0 = CYLINDER_COS[i];
      float s0 = CYLINDER_SIN[i];
      float c1 = CYLINDER_COS[i + 1];
      float s1 = CYLINDER_SIN[i + 1];

      float ox0 = ux * c0 + vx * s0;
      float oy0 = uy * c0 + vy * s0;
      float oz0 = uz * c0 + vz * s0;
      float ox1 = ux * c1 + vx * s1;
      float oy1 = uy * c1 + vy * s1;
      float oz1 = uz * c1 + vz * s1;

      // Subtle cylindrical shading so roundness reads clearly from every angle
      float shade = 0.86F + 0.14F * ((c0 + c1) * 0.5F + (s0 + s1) * 0.5F) * 0.7071F;
      float sr = Math.min(1.0F, r * shade);
      float sg = Math.min(1.0F, g * shade);
      float sb = Math.min(1.0F, b * shade);

      consumer.addVertex(pose, sx + ox0, sy + oy0, sz + oz0).setColor(sr, sg, sb, a);
      consumer.addVertex(pose, ex + ox0, ey + oy0, ez + oz0).setColor(sr, sg, sb, a);
      consumer.addVertex(pose, ex + ox1, ey + oy1, ez + oz1).setColor(sr, sg, sb, a);
      consumer.addVertex(pose, sx + ox1, sy + oy1, sz + oz1).setColor(sr, sg, sb, a);

      if (capEnds) {
        // Start cap (degenerate quad as triangle)
        consumer.addVertex(pose, sx, sy, sz).setColor(r, g, b, a);
        consumer.addVertex(pose, sx + ox1, sy + oy1, sz + oz1).setColor(sr, sg, sb, a);
        consumer.addVertex(pose, sx + ox0, sy + oy0, sz + oz0).setColor(sr, sg, sb, a);
        consumer.addVertex(pose, sx, sy, sz).setColor(r, g, b, a);

        // End cap
        consumer.addVertex(pose, ex, ey, ez).setColor(r, g, b, a);
        consumer.addVertex(pose, ex + ox0, ey + oy0, ez + oz0).setColor(sr, sg, sb, a);
        consumer.addVertex(pose, ex + ox1, ey + oy1, ez + oz1).setColor(sr, sg, sb, a);
        consumer.addVertex(pose, ex, ey, ez).setColor(r, g, b, a);
      }
    }
  }

  private static void drawTargetFaceHighlight(
    Matrix4f pose,
    VertexConsumer consumer,
    BlockPos pos,
    Direction face,
    float r,
    float g,
    float b,
    float a
  ) {
    Vec3 center = faceCenter(pos, face);
    Vec3 normal = new Vec3(face.getStepX(), face.getStepY(), face.getStepZ());
    Vec3 up = Math.abs(normal.y) > 0.9D
      ? new Vec3(0.0D, 0.0D, 1.0D)
      : new Vec3(0.0D, 1.0D, 0.0D);
    Vec3 axisU = normal.cross(up).normalize().scale(0.24D);
    Vec3 axisV = normal.cross(axisU).normalize().scale(0.24D);

    Vec3 p0 = center.subtract(axisU).subtract(axisV);
    Vec3 p1 = center.add(axisU).subtract(axisV);
    Vec3 p2 = center.add(axisU).add(axisV);
    Vec3 p3 = center.subtract(axisU).add(axisV);

    consumer.addVertex(pose, (float) p0.x, (float) p0.y, (float) p0.z).setColor(r, g, b, a);
    consumer.addVertex(pose, (float) p1.x, (float) p1.y, (float) p1.z).setColor(r, g, b, a);
    consumer.addVertex(pose, (float) p2.x, (float) p2.y, (float) p2.z).setColor(r, g, b, a);
    consumer.addVertex(pose, (float) p3.x, (float) p3.y, (float) p3.z).setColor(r, g, b, a);
  }

  private static int rgbToArgb(float r, float g, float b) {
    int ri = Mth.clamp((int) (r * 255.0F), 0, 255);
    int gi = Mth.clamp((int) (g * 255.0F), 0, 255);
    int bi = Mth.clamp((int) (b * 255.0F), 0, 255);
    return 0xFF000000 | (ri << 16) | (gi << 8) | bi;
  }

  private record EndpointPair(
    TransferLinkEndpoint first,
    TransferLinkEndpoint second
  ) {
    private static EndpointPair ordered(
      TransferLinkEndpoint a,
      TransferLinkEndpoint b
    ) {
      long pa = a.pos().asLong();
      long pb = b.pos().asLong();
      if (pa != pb) {
        return pa < pb ? new EndpointPair(a, b) : new EndpointPair(b, a);
      }
      int fa = a.face() != null ? a.face().get3DDataValue() : -1;
      int fb = b.face() != null ? b.face().get3DDataValue() : -1;
      return fa <= fb ? new EndpointPair(a, b) : new EndpointPair(b, a);
    }
  }

  private record PreviewTarget(
    Vec3 endPos,
    float r,
    float g,
    float b,
    double distance,
    int maxRange,
    String hudKey
  ) {}
}
