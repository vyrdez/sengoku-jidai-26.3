package com.shioh.sengoku.registry;

import com.shioh.sengoku.sengokuFabric;
import com.shioh.sengoku.screen.BoilingPotMenu;
import com.shioh.sengoku.screen.SakeBreweryMenu;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.inventory.MenuType;

public class ModMenuTypes {
   public static MenuType<SakeBreweryMenu> SAKE_BREWERY;
   public static MenuType<BoilingPotMenu> BOILING_POT;

   public static void register() {
      MenuType<SakeBreweryMenu> type = new MenuType((i, playerInv) -> new SakeBreweryMenu(i, playerInv), FeatureFlagSet.of());
      SAKE_BREWERY = type;
      Registry.register(BuiltInRegistries.MENU, sengokuFabric.asId("sake_brewery"), SAKE_BREWERY);
      MenuType<BoilingPotMenu> boilingType = new MenuType((i, playerInv) -> new BoilingPotMenu(i, playerInv), FeatureFlagSet.of());
      BOILING_POT = boilingType;
      Registry.register(BuiltInRegistries.MENU, sengokuFabric.asId("boiling_pot"), BOILING_POT);
   }
}
