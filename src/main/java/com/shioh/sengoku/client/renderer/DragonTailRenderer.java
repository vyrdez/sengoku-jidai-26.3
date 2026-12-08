package com.shioh.sengoku.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.shioh.sengoku.client.model.DragonTailModel;
import com.shioh.sengoku.entity.DragonTailEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.Identifier;

@Environment(EnvType.CLIENT)
public class DragonTailRenderer extends SengokuLivingEntityRenderer<DragonTailEntity, DragonTailModel> {
   private static final Identifier DRAGON_TEXTURE = Identifier.withDefaultNamespace("textures/entity/enderdragon/dragon.png");

   public DragonTailRenderer(Context context) {
      super(context, new DragonTailModel(context.bakeLayer(DragonTailModel.LAYER_LOCATION)), 0.7F);
   }

   protected void scale(DragonTailEntity entity, PoseStack poseStack, float partialTickTime) {
      poseStack.scale(1.5F, 1.5F, 1.5F);
   }

   public Identifier getTextureLocation(DragonTailEntity entity) {
      return DRAGON_TEXTURE;
   }

   protected boolean shouldShowName(DragonTailEntity entity) {
      return false;
   }
}
