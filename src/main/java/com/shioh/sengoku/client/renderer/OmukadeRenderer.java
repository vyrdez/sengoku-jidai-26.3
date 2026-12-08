package com.shioh.sengoku.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.shioh.sengoku.client.model.OmukadeModel;
import com.shioh.sengoku.entity.OmukadeEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.Identifier;

@Environment(EnvType.CLIENT)
public class OmukadeRenderer extends SengokuLivingEntityRenderer<OmukadeEntity, OmukadeModel> {
   private static final Identifier OMUKADE_TEXTURE = Identifier.fromNamespaceAndPath("sengoku", "textures/entity/omukade.png");
   private static final float MAIN_SCALE = 1.75F;

   public OmukadeRenderer(Context context) {
      super(context, new OmukadeModel(context.bakeLayer(OmukadeModel.LAYER_LOCATION)), 1.0F);
   }

   protected void scale(OmukadeEntity entity, PoseStack poseStack, float partialTickTime) {
      poseStack.scale(1.75F, 1.75F, 1.75F);
   }

   public Identifier getTextureLocation(OmukadeEntity entity) {
      return OMUKADE_TEXTURE;
   }

   protected boolean shouldShowName(OmukadeEntity entity) {
      return false;
   }
}
