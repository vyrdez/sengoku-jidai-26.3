package com.shioh.sengoku.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.shioh.sengoku.client.model.UmiNyoboModel;
import com.shioh.sengoku.entity.UmiNyoboEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.Identifier;

@Environment(EnvType.CLIENT)
public class UmiNyoboRenderer extends SengokuMobRenderer<UmiNyoboEntity, UmiNyoboModel> {
   private static final Identifier UMI_NYOBO_TEXTURE = Identifier.fromNamespaceAndPath("sengoku", "textures/entity/umi_nyobo.png");

   public UmiNyoboRenderer(Context context) {
      super(context, new UmiNyoboModel(context.bakeLayer(UmiNyoboModel.LAYER_LOCATION)), 0.5F);
      this.addLayer(new ItemInHandLayer(this));
      this.shadowRadius *= 1.25F;
   }

   protected void scale(UmiNyoboEntity entity, PoseStack poseStack, float partialTick) {
      poseStack.scale(1.25F, 1.25F, 1.25F);
   }

   public Identifier getTextureLocation(UmiNyoboEntity entity) {
      return UMI_NYOBO_TEXTURE;
   }
}
