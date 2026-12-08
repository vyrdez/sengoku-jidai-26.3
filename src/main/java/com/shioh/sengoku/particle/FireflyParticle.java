package com.shioh.sengoku.particle;

import java.util.concurrent.atomic.AtomicInteger;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;

@Environment(EnvType.CLIENT)
public class FireflyParticle extends TextureSheetParticle {
   private static final AtomicInteger ACTIVE_COUNT = new AtomicInteger(0);
   private static final double DESPAWN_RANGE = 24.0;
   private static final int RANGE_CHECK_INTERVAL = 20;
   private final SpriteSet sprites;
   private final float baseSize;
   private double targetXd;
   private double targetYd;
   private double targetZd;
   private int wanderTicks;
   private float blinkPhase;
   private final float blinkSpeed;
   private final float minGlow;
   private final float maxGlow;
   private boolean countedAsActive = true;

   public static int getActiveCount() {
      return ACTIVE_COUNT.get();
   }

   public static void resetActiveCount() {
      ACTIVE_COUNT.set(0);
   }

   protected FireflyParticle(ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, SpriteSet sprites) {
      super(level, x, y, z, xSpeed, ySpeed, zSpeed);
      this.sprites = sprites;
      ACTIVE_COUNT.incrementAndGet();
      this.baseSize = 0.08F + this.random.nextFloat() * 0.03F;
      this.quadSize = this.baseSize;
      this.lifetime = Integer.MAX_VALUE;
      this.hasPhysics = false;
      this.gravity = 0.0F;
      this.xd = (this.random.nextDouble() - 0.5) * 0.03;
      this.yd = (this.random.nextDouble() - 0.5) * 0.014;
      this.zd = (this.random.nextDouble() - 0.5) * 0.03;
      this.targetXd = this.xd;
      this.targetYd = this.yd;
      this.targetZd = this.zd;
      this.wanderTicks = 10 + this.random.nextInt(15);
      this.blinkPhase = this.random.nextFloat() * (float) (Math.PI * 2);
      this.blinkSpeed = 0.06F + this.random.nextFloat() * 0.05F;
      this.minGlow = 0.05F;
      this.maxGlow = 0.9F + this.random.nextFloat() * 0.1F;
      this.rCol = 1.0F;
      this.gCol = 0.85F + this.random.nextFloat() * 0.15F;
      this.bCol = 0.15F + this.random.nextFloat() * 0.15F;
      this.alpha = 1.0F;
      this.setSprite(this.sprites.get(this.random));
   }

   public void remove() {
      if (this.countedAsActive) {
         this.countedAsActive = false;
         ACTIVE_COUNT.decrementAndGet();
      }

      super.remove();
   }

   public void tick() {
      this.xo = this.x;
      this.yo = this.y;
      this.zo = this.z;
      this.age++;
      if (this.age % 20 == 0) {
         Player nearest = this.level.getNearestPlayer(this.x, this.y, this.z, 24.0, false);
         if (nearest == null) {
            this.remove();
            return;
         }
      }

      if (--this.wanderTicks <= 0) {
         this.targetXd = (this.random.nextDouble() - 0.5) * 0.05;
         this.targetYd = (this.random.nextDouble() - 0.5) * 0.02;
         this.targetZd = (this.random.nextDouble() - 0.5) * 0.05;
         this.wanderTicks = 10 + this.random.nextInt(15);
      }

      this.xd = Mth.lerp(0.05, this.xd, this.targetXd);
      this.yd = Mth.lerp(0.05, this.yd, this.targetYd);
      this.zd = Mth.lerp(0.05, this.zd, this.targetZd);
      this.move(this.xd, this.yd, this.zd);
      this.blinkPhase = this.blinkPhase + this.blinkSpeed;
      float pulse = (Mth.sin(this.blinkPhase) + 1.0F) * 0.5F;
      this.alpha = Mth.lerp(pulse, this.minGlow, this.maxGlow);
      this.quadSize = this.baseSize;
   }

   public ParticleRenderType getRenderType() {
      return ParticleRenderType.SINGLE_QUADS;
   }

   public int getLightColor(float partialTick) {
      return 15728880;
   }

   @Environment(EnvType.CLIENT)
   public static class Provider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprites;

      public Provider(SpriteSet sprites) {
         this.sprites = sprites;
      }

      public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, RandomSource random) {
         return new FireflyParticle(level, x, y, z, xSpeed, ySpeed, zSpeed, this.sprites);
      }
   }
}
