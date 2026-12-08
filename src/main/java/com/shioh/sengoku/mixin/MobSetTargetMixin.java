package com.shioh.sengoku.mixin;

import com.shioh.sengoku.entity.ShiryoEntity;
import java.util.UUID;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mob.class)
public class MobSetTargetMixin {
   @Unique
   private UUID sengoku$lastTargetUuid = null;
   @Unique
   private long sengoku$lastTargetTime = 0L;
   private static final long SENGOKU_COOLDOWN_TICKS = 40L;

   @Inject(method = "setTarget", at = @At("HEAD"), cancellable = true)
   private void sengoku$onSetTarget(LivingEntity target, CallbackInfo ci) {
      try {
         Mob self = (Mob)(Object)this;

         try {
            if (self instanceof IronGolem && target != null) {
               EntityType<?> t = target.getType();
               if (t.builtInRegistryHolder().is(TagKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath("sengoku", "takeda_clan")))
                  || t.builtInRegistryHolder().is(TagKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath("sengoku", "satomi_clan")))
                  || t.builtInRegistryHolder().is(TagKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath("sengoku", "kobayakawa_clan")))) {
                  ci.cancel();
                  return;
               }
            }
         } catch (Throwable var9) {
         }

         try {
            if (target instanceof ShiryoEntity && self instanceof Monster) {
               ci.cancel();
               return;
            }
         } catch (Throwable var8) {
         }

         if (target == null) {
            this.sengoku$lastTargetUuid = null;
            this.sengoku$lastTargetTime = 0L;
            return;
         }

         Level level = self.level();
         if (level == null) {
            return;
         }

         long now = level.getGameTime();
         UUID targetUuid = target.getUUID();
         if (this.sengoku$lastTargetUuid != null && this.sengoku$lastTargetUuid.equals(targetUuid) && now - this.sengoku$lastTargetTime <= 40L) {
            ci.cancel();
            return;
         }

         this.sengoku$lastTargetUuid = targetUuid;
         this.sengoku$lastTargetTime = now;
      } catch (Throwable var10) {
      }
   }
}
