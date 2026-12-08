package com.shioh.sengoku.mixin.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Environment(EnvType.CLIENT)
@Mixin(Level.class)
public class EndDragonDarknessMixin {
   @Inject(method = "getSkyDarken", at = @At("RETURN"), cancellable = true)
   private void sengoku$removeEndDragonDarkness(CallbackInfoReturnable<Integer> cir) {
      if ((Object)this instanceof ClientLevel level && level.dimension().equals(Level.END) && com.shioh.sengoku.sengokuClient.isEndDragonAlive()) {
         cir.setReturnValue(0);
      }
   }
}
