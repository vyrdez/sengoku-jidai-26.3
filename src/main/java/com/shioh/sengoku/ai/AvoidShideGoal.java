package com.shioh.sengoku.ai;

import com.shioh.sengoku.config.SengokuConfig;
import com.shioh.sengoku.registry.SengokuBlocks;
import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.phys.Vec3;

public class AvoidShideGoal extends Goal {
   private final PathfinderMob mob;
   private final double speedModifier;
   private final int searchRange;
   private final int searchRangeSquared;
   private Vec3 wantedPos;
   private int tickCounter = 0;
   private static final int CHECK_INTERVAL = 1;
   private int cooldown = 0;
   private static final int COOLDOWN_TICKS = 40;
   private static final int SAMPLE_ATTEMPTS = 20;
   private static final int FLEE_HORIZONTAL_RANGE = 32;
   private static final int FLEE_VERTICAL_RANGE = 10;
   private static final double MIN_FLEE_DISTANCE = 32.0;
   private static final double MIN_FLEE_DISTANCE_SQ = 1024.0;
   private static final int MAX_FLEE_ATTEMPTS = 6;
   private static final int DETECTION_Y_RANGE = 6;

   public AvoidShideGoal(PathfinderMob mob, double speedModifier, int searchRange) {
      this.mob = mob;
      this.speedModifier = speedModifier;
      this.searchRange = searchRange;
      this.searchRangeSquared = searchRange * searchRange;
      this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
   }

   public boolean canUse() {
      if (!SengokuConfig.getInstance().monstersAvoidShideEnabled) {
         return false;
      } else if (++this.tickCounter < 1) {
         return false;
      } else {
         this.tickCounter = 0;
         if (this.cooldown > 0) {
            this.cooldown--;
            return false;
         } else {
            return this.isShideNearby();
         }
      }
   }

   private static boolean hasShideInArea(net.minecraft.world.level.Level level, BlockPos center, int radiusX, int radiusY) {
      int minChunkX = (center.getX() - radiusX) >> 4;
      int maxChunkX = (center.getX() + radiusX) >> 4;
      int minChunkZ = (center.getZ() - radiusX) >> 4;
      int maxChunkZ = (center.getZ() + radiusX) >> 4;
      int minSecIdx = Math.max(0, level.getSectionIndex(center.getY() - radiusY));
      int maxSecIdx = Math.min(level.getSectionsCount() - 1, level.getSectionIndex(center.getY() + radiusY));

      for (int cx = minChunkX; cx <= maxChunkX; cx++) {
         for (int cz = minChunkZ; cz <= maxChunkZ; cz++) {
            net.minecraft.world.level.chunk.LevelChunk chunk = level.getChunkSource().getChunk(cx, cz, false);
            if (chunk == null) {
               continue;
            }
            net.minecraft.world.level.chunk.LevelChunkSection[] sections = chunk.getSections();
            for (int si = minSecIdx; si <= maxSecIdx && si < sections.length; si++) {
               net.minecraft.world.level.chunk.LevelChunkSection sec = sections[si];
               if (sec != null && !sec.hasOnlyAir() && sec.maybeHas(s -> s.is(SengokuBlocks.SHIDE))) {
                  return true;
               }
            }
         }
      }
      return false;
   }

   private boolean isShideNearby() {
      BlockPos mobPos = this.mob.blockPosition();
      net.minecraft.world.level.Level level = this.mob.level();
      if (!hasShideInArea(level, mobPos, this.searchRange, 6)) {
         return false;
      }

      int immediateRadius = Math.min(3, this.searchRange);
      BlockPos from = mobPos.offset(-immediateRadius, -6, -immediateRadius);
      BlockPos to = mobPos.offset(immediateRadius, 6, immediateRadius);

      for (BlockPos pos : BlockPos.betweenClosed(from, to)) {
         if (level.getBlockState(pos).getBlock() == SengokuBlocks.SHIDE) {
            Vec3 awayPos = this.findFleePosition(pos);
            if (awayPos != null) {
               this.wantedPos = awayPos;
               this.cooldown = 40;
               return true;
            }
         }
      }

      int closeSampleMax = Math.min(this.searchRange, 4);
      BlockPos.MutableBlockPos samplePos = new BlockPos.MutableBlockPos();
      int mx = mobPos.getX();
      int my = mobPos.getY();
      int mz = mobPos.getZ();

      for (int i = 0; i < 20; i++) {
         int rz;
         int rx;
         if (i % 5 == 0) {
            rx = this.mob.getRandom().nextInt(this.searchRange * 2 + 1) - this.searchRange;
            rz = this.mob.getRandom().nextInt(this.searchRange * 2 + 1) - this.searchRange;
         } else {
            rx = this.mob.getRandom().nextInt(closeSampleMax * 2 + 1) - closeSampleMax;
            rz = this.mob.getRandom().nextInt(closeSampleMax * 2 + 1) - closeSampleMax;
         }

         int ry = this.mob.getRandom().nextInt(13) - 6;
         samplePos.set(mx + rx, my + ry, mz + rz);
         if (level.getBlockState(samplePos).getBlock() == SengokuBlocks.SHIDE) {
            Vec3 awayPos = this.findFleePosition(samplePos);
            if (awayPos != null) {
               this.wantedPos = awayPos;
               this.cooldown = 40;
               return true;
            }
         }
      }

      return false;
   }

   private Vec3 findFleePosition(BlockPos shidePos) {
      Vec3 shideCenter = Vec3.atBottomCenterOf(shidePos);
      Vec3 best = null;
      double bestDistSq = -1.0;

      for (int attempt = 0; attempt < 6; attempt++) {
         Vec3 candidate = DefaultRandomPos.getPosAway(this.mob, 32, 10, shideCenter);
         if (candidate != null) {
            double distSq = candidate.distanceToSqr(shideCenter);
            if (distSq >= 1024.0) {
               return candidate;
            }

            if (distSq > bestDistSq) {
               bestDistSq = distSq;
               best = candidate;
            }
         }
      }

      return best;
   }

   public boolean canContinueToUse() {
      return !this.mob.getNavigation().isDone();
   }

   public void start() {
      this.mob.getNavigation().moveTo(this.wantedPos.x, this.wantedPos.y, this.wantedPos.z, this.speedModifier);
   }

   public void stop() {
      this.wantedPos = null;
   }
}
