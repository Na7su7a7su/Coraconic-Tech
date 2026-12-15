/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.transfer;

import io.netty.buffer.ByteBuf;
import java.util.Objects;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import org.jetbrains.annotations.Nullable;

/**
 * 远程转发子频道唯一键：由介质类型、作用域（公共/私有）、所有者（仅私有）与名称组成。
 *
 * <p>Immutable identifier for a remote forwarder channel keyed by
 * {@link TransferType}, {@link TransferChannelScope}, optional owner UUID
 * (non-null only for {@link TransferChannelScope#PRIVATE}), and normalized name.
 */
public record TransferChannelKey(
  TransferType type,
  TransferChannelScope scope,
  @Nullable UUID owner,
  String name
) {

  public static final int MAX_NAME_LENGTH = 32;

  private static final String TAG_TYPE = "type";
  private static final String TAG_SCOPE = "scope";
  private static final String TAG_OWNER = "owner";
  private static final String TAG_NAME = "name";

  public static final StreamCodec<ByteBuf, TransferChannelKey> STREAM_CODEC =
    new StreamCodec<>() {
      @Override
      public TransferChannelKey decode(ByteBuf buf) {
        int typeOrd = ByteBufCodecs.VAR_INT.decode(buf);
        TransferType[] types = TransferType.values();
        TransferType type =
          typeOrd >= 0 && typeOrd < types.length
            ? types[typeOrd]
            : TransferType.ENERGY;
        TransferChannelScope scope = TransferChannelScope.byOrdinal(
          ByteBufCodecs.VAR_INT.decode(buf)
        );
        boolean hasOwner = buf.readBoolean();
        UUID owner = hasOwner ? UUIDUtil.STREAM_CODEC.decode(buf) : null;
        String name = ByteBufCodecs.stringUtf8(MAX_NAME_LENGTH).decode(buf);
        if (scope == TransferChannelScope.PUBLIC) {
          owner = null;
        }
        return new TransferChannelKey(type, scope, owner, name);
      }

      @Override
      public void encode(ByteBuf buf, TransferChannelKey key) {
        ByteBufCodecs.VAR_INT.encode(buf, key.type().ordinal());
        ByteBufCodecs.VAR_INT.encode(buf, key.scope().ordinal());
        boolean hasOwner =
          key.scope() == TransferChannelScope.PRIVATE && key.owner() != null;
        buf.writeBoolean(hasOwner);
        if (hasOwner) {
          UUIDUtil.STREAM_CODEC.encode(buf, key.owner());
        }
        ByteBufCodecs.stringUtf8(MAX_NAME_LENGTH).encode(buf, key.name());
      }
    };

  public TransferChannelKey {
    Objects.requireNonNull(type, "type");
    Objects.requireNonNull(scope, "scope");
    name = normalizeName(name);
    if (name.isEmpty()) {
      throw new IllegalArgumentException("Channel name must not be blank");
    }
    if (scope == TransferChannelScope.PUBLIC) {
      owner = null;
    } else if (owner == null) {
      throw new IllegalArgumentException(
        "Private channel must specify an owner UUID"
      );
    }
  }

  /** 将用户输入频道名规范化（去除首尾空白并截断至最大长度），空白时返回空串。 */
  public static String normalizeName(@Nullable String raw) {
    if (raw == null) {
      return "";
    }
    String trimmed = raw.trim();
    if (trimmed.length() > MAX_NAME_LENGTH) {
      return trimmed.substring(0, MAX_NAME_LENGTH).trim();
    }
    return trimmed;
  }

  @Nullable
  public static TransferChannelKey create(
    TransferType type,
    TransferChannelScope scope,
    @Nullable UUID owner,
    @Nullable String rawName
  ) {
    String normalized = normalizeName(rawName);
    if (normalized.isEmpty()) {
      return null;
    }
    if (scope == TransferChannelScope.PRIVATE && owner == null) {
      return null;
    }
    return new TransferChannelKey(
      type,
      scope,
      scope == TransferChannelScope.PRIVATE ? owner : null,
      normalized
    );
  }

  public static TransferChannelKey ofPublic(TransferType type, String name) {
    return new TransferChannelKey(
      type,
      TransferChannelScope.PUBLIC,
      null,
      name
    );
  }

  public static TransferChannelKey ofPrivate(
    TransferType type,
    UUID owner,
    String name
  ) {
    return new TransferChannelKey(
      type,
      TransferChannelScope.PRIVATE,
      owner,
      name
    );
  }

  /** 判断指定玩家是否可在频道列表中看到该频道。 */
  public boolean isVisibleTo(UUID playerId) {
    return (
      this.scope == TransferChannelScope.PUBLIC ||
      Objects.equals(this.owner, playerId)
    );
  }

  /** 判断指定玩家是否有权限绑定或删除该频道。 */
  public boolean canModify(UUID playerId) {
    return (
      this.scope == TransferChannelScope.PUBLIC ||
      Objects.equals(this.owner, playerId)
    );
  }

  public CompoundTag save() {
    CompoundTag tag = new CompoundTag();
    tag.putString(TAG_TYPE, this.type.id());
    tag.putString(TAG_SCOPE, this.scope.id());
    if (this.scope == TransferChannelScope.PRIVATE && this.owner != null) {
      tag.putUUID(TAG_OWNER, this.owner);
    }
    tag.putString(TAG_NAME, this.name);
    return tag;
  }

  @Nullable
  public static TransferChannelKey load(CompoundTag tag) {
    if (!tag.contains(TAG_TYPE) || !tag.contains(TAG_NAME)) {
      return null;
    }
    TransferType type = TransferType.byId(tag.getString(TAG_TYPE));
    TransferChannelScope scope = TransferChannelScope.byId(
      tag.getString(TAG_SCOPE)
    );
    UUID owner =
      scope == TransferChannelScope.PRIVATE && tag.hasUUID(TAG_OWNER)
        ? tag.getUUID(TAG_OWNER)
        : null;
    return create(type, scope, owner, tag.getString(TAG_NAME));
  }
}
