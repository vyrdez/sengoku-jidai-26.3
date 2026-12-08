package com.shioh.sengoku.client.renderer;

import com.shioh.sengoku.sengokuFabric;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.ZombieRenderer;
import net.minecraft.client.renderer.entity.state.ZombieRenderState;
import net.minecraft.resources.Identifier;

@Environment(EnvType.CLIENT)
public class GakiRenderer extends ZombieRenderer {
   private static final Identifier TEXTURE = sengokuFabric.asId("textures/entity/gaki.png");

   public GakiRenderer(Context context) {
      super(context);
   }

   @Override
   public Identifier getTextureLocation(ZombieRenderState state) {
      return TEXTURE;
   }
}
