package com.shioh.sengoku.entity.ai;

import net.minecraft.tags.ItemTags;
import com.shioh.sengoku.entity.SengokuBlockingPoseEntity;
import com.shioh.sengoku.entity.WarlordEntity;
import com.shioh.sengoku.registry.ParticleRegistry;
import com.shioh.sengoku.registry.SoundRegistry;
import com.shioh.sengoku.system.PostureComponent;
import com.shioh.sengoku.system.PostureHandler;
import com.shioh.sengoku.system.PostureOverrides;
import com.shioh.sengoku.system.WeaponPostureStats;
import java.lang.reflect.Method;
import java.util.EnumSet;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.monster.illager.AbstractIllager;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.phys.Vec3;

public class WeaponBlockGoal extends Goal {
   private final Mob mob;
   private LivingEntity target;
   private int blockDuration = 0;
   private static final int MAX_BLOCK_DURATION = Integer.MAX_VALUE;
   private static final int BLOCK_COOLDOWN = 6;
   private int blockCooldown = 0;
   private static final double BLOCK_RANGE = 4.0;
   private static final Map<Mob, Long> DISABLED_BLOCKING_EXPIRY = new WeakHashMap<>();
   private static final Map<Mob, Long> BLOCK_FATIGUE_EXPIRY = new WeakHashMap<>();
   private static final Map<Mob, Integer> CONSECUTIVE_BLOCKS = new WeakHashMap<>();
   private static final Map<Mob, PostureComponent> MOB_POSTURE = new WeakHashMap<>();
   private static final Map<Mob, Long> RECENT_POISE_BREAK = new WeakHashMap<>();
   private static final Map<Mob, Long> STUNNED_MOBS = new WeakHashMap<>();
   private static final int POSTURE_DAMAGE_PER_BLOCK = 1;
   private static final float POSTURE_DAMAGE_MULTIPLIER = 1.1F;
   private static final int MOB_POSTURE_BREAK_DISABLE = 100;
   private static final int MOB_POSTURE_BREAK_STUN = 40;
   private static final float UNBREAKING_POSTURE_BONUS = 0.12F;
   private static final Identifier BROKEN_POISE_SPEED_MODIFIER_ID = Identifier.fromNamespaceAndPath("sengoku", "broken_poise_speed");
   private static final double BROKEN_POISE_SPEED_REDUCTION = -0.85;
   private static final float HEAVY_HIT_THRESHOLD = 6.0F;
   private static final float MOB_POSTURE_BUFF = 1.35F;
   private static final int MIN_POSTURE_FLOOR = 6;

   private static boolean isDummy(Mob mob) {
      return mob != null && mob.entityTags().contains("dummy");
   }

   public WeaponBlockGoal(Mob mob) {
      this.mob = mob;
      this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
   }

   public boolean canUse() {
      if (this.mob.isPassenger()) {
         return false;
      }

      if (isDummy(this.mob)) {
         return !isPoiseBroken(this.mob);
      }

      if (isBlockingDisabled(this.mob)) {
         return false;
      }

      if (this.blockCooldown > 0) {
         this.blockCooldown--;
         return false;
      }

      LivingEntity target = this.mob.getTarget();
      if (target == null || !target.isAlive()) {
         return false;
      }

      if (target instanceof Villager || target instanceof WanderingTrader) {
         return false;
      }

      if (target instanceof Mob && isCurrentlyBlocking((Mob)target)) {
         return false;
      }

      ItemStack weapon = this.mob.getMainHandItem();
      if (!this.isBlockableWeapon(weapon)) {
         return false;
      }

      double distSq = this.mob.distanceToSqr(target);
      if (distSq > 16.0) {
         return false;
      }

      double dist = Math.sqrt(distSq);
      if (dist < 1.6) {
         return false;
      }

      if (dist <= 2.2 && this.mob.getRandom().nextFloat() < 0.35F * blockChanceMultiplier(this.mob)) {
         return false;
      }

      if (target instanceof Player player) {
         Vec3 playerLook = player.getLookAngle();
         Vec3 toMob = this.mob.position().subtract(player.position()).normalize();
         double dot = playerLook.dot(toMob);
         if (dot > 0.5) {
            float blockChance = distSq < 9.0 ? 0.99F : 0.98F;
            return this.mob.getRandom().nextFloat() < blockChance * blockChanceMultiplier(this.mob);
         }
      }

      if (distSq < 4.0) {
         return this.mob.getRandom().nextFloat() < 0.92F * blockChanceMultiplier(this.mob);
      }

      PostureComponent pcCheck = getOrCreatePosture(this.mob);
      if (pcCheck.isBroken()) {
         return false;
      }

      float outerBlockChance = 0.6F;
      return this.mob.getRandom().nextFloat() < outerBlockChance * blockChanceMultiplier(this.mob);
   }

   public boolean canContinueToUse() {
      if (this.mob.isPassenger()) {
         return false;
      } else if (isDummy(this.mob)) {
         return !isPoiseBroken(this.mob);
      } else if (this.target == null || !this.target.isAlive()) {
         return false;
      } else if (isBlockingDisabled(this.mob)) {
         return false;
      } else if (isPoiseBroken(this.mob)) {
         return false;
      } else if (!this.mob.isUsingItem()) {
         return false;
      } else {
         return !(this.target instanceof Villager) && !(this.target instanceof WanderingTrader) ? this.mob.distanceToSqr(this.target) <= 16.0 : false;
      }
   }

   public void start() {
      if (!this.mob.isPassenger()) {
         if (isDummy(this.mob)) {
            this.target = null;
            this.blockDuration = 0;
            this.mob.startUsingItem(InteractionHand.MAIN_HAND);

            try {
               if (this.isBlockableWeapon(this.mob.getMainHandItem()) && this.mob instanceof SengokuBlockingPoseEntity blockable) {
                  blockable.sengoku$setBlockingPose(true);
               }
            } catch (Throwable var3) {
            }
         } else {
            this.target = this.mob.getTarget();
            this.blockDuration = 0;
            this.mob.startUsingItem(InteractionHand.MAIN_HAND);

            try {
               if (this.isBlockableWeapon(this.mob.getMainHandItem()) && this.mob instanceof SengokuBlockingPoseEntity blockable) {
                  blockable.sengoku$setBlockingPose(true);
               }
            } catch (Throwable var4) {
            }
         }
      }
   }

   public void stop() {
      this.mob.stopUsingItem();
      this.target = null;
      this.blockCooldown = 6;
      this.blockDuration = 0;

      try {
         if (this.mob instanceof SengokuBlockingPoseEntity blockable) {
            blockable.sengoku$setBlockingPose(false);
         }
      } catch (Throwable var3) {
      }
   }

   public void tick() {
      if (this.mob.isPassenger()) {
         this.stop();
      } else if (isDummy(this.mob)) {
         if (!this.mob.isUsingItem()) {
            this.mob.startUsingItem(InteractionHand.MAIN_HAND);
         }

         try {
            this.mob.getNavigation().stop();
         } catch (Throwable var6) {
         }
      } else if (this.target != null) {
         if (!(this.target instanceof Villager) && !(this.target instanceof WanderingTrader)) {
            this.blockDuration++;
            this.mob.getLookControl().setLookAt(this.target, 30.0F, 30.0F);
            double distSq = this.mob.distanceToSqr(this.target);
            if (distSq > 9.6) {
               try {
                  this.mob.getNavigation().moveTo(this.target, 0.45);
               } catch (Throwable var8) {
               }
            }

            if (distSq < 4.0) {
               if (this.mob.getRandom().nextFloat() < 0.8F) {
                  this.mob.getMoveControl().strafe(-0.8F, 0.0F);
               }

               if (this.mob.getRandom().nextFloat() < 0.12F) {
                  float side = this.mob.getRandom().nextBoolean() ? 0.45F : -0.45F;
                  this.mob.getMoveControl().strafe(-0.6F, side);
               }
            } else if (distSq < 9.0 && this.mob.getRandom().nextFloat() < 0.3F) {
               float side = this.mob.getRandom().nextBoolean() ? 0.25F : -0.25F;
               this.mob.getMoveControl().strafe(-0.45F, side);
            }

            int AFK_BREAK_THRESHOLD = 50;
            if (this.blockDuration > 50 && this.blockDuration % 20 == 0) {
               float p = 0.5F;
               if (this.mob.getRandom().nextFloat() < p) {
                  try {
                     disableBlockingFor(this.mob, 6);
                     if (this.target != null) {
                        this.mob.setTarget(this.target);
                     }
                  } catch (Throwable var7) {
                  }
               } else if (this.mob.level() != null) {
                  BLOCK_FATIGUE_EXPIRY.put(this.mob, this.mob.level().getGameTime() + 60L);
               }
            }
         } else {
            this.stop();
         }
      }
   }

   public boolean requiresUpdateEveryTick() {
      return true;
   }

   private boolean isBlockableWeapon(ItemStack stack) {
      return stack.isEmpty()
         ? false
         : (stack.getItem() instanceof SwordItem || stack.is(ItemTags.SWORDS))
            || stack.getItem() instanceof TridentItem
            || stack.getItem().toString().contains("sword")
            || stack.getItem().toString().contains("yari")
            || stack.getItem().toString().contains("kanabo")
            || stack.getItem().toString().contains("tetsubo")
            || stack.getItem().toString().contains("odachi")
            || stack.getItem().toString().contains("katana")
            || stack.getItem().toString().contains("blade");
   }

   public boolean isBlocking() {
      return this.canContinueToUse() && this.blockDuration < Integer.MAX_VALUE;
   }

   public static boolean isCurrentlyBlocking(Mob mob) {
      if (mob == null) {
         return false;
      }

      if (!mob.isUsingItem()) {
         return false;
      }

      if (isBlockingDisabled(mob)) {
         return false;
      }

      if (isPoiseBroken(mob)) {
         return false;
      }

      try {
         LivingEntity target = mob.getTarget();
         if (target != null && target.isAlive()) {
            if (mob.distanceToSqr(target) > 16.0) {
               return false;
            } else {
               ItemStack stack = mob.getMainHandItem();
               if (stack != null && !stack.isEmpty()) {
                  String itemId = stack.getItem().toString().toLowerCase();
                  return (stack.getItem() instanceof SwordItem || stack.is(ItemTags.SWORDS))
                     || stack.getItem() instanceof TridentItem
                     || itemId.contains("sword")
                     || itemId.contains("yari")
                     || itemId.contains("tetsubo")
                     || itemId.contains("kanabo")
                     || itemId.contains("katana")
                     || itemId.contains("blade");
               } else {
                  return false;
               }
            }
         } else {
            return false;
         }
      } catch (Throwable ignored) {
         return false;
      }
   }

   public static void disableBlockingFor(Mob mob, int ticks) {
      if (mob != null && ticks > 0) {
         try {
            if (mob.level() != null) {
               long expiry = mob.level().getGameTime() + ticks;
               DISABLED_BLOCKING_EXPIRY.put(mob, expiry);

               try {
                  mob.stopUsingItem();
               } catch (Throwable var6) {
               }

               try {
                  if (mob instanceof SengokuBlockingPoseEntity blockable) {
                     blockable.sengoku$setBlockingPose(false);
                  }
               } catch (Throwable var5) {
               }
            }
         } catch (Throwable var7) {
         }
      }
   }

   private static void setIllagerWeaponBlocking(Mob mob, boolean v) {
      if (mob != null) {
         try {
            Class<?> cls = mob.getClass();

            try {
               Method m = cls.getMethod("sengoku$setWeaponBlocking", boolean.class);
               m.setAccessible(true);
               m.invoke(mob, v);
               return;
            } catch (NoSuchMethodException var7) {
               try {
                  Method m2 = cls.getMethod("setWeaponBlocking", boolean.class);
                  m2.setAccessible(true);
                  m2.invoke(mob, v);
                  return;
               } catch (NoSuchMethodException var6) {
                  Class<?> sc = AbstractIllager.class;

                  try {
                     Method ms = sc.getMethod("sengoku$setWeaponBlocking", boolean.class);
                     ms.setAccessible(true);
                     ms.invoke(mob, v);
                     return;
                  } catch (NoSuchMethodException var5) {
                  }
               }
            }
         } catch (Throwable var8) {
         }
      }
   }

   public static void onSuccessfulBlock(Mob mob, LivingEntity attacker) {
      if (mob != null) {
         int consecutiveBlocks = CONSECUTIVE_BLOCKS.getOrDefault(mob, 0) + 1;
         CONSECUTIVE_BLOCKS.put(mob, consecutiveBlocks);
         PostureComponent pc = getOrCreatePosture(mob);

         try {
            int scaled = 1;
            if (attacker instanceof LivingEntity livingAttacker) {
               ItemStack weapon = livingAttacker.getMainHandItem();
               float tierMult = computeWeaponTierMultiplier(weapon);
               int unbreaking = 0;
               int est = 0;

               try {
                  est = estimateWeaponDamage(livingAttacker);
               } catch (Throwable var15) {
               }

               if (est <= 0) {
                  try {
                     double atk = livingAttacker.getAttributeValue(Attributes.ATTACK_DAMAGE);
                     est = Math.max(1, (int)Math.round(atk * 1.1F));
                  } catch (Throwable var14) {
                  }
               }

               scaled = Math.max(scaled, est);
               float unbreakingBonus = 1.0F + 0.12F * unbreaking;
               scaled = Math.max(1, Math.round(scaled * tierMult * unbreakingBonus));
               scaled = Math.max(1, Math.round(scaled * PostureHandler.getAttackerPostureDamageMultiplier(livingAttacker)));
            }

            pc.damage(scaled);
            if (mob.entityTags().contains("dummy")) {
               mob.level()
                  .getServer()
                  .getPlayerList()
                  .broadcastSystemMessage(
                     Component.literal("[posture] hit=" + scaled + " remaining=" + pc.getPosture() + "/" + pc.getMaxPosture() + " broken=" + pc.isBroken()),
                     false
                  );
            }
         } catch (Throwable var16) {
         }

         try {
            if (pc.isBroken()) {
               triggerPoiseBreak(mob);
            } else {
               float counterChance = 0.4F;
               int disableTicksMin = 6;
               int disableTicksRange = 3;
               if (mob instanceof WarlordEntity) {
                  counterChance = Math.min(0.95F, 0.7F + Math.max(0, consecutiveBlocks - 1) * 0.15F);
                  disableTicksMin = 10;
                  disableTicksRange = 5;
               }

               if (mob.getRandom().nextFloat() < counterChance) {
                  disableBlockingFor(mob, mob.getRandom().nextInt(disableTicksRange) + disableTicksMin);
                  if (attacker != null) {
                     mob.setTarget(attacker);
                  }

                  try {
                     mob.setAggressive(true);
                  } catch (Throwable var12) {
                  }

                  CONSECUTIVE_BLOCKS.remove(mob);
               } else if (mob.level() != null) {
                  BLOCK_FATIGUE_EXPIRY.put(mob, mob.level().getGameTime() + 15L);
               }
            }
         } catch (Throwable var13) {
         }
      }
   }

   public static void spawnBlockFeedbackParticles(LivingEntity blocker, float amount) {
      if (blocker != null && !blocker.level().isClientSide() && blocker.level() instanceof ServerLevel serverLevel) {
         if (amount >= 6.0F) {
            try {
               serverLevel.sendParticles(
                  ParticleRegistry.BLOCK_PARTICLE, blocker.getX(), blocker.getY() + blocker.getEyeHeight() * 0.5, blocker.getZ(), 1, 0.0, 0.0, 0.0, 0.0
               );
            } catch (Throwable var5) {
            }
         }

         try {
            serverLevel.sendParticles(ParticleRegistry.POSTURE_SPARK, blocker.getX(), blocker.getY() + 1.5, blocker.getZ(), 8, 0.3, 0.3, 0.3, 0.1);
         } catch (Throwable var4) {
         }
      }
   }

   public static void spawnBlockFeedbackParticles(LivingEntity blocker) {
      spawnBlockFeedbackParticles(blocker, 6.0F);
   }

   private static PostureComponent getOrCreatePosture(Mob mob) {
      if (mob == null) {
         return new PostureComponent(mob, 20);
      }

      float armorValue = 0.0F;

      try {
         armorValue = (float)mob.getAttributeValue(Attributes.ARMOR);
      } catch (Throwable var6) {
      }

      int desiredMaxPosture = WeaponPostureStats.getMobMaxPosture(mob.getMainHandItem(), (float)mob.getAttributeValue(Attributes.MAX_HEALTH), armorValue);

      try {
         desiredMaxPosture = Math.round(desiredMaxPosture * 1.35F);
      } catch (Throwable var5) {
      }

      try {
         desiredMaxPosture = PostureOverrides.apply(mob, desiredMaxPosture);
      } catch (Throwable var4) {
      }

      desiredMaxPosture = Math.max(6, Math.min(220, desiredMaxPosture));
      PostureComponent pc = MOB_POSTURE.get(mob);
      if (pc == null) {
         pc = new PostureComponent(mob, desiredMaxPosture);
         MOB_POSTURE.put(mob, pc);
      } else {
         pc.setMaxPosture(desiredMaxPosture);
      }

      return pc;
   }

   public static boolean applyDirectPostureDamage(Mob mob, int amount, LivingEntity attacker) {
      if (mob != null && amount > 0) {
         PostureComponent posture = getOrCreatePosture(mob);
         if (posture.isBroken()) {
            return true;
         }

         try {
            posture.damage(amount);
         } catch (Throwable var5) {
         }

         if (posture.isBroken()) {
            triggerPoiseBreak(mob);
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static boolean consumeBrokenPoisePunish(Mob mob) {
      if (mob == null) {
         return false;
      }

      PostureComponent posture = MOB_POSTURE.get(mob);
      if (posture != null && posture.isBroken()) {
         try {
            posture.restoreToFull();
         } catch (Throwable var3) {
         }

         STUNNED_MOBS.remove(mob);
         RECENT_POISE_BREAK.remove(mob);
         DISABLED_BLOCKING_EXPIRY.remove(mob);
         CONSECUTIVE_BLOCKS.remove(mob);
         syncBrokenPoiseMovementModifier(mob, false);
         return true;
      } else {
         return false;
      }
   }

   private static int estimateWeaponDamage(LivingEntity attacker) {
      if (attacker == null) {
         return 0;
      }

      try {
         ItemStack stack = attacker.getMainHandItem();
         if (stack == null || stack.isEmpty()) {
            return 0;
         }

         try {
            double atk = attacker.getAttributeValue(Attributes.ATTACK_DAMAGE);
            return Math.max(1, (int)Math.round(atk * 1.1F));
         } catch (Throwable var4) {
         }
      } catch (Throwable var5) {
      }

      return 0;
   }

   private static float computeWeaponTierMultiplier(ItemStack stack) {
      if (stack != null && !stack.isEmpty()) {
         float tierMult = resolveAttackerTierMultiplier(stack);
         float typeMult = resolveAttackerTypeMultiplier(stack);
         return tierMult * typeMult;
      } else {
         return 1.0F;
      }
   }

   private static float resolveAttackerTierMultiplier(ItemStack stack) {
      String id;
      try {
         id = stack.getItem().toString().toLowerCase();
      } catch (Throwable e) {
         return 1.0F;
      }

      if (id.contains("wood") || id.contains("wooden")) {
         return 0.8F;
      } else if (id.contains("gold")) {
         return 0.85F;
      } else if (id.contains("stone")) {
         return 1.0F;
      } else if (id.contains("iron")) {
         return 1.15F;
      } else if (id.contains("diamond")) {
         return 1.3F;
      } else {
         return id.contains("netherite") ? 1.4F : 1.0F;
      }
   }

   private static float resolveAttackerTypeMultiplier(ItemStack stack) {
      try {
         float typeBase = WeaponPostureStats.getMaxPosture(stack);
         float swordBaseline = 24.0F;
         return swordBaseline <= 0.0F ? 1.0F : typeBase / swordBaseline;
      } catch (Throwable ignored) {
         return 1.0F;
      }
   }

   public static void resetConsecutiveBlocks(Mob mob) {
      if (mob != null) {
         CONSECUTIVE_BLOCKS.remove(mob);
      }
   }

   public static void markRecentPoiseBreak(Mob mob, int ticks) {
      if (mob != null && ticks > 0) {
         try {
            if (mob.level() != null) {
               RECENT_POISE_BREAK.put(mob, mob.level().getGameTime() + ticks);
            }
         } catch (Throwable var3) {
         }
      }
   }

   public static boolean isRecentPoiseBreak(Mob mob) {
      if (mob == null) {
         return false;
      }

      Long v = RECENT_POISE_BREAK.get(mob);
      if (v == null) {
         return false;
      }

      try {
         long now = mob.level() != null ? mob.level().getGameTime() : 0L;
         if (now > v) {
            RECENT_POISE_BREAK.remove(mob);
            return false;
         } else {
            return true;
         }
      } catch (Throwable ignored) {
         return true;
      }
   }

   public static boolean isStunned(Mob mob) {
      if (mob == null) {
         return false;
      }

      Long expiry = STUNNED_MOBS.get(mob);
      if (expiry == null) {
         return false;
      }

      try {
         long now = mob.level() != null ? mob.level().getGameTime() : 0L;
         if (now > expiry) {
            STUNNED_MOBS.remove(mob);
            return false;
         } else {
            return true;
         }
      } catch (Throwable ignored) {
         return true;
      }
   }

   private static void triggerPoiseBreak(Mob mob) {
      try {
         CONSECUTIVE_BLOCKS.remove(mob);
         disableBlockingFor(mob, 100);
         markRecentPoiseBreak(mob, 100);
         if (mob.level() != null) {
            STUNNED_MOBS.put(mob, mob.level().getGameTime() + 40L);
         }
      } catch (Throwable var6) {
      }

      try {
         if (mob.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.CLOUD, mob.getX(), mob.getY() + 1.0, mob.getZ(), 12, 0.5, 0.8, 0.5, 0.05);
         }
      } catch (Throwable var5) {
      }

      try {
         mob.setAggressive(false);
         mob.setTarget(null);
         mob.getNavigation().stop();
         mob.stopUsingItem();
         if (mob instanceof SengokuBlockingPoseEntity blockable) {
            blockable.sengoku$setBlockingPose(false);
         }
      } catch (Throwable var4) {
      }

      if (mob.level() instanceof ServerLevel serverLevel) {
         serverLevel.playSound(null, mob.blockPosition(), SoundRegistry.POSTURE_BREAK, SoundSource.HOSTILE, 1.0F, 1.0F);
         serverLevel.sendParticles(ParticleTypes.CRIT, mob.getX(), mob.getY() + 1.0, mob.getZ(), 15, 0.8, 0.8, 0.8, 0.2);
      } else {
         try {
            mob.level().playSound(null, mob.blockPosition(), SoundRegistry.POSTURE_BREAK, SoundSource.HOSTILE, 1.0F, 1.0F);
         } catch (Throwable var3) {
         }
      }
   }

   public static boolean isPoiseBroken(Mob mob) {
      if (mob == null) {
         return false;
      }

      PostureComponent posture = MOB_POSTURE.get(mob);
      return posture != null && posture.isBroken();
   }

   public static void tickMobCombatState(Mob mob) {
      if (mob != null) {
         decrementDisableCounter(mob);
         PostureComponent posture = MOB_POSTURE.get(mob);
         if (posture != null) {
            try {
               posture.tick();
            } catch (Throwable var12) {
            }
         }

         boolean broken = posture != null && posture.isBroken();
         if (broken) {
            enforceBrokenPoiseState(mob);
         }

         syncBrokenPoiseMovementModifier(mob, broken);

         try {
            if (broken && mob.level() instanceof ServerLevel serverLevel) {
               long t = mob.level().getGameTime();
               if (t % 6L == 0L) {
                  float r = 1.0F;
                  float g = 1.0F;
                  float b = 1.0F;
                  serverLevel.sendParticles(
                     ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, r, g, b),
                     mob.getX(),
                     mob.getY() + mob.getBbHeight() * 0.75,
                     mob.getZ(),
                     3,
                     mob.getBbWidth() * 0.35,
                     0.12,
                     mob.getBbWidth() * 0.35,
                     0.01
                  );

                  try {
                     serverLevel.sendParticles(
                        ParticleRegistry.POSTURE_SPARK,
                        mob.getX(),
                        mob.getY() + mob.getBbHeight() * 0.75,
                        mob.getZ(),
                        1,
                        mob.getBbWidth() * 0.25,
                        0.08,
                        mob.getBbWidth() * 0.25,
                        0.02
                     );
                  } catch (Throwable var10) {
                  }
               }
            }
         } catch (Throwable var11) {
         }
      }
   }

   private static boolean isBlockingDisabled(Mob mob) {
      if (mob == null) {
         return false;
      }

      Long expiry = DISABLED_BLOCKING_EXPIRY.get(mob);
      if (expiry == null) {
         return false;
      }

      try {
         long now = mob.level() != null ? mob.level().getGameTime() : 0L;
         if (now > expiry) {
            DISABLED_BLOCKING_EXPIRY.remove(mob);
            return false;
         } else {
            return true;
         }
      } catch (Throwable ignored) {
         return expiry != null && expiry > 0L;
      }
   }

   private static void decrementDisableCounter(Mob mob) {
      if (mob != null) {
         long now = mob.level() != null ? mob.level().getGameTime() : 0L;
         Long d = DISABLED_BLOCKING_EXPIRY.get(mob);
         if (d != null && now > d) {
            DISABLED_BLOCKING_EXPIRY.remove(mob);
         }

         Long f = BLOCK_FATIGUE_EXPIRY.get(mob);
         if (f != null && now > f) {
            BLOCK_FATIGUE_EXPIRY.remove(mob);
         }

         Long r = RECENT_POISE_BREAK.get(mob);
         if (r != null && now > r) {
            RECENT_POISE_BREAK.remove(mob);
         }
      }
   }

   private static float blockChanceMultiplier(Mob mob) {
      if (mob == null) {
         return 1.0F;
      }

      Long f = BLOCK_FATIGUE_EXPIRY.get(mob);
      if (f == null) {
         return 1.0F;
      }

      try {
         long now = mob.level() != null ? mob.level().getGameTime() : 0L;
         if (now > f) {
            BLOCK_FATIGUE_EXPIRY.remove(mob);
            return 1.0F;
         } else {
            return 0.75F;
         }
      } catch (Throwable ignored) {
         return 0.75F;
      }
   }

   private static void enforceBrokenPoiseState(Mob mob) {
      try {
         mob.stopUsingItem();
      } catch (Throwable var5) {
      }

      try {
         if (mob instanceof SengokuBlockingPoseEntity blockable) {
            blockable.sengoku$setBlockingPose(false);
         }
      } catch (Throwable var4) {
      }

      try {
         mob.setAggressive(false);
      } catch (Throwable var3) {
      }

      try {
         mob.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 10, 4, false, false, true));
      } catch (Throwable var2) {
      }
   }

   private static void syncBrokenPoiseMovementModifier(Mob mob, boolean broken) {
      try {
         AttributeInstance movementSpeed = mob.getAttribute(Attributes.MOVEMENT_SPEED);
         if (movementSpeed == null) {
            return;
         }

         AttributeModifier existingModifier = movementSpeed.getModifier(BROKEN_POISE_SPEED_MODIFIER_ID);
         if (broken) {
            if (existingModifier == null) {
               movementSpeed.addTransientModifier(new AttributeModifier(BROKEN_POISE_SPEED_MODIFIER_ID, -0.85, Operation.ADD_MULTIPLIED_BASE));
            }
         } else if (existingModifier != null) {
            movementSpeed.removeModifier(BROKEN_POISE_SPEED_MODIFIER_ID);
         }
      } catch (Throwable var4) {
      }
   }
}
