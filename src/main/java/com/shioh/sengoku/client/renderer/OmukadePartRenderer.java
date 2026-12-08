package com.shioh.sengoku.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.shioh.sengoku.client.model.OmukadePartModel;
import com.shioh.sengoku.entity.OmukadePartEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.Identifier;

@Environment(EnvType.CLIENT)
public class OmukadePartRenderer extends SengokuLivingEntityRenderer<OmukadePartEntity, OmukadePartModel> {
   private static final Identifier OMUKADE_PART_TEXTURE = Identifier.fromNamespaceAndPath("sengoku", "textures/entity/omukade_part.png");
   private static final float PART_SCALE = 1.45F;

   public OmukadePartRenderer(Context context) {
      super(context, new OmukadePartModel(context.bakeLayer(OmukadePartModel.LAYER_LOCATION)), 0.85F);
   }

   protected void scale(OmukadePartEntity entity, PoseStack poseStack, float partialTickTime) {
      poseStack.scale(1.45F, 1.45F, 1.45F);
   }

   public Identifier getTextureLocation(OmukadePartEntity entity) {
      return OMUKADE_PART_TEXTURE;
   }

   protected boolean shouldShowName(OmukadePartEntity entity) {
      return false;
   }
}
