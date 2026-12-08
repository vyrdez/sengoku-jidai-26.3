package com.shioh.sengoku.entity.ai;

import com.shioh.sengoku.util.PlayerNoiseTracker;
import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.monster.Giant;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

public class GiantChasePlayerGoal extends Goal {
   private final Giant giant;
   private Player targetPlayer;
   private static final double CHASE_RADIUS = 60.0;
   private static final double CHASE_RADIUS_SQR = 3600.0;
   private static final double FOV_DEGREES = 120.0;
   private static final double FOV_COS = Math.cos(Math.toRadians(60.0));

   public GiantChasePlayerGoal(Giant giant) {
      this.giant = giant;
      this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
   }

   public boolean canUse() {
      this.targetPlayer = this.giant.level().getNearestPlayer(this.giant.getX(), this.giant.getY(), this.giant.getZ(), 60.0, entity -> {
         if (!(entity instanceof Player p)) {
            return false;
         } else {
            if (p.isCreative() || p.isSpectator()) {
               return false;
            }

            if (p.isInvisible()) {
               return false;
            }

            float noiseMultiplier = PlayerNoiseTracker.getInstance().getDetectionMultiplier(p);
            boolean isNoisy = PlayerNoiseTracker.getInstance().isNoisy(p);
            double concealSq = this.getConcealmentRadiusSq(p) * noiseMultiplier * noiseMultiplier;
            if (concealSq > 0.0) {
               double distSq = this.giant.distanceToSqr(p);
               if (distSq > concealSq) {
                  return false;
               }
            }

            return isNoisy || this.isInFieldOfView(this.giant, p);
         }
      });
      return this.targetPlayer != null;
   }

   public void tick() {
      if (this.targetPlayer != null) {
         this.giant.getLookControl().setLookAt(this.targetPlayer, 30.0F, 30.0F);
         this.giant.getNavigation().moveTo(this.targetPlayer, 1.2);
      }
   }

   public boolean canContinueToUse() {
      if (this.targetPlayer == null || !this.targetPlayer.isAlive()) {
         return false;
      }

      if (this.targetPlayer.isCreative() || this.targetPlayer.isSpectator()) {
         return false;
      }

      if (this.targetPlayer.isInvisible()) {
         return false;
      }

      float noiseMultiplier = PlayerNoiseTracker.getInstance().getDetectionMultiplier(this.targetPlayer);
      double concealSq = this.getConcealmentRadiusSq(this.targetPlayer) * noiseMultiplier * noiseMultiplier;
      return concealSq > 0.0 && this.giant.distanceToSqr(this.targetPlayer) > concealSq ? false : this.giant.distanceToSqr(this.targetPlayer) < 3600.0;
   }

   private double getConcealmentRadiusSq(Player p) {
      BlockPos feet = BlockPos.containing(p.getX(), p.getY(), p.getZ());
      BlockPos head = feet.above();
      Block bFeet = p.level().getBlockState(feet).getBlock();
      Block bHead = p.level().getBlockState(head).getBlock();
      if (!this.isTallConcealmentBlock(bFeet) && !this.isTallConcealmentBlock(bHead)) {
         try {
            if (PlayerNoiseTracker.getInstance().wasRecentlyInTallConcealment(p, 10L)) {
               return 4.0;
            }
         } catch (Throwable var7) {
         }

         return !this.isMediumConcealmentBlock(bFeet) && !this.isMediumConcealmentBlock(bHead) ? 0.0 : 25.0;
      } else {
         try {
            PlayerNoiseTracker.getInstance().markTallConcealment(p);
         } catch (Throwable var8) {
         }

         return 4.0;
      }
   }

   private boolean isTallConcealmentBlock(Block b) {
      return b == Blocks.LILAC || b == Blocks.PEONY || b == Blocks.ROSE_BUSH || b == Blocks.SUNFLOWER || b == Blocks.TALL_GRASS || b == Blocks.LARGE_FERN;
   }

   private boolean isMediumConcealmentBlock(Block b) {
      return b == Blocks.LILY_OF_THE_VALLEY || b == Blocks.BLUE_ORCHID;
   }

   private boolean isInFieldOfView(Giant giant, Player player) {
      Vec3 lookVec = giant.getViewVector(1.0F);
      Vec3 lookHorizontal = new Vec3(lookVec.x, 0.0, lookVec.z).normalize();
      Vec3 toPlayer = new Vec3(player.getX() - giant.getX(), 0.0, player.getZ() - giant.getZ());
      double distSq = toPlayer.lengthSqr();
      if (distSq < 4.0) {
         return true;
      }

      Vec3 toPlayerNorm = toPlayer.normalize();
      double dot = lookHorizontal.dot(toPlayerNorm);
      return dot >= FOV_COS;
   }
}
