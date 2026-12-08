package com.shioh.sengoku.mixin;

import com.shioh.sengoku.registry.SoundRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Giant;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class GiantFootstepMixin {
   private BlockPos lastStepPos = null;
   private int tickCooldown = 0;

   @Inject(method = "tick", at = @At("TAIL"))
   private void playGiantFootstep(CallbackInfo ci) {
      if ((Object)this instanceof Giant giant) {
         Level world = giant.level();
         if (!world.isClientSide()) {
            if (this.tickCooldown > 0) {
               this.tickCooldown--;
            }

            BlockPos currentPos = giant.blockPosition();
            if ((this.lastStepPos == null || !currentPos.equals(this.lastStepPos)) && this.tickCooldown <= 0) {
               world.playSound(null, giant.getX(), giant.getY(), giant.getZ(), SoundRegistry.GIANT_FOOTSTEPS, SoundSource.HOSTILE, 3.0F, 1.0F);
               this.lastStepPos = currentPos;
               this.tickCooldown = 10;
            }
         }
      }
   }
}
