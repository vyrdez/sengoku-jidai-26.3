package com.shioh.sengoku.mixin.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.FogRenderer;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Environment(EnvType.CLIENT)
@Mixin(FogRenderer.class)
public class EndDragonNoFogMixin {
   @Inject(method = "setupFog", at = @At("RETURN"))
   private void sengoku$disableEndDragonFog(Camera camera, int viewDistance, DeltaTracker deltaTracker, float f, ClientLevel clientLevel, CallbackInfoReturnable<FogData> cir) {
      if (camera != null && clientLevel != null && clientLevel.dimension().equals(Level.END) && com.shioh.sengoku.sengokuClient.isEndDragonAlive()) {
         FogData data = cir.getReturnValue();
         if (data != null) {
            data.environmentalStart = 1000000.0F;
            data.environmentalEnd = 1000100.0F;
            data.renderDistanceStart = 1000000.0F;
            data.renderDistanceEnd = 1000100.0F;
         }
      }
   }
}
