package com.shioh.sengoku.mixin;

import com.shioh.sengoku.entity.EliteMob;
import net.minecraft.world.entity.monster.illager.Illusioner;
import net.minecraft.world.entity.monster.illager.SpellcasterIllager;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SpellcasterIllager.class)
public abstract class IllusionerSaveMixin {
   @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
   private void sengoku$saveElite(ValueOutput tag, CallbackInfo ci) {
      if ((Object)this instanceof Illusioner && this instanceof EliteMob elite) {
         tag.putBoolean("Elite", elite.sengoku$isElite());
      }
   }

   @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
   private void sengoku$readElite(ValueInput tag, CallbackInfo ci) {
      if ((Object)this instanceof Illusioner && this instanceof EliteMob elite) {
         elite.sengoku$setElite(tag.getBooleanOr("Elite", false));
      }
   }
}
