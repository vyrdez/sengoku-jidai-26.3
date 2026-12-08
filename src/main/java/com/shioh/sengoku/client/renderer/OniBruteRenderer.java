package com.shioh.sengoku.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.shioh.sengoku.sengokuFabric;
import com.shioh.sengoku.client.model.OniBruteModel;
import com.shioh.sengoku.entity.OniBruteEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.Identifier;

@Environment(EnvType.CLIENT)
public class OniBruteRenderer extends SengokuMobRenderer<OniBruteEntity, OniBruteModel> {
   private static final Identifier TEXTURE = sengokuFabric.asId("textures/entity/oni_brute.png");

   public OniBruteRenderer(Context context) {
      super(context, new OniBruteModel(context.bakeLayer(OniBruteModel.LAYER_LOCATION)), 1.6F);
      this.addLayer(new ItemInHandLayer(this));
   }

   public Identifier getTextureLocation(OniBruteEntity entity) {
      return TEXTURE;
   }

   protected void scale(OniBruteEntity entity, PoseStack poseStack, float partialTickTime) {
      float scale = 1.8F;
      poseStack.scale(scale, scale, scale);
   }
}
