package com.shioh.sengoku.mixin;

import com.shioh.sengoku.entity.EliteMob;
import com.shioh.sengoku.entity.ai.ShinobiAmbushGoal;
import com.shioh.sengoku.entity.ai.ShinobiCombatGoal;
import com.shioh.sengoku.entity.ai.WeaponBlockGoal;
import com.shioh.sengoku.registry.SoundRegistry;
import com.shioh.sengoku.registry.WeaponRegistry;
import com.shioh.sengoku.struct.WeaponType;
import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.illager.Illusioner;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Illusioner.class)
public class IllusionerMixin implements EliteMob {
   @Unique
   private static final String SENGOKU_ELITE_TAG = "sengoku_elite";
   @Unique
   private static final double SENGOKU_ELITE_MAX_HEALTH = 64.0;
   @Unique
   private boolean sengoku$wasCastingLastTick = false;
   @Unique
   private boolean sengoku$eliteFallback = false;
   @Unique
   private boolean sengoku$eliteInitialized = false;

   @Inject(method = "finalizeSpawn", at = @At("TAIL"))
   private void sengoku$finalizeSpawnElite(
      ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason spawnType, SpawnGroupData spawnData, CallbackInfoReturnable<SpawnGroupData> cir
   ) {
   }

   @Inject(method = "registerGoals", at = @At("TAIL"))
   private void addShinobiGoals(CallbackInfo ci) {
      Illusioner self = (Illusioner)(Object)this;
      if (self.getClass() == Illusioner.class) {
         ((MobAccessor)self).getGoalSelector().addGoal(2, new ShinobiCombatGoal(self));
         ((MobAccessor)self).getGoalSelector().addGoal(3, new ShinobiAmbushGoal(self));
      }
   }

   @Inject(method = "aiStep", at = @At("TAIL"))
   private void sengoku$shinobiSpellSmoke(CallbackInfo ci) {
      Illusioner self = (Illusioner)(Object)this;
      if (!self.level().isClientSide() && !this.sengoku$eliteInitialized) {
         this.sengoku$eliteInitialized = true;

         try {
            AttributeInstance followRange = self.getAttribute(Attributes.FOLLOW_RANGE);
            if (followRange != null) {
               followRange.setBaseValue(64.0);
            }
         } catch (Throwable var4) {
         }

         if (self.getAttributeValue(Attributes.MAX_HEALTH) >= 63.9) {
            this.sengoku$setElite(true);
         } else if (!this.sengoku$isElite() && self.entityTags().contains("sengoku_elite")) {
            this.sengoku$setElite(true);
         }
      }

      boolean castingNow = self.isCastingSpell();
      if (castingNow && !this.sengoku$wasCastingLastTick) {
         sengoku$applyAwkwardSplashCloak(self);
      }

      this.sengoku$wasCastingLastTick = castingNow;
   }

   @Inject(method = "getAmbientSound", at = @At("HEAD"), cancellable = true)
   private void sengoku$ambientOnlyInCombat(CallbackInfoReturnable<SoundEvent> cir) {
      Illusioner self = (Illusioner)(Object)this;
      LivingEntity target = self.getTarget();
      if (target == null || !target.isAlive()) {
         cir.setReturnValue(null);
      }
   }

   @Unique
   private static void sengoku$applyAwkwardSplashCloak(Illusioner self) {
      self.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 80, 0, false, true, true));
      self.level()
         .playSound(
            null,
            self.getX(),
            self.getY(),
            self.getZ(),
            SoundEvents.SPLASH_POTION_THROW,
            self.getSoundSource(),
            0.9F,
            0.95F + self.getRandom().nextFloat() * 0.15F
         );
      self.level().playSound(null, self.getX(), self.getY(), self.getZ(), SoundEvents.GENERIC_SPLASH, self.getSoundSource(), 0.8F, 1.05F);
      if (self.level() instanceof ServerLevel serverLevel) {
         serverLevel.sendParticles(ParticleTypes.WITCH, self.getX(), self.getY() + 1.0, self.getZ(), 16, 0.35, 0.45, 0.35, 0.0);
         serverLevel.sendParticles(ParticleTypes.CLOUD, self.getX(), self.getY() + 0.3, self.getZ(), 10, 0.25, 0.1, 0.25, 0.02);
      }
   }

   @Override
   public boolean sengoku$isElite() {
      return this.sengoku$eliteFallback;
   }

   @Override
   public void sengoku$setElite(boolean elite) {
      this.sengoku$eliteFallback = elite;
      if (elite) {
         this.sengoku$applyEliteStats();
      }
   }

   @Unique
   private void sengoku$applyEliteStats() {
      Illusioner self = (Illusioner)(Object)this;

      try {
         AttributeInstance maxHealth = self.getAttribute(Attributes.MAX_HEALTH);
         if (maxHealth != null) {
            maxHealth.setBaseValue(64.0);
            self.setHealth(self.getMaxHealth());
         }
      } catch (Throwable var3) {
      }
   }
}
