package com.shioh.sengoku.client;

import com.shioh.sengoku.sengokuFabric;
import com.shioh.sengoku.mixin.client.BossHealthOverlayAccessor;
import com.shioh.sengoku.registry.SoundRegistry;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.function.Predicate;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.LerpingBossEvent;
import net.minecraft.client.gui.screens.WinScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.JukeboxBlock;
import net.minecraft.world.level.block.state.BlockState;

@Environment(EnvType.CLIENT)
public class MusicController {
   private static boolean warlordServerActiveFlag = false;
   private static boolean tatarigamiServerActiveFlag = false;
   private static int checkCooldown = 0;
   private static int fadeCooldown = 0;
   private static final int JUKEBOX_DETECT_RADIUS = 42;
   private static final int DEEP_DARK_EXIT_PADDING = 32;
   private static final int RUINS_EXIT_PADDING = 32;
   private static final int JUKEBOX_SILENCE_TICKS = 8400;
   private static BlockPos trackedJukeboxPos = null;
   private static int jukeboxSilenceTicksRemaining = 0;
   private static int jukeboxScanCooldown = 0;
   private static final int CHECK_INTERVAL = 20;
   private static final int FADE_OUT_TICKS = 40;
   private static final int FADE_IN_DELAY = 10;
   private static final int FADE_IN_TICKS = 20;
   private static final int REPLAY_INTERVAL = 9600;
   private static final int RAID_REPLAY_INTERVAL = 6000;
   private static final int WARLORD_PHASE_1_REPLAY_INTERVAL = 4700;
   private static final int WARLORD_PHASE_2_REPLAY_INTERVAL = 5000;
   private static final int DRAGON_PHASE_1_REPLAY_INTERVAL = 2640;
   private static final int DRAGON_PHASE_2_REPLAY_INTERVAL = 3000;
   private static final int SHINOBI_LORD_PHASE_1_REPLAY_INTERVAL = 2100;
   private static final int SHINOBI_LORD_PHASE_2_REPLAY_INTERVAL = 3540;
   private static final int TATARIGAMI_REPLAY_INTERVAL = 3900;
   private static final int RYUGU_REPLAY_INTERVAL = 3760;
   private static final int COMBAT_RYUGU_REPLAY_INTERVAL = 1800;
   private static final int DAY_REPLAY_INTERVAL = 4400;
   private static final int NIGHT_REPLAY_INTERVAL = 7400;
   private static final int UNDERGROUND_REPLAY_INTERVAL = 7400;
   private static final int DEEP_UNDERGROUND_REPLAY_INTERVAL = 5200;
   private static final int DEEP_DARK_REPLAY_INTERVAL = 6900;
   private static final int YOMI_REPLAY_INTERVAL = 6200;
   private static final int COMBAT_YOMI_REPLAY_INTERVAL = 1200;
   private static final int RUINS_REPLAY_INTERVAL = 3800;
   private static final int VILLAGE_REPLAY_INTERVAL = 5000;
   private static final int CASTLE_REPLAY_INTERVAL = 3100;
   private static final int CASTLE_COMBAT_REPLAY_INTERVAL = 1200;
   private static final int COMBAT_BASIC_REPLAY_INTERVAL = 1200;
   private static final int RONIN_REPLAY_INTERVAL = 1200;
   private static final int SHINOBI_REPLAY_INTERVAL = 1200;
   private static MusicController.Category currentCategory = MusicController.Category.NONE;
   private static MusicController.Category targetCategory = MusicController.Category.NONE;
   private static int replayTicksRemaining = 0;
   private static boolean isFading = false;
   private static boolean creditsLogShown = false;
   private static boolean isFadingIn = false;
   private static FadingMusicInstance currentMusicInstance = null;
   private static FadingMusicInstance victoryMusicInstance = null;
   private static boolean victoryPending = false;
   private static int victoryCooldownTicks = 0;
   private static int victoryDebugTicks = 0;
   private static boolean victoryDebugShown = false;
   private static int resumeRetryAttempts = 0;
   private static int resumeRetryTimer = 0;
   private static final int RESUME_RETRY_INTERVAL = 20;
   private static int fadeInTicksRemaining = 0;
   private static FadingMusicInstance previousMusicInstance = null;
   private static int previousFadeTicksRemaining = 0;
   private static float originalMusicVolume = -1.0F;
   private static int fadeTicksRemaining = 0;
   private static int justQueuedTicks = 0;
   private static boolean isInVillageStructure = false;
   private static int villageHoldTicks = 0;
   private static final int VILLAGE_HOLD_DURATION = 40;
   private static boolean isInCastleStructure = false;
   private static int castleHoldTicks = 0;
   private static final int CASTLE_HOLD_DURATION = 40;
   private static boolean isRaidActive = false;
   private static boolean victorySongPlaying = false;
   private static boolean yukiOnnaLocalStalkFlag = false;
   private static boolean yukiOnnaServerActiveFlag = false;
   private static boolean shinobiServerActiveFlag = false;
   private static int shinobiLordServerPhase = 0;
   private static int warlordServerPhase = 0;
   private static boolean tatarigamiServerActiveFlag_client = false;
   private static boolean patrolServerActiveFlag = false;
   private static boolean castleCombatServerActiveFlag = false;
   private static boolean combatBasicServerActiveFlag = false;
   private static boolean combatYomiServerActiveFlag = false;
   private static boolean combatRyuguServerActiveFlag = false;
   private static int dragonServerPhase = 0;
   private static volatile Method cachedLerpingProgressMethod = null;
   private static volatile Field cachedLerpingProgressField = null;
   private static volatile boolean lerpingDiscoveryAttempted = false;

   private static boolean isYukiSuppressed() {
      return yukiOnnaLocalStalkFlag || yukiOnnaServerActiveFlag;
   }

   private static Float readLerpingBossEventProgress(LerpingBossEvent event) {
      if (event == null) {
         return null;
      }

      try {
         if (cachedLerpingProgressMethod != null) {
            try {
               Object v = cachedLerpingProgressMethod.invoke(event);
               if (v instanceof Number) {
                  return ((Number)v).floatValue();
               }
            } catch (IllegalAccessException | InvocationTargetException ex) {
               sengokuFabric.LOGGER.warn("[Music][DEBUG] Cached LerpingBossEvent method failed: {}", ex.toString());
               cachedLerpingProgressMethod = null;
            }
         }

         if (cachedLerpingProgressField != null) {
            try {
               Object fv = cachedLerpingProgressField.get(event);
               if (fv instanceof Number) {
                  return ((Number)fv).floatValue();
               }
            } catch (IllegalAccessException ex) {
               sengokuFabric.LOGGER.warn("[Music][DEBUG] Cached LerpingBossEvent field failed: {}", ex.toString());
               cachedLerpingProgressField = null;
            }
         }

         if (!lerpingDiscoveryAttempted) {
            lerpingDiscoveryAttempted = true;
            Class<?> cls = LerpingBossEvent.class;
            String[] methodNames = new String[]{"getPercent", "getProgress", "percent", "progress", "getPct", "getValue"};

            for (String name : methodNames) {
               try {
                  Method m = cls.getDeclaredMethod(name);
                  m.setAccessible(true);
                  Class<?> rt = m.getReturnType();
                  if (rt == float.class || rt == Float.class || rt == double.class || rt == Double.class) {
                     cachedLerpingProgressMethod = m;
                     Object v = m.invoke(event);
                     if (v instanceof Number) {
                        return ((Number)v).floatValue();
                     }
                  }
               } catch (NoSuchMethodException var15) {
               }
            }

            Field[] fields = cls.getDeclaredFields();

            for (Field f : fields) {
               Class<?> ft = f.getType();
               if (ft == float.class || ft == Float.class || ft == double.class || ft == Double.class) {
                  try {
                     f.setAccessible(true);
                     cachedLerpingProgressField = f;
                     Object fv = f.get(event);
                     if (fv instanceof Number) {
                        return ((Number)fv).floatValue();
                     }
                  } catch (IllegalAccessException var11) {
                  }
               }
            }

            try {
               StringBuilder sb = new StringBuilder();
               sb.append("Available LerpingBossEvent methods: ");

               for (Method m : cls.getDeclaredMethods()) {
                  sb.append(m.getName()).append(",");
               }

               sb.append(" fields: ");

               for (Field f : fields) {
                  sb.append(f.getName()).append("(").append(f.getType().getSimpleName()).append("),");
               }

               sengokuFabric.LOGGER.warn("[Music][DEBUG] LerpingBossEvent discovery failed. {}", sb.toString());
            } catch (Throwable var14) {
            }
         }
      } catch (Throwable var16) {
         Throwable t = var16;

         try {
            sengokuFabric.LOGGER.warn("[Music][DEBUG] Error discovering LerpingBossEvent progress: {}", t.toString());
         } catch (Throwable var10) {
         }
      }

      return null;
   }

   private static int getDragonBossPhase() {
      Minecraft client = Minecraft.getInstance();
      if (client != null && client.gui != null && client.gui.hud.getBossOverlay() != null) {
         try {
            Map<UUID, LerpingBossEvent> events = ((BossHealthOverlayAccessor)client.gui.hud.getBossOverlay()).sengoku$getEvents();
            if (events == null || events.isEmpty()) {
               return 0;
            }

            for (LerpingBossEvent event : events.values()) {
               if (event != null && event.getName() != null) {
                  try {
                     sengokuFabric.LOGGER.debug("[Music][DEBUG] Boss entry name: {}", event.getName().getString());
                  } catch (Throwable var11) {
                  }

                  if (event.getName().getContents() instanceof TranslatableContents translatable
                     && "entity.minecraft.ender_dragon".equals(translatable.getKey())) {
                     try {
                        Float progressVal = readLerpingBossEventProgress(event);
                        if (progressVal != null) {
                           float progress = progressVal;
                           if (progress <= 0.5F) {
                              return 2;
                           }

                           return 1;
                        }

                        try {
                           sengokuFabric.LOGGER.warn("[Music][DEBUG] Could not discover LerpingBossEvent progress accessor");
                        } catch (Throwable var8) {
                        }

                        return 1;
                     } catch (Throwable ignored) {
                        return 1;
                     }
                  }

                  try {
                     String plainName = event.getName().getString();
                     if (plainName != null) {
                        String lower = plainName.toLowerCase(Locale.ROOT);
                        if (lower.contains("dragon") || lower.contains("ryu") || lower.contains("ryū")) {
                           try {
                              Float progressVal = readLerpingBossEventProgress(event);
                              if (progressVal != null) {
                                 float progress = progressVal;
                                 if (progress <= 0.5F) {
                                    return 2;
                                 }

                                 return 1;
                              }

                              return 1;
                           } catch (Throwable ignored) {
                              return 1;
                           }
                        }
                     }
                  } catch (Throwable var12) {
                  }
               }
            }
         } catch (Throwable var13) {
         }

         return 0;
      } else {
         return 0;
      }
   }

   public static String getCurrentMusicCategoryLabel() {
      MusicController.Category active = currentCategory != null && currentCategory != MusicController.Category.NONE ? currentCategory : targetCategory;
      return active != null && active != MusicController.Category.NONE ? active.name().replace('_', ' ') : "NONE";
   }

   public static void setVillageStructureFlag(boolean inside) {
      isInVillageStructure = inside;
      if (inside) {
         villageHoldTicks = 40;
      }
   }

   public static void setCastleStructureFlag(boolean inside) {
      isInCastleStructure = inside;
      if (inside) {
         castleHoldTicks = 40;
      }
   }

   public static void setYukiOnnaLocalStalk(boolean active) {
      Minecraft client = Minecraft.getInstance();
      if (client != null) {
         try {
            client.execute(() -> {
               yukiOnnaLocalStalkFlag = active;
               if (active) {
                  try {
                     client.getMusicManager().stopPlaying();
                  } catch (Throwable var4) {
                  }

                  try {
                     if (currentMusicInstance != null) {
                        client.getSoundManager().stop(currentMusicInstance);
                     }
                  } catch (Throwable var3x) {
                  }

                  currentMusicInstance = null;
                  currentCategory = MusicController.Category.NONE;
                  targetCategory = MusicController.Category.NONE;
                  isFading = false;
                  isFadingIn = false;
               } else if (!yukiOnnaServerActiveFlag) {
                  checkCooldown = 0;
               }
            });
         } catch (Throwable var3) {
         }
      }
   }

   public static void setYukiOnnaServerActive(boolean active) {
      Minecraft client = Minecraft.getInstance();
      if (client != null) {
         try {
            client.execute(() -> {
               yukiOnnaServerActiveFlag = active;
               if (active) {
                  try {
                     client.getMusicManager().stopPlaying();
                  } catch (Throwable var4) {
                  }

                  try {
                     if (currentMusicInstance != null) {
                        client.getSoundManager().stop(currentMusicInstance);
                     }
                  } catch (Throwable var3x) {
                  }

                  currentMusicInstance = null;
                  currentCategory = MusicController.Category.NONE;
                  targetCategory = MusicController.Category.NONE;
                  isFading = false;
                  isFadingIn = false;
               } else if (!yukiOnnaLocalStalkFlag) {
                  checkCooldown = 0;
               }
            });
         } catch (Throwable var3) {
         }
      }
   }

   public static void setShinobiServerActive(boolean active) {
      Minecraft client = Minecraft.getInstance();
      if (client != null) {
         try {
            client.execute(() -> {
               shinobiServerActiveFlag = active;
               if (active) {
                  checkCooldown = 0;
               } else {
                  checkCooldown = 0;
               }
            });
         } catch (Throwable var3) {
         }
      }
   }

   public static void setShinobiLordServerPhase(int phase) {
      Minecraft client = Minecraft.getInstance();
      if (client != null) {
         try {
            client.execute(() -> {
               int normalizedPhase = Math.max(0, Math.min(2, phase));
               boolean wasActive = shinobiLordServerPhase > 0;
               boolean isActive = normalizedPhase > 0;
               boolean phaseChanged = shinobiLordServerPhase != normalizedPhase;
               shinobiLordServerPhase = normalizedPhase;
               if (isActive && (!wasActive || phaseChanged)) {
                  try {
                     client.getMusicManager().stopPlaying();
                  } catch (Throwable var8) {
                  }

                  try {
                     if (currentMusicInstance != null) {
                        client.getSoundManager().stop(currentMusicInstance);
                     }
                  } catch (Throwable var7) {
                  }

                  currentMusicInstance = null;
                  currentCategory = MusicController.Category.NONE;
                  targetCategory = MusicController.Category.NONE;
                  isFading = false;
                  isFadingIn = false;
                  replayTicksRemaining = 0;
                  checkCooldown = 0;
               } else if (!isActive) {
                  checkCooldown = 0;
               }
            });
         } catch (Throwable var3) {
         }
      }
   }

   public static void setWarlordServerPhase(int phase) {
      Minecraft client = Minecraft.getInstance();
      if (client != null) {
         try {
            client.execute(() -> {
               int normalizedPhase = Math.max(0, Math.min(2, phase));
               boolean wasActive = warlordServerPhase > 0;
               boolean isActive = normalizedPhase > 0;
               boolean phaseChanged = warlordServerPhase != normalizedPhase;
               warlordServerPhase = normalizedPhase;
               if (isActive && (!wasActive || phaseChanged)) {
                  try {
                     client.getMusicManager().stopPlaying();
                  } catch (Throwable var8) {
                  }

                  try {
                     if (currentMusicInstance != null) {
                        client.getSoundManager().stop(currentMusicInstance);
                     }
                  } catch (Throwable var7) {
                  }

                  currentMusicInstance = null;
                  currentCategory = MusicController.Category.NONE;
                  targetCategory = MusicController.Category.NONE;
                  isFading = false;
                  isFadingIn = false;
                  replayTicksRemaining = 0;
                  checkCooldown = 0;
               } else if (!isActive) {
                  checkCooldown = 0;
               }
            });
         } catch (Throwable var3) {
         }
      }
   }

   public static void setTatarigamiServerActive(boolean active) {
      Minecraft client = Minecraft.getInstance();
      if (client != null) {
         try {
            client.execute(() -> {
               try {
                  sengokuFabric.LOGGER.info("[Music] Received Tatarigami server flag: {}", active);
               } catch (Throwable var5) {
               }

               tatarigamiServerActiveFlag_client = active;
               if (active) {
                  try {
                     client.getMusicManager().stopPlaying();
                  } catch (Throwable var4) {
                  }

                  try {
                     if (currentMusicInstance != null) {
                        client.getSoundManager().stop(currentMusicInstance);
                     }
                  } catch (Throwable var3x) {
                  }

                  currentMusicInstance = null;
                  currentCategory = MusicController.Category.NONE;
                  targetCategory = MusicController.Category.TATARIGAMI;
                  checkCooldown = 0;
               } else {
                  checkCooldown = 0;
               }
            });
         } catch (Throwable var3) {
         }
      }
   }

   public static void setDragonServerPhase(int phase) {
      Minecraft client = Minecraft.getInstance();
      if (client != null) {
         try {
            client.execute(() -> {
               int normalizedPhase = Math.max(0, Math.min(2, phase));
               boolean wasActive = dragonServerPhase > 0;
               boolean isActive = normalizedPhase > 0;
               boolean phaseChanged = dragonServerPhase != normalizedPhase;
               dragonServerPhase = normalizedPhase;
               if (isActive && (!wasActive || phaseChanged)) {
                  try {
                     client.getMusicManager().stopPlaying();
                  } catch (Throwable var8) {
                  }

                  try {
                     if (currentMusicInstance != null) {
                        client.getSoundManager().stop(currentMusicInstance);
                     }
                  } catch (Throwable var7) {
                  }

                  currentMusicInstance = null;
                  currentCategory = MusicController.Category.NONE;
                  targetCategory = MusicController.Category.NONE;
                  isFading = false;
                  isFadingIn = false;
                  replayTicksRemaining = 0;
                  checkCooldown = 0;
               } else if (!isActive) {
                  checkCooldown = 0;
               }
            });
         } catch (Throwable var3) {
         }
      }
   }

   public static void setPatrolServerActive(boolean active) {
      Minecraft client = Minecraft.getInstance();
      if (client != null) {
         try {
            client.execute(() -> {
               patrolServerActiveFlag = active;
               checkCooldown = 0;
            });
         } catch (Throwable var3) {
         }
      }
   }

   public static void setCastleCombatServerActive(boolean active) {
      Minecraft client = Minecraft.getInstance();
      if (client != null) {
         try {
            client.execute(() -> {
               try {
                  sengokuFabric.LOGGER.info("[Music] Received castle combat server flag: {}", active);
               } catch (Throwable var3x) {
               }

               if ((warlordServerPhase > 0 || tatarigamiServerActiveFlag_client) && active) {
                  try {
                     sengokuFabric.LOGGER.info("[Music] Boss active; ignoring castle combat flag");
                  } catch (Throwable var2) {
                  }
               } else {
                  castleCombatServerActiveFlag = active;
                  checkCooldown = 0;
               }
            });
         } catch (Throwable var3) {
         }
      }
   }

   public static void setCombatBasicServerActive(boolean active) {
      Minecraft client = Minecraft.getInstance();
      if (client != null) {
         try {
            client.execute(() -> {
               try {
                  sengokuFabric.LOGGER.info("[Music] Received basic combat server flag: {}", active);
               } catch (Throwable var3x) {
               }

               if ((warlordServerPhase > 0 || tatarigamiServerActiveFlag_client) && active) {
                  try {
                     sengokuFabric.LOGGER.info("[Music] Boss active; ignoring basic combat flag");
                  } catch (Throwable var2) {
                  }
               } else {
                  combatBasicServerActiveFlag = active;
                  checkCooldown = 0;
               }
            });
         } catch (Throwable var3) {
         }
      }
   }

   public static void setCombatYomiServerActive(boolean active) {
      Minecraft client = Minecraft.getInstance();
      if (client != null) {
         try {
            client.execute(() -> {
               try {
                  sengokuFabric.LOGGER.info("[Music] Received Yomi combat server flag: {}", active);
               } catch (Throwable var3x) {
               }

               if ((warlordServerPhase > 0 || tatarigamiServerActiveFlag_client) && active) {
                  try {
                     sengokuFabric.LOGGER.info("[Music] Boss active; ignoring Yomi combat flag");
                  } catch (Throwable var2) {
                  }
               } else {
                  combatYomiServerActiveFlag = active;
                  checkCooldown = 0;
               }
            });
         } catch (Throwable var3) {
         }
      }
   }

   public static void setCombatRyuguServerActive(boolean active) {
      Minecraft client = Minecraft.getInstance();
      if (client != null) {
         try {
            client.execute(() -> {
               try {
                  sengokuFabric.LOGGER.info("[Music] Received Ryugu combat server flag: {}", active);
               } catch (Throwable var3x) {
               }

               if ((warlordServerPhase > 0 || tatarigamiServerActiveFlag_client) && active) {
                  try {
                     sengokuFabric.LOGGER.info("[Music] Boss active; ignoring Ryugu combat flag");
                  } catch (Throwable var2) {
                  }
               } else {
                  combatRyuguServerActiveFlag = active;
                  checkCooldown = 0;
               }
            });
         } catch (Throwable var3) {
         }
      }
   }

   public static void setRaidActiveFlag(boolean active) {
      isRaidActive = active;
   }

   public static void setRaidState(int state) {
      try {
         try {
            sengokuFabric.LOGGER.info("[Music] Received raid state: {}", state);
         } catch (Throwable var5) {
         }

         if (state == 1) {
            isRaidActive = true;
         } else {
            isRaidActive = false;
         }

         if (state == 2) {
            if (victorySongPlaying || victoryPending || victoryCooldownTicks > 0) {
               try {
                  sengokuFabric.LOGGER.info("[Music] Ignoring duplicate VICTORY trigger");
               } catch (Throwable var3) {
               }

               return;
            }

            Minecraft client = Minecraft.getInstance();
            if (client != null) {
               try {
                  client.execute(() -> {
                     try {
                        if (currentMusicInstance != null && currentMusicInstance.isPlaying()) {
                           try {
                              sengokuFabric.LOGGER.info("[Music] Victory pending - fading current music");
                           } catch (Throwable var3x) {
                           }

                           isFading = true;
                           fadeCooldown = 40;
                           currentMusicInstance.setTargetVolume(0.01F, 40);
                           victoryPending = true;
                           targetCategory = MusicController.Category.NONE;
                        } else {
                           try {
                              sengokuFabric.LOGGER.info("[Music] Starting victory track immediately");
                           } catch (Throwable var2) {
                           }

                           victoryMusicInstance = FadingMusicInstance.forMusic(SoundRegistry.MUSIC_VICTORY, 1.0F);
                           client.getSoundManager().play(victoryMusicInstance);
                           justQueuedTicks = 20;
                           victorySongPlaying = true;
                           victoryCooldownTicks = 1640;
                           victoryDebugTicks = 1640;
                           victoryDebugShown = false;
                           targetCategory = MusicController.Category.NONE;
                           currentCategory = MusicController.Category.NONE;
                        }
                     } catch (Throwable var4x) {
                     }
                  });
               } catch (Throwable var4) {
               }
            }
         }
      } catch (Throwable var6) {
      }
   }

   public static void clientTick() {
      Minecraft client = Minecraft.getInstance();
      if (client != null) {
         if (client.gui != null && client.gui.screen() != null) {
            boolean looksLikeCredits = client.gui.screen() instanceof WinScreen;
            if (looksLikeCredits) {
               if (!creditsLogShown) {
                  try {
                     sengokuFabric.LOGGER.info("[Music] Credits-like screen detected (pre-pause): {}", client.gui.screen().getClass().getName());
                  } catch (Throwable var8) {
                  }

                  creditsLogShown = true;
               }

               stopCurrentMusic(client);

               try {
                  if (victoryMusicInstance != null) {
                     client.getSoundManager().stop(victoryMusicInstance);
                  }
               } catch (Throwable var7) {
               }

               victoryMusicInstance = null;
               victorySongPlaying = false;
               victoryPending = false;
               isFading = false;
               isFadingIn = false;
               currentCategory = MusicController.Category.NONE;
               targetCategory = MusicController.Category.NONE;
               checkCooldown = 0;
               return;
            }

            creditsLogShown = false;
         } else {
            creditsLogShown = false;
         }

         if (!client.isPaused()) {
            LocalPlayer player = client.player;
            if (player != null) {
               if (jukeboxSilenceTicksRemaining > 0) {
                  jukeboxSilenceTicksRemaining--;
                  if (jukeboxSilenceTicksRemaining == 0) {
                     trackedJukeboxPos = null;
                  }
               }

               if (--jukeboxScanCooldown <= 0) {
                  jukeboxScanCooldown = 20;

                  try {
                     updateJukeboxSilenceState(player.level(), player.blockPosition());
                  } catch (Throwable var29) {
                  }
               }

               try {
                  if (player.getHealth() <= 0.0F && (yukiOnnaLocalStalkFlag || yukiOnnaServerActiveFlag)) {
                     setYukiOnnaLocalStalk(false);
                     setYukiOnnaServerActive(false);
                  }
               } catch (Throwable var31) {
               }

               if (isYukiSuppressed()) {
                  try {
                     client.getMusicManager().stopPlaying();
                  } catch (Throwable var11) {
                  }

                  try {
                     if (currentMusicInstance != null) {
                        client.getSoundManager().stop(currentMusicInstance);
                     }
                  } catch (Throwable var10) {
                  }

                  currentMusicInstance = null;

                  try {
                     if (victoryMusicInstance != null) {
                        client.getSoundManager().stop(victoryMusicInstance);
                     }
                  } catch (Throwable var9) {
                  }

                  victoryMusicInstance = null;
                  victoryPending = false;
                  victorySongPlaying = false;
                  isFading = false;
                  isFadingIn = false;
                  targetCategory = MusicController.Category.NONE;
                  currentCategory = MusicController.Category.NONE;
               } else {
                  if (justQueuedTicks > 0) {
                     justQueuedTicks--;
                  }

                  boolean justExpired = false;
                  if (victoryCooldownTicks > 0) {
                     victoryCooldownTicks--;
                     if (victoryCooldownTicks == 0) {
                        justExpired = true;
                     }
                  }

                  if (victoryDebugTicks > 0) {
                     victoryDebugTicks--;
                  }

                  if (replayTicksRemaining > 0) {
                     replayTicksRemaining--;
                     if (replayTicksRemaining == 0 && currentCategory != MusicController.Category.NONE) {
                        int replayTicks = 9600;

                        short var33 = switch (currentCategory) {
                           case RAID -> 6000;
                           default -> 9600;
                           case SHINOBI_LORD_PHASE_1 -> 2100;
                           case SHINOBI_LORD_PHASE_2 -> 3540;
                           case TATARIGAMI -> 3900;
                           case WARLORD_PHASE_1 -> 4700;
                           case WARLORD_PHASE_2 -> 5000;
                        };
                        double seconds = var33 / 20.0;

                        try {
                           sengokuFabric.LOGGER
                              .info(
                                 "[Music] Replay timer expired after {}s ({} ticks) for category {}; crossfading into next track",
                                 new Object[]{seconds, Integer.valueOf(var33), currentCategory}
                              );
                        } catch (Throwable var28) {
                        }

                        crossfadeReplayCategory(client, currentCategory);
                     }
                  }

                  if (victorySongPlaying) {
                     try {
                        client.getMusicManager().stopPlaying();
                     } catch (Throwable var27) {
                     }

                     try {
                        if (victoryMusicInstance != null && victoryMusicInstance.hasStopped()) {
                           try {
                              sengokuFabric.LOGGER.info("[Music] Victory track finished");
                           } catch (Throwable var26) {
                           }

                           victoryMusicInstance = null;
                           victorySongPlaying = false;
                           checkCooldown = 0;
                        } else {
                           if (victoryCooldownTicks > 0) {
                              return;
                           }

                           try {
                              sengokuFabric.LOGGER.info("[Music] Victory cooldown expired while instance still active; forcing stop");
                           } catch (Throwable var25) {
                           }

                           try {
                              if (victoryMusicInstance != null) {
                                 client.getSoundManager().stop(victoryMusicInstance);
                              }
                           } catch (Throwable var24) {
                           }

                           victoryMusicInstance = null;
                           victorySongPlaying = false;
                           checkCooldown = 0;
                        }
                     } catch (Throwable var30) {
                     }
                  }

                  if (justExpired && !victoryDebugShown) {
                     try {
                        sengokuFabric.LOGGER.info("[Music] Victory cooldown expired (82s) - forcing music resume");
                     } catch (Throwable var23) {
                     }

                     victoryDebugShown = true;
                     victoryPending = false;
                     victorySongPlaying = false;
                     isFading = false;
                     isFadingIn = false;
                     currentMusicInstance = null;
                     currentCategory = MusicController.Category.NONE;
                     targetCategory = MusicController.Category.NONE;
                     checkCooldown = 0;
                     MusicController.Category resumeCat = detectCategory(player);
                     if (resumeCat != MusicController.Category.NONE) {
                        currentCategory = resumeCat;
                        targetCategory = resumeCat;
                        playMusicForCategory(client, resumeCat);
                        if (currentMusicInstance == null) {
                           resumeRetryAttempts = 5;
                           resumeRetryTimer = 0;
                        } else {
                           try {
                              sengokuFabric.LOGGER.info("[Music] Resume successful immediately: {}", resumeCat);
                           } catch (Throwable var22) {
                           }
                        }
                     }
                  }

                  if (resumeRetryAttempts > 0) {
                     if (resumeRetryTimer > 0) {
                        resumeRetryTimer--;
                     }

                     if (resumeRetryTimer <= 0) {
                        try {
                           MusicController.Category retryCat = detectCategory(player);
                           if (retryCat != MusicController.Category.NONE) {
                              try {
                                 sengokuFabric.LOGGER.info("[Music] Retry resume attempt for category {} ({} attempts left)", retryCat, resumeRetryAttempts);
                              } catch (Throwable var20) {
                              }

                              playMusicForCategory(client, retryCat);
                              if (currentMusicInstance != null) {
                                 resumeRetryAttempts = 0;
                                 resumeRetryTimer = 0;

                                 try {
                                    sengokuFabric.LOGGER.info("[Music] Resume successful on retry: {}", retryCat);
                                 } catch (Throwable var19) {
                                 }
                              } else {
                                 resumeRetryAttempts--;
                                 resumeRetryTimer = 20;
                              }
                           } else {
                              resumeRetryAttempts = 0;
                              resumeRetryTimer = 0;
                           }
                        } catch (Throwable var21) {
                        }
                     }
                  }

                  if (!isOverworld(player.level()) && !isNether(player.level()) && !isEnd(player.level())) {
                     stopCurrentMusic(client);
                     currentCategory = MusicController.Category.NONE;
                     targetCategory = MusicController.Category.NONE;
                  } else {
                     if (!isEnd(player.level())) {
                        try {
                           client.getMusicManager().stopPlaying();
                        } catch (Throwable var18) {
                        }
                     }

                     if (--checkCooldown <= 0) {
                        checkCooldown = 20;
                        MusicController.Category detected = detectCategory(player);
                        if (detected != targetCategory) {
                           targetCategory = detected;
                        }
                     }

                     if (targetCategory != currentCategory && !isFading) {
                        replayTicksRemaining = 0;
                        if (currentMusicInstance != null && currentMusicInstance.isPlaying()) {
                           try {
                              sengokuFabric.LOGGER.info("[Music] Switching {} -> {} (start fade out)", currentCategory, targetCategory);
                           } catch (Throwable var17) {
                           }

                           isFading = true;
                           fadeCooldown = 40;
                           currentMusicInstance.setTargetVolume(0.01F, 40);
                           fadeTicksRemaining = 40;
                        } else {
                           try {
                              sengokuFabric.LOGGER.info("[Music] Switching {} -> {} (no current music; play immediately)", currentCategory, targetCategory);
                           } catch (Throwable var16) {
                           }

                           currentCategory = targetCategory;
                           playMusicForCategory(client, currentCategory);
                        }
                     }

                     if (isFading) {
                        fadeCooldown--;
                        if (fadeCooldown <= 0) {
                           stopCurrentMusic(client);
                           isFading = false;
                           isFadingIn = true;
                           fadeInTicksRemaining = 20;
                           if (victoryPending) {
                              try {
                                 sengokuFabric.LOGGER.info("[Music] Fade complete; starting victory track");
                              } catch (Throwable var15) {
                              }

                              victoryPending = false;

                              try {
                                 victoryMusicInstance = FadingMusicInstance.forMusic(SoundRegistry.MUSIC_VICTORY, 1.0F);
                                 client.getSoundManager().play(victoryMusicInstance);
                                 justQueuedTicks = 20;
                                 victorySongPlaying = true;
                                 victoryCooldownTicks = 1640;
                              } catch (Throwable var14) {
                              }

                              currentCategory = MusicController.Category.NONE;
                              currentMusicInstance = null;
                           } else {
                              currentCategory = targetCategory;

                              try {
                                 sengokuFabric.LOGGER.info("[Music] Fade complete; now playing category {}", currentCategory);
                              } catch (Throwable var13) {
                              }

                              playMusicForCategory(client, currentCategory);
                              if (currentMusicInstance != null) {
                                 currentMusicInstance.setTargetVolume(1.0F, 20);
                              }
                           }
                        }
                     }

                     if (previousMusicInstance != null) {
                        if (previousFadeTicksRemaining > 0) {
                           previousFadeTicksRemaining--;
                        }

                        if (previousFadeTicksRemaining <= 0) {
                           try {
                              client.getSoundManager().stop(previousMusicInstance);
                           } catch (Throwable var12) {
                           }

                           previousMusicInstance = null;
                        }
                     }

                     if (isFadingIn && --fadeInTicksRemaining <= 0) {
                        isFadingIn = false;
                        fadeInTicksRemaining = 0;
                     }
                  }
               }
            }
         }
      }
   }

   private static boolean isOverworld(Level level) {
      try {
         return level.dimension() == Level.OVERWORLD;
      } catch (Throwable t) {
         return false;
      }
   }

   private static boolean isNether(Level level) {
      try {
         return level.dimension() == Level.NETHER || false;
      } catch (Throwable t) {
         return false;
      }
   }

   private static boolean isEnd(Level level) {
      try {
         return level.dimension() == Level.END || false;
      } catch (Throwable t) {
         return false;
      }
   }

   private static boolean isWithinJukeboxRadius(BlockPos pos, BlockPos jukeboxPos) {
      return Math.abs(pos.getX() - jukeboxPos.getX()) <= 42 && Math.abs(pos.getY() - jukeboxPos.getY()) <= 42 && Math.abs(pos.getZ() - jukeboxPos.getZ()) <= 42;
   }

   private static boolean isNearBiome(Level level, BlockPos pos, Predicate<String> biomePathMatch, int padding) {
      try {
         Holder<Biome> here = level.getBiome(pos);
         String hereLoc = here.unwrapKey().map(k -> k.identifier().getPath()).orElse(null);
         if (hereLoc != null && biomePathMatch.test(hereLoc)) {
            return true;
         }
         if (padding <= 0) {
            return false;
         }

         int px = pos.getX();
         int py = pos.getY();
         int pz = pos.getZ();
         BlockPos.MutableBlockPos sample = new BlockPos.MutableBlockPos();
         int[][] offsets = new int[][]{
            {padding, 0}, {-padding, 0}, {0, padding}, {0, -padding}, {padding, padding}, {padding, -padding}, {-padding, padding}, {-padding, -padding}
         };

         for (int[] off : offsets) {
            sample.set(px + off[0], py, pz + off[1]);
            Holder<Biome> holder = level.getBiome(sample);
            String loc = holder.unwrapKey().map(k -> k.identifier().getPath()).orElse(null);
            if (loc != null && biomePathMatch.test(loc)) {
               return true;
            }
         }
      } catch (Throwable var14) {
      }

      return false;
   }

   private static void updateJukeboxSilenceState(Level level, BlockPos playerPos) {
      try {
         if (trackedJukeboxPos != null && jukeboxSilenceTicksRemaining > 0) {
            if (isWithinJukeboxRadius(playerPos, trackedJukeboxPos)) {
               try {
                  BlockState state = level.getBlockState(trackedJukeboxPos);
                  boolean stillHasRecord = state.is(Blocks.JUKEBOX)
                     && state.hasProperty(JukeboxBlock.HAS_RECORD)
                     && (Boolean)state.getValue(JukeboxBlock.HAS_RECORD);
                  if (!stillHasRecord) {
                     jukeboxSilenceTicksRemaining = 0;
                     trackedJukeboxPos = null;
                  }
               } catch (Throwable var7) {
               }
            }

            return;
         }

         int minChunkX = (playerPos.getX() - 42) >> 4;
         int maxChunkX = (playerPos.getX() + 42) >> 4;
         int minChunkZ = (playerPos.getZ() - 42) >> 4;
         int maxChunkZ = (playerPos.getZ() + 42) >> 4;

         for (int cx = minChunkX; cx <= maxChunkX; cx++) {
            for (int cz = minChunkZ; cz <= maxChunkZ; cz++) {
               net.minecraft.world.level.chunk.LevelChunk chunk = level.getChunkSource().getChunk(cx, cz, false);
               if (chunk == null) {
                  continue;
               }
               for (net.minecraft.world.level.block.entity.BlockEntity be : chunk.getBlockEntities().values()) {
                  if (be instanceof net.minecraft.world.level.block.entity.JukeboxBlockEntity jukebox) {
                     BlockPos p = jukebox.getBlockPos();
                     if (isWithinJukeboxRadius(playerPos, p)) {
                        BlockState state = jukebox.getBlockState();
                        if (state.is(Blocks.JUKEBOX) && state.hasProperty(JukeboxBlock.HAS_RECORD) && (Boolean)state.getValue(JukeboxBlock.HAS_RECORD)) {
                           trackedJukeboxPos = p.immutable();
                           jukeboxSilenceTicksRemaining = 8400;
                           return;
                        }
                     }
                  }
               }
            }
         }
      } catch (Throwable var9) {
      }
   }

   private static boolean isDragonBossBarVisible() {
      Minecraft client = Minecraft.getInstance();
      if (client != null && client.gui != null && client.gui.hud.getBossOverlay() != null) {
         try {
            Map<?, LerpingBossEvent> events = ((BossHealthOverlayAccessor)client.gui.hud.getBossOverlay()).sengoku$getEvents();

            for (LerpingBossEvent event : events.values()) {
               if (event != null && event.getName() != null) {
                  if (event.getName().getContents() instanceof TranslatableContents translatable
                     && "entity.minecraft.ender_dragon".equals(translatable.getKey())) {
                     return true;
                  }

                  String plainName = event.getName().getString();
                  if (plainName != null && plainName.equalsIgnoreCase("Ender Dragon")) {
                     return true;
                  }
               }
            }
         } catch (Throwable var6) {
         }

         return false;
      } else {
         return false;
      }
   }

   private static MusicController.Category detectCategory(LocalPlayer player) {
      if (isYukiSuppressed()) {
         return MusicController.Category.NONE;
      }

      Level level = player.level();
      BlockPos pos = player.blockPosition();
      int playerY = pos.getY();
      long dayTime = level.getDefaultClockTime() % 24000L;
      long DAY_START_TICK = 0L;
      long DAY_END_TICK = 13000L;
      boolean isDay = dayTime >= 0L && dayTime < 13000L;
      if (victoryCooldownTicks > 0) {
         return MusicController.Category.NONE;
      }

      if (victorySongPlaying) {
         return MusicController.Category.NONE;
      }

      boolean isInRaid = isRaidActive;
      boolean isPatrolActive = patrolServerActiveFlag;
      boolean isShinobiActive = shinobiServerActiveFlag;
      int shinobiLordPhase = shinobiLordServerPhase;
      if (isInRaid) {
         return MusicController.Category.RAID;
      }

      if (isPatrolActive) {
         return MusicController.Category.RONIN;
      }

      if (shinobiLordPhase >= 2) {
         return MusicController.Category.SHINOBI_LORD_PHASE_2;
      }

      if (shinobiLordPhase == 1) {
         return MusicController.Category.SHINOBI_LORD_PHASE_1;
      }

      if (isShinobiActive) {
         return MusicController.Category.SHINOBI;
      }

      if (tatarigamiServerActiveFlag_client) {
         return MusicController.Category.TATARIGAMI;
      }

      if (warlordServerPhase >= 2) {
         return MusicController.Category.WARLORD_PHASE_2;
      }

      if (warlordServerPhase == 1) {
         return MusicController.Category.WARLORD_PHASE_1;
      }

      if (castleCombatServerActiveFlag) {
         return MusicController.Category.CASTLE_COMBAT;
      }

      if (level.dimension() == Level.NETHER && combatYomiServerActiveFlag) {
         return MusicController.Category.COMBAT_YOMI;
      }

      if (combatBasicServerActiveFlag) {
         return MusicController.Category.COMBAT_BASIC;
      }

      if (jukeboxSilenceTicksRemaining > 0 && trackedJukeboxPos != null && isWithinJukeboxRadius(pos, trackedJukeboxPos)) {
         return MusicController.Category.NONE;
      }

      if (level.dimension() == Level.NETHER) {
         return MusicController.Category.YOMI;
      }

      if (level.dimension() == Level.END) {
         if (dragonServerPhase >= 2) {
            return MusicController.Category.DRAGON_PHASE_2;
         } else if (dragonServerPhase == 1) {
            return MusicController.Category.DRAGON_PHASE_1;
         } else {
            int localPhase = getDragonBossPhase();
            if (localPhase == 2) {
               return MusicController.Category.DRAGON_PHASE_2;
            } else if (localPhase == 1) {
               return MusicController.Category.DRAGON_PHASE_1;
            } else {
               return combatRyuguServerActiveFlag ? MusicController.Category.COMBAT_RYUGU : MusicController.Category.RYUGU;
            }
         }
      } else {
         boolean currentlyDeepDark = currentCategory == MusicController.Category.DEEP_DARK;
         if (isNearBiome(level, pos, path -> "deep_dark".equals(path), currentlyDeepDark ? 32 : 0)) {
            return MusicController.Category.DEEP_DARK;
         }

         boolean canSeeSky = level.canSeeSky(pos);
         boolean currentlyDeepUnderground = currentCategory == MusicController.Category.DEEP_UNDERGROUND;
         boolean currentlyUnderground = currentCategory == MusicController.Category.UNDERGROUND;
         int deepEnterY = -10;
         int deepExitY = 0;
         int ugEnterY = 45;
         int ugExitY = 54;
         if (!canSeeSky) {
            if (currentlyDeepUnderground) {
               if (playerY <= deepExitY) {
                  return MusicController.Category.DEEP_UNDERGROUND;
               }
            } else if (playerY <= deepEnterY) {
               return MusicController.Category.DEEP_UNDERGROUND;
            }

            if (currentlyUnderground) {
               if (playerY <= ugExitY) {
                  return MusicController.Category.UNDERGROUND;
               }
            } else if (playerY <= ugEnterY) {
               return MusicController.Category.UNDERGROUND;
            }
         }

         boolean currentlyRuins = currentCategory == MusicController.Category.RUINS;
         if (isDay && isNearBiome(level, pos, path -> path.toLowerCase().contains("desert"), currentlyRuins ? 32 : 0)) {
            return MusicController.Category.RUINS;
         }

         if (isDay && !isInRaid) {
            if (isInCastleStructure || castleHoldTicks > 0) {
               castleHoldTicks = Math.max(0, castleHoldTicks - 20);
               return MusicController.Category.CASTLE;
            }
         } else {
            castleHoldTicks = Math.max(0, castleHoldTicks - 20);
         }

         if (isDay && !isInRaid) {
            if (isInVillageStructure || villageHoldTicks > 0) {
               villageHoldTicks = Math.max(0, villageHoldTicks - 20);
               return MusicController.Category.VILLAGE;
            }
         } else {
            villageHoldTicks = Math.max(0, villageHoldTicks - 20);
         }

         return isDay ? MusicController.Category.DAY : MusicController.Category.NIGHT;
      }
   }

   private static void crossfadeReplayCategory(Minecraft client, MusicController.Category category) {
      if (isYukiSuppressed()) {
         try {
            sengokuFabric.LOGGER.info("[Music][DEBUG] Suppressed by Yuki Onna; not crossfading category {}", category);
         } catch (Throwable var3) {
         }
      } else {
         if (currentMusicInstance != null && currentMusicInstance.isPlaying()) {
            if (previousMusicInstance != null) {
               try {
                  client.getSoundManager().stop(previousMusicInstance);
               } catch (Throwable var4) {
               }
            }

            previousMusicInstance = currentMusicInstance;
            previousMusicInstance.setTargetVolume(0.01F, 40);
            previousFadeTicksRemaining = 40;
         }

         currentMusicInstance = null;
         isFadingIn = true;
         fadeInTicksRemaining = 20;
         playMusicForCategory(client, category);
         if (currentMusicInstance != null) {
            currentMusicInstance.setTargetVolume(1.0F, 20);
         }
      }
   }

   private static void playMusicForCategory(Minecraft client, MusicController.Category category) {
      if (isYukiSuppressed()) {
         try {
            sengokuFabric.LOGGER.info("[Music][DEBUG] Suppressed by Yuki Onna; not playing category {}", category);
         } catch (Throwable var7) {
         }
      } else if (category == MusicController.Category.NONE) {
         try {
            sengokuFabric.LOGGER.debug("[Music][DEBUG] playMusicForCategory called with NONE; skipping");
         } catch (Throwable var8) {
         }
      } else {
         SoundEvent soundEvent = null;
         switch (category) {
            case NONE:
               return;
            case DAY:
               soundEvent = SoundRegistry.MUSIC_DAY;
               break;
            case NIGHT:
               soundEvent = SoundRegistry.MUSIC_NIGHT;
               break;
            case UNDERGROUND:
               soundEvent = SoundRegistry.MUSIC_UNDERGROUND;
               break;
            case DEEP_UNDERGROUND:
               soundEvent = SoundRegistry.MUSIC_DEEP_UNDERGROUND;
               break;
            case DEEP_DARK:
               soundEvent = SoundRegistry.MUSIC_DEEP_DARK;
               break;
            case YOMI:
               soundEvent = SoundRegistry.MUSIC_YOMI;
               break;
            case COMBAT_RYUGU:
               soundEvent = SoundRegistry.MUSIC_RYUGU_COMBAT;
               break;
            case RYUGU:
               soundEvent = SoundRegistry.MUSIC_RYUGU;
               break;
            case VILLAGE:
               soundEvent = SoundRegistry.MUSIC_VILLAGE;
               break;
            case CASTLE:
               soundEvent = SoundRegistry.MUSIC_CASTLE;
               break;
            case CASTLE_COMBAT:
               soundEvent = SoundRegistry.MUSIC_CASTLE_COMBAT;
               break;
            case COMBAT_BASIC:
               soundEvent = SoundRegistry.MUSIC_BASIC_COMBAT;
               break;
            case COMBAT_YOMI:
               soundEvent = SoundRegistry.MUSIC_YOMI_COMBAT;
               break;
            case RAID:
               soundEvent = SoundRegistry.MUSIC_RAID;
               break;
            case RONIN:
               soundEvent = SoundRegistry.MUSIC_RONIN;
               break;
            case SHINOBI:
               soundEvent = SoundRegistry.MUSIC_SHINOBI;
               break;
            case SHINOBI_LORD_PHASE_1:
               soundEvent = SoundRegistry.MUSIC_SHINOBI_LORD_PHASE_1;
               break;
            case SHINOBI_LORD_PHASE_2:
               soundEvent = SoundRegistry.MUSIC_SHINOBI_LORD_PHASE_2;
               break;
            case TATARIGAMI:
               soundEvent = SoundRegistry.MUSIC_TATARIGAMI;
               break;
            case WARLORD_PHASE_1:
               soundEvent = SoundRegistry.MUSIC_WARLORD_PHASE_1;
               break;
            case WARLORD_PHASE_2:
               soundEvent = SoundRegistry.MUSIC_WARLORD_PHASE_2;
               break;
            case DRAGON_PHASE_1:
               soundEvent = SoundRegistry.MUSIC_DRAGON_PHASE_1;
               break;
            case DRAGON_PHASE_2:
               soundEvent = SoundRegistry.MUSIC_DRAGON_PHASE_2;
               break;
            case RUINS:
               soundEvent = SoundRegistry.MUSIC_RUINS;
         }

         if (soundEvent != null) {
            try {
               if (currentMusicInstance != null && currentMusicInstance.isPlaying()) {
                  try {
                     client.getSoundManager().stop(currentMusicInstance);
                  } catch (Throwable var17) {
                  }
               }

               float startVolume = isFadingIn ? 0.01F : 1.0F;
               currentMusicInstance = FadingMusicInstance.forMusic(soundEvent, startVolume);

               try {
                  sengokuFabric.LOGGER
                     .info("[Music] Playing category {} via {} (start vol: {})", new Object[]{category, soundEvent.location(), startVolume});
               } catch (Throwable var16) {
               }

               try {
                  float musicVol = 0.0F;
                  float masterVol = 0.0F;

                  try {
                     musicVol = client.options.getSoundSourceVolume(SoundSource.MUSIC);
                  } catch (Throwable var14) {
                  }

                  try {
                     masterVol = client.options.getSoundSourceVolume(SoundSource.MASTER);
                  } catch (Throwable var13) {
                  }

                  try {
                     sengokuFabric.LOGGER.info("[Music][DEBUG] Option volumes - MUSIC={}, MASTER={}", musicVol, masterVol);
                  } catch (Throwable var12) {
                  }
               } catch (Throwable var15) {
               }

               client.getSoundManager().play(currentMusicInstance);

               try {
                  sengokuFabric.LOGGER
                     .info(
                        "[Music] play(...) called for {} ; soundManager.isActive={}",
                        soundEvent.location(),
                        client.getSoundManager().isActive(currentMusicInstance)
                     );
               } catch (Throwable var11) {
               }

               justQueuedTicks = 20;
               switch (category) {
                  case DAY:
                     replayTicksRemaining = 4400;
                     break;
                  case NIGHT:
                     replayTicksRemaining = 7400;
                     break;
                  case UNDERGROUND:
                     replayTicksRemaining = 7400;
                     break;
                  case DEEP_UNDERGROUND:
                     replayTicksRemaining = 5200;
                     break;
                  case DEEP_DARK:
                     replayTicksRemaining = 6900;
                     break;
                  case YOMI:
                     replayTicksRemaining = 6200;
                     break;
                  case COMBAT_RYUGU:
                     replayTicksRemaining = 1800;
                     break;
                  case RYUGU:
                     replayTicksRemaining = 3760;
                     break;
                  case VILLAGE:
                     replayTicksRemaining = 5000;
                     break;
                  case CASTLE:
                     replayTicksRemaining = 3100;
                     break;
                  case CASTLE_COMBAT:
                     replayTicksRemaining = 1200;
                     break;
                  case COMBAT_BASIC:
                     replayTicksRemaining = 1200;
                     break;
                  case COMBAT_YOMI:
                     replayTicksRemaining = 1200;
                     break;
                  case RAID:
                     replayTicksRemaining = 6000;
                     break;
                  case RONIN:
                     replayTicksRemaining = 1200;
                     break;
                  case SHINOBI:
                     replayTicksRemaining = 1200;
                     break;
                  case SHINOBI_LORD_PHASE_1:
                     replayTicksRemaining = 2100;
                     break;
                  case SHINOBI_LORD_PHASE_2:
                     replayTicksRemaining = 3540;
                     break;
                  case TATARIGAMI:
                     replayTicksRemaining = 3900;
                     break;
                  case WARLORD_PHASE_1:
                     replayTicksRemaining = 4700;
                     break;
                  case WARLORD_PHASE_2:
                     replayTicksRemaining = 5000;
                     break;
                  case DRAGON_PHASE_1:
                     replayTicksRemaining = 2640;
                     break;
                  case DRAGON_PHASE_2:
                     replayTicksRemaining = 3000;
                     break;
                  case RUINS:
                     replayTicksRemaining = 3800;
                     break;
                  default:
                     replayTicksRemaining = 9600;
               }

               try {
                  sengokuFabric.LOGGER.info("[Music] Started replay timer ({} ticks) for category {}", replayTicksRemaining, category);
               } catch (Throwable var10) {
               }
            } catch (Throwable var18) {
               Throwable t = var18;

               try {
                  sengokuFabric.LOGGER.error("[Music][ERROR] Failed to play music for category {}", category, t);
               } catch (Throwable var9) {
               }
            }
         }
      }
   }

   private static void stopCurrentMusic(Minecraft client) {
      if (currentMusicInstance != null) {
         try {
            client.getSoundManager().stop(currentMusicInstance);
         } catch (Throwable var3) {
         }

         currentMusicInstance = null;
      }

      if (previousMusicInstance != null) {
         try {
            client.getSoundManager().stop(previousMusicInstance);
         } catch (Throwable var2) {
         }

         previousMusicInstance = null;
      }
   }

   @Environment(EnvType.CLIENT)
   private enum Category {
      NONE,
      DAY,
      NIGHT,
      UNDERGROUND,
      DEEP_UNDERGROUND,
      DEEP_DARK,
      YOMI,
      COMBAT_RYUGU,
      RYUGU,
      VILLAGE,
      CASTLE,
      CASTLE_COMBAT,
      COMBAT_BASIC,
      COMBAT_YOMI,
      RAID,
      RONIN,
      SHINOBI,
      SHINOBI_LORD_PHASE_1,
      SHINOBI_LORD_PHASE_2,
      TATARIGAMI,
      WARLORD_PHASE_1,
      WARLORD_PHASE_2,
      DRAGON_PHASE_1,
      DRAGON_PHASE_2,
      RUINS;
   }
}
