package com.shioh.sengoku.mixin.client;

import com.shioh.sengoku.client.renderer.IllagerEliteStateHolder;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.IllusionerRenderer;
import net.minecraft.client.renderer.entity.state.IllusionerRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.monster.illager.Illusioner;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Environment(EnvType.CLIENT)
@Mixin(IllusionerRenderer.class)
public class IllusionerRendererMixin {
   private static final Identifier SENGOKU_ILLUSIONER_ELITE_TEX = Identifier.fromNamespaceAndPath("sengoku", "textures/entity/illusioner_elite.png");

   @Inject(
      method = "extractRenderState(Lnet/minecraft/world/entity/monster/illager/Illusioner;Lnet/minecraft/client/renderer/entity/state/IllusionerRenderState;F)V",
      at = @At("TAIL")
   )
   private void sengoku$extractEliteState(Illusioner illusioner, IllusionerRenderState state, float partialTick, CallbackInfo ci) {
      if (illusioner.getMaxHealth() >= 64.0F) {
         IllagerEliteStateHolder.ELITE_STATES.add(state);
      } else {
         IllagerEliteStateHolder.ELITE_STATES.remove(state);
      }
   }

   @Inject(
      method = "getTextureLocation(Lnet/minecraft/client/renderer/entity/state/IllusionerRenderState;)Lnet/minecraft/resources/Identifier;",
      at = @At("HEAD"),
      cancellable = true
   )
   private void getTextureLocation(IllusionerRenderState state, CallbackInfoReturnable<Identifier> cir) {
      if (IllagerEliteStateHolder.ELITE_STATES.contains(state)) {
         cir.setReturnValue(SENGOKU_ILLUSIONER_ELITE_TEX);
      }
   }
}
