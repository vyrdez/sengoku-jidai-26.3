package com.shioh.sengoku.particle;

import com.shioh.sengoku.config.SengokuConfig;
import com.shioh.sengoku.registry.ParticleRegistry;
import com.shioh.sengoku.tag.ButterflyBiomeTags;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap.Types;

@Environment(EnvType.CLIENT)
public final class ButterflyParticleSpawner {
   private static final int ATTEMPTS_PER_TICK = 1;
   private static final int SPAWN_CHANCE_DENOMINATOR = 900;
   private static final int FLOWER_SPAWN_CHANCE_DENOMINATOR = 360;
   private static final int FLOWER_SEARCH_RADIUS = 4;
   private static final int HORIZONTAL_RADIUS = 20;
   private static final int MIN_HORIZONTAL_RADIUS = 6;
   private static final double SURFACE_HOVER_HEIGHT = 1.0;
   private static final int MIN_FLOCK_SIZE = 2;
   private static final int MAX_FLOCK_SIZE = 5;
   private static final double FLOCK_SCATTER_RADIUS = 2.5;
   private static final int MAX_ACTIVE_BUTTERFLIES = 60;
   private static long cachedDayNumber = Long.MIN_VALUE;
   private static boolean cachedDayIsActive = false;

   private ButterflyParticleSpawner() {
   }

   private static boolean isButterflyDayActive(ClientLevel level) {
      long dayNumber = level.getDefaultClockTime() / 24000L;
      if (dayNumber != cachedDayNumber) {
         cachedDayNumber = dayNumber;
         cachedDayIsActive = level.random.nextInt(3) == 0;
      }

      return cachedDayIsActive;
   }

   public static void init() {
      ClientTickEvents.END_CLIENT_TICK.register(ButterflyParticleSpawner::onClientTick);
   }

   private static void onClientTick(Minecraft client) {
      ClientLevel level = client.level;
      LocalPlayer player = client.player;
      if (level != null && player != null) {
         if (SengokuConfig.getInstance().butterflyParticlesEnabled) {
            if (ButterflyParticle.getActiveCount() < 60) {
               for (int i = 0; i < 1; i++) {
                  trySpawn(level, player);
               }
            }
         }
      }
   }

   private static void trySpawn(ClientLevel level, LocalPlayer player) {
      if (isButterflyDayActive(level)) {
         int dx = 6 + level.random.nextInt(14);
         int dz = 6 + level.random.nextInt(14);
         if (level.random.nextBoolean()) {
            dx = -dx;
         }

         if (level.random.nextBoolean()) {
            dz = -dz;
         }

         int x = (int)Math.floor(player.getX()) + dx;
         int z = (int)Math.floor(player.getZ()) + dz;
         if (level.hasChunk(x >> 4, z >> 4)) {
            int surfaceY = level.getHeight(Types.MOTION_BLOCKING, x, z);
            BlockPos surfacePos = new BlockPos(x, surfaceY, z);
            if (level.canSeeSky(surfacePos)) {
               BlockState belowState = level.getBlockState(surfacePos.below());
               if (belowState.getFluidState().isEmpty()) {
                  if (level.getBrightness(LightLayer.SKY, surfacePos) >= 8) {
                     double rateMultiplier = SengokuConfig.getInstance().butterflySpawnRateMultiplier;
                     if (!(rateMultiplier <= 0.0)) {
                        int fastDenom = Math.max(1, (int)Math.round(360.0 / rateMultiplier));
                        if (level.random.nextInt(fastDenom) == 0) {
                           boolean nearFlower = hasNearbyFlower(level, surfacePos);
                           if (nearFlower || level.random.nextFloat() < (360.0F / 900.0F)) {
                              SimpleParticleType particleType = resolveParticleType(level, surfacePos, isNightTime(level));
                              if (particleType != null) {
                                 int remainingBudget = 60 - ButterflyParticle.getActiveCount();
                                 if (remainingBudget > 0) {
                                    int flockSize = 2 + level.random.nextInt(4);
                                    flockSize = Math.min(flockSize, remainingBudget);

                                    for (int i = 0; i < flockSize; i++) {
                                       double px = x + 0.5 + (level.random.nextDouble() - 0.5) * 2.5;
                                       double py = surfaceY + 1.0 + (level.random.nextDouble() - 0.5) * 1.0;
                                       double pz = z + 0.5 + (level.random.nextDouble() - 0.5) * 2.5;
                                       level.addParticle(particleType, px, py, pz, 0.0, 0.0, 0.0);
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

   private static boolean isNightTime(ClientLevel level) {
      long dayTime = level.getDefaultClockTime() % 24000L;
      return dayTime >= 13000L && dayTime < 23000L;
   }

   private static boolean hasNearbyFlower(ClientLevel level, BlockPos center) {
      MutableBlockPos cursor = new MutableBlockPos();

      for (int ox = -4; ox <= 4; ox++) {
         for (int oz = -4; oz <= 4; oz++) {
            for (int oy = -1; oy <= 1; oy++) {
               cursor.set(center.getX() + ox, center.getY() + oy, center.getZ() + oz);
               BlockState state = level.getBlockState(cursor);
               if (state.is(BlockTags.FLOWERS)) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   private static SimpleParticleType resolveParticleType(ClientLevel level, BlockPos pos, boolean isNight) {
      Holder<Biome> biome = level.getBiome(pos);
      List<SimpleParticleType> candidates = new ArrayList<>(5);
      if (isNight) {
         if (biome.is(ButterflyBiomeTags.MOTH)) {
            candidates.add(ParticleRegistry.MOTH);
         }
      } else {
         if (biome.is(ButterflyBiomeTags.BUTTERFLY_YELLOW)) {
            candidates.add(ParticleRegistry.BUTTERFLY_YELLOW);
         }

         if (biome.is(ButterflyBiomeTags.BUTTERFLY_ORANGE)) {
            candidates.add(ParticleRegistry.BUTTERFLY_ORANGE);
         }

         if (biome.is(ButterflyBiomeTags.BUTTERFLY_BLACK)) {
            candidates.add(ParticleRegistry.BUTTERFLY_BLACK);
         }

         if (biome.is(ButterflyBiomeTags.BUTTERFLY_BLUE)) {
            candidates.add(ParticleRegistry.BUTTERFLY_BLUE);
         }
      }

      if (candidates.isEmpty()) {
         return null;
      } else {
         return candidates.size() == 1 ? candidates.get(0) : candidates.get(level.random.nextInt(candidates.size()));
      }
   }
}
