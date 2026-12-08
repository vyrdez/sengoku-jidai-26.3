package com.shioh.sengoku.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.equine.Horse;
import net.minecraft.world.entity.animal.equine.ZombieHorse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public class HorseDeathMixin {
   @Inject(method = "die", at = @At("HEAD"))
   private void sengoku$spawnZombieHorseOnDeath(DamageSource damageSource, CallbackInfo ci) {
      LivingEntity entity = (LivingEntity)(Object)this;
      if (entity instanceof Horse horse && !horse.level().isClientSide() && horse.level() instanceof ServerLevel level && horse.getRandom().nextFloat() < 0.3F) {
         ZombieHorse zombieHorse = EntityTypes.ZOMBIE_HORSE.create(level, EntitySpawnReason.CONVERSION);
         if (zombieHorse != null) {
            zombieHorse.snapTo(horse.getX(), horse.getY(), horse.getZ(), horse.getYRot(), horse.getXRot());
            zombieHorse.setTamed(true);
            level.addFreshEntity(zombieHorse);
         }
      }
   }
}
