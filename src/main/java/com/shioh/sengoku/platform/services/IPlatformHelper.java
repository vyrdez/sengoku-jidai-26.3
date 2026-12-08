package com.shioh.sengoku.platform.services;

import java.io.File;
import net.minecraft.core.RegistryAccess;
import org.apache.commons.lang3.NotImplementedException;

public interface IPlatformHelper {
   String getPlatformName();

   boolean isModLoaded(String var1);

   boolean isDevelopmentEnvironment();

   default String getEnvironmentName() {
      return this.isDevelopmentEnvironment() ? "development" : "production";
   }

   default RegistryAccess getCurrentRegistryAccess() {
      throw new NotImplementedException("getCurrentRegistryAccess is not implemented!");
   }

   File getWorldDatapacksDirectory();

   boolean registerFurnaceFuels();
}
