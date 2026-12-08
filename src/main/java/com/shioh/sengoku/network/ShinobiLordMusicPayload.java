package com.shioh.sengoku.network;

import com.shioh.sengoku.sengokuFabric;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;

public record ShinobiLordMusicPayload(int phase) implements CustomPacketPayload {
   public static final Type<ShinobiLordMusicPayload> TYPE = new Type(sengokuFabric.asId("shinobi_lord_music"));
   public static final StreamCodec<FriendlyByteBuf, ShinobiLordMusicPayload> CODEC = StreamCodec.of(
      (buf, payload) -> buf.writeByte(payload.phase()), buf -> new ShinobiLordMusicPayload(buf.readUnsignedByte())
   );

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }
}
