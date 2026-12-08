package com.shioh.sengoku.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.shioh.sengoku.client.model.DragonNeckModel;
import com.shioh.sengoku.entity.DragonNeckEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.Identifier;

@Environment(EnvType.CLIENT)
public class DragonNeckRenderer extends SengokuLivingEntityRenderer<DragonNeckEntity, DragonNeckModel> {
   private static final Identifier DRAGON_TEXTURE = Identifier.withDefaultNamespace("textures/entity/enderdragon/dragon.png");

   public DragonNeckRenderer(Context context) {
      super(context, new DragonNeckModel(context.bakeLayer(DragonNeckModel.LAYER_LOCATION)), 0.7F);
   }

   protected void scale(DragonNeckEntity entity, PoseStack poseStack, float partialTickTime) {
      poseStack.scale(1.5F, 1.5F, 1.5F);
   }

   public Identifier getTextureLocation(DragonNeckEntity entity) {
      return DRAGON_TEXTURE;
   }

   protected boolean shouldShowName(DragonNeckEntity entity) {
      return false;
   }
}
