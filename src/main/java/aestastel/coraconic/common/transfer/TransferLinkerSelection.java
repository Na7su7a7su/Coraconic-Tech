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
import net.minecraft.core.GlobalPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/**
 * 转运连接器物品上记录的已选起点节点信息。
 *
 * <p>Selected source-node data stored in a data component on {@code TransferLinkerItem}.
 */
public record TransferLinkerSelection(
  GlobalPos pos,
  TransferType type,
  TransferNodeRole role
) {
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
            .forGetter(TransferLinkerSelection::role)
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
    TransferLinkerSelection::new
  );
}
