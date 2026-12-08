package com.shioh.sengoku.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.shioh.sengoku.client.model.DragonPartEndModel;
import com.shioh.sengoku.entity.DragonPartEndEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.Identifier;

@Environment(EnvType.CLIENT)
public class DragonPartEndRenderer extends SengokuLivingEntityRenderer<DragonPartEndEntity, DragonPartEndModel> {
   private static final Identifier DRAGON_TEXTURE = Identifier.withDefaultNamespace("textures/entity/enderdragon/dragon.png");

   public DragonPartEndRenderer(Context context) {
      super(context, new DragonPartEndModel(context.bakeLayer(DragonPartEndModel.LAYER_LOCATION)), 0.8F);
   }

   protected void scale(DragonPartEndEntity entity, PoseStack poseStack, float partialTickTime) {
      poseStack.scale(1.5F, 1.5F, 1.5F);
   }

   public Identifier getTextureLocation(DragonPartEndEntity entity) {
      return DRAGON_TEXTURE;
   }

   protected boolean shouldShowName(DragonPartEndEntity entity) {
      return false;
   }
}
