package com.shioh.sengoku.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.shioh.sengoku.client.model.DragonPartThinModel;
import com.shioh.sengoku.entity.DragonPartThinEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.Identifier;

@Environment(EnvType.CLIENT)
public class DragonPartThinRenderer extends SengokuLivingEntityRenderer<DragonPartThinEntity, DragonPartThinModel> {
   private static final Identifier DRAGON_TEXTURE = Identifier.withDefaultNamespace("textures/entity/enderdragon/dragon.png");

   public DragonPartThinRenderer(Context context) {
      super(context, new DragonPartThinModel(context.bakeLayer(DragonPartThinModel.LAYER_LOCATION)), 0.8F);
   }

   protected void scale(DragonPartThinEntity entity, PoseStack poseStack, float partialTickTime) {
      poseStack.scale(1.35F, 1.35F, 1.35F);
   }

   public Identifier getTextureLocation(DragonPartThinEntity entity) {
      return DRAGON_TEXTURE;
   }

   protected boolean shouldShowName(DragonPartThinEntity entity) {
      return false;
   }
}
