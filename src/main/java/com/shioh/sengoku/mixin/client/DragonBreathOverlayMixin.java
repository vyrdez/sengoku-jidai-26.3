package com.shioh.sengoku.mixin.client;

import com.shioh.sengoku.particle.ModParticles;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(ClientLevel.class)
public class DragonBreathOverlayMixin {
   private static final double MAX_DIST_SQ = 1024.0;
   private static final double SPAWN_CHANCE = 0.03;

   @Inject(method = "addParticle(Lnet/minecraft/core/particles/ParticleOptions;DDDDDD)V", at = @At("HEAD"))
   private void sengoku$overlayDragonBreath(ParticleOptions particle, double x, double y, double z, double vx, double vy, double vz, CallbackInfo ci) {
      if (particle.getType() == ParticleTypes.DRAGON_BREATH) {
         ClientLevel level = (ClientLevel)(Object)this;
         Minecraft mc = Minecraft.getInstance();
         if (mc != null && mc.player != null) {
            double dx = mc.player.getX() - x;
            double dy = mc.player.getY() - y;
            double dz = mc.player.getZ() - z;
            if (!(dx * dx + dy * dy + dz * dz > 1024.0)) {
               if (!(level.random.nextDouble() >= 0.03)) {
                  level.addParticle(ModParticles.DRAGON_SPLASH, true, false, x, y, z, vx, vy, vz);
               }
            }
         }
      }
   }
}
