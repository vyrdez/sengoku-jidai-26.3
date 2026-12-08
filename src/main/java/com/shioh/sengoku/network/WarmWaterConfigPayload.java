package com.shioh.sengoku.network;

import com.shioh.sengoku.sengokuFabric;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;

public record WarmWaterConfigPayload(boolean enabled) implements CustomPacketPayload {
   public static final Type<WarmWaterConfigPayload> TYPE = new Type(sengokuFabric.asId("warm_water_config"));
   public static final StreamCodec<FriendlyByteBuf, WarmWaterConfigPayload> CODEC = StreamCodec.of(
      (buf, payload) -> buf.writeBoolean(payload.enabled), buf -> new WarmWaterConfigPayload(buf.readBoolean())
   );

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }
}
