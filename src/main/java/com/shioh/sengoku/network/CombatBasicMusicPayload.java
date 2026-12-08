package com.shioh.sengoku.network;

import com.shioh.sengoku.sengokuFabric;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;

public record CombatBasicMusicPayload(boolean active) implements CustomPacketPayload {
   public static final Type<CombatBasicMusicPayload> TYPE = new Type(sengokuFabric.asId("combat_basic_music"));
   public static final StreamCodec<FriendlyByteBuf, CombatBasicMusicPayload> CODEC = StreamCodec.of(
      (buf, payload) -> buf.writeBoolean(payload.active()), buf -> new CombatBasicMusicPayload(buf.readBoolean())
   );

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }
}
