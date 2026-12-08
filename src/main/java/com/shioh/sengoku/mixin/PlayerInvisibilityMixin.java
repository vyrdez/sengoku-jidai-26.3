package com.shioh.sengoku.mixin;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public abstract class PlayerInvisibilityMixin {
   private static final Map<UUID, Boolean> lastInvisibility = new ConcurrentHashMap<>();

   @Inject(method = "tick", at = @At("HEAD"))
   private void sengoku$onPlayerTick(CallbackInfo ci) {
      Player self = (Player)(Object)this;
      if (!self.level().isClientSide()) {
         boolean nowInvisible = self.isInvisible();
         UUID id = self.getUUID();
         boolean prevInvisible = lastInvisibility.getOrDefault(id, false);
         if (nowInvisible && !prevInvisible) {
            double radius = 32.0;
            AABB area = new AABB(
               self.getX() - radius, self.getY() - radius, self.getZ() - radius, self.getX() + radius, self.getY() + radius, self.getZ() + radius
            );

            for (Mob mob : self.level().getEntitiesOfClass(Mob.class, area)) {
               try {
                  if (mob.getTarget() == self) {
                     try {
                        mob.setTarget(null);
                     } catch (Throwable var16) {
                     }

                     try {
                        mob.setLastHurtByMob(null);
                     } catch (Throwable var15) {
                     }

                     try {
                        mob.setLastHurtByPlayer((Player)null, 0);
                     } catch (Throwable var14) {
                     }

                     try {
                        mob.setLastHurtMob(null);
                     } catch (Throwable var13) {
                     }

                     try {
                        mob.removeTag("sengoku_alert_shown");
                     } catch (Throwable var12) {
                     }
                  }
               } catch (Throwable var17) {
               }
            }
         }

         lastInvisibility.put(id, nowInvisible);
      }
   }
}
