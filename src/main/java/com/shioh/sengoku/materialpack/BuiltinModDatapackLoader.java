package com.shioh.sengoku.materialpack;

import com.shioh.sengoku.sengokuFabric;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.Stream;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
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

public class BuiltinModDatapackLoader implements RepositorySource {
   private static final PackSource SOURCE = PackSource.create(Component::copy, false);

   public void loadPacks(Consumer<Pack> packConsumer) {
      Optional<ModContainer> modContainer = FabricLoader.getInstance().getModContainer("sengoku");
      if (!modContainer.isEmpty()) {
         Set<String> seenPackIds = new HashSet<>();

         for (Path rootPath : modContainer.get().getRootPaths()) {
            Path datapacksRoot = rootPath.resolve("datapacks");
            if (Files.isDirectory(datapacksRoot)) {
               try (Stream<Path> children = Files.list(datapacksRoot)) {
                  children.filter(BuiltinModDatapackLoader::isValidDatapackDirectory).forEach(packPath -> addPack(packPath, seenPackIds, packConsumer));
               } catch (IOException e) {
                  sengokuFabric.LOGGER.warn("Failed to scan built-in datapacks at {}", datapacksRoot, e);
               }
            }
         }
      }
   }

   private static boolean isValidDatapackDirectory(Path path) {
      return Files.isDirectory(path) && Files.isRegularFile(path.resolve("pack.mcmeta")) && Files.isDirectory(path.resolve("data"));
   }

   private static void addPack(Path packPath, Set<String> seenPackIds, Consumer<Pack> packConsumer) {
      String folderName = packPath.getFileName().toString();
      String packIdPath = sanitizePath(folderName);
      String packId = "sengoku:builtin_datapacks/" + packIdPath;
      if (seenPackIds.add(packId)) {
         PackLocationInfo location = new PackLocationInfo(packId, Component.literal(folderName), SOURCE, Optional.empty());
         ResourcesSupplier resources = new ResourcesSupplier() {
            public net.minecraft.server.packs.PackMetadataResources openMetadata(PackLocationInfo info) {
               return new PathPackResources(info, packPath);
            }

            public Stream<PackResources> openResources(PackLocationInfo info, Metadata metadata) {
               return Stream.of(new PathPackResources(info, packPath));
            }
         };
         PackSelectionConfig selectionConfig = new PackSelectionConfig(false, Position.TOP, false);
         Pack pack = Pack.readMetaAndCreate(location, resources, PackType.SERVER_DATA, selectionConfig);
         if (pack != null) {
            packConsumer.accept(pack);
         }
      }
   }

   private static String sanitizePath(String input) {
      String lower = input.toLowerCase(Locale.ROOT).trim();
      String normalized = lower.replaceAll("[^a-z0-9._/\\-]+", "_");
      return normalized.replaceAll("_+", "_");
   }
}
