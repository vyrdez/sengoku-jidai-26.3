package com.shioh.sengoku.mixin;

import com.shioh.sengoku.entity.AkugyoEntity;
import com.shioh.sengoku.entity.GoryoEntity;
import com.shioh.sengoku.entity.KamiikeHimeEntity;
import com.shioh.sengoku.entity.KojinEntity;
import com.shioh.sengoku.entity.NingyoEntity;
import com.shioh.sengoku.entity.ai.WeaponBlockGoal;
import com.shioh.sengoku.item.SweeplessItem;
import com.shioh.sengoku.item.TantoItem;
import com.shioh.sengoku.registry.ParticleRegistry;
import com.shioh.sengoku.registry.SoundRegistry;
import com.shioh.sengoku.system.BloodSprayManager;
import com.shioh.sengoku.system.StealthCritCooldownManager;
import com.shioh.sengoku.util.PlayerNoiseTracker;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.animal.equine.SkeletonHorse;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
import net.minecraft.world.entity.monster.skeleton.WitherSkeleton;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public class MeleeWeaponHitMixin {
   @Unique
   private static final Identifier TANTO_ONESHOT_ADVANCEMENT = Identifier.fromNamespaceAndPath("sengoku", "tanto_stealth_oneshot");
   @Unique
   private static final String TANTO_ONESHOT_CRITERION = "one_shot_with_tanto_stealth";
   @Unique
   private static final ThreadLocal<Boolean> sengoku$hurtReentrant = ThreadLocal.withInitial(() -> false);
   @Unique
   private static final ThreadLocal<Integer> sengoku$skipReturnEffectsCount = ThreadLocal.withInitial(() -> 0);

   @Unique
   private static boolean sengoku$isWeaponBlockItem(ItemStack stack) {
      return !stack.isEmpty() && (stack.is(ItemTags.SWORDS) || stack.is(ItemTags.AXES) || stack.getItem() instanceof SweeplessItem);
   }

   @Unique
   private static boolean sengoku$isPlayerWeaponGuarding(Player player) {
      if (player == null) {
         return false;
      }

      ItemStack useItem = player.getUseItem();
      return !useItem.isEmpty() && sengoku$isWeaponBlockItem(useItem) ? true : player.isUsingItem() && sengoku$isWeaponBlockItem(player.getMainHandItem());
   }

   @Unique
   private static void sengoku$awardAdvancement(ServerPlayer player, Identifier advancementId, String criterion) {
      AdvancementHolder holder = player.level().getServer().getAdvancements().get(advancementId);
      if (holder != null) {
         player.getAdvancements().award(holder, criterion);
      }
   }

   @Inject(method = "hurtServer", at = @At("HEAD"), cancellable = true)
   private void onEntityHurt(ServerLevel level, DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
      LivingEntity self = (LivingEntity)(Object)this;
      if (!self.level().isClientSide()) {
         Entity attacker = source.getDirectEntity();
         Entity trueAttacker = source.getEntity();
         Player playerAttacker = null;
         if (trueAttacker instanceof Player) {
            playerAttacker = (Player)trueAttacker;
         } else if (attacker instanceof Player) {
            playerAttacker = (Player)attacker;
         }

         boolean playerWasNoisyBeforeAttack = false;
         if (playerAttacker != null) {
            try {
               playerWasNoisyBeforeAttack = PlayerNoiseTracker.getInstance().isNoisy(playerAttacker);
            } catch (Throwable var102) {
            }

            try {
               PlayerNoiseTracker.getInstance().addNoise(playerAttacker, 2.5F);
            } catch (Throwable var101) {
            }

            try {
               if (playerAttacker.isInvisible()) {
                  try {
                     playerAttacker.removeEffect(MobEffects.INVISIBILITY);
                  } catch (Throwable var99) {
                  }

                  try {
                     playerAttacker.setInvisible(false);
                  } catch (Throwable var98) {
                  }
               }
            } catch (Throwable var100) {
            }
         }

         if (!sengoku$hurtReentrant.get()) {
            Vec3 hitPos = self.position().add(0.0, self.getBbHeight() * 0.5, 0.0);
            Vec3 attackDirection;
            if (attacker instanceof LivingEntity livingAttacker) {
               attackDirection = livingAttacker.getLookAngle();
            } else {
               double rx = level.random.nextDouble() - 0.5;
               double ry = 0.2 + level.random.nextDouble() * 0.6;
               double rz = level.random.nextDouble() - 0.5;
               attackDirection = new Vec3(rx, ry, rz).normalize();
            }

            boolean allowBlood = true;
            if (self instanceof Skeleton || self instanceof WitherSkeleton || self instanceof SkeletonHorse || self instanceof IronGolem) {
               allowBlood = false;
            }

            try {
               if (self.getClass().getName().equals("com.shioh.sengoku.entity.GoryoEntity") || self instanceof GoryoEntity) {
                  allowBlood = false;
               }

               if (self.getClass().getName().equals("com.shioh.sengoku.entity.KojinEntity") || self instanceof KojinEntity) {
                  allowBlood = false;
               }

               if (self.getClass().getName().equals("com.shioh.sengoku.entity.NingyoEntity") || self instanceof NingyoEntity) {
                  allowBlood = false;
               }

               if (self.getClass().getName().equals("com.shioh.sengoku.entity.KamiikeHimeEntity") || self instanceof KamiikeHimeEntity) {
                  allowBlood = false;
               }

               if (self.getClass().getName().equals("com.shioh.sengoku.entity.AkugyoEntity") || self instanceof AkugyoEntity) {
                  allowBlood = false;
               }
            } catch (Throwable var107) {
            }

            if (self instanceof Player tp && (tp.isBlocking() || sengoku$isPlayerWeaponGuarding(tp))) {
               allowBlood = false;
            }

            boolean mobWeaponGuarding = self instanceof Mob mobTarget && WeaponBlockGoal.isCurrentlyBlocking(mobTarget);
            if (mobWeaponGuarding) {
               allowBlood = false;
            }

            boolean appliedCustom = false;

            try {
               if (self instanceof Mob mobTarget && attacker instanceof LivingEntity livingAttacker && attacker == source.getDirectEntity()) {
                  ItemStack punishWeapon = livingAttacker.getMainHandItem();
                  if ((livingAttacker instanceof Player || this.isMeleeWeapon(punishWeapon)) && WeaponBlockGoal.consumeBrokenPoisePunish(mobTarget)) {
                     float criticalDamage = amount * 1.75F;

                     try {
                        level.sendParticles(ParticleTypes.CRIT, hitPos.x, hitPos.y + 0.8, hitPos.z, 24, 0.45, 0.35, 0.45, 0.06);
                        level.playSound(
                           null,
                           hitPos.x,
                           hitPos.y,
                           hitPos.z,
                           SoundEvents.PLAYER_ATTACK_CRIT,
                           SoundSource.PLAYERS,
                           1.0F,
                           0.95F + level.random.nextFloat() * 0.1F
                        );
                     } catch (Throwable var97) {
                     }

                     if (allowBlood) {
                        try {
                           this.spawnBloodSpray(level, hitPos, attackDirection, criticalDamage);
                        } catch (Throwable var96) {
                        }
                     }

                     sengoku$skipUpcomingReturnEffects(2);
                     sengoku$hurtReentrant.set(true);

                     try {
                        boolean result = ((LivingEntity)(Object)this).hurtServer(level, source, criticalDamage);
                        cir.setReturnValue(result);
                     } finally {
                        sengoku$hurtReentrant.set(false);
                     }

                     appliedCustom = true;
                  }
               }

               if (appliedCustom) {
                  return;
               }

               try {
                  if (playerAttacker != null && attacker instanceof LivingEntity livingAttacker) {
                     ItemStack held = livingAttacker.getMainHandItem();
                     if (held.getItem() instanceof TantoItem) {
                        TagKey<EntityType<?>> tag = TagKey.create(
                           Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath("minecraft", "one_shottable_from_tanto")
                        );
                        if (self.getType().builtInRegistryHolder().is(tag)) {
                           boolean noisyBefore = playerWasNoisyBeforeAttack;
                           boolean mobHasDetected = false;
                           if (self instanceof Mob && playerAttacker != null) {
                              Mob mobCheck = (Mob)self;
                              mobHasDetected = mobCheck.getTarget() == playerAttacker || mobCheck.getLastHurtByMob() == playerAttacker;
                           }

                           if (!noisyBefore && !mobHasDetected) {
                              boolean allowedByCooldown = true;
                              long cooldownTicks = 100L;
                              if (held.getItem() instanceof TantoItem tantoItem) {
                                 cooldownTicks = tantoItem.getStealthOneShotCooldownTicks();
                              }

                              try {
                                 if (playerAttacker != null) {
                                    allowedByCooldown = StealthCritCooldownManager.getInstance().tryConsume(playerAttacker, self, cooldownTicks);
                                 }
                              } catch (Throwable var94) {
                              }

                              if (allowedByCooldown) {
                                 float newAmount = self.getHealth() + 1.0F;

                                 try {
                                    if (playerAttacker instanceof ServerPlayer spAtk) {
                                       ItemStack heldStack = livingAttacker.getMainHandItem();
                                       if (!heldStack.isEmpty()) {
                                          spAtk.getCooldowns().addCooldown(heldStack, (int)cooldownTicks);
                                       }
                                    }
                                 } catch (Throwable var93) {
                                 }

                                 try {
                                    if (level != null) {
                                       float pitch = 0.95F + level.random.nextFloat() * 0.1F;
                                       level.playSound(null, hitPos.x, hitPos.y, hitPos.z, SoundRegistry.BACKSTAB, SoundSource.PLAYERS, 1.0F, pitch);
                                       long seed = level.getRandom().nextLong();
                                       Holder<SoundEvent> holder = Holder.direct(SoundRegistry.BACKSTAB);
                                       ClientboundSoundPacket pktPlayers = new ClientboundSoundPacket(
                                          holder, SoundSource.PLAYERS, hitPos.x, hitPos.y, hitPos.z, 1.0F, pitch, seed
                                       );

                                       for (Player p : level.getEntitiesOfClass(
                                          Player.class, ((Entity)self).getBoundingBox().inflate(32.0), px -> !px.isSpectator()
                                       )) {
                                          if (p instanceof ServerPlayer sp) {
                                             try {
                                                sp.connection.send(pktPlayers);
                                             } catch (Throwable var92) {
                                             }
                                          }
                                       }

                                       if (playerAttacker instanceof ServerPlayer spAtk) {
                                          try {
                                             spAtk.connection.send(pktPlayers);
                                          } catch (Throwable var91) {
                                          }
                                       }
                                    }
                                 } catch (Throwable var104) {
                                 }

                                 this.applyStealthCritEffects(level, self, hitPos, attackDirection, newAmount, allowBlood, false);
                                 sengoku$skipUpcomingReturnEffects(2);
                                 sengoku$hurtReentrant.set(true);

                                 try {
                                    boolean result = ((LivingEntity)(Object)this).hurtServer(level, source, newAmount);
                                    if (result && !self.isAlive() && playerAttacker instanceof ServerPlayer spAtk) {
                                       sengoku$awardAdvancement(spAtk, TANTO_ONESHOT_ADVANCEMENT, "one_shot_with_tanto_stealth");
                                    }

                                    cir.setReturnValue(result);
                                 } finally {
                                    sengoku$hurtReentrant.set(false);
                                 }

                                 appliedCustom = true;
                              }
                           }
                        }
                     }
                  }
               } catch (Throwable var105) {
               }

               if (playerAttacker != null && self instanceof Mob && attacker instanceof LivingEntity) {
                  Mob mobTarget = (Mob)self;
                  boolean noisy = playerWasNoisyBeforeAttack;
                  boolean hasDetected = mobTarget.getTarget() == playerAttacker || mobTarget.getLastHurtByMob() == playerAttacker;
                  if (!mobWeaponGuarding && !noisy && !hasDetected) {
                     boolean allowed = StealthCritCooldownManager.getInstance().tryConsume(playerAttacker, mobTarget, 200L);
                     if (allowed) {
                        float critMultiplier = 1.5F;
                        float newAmount = amount * critMultiplier;
                        this.applyStealthCritEffects(level, self, hitPos, attackDirection, newAmount, allowBlood, true);
                        sengoku$skipUpcomingReturnEffects(2);
                        sengoku$hurtReentrant.set(true);

                        try {
                           boolean result = ((LivingEntity)(Object)this).hurtServer(level, source, newAmount);
                           cir.setReturnValue(result);
                        } finally {
                           sengoku$hurtReentrant.set(false);
                        }

                        appliedCustom = true;
                     }
                  }
               }
            } catch (Throwable var106) {
            }

            if (!appliedCustom) {
               ;
            }
         }
      }
   }

   @Inject(method = "hurtServer", at = @At("RETURN"))
   private void sengoku$playConfirmedHitEffects(ServerLevel level, DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
      LivingEntity self = (LivingEntity)(Object)this;
      if (!self.level().isClientSide()) {
         if (!sengoku$consumeSkippedReturnEffect()) {
            if (cir.getReturnValueZ()) {
               Entity attacker = source.getDirectEntity();
               Vec3 hitPos = self.position().add(0.0, self.getBbHeight() * 0.5, 0.0);
               Vec3 attackDirection = sengoku$resolveAttackDirection(level, attacker);
               boolean mobWeaponGuarding = self instanceof Mob mobTarget && WeaponBlockGoal.isCurrentlyBlocking(mobTarget);
               boolean blocked = false;
               if (self instanceof Player player) {
                  blocked = player.isBlocking() || sengoku$isPlayerWeaponGuarding(player);
               }

               if (this.sengoku$shouldAllowBlood(self, mobWeaponGuarding, blocked)) {
                  this.spawnBloodSpray(level, hitPos, attackDirection, amount);

                  try {
                     float currentHealth = self.getHealth();
                     if (amount >= currentHealth) {
                        int duration = Math.min(6, 1 + (int)Math.ceil(amount * 1.0));
                        BloodSprayManager.startSpray(level, hitPos, duration, amount);
                     }
                  } catch (Throwable var14) {
                  }
               }

               if (attacker instanceof LivingEntity livingAttacker) {
                  ItemStack var18 = livingAttacker.getMainHandItem();
                  boolean melee = this.isMeleeWeapon(var18);
                  if (!melee) {
                     var18 = livingAttacker.getOffhandItem();
                     melee = this.isMeleeWeapon(var18);
                  }

                  if (melee && !blocked && !mobWeaponGuarding) {
                     level.playSound(
                        null, hitPos.x, hitPos.y, hitPos.z, SoundRegistry.MELEE_WEAPON_HIT, SoundSource.PLAYERS, 0.8F, 0.9F + level.random.nextFloat() * 0.2F
                     );
                  }
               }
            }
         }
      }
   }

   private boolean isMeleeWeapon(ItemStack stack) {
      if (stack.isEmpty()) {
         return false;
      }

      return stack.is(ItemTags.SWORDS)
         || stack.is(ItemTags.AXES)
         || stack.is(ItemTags.HOES)
         || stack.is(ItemTags.PICKAXES)
         || stack.is(ItemTags.SHOVELS)
         || stack.getItem() instanceof SweeplessItem
         || stack.has(DataComponents.TOOL)
         || stack.has(DataComponents.WEAPON);
   }

   @Unique
   private void applyStealthCritEffects(
      ServerLevel level, LivingEntity self, Vec3 hitPos, Vec3 attackDirection, float damage, boolean allowBlood, boolean playSound
   ) {
      try {
         if (level != null) {
            level.sendParticles(ParticleTypes.CRIT, hitPos.x, hitPos.y + 0.8, hitPos.z, 24, 0.45, 0.35, 0.45, 0.06);
            if (playSound) {
               level.playSound(null, hitPos.x, hitPos.y, hitPos.z, SoundRegistry.BACKSTAB, SoundSource.PLAYERS, 1.0F, 0.95F + level.random.nextFloat() * 0.1F);
            }
         }
      } catch (Throwable var11) {
      }

      if (allowBlood) {
         try {
            this.spawnBloodSpray(level, hitPos, attackDirection, damage);
            float currentHealth = self.getHealth();
            if (damage >= currentHealth) {
               int duration = Math.min(6, 1 + (int)Math.ceil(damage * 1.0));
               BloodSprayManager.startSpray(level, hitPos, duration, damage);
            }
         } catch (Throwable var10) {
         }
      }
   }

   @Unique
   private static void sengoku$skipUpcomingReturnEffects(int count) {
      if (count > 0) {
         sengoku$skipReturnEffectsCount.set(sengoku$skipReturnEffectsCount.get() + count);
      }
   }

   @Unique
   private static boolean sengoku$consumeSkippedReturnEffect() {
      int remaining = sengoku$skipReturnEffectsCount.get();
      if (remaining <= 0) {
         return false;
      }

      if (--remaining <= 0) {
         sengoku$skipReturnEffectsCount.remove();
      } else {
         sengoku$skipReturnEffectsCount.set(remaining);
      }

      return true;
   }

   @Unique
   private static Vec3 sengoku$resolveAttackDirection(ServerLevel level, Entity attacker) {
      if (attacker instanceof LivingEntity livingAttacker) {
         return livingAttacker.getLookAngle();
      } else {
         double rx = level.random.nextDouble() - 0.5;
         double ry = 0.2 + level.random.nextDouble() * 0.6;
         double rz = level.random.nextDouble() - 0.5;
         return new Vec3(rx, ry, rz).normalize();
      }
   }

   @Unique
   private boolean sengoku$shouldAllowBlood(LivingEntity self, boolean mobWeaponGuarding, boolean blocked) {
      boolean allowBlood = true;
      if (self instanceof Skeleton || self instanceof WitherSkeleton || self instanceof SkeletonHorse || self instanceof IronGolem) {
         allowBlood = false;
      }

      try {
         if (self.getClass().getName().equals("com.shioh.sengoku.entity.GoryoEntity") || self instanceof GoryoEntity) {
            allowBlood = false;
         }

         if (self.getClass().getName().equals("com.shioh.sengoku.entity.KojinEntity") || self instanceof KojinEntity) {
            allowBlood = false;
         }

         if (self.getClass().getName().equals("com.shioh.sengoku.entity.NingyoEntity") || self instanceof NingyoEntity) {
            allowBlood = false;
         }

         if (self.getClass().getName().equals("com.shioh.sengoku.entity.KamiikeHimeEntity") || self instanceof KamiikeHimeEntity) {
            allowBlood = false;
         }

         if (self.getClass().getName().equals("com.shioh.sengoku.entity.AkugyoEntity") || self instanceof AkugyoEntity) {
            allowBlood = false;
         }
      } catch (Throwable var6) {
      }

      return allowBlood && !blocked && !mobWeaponGuarding;
   }

   private void spawnBloodSpray(ServerLevel level, Vec3 hitPos, Vec3 attackDirection, float damage) {
      int fastCount = Math.min(400, Math.max(12, (int)Math.ceil(damage * 12.0)));
      double fastPosSpread = 0.02;
      double fastSpeed = 0.25 + Math.min(2.0, damage * 0.18);
      level.sendParticles(ParticleRegistry.BLOOD_PARTICLE, hitPos.x, hitPos.y, hitPos.z, fastCount, fastPosSpread, fastPosSpread, fastPosSpread, fastSpeed);
      int slowCount = Math.min(120, Math.max(6, (int)Math.ceil(damage * 3.5)));
      double slowPosSpread = 0.03;
      double slowSpeed = 0.08 + Math.min(0.8, damage * 0.06);
      level.sendParticles(ParticleRegistry.BLOOD_PARTICLE, hitPos.x, hitPos.y, hitPos.z, slowCount, slowPosSpread, slowPosSpread, slowPosSpread, slowSpeed);
      int splatterCount = Math.min(40, Math.max(2, (int)Math.ceil(damage * 1.2)));
      if (splatterCount > 0) {
         level.sendParticles(ParticleRegistry.BLOOD_PARTICLE, hitPos.x, hitPos.y - 0.1, hitPos.z, splatterCount, 0.12, 0.02, 0.12, 0.01);
      }
   }
}
