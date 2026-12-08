package com.shioh.sengoku.mixin.client;

import com.shioh.sengoku.client.renderer.IllagerEliteStateHolder;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.VindicatorRenderer;
import net.minecraft.client.renderer.entity.state.IllagerRenderState;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Environment(EnvType.CLIENT)
@Mixin(VindicatorRenderer.class)
public class VindicatorRendererMixin {
   private static final Identifier SENGOKU_VINDICATOR_ELITE_TEX = Identifier.fromNamespaceAndPath("sengoku", "textures/entity/vindicator_elite.png");

   @Inject(
      method = "getTextureLocation(Lnet/minecraft/client/renderer/entity/state/IllagerRenderState;)Lnet/minecraft/resources/Identifier;",
      at = @At("HEAD"),
      cancellable = true
   )
   private void getTextureLocation(IllagerRenderState state, CallbackInfoReturnable<Identifier> cir) {
      if (IllagerEliteStateHolder.ELITE_STATES.contains(state)) {
         cir.setReturnValue(SENGOKU_VINDICATOR_ELITE_TEX);
      }
   }
}
