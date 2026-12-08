package com.shioh.sengoku.client.renderer;

import com.shioh.sengoku.entity.KobayakawaSoheiEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.monster.illager.IllagerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.Identifier;

@Environment(EnvType.CLIENT)
public class KobayakawaSoheiRenderer extends SengokuIllagerRenderer<KobayakawaSoheiEntity> {
   private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath("sengoku", "textures/entity/kobayakawa_sohei.png");

   public KobayakawaSoheiRenderer(Context context) {
      super(context, new IllagerModel<>(context.bakeLayer(ModelLayers.EVOKER)), 0.5F);
      this.addLayer(new ItemInHandLayer<>(this));
   }

   @Override
   public Identifier getTextureLocation(KobayakawaSoheiEntity entity) {
      return TEXTURE;
   }
}
