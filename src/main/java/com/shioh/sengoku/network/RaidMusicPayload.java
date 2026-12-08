package com.shioh.sengoku.network;

import com.shioh.sengoku.sengokuFabric;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;

public record RaidMusicPayload(int state) implements CustomPacketPayload {
   public static final Type<RaidMusicPayload> TYPE = new Type(sengokuFabric.asId("raid_music"));
   public static final StreamCodec<FriendlyByteBuf, RaidMusicPayload> CODEC = StreamCodec.of(
      (buf, payload) -> buf.writeByte(payload.state()), buf -> new RaidMusicPayload(buf.readByte())
   );

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }
}
