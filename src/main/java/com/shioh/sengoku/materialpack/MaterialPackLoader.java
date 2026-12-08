package com.shioh.sengoku.materialpack;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.shioh.sengoku.Constants;
import com.shioh.sengoku.platform.Services;
import com.shioh.sengoku.registry.WeaponRegistry;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;
import java.util.Collection;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import net.minecraft.world.item.Tier;
import org.apache.commons.io.FileUtils;

public class MaterialPackLoader {
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
   private static final Map<String, Tier> loadedMaterials = new HashMap<>();
   private static final Map<String, String> materialToDatapackName = new HashMap<>();
   private static final Set<String> initiallyLoadedPacks = new HashSet<>();
   private static boolean hasInitialized = false;

   public static void loadPacks() {
      if (hasInitialized) {
         Constants.LOG.warn("Attempted to load material packs after initialization - skipping");
      } else {
         File materialPacksFolder = new File(MaterialPackConstants.MATERIALPACK_SOURCE);
         File[] packFiles = materialPacksFolder.listFiles(file -> file.isDirectory() || file.getName().endsWith(".zip"));
         if (!materialPacksFolder.exists()) {
            if (!materialPacksFolder.mkdir()) {
               Constants.LOG.error("Failed to create sengoku_materials folder. This should never happen.");
               return;
            }

            Constants.LOG.info("Created material packs folder {}", materialPacksFolder.getName());
         } else if (packFiles != null && packFiles.length == 0) {
            cleanTargetFolders();
         }

         if (packFiles != null && packFiles.length != 0) {
            for (File packFile : packFiles) {
               String packName = packFile.getName();
               if (packFile.isDirectory()) {
                  processPackFolder(packFile);
               } else {
                  File extractDir = new File(materialPacksFolder, packName.substring(0, packName.length() - 4));

                  try {
                     if (extractDir.exists()) {
                        FileUtils.deleteDirectory(extractDir);
                     }

                     extractZip(packFile, extractDir);
                     processPackFolder(extractDir);
                     FileUtils.deleteDirectory(extractDir);
                  } catch (IOException e) {
                     Constants.LOG.error("Failed to process ZIP pack {}: {}.", packName, e.getMessage());
                  }
               }
            }

            Constants.LOG
               .info(
                  "Loaded the following material packs for Basic Weapons: {}",
                  initiallyLoadedPacks.stream().map(Object::toString).collect(Collectors.joining(", "))
               );
            hasInitialized = true;
         } else {
            Constants.LOG.info("No material packs found in {}", materialPacksFolder.getName());
         }
      }
   }

   private static void processPackFolder(File packFolder) {
      if (loadMaterialsFromPack(packFolder)) {
         copyResourcePackContent(packFolder);
         copyDataPackContent(packFolder);
         initiallyLoadedPacks.add(packFolder.getName());
      }
   }

   private static void extractZip(File zipFile, File targetDir) throws IOException {
      try (ZipFile zip = new ZipFile(zipFile)) {
         Enumeration<? extends ZipEntry> entries = zip.entries();

         while (entries.hasMoreElements()) {
            ZipEntry entry = entries.nextElement();
            File entryFile = new File(targetDir, entry.getName());
            if (entry.isDirectory()) {
               entryFile.mkdirs();
            } else {
               entryFile.getParentFile().mkdirs();

               try (
                  InputStream in = zip.getInputStream(entry);
                  FileOutputStream out = new FileOutputStream(entryFile);
               ) {
                  byte[] buffer = new byte[1024];

                  int len;
                  while ((len = in.read(buffer)) > 0) {
                     out.write(buffer, 0, len);
                  }
               }
            }
         }
      }
   }

   private static void copyResourcePackContent(File packFolder) {
      File assetsFolder = new File(packFolder, MaterialPackConstants.ASSETS_PATH);
      if (assetsFolder.exists()) {
         File resourcepacksFolder = new File(MaterialPackConstants.RESOURCEPACK_TARGET);
         if (!resourcepacksFolder.exists()) {
            resourcepacksFolder.mkdirs();
         }

         File targetFolder = new File(resourcepacksFolder, packFolder.getName());

         try {
            File[] assetContents = assetsFolder.listFiles(filex -> !filex.getName().equals("pack.mcmeta"));
            if (assetContents != null) {
               for (File file : assetContents) {
                  if (file.isDirectory()) {
                     FileUtils.copyDirectory(file, new File(targetFolder, MaterialPackConstants.ASSETS_PATH + "/" + file.getName()));
                  } else {
                     FileUtils.copyFile(file, new File(targetFolder, MaterialPackConstants.ASSETS_PATH + "/" + file.getName()));
                  }
               }
            }

            File packIcon = new File(packFolder, "pack.png");
            if (packIcon.exists()) {
               FileUtils.copyFile(packIcon, new File(targetFolder, "pack.png"));
            }

            File sourcePackMcmeta = new File(assetsFolder, "pack.mcmeta");
            if (sourcePackMcmeta.exists()) {
               FileUtils.copyFile(sourcePackMcmeta, new File(targetFolder, "pack.mcmeta"));
            } else {
               Constants.LOG.warn("No pack.mcmeta found in assets folder for {}", packFolder.getName());
            }
         } catch (IOException e) {
            Constants.LOG.error("Failed to copy resourcepack content from {}: {}", packFolder.getName(), e.getMessage());
         }
      }
   }

   private static void copyDataPackContent(File packFolder) {
      File dataFolder = new File(packFolder, MaterialPackConstants.DATA_PATH);
      if (dataFolder.exists()) {
         File datapacksFolder = new File(MaterialPackConstants.DATAPACK_TARGET);
         if (!datapacksFolder.exists()) {
            datapacksFolder.mkdirs();
         }

         File targetFolder = new File(datapacksFolder, packFolder.getName());

         try {
            File[] dataContents = dataFolder.listFiles(filex -> !filex.getName().equals("pack.mcmeta"));
            if (dataContents != null) {
               for (File file : dataContents) {
                  if (file.isDirectory()) {
                     FileUtils.copyDirectory(file, new File(targetFolder, MaterialPackConstants.DATA_PATH + "/" + file.getName()));
                  } else {
                     FileUtils.copyFile(file, new File(targetFolder, MaterialPackConstants.DATA_PATH + "/" + file.getName()));
                  }
               }
            }

            File packIcon = new File(packFolder, "pack.png");
            if (packIcon.exists()) {
               FileUtils.copyFile(packIcon, new File(targetFolder, "pack.png"));
            }

            File sourcePackMcmeta = new File(dataFolder, "pack.mcmeta");
            if (sourcePackMcmeta.exists()) {
               FileUtils.copyFile(sourcePackMcmeta, new File(targetFolder, "pack.mcmeta"));
            } else {
               Constants.LOG.warn("No pack.mcmeta found in data folder for {}", packFolder.getName());
            }
         } catch (IOException e) {
            Constants.LOG.error("Failed to copy datapack content from {}: {}", packFolder.getName(), e.getMessage());
         }
      }
   }

   private static boolean loadMaterialsFromPack(File packFolder) {
      File requirementsFile = new File(packFolder, "loading_requirements.json");
      if (requirementsFile.exists()) {
         try (BufferedReader reader = new BufferedReader(new FileReader(requirementsFile))) {
            JsonObject json = (JsonObject)GSON.fromJson(reader, JsonObject.class);
            if (json.has("requires_mod")) {
               String requiredMod = json.get("requires_mod").getAsString();
               if (!requiredMod.isEmpty() && !Services.PLATFORM.isModLoaded(requiredMod)) {
                  Constants.LOG.info("Skipping material pack {} - required mod {} is not loaded", packFolder.getName(), requiredMod);
                  return false;
               }
            }
         } catch (Exception e) {
            Constants.LOG.error("Failed to read loading requirements for pack {}: {}. It won't be enabled.", packFolder.getName(), e.getMessage());
            return false;
         }
      }

      File materialFolder = new File(packFolder, MaterialPackConstants.CUSTOM_MATERIALS_PATH);
      if (!materialFolder.exists()) {
         Constants.LOG.warn("Pack {} does not contain materials at expected path", packFolder.getName());
         return false;
      }

      File[] materialFiles = materialFolder.listFiles((dir, name) -> name.endsWith(".json"));
      if (materialFiles != null && materialFiles.length != 0) {
         for (File file : materialFiles) {
            try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
               JsonObject json = (JsonObject)GSON.fromJson(reader, JsonObject.class);
               String material_name = json.get("material_name").getAsString();
               int durability = json.get("durability").getAsInt();
               float attack_damage_bonus = json.get("attack_damage_bonus").getAsFloat();
               float attack_speed_bonus = json.get("attack_speed_bonus").getAsFloat();
               float reach_bonus = json.get("reach_bonus").getAsFloat();
               int enchantability = json.get("enchantability").getAsInt();
               String repair_ingredient = json.get("repair_ingredient").getAsString();
               EarlyLoadedMaterial material = new EarlyLoadedMaterial(
                  material_name, durability, attack_damage_bonus, attack_speed_bonus, reach_bonus, enchantability, repair_ingredient
               );
               loadedMaterials.put(material_name, material.createTier());
               materialToDatapackName.put(material_name, packFolder.getName());
               Constants.LOG.info("'{}' material found. smithing new weapons..", material_name);
               WeaponRegistry.registerAllWeaponsForMaterial(material_name);
            } catch (Exception e) {
               Constants.LOG.error("Failed to load material file {} from pack {}: {}", new Object[]{file.getName(), packFolder.getName(), e.getMessage()});
            }
         }

         return true;
      } else {
         Constants.LOG.warn("No material files found in pack {}", packFolder.getName());
         return false;
      }
   }

   public static Tier getMaterial(String name) {
      return loadedMaterials.get(name);
   }

   public static Collection<String> getMaterialNames() {
      return loadedMaterials.keySet();
   }

   public static Collection<String> getDatapackNames() {
      return materialToDatapackName.values();
   }

   public static boolean wasPackLoadedInitially(String packName) {
      return initiallyLoadedPacks.contains(packName);
   }

   private static void cleanTargetFolders() {
      if (!ableToDeleteDirectory(new File(MaterialPackConstants.RESOURCEPACK_TARGET))) {
         Constants.LOG.error("Failed to clean resource pack target folder. Please report this on the Basic Weapons issue tracker");
      }

      if (!ableToDeleteDirectory(new File(MaterialPackConstants.DATAPACK_TARGET))) {
         Constants.LOG.error("Failed to clean datapack target folder. Please report this on the Basic Weapons issue tracker");
      }
   }

   private static boolean ableToDeleteDirectory(File dir) {
      if (dir.exists()) {
         try {
            FileUtils.deleteDirectory(dir);
            return true;
         } catch (IOException e) {
            return false;
         }
      } else {
         return false;
      }
   }
}
