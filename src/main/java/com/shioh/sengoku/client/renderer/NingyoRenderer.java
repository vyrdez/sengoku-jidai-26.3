package com.shioh.sengoku.client.renderer;

import com.shioh.sengoku.sengokuFabric;
import com.shioh.sengoku.client.model.NingyoModel;
import com.shioh.sengoku.entity.NingyoEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;

@Environment(EnvType.CLIENT)
public class NingyoRenderer extends SengokuMobRenderer<NingyoEntity, NingyoModel> {
   private static final Identifier TEXTURE = sengokuFabric.asId("textures/entity/ningyo.png");

   public NingyoRenderer(Context context) {
      super(context, new NingyoModel(context.bakeLayer(NingyoModel.LAYER_LOCATION)), 0.5F);
   }

   public Identifier getTextureLocation(NingyoEntity entity) {
      return TEXTURE;
   }
}
