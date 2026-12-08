package com.shioh.sengoku.mixin;

import com.shioh.sengoku.sengokuFabric;
import com.shioh.sengoku.entity.IkuchiEndEntity;
import com.shioh.sengoku.entity.IkuchiPartEntity;
import com.shioh.sengoku.entity.OmukadeEndEntity;
import com.shioh.sengoku.entity.OmukadePartEntity;
import com.shioh.sengoku.entity.ShinobiLordEntity;
import com.shioh.sengoku.entity.WarlordEntity;
import com.shioh.sengoku.registry.ParticleRegistry;
import com.shioh.sengoku.registry.SoundRegistry;
import com.shioh.sengoku.util.HurtTracker;
import java.lang.reflect.Method;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.protocol.game.ClientboundSoundEntityPacket;
import net.minecraft.network.protocol.game.ClientboundStopSoundPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.PlayerAdvancements;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.illager.AbstractIllager;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Enderman;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.zombie.ZombifiedPiglin;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mob.class)
public abstract class MobInvisibilityTargetMixin {
   private static final long HURT_SUPPRESS_TICKS = 40L;
   private UUID sengoku$alertShownFor = null;

   @Inject(method = "setTarget", at = @At("HEAD"), cancellable = true)
   private void sengoku$cancelInvisibleTarget(LivingEntity target, CallbackInfo ci) {
      Mob self = (Mob)(Object)this;
      if (!(target instanceof Player p && p.isInvisible())) {
         try {
            if (target instanceof Player player && self instanceof AbstractIllager) {
               try {
                  LivingEntity last = self.getLastHurtByMob();
                  if (last == player) {
                     return;
                  }
               } catch (Throwable var22) {
               }

               try {
                  UUID lastPlayer = HurtTracker.getLastPlayer(self.getUUID());
                  Long t = HurtTracker.getLastTime(self.getUUID());
                  if (lastPlayer != null && lastPlayer.equals(player.getUUID()) && t != null) {
                     long now = self.level().getGameTime();
                     if (now - t <= 40L) {
                        return;
                     }
                  }
               } catch (Throwable var21) {
               }

               boolean hasLOS = false;

               try {
                  hasLOS = self.getSensing().hasLineOfSight(player);
               } catch (Throwable var20) {
               }

               if (hasLOS) {
                  return;
               }

               try {
                  double dy = Math.abs(self.getY() - player.getY());
                  if (dy > 3.5) {
                     ci.cancel();
                     return;
                  }
               } catch (Throwable var19) {
               }

               try {
                  int mobY = self.blockPosition().getY();
                  int targetY = player.blockPosition().getY();
                  int minY = Math.min(mobY, targetY);
                  int maxY = Math.max(mobY, targetY);
                  if (maxY - minY >= 2) {
                     Vec3[] sampleXZ = new Vec3[]{
                        new Vec3(self.getX(), 0.0, self.getZ()),
                        new Vec3(player.getX(), 0.0, player.getZ()),
                        new Vec3((self.getX() + player.getX()) * 0.5, 0.0, (self.getZ() + player.getZ()) * 0.5)
                     };
                     boolean blocked = false;

                     for (Vec3 s : sampleXZ) {
                        for (int y = minY + 1; y < maxY; y++) {
                           BlockPos pos = new BlockPos((int)Math.floor(s.x), y, (int)Math.floor(s.z));
                           BlockState state = self.level().getBlockState(pos);
                           if (!state.isAir()) {
                              blocked = true;
                              break;
                           }
                        }

                        if (blocked) {
                           break;
                        }
                     }

                     if (blocked) {
                        ci.cancel();
                        return;
                     }
                  }
               } catch (Throwable var23) {
               }

               ci.cancel();
            }
         } catch (Throwable var24) {
         }
      } else if (!(self instanceof Creeper)) {
         ci.cancel();
      }
   }

   @Inject(method = "tick", at = @At("HEAD"))
   private void sengoku$clearInvisibleCurrentTarget(CallbackInfo ci) {
      Mob self = (Mob)(Object)this;
      if (self.getTarget() instanceof Player p && p.isInvisible()) {
         if (self instanceof Creeper) {
            return;
         }

         try {
            self.setTarget(null);
         } catch (Throwable var17) {
         }

         try {
            self.setLastHurtByMob(null);
         } catch (Throwable var16) {
         }

         try {
            self.setLastHurtByPlayer((Player)null, 0);
         } catch (Throwable var15) {
         }

         try {
            self.setLastHurtMob(null);
         } catch (Throwable var14) {
         }
      }

      if (!self.level().isClientSide()) {
         try {
            UUID mobId = self.getUUID();
            Long t = HurtTracker.getLastTime(mobId);
            if (t != null) {
               long now = self.level().getGameTime();
               if (now - t > 40L) {
                  try {
                     self.removeTag("sengoku_recently_hurt");
                  } catch (Throwable var12) {
                  }

                  try {
                     HurtTracker.clear(mobId);
                  } catch (Throwable var11) {
                  }
               }
            }
         } catch (Throwable var13) {
         }

         try {
            if (self instanceof Monster
               && !(self instanceof Enderman)
               && !(self instanceof ZombifiedPiglin)
               && !(self instanceof OmukadePartEntity)
               && !(self instanceof OmukadeEndEntity)
               && !(self instanceof IkuchiPartEntity)
               && !(self instanceof IkuchiEndEntity)
               && self.getTarget() == null
               && self.level() instanceof ServerLevel server) {
               double sx = self.getX();
               double sy = self.getY();
               double sz = self.getZ();
               for (ServerPlayer p : server.players()) {
                  if (p.isSpectator() || p.isCreative()) {
                     continue;
                  }
                  if (Math.abs(p.getX() - sx) > 5.0 || Math.abs(p.getZ() - sz) > 5.0 || Math.abs(p.getY() - sy) > 5.0) {
                     continue;
                  }
                  if (!self.getBoundingBox().inflate(3.0).intersects(p.getBoundingBox())) {
                     continue;
                  }
                  try {
                     if (self instanceof Creeper || !p.isInvisible() && !p.isCrouching()) {
                        String entityName = BuiltInRegistries.ENTITY_TYPE.getKey(self.getType()).toString();
                        if (!entityName.startsWith("sengoku:takeda_")
                              && !entityName.startsWith("sengoku:kobayakawa_")
                              && !entityName.startsWith("sengoku:satomi_")
                           || hasMatchingClanAdvancement(p, entityName)
                           || isInGuardedStructure(p, server)) {
                           try {
                              self.setTarget(p);
                           } catch (Throwable var10) {
                           }
                           break;
                        }
                     }
                  } catch (Throwable var18) {
                  }
               }
            }
         } catch (Throwable var19) {
         }
      }
   }

   @Inject(method = "setTarget", at = @At("RETURN"))
   private void sengoku$spawnAlertParticle(LivingEntity target, CallbackInfo ci) {
      Mob self = (Mob)(Object)this;
      String tag = "sengoku_alert_shown";
      if (target == null) {
         self.removeTag(tag);

         try {
            HurtTracker.clear(self.getUUID());
         } catch (Throwable var26) {
         }
      } else if (target instanceof Player) {
         if (self instanceof Monster
            && !(self instanceof Enderman)
            && !(self instanceof ZombifiedPiglin)
            && !(self instanceof Creeper)
            && !(self instanceof OmukadePartEntity)
            && !(self instanceof OmukadeEndEntity)
            && !(self instanceof IkuchiPartEntity)
            && !(self instanceof IkuchiEndEntity)) {
            if (!(self instanceof WarlordEntity) && !(self instanceof ShinobiLordEntity)) {
               try {
                  UUID shown = this.sengoku$alertShownFor;
                  if (shown != null && shown.equals(target.getUUID())) {
                     return;
                  }
               } catch (Throwable var51) {
               }

               try {
                  UUID mobId = self.getUUID();
                  UUID lastPlayer = HurtTracker.getLastPlayer(mobId);
                  Long t = HurtTracker.getLastTime(mobId);
                  if (lastPlayer != null && lastPlayer.equals(target.getUUID()) && t != null) {
                     long now = self.level().getGameTime();
                     if (now - t <= 40L) {
                        return;
                     }
                  }
               } catch (Throwable var50) {
               }

               Level level = self.level();
               if (!level.isClientSide() && level instanceof ServerLevel server) {
                  double x = self.getX();
                  double y = self.getEyeY() + 0.5;
                  double z = self.getZ();
                  server.sendParticles(ParticleRegistry.DETECTION_PARTICLE, x, y, z, 1, 0.0, 0.08, 0.0, 0.12);

                  try {
                     SoundEvent alert = SoundRegistry.ENEMY_ALERT;
                     if (alert == null) {
                        try {
                           sengokuFabric.LOGGER
                              .warn("enemy_alert SoundEvent not registered (SoundRegistry.ENEMY_ALERT is null); scheduling retry and running command fallback");
                        } catch (Throwable var49) {
                        }

                        try {
                           MinecraftServer mc = server.getServer();
                           if (mc != null) {
                              for (Player p : server.getEntitiesOfClass(Player.class, self.getBoundingBox().inflate(32.0), px -> !px.isSpectator())) {
                                 try {
                                    String playerName = p.getName().getString();
                                    String cmd = String.format("playsound %s %s %s %f %f %f 1 1", "sengoku:enemy_alert", "hostile", playerName, x, y, z);
                                    mc.getCommands().performPrefixedCommand(mc.createCommandSourceStack().withPermission(LevelBasedPermissionSet.GAMEMASTER), cmd);
                                 } catch (Throwable var48) {
                                 }
                              }
                           }
                        } catch (Throwable var56) {
                        }

                        ServerLevel srv = server;
                        Mob mobRef = self;
                        ScheduledExecutorService exec = Executors.newSingleThreadScheduledExecutor();
                        exec.schedule(
                           () -> {
                              try {
                                 srv.getServer()
                                    .execute(
                                       () -> {
                                          try {
                                             SoundEvent retryAlert = SoundRegistry.ENEMY_ALERT;
                                             if (retryAlert == null) {
                                                try {
                                                   sengokuFabric.LOGGER.warn("enemy_alert SoundEvent still not registered on retry");
                                                } catch (Throwable var13x) {
                                                }

                                                return;
                                             }

                                             double rx = mobRef.getX();
                                             double ry = mobRef.getEyeY() + 0.5;
                                             double rz = mobRef.getZ();
                                             List<Player> nearbyPlayers = srv.getEntitiesOfClass(
                                                Player.class, mobRef.getBoundingBox().inflate(32.0), pxx -> !pxx.isSpectator()
                                             );
                                             if (nearbyPlayers.isEmpty()) {
                                                srv.playSound(null, rx, ry, rz, retryAlert, SoundSource.HOSTILE, 5.0F, 1.0F);

                                                try {
                                                   sengokuFabric.LOGGER.info("Played enemy_alert (retry fallback) at {}", mobRef.blockPosition());
                                                } catch (Throwable var16x) {
                                                }
                                             } else {
                                                for (Player px : nearbyPlayers) {
                                                   try {
                                                      srv.playSound(px, rx, ry, rz, retryAlert, SoundSource.HOSTILE, 5.0F, 1.0F);
                                                   } catch (Throwable var15x) {
                                                   }
                                                }

                                                try {
                                                   sengokuFabric.LOGGER
                                                      .info("Played enemy_alert on retry for {} players at {}", nearbyPlayers.size(), mobRef.blockPosition());
                                                } catch (Throwable var14x) {
                                                }
                                             }
                                          } catch (Throwable var17) {
                                          }
                                       }
                                    );
                              } catch (Throwable var5x) {
                              }

                              try {
                                 exec.shutdown();
                              } catch (Throwable var4x) {
                              }
                           },
                           100L,
                           TimeUnit.MILLISECONDS
                        );

                        try {
                           long seed = server.getRandom().nextLong();
                           Holder<SoundEvent> holder = Holder.direct(SoundRegistry.ENEMY_ALERT);
                           List<Player> nearbyForPkt = server.getEntitiesOfClass(Player.class, self.getBoundingBox().inflate(32.0), px -> !px.isSpectator());
                           int sent = 0;

                           for (Player p : nearbyForPkt) {
                              if (p instanceof ServerPlayer sp) {
                                 try {
                                    ClientboundSoundEntityPacket pkt = new ClientboundSoundEntityPacket(
                                       holder, SoundSource.HOSTILE, (Entity)self, 5.0F, 1.0F, seed
                                    );
                                    sp.connection.send(pkt);
                                    sent++;
                                 } catch (Throwable var47) {
                                 }
                              }
                           }

                           if (sent > 0) {
                              try {
                                 sengokuFabric.LOGGER.info("Sent direct enemy_alert (entity) packet to {} players at {}", sent, self.blockPosition());
                              } catch (Throwable var46) {
                              }
                           }
                        } catch (Throwable var55) {
                        }
                     } else {
                        List<Player> nearbyPlayers = new java.util.ArrayList<>();
                        for (ServerPlayer sp : server.players()) {
                           if (!sp.isSpectator() && sp.distanceToSqr(self) <= 1024.0) {
                              nearbyPlayers.add(sp);
                           }
                        }
                        int playersNearby = nearbyPlayers.size();

                        try {
                           try {
                              sengokuFabric.LOGGER
                                 .info(
                                    "Attempting enemy_alert playback: alert={} playersNearby={} mobPos={}",
                                    new Object[]{alert == null ? "<null>" : alert.location(), playersNearby, self.blockPosition()}
                                 );
                           } catch (Throwable var44) {
                           }

                           if (nearbyPlayers.isEmpty()) {
                              server.playSound(null, x, y, z, alert, SoundSource.HOSTILE, 5.0F, 1.0F);

                              try {
                                 sengokuFabric.LOGGER.info("Played enemy_alert (fallback) at {}", self.blockPosition());
                              } catch (Throwable var43) {
                              }
                           } else {
                              int success = 0;

                              for (Player p : nearbyPlayers) {
                                 if (p instanceof ServerPlayer sp) {
                                    try {
                                       server.playSound(sp, x, y, z, alert, SoundSource.HOSTILE, 5.0F, 1.0F);
                                       success++;
                                    } catch (Throwable var42) {
                                       Throwable playEx = var42;

                                       try {
                                          sengokuFabric.LOGGER.warn("Failed to play enemy_alert for {}: {}", p.getName().getString(), playEx.getMessage());
                                       } catch (Throwable var41) {
                                       }
                                    }
                                 } else {
                                    try {
                                       server.playSound(p, x, y, z, alert, SoundSource.HOSTILE, 5.0F, 1.0F);
                                       success++;
                                    } catch (Throwable var40) {
                                       Throwable playEx = var40;

                                       try {
                                          sengokuFabric.LOGGER.warn("Failed to play enemy_alert for {}: {}", p.getName().getString(), playEx.getMessage());
                                       } catch (Throwable var39) {
                                       }
                                    }
                                 }
                              }

                              try {
                                 sengokuFabric.LOGGER
                                    .info(
                                       "Played enemy_alert for {} players (attempted {}), mobPos={}",
                                       new Object[]{success, nearbyPlayers.size(), self.blockPosition()}
                                    );
                              } catch (Throwable var38) {
                              }
                           }

                           try {
                              long seed = server.getRandom().nextLong();
                              Holder<SoundEvent> holder = Holder.direct(alert);
                              int pktSent = 0;

                              for (Player p : nearbyPlayers) {
                                 if (p instanceof ServerPlayer sp) {
                                    try {
                                       ClientboundSoundEntityPacket pkt = new ClientboundSoundEntityPacket(
                                          holder, SoundSource.HOSTILE, (Entity)self, 1.0F, 1.0F, seed
                                       );
                                       sp.connection.send(pkt);
                                       pktSent++;
                                    } catch (Throwable var37) {
                                    }
                                 }
                              }

                              try {
                                 sengokuFabric.LOGGER.info("Sent direct enemy_alert (entity) packet to {} players at {}", pktSent, self.blockPosition());
                              } catch (Throwable var36) {
                              }
                           } catch (Throwable var57) {
                           }
                        } catch (Throwable var58) {
                           Throwable t = var58;

                           try {
                              sengokuFabric.LOGGER.warn("Failed to play enemy_alert overall: {}", t.getMessage());
                           } catch (Throwable var35) {
                           }
                        }
                     }
                  } catch (Throwable var59) {
                  }

                  try {
                     SoundEvent ambient = sengoku$invokeGetAmbientSound(self);

                     if (ambient != null) {
                        try {
                           Identifier soundId = ambient.location();
                           SoundSource src = self.getSoundSource();

                           try {
                              sengokuFabric.LOGGER.info("Mob ambient sound id={} source={}", soundId, src);
                           } catch (Throwable var32) {
                           }

                           if (soundId != null && soundId.toString().equals("sengoku:enemy_alert")) {
                              try {
                                 sengokuFabric.LOGGER.info("Skipping ambient stop/play because ambient is enemy_alert");
                              } catch (Throwable var31) {
                              }
                           } else {
                              try {
                                 for (ServerPlayer sp : server.players()) {
                                    if (!sp.isSpectator() && sp.distanceToSqr(self) <= 1024.0) {
                                       try {
                                          ClientboundStopSoundPacket pkt = new ClientboundStopSoundPacket(soundId, src);
                                          sp.connection.send(pkt);
                                       } catch (Throwable var30) {
                                       }
                                    }
                                 }
                              } catch (Throwable var52) {
                              }

                              try {
                                 self.ambientSoundTime = -self.getAmbientSoundInterval();
                              } catch (Throwable var29) {
                              }

                              try {
                                 server.playSound(null, x, y, z, ambient, src, 1.0F, 1.0F);
                              } catch (Throwable var28) {
                              }
                           }
                        } catch (Throwable var53) {
                        }
                     }
                  } catch (Throwable var54) {
                  }
               }

               try {
                  this.sengoku$alertShownFor = target.getUUID();
               } catch (Throwable var27) {
               }
            }
         }
      }
   }

   private static boolean hasMatchingClanAdvancement(Player player, String entityName) {
      if (player instanceof ServerPlayer serverPlayer) {
         String clanName = null;
         if (entityName.startsWith("sengoku:takeda_")) {
            clanName = "takeda";
         } else if (entityName.startsWith("sengoku:kobayakawa_")) {
            clanName = "kobayakawa";
         } else if (entityName.startsWith("sengoku:satomi_")) {
            clanName = "satomi";
         }

         if (clanName == null) {
            return false;
         }

         Identifier advancementId = Identifier.fromNamespaceAndPath("shioh", "main/kill_" + clanName + "_sohei");

         try {
            PlayerAdvancements advancements = serverPlayer.getAdvancements();
            AdvancementProgress progress = advancements.getOrStartProgress(serverPlayer.level().getServer().getAdvancements().get(advancementId));
            return progress != null && progress.isDone();
         } catch (Throwable e) {
            return false;
         }
      } else {
         return false;
      }
   }

   private static boolean isInGuardedStructure(Player player, ServerLevel serverLevel) {
      try {
         TagKey<Structure> structureTag = TagKey.create(Registries.STRUCTURE, Identifier.fromNamespaceAndPath("shioh", "samurai_will_guard"));
         Registry<Structure> structureRegistry = serverLevel.registryAccess().lookupOrThrow(Registries.STRUCTURE);
         StructureManager structureManager = serverLevel.structureManager();

         for (Holder<Structure> holder : structureRegistry.getTagOrEmpty(structureTag)) {
            Structure structure = (Structure)holder.value();
            StructureStart start = structureManager.getStructureAt(player.blockPosition(), structure);
            if (start != null && start.isValid() && start.getBoundingBox().isInside(player.blockPosition())) {
               return true;
            }
         }

         return false;
      } catch (Throwable e) {
         return false;
      }
   }

   @org.spongepowered.asm.mixin.Unique
   private static final Method SENGOKU_GET_AMBIENT_SOUND = sengoku$resolveGetAmbientSound();

   @org.spongepowered.asm.mixin.Unique
   private static Method sengoku$resolveGetAmbientSound() {
      try {
         Method m = Mob.class.getDeclaredMethod("getAmbientSound");
         m.setAccessible(true);
         return m;
      } catch (Throwable ignored) {
         try {
            return Mob.class.getMethod("getAmbientSound");
         } catch (Throwable ignored2) {
            return null;
         }
      }
   }

   @org.spongepowered.asm.mixin.Unique
   private static SoundEvent sengoku$invokeGetAmbientSound(Mob self) {
      if (SENGOKU_GET_AMBIENT_SOUND == null) {
         return null;
      }
      try {
         return (SoundEvent)SENGOKU_GET_AMBIENT_SOUND.invoke(self);
      } catch (Throwable ignored) {
         return null;
      }
   }
}
