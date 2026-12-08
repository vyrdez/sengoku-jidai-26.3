package com.shioh.sengoku.mixin;

import com.shioh.sengoku.entity.WarlordEntity;
import com.shioh.sengoku.entity.ai.WeaponBlockGoal;
import com.shioh.sengoku.registry.SoundRegistry;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.illager.Vindicator;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityVindicatorParryMixin {
   @Inject(method = "hurtServer", at = @At("HEAD"), cancellable = true)
   private void sengoku$vindicatorParry(ServerLevel level, DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
      LivingEntity self = (LivingEntity)(Object)this;
      if (!(self instanceof WarlordEntity)) {
         if (self instanceof Vindicator vind) {
            if (vind.getClass() == Vindicator.class) {
               if (WeaponBlockGoal.isCurrentlyBlocking(vind)) {
                  try {
                     self.playSound(amount >= 6.0F ? SoundRegistry.PARTIAL_PARRY : SoundRegistry.WEAPON_PARRY, 1.0F, 0.8F + self.getRandom().nextFloat() * 0.4F);
                  } catch (Throwable var10) {
                  }

                  WeaponBlockGoal.spawnBlockFeedbackParticles(self);
                  WeaponBlockGoal.spawnBlockFeedbackParticles(self, amount);
                  Entity attackerE = source.getEntity();
                  if (!vind.level().isClientSide() && attackerE instanceof LivingEntity attacker) {
                     Vec3 dir = vind.position().subtract(attacker.position()).normalize();
                     vind.setDeltaMovement(vind.getDeltaMovement().add(dir.scale(0.25)));
                     vind.syncVelocity = true;
                  }

                  try {
                     WeaponBlockGoal.onSuccessfulBlock(vind, attackerE instanceof LivingEntity ? (LivingEntity)attackerE : null);
                  } catch (Throwable var9) {
                  }

                  cir.setReturnValue(false);
               }
            }
         }
      }
   }
}
