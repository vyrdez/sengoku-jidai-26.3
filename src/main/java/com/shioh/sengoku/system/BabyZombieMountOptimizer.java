package com.shioh.sengoku.system;

import com.shioh.sengoku.entity.ShiryoEntity;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.EndTick;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.animal.cow.Cow;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.monster.spider.CaveSpider;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
import net.minecraft.world.entity.monster.spider.Spider;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.phys.Vec3;

public class BabyZombieMountOptimizer {
   private static int tickCounter = 0;
   private static final int CACHE_UPDATE_INTERVAL = 5;
   private static final int MOUNT_CHECK_INTERVAL = 10;
   private static final Map<ServerLevel, List<LivingEntity>> entityCache = new HashMap<>();

   public static void register() {
      ServerTickEvents.END_SERVER_TICK.register((EndTick)server -> {
         tickCounter++;

         for (ServerLevel level : server.getAllLevels()) {
            if (tickCounter % 5 == 0) {
               updateEntityCache(level);
            }

            if (tickCounter % 10 == 0) {
               handleBabyZombieMounting(level);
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

   private static void handleBabyZombieMounting(ServerLevel level) {
      List<LivingEntity> cached = entityCache.getOrDefault(level, Collections.emptyList());
      List<Zombie> babyZombies = new ArrayList<>();

      for (LivingEntity entity : cached) {
         if (entity instanceof Zombie zombie && zombie.isBaby() && !zombie.isVehicle()) {
            babyZombies.add(zombie);
         }
      }

      for (Zombie baby : babyZombies) {
         Vec3 babyPos = baby.position();

         for (LivingEntity potential : cached) {
            if (potential != baby && !potential.isVehicle() && !(potential.distanceToSqr(baby) > 4.0) && isMountable(potential)) {
               baby.startRiding(potential, true, true);
               break;
            }
         }
      }
   }

   private static boolean isMountable(LivingEntity entity) {
      return entity instanceof Chicken
         || entity instanceof Zombie
         || entity instanceof Skeleton
         || entity instanceof Cow
         || entity instanceof Sheep
         || entity instanceof Villager && !(entity instanceof ShiryoEntity)
         || entity instanceof Spider
         || entity instanceof CaveSpider;
   }
}
