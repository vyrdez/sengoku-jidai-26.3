package com.shioh.sengoku.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.raid.Raid;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mob.class)
public abstract class RaiderCenterFocusMixin {
   @Unique
   private BlockPos sengoku$lastPos = null;
   @Unique
   private int sengoku$stuckTicks = 0;
   @Unique
   private int sengoku$repathCooldown = 0;
   @Unique
   private static final double SENGOKU$ARRIVAL_RADIUS_SQR = 144.0;
   @Unique
   private static final int SENGOKU$STUCK_THRESHOLD = 60;
   @Unique
   private static final int SENGOKU$REPATH_INTERVAL = 40;

   @Inject(method = "customServerAiStep", at = @At("TAIL"))
   private void sengoku$forceReturnToRaidCenter(ServerLevel serverLevel, CallbackInfo ci) {
      Mob self = (Mob)(Object)this;
      if (self instanceof Raider raiderSelf) {
         if (!self.level().isClientSide() && self.isAlive()) {
            if (self.getTarget() != null) {
               this.sengoku$stuckTicks = 0;
            } else {
               Raid raid = raiderSelf.getCurrentRaid();
               BlockPos center = raid != null ? raid.getCenter() : null;
               BlockPos current = self.blockPosition();
               if (center != null) {
                  double distSqr = current.distSqr(center);
                  if (distSqr < 144.0) {
                     this.sengoku$stuckTicks = 0;
                     this.sengoku$lastPos = current;
                     return;
                  }
               }

               if (this.sengoku$lastPos != null && current.distSqr(this.sengoku$lastPos) < 4.0) {
                  this.sengoku$stuckTicks++;
               } else {
                  this.sengoku$stuckTicks = 0;
               }

               this.sengoku$lastPos = current;
               if (this.sengoku$repathCooldown > 0) {
                  this.sengoku$repathCooldown--;
               } else {
                  if (center != null) {
                     boolean navigationIdle = self.getNavigation().isDone();
                     if (navigationIdle || this.sengoku$stuckTicks >= 60) {
                        boolean pathed = self.getNavigation().moveTo(center.getX() + 0.5, center.getY(), center.getZ() + 0.5, 1.0);
                        if (!pathed || this.sengoku$stuckTicks >= 120) {
                           this.sengoku$recoverStuckRaider(self, center);
                           this.sengoku$stuckTicks = 0;
                        }

                        this.sengoku$repathCooldown = 40;
                     }
                  } else if (this.sengoku$stuckTicks >= 120) {
                     this.sengoku$recoverStuckRaider(self, null);
                     this.sengoku$stuckTicks = 0;
                     this.sengoku$repathCooldown = 40;
                  }
               }
            }
         }
      }
   }

   @Unique
   private void sengoku$recoverStuckRaider(Mob self, BlockPos center) {
      if (self.level() instanceof ServerLevel level) {
         BlockPos var11 = self.blockPosition();
         BlockPos groundBelow = level.getHeightmapPos(Types.MOTION_BLOCKING_NO_LEAVES, var11);
         if (var11.getY() - groundBelow.getY() > 3) {
            self.teleportTo(groundBelow.getX() + 0.5, groundBelow.getY(), groundBelow.getZ() + 0.5);
         } else {
            Vec3 dir;
            if (center != null) {
               dir = new Vec3(center.getX() - var11.getX(), 0.0, center.getZ() - var11.getZ());
               if (dir.lengthSqr() < 1.0E-4) {
                  return;
               }

               dir = dir.normalize();
            } else {
               double angle = self.getRandom().nextDouble() * Math.PI * 2.0;
               dir = new Vec3(Math.cos(angle), 0.0, Math.sin(angle));
            }

            BlockPos nudgeTarget = var11.offset((int)Math.round(dir.x * 6.0), 0, (int)Math.round(dir.z * 6.0));
            BlockPos nudgeGround = level.getHeightmapPos(Types.MOTION_BLOCKING_NO_LEAVES, nudgeTarget);
            boolean solidFooting = level.getBlockState(nudgeGround.below()).isSolidRender();
            boolean openAtFeet = level.getBlockState(nudgeGround).isAir();
            if (solidFooting && openAtFeet) {
               self.teleportTo(nudgeGround.getX() + 0.5, nudgeGround.getY(), nudgeGround.getZ() + 0.5);
            }
         }
      }
   }
}
