package com.shioh.sengoku.client.renderer;

import com.shioh.sengoku.sengokuFabric;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.GuardianRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.state.GuardianRenderState;
import net.minecraft.resources.Identifier;

@Environment(EnvType.CLIENT)
public class KamiikeHimeRenderer extends GuardianRenderer {
   private static final Identifier TEXTURE = sengokuFabric.asId("textures/entity/kamiike_hime.png");

   public KamiikeHimeRenderer(Context context) {
      super(context);
   }

   @Override
   public Identifier getTextureLocation(GuardianRenderState state) {
      return TEXTURE;
   }
}
