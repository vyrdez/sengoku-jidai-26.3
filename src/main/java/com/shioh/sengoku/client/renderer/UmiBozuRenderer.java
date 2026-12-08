package com.shioh.sengoku.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.shioh.sengoku.client.model.UmiBozuModel;
import com.shioh.sengoku.entity.UmiBozuEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.Identifier;

@Environment(EnvType.CLIENT)
public class UmiBozuRenderer extends SengokuLivingEntityRenderer<UmiBozuEntity, UmiBozuModel> {
   private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath("sengoku", "textures/entity/umi_bozu.png");

   public UmiBozuRenderer(Context context) {
      super(context, new UmiBozuModel(context.bakeLayer(UmiBozuModel.LAYER_LOCATION)), 2.5F);
   }

   protected void scale(UmiBozuEntity entity, PoseStack poseStack, float partialTickTime) {
      poseStack.scale(4.5F, 4.5F, 4.5F);
   }

   public Identifier getTextureLocation(UmiBozuEntity entity) {
      return TEXTURE;
   }

   protected boolean shouldShowName(UmiBozuEntity entity) {
      return false;
   }
}
