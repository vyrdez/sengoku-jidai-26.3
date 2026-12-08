package com.shioh.sengoku.registry;

import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

public class ParticleRegistry {
   public static final SimpleParticleType POSTURE_SPARK = register("posture_spark", new SimpleParticleType(false) {});
   public static final SimpleParticleType BLOCK_PARTICLE = register("block_particle", new SimpleParticleType(false) {});
   public static final SimpleParticleType FOG = register("fog", new SimpleParticleType(false) {});
   public static final SimpleParticleType FOG_FLAT = register("fog_flat", new SimpleParticleType(false) {});
   public static final SimpleParticleType FOG_MIST = register("fog_mist", new SimpleParticleType(false) {});
   public static final SimpleParticleType BLOOD_PARTICLE = register("blood_particle", new SimpleParticleType(false) {});
   public static final SimpleParticleType DETECTION_PARTICLE = register("detection_particle", new SimpleParticleType(false) {});
   public static final SimpleParticleType FLOWING_LEAVES = register("flowing_leaves", new SimpleParticleType(false) {});
   public static final SimpleParticleType BUTTERFLY_YELLOW = register("butterfly_yellow", new SimpleParticleType(false) {});
   public static final SimpleParticleType BUTTERFLY_ORANGE = register("butterfly_orange", new SimpleParticleType(false) {});
   public static final SimpleParticleType BUTTERFLY_BLACK = register("butterfly_black", new SimpleParticleType(false) {});
   public static final SimpleParticleType MOTH = register("moth", new SimpleParticleType(false) {});
   public static final SimpleParticleType BUTTERFLY_BLUE = register("butterfly_blue", new SimpleParticleType(false) {});
   public static final SimpleParticleType FIREFLY = register("firefly", new SimpleParticleType(false) {});

   private static <T extends ParticleType<?>> T register(String name, T type) {
      return (T)Registry.register(BuiltInRegistries.PARTICLE_TYPE, Identifier.fromNamespaceAndPath("sengoku", name), type);
   }

   public static void init() {
   }
}
