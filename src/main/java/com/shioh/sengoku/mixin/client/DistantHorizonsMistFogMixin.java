package com.shioh.sengoku.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.shioh.sengoku.registry.ModEffects;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Environment(EnvType.CLIENT)
@Pseudo
@Mixin(targets = "com/seibel/distanthorizons/common/commonMixins/MixinVanillaFogCommon")
public class DistantHorizonsMistFogMixin {
   @ModifyExpressionValue(
      method = "cancelFog",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;hasEffect(Lnet/minecraft/core/Holder;)Z"),
      require = 0
   )
   private static boolean sengoku$alsoTriggerOnMist(boolean original) {
      if (original) {
         return true;
      }
      net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
      if (mc != null && mc.gameRenderer != null && mc.gameRenderer.mainCamera() != null) {
         Entity entity = mc.gameRenderer.mainCamera().entity();
         return entity instanceof LivingEntity living && living.hasEffect(ModEffects.MIST);
      }
      return false;
   }
}
