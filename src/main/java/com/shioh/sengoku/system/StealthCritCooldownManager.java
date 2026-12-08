package com.shioh.sengoku.system;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public class StealthCritCooldownManager {
   private static final StealthCritCooldownManager INSTANCE = new StealthCritCooldownManager();
   private final Map<String, Long> lastUsed = new HashMap<>();

   private StealthCritCooldownManager() {
   }

   public static StealthCritCooldownManager getInstance() {
      return INSTANCE;
   }

   private String key(Player attacker, LivingEntity target) {
      return attacker.getUUID().toString() + "|" + target.getUUID().toString();
   }

   public synchronized boolean tryConsume(Player attacker, LivingEntity target, long cooldownTicks) {
      if (attacker != null && target != null) {
         long now = attacker.level().getGameTime();
         String k = this.key(attacker, target);
         Long prev = this.lastUsed.get(k);
         if (prev != null && now - prev < cooldownTicks) {
            return false;
         }

         this.lastUsed.put(k, now);
         return true;
      } else {
         return false;
      }
   }

   public synchronized void cleanup(long currentTick, long maxAgeTicks) {
      this.lastUsed.entrySet().removeIf(e -> currentTick - e.getValue() > maxAgeTicks);
   }
}
