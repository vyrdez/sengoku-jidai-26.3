package com.shioh.sengoku.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.shioh.sengoku.client.model.DragonHeadModel;
import com.shioh.sengoku.entity.DragonHeadEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.Identifier;

@Environment(EnvType.CLIENT)
public class DragonHeadRenderer extends SengokuLivingEntityRenderer<DragonHeadEntity, DragonHeadModel> {
   private static final Identifier DRAGON_TEXTURE = Identifier.withDefaultNamespace("textures/entity/enderdragon/dragon.png");

   public DragonHeadRenderer(Context context) {
      super(context, new DragonHeadModel(context.bakeLayer(DragonHeadModel.LAYER_LOCATION)), 0.95F);
   }

   protected void scale(DragonHeadEntity entity, PoseStack poseStack, float partialTickTime) {
      poseStack.scale(1.6F, 1.6F, 1.6F);
   }

   public Identifier getTextureLocation(DragonHeadEntity entity) {
      return DRAGON_TEXTURE;
   }

   protected boolean shouldShowName(DragonHeadEntity entity) {
      return false;
   }
}
