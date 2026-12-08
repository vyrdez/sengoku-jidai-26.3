package com.shioh.sengoku.mixin.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Environment(EnvType.CLIENT)
@Mixin(EntityRenderer.class)
public class EntityFireOverlayMixin {
   @ModifyArg(
      method = "renderFlame",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/texture/TextureAtlas;getSprite(Lnet/minecraft/resources/Identifier;)Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;"),
      index = 0
   )
   private Identifier sengoku$swapEntityFireTexture(Identifier texture, Entity entity) {
      if (entity.level() != null && entity.level().dimension() == Level.NETHER) {
         String path = texture.getPath();
         if ("block/fire_0".equals(path)) {
            return Identifier.fromNamespaceAndPath(texture.getNamespace(), "block/soul_fire_0");
         }

         if ("block/fire_1".equals(path)) {
            return Identifier.fromNamespaceAndPath(texture.getNamespace(), "block/soul_fire_1");
         }
      }

      return texture;
   }
}
