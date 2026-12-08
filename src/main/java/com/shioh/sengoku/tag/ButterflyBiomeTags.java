package com.shioh.sengoku.tag;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;

@Environment(EnvType.CLIENT)
public class ButterflyBiomeTags {
   public static final TagKey<Biome> BUTTERFLY_YELLOW = TagKey.create(
      Registries.BIOME, Identifier.fromNamespaceAndPath("shioh", "collections/butterfly_yellow")
   );
   public static final TagKey<Biome> BUTTERFLY_ORANGE = TagKey.create(
      Registries.BIOME, Identifier.fromNamespaceAndPath("shioh", "collections/butterfly_orange")
   );
   public static final TagKey<Biome> BUTTERFLY_BLACK = TagKey.create(
      Registries.BIOME, Identifier.fromNamespaceAndPath("shioh", "collections/butterfly_black")
   );
   public static final TagKey<Biome> BUTTERFLY_BLUE = TagKey.create(
      Registries.BIOME, Identifier.fromNamespaceAndPath("shioh", "collections/butterfly_blue")
   );
   public static final TagKey<Biome> MOTH = TagKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath("shioh", "collections/moth"));
}
