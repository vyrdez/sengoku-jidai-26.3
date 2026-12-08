package com.shioh.sengoku.network;

import com.shioh.sengoku.sengokuFabric;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;

public record CastleCombatMusicPayload(boolean active) implements CustomPacketPayload {
   public static final Type<CastleCombatMusicPayload> TYPE = new Type(sengokuFabric.asId("castle_combat_music"));
   public static final StreamCodec<FriendlyByteBuf, CastleCombatMusicPayload> CODEC = StreamCodec.of(
      (buf, payload) -> buf.writeBoolean(payload.active()), buf -> new CastleCombatMusicPayload(buf.readBoolean())
   );

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }
}
