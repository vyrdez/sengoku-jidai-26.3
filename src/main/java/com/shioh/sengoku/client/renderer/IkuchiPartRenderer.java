package com.shioh.sengoku.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.shioh.sengoku.client.model.IkuchiPartModel;
import com.shioh.sengoku.entity.IkuchiPartEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.Identifier;

@Environment(EnvType.CLIENT)
public class IkuchiPartRenderer extends SengokuLivingEntityRenderer<IkuchiPartEntity, IkuchiPartModel> {
   private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath("sengoku", "textures/entity/ikuchi_part.png");

   public IkuchiPartRenderer(Context context) {
      super(context, new IkuchiPartModel(context.bakeLayer(IkuchiPartModel.LAYER_LOCATION)), 0.8F);
   }

   protected void scale(IkuchiPartEntity entity, PoseStack poseStack, float partialTickTime) {
      poseStack.scale(3.3F, 3.3F, 3.3F);
   }

   public Identifier getTextureLocation(IkuchiPartEntity entity) {
      return TEXTURE;
   }

   protected boolean shouldShowName(IkuchiPartEntity entity) {
      return false;
   }
}
