package com.shioh.sengoku.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.shioh.sengoku.client.model.MacaqueModel;
import com.shioh.sengoku.entity.MacaqueEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.Identifier;

@Environment(EnvType.CLIENT)
public class MacaqueRenderer extends SengokuMobRenderer<MacaqueEntity, MacaqueModel> {
   private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath("sengoku", "textures/entity/macaque.png");

   public MacaqueRenderer(Context context) {
      super(context, new MacaqueModel(context.bakeLayer(MacaqueModel.LAYER_LOCATION)), 0.4F);
   }

   public Identifier getTextureLocation(MacaqueEntity entity) {
      return TEXTURE;
   }

   @Override
   protected void scale(MacaqueEntity entity, PoseStack poseStack, float partialTickTime) {
      if (entity.isBaby()) {
         poseStack.scale(0.6F, 0.6F, 0.6F);
         poseStack.translate(0.0, 0.048, 0.0);
      }
   }
}
