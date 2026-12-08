package com.shioh.sengoku.mixin;

import com.shioh.sengoku.entity.ai.AdvancedMeleeAttackGoal;
import com.shioh.sengoku.entity.ai.WeaponBlockGoal;
import com.shioh.sengoku.registry.SoundRegistry;
import java.lang.reflect.Field;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.entity.monster.illager.Vindicator;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Vindicator.class)
public abstract class VindicatorCombatMixin {
   @Inject(method = "registerGoals", at = @At("TAIL"))
   private void sengoku$injectWeaponBlockGoal(CallbackInfo ci) {
      try {
         Vindicator self = (Vindicator)(Object)this;
         if (self.getClass() != Vindicator.class) {
            return;
         }

         try {
            Field f = Mob.class.getDeclaredField("goalSelector");
            f.setAccessible(true);
            GoalSelector selector = (GoalSelector)f.get(self);
            selector.addGoal(1, new WeaponBlockGoal(self));
            selector.addGoal(2, new AdvancedMeleeAttackGoal(self, 1.0, false));
         } catch (Throwable var5) {
         }
      } catch (Throwable var6) {
      }
   }

   @Inject(method = "hurtServer", at = @At("HEAD"), cancellable = true, require = 0)
   private void sengoku$weaponBlockHurt(ServerLevel level, DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
      Vindicator self = (Vindicator)(Object)this;
      if (self.getClass() == Vindicator.class) {
         if (WeaponBlockGoal.isCurrentlyBlocking(self)) {
            try {
               self.playSound(amount >= 6.0F ? SoundRegistry.PARTIAL_PARRY : SoundRegistry.WEAPON_PARRY, 1.0F, 0.8F + self.getRandom().nextFloat() * 0.4F);
            } catch (Throwable var9) {
            }

            WeaponBlockGoal.spawnBlockFeedbackParticles(self);
            Entity attackerE = source.getEntity();
            if (!self.level().isClientSide() && attackerE instanceof LivingEntity attacker) {
               Vec3 dir = self.position().subtract(attacker.position()).normalize();
               self.setDeltaMovement(self.getDeltaMovement().add(dir.scale(0.25)));
               self.syncVelocity = true;
            }

            try {
               WeaponBlockGoal.onSuccessfulBlock(self, attackerE instanceof LivingEntity ? (LivingEntity)attackerE : null);
            } catch (Throwable var8) {
            }

            cir.setReturnValue(false);
         }
      }
   }
}
