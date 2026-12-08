package com.shioh.sengoku.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Environment(EnvType.CLIENT)
@Mixin(LocalPlayer.class)
public class PlayerBlindnessCombatMixin {
   @ModifyExpressionValue(
      method = "isSprintingPossible",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isMobilityRestricted()Z")
   )
   private boolean sengoku$removeBlindnessSprintLock(boolean original) {
      return false;
   }
}
