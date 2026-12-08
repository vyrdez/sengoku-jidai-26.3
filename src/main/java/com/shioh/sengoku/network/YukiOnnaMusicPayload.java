package com.shioh.sengoku.network;

import com.shioh.sengoku.sengokuFabric;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;

public record YukiOnnaMusicPayload(boolean active) implements CustomPacketPayload {
   public static final Type<YukiOnnaMusicPayload> TYPE = new Type(sengokuFabric.asId("yuki_onna_music"));
   public static final StreamCodec<FriendlyByteBuf, YukiOnnaMusicPayload> CODEC = StreamCodec.of(
      (buf, payload) -> buf.writeBoolean(payload.active), buf -> new YukiOnnaMusicPayload(buf.readBoolean())
   );

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }
}
