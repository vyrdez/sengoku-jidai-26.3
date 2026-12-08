package com.shioh.sengoku.mixin.client;

import com.shioh.sengoku.client.renderer.IllagerEliteStateHolder;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.IllagerRenderer;
import net.minecraft.client.renderer.entity.state.IllagerRenderState;
import net.minecraft.world.entity.monster.illager.AbstractIllager;
import net.minecraft.world.entity.monster.illager.Vindicator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(IllagerRenderer.class)
public class VindicatorAlwaysShowWeaponMixin {
   @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/monster/illager/AbstractIllager;Lnet/minecraft/client/renderer/entity/state/IllagerRenderState;F)V", at = @At("TAIL"))
   private void sengoku$showWeaponWhenUsing(AbstractIllager entity, IllagerRenderState state, float partialTicks, CallbackInfo ci) {
      if (entity.isUsingItem()) {
         state.isAggressive = true;
      }
      boolean isElite = entity instanceof Vindicator && entity.getMaxHealth() >= 48.0F;
      if (isElite) {
         IllagerEliteStateHolder.ELITE_STATES.add(state);
      } else {
         IllagerEliteStateHolder.ELITE_STATES.remove(state);
      }
   }
}
