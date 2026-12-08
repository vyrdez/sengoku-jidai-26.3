package com.shioh.sengoku.mixin;

import com.shioh.sengoku.entity.ai.WeaponBlockGoal;
import com.shioh.sengoku.registry.SoundRegistry;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.illager.Illusioner;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class IllusionerHurtMixin {
   @Inject(method = "hurtServer", at = @At("HEAD"), cancellable = true)
   private void sengoku$onHurt(ServerLevel level, DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
      if ((Object)this instanceof Illusioner self) {
         try {
            Entity attacker = source.getEntity();
            if (attacker instanceof Projectile ppe && ppe.getOwner() != null) {
               attacker = ppe.getOwner();
            }
            if (attacker instanceof LivingEntity la) {
               self.setTarget(la);
            }
         } catch (Throwable ignored) {
         }

         if (WeaponBlockGoal.isCurrentlyBlocking(self)) {
            try {
               self.playSound(
                  amount >= 6.0F ? SoundRegistry.PARTIAL_PARRY : SoundRegistry.WEAPON_PARRY,
                  1.0F,
                  0.8F + self.getRandom().nextFloat() * 0.4F
               );
            } catch (Throwable ignored) {
            }

            WeaponBlockGoal.spawnBlockFeedbackParticles(self);
            Entity blockAttacker = source.getEntity();
            if (!self.level().isClientSide() && blockAttacker instanceof LivingEntity livingAttacker) {
               Vec3 dir = self.position().subtract(livingAttacker.position()).normalize();
               self.setDeltaMovement(self.getDeltaMovement().add(dir.scale(0.25)));
               self.syncVelocity = true;
            }

            try {
               WeaponBlockGoal.onSuccessfulBlock(self, blockAttacker instanceof LivingEntity la ? la : null);
            } catch (Throwable ignored) {
            }

            cir.setReturnValue(false);
         }
      }
   }
}
