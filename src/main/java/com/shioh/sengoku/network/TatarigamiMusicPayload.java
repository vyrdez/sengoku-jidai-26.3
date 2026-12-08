package com.shioh.sengoku.network;

import com.shioh.sengoku.sengokuFabric;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;

public record TatarigamiMusicPayload(boolean active) implements CustomPacketPayload {
   public static final Type<TatarigamiMusicPayload> TYPE = new Type(sengokuFabric.asId("tatarigami_music"));
   public static final StreamCodec<FriendlyByteBuf, TatarigamiMusicPayload> CODEC = StreamCodec.of(
      (buf, payload) -> buf.writeBoolean(payload.active), buf -> new TatarigamiMusicPayload(buf.readBoolean())
   );

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }
}
