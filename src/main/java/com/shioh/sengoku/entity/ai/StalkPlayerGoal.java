package com.shioh.sengoku.entity.ai;

import com.shioh.sengoku.entity.YukiOnnaEntity;
import java.util.EnumSet;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.player.Player;

public class StalkPlayerGoal extends Goal {
   private final YukiOnnaEntity yukiOnna;
   private Player targetPlayer;
   private int teleportCooldown;

   public StalkPlayerGoal(YukiOnnaEntity yukiOnna, double speedModifier) {
      this.yukiOnna = yukiOnna;
      this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
   }

   public boolean canUse() {
      LivingEntity currentTarget = this.yukiOnna.getTarget();
      if (currentTarget != null) {
         return false;
      }

      this.targetPlayer = this.yukiOnna
         .level()
         .getNearestPlayer(
            this.yukiOnna.getX(),
            this.yukiOnna.getY(),
            this.yukiOnna.getZ(),
            48.0,
            entity -> !(entity instanceof Player player) ? false : !player.isSpectator() && !player.isCreative()
         );
      return this.targetPlayer != null;
   }

   public boolean canContinueToUse() {
      if (this.yukiOnna.getTarget() != null) {
         return false;
      } else {
         return this.targetPlayer == null || !this.targetPlayer.isAlive() ? false : !this.targetPlayer.isCreative() && !this.targetPlayer.isSpectator();
      }
   }

   public void start() {
      this.teleportCooldown = 0;
      this.yukiOnna.setCreepy(true);
      this.yukiOnna.setStalkingTarget(this.targetPlayer);
      this.triggerStorm();
   }

   public void stop() {
      this.targetPlayer = null;
      this.yukiOnna.getNavigation().stop();
      this.yukiOnna.setCreepy(false);
      this.yukiOnna.clearStalkingTarget();
   }

   public void tick() {
      if (this.targetPlayer != null) {
         if (this.yukiOnna.getTarget() == null) {
            double distanceSq = this.yukiOnna.distanceToSqr(this.targetPlayer);
            this.yukiOnna.getLookControl().setLookAt(this.targetPlayer, 30.0F, this.yukiOnna.getMaxHeadXRot());
            this.yukiOnna.getNavigation().stop();
            this.yukiOnna.setDeltaMovement(0.0, this.yukiOnna.getDeltaMovement().y, 0.0);
            if (this.teleportCooldown > 0) {
               this.teleportCooldown--;
            }

            if (distanceSq > 1600.0 && this.teleportCooldown == 0) {
               this.teleportBehindPlayer();
            } else if (distanceSq > 900.0 && this.teleportCooldown == 0) {
               this.teleportBehindPlayer();
            } else if (distanceSq < 400.0 && this.teleportCooldown == 0) {
               this.teleportBehindPlayer();
            }
         }
      }
   }

   private void teleportBehindPlayer() {
      double playerYaw = Math.toRadians(this.targetPlayer.getYRot() + 180.0);

      for (int i = 0; i < 16; i++) {
         double angleOffset = (this.yukiOnna.getRandom().nextDouble() - 0.5) * Math.PI;
         double angle = playerYaw + angleOffset;
         double distance = 24.0 + this.yukiOnna.getRandom().nextDouble() * 8.0;
         double newX = this.targetPlayer.getX() + Math.cos(angle) * distance;
         double newY = this.targetPlayer.getY();
         double newZ = this.targetPlayer.getZ() + Math.sin(angle) * distance;
         if (this.yukiOnna.randomTeleport(newX, newY, newZ, false, (java.util.function.Predicate<net.minecraft.world.level.block.state.BlockState>)state -> false)) {
            this.teleportCooldown = 100;
            break;
         }
      }
   }

   private void triggerStorm() {
      if (this.targetPlayer != null && !this.yukiOnna.level().isClientSide()) {
         if (this.yukiOnna.level() instanceof ServerLevel serverLevel) {
            MinecraftServer server = serverLevel.getServer();
            if (server != null) {
               if (server.isSingleplayer() || server.getPlayerList().getPlayerCount() <= 1) {
                  var wd = serverLevel.getWeatherData();
                  wd.setClearWeatherTime(0);
                  wd.setRainTime(6000);
                  wd.setRaining(true);
                  wd.setThunderTime(6000);
                  wd.setThundering(true);
               }
            }
         }
      }
   }
}
