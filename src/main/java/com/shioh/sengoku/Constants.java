package com.shioh.sengoku;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Constants {
   public static final String MOD_ID = "sengoku";
   public static final String MOD_NAME = "Sengoku Jidai";
   public static final Logger LOG = LoggerFactory.getLogger("Sengoku Jidai");
   public static final String PLAYER_ENTITY_INTERACTION_RANGE_MODIFIER_ID = "74a196e4-cd9e-4c93-8606-8e7f0afdc959";

   public static Identifier ID(String path) {
      return Identifier.fromNamespaceAndPath("sengoku", path);
   }

   public static boolean isDoorAiDebugEnabled() {
      try {
         String v = System.getProperty("sengoku.debug.doorai", "");
         if (!v.isEmpty()) {
            return v.equalsIgnoreCase("true") || v.equals("1");
         }
      } catch (Throwable var2) {
      }

      try {
         return FabricLoader.getInstance().isDevelopmentEnvironment();
      } catch (Throwable var1) {
         return false;
      }
   }
}
