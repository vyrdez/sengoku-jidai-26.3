package com.shioh.sengoku.mixin.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Environment(EnvType.CLIENT)
@Mixin(ClientLevel.class)
public class BlazeSoulFireParticleMixin {
   @ModifyVariable(method = "addParticle(Lnet/minecraft/core/particles/ParticleOptions;DDDDDD)V", at = @At("HEAD"), argsOnly = true)
   private ParticleOptions sengoku$swapFlameToSoulFire(ParticleOptions particle) {
      ClientLevel level = (ClientLevel)(Object)this;
      return (ParticleOptions)(level.dimension() == Level.NETHER && particle == ParticleTypes.FLAME ? ParticleTypes.SOUL_FIRE_FLAME : particle);
   }
}
