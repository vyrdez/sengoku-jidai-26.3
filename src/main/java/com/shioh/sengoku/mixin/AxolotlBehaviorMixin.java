package com.shioh.sengoku.mixin;

import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Axolotl.class)
public class AxolotlBehaviorMixin {
   private boolean sengoku$wasInWater = false;
   private long sengoku$enteredWaterAt = -1L;

   @Inject(method = "<init>", at = @At("TAIL"))
   private void sengoku$addAmbushDormantGoal(CallbackInfo ci) {
      Axolotl axolotl = (Axolotl)(Object)this;

      try {
         ((MobAccessor)axolotl).getGoalSelector().addGoal(0, new AxolotlBehaviorMixin.AmbushDormantGoal(axolotl));
      } catch (Throwable var4) {
      }
   }

   private class AmbushDormantGoal extends Goal {
      private final Axolotl axolotl;

      public AmbushDormantGoal(Axolotl axolotl) {
         this.axolotl = axolotl;
         this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
      }

      public boolean canUse() {
         try {
            if (!this.axolotl.isAlive()) {
               return false;
            }

            boolean inWater = this.axolotl.isInWater();
            long gameTime = 0L;

            try {
               gameTime = this.axolotl.level().getGameTime();
            } catch (Throwable var9) {
            }

            if (inWater) {
               if (!AxolotlBehaviorMixin.this.sengoku$wasInWater) {
                  AxolotlBehaviorMixin.this.sengoku$enteredWaterAt = gameTime;
                  AxolotlBehaviorMixin.this.sengoku$wasInWater = true;
               }

               if (AxolotlBehaviorMixin.this.sengoku$enteredWaterAt >= 0L && gameTime - AxolotlBehaviorMixin.this.sengoku$enteredWaterAt < 120L) {
                  return false;
               }

               if (this.axolotl.getTarget() != null) {
                  return false;
               }

               try {
                  if (this.axolotl.hurtTime > 0) {
                     return false;
                  }
               } catch (Throwable var8) {
               }

               try {
                  BlockPos pos = this.axolotl.blockPosition();
                  if (this.axolotl.level().getBlockState(pos.below()).isAir()) {
                     return false;
                  }

                  Player p = this.axolotl.level().getNearestPlayer(this.axolotl, 12.0);
                  if (p != null && !p.isSpectator()) {
                     return false;
                  }

                  int nearby = this.axolotl.level().getEntitiesOfClass(Axolotl.class, this.axolotl.getBoundingBox().inflate(8.0)).size();
                  if (nearby > 1) {
                     return false;
                  }
               } catch (Throwable var7) {
               }

               return true;
            } else {
               AxolotlBehaviorMixin.this.sengoku$wasInWater = false;
               AxolotlBehaviorMixin.this.sengoku$enteredWaterAt = -1L;
               return false;
            }
         } catch (Throwable ignored) {
            return false;
         }
      }

      public void start() {
         try {
            this.axolotl.getNavigation().stop();

            try {
               AttributeInstance inst = this.axolotl.getAttribute(Attributes.MOVEMENT_SPEED);
               if (inst != null) {
                  inst.setBaseValue(0.0);
               }

               try {
                  this.axolotl.setDeltaMovement(0.0, 0.0, 0.0);
               } catch (Throwable var3) {
               }
            } catch (Throwable var4) {
            }
         } catch (Throwable var5) {
         }
      }

      public void tick() {
         try {
            if (this.axolotl.getRandom().nextInt(200) == 0) {
               float yaw = this.axolotl.getYRot() + (this.axolotl.getRandom().nextFloat() - 0.5F) * 40.0F;
               double dx = Math.cos(Math.toRadians(yaw));
               double dz = Math.sin(Math.toRadians(yaw));
               this.axolotl.getLookControl().setLookAt(this.axolotl.getX() + dx, this.axolotl.getEyeY(), this.axolotl.getZ() + dz, 10.0F, 10.0F);
            }
         } catch (Throwable var6) {
         }
      }

      public void stop() {
         try {
            try {
               AttributeInstance inst = this.axolotl.getAttribute(Attributes.MOVEMENT_SPEED);
               if (inst != null) {
                  inst.setBaseValue(0.6);
               }
            } catch (Throwable var2) {
            }

            this.axolotl.getNavigation().stop();
         } catch (Throwable var3) {
         }
      }
   }
}
