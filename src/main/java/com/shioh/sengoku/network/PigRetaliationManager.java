package com.shioh.sengoku.network;

import com.shioh.sengoku.sengokuFabric;
import com.shioh.sengoku.config.SengokuConfig;
import com.shioh.sengoku.entity.ai.AdvancedMeleeAttackGoal;
import com.shioh.sengoku.mixin.MobAccessor;
import com.shioh.sengoku.util.HurtTracker;
import java.lang.ref.WeakReference;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.phys.AABB;

public class PigRetaliationManager {
   private static final Map<UUID, Integer> REMAINING_TICKS = new ConcurrentHashMap<>();
   private static final Map<UUID, Goal> ACTIVE_GOALS = new ConcurrentHashMap<>();
   private static final Map<UUID, WeakReference<Pig>> ACTIVE_PIGS = new ConcurrentHashMap<>();
   private static int tickCounter = 0;

   public static void serverTick(ServerLevel level) {
      if ((tickCounter = (tickCounter + 1) % 5) == 0) {
         try {
            SengokuConfig cfg = SengokuConfig.getInstance();
            if (cfg == null || !cfg.pigBoarBehaviorEnabled) {
               return;
            }

            for (ServerPlayer player : level.players()) {
               try {
                  AABB box = player.getBoundingBox().inflate(cfg.pigCallForHelpRadius);

                  for (Pig pig : level.getEntitiesOfClass(Pig.class, box)) {
                     try {
                        if (!pig.level().isClientSide()) {
                           UUID lastPlayer = HurtTracker.getLastPlayer(pig.getUUID());
                           Long lastTime = HurtTracker.getLastTime(pig.getUUID());
                           if (lastPlayer != null && lastTime != null && lastPlayer.equals(player.getUUID())) {
                              long now = level.getGameTime();
                              if (now - lastTime <= cfg.pigRetaliationDurationTicks) {
                                 UUID pigId = pig.getUUID();

                                 try {
                                    if (pig.getTarget() == null || !pig.getTarget().getUUID().equals(player.getUUID())) {
                                       pig.setTarget(player);
                                    }
                                 } catch (Throwable var19) {
                                 }

                                 if (!ACTIVE_GOALS.containsKey(pigId)) {
                                    try {
                                       Goal goal = new AdvancedMeleeAttackGoal(pig, 1.0, false);
                                       ((MobAccessor)pig).getGoalSelector().addGoal(3, goal);
                                       ACTIVE_GOALS.put(pigId, goal);
                                       ACTIVE_PIGS.put(pigId, new WeakReference<>(pig));
                                       REMAINING_TICKS.put(pigId, cfg.pigRetaliationDurationTicks);
                                    } catch (Throwable var17) {
                                       Throwable t = var17;

                                       try {
                                          sengokuFabric.LOGGER.warn("[PigRetaliationManager] failed to add goal: {}", t.getMessage());
                                       } catch (Throwable var16) {
                                       }
                                    }
                                 } else {
                                    REMAINING_TICKS.put(pigId, cfg.pigRetaliationDurationTicks);
                                 }
                              }
                           }
                        }
                     } catch (Throwable var20) {
                     }
                  }
               } catch (Throwable var21) {
               }
            }

            try {
               Iterator<Entry<UUID, Integer>> it = REMAINING_TICKS.entrySet().iterator();

               while (it.hasNext()) {
                  Entry<UUID, Integer> e = it.next();
                  int left = e.getValue() - 5;
                  if (left <= 0) {
                     UUID id = e.getKey();
                     it.remove();
                     Goal g = ACTIVE_GOALS.remove(id);
                     WeakReference<Pig> ref = ACTIVE_PIGS.remove(id);
                     Pig p = ref == null ? null : ref.get();
                     if (g != null && p != null) {
                        try {
                           ((MobAccessor)p).getGoalSelector().removeGoal(g);
                        } catch (Throwable var15) {
                        }
                     }

                     try {
                        HurtTracker.clear(id);
                     } catch (Throwable var14) {
                     }
                  } else {
                     e.setValue(left);
                  }
               }
            } catch (Throwable var18) {
            }
         } catch (Throwable var22) {
         }
      }
   }
}
