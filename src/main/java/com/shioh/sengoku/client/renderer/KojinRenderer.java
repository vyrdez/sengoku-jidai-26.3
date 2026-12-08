package com.shioh.sengoku.client.renderer;

import com.shioh.sengoku.sengokuFabric;
import com.shioh.sengoku.client.model.KojinModel;
import com.shioh.sengoku.entity.KojinEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;

@Environment(EnvType.CLIENT)
public class KojinRenderer extends SengokuMobRenderer<KojinEntity, KojinModel> {
   private static final Identifier TEXTURE = sengokuFabric.asId("textures/entity/kojin.png");

   public KojinRenderer(Context context) {
      super(context, new KojinModel(context.bakeLayer(KojinModel.LAYER_LOCATION)), 0.5F);
   }

   public Identifier getTextureLocation(KojinEntity entity) {
      return TEXTURE;
   }
}
