package com.shioh.sengoku.mixin.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Environment(EnvType.CLIENT)
@Mixin(LevelRenderer.class)
public abstract class SoulFireFireOverlayMixin {
   @ModifyArg(
      method = "renderFire",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/texture/TextureAtlas;getSprite(Lnet/minecraft/resources/Identifier;)Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;"),
      index = 0
   )
   private Identifier sengoku$swapOverlay(Identifier id) {
      if (id == null) {
         return id;
      }

      Minecraft mc = Minecraft.getInstance();
      if (mc.level != null && mc.player != null) {
         boolean inNether = mc.level.dimension() == Level.NETHER;
         if (inNether && mc.player.isInLava()) {
            String path = id.getPath();
            if ("block/fire_0".equals(path)) {
               return Identifier.fromNamespaceAndPath(id.getNamespace(), "block/soul_fire_0");
            } else {
               return "block/fire_1".equals(path) ? Identifier.fromNamespaceAndPath(id.getNamespace(), "block/soul_fire_1") : id;
            }
         } else {
            return id;
         }
      } else {
         return id;
      }
   }
}
