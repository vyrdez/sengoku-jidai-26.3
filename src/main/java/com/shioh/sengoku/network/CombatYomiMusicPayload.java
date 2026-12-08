package com.shioh.sengoku.network;

import com.shioh.sengoku.sengokuFabric;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;

public record CombatYomiMusicPayload(boolean active) implements CustomPacketPayload {
   public static final Type<CombatYomiMusicPayload> TYPE = new Type(sengokuFabric.asId("yomi_music"));
   public static final StreamCodec<FriendlyByteBuf, CombatYomiMusicPayload> CODEC = StreamCodec.of(
      (buf, payload) -> buf.writeBoolean(payload.active()), buf -> new CombatYomiMusicPayload(buf.readBoolean())
   );

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }
}
