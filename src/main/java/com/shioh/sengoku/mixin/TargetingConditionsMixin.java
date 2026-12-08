package com.shioh.sengoku.mixin;

import com.shioh.sengoku.util.PlayerNoiseTracker;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(TargetingConditions.class)
public abstract class TargetingConditionsMixin {
   private static final double FOV_DEGREES = 120.0;
   private static final double FOV_COS = Math.cos(Math.toRadians(60.0));

   @Inject(method = "test", at = @At("HEAD"), cancellable = true)
   private void sengoku$blockInvisibleOrConcealedTargets(ServerLevel level, LivingEntity attacker, LivingEntity candidate, CallbackInfoReturnable<Boolean> cir) {
      if (!(attacker instanceof Creeper)) {
         if (candidate instanceof Player p) {
            if (p.isInvisible()) {
               cir.setReturnValue(false);
            } else {
               float noiseMultiplier = PlayerNoiseTracker.getInstance().getDetectionMultiplier(p);
               boolean isNoisy = PlayerNoiseTracker.getInstance().isNoisy(p);
               double concealSq = this.sengoku$getConcealmentRadiusSq(p) * noiseMultiplier * noiseMultiplier;
               if (concealSq > 0.0 && attacker != null) {
                  double distSq = attacker.distanceToSqr(p);
                  if (distSq > concealSq) {
                     cir.setReturnValue(false);
                     return;
                  }
               }

               if (attacker != null && !isNoisy) {
                  boolean hasExistingTarget = false;
                  if (attacker instanceof Mob mob) {
                     hasExistingTarget = mob.getTarget() == candidate;
                  }

                  if (!hasExistingTarget && !this.sengoku$isInFieldOfView(attacker, candidate)) {
                     cir.setReturnValue(false);
                  }
               }
            }
         }
      }
   }

   private double sengoku$getConcealmentRadiusSq(Player p) {
      BlockPos feet = BlockPos.containing(p.getX(), p.getY(), p.getZ());
      BlockPos head = feet.above();
      Block bFeet = p.level().getBlockState(feet).getBlock();
      Block bHead = p.level().getBlockState(head).getBlock();
      if (!this.sengoku$isTallConcealmentBlock(bFeet) && !this.sengoku$isTallConcealmentBlock(bHead)) {
         try {
            if (PlayerNoiseTracker.getInstance().wasRecentlyInTallConcealment(p, 10L)) {
               return 4.0;
            }
         } catch (Throwable var7) {
         }

         return !this.sengoku$isMediumConcealmentBlock(bFeet) && !this.sengoku$isMediumConcealmentBlock(bHead) ? 0.0 : 25.0;
      } else {
         try {
            PlayerNoiseTracker.getInstance().markTallConcealment(p);
         } catch (Throwable var8) {
         }

         return 4.0;
      }
   }

   private boolean sengoku$isTallConcealmentBlock(Block b) {
      return b == Blocks.LILAC || b == Blocks.PEONY || b == Blocks.ROSE_BUSH || b == Blocks.SUNFLOWER || b == Blocks.TALL_GRASS || b == Blocks.LARGE_FERN;
   }

   private boolean sengoku$isMediumConcealmentBlock(Block b) {
      return b == Blocks.LILY_OF_THE_VALLEY || b == Blocks.BLUE_ORCHID;
   }

   private boolean sengoku$isInFieldOfView(LivingEntity attacker, LivingEntity candidate) {
      Vec3 lookVec = attacker.getViewVector(1.0F);
      Vec3 lookHorizontal = new Vec3(lookVec.x, 0.0, lookVec.z).normalize();
      Vec3 toCandidate = new Vec3(candidate.getX() - attacker.getX(), 0.0, candidate.getZ() - attacker.getZ());
      double distSq = toCandidate.lengthSqr();
      if (distSq < 1.0) {
         return true;
      }

      Vec3 toCandidateNorm = toCandidate.normalize();
      double dot = lookHorizontal.dot(toCandidateNorm);
      return dot >= FOV_COS;
   }
}
