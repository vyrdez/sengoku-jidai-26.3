package com.shioh.sengoku.client;

import com.shioh.sengoku.config.SengokuConfig;
import com.shioh.sengoku.registry.ParticleRegistry;
import com.shioh.sengoku.system.MistWeatherSystem;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.server.level.ParticleStatus;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.phys.Vec3;

@Environment(EnvType.CLIENT)
public final class MistWeatherClientHandler {
   private static int cachedMistRenderableEntityCount = 0;
   private static int cachedMistRenderableEntitySampleTick = -1000;
   private static double mistLastPlayerX = Double.NaN;
   private static double mistLastPlayerZ = Double.NaN;
   private static final int BASE_MAX_ACTIVE_MIST_PARTICLES = 90;
   private static final AtomicInteger ACTIVE_MIST_COUNT = new AtomicInteger(0);
   private static int tickCounter = 0;

   private MistWeatherClientHandler() {
   }

   private static int getMaxActiveMistParticles(SengokuConfig cfg) {
      double mult = Math.max(0.1, Math.min(3.0, cfg.mistFogDensityMultiplier));
      return Math.max(5, (int)Math.round(90.0 * mult));
   }

   public static void registerParticleFactory() {
      ParticleProviderRegistry.getInstance().register(ParticleRegistry.FOG_MIST, MistWeatherClientHandler.MistWeatherFogParticleProvider::new);
   }

   public static void clientTick() {
      Minecraft mcForFog = Minecraft.getInstance();
      if (!mcForFog.isPaused()) {
         LocalPlayer fogPlayer = mcForFog.player;
         boolean mistFogActive = fogPlayer != null
            && SengokuConfig.getInstance().mistDistantHorizonsMode
            && fogPlayer.hasEffect(net.minecraft.world.effect.MobEffects.BLINDNESS);
         if (mistFogActive) {
            MistFogState.mistStrength = Math.min(1.0F, MistFogState.mistStrength + 0.09F);
         } else if (MistFogState.mistStrength > 0.0F) {
            MistFogState.mistStrength = Math.max(0.0F, MistFogState.mistStrength - 0.09F);
         }
      }
      tickCounter++;
      if (tickCounter % 2 == 0) {
         Minecraft client = Minecraft.getInstance();
         SengokuConfig cfg0 = SengokuConfig.getInstance();
         if (cfg0.fogParticlesEnabled) {
            if (!client.isPaused()) {
               LocalPlayer player = client.player;
               if (player != null) {
                  double playerX = player.getX();
                  double playerZ = player.getZ();
                  double horizontalSpeed = 0.0;
                  if (!Double.isNaN(mistLastPlayerX) && !Double.isNaN(mistLastPlayerZ)) {
                     double mdx = playerX - mistLastPlayerX;
                     double mdz = playerZ - mistLastPlayerZ;
                     horizontalSpeed = Math.sqrt(mdx * mdx + mdz * mdz);
                  }

                  mistLastPlayerX = playerX;
                  mistLastPlayerZ = playerZ;
                  if (player.level().dimension() == Level.OVERWORLD) {
                     if (MistWeatherSystem.isMisty(player.level())) {
                        ClientLevel level = (ClientLevel)player.level();
                        BlockPos playerPos = player.blockPosition();
                        int radius = 48;
                        int stride = 12;
                        int maxParticlesPerTick = 14;
                        int particlesSpawned = 0;

                        for (int dx = -48; dx <= 48; dx += 12) {
                           for (int dz = -48; dz <= 48 && particlesSpawned < 14; dz += 12) {
                              if (!(level.getRandom().nextFloat() > 0.1F)) {
                                 int x = playerPos.getX() + dx;
                                 int z = playerPos.getZ() + dz;
                                 int surfaceY = level.getHeight(Types.MOTION_BLOCKING, x, z);
                                 BlockPos surfacePos = new BlockPos(x, surfaceY - 1, z);
                                 BlockState state = level.getBlockState(surfacePos);
                                 if (!state.isAir() && state.getFluidState().isEmpty()) {
                                    double px = x + level.getRandom().nextFloat();
                                    double py = surfaceY + level.getRandom().nextFloat();
                                    double pz = z + level.getRandom().nextFloat();
                                    BlockPos centerChk = new BlockPos((int)Math.floor(px), (int)Math.floor(py), (int)Math.floor(pz));

                                    try {
                                       boolean foundLeaves = false;

                                       for (int dy = -1; dy <= 3; dy++) {
                                          BlockState bs = level.getBlockState(centerChk.offset(0, dy, 0));
                                          if (bs.is(BlockTags.LEAVES) || bs.getBlock() instanceof LeavesBlock) {
                                             foundLeaves = true;
                                             break;
                                          }
                                       }

                                       if (foundLeaves) {
                                          continue;
                                       }
                                    } catch (Throwable var81) {
                                    }

                                    level.addParticle(ParticleRegistry.FOG_FLAT, true, false, px, py, pz, 0.0, 0.0, 0.0);
                                    particlesSpawned++;
                                 }
                              }
                           }

                           if (particlesSpawned >= 14) {
                              break;
                           }
                        }

                        SengokuConfig cfg = cfg0;
                        if (cfg.mistFogParticlesEnabled) {
                           int maxActive = getMaxActiveMistParticles(cfg);
                           if (ACTIVE_MIST_COUNT.get() < maxActive) {
                              int minRadius = 24;
                              int configuredMax = Math.max(8, Math.min(64, cfg.mistFogMaxRange));
                              int maxRadius = Math.max(26, configuredMax);
                              int fogPerTick = 8;

                              try {
                                 ParticleStatus p = (ParticleStatus)client.options.particles().get();
                                 if (p == ParticleStatus.DECREASED) {
                                    fogPerTick = 5;
                                 } else if (p == ParticleStatus.MINIMAL) {
                                    fogPerTick = 2;
                                 }
                              } catch (Throwable var80) {
                              }

                              int renderEntityCount = getApproxRenderableEntityCount(client, level, player);
                              float entityScale = 1.0F;
                              if (renderEntityCount >= 220) {
                                 entityScale = 0.25F;
                              } else if (renderEntityCount >= 160) {
                                 entityScale = 0.4F;
                              } else if (renderEntityCount >= 100) {
                                 entityScale = 0.6F;
                              } else if (renderEntityCount >= 60) {
                                 entityScale = 0.8F;
                              }

                              fogPerTick = Math.max(1, Math.round(fogPerTick * entityScale));
                              int movementBoost = 0;
                              if (horizontalSpeed > 0.02) {
                                 movementBoost = Math.min(5, (int)Math.floor((horizontalSpeed - 0.02) * 24.0));
                              }

                              fogPerTick = Math.min(10, fogPerTick + movementBoost);
                              fogPerTick = Math.max(1, (int)Math.round(fogPerTick * Math.max(0.1, Math.min(3.0, cfg.mistFogDensityMultiplier))));
                              int roomLeft = maxActive - ACTIVE_MIST_COUNT.get();
                              fogPerTick = Math.min(fogPerTick, roomLeft);
                              double minSeparation = 4.0;
                              double minSeparationSq = 16.0;
                              List<double[]> chosenSpawns = new ArrayList<>();
                              int fogSpawned = 0;
                              int attempts = 0;
                              int maxAttempts = fogPerTick * 4;
                              Vec3 velocity = player.getDeltaMovement();
                              double velLen = Math.sqrt(velocity.x * velocity.x + velocity.z * velocity.z);
                              double leadScale = Math.min(10.0, Math.max(0.0, velLen * 18.0));
                              double leadX = velLen > 1.0E-4 ? velocity.x / velLen * leadScale : 0.0;
                              double leadZ = velLen > 1.0E-4 ? velocity.z / velLen * leadScale : 0.0;
                              double centerX = playerX + leadX;
                              double centerZ = playerZ + leadZ;
                              double nearMin = 20.0;
                              double nearMax = Math.max(24.0, Math.min(maxRadius * 0.6, 48.0));
                              double nearChance = 0.65;

                              while (fogSpawned < fogPerTick && attempts < maxAttempts) {
                                 attempts++;
                                 boolean nearSample = level.getRandom().nextDouble() < 0.65;
                                 double ringMin = nearSample ? 20.0 : 24.0;
                                 double ringMax = nearSample ? nearMax : maxRadius;
                                 double r = ringMin + (ringMax - ringMin) * Math.sqrt(level.getRandom().nextDouble());
                                 double a = level.getRandom().nextDouble() * (Math.PI * 2);
                                 double px = centerX + Math.cos(a) * r;
                                 double pz = centerZ + Math.sin(a) * r;
                                 int surfaceY = level.getHeight(Types.MOTION_BLOCKING, (int)Math.floor(px), (int)Math.floor(pz));
                                 BlockPos groundCheck = new BlockPos((int)Math.floor(px), surfaceY - 1, (int)Math.floor(pz));
                                 BlockState groundState = level.getBlockState(groundCheck);
                                 boolean isWaterSurface = !groundState.getFluidState().isEmpty() && level.getFluidState(groundCheck.above()).isEmpty();
                                 if (!groundState.isAir() && (groundState.getFluidState().isEmpty() || isWaterSurface)) {
                                    double py = surfaceY + level.getRandom().nextDouble() * 4.0;
                                    boolean tooClose = false;
                                    Iterator var72 = chosenSpawns.iterator();

                                    while (true) {
                                       if (var72.hasNext()) {
                                          double[] other = (double[])var72.next();
                                          double dx = px - other[0];
                                          double dy = py - other[1];
                                          double dz = pz - other[2];
                                          if (!(dx * dx + dy * dy + dz * dz < 16.0)) {
                                             continue;
                                          }

                                          tooClose = true;
                                       }

                                       if (!tooClose) {
                                          chosenSpawns.add(new double[]{px, py, pz});
                                          level.addParticle(ParticleRegistry.FOG_MIST, true, false, px, py, pz, 0.0, 0.0, 0.0);
                                          ACTIVE_MIST_COUNT.incrementAndGet();
                                          fogSpawned++;
                                       }
                                       break;
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public static void spawnReplacementMistParticle(ClientLevel level, LocalPlayer player) {
      if (level != null && player != null) {
         SengokuConfig cfg = SengokuConfig.getInstance();
         if (ACTIVE_MIST_COUNT.get() < getMaxActiveMistParticles(cfg)) {
            if (cfg.mistFogParticlesEnabled && cfg.fogParticlesEnabled) {
               if (MistWeatherSystem.isMisty(player.level())) {
                  int configuredMax = Math.max(8, Math.min(128, cfg.mistFogMaxRange));
                  int minRadius = 24;
                  int maxRadius = Math.max(26, configuredMax);
                  double px = player.getX();
                  double pz = player.getZ();
                  Vec3 velocity = player.getDeltaMovement();
                  double velLen = Math.sqrt(velocity.x * velocity.x + velocity.z * velocity.z);
                  double leadScale = Math.min(10.0, Math.max(0.0, velLen * 18.0));
                  double leadX = velLen > 1.0E-4 ? velocity.x / velLen * leadScale : 0.0;
                  double leadZ = velLen > 1.0E-4 ? velocity.z / velLen * leadScale : 0.0;
                  double centerX = px + leadX;
                  double centerZ = pz + leadZ;
                  double nearMin = 20.0;
                  double nearMax = Math.max(24.0, Math.min(maxRadius * 0.6, 48.0));
                  int attempts = 0;
                  int maxAttempts = 6;

                  while (attempts < maxAttempts) {
                     attempts++;
                     double r = 20.0 + (nearMax - 20.0) * Math.sqrt(level.getRandom().nextDouble());
                     double a = level.getRandom().nextDouble() * (Math.PI * 2);
                     double spawnX = centerX + Math.cos(a) * r;
                     double spawnZ = centerZ + Math.sin(a) * r;
                     int surfaceY = level.getHeight(Types.MOTION_BLOCKING, (int)Math.floor(spawnX), (int)Math.floor(spawnZ));
                     BlockPos groundCheck = new BlockPos((int)Math.floor(spawnX), surfaceY - 1, (int)Math.floor(spawnZ));
                     BlockState groundState = level.getBlockState(groundCheck);
                     boolean isWaterSurface = !groundState.getFluidState().isEmpty() && level.getFluidState(groundCheck.above()).isEmpty();
                     if (!groundState.isAir() && (groundState.getFluidState().isEmpty() || isWaterSurface)) {
                        double spawnY = surfaceY + level.getRandom().nextDouble() * 4.0;
                        level.addParticle(ParticleRegistry.FOG_MIST, true, false, spawnX, spawnY, spawnZ, 0.0, 0.0, 0.0);
                        ACTIVE_MIST_COUNT.incrementAndGet();
                        return;
                     }
                  }
               }
            }
         }
      }
   }

   private static int getApproxRenderableEntityCount(Minecraft client, ClientLevel level, LocalPlayer player) {
      int tickNow = player.tickCount;
      if (tickNow - cachedMistRenderableEntitySampleTick < 20) {
         return cachedMistRenderableEntityCount;
      }

      cachedMistRenderableEntitySampleTick = tickNow;
      int count = 0;
      double renderRangeBlocks = Math.max(8, client.options.getEffectiveRenderDistance()) * 16.0;
      double renderRangeSq = renderRangeBlocks * renderRangeBlocks;

      try {
         for (Entity entity : level.entitiesForRendering()) {
            if (entity != null && !entity.isRemoved() && entity != player && !(player.distanceToSqr(entity) > renderRangeSq)) {
               if (++count >= 400) {
                  break;
               }
            }
         }
      } catch (Throwable var11) {
      }

      cachedMistRenderableEntityCount = count;
      return count;
   }

   @Environment(EnvType.CLIENT)
   public static class MistWeatherFogParticle extends SingleQuadParticle {
      private final SpriteSet sprites;
      private float targetOpacity;
      private static final int FADE_TICKS = 30;
      private static final int CLOSE_FADE_TICKS = 10;
      private boolean replacementSpawned = false;
      private int activeFadeWindow = 30;
      private int animTicker = 0;
      private static final int ANIM_DELAY = 8;

      protected MistWeatherFogParticle(
         ClientLevel world, double x, double y, double z, double velocityX, double velocityY, double velocityZ, SpriteSet spriteSet
      ) {
         super(world, x, y, z, 0.0, 0.0, 0.0, spriteSet.first());
         this.sprites = spriteSet;
         this.y = (int)y + this.random.nextFloat();
         this.gravity = -0.005F;
         this.lifetime = 220 + this.random.nextInt(100);
         float size = 8.0F + this.random.nextFloat() * 8.0F;
         this.quadSize = size;
         this.targetOpacity = 0.55F + this.random.nextFloat() * 0.15F;
         this.alpha = 0.0F;
         this.animTicker = this.random.nextInt(8);
         this.setSpriteFromAge(spriteSet);
         BlockPos pos = BlockPos.containing(x, y, z);
         org.joml.Vector3fc fogColor = world.environmentAttributes().getValue(net.minecraft.world.attribute.EnvironmentAttributes.FOG_COLOR, pos);
         this.rCol = fogColor.x();
         this.gCol = fogColor.y();
         this.bCol = fogColor.z();
         this.roll = (float) (Math.PI / 2) * world.getRandom().nextInt(4);
         this.oRoll = this.roll;
         this.xd = (this.random.nextFloat() - 0.5F) * 0.01F;
         this.zd = (this.random.nextFloat() - 0.5F) * 0.01F;
         this.yd = 0.002F;
      }

      public void tick() {
         super.tick();
         this.animTicker++;
         if (this.animTicker % 8 == 0) {
            this.setSpriteFromAge(this.sprites);
         }

         int remaining = this.lifetime - this.age;
         if (this.age < 30 && remaining >= this.activeFadeWindow) {
            this.alpha = this.age / 30.0F * this.targetOpacity;
         } else if (remaining < this.activeFadeWindow) {
            this.alpha = (float)remaining / this.activeFadeWindow * this.targetOpacity;
         } else {
            this.alpha = this.targetOpacity;
         }

         if (this.age % 5 == 0) {
            try {
               Minecraft mc = Minecraft.getInstance();
               LocalPlayer pl = mc.player;
               if (pl != null) {
                  double dx = this.x - pl.getX();
                  double dz = this.z - pl.getZ();
                  double horizDist2 = dx * dx + dz * dz;
                  double closeRadius = this.quadSize * 0.9;
                  int configuredMax = Math.max(8, Math.min(128, SengokuConfig.getInstance().mistFogMaxRange));
                  double farRadius = configuredMax + 12.0;
                  boolean tooClose = horizDist2 < closeRadius * closeRadius;
                  boolean tooFar = horizDist2 > farRadius * farRadius;
                  if (tooClose && this.lifetime - this.age > 10) {
                     this.lifetime = this.age + 10;
                     this.activeFadeWindow = 10;
                     if (!this.replacementSpawned) {
                        this.replacementSpawned = true;
                        MistWeatherClientHandler.spawnReplacementMistParticle(this.level, pl);
                     }
                  } else if (tooFar && this.lifetime - this.age > 30) {
                     this.lifetime = this.age + 30;
                     this.activeFadeWindow = 30;
                     if (!this.replacementSpawned) {
                        this.replacementSpawned = true;
                        MistWeatherClientHandler.spawnReplacementMistParticle(this.level, pl);
                     }
                  }
               }
            } catch (Throwable var17) {
            }
         }
      }

      public void remove() {
         super.remove();
         MistWeatherClientHandler.ACTIVE_MIST_COUNT.decrementAndGet();
      }

      protected SingleQuadParticle.Layer getLayer() {
         return SingleQuadParticle.Layer.TRANSLUCENT;
      }
   }

   @Environment(EnvType.CLIENT)
   public static class MistWeatherFogParticleProvider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet spriteSet;

      public MistWeatherFogParticleProvider(SpriteSet spriteSet) {
         this.spriteSet = spriteSet;
      }

      public Particle createParticle(
         SimpleParticleType type, ClientLevel world, double x, double y, double z, double velocityX, double velocityY, double velocityZ, net.minecraft.util.RandomSource random
      ) {
         return new MistWeatherClientHandler.MistWeatherFogParticle(world, x, y, z, velocityX, velocityY, velocityZ, this.spriteSet);
      }
   }
}
