package com.shioh.sengoku.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.shioh.sengoku.client.model.RedCrownedCraneModel;
import com.shioh.sengoku.entity.RedCrownedCraneEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.Identifier;

@Environment(EnvType.CLIENT)
public class RedCrownedCraneRenderer extends SengokuMobRenderer<RedCrownedCraneEntity, RedCrownedCraneModel> {
   private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath("sengoku", "textures/entity/red_crowned_crane.png");
   private static final Identifier BABY_TEXTURE = Identifier.fromNamespaceAndPath("sengoku", "textures/entity/red_crowned_crane_baby.png");

   public RedCrownedCraneRenderer(Context context) {
      super(context, new RedCrownedCraneModel(context.bakeLayer(RedCrownedCraneModel.LAYER_LOCATION)), 0.5F);
   }

   public Identifier getTextureLocation(RedCrownedCraneEntity entity) {
      return entity.isBaby() ? BABY_TEXTURE : TEXTURE;
   }

   @Override
   protected void scale(RedCrownedCraneEntity entity, PoseStack poseStack, float partialTickTime) {
      if (entity.isBaby()) {
         poseStack.scale(0.6F, 0.6F, 0.6F);
         poseStack.translate(0.0, 0.048, 0.0);
      } else {
         poseStack.scale(0.75F, 0.75F, 0.75F);
         poseStack.translate(0.0, 0.03, 0.0);
      }
   }
}
