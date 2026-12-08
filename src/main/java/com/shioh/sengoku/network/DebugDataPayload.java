package com.shioh.sengoku.network;

import com.shioh.sengoku.sengokuFabric;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;

public record DebugDataPayload(List<String> lines) implements CustomPacketPayload {
   public static final Type<DebugDataPayload> TYPE = new Type(sengokuFabric.asId("debug_data"));
   public static final StreamCodec<FriendlyByteBuf, DebugDataPayload> CODEC = StreamCodec.of((buf, payload) -> {
      buf.writeVarInt(payload.lines().size());

      for (String s : payload.lines()) {
         buf.writeUtf(s);
      }
   }, buf -> {
      int size = buf.readVarInt();
      List<String> lines = new ArrayList<>();

      for (int i = 0; i < size; i++) {
         lines.add(buf.readUtf(32767));
      }

      return new DebugDataPayload(lines);
   });

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }
}
