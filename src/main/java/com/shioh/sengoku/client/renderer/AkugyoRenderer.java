package com.shioh.sengoku.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.shioh.sengoku.sengokuFabric;
import com.shioh.sengoku.client.model.AkugyoModel;
import com.shioh.sengoku.entity.AkugyoEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

@Environment(EnvType.CLIENT)
public class AkugyoRenderer extends SengokuMobRenderer<AkugyoEntity, AkugyoModel> {
   private static final Identifier TEXTURE = sengokuFabric.asId("textures/entity/akugyo.png");
   private static final Identifier TEXTURE_AGGRO = sengokuFabric.asId("textures/entity/akugyo_aggro.png");

   public AkugyoRenderer(Context context) {
      super(context, new AkugyoModel(context.bakeLayer(AkugyoModel.LAYER_LOCATION)), 2.5F);

      try {
         this.layers.clear();
      } catch (Throwable var3) {
      }
   }

   public Identifier getTextureLocation(AkugyoEntity entity) {
      try {
         if (entity instanceof AkugyoEntity ak && ak.getTarget() != null && !ak.isReturningToCenter()) {
            return TEXTURE_AGGRO;
         }
      } catch (Throwable var3) {
      }

      return TEXTURE;
   }

   protected void scale(AkugyoEntity entity, PoseStack poseStack, float partialTickTime) {
      float scale = 2.6F;
      poseStack.scale(scale, scale, scale);
   }
}
