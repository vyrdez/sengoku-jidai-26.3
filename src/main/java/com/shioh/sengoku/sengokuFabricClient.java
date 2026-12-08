package com.shioh.sengoku;

import com.shioh.sengoku.registry.ModMenuTypes;
import com.shioh.sengoku.client.screen.SakeBreweryScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screens.MenuScreens;

@Environment(EnvType.CLIENT)
public class sengokuFabricClient implements ClientModInitializer {
   public void onInitializeClient() {
      try {
         if (ModMenuTypes.SAKE_BREWERY != null) {
            MenuScreens.register(ModMenuTypes.SAKE_BREWERY, SakeBreweryScreen::new);
         }
      } catch (Throwable t) {
         sengokuFabric.LOGGER.warn("Failed to register menu screens: {}", t.toString());
      }
   }
}
