package com.shioh.sengoku.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;

@Environment(EnvType.CLIENT)
public class BlockClashParticle extends SingleQuadParticle {
   protected final SpriteSet sprites;

   protected BlockClashParticle(ClientLevel world, double x, double y, double z, SpriteSet sprites) {
      super(world, x, y, z, sprites.first());
      this.sprites = sprites;
      this.lifetime = 8 + this.random.nextInt(4);
      this.quadSize = 1.5F;
      this.xd = 0.0;
      this.yd = 0.0;
      this.zd = 0.0;
      this.gravity = 0.0F;
      this.setSpriteFromAge(sprites);
   }

   public void tick() {
      super.tick();
      this.setSpriteFromAge(this.sprites);
   }

   protected SingleQuadParticle.Layer getLayer() {
      return SingleQuadParticle.Layer.OPAQUE;
   }

   @Environment(EnvType.CLIENT)
   public static class Provider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet spriteSet;

      public Provider(SpriteSet spriteSet) {
         this.spriteSet = spriteSet;
      }

      public Particle createParticle(SimpleParticleType type, ClientLevel world, double x, double y, double z, double vx, double vy, double vz, RandomSource random) {
         return new BlockClashParticle(world, x, y, z, this.spriteSet);
      }
   }
}
