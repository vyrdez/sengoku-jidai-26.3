package com.shioh.sengoku.entity.ai;

import com.shioh.sengoku.registry.SoundRegistry;
import java.util.EnumSet;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;

public class ShinobiLordCombatGoal extends Goal {
   private static final double ENGAGE_MELEE_DIST = 4.0;
   private static final double DISENGAGE_DIST = 8.5;
   private static final int MODE_DURATION_MIN = 90;
   private static final int MODE_DURATION_MAX = 160;
   private static final int SMOKE_BOMB_COOLDOWN_MIN = 160;
   private static final int SMOKE_BOMB_COOLDOWN_MAX = 240;
   private static final int SMOKE_BOMB_MIN_MELEE_TICKS = 45;
   private static final double SMOKE_BOMB_TRIGGER_DISTANCE = 3.25;
   private static final double SMOKE_BOMB_MIN_DISTANCE = 6.0;
   private static final double SMOKE_BOMB_MAX_DISTANCE = 9.0;
   private static final int APPROACH_BOMB_COOLDOWN_MIN = 100;
   private static final int APPROACH_BOMB_COOLDOWN_MAX = 180;
   private static final double APPROACH_BOMB_TOO_FAR_DIST = 14.0;
   private static final double APPROACH_BOMB_MIN_DISTANCE = 2.0;
   private static final double APPROACH_BOMB_MAX_DISTANCE = 4.5;
   private final Mob shinobi;
   private final AdvancedMeleeAttackGoal meleeGoal;
   private final ShinobiLordKunaiAttackGoal kunaiGoal;
   private ShinobiLordCombatGoal.CombatMode currentMode = ShinobiLordCombatGoal.CombatMode.MELEE;
   private int modeSwitchTimer;
   private int smokeBombCooldown;
   private int approachBombCooldown;
   private int meleeTicks;
   private int rangedTicks;

   public ShinobiLordCombatGoal(Mob shinobi) {
      this.shinobi = shinobi;
      this.meleeGoal = new AdvancedMeleeAttackGoal(shinobi, 1.0, false);
      this.kunaiGoal = new ShinobiLordKunaiAttackGoal(shinobi, 0.9, 30, 14.0F);
      this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
   }

   public boolean canUse() {
      LivingEntity target = this.shinobi.getTarget();
      return target != null && target.isAlive();
   }

   public boolean canContinueToUse() {
      LivingEntity target = this.shinobi.getTarget();
      return target != null && target.isAlive();
   }

   public boolean requiresUpdateEveryTick() {
      return true;
   }

   public void start() {
      this.currentMode = this.chooseModeFromDistance();
      this.modeSwitchTimer = this.randomRange(90, 160);
      this.smokeBombCooldown = this.randomRange(80, 120);
      this.approachBombCooldown = this.randomRange(50, 90);
      this.meleeTicks = 0;
      this.rangedTicks = 0;
      this.startSubGoal(this.currentMode);
   }

   public void stop() {
      this.stopSubGoal(this.currentMode);
      this.meleeTicks = 0;
      this.rangedTicks = 0;
   }

   public void tick() {
      LivingEntity target = this.shinobi.getTarget();
      if (target != null) {
         if (this.modeSwitchTimer > 0) {
            this.modeSwitchTimer--;
         }

         if (this.smokeBombCooldown > 0) {
            this.smokeBombCooldown--;
         }

         if (this.approachBombCooldown > 0) {
            this.approachBombCooldown--;
         }

         if (this.currentMode == ShinobiLordCombatGoal.CombatMode.MELEE) {
            this.meleeTicks++;
            this.rangedTicks = 0;
         } else {
            this.rangedTicks++;
            this.meleeTicks = 0;
         }

         if (this.trySmokeBombReposition(target)) {
            this.stopSubGoal(this.currentMode);
            this.currentMode = ShinobiLordCombatGoal.CombatMode.RANGED;
            this.modeSwitchTimer = this.randomRange(90, 160);
            this.meleeTicks = 0;
            this.startSubGoal(this.currentMode);
            this.kunaiGoal.forceImmediateAttack();
         } else if (this.tryApproachSmokeBomb(target)) {
            this.stopSubGoal(this.currentMode);
            this.currentMode = ShinobiLordCombatGoal.CombatMode.MELEE;
            this.modeSwitchTimer = this.randomRange(90, 160);
            this.rangedTicks = 0;
            this.startSubGoal(this.currentMode);
         } else {
            ShinobiLordCombatGoal.CombatMode desiredMode = this.evaluateMode(target);
            if (desiredMode != this.currentMode) {
               this.stopSubGoal(this.currentMode);
               this.currentMode = desiredMode;
               this.modeSwitchTimer = this.randomRange(90, 160);
               if (this.currentMode != ShinobiLordCombatGoal.CombatMode.MELEE) {
                  this.meleeTicks = 0;
               }

               this.startSubGoal(this.currentMode);
            }

            if (this.currentMode == ShinobiLordCombatGoal.CombatMode.MELEE) {
               this.meleeGoal.tick();
            } else {
               this.kunaiGoal.tick();
            }
         }
      }
   }

   private ShinobiLordCombatGoal.CombatMode evaluateMode(LivingEntity target) {
      double distanceSq = this.shinobi.distanceToSqr(target);
      if (distanceSq <= 16.0) {
         return ShinobiLordCombatGoal.CombatMode.MELEE;
      } else if (distanceSq >= 72.25) {
         return ShinobiLordCombatGoal.CombatMode.RANGED;
      } else if (this.modeSwitchTimer <= 0) {
         return this.currentMode == ShinobiLordCombatGoal.CombatMode.MELEE ? ShinobiLordCombatGoal.CombatMode.RANGED : ShinobiLordCombatGoal.CombatMode.MELEE;
      } else {
         return this.currentMode;
      }
   }

   private ShinobiLordCombatGoal.CombatMode chooseModeFromDistance() {
      LivingEntity target = this.shinobi.getTarget();
      if (target == null) {
         return ShinobiLordCombatGoal.CombatMode.MELEE;
      } else {
         return this.shinobi.distanceToSqr(target) <= 72.25 ? ShinobiLordCombatGoal.CombatMode.MELEE : ShinobiLordCombatGoal.CombatMode.RANGED;
      }
   }

   private void startSubGoal(ShinobiLordCombatGoal.CombatMode mode) {
      if (mode == ShinobiLordCombatGoal.CombatMode.MELEE) {
         this.meleeGoal.start();
      } else {
         this.kunaiGoal.start();
      }
   }

   private void stopSubGoal(ShinobiLordCombatGoal.CombatMode mode) {
      if (mode == ShinobiLordCombatGoal.CombatMode.MELEE) {
         this.meleeGoal.stop();
      } else {
         this.kunaiGoal.stop();
      }
   }

   private boolean trySmokeBombReposition(LivingEntity target) {
      if (this.currentMode != ShinobiLordCombatGoal.CombatMode.MELEE) {
         return false;
      }

      if (this.smokeBombCooldown > 0) {
         return false;
      }

      if (this.meleeTicks < 45) {
         return false;
      }

      if (!this.shinobi.getSensing().hasLineOfSight(target)) {
         return false;
      }

      if (this.shinobi.distanceToSqr(target) > 10.5625) {
         return false;
      }

      if (!this.teleportToSmokeBombPosition(target, false)) {
         return false;
      }

      this.smokeBombCooldown = this.randomRange(160, 240);
      return true;
   }

   private boolean tryApproachSmokeBomb(LivingEntity target) {
      if (this.currentMode != ShinobiLordCombatGoal.CombatMode.RANGED) {
         return false;
      }

      if (this.approachBombCooldown > 0) {
         return false;
      }

      boolean lostSight = !this.shinobi.getSensing().hasLineOfSight(target);
      boolean tooFar = this.shinobi.distanceToSqr(target) > 196.0;
      if (!lostSight && !tooFar) {
         return false;
      }

      if (!this.teleportToSmokeBombPosition(target, true)) {
         return false;
      }

      this.approachBombCooldown = this.randomRange(100, 180);
      return true;
   }

   private boolean teleportToSmokeBombPosition(LivingEntity target, boolean approach) {
      if (this.shinobi.level() instanceof ServerLevel serverLevel) {
         double var33 = this.shinobi.getX() - target.getX();
         double offsetZ = this.shinobi.getZ() - target.getZ();
         double offsetLength = Math.sqrt(var33 * var33 + offsetZ * offsetZ);
         if (offsetLength < 0.001) {
            double fallbackAngle = this.shinobi.getRandom().nextDouble() * Math.PI * 2.0;
            var33 = Math.cos(fallbackAngle);
            offsetZ = Math.sin(fallbackAngle);
            offsetLength = 1.0;
         }

         var33 /= offsetLength;
         offsetZ /= offsetLength;
         double minDist = approach ? 2.0 : 6.0;
         double maxDist = approach ? 4.5 : 9.0;

         for (int attempt = 0; attempt < 8; attempt++) {
            double angleOffset = (this.shinobi.getRandom().nextDouble() - 0.5) * (Math.PI * 4.0 / 5.0);
            double cos = Math.cos(angleOffset);
            double sin = Math.sin(angleOffset);
            double dirX;
            double dirZ;
            if (approach) {
               dirX = -(var33 * cos - offsetZ * sin);
               dirZ = -(var33 * sin + offsetZ * cos);
            } else {
               dirX = var33 * cos - offsetZ * sin;
               dirZ = var33 * sin + offsetZ * cos;
            }

            double distance = minDist + this.shinobi.getRandom().nextDouble() * (maxDist - minDist);
            double candidateX = target.getX() + dirX * distance;
            double candidateZ = target.getZ() + dirZ * distance;
            double candidateY = target.getY() + 2.0;
            if (this.teleportToLocation(serverLevel, candidateX, candidateY, candidateZ, target)) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private boolean teleportToLocation(ServerLevel serverLevel, double x, double y, double z, LivingEntity target) {
      MutableBlockPos pos = new MutableBlockPos(x, y, z);

      while (pos.getY() > this.shinobi.level().getMinY() && !this.shinobi.level().getBlockState(pos).isSolid()) {
         pos.move(0, -1, 0);
      }

      BlockState blockState = this.shinobi.level().getBlockState(pos);
      if (!blockState.isSolid()) {
         return false;
      }

      TagKey<Block> validFloorTag = TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("sengoku", "shinobi_lord_teleports_on"));
      if (!blockState.is(validFloorTag)) {
         return false;
      }

      double destinationX = x;
      double destinationY = pos.getY() + 1.0;
      double destinationZ = z;
      if (!this.shinobi
         .level()
         .noCollision(
            this.shinobi,
            this.shinobi.getBoundingBox().move(destinationX - this.shinobi.getX(), destinationY - this.shinobi.getY(), destinationZ - this.shinobi.getZ())
         )) {
         return false;
      }

      Vec3 candidateEye = new Vec3(destinationX, destinationY + this.shinobi.getEyeHeight(), destinationZ);
      Vec3 targetEye = target.getEyePosition();
      ClipContext clipContext = new ClipContext(candidateEye, targetEye, net.minecraft.world.level.ClipContext.Block.COLLIDER, Fluid.NONE, this.shinobi);
      BlockHitResult hitResult = serverLevel.clip(clipContext);
      if (hitResult.getType() != Type.MISS) {
         return false;
      }

      double previousX = this.shinobi.getX();
      double previousY = this.shinobi.getY();
      double previousZ = this.shinobi.getZ();
      this.shinobi.teleportTo(destinationX, destinationY, destinationZ);
      this.shinobi.getNavigation().stop();
      this.spawnSmokeBombParticles(serverLevel, previousX, previousY, previousZ);
      this.spawnSmokeBombParticles(serverLevel, this.shinobi.getX(), this.shinobi.getY(), this.shinobi.getZ());
      this.shinobi.playSound(SoundRegistry.SMOKE_BOMB, 1.0F, 0.95F + this.shinobi.getRandom().nextFloat() * 0.15F);
      return true;
   }

   private void spawnSmokeBombParticles(ServerLevel level, double x, double y, double z) {
      level.sendParticles(ParticleTypes.LARGE_SMOKE, x, y + 0.6, z, 18, 0.45, 0.45, 0.45, 0.02);
      level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, x, y + 0.2, z, 10, 0.3, 0.25, 0.3, 0.0);
      level.sendParticles(ParticleTypes.CLOUD, x, y + 0.2, z, 8, 0.25, 0.2, 0.25, 0.0);
   }

   private int randomRange(int min, int max) {
      return max <= min ? min : min + this.shinobi.getRandom().nextInt(max - min + 1);
   }

   private enum CombatMode {
      MELEE,
      RANGED;
   }
}
