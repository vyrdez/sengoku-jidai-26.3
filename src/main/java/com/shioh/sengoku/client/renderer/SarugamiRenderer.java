package com.shioh.sengoku.client.renderer;

import com.shioh.sengoku.client.model.SarugamiModel;
import com.shioh.sengoku.entity.SarugamiEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.Identifier;

@Environment(EnvType.CLIENT)
public class SarugamiRenderer extends SengokuMobRenderer<SarugamiEntity, SarugamiModel> {
   private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath("sengoku", "textures/entity/sarugami.png");

   public SarugamiRenderer(Context context) {
      super(context, new SarugamiModel(context.bakeLayer(SarugamiModel.LAYER_LOCATION)), 0.5F);
      this.addLayer(new ItemInHandLayer(this));
   }

   public Identifier getTextureLocation(SarugamiEntity entity) {
      return TEXTURE;
   }
}
