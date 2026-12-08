package com.shioh.sengoku.mixin;

import com.shioh.sengoku.util.ModAttachments;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayer.RespawnConfig;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.level.portal.TeleportTransition.PostTeleportTransition;
import net.minecraft.world.level.storage.LevelData.RespawnData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayer.class)
public abstract class PlayerRespawnFallbackMixin {
   @Unique
   private boolean sengoku$retryingRespawn = false;

   @Inject(method = "findRespawnPositionAndUseSpawnBlock", at = @At("RETURN"), cancellable = true)
   private void sengoku$fallbackToRegularBed(
      boolean keepInventory, PostTeleportTransition postDimensionTransition, CallbackInfoReturnable<TeleportTransition> cir
   ) {
      if (!this.sengoku$retryingRespawn) {
         TeleportTransition result = cir.getReturnValue();
         if (result.missingRespawnBlock()) {
            ServerPlayer self = (ServerPlayer)(Object)this;
            GlobalPos fallback = (GlobalPos)self.getAttachedOrElse(ModAttachments.FALLBACK_SPAWN, null);
            if (fallback != null) {
               RespawnConfig origConfig = self.getRespawnConfig();
               if (origConfig == null
                  || origConfig.respawnData() == null
                  || !fallback.pos().equals(origConfig.respawnData().pos())
                  || fallback.dimension() != origConfig.respawnData().dimension()) {
                  self.setRespawnPosition(new RespawnConfig(new RespawnData(fallback, 0.0F, 0.0F), false), false);
                  this.sengoku$retryingRespawn = true;

                  TeleportTransition retryResult;
                  try {
                     retryResult = self.findRespawnPositionAndUseSpawnBlock(keepInventory, postDimensionTransition);
                  } finally {
                     this.sengoku$retryingRespawn = false;
                  }

                  if (!retryResult.missingRespawnBlock()) {
                     cir.setReturnValue(retryResult);
                  } else if (origConfig != null) {
                     self.setRespawnPosition(origConfig, false);
                  }
               }
            }
         }
      }
   }
}
