package com.shioh.sengoku.materialpack;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.repository.RepositorySource;
import net.minecraft.server.packs.repository.Pack.Metadata;
import net.minecraft.server.packs.repository.Pack.Position;
import net.minecraft.server.packs.repository.Pack.ResourcesSupplier;

public class ResourceAndDatapackCustomLoader implements RepositorySource {
   private final File packsFolder;
   private final boolean isRequired;
   private final PackType packType;
   private static final PackSource MATERIAL = PackSource.create(Component::copy, true);
   private static final Predicate<Path> IS_VALID_RESOURCE_PACK = pack -> Files.isDirectory(pack.resolve(MaterialPackConstants.ASSETS_PATH))
      && Files.isRegularFile(pack.resolve("pack.mcmeta"));
   private static final Predicate<Path> IS_VALID_DATA_PACK = pack -> Files.isDirectory(pack.resolve(MaterialPackConstants.DATA_PATH))
      && Files.isRegularFile(pack.resolve("pack.mcmeta"));

   public ResourceAndDatapackCustomLoader(PackType packType, boolean isRequired) {
      if (packType == PackType.CLIENT_RESOURCES) {
         this.packsFolder = new File(MaterialPackConstants.RESOURCEPACK_TARGET);
      } else {
         this.packsFolder = new File(MaterialPackConstants.DATAPACK_TARGET);
      }

      this.packType = packType;
      this.isRequired = isRequired;
   }

   private String formatPackName(String folderName) {
      String[] sections = folderName.split("_");
      if (sections.length >= 2) {
         String materialName = sections[1];
         String[] materialWords = materialName.split("-");
         StringBuilder formatted = new StringBuilder();

         for (String word : materialWords) {
            if (!word.isEmpty()) {
               formatted.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1).toLowerCase()).append(" ");
            }
         }

         return formatted.toString().trim() + (this.packType == PackType.CLIENT_RESOURCES ? " Material Resources" : " Material Data");
      } else {
         return folderName + (this.packType == PackType.CLIENT_RESOURCES ? " Material Resources" : " Material Data");
      }
   }

   public void loadPacks(Consumer<Pack> packConsumer) {
      if (this.packsFolder.exists() && this.packsFolder.isDirectory()) {
         File[] packs = this.packsFolder
            .listFiles(
               file -> (file.isDirectory() || file.getName().endsWith(".zip"))
                  && new File(file, "pack.mcmeta").exists()
                  && (this.packType == PackType.CLIENT_RESOURCES ? IS_VALID_RESOURCE_PACK.test(file.toPath()) : IS_VALID_DATA_PACK.test(file.toPath()))
            );
         if (packs != null) {
            for (File packFile : packs) {
               String packId = "sengoku:"
                  + (packFile.getName().endsWith(".zip") ? packFile.getName().substring(0, packFile.getName().length() - 4) : packFile.getName());
               final Path packPath = packFile.toPath();
               String displayName = this.formatPackName(packFile.getName());
               PackLocationInfo location = new PackLocationInfo(packId, Component.literal(displayName), MATERIAL, Optional.empty());
               ResourcesSupplier resources = new ResourcesSupplier() {
                  public net.minecraft.server.packs.PackMetadataResources openMetadata(PackLocationInfo info) {
                     return new PathPackResources(info, packPath);
                  }

                  public Stream<PackResources> openResources(PackLocationInfo info, Metadata metadata) {
                     return Stream.of(new PathPackResources(info, packPath));
                  }
               };
               PackSelectionConfig selectionConfig = new PackSelectionConfig(this.isRequired, Position.BOTTOM, true);
               Pack pack = Pack.readMetaAndCreate(location, resources, this.packType, selectionConfig);
               if (pack != null) {
                  packConsumer.accept(pack);
               }
            }
         }
      }
   }
}
