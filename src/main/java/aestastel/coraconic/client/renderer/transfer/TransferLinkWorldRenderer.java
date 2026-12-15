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
import aestastel.coraconic.common.transfer.TransferLinkService;
import aestastel.coraconic.common.transfer.TransferNodeProfile;
import aestastel.coraconic.common.transfer.TransferNodeRole;
import aestastel.coraconic.common.transfer.TransferTargetFace;
import aestastel.coraconic.common.transfer.TransferTerminalMode;
import aestastel.coraconic.common.transfer.TransferLinkerSelection;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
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
  private static final float BEAM_RADIUS = 0.030F;
  private static final float PULSE_RADIUS = 0.056F;
  private static final float PULSE_SPACING = 2.4F;
  private static final float PULSE_SPEED = 2.6F;
  private static final float PULSE_HALF_LEN = 0.18F;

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
      RenderType.debugQuads()
    );

    Set<LongPair> drawnPairs = new HashSet<>();
    for (AbstractTransferNodeBlockEntity node : nodes.values()) {
      BlockPos posA = node.getBlockPos();
      Vec3 anchorA = nodeAnchor(node);
      int rgb = node.getTransferType().accentColor();
      float r = ((rgb >> 16) & 0xFF) / 255.0F;
      float g = ((rgb >> 8) & 0xFF) / 255.0F;
      float b = (rgb & 0xFF) / 255.0F;

      for (BlockPos posB : node.getLinkedNodes()) {
        LongPair key = LongPair.ordered(posA.asLong(), posB.asLong());
        if (!drawnPairs.add(key)) {
          continue;
        }
        AbstractTransferNodeBlockEntity other = nodes.get(posB);
        if (other == null && level.getBlockEntity(posB) instanceof AbstractTransferNodeBlockEntity loaded) {
          other = loaded;
        }
        if (other == null) {
          continue;
        }
        Vec3 anchorB = nodeAnchor(other);
        int flowDir = resolveFlowDirection(node, other);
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

      if (node instanceof TransferEmitterBlockEntity emitter) {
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
      BlockPos srcPos = selection.pos().pos();
      AbstractTransferNodeBlockEntity srcNode = nodes.get(srcPos);
      if (
        srcNode == null &&
        level.isLoaded(srcPos) &&
        level.getBlockEntity(srcPos) instanceof
          AbstractTransferNodeBlockEntity loadedSrc
      ) {
        srcNode = loadedSrc;
      }

      if (srcNode != null && mc.hitResult instanceof BlockHitResult hit) {
        if (hit.getType() == HitResult.Type.BLOCK) {
          PreviewTarget preview = evaluatePreviewTarget(
            level,
            srcNode,
            hit.getBlockPos(),
            hit.getDirection()
          );
          if (preview != null) {
            drawDashedPreviewBeam(
              pose,
              quadConsumer,
              nodeAnchor(srcNode),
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

    bufferSource.endBatch(RenderType.debugQuads());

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
      AABB box = new AABB(srcPos).inflate(0.015D);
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
      BlockPos srcPos = selection.pos().pos();
      AbstractTransferNodeBlockEntity srcNode =
        level.isLoaded(srcPos) &&
          level.getBlockEntity(srcPos) instanceof
            AbstractTransferNodeBlockEntity loaded
          ? loaded
          : null;

      if (srcNode != null && hit != null && !hit.getBlockPos().equals(srcPos)) {
        PreviewTarget preview = evaluatePreviewTarget(
          level,
          srcNode,
          hit.getBlockPos(),
          hit.getDirection()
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

      if (srcNode != null) {
        Component selectedText = Component.translatable(
          "hud.coraconic.transfer_linker.selected",
          Component.translatable(srcNode.getRole().translationKey()),
          srcNode.getProfile().range()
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
      Component roleName = Component.translatable(aimed.getRole().translationKey());
      Component typeName = Component.translatable(
        aimed.getTransferType().translationKey()
      );
      String links = aimed.getLinkedNodes().size() + "/" + aimed.getProfile().maxLinks();
      Component hint;
      if (aimed instanceof TransferTerminalBlockEntity terminal) {
        hint = Component.translatable(
          "hud.coraconic.transfer_linker.inspect_terminal",
          typeName,
          roleName,
          Component.translatable(terminal.getMode().translationKey()),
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
        0xFF000000 | aimed.getTransferType().accentColor()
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

  private static Vec3 nodeAnchor(AbstractTransferNodeBlockEntity node) {
    BlockPos pos = node.getBlockPos();
    if (node instanceof TransferTerminalBlockEntity) {
      BlockState state = node.getBlockState();
      if (state.hasProperty(TransferTerminalBlock.FACING)) {
        Direction facing = state.getValue(TransferTerminalBlock.FACING);
        return new Vec3(
          pos.getX() + 0.5D - facing.getStepX() * 0.30D,
          pos.getY() + 0.5D - facing.getStepY() * 0.30D,
          pos.getZ() + 0.5D - facing.getStepZ() * 0.30D
        );
      }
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
   * 返回脉冲沿 {@code node -> other} 的流动方向：{@code 1} 正向，{@code -1} 反向，{@code 0} 双向/中继。
   */
  private static int resolveFlowDirection(
    AbstractTransferNodeBlockEntity node,
    AbstractTransferNodeBlockEntity other
  ) {
    if (node instanceof TransferTerminalBlockEntity termA) {
      if (termA.getMode() == TransferTerminalMode.INPUT) {
        return 1;
      }
      if (termA.getMode() == TransferTerminalMode.OUTPUT) {
        return -1;
      }
      return 0;
    }
    if (other instanceof TransferTerminalBlockEntity termB) {
      if (termB.getMode() == TransferTerminalMode.OUTPUT) {
        return 1;
      }
      if (termB.getMode() == TransferTerminalMode.INPUT) {
        return -1;
      }
      return 0;
    }
    if (other instanceof TransferEmitterBlockEntity) {
      return 1;
    }
    if (node instanceof TransferEmitterBlockEntity) {
      return -1;
    }
    return 0;
  }

  private static @Nullable PreviewTarget evaluatePreviewTarget(
    Level level,
    AbstractTransferNodeBlockEntity source,
    BlockPos targetPos,
    Direction targetFace
  ) {
    if (targetPos.equals(source.getBlockPos())) {
      return null;
    }
    BlockEntity targetBe = level.getBlockEntity(targetPos);
    if (targetBe instanceof AbstractTransferNodeBlockEntity targetNode) {
      double dist = Math.sqrt(source.getBlockPos().distSqr(targetPos));
      int maxRange = TransferLinkService.effectiveRange(
        source,
        targetNode
      );
      boolean alreadyLinked = source.isLinkedTo(targetPos);
      if (alreadyLinked) {
        return new PreviewTarget(
          nodeAnchor(targetNode),
          0.22F,
          0.82F,
          1.00F,
          dist,
          maxRange,
          "hud.coraconic.transfer_linker.preview_unlink"
        );
      }
      boolean valid =
        source.getTransferType() == targetNode.getTransferType() &&
        TransferLinkService.isTopologyPairAllowed(
          source.getRole(),
          targetNode.getRole()
        ) &&
        dist <= maxRange + 1.0E-6D &&
        source.getLinkedNodes().size() < source.getProfile().maxLinks() &&
        targetNode.getLinkedNodes().size() < targetNode.getProfile().maxLinks();
      return valid
        ? new PreviewTarget(
          nodeAnchor(targetNode),
          0.24F,
          0.92F,
          0.44F,
          dist,
          maxRange,
          "hud.coraconic.transfer_linker.preview_link"
        )
        : new PreviewTarget(
          nodeAnchor(targetNode),
          1.00F,
          0.28F,
          0.28F,
          dist,
          maxRange,
          "hud.coraconic.transfer_linker.preview_invalid"
        );
    }

    if (
      source instanceof TransferEmitterBlockEntity emitter &&
      TransferLinkService.supportsReceivingCapability(
        level,
        targetPos,
        targetFace,
        source.getTransferType()
      )
    ) {
      double dist = Math.sqrt(source.getBlockPos().distSqr(targetPos));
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
    drawCrossedQuadBeam(
      pose,
      consumer,
      start,
      end,
      dir,
      BEAM_RADIUS,
      r,
      g,
      b,
      alpha
    );

    if (flowDir != 0) {
      float phase = Mth.positiveModulo(
        (animTime * PULSE_SPEED * (flowDir > 0 ? 1.0F : -1.0F)),
        PULSE_SPACING
      );
      float pulseR = Math.min(1.0F, r + 0.30F);
      float pulseG = Math.min(1.0F, g + 0.30F);
      float pulseB = Math.min(1.0F, b + 0.30F);
      for (float d = phase; d < (float) length; d += PULSE_SPACING) {
        double segStart = Math.max(0.0D, d - PULSE_HALF_LEN);
        double segEnd = Math.min(length, d + PULSE_HALF_LEN);
        if (segEnd - segStart < 0.04D) {
          continue;
        }
        drawCrossedQuadBeam(
          pose,
          consumer,
          start.add(dir.scale(segStart)),
          start.add(dir.scale(segEnd)),
          dir,
          PULSE_RADIUS,
          pulseR,
          pulseG,
          pulseB,
          0.92F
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
      drawCrossedQuadBeam(
        pose,
        consumer,
        start.add(dir.scale(segStart)),
        start.add(dir.scale(segEnd)),
        dir,
        BEAM_RADIUS * 1.15F,
        r,
        g,
        b,
        alpha
      );
    }
  }

  private static void drawCrossedQuadBeam(
    Matrix4f pose,
    VertexConsumer consumer,
    Vec3 start,
    Vec3 end,
    Vec3 dir,
    float radius,
    float r,
    float g,
    float b,
    float a
  ) {
    Vec3 up = Math.abs(dir.y) > 0.9D
      ? new Vec3(1.0D, 0.0D, 0.0D)
      : new Vec3(0.0D, 1.0D, 0.0D);
    Vec3 sideU = dir.cross(up).normalize().scale(radius);
    Vec3 sideV = dir.cross(sideU).normalize().scale(radius);

    emitBeamQuad(pose, consumer, start, end, sideU, r, g, b, a);
    emitBeamQuad(pose, consumer, start, end, sideV, r, g, b, a);
  }

  private static void emitBeamQuad(
    Matrix4f pose,
    VertexConsumer consumer,
    Vec3 start,
    Vec3 end,
    Vec3 offset,
    float r,
    float g,
    float b,
    float a
  ) {
    float x0 = (float) (start.x - offset.x);
    float y0 = (float) (start.y - offset.y);
    float z0 = (float) (start.z - offset.z);
    float x1 = (float) (start.x + offset.x);
    float y1 = (float) (start.y + offset.y);
    float z1 = (float) (start.z + offset.z);
    float x2 = (float) (end.x + offset.x);
    float y2 = (float) (end.y + offset.y);
    float z2 = (float) (end.z + offset.z);
    float x3 = (float) (end.x - offset.x);
    float y3 = (float) (end.y - offset.y);
    float z3 = (float) (end.z - offset.z);

    consumer.addVertex(pose, x0, y0, z0).setColor(r, g, b, a);
    consumer.addVertex(pose, x1, y1, z1).setColor(r, g, b, a);
    consumer.addVertex(pose, x2, y2, z2).setColor(r, g, b, a);
    consumer.addVertex(pose, x3, y3, z3).setColor(r, g, b, a);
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

  private record LongPair(long first, long second) {
    private static LongPair ordered(long a, long b) {
      return a <= b ? new LongPair(a, b) : new LongPair(b, a);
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
