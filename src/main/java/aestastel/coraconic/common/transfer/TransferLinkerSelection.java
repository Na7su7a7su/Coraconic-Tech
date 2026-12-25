/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.transfer;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import org.jetbrains.annotations.Nullable;

/**
 * 转运连接器物品上记录的已选起点节点信息（支持可选的多面端子朝向）。
 */
public record TransferLinkerSelection(
  GlobalPos pos,
  TransferType type,
  TransferNodeRole role,
  Optional<Direction> face
) {
  public TransferLinkerSelection(
    GlobalPos pos,
    TransferType type,
    TransferNodeRole role
  ) {
    this(pos, type, role, Optional.empty());
  }

  public TransferLinkerSelection(
    GlobalPos pos,
    TransferType type,
    TransferNodeRole role,
    @Nullable Direction face
  ) {
    this(pos, type, role, Optional.ofNullable(face));
  }

  public @Nullable Direction faceOrNull() {
    return this.face.orElse(null);
  }

  public TransferLinkEndpoint endpoint() {
    return TransferLinkEndpoint.of(this.pos.pos(), faceOrNull());
  }

  public static final Codec<TransferLinkerSelection> CODEC =
    RecordCodecBuilder.create(instance ->
      instance
        .group(
          GlobalPos.CODEC.fieldOf("pos").forGetter(
            TransferLinkerSelection::pos
          ),
          Codec.STRING.xmap(TransferType::byId, TransferType::id)
            .fieldOf("type")
            .forGetter(TransferLinkerSelection::type),
          Codec.STRING.xmap(TransferNodeRole::byId, TransferNodeRole::id)
            .fieldOf("role")
            .forGetter(TransferLinkerSelection::role),
          Direction.CODEC.optionalFieldOf("face").forGetter(
            TransferLinkerSelection::face
          )
        )
        .apply(instance, TransferLinkerSelection::new)
    );

  public static final StreamCodec<
    RegistryFriendlyByteBuf,
    TransferLinkerSelection
  > STREAM_CODEC = StreamCodec.composite(
    GlobalPos.STREAM_CODEC,
    TransferLinkerSelection::pos,
    ByteBufCodecs.STRING_UTF8.map(TransferType::byId, TransferType::id),
    TransferLinkerSelection::type,
    ByteBufCodecs.STRING_UTF8.map(TransferNodeRole::byId, TransferNodeRole::id),
    TransferLinkerSelection::role,
    ByteBufCodecs.optional(Direction.STREAM_CODEC),
    TransferLinkerSelection::face,
    TransferLinkerSelection::new
  );
}
