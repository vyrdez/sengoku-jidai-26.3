package com.shioh.sengoku.ai;

import com.shioh.sengoku.entity.BanditEntity;
import com.shioh.sengoku.entity.HitotsumeNyudoEntity;
import com.shioh.sengoku.entity.KobayakawaSamuraiEntity;
import com.shioh.sengoku.entity.KobayakawaSoheiEntity;
import com.shioh.sengoku.entity.OnikumaEntity;
import com.shioh.sengoku.entity.RoninEntity;
import com.shioh.sengoku.entity.SarugamiEntity;
import com.shioh.sengoku.entity.SatomiAshigaruEntity;
import com.shioh.sengoku.entity.SatomiSamuraiEntity;
import com.shioh.sengoku.entity.SatomiSoheiEntity;
import com.shioh.sengoku.entity.TakedaAshigaruEntity;
import com.shioh.sengoku.entity.TakedaSamuraiEntity;
import com.shioh.sengoku.entity.TakedaSoheiEntity;
import java.util.EnumSet;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.monster.illager.AbstractIllager;
import net.minecraft.world.entity.monster.skeleton.AbstractSkeleton;
import net.minecraft.world.entity.monster.spider.Spider;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.phys.Vec3;

public class FleeToHomeGoal extends Goal {
   private static final int RECHECK_INTERVAL = 20;
   private static final float THREAT_DETECT_RANGE = 26.0F;
   private static final float THREAT_DANGER_ZONE = 6.0F;
   private static final float WAYPOINT_ARC_DIST = 10.0F;
   private static final float GOLEM_SEARCH_RANGE = 52.0F;
   private static final double GOLEM_SHELTER_DIST = 3.0;
   private static final double GOLEM_REACHED_DIST = 2.5;
   private static final double FLEE_SPEED = 0.9;
   private static final double HOME_REACHED_DIST = 2.5;
   private final Villager villager;
   private BlockPos homePos;
   private LivingEntity primaryThreat;
   private IronGolem nearestGolem;
   private int tickCount;
   private FleeToHomeGoal.Phase phase;

   public FleeToHomeGoal(Villager villager) {
      this.villager = villager;
      this.setFlags(EnumSet.of(Flag.MOVE));
   }

   public boolean canUse() {
      this.primaryThreat = this.getNearestThreat();
      if (this.primaryThreat == null) {
         return false;
      }

      if (this.primaryThreat.isInWater()) {
         return false;
      }

      this.nearestGolem = this.getNearestGolem();
      this.homePos = this.villager.getBrain().getMemory(MemoryModuleType.HOME).<BlockPos>map(GlobalPos::pos).orElse(null);
      return true;
   }

   public boolean canContinueToUse() {
      LivingEntity current = this.getNearestThreat();
      if (current == null) {
         return false;
      }

      if (current.isInWater()) {
         return false;
      }

      this.primaryThreat = current;
      if (this.nearestGolem != null) {
         if (!this.nearestGolem.isAlive()) {
            return false;
         }

         Vec3 shelter = this.computeGolemShelterPoint();
         return this.villager.position().distanceToSqr(shelter) > 6.25;
      } else {
         return this.homePos != null ? this.villager.blockPosition().distSqr(this.homePos) > 6.25 : true;
      }
   }

   public void start() {
      this.tickCount = 0;
      this.choosePath();
   }

   public void stop() {
      this.villager.getNavigation().stop();
      this.primaryThreat = null;
      this.nearestGolem = null;
      this.homePos = null;
   }

   public void tick() {
      this.tickCount++;
      if (this.tickCount % 20 == 0) {
         this.primaryThreat = this.getNearestThreat();
         if (this.primaryThreat != null) {
            this.nearestGolem = this.getNearestGolem();
            this.homePos = this.villager.getBrain().getMemory(MemoryModuleType.HOME).<BlockPos>map(GlobalPos::pos).orElse(null);
            this.choosePath();
         }
      }
   }

   private void choosePath() {
      if (this.homePos == null) {
         if (this.nearestGolem != null && this.nearestGolem.isAlive()) {
            this.phase = FleeToHomeGoal.Phase.GOLEM;
            Vec3 shelter = this.computeGolemShelterPoint();
            this.villager.getNavigation().moveTo(shelter.x, shelter.y, shelter.z, 0.9);
         } else {
            this.fallback();
         }
      } else {
         if (this.pathWouldPassThreatZone(this.villager.blockPosition(), this.homePos)) {
            if (this.nearestGolem != null && this.nearestGolem.isAlive()) {
               this.phase = FleeToHomeGoal.Phase.GOLEM;
               Vec3 shelter = this.computeGolemShelterPoint();
               this.villager.getNavigation().moveTo(shelter.x, shelter.y, shelter.z, 0.9);
            } else {
               Vec3 waypoint = this.computeArcWaypoint();
               this.phase = FleeToHomeGoal.Phase.ARCING;
               this.villager.getNavigation().moveTo(waypoint.x, waypoint.y, waypoint.z, 0.9);
            }
         } else {
            this.phase = FleeToHomeGoal.Phase.HOMING;
            this.villager.getNavigation().moveTo(this.homePos.getX(), this.homePos.getY(), this.homePos.getZ(), 0.9);
         }
      }
   }

   private Vec3 computeGolemShelterPoint() {
      Vec3 golemPos = this.nearestGolem.position();
      Vec3 threatPos = this.primaryThreat.position();
      Vec3 awayFromThreat = golemPos.subtract(threatPos).normalize();
      return golemPos.add(awayFromThreat.scale(3.0));
   }

   private boolean pathWouldPassThreatZone(BlockPos from, BlockPos to) {
      List<LivingEntity> threats = this.getNearbyThreats();
      if (threats.isEmpty()) {
         return false;
      }

      Vec3 start = Vec3.atCenterOf(from);
      Vec3 end = Vec3.atCenterOf(to);
      Vec3 seg = end.subtract(start);
      double segLenSq = seg.lengthSqr();

      for (LivingEntity threat : threats) {
         Vec3 tp = threat.position();
         double t = Math.max(0.0, Math.min(1.0, tp.subtract(start).dot(seg) / segLenSq));
         Vec3 closest = start.add(seg.scale(t));
         if (closest.distanceToSqr(tp) < 36.0) {
            return true;
         }
      }

      return false;
   }

   private Vec3 computeArcWaypoint() {
      Vec3 villagerPos = this.villager.position();
      Vec3 threatPos = this.primaryThreat.position();
      Vec3 toHome = Vec3.atCenterOf(this.homePos).subtract(threatPos).normalize();
      Vec3 perp = new Vec3(-toHome.z, 0.0, toHome.x);
      Vec3 candidateA = threatPos.add(perp.scale(10.0));
      Vec3 candidateB = threatPos.subtract(perp.scale(10.0));
      return candidateA.distanceToSqr(villagerPos) <= candidateB.distanceToSqr(villagerPos) ? candidateA : candidateB;
   }

   private void fallback() {
      this.phase = FleeToHomeGoal.Phase.FALLBACK;
      Vec3 away = this.villager.position().subtract(this.primaryThreat.position()).normalize().scale(12.0);
      Vec3 target = this.villager.position().add(away);
      this.villager.getNavigation().moveTo(target.x, target.y, target.z, 0.9);
   }

   private IronGolem getNearestGolem() {
      List<IronGolem> golems = this.villager.level().getEntitiesOfClass(IronGolem.class, this.villager.getBoundingBox().inflate(52.0), LivingEntity::isAlive);
      return golems.isEmpty()
         ? null
         : golems.stream().min((a, b) -> Double.compare(a.distanceToSqr(this.villager), b.distanceToSqr(this.villager))).orElse(null);
   }

   private LivingEntity getNearestThreat() {
      List<LivingEntity> threats = this.getNearbyThreats();
      return threats.isEmpty()
         ? null
         : threats.stream().min((a, b) -> Double.compare(a.distanceToSqr(this.villager), b.distanceToSqr(this.villager))).orElse(null);
   }

   private List<LivingEntity> getNearbyThreats() {
      return this.villager.level().getEntitiesOfClass(LivingEntity.class, this.villager.getBoundingBox().inflate(26.0), this::isValidThreat);
   }

   private boolean isValidThreat(LivingEntity entity) {
      if (entity == this.villager) {
         return false;
      } else if (!entity.isAlive()) {
         return false;
      } else if (entity instanceof RoninEntity) {
         return false;
      } else if (entity instanceof SatomiSamuraiEntity) {
         return false;
      } else if (entity instanceof SatomiAshigaruEntity) {
         return false;
      } else if (entity instanceof SatomiSoheiEntity) {
         return false;
      } else if (entity instanceof KobayakawaSamuraiEntity) {
         return false;
      } else if (entity instanceof KobayakawaSamuraiEntity) {
         return false;
      } else if (entity instanceof KobayakawaSoheiEntity) {
         return false;
      } else if (entity instanceof TakedaSamuraiEntity) {
         return false;
      } else if (entity instanceof TakedaAshigaruEntity) {
         return false;
      } else if (entity instanceof TakedaSoheiEntity) {
         return false;
      } else {
         boolean isThreatType = entity instanceof AbstractSkeleton
            || entity instanceof Spider
            || entity instanceof AbstractIllager
            || entity instanceof Zombie
            || entity instanceof BanditEntity
            || entity instanceof OnikumaEntity
            || entity instanceof SarugamiEntity
            || entity instanceof HitotsumeNyudoEntity;
         if (!isThreatType) {
            return false;
         } else if (entity instanceof Mob mob) {
            boolean targetingMe = mob.getTarget() == this.villager;
            boolean canSeeMe = mob.getSensing().hasLineOfSight(this.villager);
            return targetingMe || canSeeMe;
         } else {
            return false;
         }
      }
   }

   private enum Phase {
      GOLEM,
      ARCING,
      HOMING,
      FALLBACK;
   }
}
