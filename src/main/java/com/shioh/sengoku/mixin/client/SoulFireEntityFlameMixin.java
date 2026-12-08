package com.shioh.sengoku.mixin.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Environment(EnvType.CLIENT)
@Mixin(EntityRenderer.class)
public abstract class SoulFireEntityFlameMixin {
   @ModifyArg(
      method = "renderFlame",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/texture/TextureAtlas;getSprite(Lnet/minecraft/resources/Identifier;)Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;"),
      index = 0
   )
   private Identifier sengoku$swapFlameSprite(Identifier id) {
      if (id == null) {
         return id;
      } else {
         Minecraft mc = Minecraft.getInstance();
         if (mc.level == null) {
            return id;
         } else {
            boolean inNether = mc.level.dimension() == Level.NETHER;
            if (!inNether) {
               return id;
            } else {
               String path = id.getPath();
               if ("block/fire_0".equals(path)) {
                  return Identifier.fromNamespaceAndPath(id.getNamespace(), "block/soul_fire_0");
               } else {
                  return "block/fire_1".equals(path) ? Identifier.fromNamespaceAndPath(id.getNamespace(), "block/soul_fire_1") : id;
               }
            }
         }
      }
   }
}
