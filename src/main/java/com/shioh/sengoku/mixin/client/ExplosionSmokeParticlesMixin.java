package com.shioh.sengoku.mixin.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ExplosionParticleInfo;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(ClientLevel.class)
public class ExplosionSmokeParticlesMixin {
   @Inject(method = "trackExplosionEffects", at = @At("TAIL"))
   private void addExplosionSmokeParticles(Vec3 center, float radius, int blockCount, WeightedList<ExplosionParticleInfo> blockParticles, CallbackInfo ci) {
      ClientLevel clientLevel = (ClientLevel)(Object)this;
      if (!blockParticles.isEmpty() && radius > 0.0F) {
         double x = center.x();
         double y = center.y();
         double z = center.z();
         int var21 = (int)(radius * radius * 8.0F);
         var21 = Math.min(400, Math.max(40, var21));
         short absoluteCap = 400;
         int spawned = 0;

         for (int denseCloud = 0; denseCloud < var21 && spawned < absoluteCap; denseCloud++) {
            double offsetX = (clientLevel.random.nextDouble() - 0.5) * radius * 2.0;
            double offsetY = (clientLevel.random.nextDouble() - 0.5) * radius * 2.0;
            double offsetZ = (clientLevel.random.nextDouble() - 0.5) * radius * 2.0;
            double velocityX = offsetX * 0.12;
            double velocityY = Math.abs(offsetY) * 0.12 + 0.18;
            double velocityZ = offsetZ * 0.12;
            clientLevel.addParticle(
               ParticleTypes.LARGE_SMOKE, x + offsetX, y + offsetY, z + offsetZ, velocityX, velocityY, velocityZ
            );
            spawned++;
         }

         int denseCloud = Math.min(absoluteCap / 2, var21 / 2);

         for (int i = 0; i < denseCloud; i++) {
            double offsetX = (clientLevel.random.nextDouble() - 0.5) * radius * 0.8;
            double offsetY = (clientLevel.random.nextDouble() - 0.5) * radius * 0.6;
            double offsetZ = (clientLevel.random.nextDouble() - 0.5) * radius * 0.8;
            double velocityX = (clientLevel.random.nextDouble() - 0.5) * 0.06;
            double velocityY = clientLevel.random.nextDouble() * 0.28 + 0.2;
            double velocityZ = (clientLevel.random.nextDouble() - 0.5) * 0.06;
            clientLevel.addParticle(
               ParticleTypes.CLOUD, x + offsetX, y + offsetY, z + offsetZ, velocityX, velocityY, velocityZ
            );
         }
      }
   }
}
