package com.shioh.sengoku.tag;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;

@Environment(EnvType.CLIENT)
public class FireflyBiomeTags {
   public static final TagKey<Biome> FIREFLY = TagKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath("shioh", "collections/firefly"));
}
