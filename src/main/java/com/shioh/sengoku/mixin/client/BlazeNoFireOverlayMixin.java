package com.shioh.sengoku.mixin.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Blaze;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(EntityRenderer.class)
public class BlazeNoFireOverlayMixin {
   @Inject(method = "extractRenderState", at = @At("TAIL"))
   private void sengoku$removeFireOverlayForBlaze(Entity entity, EntityRenderState state, float partialTicks, CallbackInfo ci) {
      if (entity instanceof Blaze) {
         state.displayFireAnimation = false;
      }
   }
}
