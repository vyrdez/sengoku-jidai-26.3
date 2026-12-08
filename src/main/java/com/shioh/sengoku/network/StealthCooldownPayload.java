package com.shioh.sengoku.network;

import com.shioh.sengoku.sengokuFabric;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;

public record StealthCooldownPayload(int ticks) implements CustomPacketPayload {
   public static final Type<StealthCooldownPayload> TYPE = new Type(sengokuFabric.asId("stealth_cooldown"));
   public static final StreamCodec<FriendlyByteBuf, StealthCooldownPayload> CODEC = StreamCodec.of(
      (buf, payload) -> buf.writeInt(payload.ticks()), buf -> new StealthCooldownPayload(buf.readInt())
   );

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }
}
