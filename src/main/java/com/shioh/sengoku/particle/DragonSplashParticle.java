package com.shioh.sengoku.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;

@Environment(EnvType.CLIENT)
public class DragonSplashParticle extends TextureSheetParticle {
   private static final float MAX_QUAD_SIZE = 2.0F;
   private final SpriteSet sprites;

   protected DragonSplashParticle(ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, SpriteSet sprites) {
      super(level, x, y, z, xSpeed, ySpeed, zSpeed);
      this.sprites = sprites;
      this.lifetime = 20;
      this.quadSize = 1.5F;
      this.hasPhysics = true;
      this.gravity = 0.48F;
      this.rCol = 0.15F;
      this.gCol = 0.9F;
      this.bCol = 1.0F;
      this.setAlpha(0.85F);
      this.setSpriteFromAge(sprites);
   }

   public void tick() {
      super.tick();
      BlockPos pos = BlockPos.containing(this.x, this.y, this.z);
      if (this.level.getFluidState(pos).is(FluidTags.WATER)) {
         this.gravity = 0.0F;
         this.yd += 0.03;
         this.yd *= 0.9;
      } else {
         this.gravity = 0.48F;
      }

      float progress = (float)this.age / this.lifetime;
      float growth = progress < 0.5F ? 0.3F : 0.08F;
      this.quadSize = Math.min(this.quadSize + growth, 2.0F);
      this.xd *= 0.98;
      this.yd *= 0.98;
      this.zd *= 0.98;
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
         return new DragonSplashParticle(level, x, y, z, xSpeed, ySpeed, zSpeed, this.sprites);
      }
   }
}
