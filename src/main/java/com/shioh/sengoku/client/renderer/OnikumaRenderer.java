package com.shioh.sengoku.client.renderer;

import com.shioh.sengoku.client.model.OnikumaModel;
import com.shioh.sengoku.entity.OnikumaEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.Identifier;

@Environment(EnvType.CLIENT)
public class OnikumaRenderer extends SengokuMobRenderer<OnikumaEntity, OnikumaModel> {
   private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath("sengoku", "textures/entity/onikuma.png");

   public OnikumaRenderer(Context context) {
      super(context, new OnikumaModel(context.bakeLayer(OnikumaModel.LAYER_LOCATION)), 0.7F);
   }

   public Identifier getTextureLocation(OnikumaEntity entity) {
      return TEXTURE;
   }
}
