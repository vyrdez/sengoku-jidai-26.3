package com.shioh.sengoku.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = Mob.class, priority = 900)
public class MoonPhaseSpawnMixin {
   @Inject(method = "checkMobSpawnRules", at = @At("HEAD"), cancellable = true)
   private static void applyMoonPhaseSpawnModifier(
      EntityType<?> entityType, LevelAccessor level, EntitySpawnReason spawnType, BlockPos pos, RandomSource random, CallbackInfoReturnable<Boolean> cir
   ) {
      if (spawnType == EntitySpawnReason.NATURAL) {
         if (level instanceof ServerLevel serverLevel && serverLevel.dimension() == Level.OVERWORLD) {
            if (pos.getY() > 62) {
               int moonPhase = serverLevel.environmentAttributes().getValue(EnvironmentAttributes.MOON_PHASE, pos).index();

               float cancelChance = switch (moonPhase) {
                  case 0 -> 1.0F;
                  case 1 -> 0.7F;
                  case 2 -> 0.5F;
                  case 3 -> 0.3F;
                  case 4 -> 0.0F;
                  case 5 -> 0.3F;
                  case 6 -> 0.5F;
                  case 7 -> 0.7F;
                  default -> 0.0F;
               };
               if (cancelChance > 0.0F && random.nextFloat() < cancelChance) {
                  cir.setReturnValue(false);
               }
            }
         }
      }
   }
}
