package com.shioh.sengoku.util;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;

public final class EntityVisibility {
   private EntityVisibility() {
   }

   public static boolean canDetect(Mob viewer, LivingEntity target) {
      if (viewer != null && target != null) {
         if (viewer.level() != target.level()) {
            return false;
         }

         if (target.isInvisible()) {
            return false;
         }

         try {
            if (viewer.getSensing().hasLineOfSight(target)) {
               return true;
            }
         } catch (Throwable var8) {
         }

         try {
            Vec3 from = viewer.getEyePosition(1.0F);
            Vec3 to = target.getEyePosition(1.0F);
            ClipContext ctx = new ClipContext(from, to, Block.COLLIDER, Fluid.NONE, viewer);
            BlockHitResult hit = viewer.level().clip(ctx);
            if (hit.getType() == Type.MISS) {
               return true;
            }
         } catch (Throwable var7) {
         }

         try {
            double distSq = viewer.distanceToSqr(target);
            if (target instanceof Player && ((Player)target).isCrouching() && !(viewer instanceof Creeper) && distSq > 16.0) {
               return false;
            }
         } catch (Throwable var6) {
         }

         return false;
      } else {
         return false;
      }
   }
}
