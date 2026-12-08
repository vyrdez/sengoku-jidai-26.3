package com.shioh.sengoku.network;

import com.shioh.sengoku.sengokuFabric;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;

public record ShinobiMusicPayload(boolean active) implements CustomPacketPayload {
   public static final Type<ShinobiMusicPayload> TYPE = new Type(sengokuFabric.asId("shinobi_music"));
   public static final StreamCodec<FriendlyByteBuf, ShinobiMusicPayload> CODEC = StreamCodec.of(
      (buf, payload) -> buf.writeBoolean(payload.active()), buf -> new ShinobiMusicPayload(buf.readBoolean())
   );

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }
}
