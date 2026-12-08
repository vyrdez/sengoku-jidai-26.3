package com.shioh.sengoku.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;

@Environment(EnvType.CLIENT)
public class MusketSmokeParticle extends TextureSheetParticle {
   private final SpriteSet sprites;

   protected MusketSmokeParticle(ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, SpriteSet sprites) {
      super(level, x, y, z, xSpeed, ySpeed, zSpeed);
      this.sprites = sprites;
      this.gravity = -0.1F;
      this.lifetime = 40;
      this.quadSize = 0.7F;
      this.hasPhysics = false;
      this.alpha = 0.7F;
      this.rCol = 0.9F;
      this.gCol = 0.9F;
      this.bCol = 0.9F;
      this.setSpriteFromAge(sprites);
   }

   public void tick() {
      super.tick();
      this.alpha = Math.max(0.0F, 0.7F - 0.7F * this.age / this.lifetime);
      this.quadSize += 0.02F;
      this.setSpriteFromAge(this.sprites);
   }

   public ParticleRenderType getRenderType() {
      return ParticleRenderType.SINGLE_QUADS;
   }

   @Environment(EnvType.CLIENT)
   public static class Provider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprites;

      public Provider(SpriteSet sprites) {
         this.sprites = sprites;
      }

      public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, RandomSource random) {
         return new MusketSmokeParticle(level, x, y, z, xSpeed, ySpeed, zSpeed, this.sprites);
      }
   }
}
