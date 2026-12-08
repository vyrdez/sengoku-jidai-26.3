package com.shioh.sengoku.mixin.client;

import com.shioh.sengoku.entity.ai.WeaponBlockGoal;
import java.lang.reflect.Method;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.entity.monster.illager.AbstractIllager;
import net.minecraft.world.entity.monster.illager.AbstractIllager.IllagerArmPose;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Environment(EnvType.CLIENT)
@Mixin(AbstractIllager.class)
public abstract class AbstractIllagerBlockingPoseMixin {
   @Inject(method = "getArmPose", at = @At("HEAD"), cancellable = true)
   private void sengoku$forceCrossbowWhenBlocking(CallbackInfoReturnable<IllagerArmPose> cir) {
      try {
         AbstractIllager self = (AbstractIllager)(Object)this;
         boolean blocking = false;

         try {
            Method m = self.getClass().getMethod("sengoku$isWeaponBlocking");
            m.setAccessible(true);
            Object o = m.invoke(self);
            if (o instanceof Boolean && (Boolean)o) {
               blocking = true;
            }
         } catch (Throwable var7) {
         }

         if (!blocking) {
            try {
               blocking = WeaponBlockGoal.isCurrentlyBlocking(self);
            } catch (Throwable var6) {
            }
         }

         if (blocking) {
         }
      } catch (Throwable var8) {
      }
   }
}
