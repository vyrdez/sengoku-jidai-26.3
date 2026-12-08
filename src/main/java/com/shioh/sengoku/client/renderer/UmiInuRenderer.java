package com.shioh.sengoku.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.shioh.sengoku.sengokuFabric;
import com.shioh.sengoku.client.model.UmiInuModel;
import com.shioh.sengoku.entity.UmiInuEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

@Environment(EnvType.CLIENT)
public class UmiInuRenderer extends SengokuMobRenderer<UmiInuEntity, UmiInuModel> {
   private static final Identifier TEXTURE = sengokuFabric.asId("textures/entity/umi_inu.png");
   private static final Identifier TEXTURE_AGGRO = sengokuFabric.asId("textures/entity/umi_inu_aggro.png");

   public UmiInuRenderer(Context context) {
      super(context, new UmiInuModel(context.bakeLayer(UmiInuModel.LAYER_LOCATION)), 0.7F);

      try {
         this.layers.clear();
      } catch (Throwable var3) {
      }
   }

   public Identifier getTextureLocation(UmiInuEntity entity) {
      try {
         if (entity instanceof UmiInuEntity u && u.getTarget() != null) {
            return TEXTURE_AGGRO;
         }
      } catch (Throwable var3) {
      }

      return TEXTURE;
   }

   protected void scale(UmiInuEntity entity, PoseStack poseStack, float partialTickTime) {
      poseStack.scale(1.5F, 1.5F, 1.5F);
   }
}
