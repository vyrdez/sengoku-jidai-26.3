package com.shioh.sengoku.network;

import com.shioh.sengoku.sengokuFabric;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;

public record VillageMusicPayload(boolean inside) implements CustomPacketPayload {
   public static final Type<VillageMusicPayload> TYPE = new Type(sengokuFabric.asId("village_music"));
   public static final StreamCodec<FriendlyByteBuf, VillageMusicPayload> CODEC = StreamCodec.of(
      (buf, payload) -> buf.writeBoolean(payload.inside), buf -> new VillageMusicPayload(buf.readBoolean())
   );

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }
}
