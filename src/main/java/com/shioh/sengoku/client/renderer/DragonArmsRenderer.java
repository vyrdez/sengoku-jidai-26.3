package com.shioh.sengoku.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.shioh.sengoku.client.model.DragonArmsModel;
import com.shioh.sengoku.entity.DragonArmsEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.Identifier;

@Environment(EnvType.CLIENT)
public class DragonArmsRenderer extends SengokuLivingEntityRenderer<DragonArmsEntity, DragonArmsModel> {
   private static final Identifier DRAGON_TEXTURE = Identifier.withDefaultNamespace("textures/entity/enderdragon/dragon.png");

   public DragonArmsRenderer(Context context) {
      super(context, new DragonArmsModel(context.bakeLayer(DragonArmsModel.LAYER_LOCATION)), 0.9F);
   }

   protected void scale(DragonArmsEntity entity, PoseStack poseStack, float partialTickTime) {
      poseStack.scale(1.5F, 1.5F, 1.5F);
   }

   public Identifier getTextureLocation(DragonArmsEntity entity) {
      return DRAGON_TEXTURE;
   }

   protected boolean shouldShowName(DragonArmsEntity entity) {
      return false;
   }
}
