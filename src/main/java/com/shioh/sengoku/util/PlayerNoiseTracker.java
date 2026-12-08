package com.shioh.sengoku.util;

import com.shioh.sengoku.item.ShinobiArmorItem;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class PlayerNoiseTracker {
   private static final PlayerNoiseTracker INSTANCE = new PlayerNoiseTracker();
   public static final float SPRINT_NOISE = 1.0F;
   public static final float JUMP_NOISE = 0.0F;
   public static final float DAMAGE_NOISE = 2.0F;
   public static final float ATTACK_NOISE = 2.5F;
   public static final float HORN_NOISE = 3.0F;
   public static final float CROSSBOW_NOISE = 2.8F;
   public static final float BLOCK_BREAK_NOISE = 1.2F;
   public static final float EAT_NOISE = 0.8F;
   private static final float NOISE_DECAY = 0.05F;
   private static final float NOISE_THRESHOLD = 0.1F;
   private final Map<UUID, PlayerNoiseTracker.NoiseData> noiseLevels = new HashMap<>();
   private final Map<UUID, Long> lastTallConcealTick = new ConcurrentHashMap<>();

   private PlayerNoiseTracker() {
   }

   public static PlayerNoiseTracker getInstance() {
      return INSTANCE;
   }

   public void addNoise(Player player, float amount) {
      UUID uuid = player.getUUID();
      PlayerNoiseTracker.NoiseData data = this.noiseLevels.computeIfAbsent(uuid, k -> new PlayerNoiseTracker.NoiseData());
      data.noiseLevel = Math.min(data.noiseLevel + amount, 3.0F);
      data.lastUpdate = player.level().getGameTime();
   }

   public void markTallConcealment(Player player) {
      try {
         long tick = player.level().getGameTime();
         this.lastTallConcealTick.put(player.getUUID(), tick);
      } catch (Throwable var4) {
      }
   }

   public boolean wasRecentlyInTallConcealment(Player player, long lingerTicks) {
      Long last = this.lastTallConcealTick.get(player.getUUID());
      if (last == null) {
         return false;
      }

      try {
         long now = player.level().getGameTime();
         return now - last <= lingerTicks;
      } catch (Throwable ignored) {
         return false;
      }
   }

   public float getNoiseLevel(Player player) {
      UUID uuid = player.getUUID();
      PlayerNoiseTracker.NoiseData data = this.noiseLevels.get(uuid);
      if (data == null) {
         return 0.0F;
      } else {
         long currentTime = player.level().getGameTime();
         long ticksSinceUpdate = currentTime - data.lastUpdate;
         float decayedNoise = Math.max(0.0F, data.noiseLevel - (float)ticksSinceUpdate * 0.05F);
         if (decayedNoise < 0.1F) {
            this.noiseLevels.remove(uuid);
            return 0.0F;
         } else {
            data.noiseLevel = decayedNoise;
            data.lastUpdate = currentTime;
            return decayedNoise;
         }
      }
   }

   public boolean isNoisy(Player player) {
      return this.getNoiseLevel(player) >= 0.1F;
   }

   public float getDetectionMultiplier(Player player) {
      float noise = this.getNoiseLevel(player);
      float multiplier = 1.0F + noise;

      try {
         ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
         if (chest != null && chest.getItem() instanceof ShinobiArmorItem) {
            multiplier *= 0.5F;
            multiplier = Math.max(0.2F, multiplier);
         }
      } catch (Throwable var5) {
      }

      return multiplier;
   }

   public void clearNoise(Player player) {
      this.noiseLevels.remove(player.getUUID());
   }

   public void cleanup(long currentTime) {
      this.noiseLevels.entrySet().removeIf(entry -> {
         long ticksSinceUpdate = currentTime - entry.getValue().lastUpdate;
         return ticksSinceUpdate > 100L;
      });
      this.lastTallConcealTick.entrySet().removeIf(entry -> currentTime - entry.getValue() > 200L);
   }

   private static class NoiseData {
      float noiseLevel = 0.0F;
      long lastUpdate = 0L;
   }
}
