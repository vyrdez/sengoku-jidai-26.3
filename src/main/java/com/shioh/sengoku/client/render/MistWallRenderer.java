package com.shioh.sengoku.client.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class MistWallRenderer {
   public static void register() {
      // Mist rendering handled via MistFogDistanceMixin and MistFogColorMixin in 26.3
   }
}
