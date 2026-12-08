package com.shioh.sengoku.client.renderer;

import com.shioh.sengoku.client.model.HitotsumeNyudoModel;
import com.shioh.sengoku.entity.HitotsumeNyudoEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.Identifier;

@Environment(EnvType.CLIENT)
public class HitotsumeNyudoRenderer extends SengokuMobRenderer<HitotsumeNyudoEntity, HitotsumeNyudoModel> {
   private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath("sengoku", "textures/entity/hitotsume_nyudo.png");

   public HitotsumeNyudoRenderer(Context context) {
      super(context, new HitotsumeNyudoModel(context.bakeLayer(HitotsumeNyudoModel.LAYER_LOCATION)), 1.0F);
   }

   public Identifier getTextureLocation(HitotsumeNyudoEntity entity) {
      return TEXTURE;
   }
}
