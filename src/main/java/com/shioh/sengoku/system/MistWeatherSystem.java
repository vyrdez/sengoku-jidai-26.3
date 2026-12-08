package com.shioh.sengoku.system;

import com.shioh.sengoku.config.SengokuConfig;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.Level;

public class MistWeatherSystem {
   private static final Map<String, MistWeatherSystem.MistState> STATES = new HashMap<>();
   private static final int BLINDNESS_REFRESH_INTERVAL = 80;
   private static int globalTickCounter = 0;

   private static String levelKey(ServerLevel level) {
      return Integer.toHexString(System.identityHashCode(level.getServer())) + "|" + level.dimension().identifier();
   }

   private static MistWeatherSystem.MistState getOrCreateState(ServerLevel level) {
      return STATES.computeIfAbsent(levelKey(level), key -> new MistWeatherSystem.MistState());
   }

   public static void serverTick(ServerLevel level) {
      MistWeatherSystem.MistState state = getOrCreateState(level);
      boolean isRaining = level.isRaining();
      if (state.wasRaining && !isRaining && !state.isMisty) {
         RandomSource random = level.getRandom();
         if (random.nextFloat() < 0.4F) {
            state.isMisty = true;
            state.mistDuration = 6000 + random.nextInt(6000);
         }
      }

      if (state.isMisty && state.mistDuration > 0) {
         state.mistDuration--;
         if (state.mistDuration == 0) {
            state.isMisty = false;
         }
      }

      state.wasRaining = isRaining;

      for (ServerPlayer player : level.players()) {
         UUID id = player.getUUID();
         if (state.isMisty && SengokuConfig.getInstance().mistDistantHorizonsMode) {
            if (!player.hasEffect(MobEffects.BLINDNESS)) {
               player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, state.mistDuration + 100, 0, false, false, false));
               state.mistBlindedPlayers.add(id);
            }
         } else if (state.mistBlindedPlayers.remove(id) && player.hasEffect(MobEffects.BLINDNESS)) {
            player.removeEffect(MobEffects.BLINDNESS);
         }
      }
   }

   public static boolean isMisty(Level level) {
      if (level == null) {
         return false;
      } else if (!(level instanceof ServerLevel serverLevel)) {
         return isMisty();
      } else {
         MistWeatherSystem.MistState state = STATES.get(levelKey(serverLevel));
         return state != null && state.isMisty;
      }
   }

   public static boolean isMisty() {
      for (MistWeatherSystem.MistState state : STATES.values()) {
         if (state.isMisty) {
            return true;
         }
      }

      return false;
   }

   public static int getMistDuration(Level level) {
      if (level instanceof ServerLevel serverLevel) {
         MistWeatherSystem.MistState state = STATES.get(levelKey(serverLevel));
         return state != null ? state.mistDuration : 0;
      } else {
         return getMistDuration();
      }
   }

   public static int getMistDuration() {
      int max = 0;

      for (MistWeatherSystem.MistState state : STATES.values()) {
         if (state.mistDuration > max) {
            max = state.mistDuration;
         }
      }

      return max;
   }

   public static void startMist(ServerLevel level, int duration) {
      MistWeatherSystem.MistState state = getOrCreateState(level);
      state.isMisty = true;
      state.mistDuration = Math.max(1, duration);
   }

   public static void startMist(int duration) {
      if (!STATES.isEmpty()) {
         int clamped = Math.max(1, duration);

         for (MistWeatherSystem.MistState state : STATES.values()) {
            state.isMisty = true;
            state.mistDuration = clamped;
         }
      }
   }

   public static void stopMist(ServerLevel level) {
      MistWeatherSystem.MistState state = STATES.get(levelKey(level));
      if (state != null) {
         state.isMisty = false;
         state.mistDuration = 0;
      }
   }

   public static void stopMist() {
      for (MistWeatherSystem.MistState state : STATES.values()) {
         state.isMisty = false;
         state.mistDuration = 0;
      }
   }

   public static void clearAll() {
      STATES.clear();
   }

   private static final class MistState {
      int mistDuration = 0;
      boolean isMisty = false;
      boolean wasRaining = false;
      final Set<UUID> mistBlindedPlayers = new HashSet<>();
   }
}
