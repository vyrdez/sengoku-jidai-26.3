package com.shioh.sengoku.mixin.client;

import com.shioh.sengoku.client.MistFogState;
import com.shioh.sengoku.config.SengokuConfig;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.FogRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Environment(EnvType.CLIENT)
@Mixin(FogRenderer.class)
public class MistFogDistanceMixin {
   @Inject(method = "setupFog", at = @At("RETURN"))
   private void sengoku$mistFog(Camera camera, int viewDistance, DeltaTracker deltaTracker, float f, ClientLevel clientLevel, CallbackInfoReturnable<FogData> cir) {
      if (camera != null && MistFogState.mistStrength > 0.001F) {
         float maxDist = (float)(viewDistance * 16);
         float fogStart = Mth.lerp(MistFogState.mistStrength, maxDist, 16.0F);
         float fogEnd = Mth.lerp(MistFogState.mistStrength, maxDist * 0.95F, 35.0F);
         FogData data = cir.getReturnValue();
         if (data != null) {
            data.environmentalStart = fogStart;
            data.environmentalEnd = fogEnd;
            data.renderDistanceStart = fogStart;
            data.renderDistanceEnd = fogEnd;
         }
      }
   }
}
