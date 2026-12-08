package com.shioh.sengoku.mixin;

import com.shioh.sengoku.util.PlayerNoiseTracker;
import java.lang.reflect.Field;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayerGameMode.class)
public abstract class ServerPlayerGameModeMixin {
   @Inject(method = "destroyBlock", at = @At("RETURN"))
   private void sengoku$addBlockBreakNoise(BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
      if ((Boolean)cir.getReturnValue()) {
         try {
            ServerPlayerGameMode self = (ServerPlayerGameMode)(Object)this;
            ServerPlayer player = null;

            try {
               Field f = self.getClass().getDeclaredField("player");
               f.setAccessible(true);
               player = (ServerPlayer)f.get(self);
            } catch (Throwable var6) {
            }

            if (player != null && !player.level().isClientSide()) {
               PlayerNoiseTracker.getInstance().addNoise(player, 1.2F);
            }
         } catch (Throwable var7) {
         }
      }
   }
}
