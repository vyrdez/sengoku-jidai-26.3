package com.shioh.sengoku.particle;

import java.util.concurrent.atomic.AtomicInteger;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import org.joml.Vector3fc;

@Environment(EnvType.CLIENT)
public class ButterflyParticle extends TextureSheetParticle {
   private static final AtomicInteger ACTIVE_COUNT = new AtomicInteger(0);
   private static final double DESPAWN_RANGE = 32.0;
   private static final int RANGE_CHECK_INTERVAL = 20;
   private final SpriteSet sprites;
   private final float baseSize;
   private float heading;
   private float targetHeading;
   private double speed;
   private double targetSpeed;
   private double targetYd;
   private int wanderTicks;
   private static final int ANIMATION_LENGTH_TICKS = 7;
   private static final float MAX_TURN_RATE = 0.05F;
   private static final float ROLL_OFFSET = (float) (-Math.PI / 2);
   private float flapPhase;
   private final float flapSpeed;
   private boolean countedAsActive = true;

   public static int getActiveCount() {
      return ACTIVE_COUNT.get();
   }

   public static void resetActiveCount() {
      ACTIVE_COUNT.set(0);
   }

   public void remove() {
      if (this.countedAsActive) {
         this.countedAsActive = false;
         ACTIVE_COUNT.decrementAndGet();
      }

      super.remove();
   }

   protected ButterflyParticle(ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, SpriteSet sprites) {
      super(level, x, y, z, xSpeed, ySpeed, zSpeed);
      this.sprites = sprites;
      ACTIVE_COUNT.incrementAndGet();
      this.baseSize = 0.55F + this.random.nextFloat() * 0.2F;
      this.quadSize = this.baseSize;
      this.lifetime = Integer.MAX_VALUE;
      this.hasPhysics = false;
      this.gravity = 0.0F;
      this.heading = this.random.nextFloat() * (float) (Math.PI * 2);
      this.targetHeading = this.heading;
      this.speed = 0.06 + this.random.nextDouble() * 0.02;
      this.targetSpeed = this.speed;
      this.xd = Mth.cos(this.heading) * this.speed;
      this.zd = Mth.sin(this.heading) * this.speed;
      this.yd = (this.random.nextDouble() - 0.5) * 0.02;
      this.targetYd = this.yd;
      this.wanderTicks = 10 + this.random.nextInt(15);
      this.flapPhase = this.random.nextFloat() * (float) (Math.PI * 2);
      this.flapSpeed = 0.5F + this.random.nextFloat() * 0.3F;
      this.alpha = 1.0F;
      this.roll = 0.0F;
      this.oRoll = 0.0F;
      this.setSprite(this.sprites.get(0, 7));
   }

   public void tick() {
      this.xo = this.x;
      this.yo = this.y;
      this.zo = this.z;
      this.oRoll = this.roll;
      this.age++;
      if (this.age % 20 == 0) {
         Player nearest = this.level.getNearestPlayer(this.x, this.y, this.z, 32.0, false);
         if (nearest == null) {
            this.remove();
            return;
         }
      }

      if (--this.wanderTicks <= 0) {
         this.targetHeading = this.heading + (float)((this.random.nextDouble() - 0.5) * Math.PI * 0.9);
         this.targetSpeed = 0.02 + this.random.nextDouble() * 0.02;
         this.targetYd = (this.random.nextDouble() - 0.5) * 0.02;
         this.wanderTicks = 10 + this.random.nextInt(15);
      }

      float deltaAngle = Mth.wrapDegrees((this.targetHeading - this.heading) * (180.0F / (float)Math.PI)) * (float) (Math.PI / 180.0);
      if (deltaAngle > 0.05F) {
         deltaAngle = 0.05F;
      } else if (deltaAngle < -0.05F) {
         deltaAngle = -0.05F;
      }

      this.heading += deltaAngle;
      this.speed = Mth.lerp(0.05, this.speed, this.targetSpeed);
      this.flapPhase = this.flapPhase + this.flapSpeed;
      double flapBob = Mth.sin(this.flapPhase) * 0.008;
      this.yd = Mth.lerp(0.05, this.yd, this.targetYd) + flapBob;
      this.xd = Mth.cos(this.heading) * this.speed;
      this.zd = Mth.sin(this.heading) * this.speed;
      this.move(this.xd, this.yd, this.zd);
      this.quadSize = this.baseSize;
      this.setSprite(this.sprites.get(this.age % 7, 7));
   }

   @Override
   public void extract(QuadParticleRenderState renderState, Camera camera, float partialTicks) {
      double velX = this.xd;
      double velZ = this.zd;
      double horizLenSq = velX * velX + velZ * velZ;
      if (horizLenSq > 1.0E-8) {
         Vector3fc camUp = camera.upVector();
         Vector3fc camLeft = camera.leftVector();
         float screenRight = (float)(-(velX * camLeft.x() + velZ * camLeft.z()));
         float screenUp = (float)(velX * camUp.x() + velZ * camUp.z());
         float screenAngle = (float)Mth.atan2(screenUp, screenRight);
         this.roll = screenAngle + (float) (-Math.PI / 2);
         this.oRoll = this.roll;
      }

      super.extract(renderState, camera, partialTicks);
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
         return new ButterflyParticle(level, x, y, z, xSpeed, ySpeed, zSpeed, this.sprites);
      }
   }
}
