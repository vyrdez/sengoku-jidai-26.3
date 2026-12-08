package com.shioh.sengoku.system;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.EndTick;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.equine.SkeletonHorse;
import net.minecraft.world.entity.animal.equine.ZombieHorse;
import net.minecraft.world.entity.monster.cubemob.AbstractCubeMob;
import net.minecraft.world.phys.Vec3;

public class ParticleOptimizer {
   private static int tickCounter = 0;
   private static final int CACHE_UPDATE_INTERVAL = 5;
   private static final int PARTICLE_SPAWN_INTERVAL = 2;
   private static final Map<ServerLevel, List<LivingEntity>> entityCache = new HashMap<>();

   public static void register() {
      ServerTickEvents.END_SERVER_TICK.register((EndTick)server -> {
         tickCounter++;

         for (ServerLevel level : server.getAllLevels()) {
            if (tickCounter % 5 == 0) {
               updateEntityCache(level);
            }

            if (tickCounter % 2 == 0) {
               spawnParticles(level);
            }
         }
      });
   }

   private static void updateEntityCache(ServerLevel level) {
      List<LivingEntity> entities = new ArrayList<>();

      for (Entity entity : level.getAllEntities()) {
         if (entity instanceof LivingEntity living) {
            entities.add(living);
         }
      }

      entityCache.put(level, entities);
   }

   private static void spawnParticles(ServerLevel level) {
      for (LivingEntity entity : entityCache.getOrDefault(level, Collections.emptyList())) {
         Vec3 pos = entity.position().add(0.0, 0.55, 0.0);
         if (entity instanceof AbstractCubeMob cubeMob && entity.getType() == EntityTypes.MAGMA_CUBE) {
            int size = cubeMob.getSize();
            double spread = 0.2 + size * 0.1;
            int count = 1 + size * 2;
            level.sendParticles(ParticleTypes.LARGE_SMOKE, pos.x, pos.y, pos.z, count, spread, 0.3, spread, 0.0);
            level.sendParticles(ParticleTypes.SCULK_SOUL, pos.x, pos.y, pos.z, count, spread, 0.3, spread, 0.0);
         } else if (entity instanceof SkeletonHorse) {
            level.sendParticles(ParticleTypes.SOUL, pos.x, pos.y, pos.z, 3, 0.2, 0.3, 0.6, 0.0);
            level.sendParticles(ParticleTypes.LARGE_SMOKE, pos.x, pos.y, pos.z, 3, 0.2, 0.3, 0.6, 0.0);
         } else if (entity instanceof ZombieHorse) {
            level.sendParticles(ParticleTypes.POOF, pos.x, pos.y, pos.z, 3, 0.3, 0.3, 0.3, 0.0);
         }
      }
   }
}
