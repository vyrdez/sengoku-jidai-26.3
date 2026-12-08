package com.shioh.sengoku.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.monster.Enderman;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Enderman.class)
public abstract class EndermanTeleportAwayMixin extends PathfinderMob {
   private static final double TELEPORT_DISTANCE_SQ = 400.0;
   private int sengoku$teleportCooldown = 0;

   protected EndermanTeleportAwayMixin(Level level) {
      super(null, level);
   }

   @Inject(method = "aiStep", at = @At("HEAD"))
   private void sengoku$teleportAwayFromPlayer(CallbackInfo ci) {
      Enderman enderman = (Enderman)(Object)this;
      if (enderman.level().isClientSide()) {
         return;
      }
      if (enderman.level().dimension() == Level.OVERWORLD) {
         if (this.sengoku$teleportCooldown > 0) {
            this.sengoku$teleportCooldown--;
         } else {
            LivingEntity target = enderman.getTarget();
            if (target == null) {
               if (!enderman.isInWaterOrRain()) {
                  Player nearestPlayer = enderman.level().getNearestPlayer(enderman.getX(), enderman.getY(), enderman.getZ(), 20.5, false);
                  if (nearestPlayer != null && !nearestPlayer.isSpectator()) {
                     if (nearestPlayer.isCreative()) {
                        return;
                     }

                     double distanceSq = enderman.distanceToSqr(nearestPlayer);
                     if (distanceSq < 400.0) {
                        for (int i = 0; i < 16; i++) {
                           double newX = enderman.getX() + (enderman.getRandom().nextDouble() - 0.5) * 32.0;
                           double newY = enderman.getY() + (enderman.getRandom().nextInt(16) - 8);
                           double newZ = enderman.getZ() + (enderman.getRandom().nextDouble() - 0.5) * 32.0;
                           BlockPos targetPos = BlockPos.containing(newX, newY, newZ);
                           if (enderman.level().getBlockState(targetPos).isAir()
                              && enderman.level().getBlockState(targetPos.above()).isAir()
                              && !enderman.level().getBlockState(targetPos.below()).isAir()
                              && enderman.randomTeleport(newX, newY, newZ, false, BlockTags.ENDERMAN_DOES_NOT_TELEPORT_TO)) {
                              this.sengoku$teleportCooldown = 20;
                              break;
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }
}
