package com.shioh.sengoku.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.stream.JsonReader;
import com.shioh.sengoku.sengokuFabric;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class BedShapeState {
   public static boolean needsToBeChecked = false;
   public static boolean isPillowedPackActive = false;
   public static boolean isPillowedConnectedPackActive = false;
   public static boolean silent = false;

   @Environment(EnvType.CLIENT)
   public static void checkClientResourcepacks() {
      if (net.fabricmc.loader.api.FabricLoader.getInstance().getEnvironmentType() != EnvType.CLIENT) {
         return;
      }
      String clientutilClassName = "com.shioh.sengoku.util.client.ClientUtils";
      String packCheckerMethodName = "checkActiveResourcePacks";

      try {
         Class<?> clientutilClass = Class.forName(clientutilClassName);
         clientutilClass.getMethod(packCheckerMethodName).invoke(null);
         if (!silent) {
            sengokuFabric.LOGGER.info("Active resource packs checked successfully.");
            silent = true;
         }
      } catch (ClassNotFoundException | NoSuchMethodException | IllegalAccessException | InvocationTargetException e) {
         sengokuFabric.LOGGER.warn("Failed to check active resource packs: " + e.getMessage());
         needsToBeChecked = false;
      }
   }

   @Environment(EnvType.SERVER)
   public static class ServerConfig {
      private static final File folder = new File("config");
      private static File mBedVConfig;
      public static Gson configGson = new GsonBuilder().setPrettyPrinting().create();
      private static final String pillowedName = "pillowedUnconnectedShape";
      private static final String pillowedConnectedName = "pillowedConnectedShape";

      public static void checkServerConfig() {
         createServerConfig();
         readServerConfig();
      }

      private static void createServerConfig() {
         if (!folder.exists()) {
            folder.mkdir();
         }

         if (folder.isDirectory()) {
            mBedVConfig = new File(folder, "morebedvariants.json");
            boolean seemsValid;
            if (mBedVConfig.exists()) {
               try {
                  String mBedVConfigJson = Files.readString(Path.of(mBedVConfig.getPath()));
                  seemsValid = mBedVConfigJson.trim().startsWith("{");
               } catch (IOException e) {
                  throw new RuntimeException(e);
               }
            } else {
               seemsValid = true;
            }

            if (!mBedVConfig.exists() || !seemsValid) {
               if (!seemsValid) {
                  sengokuFabric.LOGGER.info("Found invalid config file, creating new config file at './config/morebedvariants.json'.");
               }

               try {
                  mBedVConfig.createNewFile();
                  JsonObject defaultConfig = new JsonObject();
                  defaultConfig.addProperty("pillowedUnconnectedShape", false);
                  defaultConfig.addProperty("pillowedConnectedShape", false);

                  try (FileWriter writer = new FileWriter(mBedVConfig)) {
                     configGson.toJson(defaultConfig, writer);
                  }
               } catch (IOException e) {
                  throw new RuntimeException(e);
               }
            }
         }
      }

      private static void readServerConfig() {
         try {
            JsonReader mBedVConfigJsonReader = configGson.newJsonReader(new FileReader(mBedVConfig));
            JsonObject config = JsonParser.parseReader(mBedVConfigJsonReader).getAsJsonObject();
            BedShapeState.isPillowedPackActive = config.get("pillowedUnconnectedShape").getAsBoolean();
            BedShapeState.isPillowedConnectedPackActive = config.get("pillowedConnectedShape").getAsBoolean();
            BedShapeState.needsToBeChecked = false;
         } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
         }
      }

      public static void writeServerConfig() {
         boolean isPillowedConnectedShape = BedShapeState.isPillowedConnectedPackActive;
         boolean isPillowedShape = !isPillowedConnectedShape && BedShapeState.isPillowedPackActive;
         mBedVConfig = new File(folder, "morebedvariants.json");

         try {
            JsonObject config = new JsonObject();
            config.addProperty("pillowedUnconnectedShape", isPillowedShape);
            config.addProperty("pillowedConnectedShape", isPillowedConnectedShape);

            try (FileWriter writer = new FileWriter(mBedVConfig)) {
               configGson.toJson(config, writer);
            }
         } catch (IOException e) {
            sengokuFabric.LOGGER.warn("Failed to write bed shape settings to config file at './config/morebedvariants.json': {}", e.getMessage());
         }

         BedShapeState.isPillowedPackActive = isPillowedShape;
         BedShapeState.isPillowedConnectedPackActive = isPillowedConnectedShape;
      }
   }
}
