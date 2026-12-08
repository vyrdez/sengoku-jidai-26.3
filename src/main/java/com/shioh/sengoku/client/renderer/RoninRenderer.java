package com.shioh.sengoku.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.shioh.sengoku.client.model.RoninModel;
import com.shioh.sengoku.entity.RoninEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

@Environment(EnvType.CLIENT)
public class RoninRenderer extends SengokuMobRenderer<RoninEntity, RoninModel> {
   private static final Identifier RONIN_BASE = Identifier.fromNamespaceAndPath("sengoku", "textures/entity/ronin.png");
   private static final Identifier RONIN_ELITE = Identifier.fromNamespaceAndPath("sengoku", "textures/entity/ronin_elite.png");
   private static final double SENGOKU_ELITE_HEALTH_THRESHOLD = 59.9;

   public RoninRenderer(Context context) {
      super(context, new RoninModel(context.bakeLayer(RoninModel.LAYER_LOCATION)), 0.5F);
      this.addLayer(new ItemInHandLayer(this));
      this.addLayer(new RoninPlayerAnimLayer(this));
   }

   public Identifier getTextureLocation(RoninEntity entity) {
      return entity.getAttributeValue(Attributes.MAX_HEALTH) >= 59.9 ? RONIN_ELITE : RONIN_BASE;
   }

   @Override
   protected void scale(RoninEntity entity, PoseStack poseStack, float partialTickTime) {
      if (entity.getAttributeValue(Attributes.MAX_HEALTH) >= 59.9) {
         poseStack.scale(1.08F, 1.08F, 1.08F);
      }
   }
}
