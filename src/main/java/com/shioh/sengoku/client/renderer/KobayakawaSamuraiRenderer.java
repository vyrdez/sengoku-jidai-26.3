package com.shioh.sengoku.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.shioh.sengoku.client.model.SamuraiModel;
import com.shioh.sengoku.entity.KobayakawaSamuraiEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

@Environment(EnvType.CLIENT)
public class KobayakawaSamuraiRenderer extends SengokuMobRenderer<KobayakawaSamuraiEntity, SamuraiModel<KobayakawaSamuraiEntity>> {
   private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath("sengoku", "textures/entity/kobayakawa_samurai.png");
   private static final Identifier ELITE_TEXTURE = Identifier.fromNamespaceAndPath("sengoku", "textures/entity/kobayakawa_samurai_elite.png");
   private static final double SENGOKU_ELITE_HEALTH_THRESHOLD = 47.9;

   public KobayakawaSamuraiRenderer(Context context) {
      super(context, new SamuraiModel(context.bakeLayer(SamuraiModel.LAYER_LOCATION)), 0.5F);
      this.addLayer(new ItemInHandLayer(this));
   }

   public Identifier getTextureLocation(KobayakawaSamuraiEntity entity) {
      return entity.getAttributeValue(Attributes.MAX_HEALTH) >= 47.9 ? ELITE_TEXTURE : TEXTURE;
   }

   @Override
   protected void scale(KobayakawaSamuraiEntity entity, PoseStack poseStack, float partialTickTime) {
      if (entity.getAttributeValue(Attributes.MAX_HEALTH) >= 47.9) {
         poseStack.scale(1.08F, 1.08F, 1.08F);
      }
   }
}
