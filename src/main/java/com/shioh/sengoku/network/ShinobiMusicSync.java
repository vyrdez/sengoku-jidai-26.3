package com.shioh.sengoku.network;

import com.shioh.sengoku.entity.ShinobiLordEntity;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents.AfterDeath;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents.AfterRespawn;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.illager.Illusioner;

public class ShinobiMusicSync {
   private static final Map<UUID, Boolean> LAST_SENT = new HashMap<>();
   private static final Map<UUID, Integer> LAST_SHINOBI_LORD_PHASE_SENT = new HashMap<>();
   private static final Map<UUID, Integer> SHINOBI_LORD_COMBAT_TICKS = new HashMap<>();
   private static final Map<UUID, Integer> SHINOBI_LORD_HELD_PHASE = new HashMap<>();
   private static final int COMBAT_GRACE = 60;
   private static int tickCounter = 0;
   private static final int INTERVAL = 20;
   private static final double RADIUS = 96.0;

   private static void resetPlayerState(ServerPlayer player) {
      UUID id = player.getUUID();
      LAST_SENT.put(id, false);
      LAST_SHINOBI_LORD_PHASE_SENT.put(id, 0);
      SHINOBI_LORD_COMBAT_TICKS.put(id, 0);
      SHINOBI_LORD_HELD_PHASE.put(id, 0);

      try {
         ServerPlayNetworking.send(player, new ShinobiMusicPayload(false));
         ServerPlayNetworking.send(player, new ShinobiLordMusicPayload(0));
      } catch (Throwable var3) {
      }
   }

   public static void serverTick(ServerLevel level) {
      if ((tickCounter = (tickCounter + 1) % 20) == 0) {
         try {
            for (ServerPlayer player : level.players()) {
               boolean illusionerFound = false;
               int illusionerTargetingCount = 0;
               int shinobiLordPhaseFound = 0;

               try {
                  for (Illusioner illusioner : level.getEntitiesOfClass(Illusioner.class, player.getBoundingBox().inflate(96.0))) {
                     if (!illusioner.isRemoved()) {
                        try {
                           LivingEntity target = illusioner.getTarget();
                           boolean targetingPlayer = target != null && target.getUUID().equals(player.getUUID());
                           if (targetingPlayer) {
                              if (++illusionerTargetingCount >= 2) {
                                 break;
                              }
                           }
                        } catch (Throwable var13) {
                        }
                     }
                  }

                  illusionerFound = illusionerTargetingCount >= 2;

                  for (ShinobiLordEntity shinobiLord : level.getEntitiesOfClass(ShinobiLordEntity.class, player.getBoundingBox().inflate(96.0))) {
                     if (!shinobiLord.isRemoved()) {
                        try {
                           LivingEntity target = shinobiLord.getTarget();
                           if (target != null && target.getUUID().equals(player.getUUID())) {
                              int phase = shinobiLord.getHealth() <= shinobiLord.getMaxHealth() * 0.5F ? 2 : 1;
                              if (phase > shinobiLordPhaseFound) {
                                 shinobiLordPhaseFound = phase;
                                 if (shinobiLordPhaseFound >= 2) {
                                    break;
                                 }
                              }
                           }
                        } catch (Throwable var12) {
                        }
                     }
                  }
               } catch (Throwable var14) {
               }

               UUID id = player.getUUID();
               Boolean last = LAST_SENT.get(id);
               if (last == null || last != illusionerFound) {
                  LAST_SENT.put(id, illusionerFound);
                  ServerPlayNetworking.send(player, new ShinobiMusicPayload(illusionerFound));
               }

               if (shinobiLordPhaseFound > 0) {
                  SHINOBI_LORD_COMBAT_TICKS.put(id, 60);
                  SHINOBI_LORD_HELD_PHASE.put(id, shinobiLordPhaseFound);
               } else {
                  SHINOBI_LORD_COMBAT_TICKS.computeIfPresent(id, (u, ticks) -> ticks > 0 ? Math.max(0, ticks - 20) : 0);
                  if (SHINOBI_LORD_COMBAT_TICKS.getOrDefault(id, 0) <= 0) {
                     SHINOBI_LORD_HELD_PHASE.put(id, 0);
                  }
               }

               int shinobiLordPhase = SHINOBI_LORD_COMBAT_TICKS.getOrDefault(id, 0) > 0 ? Math.max(1, SHINOBI_LORD_HELD_PHASE.getOrDefault(id, 1)) : 0;
               Integer lastPhase = LAST_SHINOBI_LORD_PHASE_SENT.get(id);
               if (lastPhase == null || lastPhase != shinobiLordPhase) {
                  if (shinobiLordPhase == 2 && (lastPhase == null || lastPhase < 2)) {
                     try {
                        player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 300, 0, false, false));
                        level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, player.getX(), player.getY() + 1.0, player.getZ(), 60, 0.65, 0.5, 0.65, 0.02);
                        level.sendParticles(ParticleTypes.LARGE_SMOKE, player.getX(), player.getY() + 1.0, player.getZ(), 40, 0.55, 0.45, 0.55, 0.01);
                        level.playSound(
                           null, player.getX(), player.getY(), player.getZ(), SoundEvents.FIREWORK_ROCKET_LARGE_BLAST, SoundSource.HOSTILE, 1.0F, 0.75F
                        );
                        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.FIRE_EXTINGUISH, SoundSource.HOSTILE, 1.2F, 0.6F);
                     } catch (Throwable var11) {
                     }
                  }

                  LAST_SHINOBI_LORD_PHASE_SENT.put(id, shinobiLordPhase);
                  ServerPlayNetworking.send(player, new ShinobiLordMusicPayload(shinobiLordPhase));
               }
            }
         } catch (Throwable var15) {
         }
      }
   }

   private static boolean isMirrorActive(Illusioner illusioner) {
      return illusioner != null && (illusioner.isCastingSpell() || illusioner.hasEffect(net.minecraft.world.effect.MobEffects.INVISIBILITY));
   }

   static {
      ServerLivingEntityEvents.AFTER_DEATH.register((AfterDeath)(entity, source) -> {
         if (entity instanceof ServerPlayer player) {
            resetPlayerState(player);
         }
      });
      ServerPlayerEvents.AFTER_RESPAWN.register((AfterRespawn)(oldPlayer, newPlayer, alive) -> resetPlayerState(newPlayer));
   }
}
