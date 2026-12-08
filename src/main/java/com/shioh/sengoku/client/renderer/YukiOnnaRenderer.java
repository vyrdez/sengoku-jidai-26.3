package com.shioh.sengoku.client.renderer;

import com.shioh.sengoku.client.model.YukiOnnaModel;
import com.shioh.sengoku.entity.YukiOnnaEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.Identifier;

@Environment(EnvType.CLIENT)
public class YukiOnnaRenderer extends SengokuMobRenderer<YukiOnnaEntity, YukiOnnaModel> {
   private static final Identifier YUKI_ONNA_TEXTURE = Identifier.fromNamespaceAndPath("sengoku", "textures/entity/yuki_onna.png");
   private static final Identifier YUKI_ONNA_AGGRO_TEXTURE = Identifier.fromNamespaceAndPath("sengoku", "textures/entity/yuki_onna_aggro.png");

   public YukiOnnaRenderer(Context context) {
      super(context, new YukiOnnaModel(context.bakeLayer(YukiOnnaModel.LAYER_LOCATION)), 0.5F);
   }

   public Identifier getTextureLocation(YukiOnnaEntity entity) {
      return !entity.isAggressive() && entity.getTarget() == null ? YUKI_ONNA_TEXTURE : YUKI_ONNA_AGGRO_TEXTURE;
   }
}
