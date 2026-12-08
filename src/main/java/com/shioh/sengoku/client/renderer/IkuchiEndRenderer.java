package com.shioh.sengoku.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.shioh.sengoku.client.model.IkuchiEndModel;
import com.shioh.sengoku.entity.IkuchiEndEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.Identifier;

@Environment(EnvType.CLIENT)
public class IkuchiEndRenderer extends SengokuLivingEntityRenderer<IkuchiEndEntity, IkuchiEndModel> {
   private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath("sengoku", "textures/entity/ikuchi_end.png");

   public IkuchiEndRenderer(Context context) {
      super(context, new IkuchiEndModel(context.bakeLayer(IkuchiEndModel.LAYER_LOCATION)), 0.8F);
   }

   protected void scale(IkuchiEndEntity entity, PoseStack poseStack, float partialTickTime) {
      poseStack.scale(3.1F, 3.1F, 3.1F);
   }

   public Identifier getTextureLocation(IkuchiEndEntity entity) {
      return TEXTURE;
   }

   protected boolean shouldShowName(IkuchiEndEntity entity) {
      return false;
   }
}
