package com.shioh.sengoku.client.renderer;

import com.shioh.sengoku.sengokuFabric;
import com.shioh.sengoku.entity.ShiryoEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.VillagerRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.state.VillagerRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

@Environment(EnvType.CLIENT)
public class ShiryoRenderer extends VillagerRenderer {
   private static final Identifier TEXTURE = sengokuFabric.asId("textures/entity/shiryo.png");

   public ShiryoRenderer(Context context) {
      super(context);
   }

   @Override
   public Identifier getTextureLocation(VillagerRenderState state) {
      return TEXTURE;
   }

   @Override
   protected RenderType getRenderType(VillagerRenderState state, boolean bodyVisible, boolean translucent, boolean glowing) {
      return RenderTypes.entityTranslucent(TEXTURE);
   }
}
