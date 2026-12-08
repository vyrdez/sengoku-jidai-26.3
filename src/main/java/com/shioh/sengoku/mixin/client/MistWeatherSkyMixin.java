package com.shioh.sengoku.mixin.client;

import com.shioh.sengoku.system.MistWeatherSystem;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(LevelRenderer.class)
public class MistWeatherSkyMixin {
   private static final boolean SENGOKU_SHADER_MOD_LOADED =
      net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("vitrail")
      || net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("iris")
      || net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("sulkan");

   @Inject(method = "addSkyPass", at = @At("HEAD"), cancellable = true)
   private void sengoku$cancelSkyDuringMist(CallbackInfo ci) {
      if (SENGOKU_SHADER_MOD_LOADED) {
         return;
      }
      Minecraft mc = Minecraft.getInstance();
      if (mc.level != null && MistWeatherSystem.isMisty(mc.level)) {
         ci.cancel();
      }
   }
}
