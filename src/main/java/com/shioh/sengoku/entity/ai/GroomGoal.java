package com.shioh.sengoku.entity.ai;

import com.shioh.sengoku.entity.MacaqueEntity;
import java.util.EnumSet;
import java.util.Iterator;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class GroomGoal extends Goal {
   private final MacaqueEntity macaque;
   private MacaqueEntity partner;
   private int groomTicks = 0;
   private int preGroomTicks = 0;
   private static final int PRE_GROOM_DELAY = 10;
   private final int maxGroomTicks = 80;
   private final int searchRadius;

   public GroomGoal(MacaqueEntity macaque, int searchRadius) {
      this.macaque = macaque;
      this.searchRadius = searchRadius;
      this.setFlags(EnumSet.of(Flag.LOOK));
   }

   public boolean canUse() {
      try {
         if (!this.macaque.isPackRoleSitting()) {
            return false;
         }

         if (this.macaque.isBaby()) {
            return false;
         }

         try {
            if (this.macaque.getGroomCooldown() > 0) {
               return false;
            }
         } catch (Throwable var8) {
         }

         try {
            int req = this.macaque.getGroomRequest();
            if (req != 0 && this.macaque.level().getEntity(req) instanceof MacaqueEntity mreq && !mreq.isBaby() && !mreq.isGrooming() && !mreq.isBeingGroomed()
               )
             {
               this.partner = mreq;
               this.macaque.setGroomRequest(0);
               return true;
            }
         } catch (Throwable var7) {
         }

         if (this.macaque.isGrooming()) {
            return false;
         }

         if (this.macaque.isBeingGroomed()) {
            return false;
         }

         Level level = this.macaque.level();
         Iterator var13 = level.getEntitiesOfClass(MacaqueEntity.class, this.macaque.getBoundingBox().inflate(this.searchRadius, 1.5, this.searchRadius))
            .iterator();

         while (true) {
            MacaqueEntity m;
            while (true) {
               if (!var13.hasNext()) {
                  return false;
               }

               MacaqueEntity e = (MacaqueEntity)var13.next();
               if (e != this.macaque) {
                  m = e;
                  if (!m.isBaby()) {
                     try {
                        if (m.getGroomCooldown() > 0) {
                           continue;
                        }
                     } catch (Throwable var9) {
                     }
                     break;
                  }
               }
            }

            if (!m.isGrooming() && !m.isBeingGroomed()) {
               boolean idle = false;

               try {
                  idle = m.getNavigation().isDone() || m.isSitting();
               } catch (Throwable var10) {
               }

               if (idle) {
                  this.partner = m;
                  return true;
               }
            }
         }
      } catch (Throwable var11) {
         return false;
      }
   }

   public void start() {
      this.groomTicks = 0;

      try {
         this.preGroomTicks = 10;
         this.macaque.setForceSitting(true);
         this.macaque.setSitting(true);
      } catch (Throwable var5) {
      }

      try {
         if (this.partner != null) {
            this.partner.setBeingGroomed(true);
            this.partner.setSitting(true);
         }
      } catch (Throwable var4) {
      }

      try {
         this.macaque.getNavigation().stop();
      } catch (Throwable var3) {
      }

      try {
         if (this.partner != null) {
            this.macaque.getLookControl().setLookAt(this.partner, 30.0F, 30.0F);
         }
      } catch (Throwable var2) {
      }
   }

   public boolean canContinueToUse() {
      if (this.partner == null) {
         return false;
      }

      if (this.partner.isRemoved()) {
         return false;
      }

      if (!this.partner.isAlive()) {
         return false;
      }

      if (this.partner.level() != this.macaque.level()) {
         return false;
      }

      if (this.groomTicks >= 80) {
         return false;
      }

      double dx = this.partner.getX() - this.macaque.getX();
      double dy = this.partner.getY() - this.macaque.getY();
      double dz = this.partner.getZ() - this.macaque.getZ();
      double distSq = dx * dx + dy * dy + dz * dz;
      if (distSq > 16.0) {
         return false;
      }

      try {
         if (!this.partner.isBeingGroomed()) {
            return false;
         }
      } catch (Throwable var10) {
      }

      return true;
   }

   public void tick() {
      if (this.preGroomTicks > 0) {
         this.preGroomTicks--;

         try {
            if (this.partner != null) {
               this.macaque.getLookControl().setLookAt(this.partner, 30.0F, 30.0F);
            }
         } catch (Throwable var12) {
         }

         if (this.preGroomTicks == 0) {
            try {
               this.macaque.setForceSitting(false);
            } catch (Throwable var11) {
            }

            try {
               this.macaque.setGrooming(true);
            } catch (Throwable var10) {
            }

            this.groomTicks = 0;
         }
      } else {
         this.groomTicks++;

         try {
            if (this.partner != null) {
               this.macaque.getLookControl().setLookAt(this.partner, 30.0F, 30.0F);
            }
         } catch (Throwable var16) {
         }

         try {
            if (this.partner == null || this.partner.isRemoved() || !this.partner.isAlive()) {
               this.stop();
               return;
            }

            double dx = this.partner.getX() - this.macaque.getX();
            double dy = this.partner.getY() - this.macaque.getY();
            double dz = this.partner.getZ() - this.macaque.getZ();
            double distSq = dx * dx + dy * dy + dz * dz;
            if (distSq > 16.0) {
               this.stop();
               return;
            }
         } catch (Throwable var17) {
         }

         try {
            if (!this.macaque.level().isClientSide() && this.groomTicks == 5) {
               try {
                  this.macaque.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 60, 0, false, false));
                  if (this.partner != null) {
                     this.partner.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 60, 0, false, false));
                  }
               } catch (Throwable var14) {
               }
            }
         } catch (Throwable var15) {
         }

         try {
            if (this.partner != null && this.groomTicks > 0 && this.groomTicks % 4 == 0 && !this.macaque.level().isClientSide()) {
               ServerLevel sl = (ServerLevel)this.macaque.level();
               BlockState bs = Blocks.DIRT.defaultBlockState();
               BlockParticleOption opt = new BlockParticleOption(ParticleTypes.BLOCK, bs);
               double px = this.partner.getX();
               double py = this.partner.getY() + 0.6;
               double pz = this.partner.getZ();
               sl.sendParticles(opt, px, py, pz, 6, 0.25, 0.12, 0.25, 0.03);
            }
         } catch (Throwable var13) {
         }
      }
   }

   public void stop() {
      try {
         this.macaque.setGrooming(false);
      } catch (Throwable var5) {
      }

      try {
         if (this.partner != null) {
            this.partner.setBeingGroomed(false);
            this.partner.setSitting(false);
         }
      } catch (Throwable var4) {
      }

      try {
         this.macaque.setGroomCooldown(200);
      } catch (Throwable var3) {
      }

      try {
         if (this.partner != null) {
            this.partner.setGroomCooldown(200);
         }
      } catch (Throwable var2) {
      }

      this.partner = null;
      this.groomTicks = 0;
   }
}
