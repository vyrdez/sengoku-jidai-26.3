package com.shioh.sengoku.mixin;

import com.shioh.sengoku.registry.SoundRegistry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.throwableitemprojectile.AbstractThrownPotion;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractThrownPotion.class)
public abstract class SplashPotionSmokeBombMixin {
   @Inject(method = "onHit", at = @At("HEAD"))
   private void createDramaticSmokeEffect(HitResult hitResult, CallbackInfo ci) {
      AbstractThrownPotion potion = (AbstractThrownPotion)(Object)this;
      if (potion.level() instanceof ServerLevel serverLevel) {
         double x = hitResult.getLocation().x;
         double y = hitResult.getLocation().y;
         double z = hitResult.getLocation().z;
         if (potion.getOwner() instanceof Player thrower) {
            MobEffectInstance invisibility = new MobEffectInstance(MobEffects.INVISIBILITY, 100, 0, false, false, true);
            thrower.addEffect(invisibility);
         }

         serverLevel.playSound(null, x, y, z, SoundRegistry.SMOKE_BOMB, SoundSource.PLAYERS, 1.0F, 1.0F);

         for (int i = 0; i < 150; i++) {
            double offsetX = (serverLevel.random.nextDouble() - 0.5) * 4.0;
            double offsetY = serverLevel.random.nextDouble() * 3.0;
            double offsetZ = (serverLevel.random.nextDouble() - 0.5) * 4.0;
            double velocityX = (serverLevel.random.nextDouble() - 0.5) * 0.3;
            double velocityY = serverLevel.random.nextDouble() * 0.2;
            double velocityZ = (serverLevel.random.nextDouble() - 0.5) * 0.3;
            serverLevel.sendParticles(ParticleTypes.LARGE_SMOKE, x + offsetX, y + offsetY, z + offsetZ, 1, velocityX, velocityY, velocityZ, 0.05);
         }

         for (int i = 0; i < 100; i++) {
            double offsetX = (serverLevel.random.nextDouble() - 0.5) * 3.0;
            double offsetY = serverLevel.random.nextDouble() * 2.5;
            double offsetZ = (serverLevel.random.nextDouble() - 0.5) * 3.0;
            double velocityY = serverLevel.random.nextDouble() * 0.15 + 0.05;
            serverLevel.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, x + offsetX, y + offsetY, z + offsetZ, 1, 0.0, velocityY, 0.0, 0.03);
         }

         for (int i = 0; i < 20; i++) {
            double velocityX = (serverLevel.random.nextDouble() - 0.5) * 0.5;
            double velocityY = serverLevel.random.nextDouble() * 0.3;
            double velocityZ = (serverLevel.random.nextDouble() - 0.5) * 0.5;
            serverLevel.sendParticles(ParticleTypes.EXPLOSION, x, y, z, 1, velocityX, velocityY, velocityZ, 0.1);
         }

         for (int i = 0; i < 80; i++) {
            double offsetX = (serverLevel.random.nextDouble() - 0.5) * 3.5;
            double offsetY = serverLevel.random.nextDouble() * 2.0;
            double offsetZ = (serverLevel.random.nextDouble() - 0.5) * 3.5;
            double velocityX = (serverLevel.random.nextDouble() - 0.5) * 0.2;
            double velocityY = serverLevel.random.nextDouble() * 0.1 + 0.05;
            double velocityZ = (serverLevel.random.nextDouble() - 0.5) * 0.2;
            serverLevel.sendParticles(ParticleTypes.CLOUD, x + offsetX, y + offsetY, z + offsetZ, 1, velocityX, velocityY, velocityZ, 0.04);
         }
      }
   }
}
