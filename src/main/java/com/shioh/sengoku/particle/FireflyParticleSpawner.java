package com.shioh.sengoku.particle;

import com.shioh.sengoku.registry.ParticleRegistry;
import com.shioh.sengoku.tag.FireflyBiomeTags;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap.Types;

@Environment(EnvType.CLIENT)
public final class FireflyParticleSpawner {
   private static final int ATTEMPTS_PER_TICK = 1;
   private static final int SPAWN_CHANCE_DENOMINATOR = 250;
   private static final int HORIZONTAL_RADIUS = 16;
   private static final int MIN_HORIZONTAL_RADIUS = 4;
   private static final double GROUND_HOVER_MIN = 0.3;
   private static final double GROUND_HOVER_MAX = 1.4;
   private static final int MIN_CLUSTER_SIZE = 3;
   private static final int MAX_CLUSTER_SIZE = 8;
   private static final double CLUSTER_SCATTER_RADIUS = 3.0;
   private static final int MAX_ACTIVE_FIREFLIES = 80;

   private FireflyParticleSpawner() {
   }

   public static void init() {
      ClientTickEvents.END_CLIENT_TICK.register(FireflyParticleSpawner::onClientTick);
   }

   private static void onClientTick(Minecraft client) {
      ClientLevel level = client.level;
      LocalPlayer player = client.player;
      if (level != null && player != null) {
         if (isNightTime(level)) {
            if (FireflyParticle.getActiveCount() < 80) {
               for (int i = 0; i < 1; i++) {
                  trySpawn(level, player);
               }
            }
         }
      }
   }

   private static void trySpawn(ClientLevel level, LocalPlayer player) {
      int dx = 4 + level.random.nextInt(12);
      int dz = 4 + level.random.nextInt(12);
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
         BlockState belowState = level.getBlockState(surfacePos.below());
         if (belowState.getFluidState().isEmpty()) {
            if (level.random.nextInt(250) == 0) {
               if (resolveBiomeMatch(level, surfacePos)) {
                  int remainingBudget = 80 - FireflyParticle.getActiveCount();
                  if (remainingBudget > 0) {
                     int clusterSize = 3 + level.random.nextInt(6);
                     clusterSize = Math.min(clusterSize, remainingBudget);

                     for (int i = 0; i < clusterSize; i++) {
                        double px = x + 0.5 + (level.random.nextDouble() - 0.5) * 3.0;
                        double py = surfaceY + 0.3 + level.random.nextDouble() * 1.0999999999999999;
                        double pz = z + 0.5 + (level.random.nextDouble() - 0.5) * 3.0;
                        level.addParticle(ParticleRegistry.FIREFLY, px, py, pz, 0.0, 0.0, 0.0);
                     }
                  }
               }
            }
         }
      }
   }

   private static boolean resolveBiomeMatch(ClientLevel level, BlockPos pos) {
      Holder<Biome> biome = level.getBiome(pos);
      return biome.is(FireflyBiomeTags.FIREFLY);
   }

   private static boolean isNightTime(ClientLevel level) {
      long dayTime = level.getDefaultClockTime() % 24000L;
      return dayTime >= 13000L && dayTime < 23000L;
   }
}
