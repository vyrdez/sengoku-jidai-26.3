package com.shioh.sengoku.mixin;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.Enderman;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Enderman.class)
public class EndermanStalkingMixin {
   private static final Map<UUID, UUID> PLAYER_STALKERS = new HashMap<>();

   @Inject(method = "registerGoals", at = @At("TAIL"))
   private void sengoku$addStalkingBehavior(CallbackInfo ci) {
      Enderman enderman = (Enderman)(Object)this;
      if (enderman.level().dimension() == Level.OVERWORLD) {
         ((MobAccessor)enderman).getGoalSelector().addGoal(3, new EndermanStalkingMixin.StalkPlayerGoal(enderman));
      }
   }

   @Inject(method = "aiStep", at = @At("TAIL"))
   private void sengoku$alwaysLookAtPlayer(CallbackInfo ci) {
      Enderman enderman = (Enderman)(Object)this;
      if (enderman.level().dimension() == Level.OVERWORLD) {
         Player nearestPlayer = enderman.level().getNearestPlayer(enderman.getX(), enderman.getY(), enderman.getZ(), 48.0, false);
         if (nearestPlayer != null && !nearestPlayer.isSpectator()) {
            double closeDistSq = enderman.distanceToSqr(nearestPlayer);
            if (closeDistSq <= 1.0 && enderman.getTarget() == null) {
               enderman.setTarget(nearestPlayer);
            }

            try {
               enderman.getLookControl().setLookAt(nearestPlayer, 30.0F, enderman.getMaxHeadXRot());
            } catch (Throwable var11) {
            }

            double dx = nearestPlayer.getX() - enderman.getX();
            double dz = nearestPlayer.getZ() - enderman.getZ();
            if (Math.abs(dx) > 1.0E-6 || Math.abs(dz) > 1.0E-6) {
               float desiredYaw = (float)(Math.atan2(dz, dx) * (180.0 / Math.PI)) - 90.0F;
               enderman.setYRot(desiredYaw);
               enderman.yHeadRot = enderman.getYRot();
               enderman.yBodyRot = enderman.yHeadRot;
            }
         }
      }
   }

   private static class StalkPlayerGoal extends Goal {
      private final Enderman enderman;
      private Player targetPlayer;
      private int teleportCooldown = 0;

      public StalkPlayerGoal(Enderman enderman) {
         this.enderman = enderman;
      }

      public boolean canUse() {
         if (this.enderman.level().dimension() != Level.OVERWORLD) {
            return false;
         }

         if (this.enderman.isOnFire()) {
            return false;
         }

         LivingEntity currentTarget = this.enderman.getTarget();
         if (currentTarget != null) {
            return false;
         }

         if (this.enderman.getY() < 50.0) {
            long nearbyEndermen = this.enderman
               .level()
               .getEntitiesOfClass(Enderman.class, this.enderman.getBoundingBox().inflate(32.0), other -> other != this.enderman && !other.isRemoved())
               .size();
            if (nearbyEndermen >= 2L) {
               return false;
            }
         }

         this.targetPlayer = this.enderman.level().getNearestPlayer(this.enderman.getX(), this.enderman.getY(), this.enderman.getZ(), 48.0, false);
         if (this.targetPlayer != null && !this.targetPlayer.isSpectator()) {
            UUID playerUUID = this.targetPlayer.getUUID();
            UUID stalkerUUID = EndermanStalkingMixin.PLAYER_STALKERS.get(playerUUID);
            if (stalkerUUID != null && !stalkerUUID.equals(this.enderman.getUUID())) {
               boolean stalkerStillExists = false;
               if (this.enderman.level() instanceof net.minecraft.server.level.ServerLevel srvLevel) {
                  net.minecraft.world.entity.Entity existing = srvLevel.getEntity(stalkerUUID);
                  stalkerStillExists = existing instanceof Enderman && !existing.isRemoved() && existing.isAlive();
               }
               if (stalkerStillExists) {
                  return false;
               }

               EndermanStalkingMixin.PLAYER_STALKERS.remove(playerUUID);
            }

            EndermanStalkingMixin.PLAYER_STALKERS.put(playerUUID, this.enderman.getUUID());
            return true;
         } else {
            return false;
         }
      }

      public boolean canContinueToUse() {
         if (this.enderman.level().dimension() != Level.OVERWORLD) {
            return false;
         } else if (this.enderman.isOnFire()) {
            return false;
         } else {
            return this.enderman.getTarget() != null ? false : this.targetPlayer != null && this.targetPlayer.isAlive();
         }
      }

      public void start() {
         this.teleportCooldown = 0;
      }

      public void tick() {
         if (this.targetPlayer != null) {
            if (this.enderman.getTarget() == null) {
               this.enderman.getLookControl().setLookAt(this.targetPlayer, 10.0F, this.enderman.getMaxHeadXRot());
               double distanceSq = this.enderman.distanceToSqr(this.targetPlayer);
               if (this.teleportCooldown > 0) {
                  this.teleportCooldown--;
               }

               if (distanceSq > 1600.0 && this.teleportCooldown == 0) {
                  this.teleportBehindPlayer();
               } else if (distanceSq > 900.0) {
                  this.enderman.getNavigation().moveTo(this.targetPlayer, 0.25);
               } else if (distanceSq < 400.0) {
                  double dx = this.enderman.getX() - this.targetPlayer.getX();
                  double dz = this.enderman.getZ() - this.targetPlayer.getZ();
                  double length = Math.sqrt(dx * dx + dz * dz);
                  if (length > 0.0) {
                     double targetX = this.enderman.getX() + dx / length * 5.0;
                     double targetZ = this.enderman.getZ() + dz / length * 5.0;
                     this.enderman.getNavigation().moveTo(targetX, this.enderman.getY(), targetZ, 0.25);
                  }
               } else {
                  this.enderman.getNavigation().stop();
               }
            }
         }
      }

      private void teleportBehindPlayer() {
         double playerYaw = Math.toRadians(this.targetPlayer.getYRot() + 180.0);

         for (int i = 0; i < 16; i++) {
            double angleOffset = (this.enderman.getRandom().nextDouble() - 0.5) * Math.PI;
            double angle = playerYaw + angleOffset;
            double distance = 24.0 + this.enderman.getRandom().nextDouble() * 8.0;
            double newX = this.targetPlayer.getX() + Math.cos(angle) * distance;
            double newY = this.targetPlayer.getY();
            double newZ = this.targetPlayer.getZ() + Math.sin(angle) * distance;
            if (this.enderman.randomTeleport(newX, newY, newZ, false, BlockTags.ENDERMAN_DOES_NOT_TELEPORT_TO)) {
               this.teleportCooldown = 100;
               break;
            }
         }
      }

      public void stop() {
         if (this.targetPlayer != null) {
            UUID playerUUID = this.targetPlayer.getUUID();
            UUID currentStalker = EndermanStalkingMixin.PLAYER_STALKERS.get(playerUUID);
            if (currentStalker != null && currentStalker.equals(this.enderman.getUUID())) {
               EndermanStalkingMixin.PLAYER_STALKERS.remove(playerUUID);
            }
         }

         this.targetPlayer = null;
         this.enderman.getNavigation().stop();
      }
   }
}
