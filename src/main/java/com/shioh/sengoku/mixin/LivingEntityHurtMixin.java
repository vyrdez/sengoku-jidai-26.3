package com.shioh.sengoku.mixin;

import com.shioh.sengoku.util.HurtTracker;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityHurtMixin {
   @Inject(method = "hurtServer", at = @At("HEAD"))
   private void sengoku$recordHurt(net.minecraft.server.level.ServerLevel serverLevel, DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
      try {
         if (!((Object)this instanceof Mob)) {
            return;
         }

         if (source.getEntity() instanceof Player p) {
            Mob mob = (Mob)(Object)this;

            try {
               if (mob.level().isClientSide()) {
                  return;
               }

               HurtTracker.record(mob.getUUID(), p.getUUID(), mob.level().getGameTime());

               try {
                  mob.addTag("sengoku_recently_hurt");
               } catch (Throwable var8) {
               }
            } catch (Throwable var9) {
            }
         }
      } catch (Throwable var10) {
      }
   }
}
