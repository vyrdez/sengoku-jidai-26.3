package com.shioh.sengoku.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.shioh.sengoku.client.model.IkuchiModel;
import com.shioh.sengoku.entity.IkuchiEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.Identifier;

@Environment(EnvType.CLIENT)
public class IkuchiRenderer extends SengokuLivingEntityRenderer<IkuchiEntity, IkuchiModel> {
   private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath("sengoku", "textures/entity/ikuchi.png");

   public IkuchiRenderer(Context context) {
      super(context, new IkuchiModel(context.bakeLayer(IkuchiModel.LAYER_LOCATION)), 1.0F);
   }

   protected void scale(IkuchiEntity entity, PoseStack poseStack, float partialTickTime) {
      poseStack.scale(3.5F, 3.5F, 3.5F);
   }

   public Identifier getTextureLocation(IkuchiEntity entity) {
      return TEXTURE;
   }

   protected boolean shouldShowName(IkuchiEntity entity) {
      return false;
   }
}
