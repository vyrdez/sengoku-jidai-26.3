package com.shioh.sengoku.particle;

import com.shioh.sengoku.sengokuFabric;
import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

public class ModParticles {
   public static final SimpleParticleType MUSKET_SMOKE = FabricParticleTypes.simple();
   public static final SimpleParticleType GUNFIRE_FLASH = FabricParticleTypes.simple();
   public static final SimpleParticleType DRAGON_SPLASH = FabricParticleTypes.simple();

   public static void register() {
      Registry.register(BuiltInRegistries.PARTICLE_TYPE, Identifier.fromNamespaceAndPath("sengoku", "musket_smoke"), MUSKET_SMOKE);
      Registry.register(BuiltInRegistries.PARTICLE_TYPE, Identifier.fromNamespaceAndPath("sengoku", "gunfire_flash"), GUNFIRE_FLASH);
      Registry.register(BuiltInRegistries.PARTICLE_TYPE, Identifier.fromNamespaceAndPath("sengoku", "dragon_splash"), DRAGON_SPLASH);
      sengokuFabric.LOGGER.info("Registered custom musket particles");
      sengokuFabric.LOGGER.info("Registered dragon_splash particle");
   }
}
