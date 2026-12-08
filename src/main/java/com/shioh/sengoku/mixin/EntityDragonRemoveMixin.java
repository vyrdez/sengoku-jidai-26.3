package com.shioh.sengoku.mixin;

import com.shioh.sengoku.entity.DragonPartEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class EntityDragonRemoveMixin {
   @Inject(method = "remove", at = @At("HEAD"))
   private void sengoku$cleanupDragonParts(RemovalReason reason, CallbackInfo ci) {
      if ((Object)this instanceof EnderDragon dragon && dragon.level() instanceof ServerLevel serverLevel) {
         for (Entity e : serverLevel.getEntities(dragon, dragon.getBoundingBox().inflate(48.0), ent -> ent instanceof DragonPartEntity)) {
            if (e instanceof DragonPartEntity part && part.getParentDragon() == dragon) {
               part.discard();
            }
         }
      }
   }
}
