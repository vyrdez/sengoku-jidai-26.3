package com.shioh.sengoku.network;

import com.shioh.sengoku.sengokuFabric;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;

public record CastleMusicPayload(boolean inside) implements CustomPacketPayload {
   public static final Type<CastleMusicPayload> TYPE = new Type(sengokuFabric.asId("castle_music"));
   public static final StreamCodec<FriendlyByteBuf, CastleMusicPayload> CODEC = StreamCodec.of(
      (buf, payload) -> buf.writeBoolean(payload.inside()), buf -> new CastleMusicPayload(buf.readBoolean())
   );

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }
}
