package com.shioh.sengoku.entity.ai;

import com.shioh.sengoku.sengokuFabric;
import com.shioh.sengoku.entity.MacaqueEntity;
import com.shioh.sengoku.system.WarmWaterSystem;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.Path;

public class WarmWaterAttractGoal extends Goal {
   private final MacaqueEntity macaque;
   private BlockPos targetPos = null;
   private int cooldown = 0;
   private int targetRetry = 0;
   private static final int MAX_RETRIES = 3;
   private float prevWaterMalus = Float.NaN;

   public WarmWaterAttractGoal(MacaqueEntity macaque) {
      this.macaque = macaque;
      this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
   }

   private Optional<BlockPos> findNearestWarmWater(Level level, BlockPos start, int distance) {
      if (!WarmWaterSystem.hasMagmaInArea(level, start, distance + 3, distance + 2)) {
         return Optional.empty();
      }
      List<BlockPos> candidates = new ArrayList<>();
      MutableBlockPos mutable = new MutableBlockPos();

      for (int dy = 0; dy <= distance; dy = dy > 0 ? -dy : 1 - dy) {
         for (int dx = 0; dx < distance; dx++) {
            for (int dz = 0; dz <= dx; dz = dz > 0 ? -dz : 1 - dz) {
               for (int l = dz < dx && dz > -dx ? dx : 0; l <= dx; l = l > 0 ? -l : 1 - l) {
                  mutable.setWithOffset(start, dz, dy - 1, l);
                  if (start.closerThan(mutable, distance)
                     && level.getFluidState(mutable).is(FluidTags.WATER)
                     && WarmWaterSystem.isNearMagmaBlock(level, mutable)) {
                     BlockPos above = mutable.above();
                     if (!level.getFluidState(above).is(FluidTags.WATER) && level.getBlockState(above.below()).isFaceSturdy(level, above.below(), Direction.UP)
                        )
                      {
                        candidates.add(above);
                     } else {
                        BlockPos[] neigh = new BlockPos[]{mutable.north(), mutable.south(), mutable.east(), mutable.west()};

                        for (BlockPos npos : neigh) {
                           if (!level.getFluidState(npos).is(FluidTags.WATER)
                              && level.getBlockState(npos.below()).isFaceSturdy(level, npos.below(), Direction.UP)) {
                              candidates.add(npos);
                           }
                        }

                        candidates.add(above);
                     }
                  }
               }
            }
         }
      }

      if (candidates.isEmpty()) {
         return Optional.empty();
      }

      BlockPos best = null;
      double bestSq = Double.MAX_VALUE;

      for (BlockPos c : candidates) {
         double dx = c.getX() - start.getX();
         double dy = c.getY() - start.getY();
         double dz = c.getZ() - start.getZ();
         double sq = dx * dx + dy * dy + dz * dz;
         if (sq < bestSq) {
            bestSq = sq;
            best = c;
         }
      }

      return Optional.ofNullable(best);
   }

   private List<BlockPos> findWarmWaterCandidates(Level level, BlockPos start, int distance) {
      if (!WarmWaterSystem.hasMagmaInArea(level, start, distance + 3, distance + 2)) {
         return java.util.Collections.emptyList();
      }
      List<BlockPos> candidates = new ArrayList<>();
      MutableBlockPos mutable = new MutableBlockPos();

      for (int dy = 0; dy <= distance; dy = dy > 0 ? -dy : 1 - dy) {
         for (int dx = 0; dx < distance; dx++) {
            for (int dz = 0; dz <= dx; dz = dz > 0 ? -dz : 1 - dz) {
               for (int l = dz < dx && dz > -dx ? dx : 0; l <= dx; l = l > 0 ? -l : 1 - l) {
                  mutable.setWithOffset(start, dz, dy - 1, l);
                  if (start.closerThan(mutable, distance)
                     && level.getFluidState(mutable).is(FluidTags.WATER)
                     && WarmWaterSystem.isNearMagmaBlock(level, mutable)) {
                     BlockPos above = mutable.above();
                     if (!level.getFluidState(above).is(FluidTags.WATER) && level.getBlockState(above.below()).isFaceSturdy(level, above.below(), Direction.UP)
                        )
                      {
                        candidates.add(above);
                     } else {
                        BlockPos[] neigh = new BlockPos[]{mutable.north(), mutable.south(), mutable.east(), mutable.west()};

                        for (BlockPos npos : neigh) {
                           if (!level.getFluidState(npos).is(FluidTags.WATER)
                              && level.getBlockState(npos.below()).isFaceSturdy(level, npos.below(), Direction.UP)) {
                              candidates.add(npos);
                           }
                        }

                        candidates.add(above);
                     }
                  }
               }
            }
         }
      }

      return candidates;
   }

   public boolean canUse() {
      if (this.macaque.isSitting()) {
         return false;
      }

      if (this.cooldown > 0) {
         this.cooldown--;
         return false;
      }

      BlockPos start = this.macaque.blockPosition();
      int searchRadius = 12;
      double bestDistSq = Double.MAX_VALUE;
      BlockPos best = null;
      Level level = this.macaque.level();

      try {
         List<BlockPos> candidates = this.findWarmWaterCandidates(level, start, searchRadius);
         if (!candidates.isEmpty()) {
            candidates.sort((a, b) -> {
               double adx = a.getX() - start.getX();
               double ady = a.getY() - start.getY();
               double adz = a.getZ() - start.getZ();
               double bdx = b.getX() - start.getX();
               double bdy = b.getY() - start.getY();
               double bdz = b.getZ() - start.getZ();
               double asq = adx * adx + ady * ady + adz * adz;
               double bsq = bdx * bdx + bdy * bdy + bdz * bdz;
               return Double.compare(asq, bsq);
            });
            PathNavigation nav = this.macaque.getNavigation();

            for (BlockPos candidate : candidates) {
               try {
                  Path p = null;

                  try {
                     p = nav.createPath(candidate, 0);
                  } catch (Throwable var19) {
                  }

                  if (p != null && p.canReach()) {
                     this.targetPos = candidate;
                     this.targetRetry = 0;

                     try {
                        sengokuFabric.LOGGER.info("Macaque {} targeting warm water candidate {} (direct path)", this.macaque.getId(), candidate);
                     } catch (Throwable var18) {
                     }

                     try {
                        if (!level.isClientSide()) {
                           level.addParticle(
                              ParticleTypes.HAPPY_VILLAGER, candidate.getX() + 0.5, candidate.getY() + 0.5, candidate.getZ() + 0.5, 0.0, 0.1, 0.0
                           );
                        }
                     } catch (Throwable var17) {
                     }

                     return true;
                  }
               } catch (Throwable var20) {
               }
            }

            BlockPos nearest = candidates.get(0);

            try {
               nav.moveTo(nearest.getX() + 0.5, nearest.getY() + 0.5, nearest.getZ() + 0.5, 1.0);
               this.targetPos = nearest;
               this.targetRetry = 0;

               try {
                  sengokuFabric.LOGGER.info("Macaque {} targeting warm water candidate {} (coordinate fallback)", this.macaque.getId(), nearest);
               } catch (Throwable var15) {
               }

               try {
                  if (!level.isClientSide()) {
                     level.addParticle(ParticleTypes.HAPPY_VILLAGER, nearest.getX() + 0.5, nearest.getY() + 0.5, nearest.getZ() + 0.5, 0.0, 0.1, 0.0);
                  }
               } catch (Throwable var14) {
               }

               return true;
            } catch (Throwable ex2) {
               this.cooldown = 10 + this.macaque.getRandom().nextInt(20);

               try {
                  sengokuFabric.LOGGER.info("Macaque {} candidate unreachable: {}", this.macaque.getId(), nearest);
               } catch (Throwable var13) {
               }

               return false;
            }
         }
      } catch (Throwable var21) {
      }

      this.cooldown = 100 + this.macaque.getRandom().nextInt(200);
      return false;
   }

   public void start() {
      if (this.targetPos != null) {
         this.targetRetry = 0;

         try {
            this.prevWaterMalus = this.macaque.getPathfindingMalus(net.minecraft.world.level.pathfinder.PathType.WATER);
            this.macaque.setPathfindingMalus(net.minecraft.world.level.pathfinder.PathType.WATER, 0.0F);
         } catch (Throwable var15) {
            this.prevWaterMalus = Float.NaN;
         }

         try {
            PathNavigation nav = this.macaque.getNavigation();
            Path p = nav.createPath(this.targetPos, 0);
            if (p != null) {
               nav.moveTo(p, 1.0);
            } else {
               nav.moveTo(this.targetPos.getX() + 0.5, this.targetPos.getY(), this.targetPos.getZ() + 0.5, 1.0);
            }
         } catch (Throwable exStart) {
            this.macaque.getNavigation().moveTo(this.targetPos.getX() + 0.5, this.targetPos.getY(), this.targetPos.getZ() + 0.5, 1.0);
         }
      }
   }

   public boolean canContinueToUse() {
      return this.targetPos == null ? false : !this.macaque.isSitting();
   }

   public void tick() {
      if (this.targetPos != null) {
         double dx = this.macaque.getX() - (this.targetPos.getX() + 0.5);
         double dz = this.macaque.getZ() - (this.targetPos.getZ() + 0.5);
         double dy = this.macaque.getY() - this.targetPos.getY();
         double distSq = dx * dx + dz * dz + dy * dy;
         if (distSq < 4.0) {
            this.macaque.getNavigation().stop();
            this.macaque.setSitting(true);
            this.cooldown = 200 + this.macaque.getRandom().nextInt(400);
            this.targetPos = null;
         } else if (this.macaque.getNavigation().isDone() && distSq > 16.0) {
            Level level = this.macaque.level();
            boolean replanned = false;

            try {
               PathNavigation nav = this.macaque.getNavigation();
               if (this.targetRetry < 3) {
                  this.targetRetry++;

                  try {
                     Path p = null;

                     try {
                        p = nav.createPath(this.targetPos, 0);
                     } catch (Throwable var25) {
                     }

                     if (p != null && p.canReach()) {
                        try {
                           sengokuFabric.LOGGER
                              .info("Macaque {} retrying path to {} (attempt {})", new Object[]{this.macaque.getId(), this.targetPos, this.targetRetry});
                        } catch (Throwable var23) {
                        }

                        nav.moveTo(p, 1.0);
                        return;
                     }

                     try {
                        nav.moveTo(this.targetPos.getX() + 0.5, this.targetPos.getY() + 0.5, this.targetPos.getZ() + 0.5, 1.0);
                     } catch (Throwable var24) {
                     }
                  } catch (Throwable var26) {
                  }
               }

               BlockPos[] alt = new BlockPos[]{
                  this.targetPos.above(), this.targetPos.north(), this.targetPos.south(), this.targetPos.east(), this.targetPos.west()
               };

               for (BlockPos cand : alt) {
                  if (!level.getFluidState(cand).is(FluidTags.WATER) && level.getBlockState(cand.below()).isFaceSturdy(level, cand.below(), Direction.UP)) {
                     Path p = nav.createPath(cand, 0);
                     if (p != null && p.canReach()) {
                        this.targetPos = cand;

                        try {
                           sengokuFabric.LOGGER.info("Macaque {} replanned to {}", this.macaque.getId(), cand);
                        } catch (Throwable var22) {
                        }

                        nav.moveTo(p, 1.0);
                        replanned = true;

                        try {
                           if (!level.isClientSide()) {
                              level.addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, cand.getX() + 0.5, cand.getY() + 0.5, cand.getZ() + 0.5, 0.0, 0.05, 0.0);
                           }
                        } catch (Throwable var21) {
                        }
                        break;
                     }
                  }
               }
            } catch (Throwable var29) {
            }

            if (!replanned) {
               try {
                  if (!level.isClientSide()) {
                     level.addParticle(
                        ParticleTypes.SMOKE, this.targetPos.getX() + 0.5, this.targetPos.getY() + 0.5, this.targetPos.getZ() + 0.5, 0.0, 0.05, 0.0
                     );
                  }
               } catch (Throwable var20) {
               }

               try {
                  if (!Float.isNaN(this.prevWaterMalus)) {
                     this.macaque.setPathfindingMalus(net.minecraft.world.level.pathfinder.PathType.WATER, this.prevWaterMalus);
                  }
               } catch (Throwable var28) {
               }

               this.prevWaterMalus = Float.NaN;
               this.targetPos = null;
               this.cooldown = 10 + this.macaque.getRandom().nextInt(30);
            }
         }
      }
   }

   public void stop() {
      this.targetPos = null;

      try {
         if (!Float.isNaN(this.prevWaterMalus)) {
            this.macaque.setPathfindingMalus(net.minecraft.world.level.pathfinder.PathType.WATER, this.prevWaterMalus);
         }
      } catch (Throwable var11) {
      }

      this.prevWaterMalus = Float.NaN;
      if (this.cooldown <= 0) {
         this.cooldown = 60;
      }
   }
}
