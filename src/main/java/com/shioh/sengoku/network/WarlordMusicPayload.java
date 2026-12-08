package com.shioh.sengoku.network;

import com.shioh.sengoku.sengokuFabric;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;

public record WarlordMusicPayload(int phase) implements CustomPacketPayload {
   public static final Type<WarlordMusicPayload> TYPE = new Type(sengokuFabric.asId("warlord_music"));
   public static final StreamCodec<FriendlyByteBuf, WarlordMusicPayload> CODEC = StreamCodec.of(
      (buf, payload) -> buf.writeByte(payload.phase()), buf -> new WarlordMusicPayload(buf.readUnsignedByte())
   );

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }
}
