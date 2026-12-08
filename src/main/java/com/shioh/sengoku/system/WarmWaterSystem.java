package com.shioh.sengoku.system;

import com.shioh.sengoku.config.SengokuConfig;
import com.shioh.sengoku.registry.ParticleRegistry;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;

public class WarmWaterSystem {
   private static final Identifier ONSEN_SATURATION_ADVANCEMENT = Identifier.fromNamespaceAndPath("sengoku", "onsen_saturation");
   private static final String ONSEN_SATURATION_CRITERION = "gain_onsen_saturation";
   private static final int MAGMA_DETECTION_RADIUS = 3;
   private static final int TICKS_FOR_SATURATION = 200;
   private static final int MELT_INTERVAL_TICKS = 20;
   private static final int MELT_SAMPLES_PER_PLAYER = 6;
   private static final int MELT_SAMPLE_RADIUS = 8;
   private static final int MELT_VERTICAL_RANGE = 4;
   private static final int MELT_PER_PASS_BUDGET = 8;
   private static int meltTickCounter = 0;
   private static final int SMOKE_PARTICLE_BUDGET_PER_TICK = 24;
   private static long smokeParticleTick = -1L;
   private static int smokeParticlesEmittedThisTick = 0;
   private static final Map<UUID, Integer> warmWaterTimeTracker = new HashMap<>();

   public static void handlePlayerInWater(ServerPlayer player) {
      if (SengokuConfig.getInstance().warmWaterEnabled) {
         UUID playerId = player.getUUID();
         if (!player.isInWater()) {
            warmWaterTimeTracker.remove(playerId);
         } else {
            ServerLevel level = ((ServerLevel)player.level());
            if (level.dimension() == Level.NETHER) {
               warmWaterTimeTracker.remove(playerId);
            } else {
               BlockPos playerPos = player.blockPosition();
               if (isNearMagmaBlock(level, playerPos)) {
                  int timeInWarmWater = warmWaterTimeTracker.compute(playerId, (k, v) -> v == null ? 1 : v + 1);
                  applyWarmWaterEffects(player, level, playerPos, timeInWarmWater);
               } else {
                  warmWaterTimeTracker.remove(playerId);
               }
            }
         }
      }
   }

   public static void meltIceNearMagma(ServerLevel level) {
      if (SengokuConfig.getInstance().warmWaterEnabled) {
         if (level.dimension() != Level.NETHER) {
            if (!level.players().isEmpty()) {
               if ((meltTickCounter = (meltTickCounter + 1) % 20) == 0) {
                  int meltedThisPass = 0;

                  for (ServerPlayer player : level.players()) {
                     BlockPos playerPos = player.blockPosition();

                     for (int i = 0; i < 6; i++) {
                        int dx = level.random.nextInt(17) - 8;
                        int dy = level.random.nextInt(9) - 4;
                        int dz = level.random.nextInt(17) - 8;
                        BlockPos checkPos = playerPos.offset(dx, dy, dz);
                        if (level.isLoaded(checkPos)) {
                           BlockState state = level.getBlockState(checkPos);
                           if ((state.is(Blocks.ICE) || state.is(Blocks.FROSTED_ICE)) && isNearMagmaBlock(level, checkPos)) {
                              try {
                                 level.setBlockAndUpdate(checkPos, Blocks.WATER.defaultBlockState());
                                 if (++meltedThisPass >= 8) {
                                    return;
                                 }
                              } catch (Throwable var12) {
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

   public static void handleAmbientWarmWaterEffects(ServerLevel level) {
   }

   public static boolean hasMagmaInArea(Level level, BlockPos center, int radiusX, int radiusY) {
      int minChunkX = (center.getX() - radiusX) >> 4;
      int maxChunkX = (center.getX() + radiusX) >> 4;
      int minChunkZ = (center.getZ() - radiusX) >> 4;
      int maxChunkZ = (center.getZ() + radiusX) >> 4;
      int minSecIdx = Math.max(0, level.getSectionIndex(center.getY() - radiusY));
      int maxSecIdx = Math.min(level.getSectionsCount() - 1, level.getSectionIndex(center.getY() + radiusY));

      for (int cx = minChunkX; cx <= maxChunkX; cx++) {
         for (int cz = minChunkZ; cz <= maxChunkZ; cz++) {
            net.minecraft.world.level.chunk.LevelChunk chunk = level.getChunkSource().getChunk(cx, cz, false);
            if (chunk == null) {
               continue;
            }
            net.minecraft.world.level.chunk.LevelChunkSection[] sections = chunk.getSections();
            for (int si = minSecIdx; si <= maxSecIdx && si < sections.length; si++) {
               net.minecraft.world.level.chunk.LevelChunkSection sec = sections[si];
               if (sec != null && !sec.hasOnlyAir() && sec.maybeHas(s -> s.is(Blocks.MAGMA_BLOCK))) {
                  return true;
               }
            }
         }
      }
      return false;
   }

   public static boolean isNearMagmaBlock(Level level, BlockPos centerPos) {
      if (!SengokuConfig.getInstance().warmWaterEnabled) {
         return false;
      }

      if (level.dimension() == Level.NETHER) {
         return false;
      }

      if (!hasMagmaInArea(level, centerPos, 3, 2)) {
         return false;
      }

      int cx = centerPos.getX();
      int cy = centerPos.getY();
      int cz = centerPos.getZ();
      BlockPos.MutableBlockPos checkPos = new BlockPos.MutableBlockPos();
      for (int x = -3; x <= 3; x++) {
         for (int y = -2; y <= 2; y++) {
            for (int z = -3; z <= 3; z++) {
               checkPos.set(cx + x, cy + y, cz + z);
               if (level.getBlockState(checkPos).is(Blocks.MAGMA_BLOCK)) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   private static void applyWarmWaterEffects(ServerPlayer player, ServerLevel level, BlockPos playerPos, int timeInWarmWater) {
      if (timeInWarmWater >= 200 && !player.isUnderWater()) {
         MobEffectInstance saturation = new MobEffectInstance(MobEffects.SATURATION, 200, 0, false, false, true);
         player.addEffect(saturation);
         awardAdvancement(player, ONSEN_SATURATION_ADVANCEMENT, "gain_onsen_saturation");
         warmWaterTimeTracker.put(player.getUUID(), 0);
      }

      if (player.getRandom().nextInt(100) == 0) {
         level.playSound(null, playerPos, SoundEvents.BUBBLE_COLUMN_BUBBLE_POP, SoundSource.AMBIENT, 0.3F, 1.5F);
      }
   }

   private static void awardAdvancement(ServerPlayer player, Identifier advancementId, String criterion) {
      AdvancementHolder holder = player.level().getServer().getAdvancements().get(advancementId);
      if (holder != null) {
         player.getAdvancements().award(holder, criterion);
      }
   }

   private static void createCampfireSmokeAtSurface(ServerLevel level, BlockPos waterPos) {
      long nowTick = level.getGameTime();
      if (nowTick != smokeParticleTick) {
         smokeParticleTick = nowTick;
         smokeParticlesEmittedThisTick = 0;
      }

      if (smokeParticlesEmittedThisTick < 24) {
         BlockPos surfacePos = waterPos;

         for (int y = 0; y < 4; y++) {
            BlockPos checkPos = waterPos.offset(0, y, 0);
            if (level.getFluidState(checkPos).getType() != Fluids.WATER) {
               surfacePos = checkPos.below();
               break;
            }
         }

         double x = surfacePos.getX() + 0.3 + level.random.nextDouble() * 0.4;
         double y = surfacePos.getY() + 0.8;
         double z = surfacePos.getZ() + 0.3 + level.random.nextDouble() * 0.4;

         for (int i = 0; i < 3 && smokeParticlesEmittedThisTick < 24; i++) {
            double yOffset = y + i * 1.2;
            double xOffset = x + (level.random.nextDouble() - 0.5) * 0.3;
            double zOffset = z + (level.random.nextDouble() - 0.5) * 0.3;
            level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, xOffset, yOffset, zOffset, 1, 0.2, 0.0, 0.2, 0.002);
            smokeParticlesEmittedThisTick++;
         }
      }
   }

   private static void createMistyFogAtSurface(ServerLevel level, BlockPos waterPos) {
      double x = waterPos.getX() + 0.5 + (level.random.nextDouble() - 0.5) * 0.8;
      double y = waterPos.getY() + 0.9;
      double z = waterPos.getZ() + 0.5 + (level.random.nextDouble() - 0.5) * 0.8;
      level.sendParticles(ParticleRegistry.FOG, x, y, z, 1, 0.05, 0.01, 0.05, 0.0);
   }
}
