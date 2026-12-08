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
public class BloodParticle extends TextureSheetParticle {
   private final SpriteSet sprites;

   protected BloodParticle(ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, SpriteSet sprites) {
      super(level, x, y, z, xSpeed, ySpeed, zSpeed);
      this.sprites = sprites;
      this.gravity = 0.75F;
      this.lifetime = 20 + this.random.nextInt(20);
      this.quadSize = 0.15F + this.random.nextFloat() * 0.1F;
      this.hasPhysics = true;
      this.alpha = 1.0F;
      this.rCol = 0.6F + this.random.nextFloat() * 0.2F;
      this.gCol = 0.0F + this.random.nextFloat() * 0.1F;
      this.bCol = 0.0F + this.random.nextFloat() * 0.05F;
      this.setSpriteFromAge(sprites);
   }

   public void tick() {
      this.xo = this.x;
      this.yo = this.y;
      this.zo = this.z;
      if (this.age++ >= this.lifetime) {
         this.remove();
      } else {
         float ageRatio = (float)this.age / this.lifetime;
         this.alpha = Math.max(0.0F, 1.0F - ageRatio);
         this.quadSize = (0.15F + this.random.nextFloat() * 0.1F) * (1.0F - ageRatio * 0.5F);
         this.yd = this.yd - 0.04 * this.gravity;
         this.move(this.xd, this.yd, this.zd);
         this.xd *= 0.98;
         this.yd *= 0.98;
         this.zd *= 0.98;
         if (this.onGround) {
            this.xd *= 0.7;
            this.zd *= 0.7;
            if (Math.abs(this.yd) < 0.01) {
               this.yd = 0.0;
            }
         }

         this.setSpriteFromAge(this.sprites);
      }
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
         return new BloodParticle(level, x, y, z, xSpeed, ySpeed, zSpeed, this.sprites);
      }
   }
}
