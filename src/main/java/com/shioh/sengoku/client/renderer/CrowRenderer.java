package com.shioh.sengoku.client.renderer;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.ParrotRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.state.ParrotRenderState;
import net.minecraft.resources.Identifier;

@Environment(EnvType.CLIENT)
public class CrowRenderer extends ParrotRenderer {
   private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath("sengoku", "textures/entity/crow.png");

   public CrowRenderer(Context context) {
      super(context);
   }

   @Override
   public Identifier getTextureLocation(ParrotRenderState state) {
      return TEXTURE;
   }
}
